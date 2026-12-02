package com.chamados.mobile.dto

import com.chamados.mobile.model.TipoUsuario
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.*

data class UsuarioCadastroAdministrativoDTO (
  @field:NotBlank(message= "O nome é obrigatório")
  var nome: String,

  @field:NotBlank(message= "O email é obrigatório")
  @field:Email(message = "Email inválido")
  var email: String,

  @field:NotBlank(message = "A senha é obrigatória")
  @field:Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
  var senha: String,
  val filialId : UUID,
  val tipoUsuario: TipoUsuario
)
