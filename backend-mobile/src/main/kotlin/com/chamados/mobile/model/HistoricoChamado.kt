package com.chamados.mobile.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name ="historico_chamados")
class HistoricoChamado(
  @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "chamado_id", nullable = false)
    val chamado: Chamado,

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "usuario_responsavel_id", nullable = false)
    val usuarioResponsavel: Usuario,

    val descricao: String,

  @Enumerated(EnumType.STRING)
    val statusAnterior: StatusChamado? = null,

  @Enumerated(EnumType.STRING)
    val novoStatus: StatusChamado? = null,

    val dataAlteracoes: LocalDateTime = LocalDateTime.now(),
)
