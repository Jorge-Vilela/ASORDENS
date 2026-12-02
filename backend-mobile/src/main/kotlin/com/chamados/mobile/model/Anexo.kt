package com.chamados.mobile.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "anexos")
class Anexo(
  @Id @GeneratedValue(strategy = GenerationType.UUID)

    val id: UUID? = null,

  @ManyToOne(fetch =FetchType.LAZY)
  @JoinColumn(name = "chamado_id", nullable = false)
    val chamado: Chamado,

    val nomeArquivo: String,

    val tipoArquivo: String,

    val caminhoArquivo: String,

    val tamanhoBytes: Long,

    val dataEnvio: LocalDateTime = LocalDateTime.now(),
)
