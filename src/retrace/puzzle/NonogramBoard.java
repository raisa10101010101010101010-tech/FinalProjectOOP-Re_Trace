package retrace.puzzle;

public class NonogramBoard {
    public static final int EMPTY = 0, FILLED = 1, MARKED = 2;

    private final NonogramMap map;
    private final int[][] cells;
    private int remaining;

    public NonogramBoard(NonogramMap map) {
        this.map = map;
        this.cells = new int[map.getHeight()][map.getWidth()];
        this.remaining = map.getFilledCount();
    }

    public NonogramMap getMap() { return map; }

    public int get(int r, int c) { return cells[r][c]; }

    public void set(int r, int c, int value) {
        if (cells[r][c] == FILLED) remaining++;
        cells[r][c] = value;
        if (value == FILLED) remaining--;
    }

    /** Solution cells not filled yet; 0 means the puzzle is solved. */
    public int getRemaining() { return remaining; }
}