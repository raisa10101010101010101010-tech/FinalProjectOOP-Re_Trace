package retrace.data;

import retrace.core.Config;
import retrace.minigame.MiniGameType;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Keeps the best Game Mode score for each (minigame, stage) pair, stored in
 * saves/scoreboard.properties. A stage's key is "type.stage", e.g. "snake.2".
 */
public class ScoreBoard {
    private final Path file = Paths.get(Config.SAVE_DIR, "scoreboard.properties");
    private final Map<String, Integer> best = new HashMap<>();

    public ScoreBoard() {
        Properties props = PropertiesIO.read(file);
        if (props == null) return;
        for (String name : props.stringPropertyNames()) {
            try {
                best.put(name, Integer.parseInt(props.getProperty(name).trim()));
            } catch (NumberFormatException ignored) {
                // skip a corrupted entry
            }
        }
    }

    private static String key(MiniGameType type, int stageIndex) {
        return type.getKey() + "." + stageIndex;
    }

    /** Best score for a stage, or 0 if it has never been cleared. */
    public int getBest(MiniGameType type, int stageIndex) {
        return best.getOrDefault(key(type, stageIndex), 0);
    }

    /** Records a score; returns true if it beats the stored best for this stage. */
    public boolean submit(MiniGameType type, int stageIndex, int score) {
        String key = key(type, stageIndex);
        int previous = best.getOrDefault(key, 0);
        if (score <= previous) return false;
        best.put(key, score);
        save();
        return true;
    }

    private void save() {
        Properties props = new Properties();
        for (Map.Entry<String, Integer> entry : best.entrySet()) {
            props.setProperty(entry.getKey(), String.valueOf(entry.getValue()));
        }
        PropertiesIO.write(file, props, "Re:Trace scoreboard");
    }
}
