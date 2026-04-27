import java.util.ArrayList;
import java.util.List;

public class JarvisAlgorithm {

    private static long orientation(Point p, Point q, Point r) {
        return (long) (q.x - p.x) * (r.y - p.y)
                - (long) (q.y - p.y) * (r.x - p.x);
    }

    private static long distanceSquared(Point a, Point b) {
        long dx = a.x - b.x;
        long dy = a.y - b.y;
        return dx * dx + dy * dy;
    }

    public static JarvisResult convexHull(List<Point> points) {
        long iterations = 0;

        long startTime = System.nanoTime();

        int n = points.size();

        if (n < 3) {
            long endTime = System.nanoTime();
            return new JarvisResult(
                    new ArrayList<>(points),
                    iterations,
                    (endTime - startTime) / 1_000_000.0
            );
        }

        List<Point> hull = new ArrayList<>();

        int left = 0;

        for (int i = 1; i < n; i++) {
            iterations++;

            if (points.get(i).x < points.get(left).x
                    || (points.get(i).x == points.get(left).x && points.get(i).y < points.get(left).y)) {
                left = i;
            }
        }

        int p = left;

        do {
            hull.add(points.get(p));

            int q = (p + 1) % n;

            for (int i = 0; i < n; i++) {
                iterations++;

                long turn = orientation(points.get(p), points.get(q), points.get(i));

                if (turn > 0 || (turn == 0
                        && distanceSquared(points.get(p), points.get(i)) > distanceSquared(points.get(p), points.get(q)))) {
                    q = i;
                }
            }

            p = q;

        } while (p != left);

        long endTime = System.nanoTime();

        return new JarvisResult(
                hull,
                iterations,
                (endTime - startTime) / 1_000_000.0
        );
    }

    public static JarvisResult convexHull(Point[] points) {
        long iterations = 0;

        long startTime = System.nanoTime();

        int n = points.length;

        if (n < 3) {
            long endTime = System.nanoTime();
            List<Point> hull = new ArrayList<>();

            for (Point point : points) {
                hull.add(point);
            }

            return new JarvisResult(
                    hull,
                    iterations,
                    (endTime - startTime) / 1_000_000.0
            );
        }

        List<Point> hull = new ArrayList<>();

        int left = 0;

        for (int i = 1; i < n; i++) {
            iterations++;

            if (points[i].x < points[left].x
                    || (points[i].x == points[left].x && points[i].y < points[left].y)) {
                left = i;
            }
        }

        int p = left;

        do {
            hull.add(points[p]);

            int q = (p + 1) % n;

            for (int i = 0; i < n; i++) {
                iterations++;

                long turn = orientation(points[p], points[q], points[i]);

                if (turn > 0 || (turn == 0
                        && distanceSquared(points[p], points[i]) > distanceSquared(points[p], points[q]))) {
                    q = i;
                }
            }

            p = q;

        } while (p != left);

        long endTime = System.nanoTime();

        return new JarvisResult(
                hull,
                iterations,
                (endTime - startTime) / 1_000_000.0
        );
    }
}
