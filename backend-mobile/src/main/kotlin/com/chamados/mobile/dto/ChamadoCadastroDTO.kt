package com.chamados.mobile.dto

import com.chamados.mobile.model.Prioridade
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size


data class ChamadoCadastroDTO(
  @field:NotBlank(message = "O títilo é obrigatório")
  @field:Size(max = 100, message = "O título deve ter no máximo 100 caracteres")
  val titulo: String,

  @field:NotBlank(message = "A descrição é obrigatória ")
  val descricao: String,

  @field:NotBlank(message = "A categoria é obrigatória")
  val categoria: String,

  @field:NotNull(message = "A prioridade é obrigatória")
  val prioridade: Prioridade,
  val equipeWebId: Long? = null,
)
