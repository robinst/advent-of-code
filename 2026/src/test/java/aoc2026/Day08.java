package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.*;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

public class Day08 {

  static String solve(String seed, long start, int length) {
    var s = new StringBuilder();
    for (long i = start - 1; i < start + length - 1; i++) {
      s.append(get(seed, i));
    }
    return s.toString();
  }

  static String get(String seed, long index) {
    var seedLength = (long) seed.length();
    if (index < seedLength) {
      return seed.substring((int) index, (int) index + 1);
    } else {
      long x = index - seedLength;
      // Inverse triangular number formula to get the slice number
      var slice = (((long) Math.floor(Math.sqrt(8 * x + 1))) - 1) / 2;
      var sliceEnd = (slice + 1) * (slice + 2) / 2 - 1;
      var offset = sliceEnd - x;
      return get(seed, slice + offset);
    }
  }

  @Test
  void example() {
    assertEquals("a", get("abcde", 5));
    assertEquals("c", get("abcde", 6));
    assertEquals("b", get("abcde", 7));
    assertEquals("e", get("abcde", 8));
    assertEquals("d", get("abcde", 9));
    assertEquals("c", get("abcde", 10));
    assertEquals("c", get("abcde", 11));
    assertEquals("a", get("abcde", 12));
    assertEquals("e", get("abcde", 13));
    assertEquals("d", get("abcde", 14));
    assertEquals("dceacbed", solve("abcde", 60, 8));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day08.txt"));
    var matcher = Pattern.compile("Seed: (\\w+)").matcher(input);
    assertTrue(matcher.find());
    var seed = matcher.group(1);
    var numbers = Parsing.numbers(input);
    var start = numbers.get(0);
    var length = numbers.get(1);
    assertEquals("stbgfjqgvstqfjvs", solve(seed, start, length));
    assertEquals("gfjvvgqtbjvstbgf", solve(seed, start + 100_000_000_000_000L, length));
  }
}
