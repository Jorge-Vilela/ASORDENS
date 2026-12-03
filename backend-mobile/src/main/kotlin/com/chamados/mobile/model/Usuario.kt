package com.chamados.mobile.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

enum class TipoUsuario{
    FUNCIONARIO,
    TECNICO,
    ADMINISTRADOR
}
@Entity
@Table(name = "usuarios")
class Usuario (
  @Id
  val id: UUID = UUID.randomUUID(),

  @Column(nullable = false)
  val nome: String,

  @Column(nullable = false, unique = true)
  val email: String,

  @Column(name = "senha_hash", nullable = false)
    val senhaHash: String,

  @Column(name = "filial_id", nullable = false)
  val filialId: UUID,

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_usuario", nullable = false)
  val tipoUsuario: TipoUsuario = TipoUsuario.FUNCIONARIO,

  @Column(nullable = false)
  val ativo: Boolean = true,

  @Column(name = "data_criacao", nullable = false)
  val dataCriacao: LocalDateTime = LocalDateTime.now(),

  @Column(unique = true)
  var usuarioWebId: Long? = null,

)
