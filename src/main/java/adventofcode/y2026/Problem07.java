package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

/**
 * Day 7:
 * https://adventofcode.com/2026/day/7
 */
public class Problem07 extends AoCProblem<Long, Problem07> {

    public static void main(String[] args) throws Exception {
        new Problem07().loadResourceAndSolve(false);
    }

    private long[] numbers;

    @Override
    public void processInput(AoCInput input) throws Exception {
        numbers = input.lines().mapToLong(Long::parseLong).toArray();
    }

    /**
     */
    @Override
    public Long solvePartOne() throws Exception {
        long result = 0;
        return result;
    }

    /**
     */
    @Override
    public Long solvePartTwo() throws Exception {
        long result = 0;
        return result;
    }
}
