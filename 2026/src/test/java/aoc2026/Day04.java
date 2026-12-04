package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

public class Day04 {

  static long solve1(String input) {
    return input.lines().mapToLong(line -> solveLine(line.trim())).sum();
  }

  static long solve2(String input) {
    var joined = input.lines().map(String::trim).collect(Collectors.joining(""));
    return solveLine(joined);
  }

  static long solveLine(String line) {
    var uniques = new HashSet<Character>();
    for (char ch : line.toCharArray()) {
      if (ch != '?') {
        uniques.add(ch);
      }
    }

    if (uniques.isEmpty()) {
      return 1;
    }

    for (int length = uniques.size(); length < line.length(); length++) {
      if (lineWorks(length, line)) {
        return length;
      }
    }

    return line.length();
  }

  static boolean lineWorks(int length, String line) {
    for (int i = 0; i < length; i++) {
      if (!characterWorks(i, length, line)) {
        return false;
      }
    }
    return true;
  }

  static boolean characterWorks(int start, int length, String line) {
    var previous = '?';
    for (int i = start; i < line.length(); i += length) {
      var ch = line.charAt(i);
      if (ch != '?') {
        if (previous != '?' && ch != previous) {
          return false;
        }
        previous = ch;
      }
    }
    return true;
  }

  @Test
  void example() {
    var s =
        """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
        """;
    assertEquals(16, solve1(s));

    var s2 =
        """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
        """;
    assertEquals(16, solve2(s2));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day04.txt"));
    assertEquals(7936, solve1(input));
    assertEquals(1532, solve2(input));
  }
}
