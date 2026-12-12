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
public class NotificationService {

  private final ChatAccess access;
  private final NoticeRepository notices;
  private final PairMatchRepository matches;

  void create(Long id, Long matchId, String text) {
    Notice n = new Notice();
    n.userId = id;
    n.matchId = matchId;
    n.text = text;
    notices.save(n);
  }

  public List<Notice> notifications(Long id) {
    Set<Long> hiddenMatches = new HashSet<>();
    matches.findByFirstIdOrSecondIdOrderByIdDesc(id, id).stream()
      .filter(m -> access.hidden(id, m)).forEach(m -> hiddenMatches.add(m.id));
    return notices.findTop100ByUserIdOrderByIdDesc(id).stream()
      .filter(n -> !hiddenMatches.contains(n.matchId)).toList();
  }

  public Notice read(Long id, Long nid) {
    Notice n = notices
      .findById(nid)
      .orElseThrow(() -> fail(404, "Уведомление не найдено"));
    if (!id.equals(n.userId)) throw fail(403, "Нет доступа");
    if (n.matchId != null) access.accessible(id, n.matchId);
    n.seen = true;
    return n;
  }
}
