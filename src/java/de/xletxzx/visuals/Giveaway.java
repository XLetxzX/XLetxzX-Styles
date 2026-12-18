package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Extras > Games > Giveaway: you give away the item in your hand. Players join by writing the keyword in the chat,
 * at the end the mod draws a random winner.
 */
public final class Giveaway {
    private Giveaway() {}

    public static Auction.State state = Auction.State.OFF;
    public static ItemStack item = ItemStack.EMPTY;
    public static long endAt, durationMs;
    public static final Set<String> PLAYERS = new LinkedHashSet<>();
    public static String winner;
    public static long lastJoin;

    public static String keyword() {
        String k = Config.get().auction.keyword;
        return k == null || k.isBlank() ? "join" : k.trim();
    }

    public static boolean begin(Minecraft mc) {
        if (mc.player == null) return false;
        ItemStack h = mc.player.getMainHandItem();
        if (h == null || h.isEmpty()) return false;
        item = h.copy();
        durationMs = Math.max(10, Config.get().auction.gaSeconds) * 1000L;
        endAt = System.currentTimeMillis() + durationMs;
        PLAYERS.clear();
        winner = null;
        lastJoin = 0;
        state = Auction.State.RUNNING;
        return true;
    }

    /** Ends now and draws the winner. */
    public static void end() {
        if (state != Auction.State.RUNNING) return;
        state = Auction.State.ENDED;
        endAt = System.currentTimeMillis();
        draw();
        Auction.ping(Minecraft.getInstance(), true);
    }

    /** A (new) random winner out of everyone who joined. */
    public static void draw() {
        List<String> l = new ArrayList<>(PLAYERS);
        if (l.size() > 1 && winner != null) l.remove(winner);   // draw again = somebody else
        winner = l.isEmpty() ? null : l.get(new java.util.Random().nextInt(l.size()));
    }

    public static void tick() {
        if (state == Auction.State.RUNNING && System.currentTimeMillis() >= endAt) end();
    }

    public static long left() { return state == Auction.State.RUNNING ? Math.max(0, endAt - System.currentTimeMillis()) : 0; }

    /** A player wrote in the chat: "Name: join", "<Name> join", "[Rank] Name » join". */
    public static void onChat(String raw) {
        if (state != Auction.State.RUNNING || raw == null || raw.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        String[] p = playerLine(raw);
        if (p == null) return;
        String msg = p[1].toLowerCase(Locale.ROOT);
        String kw = keyword().toLowerCase(Locale.ROOT);
        if (!(msg.equals(kw) || Auction.containsName(msg, kw))) return;
        if (PLAYERS.add(p[0])) { lastJoin = System.currentTimeMillis(); Auction.ping(mc, false); }
    }

    /** A chat line written by another online player: {name, message}, else null. */
    static String[] playerLine(String raw) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || raw == null) return null;
        String t = Auction.clean(raw);
        int sep = -1;
        for (char c : new char[]{':', '»', '>'}) { int i = t.indexOf(c); if (i > 0 && (sep < 0 || i < sep)) sep = i; }
        if (sep <= 0 || sep > 60) return null;
        String head = t.substring(0, sep).replaceAll("\\[[^\\]]*\\]|\\([^)]*\\)", " ").replaceAll("[^\\w.]", " ").trim();
        String last = head.contains(" ") ? head.substring(head.lastIndexOf(' ') + 1) : head;
        String msg = t.substring(sep + 1).trim();
        String me = mc.player.getGameProfile().name();
        for (String n : Auction.onlineNames(mc)) {
            if (n.isEmpty() || n.equalsIgnoreCase(me)) continue;
            if (n.equalsIgnoreCase(last) || n.equalsIgnoreCase("." + last) || ("." + n).equalsIgnoreCase(last)) return new String[]{n, msg};
        }
        return null;
    }
}
