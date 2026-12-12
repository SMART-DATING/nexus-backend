package ru.nexus.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import ru.nexus.service.SessionService;

@RequiredArgsConstructor
final class SessionFilter extends OncePerRequestFilter {
  private final SessionService sessions;

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return !path.startsWith("/api/v1/")
        || Set.of(SecurityConfig.PUBLIC_ROUTES).contains(path)
        || ("GET".equals(request.getMethod()) && path.matches("/api/v1/(avatars|photos)/[0-9]+"));
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
      FilterChain chain) throws IOException, ServletException {
    try {
      Long id = sessions.identify(request.getHeader("Authorization"));
      var principal = new UsernamePasswordAuthenticationToken(id, null, List.of());
      SecurityContextHolder.getContext().setAuthentication(principal);
    } catch (ResponseStatusException ex) {
      response.setStatus(401);
      response.setContentType("application/json;charset=UTF-8");
      response.getWriter().write("{\"status\":401,\"message\":\"Войдите в аккаунт\"}");
      return;
    }
    chain.doFilter(request, response);
  }
}
