package adventofcode.y2026;

import adventofcode.commons.*;
import adventofcode.commons.Vector;

import java.util.*;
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

    private record Step(Point p, int distance) {
    }

    /**
     *
     */
    @Override
    public Long solvePartOne() throws Exception {
        long result = 1;

        for (var b : boards) {
            var n = solveBoardForPart1(b);
            result *= n;
        }

        return result;
    }

    private long solveBoardForPart1(Board<Character> board) {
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
     *
     */
    @Override
    public Long solvePartTwo() throws Exception {
        long result = 1;

        for (var b : boards) {
            var scoreMap = evalScoreMap(b);
            var steps = solveBoardForPart2(b, scoreMap);
            log("%s\n", steps);
            result *= steps;
        }

        return result;
    }

    private Map<Point, Integer> evalScoreMap(Board<Character> board) {
        Map<Point, Integer> scoreMap = new HashMap<>();
        LinkedList<Step> pts = board.listAll('S').stream()
                .map(c -> new Step(c.p, 0))
                .collect(Collectors.toCollection(LinkedList::new));

        while (!pts.isEmpty()) {
            var s = pts.removeFirst();
            if (board.get(s.p, '#') == '#') continue;
            if (scoreMap.putIfAbsent(s.p, s.distance) != null) continue;
            for (var n : s.p.neighbors())
                pts.add(new Step(n, s.distance + 1));
        }

        return scoreMap;
    }

    private record BroadcastStep(
            List<Point> pts, Vector dir, int nth,
            int score,
            BroadcastStep prev) implements Comparable<BroadcastStep> {

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            BroadcastStep that = (BroadcastStep) o;
            return Objects.equals(dir, that.dir) && Objects.equals(pts, that.pts);
        }

        @Override
        public int hashCode() {
            return Objects.hash(pts, dir);
        }

        @Override
        public int compareTo(BroadcastStep o) {
            return score - o.score;
        }
    }

    private long solveBoardForPart2(Board<Character> board, Map<Point, Integer> scoreMap) {

        List<Point> pts0 = board.listAll('@').stream()
                .map(c -> c.p)
                .collect(Collectors.toCollection(ArrayList::new));

        HashSet<BroadcastStep> visited = new HashSet<>();
        PriorityQueue<BroadcastStep> steps = new PriorityQueue<>();
        scoreDirections(pts0, scoreMap, 1).forEach((nextDirection, score) -> {
            steps.add(new BroadcastStep(pts0, nextDirection, 1, score, null));
        });

        while (!steps.isEmpty()) {
            var s = steps.poll();
            if (!visited.add(s)) continue;
            List<Point> nextPts = new ArrayList<>();
            int goal = 0;
            for (var prevPt : s.pts) {
                var pt = prevPt.translate(s.dir);
                if (board.get(pt, '#') == '#')
                    pt = prevPt;
                if (board.get(pt, '#') == 'S')
                    goal++;
                nextPts.add(pt);
            }
            if (goal == pts0.size()) {
                log("%s\n", stepToString(s));
                return s.nth;
            }
            scoreDirections(nextPts, scoreMap, s.nth).forEach((dir, score) -> {
                steps.add(new BroadcastStep(nextPts, dir, s.nth + 1, score, s));
            });
        }

        throw new IllegalStateException("No solution found");
    }

    public Map<Vector, Integer> scoreDirections(List<Point> pts, Map<Point, Integer> scoreMap, int steps) {
        Map<Vector, Integer> scores = new HashMap<>();
        for (var d : Vector.DIRECTIONS) {
            if (steps == 1 && (d.isSouth() || d.isWest())) continue;
            int worseScore = steps;
            for (var p : pts) {
                int score = scoreMap.get(p);
                var np = p.translate(d);
                var totalScore = scoreMap.getOrDefault(np, score) + steps;
                if (totalScore > worseScore)
                    worseScore = totalScore;
            }
            scores.put(d, worseScore);
        }
        return scores;
    }

    public String stepToString(BroadcastStep s) {
        StringBuilder sb = new StringBuilder();
        while (s != null) {
            sb.append(vectorToChar(s.dir));
            s = s.prev;
        }
        return sb.reverse().toString();
    }

    public char vectorToChar(Vector v) {
        if (Vector.NORTH.equals(v)) {
            return 'D';
        } else if (Vector.SOUTH.equals(v)) {
            return 'U';
        } else if (Vector.EAST.equals(v)) {
            return 'R';
        } else if (Vector.WEST.equals(v)) {
            return 'L';
        } else {
            return '?';
        }
    }
}
