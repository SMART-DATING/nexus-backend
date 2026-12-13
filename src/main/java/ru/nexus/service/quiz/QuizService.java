package ru.nexus.service.quiz;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nexus.entity.QuizAnswer;
import ru.nexus.repository.QuizAnswerRepository;
import ru.nexus.repository.UserAccountRepository;
import static ru.nexus.service.ServiceErrors.fail;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {
  private final QuizAnswerRepository answers;
  private final UserAccountRepository users;

  public record Suggestion(String id, String title, Instant availableAt) {}
  public record Progress(int completed, Suggestion next) {}
  public record Result(QuizCatalog.Quiz quiz, Map<String, Integer> answers, Instant completedAt) {}

  public List<Result> mine(Long userId) {
    var rows = answers.findByUserId(userId);
    return QuizCatalog.ALL.stream().map(quiz -> {
      var selected = new LinkedHashMap<String, Integer>();
      Instant time = null;
      for (var row : rows) {
        if (!row.quizId.equals(quiz.id())) continue;
        selected.put(row.questionId, row.optionIndex);
        time = row.updatedAt;
      }
      // Keep answers from shorter editions, but offer the missing questions.
      if (!quiz.questions().stream().allMatch(q -> selected.containsKey(q.id()))) time = null;
      return new Result(quiz, selected, time);
    }).toList();
  }

  public Progress progress(Long userId) {
    var results = mine(userId);
    var completed = results.stream().map(Result::completedAt).filter(Objects::nonNull).toList();
    var next = results.stream().filter(r -> r.completedAt() == null).findFirst();
    Instant available = completed.isEmpty() ? Instant.EPOCH
        : Collections.max(completed).plus(Duration.ofMinutes(10));
    return new Progress(completed.size(), next.map(r ->
        new Suggestion(r.quiz().id(), r.quiz().title(), available)).orElse(null));
  }

  @Transactional
  public Progress submit(Long userId, String id, Map<String, Integer> selected) {
    var quiz = QuizCatalog.require(id);
    if (selected.size() != quiz.questions().size()) throw fail(400, "Ответь на все вопросы теста");
    users.lock(userId);
    var existing = new HashMap<String, QuizAnswer>();
    for (var row : answers.findByUserIdAndQuizId(userId, id)) existing.put(row.questionId, row);
    var now = Instant.now();
    for (var question : quiz.questions()) {
      var choice = selected.get(question.id());
      if (choice == null || choice < 0 || choice >= question.options().size())
        throw fail(400, "Проверь выбранные варианты ответов");
      var row = existing.getOrDefault(question.id(), new QuizAnswer());
      row.userId = userId;
      row.quizId = id;
      row.questionId = question.id();
      row.optionIndex = choice;
      row.updatedAt = now;
      answers.save(row);
    }
    return progress(userId);
  }
}
