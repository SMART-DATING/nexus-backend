package ru.nexus.controller;

import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.*;
import ru.nexus.service.ChatService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ChatController {
  private final ChatService chats;

  @GetMapping("/matches")
  public Object matches(
    @AuthenticationPrincipal Long viewer
  ) {
    return Map.of("items", chats.matchList(viewer));
  }

  @GetMapping({ "/matches/{id}", "/match/{id}" })
  public Object match(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id
  ) {
    return chats.match(viewer, id);
  }

  @PatchMapping("/matches/{id}/settings")
  public Object chatAction(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id,
    @Valid @RequestBody ChatAction request
  ) {
    return chats.chatAction(viewer, id, request.action());
  }
}
