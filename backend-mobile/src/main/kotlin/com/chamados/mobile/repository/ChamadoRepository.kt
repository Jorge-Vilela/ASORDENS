package com.chamados.mobile.repository

import com.chamados.mobile.model.Chamado
import com.chamados.mobile.model.StatusChamado
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface ChamadoRepository : JpaRepository<Chamado, UUID> {
  fun findByUsuarioId(usuarioId:UUID):List<Chamado>

  fun findByFilialId(filialId:UUID):List<Chamado>

  fun findByStatus(status: StatusChamado):List<Chamado>
}
