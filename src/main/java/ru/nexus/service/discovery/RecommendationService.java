package ru.nexus.service.discovery;

import static ru.nexus.service.ServiceErrors.fail;

import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nexus.repository.ReactionRepository;
import ru.nexus.repository.UserAccountRepository;
import ru.nexus.service.*;

@Service
@Transactional
@RequiredArgsConstructor
public class RecommendationService {
  private final UserAccountRepository users;
  private final PreferenceService preferences;
  private final ReactionRepository reactions;
  private final BlockService blocks;
  private final DiscoveryReader reader;
  private final ContextService contexts;
  private final GalleryService gallery;

  public List<Map<String, Object>> recommend(Long id, int limit) {
    return page(id, rank(id, false).items(), limit);
  }

  public long skippedCount(Long actor) {
    return reactions.countByActorIdAndLikedFalse(actor);
  }

  public Map<String, Integer> restartRecommendations(Long actor) {
    users.lock(actor);
    return Map.of("restored", reactions.deleteSkippedByActorId(actor));
  }

  public Map<String, Object> nextRecommendations(Long actor, int limit) {
    users.lock(actor);
    var queue = rank(actor, true);
    if (queue.restarted()) reactions.deleteSkippedByActorId(actor);
    return Map.of("items", page(actor, queue.items(), limit),
        "skippedCount", skippedCount(actor), "cycleRestarted", queue.restarted());
  }

  private record Queue(List<RankedProfile> items, boolean restarted) {}

  private Queue rank(Long id, boolean allowRestart) {
    var preference = preferences.preferenceFor(users.require(id));
    var excluded = blocks.blockedUsers(id);
    Set<Long> skipped = new HashSet<>();
    for (var reaction : reactions.findByActorId(id)) {
      if (reaction.liked || !allowRestart) excluded.add(reaction.targetId);
      else skipped.add(reaction.targetId);
    }
    var profiles = reader.profiles(id, excluded);
    var viewer = profiles.remove(id);
    if (viewer.properties().size() != 4) throw fail(409, "Сначала заполните профиль и интересы");
    if (viewer.stories().isEmpty()) throw fail(409, "Добавьте личный рассказ о себе для смыслового подбора");

    var today = LocalDate.now();
    List<DiscoveryProfile> fresh = new ArrayList<>();
    List<DiscoveryProfile> previous = new ArrayList<>();
    for (var candidate : profiles.values()) {
      if (!candidate.eligibleFor(viewer, preference, today)) continue;
      if (skipped.contains(candidate.id())) previous.add(candidate);
      else fresh.add(candidate);
    }
    boolean restart = fresh.isEmpty() && !previous.isEmpty();
    return new Queue(sorted(viewer, restart ? previous : fresh), restart);
  }

  private List<RankedProfile> sorted(DiscoveryProfile viewer, List<DiscoveryProfile> candidates) {
    var vector = contexts.vector(viewer.stories());
    String city = viewer.city();
    List<RankedProfile> result = new ArrayList<>();
    for (var candidate : candidates) {
      double cosine = SemanticEncoder.cosine(vector, contexts.vector(candidate.stories()));
      var similarity = Similarity.compare(viewer.interests(), candidate.interests(), cosine);
      result.add(new RankedProfile(candidate, similarity, !city.isEmpty() && city.equals(candidate.city())));
    }
    result.sort(RankedProfile.ORDER);
    return result;
  }

  private List<Map<String, Object>> page(Long id, List<RankedProfile> ranked, int limit) {
    var page = ranked.stream().limit(Math.clamp(limit, 1, 50)).toList();
    var ids = page.stream().map(item -> item.profile().id()).toList();
    var galleries = gallery.eligibleViews(ids, id);
    List<Map<String, Object>> cards = new ArrayList<>();
    for (int i = 0; i < page.size(); i++) {
      var item = page.get(i);
      cards.add(item.card(galleries.get(item.profile().id()), ranked.size() - i));
    }
    return cards;
  }
}
