package dev.kmunton.year2026.day7;

import dev.kmunton.utils.days.Day;
import dev.kmunton.utils.geometry.GridPoint;

import org.sosy_lab.common.configuration.InvalidConfigurationException;
import org.sosy_lab.common.rationals.Rational;
import org.sosy_lab.java_smt.SolverContextFactory;
import org.sosy_lab.java_smt.api.BooleanFormula;
import org.sosy_lab.java_smt.api.BooleanFormulaManager;
import org.sosy_lab.java_smt.api.Model;
import org.sosy_lab.java_smt.api.NumeralFormula.RationalFormula;
import org.sosy_lab.java_smt.api.ProverEnvironment;
import org.sosy_lab.java_smt.api.RationalFormulaManager;
import org.sosy_lab.java_smt.api.SolverContext;
import org.sosy_lab.java_smt.api.SolverContext.ProverOptions;
import org.sosy_lab.java_smt.api.SolverException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Advent of Code 2026, Day 7.
 *
 * <p>Each input line describes where a named location is, in one of three ways:
 * <ul>
 *   <li>{@code NAME is at x,y}: an absolute position.</li>
 *   <li>{@code NAME is dx,dy from OTHER}: a fixed offset from another location.</li>
 *   <li>{@code NAME is between A and B}: the midpoint of two other locations.</li>
 * </ul>
 *
 * <p>Locations may reference each other in any order, so rather than resolving them by hand
 * this solution turns every line into a linear equation and lets an SMT solver (SMTInterpol,
 * via JavaSMT) find the coordinates. Rational arithmetic is used because midpoints can
 * produce fractional coordinates.
 *
 * <p>Both parts use the same constraint system; they only differ in which location is solved for.
 */
public class Day7 implements Day<String, String> {

  /** Parsed instructions, in input order. Order does not matter for solving. */
  private final List<Instruction> instructions = new ArrayList<>();

  public Day7(final List<String> input) {
    processData(input);
  }

  /**
   * Parses each input line into an {@link Instruction}.
   *
   * <p>Lines are split on the first " is " into a location name and a definition. The
   * definition is then classified by its prefix/contents:
   * <ul>
   *   <li>starts with "at " becomes {@link InstructionType#AT}</li>
   *   <li>starts with "between " becomes {@link InstructionType#BETWEEN}</li>
   *   <li>contains " from " becomes {@link InstructionType#FROM}</li>
   * </ul>
   * Anything else is rejected with an {@link IllegalArgumentException}.
   */
  @Override
  public void processData(final List<String> input) {
    // Make processData safe to call more than once.
    instructions.clear();

    for (final String rawLine : input) {
      final String line = rawLine.trim();

      // Ignore blank lines (e.g. trailing newline in the input file).
      if (line.isEmpty()) {
        continue;
      }

      // Limit of 2 so that only the first " is " separates name from definition.
      final String[] parts = line.split(" is ", 2);

      if (parts.length != 2) {
        throw new IllegalArgumentException("Invalid instruction: " + line);
      }

      final String location = parts[0].trim();
      final String definition = parts[1].trim();

      final Instruction instruction;

      if (definition.startsWith("at ")) {
        // "at x,y": absolute coordinate. substring(3) drops the "at " prefix.
        instruction = new Instruction(location, InstructionType.AT, parsePoint(definition.substring(3)), List.of());
      } else if (definition.startsWith("between ")) {
        // "between A and B": midpoint of two locations. substring(8) drops "between ".
        final String[] locations = definition.substring(8).split(" and ", 2);

        if (locations.length != 2) {
          throw new IllegalArgumentException("Invalid BETWEEN instruction: " + line);
        }

        // No fixed point is needed here; the position depends only on the two referenced locations.
        instruction = new Instruction(location, InstructionType.BETWEEN, null, List.of(locations[0].trim(), locations[1].trim()));
      } else if (definition.contains(" from ")) {
        // "dx,dy from OTHER": the left side is an offset, the right side is the reference location.
        final String[] relativeParts = definition.split(" from ", 2);

        instruction = new Instruction(location, InstructionType.FROM, parsePoint(relativeParts[0]), List.of(relativeParts[1].trim()));
      } else {
        throw new IllegalArgumentException("Unknown instruction: " + line);
      }
      instructions.add(instruction);
    }
  }

  /**
   * Parses a "x,y" string into a {@link GridPoint}. Used both for absolute coordinates
   * ({@code AT}) and for offsets ({@code FROM}). Whitespace around each number is ignored.
   */
  private GridPoint parsePoint(final String input) {
    final int[] parts = Arrays.stream(input.split(","))
                              .map(String::trim)
                              .mapToInt(Integer::parseInt)
                              .toArray();

    // Exactly two components are required: x and y.
    if (parts.length != 2) {
      throw new IllegalArgumentException("Invalid coordinate: " + input);
    }

    return new GridPoint(parts[0], parts[1]);
  }

