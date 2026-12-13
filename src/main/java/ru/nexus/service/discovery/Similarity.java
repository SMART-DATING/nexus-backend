package ru.nexus.service.discovery;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Only identical questions can be compared. A missing test is never a disagreement. */
public record Similarity(Double score, String basis, int agreed, int compared,
    Set<String> commonInterests) {

  public static Similarity compare(Set<String> own, Set<String> other,
      Map<String, Integer> left, Map<String, Integer> right) {
    var shared = new TreeSet<>(own);
    shared.retainAll(other);
    int compared = 0;
    int agreed = 0;
    for (var answer : left.entrySet()) {
      var choice = right.get(answer.getKey());
      if (choice == null) continue;
      compared++;
      if (choice.equals(answer.getValue())) agreed++;
    }
    if (compared > 0) {
      return new Similarity((double) agreed / compared, "quiz", agreed, compared, shared);
    }
    return new Similarity(null, "preferences", 0, 0, shared);
  }
}
