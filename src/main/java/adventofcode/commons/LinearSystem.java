package adventofcode.commons;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Solves equations sharing the same coefficients across one or more right-hand sides.
 * Add all rows and known values before solve(), which modifies the rows.
 * The elimination uses double arithmetic and a scale-relative tolerance for roundoff.
 */
public class LinearSystem {

    private static final double RELATIVE_TOLERANCE = 16 * Math.ulp(1.0);

    /**
     * One sparse equation: coefficients are shared by all right-hand side components.
     */
    public class Row {

        private final Map<Integer, Double> coefficients = new HashMap<>();
        private double[] rightHandSide;
        private final double[] rightHandSideScale;

        /**
         * The right-hand side is already validated and copied by addRow().
         */
        private Row(double[] rightHandSide) {
            this.rightHandSide = rightHandSide;
            this.rightHandSideScale = new double[dimensions];
            for (int i = 0; i < dimensions; i++) {
                rightHandSideScale[i] = Math.abs(rightHandSide[i]);
            }
        }

        /**
         * Set or replace a variable's coefficient; zero removes it from the sparse row.
         */
        public Row coefficient(String variable, double coefficient) {
            if (!Double.isFinite(coefficient)) throw new IllegalArgumentException("Coefficient must be finite");
            int index = varToIndex(variable);
            if (coefficient == 0) coefficients.remove(index);
            else coefficients.put(index, coefficient);
            return this;
        }
    }

    private final int dimensions;
    private final Map<String, Integer> variables = new HashMap<>();
    private final Map<Integer, double[]> solutions = new HashMap<>();
    private final List<Row> rows = new ArrayList<>();

    /**
     * dimensions is the number of right-hand sides solved with the same coefficients.
     */
    public LinearSystem(int dimensions) {
        if (dimensions < 1) throw new IllegalArgumentException("Expected at least one right-hand side");
        this.dimensions = dimensions;
    }

    /**
     * Assign each variable a stable integer index when it is first encountered.
     */
    private int varToIndex(String variable) {
        return variables.computeIfAbsent(variable, k -> variables.size());
    }

    /**
     * Validate the number and finiteness of components, then prevent external mutation.
     */
    private double[] copyValues(double[] values) {
        if (values.length != dimensions) {
            throw new IllegalArgumentException("Expected " + dimensions + " right-hand side values");
        }
        for (double value : values) {
            if (!Double.isFinite(value))
                throw new IllegalArgumentException("Values must be finite");
        }
        return values.clone();
    }

    /**
     * Create an equation with these right-hand sides; add its coefficients via coefficient().
     */
    public Row addRow(double... rightHandSide) {
        Row row = new Row(copyValues(rightHandSide));
        rows.add(row);
        return row;
    }

    /**
     * Record a value for each right-hand side so it can be substituted into the equations.
     */
    public void setKnownValue(String variable, double... value) {
        double[] copy = copyValues(value);
        solutions.put(varToIndex(variable), copy);
    }

    /**
     * Return a copy of the value, or null if the variable is unknown or not determined.
     */
    public double[] getSolution(String variable) {
        Integer index = variables.get(variable);
        double[] value = index == null ? null : solutions.get(index);
        return value == null ? null : value.clone();
    }

    /**
     * Simplify known values, eliminate pivots from all other rows, then collect solutions.
     */
    public void solve() {
        // Repeat substitution while rows are removed, since each pass can discover new values.
        int size;
        do {
            size = rows.size();
            rows.removeIf(expr -> {
                if (simplifyRow(expr))
                    return true;
                return isRedundantRow(expr);
            });
        } while (rows.size() < size);

        // Choose a pivot for each remaining row and eliminate it above and below that row.
        for (int i = 0; i < rows.size(); ++i) {
            Integer pivot = findPivot(i);
            if (pivot == null) continue;

            // Keep the pivot row unchanged while eliminating its variable from other rows.
            Row pivotRow = rows.get(i);
            double pivotCoefficient = pivotRow.coefficients.get(pivot);
            double[] pivotRhs = pivotRow.rightHandSide;
            for (int row = 0; row < rows.size(); ++row) {
                if (row == i) continue;
                Row expr = rows.get(row);
                Double coefficient = expr.coefficients.get(pivot);
                if (coefficient == null) continue;

                double factor = finite(coefficient / pivotCoefficient);
                if (factor == 0 && coefficient != 0) {
                    throw new IllegalStateException("Numerical underflow during elimination");
                }

                // Missing coefficients start at zero but can become nonzero after elimination.
                pivotRow.coefficients.keySet().forEach(var -> expr.coefficients.putIfAbsent(var, 0.0));
                expr.coefficients.entrySet().removeIf(entry -> {
                    if (entry.getKey().equals(pivot)) return true;
                    double pivotValue = pivotRow.coefficients.getOrDefault(entry.getKey(), 0.0);
                    double previous = entry.getValue();
                    double term = multiply(factor, pivotValue);
                    // Apply row = row - factor * pivotRow without multiplying entire rows.
                    double value = finite(Math.fma(-factor, pivotValue, previous));
                    entry.setValue(value);
                    return isZero(value, Math.max(Math.abs(previous), Math.abs(term)));
                });
                // Apply the same row operation to every right-hand side.
                subtract(expr, pivotRhs, pivotRow.rightHandSideScale, factor);
            }
        }

        // Substitute any newly known values and collect rows reduced to one variable.
        for (var expr : rows.reversed()) {
            simplifyRow(expr);
            isRedundantRow(expr);
        }
    }