  /**
   * Gets or creates the SMT variables for a location.
   *
   * <p>Each named location is modelled as a pair of rational variables, {@code NAME_x} and
   * {@code NAME_y}. They are created lazily the first time a name is seen (whether as the
   * subject or as a reference of an instruction) and cached in {@code points}, so every
   * mention of the same name shares the same variables. That sharing is what links the
   * separate equations into a single system.
   */
  private SmtPoint getPoint(
    final RationalFormulaManager rationalManager,
    final Map<String, SmtPoint> points,
    final String location
  ) {
    return points.computeIfAbsent(
      location,
      name -> new SmtPoint(
        rationalManager.makeVariable(name + "_x"),
        rationalManager.makeVariable(name + "_y")
      )
    );
  }

  /**
   * Converts all instructions into SMT constraints and adds them to the prover.
   *
   * <p>Every instruction yields two equalities, one for the x axis and one for the y axis:
   * <ul>
   *   <li>AT: {@code dest = (cx, cy)}</li>
   *   <li>FROM: {@code dest = origin + (dx, dy)}</li>
   *   <li>BETWEEN: {@code 2 * dest = first + second}</li>
   * </ul>
   */
  private void addConstraints(
    final RationalFormulaManager rationalManager,
    final ProverEnvironment prover,
    final Map<String, SmtPoint> points
  ) throws InterruptedException {
    // Constant 2, used for the midpoint equation.
    final RationalFormula two = rationalManager.makeNumber(2);

    for (final Instruction instruction : instructions) {
      // The location being defined by this instruction.
      final SmtPoint destination =
        getPoint(
          rationalManager,
          points,
          instruction.location()
        );

      switch (instruction.type()) {

        case AT -> {
          final GridPoint coordinate = instruction.point();

          // Pin the destination to the exact given coordinate.
          prover.addConstraint(
            rationalManager.equal(
              destination.x(),
              rationalManager.makeNumber(coordinate.x())
            )
          );

          prover.addConstraint(
            rationalManager.equal(
              destination.y(),
              rationalManager.makeNumber(coordinate.y())
            )
          );
        }

        case FROM -> {
          // The single referenced location is the origin the offset is measured from.
          final SmtPoint origin =
            getPoint(
              rationalManager,
              points,
              instruction.locations().get(0)
            );

          final GridPoint offset = instruction.point();

          // dest.x = origin.x + offset.x
          prover.addConstraint(
            rationalManager.equal(
              destination.x(),
              rationalManager.add(
                origin.x(),
                rationalManager.makeNumber(offset.x())
              )
            )
          );

          // dest.y = origin.y + offset.y
          prover.addConstraint(
            rationalManager.equal(
              destination.y(),
              rationalManager.add(
                origin.y(),
                rationalManager.makeNumber(offset.y())
              )
            )
          );
        }

        case BETWEEN -> {
          // The two endpoints whose midpoint the destination is.
          final SmtPoint first =
            getPoint(
              rationalManager,
              points,
              instruction.locations().get(0)
            );

          final SmtPoint second =
            getPoint(
              rationalManager,
              points,
              instruction.locations().get(1)
            );

          // Midpoint: dest = (first + second) / 2. It is written as
          // 2 * dest = first + second so that only linear multiplication by a
          // constant is needed (no division), which the solver handles well.

          prover.addConstraint(
            rationalManager.equal(
              rationalManager.multiply(two, destination.x()),
              rationalManager.add(first.x(), second.x())
            )
          );

          prover.addConstraint(
            rationalManager.equal(
              rationalManager.multiply(two, destination.y()),
              rationalManager.add(first.y(), second.y())
            )
          );
        }
      }
    }
  }

