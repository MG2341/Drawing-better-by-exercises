package com.shapepractice.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LevelTest {
    @Test
    void storesMetadataAndGenericChallenge() {
        Challenge challenge = points -> new DrawingResult(true, 100, "Complete");
        Level level = new Level(3, "Custom", "Complete the challenge.", challenge);

        assertEquals(3, level.number());
        assertEquals("Custom", level.title());
        assertEquals("Complete the challenge.", level.instruction());
        assertSame(challenge, level.challenge());
        assertEquals(100, level.challenge().evaluate(List.of()).score());
    }
}
