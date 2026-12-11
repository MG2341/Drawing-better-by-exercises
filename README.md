# Shape Practice

A small Java desktop drawing game for practicing accurate shapes. The first challenge asks you to draw a straight line between two dots.

## Setup

Java 17 or newer and Maven are required.

```powershell
mvn test
```

If Maven is not installed, the game can be compiled and run directly with the JDK:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -d out (Get-ChildItem -Path src\main\java -Recurse -Filter *.java).FullName
java -cp out com.shapepractice.desktop.Game
```

## Run

```powershell
mvn compile exec:java -Dexec.mainClass=com.shapepractice.desktop.Game
```

## Controls

- Hold the left mouse button and drag to draw.
- Press **Enter** to submit your drawing.
- Press **C** to clear and retry.
- Press **Escape** to quit.

## Test

The core rules use only the Java standard library and can be tested without opening a window:

```powershell
mvn test
```

The project keeps drawing rules in `src/main/java/com/shapepractice/core/` separate from Swing rendering so a future web client can reuse the game logic.
