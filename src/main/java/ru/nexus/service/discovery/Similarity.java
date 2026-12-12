package ru.nexus.service.discovery;

import java.util.Set;
import java.util.TreeSet;

/** Both inputs are in [0, 1]. Missing interests contribute no evidence either way. */
public record Similarity(double storyScore, Double interestScore, Set<String> commonInterests) {

  public static Similarity compare(Set<String> own, Set<String> other, double cosine) {
    double story = Math.clamp(cosine, 0.0, 1.0);
    if (own.isEmpty() || other.isEmpty()) return new Similarity(story, null, Set.of());

    var shared = new TreeSet<>(own);
    shared.retainAll(other);
    int unionSize = own.size() + other.size() - shared.size();
    double jaccard = (double) shared.size() / unionSize;
    return new Similarity(story, jaccard, shared);
  }

  public double score() {
    return interestScore == null ? storyScore : (storyScore + interestScore) / 2;
  }
}
