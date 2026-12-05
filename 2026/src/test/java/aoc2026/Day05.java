package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;
import org.junit.jupiter.api.Test;

public class Day05 {

  sealed interface Button {

    int apply(int current);

    static Button parse(String s) {
      s = s.replaceAll("[\\[\\]]", "");
      if (s.equals("oct")) {
        return new Oct();
      } else if (s.equals("bksp")) {
        return new Bksp();
      }
      var nums = Parsing.numbers(s);
      if (s.startsWith("*")) {
        return new Multiply(nums.getFirst());
      } else if (s.startsWith("/")) {
        return new Divide(nums.getFirst());
      } else if (s.contains("->")) {
        var parts = s.split("->");
        return new Replace(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
      } else {
        return new Append(nums.getFirst());
      }
    }

    record Append(int digit) implements Button {
      @Override
      public int apply(int current) {
        return current * 10 + digit;
      }
    }

    record Multiply(int value) implements Button {
      @Override
      public int apply(int current) {
        return current * value;
      }
    }

    record Divide(int value) implements Button {
      @Override
      public int apply(int current) {
        return current / value;
      }
    }

    record Replace(int from, int to) implements Button {
      @Override
      public int apply(int current) {
        return Integer.parseInt(
            String.valueOf(current).replace(String.valueOf(from), String.valueOf(to)));
      }
    }

    record Oct() implements Button {
      @Override
      public int apply(int current) {
        return Integer.parseInt(Integer.toString(current, 8));
      }
    }

    record Bksp() implements Button {
      @Override
      public int apply(int current) {
        return current / 10;
      }
    }
  }

  static long solve1(String input) {
    var parts = input.split(" ");
    var buttons = Arrays.stream(parts).map(Button::parse).toList();
    var values = new HashSet<Integer>();
    values.add(0);
    for (int i = 0; i < 3; i++) {
      for (var value : Set.copyOf(values)) {
        for (var button : buttons) {
          var newValue = button.apply(value);
          values.add(newValue);
        }
      }
    }
    return values.stream().mapToInt(Integer::valueOf).sum();
  }

  static long solve2(String input) {
    var parts = input.split(" ");
    var buttons = Arrays.stream(parts).map(Button::parse).toList();
    var values = new HashSet<Integer>();
    values.add(0);
    var queue = new ArrayDeque<Integer>();
    queue.add(0);
    while (!queue.isEmpty()) {
      var value = queue.poll();
      for (var button : buttons) {
        var newValue = button.apply(value);
        if (newValue >= 10000) {
          continue;
        }
        if (values.add(newValue)) {
          queue.add(newValue);
        }
      }
    }
    return values.stream().mapToInt(Integer::valueOf).sum();
  }

  @Test
  void example() {
    var s = "[9] [*9] [/2] [1->9] [oct] [bksp]";
    assertEquals(4268, solve1(s));
    assertEquals(35332647, solve2(s));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day05.txt"));
    assertEquals(14771, solve1(input));
    assertEquals(43203833, solve2(input));
  }
}
