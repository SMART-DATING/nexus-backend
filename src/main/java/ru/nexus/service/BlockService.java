package ru.nexus.service;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nexus.entity.UserBlock;
import ru.nexus.repository.*;

@Service
@Transactional
public class BlockService {
  private final UserBlockRepository blocks;
  private final UserAccountRepository users;
  private final ProfilePropertyRepository properties;
  public BlockService(UserBlockRepository blocks, UserAccountRepository users, ProfilePropertyRepository properties) {
    this.blocks = blocks; this.users = users; this.properties = properties;
  }

  public boolean blocked(Long a, Long b) {
    return a != null && b != null && (blocks.existsByActorIdAndTargetId(a, b) || blocks.existsByActorIdAndTargetId(b, a));
  }

  public Set<Long> blockedUsers(Long id) {
    var result = new HashSet<Long>();
    for (var b : blocks.findInvolving(id)) result.add(b.actorId.equals(id) ? b.targetId : b.actorId);
    return result;
  }

  public Map<String, Boolean> set(Long actor, Long target, boolean enabled) {
    if (actor.equals(target)) throw ServiceErrors.fail(400, "Нельзя заблокировать себя");
    users.lockPair(actor, target);
    var existing = blocks.findByActorIdAndTargetId(actor, target);
    if (enabled && existing.isEmpty()) {
      var block = new UserBlock(); block.actorId = actor; block.targetId = target;
      block.targetName = !ru.nexus.entity.ReviewStatus.visible(users.require(target).reviewStatus)
          ? "Пользователь" : properties.findByUserId(target).stream().filter(p -> p.name.equals("display_name") && p.visible).map(p -> p.value).findFirst().orElse("Пользователь");
      blocks.saveAndFlush(block);
    } else if (!enabled && existing.isPresent()) {
      blocks.delete(existing.get()); blocks.flush();
    }
    return Map.of("blocked", enabled);
  }

  public List<Map<String, Object>> mine(Long actor) {
    return blocks.findByActorIdOrderByIdDesc(actor).stream().map(b -> Map.<String, Object>of("userId", b.targetId, "displayName", b.targetName, "createdAt", b.createdAt)).toList();
  }
}
