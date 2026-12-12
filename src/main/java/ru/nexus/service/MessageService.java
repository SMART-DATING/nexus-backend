package ru.nexus.service;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nexus.entity.*;
import ru.nexus.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class MessageService {

  private final ChatAccess access;
  private final ChatMessageRepository messages;
  private final ChatPreferenceRepository chatPreferences;
  private final NotificationService notificationService;

  public List<ChatMessage> history(Long id, Long mid, Long after) {
    access.accessible(id, mid);
    return messages.findByMatchIdAndIdGreaterThanOrderByIdAsc(
      mid,
      Math.max(after, access.chatPreference(id, mid).clearedThroughId),
      org.springframework.data.domain.PageRequest.of(0, 100)
    );
  }

  public Map<String, Long> readMessages(Long id, Long mid, Long throughId) {
    access.lockAccessible(id, mid);
    messages.readThrough(mid, id, throughId);
    var p = access.chatPreference(id, mid);
    if (p.markedUnread) { p.markedUnread = false; chatPreferences.save(p); }
    return Map.of("unreadCount", access.unreadCount(mid, id, p));
  }

  public ChatMessage send(Long id, Long mid, String text) {
    PairMatch m = access.lockAccessible(id, mid);
    ChatMessage c = new ChatMessage();
    c.matchId = mid;
    c.senderId = id;
    c.text = text.trim();
    messages.save(c);
    for (Long participant : List.of(m.firstId, m.secondId)) {
      var pref = access.chatPreference(participant, mid);
      if (pref.hidden) { pref.hidden = false; chatPreferences.save(pref); }
    }
    notificationService.create(
      id.equals(m.firstId) ? m.secondId : m.firstId,
      mid,
      "Новое сообщение в чате"
    );
    return c;
  }
}
