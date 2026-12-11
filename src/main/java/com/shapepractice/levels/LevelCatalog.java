package com.shapepractice.levels;

import com.shapepractice.core.Level;
import com.shapepractice.core.LineChallenge;
import com.shapepractice.core.Point;

import java.util.List;

public final class LevelCatalog {
    private LevelCatalog() {
    }

    public static List<Level> levels() {
        return List.of(new Level(
                1,
                "Straight Line",
                "Draw a straight line from the green dot to the blue dot.",
                new LineChallenge(
                        new Point(180.0, 320.0),
                        new Point(780.0, 320.0)
                )
        ),
        new Level(
                2,
                "2 Straight Lines",
                "Draw a straight line from the green dot to the blue dot.",
                new LineChallenge(
                        new Point(180.0, 320.0),
                        new Point(780.0, 320.0)
                )
        ));
    }
}
