package adventofcode.y2022;

import adventofcode.commons.Board;
import adventofcode.commons.Point;
import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Vector;

import java.io.BufferedReader;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Day 14: Regolith Reservoir
 * https://adventofcode.com/2022/day/14
 */
public class Problem14 extends AoCProblem<Long, Problem14> {

    public static void main(String[] args) throws Exception {
        new Problem14().loadResourceAndSolve(false);
    }

    private Pattern POINT_PATTERN = Pattern.compile("(\\d+),(\\d+)");

    private Board<Character> board = new Board(Character.class, 1000, 200);
    private Point sandOrig = new Point(500, 0);
    private int maxY = 0;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        board.fill(' ');
        board.set(sandOrig, '+');

        reader
            .lines().forEach(line -> {
                List<Point> points = POINT_PATTERN
                    .matcher(line)
                    .results()
                    .map(m -> Point.of(m.group(1), m.group(2)))
                    .peek(p -> maxY = Math.max(maxY, p.y))
                    .toList();
                drawPath(points);
            });
    }

    /**
     * Using your scan, simulate the falling sand. How many units of sand
     * come to rest before sand starts flowing into the abyss below?
     */
    @Override
    public Long solvePartOne() throws Exception {

        long result = 0;
        while (fallSand(sandOrig)) {
            result++;
        }

        // board.dumpBoard("%c");
        return result;
    }

    /**
     * Using your scan, simulate the falling sand until the source of the
     * sand becomes blocked. How many units of sand come to rest?
     */
    @Override
    public Long solvePartTwo() throws Exception {

        board.clear('o', ' ');

        maxY += 2;
        for (int i = 0; i < board.N; ++i) {
            board.set(i, maxY, '#');
        }

        long result = 0;
        while (fallSand(sandOrig)) {
            result++;
        }

        // board.dumpBoard("%c");
        return result + 1;
    }

    private boolean fallSand(Point p) {
        while (p.y < maxY) { // rest
            if (board.buffer[p.y + 1][p.x] == ' ') {
                p = p.translate(0, 1);
            } else if (board.buffer[p.y + 1][p.x - 1] == ' ') {
                p = p.translate(-1, 1);
            } else if (board.buffer[p.y + 1][p.x + 1] == ' ') {
                p = p.translate(1, 1);
            } else {
                if (p.equals(sandOrig)) {
                    return false;
                } else {
                    board.set(p, 'o');
                    return true;
                }
            }
        }
        return false; // abyss
    }

    private void drawPath(List<Point> points) {

        Point p0 = points.getFirst();
        board.set(p0, '#');
        for (Point p : points.subList(1, points.size())) {
            Vector v = p.distance(p0).signs();
            while (!p0.equals(p)) {
                p0 = p0.translate(v);
                board.set(p0, '#');
            }
        }
    }
}
