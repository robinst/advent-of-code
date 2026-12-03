package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;
import org.junit.jupiter.api.Test;

public class Day03 {

  enum Cell {
    TREE,
  }

  static long solve1(String input) {
    var grid = Grid.parse(input, s -> s.equals("#") ? Cell.TREE : null);
    var bounds = grid.cellBounds();
    return grid.cells().keySet().stream()
        .mapToInt(p -> {
          var squares = 0;
          // TODO: Could limit this more
          for (var size = 1; size < bounds.width(); size++) {
            if (grid.contains(new Pos(p.x() + size, p.y()))
                && grid.contains(new Pos(p.x(), p.y() + size))
                && grid.contains(new Pos(p.x() + size, p.y() + size))) {
              squares++;
            }
          }
          return squares;
        })
        .sum();
  }

  static long solve2(String input) {
    var grid = Grid.parse(input, s -> s.equals("#") ? Cell.TREE : null);
    var bounds = grid.cellBounds();
    return bounds
        .allPositions()
        .mapToInt(p -> {
          var squares = 0;
          for (var size = 1; size < bounds.width(); size++) {
            var a = p;
            var b = p.plus(new Pos(size, 0));
            var c = p.plus(new Pos(size, size));
            var d = p.plus(new Pos(0, size));

            for (var rotation = 0; rotation < size; rotation++) {
              if (grid.contains(a) && grid.contains(b) && grid.contains(c) && grid.contains(d)) {
                squares++;
              }
              a = a.plus(new Pos(1, 0));
              b = b.plus(new Pos(0, 1));
              c = c.plus(new Pos(-1, 0));
              d = d.plus(new Pos(0, -1));
            }
          }
          return squares;
        })
        .sum();
  }

  @Test
  void example() {
    assertEquals(
        1,
        solve1(
            """
            #...#
            .....
            .....
            .....
            #...#
            """));
    assertEquals(
        1,
        solve1(
            """
            .#..#
            .....
            .....
            .#..#
            .....
            """));
    assertEquals(
        1,
        solve1(
            """
            .....
            .....
            .##..
            .##..
            .....
            """));
    assertEquals(
        1,
        solve1(
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
            """));
    assertEquals(
        2,
        solve1(
            """
            #..#
            .##.
            .##.
            #..#
            """));
    assertEquals(
        2,
        solve1(
            """
            #...#
            .....
            ..#.#
            .....
            #.#.#
            """));
    assertEquals(
        2,
        solve1(
            """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
            """));
    assertEquals(
        2,
        solve1(
            """
            .##..
            .##.#
            .....
            #.##.
            ..##.
            """));
    assertEquals(
        5,
        solve1(
            """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
            """));
    assertEquals(
        30,
        solve1(
            """
            #####
            #####
            #####
            #####
            #####
            """));

    assertEquals(
        1,
        solve2(
            """
            #...#
            .....
            .....
            .....
            #...#
            """));
    assertEquals(
        1,
        solve2(
            """
            .#...
            ....#
            .....
            #....
            ...#.
            """));
    assertEquals(
        1,
        solve2(
            """
            ..#..
            .....
            #...#
            .....
            ..#..
            """));
    assertEquals(
        1,
        solve2(
            """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
            """));
    assertEquals(
        6,
        solve2(
            """
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
            """));
    assertEquals(
        6,
        solve2(
            """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
            """));
    assertEquals(
        5,
        solve2(
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
            """));
    assertEquals(
        196,
        solve2(
            """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
            """));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day03.txt"));
    assertEquals(390, solve1(input));
    assertEquals(2408, solve2(input));
  }
}
