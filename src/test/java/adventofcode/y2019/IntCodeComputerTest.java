package adventofcode.y2019;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IntCodeComputerTest {

    @Test
    void executesAdditionProgram() {
        IntCodeComputer computer = new IntCodeComputer(new long[]{1, 0, 0, 0, 99});
        computer.reset();
        computer.run();
        assertEquals(2L, computer.read(0));
    }
}
