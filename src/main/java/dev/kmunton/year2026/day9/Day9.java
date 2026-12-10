package dev.kmunton.year2026.day9;

import dev.kmunton.utils.algorithms.GraphSearchUtils;
import dev.kmunton.utils.data.CopyUtils;
import dev.kmunton.utils.days.Day;
import dev.kmunton.utils.geometry.Direction2D;
import dev.kmunton.utils.geometry.GridPoint;

import java.util.*;

public class Day9 implements Day<Long, Long> {

  private final Map<GridPoint, Tile> grid = new HashMap<>();
  private final Map<GridPoint, Tile> part1Answer = new HashMap<>();

  public Day9(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    for (int y = 0; y < input.size(); y++) {
      final String line = input.get(y);
      for (int x = 0; x < line.length(); x++) {
        final char c = line.charAt(x);
        final TileType tileType;
        if (c == '#') {
          tileType = TileType.OBSTRUCTION;
        } else if (c == '.') {
          tileType = TileType.DAMAGED;
        } else if (c == '|') {
          tileType = TileType.VERTICAL_TRACE;
        } else if (c == '-') {
          tileType = TileType.HORIZONTAL_TRACE;
        } else if (c == 'J') {
          tileType = TileType.ABOVE_LEFT_CORNER;
        } else if (c == 'L') {
          tileType = TileType.ABOVE_RIGHT_CORNER;
        } else if (c == '7') {
          tileType = TileType.BELOW_LEFT_CORNER;
        } else if (c == 'F') {
          tileType = TileType.BELOW_RIGHT_CORNER;
        } else {
          throw new IllegalArgumentException("Unknown character: " + c);
        }
        grid.put(new GridPoint(x, y), new Tile(tileType, new GridPoint(x, y)));
      }
    }
  }

  @Override
  public Long part1() {
    final Map<GridPoint, Tile> currentGrid = CopyUtils.copy(grid);
    boolean changed = true;
    while (changed) {
      changed = false;
      final Map<GridPoint, Tile> copyGrid = CopyUtils.copy(currentGrid);
      for (final Map.Entry<GridPoint, Tile> entry : currentGrid.entrySet()) {
        final GridPoint position = entry.getKey();
        final Tile tile = entry.getValue();
        if (!tile.isDamaged()) {
          continue;
        }
        final TileType newTileType = tile.getNewTileType(currentGrid);
        if (newTileType != TileType.DAMAGED) {
          copyGrid.put(position, new Tile(newTileType, position));
          changed = true;
        }
      }
      currentGrid.clear();
      currentGrid.putAll(copyGrid);
    }

    // print grid for debugging
    final int maxX = currentGrid.keySet().stream().mapToInt(GridPoint::x).max().orElse(0);
    final int maxY = currentGrid.keySet().stream().mapToInt(GridPoint::y).max().orElse(0);
    for (int y = 0; y <= maxY; y++) {
      for (int x = 0; x <= maxX; x++) {
        final GridPoint point = new GridPoint(x, y);
        final Tile tile = currentGrid.get(point);
        if (tile == null) {
          System.out.print(" ");
        } else {
          final char c = switch (tile.tileType()) {
            case OBSTRUCTION -> '#';
            case DAMAGED -> '.';
            case VERTICAL_TRACE -> '|';
            case HORIZONTAL_TRACE -> '-';
            case ABOVE_LEFT_CORNER -> 'J';
            case ABOVE_RIGHT_CORNER -> 'L';
            case BELOW_LEFT_CORNER -> '7';
            case BELOW_RIGHT_CORNER -> 'F';
          };
          System.out.print(c);
        }
      }
      System.out.println();
    }
    part1Answer.clear();
    part1Answer.putAll(currentGrid);
    return currentGrid.values().stream().mapToLong(this::calculateScorePerTrace).sum();
  }

  long calculateScorePerTrace(final Tile tile) {
    if (tile.isObstruction() || tile.isDamaged()) {
      return 0;
    }
    final long factor = 1L + tile.position().y() + 1000L * tile.position().x();
    final long base = switch (tile.tileType()) {
      case VERTICAL_TRACE -> 2;
      case HORIZONTAL_TRACE -> 3;
      case BELOW_RIGHT_CORNER -> 5;
      case BELOW_LEFT_CORNER -> 7;
      case ABOVE_RIGHT_CORNER -> 11;
      case ABOVE_LEFT_CORNER -> 13;
      default -> throw new IllegalArgumentException("Invalid tile type for scoring: " + tile.tileType());
    };
    return factor * base;
  }

  @Override
  public Long part2() {
    if (part1Answer.isEmpty()) {
      part1();
    }
    final Map<GridPoint, Tile> solved = solve(new HashMap<>(part1Answer));
    if (solved == null) {
      throw new IllegalStateException("No way to repair the board into a single loop");
    }
    return solved.values().stream().mapToLong(this::calculateScorePerTrace).sum();
  }

