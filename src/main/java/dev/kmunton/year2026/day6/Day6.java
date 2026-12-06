package dev.kmunton.year2026.day6;

import dev.kmunton.utils.days.Day;
import dev.kmunton.utils.geometry.GridPoint;

import java.util.*;

import static dev.kmunton.utils.algorithms.GraphSearchUtils.findAllStepsToEachPossibleNodeBfs;

public class Day6 implements Day<Long, String> {

  private final Map<Long, List<Long>> lightsToNeighbours =  new HashMap<>();

  public Day6(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    for  (final String line : input) {
      final String[] parts = line.split("-");
      final Long key = Long.parseLong(parts[0]);
      final List<Long> newValues = Arrays.stream(parts[1].split(",")).map(Long::parseLong).toList();
      final List<Long> currentValues = lightsToNeighbours.getOrDefault(key, new ArrayList<>());
      currentValues.addAll(newValues);
      lightsToNeighbours.put(key, currentValues);
      for (final Long k : newValues) {
        final List<Long> v = lightsToNeighbours.getOrDefault(k, new ArrayList<>());
        v.add(key);
        lightsToNeighbours.put(k, v);
      }
    }
  }

  @Override
  public Long part1() {
    final long numberOfNodes = lightsToNeighbours.size();
    final long numberOfStepsToHalfwayPoint = ((long) Math.sqrt((double) numberOfNodes) - 1) / 2;
    long node = lightsToNeighbours.entrySet().stream().filter(e -> e.getValue().size() == 2).findFirst().get().getKey();
    final List<Long> connectingNodes = new ArrayList<>(lightsToNeighbours.get(node));
    long steps = 0;
    while (steps < numberOfStepsToHalfwayPoint) {
      final long currentNode = node;
      final Map.Entry<Long,List<Long>> nextNodeEntry =
        lightsToNeighbours.entrySet().stream()
                          .filter(e -> e.getKey() != currentNode && new HashSet<>(e.getValue()).containsAll(connectingNodes))
                          .findFirst().get();
      final List<Long> nextConnectingNodes =  new ArrayList<>(nextNodeEntry.getValue()).stream()
                                                                                       .filter(e -> !connectingNodes.contains(e)).toList();
      connectingNodes.clear();
      connectingNodes.addAll(nextConnectingNodes);
      node = nextNodeEntry.getKey();
      steps++;
    }
    return node;
  }

  @Override
  public String part2() {
    String coordinates = "error";
    final long maxXMaxY = (long) Math.sqrt(lightsToNeighbours.size());
    final List<Long> corners = lightsToNeighbours.entrySet().stream().filter(e -> e.getValue().size() == 2)
                                                 .map(Map.Entry::getKey).toList();
    for (final Long corner : corners) {
      final Node start = new Node(corner, new GridPoint(0, 0));
      final Map<Long, GridPoint> assignedPoints = new HashMap<>();
      assignedPoints.put(corner, new GridPoint(0, 0));
      final Map<Node,Integer> grid = findAllStepsToEachPossibleNodeBfs(
        start,
        a -> getNeighbours(
          a, assignedPoints, maxXMaxY, false
        )
      );
      if (reachedCorrectOrientation(grid.keySet().stream().toList())) {
        final GridPoint reference = assignedPoints.get(1L);

        final int offsetX = 47 - reference.x();
        final int offsetY = 30 - reference.y();

        final GridPoint point = assignedPoints.get(2026L);

        coordinates = "(" + (point.x() + offsetX)
          + "," + (point.y() + offsetY) + ")";
        break;
      }
      assignedPoints.clear();
      assignedPoints.put(corner, new GridPoint(0, 0));
      final Map<Node,Integer> reversedGrid = findAllStepsToEachPossibleNodeBfs(
        start,
        a -> getNeighbours(
          a, assignedPoints, maxXMaxY, true
        )
      );
      if (reachedCorrectOrientation(reversedGrid.keySet().stream().toList())) {
        final GridPoint reference = assignedPoints.get(1L);

        final int offsetX = 47 - reference.x();
        final int offsetY = 30 - reference.y();

        final GridPoint point = assignedPoints.get(2026L);

        coordinates = "(" + (point.x() + offsetX)
          + "," + (point.y() + offsetY) + ")";
        break;
      }
    }
    return coordinates;
  }

