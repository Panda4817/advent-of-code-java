package dev.kmunton.year2026.day4;

import dev.kmunton.utils.days.Day;

import java.util.*;

public class Day4 implements Day<Long, Long> {

  private final List<String> barcodes = new ArrayList<>();

  public Day4(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    barcodes.addAll(input);
  }

  @Override
  public Long part1() {
    long totalInstructions = 0L;
    for (final String barcode : barcodes) {
      final List<String> characters = Arrays.stream(barcode.split("")).distinct().toList();
      if (characters.size() == 1 || (characters.size() == 2 && characters.contains("?"))) {
        totalInstructions++;
        continue;
      }
      final List<String> letters = Arrays.stream(barcode.split("")).toList();
      totalInstructions += getMinimumInstructions(letters);
    }
    return totalInstructions;
  }

  private long getMinimumInstructions(final List<String> letters) {
    long instructions = 1;
    boolean found = false;
    while (!found) {
      final Map<Integer,String> indexToLetterMap = new HashMap<>();
      for (int n = 0; n < instructions; n++) {
        indexToLetterMap.put(n, letters.get(n));
      }
      int index = 0;
      int i;
      for (i = 0; i < letters.size(); i++) {
        final String letterA = letters.get(i);
        final String letterB = indexToLetterMap.get(index);
        if (!Objects.equals(letterA, "?") && !Objects.equals(letterB, "?") && !Objects.equals(letterA, letterB)) {
          instructions++;
          break;
        }
        if (!Objects.equals(letterA, "?") && Objects.equals(letterB, "?")) {
          indexToLetterMap.put(index, letterA);
        }
        index++;
        if (index == instructions) {
          index = 0;
        }
      }
      if (i >= letters.size()) {
        found = true;
      }
    }
    return instructions;
  }

  @Override
  public Long part2() {
    final List<String> letters = new ArrayList<>();
    for  (final String barcode : barcodes) {
      letters.addAll(Arrays.stream(barcode.split("")).toList());
    }
    return getMinimumInstructions(letters);
  }
}
