package de.xletxzx.visuals;

import de.xletxzx.visuals.menu.Config;
import de.xletxzx.visuals.menu.MenuScreen;

/** Settings > Colours & background: every colour of the menu and how the background, panels and buttons look. */
final class LookPanel {
    private LookPanel() {}

    private static final String[] PARTS = {"Buttons", "Panels", "Lines", "Text", "Name left", "Name right", "Background top", "Background bottom"};
    private static final String[] FX = {"Nothing", "Squares", "Snow", "Stars", "Rain"};
    private static int sel, scroll, max;

    private static int get(Config c, int i) {
        switch (i) {
            case 0: return c.btnColor == 0 ? 0 : 0xFF000000 | c.btnColor;
            case 1: return c.panelCol;
            case 2: return c.lineCol;
            case 3: return c.textCol;
            case 4: return c.nameCol1;
            case 5: return c.nameCol2;
            case 6: return c.bgCol1;
            default: return c.bgCol2;
        }
    }

    private static void set(Config c, int i, int v) {
        switch (i) {
            case 0: c.btnColor = v == 0 ? 0 : Math.max(1, v & 0xFFFFFF); break;
            case 1: c.panelCol = v; break;
            case 2: c.lineCol = v; break;
            case 3: c.textCol = v; break;
            case 4: c.nameCol1 = v; break;
            case 5: c.nameCol2 = v; break;
            case 6: c.bgCol1 = v; break;
            default: c.bgCol2 = v;
        }
    }

    /** The colour that is used right now, also when it is automatic. */
    private static int shown(Config c, int i) {
        int v = get(c, i);
        if (v != 0) return 0xFF000000 | v;
        switch (i) {
            case 0: return 0xFF000000 | Ui.accent();
            case 1: return 0xFF000000 | Ui.surface2();
            case 2: return 0xFF000000 | Ui.line();
            case 3: return 0xFFFFFFFF;
            case 4: return 0xFFFF7EC8;
            case 5: return 0xFFB47CFF;
            case 7: return shown(c, 6);
            default: return 0xFF000000;
        }
    }

    static void scroll(double amount) { scroll = Math.max(0, Math.min(max, scroll - (int) (amount * 24))); }

    private static int head(String s, int x, int y, int w) {
        String em = Emoji.forSection(s);
        int ox = em == null ? 0 : 20;
        if (em != null) Emoji.draw(Ui.g, em, x, y - 4, 16);
        Ui.text(s, x + ox, y, Ui.accent());
        int e = x + ox + Ui.w(s) + 8;
        if (e < x + w) Ui.fill(e, y + 4, x + w - e, 1, 0x28FFFFFF);
        return y + 15;
    }

    private static int sl(String id, String label, int v, int min, int max, String unit, int x, int y, int w) {
        return Ui.slider("look" + id, label, v + unit, x, y, w, v, min, max);
    }

    static void render(int x, int y0, int w, int h) {
        Config c = Config.get();
        Ui.clip(x - 2, y0 - 2, w + 6, h + 4);
        w -= 6;
        int y = y0 - scroll;

        // ---------------- colours: pick a part, then its colour
        y = head("COLOURS", x, y, w);
        int px = x;
        for (int i = 0; i < PARTS.length; i++) {
            int cw = Ui.w(PARTS[i]) + 22;
            if (px > x && px + cw > x + w) { px = x; y += 20; }
            boolean hv = Ui.hover(px, y, cw, 17), on = sel == i;
            Ui.card(px, y, cw, 17, hv, on);
            Ui.rrect(px + 4, y + 4, 9, 9, 4, 0x80FFFFFF);
            Ui.rrect(px + 5, y + 5, 7, 7, 3, shown(c, i));
            Ui.text(PARTS[i], px + 16, y + 5, on || hv ? 0xFFFFFFFF : 0xFFC8CAD8);
            if (hv && Ui.pressed) { Ui.pressed = false; sel = i; }
            px += cw + 4;
        }
        y += 25;
        int before = shown(c, sel), now = Ui.colorEditor("look" + sel, x, y, w, before);
        if ((now & 0xFFFFFF) != (before & 0xFFFFFF)) set(c, sel, 0xFF000000 | now);
        y += 124;
        int hw = (w - 6) / 2;
        if (Ui.button(get(c, sel) == 0 ? "This colour: automatic" : "Make automatic", x, y, hw, 17, false)) { set(c, sel, 0); Config.save(); }
        if (Ui.button("Reset all colours", x + hw + 6, y, w - hw - 6, 17, false)) { c.resetColours(); Config.save(); }
        y += 28;

        // ---------------- background
        y = head("BACKGROUND", x, y, w);
        if (Ui.button("Use the start background (stars)", x, y, w, 17, false)) { MenuScreen.useClearBackground(); c.startBackground(); Config.save(); }
        y += 26;
        if (!MenuScreen.clearBackground()) {   // a picture or an animated background from the Look page is on
            Ui.text(Ui.fit("A picture or animated background is on.", w), x, y, Ui.muted());
            y += 12;
            if (Ui.button("Make the background see-through", x, y, w, 17, true)) MenuScreen.useClearBackground();
            y += 26;
        } else {
            c.bgDark = 100 - sl("drk", "See-through", 100 - c.bgDark, 0, 100, " %", x, y, w); y += 27;
            c.bgBlur = sl("blr", "Blur the game behind", c.bgBlur, 0, 10, "", x, y, w); y += 27;
            c.bgFx = Ui.choice("lookfx", "Effect", FX, c.bgFx, x, y, w); y += 27;
            if (c.bgFx > 0) { c.bgFxAmount = sl("fxa", "Effect amount", c.bgFxAmount, 5, 100, " %", x, y, w); y += 27; }
        }
        c.bgShade = sl("shd", "Shade at the top and bottom", c.bgShade, 0, 100, " %", x, y, w); y += 32;

        // ---------------- panels and buttons
        y = head("PANELS & BUTTONS", x, y, w);
        int alpha = de.xletxzx.visuals.Config.get().bgAlpha;   // shared with EXTRAS and TXT
        int pa = Math.round(alpha * 100 / 255f), np = sl("pan", "Panels: how solid", pa, 10, 100, " %", x, y, w);
        if (np != pa) Bridge.setMenuAlpha(Math.round(np * 255 / 100f));
        y += 27;
        c.glass = sl("gls", "Buttons: how solid", c.glass, 0, 100, " %", x, y, w); y += 27;
        c.lineAlpha = sl("lin", "Outlines", c.lineAlpha, 0, 100, " %", x, y, w); y += 27;
        c.corner = sl("cor", "Round corners", c.corner, 0, 10, "", x, y, w); y += 27;
        c.slide = sl("sld", "Slide under the mouse", c.slide, 0, 10, "", x, y, w); y += 30;
        if (Ui.button("Reset background & panels", x, y, w, 17, false)) { c.resetBackground(); Bridge.setMenuAlpha(255); Config.save(); }
        y += 22;

        Ui.unclip();
        max = Math.max(0, y + scroll - (y0 + h));
        scroll = Math.max(0, Math.min(max, scroll));
        scroll = Ui.vbar("look", x + w + 3, y0, h, scroll, max);
        if (Ui.released) Config.save();
    }
}
