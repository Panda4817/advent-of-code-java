package dev.kmunton.year2026.day1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day1Test {

  private Day1 day;

  @BeforeEach
  void setUp() {
    final List<String> input = """
      57
      57
      55
      57
      76
      78
      57
      45
      43
      78
      43
      76
      43
      78
      57
      45
      57
      76
      43
      43
      76
      """.lines().toList();
    day = new Day1(input);
  }

  @Test
  void part1_success() {
    assertEquals(186276L, day.part1());
  }

  @Test
  void part2_success() {
    assertEquals(193050L, day.part2());
  }
}
