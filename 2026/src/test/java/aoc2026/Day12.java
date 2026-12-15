package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;

import org.junit.jupiter.api.Test;

public class Day12 {

  enum Tile {
    EMPTY;

    @Override
    public String toString() {
      return ".";
    }
  }

  record Room(String name, Grid<String> recursive, Grid<Tile> mundane) {}

  record Traverses(Map<Set<Direction>, Long> traverses) {}

  static long solve(String input) {
    var puzzle = parse(input);
    var traverses = new HashMap<String, Traverses>();
    for (var room : puzzle) {
      var t = mundaneTraverses(room.mundane);
      traverses.put(room.name, t);
    }

    for (var i = 0; i < 9; i++) {
      var newTraverses = new HashMap<String, Traverses>();
      for (var room : puzzle) {
        // System.out.println();
        // System.out.println(room.name);
        var p = recursiveTraverses(room.recursive, traverses);
        // System.out.println(p);
        newTraverses.put(room.name, p);
      }
      traverses = newTraverses;
    }
    return traverses.get("T").traverses.get(Set.of(Direction.LEFT, Direction.RIGHT));
  }

  static List<Room> parse(String input) {
    var rooms = input.split("\n\n\n");
    var result = new ArrayList<Room>();
    for (var room : rooms) {
      var parts = room.split("\n\n");
      var name = parts[0].substring(6, 7);
      var recursive = Grid.parse(parts[1], s -> s);
      var mundane = Grid.parse(parts[2], s -> s.equals(".") ? Tile.EMPTY : null);
      result.add(new Room(name, recursive, mundane));
    }
    return result;
  }

  static Traverses mundaneTraverses(Grid<Tile> grid) {
    var bounds = grid.gridBounds();
    var entries = entryPoints(bounds);
    for (var borderPos : bounds.borderInside()) {
      var tile = grid.getOrDefault(borderPos, null);
      if (tile != null) {
        if (!entries.containsKey(borderPos)) {
          throw new IllegalStateException("Unexpected position " + borderPos);
        }
      }
    }

    var traverses = new HashMap<Set<Direction>, Long>();
    for (var entry : entries.entrySet()) {
      var pos = entry.getKey();
      var dir = entry.getValue();
      var paths = shortestPaths(grid, pos, entries.keySet());
      paths.forEach((endPos, length) -> {
        traverses.put(EnumSet.of(dir, entries.get(endPos)), length);
      });
    }
    return new Traverses(traverses);
  }

  /**
   * Entry points in the middle of the borders which all traverses land on. I don't think it would
   * be solvable without this constraint.
   */
  static Map<Pos, Direction> entryPoints(PosBounds bounds) {
    return Map.of(
        new Pos(0, bounds.height() / 2), Direction.LEFT,
        new Pos(bounds.maxX(), bounds.height() / 2), Direction.RIGHT,
        new Pos(bounds.width() / 2, 0), Direction.UP,
        new Pos(bounds.width() / 2, bounds.maxY()), Direction.DOWN);
  }

  // BFS because we have single steps. But could have used Dijkstra as well, oh well.
  static Map<Pos, Long> shortestPaths(Grid<Tile> grid, Pos start, Set<Pos> targets) {
    var visited = new HashSet<Pos>();
    var queue = new ArrayList<Pos>();
    queue.add(start);
    var steps = 1L;
    var lengths = new HashMap<Pos, Long>();
    while (!queue.isEmpty()) {
      var nextQueue = new ArrayList<Pos>();
      for (var pos : queue) {
        visited.add(pos);
        for (var neighbor : pos.neighbors()) {
          if (!grid.contains(neighbor)) {
            continue;
          }
          if (visited.contains(neighbor)) {
            continue;
          }
          if (targets.contains(neighbor)) {
            lengths.put(neighbor, steps);
          }
          nextQueue.add(neighbor);
        }
      }
      queue = nextQueue;
      steps++;
    }
    return lengths;
  }

