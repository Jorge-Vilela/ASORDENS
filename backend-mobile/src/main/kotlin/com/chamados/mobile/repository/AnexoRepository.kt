package com.chamados.mobile.repository

import com.chamados.mobile.model.Anexo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface AnexoRepository : JpaRepository<Anexo, UUID> {
  fun findByChamado_Id(chamadoId: UUID): List<Anexo>
}
