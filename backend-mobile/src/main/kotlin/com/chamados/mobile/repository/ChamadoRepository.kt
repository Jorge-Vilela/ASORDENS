package com.chamados.mobile.repository

import com.chamados.mobile.model.Chamado
import com.chamados.mobile.model.StatusChamado
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

interface ChamadoRepository : JpaRepository<Chamado, UUID> {
  fun findByUsuarioId(usuarioId:UUID):List<Chamado>

  fun findByExportadoEmIsNull(): List<Chamado>

  @Transactional
  @Modifying
  @Query("update Chamado c set c.exportadoEm = :data where c.id = :id")
  fun marcarExportado(@Param("id") id: UUID, @Param("data") data: LocalDateTime)

  fun findByFilialId(filialId:UUID):List<Chamado>

  fun findByStatus(status: StatusChamado):List<Chamado>
}
