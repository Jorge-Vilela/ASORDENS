package com.chamados.mobile.controller

import com.chamados.mobile.model.Anexo
import com.chamados.mobile.service.AnexoService
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.util.*

@RestController
@RequestMapping("/api/chamados")
class AnexoController (private val  anexoService: AnexoService
) {
  @GetMapping("/{chamadoId}/anexos")
  fun listarAnexos(@PathVariable chamadoId: UUID): ResponseEntity<List<Anexo>> {
    val anexos = anexoService.listarAnexos(chamadoId)
    return ResponseEntity.ok(anexos)
  }
  @PostMapping ("/{chamadoId}/anexos")
  fun enviarAnexos(
    @PathVariable chamadoId: UUID,
    @RequestParam ("arquivos")arquivos: List<MultipartFile>): ResponseEntity<List<Anexo>> {
    val anexosSalvos = arquivos.map {
      arquivo ->
      anexoService.salvar(chamadoId, arquivo)
    }
    return ResponseEntity.status(201).body(anexosSalvos)
  }
  @GetMapping("/anexos/{anexoId}/download")
  fun baixarAnexo(@PathVariable anexoId: UUID): ResponseEntity<ByteArray> {
    val (anexo,conteudo) = anexoService.buscarArquivo(anexoId)
    return ResponseEntity.ok().contentType(MediaType.parseMediaType(anexo.tipoArquivo)).header(
      HttpHeaders.CONTENT_DISPOSITION,
      "attachment; filename=\"${anexo.nomeArquivo}\""
    )
      .body(conteudo)
  }
}

