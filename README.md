# Dijkstra Demo (Swing)

A simple step-by-step visualization of Dijkstra's algorithm.

## Structure

- `src/DijkstraApp.java`: App entry point / window wiring.
- `src/DijkstraDemo.java`: Reusable UI component (`JPanel`).
- `src/DijkstraModel.java`: Data structures + algorithm state. No Swing dependencies.
- `src/GraphLayout.java`: Computes vertex positions (layout).
- `src/GraphRenderer.java`: Paint-only helper (edges/nodes/labels).

This separation makes it easier to change the UI without touching the algorithm logic.

## Run (from source)

Compile:

```powershell
javac -encoding UTF-8 -d out src\*.java
```

Run:

```powershell
java -cp out DijkstraApp
```

## Build a portable EXE (no installer)

This repo includes `build.ps1`, which uses `jpackage` to create a portable folder that contains an `.exe` plus a bundled runtime.

Requirements:
- JDK 14+ (needs `jpackage`)

Build:

```powershell
./build.ps1
```

Output:
- `dist/portable/DijkstraDemo/`
- Run with: `dist/portable/DijkstraDemo/DijkstraDemo.exe`

Distribute:
- Zip the whole `dist/portable/DijkstraDemo` folder and send it.
