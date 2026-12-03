package com.chamados.mobile.service

import com.chamados.mobile.dto.LoginDTO
import com.chamados.mobile.model.StatusChamado
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpStatus
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.server.ResponseStatusException
import java.net.http.HttpClient
import java.time.Duration
import java.util.UUID

@Service
class IntegracaoWeb(
  @Value("\${integracao.web.url:}") url: String,
  @Value("\${integracao.mobile.chave:}") chave: String,
) {
  private val configurada = url.isNotBlank() && chave.isNotBlank()
  private val cliente = RestClient.builder()
    .baseUrl(url.trimEnd('/') + "/api/integracoes/mobile")
    .defaultHeader("X-Integracao-Chave", chave)
    .requestFactory(JdkClientHttpRequestFactory(
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
    ).apply { setReadTimeout(Duration.ofSeconds(10)) })
    .build()

  fun autenticar(dados: LoginDTO): Conta? {
    if (!configurada) return null
    try {
      return cliente.post().uri("/login").body(dados).retrieve().body(Conta::class.java)
        ?: throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta de login inválida")
    } catch (erro: RestClientResponseException) {
      when (erro.statusCode.value()) {
        404 -> return null
        401 -> throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos")
        else -> throw indisponivel(erro)
      }
    } catch (erro: RestClientException) {
      throw indisponivel(erro)
    }
  }

  fun catalogo(): Catalogo {
    if (!configurada) throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Integração web não configurada")
    try {
      return cliente.get().uri("/catalogo").retrieve().body(Catalogo::class.java)
        ?: throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Catálogo inválido")
    } catch (erro: RestClientException) {
      throw indisponivel(erro)
    }
  }

  fun listarMensagens(id: UUID): List<Mensagem> = consultarAtendimento {
    cliente.get().uri("/chamados/{id}/mensagens", id).retrieve()
      .body(object : ParameterizedTypeReference<List<Mensagem>>() {})
  }

  fun enviarMensagem(id: UUID, texto: String): Mensagem = consultarAtendimento {
    cliente.post().uri("/chamados/{id}/mensagens", id).body(mapOf("texto" to texto))
      .retrieve().body(Mensagem::class.java)
  }

  fun listarSituacoes(ids: List<UUID>): List<Situacao> = consultarAtendimento {
    cliente.post().uri("/chamados/situacoes").body(mapOf("ids" to ids)).retrieve()
      .body(object : ParameterizedTypeReference<List<Situacao>>() {})
  }

  fun avaliar(id: UUID, avaliacao: Avaliacao): Situacao = consultarAtendimento {
    cliente.post().uri("/chamados/{id}/avaliacao", id).body(avaliacao)
      .retrieve().body(Situacao::class.java)
  }

  private fun <T : Any> consultarAtendimento(requisicao: () -> T?): T {
    if (!configurada) throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Integração web não configurada")
    try {
      return requisicao() ?: throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta do atendimento inválida")
    } catch (erro: RestClientResponseException) {
      if (erro.statusCode.value() == 404) {
        throw ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado indisponível no painel web")
      }
      if (erro.statusCode.value() == 409) {
        throw ResponseStatusException(HttpStatus.CONFLICT, "A avaliação não está mais disponível para este chamado")
      }
      throw indisponivel(erro)
    } catch (erro: RestClientException) {
      throw indisponivel(erro)
    }
  }

  private fun indisponivel(erro: RestClientException) =
    ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Integração web indisponível", erro)

  data class Conta(val id: Long, val nome: String)
  data class Opcao(val id: Long, val nome: String)
  data class Catalogo(val categorias: List<Opcao>, val equipes: List<Opcao>)
  data class Mensagem(val id: Long, val autor: String, val texto: String, val enviadoEm: String, val solicitante: Boolean)
  data class Avaliacao(val nota: Int, val comentario: String? = null)
  data class EntradaAtendente(val nome: String, val data: String)
  data class Situacao(
    val id: UUID, val status: String, val avaliacao: Avaliacao?, val entradaAtendente: EntradaAtendente?,
  ) {
    fun statusMobile() = if (status == "EM_ANDAMENTO") StatusChamado.EM_ATENDIMENTO else StatusChamado.valueOf(status)
  }
}
