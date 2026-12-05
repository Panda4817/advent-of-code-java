package dev.kmunton.year2026.day5;

import dev.kmunton.utils.days.Day;

import java.util.*;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import static dev.kmunton.utils.algorithms.GraphSearchUtils.findAllPathsWithBfs;
import static dev.kmunton.utils.algorithms.GraphSearchUtils.findAllStepsToEachPossibleNodeBfs;
import static java.lang.Math.floorDiv;

public class Day5 implements Day<Long, Long> {

  private final Map<String, Function<Long,Long>> buttons = new HashMap<>();
  private final List<String> buttonList = new ArrayList<>();
  private final List<String> startButtons  = new ArrayList<>();

  public Day5(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    buttonList.addAll(Arrays.stream(input.getFirst().split(" ")).toList());
    for (final String button : buttonList) {
      if (button.equals("[oct]")) {
        final UnaryOperator<Long> oct = a -> Long.parseLong(Long.toOctalString(a));
        buttons.put(button, oct);
        continue;
      }
      if (button.equals("[bksp]")) {
        final UnaryOperator<Long> bksp = a -> {
          String s = a.toString();
          if (s.length() == 1) {
            return 0L;
          }
          s = s.substring(0, s.length() - 1);
          return Long.parseLong(s);
        };
        buttons.put(button, bksp);
        continue;
      }
      if (button.contains("->")) {
        final String[] split = button.substring(1, button.length() - 1).split("->");
        final String replaceNum =  split[0];
        final String replacement =  split[1];
        final UnaryOperator<Long> replace = a -> {
          final String s = a.toString().replaceAll(replaceNum, replacement);
          return Long.parseLong(s);
        };
        buttons.put(button, replace);
        if (replaceNum.equals("0")) {
          startButtons.add(button);
        }
        continue;
      }
      if (button.contains("/")) {
        final long divideNum = Long.parseLong(button.substring(2, button.length() - 1));
        final UnaryOperator<Long> divide = a -> floorDiv(a,  divideNum);
        buttons.put(button, divide);
        continue;
      }
      if (button.contains("*")) {
        final long multiplyNum = Long.parseLong(button.substring(2, button.length() - 1));
        final UnaryOperator<Long> multiply = a -> a * multiplyNum;
        buttons.put(button, multiply);
        continue;
      }
      final String pushNum = button.substring(1, button.length() - 1);
      final UnaryOperator<Long> push = a -> {
        if (a == 0) {
          return Long.valueOf(pushNum);
        }
        return Long.parseLong(a.toString() + pushNum);
      };
      buttons.put(button, push);
      startButtons.add(button);
    }
  }

  @Override
  public Long part1() {
    final Set<Long> numbers = new HashSet<>();
    for (final String button : startButtons) {
      List<List<ButtonPress>> buttonCombos = getAllButtonCombosByMinPresses(1L,  button);
      numbers.addAll(buttonCombos.stream().map(this::doButtonPresses).toList());
      buttonCombos = getAllButtonCombosByMinPresses(2L,  button);
      numbers.addAll(buttonCombos.stream().map(this::doButtonPresses).toList());
      buttonCombos = getAllButtonCombosByMinPresses(3L,  button);
      numbers.addAll(buttonCombos.stream().map(this::doButtonPresses).toList());
    }
    return numbers.stream().reduce(0L, Long::sum);
  }

  private List<List<ButtonPress>> getAllButtonCombosByMinPresses(final long minPresses, final String start) {
    return findAllPathsWithBfs(
      new ButtonPress(start, 1, 0),
      b -> b.press == minPresses,
      b -> {
        final List<ButtonPress> nextButtons = new ArrayList<>();
        for (final String next : buttonList) {
          nextButtons.add(new ButtonPress(next, b.press + 1, 0));
        }
        return nextButtons;
      },
      false
    );
  }

  private Long doButtonPresses(final List<ButtonPress> buttonPresses) {
    long display = 0L;
    for (final ButtonPress buttonPress : buttonPresses) {
      display = buttons.get(buttonPress.button).apply(display);
    }
    return display;
  }

  private record ButtonPress(String button, int press, long number){

  }

  @Override
  public Long part2() {
    final Set<Long> numbers = new HashSet<>();
    for (final String button : startButtons) {
     final Map<ButtonPress,Integer> buttonCombos = getAllButtonCombosByDisplayLimit(button);
     numbers.addAll(buttonCombos.keySet().stream().map(b -> b.number).toList());
    }
    return numbers.stream().reduce(0L, Long::sum);
  }

  private Map<ButtonPress,Integer> getAllButtonCombosByDisplayLimit(final String start) {
    return findAllStepsToEachPossibleNodeBfs(
      new ButtonPress(start, 1, 0L),
      b -> {
        final List<ButtonPress> nextButtons = new ArrayList<>();
        for (final String next : buttonList) {
          final Long nextNumber = buttons.get(next).apply(b.number);
          if (nextNumber.toString().length() <= 4) {
            nextButtons.add(new ButtonPress(next, 1, nextNumber));
          }
        }
        return nextButtons;
      }
    );
  }
}
