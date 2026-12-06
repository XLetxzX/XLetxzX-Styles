package de.xletxzx.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Extras > Kill Animation: many effects (some run for a moment, like a shockwave), colours and sounds. */
public final class KillFx {
    private KillFx() {}

    public static final String[] ANIMS = {
        "Shockwave", "Double Shockwave", "Lightning", "Totem", "Flames", "Soul Fire", "Hearts", "Fireworks",
        "Blood Burst", "Spiral", "Pillar of Light", "Explosion", "Confetti", "Galaxy", "Snow Burst", "Ender",
        "Soul Rise", "Crystal Shards", "Halo", "Sonic Boom", "Dust Cloud", "Cherry Blossom"};
    /** Which animations use your colours. */
    private static final boolean[] COLORED = {true, true, false, false, false, false, false, true,
        true, true, true, false, true, true, false, false, false, true, true, false, false, false};

    public static final String[] SOUNDS = {
        "None", "Thunder", "Totem", "Level Up", "Anvil", "Bell", "Explosion", "Enderman", "Firework", "Pling",
        "Chime", "Note Bell", "Amethyst", "XP Orb", "Wither Spawn", "Wither Death", "Dragon Growl", "Glass Break",
        "Blaze Shoot", "Sonic Boom", "Trident Thunder", "Challenge Complete", "Critical Hit", "Beacon", "End Portal",
        "Zombie Cure", "Evoker Spell", "Wind Charge", "Mace Smash", "Ender Eye"};
    private static final Object[] SOUND_EVENTS = {
        null, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundEvents.TOTEM_USE, SoundEvents.PLAYER_LEVELUP, SoundEvents.ANVIL_LAND,
        SoundEvents.BELL_BLOCK, SoundEvents.GENERIC_EXPLODE, SoundEvents.ENDERMAN_TELEPORT, SoundEvents.FIREWORK_ROCKET_BLAST,
        SoundEvents.NOTE_BLOCK_PLING, SoundEvents.NOTE_BLOCK_CHIME, SoundEvents.NOTE_BLOCK_BELL, SoundEvents.AMETHYST_BLOCK_CHIME,
        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundEvents.WITHER_SPAWN, SoundEvents.WITHER_DEATH, SoundEvents.ENDER_DRAGON_GROWL,
        SoundEvents.GLASS_BREAK, SoundEvents.BLAZE_SHOOT, SoundEvents.WARDEN_SONIC_BOOM, SoundEvents.TRIDENT_THUNDER,
        SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundEvents.PLAYER_ATTACK_CRIT, SoundEvents.BEACON_ACTIVATE,
        SoundEvents.END_PORTAL_SPAWN, SoundEvents.ZOMBIE_VILLAGER_CURE, SoundEvents.EVOKER_CAST_SPELL,
        SoundEvents.BREEZE_WIND_CHARGE_BURST, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundEvents.ENDER_EYE_DEATH};

    static boolean colored(int anim) { return anim >= 0 && anim < COLORED.length && COLORED[anim]; }

    private static final class Fx { double x, y, z, h; int type, age; }
    private static final List<Fx> ACTIVE = new ArrayList<>();
    private static final Random RNG = new Random();

    /** Plays the chosen kill effect at an entity. */
    static void play(Minecraft mc, Entity e) {
        if (e == null) return;
        playAt(mc, e.getX(), e.getY(), e.getZ(), e.getBbHeight());
    }

    /** Plays the effect at a spot (also when the player there was already taken away by the server). */
    static void playAt(Minecraft mc, double x, double y, double z, double height) {
        Config.Kill k = Config.get().kill;
        if (mc.level == null) return;
        synchronized (SHOWN) {   // drawn by the mod itself too (works with any particle setting)
            SHOWN.add(new double[]{x, y, z, height, System.currentTimeMillis(), Math.max(0, Math.min(ANIMS.length - 1, k.anim))});
            while (SHOWN.size() > 12) SHOWN.remove(0);
        }
        // no Minecraft particles any more: they float upwards by themselves; the drawn effect stays exactly where it is
        // the sound only when the death is near you (Sound range, default 16 blocks)
        double range = Math.max(4, k.soundRange);
        if (mc.player == null || mc.player.distanceToSqr(x, y, z) <= range * range)
            sound(mc, x, y + height / 2, z, k.sound, k.volume, k.pitch);
    }

    /** True while the mod plays its own sound (so the totem sound blocker lets our own "Totem" choice through). */
    static boolean playingOwn;

