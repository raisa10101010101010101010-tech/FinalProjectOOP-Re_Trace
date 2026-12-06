package retrace.asset;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Cuts an already-decoded sheet into frames (no file access; AssetManager does the loading).
 * Frames are groups of non-transparent pixels separated by at least MIN_GAP empty columns.
 * All frames share one height, so a small vertical offset between frames is preserved.
 */
public final class SpriteSheet {
    private static final int MIN_GAP = 4;

    private SpriteSheet() { }

    /** Returns an empty array if the image is fully transparent. */
    public static BufferedImage[] cut(BufferedImage sheet) {
        int w = sheet.getWidth(), h = sheet.getHeight();
        boolean[] filled = new boolean[w];
        int top = h, bottom = -1;
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if ((sheet.getRGB(x, y) >>> 24) != 0) {
                    filled[x] = true;
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        if (bottom < 0) return new BufferedImage[0];

        List<int[]> runs = new ArrayList<>(); // each run is {firstColumn, lastColumn}
        for (int x = 0; x < w; x++) {
            if (!filled[x]) continue;
            int[] last = runs.isEmpty() ? null : runs.get(runs.size() - 1);
            if (last != null && x - last[1] - 1 < MIN_GAP) last[1] = x;
            else runs.add(new int[]{x, x});
        }

        int frameW = 0;
        for (int[] run : runs) frameW = Math.max(frameW, run[1] - run[0] + 1);
        int frameH = bottom - top + 1;
        BufferedImage[] frames = new BufferedImage[runs.size()];
        for (int i = 0; i < frames.length; i++) {
            int[] run = runs.get(i);
            int runW = run[1] - run[0] + 1;
            frames[i] = new BufferedImage(frameW, frameH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = frames[i].createGraphics();
            g.drawImage(sheet.getSubimage(run[0], top, runW, frameH), (frameW - runW) / 2, 0, null);
            g.dispose();
        }
        return frames;
    }
}