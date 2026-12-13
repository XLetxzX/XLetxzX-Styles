package de.xletxzx.visuals;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/**
 * Text effects and ready-made styles for the lyrics (wave, rainbow wave, neon glow, gradient, shake, bounce,
 * pulse, typewriter, glitch, float). Used for the lyrics in the world and for the previews in the menu.
 */
final class LyricsFx {
    private LyricsFx() {}

    static final String[] EFFECTS = {"None", "Wave", "Rainbow wave", "Neon glow", "Gradient", "Shake", "Bounce", "Pulse", "Typewriter", "Glitch", "Float"};

    static final String[] PRESETS = {"Clean", "Neon", "Rainbow Wave", "Karaoke", "Sunset", "Retro", "Elegant", "Ocean", "Fire", "Glitch", "Bubble", "Typewriter"};

    /** Applies a ready-made style. Position, size and timing stay as they are. */
    static void applyPreset(Config.LyricsStyle s, int p) {
        Config.LyricsStyle d = new Config.LyricsStyle();
        s.font = 0; s.bold = false; s.italic = false; s.underline = false; s.upper = false;
        s.shadow = true; s.rainbow = false; s.outline = false; s.outlineColor = d.outlineColor;
        s.box = false; s.boxBorder = false; s.boxColor = d.boxColor; s.boxAlpha = d.boxAlpha; s.pad = d.pad; s.borderColor = d.borderColor;
        s.color = 0xFFFFFFFF; s.nowColor = d.nowColor; s.nextColor = d.nextColor; s.color2 = d.color2;
        s.karaoke = false; s.fx = 0; s.fxSpeed = 100; s.fxStrength = 100; s.glowColor = d.glowColor;
        switch (p) {
            case 0 -> { s.font = 15; s.nowColor = 0xFFB9C6FF; }                                                     // Clean
            case 1 -> { s.font = 6; s.fx = 3; s.color = 0xFFFF8BF0; s.nowColor = 0xFFFFE3FB; s.glowColor = 0xFFFF4FD8; s.shadow = false; }     // Neon
            case 2 -> { s.font = 6; s.fx = 2; s.bold = true; }                                                       // Rainbow Wave
            case 3 -> { s.font = 10; s.fx = 7; s.karaoke = true; s.nowColor = 0xFFFFC93C; s.box = true; s.boxAlpha = 120; s.upper = true; } // Karaoke
            case 4 -> { s.font = 11; s.fx = 4; s.color = 0xFFFFB347; s.color2 = 0xFFFF5E9A; s.nowColor = 0xFFFFE0B0; s.fxSpeed = 60; }      // Sunset
            case 5 -> { s.font = 28; s.upper = true; s.color = 0xFF6BF2C5; s.nowColor = 0xFFFFF27A; s.outline = true; s.outlineColor = 0xFF143040; s.shadow = false; } // Retro
            case 6 -> { s.font = 12; s.italic = true; s.fx = 10; s.color = 0xFFF3E9D2; s.nowColor = 0xFFFFD27A; s.fxStrength = 60; }       // Elegant
            case 7 -> { s.font = 13; s.fx = 1; s.color = 0xFF7FDBFF; s.nowColor = 0xFFFFFFFF; s.fxSpeed = 70; }       // Ocean
            case 8 -> { s.font = 11; s.fx = 4; s.color = 0xFFFFE066; s.color2 = 0xFFFF3D2E; s.nowColor = 0xFFFFF4C0; s.outline = true; s.outlineColor = 0xFF3A0A00; s.shadow = false; s.fxSpeed = 180; } // Fire
            case 9 -> { s.font = 26; s.fx = 9; s.upper = true; s.nowColor = 0xFF3DFFE0; }                            // Glitch
            case 10 -> { s.font = 8; s.fx = 6; s.nowColor = 0xFF7CD8FF; s.box = true; s.boxColor = 0xFF0D2240; s.boxAlpha = 150; s.pad = 5; } // Bubble
            case 11 -> { s.font = 27; s.fx = 8; s.color = 0xFFE6E6E6; s.nowColor = 0xFFFFFFFF; s.shadow = true; }   // Typewriter
            default -> { }
        }
        s.nextColor = (s.nextColor & 0xFF000000) | (s.color & 0xFFFFFF);
        s.preset = p;
    }

    // FPS: the same letters and words are drawn every frame, so their finished text and width are kept for a moment
    private record Key(String s, Style st) {}
    private record Txt(net.minecraft.util.FormattedCharSequence seq, int w) {}
    private static final java.util.Map<Key, Txt> TXT = new java.util.HashMap<>();
    private static long txtAt;

