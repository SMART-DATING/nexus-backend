package ru.nexus.controller;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.service.BlockService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BlockController {
  private final BlockService blocks;

  @PostMapping("/users/{id}/block")
  public Object block(@AuthenticationPrincipal Long viewer, @PathVariable Long id) {
    return blocks.set(viewer, id, true);
  }

  @DeleteMapping("/users/{id}/block")
  public Object unblock(@AuthenticationPrincipal Long viewer, @PathVariable Long id) {
    return blocks.set(viewer, id, false);
  }

  @GetMapping("/users/me/blocks")
  public Object blockedUsers(@AuthenticationPrincipal Long viewer) {
    return Map.of("items", blocks.mine(viewer));
  }
}
