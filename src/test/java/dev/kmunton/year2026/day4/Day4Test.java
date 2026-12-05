package dev.kmunton.year2026.day4;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day4Test {

  private Day4 day;

  @BeforeEach
  void setUp() {
    List<String> input = """
      rgbrgbrgbr
      ?rv
      o??v???y
      ??bg?v??
      ??b?????
      ???
      """.lines().toList();
    day = new Day4(input);
  }

  @Test
  void part1_success() {
    assertEquals(16L, day.part1());
  }

  @Test
  void part2_success() {
    final List<String> input = """
      rro??
      ?g
      ?g???
      ??r?????
      ??g?
      ??
      yy?v?o
      ???v
      b?g??
      ?y??v?or
      ????r?o
      ??
      ?????
      ?r??v?r
      """.lines().toList();
    day = new Day4(input);
    assertEquals(16L, day.part2());
  }
}
