package dev.kmunton.year2026.day7;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day7Test {

  private Day7 day;

  @BeforeEach
  void setUp() {
    List<String> input = """
      A is at 10606,13707
      B is +17,-161 from A
      C is -91,+60 from D
      E is at 10379,13888
      G is +0,-0 from H
      SHOVEL is between F and C
      F is at 9960,13817
      D is between E and B
      """.lines().toList();
    day = new Day7(input);
  }

  @Test
  void part1_success() {
    assertEquals("10185,13797", day.part1());
  }
}
