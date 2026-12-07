package adventofcode.y2019;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.Arrays;

/**
 * Day 5: Sunny with a Chance of Asteroids
 * https://adventofcode.com/2019/day/5
 */
public class Problem05 extends AoCProblem<Integer, Problem05> {

    public static void main(String[] args) throws Exception {
        new Problem05().loadResourceAndSolve(false);
    }

    IntCodeComputer icp;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        long[] data = Arrays.stream(reader
                                .readLine()
                                .split(","))
                            .mapToLong(str -> Long.parseLong(str))
                            .toArray();

        icp = new IntCodeComputer(data);
    }

    /**
     * After providing 1 to the only input instruction and passing all the tests,
     * what diagnostic code does the program produce?
     */
    @Override
    public Integer solvePartOne() throws Exception {
        icp.reset();
        icp.run(1);
        return icp.readStdout().getLast().intValue();
    }

    /**
     * This time, when the TEST diagnostic program runs its input
     * instruction to get the ID of the system to test, provide it 5,
     * the ID for the ship's thermal radiator controller.
     * This diagnostic test suite only outputs one number, the diagnostic code.
     * What is the diagnostic code for system ID 5?
     */
    @Override
    public Integer solvePartTwo() throws Exception {
        icp.reset();
        icp.run(5);
        return icp.readStdout().getLast().intValue();
    }
}
