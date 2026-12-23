package com.shapepractice.web;

import com.shapepractice.core.DrawingResult;
import com.shapepractice.core.Level;
import com.shapepractice.core.LineChallenge;
import com.shapepractice.core.Point;
import com.shapepractice.levels.LevelCatalog;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class GameController {
    private final Map<Integer, Level> levels;
    private final List<LevelResponse> levelResponses;

    public GameController() {
        List<Level> catalog = LevelCatalog.levels();
        this.levels = catalog.stream()
                .collect(Collectors.toUnmodifiableMap(Level::number, Function.identity()));
        this.levelResponses = catalog.stream().map(GameController::toResponse).toList();
    }

    @GetMapping("/levels")
    public List<LevelResponse> levels() {
        return levelResponses;
    }

    @PostMapping("/evaluate")
    public DrawingResult evaluate(@RequestBody EvaluateRequest request) {
        Level level = levels.get(request.levelNumber());
        if (level == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown level: " + request.levelNumber());
        }
        List<Point> points = request.points() == null ? List.of() : request.points();
        if (points.stream().anyMatch(point -> point == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Points must not contain null.");
        }
        return level.challenge().evaluate(points);
    }

    private static LevelResponse toResponse(Level level) {
        if (level.challenge() instanceof LineChallenge line) {
            return new LevelResponse(
                    level.number(),
                    level.title(),
                    level.instruction(),
                    "line",
                    line.start(),
                    line.end()
            );
        }
        throw new IllegalStateException("Unsupported challenge type on level " + level.number());
    }
}
