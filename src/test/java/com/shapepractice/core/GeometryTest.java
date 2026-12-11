package com.shapepractice.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeometryTest {
    @Test
    void pointOnSegmentHasZeroDistance() {
        assertEquals(0, Geometry.distanceToSegment(new Point(5, 0), new Point(0, 0), new Point(10, 0)));
    }

    @Test
    void straightStrokeIsAccurate() {
        double accuracy = Geometry.lineAccuracy(
                List.of(new Point(0, 0), new Point(5, 0), new Point(10, 0)),
                new Point(0, 0),
                new Point(10, 0),
                2
        );
        assertEquals(1, accuracy);
    }

    @Test
    void curvedStrokeLosesAccuracy() {
        double accuracy = Geometry.lineAccuracy(
                List.of(new Point(0, 0), new Point(5, 4), new Point(10, 0)),
                new Point(0, 0),
                new Point(10, 0),
                5
        );
        assertTrue(accuracy < 1);
    }
}
