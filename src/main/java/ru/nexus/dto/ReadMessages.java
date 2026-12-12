package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record ReadMessages(@NotNull @PositiveOrZero Long throughId) {}
