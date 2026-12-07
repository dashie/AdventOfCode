package adventofcode.y2019;

import adventofcode.commons.Board;
import adventofcode.commons.Point;
import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Vector;

import java.io.BufferedReader;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Day 17: Set and Forget
 * https://adventofcode.com/2019/day/17
 */
public class Problem17 extends AoCProblem<Long, Problem17> {

    public static void main(String[] args) throws Exception {
        new Problem17().loadResourceAndSolve(false);
    }

    IntCodeComputer icp;
    int N = 0; // map row length
    Board<Long> board;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        long[] data = Arrays.stream(reader.readLine().split(",")).mapToLong(str -> Long.parseLong(str)).toArray();

        icp = new IntCodeComputer(data);
    }

    /**
     * Run your ASCII program.
     * What is the sum of the alignment parameters for the scaffold intersections?
     */
    @Override
    public Long solvePartOne() throws Exception {
        icp.reset();
        icp.run();
        board = toBoard(icp.readStdout());
        long result = dumpOutput(icp.readStdout(), true);
        return result;
    }

    /**
     * After visiting every part of the scaffold at least once,
     * how much dust does the vacuum robot report it has collected?
     */
    @Override
    public Long solvePartTwo() throws Exception {
        ArrayList<String> pathList = evalPath();
        String path = pathList.stream().collect(Collectors.joining(","));
        String pathToInput = pathToInput(path) + "\ny\n";
        Pattern INPUT_PATTERN = Pattern.compile("A|B|C|R|L|y|n|\\d|,|\\n");
        long[] input = INPUT_PATTERN
            .matcher(pathToInput)
            .results()
            .mapToLong(s -> switch (s.group()) {
                case "\n" -> '\n';
                case "," -> ',';
                default -> s.group().charAt(0);
            }).toArray();

        icp.reset();
        icp.write(0, 2);
        icp.run(input);
        dumpOutput(icp.readStdout(), false);
        long result = icp.readStdout().getLast();
        return result;
    }

    Board<Long> toBoard(List<Long> stdout) {
        int cols, rows;
        for (cols = 0; stdout.get(cols) != '\n'; ++cols) ;
        rows = stdout.size() / (cols + 1); // +1 because of '\n'
        Long[][] data = new Long[rows][];
        for (int i = 0; i < rows; ++i) {
            int offset = i * (cols + 1);
            data[i] = stdout.subList(offset, offset + cols).toArray(Long[]::new);
        }
        return new Board<>(data);
    }

    int dumpOutput(List<Long> stdout, boolean checkIntersectionsEnable) {
        int result = 0;
        int n = 0;
        int m = 0;

        System.out.println("output:");
        for (long v : stdout) {
            char c = (char) v;
            if (checkIntersectionsEnable && checkIntersection(stdout, n, m, N)) {
                System.out.print('O');
                result += n * m;
            } else {
                System.out.print(c);
            }
            n++;
            if (c == 10) {
                if (N == 0) N = n; // assign row length
                n = 0;
                m++;
            }
        }
        System.out.println();
        return result;
    }

    boolean checkIntersection(List<Long> stdout, int n, int m, int N) {
        int i = m * N + n;
        if (stdout.get(i) == '#' && n > 0 && N > 0) {
            if (stdout.get(i - 1) == '#' && stdout.get(i + 1) == '#' && stdout.get(i - N) == '#' && stdout.get(i + N) == '#') {
                return true;
            }
        }
        return false;
    }

    ArrayList<String> evalPath() {

        // search for robot
        Point p0 = board.searchFor(Long.valueOf('^'));
        if (p0 == null) throw new IllegalStateException();

        // scan path
        ArrayList<String> path = new ArrayList<>();
        Vector direction = Vector.SOUTH; // the board has Y inverted
        Point p = p0;
        char turn;
        while ((turn = evalTurn(p, direction)) != 0) {
            path.add(Character.toString(turn));
            direction = rotate(direction, turn);
            Point p1 = evalSteps(p, direction);
            int steps = p1.distance(p).manhattam();
            path.add(Integer.toString(steps));
            p = p1;
        }
        return path;
    }

    char evalTurn(Point p, Vector direction) {
        if (Vector.SOUTH.equals(direction)) { // upside-down
            if ('#' == board.get(p, -1, 0, 0L)) {
                return 'L';
            } else if ('#' == board.get(p, 1, 0, 0L)) {
                return 'R';
            }
        } else if (Vector.EAST.equals(direction)) {
            if ('#' == board.get(p, 0, -1, 0L)) {
                return 'L';
            } else if ('#' == board.get(p, 0, 1, 0L)) {
                return 'R';
            }
        } else if (Vector.NORTH.equals(direction)) {
            if ('#' == board.get(p, -1, 0, 0L)) {
                return 'R';
            } else if ('#' == board.get(p, 1, 0, 0L)) {
                return 'L';
            }
        } else if (Vector.WEST.equals(direction)) {
            if ('#' == board.get(p, 0, -1, 0L)) {
                return 'R';
            } else if ('#' == board.get(p, 0, 1, 0L)) {
                return 'L';
            }
        } else throw new IllegalStateException();
        return 0;
    }

    Point evalSteps(Point p, Vector direction) {
        Point p1 = p.translate(direction);
        while (board.get(p1, 0L) == '#') {
            p = p1;
            p1 = p.translate(direction);
        }
        return p;
    }

    Vector rotate(Vector direction, char turn) {
        direction = turn == 'R' ? direction.rotate90L() : direction.rotate90R(); // upside-down
        return direction;
    }

    String pathToInput(String path) {
        // find the 3 functions
        String tmpPath = path + ",";
        Set<String> functions = new HashSet<>();
        tmpPath = findFunction(tmpPath, functions); // function A
        tmpPath = findFunction(tmpPath, functions); // function B
        tmpPath = findFunction(tmpPath, functions); // function C
        if (tmpPath.trim().length() > 0) throw new IllegalStateException();

        // compose the mainRoutine and functionList
        String mainRoutine = path;
        String functionList = "";
        char routineName = 'A';
        for (String f : functions) {
            f = f.substring(0, f.length() - 1); // remove last ','
            functionList = functionList + '\n' + f;
            mainRoutine = mainRoutine.replaceAll(f, Character.toString(routineName));
            routineName++;
        }

        return mainRoutine + functionList;
    }

    String findFunction(String str, Set<String> functions) {
        // try to greatest repeated pattern
        String function = null;
        int i0 = 0;
        while (str.charAt(i0) == ' ') i0++; // skip spaces
        int i = str.indexOf(',', i0 + 1);
        String substr = str.substring(i0, i + 1);
        while (str.indexOf(substr, i + 1) != -1) { // try to increase pattern
            function = substr;
            i = str.indexOf(',', i + 1);
            substr = str.substring(i0, i + 1);
        }
        // remove matches from str and insert a space to avoid to alter next patterns
        str = str.replaceAll(function, " ");
        // search for repetition inside previous matches
        for (String p : functions.toArray(String[]::new)) {
            if (p.contains(function)) {
                functions.remove(p);
                p = p.replaceAll(function, "");
                functions.add(p);
                str = str.replaceAll(p, " ");
            }
        }
        functions.add(function);
        return str;
    }
}
