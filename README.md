# Curling End Score Judge

A minimal single-file Java Swing application that simulates curling end scoring.

## Features

- **Custom drawn curling house** — four concentric coloured rings painted on a `JPanel`.
- **2 Red + 2 Yellow draggable stones** — click and drag any stone onto the house.
- **Calculate Score button** — applies standard curling end-scoring rules:
  - Only stones inside (or touching) the outer ring (house) count.
  - The team whose stone is closest to the tee scores.
  - That team scores 1 point per stone that is closer to the tee than any opposing stone.
- **Result label** — shows which team scores and how many points.

## Requirements

| Tool | Version |
|------|---------|
| JDK  | 16 +    |

> The `record` feature used internally requires Java 16+.

## Build & Run

```bash
# Compile
javac CurlingEndScoreJudge.java

# Run
java CurlingEndScoreJudge
```

## How to Play

1. Drag the coloured stones onto the target house.
2. Click **Calculate Score**.
3. Read the result in the label at the bottom of the window.

## Scoring Rules (Standard Curling)

- Only stones **inside the house** (outer circle) score.
- The team with the **closest stone to the centre** wins the end.
- That team earns **1 point for every stone** that is closer to the centre than the **nearest opponent stone**.
- The opposing team always scores **0** for that end.

## File Structure

```
CurlingEndScoreJudge.java   ← single runnable source file
README.md
```
