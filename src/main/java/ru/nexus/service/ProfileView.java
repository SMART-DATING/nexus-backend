package ru.nexus.service;

import java.util.*;
import ru.nexus.entity.ProfileProperty;

public final class ProfileView {
  private ProfileView() {}

  public static Map<String, Object> create(Long id, Map<String, Object> gallery,
      Set<String> interests, List<ProfileProperty> properties, boolean own) {
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("userId", id);
    result.putAll(gallery);
    if (gallery.get("photos") instanceof List<?> photos && !photos.isEmpty()
        && photos.getFirst() instanceof Map<?, ?> first) {
      result.put("avatarUrl", first.get("url"));
    }
    result.put("interests", interests);
    result.put("properties", properties.stream()
        .filter(p -> own || p.visible)
        .map(p -> Map.of("name", p.name, "value", p.value, "visible", p.visible))
        .toList());
    return result;
  }
}
