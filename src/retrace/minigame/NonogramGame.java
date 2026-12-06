package retrace.minigame;

import retrace.asset.SpriteId;
import retrace.command.*;
import retrace.core.*;
import retrace.puzzle.*;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class NonogramGame extends MiniGame {
    private final NonogramMap map;
    private final NonogramBoard board;
    private final CommandHistory history = new CommandHistory();
    private int cursorRow, cursorCol;

    public NonogramGame(GameContext ctx, Puzzle puzzle, Difficulty difficulty) {
        super(ctx, MiniGameType.NONOGRAM, difficulty);
        map = PuzzleFactory.createNonogramMap(puzzle);
        board = new NonogramBoard(map);
    }

    @Override
    protected void onKeyPressed(int key) {
        switch (key) {
            case KeyEvent.VK_UP -> cursorRow = Math.max(0, cursorRow - 1);
            case KeyEvent.VK_DOWN -> cursorRow = Math.min(map.getHeight() - 1, cursorRow + 1);
            case KeyEvent.VK_LEFT -> cursorCol = Math.max(0, cursorCol - 1);
            case KeyEvent.VK_RIGHT -> cursorCol = Math.min(map.getWidth() - 1, cursorCol + 1);
            case KeyEvent.VK_SPACE -> fill();
            case KeyEvent.VK_SHIFT -> markOrErase();
            case KeyEvent.VK_Z -> history.undo();
            default -> { }
        }
    }

    private void fill() {
        if (board.get(cursorRow, cursorCol) == NonogramBoard.FILLED) return;
        if (map.isFilled(cursorRow, cursorCol)) {
            history.run(new FillBoxCommand(board, cursorRow, cursorCol));
            publish(PlayerInput.Action.FILL, cursorRow, cursorCol, true);
            if (board.getRemaining() == 0) win();
        } else {
            history.run(new MarkBoxCommand(board, cursorRow, cursorCol)); // wrong guess is auto-marked
            publish(PlayerInput.Action.FILL, cursorRow, cursorCol, false);
            registerError();
        }
    }

    private void markOrErase() {
        int state = board.get(cursorRow, cursorCol);
        if (state == NonogramBoard.FILLED) return;
        if (state == NonogramBoard.MARKED) {
            history.run(new EraseCommand(board, cursorRow, cursorCol));
            publish(PlayerInput.Action.ERASE, cursorRow, cursorCol, true);
        } else if (map.isFilled(cursorRow, cursorCol)) {
            publish(PlayerInput.Action.MARK, cursorRow, cursorCol, false);
            registerError();
        } else {
            history.run(new MarkBoxCommand(board, cursorRow, cursorCol));
            publish(PlayerInput.Action.MARK, cursorRow, cursorCol, true);
        }
    }

    @Override
    protected int computeScore() {
        return Math.max(100, map.getWidth() * map.getHeight() * 20 - getErrors() * 150 - (int) getElapsed());
    }

    @Override
    public String getStatus() { return "Boxes left: " + board.getRemaining(); }

    @Override
    public String getControlsHint() { return "Arrows: move | SPACE: fill | SHIFT: mark/erase | Z: undo"; }

    private int maxClue(boolean rowAxis) {
        int count = rowAxis ? map.getHeight() : map.getWidth();
        int max = 1;
        for (int i = 0; i < count; i++) {
            max = Math.max(max, (rowAxis ? map.getRowClue(i) : map.getColClue(i)).length);
        }
        return max;
    }

    private static int[] shown(int[] clue) {
        return clue.length == 0 ? new int[]{0} : clue;
    }

    @Override
    public void render(Graphics2D g, int x, int y, int w, int h) {
        int cols = map.getWidth(), rows = map.getHeight();
        int rowSlots = maxClue(true), colSlots = maxClue(false);
        int cell = Math.min(56, Math.min(w / (cols + rowSlots), h / (rows + colSlots)));
        int gx = x + (w - (cols + rowSlots) * cell) / 2 + rowSlots * cell;
        int gy = y + (h - (rows + colSlots) * cell) / 2 + colSlots * cell;

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, cell / 2));
        g.setColor(Config.TEXT);
        for (int r = 0; r < rows; r++) {
            int[] clue = shown(map.getRowClue(r));
            for (int i = 0; i < clue.length; i++) {
                GFX.centerText(g, String.valueOf(clue[i]), gx - (clue.length - i) * cell, gy + r * cell, cell, cell);
            }
        }
        for (int c = 0; c < cols; c++) {
            int[] clue = shown(map.getColClue(c));
            for (int i = 0; i < clue.length; i++) {
                GFX.centerText(g, String.valueOf(clue[i]), gx + c * cell, gy - (clue.length - i) * cell, cell, cell);
            }
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                SpriteId id = switch (board.get(r, c)) {
                    case NonogramBoard.FILLED -> SpriteId.NONOGRAM_FILLED;
                    case NonogramBoard.MARKED -> SpriteId.NONOGRAM_MARK;
                    default -> SpriteId.NONOGRAM_EMPTY;
                };
                ctx.getAssets().draw(g, id, gx + c * cell + 1, gy + r * cell + 1, cell - 2, cell - 2);
            }
        }
        ctx.getAssets().draw(g, SpriteId.CURSOR, gx + cursorCol * cell, gy + cursorRow * cell, cell, cell);
    }
}