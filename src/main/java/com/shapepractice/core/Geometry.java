package com.shapepractice.core;

import java.util.List;

public final class Geometry {
    private Geometry() {
    }

    public static double distance(Point first, Point second) {
        return Math.hypot(first.x() - second.x(), first.y() - second.y());
    }

    public static double distanceToSegment(Point point, Point start, Point end) {
        double dx = end.x() - start.x();
        double dy = end.y() - start.y();
        double lengthSquared = dx * dx + dy * dy;
        if (lengthSquared == 0) {
            return distance(point, start);
        }

        double projection = ((point.x() - start.x()) * dx + (point.y() - start.y()) * dy) / lengthSquared;
        projection = Math.max(0.0, Math.min(1.0, projection));
        Point closest = new Point(start.x() + projection * dx, start.y() + projection * dy);
        return distance(point, closest);
    }

    public static double lineAccuracy(List<Point> points, Point start, Point end, double tolerance) {
        if (points.size() < 2) {
            return 0.0;
        }

        double maximumDeviation = points.stream()
                .mapToDouble(point -> distanceToSegment(point, start, end))
                .max()
                .orElse(0.0);
        double deviationScore = Math.max(0.0, 1.0 - maximumDeviation / tolerance);

        double actualLength = 0.0;
        for (int index = 1; index < points.size(); index++) {
            actualLength += distance(points.get(index - 1), points.get(index));
        }
        double expectedLength = distance(start, end);
        double lengthScore = expectedLength == 0.0 ? 0.0 : Math.min(1.0, actualLength / expectedLength);
        return deviationScore * lengthScore;
    }
}