  static Traverses recursiveTraverses(
      Grid<String> recursiveGrid, Map<String, Traverses> traverses) {
    var bounds = recursiveGrid.gridBounds();
    var maxX = bounds.maxX();
    var maxY = bounds.maxY();
    var potentialEntries = new HashSet<Edge>();
    for (var direction : Direction.values()) {
      var entries =
          switch (direction) {
            case UP -> new Pos(0, 0).straightLineToIncluding(new Pos(maxX, 0));
            case LEFT -> new Pos(0, 0).straightLineToIncluding(new Pos(0, maxY));
            case RIGHT -> new Pos(maxX, 0).straightLineToIncluding(new Pos(maxX, maxY));
            case DOWN -> new Pos(0, maxY).straightLineToIncluding(new Pos(maxX, maxY));
          };
      entries.forEach(entry -> potentialEntries.add(new Edge(direction, entry)));
    }
    var entryPoints = entryPoints(recursiveGrid.gridBounds());
    var resultTraverses = new HashMap<Set<Direction>, Long>();
    for (var entry : potentialEntries) {
      var distances = shortestPaths(recursiveGrid, traverses, entry, potentialEntries);
      distances.forEach((edge, distance) -> {
        if (!entryPoints.containsKey(edge.pos)) {
          throw new IllegalStateException("Unexpected entry/exit " + edge.pos);
        }
        resultTraverses.merge(
            Set.of(entry.direction, edge.direction),
            distance,
            (d1, d2) -> {
              if (!d1.equals(d2)) {
                // Make sure both directions match. Could also have avoided calculating these again,
                // but eh.
                throw new IllegalStateException("Distances not the same");
              }
              return d1;
            });
      });
    }
    return new Traverses(resultTraverses);
  }

  record Edge(Direction direction, Pos pos) {}

  // Dijkstra because we have different distances
  static Map<Edge, Long> shortestPaths(
      Grid<String> grid, Map<String, Traverses> traverses, Edge start, Set<Edge> potentialEnds) {
    var distances = new HashMap<Edge, Long>();
    distances.put(start, 0L);
    var queue = new PriorityQueue<Edge>(Comparator.comparing(distances::get));
    queue.add(start);
    var endDistances = new HashMap<Edge, Long>();
    while (!queue.isEmpty()) {
      var edge = queue.poll();
      var from = traverses.get(grid.getOrThrow(edge.pos));
      var entries =
          from.traverses.entrySet().stream()
              .filter(e -> e.getKey().contains(edge.direction))
              .toList();
      for (var entry : entries) {
        var direction = entry.getKey().stream().filter(d -> d != edge.direction).findFirst().get();
        var steps = entry.getValue();

        var edgeDistance = distances.get(edge);
        var nextDistance = edgeDistance + steps + 1;

        var potentialEnd = new Edge(direction, edge.pos);
        if (potentialEnds.contains(potentialEnd)) {
          endDistances.put(potentialEnd, edgeDistance + steps);
          continue;
        }

        var neighborPos = edge.pos.plus(direction.pos());
        var nextEdge = new Edge(direction.flip(), neighborPos);
        if (!grid.contains(neighborPos)) {
          continue;
        }

        if (!distances.containsKey(nextEdge) || nextDistance < distances.get(nextEdge)) {
          distances.put(nextEdge, nextDistance);
          queue.add(nextEdge);
        }
      }
    }
    return endDistances;
  }

  @Test
  void example() {
    var s =
        """
        Room "T":

        92tt9
        2929t
        TTt2T
        ttt29
        99t9t

        ##.##
        ##..#
        ..#..
        #...#
        ##.##


        Room "t":

        t9tt9
        9t2tt
        t9t9t
        tt22t
        9tt29

        ##.##
        ##..#
        ..#..
        #..##
        ##.##


        Room "9":

        92229
        ttt9t
        t2ttt
        t9t29
        9tt9t

        ##.##
        ###.#
        ..#..
        #.###
        ##.##


        Room "2":

        92299
        222t2
        222t2
        9t222
        29229

        ##.##
        #..##
        ..#..
        ##..#
        ##.##
        """;
    assertEquals(19472200L, solve(s));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day12.txt"));
    assertEquals(952603973905150L, solve(input));
  }
}
