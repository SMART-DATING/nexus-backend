package ru.nexus.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.*;
import ru.nexus.service.AuthService;
import ru.nexus.service.SessionService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController {
  private final AuthService auth;
  private final SessionService sessions;

  @PostMapping("/auth/register")
  @ResponseStatus(HttpStatus.CREATED)
  public Object register(@Valid @RequestBody Credentials c) {
    return auth.register(c);
  }

  @PostMapping("/auth/login")
  public Object login(@Valid @RequestBody Credentials c) {
    return auth.login(c);
  }

  @PostMapping("/auth/logout")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void logout(
    @AuthenticationPrincipal Long viewer,
    @RequestHeader("Authorization") String header
  ) {
    sessions.logout(viewer, header);
  }
}