    static void sound(Minecraft mc, double x, double y, double z, int s, int vol, int pitch) {
        if (mc.level == null || s <= 0 || s >= SOUND_EVENTS.length) return;
        Object o = SOUND_EVENTS[s];
        SoundEvent ev = o instanceof Holder<?> h ? (SoundEvent) h.value() : (SoundEvent) o;
        if (ev == null) return;
        playingOwn = true;
        try {
            mc.level.playLocalSound(x, y, z, ev, SoundSource.PLAYERS, Math.max(0.05f, vol / 100f), Math.max(0.5f, pitch / 100f), false);
        } finally {
            playingOwn = false;
        }
    }

    /** Totem Pop Sound on: the normal totem sound is taken out (our own sounds are let through). */
    static boolean blocksTotemSound() {
        Config.Kill k = Config.get().kill;
        return k != null && k.popSoundOn && !playingOwn;
    }

    /** Every totem pop (server signal): plays the chosen pop sound at that player. */
    /** Totem pops: entity id -> time and last spot. A pop is NOT a death - no kill animation for it. */
    private static final java.util.Map<Integer, long[]> POPPED = new java.util.HashMap<>();
    private static final java.util.List<double[]> POP_SPOTS = new java.util.ArrayList<>();

    /** True when this entity popped a totem in the last 2 seconds. */
    static boolean poppedRecently(int id) {
        long[] t = POPPED.get(id);
        return t != null && System.currentTimeMillis() - t[0] < 2000;
    }

    /** True when a totem was popped right at this spot in the last 2 seconds. */
    static boolean popNear(double x, double y, double z) {
        long now = System.currentTimeMillis();
        POP_SPOTS.removeIf(p -> now - (long) p[3] > 2000);
        for (double[] p : POP_SPOTS) if (Math.abs(p[0] - x) + Math.abs(p[1] - y) + Math.abs(p[2] - z) < 3) return true;
        return false;
    }

