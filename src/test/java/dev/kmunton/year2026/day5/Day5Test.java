package dev.kmunton.year2026.day5;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day5Test {

  private Day5 day;

  @BeforeEach
  void setUp() {
    List<String> input = List.of("[9] [*9] [/2] [1->9] [oct] [bksp]");
    day = new Day5(input);
  }

  @Test
  void part1_success() {
    assertEquals(4268L, day.part1());
  }

  @Test
  void part2_success() {
    assertEquals(35332647L, day.part2());
  }
}
