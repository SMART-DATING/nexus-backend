package ru.nexus.service;

import static ru.nexus.service.ServiceErrors.fail;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nexus.dto.*;
import ru.nexus.entity.*;
import ru.nexus.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class PreferenceService {

  private final UserAccountRepository users;
  private final PreferenceRepository preferenceStore;

  public Preference preferenceFor(UserAccount u) {
    return preferenceStore.findByUserId(u.id).orElseGet(() -> {
      Preference p = new Preference();
      p.user = u;
      return preferenceStore.save(p);
    });
  }

  void setInitialPreference(UserAccount user, String gender) {
    Preference preference = preferenceFor(user);
    if (preference.interestedIn != null) return;
    preference.interestedIn = switch (gender) {
      case "male" -> "female";
      case "female" -> "male";
      default -> "all";
    };
  }

  Map<String, Object> preferenceView(Preference pref) {
    return Map.of("minAge", pref.minAge, "maxAge", pref.maxAge,
      "interestedIn", pref.interestedIn == null ? "all" : pref.interestedIn);
  }

  public Map<String, Object> update(Long id, Preferences p) {
    if (p.minAge() > p.maxAge()) throw fail(
      400,
      "Минимальный возраст больше максимального"
    );
    UserAccount u = users.require(id);
    Preference pref = preferenceFor(u);
    pref.minAge = p.minAge();
    pref.maxAge = p.maxAge();
    if (p.interestedIn() != null) pref.interestedIn = p.interestedIn();
    preferenceStore.save(pref);
    return preferenceView(pref);
  }

  public Map<String, Object> get(Long id) {
    return preferenceView(preferenceFor(users.require(id)));
  }
}
