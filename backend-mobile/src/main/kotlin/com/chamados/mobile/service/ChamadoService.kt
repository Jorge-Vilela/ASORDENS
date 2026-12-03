package com.chamados.mobile.service

import com.chamados.mobile.dto.ChamadoAtualizacaoDTO
import com.chamados.mobile.dto.ChamadoCadastroDTO
import com.chamados.mobile.dto.ChamadosStatusAtualizacaoDTO
import com.chamados.mobile.model.Chamado
import com.chamados.mobile.model.HistoricoChamado
import com.chamados.mobile.model.StatusChamado
import com.chamados.mobile.model.TipoUsuario
import com.chamados.mobile.repository.ChamadoRepository
import com.chamados.mobile.repository.HistoricoChamadoRepository
import com.chamados.mobile.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.*

@Service
class ChamadoService(
  private val historicoRepository: HistoricoChamadoRepository,
  private val chamadoRepository: ChamadoRepository,
  private val usuarioRepository: UsuarioRepository) {
  fun cadastrar(dados: ChamadoCadastroDTO): Chamado {
    val email = SecurityContextHolder.getContext().authentication?.name
      ?:throw IllegalAccessException("Usuário não autentiacado")

    val usuario = usuarioRepository.findByEmail(email)
      ?:throw
      NoSuchElementException("Usuário não encontrado")
    val chamado = Chamado(
      titulo = dados.titulo,
      descricao = dados.descricao,
      categoria = dados.categoria,
      prioridade = dados.prioridade,
      usuarioId = usuario.id,
      filialId = usuario.filialId,
      equipeWebId = dados.equipeWebId,
    )
    val chamadoSalvo = chamadoRepository.save(chamado)
    historicoRepository.save(
      HistoricoChamado(
        chamado = chamadoSalvo,
        usuarioResponsavel = usuario,
        descricao = "Chamado criado",
        novoStatus = chamadoSalvo.status
      )
    )
    return chamadoSalvo
  }
  fun listarMeusChamados(): List<Chamado> {
    val email =
      SecurityContextHolder.getContext().authentication?.name
        ?:throw IllegalStateException ("Usuário não autentiacado")
    val usuario = usuarioRepository.findByEmail(email)
      ?:throw NoSuchElementException ("Usuário não encontrado")

    return if (usuario.tipoUsuario== TipoUsuario.TECNICO || usuario.tipoUsuario == TipoUsuario.ADMINISTRADOR) {
      chamadoRepository.findAll()
    }
    else{
      chamadoRepository.findByUsuarioId(usuario.id)
    }
  }
  fun atualizar (
    chamadoId: UUID,
    dados: ChamadoAtualizacaoDTO
  ): Chamado {
    val email = SecurityContextHolder.getContext().authentication?.name
      ?:throw IllegalStateException("Usuário não autentiacado")
    val usuario = usuarioRepository.findByEmail(email)
      ?: throw NoSuchElementException("Usuário não encontrado")
    val chamado = chamadoRepository.findById(chamadoId).orElseThrow {
      NoSuchElementException("Chamado não encontrado")
    }
    if (chamado.usuarioId != usuario.id) {
      throw IllegalAccessException("Você não pode atualizar este chamado")
    }
    if (chamado.status != StatusChamado.ABERTO && chamado.status != StatusChamado.AGUARDANDO_USUARIO) {
      throw IllegalStateException ("Este chamado não pode ser atualizado neste status")
    }
    val novoStatus = if (chamado.status == StatusChamado.AGUARDANDO_USUARIO) {
      StatusChamado.EM_ATENDIMENTO
    } else {
      chamado.status
    }
    val chamadoAtualizado = Chamado(
      id = chamado.id,
      titulo = dados.titulo ?: chamado.titulo,
      descricao = dados.descricao ?: chamado.descricao,
      categoria = dados.categoria?:chamado.categoria,
      prioridade = dados.prioridade ?: chamado.prioridade,
      status = novoStatus,
      usuarioId = chamado.usuarioId,
      filialId = chamado.filialId,
      tecnicoId = chamado.tecnicoId,
      equipeWebId = chamado.equipeWebId,
      dataCriacao = chamado.dataCriacao,
      dataAtualizacao = java.time.LocalDateTime.now(),
    )
    val chamadoSalvo = chamadoRepository.save(chamadoAtualizado)
    historicoRepository.save(HistoricoChamado(
      chamado = chamadoSalvo,
      usuarioResponsavel = usuario,
      descricao = if (novoStatus != chamado.status) { "Funcionário respondeu. Chamado voltou para EM_ATENDIMENTO"
      } else{ "Chamado atualizado pelo funcionário"},
      statusAnterior = if (novoStatus != chamado.status) chamado.status else null, novoStatus = if (novoStatus != chamado.status) novoStatus else null
    )
    )
    return chamadoSalvo
  }
    fun atualizarStatus(chamadoId: UUID, dados: ChamadosStatusAtualizacaoDTO): Chamado {
      val email = SecurityContextHolder.getContext().authentication?.name
        ?:throw IllegalStateException("Usuário não autentiacado")
      val usuario = usuarioRepository.findByEmail(email)
        ?:throw NoSuchElementException("Usuário não encontrado")
      if (usuario.tipoUsuario != TipoUsuario.TECNICO && usuario.tipoUsuario != TipoUsuario.ADMINISTRADOR) {
        throw ResponseStatusException (HttpStatus.FORBIDDEN,"Apenas técnicos e administradores podem alterar o status.")
      }
      val chamado = chamadoRepository.findById(chamadoId).orElseThrow{
        NoSuchElementException("Chamado não encontrado")
      }
      val statusAnterior = chamado.status
      val statusPermitidos = when (statusAnterior) {
        StatusChamado.ABERTO -> listOf(StatusChamado.EM_ATENDIMENTO)
        StatusChamado.EM_ATENDIMENTO -> listOf(StatusChamado.AGUARDANDO_USUARIO,StatusChamado.RESOLVIDO)
        StatusChamado.AGUARDANDO_USUARIO -> listOf(StatusChamado.EM_ATENDIMENTO)
        StatusChamado.RESOLVIDO -> listOf(StatusChamado.FECHADO)
        StatusChamado.FECHADO -> emptyList()
      }
      if (dados.status !in statusPermitidos) {
        throw ResponseStatusException(HttpStatus.BAD_REQUEST,"Não é permitido alterar o status de $statusAnterior para  ${dados.status}.")
      }
      val chamadoAtualizado = Chamado(
        id = chamado.id,
        titulo = chamado.titulo,
        descricao = chamado.descricao,
        categoria = chamado.categoria,
        prioridade = chamado.prioridade,
        status = dados.status,
        usuarioId = chamado.usuarioId,
        filialId = chamado.filialId,
        tecnicoId = chamado.tecnicoId,
        equipeWebId = chamado.equipeWebId,
        dataCriacao = chamado.dataCriacao,
        dataAtualizacao = java.time.LocalDateTime.now(),
      )

      val chamadoSalvo = chamadoRepository.save(chamadoAtualizado)
      historicoRepository.save(HistoricoChamado(
        chamado = chamadoSalvo,
        usuarioResponsavel = usuario,
        descricao = "Status alterado de $statusAnterior para ${dados.status}",
        statusAnterior = statusAnterior,
        novoStatus = dados.status
      ))
      return chamadoSalvo
    }
}
