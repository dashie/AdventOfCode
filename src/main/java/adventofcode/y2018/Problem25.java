package adventofcode.y2018;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.*;

/**
 * Day 25: Four-Dimensional Adventure
 * https://adventofcode.com/2018/day/25
 */
public class Problem25 extends AoCProblem<Integer, Problem25> {

    public static void main(String[] args) throws Exception {
        new Problem25().loadResourceAndSolve(false);
    }

    static int CONSTELLATION_ID_COUNTER = 0;

    List<_4DPoint> points = new ArrayList<>();
    Map<Integer, Set<_4DPoint>> constellations = new HashMap<>();

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();

        int n = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            int[] coords = Arrays
                .stream(line.split(","))
                .mapToInt(Integer::parseInt)
                .toArray();
            _4DPoint p = new _4DPoint(n, coords[0], coords[1], coords[2], coords[3]);
            points.add(p);
            n++;
        }

        // eval proximities
        for (int i = 0; i < points.size(); ++i) {
            _4DPoint p1 = points.get(i);
            for (int j = i + 1; j < points.size(); ++j) {
                _4DPoint p2 = points.get(j);
                if (p1.manhattam(p2) <= 3) {
                    p1.proximities.add(j);
                    p2.proximities.add(i);
                }
            }
        }
    }

    @Override
    public Integer solvePartOne() throws Exception {
        for (_4DPoint p : points) {
            if (p.constellation != -1) continue;
            Set<_4DPoint> pointSet = new HashSet<>();
            collectPoints(p, pointSet);
            int newConstellationId = ++CONSTELLATION_ID_COUNTER;
            for (_4DPoint cp : pointSet) {
                cp.constellation = newConstellationId;
            }
            constellations.put(newConstellationId, pointSet);
        }

        int result = constellations.size();
        return result;
    }

    void collectPoints(_4DPoint p, Set<_4DPoint> pointSet) {
        if (!pointSet.add(p)) return;
        for (int proximityId : p.proximities) {
            _4DPoint proximity = points.get(proximityId);
            collectPoints(proximity, pointSet);
        }
    }

    class _4DPoint {

        int id, x, y, z, t;
        List<Integer> proximities = new ArrayList<>();
        int constellation = -1;

        public _4DPoint(int id, int x, int y, int z, int t) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.z = z;
            this.t = t;
        }

        int manhattam(_4DPoint p2) {
            return Math.abs(p2.x - x)
                + Math.abs(p2.y - y)
                + Math.abs(p2.z - z)
                + Math.abs(p2.t - t);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            _4DPoint dPoint = (_4DPoint) o;
            return id == dPoint.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }
}
