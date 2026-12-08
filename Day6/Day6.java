import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
// Holy import slop

public class Day6 {

    // Grid rep
    private final Map<Integer, Set<Integer>> links = new TreeMap<>();

    public void addLinks(int a, int b) {
        // Wires are symmetrical
        links.computeIfAbsent(a, light -> new HashSet<>()).add(b);
        links.computeIfAbsent(b, light -> new HashSet<>()).add(a);
    }

    // BFS implementation
    private Map<Integer, Integer> distancesFrom(int start) {
        // The map stores wire counts and which lights have been seen
        Map<Integer, Integer> distances = new HashMap<>();
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        // Reaching the starting light takes zero wires
        distances.put(start, 0);
        queue.addLast(start);

        while (!queue.isEmpty()) {
            // Take from the front and add to the back so closer lights go first
            int light = queue.removeFirst();
            int nextDistance = distances.get(light) + 1;

            for (int neighbor : links.get(light)) {
                if (!distances.containsKey(neighbor)) {
                    // Mark it now so a different wire can't queue the same light again
                    distances.put(neighbor, nextDistance);
                    queue.addLast(neighbor);
                }
            }
        }

        return distances;
    }

    /*
     * 1. Search for corners. (2 connections)
     * 2. From one corner, find the closest other corner
     * 3. Keep the distances from both corners for both parts
     */
    private GridDistances measureGrid() {
        List<Integer> corners = new ArrayList<>();
        for (int light : links.keySet()) {
            if (links.get(light).size() == 2) {
                corners.add(light);
            }
        }
        Map<Integer, Integer> fromFirst = distancesFrom(corners.get(0));
        int secondCorner = corners.get(1);
        for (int corner : corners.subList(2, corners.size())) {
            if (fromFirst.get(corner) < fromFirst.get(secondCorner)) {
                secondCorner = corner;
            }
        }

        int sideLength = fromFirst.get(secondCorner);
        Map<Integer, Integer> fromSecond = distancesFrom(secondCorner);
        return new GridDistances(fromFirst, fromSecond, sideLength);
    }

    private record GridDistances(Map<Integer, Integer> fromFirst,
                                 Map<Integer, Integer> fromSecond,
                                 int sideLength) {
        int center() {
            // Half a side across + half a side down = one side from either corner.
            for (int light : fromFirst.keySet()) {
                if (fromFirst.get(light) == sideLength && fromSecond.get(light) == sideLength) {
                    return light;
                }
            }
            throw new IllegalStateException("Could not find a center light.");
        }

        /*
         * A-----------B
         * |           |
         * |     C---->| +x
         * |     |     |
         * +-----v-----+
         *       +y
         *
         * step right: A dist goes up, B dist goes down
         * step down:  both distances go up ->
         *      Difference gives x and the sum gives y
         */
        Point localPoint(int light) {
            int a = fromFirst.get(light);
            int b = fromSecond.get(light);
            return new Point((a - b) / 2, (a + b) / 2 - sideLength);
        }
    }

    private record Point(int x, int y) {
        Point minus(Point other) {
            return new Point(x - other.x, y - other.y);
        }

        Point plus(Point other) {
            return new Point(x + other.x, y + other.y);
        }

        Point orient(boolean swap, int xSign, int ySign) {
            return new Point(xSign * (swap ? y : x), ySign * (swap ? x : y));
        }
    }

    /*
     * Start both arrows at light 1
     *
     * Local  1 ---- (u, v) ----> 3
     * World  1 ---- (9, 5) ----> 3
     *
     * Try both axis orders and both signs on each axis
     * The same swap/flips must line up light 2 as well
     */
    private static Point locate(GridDistances grid, Point world1, Point world2,
                                Point world3, int target) {
        Point local1 = grid.localPoint(1);
        Point localTo2 = grid.localPoint(2).minus(local1);
        Point localTo3 = grid.localPoint(3).minus(local1);
        Point worldTo2 = world2.minus(world1);
        Point worldTo3 = world3.minus(world1);

        int[] signs = {1, -1};
        for (boolean swap : new boolean[]{false, true}) {
            for (int xSign : signs) {
                for (int ySign : signs) {
                    if (localTo2.orient(swap, xSign, ySign).equals(worldTo2) &&
                        localTo3.orient(swap, xSign, ySign).equals(worldTo3)) {
                        Point localToTarget = grid.localPoint(target).minus(local1);
                        return world1.plus(localToTarget.orient(swap, xSign, ySign));
                    }
                }
            }
        }

        throw new IllegalStateException("Could not line up the three anchor lights.");
    }

    public static void main(String[] args) throws IOException {
        Day6 airfield = new Day6();

        for (String line : Files.readAllLines(Path.of("Input.txt"))) {
            if (line.isBlank()) {
                continue;
            }

            // 5-7,6,2 gives light 5 three separate wires.
            String[] parts = line.split("-", 2);
            int light = Integer.parseInt(parts[0].trim());
            for (String neighbor : parts[1].split(",")) {
                airfield.addLinks(light, Integer.parseInt(neighbor.trim()));
            }
        }

        GridDistances grid = airfield.measureGrid();
        System.out.println(grid.center());

        Point position = locate(grid, new Point(47, 30), new Point(29, 59),
                                new Point(56, 35), 2026);
        System.out.println(position.x() + "," + position.y());
    }
}
// I hate java I think