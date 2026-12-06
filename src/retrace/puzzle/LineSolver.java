package retrace.puzzle;

import java.util.Arrays;

/** Solves a nonogram with line logic only; used to verify that a generated map has one solution. */
final class LineSolver {
    private LineSolver() { }

    static boolean isSolvable(NonogramMap map) {
        int w = map.getWidth(), h = map.getHeight();
        int[][] grid = new int[h][w]; // -1 unknown, 0 empty, 1 filled
        for (int[] row : grid) Arrays.fill(row, -1);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < h; r++) {
                int[] result = solveLine(grid[r], map.getRowClue(r));
                if (result == null) return false;
                if (!Arrays.equals(result, grid[r])) {
                    grid[r] = result;
                    changed = true;
                }
            }
            for (int c = 0; c < w; c++) {
                int[] column = new int[h];
                for (int r = 0; r < h; r++) column[r] = grid[r][c];
                int[] result = solveLine(column, map.getColClue(c));
                if (result == null) return false;
                if (!Arrays.equals(result, column)) {
                    for (int r = 0; r < h; r++) grid[r][c] = result[r];
                    changed = true;
                }
            }
        }
        for (int[] row : grid) {
            for (int v : row) if (v < 0) return false;
        }
        return true;
    }

    /** Intersection of every arrangement that fits the clue and the known cells; null if none fits. */
    private static int[] solveLine(int[] known, int[] clue) {
        int n = known.length;
        boolean[] canFill = new boolean[n];
        boolean[] canEmpty = new boolean[n];
        if (!place(known, clue, 0, 0, new boolean[n], canFill, canEmpty)) return null;
        int[] result = new int[n];
        for (int i = 0; i < n; i++) result[i] = canFill[i] && canEmpty[i] ? -1 : canFill[i] ? 1 : 0;
        return result;
    }

    private static boolean place(int[] known, int[] clue, int block, int pos,
                                 boolean[] cur, boolean[] canFill, boolean[] canEmpty) {
        int n = known.length;
        if (block == clue.length) {
            for (int i = pos; i < n; i++) if (known[i] == 1) return false;
            for (int i = 0; i < n; i++) {
                if (cur[i]) canFill[i] = true;
                else canEmpty[i] = true;
            }
            return true;
        }
        int len = clue[block];
        int needed = -1;
        for (int b = block; b < clue.length; b++) needed += clue[b] + 1;
        boolean found = false;
        for (int start = pos; start + needed <= n; start++) {
            boolean ok = true;
            for (int i = start; i < start + len; i++) {
                if (known[i] == 0) { ok = false; break; }
            }
            int after = start + len;
            if (ok && after < n && known[after] == 1) ok = false;
            if (ok) {
                for (int i = start; i < after; i++) cur[i] = true;
                if (place(known, clue, block + 1, after + 1, cur, canFill, canEmpty)) found = true;
                for (int i = start; i < after; i++) cur[i] = false;
            }
            if (known[start] == 1) break; // a filled cell cannot be skipped
        }
        return found;
    }
}