package adventofcode.y2022;

import adventofcode.commons.Point;
import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Day 12: Hill Climbing Algorithm
 * https://adventofcode.com/2022/day/12
 */
public class Problem12 extends AoCProblem<Integer, Problem12> {

    public static void main(String[] args) throws Exception {
        new Problem12().loadResourceAndSolve(false);
    }

    int[][] board;
    int[][] stepsBoard;
    int N, M;
    Point start;
    Point end;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        String[] lines = reader.lines().toArray(String[]::new);
        N = lines[0].length();
        M = lines.length;
        board = new int[M][N];
        stepsBoard = new int[M][N];
        for (int m = 0; m < M; ++m) {
            for (int n = 0; n < N; ++n) {
                char c = lines[m].charAt(n);
                if ('S' == c) {
                    board[m][n] = 0;
                    start = new Point(n, m);
                } else if ('E' == c) {
                    board[m][n] = 'z' - 'a';
                    end = new Point(n, m);
                } else {
                    board[m][n] = c - 'a';
                }
                stepsBoard[m][n] = -1;
            }
        }
    }

    /**
     * What is the fewest steps required to move from your current position
     * to the location that should get the best signal?
     */
    @Override
    public Integer solvePartOne() throws Exception {

        LinkedList<Point> points = new LinkedList<>();
        points.add(end);
        stepsBoard[end.y][end.x] = 0;

        while (!points.isEmpty()) {
            Point p0 = points.removeFirst();
            int steps = stepsBoard[p0.y][p0.x];
            List<Point> nexts = checkPoints(p0, steps + 1);
            points.addAll(nexts);
        }
        // dumpStepsBoard();

        return stepsBoard[start.y][start.x];
    }

    /**
     * What is the fewest steps required to move starting from any square
     * with elevation a to the location that should get the best signal?
     */
    @Override
    public Integer solvePartTwo() throws Exception {

        // fill steps board
        solvePartOne();

        // search nearest 'a'
        int nearest = Integer.MAX_VALUE;
        for (int m = 0; m < M; ++m) {
            for (int n = 0; n < N; ++n) {
                if (board[m][n] == 0 && stepsBoard[m][n] < nearest && stepsBoard[m][n] != -1) {
                    nearest = stepsBoard[m][n];
                }
            }
        }

        return nearest;
    }

    private List<Point> checkPoints(Point p0, int step) {
        List<Point> points = new ArrayList<>(4);
        points.add(checkPoint(p0, p0.translate(0, -1), step));
        points.add(checkPoint(p0, p0.translate(0, 1), step));
        points.add(checkPoint(p0, p0.translate(-1, 0), step));
        points.add(checkPoint(p0, p0.translate(1, 0), step));
        points.removeIf(p -> p == null);
        return points;
    }

    private Point checkPoint(Point p0, Point p1, int step) {
        // check out of board
        if (p1.x < 0 || p1.x >= N || p1.y < 0 || p1.y >= M)
            return null;

        // check already visited
        if (stepsBoard[p1.y][p1.x] != -1)
            return null;

        // check height
        if (p0 != null) {
            int dh = board[p0.y][p0.x] - board[p1.y][p1.x];
            if (dh > 1)
                return null;
        }

        stepsBoard[p1.y][p1.x] = step;
        //
        return p1;
    }

    private void dumpStepsBoard() {
        System.out.println();
        for (int m = 0; m < M; ++m) {
            for (int n = 0; n < N; ++n) {
                String suffix = " ";
                if (start.equals(n, m)) {
                    suffix = "@";
                } else if (end.equals(n, m)) {
                    suffix = "*";
                }
                System.out.printf("%4d%s", stepsBoard[m][n], suffix);
            }
            System.out.println();
        }
        System.out.println();
    }

}
