package ru.nexus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserAccount {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @Column(nullable = false, unique = true)
  public String email;

  // Nullable so existing accounts keep signing in with their email.
  @Column(length = 32, unique = true)
  public String login;

  @Column(nullable = false)
  public String passwordHash;

  @Column(length = 40)
  public String avatarKey;

  @Column(columnDefinition = "bytea")
  public byte[] avatarImage;

  @Column(length = 36)
  public String avatarVersion;

  public Boolean galleryMigrated;

  // Null preserves discoverability for databases created before this setting existed.
  public Boolean discoveryHidden = false;
  public java.time.Instant lastActiveAt;
  // Nullable for existing accounts; gender is entered by its owner, never inferred.
  @Column(length = 16)
  public String gender;

  // Only an operator may grant this flag in the database.
  public Boolean moderator;
  @Enumerated(EnumType.STRING)
  @Column(length = 16)
  public ReviewStatus reviewStatus;
  @Column(length = 36)
  public String reviewRevision;
  @Column(length = 200)
  public String reviewReason;
  public Long reviewedBy;
  public java.time.Instant reviewedAt;

  public void requestReview() {
    reviewStatus = ReviewStatus.PENDING;
    reviewRevision = java.util.UUID.randomUUID().toString();
    reviewReason = null;
    reviewedBy = null;
    reviewedAt = null;
  }
}
