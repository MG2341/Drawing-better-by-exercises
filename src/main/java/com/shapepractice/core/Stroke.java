package com.shapepractice.core;

import java.util.ArrayList;
import java.util.List;

public final class Stroke {
    private final List<Point> points = new ArrayList<>();

    public void clear() {
        points.clear();
    }

    public void add(Point point) {
        points.add(point);
    }

    public boolean isEmpty() {
        return points.isEmpty();
    }

    public List<Point> points() {
        return List.copyOf(points);
    }
}
