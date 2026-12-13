package ru.nexus.entity;

public enum ReviewStatus {
  PENDING, APPROVED, REJECTED;

  // Accounts from before moderation keep their visibility but never get a badge automatically.
  public static boolean visible(ReviewStatus status) {
    return status == null || status == APPROVED;
  }
}
