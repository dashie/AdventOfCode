package adventofcode.y2021;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.Arrays;

/**
 * Day 7: The Treachery of Whales
 * https://adventofcode.com/2021/day/7
 */
public class Problem07 extends AoCProblem<Long, Problem07> {

    public static void main(String[] args) throws Exception {
        new Problem07().loadResourceAndSolve(false);
    }

    private long[] positions;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();
        positions = Arrays.stream(reader
                              .readLine()
                              .split(","))
                          .mapToLong(Long::parseLong)
                          .toArray();
    }

    @Override
    public Long solvePartOne() throws Exception {
        long pos = Arrays.stream(positions).reduce(0L, Long::sum) / positions.length;
        long cost1 = evalCost(pos);
        long cost2 = evalCost(pos + 1);
        if (cost2 < cost1) {
            pos = pos + 1;
            long cost = cost2;
            while ((cost2 = evalCost(pos + 1)) < cost) {
                cost = cost2;
                pos = pos + 1;
            }
            return cost;
        } else {
            pos = pos;
            long cost = cost1;
            while ((cost1 = evalCost(pos - 1)) < cost) {
                cost = cost1;
                pos = pos - 1;
            }
            return cost;
        }
    }

    private long evalCost(long position) {
        return Arrays.stream(positions).map(n -> Math.abs(n - position)).sum();
    }

    @Override
    public Long solvePartTwo() throws Exception {
        long pos = Arrays.stream(positions).reduce(0L, Long::sum) / positions.length;
        long cost1 = evalCost2(pos);
        long cost2 = evalCost2(pos + 1);
        if (cost2 < cost1) {
            pos = pos + 1;
            long cost = cost2;
            while ((cost2 = evalCost2(pos + 1)) < cost) {
                cost = cost2;
                pos = pos + 1;
            }
            return cost;
        } else {
            pos = pos;
            long cost = cost1;
            while ((cost1 = evalCost2(pos - 1)) < cost) {
                cost = cost1;
                pos = pos - 1;
            }
            return cost;
        }
    }

    private long evalCost2(long position) {
        return Arrays.stream(positions).map(n -> {
            long d = Math.abs(n - position);
            if (d % 2 == 0) {
                return (d + 1) * (d / 2);
            } else {
                return (d + 1) * (d / 2) + (d + 1) / 2;
            }
        }).sum();
    }

}
