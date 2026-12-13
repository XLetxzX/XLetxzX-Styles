package de.xletxzx.visuals;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cosmetics: capes and pets that follow you. Everything is made only on your own computer, so only you see it -
 * other players (also other XLetxzX Visual´s users) never see any of it.
 */
public final class Cosmetics {
    private Cosmetics() {}

    // ================================================================ CAPES
    interface Design { int px(int u, int v); }   // u 0..9 (left to right), v 0..15 (top to bottom), opaque ARGB

    static final class Cape {
        final String key, name; final Design d; int[] thumb;
        Cape(String key, String name, Design d) { this.key = key; this.name = name; this.d = d; }
        int[] thumb() {
            if (thumb == null) { thumb = new int[160]; for (int v = 0; v < 16; v++) for (int u = 0; u < 10; u++) thumb[v * 10 + u] = 0xFF000000 | d.px(u, v); }
            return thumb;
        }
    }

    private static int hash(int a, int b, int s) {
        int h = a * 374761393 + b * 668265263 + s * 2147483647;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }
    private static float rnd(int a, int b, int s) { return (hash(a, b, s) & 0xFFFF) / 65535f; }
    private static int lerp(int a, int b, float t) { return Ui.mix(a, b, Math.max(0, Math.min(1, t))) | 0xFF000000; }
    private static int vgrad(int top, int bot, int v) { return lerp(top, bot, v / 15f); }
    private static boolean edge(int u, int v) { return u == 0 || u == 9 || v == 0 || v == 15; }
    private static int solid(int col, int border, int u, int v) { return edge(u, v) ? border : col; }
    private static int rainbow(float t) { return 0xFF000000 | Ui.hsv(t, 0.85f, 1f); }

    private static final String[] CREEPER = {
        "..........", "..........", "..........", ".##....##.", ".##....##.", "....##....", "...####...", "...####...",
        "...#..#...", "..........", "..........", "..........", "..........", "..........", "..........", ".........."};
    private static final String[] HEART = {
        "..........", "..........", "..........", "..........", ".##...##..", "####.####.", "#########.", "#########.",
        ".#######..", "..#####...", "...###....", "....#.....", "..........", "..........", "..........", ".........."};
    private static int mask(String[] m, int u, int v) { return m[v].charAt(u) == '#' ? 1 : 0; }

