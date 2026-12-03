package com.chamados.mobile.service

import com.chamados.mobile.repository.ChamadoRepository
import com.chamados.mobile.repository.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import java.net.http.HttpClient
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId

@Configuration
@EnableScheduling
class ExportacaoChamadosConfig

@Service
class ExportacaoChamadosService(
  private val chamados: ChamadoRepository,
  private val usuarios: UsuarioRepository,
  @Value("\${integracao.mobile.chave:}") private val chave: String,
  @Value("\${integracao.web.url:}") private val urlWeb: String,
  @Value("\${integracao.mobile.fuso:}") fuso: String,
) {
  private val logger = LoggerFactory.getLogger(javaClass)
  private val zona = if (fuso.isBlank()) ZoneId.systemDefault() else ZoneId.of(fuso)
  private val cliente = RestClient.builder()
    .requestFactory(JdkClientHttpRequestFactory(
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
    ).apply { setReadTimeout(Duration.ofSeconds(10)) })
    .build()

  @Scheduled(fixedDelay = 30000)
  fun exportarPendentes() {
    if (chave.isBlank() || urlWeb.isBlank()) return

    for (chamado in chamados.findByExportadoEmIsNull()) {
      val usuario = usuarios.findById(chamado.usuarioId).orElse(null)
      if (usuario == null) {
        logger.warn("Chamado {} sem solicitante no mobile", chamado.id)
        continue
      }

      try {
        cliente.post()
          .uri(urlWeb.trimEnd('/') + "/api/integracoes/mobile/chamados")
          .header("X-Integracao-Chave", chave)
          .contentType(MediaType.APPLICATION_JSON)
          .body(mapOf(
            "id" to chamado.id.toString(),
            "titulo" to chamado.titulo,
            "descricao" to chamado.descricao,
            "categoria" to chamado.categoria,
            "emailSolicitante" to usuario.email,
            "usuarioWebId" to usuario.usuarioWebId,
            "equipeId" to chamado.equipeWebId,
            "prioridade" to chamado.prioridade.name,
            "status" to chamado.status.name,
            "dataCriacao" to chamado.dataCriacao.atZone(zona).toOffsetDateTime().toString(),
            "dataAtualizacao" to chamado.dataAtualizacao.atZone(zona).toOffsetDateTime().toString(),
          ))
          .retrieve()
          .toBodilessEntity()
        chamados.marcarExportado(chamado.id, LocalDateTime.now(zona))
      } catch (erro: RestClientResponseException) {
        logger.warn("API web respondeu {} ao exportar chamado {}", erro.statusCode, chamado.id)
        if (erro.statusCode.value() != 422 && erro.statusCode.value() != 400) return
      } catch (erro: ResourceAccessException) {
        logger.warn("API web indisponível ao exportar chamado {}", chamado.id)
        return
      }
    }
  }
}
