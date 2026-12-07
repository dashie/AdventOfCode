package adventofcode.y2021;

import adventofcode.commons.AoCProblem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MigratedSolutionsSampleTest {

    @Test
    void solvesHeightmapSample() throws Exception {
        Problem09 problem = AoCProblem.buildWithSampleResource(Problem09.class);
        assertEquals(15L, problem.solvePartOne());
        assertEquals(1134L, problem.solvePartTwo());
    }

    @Test
    void solvesSeaFloorSample() throws Exception {
        Problem25 problem = AoCProblem.buildWithSampleResource(Problem25.class);
        assertEquals(58L, problem.solvePartOne());
    }
}
