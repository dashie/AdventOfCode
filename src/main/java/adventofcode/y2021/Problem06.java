package adventofcode.y2021;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Day 6: Lanternfish
 * https://adventofcode.com/2021/day/6
 */
public class Problem06 extends AoCProblem<Long, Problem06> {

    public static void main(String[] args) throws Exception {
        new Problem06().loadResourceAndSolve(false);
    }

    private List<Long> fishes = new ArrayList<>();

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();
        fishes = Arrays.stream(reader.readLine().split(","))
                       .map(Long::parseLong)
                       .collect(Collectors.toList());
    }

    @Override
    public Long solvePartOne() throws Exception {
        int days = 80;
        return simulate2(days);
    }

    private long simulate(int days0) {
        List<Long> simulatedFishes = new ArrayList<>(fishes);
        int days = days0;
        while (days-- > 0) {
            for (int i = simulatedFishes.size() - 1; i >= 0; i--) {
                long n = simulatedFishes.get(i);
                if (n == 0) {
                    simulatedFishes.set(i, 6L);
                    simulatedFishes.add(8L);
                } else {
                    simulatedFishes.set(i, n - 1);
                }
            }
        }
        return (long) simulatedFishes.size();
    }

    @Override
    public Long solvePartTwo() throws Exception {
        int days = 256;
        return simulate2(days);
    }

    private long simulate2(int days0) {
        long[] slots = new long[9];
        fishes.forEach(n -> slots[n.intValue()]++);

        int days = days0;
        while (days-- > 0) {
            long newFishes = slots[0];
            for (int i = 0; i < 6; ++i) {
                slots[i] = slots[i + 1];
            }
            slots[6] = newFishes + slots[7];
            slots[7] = slots[8];
            slots[8] = newFishes;
        }

        return Arrays
            .stream(slots)
            .sum();
    }

}
