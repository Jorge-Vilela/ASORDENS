package com.chamados.mobile.controller

import com.chamados.mobile.dto.ChamadoAtualizacaoDTO
import com.chamados.mobile.dto.ChamadoCadastroDTO
import com.chamados.mobile.dto.ChamadosStatusAtualizacaoDTO
import com.chamados.mobile.model.Chamado
import com.chamados.mobile.service.ChamadoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/chamados")
class ChamadoController (
  private val chamadoService: ChamadoService
){
  @PostMapping
  fun cadastrar(
    @Valid @RequestBody dados: ChamadoCadastroDTO
  ): ResponseEntity<Chamado> {
    val chamado = chamadoService.cadastrar(dados)
    return ResponseEntity.status(HttpStatus.CREATED).body(chamado)
  }
  @GetMapping
  fun listarMeusChamados ():
    ResponseEntity<List<Chamado>> {
    val chamados  =
      chamadoService.listarMeusChamados()
    return ResponseEntity.ok(chamados)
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
