package dev.kmunton.year2026.day2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day2Test {

  private Day2 day;

  @BeforeEach
  void setUp() {
    final List<String> input = List.of("obbvb");
    day = new Day2(input);
  }

  @Test
  void part1_success() {
    assertEquals(16L, day.part1());
  }

  @Test
  void part2_success() {
    final List<String> input = List.of("rybryb");
    day = new Day2(input);
    assertEquals(32L, day.part2());
  }
}