  /**
   * Depth-first search with backtracking:
   * 1. Fill in every damaged tile that is forced (same deduction as part 1).
   * 2. If everything is filled in, accept the board only if it is a single loop.
   * 3. Otherwise guess a shape for the most constrained damaged tile, recurse, and undo on failure.
   *
   * @return the repaired board, or null if this branch cannot work
   */
  private Map<GridPoint, Tile> solve(final Map<GridPoint, Tile> board) {
    if (!propagate(board) || hasPrematureLoop(board)) {
      return null;
    }

    // Choose the damaged tile with the fewest candidate shapes (fail-first).
    Tile chosen = null;
    List<TileType> chosenCandidates = null;
    for (final Tile tile : board.values()) {
      if (!tile.isDamaged()) {
        continue;
      }
      final List<TileType> candidates = tile.getPossibleTileTypes(board);
      if (chosenCandidates == null || candidates.size() < chosenCandidates.size()) {
        chosen = tile;
        chosenCandidates = candidates;
      }
    }

    if (chosen == null) {
      return isSingleLoop(board) ? board : null;
    }

    for (final TileType candidate : chosenCandidates) {
      final Map<GridPoint, Tile> attempt = new HashMap<>(board);
      attempt.put(chosen.position(), new Tile(candidate, chosen.position()));
      final Map<GridPoint, Tile> result = solve(attempt);
      if (result != null) {
        return result;
      }
    }
    return null;
  }

  /**
   * Repeatedly fills in damaged tiles that have exactly one possible shape, updating the board
   * immediately so later tiles see earlier decisions (keeps neighbours consistent).
   *
   * @return false if some damaged tile has no possible shape (contradiction)
   */
  private boolean propagate(final Map<GridPoint, Tile> board) {
    boolean changed = true;
    while (changed) {
      changed = false;
      for (final Tile tile : new ArrayList<>(board.values())) {
        if (!tile.isDamaged()) {
          continue;
        }
        final List<TileType> candidates = tile.getPossibleTileTypes(board);
        if (candidates.isEmpty()) {
          return false;
        }
        if (candidates.size() == 1) {
          board.put(tile.position(), new Tile(candidates.getFirst(), tile.position()));
          changed = true;
        }
      }
    }
    return true;
  }

  /**
   * True if the already-placed traces contain a closed loop that does not include every
   * non-obstruction tile. Such a loop can never be joined to the rest, so the branch is dead.
   */
  private boolean hasPrematureLoop(final Map<GridPoint, Tile> board) {
    final long totalTiles = board.values().stream().filter(tile -> !tile.isObstruction()).count();
    final Set<GridPoint> seen = new HashSet<>();
    for (final Tile tile : board.values()) {
      if (tile.isObstruction() || tile.isDamaged() || seen.contains(tile.position())) {
        continue;
      }
      final Set<GridPoint> component = GraphSearchUtils
          .findAllStepsToEachPossibleNodeBfs(tile.position(), position -> getConnectedNeighbours(board, position))
          .keySet();
      seen.addAll(component);
      final boolean closed = component.stream()
          .allMatch(position -> getConnectedNeighbours(board, position).size() == 2);
      if (closed && component.size() < totalTiles) {
        return true;
      }
    }
    return false;
  }

  /**
   * Checks that every trace on a fully repaired board belongs to one single closed loop.
   *
   * <p>Every trace has exactly two connections, so if a BFS from any trace reaches all
   * non-obstruction tiles, they form one loop. Returns false if the board still has damaged tiles
   * or has no traces at all.
   */
  boolean isSingleLoop(final Map<GridPoint, Tile> board) {
    final List<Tile> traces = board.values().stream().filter(tile -> !tile.isObstruction()).toList();
    if (traces.isEmpty() || traces.stream().anyMatch(Tile::isDamaged)) {
      return false;
    }
    final GridPoint start = traces.getFirst().position();
    final Map<GridPoint, Integer> reachable =
        GraphSearchUtils.findAllStepsToEachPossibleNodeBfs(start, position -> getConnectedNeighbours(board, position));
    return reachable.size() == traces.size();
  }

  /**
   * Returns the neighbours a tile is truly connected to: the tile opens toward the neighbour and
   * the neighbour opens back toward the tile.
   */
  private List<GridPoint> getConnectedNeighbours(final Map<GridPoint, Tile> board, final GridPoint position) {
    final List<GridPoint> connected = new ArrayList<>();
    final Tile tile = board.get(position);
    for (final Direction2D direction : tile.openings()) {
      final GridPoint neighbourPosition = position.moveByGivenDirection(direction);
      final Tile neighbour = board.get(neighbourPosition);
      if (neighbour != null && neighbour.openings().contains(direction.getOpposingDirection())) {
        connected.add(neighbourPosition);
      }
    }
    return connected;
  }

