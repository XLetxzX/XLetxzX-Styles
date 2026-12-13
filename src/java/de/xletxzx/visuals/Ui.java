package de.xletxzx.visuals;

import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/** Kleine Immediate-Mode-UI. Eingabe wird direkt per GLFW abgefragt (versionsunabhaengig). */
final class Ui {
    static GuiGraphics g;
    static Font font;
    static int mx, my;
    static boolean pressed, down, released, prev, rpressed, rprev;
    static String active;
    private static int cx0, cy0, cx1 = Integer.MAX_VALUE, cy1 = Integer.MAX_VALUE;

    static final int[] PALETTE = {
        0xFF8B3DFF, 0xFF3D7BFF, 0xFF22C3E6, 0xFF2ECC71, 0xFFF1C40F, 0xFFFF8A3D,
        0xFFFF3D5A, 0xFFFF5FB4, 0xFFFFFFFF, 0xFFB0B6C8, 0xFF3A4060, 0xFF0B0D18
    };

    static void begin(GuiGraphics gg, Font f, int x, int y) {
        g = gg; font = f; mx = x; my = y;
        long w = GLFW.glfwGetCurrentContext();
        boolean d = w != 0 && GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        pressed = d && !prev;
        released = !d && prev;
        down = d;
        prev = d;
        if (!d) active = null;
        // a scroll bar of the last frame was grabbed: it gets the click before anything behind it
        if (pressed) for (java.util.Map.Entry<String, int[]> b : BARS.entrySet()) {
            int[] r = b.getValue();
            if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) { active = b.getKey(); grab = Integer.MIN_VALUE; pressed = false; break; }
        }
        BARS.clear();
        boolean rd = w != 0 && GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        rpressed = rd && !rprev;
        rprev = rd;
        cx0 = 0; cy0 = 0; cx1 = Integer.MAX_VALUE; cy1 = Integer.MAX_VALUE;
        long now = System.nanoTime();
        frameDt = lastFrame == 0 ? 0.016f : Math.max(0.001f, Math.min(0.1f, (now - lastFrame) / 1.0e9f));
        lastFrame = now;
        if (ANIM.size() > 3000) ANIM.clear();
    }

    // ---------------------------------------------------------------- smooth animations
    private static long lastFrame;
    private static float frameDt = 0.016f;
    private static final java.util.Map<Long, float[]> ANIM = new java.util.HashMap<>();

    /** A value that glides to target (speed = how fast, ~12 = snappy). New keys start at the target. */
    static float anim(long key, float target, float speed) {
        float[] a = ANIM.get(key);
        if (a == null) { ANIM.put(key, new float[]{target}); return target; }
        a[0] += (target - a[0]) * Math.min(1f, frameDt * speed);
        if (Math.abs(target - a[0]) < 0.002f) a[0] = target;
        return a[0];
    }

    static long key(String kind, int x, int y) { return ((long) kind.hashCode() << 40) ^ ((long) x << 20) ^ (y & 0xFFFFF); }

    static void clip(int x, int y, int w, int h) {
        g.enableScissor(x, y, x + w, y + h);
        cx0 = x; cy0 = y; cx1 = x + w; cy1 = y + h;
    }

    static void unclip() {
        g.disableScissor();
        cx0 = 0; cy0 = 0; cx1 = Integer.MAX_VALUE; cy1 = Integer.MAX_VALUE;
    }

    static boolean hover(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h
            && mx >= cx0 && mx < cx1 && my >= cy0 && my < cy1;
    }

    static Config c() { return Config.get(); }
    static int accent() { return c().accent; }
    static int text() { return c().text; }
    static int muted() { return mix(c().text, c().bg, 0.45f); }
    static int panel() { return alpha(c().panel, Math.min(255, c().bgAlpha)); }
    static int bg() { return c().bg; }

    static int alpha(int argb, int a) { return (Math.max(0, Math.min(255, a)) << 24) | (argb & 0xFFFFFF); }

    static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int gr = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (gr << 8) | bl;
    }

    /** Rainbow color for the chroma option. offset shifts the hue. */
    static int rainbow(int offset) {
        float hue = (((System.currentTimeMillis() / 18) + offset) % 360) / 60f;
        int i = (int) hue;
        float f = hue - i, q = 1 - f;
        float r, g, b;
        switch (i % 6) {
            case 0: r = 1; g = f; b = 0; break;
            case 1: r = q; g = 1; b = 0; break;
            case 2: r = 0; g = 1; b = f; break;
            case 3: r = 0; g = q; b = 1; break;
            case 4: r = f; g = 0; b = 1; break;
            default: r = 1; g = 0; b = q; break;
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    static void fill(int x, int y, int w, int h, int color) { g.fill(x, y, x + w, y + h, color); }

    /** Rounded box with smooth corners (one picture per corner size, see XTitleScreen.round). */
    static void rrect(int x, int y, int w, int h, int r, int color) {
        if (Math.min(r, Math.min(w, h) / 2) <= 0) { if (w > 0 && h > 0) fill(x, y, w, h, color); return; }
        XTitleScreen.round(g, x, y, w, h, r, color, false);
    }

    /** The same with whole points only, for things that are drawn bigger or smaller (keystrokes on the HUD). */
    static void pixRect(int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) { fill(x, y, w, h, color); return; }
        // FPS: rows with no inset join the middle block, so a small rounded box is only a few fills
        int top = r;
        while (top > 0) {
            double dy = r - (top - 1) - 0.5;
            if (r - (int) Math.round(Math.sqrt((double) r * r - dy * dy)) != 0) break;
            top--;
        }
        fill(x, y + top, w, h - 2 * top, color);
        for (int i = 0; i < top; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt((double) r * r - dy * dy));
            fill(x + inset, y + i, w - 2 * inset, 1, color);
            fill(x + inset, y + h - 1 - i, w - 2 * inset, 1, color);
        }
    }

    static final String[] FONTS = {"Minecraft", "Minecraft Uniform", "Galactic", "Illager", "Unifont", "Poppins", "Poppins Bold", "Fira Sans", "Comic Relief", "Anonymous Pro", "Anton", "Archivo Black", "Crimson Text",
        "Roboto", "Roboto Light", "Roboto Medium", "Roboto Bold", "Roboto Black", "Roboto Condensed", "Roboto Italic",
        "Droid Sans", "Droid Sans Bold", "Droid Serif", "Droid Serif Bold", "Droid Serif Italic",
        "Fira Code", "Fira Code Bold", "JetBrains Mono", "JetBrains Mono ExtraBold", "JetBrains Mono Light", "Inter Tight Light",
        "Poppins Small", "Roboto Small", "Roboto Bold Small", "Fira Sans Small", "JetBrains Mono Small"};
    private static final String[] FONT_IDS = {null, "uniform", "alt", "illageralt", "include/unifont", "xletxzx:poppins", "xletxzx:poppinsb", "xletxzx:fira", "xletxzx:comic", "xletxzx:mono", "xletxzx:anton", "xletxzx:archivo", "xletxzx:crimson",
        "xletxzx:roboto", "xletxzx:robotol", "xletxzx:robotom", "xletxzx:robotob", "xletxzx:robotobl", "xletxzx:robotoc", "xletxzx:robotoi",
        "xletxzx:droid", "xletxzx:droidb", "xletxzx:droidserif", "xletxzx:droidserifb", "xletxzx:droidserifi",
        "xletxzx:firacode", "xletxzx:firacodeb", "xletxzx:jbmono", "xletxzx:jbmonoxb", "xletxzx:jbmonol", "xletxzx:intertight",
        "xletxzx:poppinss", "xletxzx:robotos", "xletxzx:robotobs", "xletxzx:firas", "xletxzx:jbmonos"};
    private static final net.minecraft.network.chat.Style[] FONT_STYLES = new net.minecraft.network.chat.Style[FONTS.length * 8];

    /** Style for the chosen menu font, or null for the plain default. */
    private static net.minecraft.network.chat.Style fontStyle() {
        Config c = Config.get();
        int i = Math.max(0, Math.min(FONTS.length - 1, c.font));
        if (i == 0 && !c.fontBold && !c.fontItalic && !c.fontUnderline) return null;
        int k = i * 8 + (c.fontBold ? 1 : 0) + (c.fontItalic ? 2 : 0) + (c.fontUnderline ? 4 : 0);
        if (FONT_STYLES[k] == null) {
            net.minecraft.network.chat.Style st = net.minecraft.network.chat.Style.EMPTY;
            if (FONT_IDS[i] != null) {
                st = st.withFont(de.xletxzx.visuals.V.font(
                    net.minecraft.resources.Identifier.parse(FONT_IDS[i])));
            }
            if (c.fontBold) st = st.withBold(true);
            if (c.fontItalic) st = st.withItalic(true);
            if (c.fontUnderline) st = st.withUnderlined(true);
            FONT_STYLES[k] = st;
        }
        return FONT_STYLES[k];
    }

    /** Text style for font number i with bold / italic / underline (null = plain Minecraft font). */
    static net.minecraft.network.chat.Style style(int i, boolean bold, boolean italic, boolean underline) {
        i = Math.max(0, Math.min(FONTS.length - 1, i));
        if (i == 0 && !bold && !italic && !underline) return null;
        net.minecraft.network.chat.Style st = net.minecraft.network.chat.Style.EMPTY;
        if (FONT_IDS[i] != null) st = st.withFont(de.xletxzx.visuals.V.font(net.minecraft.resources.Identifier.parse(FONT_IDS[i])));
        if (bold) st = st.withBold(true);
        if (italic) st = st.withItalic(true);
        if (underline) st = st.withUnderlined(true);
        return st;
    }

    /** Draws text in font number i (for the font picker previews). */
    static void sample(GuiGraphics gg, int i, String s, int x, int y, int color) {
        i = Math.max(0, Math.min(FONTS.length - 1, i));
        net.minecraft.network.chat.Style st = net.minecraft.network.chat.Style.EMPTY;
        if (FONT_IDS[i] != null) st = st.withFont(de.xletxzx.visuals.V.font(net.minecraft.resources.Identifier.parse(FONT_IDS[i])));
        gg.drawString(Minecraft.getInstance().font, net.minecraft.network.chat.Component.literal(s).withStyle(st), x, y, color, false);
    }

    static int w(String s) {
        s = Tr.t(s);
        net.minecraft.network.chat.Style st = fontStyle();
        return st == null ? font.width(s) : font.width(net.minecraft.network.chat.Component.literal(s).withStyle(st));
    }

    /** Own text colour (Settings): every white / grey text takes it, coloured and dark texts stay as they are. */
    static int tint(int color) {
        int own = look().textCol;
        if (own == 0 || color == c().text || color == muted()) return color;
        int r = (color >> 16) & 255, gr = (color >> 8) & 255, b = color & 255;
        int hi = Math.max(r, Math.max(gr, b)), lo = Math.min(r, Math.min(gr, b));
        if (hi < 90 || hi - lo > 48) return color;
        float f = hi / 255f;
        return (color & 0xFF000000) | ((int) (((own >> 16) & 255) * f) << 16) | ((int) (((own >> 8) & 255) * f) << 8) | (int) ((own & 255) * f);
    }

    static void text(String s, int x, int y, int color) {
        color = tint(color);
        s = Tr.t(s);
        net.minecraft.network.chat.Style st = fontStyle();
        if (st == null) g.drawString(font, s, x, y, color, false);
        else g.drawString(font, net.minecraft.network.chat.Component.literal(s).withStyle(st), x, y, color, false);
    }
    static void textR(String s, int right, int y, int color) { text(s, right - w(s), y, color); }
    static void textC(String s, int cx, int y, int color) { text(s, cx - w(s) / 2, y, color); }

    static String fit(String s, int maxW) {
        s = Tr.clean(s);   // before it is cut: never a piece of a path
        if (w(s) <= maxW) return s;
        while (s.length() > 1 && w(s + "...") > maxW) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    // ---------------------------------------------------------------- look
    private static de.xletxzx.visuals.menu.Config look() { return de.xletxzx.visuals.menu.Config.get(); }
    /** Corner size r, as round as chosen in Settings > Colours & background (6 = normal). */
    static int corner(int r) { return Math.round(r * look().corner / 6f); }

    static int surface() { return alpha(look().panelCol != 0 ? mix(look().panelCol, 0xFF000000, 0.35f) : mix(0xFF0C0E17, accent(), 0.05f), Math.min(255, c().bgAlpha + 30)); }
    static int surface2() { return alpha(look().panelCol != 0 ? look().panelCol : mix(0xFF171A28, accent(), 0.10f), Math.min(255, c().bgAlpha + 30)); }
    static int line() { return look().lineCol != 0 ? 0xFF000000 | look().lineCol : mix(0xFF2A2E44, accent(), 0.22f); }
    static int dim() { return 0xFF9A9CB8; }

    static void grad(int x, int y, int w, int h, int top, int bottom) { g.fillGradient(x, y, x + w, y + h, top, bottom); }

    static void border(int x, int y, int w, int h, int col) {
        fill(x, y, w, 1, col);
        fill(x, y + h - 1, w, 1, col);
        fill(x, y + 1, 1, h - 2, col);
        fill(x + w - 1, y + 1, 1, h - 2, col);
    }

    /** Rounded box with a 1 px outline (outline colour 0 = no outline). */
    static void outlined(int x, int y, int w, int h, int r, int fillCol, int outline) {
        if ((outline >>> 24) != 0) {
            rrect(x, y, w, h, r, outline);
            rrect(x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fillCol);
        } else {
            rrect(x, y, w, h, r, fillCol);
        }
    }

    /** Flat panel / tile: one calm surface, outline only on hover or selection. */
    static void card(int x, int y, int w, int h, boolean hover, boolean selected) {
        int a = Math.min(235, c().bgAlpha + 30);
        int base = alpha(hover ? mix(surface2(), 0xFFFFFFFF, 0.05f) : surface2(), a);
        int outline = selected ? accent() : hover ? alpha(mix(line(), accent(), 0.5f), 255) : alpha(line(), 120);
        outlined(x, y, w, h, corner(4), base, outline);
        // soft light from the top: a faint highlight line and a gentle fade
        if (w > 8 && h > 6) {
            fill(x + 3, y + 1, w - 6, 1, alpha(0xFFFFFFFF, hover ? 26 : 16));
            grad(x + 1, y + 2, w - 2, Math.max(1, h / 2 - 2), alpha(0xFFFFFFFF, hover ? 10 : 6), 0x00FFFFFF);
        }
    }

    static boolean button(String label, int x, int y, int w, int h, boolean selected) {
        boolean hv = hover(x, y, w, h);
        float ha = anim(key("btn" + label, x, y), hv ? 1f : 0f, 14f);
        if (selected) {
            int top = mix(accent(), 0xFFFFFFFF, 0.14f + 0.08f * ha), bot = mix(accent(), 0xFF000000, 0.18f);
            rrect(x, y, w, h, corner(4), top);
            if (h > 6) grad(x + 1, y + h / 2, w - 2, h - h / 2 - 1, alpha(top, 0), alpha(bot, 200));
            fill(x + 3, y + 1, w - 6, 1, alpha(0xFFFFFFFF, 60));
        } else {
            card(x, y, w, h, ha > 0.5f, false);
            if (ha > 0.01f) {   // accent glow fades in on hover
                int oc = alpha(accent(), (int) (150 * ha));
                fill(x + 3, y, w - 6, 1, oc); fill(x + 3, y + h - 1, w - 6, 1, oc);
                fill(x, y + 3, 1, h - 6, oc); fill(x + w - 1, y + 3, 1, h - 6, oc);
            }
        }
        // selected buttons are filled with the button colour: dark text on a light colour
        int ac = accent(), lum = (((ac >> 16) & 255) * 3 + ((ac >> 8) & 255) * 6 + (ac & 255)) / 10;
        int tc = selected ? (lum > 165 ? 0xFF10141C : 0xFFFFFFFF) : mix(0xFFD6D8E6, 0xFFFFFFFF, ha);
        String[] il = Icons.forLabel(label);
        // the text slides a little under the mouse (only as far as there is room)
        int sl = Math.round(Math.max(0, Math.min(look().slide, (w - w(label)) / 2 - 2)) * ha);
        if (il[0] == null || h < 9) textC(label, x + w / 2 + sl, y + (h - 8) / 2, tc);
        else {   // pixel icon (arrow, check, cross, plus ...) + the rest of the text
            String t = il[1];
            int tw = t.isEmpty() ? 0 : w(t) + 4;
            if (7 + tw > w - 4) { t = ""; tw = 0; }
            int ix = x + (w - 7 - tw) / 2 + sl, iy = y + (h - 7) / 2;
            int ic = "check".equals(il[0]) && !selected ? mix(Icons.color("check"), tc, 0.25f)
                : ("cross".equals(il[0]) || "trash".equals(il[0])) && ha > 0.3f && !selected ? Icons.color("cross") : tc;
            Icons.draw(g, il[0], ix, iy, ic);
            if (!t.isEmpty()) text(t, ix + 11, y + (h - 8) / 2, tc);
        }
        if (hv && pressed) { pressed = false; return true; }
        return false;
    }

    /** Small message box with a symbol in front (check = worked, cross = did not, ! = careful). */
    static void toastBox(String msg, int cx, int y, int radius, int textCol) {
        String ic = Icons.forMessage(msg);
        int tw = w(msg) + 16 + 11;
        int tx = cx - tw / 2;
        rrect(tx, y, tw, 16, radius, 0xEE0B0B14);
        fill(tx, y, 2, 16, ic == null ? accent() : Icons.color(ic));
        Icons.draw(g, ic, tx + 8, y + 4, Icons.color(ic));
        text(msg, tx + 19, y + 4, textCol);
    }

    /** Pill switch. Returns true when clicked (the caller flips the value). */
    static boolean toggle(int x, int y, boolean on) {
        int w = 24, h = 12;
        boolean hv = hover(x, y, w, h);
        float p = anim(key("tg", x, y), on ? 1f : 0f, 16f);
        float hp = anim(key("tgh", x, y), hv ? 1f : 0f, 14f);
        int off = mix(surface2(), 0xFFFFFFFF, 0.06f + 0.06f * hp);
        int onC = mix(accent(), 0xFFFFFFFF, 0.08f * hp);
        int track = mix(off, onC, p);
        rrect(x, y, w, h, h / 2, track);
        if (p > 0.02f) grad(x + 2, y + h / 2, w - 4, h / 2 - 1, 0x00000000, alpha(0xFF000000, (int) (50 * p)));
        int k = h - 4;
        int kx = Math.round(x + 2 + (w - k - 4) * p);
        rrect(kx, y + 3, k, k, k / 2, 0x40000000);   // small shadow under the knob
        rrect(kx, y + 2, k, k, k / 2, mix(0xFFB8BACB, 0xFFFFFFFF, p));
        if (p > 0.6f) Icons.tick(g, kx + 2, y + 4, alpha(mix(accent(), 0xFF000000, 0.2f), (int) (255 * Math.min(1f, (p - 0.6f) * 2.5f))));   // check = on
        if (hv && pressed) { pressed = false; return true; }
        return false;
    }

    /** Where each slider knob is drawn right now (0..1) - it glides, and follows the mouse exactly while dragging. */
    private static final java.util.Map<String, Float> KNOB = new java.util.HashMap<>();

    static int slider(String id, String label, String valueText, int x, int y, int w, int v, int min, int max) {
        return slider(id, label, valueText, x, y, w, v, min, max, 0);
    }

    /** Drag slider: grab it anywhere on the bar and pull it left / right. ticks > 1 = small marks for each step. */
    static int slider(String id, String label, String valueText, int x, int y, int w, int v, int min, int max, int ticks) {
        text(label, x, y, text());
        int ty = y + 14;
        boolean barHover = hover(x - 4, ty - 6, w + 8, 15);
        if (pressed && barHover) { active = id; pressed = false; }
        boolean drag = id.equals(active) && down;
        float target = max == min ? 0f : Math.max(0f, Math.min(1f, (v - min) / (float) (max - min)));
        if (drag) {
            float nf = Math.max(0f, Math.min(1f, (mx - x) / (float) w));
            v = min + Math.round(nf * (max - min));
            target = nf;
        }
        Float k = KNOB.get(id);
        float pos = (k == null || drag) ? target : k + (target - k) * 0.35f;
        if (Math.abs(pos - target) < 0.002f) pos = target;
        KNOB.put(id, pos);
        textR(valueText, x + w, y, drag ? text() : muted());
        float sh = anim(key("slh" + id, 0, 0), barHover || drag ? 1f : 0f, 14f);
        rrect(x, ty - 1, w, 5, 2, mix(surface2(), 0xFFFFFFFF, 0.06f + 0.07f * sh));
        if (ticks > 1) {
            for (int i = 0; i < ticks; i++) {
                int tx = x + Math.round(i * (w - 1) / (float) (ticks - 1));
                fill(tx, ty - 2, 1, 7, alpha(text(), 70));
            }
        }
        int fw = Math.max(4, Math.round(w * pos));
        rrect(x, ty - 1, fw, 5, 2, mix(accent(), 0xFF000000, 0.15f));
        rrect(x, ty - 1, fw, 3, 1, mix(accent(), 0xFFFFFFFF, 0.12f));
        int kx = x + fw;
        int kr = 4 + Math.round(sh);
        rrect(kx - kr - 1, ty + 2 - kr, kr * 2 + 2, kr * 2 + 2, kr + 1, alpha(accent(), (int) (90 + 120 * sh)));   // ring
        rrect(kx - kr, ty + 3 - kr, kr * 2, kr * 2, kr, 0x50000000);
        rrect(kx - kr, ty + 2 - kr, kr * 2, kr * 2, kr, 0xFFFFFFFF);
        return v;
    }

    /** Scroll bars of this frame: id -> {x, y, w, h} where they can be grabbed. */
    private static final java.util.Map<String, int[]> BARS = new java.util.LinkedHashMap<>();
    private static int grab;   // where on the bar the mouse holds it

    /**
     * Scroll bar that can be pulled up and down with the mouse (a click next to the knob jumps there).
     * x = left edge of the 2 wide bar, top / h = its track, max = how far can be scrolled. Returns the new scroll.
     */
    static int vbar(String id, int x, int top, int h, int scroll, int max) {
        if (max <= 0 || h <= 4) return Math.max(0, Math.min(Math.max(0, max), scroll));
        id = "bar:" + id;
        BARS.put(id, new int[]{x - 3, top, 8, h});
        int bh = Math.min(h - 2, Math.max(18, h * h / (h + max)));
        boolean drag = id.equals(active) && down;
        int by = top + Math.round((h - bh) * (scroll / (float) max));
        if (drag) {
            if (grab == Integer.MIN_VALUE) grab = my >= by && my < by + bh ? my - by : bh / 2;
            scroll = Math.round((my - grab - top) / (float) (h - bh) * max);
            scroll = Math.max(0, Math.min(max, scroll));
            by = top + Math.round((h - bh) * (scroll / (float) max));
        }
        float v = anim(key(id, 0, 0), drag || hover(x - 3, top, 8, h) ? 1f : 0f, 14f);
        int wide = Math.round(v * 2);                       // gets a little thicker under the mouse
        if (v > 0.02f) rrect(x, top, 2, h, 1, alpha(0xFFFFFFFF, (int) (26 * v)));
        rrect(x - wide / 2, by, 2 + wide, bh, 1 + wide / 2, alpha(mix(accent(), 0xFFFFFFFF, 0.25f * v), 200 + (int) (55 * v)));
        return scroll;
    }

    /** Pick one of a few options by pulling the knob left / right (instead of < > buttons). */
    static int choice(String id, String label, String[] opts, int v, int x, int y, int w) {
        int n = opts.length;
        v = Math.max(0, Math.min(n - 1, v));
        return slider(id, label, opts[v], x, y, w, v, 0, Math.max(1, n - 1), n <= 16 ? n : 0);
    }

    /** Small open / closed arrow (drawn with pixels, so it looks the same in every font). */
    static void chevron(int x, int y, boolean open, int col) {
        if (Emoji.has("i_chevdown")) { if (open) Emoji.draw(g, "i_chevdown", x - 1, y - 2.5f, 9, col); else Emoji.draw(g, "i_chevright", x - 2.5f, y - 1, 9, col); return; }
        if (open) { for (int i = 0; i < 4; i++) fill(x + i, y + i, 7 - 2 * i, 1, col); }
        else { for (int i = 0; i < 4; i++) fill(x + i, y + i, 1, 7 - 2 * i, col); }
    }

    private static final java.util.Map<String, float[]> PICK = new java.util.HashMap<>();

    static int hsv(float h, float s, float v) {
        h = ((h % 1f) + 1f) % 1f * 6f;
        int i = (int) h;
        float f = h - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        float r, g, b;
        switch (i % 6) {
            case 0: r = v; g = t; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = t; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = t; g = p; b = v; break;
            default: r = v; g = p; b = q; break;
        }
        return 0xFF000000 | ((int) (r * 255 + 0.5f) << 16) | ((int) (g * 255 + 0.5f) << 8) | (int) (b * 255 + 0.5f);
    }

    static float[] toHsv(int argb) {
        float r = ((argb >> 16) & 255) / 255f, g = ((argb >> 8) & 255) / 255f, b = (argb & 255) / 255f;
        float mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b)), d = mx - mn, h = 0;
        if (d > 0) {
            if (mx == r) h = ((g - b) / d) % 6f;
            else if (mx == g) h = (b - r) / d + 2f;
            else h = (r - g) / d + 4f;
            h /= 6f;
            if (h < 0) h += 1f;
        }
        return new float[]{h, mx == 0 ? 0 : d / mx, mx};
    }

    /** Colour picker (square, hue bar, New/Before, hex, palette dots). Returns the (new) colour. Height ~ 120. */
    static int colorEditor(String id, int x, int y, int w, int argb) {
        float[] st = PICK.get(id);
        if (st == null) { st = new float[8]; PICK.put(id, st); }
        int cur = argb & 0xFFFFFF;
        if (st[7] == 0f || (int) st[3] != cur) {
            // external change (or first use): resync HSV and remember "before"
            if (st[7] == 0f) st[4] = cur;
            float[] n = toHsv(argb);
            if (st[7] == 0f || (int) st[3] != cur) { st[0] = n[0]; st[1] = n[1]; st[2] = n[2]; }
            st[3] = cur; st[7] = 1f;
        }
        int panelW = 64, barW = 10, gap = 6;
        int sw = Math.max(40, w - panelW - barW - gap * 2);
        int sh = 96;
        // saturation / value square
        int step = 2;
        for (int cx = 0; cx < sw; cx += step) {
            float s = Math.min(1f, (cx + step / 2f) / sw);
            grad(x + cx, y, Math.min(step, sw - cx), sh, hsv(st[0], s, 1f), 0xFF000000);
        }
        border(x - 1, y - 1, sw + 2, sh + 2, 0xFF000000);
        int hx = x + sw + gap;
        for (int i = 0; i < 6; i++) {
            int y0 = y + i * sh / 6, y1 = y + (i + 1) * sh / 6;
            grad(hx, y0, barW, y1 - y0, hsv(i / 6f, 1, 1), hsv((i + 1) / 6f, 1, 1));
        }
        border(hx - 1, y - 1, barW + 2, sh + 2, 0xFF000000);
        boolean ch = false;
        if (pressed && hover(x, y, sw, sh)) active = id + "sv";
        if (pressed && hover(hx - 2, y, barW + 4, sh)) active = id + "hu";
        if (down && (id + "sv").equals(active)) {
            st[1] = Math.max(0f, Math.min(1f, (mx - x) / (float) (sw - 1)));
            st[2] = 1f - Math.max(0f, Math.min(1f, (my - y) / (float) (sh - 1)));
            ch = true;
        }
        if (down && (id + "hu").equals(active)) {
            st[0] = Math.max(0f, Math.min(0.9999f, (my - y) / (float) (sh - 1)));
            ch = true;
        }
        // markers
        int mxp = x + (int) (st[1] * (sw - 1)), myp = y + (int) ((1f - st[2]) * (sh - 1));
        border(mxp - 3, myp - 3, 7, 7, 0xFF000000);
        border(mxp - 2, myp - 2, 5, 5, 0xFFFFFFFF);
        int hy = y + (int) (st[0] * (sh - 1));
        fill(hx - 2, hy - 1, barW + 4, 3, 0xFF000000);
        fill(hx - 1, hy, barW + 2, 1, 0xFFFFFFFF);
        // palette dots: click -> take that colour
        int out = ch ? hsv(st[0], st[1], st[2]) : argb;
        int px = hx + barW + gap, pw = x + w - px;
        text("New", px, y, muted());
        rrect(px, y + 10, pw, 14, 3, 0xFF000000 | (out & 0xFFFFFF));
        text("Before", px, y + 30, muted());
        rrect(px, y + 40, pw, 14, 3, 0xFF000000 | ((int) st[4] & 0xFFFFFF));
        if (hover(px, y + 40, pw, 14) && pressed) { out = 0xFF000000 | ((int) st[4] & 0xFFFFFF); float[] n = toHsv(out); st[0] = n[0]; st[1] = n[1]; st[2] = n[2]; pressed = false; }
        rrect(px, y + 62, pw, 16, 3, 0xFF0B0D18);
        text(String.format("#%06X", out & 0xFFFFFF), px + 4, y + 66, 0xFFFFFFFF);
        int cols = Math.max(6, Math.min(PALETTE.length, w / 14));
        int dx = (w - 10) / Math.max(1, PALETTE.length - 1);
        dx = Math.min(dx, 16);
        for (int i = 0; i < PALETTE.length; i++) {
            int sx = x + i * dx, sy = y + sh + 8;
            boolean sel = (PALETTE[i] & 0xFFFFFF) == (out & 0xFFFFFF);
            if (sel) rrect(sx - 1, sy - 1, 12, 12, 6, 0xFFFFFFFF);
            rrect(sx, sy, 10, 10, 5, PALETTE[i]);
            if (hover(sx, sy, 10, 10) && pressed) {
                out = PALETTE[i]; float[] n = toHsv(out); st[0] = n[0]; st[1] = n[1]; st[2] = n[2]; pressed = false;
            }
        }
        out = 0xFF000000 | (out & 0xFFFFFF);
        st[3] = out & 0xFFFFFF;
        return out;
    }
}