    static final List<Cape> CAPES = new ArrayList<>();
    static {
        CAPES.add(new Cape("crimson", "Crimson", (u, v) -> solid(0xB0122A, 0xFFD27A, u, v)));
        CAPES.add(new Cape("ocean", "Ocean", (u, v) -> solid(0x1F4FBF, 0xBFE4FF, u, v)));
        CAPES.add(new Cape("emerald", "Emerald", (u, v) -> solid(0x17A35A, 0x0C4D2B, u, v)));
        CAPES.add(new Cape("gold", "Gold", (u, v) -> edge(u, v) ? 0x8A5A00 : lerp(0xFFE066, 0xE0A000, (u + v) / 24f)));
        CAPES.add(new Cape("midnight", "Midnight", (u, v) -> solid(0x15152A, 0x6A5AFF, u, v)));
        CAPES.add(new Cape("snow", "Snow", (u, v) -> rnd(u, v, 7) > 0.85f ? 0xBFD8FF : 0xF4F8FF));
        CAPES.add(new Cape("sunset", "Sunset", (u, v) -> vgrad(0xFFB13B, 0x7A2A9E, v)));
        CAPES.add(new Cape("aqua", "Aqua", (u, v) -> vgrad(0x5CF2FF, 0x1A3FA8, v)));
        CAPES.add(new Cape("lava", "Lava", (u, v) -> lerp(0xFF3000, 0xFFD000, (float) (0.5 + 0.5 * Math.sin(u * 0.9 + v * 0.6) * rnd(u, v, 3)))));
        CAPES.add(new Cape("toxic", "Toxic", (u, v) -> rnd(u, v, 11) > 0.8f ? 0xC8FF3A : vgrad(0x2A5A12, 0x6BD620, v)));
        CAPES.add(new Cape("candy", "Cotton Candy", (u, v) -> lerp(0xFF9AD5, 0x9AD8FF, (u + v) / 24f)));
        CAPES.add(new Cape("aurora", "Aurora", (u, v) -> lerp(0x0B1A2E, lerp(0x3DFFB0, 0xB07CFF, u / 9f), (float) Math.max(0, Math.sin((v + u * 0.7) * 0.7)))));
        CAPES.add(new Cape("stripes", "Stripes", (u, v) -> (v / 2) % 2 == 0 ? 0x1E1E2A : 0x3D8BFF));
        CAPES.add(new Cape("candycane", "Candy Cane", (u, v) -> ((u + v) / 2) % 2 == 0 ? 0xE02030 : 0xFFFFFF));
        CAPES.add(new Cape("zebra", "Zebra", (u, v) -> ((u + v + (int) (Math.sin(v) * 1.5)) / 2) % 2 == 0 ? 0x111111 : 0xF0F0F0));
        CAPES.add(new Cape("rainbow", "Rainbow", (u, v) -> rainbow(u / 10f)));
        CAPES.add(new Cape("pride", "Pride", (u, v) -> rainbow(v / 16f)));
        CAPES.add(new Cape("checker", "Checker", (u, v) -> (u + v) % 2 == 0 ? 0x111111 : 0xEEEEEE));
        CAPES.add(new Cape("galaxy", "Galaxy", (u, v) -> { float r = rnd(u, v, 5); return r > 0.92f ? 0xFFFFFF : r > 0.86f ? 0xFFD6F5 : lerp(0x120A2A, 0x4A1A7A, (float) (0.5 + 0.5 * Math.sin(u * 0.7 + v * 0.4))); }));
        CAPES.add(new Cape("flames", "Flames", (u, v) -> { float t = v / 15f + (rnd(u, 0, 9) - 0.5f) * 0.5f; return t > 0.75f ? 0xFFF04A : t > 0.5f ? 0xFF8A1A : t > 0.3f ? 0xD62A0A : 0x2A0A05; }));
        CAPES.add(new Cape("creeper", "Creeper", (u, v) -> mask(CREEPER, u, v) == 1 ? 0x0F1F0F : (rnd(u, v, 2) > 0.6f ? 0x4FB33F : 0x3D9A30)));
        CAPES.add(new Cape("ender", "Enderman", (u, v) -> v == 5 && (u == 1 || u == 2 || u == 7 || u == 8) ? 0xE07AFF : v == 5 && (u == 3 || u == 6) ? 0xC03AF0 : 0x101010));
        CAPES.add(new Cape("xletxzx", "XLetxzX", (u, v) -> { int vv = v - 3; boolean x = vv >= 0 && vv < 10 && (Math.abs(u - vv) <= 0 || Math.abs((9 - u) - vv) <= 0); return x ? 0xFFD27A : edge(u, v) ? 0x3D8BFF : 0x0C0E17; }));
        CAPES.add(new Cape("heart", "Heart", (u, v) -> mask(HEART, u, v) == 1 ? 0xFF2A5A : 0xFFD6E5));
        CAPES.add(new Cape("bee", "Bee", (u, v) -> (v / 3) % 2 == 0 ? 0xFFC81A : 0x1A1A1A));
        CAPES.add(new Cape("waves", "Waves", (u, v) -> (v + (int) Math.round(Math.sin(u * 0.9) * 1.2)) % 4 < 2 ? 0x2A7AFF : 0xBFE8FF));
        CAPES.add(new Cape("matrix", "Matrix", (u, v) -> { float r = rnd(u, v, 4); int head = (int) (rnd(u, 1, 8) * 16); return v == head ? 0xD0FFD0 : r > 0.55f && v < head ? 0x1FD14A : 0x031A08; }));
        CAPES.add(new Cape("lightning", "Lightning", (u, v) -> { int c = 5 + (v % 6 < 3 ? -(v % 3) : (v % 3)) - 1; return u == c || u == c + 1 ? 0xFFF36A : 0x1A1A3A; }));
        CAPES.add(new Cape("germany", "Germany", (u, v) -> v < 5 ? 0x111111 : v < 11 ? 0xDD0000 : 0xFFCC00));
        CAPES.add(new Cape("cherry", "Cherry Blossom", (u, v) -> rnd(u, v, 13) > 0.78f ? 0xFFFFFF : rnd(u, v, 14) > 0.6f ? 0xFF9AC8 : 0xFFC4DE));
        CAPES.add(new Cape("pumpkin", "Pumpkin", (u, v) -> (v == 5 && (u == 2 || u == 3 || u == 6 || u == 7)) || (v == 9 && u >= 2 && u <= 7) || (v == 10 && (u == 3 || u == 5)) ? 0xFFE04A : u % 3 == 0 ? 0xC86A10 : 0xE88A1A));
        CAPES.add(new Cape("ice", "Ice", (u, v) -> rnd(u, v, 21) > 0.75f ? 0xFFFFFF : lerp(0xA8E4FF, 0x6AB8F0, (u + v) / 24f)));
        CAPES.add(new Cape("night", "Night Sky", (u, v) -> (u >= 6 && u <= 7 && v >= 2 && v <= 3) ? 0xFFF8D0 : rnd(u, v, 31) > 0.9f ? 0xFFFFFF : vgrad(0x0A0A30, 0x203070, v)));
        CAPES.add(new Cape("purple", "Amethyst", (u, v) -> rnd(u, v, 41) > 0.7f ? 0xD9A8FF : lerp(0x5A2A9E, 0x8A4AD6, (u + v) / 24f)));
    }

