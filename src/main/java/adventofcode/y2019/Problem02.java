package adventofcode.y2019;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.Arrays;

/**
 * Day 2: 1202 Program Alarm
 * https://adventofcode.com/2019/day/2
 */
public class Problem02 extends AoCProblem<Integer, Problem02> {

    public static void main(String[] args) throws Exception {
        new Problem02().loadResourceAndSolve(false);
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
     * Once you have a working computer, the first step is to restore the
     * gravity assist program (your puzzle input) to the "1202 program alarm"
     * state it had just before the last computer caught fire. To do this,
     * before running the program, replace position 1 with the value 12 and
     * replace position 2 with the value 2.
     * What value is left at position 0 after the program halts?
     */
    @Override
    public Integer solvePartOne() throws Exception {
        icp.reset();
        icp.write(1, 12);
        icp.write(2, 2);
        icp.run();
        int output = (int) icp.read(0);
        return output;
    }

    /**
     * Find the input noun and verb that cause the program
     * to produce the output 19690720. What is 100 * noun + verb?
     * (For example, if noun=12 and verb=2, the answer would be 1202.)
     */
    @Override
    public Integer solvePartTwo() throws Exception {
        int noun = -1;
        int verb = -1;
        int output = -1;
        search:
        for (noun = 0; noun < 100; noun++) {
            for (verb = 0; verb < 100; verb++) {
                icp.reset();
                icp.write(1, noun);
                icp.write(2, verb);
                icp.run();
                output = (int) icp.read(0);
                if (output == 19690720) break search;
            }
        }
        if (output != 19690720) throw new IllegalStateException();
        return 100 * noun + verb;
    }
}
