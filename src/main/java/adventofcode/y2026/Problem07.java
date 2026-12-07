package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Day 7: Lava Flows
 * https://adventofcode.com/2026/day/7
 */
public class Problem07 extends AoCProblem<String, Problem07> {

    public static void main(String[] args) throws Exception {
        new Problem07().loadResourceAndSolve(false);
    }

    public class Location {

        String id;
        String def;
        long x;
        long y;

        boolean resolved;
        Supplier<Location> resolver;

        public Location(long x, long y) {
            this.resolved = true;
            this.x = x;
            this.y = y;
        }

        public Location(String id, String def, long x, long y) {
            this.id = id;
            this.def = def;
            this.resolved = true;
            this.x = x;
            this.y = y;
        }

        public Location(String id, String def, Supplier<Location> resolver) {
            this.id = id;
            this.def = def;
            this.resolver = resolver;
        }

        public Location resolve() {
            if (!resolved) {
                var l = this.resolver.get();
                this.resolved = true;
                this.x = l.x;
                this.y = l.y;
            }
            return this;
        }

        @Override
        public String toString() {
            return def;
        }
    }

    private Map<String, Location> locations = new HashMap<>();

    //
    public class Expression {

        Map<Integer, Long> C = new HashMap<>(); // coefficients
        long[] r; // right value
    }

    private Map<String, Integer> varToIndex = new HashMap<>();
    private Map<Integer, String> indexToVar = new HashMap<>();
    private Map<Integer, long[]> solutions = new HashMap<>();
    private List<Expression> expressions = new ArrayList<>();

    public int varToIndex(String var) {
        return varToIndex.computeIfAbsent(var, k -> {
            int index = varToIndex.size();
            indexToVar.put(index, k);
            return index;
        });
    }

    @Override

    public void processInput(AoCInput input) throws Exception {

        input.lineExs()
            .forEach(l -> {
                String def = l.toString();
                //                1                 2      3      4          5               6                7            8
                var m = l.match("([A-Z]+) is (?:at (\\d+),(\\d+)|([+-]\\d+),([+-]\\d+) from ([A-Z]+)|between ([A-Z]+) and ([A-Z]+))");
                String id = m.get(1);
                if (m.has(2)) {
                    long x = m.getLong(2);
                    long y = m.getLong(3);
                    locations.put(id, new Location(id, def, m.getLong(2), m.getLong(3)));
                } else if (m.has(6)) {
                    String fromId = m.get(6);
                    long dx = m.getLong(4);
                    long dy = m.getLong(5);
                    locations.put(id, new Location(id, def, () -> {
                        var from = locations.get(fromId).resolve();
                        return new Location(from.x + dx, from.y + dy);
                    }));
                } else {
                    String aId = m.get(7);
                    String bId = m.get(8);
                    locations.put(id, new Location(id, def, () -> {
                        var a = locations.get(aId).resolve();
                        var b = locations.get(bId).resolve();
                        return new Location((a.x + b.x) / 2, (a.y + b.y) / 2);
                    }));
                }
            });


        input.lineExs()
            .forEach(l -> {
                Expression expr = new Expression();
                //                1                 2      3      4          5               6                7            8
                var m = l.match("([A-Z]+) is (?:at (\\d+),(\\d+)|([+-]\\d+),([+-]\\d+) from ([A-Z]+)|between ([A-Z]+) and ([A-Z]+))");
                String id = m.get(1);
                if (m.has(2)) {
                    long x = m.getLong(2);
                    long y = m.getLong(3);
                    solutions.put(varToIndex(id), new long[]{x, y});
                } else if (m.has(6)) {
                    String fromId = m.get(6);
                    long dx = m.getLong(4);
                    long dy = m.getLong(5);
                    expr.C.put(varToIndex(id), 1L);
                    expr.C.put(varToIndex(fromId), -1L);
                    expr.r = new long[]{dx, dy};
                } else {
                    String aId = m.get(7);
                    String bId = m.get(8);
                    expr.C.put(varToIndex(id), 2L);
                    expr.C.put(varToIndex(aId), -1L);
                    expr.C.put(varToIndex(bId), -1L);
                    expr.r = new long[]{0, 0};
                }

                expressions.add(expr);
            });
    }

