package de.xletxzx.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Waypoints (Extras page): a marker with name + distance at a spot in the world.
 * When you die a "Death" waypoint is made by itself. Every waypoint can be renamed, coloured, hidden or deleted.
 * Saved in its own file (config/xletxzx_waypoints.json), so presets never delete them.
 * Waypoints belong to one world / server and one dimension: you only see the ones of the place you are in.
 */
public final class Waypoints {
    private Waypoints() {}

    public static class Wp {
        public String name = "Waypoint";
        public int x, y, z;
        public String world = "";        // server address or singleplayer world name
        public String dim = "";          // e.g. minecraft:overworld
        public int color = 0xFF3DD5FF;
        public boolean visible = true;
        public boolean death = false;
        public long made = 0;            // when it was made (ms)
    }

    public static class Data {
        public int v = 0;                      // file version (0 = before 2026-12-10 evening)
        public boolean on = true;
        public boolean deathPoints = true;     // make a waypoint when you die
        public int maxDeaths = 5;              // keep only the newest death waypoints (per world)
        public boolean removeDeathNear = false;// delete a death waypoint when you reach it
        public boolean distance = true;        // show the distance in blocks
        public boolean coords = false;         // show the coordinates under the name
        public boolean onlyThisWorld = true;   // the list on the page shows only waypoints of this world
        public int scale = 100;                // size of the marker in %
        public int maxDist = 0;                // 0 = always visible, else hide when further away (x 100 blocks)
        public int addKey = -1;                // key that makes a waypoint where you stand (-1 = none)
        public List<Wp> list = new ArrayList<>();
    }

