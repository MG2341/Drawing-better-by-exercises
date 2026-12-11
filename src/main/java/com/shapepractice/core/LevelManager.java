package com.shapepractice.core;

import java.util.List;

public final class LevelManager {
    private final List<Level> levels;
    private final GameState state = new GameState();

    public LevelManager(List<Level> levels) {
        if (levels.isEmpty()) {
            throw new IllegalArgumentException("At least one level is required.");
        }
        this.levels = List.copyOf(levels);
    }

    public Level currentLevel() {
        return levels.get(state.currentLevelIndex());
    }

    public boolean isComplete() {
        DrawingResult result = state.lastResult();
        return state.currentLevelIndex() >= levels.size() - 1 && result != null && result.passed();
    }

    public void submit(DrawingResult result) {
        state.setLastResult(result);
    }

    public boolean advance() {
        DrawingResult result = state.lastResult();
        if (result == null || !result.passed() || state.currentLevelIndex() >= levels.size() - 1) {
            return false;
        }
        state.setCurrentLevelIndex(state.currentLevelIndex() + 1);
        state.setLastResult(null);
        return true;
    }

    public void retry() {
        state.setLastResult(null);
    }

    public GameState state() {
        return state;
    }
}
