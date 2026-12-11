package com.shapepractice.core;

import java.util.List;

@FunctionalInterface
public interface Challenge {
    DrawingResult evaluate(List<Point> points);
}
