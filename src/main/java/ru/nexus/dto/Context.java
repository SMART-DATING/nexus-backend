package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record Context(
  @NotBlank @Size(max = 60) String title,
  @NotBlank @Size(min = 20, max = 6000) String content
) {}
