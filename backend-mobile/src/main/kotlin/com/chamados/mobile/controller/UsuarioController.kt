package com.chamados.mobile.controller

import com.chamados.mobile.dto.UsuarioCadastroAdministrativoDTO
import com.chamados.mobile.dto.UsuarioCadastroDTO
import com.chamados.mobile.dto.UsuarioResponseDTO
import com.chamados.mobile.service.UsuarioService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/usuarios")
class UsuarioController (
  private val usuarioService: UsuarioService
) {
  @PostMapping
  fun cadastrar(
    @Valid @RequestBody dados: UsuarioCadastroDTO
  ): ResponseEntity<UsuarioResponseDTO> {
    val usuario = usuarioService.cadastrar(dados)
    return ResponseEntity.status(HttpStatus.CREATED).body(usuario)
  }
  @PostMapping("/administrativo")
  fun cadastrarAdministrativo(
    @Valid @RequestBody dados: UsuarioCadastroAdministrativoDTO
  ): ResponseEntity<UsuarioResponseDTO> {
    val usuario = usuarioService.cadastrarAdministrativo(dados)
    return ResponseEntity.status(HttpStatus.CREATED).body(usuario)
  }
  @GetMapping("/{id}")
  fun buscarPorId(@PathVariable id: java.util.UUID): ResponseEntity<UsuarioResponseDTO> {
    val usuario = usuarioService.buscarPorId(id)
    return ResponseEntity.ok(usuario)
  }
}
