package ru.nexus.service.discovery;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SimilarityTest {
  @Test
  void comparesSharedQuestionsOnlyAndIsSymmetric() {
    var a = Map.of("a",0,"b",1,"c",1,"d",2,"other",2);
    var b = Map.of("a",0,"b",1,"c",1,"d",1);
    var score = Similarity.compare(Set.of("Музыка"), Set.of("Книги"), a, b);
    assertEquals(.75, score.score());
    assertEquals(4, score.compared());
    assertEquals(3, score.agreed());
    assertEquals(score, Similarity.compare(Set.of("Книги"), Set.of("Музыка"), b, a));
    assertEquals(0.0, Similarity.compare(Set.of(), Set.of(), a, Map.of("b",2)).score());
  }

  @Test
  void disjointTestsNeverInventAPercentage() {
    var a = Set.of("Музыка", "Книги", "Кофе");
    var b = Set.of("Музыка", "Книги", "Игры");
    var result = Similarity.compare(a, b, Map.of("a",0), Map.of("b",0));
    assertEquals(Set.of("Музыка", "Книги"), result.commonInterests());
    assertEquals("preferences", result.basis());
    assertNull(result.score());
    assertNull(Similarity.compare(a, Set.of(), Map.of(), Map.of()).score());
  }
}
