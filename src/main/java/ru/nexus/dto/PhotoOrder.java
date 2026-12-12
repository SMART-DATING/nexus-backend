package ru.nexus.dto;

import jakarta.validation.constraints.*;
import java.util.*;

public record PhotoOrder(@NotNull @Size(max = 6) List<@NotNull Long> ids) {}