  /**
   * Solves for a location and returns its coordinates as {@code "x,y"}.
   *
   * <p>Steps:
   * <ol>
   *   <li>Build the constraint system from all instructions.</li>
   *   <li>Check it is satisfiable; otherwise there is no consistent placement.</li>
   *   <li>Read the target's coordinates from the solver's model.</li>
   *   <li>Verify uniqueness: ask the solver for any solution where the target differs from the
   *       one found. If one exists, the input under-determines the location, so fail.</li>
   * </ol>
   *
   * @throws IllegalStateException if the system is unsatisfiable, the target has no value,
   *                               the target is not uniquely determined, or the solver fails
   */
  private String solve(final String location) {
    // The solver context owns native/solver resources, so it is closed via try-with-resources.
    try (SolverContext context =
      SolverContextFactory.createSolverContext(
        SolverContextFactory.Solvers.SMTINTERPOL
      )) {

      final RationalFormulaManager rationalManager =
        context.getFormulaManager().getRationalFormulaManager();

      final BooleanFormulaManager booleanManager =
        context.getFormulaManager().getBooleanFormulaManager();

      // GENERATE_MODELS is required so we can read concrete values after a SAT result.
      final ProverEnvironment prover =
        context.newProverEnvironment(ProverOptions.GENERATE_MODELS);

      try (prover) {
        // Name -> (x, y) variables, shared across all constraints.
        final Map<String, SmtPoint> points = new HashMap<>();

        addConstraints(
          rationalManager,
          prover,
          points
        );

        // Fetch (or create) the target's variables. If the name never appeared in the
        // input this creates unconstrained variables, which the uniqueness check below rejects.
        final SmtPoint target =
          getPoint(rationalManager, points, location);

        // Check whether the entire constraint system is satisfiable.

        if (prover.isUnsat()) {
          throw new IllegalStateException(
            "No solution exists for location: " + location
          );
        }

        final Rational xValue;
        final Rational yValue;

        // Extract the target coordinates from the model.
        // The model is closed automatically once the values have been read.

        try (Model model = prover.getModel()) {
          xValue = model.evaluate(target.x());
          yValue = model.evaluate(target.y());
        }

        if (xValue == null || yValue == null) {
          throw new IllegalStateException(
            "Could not determine coordinates for: " + location
          );
        }

        // Check if another solution exists where either
        // coordinate differs from the current solution.
        //
        // push()/pop() create a temporary scope so the extra "different" constraint
        // is discarded afterwards and does not affect the prover's base constraints.

        prover.push();

        try {
          // target.x != xValue
          final BooleanFormula differentX =
            booleanManager.not(
              rationalManager.equal(
                target.x(),
                rationalManager.makeNumber(xValue)
              )
            );

          // target.y != yValue
          final BooleanFormula differentY =
            booleanManager.not(
              rationalManager.equal(
                target.y(),
                rationalManager.makeNumber(yValue)
              )
            );

          // Require at least one coordinate to differ from the first solution.
          prover.addConstraint(
            booleanManager.or(differentX, differentY)
          );

          // If this is still satisfiable, a second valid placement exists,
          // meaning the answer is ambiguous.
          if (!prover.isUnsat()) {
            throw new IllegalStateException(
              "Location is not uniquely determined: " + location
            );
          }

        } finally {
          // Always remove the temporary constraint, even when throwing.
          prover.pop();
        }

        return formatCoordinate(xValue)
          + ","
          + formatCoordinate(yValue);
      }

    } catch (InvalidConfigurationException | SolverException | InterruptedException e) {
      // Wrap checked solver exceptions, since the Day interface does not declare them.
      throw new IllegalStateException(
        "Failed to solve location: " + location,
        e
      );
    }
  }

  /**
   * Formats an exact rational coordinate.
   *
   * <p>Whole numbers are printed as plain integers (e.g. {@code 5}); anything else is printed
   * as an exact fraction (e.g. {@code 7/2}) to avoid floating point rounding.
   */
  private String formatCoordinate(final Rational value) {
    if (value.isIntegral()) {
      return value.getNum().toString();
    }

    return value.getNum() + "/" + value.getDen();
  }

  /** Part 1: the coordinates of the {@code SHOVEL}. */
  @Override
  public String part1() {
    return solve("SHOVEL");
  }

  /** Part 2: the coordinates of {@code X}. */
  @Override
  public String part2() {
    return solve("X");
  }

  /** The three kinds of line that can appear in the input. */
  private enum InstructionType {
    /** Absolute position: {@code NAME is at x,y}. */
    AT,
    /** Offset from another location: {@code NAME is dx,dy from OTHER}. */
    FROM,
    /** Midpoint of two locations: {@code NAME is between A and B}. */
    BETWEEN
  }

  /**
   * One parsed input line.
   *
   * @param location  the name being defined
   * @param type      which kind of instruction this is
   * @param point     the coordinate (AT) or offset (FROM); {@code null} for BETWEEN
   * @param locations referenced locations: one for FROM, two for BETWEEN, empty for AT
   */
  private record Instruction(
    String location,
    InstructionType type,
    GridPoint point,
    List<String> locations
  ) {
  }

  /** The pair of SMT rational variables representing a location's x and y coordinates. */
  private record SmtPoint(
    RationalFormula x,
    RationalFormula y
  ) {
  }
}
