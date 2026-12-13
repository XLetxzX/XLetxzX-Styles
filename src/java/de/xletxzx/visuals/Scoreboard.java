package de.xletxzx.visuals;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;

import java.util.ArrayList;
import java.util.List;

/**
 * Own scoreboard: when it is on, the scoreboard of every server is hidden and this one is drawn instead.
 * Title and server address are what the player typed; Rank and Money are read from the server's own
 * scoreboard (when it has them), Kills / Deaths / Playtime come from this session.
 */
public final class Scoreboard {
    private Scoreboard() {}

    /** Used by the mixin that hides the server scoreboard. */
    public static boolean replacing() {
        Config.Sb s = Config.get().sb;
        return s != null && s.replace;
    }

    private static List<Component> cache;
    private static long cacheTick = -1;

    private static final int GREEN = 0xFF55FF55, RED = 0xFFFF5555, ORANGE = 0xFFFFAA00, PINK = 0xFFFF55FF, WHITE = 0xFFFFFFFF, AQUA = 0xFF55FFFF, GOLD = 0xFFFFD43B;

    private static MutableComponent col(String s, int c) { return Component.literal(s).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(Tone.rgb(ExtrasPanel.SCORE, c)))); }

    private static Component row(String icon, int iconCol, String label, String value, int valCol) {
        return Component.empty().append(col(icon + " ", iconCol)).append(col(label + " ", WHITE)).append(col(value, valCol));
    }

    /** The lines of the server's sidebar as plain text (to find Rank / Money there). */
    private static List<String> serverLines(Minecraft mc, List<Component> comps) {
        List<String> out = new ArrayList<>();
        try {
            net.minecraft.world.scores.Scoreboard sb = mc.level.getScoreboard();
            Objective obj = null;
            PlayerTeam team = sb.getPlayersTeam(mc.player.getScoreboardName());
            if (team != null) {
                //#if MC >= 26.1
                //$$ DisplaySlot ds = null;
                //#else
                DisplaySlot ds = DisplaySlot.teamColorToSlot(team.getColor());
                //#endif
                if (ds != null) obj = sb.getDisplayObjective(ds);
            }
            if (obj == null) obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
            if (obj == null) return out;
            for (PlayerScoreEntry e : sb.listPlayerScores(obj)) {
                if (e.isHidden()) continue;
                PlayerTeam t = sb.getPlayersTeam(e.owner());
                Component full = PlayerTeam.formatNameForTeam(t, e.ownerName());
                out.add(ChatFormatting.stripFormatting(full.getString()));
                comps.add(full);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    // small-caps letters many servers use (ᴋɪʟʟꜱ) -> normal letters, so "kills" is found there too
    private static final String SMALL = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢ", NORMAL = "abcdefghijklmnopqrstuvwyz";

    private static String norm(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int k = SMALL.indexOf(c);
            b.append(k >= 0 ? NORMAL.charAt(k) : Character.toLowerCase(c));
        }
        return b.toString();
    }

    /** "Rank: SR ADMIN" -> "SR ADMIN"; null when no line of the server has one of the words. */
    private static String find(List<String> lines, String... words) {
        for (String l : lines) {
            String low = norm(l);
            for (String w : words) {
                int i = low.indexOf(w);
                if (i < 0) continue;
                String v = l.substring(Math.min(l.length(), i + w.length())).replace(":", " ").replace("»", " ").replace("|", " ").replace("➜", " ").trim();
                if (!v.isEmpty()) return v;
            }
        }
        return null;
    }

    private static final String[] USED = {"rank", "rang", "group", "gruppe", "money", "balance", "geld", "coins", "kontostand", "kills", "deaths", "tode",
        "playtime", "play time", "spielzeit", "online time", "onlinezeit", "time played"};

    private static boolean used(String low) {
        for (String w : USED) if (low.contains(w)) return true;
        return false;
    }

    private static String fmt(long s) {
        long d = s / 86400, h = (s / 3600) % 24, m = (s / 60) % 60;
        if (d > 0) return d + "d " + h + "h";
        if (h > 0) return h + "h " + m + "m";
        return m + "m " + (s % 60) + "s";
    }

    // ---------------------------------------------------------------- playtime on each server
    private static long lastMs;

    private static String serverKey(Minecraft mc) {
        try { if (mc.getCurrentServer() != null && mc.getCurrentServer().ip != null) return mc.getCurrentServer().ip.trim().toLowerCase(); } catch (Throwable ignored) {}
        return mc.isLocalServer() ? "singleplayer" : null;
    }

    /** Every tick: adds the time you are on this server (kept in the settings, so it adds up over days). */
    static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        long d = lastMs == 0 ? 0 : now - lastMs;
        lastMs = now;
        String k = (mc.player == null || mc.level == null) ? null : serverKey(mc);
        if (!java.util.Objects.equals(k, carryKey)) flush();   // left / changed the server: keep what was counted
        carryKey = k;
        if (k == null || d <= 0 || d > 5000) return;   // a big jump (sleep, freeze) is not counted
        carry += d;
        if (carry >= 60000) flush();   // written into the settings only once a minute (no extra saving work)
    }
    private static long carry;
    private static String carryKey;

    private static void flush() {
        if (carryKey != null && carry >= 1000) Config.get().sb.playtime.merge(carryKey, carry / 1000, Long::sum);
        carry = 0;
    }

    private static long playtime(Minecraft mc) {
        String k = serverKey(mc);
        if (k == null) return (System.currentTimeMillis() - XLetxzXVisuals.START) / 1000;
        Long v = Config.get().sb.playtime.get(k);
        return (v == null ? 0 : v) + (k.equals(carryKey) ? carry / 1000 : 0);
    }

    private static List<Component> lines(Minecraft mc) {
        long t = mc.level == null ? -1 : mc.level.getGameTime();
        if (cache != null && t >= cacheTick && t - cacheTick < 4) return cache;   // FPS: 5 times a second is enough
        Config.Sb s = Config.get().sb;
        List<Component> srvComps = new ArrayList<>();
        List<String> srv = serverLines(mc, srvComps);
        List<Component> l = new ArrayList<>();
        if (s.showName) {
            String name = mc.player.getGameProfile().name();
            Config.Nick n = Config.get().nick;
            if (n.on && n.name != null && !n.name.isBlank()) name = n.name;
            l.add(Component.empty().append(col(name, s.nameColor)).append(col(" (" + XLetxzXVisuals.ping() + ")", WHITE)));
        }
        // everything the server shows on its own scoreboard is taken from there
        if (s.showRank) {
            String r = find(srv, "rank", "rang", "group", "gruppe");
            l.add(row("✦", GREEN, "Rank", r == null ? "N/A" : r, RED));
        }
        if (s.showMoney) {
            String m = find(srv, "money", "balance", "geld", "coins", "kontostand", "$");
            l.add(row("$", GOLD, "Money", m == null ? "N/A" : m, GREEN));
        }
        if (s.showKills) {
            String k = find(srv, "kills");
            l.add(row("⚔", RED, "Kills", k == null ? String.valueOf(Stats.kills) : k, RED));
        }
        if (s.showDeaths) {
            String d = find(srv, "deaths", "tode");
            l.add(row("☠", ORANGE, "Deaths", d == null ? String.valueOf(Stats.deaths) : d, ORANGE));
        }
        if (s.showTime) {
            String p = find(srv, "playtime", "play time", "spielzeit", "online time", "onlinezeit", "time played");
            l.add(row("⌚", PINK, "Playtime", p == null ? fmt(playtime(mc)) : p, PINK));
        }
        // extra lines you can add
        if (s.showKd) l.add(row("⚖", AQUA, "K/D", Stats.kd(), AQUA));
        if (s.showPops) l.add(row("⭐", GOLD, "Pops", String.valueOf(Stats.pops), GOLD));
        if (s.showPing) l.add(row("☎", GREEN, "Ping", XLetxzXVisuals.ping() + " ms", GREEN));
        if (s.showFps) l.add(row("▶", AQUA, "FPS", String.valueOf(mc.getFps()), AQUA));
        if (s.showHealth) l.add(row("❤", RED, "Health", String.valueOf((int) Math.ceil(mc.player.getHealth())), RED));
        if (s.showCoords) {
            net.minecraft.core.BlockPos bp = mc.player.blockPosition();
            l.add(row("⌖", WHITE, "XYZ", bp.getX() + " " + bp.getY() + " " + bp.getZ(), 0xFFAAAAAA));
        }
        if (s.showOnline) {
            int n = mc.getConnection() == null ? 1 : mc.getConnection().getOnlinePlayers().size();
            l.add(row("☺", GREEN, "Online", String.valueOf(n), GREEN));
        }
        if (s.showClock) {
            java.time.LocalTime now = java.time.LocalTime.now();
            l.add(row("⌛", PINK, "Time", String.format("%02d:%02d", now.getHour(), now.getMinute()), WHITE));
        }
        if (s.showServerLines) {
            // the other lines of the server's scoreboard (the ones not already shown above)
            for (int i = 0; i < srv.size() && i < srvComps.size(); i++) {
                String low = norm(srv.get(i)).trim();
                if (low.isEmpty() || used(low)) continue;
                l.add(srvComps.get(i));
            }
        }
        cache = l;
        cacheTick = t;
        return l;
    }

    /** Bottom line: the Server Address exactly as it is written in your server list (e.g. CentralPvP.net). */
    private static String ip(Minecraft mc) {
        try { if (mc.getCurrentServer() != null && mc.getCurrentServer().ip != null) return mc.getCurrentServer().ip.trim(); } catch (Throwable ignored) {}
        return "";
    }

    static void render(GuiGraphics g) {
        Config.Sb s = Config.get().sb;
        if (!s.replace) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || de.xletxzx.visuals.V.hideGui(mc) || mc.getDebugOverlay().showDebugScreen()) return;
        List<Component> l = lines(mc);
        float sc = s.scale / 100f;
        int[] size = size(mc.font, l, ip(mc));
        g.pose().pushMatrix();
        g.pose().scale(sc, sc);
        int right = (int) (g.guiWidth() / sc) - 1 + s.offX;
        int top = (int) (g.guiHeight() / sc) / 2 - size[1] / 2 + s.offY;
        draw(g, mc, right, top, l);
        g.pose().popMatrix();
    }

    /** Title: the Server Name exactly as it is written in your server list (e.g. CentralPvP). */
    private static String title() {
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.getCurrentServer() != null && mc.getCurrentServer().name != null && !mc.getCurrentServer().name.isBlank())
                return mc.getCurrentServer().name.trim();
        } catch (Throwable ignored) {}
        return mc.isLocalServer() ? "Singleplayer" : "Server";
    }

    private static Component titleComp;
    private static String titleOf = "";
    private static int titleCol;

    private static Component titleText() {
        String s = title();
        int c = Tone.rgb(ExtrasPanel.SCORE, Config.get().sb.titleColor);
        if (titleComp == null || c != titleCol || !s.equals(titleOf)) {
            titleComp = Component.literal(s).withStyle(Style.EMPTY.withBold(true).withColor(TextColor.fromRgb(c)));
            titleOf = s; titleCol = c;
        }
        return titleComp;
    }
    // FPS: the box size only changes when the lines change (once per game tick at most), not every frame
    private static List<Component> sizeFor;
    private static String sizeIp, sizeTitle;
    private static int[] sizeCache;

    /** {width, height} of the box. */
    static int[] size(Font f, List<Component> lines, String ip) {
        String title = title();
        if (lines == sizeFor && ip.equals(sizeIp) && title.equals(sizeTitle) && sizeCache != null) return sizeCache;
        int[] r = size0(f, lines, ip);
        sizeFor = lines; sizeIp = ip; sizeTitle = title; sizeCache = r;
        return r;
    }

    private static int[] size0(Font f, List<Component> lines, String ip) {
        int w = f.width(titleText());
        for (Component c : lines) w = Math.max(w, f.width(c));
        if (!ip.isEmpty()) w = Math.max(w, f.width(ip));
        int rows = lines.size() + (ip.isEmpty() ? 0 : 1);
        return new int[]{w + 6, 10 + rows * 9};
    }

    /** Draws the box with its right edge at right and its top at top (also used for the menu preview). */
    static int[] draw(GuiGraphics g, Minecraft mc, int right, int top, List<Component> lines) {
        int[] old = Tone.begin(ExtrasPanel.SCORE);
        Config.Sb s = Config.get().sb;
        Font f = mc.font;
        String ip = ip(mc);
        int[] size = size(f, lines, ip);
        int w = size[0], h = size[1], lh = 9;
        int x = right - w, y = top;
        int bgA = Math.max(0, Math.min(255, s.bgAlpha * 255 / 100));
        int bg = (bgA << 24) | (s.bgColor & 0xFFFFFF);
        int bgTitle = (Math.min(255, bgA + 30) << 24) | (s.bgColor & 0xFFFFFF);
        if (s.bg) {
            Tone.fill(g, x - 2, y, x + w, y + lh + 1, bgTitle);
            Tone.fill(g, x - 2, y + lh + 1, x + w, y + h, bg);
        }
        Component tt = titleText();
        Tone.text(g, f, tt, x - 2 + (w + 2) / 2 - f.width(tt) / 2, y + 1, 0xFFFFFFFF, s.shadow);
        int ly = y + lh + 1;
        for (Component c : lines) { Tone.text(g, f, c, x + 1, ly, 0xFFFFFFFF, s.shadow); ly += lh; }
        if (!ip.isEmpty()) Tone.text(g, f, ip, x - 2 + (w + 2) / 2 - f.width(ip) / 2, ly, 0xFFC8C8C8, s.shadow);
        Tone.end(old);
        return size;
    }

    /** Lines for the menu preview (works without a world, too). */
    static List<Component> previewLines() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null) return lines(mc);
        Config.Sb s = Config.get().sb;
        List<Component> l = new ArrayList<>();
        if (s.showName) l.add(Component.empty().append(col("Player", s.nameColor)).append(col(" (0)", WHITE)));
        if (s.showRank) l.add(row("✦", GREEN, "Rank", "N/A", RED));
        if (s.showMoney) l.add(row("$", GOLD, "Money", "N/A", GREEN));
        if (s.showKills) l.add(row("⚔", RED, "Kills", "0", RED));
        if (s.showDeaths) l.add(row("☠", ORANGE, "Deaths", "0", ORANGE));
        if (s.showTime) l.add(row("⌚", PINK, "Playtime", "0m 0s", PINK));
        return l;
    }
}
