package retrace.minigame;

import retrace.core.Difficulty;

import java.awt.Graphics2D;

public interface MiniGameStrategy {
    void addObserver(MiniGameObserver observer);

    void update(double dt);

    void keyPressed(int keyCode);

    void render(Graphics2D g, int x, int y, int w, int h);

    String getTitle();

    String getStatus();

    String getControlsHint();

    Difficulty getDifficulty();

    int getErrors();

    double getElapsed();
}