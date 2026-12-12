package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record ChatAction(@NotBlank @Pattern(regexp = "pin|unpin|unread|read|clear|delete") String action) {}
