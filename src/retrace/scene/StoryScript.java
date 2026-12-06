package retrace.scene;

import retrace.minigame.MiniGameType;
import retrace.puzzle.PuzzleFactory;

import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The Story Mode script: the main character is trapped in a coma, and their mind
 * climbs back toward waking by reliving memories, one minigame at a time. Four
 * arcs of three memories each, growing harder as the light gets closer.
 *
 * Everything here is content. The stage list, tiers and colours are built once in
 * the static block from {@link #ARCS}, {@link #TITLES} and {@link #INTROS}.
 */
public final class StoryScript {
    public record StageDefinition(int arc, int memory, MiniGameType type, int tier,
                                  Color background, String title, String introText) { }

    private static final MiniGameType N = MiniGameType.NONOGRAM;
    private static final MiniGameType S = MiniGameType.SNAKE;
    private static final MiniGameType M = MiniGameType.MINESWEEPER;

    private static final MiniGameType[][] ARCS = {
            {N, M, S},
            {N, S, N},
            {S, M, M},
            {S, N, N}
    };

    private static final String[][] TITLES = {
            {"The First Shape", "Too Much Noise", "Keep Moving"},
            {"A Face in the Fog", "The Long Hallway", "Her Handwriting"},
            {"The Last Good Day", "The Day It Happened", "What to Bury"},
            {"Toward the Light", "Why You Must Wake", "Open Your Eyes"}
    };

    private static final String[][] INTROS = {
            {
                    "Cold, and dark, and far above the black a monitor is beeping. "
                            + "A shape presses against the inside of your eyes. Trace it, and remember what it was.",
                    "Fragments crowd in, and most of them mean nothing. Clear away the noise and keep only what is "
                            + "safe to hold. Uncover the wrong one and it drags you back under.",
                    "A single thread of memory slips past you. Follow it and never stop, or it is gone. "
                            + "The more you gather, the more of yourself comes back."
            },
            {
                    "The dark is thinner here. Another picture forms, softer than the first. "
                            + "Someone, you are sure of it now, was always in the room with you.",
                    "You are moving faster. Memories line the hallway like doors, and you take them one after another, "
                            + "chasing the warmth waiting at the end.",
                    "A note, left on the table years ago. The letters return a box at a time. "
                            + "Once, you read it every single morning."
            },
            {
                    "This memory you want to keep. Gather every piece before it fades, "
                            + "even as it speeds up and tries to leave you behind.",
                    "Here the memory turns sharp. Part of it you must face, part of it will only pull you down. "
                            + "Choose with care which pieces to uncover.",
                    "Guilt hides among the rest, waiting to be stepped on. Mark what should stay buried, "
                            + "and reveal only what helps you rise."
            },
            {
                    "The beeping is louder now, and closer. Race along the last thread, faster than before, "
                            + "and do not look back.",
                    "Almost there. One more picture, the clearest yet. "
                            + "It is the whole reason you have been fighting your way up.",
                    "The final shape waits behind your eyelids. Fill it in, "
                            + "and let the light through."
            }
    };

    private static final String[] ARC_TITLES = {
            "The Drowning Dark",
            "A Path Through the Fog",
            "The Sharp Memories",
            "The Climb to Waking"
    };

    private static final String[] ARC_INTROS = {
            "You are somewhere beneath the surface of yourself, where the coma keeps you. "
                    + "The only way up is back through what you remember.",
            "The deepest dark is behind you now. The memories begin to line up, "
                    + "and one after another they point the way home.",
            "Not every memory wants to be found. The ones that cut the deepest "
                    + "are the ones that can still drag you back under.",
            "The surface is close enough to feel. Everything you have gathered "
                    + "carries you upward, toward the light, toward waking."
    };

    private static final String[] ERROR_LINES = {
            "The picture blurs. Hold on, someone out there is still calling your name.",
            "The dark leans in. For a moment you forget why you are climbing at all.",
            "Your grip is slipping. A few more slips and this memory is lost for good.",
            "The beeping grows faint, farther away than before.",
            "Cold spreads through you. You can barely feel the thread in your hand.",
            "Almost no light is left. Steady now, and breathe."
    };

    public static final String FAIL_TEXT =
            "The memory slips through your fingers and falls dark. Breathe, and trace it again from the start.";

    public static final String ENDING_TEXT =
            "Warmth creeps back into your hands, and the beeping steadies into something kinder. "
                    + "Light spills past your eyelids, and at last your eyes open. You are awake.";

    private static final List<StageDefinition> STAGES = new ArrayList<>();

    static {
        Map<MiniGameType, Integer> totals = new EnumMap<>(MiniGameType.class);
        for (MiniGameType[] arc : ARCS) {
            for (MiniGameType t : arc) totals.merge(t, 1, Integer::sum);
        }
        Map<MiniGameType, Integer> seen = new EnumMap<>(MiniGameType.class);
        float[] hues = {0.07f, 0.35f, 0.60f, 0.80f};
        for (int a = 0; a < ARCS.length; a++) {
            for (int m = 0; m < ARCS[a].length; m++) {
                MiniGameType type = ARCS[a][m];
                int k = seen.merge(type, 1, Integer::sum) - 1;
                int tier = tierFor(k, totals.get(type));
                Color background = Color.getHSBColor(hues[a], 0.45f, 0.55f + 0.08f * m);
                STAGES.add(new StageDefinition(a, m, type, tier, background, TITLES[a][m], INTROS[a][m]));
            }
        }
    }

    private StoryScript() { }

    private static int tierFor(int occurrence, int total) {
        return total <= 1 ? 0 : Math.round(occurrence * (float) (PuzzleFactory.TIERS - 1) / (total - 1));
    }

    public static int arcCount() { return ARCS.length; }

    public static String arcTitle(int arc) {
        return ARC_TITLES[Math.max(0, Math.min(arc, ARC_TITLES.length - 1))];
    }

    public static String arcIntro(int arc) {
        return ARC_INTROS[Math.max(0, Math.min(arc, ARC_INTROS.length - 1))];
    }

    public static int stageCount() { return STAGES.size(); }

    public static StageDefinition stage(int index) {
        return STAGES.get(Math.max(0, Math.min(index, STAGES.size() - 1)));
    }

    /** How many stages of this minigame exist in the story (also the Game Mode stage count). */
    public static int stageCountOf(MiniGameType type) {
        int count = 0;
        for (MiniGameType[] arc : ARCS) {
            for (MiniGameType t : arc) if (t == type) count++;
        }
        return count;
    }

    /** Puzzle tier of the n-th (0-based) stage of a minigame. */
    public static int tierOf(MiniGameType type, int occurrence) {
        return tierFor(occurrence, stageCountOf(type));
    }

    public static String errorText(int errorNumber) {
        return ERROR_LINES[(errorNumber - 1) % ERROR_LINES.length];
    }
}
