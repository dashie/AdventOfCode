package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * Day 11: Sprawling Warehouse
 * https://adventofcode.com/2026/day/11
 */
public class Problem11 extends AoCProblem<Long, Problem11> {

    public static void main(String[] args) throws Exception {
        new Problem11().loadResourceAndSolve(false);
    }

    record Instruction(String line, char op, long n, Character cond, long limit) {}

    private List<Instruction> instructions = new LinkedList<>();

    @Override
    public void processInput(AoCInput input) throws Exception {
        // acc = 1538 - acc
        // acc = acc + 48 if acc < 460
        // acc = 2109 - acc if acc > 1055
        input.lineExs().map(l -> l.match("acc = (acc|[-0-9]+) ([+-]) (acc|[-0-9]+)(?: if acc ([><]) ([-0-9]+))?")).
            forEach(m -> {
                char op = m.getChar(2, '?');
                long n = switch (op) {
                    case '+' -> m.getLong(3);
                    case '-' -> m.getLong(1);
                    default -> throw new IllegalStateException("Invalid op: %s".formatted(op));
                };
                if (m.has(4)) {
                    char cond = m.getChar(4, '?');
                    long limit = m.getLong(5);
                    instructions.add(new Instruction(m.toString(), op, n, cond, limit));
                } else {
                    instructions.add(new Instruction(m.toString(), op, n, null, 0));
                }
            });
    }

    /**
     */
    @Override
    public Long solvePartOne() throws Exception {
        long acc = 2026;
        for (var i : instructions) {
            if (i.cond != null) {
                if ('<' == i.cond && acc >= i.limit) continue;
                if ('>' == i.cond && acc <= i.limit) continue;
            }
            if ('+' == i.op) {
                acc = acc + i.n;
            } else { // -
                acc = i.n - acc;
            }
        }
        return acc;
    }

    record Range(long from, long to) {}

    /**
     */
    @Override
    public Long solvePartTwo() throws Exception {
        List<Range> ranges = List.of(new Range(2026, 2026));
        for (var i : instructions.reversed()) {
            List<Range> prev = new ArrayList<>();
            for (var r : ranges) {
                long from;
                long to;
                if ('+' == i.op) {
                    from = r.from - i.n;
                    to = r.to - i.n;
                } else {
                    from = i.n - r.to;
                    to = i.n - r.from;
                }

                if (i.cond == null) {
                    prev.add(new Range(from, to));
                } else if ('<' == i.cond) {
                    if (from < i.limit)
                        prev.add(new Range(from, Math.min(to, i.limit - 1)));
                    if (r.to >= i.limit)
                        prev.add(new Range(Math.max(r.from, i.limit), r.to));
                } else {
                    if (to > i.limit)
                        prev.add(new Range(Math.max(from, i.limit + 1), to));
                    if (r.from <= i.limit)
                        prev.add(new Range(r.from, Math.min(r.to, i.limit)));
                }
            }

            prev.sort(Comparator.comparingLong(Range::from));
            ranges = new ArrayList<>();
            for (var r : prev) {
                if (!ranges.isEmpty()) {
                    var last = ranges.getLast();
                    if (last.to == Long.MAX_VALUE || r.from <= last.to + 1) {
                        ranges.set(ranges.size() - 1, new Range(last.from, Math.max(last.to, r.to)));
                        continue;
                    }
                }
                ranges.add(r);
            }
        }

        long result = 0;
        for (var range : ranges) {
            result += range.to - range.from + 1;
        }
        return result;
    }
}
