package dev.kmunton.year2026.day3;

import dev.kmunton.utils.days.Day;
import dev.kmunton.utils.geometry.Direction2D;
import dev.kmunton.utils.geometry.GridPoint;

import java.util.*;

public class Day3 implements Day<Long, Long> {

  private final Map<GridPoint, SpaceType> forest = new HashMap<>();
  private int maxX = 0;
  private int maxY = 0;

  public Day3(final List<String> input) {
    processData(input);
  }

  @Override
  public void processData(final List<String> input) {
    for (int y = 0; y < input.size(); y++) {
      final String line = input.get(y);
      for (int x = 0; x < line.length(); x++) {
        final char c = line.charAt(x);
        final SpaceType spaceType;
        if (c == '#') {
          spaceType = SpaceType.TREE;
        } else {
          spaceType = SpaceType.EMPTY;
        }
        forest.put(new GridPoint(x, y), spaceType);
      }
    }
    maxX = forest.keySet().stream().mapToInt(GridPoint::x).max().orElse(0);
    maxY = forest.keySet().stream().mapToInt(GridPoint::y).max().orElse(0);
  }

  @Override
  public Long part1() {
    long squares = 0L;
    for (int y = 0; y < maxY; y++) {
      for (int x = 0; x < maxX; x++) {
        final GridPoint gridPoint = new GridPoint(x, y);
        if (forest.get(gridPoint) == SpaceType.EMPTY) {
          continue;
        }
        final Map<Corner,GridPoint> corners = new EnumMap<>(Corner.class);
        corners.put(Corner.TOP_LEFT, gridPoint);
        corners.put(Corner.TOP_RIGHT, gridPoint.moveByGivenDirection(Direction2D.RIGHT));
        corners.put(Corner.BOTTOM_LEFT, gridPoint.moveByGivenDirection(Direction2D.DOWN));
        corners.put(Corner.BOTTOM_RIGHT, gridPoint.moveByGivenDirection(Direction2D.DOWN_RIGHT));
        while (corners.get(Corner.BOTTOM_RIGHT).x() <= maxX && corners.get(Corner.BOTTOM_RIGHT).y() <= maxY) {
          if (isTreeSquare(corners)) {
            squares++;
          }
          corners.put(Corner.TOP_RIGHT, corners.get(Corner.TOP_RIGHT).moveByGivenDirection(Direction2D.RIGHT));
          corners.put(Corner.BOTTOM_LEFT, corners.get(Corner.BOTTOM_LEFT).moveByGivenDirection(Direction2D.DOWN));
          corners.put(Corner.BOTTOM_RIGHT, corners.get(Corner.BOTTOM_RIGHT).moveByGivenDirection(Direction2D.DOWN_RIGHT));
        }
      }
    }
    return squares;
  }

  @Override
  public Long part2() {
    long squares = 0L;
    for (int y = 0; y < maxY; y++) {
      for (int x = 0; x < maxX; x++) {
        final GridPoint gridPoint = new GridPoint(x, y);
        if (forest.get(gridPoint) == SpaceType.EMPTY) {
          continue;
        }
        final Map<Corner,GridPoint> corners = new EnumMap<>(Corner.class);
        corners.put(Corner.TOP_LEFT, gridPoint);
        corners.put(Corner.TOP_RIGHT, gridPoint.moveByGivenDirection(Direction2D.RIGHT));
        corners.put(Corner.BOTTOM_LEFT, gridPoint.moveByGivenDirection(Direction2D.DOWN));
        corners.put(Corner.BOTTOM_RIGHT, gridPoint.moveByGivenDirection(Direction2D.DOWN_RIGHT));
        while (corners.get(Corner.BOTTOM_RIGHT).x() <= maxX && corners.get(Corner.BOTTOM_RIGHT).y() <= maxY) {
          if (isTreeSquare(corners)) {
            squares++;
          }
          final Map<Corner,GridPoint> rotatingCorners = new EnumMap<>(Corner.class);
          rotatingCorners.put(Corner.TOP_LEFT, gridPoint);
          rotatingCorners.put(Corner.TOP_RIGHT, corners.get(Corner.TOP_RIGHT).moveByGivenDirection(Direction2D.DOWN));
          rotatingCorners.put(Corner.BOTTOM_LEFT, corners.get(Corner.BOTTOM_LEFT).moveByGivenDirection(Direction2D.LEFT));
          rotatingCorners.put(Corner.BOTTOM_RIGHT, corners.get(Corner.BOTTOM_RIGHT).moveByGivenDirection(Direction2D.DOWN_LEFT));
          while (rotatingCorners.get(Corner.BOTTOM_LEFT).x() >= 0) {
            if (isTreeSquare(rotatingCorners)) {
              squares++;
            }
            rotatingCorners.put(Corner.TOP_RIGHT, rotatingCorners.get(Corner.TOP_RIGHT).moveByGivenDirection(Direction2D.DOWN));
            rotatingCorners.put(Corner.BOTTOM_LEFT, rotatingCorners.get(Corner.BOTTOM_LEFT).moveByGivenDirection(Direction2D.LEFT));
            rotatingCorners.put(Corner.BOTTOM_RIGHT, rotatingCorners.get(Corner.BOTTOM_RIGHT).moveByGivenDirection(Direction2D.DOWN_LEFT));
          }
          corners.put(Corner.TOP_RIGHT, corners.get(Corner.TOP_RIGHT).moveByGivenDirection(Direction2D.RIGHT));
          corners.put(Corner.BOTTOM_LEFT, corners.get(Corner.BOTTOM_LEFT).moveByGivenDirection(Direction2D.DOWN));
          corners.put(Corner.BOTTOM_RIGHT, corners.get(Corner.BOTTOM_RIGHT).moveByGivenDirection(Direction2D.DOWN_RIGHT));
        }
      }
    }
    return squares;
  }

  private enum SpaceType {
    TREE,
    EMPTY
  }

  private enum Corner {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
  }

  private boolean isTreeSquare(final Map<Corner, GridPoint> corners) {
    return forest.get(corners.get(Corner.TOP_LEFT)) == SpaceType.TREE
      && forest.get(corners.get(Corner.TOP_RIGHT)) == SpaceType.TREE
      && forest.get(corners.get(Corner.BOTTOM_LEFT)) == SpaceType.TREE
      && forest.get(corners.get(Corner.BOTTOM_RIGHT)) == SpaceType.TREE;
  }
}
