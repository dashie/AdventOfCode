package adventofcode.commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LinearSystemTest {

    @Test
    void solvesSingleRightHandSideWithFreeVariable() {
        var system = new LinearSystem(1);
        system.addRow(7).coefficient("x", 1).coefficient("a", 1).coefficient("b", 1);
        system.addRow(7).coefficient("a", 1).coefficient("b", 1);

        system.solve();

        assertArrayEquals(new double[]{0}, system.getSolution("x"), 1e-10);
        assertNull(system.getSolution("a"));
        assertNull(system.getSolution("b"));
    }

    @Test
    void solvesMultipleRightHandSidesAndCopiesValues() {
        var system = new LinearSystem(3);
        double[] known = {1, 2, 3};
        double[] rhs = {4, 5, 6};
        system.setKnownValue("y", known);
        system.addRow(rhs).coefficient("x", 1).coefficient("y", 1);
        known[0] = 100;
        rhs[0] = 100;

        system.solve();
        double[] solution = system.getSolution("x");
        assertArrayEquals(new double[]{3, 3, 3}, solution, 1e-10);
        solution[0] = 100;
        assertArrayEquals(new double[]{3, 3, 3}, system.getSolution("x"), 1e-10);
    }

    @Test
    void rejectsIncorrectDimensions() {
        var system = new LinearSystem(2);
        assertThrows(IllegalArgumentException.class, () -> system.addRow(1));
        assertThrows(IllegalArgumentException.class, () -> system.setKnownValue("x", 1));
    }

    @Test
    void ignoresZeroCoefficients() {
        var system = new LinearSystem(1);
        system.addRow(4).coefficient("x", 1).coefficient("y", 0);

        system.solve();

        assertArrayEquals(new double[]{4}, system.getSolution("x"), 1e-10);
        assertNull(system.getSolution("y"));
    }

    @Test
    void rejectsInconsistentRowAfterSubstitutingKnownValue() {
        var system = new LinearSystem(2);
        system.setKnownValue("x", 1, 2);
        system.addRow(1, 3).coefficient("x", 1);

        assertThrows(IllegalStateException.class, system::solve);
    }

    @Test
    void rejectsInconsistentEmptyRow() {
        var system = new LinearSystem(2);
        system.addRow(0, 5);

        assertThrows(IllegalStateException.class, system::solve);
    }

    @Test
    void rejectsInconsistentRowAfterElimination() {
        var system = new LinearSystem(1);
        system.addRow(1).coefficient("x", 1).coefficient("y", 1);
        system.addRow(2).coefficient("x", 1).coefficient("y", 1);

        assertThrows(IllegalStateException.class, system::solve);
    }

    @Test
    void acceptsRedundantRowsWithinTolerance() {
        var system = new LinearSystem(1);
        system.addRow(1).coefficient("x", 1).coefficient("y", 1);
        system.addRow(1 + 1e-11).coefficient("x", 1).coefficient("y", 1);
        system.addRow(0);

        system.solve();

        assertNull(system.getSolution("x"));
        assertNull(system.getSolution("y"));
    }
}
