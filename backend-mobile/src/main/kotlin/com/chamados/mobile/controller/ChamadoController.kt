package com.chamados.mobile.controller

import com.chamados.mobile.dto.ChamadoAtualizacaoDTO
import com.chamados.mobile.dto.ChamadoCadastroDTO
import com.chamados.mobile.dto.ChamadoResponseDTO
import com.chamados.mobile.dto.ChamadosStatusAtualizacaoDTO
import com.chamados.mobile.model.Chamado
import com.chamados.mobile.repository.UsuarioRepository
import com.chamados.mobile.service.ChamadoService
import com.chamados.mobile.service.IntegracaoWeb
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.security.Principal
import java.util.*

@RestController
@RequestMapping("/api/chamados")
class ChamadoController (
  private val chamadoService: ChamadoService,
  private val integracao: IntegracaoWeb,
  private val usuarios: UsuarioRepository,
){
  @PostMapping
  fun cadastrar(
    @Valid @RequestBody dados: ChamadoCadastroDTO
  ): ResponseEntity<Chamado> {
    val chamado = chamadoService.cadastrar(dados)
    return ResponseEntity.status(HttpStatus.CREATED).body(chamado)
  }
  @GetMapping
  fun listarMeusChamados(principal: Principal):
    ResponseEntity<List<ChamadoResponseDTO>> {
    val chamados  =
      chamadoService.listarMeusChamados()
    val exportados = chamados.filter { it.exportadoEm != null }.map { it.id }
    val situacoes = try {
      exportados.chunked(100).flatMap(integracao::listarSituacoes).associateBy { it.id }
    } catch (_: ResponseStatusException) {
      emptyMap()
    }
    val usuarioId = usuarios.findByEmail(principal.name)?.id
    return ResponseEntity.ok(chamados.map { chamado ->
      val situacao = situacoes[chamado.id]
      ChamadoResponseDTO.de(
        chamado, situacao?.statusMobile() ?: chamado.status,
        situacao?.entradaAtendente?.takeIf { chamado.usuarioId == usuarioId },
      )
    })
  }
  @PutMapping("/{id}")
  fun atualizar (
    @PathVariable id: UUID,
    @Valid @RequestBody dados: ChamadoAtualizacaoDTO
  ): ResponseEntity<Chamado> {
    val chamado = chamadoService.atualizar(id, dados)
    return ResponseEntity.ok(chamado)
  }
  @PatchMapping("/{chamadoId}/status")
  fun atualizarStatus(
    @PathVariable chamadoId: UUID,
    @RequestBody dados: ChamadosStatusAtualizacaoDTO
  ): ResponseEntity<Chamado> {
    val chamadoAtualizado = chamadoService.atualizarStatus(chamadoId, dados)
    return ResponseEntity.ok(chamadoAtualizado)
  }
}
