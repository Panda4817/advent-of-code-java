package dev.kmunton.year2026.day8;

import dev.kmunton.utils.days.Day;

import java.util.Arrays;
import java.util.List;

public class Day8 implements Day<String, String> {

  private String seed;
  private int passwordStart;
  private int passwordLength;

  public Day8(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    seed = input.get(0).split(": ")[1];
    passwordStart = Integer.parseInt(input.get(1).split(": ")[1]);
    passwordLength = Integer.parseInt(input.get(2).split(": ")[1]);
  }

  @Override
  public String part1() {
    final List<String> seedList = new java.util.ArrayList<>(Arrays.stream(seed.split("")).toList());
    int step = 0;
    int start = -1;
    while (seedList.size() < passwordStart + passwordLength) {
      step++;
      start++;
      final List<String> extensionReversed = new java.util.ArrayList<>(seedList.subList(start, start + step)).reversed();
      seedList.addAll(extensionReversed);
    }
    return String.join("", seedList.subList(passwordStart-1, passwordStart-1 + passwordLength));
  }

  @Override
  public String part2() {
    // 0-based index of the first password character (same convention as part 1).
    final long start = 100000000000000L + passwordStart - 1;
    final StringBuilder password = new StringBuilder();
    for (int i = 0; i < passwordLength; i++) {
      password.append(charAt(start + i));
    }
    return password.toString();
  }

  private char charAt(final long position) {
    final long seedLength = seed.length();
    long currentPosition = position;
    while (currentPosition >= seedLength) {
      final long offsetAfterSeed = currentPosition - seedLength;
      // Chunk numbers are 1-based; chunk n starts after (n * (n - 1) / 2) characters past the seed.
      long chunkNumber = (1 + (long) Math.sqrt(1 + 8.0 * offsetAfterSeed)) / 2;
      while (chunkNumber * (chunkNumber - 1) / 2 > offsetAfterSeed) {
        chunkNumber--;
      }
      while ((chunkNumber + 1) * chunkNumber / 2 <= offsetAfterSeed) {
        chunkNumber++;
      }
      final long indexInChunk = offsetAfterSeed - chunkNumber * (chunkNumber - 1) / 2;
      // The chunk is a reversed copy of earlier characters, so map to the source position.
      currentPosition = 2 * chunkNumber - 2 - indexInChunk;
    }
    return seed.charAt((int) currentPosition);
  }
}
