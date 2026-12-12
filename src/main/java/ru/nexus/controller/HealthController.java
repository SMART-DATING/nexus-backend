package ru.nexus.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

  @GetMapping("/health")
  public Object health() {
    return Map.of("status", "ok");
  }
}
