package retrace.puzzle;

import retrace.minigame.MiniGameType;

/** Blueprint of a stage map. Subclasses are difficulty tiers created by PuzzleFactory. */
public abstract class Puzzle {
    private final String name;
    private final int nonoWidth, nonoHeight;
    private final double nonoDensity;
    private final int mineCols, mineRows, mines;
    private final int snakeTarget, snakeObstacles;
    private final double snakeSpeedBonus;

    protected Puzzle(String name, int nonoWidth, int nonoHeight, double nonoDensity,
                     int mineCols, int mineRows, int mines,
                     int snakeTarget, int snakeObstacles, double snakeSpeedBonus) {
        this.name = name;
        this.nonoWidth = nonoWidth;
        this.nonoHeight = nonoHeight;
        this.nonoDensity = nonoDensity;
        this.mineCols = mineCols;
        this.mineRows = mineRows;
        this.mines = mines;
        this.snakeTarget = snakeTarget;
        this.snakeObstacles = snakeObstacles;
        this.snakeSpeedBonus = snakeSpeedBonus;
    }

    public String getName() { return name; }
    public int getNonoWidth() { return nonoWidth; }
    public int getNonoHeight() { return nonoHeight; }
    public double getNonoDensity() { return nonoDensity; }
    public int getMineCols() { return mineCols; }
    public int getMineRows() { return mineRows; }
    public int getMines() { return mines; }
    public int getSnakeTarget() { return snakeTarget; }
    public int getSnakeObstacles() { return snakeObstacles; }
    public double getSnakeSpeedBonus() { return snakeSpeedBonus; }

    /** Short description shown in the Game Mode stage list. */
    public String describe(MiniGameType type) {
        return switch (type) {
            case NONOGRAM -> nonoWidth + "x" + nonoHeight;
            case SNAKE -> snakeTarget + " pts, " + snakeObstacles + " walls";
            case MINESWEEPER -> mineCols + "x" + mineRows + ", " + mines + " mines";
        };
    }
}