package ru.nexus.service;

import static ru.nexus.service.ServiceErrors.fail;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import ru.nexus.entity.*;
import ru.nexus.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class SessionService {

  private final SessionTokenRepository sessions;
  private final PresenceService presence;
  private final PhotoTickets tickets;

  private final java.security.SecureRandom random = new java.security.SecureRandom();

  Map<String, Object> open(Long userId, Map<String, Object> account) {
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    String token = Base64.getUrlEncoder()
      .withoutPadding()
      .encodeToString(bytes);
    SessionToken s = new SessionToken();
    s.userId = userId;
    s.tokenHash = hash(token);
    s.expiresAt = Instant.now().plusSeconds(86400);
    sessions.save(s);
    return Map.of(
      "accessToken",
      token,
      "tokenType",
      "Bearer",
      "expiresAt",
      s.expiresAt,
      "user",
      account
    );
  }

  private String hash(String s) {
    try {
      return HexFormat.of().formatHex(
        java.security.MessageDigest.getInstance("SHA-256").digest(
          s.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        )
      );
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  public Long identify(String header) {
    if (header == null || !header.startsWith("Bearer ")) throw fail(
      401,
      "Войдите в аккаунт"
    );
    Long id = sessions
      .findByTokenHash(hash(header.substring(7)))
      .filter(s -> s.expiresAt.isAfter(Instant.now()))
      .map(s -> s.userId)
      .orElseThrow(() -> fail(401, "Сессия истекла. Войдите снова"));
    presence.touch(id);
    return id;
  }

  public void logout(Long userId, String header) {
    tickets.revoke(userId);
    sessions.deleteByTokenHash(hash(header.substring(7)));
  }
}
