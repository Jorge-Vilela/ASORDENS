package com.chamados.mobile.repository

import com.chamados.mobile.model.Usuario
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UsuarioRepository : JpaRepository<Usuario, UUID> {
  fun findByEmail(email: String): Usuario?
  fun existsByEmail(email: String): Boolean
}