  private enum TileType {
    OBSTRUCTION,
    DAMAGED,
    VERTICAL_TRACE,
    HORIZONTAL_TRACE,
    BELOW_RIGHT_CORNER,
    BELOW_LEFT_CORNER,
    ABOVE_RIGHT_CORNER,
    ABOVE_LEFT_CORNER;
  }

  private record Tile(TileType tileType, GridPoint position) {
    boolean isObstruction() {
      return tileType == TileType.OBSTRUCTION;
    }

    boolean isDamaged() {
      return tileType == TileType.DAMAGED;
    }

    Set<Direction2D> openings() {
      return openings(tileType);
    }

    TileType getNewTileType(final Map<GridPoint, Tile> grid) {
      final List<TileType> possibleTileTypes = getPossibleTileTypes(grid);
      if (possibleTileTypes.size() == 1) {
        return possibleTileTypes.getFirst();
      }
      return TileType.DAMAGED;
    }

    /**
     * All trace shapes this tile could be, given its already-known neighbours.
     * Empty means a contradiction; more than one means the shape is not forced yet.
     */
    List<TileType> getPossibleTileTypes(final Map<GridPoint, Tile> grid) {
      final Tile left = grid.getOrDefault(position.moveByGivenDirection(Direction2D.LEFT), null);
      final Tile right = grid.getOrDefault(position.moveByGivenDirection(Direction2D.RIGHT), null);
      final Tile up = grid.getOrDefault(position.moveByGivenDirection(Direction2D.UP), null);
      final Tile down = grid.getOrDefault(position.moveByGivenDirection(Direction2D.DOWN), null);
      final List<Direction2D> required = new ArrayList<>();
      final List<Direction2D> forbidden = new ArrayList<>();
      final List<Direction2D> unknown = new ArrayList<>();
      if (left == null || left.isObstruction()) {
        forbidden.add(Direction2D.LEFT);
      } else if (left.isDamaged()) {
        unknown.add(Direction2D.LEFT);
      } else if (left.openings().contains(Direction2D.RIGHT)) {
        required.add(Direction2D.LEFT);
      } else {
        forbidden.add(Direction2D.LEFT);
      }
      if (right == null || right.isObstruction()) {
        forbidden.add(Direction2D.RIGHT);
      } else if (right.isDamaged()) {
        unknown.add(Direction2D.RIGHT);
      } else if (right.openings().contains(Direction2D.LEFT)) {
        required.add(Direction2D.RIGHT);
      } else {
        forbidden.add(Direction2D.RIGHT);
      }
      if (up == null || up.isObstruction()) {
        forbidden.add(Direction2D.UP);
      } else if (up.isDamaged()) {
        unknown.add(Direction2D.UP);
      } else if (up.openings().contains(Direction2D.DOWN)) {
        required.add(Direction2D.UP);
      } else {
        forbidden.add(Direction2D.UP);
      }
      if (down == null || down.isObstruction()) {
        forbidden.add(Direction2D.DOWN);
      } else if (down.isDamaged()) {
        unknown.add(Direction2D.DOWN);
      } else if (down.openings().contains(Direction2D.UP)) {
        required.add(Direction2D.DOWN);
      } else {
        forbidden.add(Direction2D.DOWN);
      }
      return List.of(TileType.values()).stream().filter(tileType -> {
        // Only the six trace shapes can be a deduction result (not '#' or '.').
        if (tileType == TileType.OBSTRUCTION || tileType == TileType.DAMAGED) {
          return false;
        }
        final Set<Direction2D> openings = openings(tileType);
        for (final Direction2D req : required) {
          if (!openings.contains(req)) {
            return false;
          }
        }
        for (final Direction2D forb : forbidden) {
          if (forb != null && openings.contains(forb)) {
            return false;
          }
        }
        return true;
      }).toList();
    }

    private Set<Direction2D> openings(final TileType tileType) {
      final Set<Direction2D> openings = new HashSet<>();
      if (tileType == TileType.VERTICAL_TRACE) {
        openings.add(Direction2D.UP);
        openings.add(Direction2D.DOWN);
      }
      if (tileType == TileType.HORIZONTAL_TRACE) {
        openings.add(Direction2D.LEFT);
        openings.add(Direction2D.RIGHT);
      }
      if  (tileType == TileType.ABOVE_LEFT_CORNER) {
        openings.add(Direction2D.UP);
        openings.add(Direction2D.LEFT);
      }
      if (tileType == TileType.ABOVE_RIGHT_CORNER) {
        openings.add(Direction2D.UP);
        openings.add(Direction2D.RIGHT);
      }
      if (tileType == TileType.BELOW_LEFT_CORNER) {
        openings.add(Direction2D.DOWN);
        openings.add(Direction2D.LEFT);
      }
      if (tileType == TileType.BELOW_RIGHT_CORNER) {
        openings.add(Direction2D.DOWN);
        openings.add(Direction2D.RIGHT);
      }
      return openings;
    }

  }
}
