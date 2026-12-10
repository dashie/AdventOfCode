package adventofcode.y2026;

import adventofcode.commons.AbstractProblemTest;
import org.junit.jupiter.api.Test;

public class Problem10Test extends AbstractProblemTest<Long> {

    public Problem10Test() {
        super(Problem10.class);
    }

    @Test
    public void testProblem() throws Exception {
        _testProblem(32170844160L, 730422000L);
    }
}