  public String part2Test() {
    String coordinates = "error";
    final long maxXMaxY = (long) Math.sqrt(lightsToNeighbours.size());
    final List<Long> corners = lightsToNeighbours.entrySet().stream().filter(e -> e.getValue().size() == 2)
                                                 .map(Map.Entry::getKey).toList();
    for (final Long corner : corners) {
      final Node start = new Node(corner, new GridPoint(0, 0));
      final Map<Long, GridPoint> assignedPoints = new HashMap<>();
      assignedPoints.put(corner, new GridPoint(0, 0));
      final Map<Node,Integer> grid = findAllStepsToEachPossibleNodeBfs(
        start,
        a -> getNeighbours(
          a, assignedPoints, maxXMaxY, false
        )
      );
      if (reachedCorrectOrientationTest(grid.keySet().stream().toList())) {
        final GridPoint reference = assignedPoints.get(1L);
        final GridPoint point = assignedPoints.get(7L);

        final int offsetX = 11 - reference.x();
        final int offsetY = 20 - reference.y();

        coordinates = "(" + (point.x() + offsetX)
          + "," + (point.y() + offsetY) + ")";

        break;
      }
      assignedPoints.clear();
      assignedPoints.put(corner, new GridPoint(0, 0));
      final Map<Node,Integer> reversedGrid = findAllStepsToEachPossibleNodeBfs(
        start,
        a -> getNeighbours(
          a, assignedPoints, maxXMaxY, true
        )
      );
      if (reachedCorrectOrientationTest(reversedGrid.keySet().stream().toList())) {
        final GridPoint reference = assignedPoints.get(1L);
        final GridPoint point = assignedPoints.get(7L);

        final int offsetX = 11 - reference.x();
        final int offsetY = 20 - reference.y();

        coordinates = "(" + (point.x() + offsetX)
          + "," + (point.y() + offsetY) + ")";

        break;
      }
    }
    return coordinates;
  }

  private boolean reachedCorrectOrientation(final List<Node> nodes) {
    final GridPoint p1 = nodes.stream().filter(n -> n.id == 1L).findFirst().orElseThrow().point();
    final GridPoint p2 = nodes.stream().filter(n -> n.id == 2L).findFirst().orElseThrow().point();
    final GridPoint p3 = nodes.stream().filter(n -> n.id == 3L).findFirst().orElseThrow().point();

    return p2.x() - p1.x() == 29 - 47
      && p2.y() - p1.y() == 59 - 30
      && p3.x() - p1.x() == 56 - 47
      && p3.y() - p1.y() == 35 - 30;
  }

  private boolean reachedCorrectOrientationTest(final List<Node> nodes) {
    final GridPoint p1 = nodes.stream().filter(n -> n.id == 1L).findFirst().orElseThrow().point();
    final GridPoint p2 = nodes.stream().filter(n -> n.id == 2L).findFirst().orElseThrow().point();
    final GridPoint p3 = nodes.stream().filter(n -> n.id == 3L).findFirst().orElseThrow().point();

    return p2.x() - p1.x() == 10 - 11
      && p2.y() - p1.y() == 22 - 20
      && p3.x() - p1.x() == 12 - 11
      && p3.y() - p1.y() == 20 - 20;
  }

  private List<Node> getNeighbours(
    final Node a,
    final Map<Long, GridPoint> assignedPoints,
    final long maxXMaxY,
    final boolean reversed
  ) {
    final List<Node> neighbourNodes = new ArrayList<>();
    final List<Long> neighbourIds = lightsToNeighbours.get(a.id());

    final int x = a.point().x();
    final int y = a.point().y();

    final List<GridPoint> possiblePoints = new ArrayList<>();

    if (x > 0) {
      possiblePoints.add(new GridPoint(x - 1, y));
    }

    if (x < maxXMaxY-1) {
      possiblePoints.add(new GridPoint(x + 1, y));
    }

    if (y > 0) {
      possiblePoints.add(new GridPoint(x, y - 1));
    }

    if (y < maxXMaxY-1) {
      possiblePoints.add(new GridPoint(x, y + 1));
    }

    possiblePoints.removeAll(assignedPoints.values());

    final List<Long> orderedIds =
      reversed && x == 0 && y == 0
        ? neighbourIds.reversed()
        : neighbourIds;

    for (final Long id : orderedIds) {
      if (!assignedPoints.containsKey(id)) {
        final GridPoint point = possiblePoints.stream()
                                              .filter(p -> numberOfNeighbours(p, maxXMaxY)
                                                == lightsToNeighbours.get(id).size())
                                              .filter(p -> assignedPoints.entrySet().stream()
                                                                         .allMatch(e ->
                                                                                     areAdjacent(p, e.getValue())
                                                                                       == lightsToNeighbours.get(id)
                                                                                                            .contains(e.getKey())))
                                              .findFirst()
                                              .orElseThrow();

        assignedPoints.put(id, point);
        possiblePoints.remove(point);
      }

      neighbourNodes.add(new Node(id, assignedPoints.get(id)));
    }

    return neighbourNodes;
  }

  private int numberOfNeighbours(final GridPoint point, final long max) {
    int count = 4;
    if (point.x() == 0) count--;
    if (point.x() == max - 1) count--;
    if (point.y() == 0) count--;
    if (point.y() == max - 1) count--;
    return count;
  }

  private boolean areAdjacent(final GridPoint a, final GridPoint b) {
    return Math.abs(a.x() - b.x())
      + Math.abs(a.y() - b.y()) == 1;
  }

  private record Node(Long id, GridPoint point) {}
}
