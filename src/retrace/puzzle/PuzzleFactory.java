package retrace.puzzle;

import java.util.Random;

/**
 * Factory for {@link Puzzle} objects. A tier (0 .. TIERS-1) sets how hard a stage
 * is: higher tiers mean bigger grids, more food, more obstacles, and more mines.
 * The story and the Game Mode both pick a tier, then hand the resulting Puzzle to
 * a minigame.
 */
public final class PuzzleFactory {
    /** Number of difficulty tiers (0-based), used by the story to scale stages. */
    public static final int TIERS = 5;

    private static final int NONOGRAM_BASE = 5;   // 5x5 at tier 0
    private static final int MINE_BASE = 5;       // 5x5 at tier 0
    private static final int SNAKE_FOOD_BASE = 5; // 5 food at tier 0

    private PuzzleFactory() { }

    /** Builds the puzzle for a tier, clamped to the valid range. */
    public static Puzzle create(int tier) {
        int t = Math.max(0, Math.min(TIERS - 1, tier));

        int nonogramSize = NONOGRAM_BASE + t;                 // 5 .. 9
        long nonogramSeed = 0x9E3779B97F4A7C15L * (t + 1);    // fixed picture per tier

        int snakeTarget = SNAKE_FOOD_BASE + t * 2;            // 5, 7, 9, 11, 13
        int snakeObstacles = 3 + t * 2;                       // 3, 5, 7, 9, 11

        int mineSize = MINE_BASE + t;                         // 5 .. 9
        int mines = mineCount(mineSize, t);

        return new Puzzle(t,
                nonogramSize, nonogramSize, nonogramSeed,
                snakeTarget, snakeObstacles,
                mineSize, mineSize, mines);
    }

    /** Builds the nonogram picture for a puzzle (deterministic from its seed). */
    public static NonogramMap createNonogramMap(Puzzle puzzle) {
        boolean[][] solution = generateSolution(
                puzzle.getNonogramHeight(), puzzle.getNonogramWidth(), puzzle.getNonogramSeed());
        return new NonogramMap(solution);
    }

    /**
     * Mine count that scales with the tier but stays well below the board size, so
     * the first-click safe zone always leaves room and the mine placer never spins.
     */
    private static int mineCount(int size, int tier) {
        int cells = size * size;
        int scaled = Math.round(cells * (0.12f + 0.02f * tier));
        int cap = cells / 3;
        return Math.max(1, Math.min(scaled, cap));
    }

    private static boolean[][] generateSolution(int rows, int cols, long seed) {
        Random random = new Random(seed);
        boolean[][] solution = new boolean[rows][cols];
        int filled = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                boolean on = random.nextInt(100) < 55;
                solution[r][c] = on;
                if (on) filled++;
            }
        }
        // A picture needs at least one filled cell (or it is already "solved") and
        // at least one empty cell (or every clue is trivial).
        if (filled == 0) solution[0][0] = true;
        if (filled == rows * cols) solution[rows - 1][cols - 1] = false;
        return solution;
    }
}
