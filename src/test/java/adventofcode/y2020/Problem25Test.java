package adventofcode.y2020;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Problem25Test {

    @Test
    void solvesExample() throws Exception {
        Problem25 problem = new Problem25().loadInputData("5764801\n17807724");
        assertEquals(14897079L, problem.solvePartOne());
    }
}
