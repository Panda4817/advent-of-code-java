package dev.kmunton.year2026.day2;

import dev.kmunton.utils.days.Day;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Day2 implements Day<Long, Long> {

  private final List<String> letters = new ArrayList<>();

  public Day2(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    letters.addAll(Arrays.asList(input.getFirst().split("")));
  }

  @Override
  public Long part1() {
    return calculateDistance(letters);
  }

  @Override
  public Long part2() {
    final List<String> lettersCopy = new ArrayList<>(letters);
    lettersCopy.sort(this::sortLetters);
    return calculateDistance(lettersCopy);
  }

  private long calculateDistance(final List<String> waypointsList) {
    final Map<String, Long> waypoints = Map.of(
      "r", 0L,
      "o", 1L,
      "y", 2L,
      "g", 3L,
      "b", 4L,
      "v", 5L
    );
    String current = "r";
    long result = 0;
    for (final String next : waypointsList) {
      if (next.equals(current)) {
        result += 6;
        current = next;
        continue;
      }
      final long nextPoint = waypoints.get(next);
      final long currentPoint = waypoints.get(current);
      if (nextPoint > currentPoint) {
        result += nextPoint - currentPoint;
        current = next;
        continue;
      }
      result += 6 - (currentPoint - nextPoint);
      current = next;
    }
    return result;
  }

  private int sortLetters(final String a, final String b) {
    final Map<String, Long> waypoints = Map.of(
      "r", 0L,
      "v", 1L,
      "b", 2L,
      "g", 3L,
      "y", 4L,
      "o", 5L
    );
    final long waypointA = waypoints.get(a);
    final long waypointB = waypoints.get(b);
    return Long.compare(waypointA, waypointB);
  }
}
