package de.xletxzx.visuals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Online counter. Only when the player allowed it (Settings > Protection): at game start and then every
 * 20 seconds while the game is open, the Minecraft name and the mod version are sent to the counter. Switching it off removes the name.
 * The owner (with the owner key in the local config) can see how many players are online and who.
 */
public final class OnlineCounter {
    private OnlineCounter() {}

    static final String URL = "https://xletxzx-online.xletxzx-xletxzx.workers.dev";
    static final String VERSION = "1.5";
    /** every 20 s "I am still here" - the server counts you as offline 60 s after the last one ("live" versions) */
    private static final long PING_MS = 5 * 1000L, OWNER_MS = 1000L;
    private static boolean inWorld;
    /** true from the first report after the game started until the game is closed */
    private static volatile boolean reported;

    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
    private static final AtomicBoolean busy = new AtomicBoolean();
    private static long lastPing, lastOwner;
    private static volatile int online = -1, total = -1, allTime = -1;
    private static volatile List<String> names = new ArrayList<>();

    static void tick(Minecraft mc) {
        Config.Privacy p = Config.get().privacy;
        long now = System.currentTimeMillis();
        boolean world = mc.player != null && mc.level != null;
        if (world && !inWorld) { lastPing = 0; lastCheck = 0; }   // joined a world: report and look for mod users at once
        inWorld = world;
        // online from the moment Minecraft is started (also in the main menu) until the game is closed
        if (p.online && now - lastPing > PING_MS) {
            lastPing = now;
            String name = mc.getUser().getName();
            if (!async(() -> { post("/ping", "{\"name\":\"" + clean(name) + "\",\"version\":\"" + VERSION + " " + Updater.mcVersion() + " live\"}"); reported = true; })) lastPing = 0;   // busy: try again next tick
        }
    }

    /** Left the world or closed the game: the name is shown as offline right away (not deleted). */
    static void bye() {
        try {
            String name = Minecraft.getInstance().getUser().getName();
            Thread t = new Thread(() -> post("/bye", "{\"name\":\"" + clean(name) + "\"}"), "XLetxzX-Online-Bye");
            t.setDaemon(false);   // also finishes when the game is closing
            t.start();
        } catch (Throwable ignored) {}
    }

