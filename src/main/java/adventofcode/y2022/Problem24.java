package adventofcode.y2022;

import adventofcode.commons.Board;
import adventofcode.commons.Point;
import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Vector;

import java.io.BufferedReader;
import java.util.*;

/**
 * Day 24: Blizzard Basin
 * https://adventofcode.com/2022/day/24
 */
public class Problem24 extends AoCProblem<Integer, Problem24> {

    public static void main(String[] args) throws Exception {
        new Problem24().loadResourceAndSolve(false);
    }

    class Scenario {

        Point p;

        public Scenario(Point p) {
            this.p = p;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Scenario scenario = (Scenario) o;
            return Objects.equals(p, scenario.p);
        }

        @Override
        public int hashCode() {
            return Objects.hash(p);
        }

        @Override
        public String toString() {
            return "Scenario{" +
                "p=" + p +
                '}';
        }
    }

    Board<Character> board;
    Point START, END;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        Character[][] data = reader
            .lines()
            .map(l -> l.chars().mapToObj(c -> (char) c).toArray(Character[]::new))
            .toArray(Character[][]::new);

        board = new Board<>(data);
        START = new Point(1, 0);
        END = new Point(board.N - 2, board.M - 1);
    }

    /**
     * What is the fewest number of minutes required to avoid
     * the blizzards and reach the goal?
     */
    @Override
    public Integer solvePartOne() throws Exception {
        int round = 1;
        return goToFrom(START, END, round);
    }

    /**
     * What is the fewest number of minutes required to reach the goal,
     * go back to the start, then reach the goal again?
     */
    @Override
    public Integer solvePartTwo() throws Exception {
        int round = 1;
        round = goToFrom(START, END, round);
        round = goToFrom(END, START, round + 1);
        return goToFrom(START, END, round + 1);
    }

    private int goToFrom(Point start, Point end, int round) {
        // board.dumpBoard("%c", (c) -> start.equals(c.n, c.m) ? '@' : c.v);

        Set<Scenario> nextScenarios = new HashSet<>();
        nextScenarios.add(new Scenario(start));

        int result = -1;
        int bestDistance = Integer.MAX_VALUE;
        found:
        do {
            Set<Scenario> scenarios = nextScenarios;
            nextScenarios = new HashSet<>();
            for (Scenario s : scenarios) {
                List<Point> moves = nextMoves(s.p, round);
                if (!moves.isEmpty()) {
                    for (Point move : moves) {

                        int dist = move.distance(end).manhattam();
                        if (dist < bestDistance) {
                            bestDistance = dist;
                        }
                        // System.out.printf("%5d: %s%n", round, move);
                        if (move.equals(end)) {
                            result = round;
                            break found;
                        }

                        nextScenarios.add(new Scenario(move));
                    }
                }
                if (!meetsBlizzard(s.p, round)) // I can also wait
                    nextScenarios.add(s);
            }
            ++round;

            // if (round % 100 == 0) {
            //     System.out.printf("%5d: %d %d%n", round, scenarios.size(), bestDistance);
            // }

            // dumpBoard(nextScenarios);

        } while (nextScenarios.size() > 0 && result == -1);

        if (result == -1) {
            throw new IllegalStateException();
        }
        return result;
    }

    private void dumpBoard(Queue<Scenario> nextScenarios) {
        board.dumpBoard("%c", (c) -> nextScenarios
            .stream().map(s -> s.p).anyMatch(sp -> sp.equals(c.n, c.m))
            ? '@' : c.v);
    }

    List<Point> nextMoves(Point p, int round) {

        List<Point> nextPts;
        // sort by priority, which is distance from END
        Vector d = p.distance(p);
        if (d.x < d.y) {
            nextPts = new ArrayList<>(List.of(
                new Point(p.x, p.y + 1), // D
                new Point(p.x + 1, p.y), // L
                new Point(p.x - 1, p.y), // R
                new Point(p.x, p.y - 1)  // U
            ));
        } else {
            nextPts = new ArrayList<>(List.of(
                new Point(p.x + 1, p.y), // L
                new Point(p.x, p.y + 1), // D
                new Point(p.x - 1, p.y), // R
                new Point(p.x, p.y - 1)  // U
            ));
        }

        // remove invalid moves (hits wall or meets blizzard)
        nextPts.removeIf(nextPt -> nextPt.y < 0 || nextPt.y >= board.M
            || board.get(nextPt) == '#'
            || (meetsBlizzard(nextPt, round)));

        return nextPts;
    }

    boolean meetsBlizzard(Point p, int round) {
        if (p.y >= board.M - 1 || p.y <= 0)
            return false;

        Point bxL = p.translate(-1, -1) // blizzard from left
                        .translate(-round, 0)
                        .module(board.N - 2, board.M - 2)
                        .translate(1, 1);
        if (board.get(bxL) == '>')
            return true;

        Point bxR = p.translate(-1, -1) // blizzard from right
                        .translate(round, 0)
                        .module(board.N - 2, board.M - 2)
                        .translate(1, 1);
        if (board.get(bxR) == '<')
            return true;

        Point byU = p.translate(-1, -1) // blizzard from left
                        .translate(0, -round)
                        .module(board.N - 2, board.M - 2)
                        .translate(1, 1);
        if (board.get(byU) == 'v')
            return true;

        Point byD = p.translate(-1, -1) // blizzard from left
                        .translate(0, round)
                        .module(board.N - 2, board.M - 2)
                        .translate(1, 1);
        if (board.get(byD) == '^')
            return true;

        return false;
    }


    // 012345
    // >.....
    // .>....
    // ..>...
    // ...>..
    // ....>.
    // .....>

}
