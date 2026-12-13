package ru.nexus.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.ReviewDecision;
import ru.nexus.service.ModerationService;

@RestController
@RequestMapping("/api/v1/moderation")
@RequiredArgsConstructor
public class ModerationController {
  private final ModerationService reviews;

  @GetMapping
  public List<ModerationService.Item> queue(@AuthenticationPrincipal Long actor) {
    return reviews.queue(actor);
  }

  @GetMapping("/{id}/photos/{photoId}")
  public ResponseEntity<byte[]> image(@AuthenticationPrincipal Long actor, @PathVariable Long id,
      @PathVariable Long photoId, @RequestParam String revision) {
    var image = reviews.image(actor, id, revision, photoId);
    return ResponseEntity.ok().cacheControl(CacheControl.noStore())
        .contentType(MediaType.parseMediaType(image.type())).body(image.bytes());
  }

  @PostMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void decide(@AuthenticationPrincipal Long actor, @PathVariable Long id,
      @Valid @RequestBody ReviewDecision decision) {
    reviews.decide(actor, id, decision);
  }
}
