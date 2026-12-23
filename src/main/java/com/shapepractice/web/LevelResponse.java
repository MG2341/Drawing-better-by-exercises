package com.shapepractice.web;

import com.shapepractice.core.Point;

public record LevelResponse(
        int number,
        String title,
        String instruction,
        String type,
        Point start,
        Point end
) {
}