    private static Txt txt(Font f, String s, Style st) {
        Key k = new Key(s, st);
        Txt t = TXT.get(k);
        if (t == null) {
            net.minecraft.util.FormattedCharSequence q = (st == null ? Component.literal(s) : Component.literal(s).withStyle(st)).getVisualOrderText();
            t = new Txt(q, f.width(q));
            TXT.put(k, t);
        }
        return t;
    }

    /** Once per line: forgets old texts (every 2 s, so a changed font or resource pack is picked up). */
    static void trim() {
        long now = System.currentTimeMillis();
        if (now - txtAt > 2000 || TXT.size() > 600) { TXT.clear(); txtAt = now; }
    }

    static int lw(Font f, String s, Style st) { return txt(f, s, st).w(); }

    private static void ld(GuiGraphics g, Font f, String s, Style st, int col, boolean shadow) {
        Tone.text(g, f, txt(f, s, st).seq(), 0, 0, col, shadow);
    }

    private static int withA(int col, float a) { return (Math.max(0, Math.min(255, (int) a)) << 24) | (col & 0xFFFFFF); }

    private static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int gr = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (gr << 8) | bl;
    }

    private static float noise(long seed) {   // -1 .. 1, same value for the same seed
        long h = seed * 0x9E3779B97F4A7C15L;
        h ^= (h >>> 31); h *= 0xBF58476D1CE4E5B9L; h ^= (h >>> 29);
        return ((h & 0xFFFF) / 32767.5f) - 1f;
    }

    /** Width of the whole line in this style. */
    static int width(Font f, String line, Style style) { return lw(f, String.join(" ", line.trim().split("\\s+")), style); }

    /**
     * Draws one lyrics line at 0,0 of the current pose. sung = index of the word sung now (MAX = all sung),
     * prog = how far that word is (0..1), fade = 0..1 for fading in / out.
     */
    static void draw(GuiGraphics g, Font f, Config.LyricsStyle st, Style style, String line, int sung, float prog, float fade) {
        int[] old = Tone.begin(ExtrasPanel.SPOTIFY);
        trim();
        String[] words = line.trim().split("\\s+");
        int textW = width(f, line, style);
        long now = System.currentTimeMillis();
        float spd = Math.max(0.1f, st.fxSpeed / 100f), str = Math.max(0.1f, st.fxStrength / 100f);
        int fx = st.fx;
        boolean pushed = false;
        if (fx == 10) {   // float: the whole line drifts up and down slowly
            g.pose().pushMatrix(); pushed = true;
            g.pose().translate(0f, (float) Math.sin(now / 650.0 * spd) * 1.8f * str);
        }
        // box behind the line
        if (st.box) {
            int p = st.pad, ba = (int) (st.boxAlpha * fade);
            Tone.fill(g, -p, -p, textW + p, 9 + p, withA(st.boxColor, ba));
            if (st.boxBorder) {
                int bc = withA(st.borderColor, 255 * fade);
                Tone.fill(g, -p - 1, -p - 1, textW + p + 1, -p, bc);
                Tone.fill(g, -p - 1, 9 + p, textW + p + 1, 9 + p + 1, bc);
                Tone.fill(g, -p - 1, -p, -p, 9 + p, bc);
                Tone.fill(g, textW + p, -p, textW + p + 1, 9 + p, bc);
            }
        }
        boolean moves = fx == 1 || fx == 2 || fx == 5 || fx == 6 || fx == 7 || fx == 8 || fx == 9;
        String whole = String.join(" ", words);
        // neon: a soft glow of the "now" colour around the whole line
        if (fx == 3) {
            int ga = (int) (55 * fade * Math.min(1.5f, str) * (0.8f + 0.2f * (float) Math.sin(now / 300.0 * spd)));
            if (ga >= 4) {
                int gc = withA(st.glowColor, ga);
                int[][] off = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {1, 1}, {-1, 1}, {1, -1}, {-2, 0}, {2, 0}, {0, -2}, {0, 2}};
                for (int[] o : off) { g.pose().pushMatrix(); g.pose().translate(o[0], o[1]); ld(g, f, whole, style, gc, false); g.pose().popMatrix(); }
            }
        }
        // outline once for the whole line when the letters do not move
        if (st.outline && !moves) {
            int oa = (int) (255 * fade);
            if (oa >= 8) {
                int oc = withA(st.outlineColor, oa);
                int[][] off = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                for (int[] o : off) { g.pose().pushMatrix(); g.pose().translate(o[0], o[1]); ld(g, f, whole, style, oc, false); g.pose().popMatrix(); }
            }
        }
        int total = Math.max(1, whole.length());
        int px = 0, ci = 0;
        boolean glitchNow = fx == 9 && (now / 90) % 13 < 2;   // short bursts
        for (int i = 0; i < words.length; i++) {
            String wd = words[i];
            String sp = i < words.length - 1 ? " " : "";
            int col;
            if (!st.words) col = st.color;
            else if (i < sung) col = st.karaoke ? st.nowColor : st.color;
            else if (i == sung) col = st.nowColor;
            else col = st.nextColor;
            boolean isNow = st.words && i == sung;
            boolean sungAlready = !st.words || i <= sung;
            int ww = lw(f, wd, style);
            if (fx == 8 && st.words && i > sung) { px += lw(f, wd + sp, style); ci += wd.length() + sp.length(); continue; }   // typewriter: not typed yet
            float wy = 0f, wsc = 1f;
            if (fx == 6 && isNow) wy = -(float) Math.abs(Math.sin(Math.min(1f, prog) * Math.PI)) * 3.5f * str;   // bounce
            if (fx == 7 && isNow) wsc = 1f + 0.16f * str * (float) Math.sin(Math.min(1f, prog * 1.5f) * Math.PI / 2);   // pulse
            g.pose().pushMatrix();
            g.pose().translate(px, wy);
            if (wsc != 1f) { g.pose().translate(ww / 2f, 4f); g.pose().scale(wsc, wsc); g.pose().translate(-ww / 2f, -4f); }
            int shown = wd.length();
            if (fx == 8 && isNow) shown = Math.max(1, (int) Math.ceil(Math.min(1f, prog * 1.6f) * wd.length()));
            int lx = 0;
            for (int k = 0; k < shown; k++) {
                String ch = String.valueOf(wd.charAt(k));
                if (Character.isHighSurrogate(wd.charAt(k)) && k + 1 < wd.length()) { ch = wd.substring(k, k + 2); k++; }
                int cw = lw(f, ch, style);
                float ox = 0f, oy = 0f;
                int c = col;
                switch (fx) {
                    case 1 -> oy = (float) Math.sin(now / 180.0 * spd + ci * 0.55) * 1.6f * str;
                    case 2 -> {
                        oy = (float) Math.sin(now / 200.0 * spd + ci * 0.5) * 1.1f * str;
                        if (sungAlready) {
                            float hue = (((now / 8f) * spd + ci * 14) % 360) / 360f;
                            c = (c & 0xFF000000) | (java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) & 0xFFFFFF);
                        }
                    }
                    case 4 -> {
                        if (sungAlready && !isNow) {
                            float t = (ci / (float) total + now / 2500f * spd) % 1f;
                            t = t < 0.5f ? t * 2f : 2f - t * 2f;
                            c = (c & 0xFF000000) | mix(st.color, st.color2, t);
                        }
                    }
                    case 5 -> {
                        long tick = now / 55;
                        ox = noise(tick * 131 + ci) * 0.7f * str;
                        oy = noise(tick * 977 + ci * 7) * 0.7f * str;
                    }
                    case 9 -> {
                        if (glitchNow && noise((now / 90) * 53 + ci) > 0.4f) { ox = noise(now / 45 + ci * 3) * 2.2f * str; oy = noise(now / 45 + ci * 11) * 1.2f; }
                    }
                    default -> { }
                }
                if (st.rainbow && sungAlready) {
                    float hue = ((now / 12 + ci * 8) % 360) / 360f;
                    c = (c & 0xFF000000) | (java.awt.Color.HSBtoRGB(hue, 0.6f, 1f) & 0xFFFFFF);
                }
                int a = (int) (((c >>> 24) & 255) * fade);
                if (a >= 8) {
                    g.pose().pushMatrix();
                    g.pose().translate(lx + ox, oy);
                    if (st.outline && moves) {
                        int oc = withA(st.outlineColor, a);
                        int[][] off = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                        for (int[] o : off) { g.pose().pushMatrix(); g.pose().translate(o[0], o[1]); ld(g, f, ch, style, oc, false); g.pose().popMatrix(); }
                    }
                    if (fx == 9 && glitchNow && ox != 0f) {   // colour split while glitching
                        g.pose().pushMatrix(); g.pose().translate(-1, 0); ld(g, f, ch, style, withA(0xFFFF3D3D, a / 2), false); g.pose().popMatrix();
                        g.pose().pushMatrix(); g.pose().translate(1, 0); ld(g, f, ch, style, withA(0xFF3DFFFF, a / 2), false); g.pose().popMatrix();
                    }
                    ld(g, f, ch, style, withA(c, a), st.shadow && !st.outline && fx != 3);
                    g.pose().popMatrix();
                }
                lx += cw;
                ci++;
            }
            g.pose().popMatrix();
            px += lw(f, wd + sp, style);
            ci += sp.length() + (wd.length() - shown);
        }
        if (pushed) g.pose().popMatrix();
        Tone.end(old);
    }
}
