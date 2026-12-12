package ru.nexus.service.discovery;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import org.junit.jupiter.api.Test;

class SimilarityTest {
  @Test
  void countsDistinctTopicsOnceAndIsSymmetric() {
    var a = Set.of("Музыка", "Книги", "Кофе");
    var b = Set.of("Музыка", "Книги", "Игры");
    var result = Similarity.compare(a, b, .8);
    assertEquals(Set.of("Музыка", "Книги"), result.commonInterests());
    assertEquals(.5, result.interestScore());
    assertEquals(.65, result.score(), 1e-10);
    assertEquals(result, Similarity.compare(b, a, .8));
  }

  @Test
  void missingInterestsAreDifferentFromDisjointInterests() {
    var books = Set.of("Книги");
    assertEquals(.8, Similarity.compare(books, Set.of(), .8).score());
    assertEquals(.8, Similarity.compare(Set.of(), books, .8).score());
    assertEquals(.8, Similarity.compare(Set.of(), Set.of(), .8).score());
    assertEquals(.4, Similarity.compare(books, Set.of("Игры"), .8).score());
  }

  @Test
  void negativeCosineDoesNotCancelCommonInterests() {
    var tags = Set.of("Книги");
    assertEquals(.5, Similarity.compare(tags, tags, -.3).score());
    assertEquals(0, Similarity.compare(tags, Set.of("Кофе"), -1).score());
    assertEquals(1, Similarity.compare(tags, tags, 1).score());
  }
}
