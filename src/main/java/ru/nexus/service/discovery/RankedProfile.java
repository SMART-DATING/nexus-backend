package ru.nexus.service.discovery;

import java.util.Comparator;
import java.util.Map;
import ru.nexus.service.ProfileView;

record RankedProfile(DiscoveryProfile profile, Similarity similarity, boolean sameCity) {
  static final Comparator<RankedProfile> ORDER = Comparator.comparing(RankedProfile::sameCity)
      .reversed()
      .thenComparing(Comparator.comparingDouble((RankedProfile p) -> p.similarity.score()).reversed())
      .thenComparing(p -> p.profile.id());

  Map<String, Object> card(Map<String, Object> gallery, int remaining) {
    var card = ProfileView.create(profile.id(), gallery, profile.interests(), profile.properties(), false);
    double score = similarity.score();
    card.put("compatibilityScore", score);
    card.put("matchingBasis", similarity.interestScore() == null ? "semantic" : "hybrid");
    card.put("storyScore", similarity.storyScore());
    card.put("interestScore", similarity.interestScore());
    card.put("commonInterests", similarity.commonInterests());
    card.put("remainingCount", remaining);
    // Retained for older clients. This bucket never filters results.
    card.put("similarityFloor", Math.min(9, (int) Math.floor(score * 10)) * 10);
    return card;
  }
}
