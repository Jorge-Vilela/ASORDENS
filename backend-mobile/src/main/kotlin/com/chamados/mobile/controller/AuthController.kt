package com.chamados.mobile.controller

import com.chamados.mobile.dto.LoginDTO
import com.chamados.mobile.dto.LoginResponseDTO
import com.chamados.mobile.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController (
  private val authService: AuthService
) {
  @PostMapping("/login")
  fun login(
    @Valid @RequestBody dados: LoginDTO
  ): ResponseEntity<LoginResponseDTO> {
    val resposta = authService.login(dados)
    return ResponseEntity.ok(resposta)
  }
}
