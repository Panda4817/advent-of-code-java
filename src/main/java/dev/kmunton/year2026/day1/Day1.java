package dev.kmunton.year2026.day1;

import dev.kmunton.utils.days.Day;

import java.util.ArrayList;
import java.util.List;

public class Day1 implements Day<Long, Long> {

  private final List<Long> values = new ArrayList<>();

  public Day1(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    input.forEach(value -> values.add(Long.parseLong(value)));
  }

  @Override
  public Long part1() {
    final long[] arr =  getModeSortedArray(values, true);
    return arr[0] * arr[1] * arr[2];
  }

  @Override
  public Long part2() {
    final long[] arr =  getModeSortedArray(values, false);
    return arr[0] * arr[1] * arr[2];
  }

  private int sortByModeComparator(final List<Long> values, final long a, final long b) {
    final long numberOfAs = values.stream().filter(l -> l == a).count();
    final long numberOfBs = values.stream().filter(l -> l == b).count();
    return Long.compare(numberOfAs, numberOfBs);
  }

  private long[] getModeSortedArray(final List<Long> values, final boolean reversed) {
    final List<Long> copyValues = new ArrayList<>(values);
    final List<Long> distinctValues = new ArrayList<>(copyValues.stream().distinct().toList());
    if  (reversed) {
      distinctValues.sort((l1, l2) -> sortByModeComparator(copyValues, l2, l1));
    } else {
      distinctValues.sort((l1, l2) -> sortByModeComparator(copyValues, l1, l2));
    }
    return distinctValues.stream().mapToLong(l -> l).toArray();
  }
}
