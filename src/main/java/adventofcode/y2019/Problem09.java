package adventofcode.y2019;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.Arrays;

/**
 * Day 9: Sensor Boost
 * https://adventofcode.com/2019/day/9
 */
public class Problem09 extends AoCProblem<Long, Problem09> {

    public static void main(String[] args) throws Exception {
        new Problem09().loadResourceAndSolve(false);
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
     * Once your Intcode computer is fully functional, the BOOST program
     * should report no malfunctioning opcodes when run in test mode;
     * it should only output a single value, the BOOST keycode.
     * What BOOST keycode does it produce?
     */
    @Override
    public Long solvePartOne() throws Exception {
        icp.reset();
        icp.run(1);
        long output = icp.readStdout().getLast();
        return output;
    }

    /**
     *
     */
    @Override
    public Long solvePartTwo() throws Exception {
        icp.reset();
        icp.run(2);
        long output = icp.readStdout().getLast();
        return output;
    }
}
