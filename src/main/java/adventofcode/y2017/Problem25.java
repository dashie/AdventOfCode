package adventofcode.y2017;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.PatternEx;

import java.io.BufferedReader;
import java.util.ArrayList;

/**
 * Day 25: The Halting Problem
 * https://adventofcode.com/2017/day/25
 */
public class Problem25 extends AoCProblem<Integer, Problem25> {

    public static void main(String[] args) throws Exception {
        new Problem25().loadResourceAndSolve(false);
    }

    ArrayList<State[]> states = new ArrayList<>();
    char state0;
    int diagnosticStep = -1;
    int currentState = 0;
    int tapeIndex = 0;
    ArrayList<Integer> tape = new ArrayList<>();

    //    Begin in state A.
    //    Perform a diagnostic checksum after 6 steps.
    //
    //    In state A:
    //      If the current value is 0:
    //        - Write the value 1.
    //        - Move one slot to the right.
    //        - Continue with state B.
    //      If the current value is 1:
    //        - Write the value 0.
    //        - Move one slot to the left.
    //        - Continue with state B.
    //
    //    In state B:
    //        - ...
    //
    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        state0 = reader.readLine().charAt(15);
        diagnosticStep = PatternEx.extractInt(reader.readLine());

        reader.readLine(); // skip blank line

        String line;
        while ((line = reader.readLine()) != null) {
            char stateId = line.charAt(9);

            reader.readLine(); // if 0
            int output0 = PatternEx.extractInt(reader.readLine());
            int offset0 = reader.readLine().charAt(27) == 'l' ? -1 : 1;
            char nextState0 = reader.readLine().charAt(26);

            reader.readLine(); // if 1
            int output1 = PatternEx.extractInt(reader.readLine());
            int offset1 = reader.readLine().charAt(27) == 'l' ? -1 : 1;
            char nextState1 = reader.readLine().charAt(26);

            states.add(new State[]{new State(stateId, output0, offset0, nextState0), new State(stateId, output1, offset1, nextState1)});
            reader.readLine(); // skip blank line
        }
    }

    @Override
    public Integer solvePartOne() throws Exception {
        // setup
        currentState = state0;
        tapeIndex = 0;
        tape.addFirst(0);

        //
        int step = 0;
        while (step < diagnosticStep) {
            int statePointer = currentState - 'A';
            int input = tape.get(tapeIndex);
            State[] stateOptions = states.get(statePointer);
            State state = stateOptions[input];
            writeTape(state.offset, state.output);
            currentState = state.nextState;
            step++;
        }

        int checksum = tape
            .stream()
            .reduce(0, (a, b) -> a + b);

        return checksum;
    }

    void writeTape(int offset, int v) {
        tape.set(tapeIndex, v);
        int pos = tapeIndex + offset;
        if (pos >= tape.size()) {
            tape.add(0);
            tapeIndex++;
        } else if (pos < 0) {
            tape.addFirst(0);
            tapeIndex = 0;
        } else {
            tapeIndex = pos;
        }
    }

    class State {

        char id;
        int output;
        int offset;
        char nextState;

        public State(char id, int output, int offset, char nextState) {
            this.id = id;
            this.output = output;
            this.offset = offset;
            this.nextState = nextState;
        }
    }
}
