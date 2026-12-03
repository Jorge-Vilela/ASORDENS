package com.chamados.mobile.controller

import com.chamados.mobile.model.Chamado
import com.chamados.mobile.repository.ChamadoRepository
import com.chamados.mobile.repository.UsuarioRepository
import com.chamados.mobile.service.IntegracaoWeb
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/chamados/{id}")
class AtendimentoChamadoController(
  private val chamados: ChamadoRepository,
  private val usuarios: UsuarioRepository,
  private val integracao: IntegracaoWeb,
) {
  @GetMapping("/mensagens")
  fun listar(@PathVariable id: UUID, principal: Principal): List<IntegracaoWeb.Mensagem> {
    exigirExportado(buscarDoSolicitante(id, principal.name))
    return integracao.listarMensagens(id)
  }

  @PostMapping("/mensagens")
  fun enviar(@PathVariable id: UUID, principal: Principal, @Valid @RequestBody dados: NovaMensagem): IntegracaoWeb.Mensagem {
    exigirExportado(buscarDoSolicitante(id, principal.name))
    return integracao.enviarMensagem(id, dados.texto.trim())
  }

  @GetMapping("/situacao")
  fun situacao(@PathVariable id: UUID, principal: Principal): SituacaoMobile {
    val chamado = buscarDoSolicitante(id, principal.name)
    if (chamado.exportadoEm == null) return SituacaoMobile(chamado.status.name, null, false)
    val situacao = integracao.listarSituacoes(listOf(id)).singleOrNull()
      ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado indisponível no painel web")
    return SituacaoMobile(situacao.statusMobile().name, situacao.avaliacao, true)
  }

  @PostMapping("/avaliacao")
  fun avaliar(@PathVariable id: UUID, principal: Principal, @Valid @RequestBody dados: NovaAvaliacao): SituacaoMobile {
    exigirExportado(buscarDoSolicitante(id, principal.name))
    val situacao = integracao.avaliar(id, IntegracaoWeb.Avaliacao(dados.nota, dados.comentario?.trim()))
    return SituacaoMobile(situacao.statusMobile().name, situacao.avaliacao, true)
  }

  private fun buscarDoSolicitante(id: UUID, email: String): Chamado {
    val usuario = usuarios.findByEmail(email)
    if (usuario == null || !usuario.ativo) throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
    val chamado = chamados.findById(id).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
    if (chamado.usuarioId != usuario.id) throw ResponseStatusException(HttpStatus.FORBIDDEN)
    return chamado
  }

  private fun exigirExportado(chamado: Chamado) {
    if (chamado.exportadoEm == null) throw ResponseStatusException(HttpStatus.CONFLICT, "Chamado aguardando envio ao painel")
  }

  @ExceptionHandler(ResponseStatusException::class)
  fun erro(excecao: ResponseStatusException): ResponseEntity<Map<String, String>> =
    ResponseEntity.status(excecao.statusCode).body(mapOf("erro" to (excecao.reason ?: "Atendimento indisponível")))

  data class NovaMensagem(@field:NotBlank @field:Size(max = 2000) val texto: String)
  data class NovaAvaliacao(@field:Min(1) @field:Max(5) val nota: Int, @field:Size(max = 500) val comentario: String?)
  data class SituacaoMobile(val status: String, val avaliacao: IntegracaoWeb.Avaliacao?, val sincronizado: Boolean)
}
