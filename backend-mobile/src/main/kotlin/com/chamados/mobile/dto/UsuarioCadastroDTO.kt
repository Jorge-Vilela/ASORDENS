package com.chamados.mobile.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

data class UsuarioCadastroDTO(
    @field:NotBlank(message = "O nome é obrigatório")
    val nome: String,

    @field:NotBlank(message = "O email é obrigatório")
    val email: String,

    @field:NotBlank(message = "A senha é obrigatória" )
    @field:Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
    val senha: String,
    val filialId: UUID
)