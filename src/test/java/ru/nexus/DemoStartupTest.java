package ru.nexus;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import ru.nexus.config.CatalogueData;
import ru.nexus.config.DemoData;
import ru.nexus.dto.*;
import ru.nexus.repository.*;
import ru.nexus.service.*;

@SpringBootTest(
  properties = {
    "spring.datasource.url=jdbc:h2:mem:demo-startup;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "nexus.demo=true",
    "nexus.demo.seed-illustrated=true",
  }
)
@TestExecutionListeners(
  listeners = DependencyInjectionTestExecutionListener.class,
  inheritListeners = false
)
class DemoStartupTest {

  @Autowired
  UserAccountRepository users;

  @Autowired
  InterestRepository interests;

  @Autowired
  PreferenceRepository preferences;

  @Autowired
  ProfileService service;

  @Autowired ru.nexus.service.discovery.RecommendationService recommendations;

  @Autowired AuthService auth;

  @Autowired
  ru.nexus.service.DataExportService dataExport;

  @Autowired
  DemoData demo;

  @Autowired
  CatalogueData catalogue;

  @Autowired
  jakarta.persistence.EntityManagerFactory entityManagerFactory;

  @Test
  void onlyOwnerDemoStartsAndReseedingPreservesEditedProfiles() {
    assertEquals(1, users.count());
    var export = dataExport.export(
      users.findByEmail("demo@nexus.local").orElseThrow().id
    );
    assertEquals(6, ((java.util.List<?>) export.get("photos")).size());
    assertEquals(Interests.ALL.size(), interests.count());
    assertEquals(1, preferences.count());
    assertTrue(entityManagerFactory.getMetamodel().getEntities().size() >= 10);
    for (var user : users.findAll()) {
      assertTrue(service.profileComplete(user.id), user.email);
      assertTrue(user.avatarKey.matches("demo-(0[1-9]|1[0-4])"), user.email);
      assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> service.profileFor(user.id, null));
      assertEquals(6, service.profileFor(user.id, user.id).get("photoCount"));
      assertTrue(
        service
          .profileFor(user.id, user.id)
          .get("avatarUrl")
          .toString()
          .startsWith("/api/v1/photos/")
      );
    }
    assertEquals(
      1,
      users
        .findAll()
        .stream()
        .map(u -> u.avatarKey)
        .distinct()
        .count()
    );
    demo.run();
    catalogue.run();
    assertEquals(1, users.count());
    assertEquals(Interests.ALL.size(), interests.count());
    var demoUser = users.findByEmail("demo@nexus.local").orElseThrow();
    assertEquals("PENDING", service.profileFor(demoUser.id, demoUser.id).get("reviewStatus"));
    assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> recommendations.recommend(demoUser.id, 20));




    var alex = users.findByEmail("demo@nexus.local").orElseThrow();
    service.saveProfile(
      alex.id,
      new Profile(
        List.of(
          new Property("display_name", "Моё новое имя", true),
          new Property("bio", "Это описание должно сохраниться", false),
          new Property("birth_date", "1996-02-15", false),
          new Property("city", "Казань", true)
        ),
        Set.of("Игры", "Книги")
      )
    );
    alex.avatarKey = null;
    users.saveAndFlush(alex);
    var editedProfile = service.profileFor(alex.id, alex.id);
    auth.register(new Credentials("ordinary@test.local", "Password123!"));
    demo.run();
    var profileAfterRestart = service.profileFor(alex.id, alex.id);
    assertEquals(
      editedProfile.get("properties"),
      profileAfterRestart.get("properties")
    );
    assertEquals(
      editedProfile.get("interests"),
      profileAfterRestart.get("interests")
    );
    assertTrue(
      profileAfterRestart
        .get("avatarUrl")
        .toString()
        .startsWith("/api/v1/photos/")
    );
    assertEquals(2, users.count());
    var ordinary = users.findByEmail("ordinary@test.local").orElseThrow();
    assertNull(ordinary.avatarKey);
    assertFalse(service.profileComplete(ordinary.id));
  }
}
