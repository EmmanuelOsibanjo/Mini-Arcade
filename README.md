# Java Games

Four classic arcade games written in Java using only Swing and AWT. There are no external libraries, build tools or assets, so the whole project compiles with a single `javac` command.

| Game | Class | Players |
|---|---|---|
| Space Invaders | `SPACE_INVADERS` (launched via `PlaySpaceInvaders`) | 1 |
| Snake | `SNAKE` | 1 |
| Pong | `PONG` | 2 |
| Minesweeper | `MINESWEEPER` | 1 |

## Requirements

- JDK 8 or newer (the code uses lambdas)
- A desktop environment, since the games open Swing windows

## Build and run

From the project root:

```bash
javac -d out Games/*.java
```

Then run any game:

```bash
java -cp out Games.PlaySpaceInvaders
java -cp out Games.SNAKE
java -cp out Games.PONG
java -cp out Games.MINESWEEPER
```

All classes are in the `Games` package, so keep the source files in a folder named `Games`. In an IDE such as IntelliJ, open the project and run the `main` method of the game you want.

## Controls

| Game | Controls |
|---|---|
| Space Invaders | Left/Right arrows to move, hold Space to fire |
| Snake | Arrow keys or WASD to steer, R to restart after game over |
| Pong | Left player: W/S. Right player: Up/Down arrows. P pauses, O resumes, R resets the scores |
| Minesweeper | Left click to reveal. Right click, or hover and press Space, to flag |

## How each game works

### Space Invaders

The game is driven by a `javax.swing.Timer` firing every 16 ms (about 60 updates per second). Each tick, `actionPerformed` updates the game state and `paintComponent` redraws it.

- **Entities** are inner classes: `Ship`, `Alien`, `Bullet`, `AlienBullet` and `PowerUp`. Each has its own `update`, `draw` and `getBounds` methods, and collisions use `Rectangle.intersects`.
- **Alien sprites** are 8x8 grids of strings (such as `"..XX..XX"`), drawn pixel by pixel. Adding a new alien type means adding another grid and colour.
- **Alien fire** is aimed: each bullet gets a velocity vector pointing at the ship's position at the moment it is fired, rather than tracking the ship afterwards.
- **Waves and timeout:** waves are timed (starting at 20 seconds, with the interval reduced as the game progresses). Each wave increases alien speed by 5%, capped at 3x. If aliens remain when the timer expires, the game ends with a **TIME OUT** message. If an alien bullet destroys the ship, the game displays **SHIP DESTROYED** instead. The game-over screen also shows the final score, the wave reached and a Restart button. Reaching wave 20 wins.
- **Power-ups** can drop from destroyed aliens (15% chance, at most 3 per wave, with some guaranteed drops). Types are rapid fire, shield, double points, slow aliens and clear screen. Timed effects store an end timestamp and are checked each tick. The **Slow Aliens** power-up temporarily reduces alien movement speed and alien-bullet speed.
- You have one life.

### Snake

- A 15x15 grid of 40 px tiles, updated every 300 ms.
- The snake is a `List<Point>`: each move adds a new head, and the tail is removed unless food was eaten.
- Reversing direction directly into the snake's body is blocked.
- Every 10 points adds another food item on the board, up to 10 at once.
- Reaching a score of 225 (every tile on the grid) wins the game.

### Pong

- A fixed 1020x600 window, updated every 10 ms.
- Paddle input uses key-state flags set on press and cleared on release, which gives smooth movement instead of relying on key repeat.
- The ball position uses `double`s for smooth motion. Each paddle or wall bounce multiplies the speed by 1.1, capped at 10.
- The ball is drawn squashed or stretched on impact, then eases back to a circle.
- A point is scored when the ball leaves the left or right edge, and the ball then respawns in the centre.

### Minesweeper

- A 25x25 board with 50 bombs, built as a `GridLayout` of `Square` panels. Each `Square` handles its own mouse input.
- Bombs are placed randomly, then every square's neighbouring-bomb count is calculated once.
- Revealing a square with no neighbouring bombs recursively reveals its neighbours (flood fill).
- The game is won when the number of revealed safe squares equals the total number of safe squares. A dialog offers Restart or Close at the end of each game.

## Project structure

```text
.
├── Games/
│   ├── SPACE_INVADERS.java
│   ├── PlaySpaceInvaders.java   # main method for Space Invaders
│   ├── SNAKE.java
│   ├── PONG.java
│   └── MINESWEEPER.java
└── README.md
```

## Customising

Most gameplay values are plain fields or constants at the top of each class, so they are easy to tweak:

- **Space Invaders:** `waveInterval`, `alienSpeedMultiplier`, `powerUpDropChance`, `maxPowerUpsPerWave`, `lives`
- **Snake:** `GRID_SIZE`, `TILE_SIZE` and the timer delay
- **Pong:** paddle size and speed, and the ball's starting speed
- **Minesweeper:** `grid` and `BOMBS`

Snake and Minesweeper adapt to their size constants. Pong uses hardcoded window and paddle positions, so resizing it means updating those values together.

## Author

Emmanuel Osibanjo ([EmmanuelOsibanjo](https://github.com/EmmanuelOsibanjo))
