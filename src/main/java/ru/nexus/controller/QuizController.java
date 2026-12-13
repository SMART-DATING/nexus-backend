package ru.nexus.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.nexus.dto.QuizSubmission;
import ru.nexus.service.quiz.QuizService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class QuizController {
  private final QuizService quizzes;

  @GetMapping("/quizzes/me")
  public List<QuizService.Result> mine(@AuthenticationPrincipal Long viewer) {
    return quizzes.mine(viewer);
  }

  @PutMapping("/quizzes/me/{id}")
  public QuizService.Progress submit(@AuthenticationPrincipal Long viewer, @PathVariable String id,
      @Valid @RequestBody QuizSubmission submission) {
    return quizzes.submit(viewer, id, submission.answers());
  }
}
