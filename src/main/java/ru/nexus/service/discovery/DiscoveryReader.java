package ru.nexus.service.discovery;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.nexus.entity.ProfileProperty;
import ru.nexus.repository.*;
import ru.nexus.service.ContextService;

/** Batch reads only. Photo bytes and grants are not needed for ranking. */
@Component
@RequiredArgsConstructor
class DiscoveryReader {
  private final UserAccountRepository users;
  private final ProfilePropertyRepository properties;
  private final UserInterestRepository selections;
  private final PreferenceRepository preferences;
  private final ContextService contexts;

  Map<Long, DiscoveryProfile> profiles(Long viewer, Set<Long> excluded) {
    Map<Long, List<ProfileProperty>> fields = new HashMap<>();
    for (var row : properties.findAll()) {
      fields.computeIfAbsent(row.userId, ignored -> new ArrayList<>()).add(row);
    }
    fields.values().forEach(rows -> rows.sort(Comparator.comparing(row -> row.name)));

    Map<Long, Set<String>> interests = new HashMap<>();
    for (var row : selections.findSelections()) {
      interests.computeIfAbsent(row.getUserId(), ignored -> new TreeSet<>()).add(row.getName());
    }
    Map<Long, String> desiredGender = new HashMap<>();
    for (var row : preferences.findDiscoveryPreferences()) {
      desiredGender.put(row.getUserId(), row.getInterestedIn());
    }
    var stories = contexts.groupedContexts();
    Map<Long, DiscoveryProfile> profiles = new HashMap<>();
    for (var account : users.findDiscoveryAccounts()) {
      Long id = account.getId();
      if (!id.equals(viewer) && (excluded.contains(id) || Boolean.TRUE.equals(account.getDiscoveryHidden()))) {
        continue;
      }
      profiles.put(id, new DiscoveryProfile(id, account.getGender(), desiredGender.get(id),
          fields.getOrDefault(id, List.of()), interests.getOrDefault(id, Set.of()),
          stories.getOrDefault(id, List.of())));
    }
    return profiles;
  }
}
