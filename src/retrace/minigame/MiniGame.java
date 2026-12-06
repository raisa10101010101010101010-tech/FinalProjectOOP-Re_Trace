package retrace.minigame;

import retrace.core.Difficulty;
import retrace.core.GameContext;

import java.util.ArrayList;
import java.util.List;

/** Shared state for all minigames: errors, time, win/fail, and observer notification. */
public abstract class MiniGame implements MiniGameStrategy {
    public enum State { PLAYING, WON, FAILED }

    protected final GameContext ctx;
    private final MiniGameType type;
    private final Difficulty difficulty;
    private final List<MiniGameObserver> observers = new ArrayList<>();
    private State state = State.PLAYING;
    private int errors;
    private double elapsed;

    protected MiniGame(GameContext ctx, MiniGameType type, Difficulty difficulty) {
        this.ctx = ctx;
        this.type = type;
        this.difficulty = difficulty;
    }

    @Override
    public void addObserver(MiniGameObserver observer) { observers.add(observer); }

    @Override
    public final void update(double dt) {
        if (state != State.PLAYING) return;
        if (isClockRunning()) elapsed += dt;
        onUpdate(dt);
    }

    @Override
    public final void keyPressed(int keyCode) {
        if (state == State.PLAYING) onKeyPressed(keyCode);
    }

    protected void onUpdate(double dt) { }

    protected abstract void onKeyPressed(int keyCode);

    protected boolean isClockRunning() { return true; }

    protected abstract int computeScore();

    protected final void publish(PlayerInput.Action action, int row, int col, boolean valid) {
        PlayerInput input = new PlayerInput(action, row, col, valid);
        for (MiniGameObserver o : observers) o.onPlayerInput(this, input);
    }

    /** The player may err up to the difficulty's limit; one more error fails the minigame. */
    protected final void registerError() {
        if (state != State.PLAYING) return;
        errors++;
        boolean failed = errors > difficulty.getAllowedErrors();
        if (failed) state = State.FAILED;
        for (MiniGameObserver o : observers) {
            o.onError(this, errors);
            if (failed) o.onFail(this);
        }
    }

    protected final void win() {
        if (state != State.PLAYING) return;
        state = State.WON;
        int score = computeScore();
        for (MiniGameObserver o : observers) o.onWin(this, score);
    }

    @Override
    public String getTitle() { return type.getLabel(); }

    @Override
    public Difficulty getDifficulty() { return difficulty; }

    @Override
    public int getErrors() { return errors; }

    @Override
    public double getElapsed() { return elapsed; }

    public State getState() { return state; }
}