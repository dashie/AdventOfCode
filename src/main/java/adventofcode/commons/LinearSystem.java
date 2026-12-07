package adventofcode.commons;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Solves equations sharing the same coefficients across one or more right-hand sides.
 * Add all rows and known values before solve(), which modifies the rows.
 * The elimination uses double arithmetic and an absolute tolerance for zero.
 */
public class LinearSystem {

    private static final double EPSILON = 1e-10;

    /**
     * One sparse equation: coefficients are shared by all right-hand side components.
     */
    public class Row {

        private final Map<Integer, Double> coefficients = new HashMap<>();
        private double[] rightHandSide;

        /**
         * The right-hand side is already validated and copied by addRow().
         */
        private Row(double[] rightHandSide) {
            this.rightHandSide = rightHandSide;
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
        // Repeat substitution while rows are removed,
        // since each pass can discover new values.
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

                // Missing coefficients start at zero but can become nonzero after elimination.
                pivotRow.coefficients.keySet().forEach(var -> expr.coefficients.putIfAbsent(var, 0.0));
                expr.coefficients.entrySet().removeIf(entry -> {
                    double pivotValue = pivotRow.coefficients.getOrDefault(entry.getKey(), 0.0);
                    // Apply row = pivotCoefficient * row - coefficient * pivotRow.
                    double value = entry.getValue() * pivotCoefficient - pivotValue * coefficient;
                    entry.setValue(value);
                    // Treat small coefficients as zero to limit floating-point residue.
                    return isZero(value);
                });
                // Apply the same row operation to every right-hand side.
                expr.rightHandSide = add(mul(expr.rightHandSide, pivotCoefficient), mul(pivotRhs, -coefficient));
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
        for (double value : row.rightHandSide) {
            if (!Double.isFinite(value))
                throw new IllegalStateException("Non-finite right-hand side during elimination");
            if (!isZero(value))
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
        for (int row = position; row < rows.size(); ++row) {
            Row expr = rows.get(row);
            var unit = expr.coefficients.entrySet().stream()
                .filter(c -> isZero(Math.abs(c.getValue()) - 1))
                .findFirst()
                .orElse(null);
            if (unit != null) {
                rows.set(position, expr);
                rows.set(row, firstRow);
                return unit.getKey();
            }
        }
        return firstRow.coefficients.keySet().iterator().next();
    }

    /**
     * Substitute known values and return true if the remaining variable can be solved.
     */
    private boolean simplifyRow(Row expr) {
        expr.coefficients.entrySet().removeIf(c -> {
            double[] value = solutions.get(c.getKey());
            if (value == null) return false;
            // Move the known term to the right-hand side and remove its coefficient.
            expr.rightHandSide = add(expr.rightHandSide, mul(value, -c.getValue()));
            return true;
        });
        if (expr.coefficients.size() != 1) return false;

        // A row with one variable gives its value for every right-hand side.
        var c = expr.coefficients.entrySet().iterator().next();
        double[] value = div(expr.rightHandSide, c.getValue());
        solutions.put(c.getKey(), value);
        return true;
    }

    /**
     * Treat values smaller than the absolute tolerance as zero.
     */
    private static boolean isZero(double value) {
        return Math.abs(value) < EPSILON;
    }

    /**
     * Add corresponding right-hand side components.
     */
    private double[] add(double[] a, double[] b) {
        double[] result = new double[dimensions];
        for (int i = 0; i < dimensions; i++) result[i] = a[i] + b[i];
        return result;
    }

    /**
     * Scale each right-hand side component by the same coefficient.
     */
    private double[] mul(double[] values, double factor) {
        double[] result = new double[dimensions];
        for (int i = 0; i < dimensions; i++) result[i] = values[i] * factor;
        return result;
    }

    /**
     * Divide each right-hand side component by the variable's coefficient.
     */
    private double[] div(double[] values, double divisor) {
        double[] result = new double[dimensions];
        for (int i = 0; i < dimensions; i++) result[i] = values[i] / divisor;
        return result;
    }
}
