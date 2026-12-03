package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;

import org.junit.jupiter.api.Test;

public class Day02 {

  record Pair(char a, char b) {}

  static long solve1(String input) {
    var distances = calculateDistances();

    var current = 'r';
    var sum = 0;
    for (char c : input.toCharArray()) {
      sum += distances.get(new Pair(current, c));
      current = c;
    }
    return sum;
  }

  static long solve2(String input) {
    var distances = calculateDistances();

    var charCounts = new HashMap<Character, Integer>();
    for (char c : input.toCharArray()) {
      charCounts.compute(c, (k, v) -> v == null ? 1 : v + 1);
    }

    var sum = 0;
    var current = 'r';
    while (!charCounts.isEmpty()) {
      var from = current;
      // We could optimize this by precomputing the next best choices for each possible "from"
      // instead of computing it each time.
      var max =
          charCounts.keySet().stream()
              .map(k -> Map.entry(k, distances.get(new Pair(from, k))))
              .max(Map.Entry.comparingByValue())
              .get();
      current = max.getKey();
      sum += max.getValue();
      charCounts.compute(current, (k, v) -> v == 1 ? null : v - 1);
    }

    return sum;
  }

  private static HashMap<Pair, Integer> calculateDistances() {
    var s = "roygbv";
    var distances = new HashMap<Pair, Integer>();
    for (char from : s.toCharArray()) {
      for (char to : s.toCharArray()) {
        var p = new Pair(from, to);
        var i1 = s.indexOf(from);
        var i2 = s.indexOf(to);
        int distance;
        if (i1 < i2) {
          distance = i2 - i1;
        } else {
          // Wrap around
          distance = s.length() - i1 + i2;
        }
        distances.put(p, distance);
      }
    }
    return distances;
  }

  @Test
  void example() {
    assertEquals(16, solve1("obbvb"));
    assertEquals(11, solve1("roygbv"));
    assertEquals(30, solve1("vbgyor"));
    assertEquals(35, solve1("vvvvvv"));

    assertEquals(32, solve2("rybryb"));
    assertEquals(33, solve2("vrvbvg"));
    assertEquals(55, solve2("groovyyoyo"));
    assertEquals(103, solve2("roygbvroygbvroygbv"));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day02.txt")).trim();
    assertEquals(3544, solve1(input));
    assertEquals(5683, solve2(input));
  }
}
