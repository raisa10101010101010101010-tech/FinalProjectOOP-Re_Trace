package retrace.minigame;

public interface MiniGameObserver {
    default void onPlayerInput(MiniGameStrategy source, PlayerInput input) { }

    default void onError(MiniGameStrategy source, int errorCount) { }

    default void onWin(MiniGameStrategy source, int score) { }

    default void onFail(MiniGameStrategy source) { }
}