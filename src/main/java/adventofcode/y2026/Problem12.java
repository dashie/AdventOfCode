package adventofcode.y2026;

import adventofcode.commons.*;
import adventofcode.commons.Vector;

import java.util.*;

/**
 * Day 12: ...
 * https://adventofcode.com/2026/day/12
 */
public class Problem12 extends AoCProblem<Long, Problem12> {

    public static void main(String[] args) throws Exception {
        new Problem12().loadResourceAndSolve(false);
    }

    Map<String, Board<Character>> recursiveBoards = new HashMap<>();
    Map<String, Board<Character>> boards = new HashMap<>();

    // board id, direction in -> direction out cost
    Map<String, Map<Vector, Map<Vector, Long>>> boardTraverseCosts = new HashMap<>();

    //
    Point NORTH_PT = null;
    Point SOUTH_PT = null;
    Point WEST_PT = null;
    Point EAST_PT = null;

    @Override
    public void processInput(AoCInput input) throws Exception {

        Iterator<AoCInput> i = input.splitInput("\n\n\n|\n\n").iterator();
        while (i.hasNext()) {
            String name = i.next().firstLineEx().match("\"(.*)\"").get(1);
            var rb = i.next().toCharBoard();
            var b = i.next().toCharBoard();
            recursiveBoards.put(name, rb);
            boards.put(name, b);
        }

        for (var e : boards.entrySet()) {
            var boardId = e.getKey();
            var board = e.getValue();
            NORTH_PT = Point.of(board.M / 2, board.N - 1);
            SOUTH_PT = Point.of(board.M / 2, 0);
            WEST_PT = Point.of(0, board.N / 2);
            EAST_PT = Point.of(board.M - 1, board.N / 2);

            Map<Vector, Map<Vector, Long>> bc = new HashMap<>();
            for (var d : Vector.DIRECTIONS) {
                var dc = evalTraverseCost(boardId, board, d);
                bc.put(d, dc);
            }
            boardTraverseCosts.put(boardId, bc);
        }
    }

    record Step(Point pt, long nth) {}

    public Map<Vector, Long> evalTraverseCost(String boardId, Board<Character> board, Vector dir) {
        Map<Point, Long> costs = new HashMap<>();
        LinkedList<Step> steps = new LinkedList<>();
        Point pt0 = evalPt0(dir);
        steps.add(new Step(pt0, 1));
        while (!steps.isEmpty()) {
            var s = steps.removeFirst();
            if (board.get(s.pt, '#') != '.') continue;
            if (costs.putIfAbsent(s.pt, s.nth) != null) continue;
            for (var n : s.pt.neighbors())
                steps.add(new Step(n, s.nth + 1));
        }
        dumpCostBoard(boardId, board, dir, costs);

        Map<Vector, Long> traverseCost = new HashMap<>();
        traverseCost.put(Vector.NORTH, costs.get(NORTH_PT));
        traverseCost.put(Vector.SOUTH, costs.get(SOUTH_PT));
        traverseCost.put(Vector.WEST, costs.get(WEST_PT));
        traverseCost.put(Vector.EAST, costs.get(EAST_PT));
        return traverseCost;
    }

    private Point evalPt0(Vector dir) {
        Point pt0;
        if (Vector.NORTH.equals(dir)) {
            pt0 = SOUTH_PT;
        } else if (Vector.SOUTH.equals(dir)) {
            pt0 = NORTH_PT;
        } else if (Vector.WEST.equals(dir)) {
            pt0 = EAST_PT;
        } else {
            pt0 = WEST_PT;
        }
        return pt0;
    }

    private static void dumpCostBoard(String boardId, Board<Character> board, Vector dir, Map<Point, Long> costs) {
        board.dumpBoard("%s - %s".formatted(boardId, Vector.directionToChar(dir)), "%2s ", (c) -> {
            if ('.' == c.v && costs.containsKey(c.p)) {
                return costs.get(c.p);
            }
            return c.v;
        });
    }

    /**
     */
    @Override
    public Long solvePartOne() throws Exception {
        long result = traverseRoom("T", Vector.EAST, Vector.EAST, 8) - 1;
        return result;
    }

    record TraverseStep(Point pt, Vector dir, long cost) implements Comparable<TraverseStep> {

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            TraverseStep that = (TraverseStep) o;
            return Objects.equals(pt, that.pt) && Objects.equals(dir, that.dir);
        }

        @Override
        public int hashCode() {
            return Objects.hash(pt, dir);
        }

        @Override
        public int compareTo(TraverseStep o) {
            return Long.compare(cost, o.cost);
        }
    }

    private MemoizationCache<Long> traverseRoomCache = new MemoizationCache<>();

    private Long traverseRoom(String roomId, Vector dirIn, Vector dirOut, int recursion) {
        return traverseRoomCache.key(roomId, dirIn, dirOut, recursion).andCompute(() -> {

            if (recursion < 0) {
                var c = boardTraverseCosts.get(roomId).get(dirIn).get(dirOut);
                return c == null ? Long.MAX_VALUE : c;
            }

            var board = recursiveBoards.get(roomId);
            var pt0 = evalPt0(dirIn);
            Set<TraverseStep> visited = new HashSet<>();
            PriorityQueue<TraverseStep> q = new PriorityQueue<>();
            q.add(new TraverseStep(pt0, dirIn, 0));
            while (!q.isEmpty()) {
                var s = q.poll();
                if (!visited.add(s)) continue;
                var cellRoomId = Character.toString(board.get(s.pt, '?'));
                if ("?".equals(cellRoomId)) continue;
                for (var d : Vector.DIRECTIONS) {
                    var c = traverseRoom(cellRoomId, s.dir, d, recursion - 1);
                    if (c < Long.MAX_VALUE) {
                        if (d.equals(dirOut) && (
                            Vector.NORTH.equals(dirOut) && s.pt.equals(NORTH_PT)
                                || Vector.SOUTH.equals(dirOut) && s.pt.equals(SOUTH_PT)
                                || Vector.WEST.equals(dirOut) && s.pt.equals(WEST_PT)
                                || Vector.EAST.equals(dirOut) && s.pt.equals(EAST_PT))) {
                            return s.cost + c;
                        }
                        q.add(new TraverseStep(s.pt.translate(d), d, s.cost + c));
                    }
                }
            }

            // return Long.MAX_VALUE and not return null, or memoization does not store null
            return Long.MAX_VALUE;
        });
    }
}
