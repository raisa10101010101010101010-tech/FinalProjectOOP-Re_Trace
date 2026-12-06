package retrace.scene;

import retrace.core.*;
import retrace.network.ApiClient;

import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class LoginScene extends Scene {
    private final StringBuilder username = new StringBuilder();
    private final StringBuilder password = new StringBuilder();
    private int focus = 0; // 0: username, 1: password, 2: login, 3: register
    private double blinkTimer = 0;
    private volatile boolean busy = false;
    private volatile String status = "";
    private volatile boolean statusOk = false;

    public LoginScene(GameContext ctx) {
        super(ctx);
    }

    @Override
    public void update(double dt) {
        blinkTimer += dt;
    }

    @Override
    public void keyTyped(char c) {
        if (ApiClient.isLoggedIn() || busy) return;
        if (focus != 0 && focus != 1) return;

        StringBuilder target = (focus == 0) ? username : password;
        if (c == '\b') {
            if (target.length() > 0) target.deleteCharAt(target.length() - 1);
            return;
        }
        if (focus == 0) {
            if (target.length() < 20 && (Character.isLetterOrDigit(c) || c == '_')) {
                target.append(c);
            }
        } else {
            if (target.length() < 72 && c >= 33 && c <= 126) {
                target.append(c);
            }
        }
    }

    @Override
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_ESCAPE) {
            ctx.getScenes().changeTo(new MenuScene(ctx));
            return;
        }
        if (busy) return;

        if (ApiClient.isLoggedIn()) {
            if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
                ApiClient.logout();
                status = "Anda telah logout.";
                statusOk = true;
            }
            return;
        }

        switch (keyCode) {
            case KeyEvent.VK_UP -> focus = (focus + 3) % 4;
            case KeyEvent.VK_DOWN, KeyEvent.VK_TAB -> focus = (focus + 1) % 4;
            case KeyEvent.VK_ENTER -> {
                if (focus == 0) focus = 1;
                else if (focus == 1 || focus == 2) submitAuth(false);
                else submitAuth(true);
            }
            case KeyEvent.VK_SPACE -> {
                if (focus == 2) submitAuth(false);
                else if (focus == 3) submitAuth(true);
            }
            default -> { }
        }
    }

    private void submitAuth(boolean isRegister) {
        String user = username.toString().trim();
        String pass = password.toString();
        if (user.length() < 3) {
            status = "Username minimal 3 karakter.";
            statusOk = false;
            return;
        }
        if (pass.length() < 6) {
            status = "Password minimal 6 karakter.";
            statusOk = false;
            return;
        }

        busy = true;
        status = isRegister ? "Mendaftarkan akun..." : "Menghubungkan ke server...";
        statusOk = true;

        new Thread(() -> {
            ApiClient.Response res = isRegister
                    ? ApiClient.register(user, pass)
                    : ApiClient.login(user, pass);
            busy = false;
            status = res.message();
            statusOk = res.success();
            if (!isRegister && res.success()) {
                SwingUtilities.invokeLater(() -> ctx.getScenes().changeTo(new MenuScene(ctx)));
            }
        }).start();
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Config.MENU_BG);
        g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

        int cx = Config.WIDTH / 2;
        g.setFont(Config.FONT_TITLE);
        g.setColor(Color.WHITE);
        GFX.drawCentered(g, "Account", cx, 110);

        if (ApiClient.isLoggedIn()) {
            g.setFont(Config.FONT_BIG);
            g.setColor(Config.ACCENT);
            GFX.drawCentered(g, "Logged in as: " + ApiClient.getLoggedInUser(), cx, 260);
            g.setFont(Config.FONT);
            g.setColor(Config.TEXT);
            GFX.drawCentered(g, "[ENTER / SPACE] Logout", cx, 340);
            g.setFont(Config.FONT_SMALL);
            GFX.drawCentered(g, "ESC: back to menu", cx, 565);
            return;
        }

        boolean showCursor = ((int) (blinkTimer * 2) % 2) == 0;
        drawField(g, "Username", username.toString(), cx - 180, 175, 360, 42, focus == 0, showCursor);
        drawField(g, "Password", "*".repeat(password.length()), cx - 180, 255, 360, 42, focus == 1, showCursor);

        drawButton(g, "LOGIN", cx - 110, 340, 220, 42, focus == 2);
        drawButton(g, "REGISTER", cx - 110, 398, 220, 42, focus == 3);

        if (!status.isEmpty()) {
            g.setFont(Config.FONT_SMALL);
            g.setColor(statusOk ? new Color(130, 230, 150) : new Color(255, 110, 110));
            GFX.drawCentered(g, status, cx, 485);
        }

        g.setFont(Config.FONT_SMALL);
        g.setColor(Config.TEXT);
        GFX.drawCentered(g, "Up/Down/Tab: pindah   |   ENTER: konfirmasi   |   ESC: kembali", cx, 565);
    }

    private void drawField(Graphics2D g, String label, String value, int x, int y, int w, int h,
                           boolean active, boolean cursor) {
        g.setFont(Config.FONT_SMALL);
        g.setColor(active ? Config.ACCENT : Config.TEXT);
        g.drawString(label, x, y - 8);

        g.setColor(new Color(20, 20, 28));
        g.fillRect(x, y, w, h);
        g.setColor(active ? Config.ACCENT : new Color(90, 90, 110));
        g.drawRect(x, y, w, h);

        g.setFont(Config.FONT);
        g.setColor(Color.WHITE);
        String display = value + (active && cursor ? "_" : "");
        g.drawString(display, x + 12, y + 28);
    }

    private void drawButton(Graphics2D g, String text, int x, int y, int w, int h, boolean active) {
        g.setColor(active ? Config.ACCENT : new Color(40, 40, 55));
        g.fillRect(x, y, w, h);
        g.setColor(active ? Color.BLACK : Color.WHITE);
        g.setFont(Config.FONT);
        GFX.centerText(g, text, x, y, w, h);
    }
}