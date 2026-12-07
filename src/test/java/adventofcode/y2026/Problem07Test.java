package adventofcode.y2026;

import adventofcode.commons.AbstractProblemTest;
import org.junit.jupiter.api.Test;

public class Problem07Test extends AbstractProblemTest<String> {

    public Problem07Test() {
        super(Problem07.class);
    }

    @Test
    public void testProblem() throws Exception {
        _testProblem("15512,14274", "0L");
    }
}
