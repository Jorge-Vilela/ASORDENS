package com.chamados.mobile.controller

import com.chamados.mobile.model.HistoricoChamado
import com.chamados.mobile.model.TipoUsuario
import com.chamados.mobile.repository.ChamadoRepository
import com.chamados.mobile.repository.HistoricoChamadoRepository
import com.chamados.mobile.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.*

@RestController
@RequestMapping("/api/chamados")
class HistoricoChamadoController (
  private val historicoRepository: HistoricoChamadoRepository,
  private val usuarioRepository: UsuarioRepository,
  private val chamadoRepository: ChamadoRepository
) {
  @GetMapping("/{chamadoId}/historico")
  fun listarHistorico(@PathVariable chamadoId: UUID): ResponseEntity<List<HistoricoChamado>> {
    val email = SecurityContextHolder.getContext().authentication?.name
      ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado")
    val usuario = usuarioRepository.findByEmail(email)
    ?:throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado.")
    val chamado = chamadoRepository.findById(chamadoId).orElseThrow{
      ResponseStatusException(HttpStatus.NOT_FOUND,"Chamado não encontrado.")
    }
    if (chamado.usuarioId != usuario.id && usuario.tipoUsuario != TipoUsuario.TECNICO
      && usuario.tipoUsuario != TipoUsuario.ADMINISTRADOR) {
      throw ResponseStatusException(HttpStatus.FORBIDDEN)
    }

    val historico = historicoRepository.findByChamado_Id(chamadoId)
    return ResponseEntity.ok(historico)
  }
}