    static {
        // game closed: offline at once
        try {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (reported && Config.get().privacy.online) {
                    try { post("/bye", "{\"name\":\"" + clean(Minecraft.getInstance().getUser().getName()) + "\"}"); } catch (Throwable ignored) {}
                }
            }, "XLetxzX-Online-Exit"));
        } catch (Throwable ignored) {}
    }

    /** Called when the player switches the counter off: their name is removed right away. */
    static void forget() {
        try {
            String name = Minecraft.getInstance().getUser().getName();
            Thread t = new Thread(() -> post("/forget", "{\"name\":\"" + clean(name) + "\"}"), "XLetxzX-Online-Forget");
            t.setDaemon(true);
            t.start();
        } catch (Throwable ignored) {}
        lastPing = 0;
    }

    /** Called when the player switches the counter on: report at once instead of in 20 seconds. */
    static void pingSoon() { lastPing = 0; }

    private static String ownerKey = "";
    private static long ownerRead;

    /** The owner key lives in its own file, only on the owner's PC: config/xletxzx_owner.key */
    private static String ownerKey() {
        long now = System.currentTimeMillis();
        if (now - ownerRead > 30_000) {
            ownerRead = now;
            try {
                java.nio.file.Path f = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("xletxzx_owner.key");
                ownerKey = java.nio.file.Files.exists(f) ? java.nio.file.Files.readString(f).trim() : "";
            } catch (Exception e) {
                ownerKey = "";
            }
        }
        return ownerKey;
    }

    /**
     * Only the Owner build of the mod contains the file xletxzx_owner_build.txt. The normal build never shows
     * the online list, even if someone copies the key file.
     */
    private static final boolean OWNER_BUILD = OnlineCounter.class.getResource("/xletxzx_owner_build.txt") != null;

    static boolean ownerBuild() { return OWNER_BUILD; }

    static boolean isOwner() { return OWNER_BUILD && !ownerKey().isEmpty(); }

    /** Number online (owner only, refreshed in the background every minute), -1 = unknown. */
    static int online() {
        if (!isOwner()) return -1;
        // (the normal build never asks the server for the list)
        long now = System.currentTimeMillis();
        if (now - lastOwner > OWNER_MS) {
            lastOwner = now;
            String key = ownerKey();
            async(() -> fetchOnline(key));
        }
        return online;
    }

    static int total() { return total; }

    /** Everyone who ever played with the mod (server number, -1 = the server does not know it yet). */
    static int allTime() { return allTime; }

    static List<String> names() { return names; }

    private static void fetchOnline(String key) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(URL + "/online"))
                .timeout(Duration.ofSeconds(8)).header("X-Owner-Key", key)
                .header("User-Agent", "XLetxzX-Visuals/" + VERSION).GET().build();
            HttpResponse<String> r = CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (r.statusCode() != 200) { online = -1; return; }
            JsonObject o = JsonParser.parseString(r.body()).getAsJsonObject();
            List<String> n = new ArrayList<>();
            JsonArray a = o.getAsJsonArray("names");
            if (a != null) for (JsonElement e : a) n.add(e.getAsString());
            names = n;
            total = o.has("total") ? o.get("total").getAsInt() : -1;
            allTime = o.has("alltime") ? o.get("alltime").getAsInt() : -1;
            online = o.has("online") ? o.get("online").getAsInt() : n.size();
        } catch (Exception e) {
            online = -1;
        }
    }

    private static void post(String path, String json) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(URL + path))
                .timeout(Duration.ofSeconds(8)).header("Content-Type", "application/json")
                .header("User-Agent", "XLetxzX-Visuals/" + VERSION)
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build();
            CLIENT.send(req, HttpResponse.BodyHandlers.discarding());
        } catch (Exception ignored) {}
    }

    private static boolean async(Runnable r) {
        if (!busy.compareAndSet(false, true)) return false;
        Thread t = new Thread(() -> { try { r.run(); } finally { busy.set(false); } }, "XLetxzX-Online");
        t.setDaemon(true);
        t.start();
        return true;
    }

    // ---------------------------------------------------------------- mod icon next to names
    /** Names (lower case) of players on your server who use XLetxzX Visual´s (and allowed the online counter). */
    private static volatile java.util.Set<String> modUsers = java.util.Set.of();
    private static long lastCheck;
    private static volatile boolean loggedOnce;
    private static final AtomicBoolean checking = new AtomicBoolean();

    public static boolean isModUser(String name) {
        return name != null && Config.get().privacy.icons && modUsers.contains(name.toLowerCase(java.util.Locale.ROOT));
    }

    /** Every 20 s: asks which players of the tab list use the mod (only their names are sent, nothing is stored). */
    static void checkUsers(Minecraft mc) {
        if (!Config.get().privacy.icons || mc.getConnection() == null) return;
        long now = System.currentTimeMillis();
        if (now - lastCheck < 15_000) return;   // every 15 seconds (5 s cost CPU in the background, measured 2026-12-18)
        lastCheck = now;
        // yourself and the players you can see first (many servers put fake entries into the tab list),
        // then the tab list
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<>();
        if (mc.player != null) set.add(clean(mc.player.getGameProfile().name()));
        if (mc.level != null) for (net.minecraft.world.entity.player.Player p : mc.level.players()) set.add(clean(p.getGameProfile().name()));
        for (net.minecraft.client.multiplayer.PlayerInfo pi : mc.getConnection().getOnlinePlayers()) {
            if (set.size() >= 300) break;
            set.add(clean(pi.getProfile().name()));
        }
        List<String> names = new ArrayList<>();
        for (String n : set) if (n.length() >= 3) names.add(n);
        if (names.isEmpty() || !checking.compareAndSet(false, true)) return;
        Thread t = new Thread(() -> {
            try {
                // asked in packs of 90 names (the database allows only 100 values per question)
                java.util.Set<String> s = new java.util.HashSet<>();
                boolean ok = true;
                for (int from = 0; from < names.size(); from += 90) {
                    List<String> part = names.subList(from, Math.min(names.size(), from + 90));
                    StringBuilder sb = new StringBuilder("{\"names\":[");
                    for (int i = 0; i < part.size(); i++) { if (i > 0) sb.append(','); sb.append('"').append(part.get(i)).append('"'); }
                    sb.append("]}");
                    HttpRequest req = HttpRequest.newBuilder(URI.create(URL + "/check"))
                        .timeout(Duration.ofSeconds(8)).header("Content-Type", "application/json")
                        .header("User-Agent", "XLetxzX-Visuals/" + VERSION)
                        .POST(HttpRequest.BodyPublishers.ofString(sb.toString(), StandardCharsets.UTF_8)).build();
                    HttpResponse<String> r = CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                    if (r.statusCode() == 200) {
                        JsonArray a = JsonParser.parseString(r.body()).getAsJsonObject().getAsJsonArray("users");
                        if (a != null) for (JsonElement e : a) s.add(e.getAsString().toLowerCase(java.util.Locale.ROOT));
                    } else {
                        ok = false;
                        System.out.println("[XLetxzX] mod icons: server answered " + r.statusCode());
                    }
                }
                if (ok || !s.isEmpty()) {
                    if (!s.equals(modUsers) || !loggedOnce) System.out.println("[XLetxzX] mod icons: " + s.size() + " of " + names.size() + " players use XLetxzX Visual´s");
                    loggedOnce = true;
                    modUsers = s;
                }
            } catch (Exception e) {
                System.out.println("[XLetxzX] mod icons: check failed - " + e);
            } finally {
                checking.set(false);
            }
        }, "XLetxzX-Icons");
        t.setDaemon(true);
        t.start();
    }

    /** The mod icon as a little letter, ready to put in front of a name. */
    public static net.minecraft.network.chat.MutableComponent icon() { return icon(false); }

    /** The mod's owner (Minecraft name). Only this player gets the golden head - everyone with the mod sees it. */
    private static final String OWNER_NAME = "xletxzx";

    public static boolean isOwnerName(String name) {
        return name != null && name.equalsIgnoreCase(OWNER_NAME);
    }

    /** Name with the icon in front; owner = golden head. */
    public static net.minecraft.network.chat.MutableComponent withIcon(net.minecraft.network.chat.Component name, boolean owner) {
        return net.minecraft.network.chat.Component.empty().append(icon(owner)).append(name);
    }

    /** Tab list: the icon sits one pixel further left (right at the player's head), the name stays where it is. */
    public static net.minecraft.network.chat.MutableComponent withTabIcon(net.minecraft.network.chat.Component name, boolean owner) {
        return net.minecraft.network.chat.Component.empty().append(
            net.minecraft.network.chat.Component.literal("").withStyle(icon(owner).getStyle())).append(name);
    }

    /** owner = the golden head of the mod's owner, else the normal head. */
    public static net.minecraft.network.chat.MutableComponent icon(boolean owner) {
        return net.minecraft.network.chat.Component.literal("").withStyle(net.minecraft.network.chat.Style.EMPTY
            .withColor(0xFFFFFF).withFont(de.xletxzx.visuals.V.font(
                net.minecraft.resources.Identifier.fromNamespaceAndPath("xletxzx", de.xletxzx.visuals.ModLogo.font()))));
    }

    /** Name with the icon in front (for name tags and the tab list). */
    public static net.minecraft.network.chat.MutableComponent withIcon(net.minecraft.network.chat.Component name) {
        return net.minecraft.network.chat.Component.empty().append(icon()).append(name);   // same 2 pixel gap as above the head
    }

    /** Minecraft names are letters, digits and _ only. */
    private static String clean(String s) {
        return s == null ? "" : s.replaceAll("[^A-Za-z0-9_]", "");
    }
}
