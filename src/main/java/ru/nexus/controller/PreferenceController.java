package ru.nexus.controller;

import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.*;
import ru.nexus.service.InterestService;
import ru.nexus.service.PreferenceService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PreferenceController {
  private final PreferenceService preferences;
  private final InterestService interests;

  @GetMapping("/interests")
  public Object interests() {
    return Map.of("items", interests.interestCatalogue());
  }

  @GetMapping("/preferences/me")
  public Object prefs(
    @AuthenticationPrincipal Long viewer
  ) {
    return preferences.get(viewer);
  }

  @PutMapping("/preferences/me")
  public Object prefs(
    @AuthenticationPrincipal Long viewer,
    @Valid @RequestBody Preferences p
  ) {
    return preferences.update(viewer, p);
  }
}
