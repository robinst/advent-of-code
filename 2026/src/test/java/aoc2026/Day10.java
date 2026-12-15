package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;
import org.junit.jupiter.api.Test;

public class Day10 {

  enum Tile {
    PATH,
    ROBOT,
    SHELTER;

    @Override
    public String toString() {
      return switch (this) {
        case PATH -> ".";
        case ROBOT -> "@";
        case SHELTER -> "S";
      };
    }

    static Tile parse(String s) {
      return Arrays.stream(Tile.values())
          .filter(t -> t.toString().equals(s))
          .findFirst()
          .orElse(null);
    }
  }

  static long solve1(String input) {
    var parts = input.split("\n\n");
    return Arrays.stream(parts).mapToLong(Day10::solveRegion1).reduce(1, (a, b) -> a * b);
  }

  static long solveRegion1(String part) {
    var grid = Grid.parse(part, Tile::parse);
    var robots = grid.cells().entrySet().stream().filter(e -> e.getValue() == Tile.ROBOT).toList();
    var sum = 0L;
    for (var robot : robots) {
      sum += fewestInstructions(grid, robot.getKey());
    }
    return sum;
  }

  static long fewestInstructions(Grid<Tile> grid, Pos robot) {
    var visited = new HashSet<Pos>();
    var queue = new ArrayList<Pos>();
    queue.add(robot);
    var steps = 1L;
    while (true) {
      var nextQueue = new ArrayList<Pos>();
      for (var pos : queue) {
        visited.add(pos);
        for (var neighbor : pos.neighbors()) {
          if (visited.contains(neighbor)) {
            continue;
          }
          var tile = grid.getOrDefault(neighbor, null);
          if (tile == Tile.SHELTER) {
            return steps;
          } else if (tile == Tile.PATH) {
            nextQueue.add(neighbor);
          }
        }
      }
      queue = nextQueue;
      steps++;
    }
  }

  static long solve2(String input) {
    var parts = input.split("\n\n");
    return Arrays.stream(parts).mapToLong(Day10::solveRegion2).reduce(1, (a, b) -> a * b);
  }

  record State(List<Pos> positions) {}

  // A* algorithm
  static long solveRegion2(String part) {
    var grid = Grid.parse(part, Tile::parse);

    var shelters =
        grid.cells().entrySet().stream()
            .filter(e -> e.getValue() == Tile.SHELTER)
            .map(Map.Entry::getKey)
            .toList();

    var distances = new HashMap<Pos, Integer>();
    for (var shelter : shelters) {
      distances.putAll(distanceToShelter(grid, shelter));
    }

    var robots =
        grid.cells().entrySet().stream()
            .filter(e -> e.getValue() == Tile.ROBOT)
            .map(Map.Entry::getKey)
            .toList();
    var startState = new State(robots);

    var gScore = new HashMap<State, Integer>();
    gScore.put(startState, 0);

    var fScore = new HashMap<State, Integer>();
    fScore.put(startState, distance(distances, robots));

    var queue = new PriorityQueue<State>(Comparator.comparing(fScore::get));
    queue.add(startState);
    while (!queue.isEmpty()) {
      var state = queue.remove();

      if (state.positions.equals(shelters)) {
        var score = gScore.get(state);
        System.out.println(score);
        return score;
      }
      for (var direction : Direction.values()) {
        var newPositions = new ArrayList<Pos>(robots.size());
        for (var pos : state.positions) {
          var next = pos.plus(direction.pos());
          if (!grid.contains(next)) {
            // Stays still
            next = pos;
          }
          newPositions.add(next);
        }
        if (newPositions.equals(state.positions)) {
          continue;
        }
        var newState = new State(newPositions);
        var score = gScore.get(state) + 1;
        if (!gScore.containsKey(newState) || score < gScore.get(newState)) {
          gScore.put(newState, score);
          fScore.put(newState, score + distance(distances, newPositions));
          if (!queue.contains(newState)) {
            queue.add(newState);
          }
        }
      }
    }
    return Long.MAX_VALUE;
  }

  static Map<Pos, Integer> distanceToShelter(Grid<Tile> grid, Pos shelter) {
    var distances = new HashMap<Pos, Integer>();
    var queue = new ArrayList<Pos>();
    queue.add(shelter);
    var steps = 0;
    while (!queue.isEmpty()) {
      var nextQueue = new ArrayList<Pos>();
      for (var pos : queue) {
        distances.put(pos, steps);
        for (var neighbor : pos.neighbors()) {
          if (distances.containsKey(neighbor)) {
            continue;
          }
          var tile = grid.getOrDefault(neighbor, null);
          if (tile != null) {
            nextQueue.add(neighbor);
          }
        }
      }
      queue = nextQueue;
      steps++;
    }
    return distances;
  }

  static int distance(Map<Pos, Integer> distances, List<Pos> positions) {
    // Distance heuristic needs to be admissible, meaning it never overestimates the true remaining
    // cost. So use max (not sum or min).
    return positions.stream().mapToInt(distances::get).max().getAsInt();
  }

  @Test
  void example() {
    var s =
        """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################

        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################

        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
        """;
    assertEquals(48384, solve1(s));
    assertEquals(21L * 16 * 34, solve2(s));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day10.txt"));
    assertEquals(34637611008L, solve1(input));
    assertEquals(635796000L, solve2(input));
  }
}