    static final int[] COLORS = {0xFF3DD5FF, 0xFFFF5C5C, 0xFF3DDC84, 0xFFFFD43B, 0xFFB07CFF, 0xFFFF8A3D, 0xFFFF6FD8, 0xFFFFFFFF};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Data data;
    private static String lastSaved = "";

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("xletxzx_waypoints.json"); }

    public static Data cfg() {
        if (data == null) load();
        return data;
    }

    /** First start with the mod: off, like every other module (never changes existing waypoints). */
    static void firstStart() {
        if (Files.exists(file())) return;
        cfg().on = false;
        save();
    }

    private static void load() {
        try {
            if (Files.exists(file())) {
                String raw = Files.readString(file());
                data = GSON.fromJson(raw, Data.class);
                lastSaved = raw;
            }
        } catch (Exception e) {
            System.err.println("[XLetxzX] Could not read waypoints, keeping a backup: " + e);
            try { Files.copy(file(), file().resolveSibling("xletxzx_waypoints.broken.json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } catch (Exception ignored) {}
        }
        if (data == null) data = new Data();
        if (data.list == null) data.list = new ArrayList<>();
        // old files: the main switch could be off by accident (then no death waypoint was ever made) -> on again once
        if (data.v < 2) { data.v = 2; data.on = true; data.deathPoints = true; }
        data.list.removeIf(w -> w == null);
        for (Wp w : data.list) {
            if (w.name == null) w.name = "Waypoint";
            if (w.world == null) w.world = "";
            if (w.dim == null) w.dim = "";
            if ((w.color >>> 24) == 0) w.color |= 0xFF000000;
        }
        data.maxDeaths = Math.max(1, Math.min(50, data.maxDeaths));
        data.scale = Math.max(50, Math.min(200, data.scale));
    }

    public static synchronized void save() {
        try {
            String json = GSON.toJson(cfg());
            if (json.equals(lastSaved)) return;
            Path tmp = file().resolveSibling("xletxzx_waypoints.json.tmp");
            Files.writeString(tmp, json);
            Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            lastSaved = json;
        } catch (Exception e) {
            try { Files.writeString(file(), GSON.toJson(cfg())); } catch (Exception ignored) {}
        }
    }

    // ---------------------------------------------------------------- where am I
    /** Name of the world / server you are in ("" in the menu). */
    static String worldKey(Minecraft mc) {
        try {
            if (mc.getSingleplayerServer() != null) return "sp:" + mc.getSingleplayerServer().getWorldData().getLevelName();
        } catch (Throwable ignored) {}
        try {
            if (mc.getCurrentServer() != null && mc.getCurrentServer().ip != null) return mc.getCurrentServer().ip.trim().toLowerCase();
        } catch (Throwable ignored) {}
        return mc.level == null ? "" : "unknown";
    }

    /** Dimension id, e.g. minecraft:overworld. */
    static String dimKey(Minecraft mc) {
        if (mc.level == null) return "";
        return dimOf(mc.level.dimension());
    }

    private static String dimOf(Object resourceKey) {
        // ResourceKey.toString() = "ResourceKey[minecraft:dimension / minecraft:overworld]"
        String s = String.valueOf(resourceKey);
        int i = s.lastIndexOf(" / ");
        if (i >= 0) s = s.substring(i + 3);
        if (s.endsWith("]")) s = s.substring(0, s.length() - 1);
        return s.trim();
    }

    /** Short readable name of a dimension. */
    static String dimName(String dim) {
        if (dim == null) return "?";
        switch (dim) {
            case "minecraft:overworld": return "Overworld";
            case "minecraft:the_nether": return "Nether";
            case "minecraft:the_end": return "End";
            default:
                int i = dim.indexOf(':');
                return i >= 0 ? dim.substring(i + 1) : dim;
        }
    }

    /** Readable world name for the list ("sp:New World" -> "New World"). */
    static String worldName(String w) {
        if (w == null || w.isEmpty()) return "?";
        return w.startsWith("sp:") ? w.substring(3) : w;
    }

    static boolean here(Wp w, String world, String dim) { return w.world.equals(world) && w.dim.equals(dim); }

    // ---------------------------------------------------------------- make
    /** Makes a waypoint where you stand. */
    static Wp addHere(Minecraft mc) {
        if (mc.player == null || mc.level == null) return null;
        Wp w = new Wp();
        w.x = mc.player.getBlockX(); w.y = mc.player.getBlockY(); w.z = mc.player.getBlockZ();
        w.world = worldKey(mc); w.dim = dimKey(mc);
        w.made = System.currentTimeMillis();
        int n = 1;
        for (Wp o : cfg().list) if (!o.death) n++;
        w.name = "Waypoint " + n;
        w.color = COLORS[(n - 1) % COLORS.length];
        cfg().list.add(w);
        save();
        return w;
    }

    private static void addDeath(Minecraft mc, String world, String dim, int x, int y, int z) {
        Data d = cfg();
        // the same death twice (seen as dying AND as "last death location" from the server)? then only once
        for (Wp o : d.list) {
            if (o.death && o.world.equals(world) && o.dim.equals(dim)
                && Math.abs(o.x - x) <= 3 && Math.abs(o.y - y) <= 3 && Math.abs(o.z - z) <= 3
                && System.currentTimeMillis() - o.made < 120_000) return;
        }
        Wp w = new Wp();
        w.x = x; w.y = y; w.z = z; w.world = world; w.dim = dim;
        w.death = true; w.color = 0xFFFF5C5C; w.made = System.currentTimeMillis();
        java.time.LocalTime t = java.time.LocalTime.now();
        w.name = String.format("Death %02d:%02d", t.getHour(), t.getMinute());
        d.list.add(w);
        // keep only the newest death waypoints of this world
        List<Wp> deaths = new ArrayList<>();
        for (Wp o : d.list) if (o.death && o.world.equals(world)) deaths.add(o);
        deaths.sort((a, b) -> Long.compare(a.made, b.made));
        while (deaths.size() > d.maxDeaths) d.list.remove(deaths.remove(0));
        save();
        try {
            if (mc.player != null) de.xletxzx.visuals.V.msg(mc.player, net.minecraft.network.chat.Component.literal(
                "§c☠ §7Death waypoint: §f" + x + " " + y + " " + z + " §8(" + dimName(dim) + ")"), false);
        } catch (Throwable ignored) {}
    }

    // ---------------------------------------------------------------- every tick
    private static boolean wasDead, keyDown = true;
    private static String lastDeathSeen;
    private static String deathWorldSeen = "";

    static void tick(Minecraft mc) {
        Data d = cfg();
        if (mc.player == null || mc.level == null) { wasDead = false; lastDeathSeen = null; deathWorldSeen = ""; keyDown = true; return; }
        Player p = mc.player;
        String world = worldKey(mc), dim = dimKey(mc);

        // death: the moment your health reaches 0
        boolean dead = p.isDeadOrDying();
        if (dead && !wasDead && d.on && d.deathPoints) addDeath(mc, world, dim, p.getBlockX(), p.getBlockY(), p.getBlockZ());
        wasDead = dead;

        // also the server's "last death location" (works with instant respawn, where you are never seen dead)
        try {
            java.util.Optional<net.minecraft.core.GlobalPos> ld = p.getLastDeathLocation();
            String key = ld.isPresent() ? dimOf(ld.get().dimension()) + "|" + ld.get().pos().getX() + "|" + ld.get().pos().getY() + "|" + ld.get().pos().getZ() : "";
            if (!world.equals(deathWorldSeen)) { deathWorldSeen = world; lastDeathSeen = key; }   // what was there when you joined is old
            else if (!key.equals(lastDeathSeen)) {
                lastDeathSeen = key;
                if (ld.isPresent() && d.on && d.deathPoints)
                    addDeath(mc, world, dimOf(ld.get().dimension()), ld.get().pos().getX(), ld.get().pos().getY(), ld.get().pos().getZ());
            }
        } catch (Throwable ignored) {}

        // reached a death waypoint -> gone (when switched on)
        if (d.on && d.removeDeathNear && !dead) {
            boolean removed = d.list.removeIf(w -> w.death && here(w, world, dim) && System.currentTimeMillis() - w.made > 5000
                && p.distanceToSqr(w.x + 0.5, w.y, w.z + 0.5) < 9);
            if (removed) save();
        }

        // key: waypoint where you stand
        boolean down = d.addKey >= 0 && de.xletxzx.visuals.V.screen(mc) == null && GLFW.glfwGetKey(de.xletxzx.visuals.V.window(mc), d.addKey) == GLFW.GLFW_PRESS;
        if (down && !keyDown && d.on) {
            Wp w = addHere(mc);
            if (w != null) try {
                de.xletxzx.visuals.V.msg(p, net.minecraft.network.chat.Component.literal("§b⚑ §7Waypoint made: §f" + w.name + " §8(" + w.x + " " + w.y + " " + w.z + ")"), true);
            } catch (Throwable ignored) {}
        }
        keyDown = down;
    }

    // ---------------------------------------------------------------- draw
    /** Every frame: the markers of this world + dimension on the screen. */
    static void renderHud(GuiGraphics g) {
        Data d = cfg();
        Minecraft mc = Minecraft.getInstance();
        if (!d.on || Ego.hidden(ExtrasPanel.WAYPOINTS) || d.list.isEmpty() || mc.level == null || mc.player == null || de.xletxzx.visuals.V.hideGui(mc) || !WorldView.ready()) return;
        String world = worldKey(mc), dim = dimKey(mc);
        net.minecraft.world.phys.Vec3 cam = de.xletxzx.visuals.V.camPos(mc);
        int gw = g.guiWidth(), gh = g.guiHeight();
        float sc = d.scale / 100f;
        var font = mc.font;

        // far ones first, so the near ones are drawn on top
        List<Wp> show = new ArrayList<>();
        for (Wp w : d.list) if (w.visible && here(w, world, dim)) show.add(w);
        show.sort((a, b) -> Double.compare(dist2(b, cam), dist2(a, cam)));

        for (Wp w : show) {
            double dist = Math.sqrt(dist2(w, cam));
            if (d.maxDist > 0 && dist > d.maxDist * 100.0) continue;
            // far away: the marker is put on a point 64 blocks away in the same direction (same spot on screen, exact)
            double tx = w.x + 0.5, ty = w.y + 1.2, tz = w.z + 0.5;
            if (dist > 64) {
                double f = 64 / dist;
                tx = cam.x + (tx - cam.x) * f; ty = cam.y + (ty - cam.y) * f; tz = cam.z + (tz - cam.z) * f;
            }
            double[] s = WorldView.toScreen(tx, ty, tz, gw, gh);
            if (s == null) continue;
            if (s[0] < -60 || s[0] > gw + 60 || s[1] < -40 || s[1] > gh + 40) continue;

            String label = w.name + (d.distance ? " §7[" + (int) Math.round(dist) + "m]" : "");
            String sub = d.coords ? w.x + " " + w.y + " " + w.z : null;
            // looking right at it: brighter
            double off = Math.hypot(s[0] - gw / 2.0, s[1] - gh / 2.0);
            boolean focus = off < 40;

            var pose = g.pose();
            pose.pushMatrix();
            pose.translate((float) s[0], (float) s[1]);
            pose.scale(sc, sc);
            int col = w.color | 0xFF000000;
            // diamond marker
            for (int i = 0; i < 5; i++) {
                Tone.fill(g, -i, -10 + i, i + 1, -9 + i, col);
                Tone.fill(g, -i, 0 - i, i + 1, 1 - i, col);
            }
            Tone.fill(g, -1, -6, 2, -4, 0xFF000000 | (w.death ? 0x400000 : 0x101820));
            if (w.death) Tone.fill(g, -1, -7, 2, -3, 0xFF2A0000);
            // name box
            int tw = font.width(label);
            int bw = tw + 8, bx = -bw / 2, by = -26;
            int bg = focus ? 0xB0000000 : 0x78000000;
            Tone.fill(g, bx, by, bx + bw, by + 12, bg);
            Tone.fill(g, bx, by + 11, bx + bw, by + 12, col);
            Tone.text(g, font, label, bx + 4, by + 2, 0xFFFFFFFF, true);
            if (sub != null) {
                int sw = font.width(sub) + 6;
                Tone.fill(g, -sw / 2, by - 11, sw / 2 + 1, by - 1, 0x60000000);
                Tone.text(g, font, sub, -sw / 2 + 3, by - 10, 0xFFCCCCCC, true);
            }
            pose.popMatrix();
        }
    }

    private static double dist2(Wp w, net.minecraft.world.phys.Vec3 c) {
        double dx = w.x + 0.5 - c.x, dy = w.y + 0.5 - c.y, dz = w.z + 0.5 - c.z;
        return dx * dx + dy * dy + dz * dz;
    }
}
