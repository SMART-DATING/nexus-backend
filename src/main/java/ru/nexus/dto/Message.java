package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record Message(@NotBlank @Size(max = 5000) String text) {}
