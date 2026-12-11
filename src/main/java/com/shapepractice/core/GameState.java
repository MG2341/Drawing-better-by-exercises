package com.shapepractice.core;

public final class GameState {
    private int currentLevelIndex;
    private DrawingResult lastResult;

    public int currentLevelIndex() {
        return currentLevelIndex;
    }

    public DrawingResult lastResult() {
        return lastResult;
    }

    void setCurrentLevelIndex(int currentLevelIndex) {
        this.currentLevelIndex = currentLevelIndex;
    }

    void setLastResult(DrawingResult lastResult) {
        this.lastResult = lastResult;
    }
}
