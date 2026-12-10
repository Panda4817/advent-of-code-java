package dev.kmunton.year2026.day8;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day8Test {

  private Day8 day;

  @BeforeEach
  void setUp() {
    List<String> input = """
      Seed: abcde
      Password start: 60
      Password length: 8
      """.lines().toList();
    day = new Day8(input);
  }

  @Test
  void part1_success() {
    assertEquals("dceacbed", day.part1());
  }

  @Test
  void part2_success() {
    assertEquals("edebcaac", day.part2());
  }
}
