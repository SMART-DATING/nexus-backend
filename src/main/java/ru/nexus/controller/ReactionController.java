package ru.nexus.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.service.ReactionService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ReactionController {
  private final ReactionService reactions;

  @PostMapping("/users/{id}/like")
  public Object like(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id
  ) {
    return reactions.react(viewer, id, true);
  }

  @PostMapping("/users/{id}/skip")
  public Object skip(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id
  ) {
    return reactions.react(viewer, id, false);
  }
}