    static void onPop(Minecraft mc, Entity e) {
        if (e != null) {
            POPPED.put(e.getId(), new long[]{System.currentTimeMillis()});
            POP_SPOTS.add(new double[]{e.getX(), e.getY(), e.getZ(), System.currentTimeMillis()});
            if (POPPED.size() > 200) POPPED.clear();
        }
        Config.Kill k = Config.get().kill;
        if (k == null || !k.popSoundOn || e == null) return;
        sound(mc, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), k.popSound, k.popVolume, k.popPitch);
    }

    /** Every client tick: runs the effects that last a moment (shockwave, spiral ...). */
    static void tick(Minecraft mc) {
        if (mc.level == null) { ACTIVE.clear(); return; }
        Iterator<Fx> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Fx f = it.next();
            if (!step(mc, f)) it.remove();
            f.age++;
        }
    }

    private static int col(Config.Kill k, int i, int n) {
        if (k.rainbow) return 0xFF000000 | (java.awt.Color.HSBtoRGB((i / (float) Math.max(1, n) + System.currentTimeMillis() / 1500f) % 1f, 0.8f, 1f) & 0xFFFFFF);
        return k.twoColors && (i % 2 == 1) ? k.color2 : k.color;
    }

    private static ParticleOptions dust(Config.Kill k, int i, int n, float size) {
        return new DustParticleOptions(col(k, i, n) & 0xFFFFFF, Math.max(0.2f, Math.min(4f, size)));
    }

    /** force = true: shown even with Particles "Minimal" / "Decreased" and from far away. */
    private static void add(Minecraft mc, ParticleOptions p, double x, double y, double z, double vx, double vy, double vz) {
        mc.level.addParticle(p, true, true, x, y, z, vx, vy, vz);
    }

    /** One tick of one effect; false when it is over. */
    private static boolean step(Minecraft mc, Fx f) {
        Config.Kill k = Config.get().kill;
        double s = k.size / 100.0, m = k.amount / 100.0;
        double cx = f.x, cy = f.y, cz = f.z, mid = f.y + f.h / 2;
        int a = f.age;
        switch (f.type) {
            case 0, 1 -> {   // shockwave: a coloured ring grows over the ground
                int dur = 12;
                for (int wave = 0; wave < (f.type == 1 ? 2 : 1); wave++) {
                    int t = a - wave * 5;
                    if (t < 0 || t > dur) continue;
                    double r = (0.3 + t * 0.28) * s * (wave == 1 ? 0.8 : 1);
                    int n = (int) (18 + r * 14 * m);
                    for (int i = 0; i < n; i++) {
                        double ang = i * Math.PI * 2 / n;
                        add(mc, dust(k, i, n, (float) (1.4 * s)), cx + Math.cos(ang) * r, cy + 0.1, cz + Math.sin(ang) * r, 0, 0.01, 0);
                    }
                }
                return a < dur + 6;
            }
            case 9 -> {      // spiral rising around the spot
                int dur = 20;
                for (int arm = 0; arm < 2; arm++) {
                    double ang = a * 0.55 + arm * Math.PI, r = 0.6 * s;
                    for (int q = 0; q < Math.max(1, (int) (2 * m)); q++)
                        add(mc, dust(k, arm, 2, (float) (1.2 * s)), cx + Math.cos(ang) * r, cy + a * 0.12 * s, cz + Math.sin(ang) * r, 0, 0, 0);
                }
                return a < dur;
            }
            case 10 -> {     // pillar of light
                int dur = 16;
                for (int i = 0; i < (int) (6 * m) + 1; i++) {
                    double yy = cy + RNG.nextDouble() * 6 * s;
                    add(mc, ParticleTypes.END_ROD, cx + (RNG.nextDouble() - 0.5) * 0.3, yy, cz + (RNG.nextDouble() - 0.5) * 0.3, 0, 0.05, 0);
                    add(mc, dust(k, i, 6, 1.5f), cx + (RNG.nextDouble() - 0.5) * 0.5 * s, yy, cz + (RNG.nextDouble() - 0.5) * 0.5 * s, 0, 0.02, 0);
                }
                return a < dur;
            }
            case 13 -> {     // galaxy: a turning disc of colours
                int dur = 18;
                int n = (int) (40 * m) + 6;
                for (int i = 0; i < n; i++) {
                    double rr = (i / (double) n) * 1.6 * s, ang = rr * 3 + a * 0.35 + (i % 3) * Math.PI * 2 / 3;
                    add(mc, dust(k, i, n, 1f), cx + Math.cos(ang) * rr, mid, cz + Math.sin(ang) * rr, 0, 0, 0);
                }
                return a < dur;
            }
            case 18 -> {     // halo above the head
                int dur = 16;
                int n = (int) (20 * m) + 8;
                double r = 0.45 * s;
                for (int i = 0; i < n; i++) {
                    double ang = i * Math.PI * 2 / n + a * 0.2;
                    add(mc, dust(k, i, n, 1f), cx + Math.cos(ang) * r, cy + f.h + 0.35, cz + Math.sin(ang) * r, 0, 0, 0);
                }
                return a < dur;
            }
            case 16 -> {     // souls rise for a moment
                for (int i = 0; i < (int) (3 * m) + 1; i++)
                    add(mc, ParticleTypes.SOUL, cx + (RNG.nextDouble() - 0.5) * s, cy + RNG.nextDouble() * f.h, cz + (RNG.nextDouble() - 0.5) * s, 0, 0.08, 0);
                return a < 14;
            }
            default -> {     // bursts: everything at once
                if (a == 0) burst(mc, f, k, s, m);
                return false;
            }
        }
    }

    private static void burst(Minecraft mc, Fx f, Config.Kill k, double s, double m) {
        double cx = f.x, cz = f.z, mid = f.y + f.h / 2;
        int n = (int) (28 * m) + 4;
        for (int i = 0; i < n; i++) {
            double dx = (RNG.nextDouble() - 0.5) * 0.5 * s, dy = RNG.nextDouble() * 0.45 * s, dz = (RNG.nextDouble() - 0.5) * 0.5 * s;
            double ox = (RNG.nextDouble() - 0.5) * 0.8 * s, oy = (RNG.nextDouble() - 0.5) * f.h, oz = (RNG.nextDouble() - 0.5) * 0.8 * s;
            double x = cx + ox, y = mid + oy, z = cz + oz;
            switch (f.type) {
                case 2 -> add(mc, ParticleTypes.ELECTRIC_SPARK, x, y, z, dx * 2, dy * 2, dz * 2);
                case 3 -> add(mc, ParticleTypes.TOTEM_OF_UNDYING, x, y, z, dx, dy + 0.2, dz);
                case 4 -> add(mc, ParticleTypes.FLAME, x, y, z, dx * 0.4, dy * 0.6, dz * 0.4);
                case 5 -> add(mc, ParticleTypes.SOUL_FIRE_FLAME, x, y, z, dx * 0.2, dy + 0.1, dz * 0.2);
                case 6 -> add(mc, ParticleTypes.HEART, x, y + 0.3, z, 0, 0.05, 0);
                case 7 -> { add(mc, ParticleTypes.FIREWORK, x, y, z, dx, dy, dz); add(mc, dust(k, i, n, 1.2f), x, y, z, dx, dy, dz); }
                case 8 -> add(mc, dust(k, i, n, (float) (1.6 * s)), x, y, z, dx, dy * 0.3, dz);
                case 11 -> { if (i < 3) add(mc, ParticleTypes.EXPLOSION, x, y, z, 0, 0, 0); add(mc, ParticleTypes.LARGE_SMOKE, x, y, z, dx * 0.3, 0.05, dz * 0.3); }
                case 12 -> add(mc, dust(k, i, n, 1.1f), x, y + 0.8, z, dx * 1.5, dy, dz * 1.5);
                case 14 -> add(mc, ParticleTypes.SNOWFLAKE, x, y, z, dx * 0.6, dy * 0.4, dz * 0.6);
                case 15 -> { add(mc, ParticleTypes.PORTAL, x, y, z, dx * 3, dy * 2, dz * 3); add(mc, ParticleTypes.REVERSE_PORTAL, x, y, z, dx, dy, dz); }
                case 17 -> { add(mc, ParticleTypes.END_ROD, x, y, z, dx * 1.4, dy, dz * 1.4); add(mc, dust(k, i, n, 1.3f), x, y, z, dx, dy, dz); }
                case 19 -> { if (i == 0) add(mc, ParticleTypes.SONIC_BOOM, cx, mid, cz, 0, 0, 0); add(mc, ParticleTypes.SCULK_SOUL, x, y, z, dx * 0.2, 0.05, dz * 0.2); }
                case 20 -> { add(mc, ParticleTypes.CLOUD, x, y, z, dx * 0.3, 0.02, dz * 0.3); add(mc, ParticleTypes.WHITE_ASH, x, y, z, dx, dy, dz); }
                case 21 -> add(mc, ParticleTypes.CHERRY_LEAVES, x, y + 0.6, z, dx, -0.02, dz);
                default -> add(mc, ParticleTypes.CRIT, x, y, z, dx, dy, dz);
            }
        }
    }

    // ---------------------------------------------------------------- preview in the menu
    private static final int[] BURST_COLS = {0, 0, 0xFFBFE9FF, 0xFFFFE066, 0xFFFF8A3D, 0xFF3DD5FF, 0xFFFF5C8A, 0, 0, 0, 0,
        0xFF9A9CB8, 0, 0, 0xFFFFFFFF, 0xFFB07CFF, 0xFF3DD5FF, 0, 0, 0xFF2BD4C6, 0xFFDDDDEE, 0xFFFFB7D5};

    /** A small moving picture of the chosen animation: a player in the middle, the effect around it. */
    static void preview(GuiGraphics g, int x, int y, int w, int h, Config.Kill k, int anim) {
        // night sky with a floor, so the colours stand out
        g.fillGradient(x, y, x + w, y + h, 0xFF0B0E1E, 0xFF1A1530);
        Ui.border(x, y, w, h, 0x33FFFFFF);
        int ground = y + h - 16;
        g.fillGradient(x + 1, ground, x + w - 1, y + h - 1, 0xFF2A2440, 0xFF15121F);
        Ui.fill(x + 1, ground, w - 2, 1, 0x55FFFFFF);
        long now = System.currentTimeMillis();
        double t = (now % 1800) / 1800.0;              // one loop every 1.8 s
        int cx = x + w / 2;
        int fh = Math.max(34, ground - y - 22);        // height of the player in the picture
        double f = fh / 34.0;                           // effects grow with the player
        double sz = k.size / 100.0 * f;
        // your own skin in the middle (falls back to a simple figure outside a world)
        Minecraft mc = Minecraft.getInstance();
        int py = ground - fh;
        Ui.fill(cx - (int) (14 * f), ground - 2, (int) (28 * f), 3, 0x55000000);   // shadow
        boolean skin = false;
        if (mc.player != null) {
            try {
                Bridge.menuPreview = true;
                int sc = (int) (fh / 1.95);
                g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
                net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(
                    g, cx - fh, py - 4, cx + fh, ground + 2, sc, 0.0625f, (float) Ui.mx, (float) Ui.my, mc.player);
                g.disableScissor();
                skin = true;
            } catch (Throwable ignored) {
            } finally {
                Bridge.menuPreview = false;
            }
        }
        if (!skin) {
            int u = Math.max(1, fh / 34);
            Ui.fill(cx - 4 * u, py, 8 * u, 8 * u, 0xFFC99A6B);
            Ui.fill(cx - 4 * u, py + 8 * u, 8 * u, 12 * u, 0xFF3D6FD6);
            Ui.fill(cx - 4 * u, py + 20 * u, 8 * u, 14 * u, 0xFF2A3A6A);
        }
        effect(cx, ground, fh, y, k, anim, t, 2);
    }

    /**
     * Draws the effect (2D) around a player standing at cx / ground with height fh pixels; t = 0..1 time of the
     * effect, d = dot size. Used by the preview AND in the game (so it shows no matter what the particle settings are).
     */
    static void effect(int cx, int ground, int fh, int y, Config.Kill k, int anim, double t, int d) {
        double f = fh / 34.0;
        double sz = k.size / 100.0 * f;
        int py = ground - fh;
        int mid = py + fh / 2;
        int n = (int) (26 * k.amount / 100.0) + 6;
        switch (anim) {
            case 0, 1 -> {
                for (int wave = 0; wave < (anim == 1 ? 2 : 1); wave++) {
                    double tt = t - wave * 0.25;
                    if (tt < 0 || tt > 0.75) continue;
                    double r = (6 + tt * 70) * sz, fade = 1 - tt / 0.75;
                    for (int i = 0; i < n * 2; i++) {
                        double ang = i * Math.PI * 2 / (n * 2);
                        int px = cx + (int) (Math.cos(ang) * r), pyy = ground - 1 + (int) (Math.sin(ang) * r * 0.25);
                        Ui.fill(px, pyy, d, d, Ui.alpha(col(k, i, n * 2), (int) (255 * fade)));
                    }
                }
            }
            case 9 -> {
                for (int i = 0; i < 24; i++) {
                    double p = (t * 24 - i) / 24.0;
                    if (p < 0) continue;
                    for (int arm = 0; arm < 2; arm++) {
                        double ang = i * 0.55 + arm * Math.PI;
                        int px = cx + (int) (Math.cos(ang) * 14 * sz), pyy = ground - (int) (i * 3 * sz);
                        Ui.fill(px, pyy, d, d, col(k, arm, 2));
                    }
                }
            }
            case 10 -> {
                int bh = (int) (ground - y - 4);
                Ui.fill(cx - 3, ground - (int) (bh * Math.min(1, t * 2)), 6, (int) (bh * Math.min(1, t * 2)), Ui.alpha(col(k, 0, 1), 120));
                Ui.fill(cx - 1, ground - (int) (bh * Math.min(1, t * 2)), 2, (int) (bh * Math.min(1, t * 2)), 0xEEFFFFFF);
            }
            case 13 -> {
                for (int i = 0; i < n * 2; i++) {
                    double rr = (i / (double) (n * 2)) * 36 * sz, ang = rr * 0.15 + t * Math.PI * 2 + (i % 3) * Math.PI * 2 / 3;
                    Ui.fill(cx + (int) (Math.cos(ang) * rr), mid + (int) (Math.sin(ang) * rr * 0.35), d, d, col(k, i, n * 2));
                }
            }
            case 18 -> {
                for (int i = 0; i < 20; i++) {
                    double ang = i * Math.PI * 2 / 20 + t * Math.PI * 2;
                    Ui.fill(cx + (int) (Math.cos(ang) * 9 * sz), py - 6 + (int) (Math.sin(ang) * 2.5), d, d, col(k, i, 20));
                }
            }
            case 16 -> {
                for (int i = 0; i < 10; i++) {
                    double p = (t + i * 0.1) % 1.0;
                    Ui.fill(cx - 10 + (int) (hash(i) * 20), ground - (int) (p * 50), d + 1, d + 1, Ui.alpha(0xFF3DD5FF, (int) (220 * (1 - p))));
                }
            }
            default -> {   // bursts
                double p = Math.min(1, t * 1.4);
                int a = (int) (255 * Math.max(0, 1 - p));
                for (int i = 0; i < n; i++) {
                    double ang = hash(i) * Math.PI * 2, sp = (10 + hash(i + 50) * 32) * sz;
                    int px = cx + (int) (Math.cos(ang) * sp * p);
                    int pyy = mid + (int) (Math.sin(ang) * sp * p * 0.8) + (anim == 12 || anim == 21 ? (int) (p * 18) : 0);   // hearts stay where they are
                    int c = colored(anim) ? col(k, i, n) : (anim == 12 ? (0xFF000000 | java.awt.Color.HSBtoRGB(hash(i + 9), 0.8f, 1f)) : BURST_COLS[anim]);
                    if (anim == 6) { Ui.fill(px - 1, pyy, d, d, Ui.alpha(c, a)); Ui.fill(px + 1, pyy, d, d, Ui.alpha(c, a)); Ui.fill(px, pyy + 2, 2, 1, Ui.alpha(c, a)); }
                    else Ui.fill(px, pyy, d, d, Ui.alpha(c, a));
                }
                if (anim == 2 && t < 0.25) {   // lightning bolt
                    int bx = cx, by = y + 4;
                    while (by < mid) { int nx = bx + (int) ((hash(by) - 0.5) * 10); Ui.fill(Math.min(bx, nx), by, Math.abs(nx - bx) + 2, 6, 0xEEDDF4FF); bx = nx; by += 6; }
                }
                if (anim == 19 && t < 0.5) Ui.fill(cx - (int) (t * 80), mid - 2, (int) (t * 160), 4, Ui.alpha(0xFF2BD4C6, (int) (200 * (1 - t * 2))));
            }
        }
    }

    /** Effects to draw in the world: {x, y, z, height, start ms, animation} */
    private static final List<double[]> SHOWN = new ArrayList<>();

    /**
     * Every frame: draws the running kill effects at their spot in the world, the same way as the preview.
     * This does not use Minecraft particles, so "Particles: Minimal" or other mods cannot hide it.
     */
    static void renderHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config.Kill k = Config.get().kill;
        if (mc.level == null || mc.player == null || k == null) return;
        List<double[]> list;
        synchronized (SHOWN) { if (SHOWN.isEmpty()) return; list = new ArrayList<>(SHOWN); }
        net.minecraft.client.Camera cam = mc.gameRenderer.getMainCamera();
        net.minecraft.world.phys.Vec3 cp = cam.position();
        org.joml.Vector3fc fw = cam.forwardVector(), up = cam.upVector(), lf = cam.leftVector();
        int gw = g.guiWidth(), gh = g.guiHeight();
        double F = (gh / 2.0) / Math.tan(Math.toRadians(Math.max(30, Math.min(110, mc.options.fov().get()))) / 2.0);
        long now = System.currentTimeMillis();
        GuiGraphics old = Ui.g;
        Ui.g = g;
        try {
            for (double[] e : list) {
                int anim = (int) e[5];
                double dur = anim == 1 ? 2200 : 1800;
                double age = now - e[4];
                if (age > dur) { synchronized (SHOWN) { SHOWN.remove(e); } continue; }
                double[] feet = proj(e[0], e[1], e[2], cp, fw, up, lf, F, gw, gh);
                double[] head = proj(e[0], e[1] + e[3], e[2], cp, fw, up, lf, F, gw, gh);
                if (feet == null || head == null) continue;   // behind you
                int fh = (int) (feet[1] - head[1]);
                if (fh < 6) continue;                         // very far away
                int d = Math.max(1, Math.min(6, fh / 17));
                effect((int) feet[0], (int) feet[1], fh, (int) (head[1] - fh * 1.5), k, anim, Math.min(1, age / 1800.0), d);
            }
        } finally {
            Ui.g = old;
        }
    }

    private static double[] proj(double x, double y, double z, net.minecraft.world.phys.Vec3 cp, org.joml.Vector3fc fw,
                                 org.joml.Vector3fc up, org.joml.Vector3fc lf, double F, int gw, int gh) {
        // the exact camera of this frame (bobbing, hurt shake, sprint FOV ...): the effect stays glued to its spot
        if (WorldView.ready()) return WorldView.toScreen(x, y, z, gw, gh);
        double dx = x - cp.x, dy = y - cp.y, dz = z - cp.z;
        double depth = dx * fw.x() + dy * fw.y() + dz * fw.z();
        if (depth < 0.3) return null;
        return new double[]{gw / 2.0 - (dx * lf.x() + dy * lf.y() + dz * lf.z()) / depth * F,
                            gh / 2.0 - (dx * up.x() + dy * up.y() + dz * up.z()) / depth * F};
    }

    private static float hash(int n) {
        int x = n * 374761393 + 668265263;
        x = (x ^ (x >>> 13)) * 1274126177;
        x ^= (x >>> 16);
        return (x & 0xFFFF) / 65535f;
    }
}
