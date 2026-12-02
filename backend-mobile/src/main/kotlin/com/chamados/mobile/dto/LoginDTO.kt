package com.chamados.mobile.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginDTO(
  @field:NotBlank(message = "O email é obrigatório")
  @field:Email(message = "Informe um email válido")
  val email: String,
  @field:NotBlank(message = "A senha é obrigtória")
  val senha: String,
)
