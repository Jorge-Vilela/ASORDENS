package com.chamados.mobile.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler{
  @ExceptionHandler(RecursoNaoEncontradoException::class)
  fun  tratarRecursoNaoEncontrado(exception:
  RecursoNaoEncontradoException): ResponseEntity<String>{
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.message)
  }
  @ExceptionHandler (MethodArgumentNotValidException::class)
  fun tratarDadosInvalidos(exception: MethodArgumentNotValidException): ResponseEntity<String>{
    val mensagem = exception.bindingResult.fieldErrors.joinToString ( "; " ) { erro -> erro.defaultMessage ?: "Campo inválido"
    }
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mensagem)
  }

}
