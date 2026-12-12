package ru.nexus.security;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
  static final String[] PUBLIC_ROUTES = {
    "/api/v1/health", "/api/v1/auth/register", "/api/v1/auth/login"
  };

  @Bean
  BCryptPasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  SecurityFilterChain chain(
    HttpSecurity h,
    ru.nexus.service.SessionService service
  ) throws Exception {
    return h
      .csrf(c -> c.disable())
      .sessionManagement(s ->
        s.sessionCreationPolicy(
          org.springframework.security.config.http.SessionCreationPolicy.STATELESS
        )
      )
      .addFilterBefore(
        new SessionFilter(service),
        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class
      )
      .authorizeHttpRequests(a ->
        a
          .requestMatchers(PUBLIC_ROUTES)
          .permitAll()
          .requestMatchers(
            org.springframework.http.HttpMethod.GET,
            "/api/v1/avatars/*",
            "/api/v1/photos/*"
          )
          .permitAll()
          .requestMatchers("/api/**")
          .authenticated()
          .anyRequest()
          .permitAll()
      )
      .exceptionHandling(e ->
        e.authenticationEntryPoint((request, response, ex) -> {
          response.setStatus(401);
          response.setContentType("application/json");
          response
            .getWriter()
            .write("{\"status\":401,\"message\":\"Authentication required\"}");
        })
      )
      .build();
  }
}
