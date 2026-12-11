package com.shapepractice.core;

public record Level(
        int number,
        String title,
        String instruction,
        Challenge challenge
) {
}
