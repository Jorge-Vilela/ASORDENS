package com.chamados.mobile.service

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.util.*

@Service
class JwtService(
  @Value("\${app.jwt.secret}") private val secret: String,
) {
  private val key by lazy {
    require(secret.toByteArray(StandardCharsets.UTF_8).size >= 32) { "A chave JWT precisa ter pelo menos 32 caracteres" }

    Keys.hmacShaKeyFor(secret.toByteArray(StandardCharsets.UTF_8))
  }
  private val expirationTime = 86400000L
  fun generateToken(email: String): String {
        val now = Date()
        val expiration = Date(now.time + expirationTime)
        return Jwts.builder()
          .subject(email)
          .issuedAt(now)
          .expiration(expiration)
          .signWith(key)
          .compact()
  }
  fun extractEmail(token: String): String {
        return Jwts.parser()
          .verifyWith(key)
          .build()
          .parseSignedClaims(token)
          .payload
          .subject
  }
  fun isTokenValid(token: String): Boolean {
        return try {
          extractEmail(token)
          true
        }
        catch (exception: Exception) {
          false
        }
  }
}
