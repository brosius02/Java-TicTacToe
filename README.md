# Java-TicTacToe

A classic Tic-Tac-Toe game originally written as a console application in 2019, now with a modern Swing GUI branch.

## Modern GUI (branch: `modern-gui`)

- Clean 3×3 button grid
- Unbeatable minimax AI (with alpha-beta pruning)
- Status messages and restart button
- Simple, responsive Swing interface

### Run the GUI

```bash
# From the project root (after cloning and checking out modern-gui)
javac -d out src/Main.java src/Games/TicTacToeGUI.java
java -cp out Main
```

Or open in IntelliJ / any IDE and run `Main` or `TicTacToeGUI`.

## Original Console Version

The original console-based game with ASCII art remains on the `master` branch.

## Authors

* **John Brosius** (original) + modern GUI improvements

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE)
