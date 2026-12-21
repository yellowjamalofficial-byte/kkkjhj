package armoredroar.client;

import armoredroar.RoarConfig;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;

/** Flash, darkening, TV-static bars and faint pixel noise around the edges of the screen. */
public final class RoarOverlay {
    private static final Random RNG = new Random();

    private RoarOverlay() {}

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    public static void render(GuiGraphics g) {
        float env = RoarClient.sufferEnvelope();
        if (env <= 0.001f) return;
        int w = g.guiWidth();
        int h = g.guiHeight();
        float t = RoarClient.effectElapsed();
        float voice = RoarEnvelope.at(t);

        if (RoarConfig.darkening()) {
            // white-red flash when the roar hits
            float flash = (float) Math.exp(-t * 6.0f) * env;
            if (flash > 0.02f) {
                g.fill(0, 0, w, h, (clamp255((int) (255.0f * 0.55f * flash)) << 24) | 0xFF8070);
            }
            float pulse = 0.85f + 0.15f * (float) Math.sin(t * 6.3f);
            int a = clamp255((int) (255.0f * (0.30f + 0.25f * voice) * env * pulse));
            g.fill(0, 0, w, h, a << 24);
            int edge = clamp255((int) (255.0f * 0.65f * env));
            g.fillGradient(0, 0, w, h / 3, edge << 24, 0);
            g.fillGradient(0, h - h / 3, w, h, 0, edge << 24);
        }

        if (RoarConfig.pixelNoise()) {
            // TV-static bars
            int bars = (int) (7 * env * (0.5f + voice));
            for (int n = 0; n < bars; n++) {
                int y = RNG.nextInt(h);
                int bh = 1 + RNG.nextInt(3);
                int alpha = clamp255((int) ((14 + RNG.nextInt(34)) * env));
                int v = RNG.nextBoolean() ? 255 : 0;
                g.fill(0, y, w, y + bh, (alpha << 24) | (v << 16) | (v << 8) | v);
            }
            // faint pixel noise, thicker near the edges
            int count = (int) (700 * env);
            float band = 0.18f;
            for (int n = 0; n < count; n++) {
                int x;
                int y;
                if (RNG.nextFloat() < 0.75f) {
                    if (RNG.nextBoolean()) {
                        x = RNG.nextInt(w);
                        y = RNG.nextBoolean() ? (int) (RNG.nextFloat() * h * band) : h - 1 - (int) (RNG.nextFloat() * h * band);
                    } else {
                        y = RNG.nextInt(h);
                        x = RNG.nextBoolean() ? (int) (RNG.nextFloat() * w * band) : w - 1 - (int) (RNG.nextFloat() * w * band);
                    }
                } else {
                    x = RNG.nextInt(w);
                    y = RNG.nextInt(h);
                }
                int size = 1 + RNG.nextInt(3);
                int v = RNG.nextBoolean() ? 255 : RNG.nextInt(90);
                int alpha = clamp255((int) ((18 + RNG.nextInt(46)) * env));
                g.fill(x, y, x + size, y + size, (alpha << 24) | (v << 16) | (v << 8) | v);
            }
        }
    }
}
