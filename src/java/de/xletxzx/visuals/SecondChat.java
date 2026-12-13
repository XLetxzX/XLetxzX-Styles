package de.xletxzx.visuals;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Second Chat: extra chat windows on the screen. Every window has rules; an incoming message that matches at least
 * one rule of a window is shown in that window (and, if wanted, no longer in the normal chat). A rule can be only for
 * one server. While the chat is open the windows show everything and can be dragged with the mouse.
 */
final class SecondChat {
    private SecondChat() {}

    static final String[] MODES = {"Contains", "Starts with", "From player", "Regex"};
    private static final int MAX = 100;          // lines kept per window
    private static final int LH = 9;             // line height

    private record Line(Component text, long time) {}

    /** window index -> its messages (newest last) */
    private static final Map<Integer, ArrayDeque<Line>> LINES = new HashMap<>();
    private static final Map<String, Pattern> REGEX = new HashMap<>();

    static void register() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register((msg, signed, sender, params, ts) -> {
            String from = "";
            try { from = params.name().getString(); } catch (Throwable ignored) {}
            return route(msg, from);
        });
        ClientReceiveMessageEvents.ALLOW_GAME.register((msg, overlay) -> {
            if (overlay) return true;
            boolean keep = route(msg, "");
            if (!keep) { try { XLetxzXVisuals.onChat(msg.getString()); } catch (Throwable ignored) {} }   // other features still see it
            return keep;
        });
    }

    /** Puts the message into every matching window. Returns false when it should not be in the normal chat. */
    private static boolean route(Component msg, String from) {
        try {
            Config.SChat c = Config.get().schat;
            if (!c.on || msg == null) return true;
            String plain = msg.getString();
            String server = Waypoints.worldKey(Minecraft.getInstance()).toLowerCase();
            boolean keep = true;
            long now = System.currentTimeMillis();
            for (int i = 0; i < c.wins.size(); i++) {
                Config.SWin w = c.wins.get(i);
                if (!matches(w, plain, from, server)) continue;
                ArrayDeque<Line> q = LINES.computeIfAbsent(i, k -> new ArrayDeque<>());
                q.addLast(new Line(ChatIcons.decorate(msg), now));
                while (q.size() > MAX) q.removeFirst();
                if (w.removeFromMain) keep = false;
            }
            return keep;
        } catch (Throwable t) {
            return true;
        }
    }

    private static boolean matches(Config.SWin w, String plain, String from, String server) {
        for (Config.SRule r : w.rules) {
            if (r.text == null || r.text.isBlank()) continue;
            if (r.server != null && !r.server.isBlank() && !server.contains(r.server.trim().toLowerCase())) continue;
            if (rule(r, plain, from)) return true;
        }
        return false;
    }

    static boolean rule(Config.SRule r, String plain, String from) {
        String t = r.text;
        String p = r.caseSens ? plain : plain.toLowerCase();
        String tt = r.caseSens ? t : t.toLowerCase();
        switch (r.mode) {
            case 1: return p.startsWith(tt);
            case 2: {   // from a player: the real sender, or "<Name>", "Name:", "Name »" at the start of the line
                String f = r.caseSens ? from : from.toLowerCase();
                if (!f.isEmpty() && (f.equals(tt) || f.contains(tt))) return true;
                int cut = Math.min(p.length(), 48);
                int at = p.substring(0, cut).indexOf(tt);
                if (at < 0) return false;
                String after = p.substring(at + tt.length()).trim();
                return after.startsWith(">") || after.startsWith(":") || after.startsWith("»") || after.startsWith("]") || after.startsWith("|") || after.startsWith("→");
            }
            case 3: {
                try {
                    String key = (r.caseSens ? "1" : "0") + t;
                    Pattern pt = REGEX.get(key);
                    if (pt == null) { pt = Pattern.compile(t, r.caseSens ? 0 : Pattern.CASE_INSENSITIVE); if (REGEX.size() > 200) REGEX.clear(); REGEX.put(key, pt); }
                    return pt.matcher(plain).find();
                } catch (Exception e) { return false; }
            }
            default: return p.contains(tt);
        }
    }

    /** True when the regex can be used (for the editor). */
    static boolean validRegex(String s) {
        try { Pattern.compile(s); return true; } catch (Exception e) { return false; }
    }

    /** Clears the messages of all windows (after a window was deleted the numbers move). */
    static void clear() { LINES.clear(); }

    /** Screen rect of a window: x, y, w, h (h = all its lines). */
    static int[] rect(Config.SWin w, int sw, int sh) {
        int ww = Math.max(80, Math.min(sw - 4, w.width));
        int hh = Math.max(3, Math.min(30, w.lines)) * LH + 4;
        int x = w.x < 0 ? sw - ww - 4 : Math.min(w.x, Math.max(0, sw - ww));
        int y = w.y < 0 ? sh - 48 - hh : Math.min(w.y, Math.max(0, sh - hh));
        return new int[]{x, y, ww, hh};
    }

    /** Draws every visible window (on the HUD, every frame). */
    static void render(GuiGraphics g) {
        Config.SChat c = Config.get().schat;
        if (!c.on || c.wins.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (V.hideGui(mc)) return;
        boolean open = V.screen(mc) instanceof ChatScreen;
        if (!open && Ego.hidden(ExtrasPanel.SCHAT)) return;
        Font f = mc.font;
        int sw = g.guiWidth(), sh = g.guiHeight();
        long now = System.currentTimeMillis();
        for (int i = 0; i < c.wins.size(); i++) {
            Config.SWin w = c.wins.get(i);
            if (!w.visible) continue;
            int[] r = rect(w, sw, sh);
            int maxLines = Math.max(3, Math.min(30, w.lines));
            // the wrapped lines, newest at the bottom
            List<FormattedCharSequence> rows = new ArrayList<>();
            List<Float> alpha = new ArrayList<>();
            ArrayDeque<Line> q = LINES.get(i);
            if (q != null) {
                var it = q.descendingIterator();
                while (it.hasNext() && rows.size() < maxLines) {
                    Line l = it.next();
                    float a = 1f;
                    if (!open && w.fade > 0) {
                        long age = now - l.time();
                        long life = w.fade * 1000L;
                        if (age > life) break;   // older ones are faded too
                        if (age > life - 1000) a = (life - age) / 1000f;
                    }
                    Component text = l.text();
                    if (w.time) {
                        java.time.LocalTime lt = java.time.Instant.ofEpochMilli(l.time()).atZone(java.time.ZoneId.systemDefault()).toLocalTime();
                        text = Component.literal(String.format("§7[%02d:%02d] §r", lt.getHour(), lt.getMinute())).append(text);
                    }
                    List<FormattedCharSequence> wrapped = f.split(text, r[2] - 6);
                    for (int k = wrapped.size() - 1; k >= 0 && rows.size() < maxLines; k--) { rows.add(wrapped.get(k)); alpha.add(a); }
                }
            }
            if (open) {   // open chat: the whole box and its name, so you can see and drag it
                Tone.fill(g, r[0], r[1], r[0] + r[2], r[1] + r[3], Ui.alpha(0xFF000000, Math.max(60, w.bg * 255 / 100)));
                String nm = w.name == null || w.name.isBlank() ? "Second Chat " + (i + 1) : w.name;
                Tone.text(g, f, nm, r[0] + 2, r[1] - 10, 0xFFFFFFFF, true);
            }
            int y = r[1] + r[3] - 2 - LH;
            for (int k = 0; k < rows.size(); k++) {
                float a = alpha.get(k);
                if (!open && w.bg > 0) Tone.fill(g, r[0], y - 1, r[0] + r[2], y + LH - 1, Ui.alpha(0xFF000000, (int) (w.bg * 255 / 100 * a)));
                int ta = Math.max(4, (int) (255 * a));
                Tone.text(g, f, rows.get(k), r[0] + 3, y, (ta << 24) | 0xFFFFFF, true);
                y -= LH;
            }
        }
    }
}
