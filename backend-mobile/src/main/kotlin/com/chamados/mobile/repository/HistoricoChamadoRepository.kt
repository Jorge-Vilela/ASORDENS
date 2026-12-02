package com.chamados.mobile.repository

import com.chamados.mobile.model.HistoricoChamado
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface HistoricoChamadoRepository: JpaRepository<HistoricoChamado, UUID> {
  fun findByChamado_Id(chamadoId: UUID): List <HistoricoChamado>
  fun findByUsuarioResponsavel_Id(usuarioId: UUID): List<HistoricoChamado>
}
