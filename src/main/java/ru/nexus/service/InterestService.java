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
public class InterestService {

  private final InterestRepository catalogue;
  private final UserInterestRepository selections;

  public List<String> interestCatalogue() {
    return catalogue
      .findAllByOrderByIdAsc()
      .stream()
      .map(i -> i.name)
      .toList();
  }

  Set<String> interestNames(Long id) {
    return selections
      .findByUserId(id)
      .stream()
      .map(x -> x.interest.name)
      .collect(java.util.stream.Collectors.toCollection(TreeSet::new));
  }

  void update(UserAccount u, Set<String> selected) {
    if (!interestCatalogue().containsAll(selected)) throw fail(400, "Неизвестный интерес");
    var existing = selections.findByUserId(u.id);
    selections.deleteAll(
      existing
        .stream()
        .filter(x -> !selected.contains(x.interest.name))
        .toList()
    );
    Set<String> retained = new HashSet<>();
    existing.forEach(x -> retained.add(x.interest.name));
    for (Interest interest : catalogue.findByNameIn(selected)) {
      if (!retained.contains(interest.name)) {
        UserInterest link = new UserInterest();
        link.user = u;
        link.interest = interest;
        selections.save(link);
      }
    }
  }
}
