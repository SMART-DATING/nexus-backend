package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record Property(
  @NotBlank @Pattern(regexp = "display_name|bio|birth_date|city") String name,
  @NotNull @Size(max = 1000) String value,
  boolean visible
) {}
