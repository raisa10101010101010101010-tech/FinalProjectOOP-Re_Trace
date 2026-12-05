package retrace.puzzle;

import retrace.minigame.MiniGameType;

/**
 * Immutable set of parameters for one stage, shared by all three minigames.
 * It is the data model that {@link PuzzleFactory} builds for a given tier and
 * that each minigame reads from in its constructor. Only the factory may create
 * one (package-private constructor), so every Puzzle is tier-consistent.
 */
public final class Puzzle {
    private final int tier;

    // Nonogram: a grid of this size with a fixed solution grown from the seed.
    private final int nonogramWidth;
    private final int nonogramHeight;
    private final long nonogramSeed;

    // Snake: food to collect and how many inner obstacles the arena holds.
    private final int snakeTarget;
    private final int snakeObstacles;

    // Minesweeper: board size and mine count.
    private final int mineCols;
    private final int mineRows;
    private final int mines;

    Puzzle(int tier,
           int nonogramWidth, int nonogramHeight, long nonogramSeed,
           int snakeTarget, int snakeObstacles,
           int mineCols, int mineRows, int mines) {
        this.tier = tier;
        this.nonogramWidth = nonogramWidth;
        this.nonogramHeight = nonogramHeight;
        this.nonogramSeed = nonogramSeed;
        this.snakeTarget = snakeTarget;
        this.snakeObstacles = snakeObstacles;
        this.mineCols = mineCols;
        this.mineRows = mineRows;
        this.mines = mines;
    }

    public int getTier() { return tier; }

    public int getNonogramWidth() { return nonogramWidth; }

    public int getNonogramHeight() { return nonogramHeight; }

    public long getNonogramSeed() { return nonogramSeed; }

    public int getSnakeTarget() { return snakeTarget; }

    public int getSnakeObstacles() { return snakeObstacles; }

    public int getMineCols() { return mineCols; }

    public int getMineRows() { return mineRows; }

    public int getMines() { return mines; }

    /** One short line shown on the Game Mode stage menu. */
    public String describe(MiniGameType type) {
        return switch (type) {
            case NONOGRAM -> nonogramWidth + "x" + nonogramHeight;
            case SNAKE -> "Food " + snakeTarget;
            case MINESWEEPER -> mineCols + "x" + mineRows + " / " + mines + " mines";
        };
    }
}
