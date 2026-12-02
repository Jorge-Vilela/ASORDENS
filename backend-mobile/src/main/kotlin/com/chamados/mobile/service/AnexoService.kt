package com.chamados.mobile.service

import com.chamados.mobile.model.Anexo
import com.chamados.mobile.model.TipoUsuario
import com.chamados.mobile.repository.AnexoRepository
import com.chamados.mobile.repository.ChamadoRepository
import com.chamados.mobile.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.server.ResponseStatusException
import java.io.ByteArrayInputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.util.*
import javax.imageio.ImageIO

@Service
class AnexoService (
  private val anexoRepository: AnexoRepository,
  private val chamadoRepository: ChamadoRepository,
  private val usuarioRepository: UsuarioRepository
) {
  fun salvar(chamadoId: UUID, arquivo: MultipartFile): Anexo {
    val email = SecurityContextHolder.getContext().authentication?.name
      ?:throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
    val usuario = usuarioRepository.findByEmail(email)
      ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    val chamado = chamadoRepository.findById(chamadoId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
    if (chamado.usuarioId != usuario.id && usuario.tipoUsuario != TipoUsuario.TECNICO
      && usuario.tipoUsuario != TipoUsuario.ADMINISTRADOR) {
      throw ResponseStatusException(HttpStatus.FORBIDDEN)
    }
    if (arquivo.isEmpty){
      throw ResponseStatusException(HttpStatus.BAD_REQUEST,"O arquivo não pode estar vazio")
    }
    val tamanhoMaximo = 5 * 1024 * 1024L
    if (arquivo.size > tamanhoMaximo) {
      throw ResponseStatusException(HttpStatus.BAD_REQUEST,"A imagem não pode ultrapassar 5 MB.")
    }

    val tiposPermitidos = listOf(
      "image/jpeg",
      "image/png",
      "image/webp",
    )
    if (arquivo.contentType !in tiposPermitidos) {
      throw ResponseStatusException(HttpStatus.BAD_REQUEST,"Formato de arquivo não permitido. Envie apenas imagens JPG,PNG ou WEBP")
    }
    if (arquivo.contentType == "image/jpeg" || arquivo.contentType == "image/png") {
      val imagem = ImageIO.read(
        ByteArrayInputStream(arquivo.bytes)
      )
      if (imagem == null){
        throw ResponseStatusException(HttpStatus.BAD_REQUEST,"O arquivo enviado não é uma imagem válida.")
      }
    }

    val nomeOriginal = arquivo.originalFilename ?: "arquivo"
    val nomeSalvo = UUID.randomUUID().toString()
    val diretorio = Paths.get("uploads","anexos")
    Files.createDirectories(diretorio)

    val caminho = diretorio.resolve(nomeSalvo)
    Files.copy(arquivo.inputStream, caminho)

    try {
      val anexo = Anexo(
        chamado = chamado,
        nomeArquivo = nomeOriginal,
        tipoArquivo = arquivo.contentType ?: "application/octet-stream",
        caminhoArquivo = caminho.toString(),
        tamanhoBytes = arquivo.size
      )
      return anexoRepository.save(anexo)
    }
    catch (exception: Exception) {
      Files.deleteIfExists(caminho)
      throw exception
    }
  }
  fun listarAnexos(chamadoId: UUID): List<Anexo> {
    val email = SecurityContextHolder.getContext().authentication?.name
    ?:throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
    val usuario = usuarioRepository.findByEmail(email)
    ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    val chamado = chamadoRepository.findById(chamadoId).orElseThrow{
      ResponseStatusException(HttpStatus.NOT_FOUND)
    }
    if (chamado.usuarioId != usuario.id && usuario.tipoUsuario != TipoUsuario.TECNICO && usuario.tipoUsuario != TipoUsuario.ADMINISTRADOR) {
      throw ResponseStatusException(HttpStatus.FORBIDDEN)
    }
    return anexoRepository.findByChamado_Id(chamadoId)
  }
  fun buscarArquivo(anexoId: UUID): Pair<Anexo, ByteArray> {
    val email = SecurityContextHolder.getContext().authentication?.name
    ?:throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
    val usuario = usuarioRepository.findByEmail(email)
    ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)
    val anexo = anexoRepository.findById(anexoId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
    if (anexo.chamado.usuarioId != usuario.id && usuario.tipoUsuario != TipoUsuario.TECNICO && usuario.tipoUsuario != TipoUsuario.ADMINISTRADOR) {
      throw ResponseStatusException(HttpStatus.FORBIDDEN)
    }
    val caminho = Paths.get(anexo.caminhoArquivo)
    if (!Files.exists(caminho)) {
      throw ResponseStatusException(HttpStatus.NOT_FOUND,"Arquivo não encontrado")
    }
    val conteudo = Files.readAllBytes(caminho)
    return Pair(anexo, conteudo)
  }

}
