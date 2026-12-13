package ru.nexus.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "quiz_answers", uniqueConstraints = @UniqueConstraint(
    columnNames = {"user_id", "quiz_id", "question_id"}))
public class QuizAnswer {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;
  @Column(name = "user_id", nullable = false)
  public Long userId;
  @Column(name = "quiz_id", nullable = false, length = 32)
  public String quizId;
  @Column(name = "question_id", nullable = false, length = 32)
  public String questionId;
  @Column(nullable = false)
  public int optionIndex;
  @Column(nullable = false)
  public Instant updatedAt;
}
