package adventofcode.y2015;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Point;

import java.util.HashSet;
import java.util.Set;

/**
 * Day 3: Perfectly Spherical Houses in a Vacuum
 * https://adventofcode.com/2015/day/3
 */
public class Problem03 extends AoCProblem<Long, Problem03> {

    public static void main(String[] args) throws Exception {
        new Problem03().loadResourceAndSolve(false);
    }

    private char[] directions;

    @Override
    public void processInput(AoCInput input) throws Exception {
        directions = input.toCharArray();
    }

    @Override
    public Long solvePartOne() throws Exception {
        return countVisitedHouses(1);
    }

    @Override
    public Long solvePartTwo() throws Exception {
        return countVisitedHouses(2);
    }

    private long countVisitedHouses(int santaCount) {
        Set<Point> visitedHouses = new HashSet<>();
        Point[] positions = new Point[santaCount];
        for (int i = 0; i < positions.length; i++) {
            positions[i] = Point.of(0, 0);
        }
        visitedHouses.add(positions[0]);

        for (int i = 0; i < directions.length; i++) {
            int santa = i % santaCount;
            Point position = positions[santa];
            positions[santa] = switch (directions[i]) {
                case '^' -> position.translate(0, 1);
                case '>' -> position.translate(1, 0);
                case 'v' -> position.translate(0, -1);
                case '<' -> position.translate(-1, 0);
                default -> throw new IllegalStateException("Unexpected direction: " + directions[i]);
            };
            visitedHouses.add(positions[santa]);
        }

        return visitedHouses.size();
    }
}
