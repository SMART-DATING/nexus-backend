package ru.nexus.service.discovery;

import java.util.Comparator;
import java.util.Map;
import ru.nexus.service.ProfileView;

record RankedProfile(DiscoveryProfile profile, Similarity similarity, boolean sameCity) {
  static final Comparator<RankedProfile> ORDER = Comparator.comparing(RankedProfile::sameCity)
      .reversed()
      .thenComparing(Comparator.comparing((RankedProfile p) -> p.similarity.score(),
          Comparator.nullsLast(Comparator.reverseOrder())))
      .thenComparing(Comparator.comparingInt((RankedProfile p) -> p.similarity.commonInterests().size()).reversed())
      .thenComparing(p -> p.profile.id());

  Map<String, Object> card(Map<String, Object> gallery, int remaining) {
    var card = ProfileView.create(profile.id(), gallery, profile.interests(), profile.properties(), false);
    Double score = similarity.score();
    card.put("verified", profile.status() == ru.nexus.entity.ReviewStatus.APPROVED);
    card.put("compatibilityScore", score);
    card.put("matchingBasis", similarity.basis());
    card.put("agreedCount", similarity.agreed());
    card.put("comparedCount", similarity.compared());
    card.put("commonInterests", similarity.commonInterests());
    card.put("remainingCount", remaining);
    // Retained for older clients. This bucket never filters results.
    card.put("similarityFloor", score == null ? null : Math.min(9, (int) Math.floor(score * 10)) * 10);
    return card;
  }
}
