package com.shapepractice.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LineChallengeTest {
    private static final Level LEVEL = new Level(
            1,
            "Line",
            "Draw a line.",
            new LineChallenge(new Point(0, 0), new Point(100, 0), 10)
    );

    @Test
    void accurateLinePasses() {
        DrawingResult result = LEVEL.challenge().evaluate(
                List.of(new Point(0, 0), new Point(50, 0), new Point(100, 0))
        );
        assertTrue(result.passed());
        assertTrue(result.score() >= 70);
    }

    @Test
    void reversedLinePasses() {
        DrawingResult result = LEVEL.challenge().evaluate(
                List.of(new Point(100, 0), new Point(50, 0), new Point(0, 0))
        );
        assertTrue(result.passed());
    }

    @Test
    void emptyLineFails() {
        DrawingResult result = LEVEL.challenge().evaluate(List.of());
        assertFalse(result.passed());
        assertEquals(0, result.score());
    }
}
