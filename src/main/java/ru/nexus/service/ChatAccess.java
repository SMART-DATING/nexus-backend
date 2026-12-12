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
public class ChatAccess {

  private final PairMatchRepository matches;
  private final BlockService blocks;
  private final ChatPreferenceRepository chatPreferences;
  private final ChatMessageRepository messages;
  private final UserAccountRepository users;

  PairMatch accessible(Long id, Long mid) {
    PairMatch m = matches
      .findById(mid)
      .orElseThrow(() -> fail(404, "Совпадение не найдено"));
    if (!id.equals(m.firstId) && !id.equals(m.secondId)) throw fail(
      403,
      "Нет доступа к этому чату"
    );
    if (blocks.blocked(m.firstId, m.secondId)) throw fail(404, "Чат недоступен");
    return m;
  }

  ChatPreference chatPreference(Long id, Long mid) {
    return chatPreferences.findByUserIdAndMatchId(id, mid).orElseGet(() -> {
      var p = new ChatPreference(); p.userId = id; p.matchId = mid; return p;
    });
  }

  long unreadCount(Long mid, Long id, ChatPreference prefs) {
    return Math.max(prefs.markedUnread ? 1 : 0, messages.unreadCount(mid, id, prefs.clearedThroughId));
  }

  PairMatch lockAccessible(Long id, Long mid) {
    var pair = accessible(id, mid);
    users.lockPair(pair.firstId, pair.secondId);
    return accessible(id, mid);
  }

  boolean hidden(Long id, PairMatch match) {
    return blocks.blocked(match.firstId, match.secondId) || chatPreference(id, match.id).hidden;
  }
}
