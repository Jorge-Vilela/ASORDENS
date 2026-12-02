package com.chamados.mobile.dto

import com.chamados.mobile.model.Prioridade

import jakarta.validation.constraints.Size

data class ChamadoAtualizacaoDTO(
  @field:Size(max  = 100, message = "O título deve ter no máximo 100 cracteres")
  val titulo: String? = null,

  val descricao: String? = null,

  val categoria: String? = null,

  val prioridade: Prioridade? = null,
)
