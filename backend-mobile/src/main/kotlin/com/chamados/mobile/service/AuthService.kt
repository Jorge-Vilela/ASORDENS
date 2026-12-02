package com.chamados.mobile.service

import com.chamados.mobile.dto.LoginDTO
import com.chamados.mobile.dto.LoginResponseDTO
import com.chamados.mobile.repository.UsuarioRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(private val usuarioRepository: UsuarioRepository,
                  private val passwordEncoder: PasswordEncoder,
                  private val jwtService: JwtService
) {
  fun login(dados: LoginDTO): LoginResponseDTO {
    val usuario = usuarioRepository.findByEmail(dados.email)
      ?: throw NoSuchElementException("Usuário não encontrado")
    if (!usuario.ativo) {
      throw IllegalStateException("Esta conta está desativada.")
    }
    if (!passwordEncoder.matches(dados.senha, usuario.senhaHash)) {
      throw IllegalArgumentException("E-mail ou senha incorretos")
    }
    val token = jwtService.generateToken(usuario.email)
      return LoginResponseDTO(
        tipoUsuario = usuario.tipoUsuario.name,
        token = token,
        nome = usuario.nome,
      )
  }
}

