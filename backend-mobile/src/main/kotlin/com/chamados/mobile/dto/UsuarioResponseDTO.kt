package com.chamados.mobile.dto

import java.time.LocalDateTime
import java.util.*

data class UsuarioResponseDTO(
  val id: UUID,
  val nome: String,
  val email: String,
  val filialId: UUID,
  val tipoUsuario: String,
  val ativo: Boolean,
  val dataCriacao: LocalDateTime
)
