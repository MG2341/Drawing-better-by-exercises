# Shape Practice

A web drawing game for practicing accurate shapes. The first challenge asks you to draw a straight line between two dots.

The game is a small Spring Boot server that serves a browser-based canvas UI and evaluates strokes with the Java rules in `core/`.

## Requirements

- Java 17 or newer.
- Maven is **not** required: the Maven Wrapper (`mvnw` / `mvnw.cmd`) downloads Maven 3.9.9 on first use.

## Run locally

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
sh mvnw spring-boot:run
```

Then open [http://localhost:8080](http://localhost:8080).

To use a different port, set the `PORT` environment variable before starting, or pass `--server.port=9090`.

## Controls

- Hold the left mouse button (or drag with a finger on touch screens) to draw.
- Press **Enter** or click **Submit** to submit your drawing.
- Press **C** or click **Clear** to clear and retry.
- After a result, click **Continue** / **Retry** (or click the board) to move on or try again.

## Build and deploy

```powershell
.\mvnw.cmd clean package
java -jar target\shape-practice-1.0-SNAPSHOT.jar
```

The packaged jar contains both the server and the static frontend, so it can run on a local server or on any cloud host that runs a Java process. It listens on `PORT` when that environment variable is set (default `8080`).

## Test

```powershell
.\mvnw.cmd test
```

## Project layout

- `src/main/java/com/shapepractice/core/` — pure game rules and geometry (no web dependencies).
- `src/main/java/com/shapepractice/levels/` — level catalog.
- `src/main/java/com/shapepractice/web/` — Spring Boot application and REST controller.
- `src/main/resources/static/` — HTML, CSS, and JavaScript canvas UI.
- `src/test/java/` — JUnit tests for the rules and the web endpoints.

## API

- `GET /api/levels` — returns the level catalog, including the guide line endpoints.
- `POST /api/evaluate` — body `{"levelNumber": 1, "points": [{"x": 180, "y": 320}, ...]}`; returns `{"passed": true, "score": 100, "feedback": "..."}`.

The server is stateless: the browser tracks the current level and the last result, while Java owns the scoring rules.
