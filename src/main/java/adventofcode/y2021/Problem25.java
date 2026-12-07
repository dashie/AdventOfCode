package adventofcode.y2021;

import adventofcode.commons.Board;
import adventofcode.commons.Point;
import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;

/**
 * Day 25: Sea Cucumber
 * https://adventofcode.com/2021/day/25
 */
public class Problem25 extends AoCProblem<Long, Problem25> {

    public static void main(String[] args) throws Exception {
        new Problem25().loadResourceAndSolve(false);
    }

    Board<Character> board;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        Character[][] data = reader
            .lines()
            .map(l -> l.chars()
                       .mapToObj(c -> (char) c)
                       .toArray(Character[]::new))
            .toArray(Character[][]::new);

        board = new Board<>(data);
    }

    @Override
    public Long solvePartOne() throws Exception {
        board.dumpBoard("%c");

        long step = 0;
        long movesCount = Integer.MAX_VALUE;
        while (movesCount > 0) {
            movesCount = 0;
            // move right
            for (int m = 0; m < board.M; ++m) {
                boolean firstCellFree = board.buffer[m][0] == '.';
                for (int n = 0; n < board.N; ++n) {
                    int nextN = n + 1;
                    if (nextN >= board.N) nextN = 0;
                    if (board.buffer[m][n] == '>') {
                        if ((n == board.N - 1 && firstCellFree)
                            || (n < board.N - 1 && board.buffer[m][nextN] == '.')) {
                            board.buffer[m][n] = '.';
                            board.buffer[m][nextN] = '>';
                            movesCount++;
                            n++;
                        }
                    }
                }
            }
            // board.dumpBoard("%c");
            // move down
            for (int n = 0; n < board.N; ++n) {
                boolean firstCellFree = board.buffer[0][n] == '.';
                for (int m = 0; m < board.M; ++m) {
                    int nextM = m + 1;
                    if (nextM >= board.M) nextM = 0;
                    if (board.buffer[m][n] == 'v') {
                        if ((m == board.M - 1 && firstCellFree)
                            || (m < board.M - 1 && board.buffer[nextM][n] == '.')) {
                            board.buffer[m][n] = '.';
                            board.buffer[nextM][n] = 'v';
                            movesCount++;
                            m++;
                        }
                    }
                }
            }
            step++;
            // System.out.printf("step: %d%n", step);
            // board.dumpBoard("%c");
        }

        return step;
    }

    Point evalNextCell(Point p, Character v) {
        if (v == '>') {
            p = p.translate(1, 0);
            if (p.x >= board.N) p = new Point(0, p.y);
            return p;
        } else if (v == 'v') {
            p = p.translate(0, 1);
            if (p.y >= board.M) p = new Point(p.x, 0);
            return p;
        } else {
            return null;
        }
    }
}
