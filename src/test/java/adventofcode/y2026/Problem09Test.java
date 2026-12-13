package adventofcode.y2026;

import adventofcode.commons.AbstractProblemTest;
import org.junit.jupiter.api.Test;

public class Problem09Test extends AbstractProblemTest<Long> {

    public Problem09Test() {
        super(Problem09.class);
    }

    @Test
    public void testProblem() throws Exception {
        _testProblem(7906715229L, 8701865606L);
    }
}
