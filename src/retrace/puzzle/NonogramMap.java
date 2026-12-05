package retrace.puzzle;

import java.util.ArrayList;
import java.util.List;

public final class NonogramMap {
    private final int width;
    private final int height;
    private final boolean[][] solution; // [row][col]
    private final int[][] rowClues;
    private final int[][] colClues;
    private final int filledCount;

    NonogramMap(boolean[][] solution) {
        this.height = solution.length;
        this.width = solution[0].length;
        this.solution = solution;

        this.rowClues = new int[height][];
        for (int r = 0; r < height; r++) {
            rowClues[r] = runs(solution[r]);
        }

        this.colClues = new int[width][];
        for (int c = 0; c < width; c++) {
            boolean[] column = new boolean[height];
            for (int r = 0; r < height; r++) column[r] = solution[r][c];
            colClues[c] = runs(column);
        }

        int count = 0;
        for (boolean[] row : solution) {
            for (boolean cell : row) if (cell) count++;
        }
        this.filledCount = count;
    }

    private static int[] runs(boolean[] line) {
        List<Integer> out = new ArrayList<>();
        int run = 0;
        for (boolean cell : line) {
            if (cell) {
                run++;
            } else if (run > 0) {
                out.add(run);
                run = 0;
            }
        }
        if (run > 0) out.add(run);

        int[] result = new int[out.size()];
        for (int i = 0; i < result.length; i++) result[i] = out.get(i);
        return result;
    }

    public int getWidth() { return width; }

    public int getHeight() { return height; }

    public boolean isFilled(int row, int col) { return solution[row][col]; }

    public int[] getRowClue(int row) { return rowClues[row].clone(); }

    public int[] getColClue(int col) { return colClues[col].clone(); }

    public int getFilledCount() { return filledCount; }
}
