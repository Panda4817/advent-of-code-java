package dev.kmunton.year2026.day6;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day6Test {

  private Day6 day;

  @BeforeEach
  void setUp() {
    List<String> input = """
      7-8
      6-9,8
      1-4,6
      5-7,6,2
      9-2,4
      3-1
      8-3
      """.lines().toList();
    day = new Day6(input);
  }

  @Test
  void part1_success() {
    assertEquals(6L, day.part1());
  }

  @Test
  void part2_success() {
    assertEquals("(12,22)", day.part2Test());
  }
}
