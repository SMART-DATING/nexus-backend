package ru.nexus.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.nexus.entity.QuizAnswer;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {
  List<QuizAnswer> findByUserId(Long userId);
  List<QuizAnswer> findByUserIdAndQuizId(Long userId, String quizId);
}
