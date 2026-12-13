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
public class ChatService {

  private final ChatAccess access;
  private final UserAccountRepository users;
  private final PairMatchRepository matches;
  private final ProfileService profileService;
  private final ChatPreferenceRepository chatPreferences;
  private final ChatMessageRepository messages;

  private Map<String, Object> partner(Long id, Long viewer) {
    if (ReviewStatus.visible(users.require(id).reviewStatus)) return profileService.profileFor(id, viewer);
    return Map.of("userId", id, "properties", List.of(Map.of(
        "name","display_name","value","Анкета на проверке","visible",true)), "interests", List.of());
  }

  public Map<String, Object> match(Long id, Long mid) {
    PairMatch m = access.accessible(id, mid);
    ChatPreference prefs = access.chatPreference(id, mid);
    Long partnerId = id.equals(m.firstId) ? m.secondId : m.firstId;
    var result = new LinkedHashMap<String, Object>(Map.of(
      "id",
      m.id,
      "user",
      partner(partnerId, id),
      "createdAt",
      m.createdAt,
      "unreadCount",
      access.unreadCount(mid, id, prefs),
      "pinned", prefs.pinned,
      "markedUnread", prefs.markedUnread,
      "clearedThroughId", prefs.clearedThroughId
    ));
    result.put("lastActiveAt", users.require(partnerId).lastActiveAt);
    return result;
  }

  public Map<String, Object> chatAction(Long id, Long mid, String action) {
    access.lockAccessible(id, mid);
    var p = access.chatPreference(id, mid);
    switch (action) {
      case "pin" -> { p.pinned = true; p.hidden = false; }
      case "unpin" -> p.pinned = false;
      case "unread" -> p.markedUnread = true;
      case "read" -> { p.markedUnread = false; messages.readThrough(mid, id, messages.latestId(mid)); }
      case "clear" -> { p.clearedThroughId = messages.latestId(mid); p.markedUnread = false; }
      case "delete" -> { p.hidden = true; p.pinned = false; p.markedUnread = false; }
      default -> throw fail(400, "Неизвестное действие");
    }
    chatPreferences.saveAndFlush(p);
    return match(id, mid);
  }

  public List<Map<String, Object>> matchList(Long id) {
    return matches
      .findByFirstIdOrSecondIdOrderByIdDesc(id, id)
      .stream()
      .filter(m -> !access.hidden(id, m))
      .map(m -> match(id, m.id))
      .sorted(Comparator.<Map<String, Object>, Boolean>comparing(m -> (Boolean) m.get("pinned")).reversed()
        .thenComparing(m -> (Long) m.get("id"), Comparator.reverseOrder()))
      .toList();
  }
}
