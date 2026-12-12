package ru.nexus.controller;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.service.discovery.RecommendationService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RecommendationController {
  private final RecommendationService recommendations;

  @GetMapping("/recommendations")
  public Object recommendations(
    @AuthenticationPrincipal Long viewer,
    @RequestParam(defaultValue = "20") int limit
  ) {
    return Map.of(
      "items",
      recommendations.recommend(viewer, limit),
      "skippedCount",
      recommendations.skippedCount(viewer)
    );
  }

  @PostMapping("/recommendations/restart")
  public Object restartRecommendations(
    @AuthenticationPrincipal Long viewer
  ) {
    return recommendations.restartRecommendations(viewer);
  }

  @PostMapping("/recommendations/next")
  public Object nextRecommendations(
    @AuthenticationPrincipal Long viewer,
    @RequestParam(defaultValue = "20") int limit
  ) {
    return recommendations.nextRecommendations(viewer, limit);
  }
}
