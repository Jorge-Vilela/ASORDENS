package com.chamados.mobile.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfig(private val jwtAuthenticationFilter: JwtAuthenticationFilter)
{

  @Bean
  fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
    http
      .csrf {it.disable()}
      .cors {  }
      .sessionManagement {
      it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
      }
      .exceptionHandling {
        it.authenticationEntryPoint (HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
      }
      .authorizeHttpRequests { it.requestMatchers(HttpMethod.POST, "/api/auth/login","/api/usuarios").permitAll()
      it.anyRequest().authenticated()}
      .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
      .httpBasic { it.disable() }
      .formLogin { it.disable() }
    return http.build()
  }
  @Bean
  fun passwordEncoder(): PasswordEncoder {return BCryptPasswordEncoder()}
  @Bean fun corsConfigurationSource(): CorsConfigurationSource {
    val configuration = CorsConfiguration()
    configuration.allowedOrigins = listOf(
    "https://localhost",
    "http://localhost:5173"
  )
    configuration.allowedMethods = listOf("GET", "POST", "PUT","PATCH", "DELETE", "OPTIONS")
    configuration.allowedHeaders = listOf("Authorization", "Content-Type", "Accept")
    configuration.exposedHeaders = listOf( "Content-Disposition")
    configuration.allowCredentials = false
    val source = UrlBasedCorsConfigurationSource()
    source.registerCorsConfiguration("/**",configuration)
    return source
  }
}
