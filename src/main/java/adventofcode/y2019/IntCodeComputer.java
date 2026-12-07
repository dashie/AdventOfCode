package adventofcode.y2019;

import java.util.*;

/**
 * Intcode computer shared by the 2019 puzzle solutions.
 * https://adventofcode.com/2019/day/2
 */
public class IntCodeComputer {

    private Queue<Long> stdin = null;
    private List<Long> stdout = null;
    private long[] data0;
    private long[] data;
    private int pc;
    private int relativeBase;
    private Map<Integer, Long> memory;

    public IntCodeComputer(long[] data) {
        this.data0 = data;
    }

    public void run(long... inputs) {
        if (inputs.length > 0) {
            stdin = new LinkedList<>();
            Arrays.stream(inputs).forEach(n -> stdin.add(n));
        }
        stdout = new ArrayList<>();
        pc = 0;
        relativeBase = 0;
        while (processOpcode((int) data[pc])) {
            //
        }
    }

    public void reset() {
        data = Arrays.copyOf(data0, data0.length);
        memory = new HashMap<>();
    }

    public void write(int index, long value) {
        if (index < data.length) {
            data[index] = value;
        } else {
            memory.put(index, value);
        }
    }

    public long read(int index) {
        if (index < data.length) {
            return data[index];
        } else {
            return memory.getOrDefault(index, 0L);
        }
    }

    public List<Long> readStdout() {
        return stdout;
    }

    private boolean processOpcode(int opcode) {
        int twoDigitOpcode = opcode % 100;
        switch (twoDigitOpcode) {
            case 1 -> { // add
                writeOpResult(3, readParam(1) + readParam(2));
                pc += 4;
            }
            case 2 -> { // multiply
                writeOpResult(3, readParam(1) * readParam(2));
                pc += 4;
            }
            case 3 -> { // read input
                writeOpResult(1, readInput());
                pc += 2;
            }
            case 4 -> { // write output
                writeOutput(readParam(1));
                pc += 2;
            }
            case 5 -> { // jump-if-true
                if (readParam(1) != 0) {
                    pc = (int) readParam(2);
                } else {
                    pc += 3;
                }
            }
            case 6 -> { // jump-if-false
                if (readParam(1) == 0) {
                    pc = (int) readParam(2);
                } else {
                    pc += 3;
                }
            }
            case 7 -> { // less than
                if (readParam(1) < readParam(2)) {
                    writeOpResult(3, 1);
                } else {
                    writeOpResult(3, 0);
                }
                pc += 4;
            }
            case 8 -> { // equals
                if (readParam(1) == readParam(2)) {
                    writeOpResult(3, 1);
                } else {
                    writeOpResult(3, 0);
                }
                pc += 4;
            }
            case 9 -> { // relative base
                relativeBase += readParam(1);
                pc += 2;
            }
            case 99 -> {
                return false;
            }
            default -> throw new IllegalStateException("pc=%d opcode=%d".formatted(pc, opcode));
        }
        return true;
    }

    private long readParam(int n) {
        int opcode = (int) data[pc];
        int mode = (opcode % (100 * (int) Math.pow(10, n))) / (int) Math.pow(10, n + 1);
        return switch (mode) {
            case 0 -> read((int) read(pc + n));
            case 1 -> read(pc + n);
            case 2 -> read(relativeBase + (int) read(pc + n));
            default -> throw new IllegalStateException("pc=%d opcode=%d".formatted(pc, opcode));
        };
    }

    private void writeOpResult(int n, long v) {
        int opcode = (int) data[pc];
        int mode = (opcode % (100 * (int) Math.pow(10, n))) / (int) Math.pow(10, n + 1);
        switch (mode) {
            case 0 -> write((int) read(pc + n), v);
            case 1 -> throw new IllegalStateException("pc=%d opcode=%d".formatted(pc, opcode));
            case 2 -> write(relativeBase + (int) read(pc + n), v);
            default -> throw new IllegalStateException("pc=%d opcode=%d".formatted(pc, opcode));
        }
    }

    private long readInput() {
        try {
            System.out.printf("input: ");
            long n = stdin.poll();
            if (n < 256) {
                String c = Character.isWhitespace((char) n) ? "?" : Character.toString((char) n);
                System.out.printf("%3d (%s)%n", n, c);
            } else {
                System.out.println(n);
            }
            return n;
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void writeOutput(long v) {
        stdout.add(v);
        // System.out.println(v);
    }
}