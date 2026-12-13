package adventofcode.y2026;

import adventofcode.commons.*;
import adventofcode.commons.Vector;

import java.util.*;

/**
 * Day 9: Dusty Shed
 * https://adventofcode.com/2026/day/9
 */
public class Problem09 extends AoCProblem<Long, Problem09> {

    public static void main(String[] args) throws Exception {
        new Problem09().loadResourceAndSolve(false);
    }

    private Board<Character> board;
    private long maxLoopLength;

    @Override
    public void processInput(AoCInput input) throws Exception {
        board = input.toCharBoard();
        maxLoopLength = board.forEach((p, c) -> c == '#' ? 0L : 1L);
    }

    /**
     * Deduce the shapes of as many damaged traces as you can on the
     * soft serve machine's mainboard. How many microseconds would
     * it take to print a partially-repaired mainboard with as many
     * traces as you can deduce?
     */
    @Override
    public Long solvePartOne() throws Exception {
        var fixedBoard = fixBoardStatically();
        fixedBoard.dumpBoard("%c");
        long result = evalPrintingTime(fixedBoard);
        return result;
    }

    private Board<Character> fixBoardStatically() {
        var fixedBoard = board.clone();
        long fixedCells = 0;
        do {
            fixedCells = fixedBoard.forEach((p, c) -> {
                Set<Character> candidates = evalCandidates(p, fixedBoard);
                if (candidates.size() == 1) {
                    fixedBoard.set(p, candidates.stream().findFirst().get());
                    return 1L;
                }
                return 0L;
            });
            // fixedBoard.dumpBoard("%c");
        } while (fixedCells > 0);
        return fixedBoard;
    }

    private static long evalPrintingTime(Board<Character> fixedBoard) {
        long result = fixedBoard.forEach((p, c) -> {
            long factor = 1L + p.y + p.x * 1000L;
            return switch (c) {
                case '|' -> 2 * factor;
                case '-' -> 3 * factor;
                case 'F' -> 5 * factor;
                case '7' -> 7 * factor;
                case 'L' -> 11 * factor;
                case 'J' -> 13 * factor;
                default -> 0L;
            };
        });
        return result;
    }

    private static Set<Character> evalCandidates(Point p, Board<Character> board) {
        char c = board.get(p, '#');
        if (c != '.')
            return Collections.EMPTY_SET;
        char cs = board.get(p.south(), '#');
        char cn = board.get(p.north(), '#');
        char cw = board.get(p.west(), '#');
        char ce = board.get(p.east(), '#');
        Set<Character> candidates = new HashSet<>(List.of('-', '|', 'F', '7', 'L', 'J'));
        if ("#-LJ".indexOf(cs) >= 0) // U
            candidates.removeAll(List.of('|', 'L', 'J'));
        if ("|F7".indexOf(cs) >= 0) // U
            candidates.removeAll(List.of('-', 'F', '7'));
        if ("#-F7".indexOf(cn) >= 0) // D
            candidates.removeAll(List.of('|', 'F', '7'));
        if ("|LJ".indexOf(cn) >= 0) // D
            candidates.removeAll(List.of('-', 'L', 'J'));
        if ("#|J7".indexOf(cw) >= 0) // L
            candidates.removeAll(List.of('-', '7', 'J'));
        if ("-LF".indexOf(cw) >= 0) // L
            candidates.removeAll(List.of('|', 'L', 'F'));
        if ("#|FL".indexOf(ce) >= 0) // R
            candidates.removeAll(List.of('-', 'F', 'L'));
        if ("-7J".indexOf(ce) >= 0) // L
            candidates.removeAll(List.of('|', '7', 'J'));
        return candidates;
    }

    /**
     * Figure out how to fully repair every damaged trace in the soft
     * serve machine's mainboard. How many microseconds would it take
     * to print?
     */
    @Override
    public Long solvePartTwo() throws Exception {
        var fixedBoard = fixBoardStatically();
        fixBoardDynamically(fixedBoard);
        fixedBoard.dumpBoard("%c");
        return evalPrintingTime(fixedBoard);
    }

