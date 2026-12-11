package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.MemoizationCache;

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

    record StepBack(long acc, int i) {}

    /**
     */
    public Long solvePartTwo() throws Exception {
        long result = countLocations(2026, instructions.size() - 1, false);
        log("\n");
        return result;
    }

    private MemoizationCache<Long> countLocationsCache = new MemoizationCache<>();

    private long countLocations(long acc, int nth, boolean matchesCondition) {
        return countLocationsCache.key(nth, acc).andCompute(() -> {
            if (nth < 0) {
                log("%s, ", acc);
                return 1L;
            }
            var i = instructions.get(nth);
            var prevAcc = acc;
            var prevI = nth - 1;
            if ('+' == i.op) {
                prevAcc = acc - i.n;
            } else {
                prevAcc = i.n - acc;
            }
            long count = 0;
            if (i.cond == null) {
                count = countLocations(prevAcc, prevI, true);
            } else {
                if ('<' == i.cond && prevAcc < i.limit)
                    count += countLocations(prevAcc, prevI, true);
                if ('<' == i.cond && acc >= i.limit)
                    count += countLocations(acc, prevI, false);
                if ('>' == i.cond && prevAcc > i.limit)
                    count += countLocations(prevAcc, prevI, true);
                if ('>' == i.cond && acc <= i.limit)
                    count += countLocations(acc, prevI, false);
            }
            return count;
        });
    }

    public Long solvePartTwoSample() throws Exception {
        LinkedList<Long> results = new LinkedList<>();

        LinkedList<StepBack> stepBacks = new LinkedList<>();
        stepBacks.add(new StepBack(2026, instructions.size() - 1));

        while (!stepBacks.isEmpty()) {
            var s = stepBacks.removeFirst();
            if (s.i < 0) {
                results.add(s.acc);
                continue;
            }

            var i = instructions.get(s.i);
            var prevAcc = s.acc;
            var prevI = s.i - 1;
            if ('+' == i.op) {
                prevAcc = s.acc - i.n;
            } else {
                prevAcc = i.n - s.acc;
            }
            if (i.cond == null) {
                stepBacks.add(new StepBack(prevAcc, prevI));
            } else {
                if ('<' == i.cond && prevAcc < i.limit)
                    stepBacks.add(new StepBack(prevAcc, prevI));
                if ('<' == i.cond && s.acc >= i.limit)
                    stepBacks.add(new StepBack(s.acc, prevI));
                if ('>' == i.cond && prevAcc > i.limit)
                    stepBacks.add(new StepBack(prevAcc, prevI));
                if ('>' == i.cond && s.acc <= i.limit)
                    stepBacks.add(new StepBack(s.acc, prevI));
            }
        }

        //results.sort(Comparator.naturalOrder());
        // log("%s\n", results);
        return (long) results.size();
    }
}
