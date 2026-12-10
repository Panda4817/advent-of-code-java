package dev.kmunton.year2026.day10;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Day10Test {

  private Day10 day;

  @BeforeEach
  void setUp() {
    List<String> input = """
      ###################
      #@#...#@....#@....#
      #.#.#.#.###.#.#####
      #...#.#.#.#.#.#...#
      #.#####.#.#.#.#.#.#
      #....S#...#S#...#S#
      ###################
      
      #########################
      #@..#.#@....#@..#.#@....#
      #.###.#.#####.#.#.#####.#
      #.....#.#...#.#.#.#.#...#
      #####.#.#.###.###.#.#.###
      #....S#....S#....S#....S#
      #########################
      
      #########################
      #@..#...#@....#.#@......#
      #.#.#.#.#.#####.#.#.#####
      #.#...#.#.#.....#.#.....#
      #.#######.#.###.#.#####.#
      #...#...#.#...#.#.#...#.#
      #.#.#.###.###.#.#.###.#.#
      #.#....S#.....#S#...#..S#
      #########################
      """.lines().toList();
    day = new Day10(input);
  }

  @Test
  void part1_success() {
    assertEquals(48384L, day.part1());
  }

  @Test
  void part2_success() {
    assertEquals(11424L, day.part2());
  }
}
