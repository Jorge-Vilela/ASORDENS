package com.chamados.mobile.dto

import com.chamados.mobile.model.Prioridade
import com.chamados.mobile.model.StatusChamado
import java.time.LocalDateTime
import java.util.*

data class ChamadoResponseDTO(
  val id: UUID,
  val titulo: String,
  val descricao: String,
  val categoria: String,
  val prioridade: Prioridade,
  val status: StatusChamado,
  val usuarioId: UUID,
  val filialId: UUID,
  val tecnicoId: UUID?,
  val dataCriacao: LocalDateTime,
  val dataAtualizacao: LocalDateTime,

  )
