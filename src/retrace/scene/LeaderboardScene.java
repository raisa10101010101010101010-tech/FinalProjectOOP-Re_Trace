package retrace.scene;

import retrace.core.*;
import retrace.minigame.MiniGameType;
import retrace.network.ApiClient;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class LeaderboardScene extends Scene {
    private static final int MAX_STAGE = 9; // Stage 1..10 (index 0..9)
    private final MiniGameType[] types = MiniGameType.values();
    private int typeIndex = 0;
    private int stageIndex = 0;

    private final AtomicInteger requestSeq = new AtomicInteger(0);
    private volatile boolean loading = false;
    private volatile String errorMsg = "";
    private volatile List<ApiClient.ScoreEntry> entries = List.of();

    public LeaderboardScene(GameContext ctx) {
        super(ctx);
    }

    @Override
    public void onEnter() {
        fetchLeaderboard();
    }

    private void fetchLeaderboard() {
        int reqId = requestSeq.incrementAndGet();
        String gameType = types[typeIndex].name();
        int stage = stageIndex;
        loading = true;
        errorMsg = "";

        new Thread(() -> {
            ApiClient.LeaderboardResponse res = ApiClient.getTopScores(gameType, stage, 10);
            if (reqId != requestSeq.get()) return; // abaikan respons lama jika filter sudah berubah
            loading = false;
            if (res.success()) {
                entries = res.entries();
                errorMsg = "";
            } else {
                entries = List.of();
                errorMsg = res.message();
            }
        }).start();
    }

    @Override
    public void update(double dt) { }

    @Override
    public void keyPressed(int keyCode) {
        if (Input.isBack(keyCode)) {
            ctx.getScenes().changeTo(new MenuScene(ctx));
            return;
        }
        switch (keyCode) {
            case KeyEvent.VK_LEFT -> {
                typeIndex = (typeIndex + types.length - 1) % types.length;
                fetchLeaderboard();
            }
            case KeyEvent.VK_RIGHT -> {
                typeIndex = (typeIndex + 1) % types.length;
                fetchLeaderboard();
            }
            case KeyEvent.VK_UP -> {
                stageIndex = Math.max(0, stageIndex - 1);
                fetchLeaderboard();
            }
            case KeyEvent.VK_DOWN -> {
                stageIndex = Math.min(MAX_STAGE, stageIndex + 1);
                fetchLeaderboard();
            }
            case KeyEvent.VK_R -> fetchLeaderboard();
            default -> { }
        }
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Config.DARK);
        g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

        int cx = Config.WIDTH / 2;
        g.setFont(Config.FONT_TITLE);
        g.setColor(Color.WHITE);
        GFX.drawCentered(g, "Leaderboard", cx, 80);

        g.setFont(Config.FONT_BIG);
        g.setColor(Config.ACCENT);
        String filter = "< " + types[typeIndex].name() + " >   |   Stage " + (stageIndex + 1);
        GFX.drawCentered(g, filter, cx, 130);

        int tableX = cx - 260;
        int tableW = 520;
        int y = 175;

        g.setFont(Config.FONT_SMALL);
        g.setColor(new Color(170, 170, 190));
        g.drawString("#", tableX + 10, y);
        g.drawString("PLAYER", tableX + 55, y);
        g.drawString("DIFFICULTY", tableX + 275, y);
        GFX.drawRight(g, "SCORE", tableX + tableW - 10, y);
        g.drawLine(tableX, y + 8, tableX + tableW, y + 8);

        if (loading) {
            g.setFont(Config.FONT);
            g.setColor(Config.TEXT);
            GFX.drawCentered(g, "Memuat leaderboard...", cx, 310);
        } else if (!errorMsg.isEmpty()) {
            g.setFont(Config.FONT);
            g.setColor(new Color(255, 110, 110));
            GFX.drawCentered(g, errorMsg, cx, 310);
        } else if (entries.isEmpty()) {
            g.setFont(Config.FONT);
            g.setColor(Config.TEXT);
            GFX.drawCentered(g, "Belum ada skor untuk stage ini.", cx, 310);
        } else {
            g.setFont(Config.FONT);
            List<ApiClient.ScoreEntry> snapshot = entries;
            int rowY = y + 36;
            for (int i = 0; i < snapshot.size(); i++) {
                ApiClient.ScoreEntry entry = snapshot.get(i);
                boolean isMe = entry.username().equalsIgnoreCase(ApiClient.getLoggedInUser());
                g.setColor(isMe ? Config.ACCENT : Color.WHITE);
                g.drawString(String.valueOf(i + 1), tableX + 10, rowY);
                g.drawString(entry.username(), tableX + 55, rowY);
                g.drawString(entry.difficulty(), tableX + 275, rowY);
                GFX.drawRight(g, String.valueOf(entry.point()), tableX + tableW - 10, rowY);
                rowY += 32;
            }
        }

        g.setFont(Config.FONT_SMALL);
        g.setColor(Config.TEXT);
        GFX.drawCentered(g, "Left/Right: game   |   Up/Down: stage   |   R: refresh   |   ESC: back", cx, 565);
    }
}