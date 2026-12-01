package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

public class Day01 {

  static long solve1(String input) {
    return solve(input, Map.Entry.comparingByValue(Comparator.reverseOrder()));
  }

  static long solve2(String input) {
    return solve(input, Map.Entry.comparingByValue(Comparator.naturalOrder()));
  }

  private static int solve(String input, Comparator<Map.Entry<Integer, Long>> comparator) {
    var numbers = Parsing.numbers(input);
    var counts = numbers.stream().collect(Collectors.groupingBy(n -> n, Collectors.counting()));
    return counts.entrySet().stream()
        .sorted(comparator)
        .limit(3)
        .mapToInt(Map.Entry::getKey)
        .reduce(1, (a, b) -> a * b);
  }

  @Test
  void example() {
    var s =
        """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
        """;
    assertEquals(186276, solve1(s));
    assertEquals(193050, solve2(s));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day01.txt"));
    assertEquals(108962172, solve1(input));
    assertEquals(7919340, solve2(input));
  }
}
