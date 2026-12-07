package adventofcode.y2015;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Problem03Test {

    @Test
    void solvesPartOneExamples() throws Exception {
        assertEquals(2L, new Problem03().loadInputData(">").solvePartOne());
        assertEquals(4L, new Problem03().loadInputData("^>v<").solvePartOne());
        assertEquals(2L, new Problem03().loadInputData("^v^v^v^v^v").solvePartOne());
    }

    @Test
    void solvesPartTwoExamples() throws Exception {
        assertEquals(3L, new Problem03().loadInputData("^v").solvePartTwo());
        assertEquals(3L, new Problem03().loadInputData("^>v<").solvePartTwo());
        assertEquals(11L, new Problem03().loadInputData("^v^v^v^v^v").solvePartTwo());
    }
}
