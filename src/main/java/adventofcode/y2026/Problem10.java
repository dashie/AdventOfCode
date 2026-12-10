package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Board;
import adventofcode.commons.Point;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Day 10: Icy Expanse
 * https://adventofcode.com/2026/day/10
 */
public class Problem10 extends AoCProblem<Long, Problem10> {

    public static void main(String[] args) throws Exception {
        new Problem10().loadResourceAndSolve(false);
    }

    private List<Board<Character>> boards;

    @Override
    public void processInput(AoCInput input) throws Exception {
        boards = input.splitInput("\n\n").stream()
            .map(AoCInput::toCharBoard)
            .toList();
    }

    private record Step(Point p, int distance) {}

    /**
     */
    @Override
    public Long solvePartOne() throws Exception {
        long result = 1;

        for (var b : boards) {
            var n = solveBoard(b);
            result *= n;
        }

        return result;
    }

    private static long solveBoard(Board<Character> board) {
        Map<Point, Integer> distance = new HashMap<>();
        LinkedList<Step> pts = board.listAll('@').stream()
            .map(c -> new Step(c.p, 0))
            .collect(Collectors.toCollection(LinkedList::new));

        while (!pts.isEmpty()) {
            var s = pts.removeFirst();
            if (board.get(s.p, '#') == '#') continue;
            if (distance.putIfAbsent(s.p, s.distance) != null) continue;
            if (board.get(s.p, '#') == 'S') continue;
            for (var n : s.p.neighbors())
                pts.add(new Step(n, s.distance + 1));
        }

        var n = board.listAll('S').stream()
            .map(c -> distance.get(c.p))
            .reduce(0, (a, b) -> a + b);
        return n;
    }

    /**
     */
    @Override
    public Long solvePartTwo() throws Exception {
        long result = 0;
        return result;
    }
}