    private boolean fixBoardDynamically(Board<Character> fixedBoard) {
        // eval next best cell
        Point bestPoint = null;
        Set<Character> bestCandidates = null;
        for (var cell : fixedBoard.cells()) {
            if (cell.v != '.')
                continue;
            var candidates = evalCandidates(cell.p, fixedBoard);
            if (candidates.isEmpty())
                return false;
            if (bestPoint == null || candidates.size() < bestCandidates.size()) {
                bestPoint = cell.p;
                bestCandidates = candidates;
                if (candidates.size() == 2) // 1 is impossible after the static fix
                    break;
            }
        }

        // no '.' left: valid only if there is a single loop through every cell
        if (bestPoint == null)
            return loopLength(Point.of(0, 0), fixedBoard) == maxLoopLength;

        //
        for (char c : bestCandidates) {
            List<Point> fixedPoints = new ArrayList<>();
            if (fixBoardStaticallyAround(bestPoint, c, fixedBoard, fixedPoints)
                && !hasPrematureLoop(fixedPoints, fixedBoard)
                && fixBoardDynamically(fixedBoard))
                return true;
            undo(fixedPoints, fixedBoard);
        }
        return false;
    }

    private static boolean fixBoardStaticallyAround(Point p, char c, Board<Character> fixedBoard, List<Point> fixedPoints) {
        fixedBoard.set(p, c);
        fixedPoints.add(p);
        Deque<Point> queue = new ArrayDeque<>();
        queue.add(p);
        while (!queue.isEmpty()) {
            for (var n : queue.poll().neighbors()) {
                if (fixedBoard.get(n, '#') != '.')
                    continue;
                var candidates = evalCandidates(n, fixedBoard);
                if (candidates.isEmpty())
                    return false;
                if (candidates.size() == 1) {
                    fixedBoard.set(n, candidates.iterator().next());
                    fixedPoints.add(n);
                    queue.add(n);
                }
            }
        }
        return true;
    }

    private static void undo(List<Point> fixedPoints, Board<Character> fixedBoard) {
        for (var p : fixedPoints)
            fixedBoard.set(p, '.');
    }

    private boolean hasPrematureLoop(List<Point> fixedPoints, Board<Character> fixedBoard) {
        for (var p : fixedPoints) {
            long len = loopLength(p, fixedBoard);
            if (len > 0 && len < maxLoopLength)
                return true;
        }
        return false;
    }

    private static long loopLength(Point p0, Board<Character> fixedBoard) {
        for (var dir : Vector.DIRECTIONS) {
            if (nextDirection(fixedBoard.get(p0, '#'), dir) == null)
                continue;
            long len = 0;
            var cur = p0;
            do {
                dir = nextDirection(fixedBoard.get(cur, '#'), dir);
                if (dir == null)
                    return -1;
                cur = cur.translate(dir);
                len++;
            } while (!cur.equals(p0));
            return len;
        }
        return -1;
    }

    private static Vector nextDirection(char piece, Vector d) {
        return switch (piece) {
            case '|' -> d.equals(Vector.NORTH) || d.equals(Vector.SOUTH) ? d : null;
            case '-' -> d.equals(Vector.EAST) || d.equals(Vector.WEST) ? d : null;
            case 'F' -> d.equals(Vector.SOUTH) ? Vector.EAST : d.equals(Vector.WEST) ? Vector.NORTH : null;
            case '7' -> d.equals(Vector.SOUTH) ? Vector.WEST : d.equals(Vector.EAST) ? Vector.NORTH : null;
            case 'L' -> d.equals(Vector.NORTH) ? Vector.EAST : d.equals(Vector.WEST) ? Vector.SOUTH : null;
            case 'J' -> d.equals(Vector.NORTH) ? Vector.WEST : d.equals(Vector.EAST) ? Vector.SOUTH : null;
            default -> null;
        };
    }

}