    static Cape cape(String key) { for (Cape c : CAPES) if (c.key.equals(key)) return c; return null; }

    // ----- own pictures
    static Path folder() { return FabricLoader.getInstance().getGameDir().resolve("XLetxzX Capes"); }

    static final class Pic { final String file; final int[] thumb; Pic(String f, int[] t) { file = f; thumb = t; } }
    static List<Pic> pics = new ArrayList<>();
    private static boolean scanned;
    private static final Map<String, int[]> PIC_PIX = new HashMap<>();   // file -> argb pixels (w,h first)

    /** Folder for pictures AND 3D models (Blockbench .bbmodel / .json) for every cosmetic. */
    static Path folder3d() { return FabricLoader.getInstance().getGameDir().resolve("XLetxzX Cosmetics"); }

    static void rescan() {
        scanned = true;
        List<Pic> out = new ArrayList<>();
        PIC_PIX.clear();
        for (Path dir : new Path[]{folder3d(), folder()}) {
            try {
                Files.createDirectories(dir);
                try (var s = Files.list(dir)) {
                    for (Path p : s.sorted().toList()) {
                        String n = p.getFileName().toString(), l = n.toLowerCase();
                        if (!(l.endsWith(".png") || l.endsWith(".jpg") || l.endsWith(".jpeg") || l.endsWith(".bmp") || l.endsWith(".gif"))) continue;
                        if (PIC_PIX.containsKey(n)) continue;
                        // a picture next to a .json model with the same name is that model's texture, not a picture to pick
                        String base = n.substring(0, n.lastIndexOf('.'));
                        if (Files.exists(dir.resolve(base + ".json"))) continue;
                        int[] px = load(p);
                        if (px == null) continue;
                        PIC_PIX.put(n, px);
                        int[] t = new int[160];
                        for (int v = 0; v < 16; v++) for (int u = 0; u < 10; u++) t[v * 10 + u] = samplePic(px, (u + 0.5f) / 10f, (v + 0.5f) / 16f);
                        out.add(new Pic(n, t));
                        if (out.size() >= 80) break;
                    }
                }
            } catch (Throwable ignored) {}
        }
        pics = out;
        dirty = true;
        Cosmetics3D.reload();
        try { CosmeticIcons.clear(); } catch (Throwable ignored) {}
    }

    /** Pixels {w, h, argb...} of a picture from the folders, or null. */
    static int[] picPixels(String file) { pics(); return PIC_PIX.get(file); }

    /** Loads any picture file as {w, h, argb...}. */
    static int[] loadFile(Path p) { return load(p); }

    static List<Pic> pics() { if (!scanned) rescan(); return pics; }

