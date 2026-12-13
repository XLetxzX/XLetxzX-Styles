package de.xletxzx.visuals;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Saturation, brightness and opacity of every extra that draws colours (three sliders at the top of its page).
 * Everything an extra draws goes through here; with all three on 100 % nothing is changed and nothing is calculated.
 */
public final class Tone {
    private Tone() {}

    static final List<Integer> PAGES = List.of(ExtrasPanel.HUD, ExtrasPanel.ARMORT, ExtrasPanel.WAYPOINTS, ExtrasPanel.SPOTIFY, ExtrasPanel.SCORE,
        ExtrasPanel.POP, ExtrasPanel.CHAMS, ExtrasPanel.SHIELD, ExtrasPanel.HIT, ExtrasPanel.CROSS, ExtrasPanel.ITEMHL, ExtrasPanel.BLOCK,
        ExtrasPanel.COS, ExtrasPanel.AURA, ExtrasPanel.DROPS, ExtrasPanel.SCHAT, ExtrasPanel.CLEANF3, ExtrasPanel.GLOWH, ExtrasPanel.INVSEE);
    /** Extras made of particles, glow or a worn model: they have no opacity. */
    private static final List<Integer> SOLID = List.of(ExtrasPanel.COS, ExtrasPanel.AURA, ExtrasPanel.DROPS, ExtrasPanel.GLOWH);
    static final String[] NAMES = {"Saturation", "Brightness", "Opacity"};
    static final int[] MIN = {0, 20, 10}, MAX = {200, 200, 100};

    static boolean can(int page) { return PAGES.contains(page); }
    static int count(int page) { return SOLID.contains(page) ? 2 : 3; }

    /** {saturation, brightness, opacity} in percent; null = everything normal. */
    static int[] of(int page) {
        int[] v = Config.get().tone.get(page);
        return v == null || v.length < 3 || v[0] == 100 && v[1] == 100 && v[2] == 100 ? null : v;
    }

    static int get(int page, int i) {
        int[] v = of(page);
        return v == null ? 100 : v[i];
    }

    static void set(int page, int i, int value) {
        int[] v = of(page), n = v == null ? new int[]{100, 100, 100} : v.clone();
        n[i] = value;
        if (n[0] == 100 && n[1] == 100 && n[2] == 100) Config.get().tone.remove(page);
        else Config.get().tone.put(page, n);
    }

    static void clear(int page) { Config.get().tone.remove(page); }

    private static int apply(int[] v, int argb) {
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        float s = v[0] / 100f, br = v[1] / 100f, grey = 0.299f * r + 0.587f * g + 0.114f * b;
        return (argb >>> 24) * Math.max(0, Math.min(100, v[2])) / 100 << 24
            | part((grey + (r - grey) * s) * br) << 16 | part((grey + (g - grey) * s) * br) << 8 | part((grey + (b - grey) * s) * br);
    }

    private static int part(float f) { return f <= 0 ? 0 : f >= 255 ? 255 : Math.round(f); }

    /** A colour (ARGB) of this extra. */
    static int c(int page, int argb) {
        int[] v = of(page);
        return v == null ? argb : apply(v, argb);
    }

    /** Only the colour (RGB), for things without opacity. */
    static int rgb(int page, int rgb) { return c(page, rgb | 0xFF000000) & 0xFFFFFF; }

    // ---------------------------------------------------------------- drawing on the screen
    private static int[] cur;   // the extra that is being drawn right now

    /** From now on everything belongs to this extra; give the result back to end(). */
    static int[] begin(int page) { int[] old = cur; cur = of(page); return old; }
    static void end(int[] old) { cur = old; }
    static void reset() { cur = null; }

    static int c(int argb) { return cur == null ? argb : apply(cur, argb); }

    static void fill(GuiGraphics g, int x0, int y0, int x1, int y1, int col) { g.fill(x0, y0, x1, y1, c(col)); }
    static void grad(GuiGraphics g, int x0, int y0, int x1, int y1, int top, int bottom) { g.fillGradient(x0, y0, x1, y1, c(top), c(bottom)); }

    /** Text: Minecraft draws nearly invisible text (alpha below 4) completely solid, so it is left out. */
    static void text(GuiGraphics g, Font f, String t, int x, int y, int col, boolean shadow) {
        int k = c(col);
        if (cur == null || (k >>> 24) > 3) g.drawString(f, t, x, y, k, shadow);
    }
    static void text(GuiGraphics g, Font f, Component t, int x, int y, int col, boolean shadow) {
        int k = c(col);
        if (cur == null || (k >>> 24) > 3) g.drawString(f, t, x, y, k, shadow);
    }
    static void text(GuiGraphics g, Font f, FormattedCharSequence t, int x, int y, int col, boolean shadow) {
        int k = c(col);
        if (cur == null || (k >>> 24) > 3) g.drawString(f, t, x, y, k, shadow);
    }
    static void text(GuiGraphics g, Font f, String t, int x, int y, int col) { text(g, f, t, x, y, col, true); }
}
