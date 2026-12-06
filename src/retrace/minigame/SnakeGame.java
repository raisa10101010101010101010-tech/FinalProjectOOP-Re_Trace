package retrace.minigame;

import retrace.asset.SpriteId;
import retrace.core.Config;
import retrace.core.Difficulty;
import retrace.core.GFX;
import retrace.core.GameContext;
import retrace.puzzle.Puzzle;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

public class SnakeGame extends MiniGame {
    private static final int COLS = 20;
    private static final int ROWS = 14;
    private static final double FAST_FACTOR = 0.45; // SHIFT ditahan: interval langkah dikali ini

    private final Deque<int[]> snake = new ArrayDeque<>();
    private final boolean[][] obstacle = new boolean[COLS][ROWS];
    private final Random random = new Random();
    private final int target;
    private int dx, dy, nextDx, nextDy;
    private int[] food;
    private int eaten;
    private double timer;
    private double ready;
    private boolean paused;

    public SnakeGame(GameContext ctx, Puzzle puzzle, Difficulty difficulty) {
        super(ctx, MiniGameType.SNAKE, difficulty);
        target = puzzle.getSnakeTarget() + difficulty.getSnakeExtraTarget();
        placeObstacles(puzzle.getSnakeObstacles());
        respawn();
        spawnFood();
    }

    /**
     * Rintangan hanya di bagian dalam arena, tidak saling bersentuhan (termasuk diagonal), dan tidak di
     * jalur awal ular. Dengan begitu tidak ada petak yang terkurung dan makanan selalu bisa dijangkau.
     */
    private void placeObstacles(int count) {
        int cy = ROWS / 2;
        int placed = 0, guard = 0;
        while (placed < count && guard++ < 1000) {
            int x = 1 + random.nextInt(COLS - 2);
            int y = 1 + random.nextInt(ROWS - 2);
            if (Math.abs(y - cy) <= 1 || touchesObstacle(x, y)) continue;
            obstacle[x][y] = true;
            placed++;
        }
    }

    private boolean touchesObstacle(int x, int y) {
        for (int ox = Math.max(0, x - 1); ox <= Math.min(COLS - 1, x + 1); ox++) {
            for (int oy = Math.max(0, y - 1); oy <= Math.min(ROWS - 1, y + 1); oy++) {
                if (obstacle[ox][oy]) return true;
            }
        }
        return false;
    }

    private void respawn() {
        snake.clear();
        int cx = COLS / 2;
        int cy = ROWS / 2;
        for (int i = 0; i < 3; i++) snake.addLast(new int[]{cx - i, cy});
        dx = nextDx = 1;
        dy = nextDy = 0;
        timer = 0;
        ready = 1.0;
        if (food != null && isOnSnake(food[0], food[1])) spawnFood();
    }

    private void spawnFood() {
        int fx;
        int fy;
        do {
            fx = random.nextInt(COLS);
            fy = random.nextInt(ROWS);
        } while (isOnSnake(fx, fy) || obstacle[fx][fy]);
        food = new int[]{fx, fy};
    }

    private boolean isOnSnake(int x, int y) {
        for (int[] s : snake) {
            if (s[0] == x && s[1] == y) return true;
        }
        return false;
    }

    /** Kecepatan (petak/detik) naik seiring waktu bermain sampai batas puncak sesuai Difficulty. */
    private double currentSpeed() {
        Difficulty d = getDifficulty();
        return Math.min(d.getSnakePeakSpeed(), d.getSnakeStartSpeed() + d.getSnakeAcceleration() * getElapsed());
    }

    @Override
    protected boolean isClockRunning() { return !paused; }

    @Override
    protected void onUpdate(double dt) {
        if (paused) return;
        if (ready > 0) {
            ready -= dt;
            return;
        }
        timer += dt;
        double interval = 1.0 / currentSpeed();
        if (ctx.getInput().isDown(KeyEvent.VK_SHIFT)) interval *= FAST_FACTOR;
        while (timer >= interval && ready <= 0 && getState() == State.PLAYING) {
            timer -= interval;
            step();
        }
    }

    private void step() {
        dx = nextDx;
        dy = nextDy;
        int[] head = snake.peekFirst();
        int nx = head[0] + dx;
        int ny = head[1] + dy;
        boolean eat = nx == food[0] && ny == food[1];
        boolean crash = nx < 0 || ny < 0 || nx >= COLS || ny >= ROWS || obstacle[nx][ny];
        if (!crash) {
            int index = 0;
            for (int[] s : snake) {
                index++;
                boolean tail = index == snake.size();
                if (tail && !eat) continue;
                if (s[0] == nx && s[1] == ny) {
                    crash = true;
                    break;
                }
            }
        }
        if (crash) {
            respawn();
            registerError();
            return;
        }
        snake.addFirst(new int[]{nx, ny});
        if (eat) {
            eaten++;
            if (eaten >= target) {
                win();
                return;
            }
            spawnFood();
        } else {
            snake.removeLast();
        }
    }

    @Override
    protected void onKeyPressed(int key) {
        switch (key) {
            case KeyEvent.VK_UP -> turn(0, -1, dy == 0);
            case KeyEvent.VK_DOWN -> turn(0, 1, dy == 0);
            case KeyEvent.VK_LEFT -> turn(-1, 0, dx == 0);
            case KeyEvent.VK_RIGHT -> turn(1, 0, dx == 0);
            case KeyEvent.VK_SPACE -> {
                paused = !paused;
                publish(PlayerInput.Action.PAUSE, 0, 0, true);
            }
            default -> { }
        }
    }

    private void turn(int newDx, int newDy, boolean allowed) {
        if (!allowed) return;
        nextDx = newDx;
        nextDy = newDy;
        publish(PlayerInput.Action.TURN, 0, 0, true);
    }

    @Override
    protected int computeScore() {
        return Math.max(100, eaten * 100 + Math.max(0, 300 - (int) getElapsed()) - getErrors() * 50);
    }

    @Override
    public String getStatus() { return "Food: " + eaten + "/" + target; }

    @Override
    public String getControlsHint() { return "Arrows: turn | SHIFT (hold): speed up | SPACE: pause"; }

    @Override
    public void render(Graphics2D g, int x, int y, int w, int h) {
        int cell = Math.min(w / COLS, h / ROWS);
        int fx = x + (w - cell * COLS) / 2;
        int fy = y + (h - cell * ROWS) / 2;
        var assets = ctx.getAssets();
        assets.draw(g, SpriteId.SNAKE_FIELD, fx, fy, cell * COLS, cell * ROWS);
        for (int cx = 0; cx < COLS; cx++) {
            for (int cy = 0; cy < ROWS; cy++) {
                if (obstacle[cx][cy]) {
                    assets.draw(g, SpriteId.OBSTACLE, fx + cx * cell + 1, fy + cy * cell + 1, cell - 2, cell - 2);
                }
            }
        }
        assets.draw(g, SpriteId.FOOD, fx + food[0] * cell + 2, fy + food[1] * cell + 2, cell - 4, cell - 4);

        boolean head = true;
        for (int[] s : snake) {
            assets.draw(g, head ? SpriteId.SNAKE_HEAD : SpriteId.SNAKE_BODY,
                    fx + s[0] * cell + 1, fy + s[1] * cell + 1, cell - 2, cell - 2);
            head = false;
        }
        if (paused || ready > 0) {
            g.setFont(Config.FONT_BIG);
            g.setColor(Config.TEXT);
            GFX.drawCentered(g, paused ? "PAUSED" : "READY...", x + w / 2, y + h / 2);
        }
    }
}
