package adventofcode.y2022;

import adventofcode.commons.Point;
import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Vector;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Day 15: Beacon Exclusion Zone
 * https://adventofcode.com/2022/day/15
 */
public class Problem15 extends AoCProblem<Long, Problem15> {

    public static void main(String[] args) throws Exception {
        new Problem15().loadResourceAndSolve(false);
    }

    private Map<Integer, Map<Integer, Character>> board = new HashMap<>();
    private List<Point[]> data = new ArrayList<>();
    private int minX = Integer.MIN_VALUE;
    private int maxX = Integer.MAX_VALUE;

    // Sensor at x=2899860, y=3122031: closest beacon is at x=2701269, y=3542780
    private Pattern POINT_PATTERN = Pattern.compile("x=(-?\\d+), y=(-?\\d+)");

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        reader.lines().forEach(line -> {
            Point[] points = POINT_PATTERN
                .matcher(line)
                .results()
                .map(m -> Point.of(m.group(1), m.group(2)))
                .toArray(Point[]::new);

            data.add(points);
            // setCell(points[0], 'S');
            setCell(points[1], 'B');
        });
    }

    /**
     * Consult the report from the sensors you just deployed.
     * In the row where y=2000000, how many positions cannot contain a beacon?
     */
    @Override
    public Long solvePartOne() throws Exception {

        long result = 0;
        for (Point[] pts : data) {
            result += fillFreeCells(pts[0], pts[1], 2000000);
        }
        return result;
    }

    /**
     * Find the only possible position for the distress beacon.
     * What is its tuning frequency?
     */
    @Override
    public Long solvePartTwo() throws Exception {

        for (int y = 0; y < 4000001; ++y) {
            Point free = findFreeCell(y);
            if (free != null) {
                return free.x * 4000000L + free.y;
            }
        }

        return 0L;
    }

    private Point findFreeCell(int y) {
        // System.out.println("search Y: " + y);
        searchx:
        for (int x = 0; x < 4000001; ++x) {
            for (Point[] pair : data) {
                Point s = pair[0];
                Point b = pair[1];
                int coveredDistance = s.distance(b).manhattam();
                Vector dist = s.distance(x, y).absolute();
                int dm = dist.manhattam();
                if (dm <= coveredDistance) {
                    x = s.x + coveredDistance - dist.y; // skip
                    continue searchx;
                }
            }
            if (x < 4000001) return new Point(x, y);
        }
        return null;
    }

    private long fillFreeCells(Point s, Point b, int y) {

        long filled = 0;

        Vector dv = s.distance(b).absolute();
        int dist = (int) (dv.x + dv.y);
        int dy = Math.abs(s.y - y);
        for (int x = s.x - (dist - dy); x <= s.x + (dist - dy); ++x) {
            Point p = new Point(x, y);
            if (getCell(p) == ' ') {
                setCell(p, '#');
                filled++;
            }
        }

        return filled;
    }

    private Character getCell(Point p) {
        Map<Integer, Character> row = board.get(p.y);
        if (row == null) {
            return ' ';
        }
        Character c = row.get(p.x);
        if (c == null) {
            return ' ';
        }
        return c;
    }

    private Character setCell(Point p, Character c) {
        Map<Integer, Character> row = board.get(p.y);
        if (row == null) {
            row = new HashMap<>();
            board.put(p.y, row);
        }
        return row.put(p.x, c);
    }
}
