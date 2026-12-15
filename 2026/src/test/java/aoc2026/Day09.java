package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.*;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

public class Day09 {

  enum Cell {
    OBSTRUCTION,
    VERTICAL,
    HORIZONTAL,
    DOWN_RIGHT,
    DOWN_LEFT,
    UP_RIGHT,
    UP_LEFT;

    static Cell parse(String s) {
      return switch (s) {
        case "#" -> Cell.OBSTRUCTION;
        case "|" -> Cell.VERTICAL;
        case "-" -> Cell.HORIZONTAL;
        case "F" -> Cell.DOWN_RIGHT;
        case "7" -> Cell.DOWN_LEFT;
        case "L" -> Cell.UP_RIGHT;
        case "J" -> Cell.UP_LEFT;
        default -> null;
      };
    }

    static Cell forDirections(Set<Direction> directions) {
      for (var cell : Cell.values()) {
        if (cell.connects().equals(directions)) {
          return cell;
        }
      }
      throw new IllegalArgumentException("Couldn't find cell for directions: " + directions);
    }

    Set<Direction> connects() {
      return switch (this) {
        case OBSTRUCTION -> Set.of();
        case VERTICAL -> Set.of(Direction.UP, Direction.DOWN);
        case HORIZONTAL -> Set.of(Direction.LEFT, Direction.RIGHT);
        case DOWN_RIGHT -> Set.of(Direction.DOWN, Direction.RIGHT);
        case DOWN_LEFT -> Set.of(Direction.DOWN, Direction.LEFT);
        case UP_RIGHT -> Set.of(Direction.UP, Direction.RIGHT);
        case UP_LEFT -> Set.of(Direction.UP, Direction.LEFT);
      };
    }

    Direction other(Direction a) {
      var results = connects().stream().filter(d -> d != a).toList();
      if (results.size() != 1) {
        throw new IllegalArgumentException("Invalid direction " + a + " on " + this);
      }
      return results.getFirst();
    }

    int printTime() {
      return switch (this) {
        case OBSTRUCTION -> 0;
        case VERTICAL -> 2;
        case HORIZONTAL -> 3;
        case DOWN_RIGHT -> 5;
        case DOWN_LEFT -> 7;
        case UP_RIGHT -> 11;
        case UP_LEFT -> 13;
      };
    }

    @Override
    public String toString() {
      return switch (this) {
        //        case OBSTRUCTION -> "#";
        case OBSTRUCTION -> "#";
        //        case VERTICAL -> "|";
        case VERTICAL -> "│";
        //        case HORIZONTAL -> "-";
        case HORIZONTAL -> "─";
        //        case DOWN_RIGHT -> "F";
        case DOWN_RIGHT -> "┌";
        //        case DOWN_LEFT -> "7";
        case DOWN_LEFT -> "┐";
        //        case UP_RIGHT -> "L";
        case UP_RIGHT -> "└";
        //        case UP_LEFT -> "J";
        case UP_LEFT -> "┘";
      };
    }
  }

  static long solve1(String input) {
    var grid = parse(input);

    var progressed = true;
    while (progressed) {
      progressed = false;
      for (var pos : grid.gridBounds().allPositions().toList()) {
        if (grid.cells().get(pos) != null) {
          continue;
        }

        // Could use getConnections from solve2 instead.
        var mustConnect = mustConnect(grid, pos);
        if (mustConnect.size() == 2) {
          var cell =
              Arrays.stream(Cell.values())
                  .filter(c -> c.connects().equals(mustConnect))
                  .findFirst()
                  .get();
          grid.cells().put(pos, cell);
          progressed = true;
        } else {
          var canConnect = possibleConnections(pos, grid);
          if (canConnect.size() == 2) {
            var cell =
                Arrays.stream(Cell.values())
                    .filter(c -> c.connects().equals(canConnect))
                    .findFirst()
                    .get();
            grid.cells().put(pos, cell);
            progressed = true;
          }
        }
      }
    }

    grid.print(".", null);
    return printTime(grid);
  }

  private static Grid<Cell> parse(String input) {
    return Grid.parse(input, Cell::parse);
  }

