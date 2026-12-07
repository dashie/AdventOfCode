package adventofcode.y2015;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.util.Comparator;
import java.util.List;

/**
 * Day 24: It Hangs in the Balance
 * https://adventofcode.com/2015/day/24
 */
public class Problem24 extends AoCProblem<Long, Problem24> {

    public static void main(String[] args) throws Exception {
        new Problem24().loadResourceAndSolve(false);
    }

    private List<Long> weights;

    @Override
    public void processInput(AoCInput input) throws Exception {
        weights = input.lines()
            .map(Long::parseLong)
            .sorted(Comparator.reverseOrder())
            .toList();
    }

    @Override
    public Long solvePartOne() throws Exception {
        return findLowestQuantumEntanglement(3);
    }

    @Override
    public Long solvePartTwo() throws Exception {
        return findLowestQuantumEntanglement(4);
    }

    private long findLowestQuantumEntanglement(int groupCount) {
        long totalWeight = weights.stream().mapToLong(Long::longValue).sum();
        if (totalWeight % groupCount != 0) {
            throw new IllegalStateException("Package weights cannot be divided evenly into " + groupCount + " groups");
        }

        long targetWeight = totalWeight / groupCount;
        boolean[] selected = new boolean[weights.size()];
        for (int groupSize = 1; groupSize <= weights.size(); groupSize++) {
            long quantumEntanglement = findFirstGroup(
                0, groupSize, targetWeight, 1, selected, groupCount, targetWeight
            );
            if (quantumEntanglement != Long.MAX_VALUE) {
                return quantumEntanglement;
            }
        }

        throw new IllegalStateException("No valid package grouping found for " + groupCount + " groups");
    }

    private long findFirstGroup(
        int index,
        int itemsRemaining,
        long weightRemaining,
        long quantumEntanglement,
        boolean[] selected,
        int groupCount,
        long targetWeight
    ) {
        if (itemsRemaining == 0) {
            return weightRemaining == 0
                && canPartitionRemaining(selected, groupCount - 1, targetWeight)
                ? quantumEntanglement
                : Long.MAX_VALUE;
        }
        if (index >= weights.size() || weights.size() - index < itemsRemaining || weightRemaining <= 0) {
            return Long.MAX_VALUE;
        }

        long best = Long.MAX_VALUE;
        long weight = weights.get(index);
        if (weight <= weightRemaining) {
            selected[index] = true;
            best = findFirstGroup(
                index + 1,
                itemsRemaining - 1,
                weightRemaining - weight,
                quantumEntanglement * weight,
                selected,
                groupCount,
                targetWeight
            );
            selected[index] = false;
        }

        return Math.min(best, findFirstGroup(
            index + 1,
            itemsRemaining,
            weightRemaining,
            quantumEntanglement,
            selected,
            groupCount,
            targetWeight
        ));
    }

    private boolean canPartitionRemaining(boolean[] selected, int groupsRemaining, long targetWeight) {
        if (groupsRemaining == 1) {
            return true;
        }

        int first = 0;
        while (first < selected.length && selected[first]) {
            first++;
        }
        if (first == selected.length || weights.get(first) > targetWeight) {
            return false;
        }

        selected[first] = true;
        boolean canPartition = fillPartitionGroup(
            first + 1,
            targetWeight - weights.get(first),
            selected,
            groupsRemaining,
            targetWeight
        );
        selected[first] = false;
        return canPartition;
    }

    private boolean fillPartitionGroup(
        int index,
        long weightRemaining,
        boolean[] selected,
        int groupsRemaining,
        long targetWeight
    ) {
        if (weightRemaining == 0) {
            return canPartitionRemaining(selected, groupsRemaining - 1, targetWeight);
        }

        for (int i = index; i < weights.size(); i++) {
            long weight = weights.get(i);
            if (!selected[i] && weight <= weightRemaining) {
                selected[i] = true;
                boolean canPartition = fillPartitionGroup(
                    i + 1,
                    weightRemaining - weight,
                    selected,
                    groupsRemaining,
                    targetWeight
                );
                selected[i] = false;
                if (canPartition) {
                    return true;
                }
            }
        }

        return false;
    }
}
