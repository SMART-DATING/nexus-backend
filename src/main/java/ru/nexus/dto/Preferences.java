package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record Preferences(
  @Min(18) @Max(100) int minAge,
  @Min(18) @Max(100) int maxAge,
  @Pattern(regexp = "all|male|female|other") String interestedIn
) {}
