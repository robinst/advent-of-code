package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;
import java.util.stream.Collectors;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

public class Day06 {

  record Grid(Map<Integer, Pos> nodeToPosition) {}

  static long solve1(String input) {
    var edges = parse(input);
    var current =
        edges.entrySet().stream()
            .filter(v -> v.getValue().size() == 2)
            .map(Map.Entry::getKey)
            .toList();
    var visited = new LinkedHashSet<>(current);
    while (!current.isEmpty()) {
      var next = new ArrayList<Integer>();
      for (var node : current) {
        var neighbors = edges.get(node);
        for (var neighbor : neighbors) {
          if (visited.add(neighbor)) {
            next.add(neighbor);
          }
        }
      }
      current = next;
    }
    return visited.getLast();
  }

  static String solve2(String input, Pos pos1, Pos pos2, Pos pos3, int id) {
    var edges = parse(input);
    var starts =
        edges.entrySet().stream()
            .filter(v -> v.getValue().size() == 2)
            .map(Map.Entry::getKey)
            .toList();

    var diff12 = pos1.minus(pos2);
    var diff13 = pos1.minus(pos3);

    for (var flip : Set.of(true, false)) {
      for (var start : starts) {
        var grid = grid(edges, start, flip);
        var p1 = grid.nodeToPosition.get(1);
        var p2 = grid.nodeToPosition.get(2);
        var p3 = grid.nodeToPosition.get(3);
        var d12 = p1.minus(p2);
        var d13 = p1.minus(p3);
        if (d12.equals(diff12) && d13.equals(diff13)) {
          var p = grid.nodeToPosition.get(id);
          var result = pos1.minus(p1).plus(p);
          return result.x() + "," + result.y();
        }
      }
    }
    throw new IllegalArgumentException("No solution found");
  }

  private static Grid grid(Map<Integer, List<Integer>> edges, Integer start, boolean flip) {
    // Starting from one corner, we assign it (0, 0) and we're building the grid
    var nodeToPosition = new HashMap<Integer, Pos>();
    var startPos = new Pos(0, 0);
    nodeToPosition.put(start, startPos);

    var current = new HashSet<Integer>();
    current.add(start);
    var visited = new HashSet<>(current);
    while (!current.isEmpty()) {
      var next = new HashSet<Integer>();
      for (var node : current) {
        var neighbors = edges.get(node);
        for (var neighbor : neighbors) {
          if (!visited.add(neighbor)) {
            continue;
          }
          // First time visiting neighbor, assign position
          Pos pos;
          if (current.contains(start)) {
            // For the first nodes after the corner, we can go either way
            if (nodeToPosition.size() == 1) {
              pos = startPos.plus(flip ? new Pos(1, 0) : new Pos(0, 1));
            } else {
              pos = startPos.plus(flip ? new Pos(0, 1) : new Pos(1, 0));
            }
          } else {
            var topLeft =
                current.stream()
                    .filter(n -> edges.get(n).contains(neighbor))
                    .map(nodeToPosition::get)
                    .toList();
            if (topLeft.size() == 2) {
              // Reachable from 2 other nodes, so they are the top/left nodes
              pos =
                  new Pos(
                      Math.max(topLeft.get(0).x(), topLeft.get(1).x()),
                      Math.max(topLeft.get(0).y(), topLeft.get(1).y()));
            } else if (topLeft.size() == 1) {
              // Reachable from only 1 node, so must be on the border (either horizontal or
              // vertical)
              var n = topLeft.getFirst();
              if (n.x() == 0) {
                pos = new Pos(0, n.y() + 1);
              } else if (n.y() == 0) {
                pos = new Pos(n.x() + 1, 0);
              } else {
                throw new IllegalArgumentException("Unexpected neighbors");
              }
            } else {
              throw new IllegalArgumentException("Unexpected grid");
            }
          }
          nodeToPosition.put(neighbor, pos);
          next.add(neighbor);
        }
      }
      current = next;
    }
    return new Grid(nodeToPosition);
  }

  private static Map<Integer, List<Integer>> parse(String input) {
    var edges = new HashMap<Integer, List<Integer>>();
    for (var line : input.lines().toList()) {
      var parts = line.split("-");
      var from = Integer.parseInt(parts[0]);
      var toParts = parts[1].split(",");
      for (var toPart : toParts) {
        var to = Integer.parseInt(toPart);
        edges.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
        edges.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
      }
    }
    return edges;
  }

  @Test
  void example() {
    var s =
        """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
        """;
    assertEquals(6, solve1(s));
    assertEquals("12,22", solve2(s, new Pos(11, 20), new Pos(10, 22), new Pos(12, 20), 7));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day06.txt"));
    assertEquals(397, solve1(input));

    // The light with ID 1 goes at coordinates 47,30.
    // The light with ID 2 goes at coordinates 29,59.
    // The light with ID 3 goes at coordinates 56,35.
    var pos1 = new Pos(47, 30);
    var pos2 = new Pos(29, 59);
    var pos3 = new Pos(56, 35);
    assertEquals("27,49", solve2(input, pos1, pos2, pos3, 2026));
  }
}
