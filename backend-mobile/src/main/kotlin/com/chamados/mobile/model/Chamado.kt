package com.chamados.mobile.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

enum class Prioridade {
    BAIXA,
    MEDIA,
    ALTA,
    CRITICA
}

enum class StatusChamado {
    ABERTO,
    EM_ATENDIMENTO,
    AGUARDANDO_USUARIO,
    RESOLVIDO,
    FECHADO
}

@Entity
@Table(name = "chamados")
 class Chamado(
    @Id
  val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val titulo: String,

    @Column(nullable = false)
    val descricao: String,

    @Column(nullable = false)
    val categoria: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val prioridade: Prioridade,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: StatusChamado = StatusChamado.ABERTO,

    @Column(name = "usuario_id", nullable = false)
    val usuarioId: UUID,

    @Column(name = "filial_id", nullable = false)
    val filialId: UUID,

    @Column(name = "tecnico_id")
    val tecnicoId: UUID? = null,

    @Column(name = "data_criacao", nullable = false)
    val dataCriacao: LocalDateTime = LocalDateTime. now(),

    @Column(name = "data_atualizacao", nullable = false)
    val dataAtualizacao: LocalDateTime = LocalDateTime. now(),

    @Column(updatable = false)
    val exportadoEm: LocalDateTime? = null,

    val equipeWebId: Long? = null,

)
