# Chess

Two-player chess in Java Swing. Play it in the browser: https://natewbrooks.github.io/chess/

Supports castling, en passant, promotion to a queen, check, checkmate and stalemate. The side panel shows whose turn it is and every move, with undo, draw, resign and new game.

## Run

Clone into a folder named `chess`, then from the folder above it:

```bash
javac chess/*.java chess/*/*.java
java chess.Client
java chess.RulesTest
```

## Update the web version

The page in `docs/` runs the same Java code through [CheerpJ](https://cheerpj.com). From the folder above, on a clean checkout:

```bash
javac --release 8 -d out chess/*.java chess/*/*.java
mkdir -p out/chess && cp -r chess/icons out/chess/
jar cfe chess/docs/chess.jar chess.Client -C out chess
```
