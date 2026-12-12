package ru.nexus.dto;

import jakarta.validation.constraints.*;
import java.util.*;

public record Profile(
  @NotNull
  @Size(min = 4, max = 4)
  List<@jakarta.validation.Valid Property> properties,
  @NotNull @Size(max = 10) Set<String> interests,
  @Pattern(regexp = "male|female|other|unspecified") String gender
) {
  public Profile(List<Property> properties, Set<String> interests) {
    this(properties, interests, null);
  }
}
