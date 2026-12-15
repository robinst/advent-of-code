package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.*;
import java.util.regex.Pattern;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

public class Day11 {

  enum Comparison {
    LESS_THAN,
    GREATER_THAN
  }

  record Condition(Comparison comparison, long value) {

    boolean matches(long acc) {
      return switch (comparison) {
        case LESS_THAN -> acc < value;
        case GREATER_THAN -> acc > value;
      };
    }
  }

  sealed interface Instruction {

    Condition condition();

    long apply(long acc);

    long reverse(long value);

    record Plus(long value, Condition condition) implements Instruction {
      @Override
      public long apply(long acc) {
        return acc + value;
      }

      @Override
      public long reverse(long accAfter) {
        return accAfter - value;
      }
    }

    record Minus(long value, Condition condition) implements Instruction {
      @Override
      public long apply(long acc) {
        return value - acc;
      }

      @Override
      public long reverse(long accAfter) {
        return value - accAfter;
      }
    }
  }

  /**
   * @param from from (inclusive)
   * @param to to (inclusive)
   */
  record Range(long from, long to) implements Comparable<Range> {

    static Range of(long a, long b) {
      if (a <= b) {
        return new Range(a, b);
      } else {
        return new Range(b, a);
      }
    }

    Range lessThan(long value) {
      var f = Math.min(from, value);
      var t = Math.min(to, value - 1);
      if (f <= t) {
        return Range.of(f, t);
      }
      return null;
    }

    Range greaterThan(long value) {
      var f = Math.max(from, value + 1);
      var t = Math.max(to, value);
      if (f <= t) {
        return Range.of(f, t);
      }
      return null;
    }

    long size() {
      return to - from + 1;
    }

    @Override
    public int compareTo(Range o) {
      var first = Long.compare(from, o.from);
      if (first != 0) {
        return first;
      }
      return Long.compare(to, o.to);
    }
  }

  static final Pattern PLUS = Pattern.compile("acc \\+ ([-\\d]+)");
  static final Pattern MINUS = Pattern.compile("([-\\d]+) - acc");

  static long solve1(String input) {
    var instructions = parse(input);
    return run(instructions, 2026);
  }

  private static List<Instruction> parse(String input) {
    return input
        .lines()
        .<Instruction>map(l -> {
          Condition condition = null;
          if (l.contains(" if ")) {
            var rest = l.split(" if ")[1];
            var comparison = rest.contains("<") ? Comparison.LESS_THAN : Comparison.GREATER_THAN;
            condition = new Condition(comparison, Parsing.numbersLong(rest).getFirst());
          }
          var plusMatcher = PLUS.matcher(l);
          if (plusMatcher.find()) {
            var num = Long.parseLong(plusMatcher.group(1));
            return new Instruction.Plus(num, condition);
          }
          var minusMatcher = MINUS.matcher(l);
          if (minusMatcher.find()) {
            var num = Long.parseLong(minusMatcher.group(1));
            return new Instruction.Minus(num, condition);
          }
          throw new IllegalArgumentException("Can't parse");
        })
        .toList();
  }

  private static long run(List<Instruction> instructions, long acc) {
    for (var instruction : instructions) {
      var condition = instruction.condition();
      if (condition != null) {
        if (!condition.matches(acc)) {
          continue;
        }
      }
      acc = instruction.apply(acc);
    }
    return acc;
  }

  static long solve2(String input) {
    var instructions = parse(input);

    var candidates = new TreeSet<Range>();
    candidates.add(Range.of(2026L, 2026L));
    for (var ins : instructions.reversed()) {
      var condition = ins.condition();
      var newCandidates = new TreeSet<Range>();
      for (var candidate : candidates) {
        if (condition == null) {
          var a = ins.reverse(candidate.from);
          var b = ins.reverse(candidate.to);
          newCandidates.add(Range.of(a, b));
        } else {
          var acc = Range.of(ins.reverse(candidate.from), ins.reverse(candidate.to));
          var value = condition.value;
          switch (condition.comparison) {
            case GREATER_THAN -> {
              // >
              var gt = acc.greaterThan(value);
              if (gt != null) {
                newCandidates.add(gt);
              }

              // <=
              var lte = candidate.lessThan(value + 1);
              if (lte != null) {
                newCandidates.add(lte);
              }
            }
            case LESS_THAN -> {
              // <
              var lt = acc.lessThan(value);
              if (lt != null) {
                newCandidates.add(lt);
              }

              // >=
              var gte = candidate.greaterThan(value - 1);
              if (gte != null) {
                newCandidates.add(gte);
              }
            }
          }
        }
      }
      candidates = mergeRanges(newCandidates);
    }
    return candidates.stream().mapToLong(Range::size).sum();
  }

  private static TreeSet<Range> mergeRanges(TreeSet<Range> ranges) {
    var merged = new TreeSet<Range>();
    Range previous = null;
    for (var candidate : ranges) {
      if (previous == null) {
        previous = candidate;
      } else {
        if (previous.to + 1 >= candidate.from) {
          previous = Range.of(previous.from, Math.max(candidate.to, previous.to));
        } else {
          merged.add(previous);
          previous = candidate;
        }
      }
    }
    merged.add(previous);
    return merged;
  }

  @Test
  void example() {
    var s =
        """
        acc = acc + 48 if acc < 460
        acc = 1538 - acc
        acc = 2109 - acc if acc > 1055
        acc = acc + 513
        acc = acc + -8 if acc > 1554
        acc = 3937 - acc
        acc = 4773 - acc if acc > 2385
        acc = acc + 1 if acc > 2380
        acc = 4765 - acc if acc < 2382
        acc = acc + -1 if acc < 2384
        acc = 4769 - acc if acc < 2385
        acc = acc + -359
        """;
    assertEquals(3545, solve1(s));
    assertEquals(40, solve2(s));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day11.txt"));
    assertEquals(243519739, solve1(input));
    assertEquals(213082078246984L, solve2(input));
  }

  @Test
  void testRanges() {
    assertEquals(Range.of(2, 2), Range.of(2, 2).lessThan(3));
    assertNull(Range.of(2, 2).lessThan(2));
    assertEquals(Range.of(2, 4), Range.of(2, 4).lessThan(5));
    assertEquals(Range.of(2, 3), Range.of(2, 4).lessThan(4));
    assertEquals(Range.of(2, 2), Range.of(2, 4).lessThan(3));
    assertNull(Range.of(2, 4).lessThan(2));
    assertNull(Range.of(2, 4).lessThan(1));

    assertEquals(Range.of(2, 4), Range.of(2, 4).greaterThan(0));
    assertEquals(Range.of(2, 4), Range.of(2, 4).greaterThan(1));
    assertEquals(Range.of(3, 4), Range.of(2, 4).greaterThan(2));
    assertEquals(Range.of(4, 4), Range.of(2, 4).greaterThan(3));
    assertNull(Range.of(2, 4).greaterThan(4));
  }
}
