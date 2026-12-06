package retrace.puzzle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NonogramMap {
    private final int width, height;
    private final boolean[][] solution;
    private final int[][] rowClues, colClues;
    private int filled;

    public NonogramMap(boolean[][] solution) {
        this.solution = solution;
        this.height = solution.length;
        this.width = solution[0].length;
        rowClues = new int[height][];
        colClues = new int[width][];
        for (int r = 0; r < height; r++) {
            rowClues[r] = clueOf(solution[r]);
            for (boolean b : solution[r]) if (b) filled++;
        }
        for (int c = 0; c < width; c++) {
            boolean[] column = new boolean[height];
            for (int r = 0; r < height; r++) column[r] = solution[r][c];
            colClues[c] = clueOf(column);
        }
    }

    public static NonogramMap generate(int width, int height, double density) {
        Random rnd = new Random();
        NonogramMap map = null;
        for (int attempt = 0; attempt < 4000; attempt++) {
            double d = Math.min(0.85, density + (attempt / 300) * 0.03);
            boolean[][] cells = new boolean[height][width];
            for (int r = 0; r < height; r++) {
                for (int c = 0; c < width; c++) cells[r][c] = rnd.nextDouble() < d;
            }
            map = new NonogramMap(cells);
            if (LineSolver.isSolvable(map)) break;
        }
        return map;
    }

    private static int[] clueOf(boolean[] line) {
        List<Integer> runs = new ArrayList<>();
        int run = 0;
        for (boolean b : line) {
            if (b) {
                run++;
            } else if (run > 0) {
                runs.add(run);
                run = 0;
            }
        }
        if (run > 0) runs.add(run);
        return runs.stream().mapToInt(Integer::intValue).toArray(); // empty array = blank line
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isFilled(int r, int c) { return solution[r][c]; }
    public int[] getRowClue(int r) { return rowClues[r]; }
    public int[] getColClue(int c) { return colClues[c]; }
    public int getFilledCount() { return filled; }
}