package com.shapepractice.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelManagerTest {
    private LevelManager manager;

    @BeforeEach
    void setUp() {
        manager = new LevelManager(List.of(
                new Level(1, "One", "Draw.", new LineChallenge(new Point(0, 0), new Point(1, 1))),
                new Level(2, "Two", "Draw.", new LineChallenge(new Point(0, 0), new Point(1, 1)))
        ));
    }

    @Test
    void failedResultDoesNotAdvance() {
        manager.submit(new DrawingResult(false, 20, "Retry"));
        assertFalse(manager.advance());
        assertEquals(1, manager.currentLevel().number());
    }

    @Test
    void passedResultAdvances() {
        manager.submit(new DrawingResult(true, 90, "Good"));
        assertTrue(manager.advance());
        assertEquals(2, manager.currentLevel().number());
    }
}
