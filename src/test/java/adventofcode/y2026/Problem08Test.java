package adventofcode.y2026;

import adventofcode.commons.AbstractProblemTest;
import org.junit.jupiter.api.Test;

public class Problem08Test extends AbstractProblemTest<String> {

    public Problem08Test() {
        super(Problem08.class);
    }

    @Test
    public void testProblem() throws Exception {
        _testProblem("gvdnvpjdntspjdgd", "pjndgvtsppvntspj");
    }
}
