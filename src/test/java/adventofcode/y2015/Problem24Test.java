package adventofcode.y2015;

import adventofcode.commons.AbstractProblemTest;
import org.junit.jupiter.api.Test;

class Problem24Test extends AbstractProblemTest<Long> {

    public Problem24Test() {
        super(Problem24.class);
    }

    @Test
    void solvesSample() throws Exception {
        _testSample(99L, 44L);
    }
}
