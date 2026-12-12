package ru.nexus.service;

import java.text.Normalizer;
import java.util.*;

final class WordPieceTokenizer {
  private final Map<String, Integer> vocabulary = new HashMap<>();

  WordPieceTokenizer(List<String> words) {
    for (int i = 0; i < words.size(); i++) vocabulary.put(words.get(i), i);
  }

  int id(String token) {
    return vocabulary.get(token);
  }

  public List<Long> tokenize(String text) {
    var clean = new StringBuilder();
    Normalizer.normalize(text, Normalizer.Form.NFC)
      .codePoints()
      .forEach(cp -> {
        if (
          Character.isWhitespace(cp) || Character.isSpaceChar(cp)
        ) clean.append(' ');
        else if (
          Character.getType(cp) == Character.CONTROL ||
          Character.getType(cp) == Character.FORMAT ||
          cp == 0 ||
          cp == 0xfffd
        ) {
        } else if (punctuation(cp) || chinese(cp)) clean
          .append(' ')
          .appendCodePoint(cp)
          .append(' ');
        else clean.appendCodePoint(cp);
      });
    List<Long> result = new ArrayList<>();
    for (String word : clean.toString().trim().split(" +")) {
      if (word.isEmpty()) continue;
      if (word.codePointCount(0, word.length()) > 100) {
        result.add((long) vocabulary.get("[UNK]"));
        continue;
      }
      List<Long> pieces = new ArrayList<>();
      int start = 0;
      boolean unknown = false;
      while (start < word.length()) {
        int end = word.length();
        Integer found = null;
        while (end > start) {
          found = vocabulary.get(
            (start == 0 ? "" : "##") + word.substring(start, end)
          );
          if (found != null) break;
          end = word.offsetByCodePoints(end, -1);
        }
        if (found == null) {
          unknown = true;
          break;
        }
        pieces.add(found.longValue());
        start = end;
      }
      if (unknown) result.add((long) vocabulary.get("[UNK]"));
      else result.addAll(pieces);
    }
    return result;
  }

  private static boolean punctuation(int cp) {
    int t = Character.getType(cp);
    return (
      (cp >= 33 && cp <= 47) ||
      (cp >= 58 && cp <= 64) ||
      (cp >= 91 && cp <= 96) ||
      (cp >= 123 && cp <= 126) ||
      t == Character.CONNECTOR_PUNCTUATION ||
      t == Character.DASH_PUNCTUATION ||
      t == Character.START_PUNCTUATION ||
      t == Character.END_PUNCTUATION ||
      t == Character.INITIAL_QUOTE_PUNCTUATION ||
      t == Character.FINAL_QUOTE_PUNCTUATION ||
      t == Character.OTHER_PUNCTUATION
    );
  }

  private static boolean chinese(int cp) {
    return (
      (cp >= 0x4e00 && cp <= 0x9fff) ||
      (cp >= 0x3400 && cp <= 0x4dbf) ||
      (cp >= 0x20000 && cp <= 0x2fa1f) ||
      (cp >= 0xf900 && cp <= 0xfaff)
    );
  }

}
