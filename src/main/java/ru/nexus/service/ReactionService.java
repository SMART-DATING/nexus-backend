package ru.nexus.service;

import static ru.nexus.service.ServiceErrors.fail;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nexus.entity.*;
import ru.nexus.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class ReactionService {

  private final UserAccountRepository users;
  private final ReactionRepository reactions;
  private final PairMatchRepository matches;
  private final BlockService blocks;
  private final ProfileService profileService;
  private final NotificationService notificationService;

  public Map<String, Object> react(Long actor, Long target, boolean like) {
    if (actor.equals(target)) throw fail(400, "Нельзя выбрать себя");
    users.lockPair(actor, target);
    if (!ReviewStatus.visible(users.require(actor).reviewStatus)) throw fail(409, "Дождись проверки анкеты");
    if (!ReviewStatus.visible(users.require(target).reviewStatus)) throw fail(404, "Анкета недоступна");
    if (Boolean.TRUE.equals(users.require(actor).discoveryHidden)) throw fail(
      409,
      "Сначала верните свою анкету в знакомства"
    );
    if (blocks.blocked(actor, target)) throw fail(404, "Анкета недоступна");
    if (Boolean.TRUE.equals(users.require(target).discoveryHidden)) throw fail(
      404,
      "Анкета недоступна"
    );
    if (!profileService.profileComplete(actor) || !profileService.profileComplete(target)) throw fail(
      409,
      "Профиль не заполнен"
    );
    if (
      reactions.findByActorIdAndTargetId(actor, target).isPresent()
    ) throw fail(409, "Реакция уже сохранена");
    Reaction r = new Reaction();
    r.actorId = actor;
    r.targetId = target;
    r.liked = like;
    reactions.saveAndFlush(r);
    Long matchId = null;
    if (
      like &&
      reactions
        .findByActorIdAndTargetId(target, actor)
        .filter(x -> x.liked)
        .isPresent()
    ) {
      PairMatch m = new PairMatch();
      m.firstId = Math.min(actor, target);
      m.secondId = Math.max(actor, target);
      matches.saveAndFlush(m);
      matchId = m.id;
      notificationService.create(actor, m.id, "У вас новое совпадение!");
      notificationService.create(target, m.id, "У вас новое совпадение!");
    }
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("liked", like);
    out.put("skipped", !like);
    out.put("matched", matchId != null);
    out.put("matchId", matchId);
    return out;
  }
}