    /**
     * An empty row is redundant only when every right-hand side is also zero.
     */
    private boolean isRedundantRow(Row row) {
        if (!row.coefficients.isEmpty())
            return false;
        for (int i = 0; i < dimensions; i++) {
            double value = row.rightHandSide[i];
            if (!Double.isFinite(value))
                throw new IllegalStateException("Non-finite right-hand side during elimination");
            if (!isZero(value, row.rightHandSideScale[i]))
                throw new IllegalStateException("Inconsistent linear system: empty row has nonzero right-hand side");
        }
        return true;
    }

    /**
     * Select a pivot variable, moving its row to the requested position.
     */
    private Integer findPivot(int position) {
        Row firstRow = rows.get(position);
        if (firstRow.coefficients.isEmpty()) return null;

        // Prefer a coefficient near +1 or -1; otherwise use the first coefficient.
        int pivot = firstRow.coefficients.keySet().iterator().next();
        for (int row = position; row < rows.size(); ++row) {
            Row expr = rows.get(row);
            var unit = expr.coefficients.entrySet().stream()
                .filter(c -> isZero(Math.abs(c.getValue()) - 1, 1))
                .findFirst()
                .orElse(null);
            if (unit != null) {
                pivot = unit.getKey();
                break;
            }
        }

        // For the chosen variable, use the largest available coefficient as pivot.
        int pivotIndex = position;
        double largest = 0;
        for (int row = position; row < rows.size(); ++row) {
            double coefficient = Math.abs(rows.get(row).coefficients.getOrDefault(pivot, 0.0));
            if (coefficient > largest) {
                largest = coefficient;
                pivotIndex = row;
            }
        }
        if (pivotIndex != position) {
            rows.set(position, rows.get(pivotIndex));
            rows.set(pivotIndex, firstRow);
        }
        return pivot;
    }

    /**
     * Substitute known values and return true if the remaining variable can be solved.
     */
    private boolean simplifyRow(Row expr) {
        expr.coefficients.entrySet().removeIf(c -> {
            double[] value = solutions.get(c.getKey());
            if (value == null) return false;
            // Move the known term to the right-hand side and remove its coefficient.
            subtract(expr, value, null, c.getValue());
            return true;
        });
        if (expr.coefficients.size() != 1) return false;

        // A row with one variable gives its value for every right-hand side.
        var c = expr.coefficients.entrySet().iterator().next();
        double[] value = new double[dimensions];
        for (int i = 0; i < dimensions; i++) {
            value[i] = finite(expr.rightHandSide[i] / c.getValue());
            if (value[i] == 0 && expr.rightHandSide[i] != 0)
                throw new IllegalStateException("Numerical underflow while solving a variable");
        }
        solutions.put(c.getKey(), value);
        return true;
    }

    /**
     * Compare a cancellation residual against the scale of its operands.
     */
    private static boolean isZero(double value, double scale) {
        return Math.abs(value) <= RELATIVE_TOLERANCE * scale;
    }

    /**
     * Apply a subtraction to each right-hand side and track its cancellation scale.
     */
    private void subtract(Row row, double[] values, double[] scales, double factor) {
        for (int i = 0; i < dimensions; i++) {
            double termScale = multiply(Math.abs(factor), scales == null ? Math.abs(values[i]) : scales[i]);
            double result = finite(Math.fma(-factor, values[i], row.rightHandSide[i]));
            row.rightHandSideScale[i] = Math.max(Math.max(row.rightHandSideScale[i], termScale), Math.abs(result));
            row.rightHandSide[i] = result;
        }
    }

    /**
     * Detect loss of a nonzero product to underflow as well as overflow.
     */
    private static double multiply(double a, double b) {
        double result = finite(a * b);
        if (result == 0 && a != 0 && b != 0)
            throw new IllegalStateException("Numerical underflow during linear system calculation");
        return result;
    }

    /**
     * Report arithmetic overflow or invalid operations instead of returning a bogus solution.
     */
    private static double finite(double value) {
        if (!Double.isFinite(value))
            throw new IllegalStateException("Non-finite result during linear system calculation");
        return value;
    }
}
