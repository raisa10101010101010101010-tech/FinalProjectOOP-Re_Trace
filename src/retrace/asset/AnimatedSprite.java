package retrace.asset;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class AnimatedSprite implements Sprite {
    private final BufferedImage[] frames;
    private final long frameMillis;

    public AnimatedSprite(BufferedImage[] frames, long frameMillis) {
        this.frames = frames;
        this.frameMillis = frameMillis;
    }

    @Override
    public void draw(Graphics2D g, int x, int y, int w, int h) {
        BufferedImage frame = frames[(int) (System.currentTimeMillis() / frameMillis % frames.length)];
        double scale = Math.min((double) w / frame.getWidth(), (double) h / frame.getHeight());
        int dw = (int) Math.round(frame.getWidth() * scale);
        int dh = (int) Math.round(frame.getHeight() * scale);

        Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(frame, x + (w - dw) / 2, y + h - dh, dw, dh, null);
        if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
    }
}