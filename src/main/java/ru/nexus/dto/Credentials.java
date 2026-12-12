package ru.nexus.dto;

import jakarta.validation.constraints.*;

public record Credentials(
  @Email @Size(max = 254) String email,
  @NotBlank @Size(min = 8, max = 72) String password,
  @Pattern(regexp = "[\\p{L}\\p{N}_.-]{3,32}") String login,
  @Size(min = 8, max = 72) String passwordConfirmation
) {
  public Credentials(String email, String password) {
    this(email, password, null, null);
  }
}
