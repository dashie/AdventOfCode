package adventofcode.y2017;

import adventofcode.commons.AoCProblem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Problem25Test {

    @Test
    void solvesSample() throws Exception {
        Problem25 problem = AoCProblem.buildWithSampleResource(Problem25.class);
        assertEquals(3, problem.solvePartOne());
    }
}
