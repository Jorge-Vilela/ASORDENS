package com.chamados.mobile.service

import com.chamados.mobile.dto.UsuarioCadastroAdministrativoDTO
import com.chamados.mobile.dto.UsuarioCadastroDTO
import com.chamados.mobile.dto.UsuarioResponseDTO
import com.chamados.mobile.model.TipoUsuario
import com.chamados.mobile.model.Usuario
import com.chamados.mobile.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class UsuarioService(
  private val usuarioRepository: UsuarioRepository,
  private val passwordEncoder: PasswordEncoder
) {
  fun cadastrar(dados: UsuarioCadastroDTO): UsuarioResponseDTO {
    if
      (usuarioRepository.existsByEmail(dados.email)) {
      throw IllegalArgumentException("Este e-mail já está cadastrado")
    }
    val usuario = Usuario(
      nome = dados.nome,
      email = dados.email,
      senhaHash = passwordEncoder.encode(dados.senha).toString(),
      filialId = dados.filialId,
      tipoUsuario = TipoUsuario.FUNCIONARIO
    )
    val usuarioSalvo = usuarioRepository.save(usuario)

    return usuarioSalvo.toResponseDTO()
  }

  fun cadastrarAdministrativo(dados: UsuarioCadastroAdministrativoDTO): UsuarioResponseDTO {
    val email = SecurityContextHolder.getContext().authentication?.name
      ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado.")
    val administrador = usuarioRepository.findByEmail(email) ?: throw ResponseStatusException(
      HttpStatus.NOT_FOUND,
      "Usuário não encontrado."
    )
    if (administrador.tipoUsuario != TipoUsuario.ADMINISTRADOR) {
      throw ResponseStatusException(
        HttpStatus.FORBIDDEN,
        "Apenas administradores podem cadastrar usuários administrativos."
      )
    }
    if (dados.tipoUsuario == TipoUsuario.FUNCIONARIO) {
      throw ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Esta rota permite cadastrar apenas técnicos ou administradores."
      )
    }
    if
      (usuarioRepository.existsByEmail(dados.email)) {
      throw ResponseStatusException(HttpStatus.CONFLICT,"Este e-mail já está cadastrado")
    }
    val usuario = Usuario(
      nome = dados.nome,
      email = dados.email,
      senhaHash = passwordEncoder.encode(dados.senha).toString(),
      filialId = dados.filialId,
      tipoUsuario = dados.tipoUsuario
    )
    val usuarioSalvo = usuarioRepository.save(usuario)

    return usuarioSalvo.toResponseDTO()
  }


  fun buscarPorId(id: java.util.UUID): UsuarioResponseDTO{
    val usuario = usuarioRepository.findById(id).orElseThrow{
      NoSuchElementException("Usuário não encontrado. ")
    }
    return usuario.toResponseDTO()
  }
  private fun Usuario.toResponseDTO() = UsuarioResponseDTO (
    id = id,
    nome = nome,
    email = email,
    filialId = filialId,
    tipoUsuario = tipoUsuario.name,
    ativo = ativo,
    dataCriacao = dataCriacao


  )
}
