package ru.nexus.repository;

import ru.nexus.entity.UserAccount;

public interface UserAccountRepository
  extends
    org.springframework.data.jpa.repository.JpaRepository<UserAccount, Long>
{
  interface DiscoveryAccount {
    Long getId();
    String getGender();
    Boolean getDiscoveryHidden();
    ru.nexus.entity.ReviewStatus getReviewStatus();
  }
  @org.springframework.data.jpa.repository.Query("""
      select u from UserAccount u where u.id <> :viewer
        and (u.reviewStatus = ru.nexus.entity.ReviewStatus.PENDING or u.reviewStatus is null)
        and (select count(p) from ProfileProperty p where p.userId = u.id) = 4
        and exists (select f from ProfilePhoto f where f.userId = u.id)
      order by case when u.reviewStatus is null then 1 else 0 end, u.id
      """)
  java.util.List<UserAccount> pendingReviews(Long viewer, org.springframework.data.domain.Pageable page);

  interface GalleryState {
    Long getId();
    Boolean getGalleryMigrated();
  }
  @org.springframework.data.jpa.repository.Query("select u.id as id, u.gender as gender, u.discoveryHidden as discoveryHidden, u.reviewStatus as reviewStatus from UserAccount u")
  java.util.List<DiscoveryAccount> findDiscoveryAccounts();
  @org.springframework.data.jpa.repository.Query("select u.id as id, u.galleryMigrated as galleryMigrated from UserAccount u where u.id in :ids")
  java.util.List<GalleryState> findGalleryStates(java.util.Collection<Long> ids);
  java.util.Optional<UserAccount> findByEmail(String email);
  java.util.Optional<UserAccount> findByLogin(String login);
  @org.springframework.data.jpa.repository.Modifying
  @org.springframework.data.jpa.repository.Query("update UserAccount u set u.lastActiveAt=:now where u.id=:id and (u.lastActiveAt is null or u.lastActiveAt < :threshold)")
  int touchActivity(Long id, java.time.Instant now, java.time.Instant threshold);

  @org.springframework.data.jpa.repository.Lock(
    jakarta.persistence.LockModeType.PESSIMISTIC_WRITE
  )
  @org.springframework.data.jpa.repository.Query(
    "select u from UserAccount u where u.id=:id"
  )
  java.util.Optional<UserAccount> lockById(
    @org.springframework.data.repository.query.Param("id") Long id
  );

  default UserAccount require(Long id) {
    return findById(id).orElseThrow(UserNotFoundException::new);
  }

  default UserAccount lock(Long id) {
    return lockById(id).orElseThrow(UserNotFoundException::new);
  }

  // Every operation on a pair acquires both rows in the same order.
  default void lockPair(Long a, Long b) {
    lock(Math.min(a, b));
    lock(Math.max(a, b));
  }

}
