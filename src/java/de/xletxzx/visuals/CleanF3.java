package de.xletxzx.visuals;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/**
 * Clean F3: draws the lines of the debug screen tidy - grouped in boxes, names before ":" in your colour,
 * values in another, optional coloured bar, scale and compact spacing. Charts and the rest of F3 stay Minecraft's.
 */
public final class CleanF3 {
    private CleanF3() {}

    /** Called instead of Minecraft's line drawing; false = draw Minecraft's own. */
    public static boolean render(GuiGraphics g, Font font, List<String> lines, boolean left) {
        Config.F3 c = Config.get().f3;
        if (c == null || !c.on) return false;
        if (!left && c.onlyLeft) return true;
        float sc = Math.max(0.5f, Math.min(1.5f, c.scale / 100f));
        int screenW = (int) (g.guiWidth() / sc);
        g.pose().pushMatrix();
        g.pose().scale(sc, sc);
        try {
            draw(g, font, lines, left, screenW, 2, c);
        } finally {
            g.pose().popMatrix();
        }
        return true;
    }

    /** Groups = runs of lines between empty lines. */
    static List<List<String>> groups(List<String> lines) {
        List<List<String>> out = new ArrayList<>();
        List<String> cur = new ArrayList<>();
        for (String s : lines) {
            if (s == null || s.isBlank()) { if (!cur.isEmpty()) { out.add(cur); cur = new ArrayList<>(); } }
            else cur.add(s);
        }
        if (!cur.isEmpty()) out.add(cur);
        return out;
    }

    static int accent(Config.F3 c, int i) {
        if (!c.rainbow) return c.accent | 0xFF000000;
        float h = (float) ((System.currentTimeMillis() / 4000.0 + i * 0.04) % 1.0);
        return 0xFF000000 | java.awt.Color.HSBtoRGB(h, 0.6f, 1f);
    }

    /** Draws all groups of one side. Also used by the preview on the Extras page. */
    static void draw(GuiGraphics g, Font font, List<String> lines, boolean left, int screenW, int top, Config.F3 c) {
        int[] old = Tone.begin(ExtrasPanel.CLEANF3);
        int lh = c.compact ? 9 : 10, gap = c.compact ? 3 : 5, pad = c.style == 0 ? 4 : 1;
        int bg = ((int) (255 * Math.max(0, Math.min(100, c.bgOpacity)) / 100f) << 24) | (c.bgColor & 0xFFFFFF);
        int y = top, gi = 0;
        for (List<String> grp : groups(lines)) {
            int w = 0;
            for (String s : grp) w = Math.max(w, font.width(s));
            int barW = c.bar ? 2 : 0;
            int boxW = w + pad * 2 + barW + (c.bar ? 2 : 0);
            int x0 = left ? 2 : screenW - 2 - boxW;
            int h = grp.size() * lh + pad * 2 - (lh - 8);
            int acc = accent(c, gi);
            if (c.style == 0) {   // one rounded card per group
                Tone.fill(g, x0 + 1, y, x0 + boxW - 1, y + h, bg);
                Tone.fill(g, x0, y + 1, x0 + 1, y + h - 1, bg);
                Tone.fill(g, x0 + boxW - 1, y + 1, x0 + boxW, y + h - 1, bg);
                if (c.bar) Tone.fill(g, left ? x0 : x0 + boxW - barW, y + 2, left ? x0 + barW : x0 + boxW, y + h - 2, acc);
            }
            int tx0 = x0 + pad + (c.bar && left ? barW + 2 : 0);
            for (int i = 0; i < grp.size(); i++) {
                String s = grp.get(i);
                int ly = y + pad + i * lh;
                int sw = font.width(s);
                int tx = left ? tx0 : x0 + boxW - pad - (c.bar ? barW + 2 : 0) - sw;
                if (c.style == 1) {   // one box per line
                    Tone.fill(g, tx - 2, ly - 1, tx + sw + 2, ly + 9, bg);
                    if (c.bar) Tone.fill(g, left ? tx - 4 : tx + sw + 2, ly - 1, left ? tx - 2 : tx + sw + 4, ly + 9, acc);
                }
                line(g, font, s, tx, ly, c, acc, i == 0 && gi == 0 && left);
            }
            y += h + gap;
            gi++;
        }
        Tone.end(old);
    }

    /** One line: "Name: value" in two colours; the very first line (version) in the accent colour. */
    private static void line(GuiGraphics g, Font font, String s, int x, int y, Config.F3 c, int acc, boolean title) {
        if (title) { Tone.text(g, font, s, x, y, acc, c.shadow); return; }
        int k = s.indexOf(": ");
        if (k > 0 && k < 28) {
            String a = s.substring(0, k + 1), b = s.substring(k + 1);
            Tone.text(g, font, a, x, y, acc, c.shadow);
            Tone.text(g, font, b, x + font.width(a), y, c.valueColor | 0xFF000000, c.shadow);
        } else if (s.startsWith("[") || s.startsWith("Targeted")) {
            Tone.text(g, font, s, x, y, acc, c.shadow);
        } else Tone.text(g, font, s, x, y, c.textColor | 0xFF000000, c.shadow);
    }
}
