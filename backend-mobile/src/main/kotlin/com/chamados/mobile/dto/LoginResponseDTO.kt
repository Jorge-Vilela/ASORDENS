package com.chamados.mobile.dto

data class LoginResponseDTO(
  val tipoUsuario: String,
  val token: String,
  val nome: String,
)
