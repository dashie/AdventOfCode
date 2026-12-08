package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.LinearSystem;

/**
 * Day 7: Lava Flows
 * https://adventofcode.com/2026/day/7
 */
public class Problem07 extends AoCProblem<String, Problem07> {

    public static void main(String[] args) throws Exception {
        new Problem07().loadResourceAndSolve(false);
    }

    private final LinearSystem ls = new LinearSystem(2);

    @Override

    public void processInput(AoCInput input) throws Exception {
        input.lineExs()
            .forEach(l -> {
                //                1                 2      3      4          5               6                7            8
                var m = l.match("([A-Z]+) is (?:at (\\d+),(\\d+)|([+-]\\d+),([+-]\\d+) from ([A-Z]+)|between ([A-Z]+) and ([A-Z]+))");
                String id = m.get(1);
                if (m.has(2)) {
                    long x = m.getLong(2);
                    long y = m.getLong(3);
                    ls.setKnownValue(id, x, y);
                } else if (m.has(6)) {
                    String fromId = m.get(6);
                    long dx = m.getLong(4);
                    long dy = m.getLong(5);
                    ls.addRow(dx, dy)
                        .coefficient(id, 1.0)
                        .coefficient(fromId, -1.0);
                } else {
                    String aId = m.get(7);
                    String bId = m.get(8);
                    ls.addRow(0, 0)
                        .coefficient(id, 2.0)
                        .coefficient(aId, -1.0)
                        .coefficient(bId, -1.0);
                }
            });
    }

    /**
     * As he hands you the document from the inside of his hat,
     * the Elf warns you to be careful; there are a lot of extra
     * unrelated instructions in there for non-shovel things.
     * What are the coordinates of the SHOVEL?
     */
    @Override
    public String solvePartOne() throws Exception {
        ls.solve();
        double[] x = ls.getSolution("SHOVEL");
        if (x == null) throw new IllegalStateException("Cannot solve SHOVEL variable");
        return format(x[0]) + "," + format(x[1]);
    }

    /**
     * Check your location instructions again.
     * What are the coordinates of the X?
     */
    @Override
    public String solvePartTwo() throws Exception {
        ls.solve();
        double[] x = ls.getSolution("X");
        if (x == null) throw new IllegalStateException("Cannot solve X variable");
        return format(x[0]) + "," + format(x[1]);
    }

    private String format(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }
}
