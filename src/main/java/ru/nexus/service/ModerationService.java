package ru.nexus.service;

import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nexus.dto.ReviewDecision;
import ru.nexus.entity.*;
import ru.nexus.repository.*;
import static ru.nexus.service.ServiceErrors.fail;

@Service
@RequiredArgsConstructor
@Transactional
public class ModerationService {
  private final UserAccountRepository users;
  private final ProfilePhotoRepository photos;
  private final ProfilePropertyRepository fields;
  private final InterestService interests;
  private final NotificationService notices;

  private void authorize(Long actor) {
    if (!Boolean.TRUE.equals(users.require(actor).moderator)) throw fail(403, "Только для модераторов");
  }

  public record Item(Long userId, String revision, Map<String,String> properties,
      Set<String> interests, List<Long> photoIds) {}

  // Legacy profiles have no revision until their first edit. Any edit creates a fresh UUID.
  private String revision(UserAccount user) {
    return user.reviewStatus == null ? "legacy" : user.reviewRevision;
  }

  public List<Item> queue(Long actor) {
    authorize(actor);
    return users.pendingReviews(actor, PageRequest.of(0, 10)).stream().map(user -> {
      Map<String,String> visible = new LinkedHashMap<>();
      for (var field : fields.findByUserId(user.id)) {
        if (field.visible) visible.put(field.name, field.value);
      }
      var ids = photos.findMetadata(List.of(user.id)).stream()
          .map(ProfilePhotoRepository.Metadata::getId).toList();
      return new Item(user.id, revision(user), visible, interests.interestNames(user.id), ids);
    }).toList();
  }

  private UserAccount pending(Long actor, Long target, String revision) {
    authorize(actor);
    if (target.equals(actor)) throw fail(403, "Нельзя проверить собственную анкету");
    var user = users.lock(target);
    if ((user.reviewStatus != null && user.reviewStatus != ReviewStatus.PENDING) || !revision.equals(revision(user)))
      throw fail(409, "Анкета изменилась. Обнови очередь и проверь её заново.");
    return user;
  }

  public GalleryService.Image image(Long actor, Long target, String revision, Long photoId) {
    pending(actor, target, revision);
    var photo = photos.findById(photoId).filter(p -> p.userId.equals(target))
        .orElseThrow(() -> fail(404, "Фото не найдено"));
    return GalleryService.bytes(photo);
  }

  public void decide(Long actor, Long target, ReviewDecision decision) {
    var user = pending(actor, target, decision.revision());
    if (fields.findByUserId(target).size() != 4 || photos.countByUserId(target) == 0)
      throw fail(409, "Анкета пока не заполнена");
    String reason = Objects.toString(decision.reason(), "").strip();
    if (!decision.approve() && reason.isBlank()) throw fail(400, "Укажи причину возврата");
    user.reviewStatus = decision.approve() ? ReviewStatus.APPROVED : ReviewStatus.REJECTED;
    user.reviewReason = decision.approve() ? null : reason;
    user.reviewedBy = actor;
    user.reviewedAt = Instant.now();
    notices.create(target, null, decision.approve() ? "Анкета подтверждена" : "Анкету нужно исправить. " + reason);
  }
}
