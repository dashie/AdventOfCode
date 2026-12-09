package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

/**
 * Day 8:
 * https://adventofcode.com/2026/day/8
 */
public class Problem08 extends AoCProblem<String, Problem08> {

    public static void main(String[] args) throws Exception {
        new Problem08().loadResourceAndSolve(false);
    }

    private String seed;
    private long passwordStart;
    private int passwordLength;

    @Override
    public void processInput(AoCInput input) throws Exception {
        var lines = input.splitToLineExs("\n");
        seed = lines.get(0).match("Seed: (.*)").get(1);
        passwordStart = lines.get(1).match("Password start: (.*)").getLong(1);
        passwordLength = lines.get(2).match("Password length: (.*)").getInt(1);
    }

    public long evalStepFromIndex(long seedLength, long index) {
        long k = index - seedLength;
        long step = (long) Math.ceil((Math.sqrt(1 + 8 * k) - 1) / 2);
        return step;
    }

    public long evalStepBaseIndex(long seedLength, long step) {
        return step * (step - 1) / 2L + 1 + seedLength;
    }

    public long evalPrevIndex(long seedLength, long index) {
        long step = evalStepFromIndex(seedLength, index);
        long baseIndex = evalStepBaseIndex(seedLength, step);
        long i = index - baseIndex + 1;
        long prevIndex = step + (step - i);
        return prevIndex;
    }

    public int evalSeedIndex(long seedLength, long index) {
        while (index > seedLength) {
            index = evalPrevIndex(seedLength, index);
        }
        return (int) index;
    }

    public String evalPassword(long passwordStart, int passwordLength) {
        StringBuilder password = new StringBuilder(passwordLength);
        for (long i = 0; i < passwordLength; ++i) {
            long pi = passwordStart + i;
            int si = evalSeedIndex(seed.length(), pi);
            char ci = seed.charAt(si - 1);
            password.append(ci);
        }
        return password.toString();
    }

    /**
     */
    @Override
    public String solvePartOne() throws Exception {
        return evalPassword(passwordStart, passwordLength);
    }

    /**
     */
    @Override
    public String solvePartTwo() throws Exception {
        long PART2_OFFSET = 100000000000000L;
        return evalPassword(PART2_OFFSET + passwordStart, passwordLength);
    }
}
