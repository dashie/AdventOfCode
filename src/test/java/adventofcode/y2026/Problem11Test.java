package adventofcode.y2026;

import adventofcode.commons.AbstractProblemTest;
import org.junit.jupiter.api.Test;

public class Problem11Test extends AbstractProblemTest<Long> {

    public Problem11Test() {
        super(Problem11.class);
    }

    @Test
    public void testProblem() throws Exception {
        _testProblem(223195049L, 193748001368218L);
    }

    @Test
    public void testPartTwoOnSample() throws Exception {
        _testPart2OnSample(40L);
    }
}
