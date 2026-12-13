package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** The Presets page: save a setup, share it, apply it. */
final class PresetsPanel {
    static String name = "";
    private static int colorIdx;
    private static boolean keepTex;
    private static String msg = "";
    private static long msgUntil;
    private static int scroll, maxScroll;
    private static boolean opened;

    static final int[] COLORS = {0xFF8B3DFF, 0xFF5B8DEF, 0xFF1FB5A8, 0xFF4CC94C, 0xFFF0A030, 0xFFE04848, 0xFFE8608A, 0xFFE6E6E6};

    private PresetsPanel() {}

    private static void say(String s) { msg = s; msgUntil = System.currentTimeMillis() + 3500; }

    static void scrollBy(double amount) { scroll = (int) Math.max(0, Math.min(maxScroll, scroll - amount * 24)); }

    /** Text typed into the code field. */
    static String code = "";
    /** 0 = save your setup, 1 = use a code. */
    private static int mode;

    static void render(int x, int y, int w, int h) {
        if (!opened) { opened = true; Presets.refresh(); }
        ExtrasPanel.ctxOn = false;
        Config c = Config.get();
        int lw = Math.max(220, Math.min(280, w * 38 / 100));

        // ------------------------------------------------ left: save / use a code
        Ui.card(x, y + 4, lw, h - 8, false, false);
        int px = x + 10, pw = lw - 20, py = y + 12;
        int half = (pw - 4) / 2;
        if (Ui.button("Save setup", px, py, half, 18, mode == 0)) mode = 0;
        if (Ui.button("Use a code", px + half + 4, py, pw - half - 4, 18, mode == 1)) mode = 1;
        py += 28;
        if (mode == 0) {
            Ui.text("Name", px, py, Ui.muted());
            py += 11;
            ExtrasPanel.ctxOn = true; ExtrasPanel.ctxId = "preset"; ExtrasPanel.ctxHint = "e.g. Crystal PvP";
            ExtrasPanel.ctxX = px; ExtrasPanel.ctxY = py; ExtrasPanel.ctxW = pw;
            py += 24;
            Ui.text("Colour", px, py, Ui.muted());
            py += 12;
            for (int i = 0; i < COLORS.length; i++) {
                int cx = px + 7 + i * 18, cy = py + 7;
                boolean hv = Ui.hover(cx - 7, cy - 7, 14, 14);
                if (i == colorIdx) Ui.rrect(cx - 7, cy - 7, 14, 14, 7, 0xFFFFFFFF);
                Ui.rrect(cx - 5, cy - 5, 10, 10, 5, COLORS[i]);
                if (hv && Ui.pressed) { Ui.pressed = false; colorIdx = i; }
            }
            py += 22;
            Ui.text("Also save my TXT textures", px, py + 3, Ui.text());
            if (Ui.toggle(px + pw - 26, py, keepTex)) keepTex = !keepTex;
            py += 24;
            boolean ok = !name.trim().isEmpty();
            if (Ui.button(ok ? "Save preset" : "Type a name first", px, py, pw, 20, ok) && ok) {
                String n = Presets.save(name, COLORS[colorIdx], keepTex);
                if (n != null) { say("Saved: " + n); name = ""; } else say("Could not save.");
            }
            py += 30;
        } else {
            Ui.text("Type or paste a code here:", px, py, Ui.muted());
            py += 11;
            ExtrasPanel.ctxOn = true; ExtrasPanel.ctxId = "pcode"; ExtrasPanel.ctxHint = "XS2:...";
            ExtrasPanel.ctxX = px; ExtrasPanel.ctxY = py; ExtrasPanel.ctxW = pw;
            py += 24;
            boolean ok = !code.trim().isEmpty();
            if (Ui.button("Use code", px, py, pw, 20, ok) && ok) { say(Presets.useCode(code)); code = ""; }
            py += 24;
            if (Ui.button("Paste from clipboard and use", px, py, pw, 18, false)) say(Presets.useCode(Minecraft.getInstance().keyboardHandler.getClipboard()));
            py += 26;
            Ui.text(Ui.fit("Works for a whole preset (\"Code\" on a preset)", pw), px, py, Ui.dim()); py += 11;
            Ui.text(Ui.fit("and one Extras page (\"Copy code\" there)", pw), px, py, Ui.dim()); py += 18;
        }
        Ui.fill(px, py, pw, 1, Ui.line());
        py += 10;
        int hw = (pw - 6) / 2;
        if (Ui.button("Import file", px, py, hw, 18, false)) importFile();
        if (Ui.button("Open folder", px + hw + 6, py, hw, 18, false)) OpenUtil.open(Presets.dir());
        py += 24;
        // the whole mod as you set it up (everything except the TXT textures) as one code
        if (Ui.button("All Presets", px, py, pw, 20, true)) {
            String all = Presets.allCode();
            if (all != null) { Minecraft.getInstance().keyboardHandler.setClipboard(all); say("Your whole setup is copied as a code (no textures)."); }
            else say("Could not make the code.");
        }
        py += 30;
        Ui.text("At game start, load", px, py, Ui.muted());
        py += 13;
        String[] modes = {"Nothing", "Last used", "Default"};
        int sw = (pw - 4) / 3;
        for (int i = 0; i < 3; i++) {
            if (Ui.button(modes[i], px + i * (sw + 2), py, sw, 16, c.presetStart == i)) { c.presetStart = i; Config.save(); }
        }
        py += 24;
        if (System.currentTimeMillis() < msgUntil) {
            Ui.rrect(px, py, pw, 16, 3, Ui.alpha(Ui.accent(), 60));
            Ui.text(Ui.fit(msg, pw - 8), px + 4, py + 4, 0xFFFFFFFF);
        }

        // ------------------------------------------------ right: your presets as cards
        int rx = x + lw + 12, rw = w - lw - 12;
        List<Presets.Entry> list = Presets.list();
        Ui.text("Your presets", rx, y + 6, Ui.text());
        Ui.textR(list.size() + (list.size() == 1 ? " preset" : " presets"), rx + rw, y + 6, Ui.muted());
        int top = y + 22;
        if (list.isEmpty()) {
            Ui.card(rx, top, rw, 70, false, false);
            Ui.textC("No presets yet", rx + rw / 2, top + 20, 0xFFFFFFFF);
            Ui.textC("Save your setup on the left, or use a code.", rx + rw / 2, top + 36, Ui.muted());
            return;
        }
        int cols = rw >= 420 ? 2 : 1, gap = 8;
        int cw = (rw - gap * (cols - 1)) / cols, ch = 76;
        int rows = (list.size() + cols - 1) / cols;
        int viewH = h - (top - y) - 4;
        maxScroll = Math.max(0, rows * (ch + gap) - gap - viewH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        Ui.clip(rx - 2, top, rw + 4, viewH);
        String del = null, app = null, shr = null;
        for (int i = 0; i < list.size(); i++) {
            Presets.Entry e = list.get(i);
            int cx = rx + (i % cols) * (cw + gap), cy = top + (i / cols) * (ch + gap) - scroll;
            if (cy + ch < top || cy > top + viewH) continue;
            boolean last = e.name.equals(c.presetLast), def = e.name.equals(c.presetDefault);
            Ui.card(cx, cy, cw, ch, Ui.hover(cx, cy, cw, ch), last);
            // coloured top band with the name
            Ui.grad(cx + 1, cy + 1, cw - 2, 20, e.color, Ui.alpha(e.color, 60));
            Ui.text(Ui.fit(e.name, cw - 40), cx + 8, cy + 7, 0xFFFFFFFF);
            // star = loaded at game start
            boolean hs = Ui.hover(cx + cw - 22, cy + 3, 18, 16);
            Ui.text(def ? "★" : "☆", cx + cw - 17, cy + 7, def ? 0xFFFFD43B : (hs ? 0xFFFFFFFF : 0xAAFFFFFF));
            if (hs && Ui.pressed) { Ui.pressed = false; c.presetDefault = def ? "" : e.name; Config.save(); }
            // chips
            int chx = cx + 8, chy = cy + 27;
            chx = chip(e.modules + " HUD", chx, chy, 0xFF2A2E42);
            if (e.textures) chx = chip("TXT", chx, chy, 0xFF2A2E42);
            if (last) chx = chip("in use", chx, chy, Ui.alpha(Ui.accent(), 140));
            if (def) chip("default", chx, chy, 0xFF5A4A10);
            // buttons
            int by = cy + ch - 24, bw3 = (cw - 16 - 30) / 2;
            if (Ui.button("Apply", cx + 8, by, bw3, 18, true)) app = e.name;
            if (Ui.button("Code", cx + 12 + bw3, by, bw3, 18, false)) shr = e.name;
            if (Ui.button("X", cx + cw - 30, by, 22, 18, false)) del = e.name;
        }
        Ui.unclip();
        scroll = Ui.vbar("pres", rx + rw + 3, top, viewH, scroll, maxScroll);
        if (app != null) say(Presets.apply(app) ? "Applied: " + app : "Could not apply.");
        if (shr != null) {
            String sc = Presets.share(shr);
            if (sc != null) { Minecraft.getInstance().keyboardHandler.setClipboard(sc); say("Code copied - paste it under \"Use a code\"."); }
        }
        if (del != null) { Presets.delete(del); say("Deleted: " + del); }
    }

    private static int chip(String s, int x, int y, int bg) {
        int w = Ui.w(s) + 10;
        Ui.rrect(x, y, w, 13, 3, bg);
        Ui.text(s, x + 5, y + 3, 0xFFDDDDEE);
        return x + w + 4;
    }

    private static void importFile() {
        Thread t = new Thread(() -> {
            try {
                java.awt.FileDialog d = new java.awt.FileDialog((java.awt.Frame) null, "Import preset", java.awt.FileDialog.LOAD);
                d.setVisible(true);
                String f = d.getFile();
                if (f == null) return;
                String s = Files.readString(Path.of(d.getDirectory(), f));
                Minecraft.getInstance().execute(() -> {
                    String n = Presets.importText(s);
                    say(n != null ? "Imported: " + n : "That file is not a preset.");
                });
            } catch (Throwable e) {
                Minecraft.getInstance().execute(() -> say("The file window is not available."));
            }
        }, "XLetxzX-PresetFile");
        t.setDaemon(true);
        t.start();
    }
}
