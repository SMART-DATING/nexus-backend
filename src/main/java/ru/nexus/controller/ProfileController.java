package ru.nexus.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.*;
import ru.nexus.service.DataExportService;
import ru.nexus.service.ProfileService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProfileController {
  private final ProfileService profiles;
  private final DataExportService dataExport;

  @GetMapping("/users/me")
  public Object me(
    @AuthenticationPrincipal Long viewer
  ) {
    return profiles.me(viewer);
  }

  @GetMapping("/profiles/me")
  public Object profile(
    @AuthenticationPrincipal Long viewer
  ) {
    return profiles.profileFor(viewer, viewer);
  }

  @PutMapping("/users/me/discovery")
  public Object discovery(
    @AuthenticationPrincipal Long viewer,
    @Valid @RequestBody Discovery request
  ) {
    return profiles.discovery(viewer, request.hidden());
  }

  @GetMapping("/users/me/data")
  public ResponseEntity<Object> exportData(
    @AuthenticationPrincipal Long viewer
  ) {
    return ResponseEntity.ok()
      .header("Cache-Control", "private, no-store")
      .header("Content-Disposition", "attachment; filename=nexus-my-data.json")
      .body(dataExport.export(viewer));
  }

  @PutMapping("/profiles/me")
  public Object profile(
    @AuthenticationPrincipal Long viewer,
    @Valid @RequestBody Profile p
  ) {
    return profiles.saveProfile(viewer, p);
  }

  @GetMapping("/profiles/{id}")
  public Object profile(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long id
  ) {
    return profiles.profileFor(id, viewer);
  }
}
