package com.chamados.mobile.service

import com.chamados.mobile.dto.LoginDTO
import com.chamados.mobile.dto.LoginResponseDTO
import com.chamados.mobile.model.TipoUsuario
import com.chamados.mobile.model.Usuario
import com.chamados.mobile.repository.UsuarioRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class AuthService(private val usuarioRepository: UsuarioRepository,
                  private val passwordEncoder: PasswordEncoder,
                  private val jwtService: JwtService,
                  private val integracaoWeb: IntegracaoWeb,
) {
  fun login(dados: LoginDTO): LoginResponseDTO {
    val contaLocal = usuarioRepository.findByEmail(dados.email)
    val contaWeb = integracaoWeb.autenticar(dados)
    if (contaWeb != null) {
      return emitirToken(vincular(dados, contaWeb, contaLocal))
    }
    val usuario = contaLocal
      ?: throw NoSuchElementException("Usuário não encontrado")
    if (!usuario.ativo || usuario.usuarioWebId != null) {
      throw IllegalStateException("Esta conta está desativada.")
    }
    if (!passwordEncoder.matches(dados.senha, usuario.senhaHash)) {
      throw IllegalArgumentException("E-mail ou senha incorretos")
    }
    return emitirToken(usuario)
  }

  private fun vincular(dados: LoginDTO, conta: IntegracaoWeb.Conta, existente: Usuario?): Usuario {
    if (existente?.usuarioWebId == conta.id && existente.ativo) return existente
    if (existente != null && (!existente.ativo || existente.tipoUsuario != TipoUsuario.FUNCIONARIO
        || existente.usuarioWebId != null || !passwordEncoder.matches(dados.senha, existente.senhaHash))) {
      throw ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta mobile incompatível com esse e-mail")
    }
    val usuario = existente ?: Usuario(
      nome = conta.nome,
      email = dados.email,
      senhaHash = "",
      filialId = UUID.nameUUIDFromBytes("integracao-web".toByteArray()),
    )
    usuario.usuarioWebId = conta.id
    return try {
      usuarioRepository.saveAndFlush(usuario)
    } catch (erro: DataIntegrityViolationException) {
      usuarioRepository.findByEmail(dados.email)?.takeIf { it.ativo && it.usuarioWebId == conta.id } ?: throw erro
    }
  }

  private fun emitirToken(usuario: Usuario) =
    LoginResponseDTO(
        tipoUsuario = usuario.tipoUsuario.name,
        token = jwtService.generateToken(usuario.email),
        nome = usuario.nome,
      )
}

