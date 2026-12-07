package adventofcode.y2021;

import adventofcode.commons.Board;
import adventofcode.commons.Point;
import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Vector;

import java.io.BufferedReader;
import java.util.*;

import static java.lang.Character.getNumericValue;
import static java.lang.Long.MAX_VALUE;

/**
 * Day 9: Smoke Basin
 * https://adventofcode.com/2021/day/9
 */
public class Problem09 extends AoCProblem<Long, Problem09> {

    public static void main(String[] args) throws Exception {
        new Problem09().loadResourceAndSolve(false);
    }

    Board<Long> board;
    Set<Point> lowPoints = new HashSet<>();

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();
        lowPoints.clear();
        Long[][] data = reader
            .lines()
            .map(str -> str.chars().mapToObj(c -> (long) getNumericValue(c)).toArray(Long[]::new))
            .toArray(Long[][]::new);
        board = new Board(data);
    }

    @Override
    public Long solvePartOne() throws Exception {
        long result = 0;
        for (int y = 0; y < board.M; y++) {
            for (int x = 0; x < board.N; x++) {
                Point point = Point.of(x, y);
                long height = board.get(point);
                if (board.get(point.translate(Vector.NORTH), MAX_VALUE) > height
                    && board.get(point.translate(Vector.EAST), MAX_VALUE) > height
                    && board.get(point.translate(Vector.SOUTH), MAX_VALUE) > height
                    && board.get(point.translate(Vector.WEST), MAX_VALUE) > height) {
                    lowPoints.add(point);
                    result += height + 1;
                }
            }
        }
        return result;
    }

    @Override
    public Long solvePartTwo() throws Exception {
        Set<Point> visited = new HashSet<>();
        Map<Point, Integer> basinSizes = new HashMap<>();

        for (Point point : lowPoints) {
            if (visited.contains(point)) continue;
            int size = 0;

            Deque<Point> stack = new LinkedList<>();
            stack.push(point);
            while (!stack.isEmpty()) {
                Point p = stack.pop();
                if (visited.contains(p)) continue;
                visited.add(p);
                size++;
                for (Vector dir : Vector.DIRECTIONS) {
                    Point p1 = p.translate(dir);
                    if (board.get(p1, 9L) < 9)
                        stack.push(p1);
                }
            }

            basinSizes.put(point, size);
        }

        long result = basinSizes.values()
                                .stream()
                                .sorted((n1, n2) -> Long.compare(n2, n1))
                                .limit(3)
                                .reduce(1, (n1, n2) -> n1 * n2);
        return result;
    }
}
