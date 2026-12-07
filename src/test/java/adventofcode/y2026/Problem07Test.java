package adventofcode.y2026;

import adventofcode.commons.AbstractProblemTest;
import adventofcode.commons.AoCInput;
import org.junit.jupiter.api.Test;

import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Problem07Test extends AbstractProblemTest<String> {

    public Problem07Test() {
        super(Problem07.class);
    }

    @Test
    public void testProblem() throws Exception {
        _testProblem("15512,14274", "12187,14041");
    }

    @Test
    public void testEliminationIntroducesMissingVariables() throws Exception {
        var problem = new Problem07();
        problem.processInput(AoCInput.fromReader(new StringReader("""
            X is +1,+1 from Y
            X is +2,+2 from Z
            P is between Y and Z
            P is at 5,5
            """)));

        assertEquals("6.5,6.5", problem.solvePartTwo());
    }

    @Test
    public void testEliminationSolvesXWithFreeVariables() throws Exception {
        var problem = new Problem07();
        problem.processInput(AoCInput.fromReader(new StringReader("""
            X is between A and B
            P is between A and B
            P is at 4,6
            """)));

        assertEquals("4,6", problem.solvePartTwo());
    }
}
