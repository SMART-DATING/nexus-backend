package ru.nexus.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public record QuizSubmission(@NotEmpty @Size(max = 32) Map<String, @NotNull Integer> answers) {}
