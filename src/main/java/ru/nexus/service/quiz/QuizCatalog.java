package ru.nexus.service.quiz;

import java.util.List;
import static ru.nexus.service.ServiceErrors.fail;

// IDs and option order are persistent. Give a changed question a new ID.
public final class QuizCatalog {
  private QuizCatalog() {}

  public record Question(String id, String text, List<String> options) {}
  public record Quiz(String id, String title, String description, List<Question> questions) {}

  private static Question question(String id, String text, String... options) {
    return new Question(id, text, List.of(options));
  }

  public static final List<Quiz> ALL = List.of(
    new Quiz("leisure", "Свободный вечер", "Что нас увлекает и куда хочется пойти вместе", List.of(
      question("evening", "Вечер пятницы свободен. Куда идём?",
          "На концерт в маленьком клубе", "В кино на поздний сеанс", "Гулять по ночному городу"),
      question("learn", "На какой мастер-класс пойдёшь за компанию?",
          "Снимем короткий фильм", "Приготовим домашнюю пасту", "Соберём своего робота"),
      question("trip", "Есть два дня и билет в любой город. Что в планах?",
          "Поход с видом на горы", "Музеи и книжные лавки", "Местная кухня и рынки"),
      question("share", "Чем хочется поделиться после классного дня?",
          "Треком, который весь день на повторе", "Смешной историей", "Любимой фотографией"))),
    new Quiz("social", "Как мы общаемся", "От первого сообщения до разговора по душам", List.of(
      question("intro", "Ты в новой компании. С чего начнёшь?",
          "Познакомлюсь со всеми", "Найду одного собеседника", "Сначала послушаю остальных"),
      question("support", "День был тяжёлым. Что поможет?",
          "Когда меня просто выслушают", "Совместный поиск решения", "Немного времени наедине"),
      question("contact", "Как приятнее оставаться на связи?",
          "Обмениваться короткими сообщениями", "Созваниваться по вечерам", "Видеться лично"),
      question("talk", "О чём легко проговорить до утра?",
          "О мечтах и планах", "О смешных случаях из жизни", "О том, как устроен мир"))),
    new Quiz("rhythm", "Твой ритм", "Привычки, спонтанность и время для себя", List.of(
      question("energy", "Когда у тебя больше всего сил?",
          "С самого утра", "Днём, когда всё в движении", "Ближе к ночи"),
      question("plans", "Как организуем поездку?",
          "Заранее составим маршрут", "Выберем пару главных мест", "Решим всё на месте"),
      question("rest", "Как лучше перезагрузиться после долгой недели?",
          "Устроить активный выходной", "Собрать друзей дома", "Побыть в тишине"),
      question("change", "Наше любимое кафе закрыто. Что дальше?",
          "Пойдём в другое знакомое место", "Заглянем в новое кафе", "Купим продукты и устроим пикник")))
  );

  public static Quiz require(String id) {
    return ALL.stream().filter(q -> q.id().equals(id)).findFirst()
        .orElseThrow(() -> fail(404, "Тест не найден"));
  }
}
