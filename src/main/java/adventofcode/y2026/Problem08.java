package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

/**
 * Day 8:
 * https://adventofcode.com/2026/day/8
 */
public class Problem08 extends AoCProblem<String, Problem08> {

    public static void main(String[] args) throws Exception {
        new Problem08().loadResourceAndSolve(true);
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

    /**
     */
    @Override
    public String solvePartOne() throws Exception {
        return evalPassword(passwordStart, passwordLength);
    }

    private String evalPassword(long passwordStart, int passwordLength) {
        StringBuilder buffer = new StringBuilder(seed);
        long i0 = 0;
        long iEnd = passwordStart + passwordLength - 1;

        int step = 1;
        while (i0 + buffer.length() < iEnd) {
            int offset = (int) (step - 1 - i0);
            String part = buffer.substring(offset, offset + step);
            String reverse = new StringBuffer(part).reverse().toString();
            buffer.append(reverse);
            step++;
        }

        int passwordOffset = (int) (passwordStart - 1 - i0);
        log("%s\n", step);
        log("%s\n", buffer);
        String password = buffer.substring(passwordOffset, passwordOffset + passwordLength);
        return password;
    }

    /**
     */
    @Override
    public String solvePartTwo() throws Exception {
        // long PART2_OFFSET = 100000000000000L;
        return evalPassword(PART2_OFFSET + passwordStart, passwordLength);
    }
}
