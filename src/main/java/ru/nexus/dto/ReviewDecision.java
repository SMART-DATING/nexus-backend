package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record ReviewDecision(@NotBlank String revision, @NotNull Boolean approve, @Size(max=200) String reason) {}
