package com.chamados.mobile.config

import com.chamados.mobile.service.JwtService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(private val  jwtService: JwtService) : OncePerRequestFilter() {
  override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
    val authorizationHeader = request.getHeader("Authorization")

    if (authorizationHeader == null ||! authorizationHeader.startsWith("Bearer ")) {
      filterChain.doFilter(request, response)
      return
    }
    val token = authorizationHeader.substring(7)
    try {
      if (
        jwtService.isTokenValid(token)) {
        val email = jwtService.extractEmail(token)
        val userDetails = User.withUsername(email)
          .password("")
          .authorities(emptyList())
          .build()
        val authentication = UsernamePasswordAuthenticationToken(userDetails, null, userDetails.authorities)
        authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
        SecurityContextHolder.getContext().authentication = authentication
        }
      } catch (exception:Exception) {
      SecurityContextHolder.clearContext()
    }
    filterChain.doFilter(request, response)
    }
}
