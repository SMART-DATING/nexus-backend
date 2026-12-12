package ru.nexus.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.*;
import ru.nexus.service.ContextService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ContextController {
  private final ContextService contexts;

  @GetMapping("/contexts/me")
  public Object myContexts(
    @AuthenticationPrincipal Long viewer
  ) {
    return contexts.mine(viewer);
  }

  @PostMapping("/contexts/me")
  @ResponseStatus(HttpStatus.CREATED)
  public Object createContext(
    @AuthenticationPrincipal Long viewer,
    @Valid @RequestBody Context context
  ) {
    return contexts.save(
      viewer,
      null,
      context.title(),
      context.content()
    );
  }

  @PutMapping("/contexts/me/{id}")
  public Object updateContext(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id,
    @Valid @RequestBody Context context
  ) {
    return contexts.save(viewer, id, context.title(), context.content());
  }

  @DeleteMapping("/contexts/me/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteContext(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id
  ) {
    contexts.delete(viewer, id);
  }
}
