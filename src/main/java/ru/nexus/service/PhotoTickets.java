package ru.nexus.service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import ru.nexus.repository.ProfilePhotoRepository;

@Component
public class PhotoTickets {
  record Grant(
    Long viewer,
    Long photo,
    String version,
    Instant expires
  ) {}

  private final Map<String, Grant> grants = new ConcurrentHashMap<>();
  private final Map<String, String> current = new ConcurrentHashMap<>();
  private final java.security.SecureRandom random = new java.security.SecureRandom();

  synchronized String grant(Long viewer, ProfilePhotoRepository.Metadata p) {
    var now = Instant.now();
    if (grants.size() > 10000) {
      grants.entrySet().removeIf(e -> e.getValue().expires().isBefore(now));
      current.entrySet().removeIf(e -> !grants.containsKey(e.getValue()));
    }
    String key = viewer + ":" + p.getId() + ":" + p.getVersion();
    String token = current.get(key);
    var old = token == null ? null : grants.get(token);
    if (old != null && old.expires().isAfter(now.plusSeconds(30))) return token;
    byte[] random = new byte[32];
    this.random.nextBytes(random);
    token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    grants.put(token, new Grant(viewer, p.getId(), p.getVersion(), now.plusSeconds(900)));
    current.put(key, token);
    return token;
  }

  synchronized void revoke(Long viewer) {
    grants.entrySet().removeIf(e -> e.getValue().viewer().equals(viewer));
    current.entrySet().removeIf(e -> !grants.containsKey(e.getValue()));
  }

  Grant require(Long photoId, String access) {
    var g = access == null ? null : grants.get(access);
    if (
      g == null ||
      !g.photo().equals(photoId) ||
      g.expires().isBefore(Instant.now())
    ) throw ServiceErrors.fail(
      403,
      "Откройте анкету заново, чтобы посмотреть фото"
    );
    return g;
  }
}
