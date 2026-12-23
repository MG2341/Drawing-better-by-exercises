package com.shapepractice.web;

import com.shapepractice.core.Point;

import java.util.List;

public record EvaluateRequest(int levelNumber, List<Point> points) {
}
