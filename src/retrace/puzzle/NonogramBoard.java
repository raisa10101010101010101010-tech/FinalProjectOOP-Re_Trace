package retrace.puzzle;

public final class NonogramBoard {
    public static final int EMPTY = 0;
    public static final int FILLED = 1;
    public static final int MARKED = 2;

    private final int width;
    private final int height;
    private final int[][] cells;
    private final int target;
    private int filled;

    public NonogramBoard(NonogramMap map) {
        this.height = map.getHeight();
        this.width = map.getWidth();
        this.cells = new int[height][width];
        this.target = map.getFilledCount();
    }

    public int get(int row, int col) { return cells[row][col]; }

    public void set(int row, int col, int value) {
        int previous = cells[row][col];
        if (previous == value) return;
        if (previous == FILLED) filled--;
        if (value == FILLED) filled++;
        cells[row][col] = value;
    }

    public int getRemaining() { return target - filled; }

    public int getWidth() { return width; }

    public int getHeight() { return height; }
}
