package adventofcode.y2022;

import adventofcode.commons.AoCProblem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MigratedSolutionsSampleTest {

    @Test
    void solvesRopeBridgeSample() throws Exception {
        Problem09 shortSample = new Problem09().loadInputData("""
            R 4
            U 4
            L 3
            D 1
            R 4
            D 1
            L 5
            R 2
            """);
        assertEquals(13, shortSample.solvePartOne());

        Problem09 longSample = AoCProblem.buildWithSampleResource(Problem09.class);
        assertEquals(36, longSample.solvePartTwo());
    }

    @Test
    void solvesRegolithReservoirSample() throws Exception {
        Problem14 problem = AoCProblem.buildWithSampleResource(Problem14.class);
        assertEquals(24L, problem.solvePartOne());
        assertEquals(93L, problem.solvePartTwo());
    }

    @Test
    void solvesPyroclasticFlowSample() throws Exception {
        Problem17 problem = AoCProblem.buildWithSampleResource(Problem17.class);
        assertEquals(3068L, problem.solvePartOne());
        assertEquals(1514285714288L, problem.solvePartTwo());
    }

    @Test
    void solvesBlizzardBasinSample() throws Exception {
        Problem24 problem = AoCProblem.buildWithSampleResource(Problem24.class);
        assertEquals(18, problem.solvePartOne());
        assertEquals(54, problem.solvePartTwo());
    }

    @Test
    void solvesMonkeyMapSample() throws Exception {
        boolean previousSample = Problem22.USE_SAMPLE;
        int previousFaceSize = Problem22.FACE_SIZE;
        Problem22.USE_SAMPLE = true;
        Problem22.FACE_SIZE = 4;
        try {
            Problem22 partOne = AoCProblem.buildWithSampleResource(Problem22.class);
            assertEquals(6032, partOne.solvePartOne());

            Problem22 partTwo = AoCProblem.buildWithSampleResource(Problem22.class);
            assertEquals(5031, partTwo.solvePartTwo());
        } finally {
            Problem22.USE_SAMPLE = previousSample;
            Problem22.FACE_SIZE = previousFaceSize;
        }
    }
}
