package com.chamados.mobile.dto

import com.chamados.mobile.model.Prioridade
import com.chamados.mobile.model.Chamado
import com.chamados.mobile.model.StatusChamado
import com.chamados.mobile.service.IntegracaoWeb.EntradaAtendente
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

  val exportadoEm: LocalDateTime?,
  val equipeWebId: Long?,
  val entradaAtendente: EntradaAtendente?,
) {
  companion object {
    fun de(chamado: Chamado, status: StatusChamado, entradaAtendente: EntradaAtendente?) = ChamadoResponseDTO(
      chamado.id, chamado.titulo, chamado.descricao, chamado.categoria, chamado.prioridade,
      status, chamado.usuarioId, chamado.filialId, chamado.tecnicoId, chamado.dataCriacao,
      chamado.dataAtualizacao, chamado.exportadoEm, chamado.equipeWebId, entradaAtendente,
    )
  }
}
