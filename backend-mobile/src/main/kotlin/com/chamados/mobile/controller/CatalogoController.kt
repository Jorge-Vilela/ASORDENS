package com.chamados.mobile.controller

import com.chamados.mobile.service.IntegracaoWeb
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class CatalogoController(private val integracao: IntegracaoWeb) {
  @GetMapping("/api/catalogo")
  fun listar() = integracao.catalogo()
}
