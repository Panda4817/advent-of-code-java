package dev.kmunton.year2026.day9;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day9Test {

  private Day9 day;

  @BeforeEach
  void setUp() {
    final List<String> input = """
      ...#..
      ......
      F...F.
      L..7..
      ......
      ...#..
      """.lines().toList();
    day = new Day9(input);
  }

  @Test
  void part1_success() {
    assertEquals(290521L, day.part1());
  }

  @Test
  void part2_success() {
    assertEquals(662985L, day.part2());
  }

  @Test
  void part1_largerExample() {
    assertEquals(1853455L, new Day9(largerExample()).part1());
  }

  @Test
  void part2_largerExample() {
    assertEquals(2663193L, new Day9(largerExample()).part2());
  }

  private List<String> largerExample() {
    return """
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
      """.lines().toList();
  }
}
