package ru.nexus.service.discovery;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map;
import ru.nexus.entity.ProfileProperty;
import ru.nexus.entity.Preference;

record DiscoveryProfile(Long id, String gender, String interestedIn,
    List<ProfileProperty> properties, Set<String> interests, Map<String, Integer> answers, ru.nexus.entity.ReviewStatus status) {

  boolean ready() {
    return properties.size() == 4 && ru.nexus.entity.ReviewStatus.visible(status);
  }

  boolean eligibleFor(DiscoveryProfile viewer, Preference preference, LocalDate today) {
    if (!ready()) return false;
    if (!viewer.accepts(gender) || !accepts(viewer.gender)) return false;
    int age = Period.between(LocalDate.parse(value("birth_date")), today).getYears();
    return age >= preference.minAge && age <= preference.maxAge;
  }

  private boolean accepts(String otherGender) {
    return interestedIn == null || "all".equals(interestedIn) || interestedIn.equals(otherGender);
  }

  private String value(String name) {
    for (var field : properties) {
      if (name.equals(field.name) && field.value != null) return field.value;
    }
    return "";
  }

  String city() {
    return value("city").replaceAll("[\\s\\p{Z}]+", " ").strip()
        .toLowerCase(Locale.ROOT).replace('ё', 'е');
  }
}
