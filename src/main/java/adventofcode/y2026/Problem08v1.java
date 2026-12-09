package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

/**
 * Day 8:
 * https://adventofcode.com/2026/day/8
 */
public class Problem08v1 extends AoCProblem<String, Problem08v1> {

    public static void main(String[] args) throws Exception {
        new Problem08v1().loadResourceAndSolve(false);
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

    private long maxIndexFromBufferLength(int len) {
        long maxStep = (long) Math.ceil(len / 2);
        return (maxStep * (maxStep + 1)) / 2 + seed.length() - 1;
    }

    private String evalPassword(long passwordStart, int passwordLength) {

        // -1 adjusted to 0 based
        long passwordStart0 = passwordStart - 1;

        // build seed buffer
        StringBuilder buffer = new StringBuilder(seed);
        long passwordEndIndex = passwordStart0 + passwordLength;
        long maxIndex = maxIndexFromBufferLength(seed.length());
        int step = 1;
        while (maxIndex < passwordEndIndex) {
            int offset = step - 1;
            String part = buffer.substring(offset, offset + step);
            String reverse = new StringBuffer(part).reverse().toString();
            buffer.append(reverse);
            maxIndex = maxIndexFromBufferLength(buffer.length());
            step++;
        }

        //
        long nextIndex = (step + 1L) * (step + 2L) / 2L + seed.length() - 1L;
        while (nextIndex <= passwordStart0) {
            step++;
            nextIndex = (step + 1L) * (step + 2L) / 2L + seed.length() - 1L;
        }

        // build password buffer
        StringBuilder passwordBuffer = new StringBuilder();
        long passwordBaseIndex = step * (step - 1L) / 2L + seed.length(); // first char of the next step, no -1
        long lastIndex = passwordBaseIndex;
        while (lastIndex < passwordEndIndex) {
            int start = step - 1;
            int end = start + step;
            String part = buffer.substring(start, end);
            String reverse = new StringBuffer(part).reverse().toString();
            passwordBuffer.append(reverse);
            lastIndex += step;
            step++;
        }

        int passwordOffset = (int) (passwordStart0 - passwordBaseIndex);
        String password = passwordBuffer.substring(passwordOffset, passwordOffset + passwordLength);
        return password;
    }

    /**
     */
    @Override
    public String solvePartTwo() throws Exception {
        long PART2_OFFSET = 100000000000000L;
        return evalPassword(PART2_OFFSET + passwordStart, passwordLength);
    }
}
