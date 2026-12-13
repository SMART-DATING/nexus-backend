package ru.nexus.service;

import static ru.nexus.service.ServiceErrors.fail;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Period;
import java.time.LocalDate;
import ru.nexus.dto.*;
import org.springframework.web.multipart.MultipartFile;
import ru.nexus.entity.*;
import ru.nexus.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class ProfileService {

  private final UserAccountRepository users;
  private final ProfilePropertyRepository properties;
  private final PreferenceService preferenceService;
  private final InterestService interestService;
  private final GalleryService gallery;
  private final ContextService contexts;
  private final ru.nexus.service.quiz.QuizService quizzes;

  public Map<String, Object> me(Long id) {
    UserAccount u = users.require(id);
    Preference pref = preferenceService.preferenceFor(u);
    return Map.of(
      "id",
      id,
      "moderator", Boolean.TRUE.equals(u.moderator),
      "email",
      u.email,
      "login",
      u.login == null ? "" : u.login,
      "discoveryHidden",
      Boolean.TRUE.equals(u.discoveryHidden),
      "profile",
      profileFor(id, id),
      "preferences",
      preferenceService.preferenceView(pref)
    );
  }

  public Map<String, Object> profileFor(Long id, Long viewer) {
    boolean own = id.equals(viewer);
    UserAccount u = users.require(id);
    if (!own && !ReviewStatus.visible(u.reviewStatus)) throw fail(404, "Анкета недоступна");
    var all = properties.findByUserId(id);
    var out = ProfileView.create(id, gallery.view(id, viewer),
      interestService.interestNames(id), all, own);
    out.put("verified", u.reviewStatus == ReviewStatus.APPROVED);
    if (own) {
      out.put("reviewStatus", u.reviewStatus == null ? "UNREVIEWED" : u.reviewStatus.name());
      if (u.reviewReason != null) out.put("reviewReason", u.reviewReason);
      out.put("gender", u.gender == null ? "unspecified" : u.gender);
      out.put("quizProgress", quizzes.progress(id));
      out.put("contextCount", contexts.count(id));
      out.put("contextCharacterCount", contexts.characterCount(id));
    }
    return out;
  }

  public Map<String, Object> saveProfile(Long id, Profile input) {
    var map = new HashMap<String, Property>();
    input.properties().forEach(p -> map.put(p.name(), p));
    if (
      map.size() != 4 ||
      !map
        .keySet()
        .containsAll(Set.of("display_name", "bio", "birth_date", "city"))
    ) throw fail(400, "Нужны имя, описание, дата рождения и город");
    if (
      map.get("display_name").value().isBlank() ||
      map.get("display_name").value().length() > 60 ||
      !map.get("display_name").visible()
    ) throw fail(400, "Укажите публичное имя до 60 символов");
    if (
      map.get("city").value().isBlank() || map.get("city").value().length() > 80
    ) throw fail(400, "Укажите город до 80 символов");
    try {
      int age = Period.between(
        LocalDate.parse(map.get("birth_date").value()),
        LocalDate.now()
      ).getYears();
      if (age < 18 || age > 100) throw fail(400, "Возраст должен быть от 18 до 100 лет");
    } catch (java.time.format.DateTimeParseException e) {
      throw fail(400, "Возраст должен быть от 18 до 100 лет");
    }
    UserAccount u = users.lock(id);
    var old = properties.findByUserId(id);
    if (old.isEmpty() && input.gender() != null) {
      preferenceService.setInitialPreference(u, input.gender());
    }
    boolean changed = old.size() != 4 || old.stream().anyMatch(row -> {
      var submitted = map.get(row.name);
      return row.visible != submitted.visible() || !Objects.equals(row.value, submitted.value().trim());
    });
    if (changed || u.reviewStatus == null || !interestService.interestNames(id).equals(input.interests()))
      u.requestReview();
    for (Property p : input.properties()) {
      ProfileProperty row = old
        .stream()
        .filter(x -> x.name.equals(p.name()))
        .findFirst()
        .orElseGet(ProfileProperty::new);
      row.userId = id;
      row.name = p.name();
      row.value = p.value().trim();
      row.visible = p.visible();
      properties.save(row);
    }
    if (input.gender() != null) u.gender = input.gender();
    interestService.update(u, input.interests());
    return profileFor(id, id);
  }

  public boolean profileComplete(Long id) {
    return properties.findByUserId(id).size() == 4;
  }

  public Map<String, Object> discovery(Long id, boolean hidden) {
    var u = users.lock(id);
    u.discoveryHidden = hidden;
    users.saveAndFlush(u);
    return Map.of("hidden", hidden);
  }

  public Map<String, Object> uploadAvatar(
    Long id,
    MultipartFile file
  ) {
    gallery.replaceFirst(id, file);
    return profileFor(id, id);
  }

  public Map<String, Object> removeAvatar(Long id) {
    if (gallery.count(id) > 0) gallery.delete(id, gallery.firstId(id));
    return profileFor(id, id);
  }
}