  static long solve2(String input, String expected) {
    var grid = parse(input);

    Grid<Cell> expectedGrid = expected != null ? parse(expected) : null;
    var progressed = true;
    while (progressed) {
      progressed = false;
      for (var pos : grid.gridBounds().allPositions().toList()) {
        if (grid.cells().get(pos) != null) {
          continue;
        }

        var connections = getConnections(grid, pos);
        var mustConnect = connections.mustConnect;
        var canConnect = connections.canConnect;

        Cell cell = null;
        if (mustConnect.size() == 2) {
          cell = Cell.forDirections(mustConnect);
        } else {
          if (mustConnect.size() == 1 && canConnect.size() == 1) {
            cell =
                Cell.forDirections(
                    Set.of(mustConnect.iterator().next(), canConnect.iterator().next()));
          } else if (mustConnect.isEmpty() && canConnect.size() == 2) {
            cell = Cell.forDirections(canConnect);
          } else if (mustConnect.size() == 1) {
            // Check other connections and see if any of them would then create a cycle or cut off
            // another one.
            var fixed = mustConnect.iterator().next();
            var possibleDirections = new ArrayList<Direction>();
            for (var nextDirection : canConnect) {
              if (nextDirection == fixed) {
                continue;
              }
              var nextPos = pos.plus(nextDirection.pos());
              var nextConnection = mustConnect(grid, nextPos);
              if (nextConnection.size() == 1) {
                var dir = nextConnection.iterator().next();
                // Instead of doing it without modifying grid, it would probably have been easier to
                // put the cell in the grid and then check, and then undo.
                if (hasCycle(grid, nextPos.plus(dir.pos()), dir, pos)) {
                  continue;
                }
                possibleDirections.add(nextDirection);
              } else {
                var p = possibleConnections(nextPos, grid);
                if (p.size() > 1) {
                  possibleDirections.add(nextDirection);
                }
              }
            }
            if (possibleDirections.size() == 1) {
              cell = Cell.forDirections(Set.of(fixed, possibleDirections.getFirst()));
            }
          }
        }
        if (cell != null) {
          grid.cells().put(pos, cell);
          if (expectedGrid != null && !expectedGrid.cells().get(pos).equals(cell)) {
            throw new IllegalArgumentException("Unexpected");
          }
          progressed = true;
        }
      }
    }

    grid.print(".", null);
    return printTime(grid);
  }

  private static boolean hasCycle(Grid<Cell> grid, Pos start, Direction startDirection, Pos end) {
    var pos = start;
    var direction = startDirection;
    while (grid.contains(pos)) {
      var cell = grid.getOrDefault(pos, null);
      if (cell == null) {
        return false;
      }
      direction = cell.other(direction.flip());
      pos = pos.plus(direction.pos());
      if (pos.equals(end)) {
        return true;
      }
    }
    return false;
  }

  record Connections(Set<Direction> mustConnect, Set<Direction> canConnect) {}

  private static Connections getConnections(Grid<Cell> grid, Pos pos) {
    var mustConnect = new HashSet<Direction>();
    var canConnect = new HashSet<Direction>();
    for (var dir : Direction.values()) {
      var p = pos.plus(dir.pos());
      if (!grid.gridBounds().contains(p)) {
        continue;
      }
      var cell = grid.cells().get(p);
      if (cell == null) {
        canConnect.add(dir);
      } else if (cell.connects().contains(dir.flip())) {
        mustConnect.add(dir);
      }
    }
    return new Connections(mustConnect, canConnect);
  }

  private static Set<Direction> mustConnect(Grid<Cell> grid, Pos pos) {
    return Arrays.stream(Direction.values())
        .filter(dir -> {
          var p = pos.plus(dir.pos());
          if (!grid.gridBounds().contains(p)) {
            return false;
          }
          var cell = grid.cells().get(p);
          if (cell == null) {
            return false;
          }
          return cell.connects().contains(dir.flip());
        })
        .collect(Collectors.toSet());
  }

  private static Set<Direction> possibleConnections(Pos pos, Grid<Cell> grid) {
    return Arrays.stream(Direction.values())
        .filter(dir -> {
          var p = pos.plus(dir.pos());
          if (!grid.gridBounds().contains(p)) {
            return false;
          }
          var cell = grid.cells().get(p);
          if (cell == null) {
            return true;
          }
          return cell.connects().contains(dir.flip());
        })
        .collect(Collectors.toSet());
  }

  private static long printTime(Grid<Cell> grid) {
    return grid.cells().entrySet().stream()
        .mapToLong(entry -> {
          var p = entry.getKey();
          return (long) entry.getValue().printTime() * (1 + p.y() + (p.x() * 1000L));
        })
        .sum();
  }

  @Test
  void small() {
    var s =
        """
        F..7
        L..J
        """;
    var expected =
        """
        F--7
        L--J
        """;
    assertEquals(printTime(parse(expected)), solve2(s, expected));
  }

  @Test
  void example() {
    var s =
        """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
        """;
    assertEquals(290521, solve1(s));

    var expected =
        """
        F-7#F7
        L7|FJ|
        FJLJFJ
        L7F7L7
        FJ|L7|
        L-J#LJ
        """;

    assertEquals(662985, solve2(s, expected));

    var s2 =
        """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
        """;
    assertEquals(1853455, solve1(s2));

    var expected2 =
        """
        F7F-7F7F-7
        |||FJ||L7|
        ||||FJL-J|
        |LJLJF---J
        L--7#L---7
        F--JF-7F7|
        |F7#L7||||
        |||F7|LJLJ
        |||||L---7
        LJLJL----J
        """;
    assertEquals(2663193, solve2(s2, expected2));
  }

  @Test
  void input() {
    var input = Resources.readString(Resources.class.getResource("/day09.txt"));
    assertEquals(7968773085L, solve1(input));
    assertEquals(8783166222L, solve2(input, null));
  }
}
