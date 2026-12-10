package dev.kmunton.year2026.day10;

import dev.kmunton.utils.data.CopyUtils;
import dev.kmunton.utils.days.Day;
import dev.kmunton.utils.geometry.Direction2D;
import dev.kmunton.utils.geometry.GridPoint;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static dev.kmunton.utils.algorithms.GraphSearchUtils.*;

@Slf4j
public class Day10 implements Day<Long, Long> {

  private final List<Map<GridPoint, AreaType>> regions = new ArrayList<>();

  public Day10(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    final Map<GridPoint, AreaType> map = new HashMap<>();
    int y = -1;
    for (final String line : input) {
      if (line.isEmpty()) {
        regions.add(CopyUtils.copy(map));
        map.clear();
        continue;
      }
      y++;
      int x = -1;
      for (final String col : line.split("")) {
        x++;
        final GridPoint point = new GridPoint(x, y);
        final AreaType areaType = switch (col) {
          case "#" -> AreaType.CRYSTAL;
          case "." -> AreaType.PATH;
          case "@" -> AreaType.ROBOT;
          case "S" -> AreaType.SHELTER;
          default -> throw new IllegalStateException("Unknown Character");
        };
        map.put(point, areaType);
      }
    }
    if (!map.isEmpty()) {
      regions.add(CopyUtils.copy(map));
    }
    log.info("Number of regions {}", regions.size());
  }

  @Override
  public Long part1() {
    long total = 1L;
    for  (final Map<GridPoint, AreaType> map : regions) {
      long regionTotal = 0;
      final List<Node> startNodes = getStartPoints(map);
      for (final Node start : startNodes) {
        final int steps = stepsToShelter(start, map);
        regionTotal += steps-1;
      }
      total *= regionTotal;
    }
    return total;
  }

  @Override
  public Long part2() {
    long total = 1L;
    for  (final Map<GridPoint, AreaType> map : regions) {
      final List<Node> startNodes = getStartPoints(map);
      final RegionNode regionNode = new RegionNode(startNodes);
      final int steps = stepsToShelterPart2(regionNode, map);
      log.info("Region instructions: {}", steps-1);
      total *= steps-1;
    }
    return total;
  }

  private enum AreaType {
    PATH,
    CRYSTAL,
    ROBOT,
    SHELTER
  }

  private record Node(GridPoint point, AreaType areaType, Direction2D direction) {}

  private record RegionNode(List<Node> robotNodes) {}

  List<Node> getStartPoints(final Map<GridPoint, AreaType> map) {
    return map.entrySet().stream().filter(kv -> kv.getValue().equals(AreaType.ROBOT))
              .map(kv -> new Node(kv.getKey(), kv.getValue(), null)).toList();
  }

  int stepsToShelter(final Node startNode, final Map<GridPoint, AreaType> map) {
    return shortestPathWithBfs(
      startNode,
      n -> n.areaType.equals(AreaType.SHELTER),
      n -> {
        final Map<Direction2D, GridPoint> points = n.point().getCardinalNeighborsWithDirection();
        return map.entrySet().stream().filter(kv -> points.containsValue(kv.getKey())
                    && !kv.getValue().equals(AreaType.CRYSTAL))
          .map(kv -> new Node(kv.getKey(), kv.getValue(),
                              points.entrySet().stream()
                                    .filter(p -> p.getValue().equals(kv.getKey())).findFirst().get().getKey()))
                  .toList();
      }
    ).size();
  }

  int stepsToShelterPart2(final RegionNode startNode, final Map<GridPoint, AreaType> map) {
    final Map<GridPoint, Integer> distancesToShelter = getDistancesToShelter(map);
    return aStarSearchWithoutOpenSetTracker(
      startNode,
      r -> r.robotNodes.stream()
                       .allMatch(n -> n.areaType.equals(AreaType.SHELTER)),
      r -> {
        final Map<RegionNode, Integer> nextRegions = new HashMap<>();

        for (final Direction2D direction : Direction2D.values()) {
          final List<Node> nextRobots = new ArrayList<>();
          boolean moved = false;

          for (final Node robot : r.robotNodes) {
            final GridPoint nextPoint = robot.point()
                                             .getCardinalNeighborsWithDirection()
                                             .get(direction);

            if (nextPoint != null
              && map.containsKey(nextPoint)
              && !map.get(nextPoint).equals(AreaType.CRYSTAL)) {

              nextRobots.add(
                new Node(nextPoint, map.get(nextPoint), null)
              );

              moved = true;
            } else {
              nextRobots.add(new Node(robot.point, robot.areaType, null));
            }
          }

          if (moved) {
            nextRegions.put(new RegionNode(nextRobots), 1);
          }
        }

        return nextRegions;
      },
      r -> r.robotNodes.stream()
                       .mapToInt(n -> distancesToShelter.get(n.point()))
                       .max()
                       .orElse(0)
    ).size();
  }

  Map<GridPoint, Integer> getDistancesToShelter(final Map<GridPoint, AreaType> map) {
    final Map<GridPoint, Integer> distances = new HashMap<>();
    final java.util.Queue<GridPoint> queue = new java.util.ArrayDeque<>();

    // Start BFS from every shelter.
    for (final Map.Entry<GridPoint, AreaType> entry : map.entrySet()) {
      if (entry.getValue().equals(AreaType.SHELTER)) {
        distances.put(entry.getKey(), 0);
        queue.add(entry.getKey());
      }
    }

    while (!queue.isEmpty()) {
      final GridPoint current = queue.poll();
      final int currentDistance = distances.get(current);

      for (final GridPoint neighbor :
        current.getCardinalNeighborsWithDirection().values()) {

        if (!map.containsKey(neighbor)) {
          continue;
        }

        if (map.get(neighbor).equals(AreaType.CRYSTAL)) {
          continue;
        }

        if (distances.containsKey(neighbor)) {
          continue;
        }

        distances.put(neighbor, currentDistance + 1);
        queue.add(neighbor);
      }
    }

    return distances;
  }
}
