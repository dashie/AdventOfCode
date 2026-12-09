package adventofcode.y2026;

import adventofcode.commons.AbstractProblemTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Problem08Test extends AbstractProblemTest<String> {

    public Problem08Test() {
        super(Problem08.class);
    }

    @Test
    public void testProblem() throws Exception {
        _testProblem("gvdnvpjdntspjdgd", "pjndgvtsppvntspj");
    }

    @Test
    public void testStepEvaluation() throws Exception {
        Problem08 problem = this._newProblemInstance();
        assertEquals(1, problem.evalStepFromIndex(3, 4));
        assertEquals(2, problem.evalStepFromIndex(3, 5));
        assertEquals(2, problem.evalStepFromIndex(3, 6));
        assertEquals(3, problem.evalStepFromIndex(3, 7));
        assertEquals(3, problem.evalStepFromIndex(3, 8));
        assertEquals(3, problem.evalStepFromIndex(3, 9));
    }

    @Test
    public void testStepBaseEvaluation() throws Exception {
        Problem08 problem = this._newProblemInstance();
        assertEquals(4, problem.evalStepBaseIndex(3, 1));
        assertEquals(5, problem.evalStepBaseIndex(3, 2));
        assertEquals(7, problem.evalStepBaseIndex(3, 3));
    }

    @Test
    public void testPrevIndexEvaluation() throws Exception {
        Problem08 problem = this._newProblemInstance();
        assertEquals(1, problem.evalPrevIndex(3, 4));
        assertEquals(3, problem.evalPrevIndex(3, 5));
        assertEquals(2, problem.evalPrevIndex(3, 6));
        assertEquals(5, problem.evalPrevIndex(3, 7));
        assertEquals(4, problem.evalPrevIndex(3, 8));
        assertEquals(3, problem.evalPrevIndex(3, 9));
    }

    @Test
    public void testSeedIndexEvaluation() throws Exception {
        Problem08 problem = this._newProblemInstance();
        assertEquals(1, problem.evalSeedIndex(3, 1));
        assertEquals(3, problem.evalSeedIndex(3, 3));
        assertEquals(1, problem.evalSeedIndex(3, 4));
        assertEquals(3, problem.evalSeedIndex(3, 7));
        assertEquals(3, problem.evalSeedIndex(3, 9));
    }

}