    /** Loads a picture as {w, h, argb...}. PNG/JPG/BMP/GIF via Java, PNG also via Minecraft as fallback. */
    private static int[] load(Path p) {
        try {
            java.awt.image.BufferedImage im = javax.imageio.ImageIO.read(p.toFile());
            if (im != null) {
                int w = im.getWidth(), h = im.getHeight();
                int[] a = new int[w * h + 2];
                a[0] = w; a[1] = h;
                im.getRGB(0, 0, w, h, a, 2, w);
                return a;
            }
        } catch (Throwable ignored) {}
        try (InputStream in = Files.newInputStream(p)) {
            NativeImage ni = NativeImage.read(in);
            int w = ni.getWidth(), h = ni.getHeight();
            int[] a = new int[w * h + 2];
            a[0] = w; a[1] = h;
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) a[2 + y * w + x] = ni.getPixel(x, y);
            ni.close();
            return a;
        } catch (Throwable ignored) {}
        return null;
    }

    /** Picture cut to 10:16 from the middle (like "cover"), sampled at fu/fv 0..1. */
    private static int samplePic(int[] a, float fu, float fv) {
        int w = a[0], h = a[1];
        float cw = w, ch = h;
        if (w / (float) h > 10f / 16f) cw = h * 10f / 16f; else ch = w * 16f / 10f;
        float x0 = (w - cw) / 2f, y0 = (h - ch) / 2f;
        int x = Math.max(0, Math.min(w - 1, (int) (x0 + fu * cw)));
        int y = Math.max(0, Math.min(h - 1, (int) (y0 + fv * ch)));
        int c = a[2 + y * w + x];
        // transparent parts: dark, so the cape is never see-through
        int al = c >>> 24;
        if (al < 255) c = Ui.mix(0xFF101018, c | 0xFF000000, al / 255f);
        return c | 0xFF000000;
    }

    // ----- the texture
    private static Identifier capeId;
    private static DynamicTexture capeTex;
    private static String builtFor = null;
    private static boolean dirty = true;
    private static int counter;

    /** Texture of your cape, or null for none. Called while the skin is read (render thread). */
    public static Identifier capeId() { return capeId; }

    interface Sampler { int at(float fu, float fv); }

    private static void rebuild(Minecraft mc) {
        String want = Config.get().cos.cape == null ? "" : Config.get().cos.cape;
        if (!dirty && want.equals(builtFor)) return;
        dirty = false;
        builtFor = want;
        Identifier old = capeId;
        capeId = null;
        if (old != null) { try { mc.getTextureManager().release(old); } catch (Throwable ignored) {} }
        capeTex = null;
        Sampler s = null;
        int k = 1;
        if (want.startsWith("gen:")) {
            Cape c = cape(want.substring(4));
            if (c != null) s = (fu, fv) -> 0xFF000000 | c.d.px(Math.min(9, (int) (fu * 10)), Math.min(15, (int) (fv * 16)));
        } else if (want.startsWith("file:")) {
            pics();
            int[] px = PIC_PIX.get(want.substring(5));
            // as sharp as the picture allows (up to 16x the normal cape = 160 x 256 pixels on the back)
            if (px != null) { s = (fu, fv) -> samplePic(px, fu, fv); k = Math.max(4, Math.min(16, Math.min(px[0] / 10, px[1] / 16))); }
        }
        if (s == null) return;
        try {
            NativeImage img = paint(s, k);
            Identifier id = Identifier.fromNamespaceAndPath("xletxzx_visuals", "cosmetics/cape_" + (counter++));
            DynamicTexture tex = new DynamicTexture(() -> "xletxzx cape", img);
            mc.getTextureManager().register(id, tex);
            capeTex = tex;
            capeId = id;
        } catch (Throwable t) {
            System.out.println("[XLetxzX] cape could not be made: " + t);
        }
    }

    /** Standard cape layout (64x32, times k): outside 10x16 at (1,1), inside at (12,1), elytra at (22,0)-(46,22). */
    private static NativeImage paint(Sampler s, int k) {
        NativeImage img = new NativeImage(64 * k, 32 * k, true);
        for (int y = 0; y < 32 * k; y++) for (int x = 0; x < 64 * k; x++) img.setPixel(x, y, 0);
        int u0 = k, v0 = k, cw = 10 * k, chh = 16 * k;
        for (int y = 0; y < chh; y++) for (int x = 0; x < cw; x++) {
            float fu = (x + 0.5f) / cw, fv = (y + 0.5f) / chh;
            int c = s.at(fu, fv);
            img.setPixel(u0 + x, v0 + y, c);                                                  // outside (behind you)
            img.setPixel(12 * k + x, v0 + y, Ui.mix(c, 0xFF000000, 0.35f) | 0xFF000000);      // inside, a bit darker
        }
        for (int i = 0; i < cw; i++) {   // top and bottom edge
            for (int t = 0; t < k; t++) {
                img.setPixel(k + i, t, s.at((i + 0.5f) / cw, 0.01f));
                img.setPixel(11 * k + i, t, s.at((i + 0.5f) / cw, 0.99f));
            }
        }
        for (int y = 0; y < chh; y++) for (int t = 0; t < k; t++) {   // left and right edge
            img.setPixel(t, v0 + y, s.at(0.01f, (y + 0.5f) / chh));
            img.setPixel(11 * k + t, v0 + y, s.at(0.99f, (y + 0.5f) / chh));
        }
        for (int y = 0; y < 22 * k; y++) for (int x = 0; x < 24 * k; x++)   // elytra uses the cape too
            img.setPixel(22 * k + x, y, s.at((x + 0.5f) / (24 * k), (y + 0.5f) / (22 * k)));
        return img;
    }

    // ================================================================ PETS
    static final String[][] PETS = {
        {"cat", "Cat"}, {"wolf", "Wolf"}, {"fox", "Fox"}, {"rabbit", "Rabbit"}, {"chicken", "Chicken"}, {"pig", "Pig"},
        {"cow", "Cow"}, {"sheep", "Sheep"}, {"axolotl", "Axolotl"}, {"frog", "Frog"}, {"bee", "Bee"}, {"parrot", "Parrot"},
        {"allay", "Allay"}, {"panda", "Panda"}, {"turtle", "Turtle"}, {"ocelot", "Ocelot"}, {"polar_bear", "Polar Bear"},
        {"armadillo", "Armadillo"}, {"goat", "Goat"}, {"sniffer", "Sniffer"}
    };
    static final int MAX_PETS = 3;
    private static final int ID0 = -900000;

    private static boolean flyer(String id) { return id.equals("bee") || id.equals("parrot") || id.equals("allay"); }

    public static boolean isPet(Entity e) { int id = e.getId(); return id <= ID0 && id > ID0 - 100; }

    private static final List<Entity> live = new ArrayList<>();
    private static final List<String> liveIds = new ArrayList<>();
    private static ClientLevel liveLevel;
    private static boolean liveBaby;

    private static void despawn() {
        ClientLevel lvl = liveLevel;
        if (lvl != null) for (Entity e : live) { try { lvl.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED); } catch (Throwable ignored) {} }
        live.clear();
        liveIds.clear();
    }

    private static void spawn(Minecraft mc, List<String> ids) {
        LocalPlayer pl = mc.player;
        ClientLevel lvl = mc.level;
        liveLevel = lvl;
        liveBaby = Config.get().cos.babies;
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            liveIds.add(id);
            try {
                EntityType<?> type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(net.minecraft.resources.Identifier.parse("minecraft:" + id)).orElse(null);
                if (type == null) continue;
                Entity e = type.create(lvl, EntitySpawnReason.LOAD);
                if (e == null) continue;
                e.setId(ID0 - i);
                e.setSilent(true);
                //#if MC >= 26.3
                //$$ e.setPermanentlyInvulnerable(true);
                //#else
                e.setInvulnerable(true);
                //#endif
                e.setNoGravity(true);
                if (liveBaby && e instanceof AgeableMob a) a.setBaby(true);
                Vec3 p = target(pl, i, ids.size(), id);
                e.snapTo(p, pl.getYRot(), 0);
                if (e instanceof LivingEntity le) { le.setYHeadRot(pl.getYRot()); le.setYBodyRot(pl.getYRot()); }
                lvl.addEntity(e);
                live.add(e);
            } catch (Throwable t) {
                System.out.println("[XLetxzX] pet " + id + " could not be made: " + t);
            }
        }
    }

    /** Where pet i of n wants to be: behind you, next to each other. */
    private static Vec3 target(LocalPlayer pl, int i, int n, String id) {
        double yaw = Math.toRadians(pl.getYRot());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);   // forward
        double rx = -fz, rz = fx;                          // right
        double side = (i - (n - 1) / 2.0) * 1.3;
        double back = Math.max(1, Config.get().cos.petDist);
        double x = pl.getX() - fx * back + rx * side, z = pl.getZ() - fz * back + rz * side;
        double y;
        if (flyer(id)) y = pl.getY() + 1.4 + Math.sin((pl.tickCount + i * 20) * 0.1) * 0.15;
        else { y = ground(pl.level(), x, pl.getY(), z); if (Double.isNaN(y)) y = pl.getY(); }
        return new Vec3(x, y, z);
    }

    /**
     * Top of the first solid block under x/z, searched from height y down (up to 128 blocks, so animals stay on the
     * ground while you fly high). NaN when there is no ground (void).
     */
    private static double ground(net.minecraft.world.level.Level lvl, double x, double y, double z) {
        int top = (int) Math.floor(y) + 2;
        int bottom = Math.max(lvl.getMinY(), top - 128);
        BlockPos.MutableBlockPos bp = new BlockPos.MutableBlockPos();
        for (int by = top; by >= bottom; by--) {
            bp.set(Math.floor(x), by, Math.floor(z));
            BlockState st = lvl.getBlockState(bp);
            VoxelShape sh = st.getCollisionShape(lvl, bp);
            if (!sh.isEmpty()) {
                double h = by + sh.max(Direction.Axis.Y);
                if (h <= y + 1.6) return h;
            }
        }
        return Double.NaN;
    }

    private static void movePets(Minecraft mc) {
        LocalPlayer pl = mc.player;
        int n = live.size();
        for (int i = 0; i < n; i++) {
            Entity e = live.get(i);
            String id = liveIds.size() > i ? liveIds.get(i) : "";
            Vec3 want = target(pl, i, n, id), now = e.position();
            double dx = want.x - now.x, dz = want.z - now.z, d = Math.sqrt(dx * dx + dz * dz);
            Vec3 next;
            float yaw;
            // only the distance on the ground counts: flying high above does not pull ground animals up
            if (d > 20 || (flyer(id) && e.distanceToSqr(pl) > 30 * 30)) {
                next = want;
                yaw = pl.getYRot();
            } else if (d > 0.25) {
                double step = Math.min(d, 0.22 + d * 0.12);
                double nx = now.x + dx / d * step, nz = now.z + dz / d * step;
                double ny;
                if (flyer(id)) ny = now.y + (want.y - now.y) * 0.3;
                else {   // walk over the ground below them (start a bit above, so they can step up blocks)
                    ny = ground(pl.level(), nx, Math.min(Math.max(now.y, pl.getY()), now.y + 1), nz);
                    if (Double.isNaN(ny)) ny = now.y;
                }
                next = new Vec3(nx, ny, nz);
                yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            } else {
                double ny = flyer(id) ? now.y + (want.y - now.y) * 0.3 : now.y;
                next = new Vec3(now.x, ny, now.z);
                double lx = pl.getX() - now.x, lz = pl.getZ() - now.z;   // look at you
                yaw = (float) Math.toDegrees(Math.atan2(-lx, lz));
            }
            e.moveOrInterpolateTo(next, yaw, 0);
            if (e instanceof LivingEntity le) { le.setYHeadRot(yaw); le.setYBodyRot(yaw); }
        }
    }

    // ================================================================ tick
    static void tick(Minecraft mc) {
        try { rebuild(mc); } catch (Throwable ignored) {}
        try {
            if (mc.level == null || mc.player == null) { live.clear(); liveIds.clear(); liveLevel = null; return; }
            Config.Cosmetics c = Config.get().cos;
            List<String> want = new ArrayList<>();
            if (!Ego.hidden(ExtrasPanel.COS)) for (String s : c.pets) if (s != null && want.size() < MAX_PETS) want.add(s);
            boolean gone = false;
            for (Entity e : live) if (e.isRemoved() || mc.level.getEntity(e.getId()) != e) gone = true;
            if (mc.level != liveLevel) { live.clear(); liveIds.clear(); liveLevel = null; }
            if (gone || !want.equals(liveIds) || c.babies != liveBaby) {
                despawn();
                if (!want.isEmpty()) spawn(mc, want);
            }
            if (!live.isEmpty()) movePets(mc);
        } catch (Throwable t) {
            System.out.println("[XLetxzX] pets: " + t);
        }
    }
}
