package ru.nexus.controller;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.service.NotificationService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class NotificationController {
  private final NotificationService notifications;

  @GetMapping("/notifications")
  public Object notices(
    @AuthenticationPrincipal Long viewer
  ) {
    return Map.of("items", notifications.notifications(viewer));
  }

  @PatchMapping("/notifications/{id}/read")
  public Object read(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id
  ) {
    return notifications.read(viewer, id);
  }
}
