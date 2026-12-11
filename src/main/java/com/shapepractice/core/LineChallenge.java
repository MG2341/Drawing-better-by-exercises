package com.shapepractice.core;

import java.util.List;

public record LineChallenge(Point start, Point end, double tolerance) implements Challenge {
    public LineChallenge(Point start, Point end) {
        this(start, end, 14.0);
    }

    @Override
    public DrawingResult evaluate(List<Point> points) {
        if (points.size() < 2) {
            return new DrawingResult(false, 0, "Draw a line between both dots before submitting.");
        }

        Point first = points.get(0);
        Point last = points.get(points.size() - 1);
        double endpointDistance = Math.min(
                Geometry.distance(first, start) + Geometry.distance(last, end),
                Geometry.distance(first, end) + Geometry.distance(last, start)
        );
        double endpointTolerance = tolerance * 2;
        double accuracy = Geometry.lineAccuracy(points, start, end, tolerance);
        double endpointScore = Math.max(0.0, 1.0 - endpointDistance / endpointTolerance);
        int score = (int) Math.round(100 * accuracy * endpointScore);

        if (score >= 70) {
            return new DrawingResult(true, score, "Nice work! Your line is accurate.");
        }
        if (score >= 45) {
            return new DrawingResult(false, score, "Almost there. Try a straighter line between the dots.");
        }
        return new DrawingResult(false, score, "Try to start and finish closer to the target dots.");
    }
}
