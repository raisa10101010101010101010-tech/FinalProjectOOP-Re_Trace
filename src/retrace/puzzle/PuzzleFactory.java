package retrace.puzzle;

public final class PuzzleFactory {
    public static final int TIERS = 5;

    private PuzzleFactory() { }

    public static Puzzle create(int tier) {
        return switch (Math.max(0, Math.min(tier, TIERS - 1))) {
            case 0 -> new NormalPuzzle();
            case 1 -> new MediumPuzzle();
            case 2 -> new HardPuzzle();
            case 3 -> new ExpertPuzzle();
            default -> new MasterPuzzle();
        };
    }

    /** Loads the nonogram map for a puzzle (generated now; load picture files here later). */
    public static NonogramMap createNonogramMap(Puzzle puzzle) {
        return NonogramMap.generate(puzzle.getNonoWidth(), puzzle.getNonoHeight(), puzzle.getNonoDensity());
    }
}