    /**
     */
    @Override
    public String solvePartOne() throws Exception {
        Location l = locations.get("SHOVEL").resolve();
        return l.x + "," + l.y;
    }

    /**
     */
    @Override
    public String solvePartTwo() throws Exception {

        // simplify, iterate until I can remove known values;
        int size;
        do {
            size = expressions.size();
            expressions.removeIf(expr -> {
                expr.C.entrySet().removeIf(c -> {
                    long[] v = solutions.get(c.getKey());
                    if (v == null) return false;
                    expr.r = add(expr.r, mul(v, -c.getValue()));
                    return true;
                });
                if (expr.C.size() == 1) {
                    var c = expr.C.entrySet().stream().findFirst().get();
                    long[] v = div(expr.r, c.getValue());
                    solutions.put(c.getKey(), v);
                    return true;
                }
                return expr.C.size() == 0;
            });
        } while (expressions.size() < size);

        //
        long[] shovel = solutions.get(varToIndex("SHOVEL"));

        // solve linear system
        for (int i = 0; i < expressions.size(); ++i) {

            // find pivot with 1 or -1
            Expression findPivotExpr = expressions.get(i);
            if (findPivotExpr.C.size() == 0) continue;

            int pivot = findPivotExpr.C.entrySet().stream().map(e -> e.getKey()).findFirst().get();
            for (int r = i; r < expressions.size(); ++r) {
                Expression expr = expressions.get(r);

                var pc = expr.C.entrySet().stream()
                    .filter(c -> c.getValue() == 1 || c.getValue() == -1)
                    .findFirst()
                    .orElseGet(() -> null);

                if (pc != null) {
                    Expression e0 = expressions.get(i);
                    expressions.set(i, expr);
                    expressions.set(r, e0);
                    findPivotExpr = expr;
                    pivot = pc.getKey();
                    break;
                }
            }
            final var pivotExpr = findPivotExpr;

            // reduce using pivot
            final Long pc = pivotExpr.C.get(pivot);
            final long[] pr = pivotExpr.r;
            for (int r = i + 1; r < expressions.size(); ++r) {
                Expression expr = expressions.get(r);
                if (expr.C.containsKey(pivot)) {
                    long c = expr.C.get(pivot);
                    expr.C.entrySet().removeIf(e -> {
                        long pci = pivotExpr.C.getOrDefault(e.getKey(), 0L);
                        long v = e.getValue() * pc - pci * c;
                        e.setValue(v);
                        return v == 0;
                    });
                    expr.r = add(mul(expr.r, pc), mul(pr, -c));
                }
            }
        }

        // solve matrix in reverse order
        for (var expr : expressions.reversed()) {
            expr.C.entrySet().removeIf(c -> {
                long[] v = solutions.get(c.getKey());
                if (v == null) return false;
                expr.r = add(expr.r, mul(v, -c.getValue()));
                return true;
            });
            if (expr.C.size() == 1) {
                var c = expr.C.entrySet().stream().findFirst().get();
                long[] v = div(expr.r, c.getValue());
                solutions.put(c.getKey(), v);
            }
        }

        long[] x = solutions.get(varToIndex("X"));
        return x[0] + "," + x[1];
    }

    public long[] add(long[] v, long[] v1) {
        return new long[]{v[0] + v1[0], v[1] + v1[1]};
    }

    public long[] mul(long[] v, long c) {
        return new long[]{v[0] * c, v[1] * c};
    }

    public long[] div(long[] v, long c) {
        return new long[]{v[0] / c, v[1] / c};
    }
}
