import java.util.List;

public class JarvisResult {
    private final List<Point> hull;
    private final long iterations;
    private final double timeMs;

    public JarvisResult(List<Point> hull, long iterations, double timeMs) {
        this.hull = hull;
        this.iterations = iterations;
        this.timeMs = timeMs;
    }

    public List<Point> getHull() {
        return hull;
    }

    public long getIterations() {
        return iterations;
    }

    public double getIterationsPerPoint(int pointCount) {
        if (pointCount == 0) {
            return 0.0;
        }

        return iterations / (double) pointCount;
    }

    public double getTimeMs() {
        return timeMs;
    }
}