package ru.nexus.controller;

import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.*;
import ru.nexus.service.MessageService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MessageController {
  private final MessageService messages;

  @GetMapping("/matches/{id}/messages")
  public Object history(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id,
    @RequestParam(defaultValue = "0") Long after
  ) {
    return Map.of("items", messages.history(viewer, id, after));
  }

  @PostMapping("/matches/{id}/messages")
  @ResponseStatus(HttpStatus.CREATED)
  public Object send(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id,
    @Valid @RequestBody Message m
  ) {
    return messages.send(viewer, id, m.text());
  }

  @PatchMapping("/matches/{id}/read")
  public Object readMessages(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id,
    @Valid @RequestBody ReadMessages request
  ) {
    return messages.readMessages(viewer, id, request.throughId());
  }
}
