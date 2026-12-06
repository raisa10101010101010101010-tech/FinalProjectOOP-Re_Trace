package retrace.minigame;

import retrace.core.Difficulty;
import retrace.core.GameContext;
import retrace.puzzle.Puzzle;

public enum MiniGameType {
    NONOGRAM("Nonogram"),
    SNAKE("Snake"),
    MINESWEEPER("Minesweeper");

    private final String label;

    MiniGameType(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    public String getKey() { return name().toLowerCase(); }

    public MiniGameStrategy createStrategy(GameContext ctx, Puzzle puzzle, Difficulty difficulty) {
        return switch (this) {
            case NONOGRAM -> new NonogramGame(ctx, puzzle, difficulty);
            case SNAKE -> new SnakeGame(ctx, puzzle, difficulty);
            case MINESWEEPER -> new MinesweeperGame(ctx, puzzle, difficulty);
        };
    }
}