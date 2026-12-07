package adventofcode.y2021;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.PatternEx;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.lang.Long.parseLong;
import static java.lang.Math.abs;
import static java.lang.Math.signum;

/**
 * Day 5: Hydrothermal Venture
 * https://adventofcode.com/2021/day/5
 */
public class Problem05 extends AoCProblem<Long, Problem05> {

    public static void main(String[] args) throws Exception {
        new Problem05().loadResourceAndSolve(false);
    }

    private static PatternEx PATTERN = PatternEx.compile("([0-9]+),([0-9]+) -> ([0-9]+),([0-9]+)");
    private List<long[]> lines = new ArrayList<>();

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();
        lines = reader
            .lines()
            .map(PATTERN::findGroups)
            .map(gs -> new long[]{
                parseLong(gs[1]),
                parseLong(gs[2]),
                parseLong(gs[3]),
                parseLong(gs[4])
            }).collect(Collectors.toUnmodifiableList());
    }

    @Override
    public Long solvePartOne() throws Exception {
        Map<String, Integer> map = new HashMap<>();
        for (long[] line : lines) {
            long sx = (long) signum(line[2] - line[0]);
            long sy = (long) signum(line[3] - line[1]);
            if (sx == 0 || sy == 0) {
                long x = line[0];
                long y = line[1];
                map.compute(x + "-" + y, (k, v) -> v == null ? 1 : v + 1);
                while (x != line[2] || y != line[3]) {
                    x += sx;
                    y += sy;
                    map.compute(x + "-" + y, (k, v) -> v == null ? 1 : v + 1);
                }
            }
        }
        return map.values()
                  .stream()
                  .mapToLong(i -> i)
                  .filter(n -> n > 1)
                  .count();
    }

    @Override
    public Long solvePartTwo() throws Exception {
        Map<String, Integer> map = new HashMap<>();
        for (long[] line : lines) {
            long dx = abs(line[2] - line[0]);
            long dy = abs(line[3] - line[1]);
            long sx = (long) signum(line[2] - line[0]);
            long sy = (long) signum(line[3] - line[1]);
            if (dx == dy || dx == 0 || dy == 0) {
                long x = line[0];
                long y = line[1];
                map.compute(x + "-" + y, (k, v) -> v == null ? 1 : v + 1);
                while (x != line[2] || y != line[3]) {
                    x += sx;
                    y += sy;
                    map.compute(x + "-" + y, (k, v) -> v == null ? 1 : v + 1);
                }
            }
        }
        return map.values()
                  .stream()
                  .mapToLong(i -> i)
                  .filter(n -> n > 1)
                  .count();
    }
}
