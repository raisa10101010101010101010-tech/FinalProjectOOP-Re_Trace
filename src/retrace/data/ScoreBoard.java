package retrace.data;

import retrace.core.Config;
import retrace.minigame.MiniGameType;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class ScoreBoard {
    private final Path file = Paths.get(Config.SAVE_DIR, "scoreboard.properties");
    private final Properties best;

    public ScoreBoard() {
        Properties loaded = PropertiesIO.read(file);
        best = loaded != null ? loaded : new Properties();
    }

    private static String key(MiniGameType type, int stage) { return type.getKey() + "." + stage; }

    public int getBest(MiniGameType type, int stage) {
        try {
            return Integer.parseInt(best.getProperty(key(type, stage), "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Returns true if this is a new high score. */
    public boolean submit(MiniGameType type, int stage, int score) {
        if (score <= getBest(type, stage)) return false;
        best.setProperty(key(type, stage), String.valueOf(score));
        PropertiesIO.write(file, best, "Re:Trace scoreboard");
        return true;
    }
}