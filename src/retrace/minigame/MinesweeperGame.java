package retrace.minigame;

import retrace.asset.SpriteId;
import retrace.core.*;
import retrace.puzzle.Puzzle;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

public class MinesweeperGame extends MiniGame {
    private static final int HIDDEN = 0, REVEALED = 1, FLAGGED = 2, EXPLODED = 3;
    private static final Color[] NUMBER_COLORS = {
            Color.BLACK, new Color(30, 60, 220), new Color(20, 140, 30), new Color(220, 40, 40),
            new Color(20, 20, 140), new Color(140, 40, 20), new Color(20, 140, 140), Color.BLACK, Color.GRAY
    };

    private final int cols, rows, mines;
    private final boolean[][] mine;
    private final int[][] adjacent;
    private final int[][] state;
    private final Random random = new Random();
    private boolean minesPlaced;
    private int cursorRow, cursorCol, revealedSafe, flags;

    public MinesweeperGame(GameContext ctx, Puzzle puzzle, Difficulty difficulty) {
        super(ctx, MiniGameType.MINESWEEPER, difficulty);
        cols = puzzle.getMineCols();
        rows = puzzle.getMineRows();
        mines = puzzle.getMines();
        mine = new boolean[rows][cols];
        adjacent = new int[rows][cols];
        state = new int[rows][cols];
    }

    private boolean inBounds(int r, int c) { return r >= 0 && c >= 0 && r < rows && c < cols; }

    private void placeMines(int safeRow, int safeCol) {
        int placed = 0;
        while (placed < mines) {
            int r = random.nextInt(rows), c = random.nextInt(cols);
            boolean nearSafe = Math.abs(r - safeRow) <= 1 && Math.abs(c - safeCol) <= 1;
            if (mine[r][c] || nearSafe) continue;
            mine[r][c] = true;
            placed++;
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int count = 0;
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int rr = r + dr, cc = c + dc;
                        if ((dr != 0 || dc != 0) && inBounds(rr, cc) && mine[rr][cc]) count++;
                    }
                }
                adjacent[r][c] = count;
            }
        }
        minesPlaced = true;
    }

    @Override
    protected void onKeyPressed(int key) {
        switch (key) {
            case KeyEvent.VK_UP -> cursorRow = Math.max(0, cursorRow - 1);
            case KeyEvent.VK_DOWN -> cursorRow = Math.min(rows - 1, cursorRow + 1);
            case KeyEvent.VK_LEFT -> cursorCol = Math.max(0, cursorCol - 1);
            case KeyEvent.VK_RIGHT -> cursorCol = Math.min(cols - 1, cursorCol + 1);
            case KeyEvent.VK_SPACE -> reveal(cursorRow, cursorCol);
            case KeyEvent.VK_SHIFT -> toggleFlag(cursorRow, cursorCol);
            default -> { }
        }
    }

    private void toggleFlag(int r, int c) {
        if (state[r][c] == HIDDEN) {
            state[r][c] = FLAGGED;
            flags++;
        } else if (state[r][c] == FLAGGED) {
            state[r][c] = HIDDEN;
            flags--;
        } else {
            return;
        }
        publish(PlayerInput.Action.FLAG, r, c, true);
    }

    private void reveal(int r, int c) {
        if (state[r][c] != HIDDEN) return;
        if (!minesPlaced) placeMines(r, c);
        if (mine[r][c]) {
            state[r][c] = EXPLODED;
            publish(PlayerInput.Action.REVEAL, r, c, false);
            registerError();
            return;
        }
        publish(PlayerInput.Action.REVEAL, r, c, true);
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{r, c});
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            if (state[p[0]][p[1]] != HIDDEN) continue;
            state[p[0]][p[1]] = REVEALED;
            revealedSafe++;
            if (adjacent[p[0]][p[1]] == 0) {
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int rr = p[0] + dr, cc = p[1] + dc;
                        if (inBounds(rr, cc) && state[rr][cc] == HIDDEN) queue.add(new int[]{rr, cc});
                    }
                }
            }
        }
        if (revealedSafe == rows * cols - mines) win();
    }

    @Override
    protected int computeScore() {
        return Math.max(100, cols * rows * 15 - getErrors() * 150 - (int) getElapsed() * 2);
    }

    @Override
    public String getStatus() { return "Mines: " + mines + "  Flags: " + flags; }

    @Override
    public String getControlsHint() { return "Arrows: move | SPACE: reveal | SHIFT: flag"; }

    @Override
    public void render(Graphics2D g, int x, int y, int w, int h) {
        int cell = Math.min(56, Math.min(w / cols, h / rows));
        int gx = x + (w - cell * cols) / 2;
        int gy = y + (h - cell * rows) / 2;
        var assets = ctx.getAssets();
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, cell * 3 / 5));
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int px = gx + c * cell + 1, py = gy + r * cell + 1, size = cell - 2;
                switch (state[r][c]) {
                    case HIDDEN -> assets.draw(g, SpriteId.MS_HIDDEN, px, py, size, size);
                    case FLAGGED -> assets.draw(g, SpriteId.MS_FLAG, px, py, size, size);
                    case EXPLODED -> assets.draw(g, SpriteId.MS_MINE, px, py, size, size);
                    default -> {
                        assets.draw(g, SpriteId.MS_REVEALED, px, py, size, size);
                        if (adjacent[r][c] > 0) {
                            g.setColor(NUMBER_COLORS[adjacent[r][c]]);
                            GFX.centerText(g, String.valueOf(adjacent[r][c]), px, py, size, size);
                        }
                    }
                }
            }
        }
        assets.draw(g, SpriteId.CURSOR, gx + cursorCol * cell, gy + cursorRow * cell, cell, cell);
    }
}