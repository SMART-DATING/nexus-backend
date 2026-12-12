package ru.nexus.service;

import static ru.nexus.service.ServiceErrors.fail;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.nexus.dto.Credentials;
import ru.nexus.entity.*;
import ru.nexus.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {

  private final UserAccountRepository users;
  private final PasswordEncoder encoder;
  private final PreferenceService preferenceService;
  private final ProfileService profileService;
  private final SessionService sessionService;

  public Map<String, Object> register(Credentials c) {
    validatePassword(c);
    String email = email(c);
    String login = loginName(c);
    if (email.isBlank()) throw fail(400, "Укажи email");
    if (
      (login != null || c.passwordConfirmation() != null) &&
      !c.password().equals(c.passwordConfirmation())
    ) throw fail(400, "Пароли должны совпадать");
    if (login != null && users.findByLogin(login).isPresent()) throw fail(
      409,
      "Этот логин уже занят"
    );
    if (users.findByEmail(email).isPresent()) throw fail(
      409,
      "Этот email уже зарегистрирован"
    );
    UserAccount u = new UserAccount();
    u.email = email;
    u.login = login;
    u.passwordHash = encoder.encode(c.password());
    users.saveAndFlush(u);
    preferenceService.preferenceFor(u);
    return startSession(u);
  }

  public Map<String, Object> login(Credentials c) {
    validatePassword(c);
    String login = loginName(c);
    UserAccount u = (login == null ? users.findByEmail(email(c)) : users.findByLogin(login))
      .orElseThrow(() -> fail(401, "Неверный логин, email или пароль"));
    if (!encoder.matches(c.password(), u.passwordHash)) throw fail(
      401,
      "Неверный логин, email или пароль"
    );
    return startSession(u);
  }

  private static void validatePassword(Credentials c) {
    if (
      c.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
    ) throw fail(400, "Пароль должен занимать не более 72 байт UTF-8");
  }

  private static String email(Credentials c) {
    return c.email() == null ? "" : c.email().trim().toLowerCase(Locale.ROOT);
  }

  private static String loginName(Credentials c) {
    return c.login() == null ? null : c.login().toLowerCase(Locale.ROOT);
  }

  private Map<String, Object> startSession(UserAccount u) {
    u.lastActiveAt = Instant.now();
    return sessionService.open(u.id, profileService.me(u.id));
  }
}
