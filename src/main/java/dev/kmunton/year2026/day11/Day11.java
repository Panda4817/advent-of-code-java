package dev.kmunton.year2026.day11;

import dev.kmunton.utils.days.Day;
import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

@Slf4j
public class Day11 implements Day<Long, Long> {

  private final List<Instruction> instructions = new ArrayList<>();

  public Day11(List<String> input) {
    processData(input);
  }

  @Override
  public void processData(List<String> input) {
    for (String line : input) {
      final String mainPart = line.split(" = ")[1];
      final String[] parts = mainPart.split(" if ");
      final String sum =  parts[0];
      Function<Long,Long> math = null;
      if (sum.contains(" + ")) {
        final String[] sumParts = sum.split(" \\+ ");
        if (sum.startsWith("acc")) {
          final long n = Long.parseLong(sumParts[1]);
          math = a -> a + n;
        } else {
          final long n = Long.parseLong(sumParts[0]);
          math = a -> n + a;
        }
      } else if (sum.contains(" - ")) {
        final String[] sumParts = sum.split(" - ");
        if (sum.startsWith("acc")) {
          final long n = Long.parseLong(sumParts[1]);
          math = a -> a - n;
        } else {
          final long n = Long.parseLong(sumParts[0]);
          math = a -> n - a;
        }
      }
      Function<Long,Boolean> check = null;
      if (parts.length == 1) {
        check = a -> true;
      } else if (parts.length == 2) {
        final String condition = parts[1];
        if (condition.contains(" > ")) {
          final long n = Long.parseLong(condition.split(" > ")[1]);
          check = a -> a > n;
        } else if (condition.contains(" < ")) {
          final long n = Long.parseLong(condition.split(" < ")[1]);
          check = a -> a < n;
        }
      }
      final Instruction instruction = new Instruction(math, check, line);
      instructions.add(instruction);
    }
  }

  @Override
  public Long part1() {
    long acc = 2026;
    for (final Instruction instruction : instructions) {
      if (instruction.check.apply(acc)) {
        acc = instruction.math.apply(acc);
      }
    }
    return acc;
  }

  private record Instruction(Function<Long, Long> math, Function<Long, Boolean> check, String original){}

  private record Range(BigInteger min, BigInteger max) {}

  private record ReverseOperation(
    String left,
    String operator,
    BigInteger number,
    String comparison,
    BigInteger threshold
  ) {}

  @Override
  public Long part2() {
    List<Range> ranges = List.of(
      new Range(BigInteger.valueOf(2026), BigInteger.valueOf(2026))
    );

    for (int i = instructions.size() - 1; i >= 0; i--) {
      final ReverseOperation operation = parseReverse(instructions.get(i).original());
      final List<Range> previous = new ArrayList<>();

      for (final Range range : ranges) {
        // Case 1: the condition was true, so the maths executed.
        final Range reversed = reverseMath(range, operation);
        addMatching(previous, reversed, operation, true);

        // Case 2: the condition was false, so acc stayed unchanged.
        if (operation.comparison() != null) {
          addMatching(previous, range, operation, false);
        }
      }

      ranges = mergeRanges(previous);
    }

    BigInteger total = BigInteger.ZERO;

    for (final Range range : ranges) {
      total = total.add(
        range.max().subtract(range.min()).add(BigInteger.ONE)
      );
    }

    return total.longValueExact();
  }

  private ReverseOperation parseReverse(final String original) {
    final String[] parts = original.split(" = ", 2)[1].split(" if ", 2);
    final String[] expression = parts[0].trim().split("\\s+");

    final String left = expression[0];
    final String operator = expression[1];
    final String right = expression[2];

    final BigInteger number = new BigInteger(
      left.equals("acc") ? right : left
    );

    if (parts.length == 1) {
      return new ReverseOperation(left, operator, number, null, null);
    }

    final String[] condition = parts[1].trim().split("\\s+");

    return new ReverseOperation(
      left,
      operator,
      number,
      condition[1],
      new BigInteger(condition[2])
    );
  }

  private Range reverseMath(final Range range, final ReverseOperation op) {
    final BigInteger n = op.number();

    if (op.operator().equals("+")) {
      return new Range(
        range.min().subtract(n),
        range.max().subtract(n)
      );
    }

    if (op.left().equals("acc")) {
      return new Range(
        range.min().add(n),
        range.max().add(n)
      );
    }

    // Forward: acc = n - acc
    // Reverse: acc = n - result
    return new Range(
      n.subtract(range.max()),
      n.subtract(range.min())
    );
  }

  private void addMatching(
    final List<Range> result,
    final Range range,
    final ReverseOperation op,
    boolean conditionTrue
  ) {
    if (op.comparison() == null) {
      if (conditionTrue) result.add(range);
      return;
    }

    BigInteger min = range.min();
    BigInteger max = range.max();
    final BigInteger n = op.threshold();

    if (op.comparison().equals(">")) {
      if (conditionTrue) {
        min = min.max(n.add(BigInteger.ONE));
      } else {
        max = max.min(n);
      }
    } else if (op.comparison().equals("<")) {
      if (conditionTrue) {
        max = max.min(n.subtract(BigInteger.ONE));
      } else {
        min = min.max(n);
      }
    } else {
      throw new IllegalArgumentException(
        "Unknown comparison: " + op.comparison()
      );
    }

    if (min.compareTo(max) <= 0) {
      result.add(new Range(min, max));
    }
  }

  private List<Range> mergeRanges(final List<Range> ranges) {
    if (ranges.isEmpty()) return List.of();

    ranges.sort(Comparator.comparing(Range::min));

    final List<Range> merged = new ArrayList<>();
    Range current = ranges.get(0);

    for (int i = 1; i < ranges.size(); i++) {
      final Range next = ranges.get(i);

      if (next.min().compareTo(
        current.max().add(BigInteger.ONE)
      ) <= 0) {
        current = new Range(
          current.min(),
          current.max().max(next.max())
        );
      } else {
        merged.add(current);
        current = next;
      }
    }

    merged.add(current);
    return merged;
  }
}
