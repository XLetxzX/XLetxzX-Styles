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

    private static final String[] BASE_SOUNDS = {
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

    /** All sounds you can pick: the ones above, then every other one of Extras > Sounds (only ever add at the end there). */
    public static final String[] SOUNDS;
    private static final Object[] ALL_EVENTS;
    static {
        List<String> names = new ArrayList<>(List.of(BASE_SOUNDS));
        List<Object> ev = new ArrayList<>(java.util.Arrays.asList(SOUND_EVENTS));
        for (String[] s : Sounds.LIB) {
            if (s[1].isEmpty() || s[1].equals("-") || names.contains(s[0])) continue;
            names.add(s[0]);
            ev.add(SoundEvent.createVariableRangeEvent(net.minecraft.resources.Identifier.withDefaultNamespace(s[1])));
        }
        SOUNDS = names.toArray(new String[0]);
        ALL_EVENTS = ev.toArray();
    }

    private static SoundEvent event(int s) {
        if (s <= 0 || s >= ALL_EVENTS.length) return null;
        Object o = ALL_EVENTS[s];
        return o instanceof Holder<?> h ? (SoundEvent) h.value() : (SoundEvent) o;
    }

    /** Plays a sound just for you (the Play buttons of the menu, also without a world). */
    static void test(int s, int vol, int pitch) {
        SoundEvent ev = event(s);
        if (ev == null) return;
        playingOwn = true;
        try {
            Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(ev, Math.max(0.5f, pitch / 100f), Math.max(0.05f, vol / 100f)));
        } finally { playingOwn = false; }
    }

    /** Effects > Mace with an own sound: Minecraft's smash sound is left out. */
    static boolean mutesMace(String path) {
        if (!path.startsWith("item.mace.smash")) return false;
        Config.EffectFx f = fx().mace;
        return f.soundOn && f.mute;
    }

    private static boolean near(Minecraft mc, double x, double y, double z, int range) {
        return mc.player != null && mc.player.distanceToSqr(x, y, z) <= (double) range * range;
    }

    static boolean colored(int anim) { return anim >= 0 && anim < COLORED.length && COLORED[anim]; }

    private static final class Fx { double x, y, z, h; int type, age; }
    private static final List<Fx> ACTIVE = new ArrayList<>();
    private static final Random RNG = new Random();

    /** Plays the chosen kill effect at an entity. */
    static void play(Minecraft mc, Entity e) {
        if (e == null) return;
        playAt(mc, e.getX(), e.getY(), e.getZ(), e.getBbHeight());
    }

    // ---------------------------------------------------------------- Effects page: kill (0), mace (1), totem pop (2)
    static Config.Effects fx() {
        Config c = Config.get();
        if (c.effects == null) c.effects = new Config.Effects();
        if (c.effects.mace == null) c.effects.mace = new Config.EffectFx();
        if (c.effects.pop == null) c.effects.pop = new Config.EffectFx();
        return c.effects;
    }

    private static final Config.Kill[] STYLE = {null, new Config.Kill(), new Config.Kill()};

    /** The look settings for an effect source: 0 = kill (Kill Animation settings), 1 = mace, 2 = totem pop. */
    static Config.Kill style(int src) {
        if (src <= 0 || src > 2) {
            Config.Kill own = Config.get().kill;
            if (own.look == null) own.look = new Config.FxLook();
            return own;
        }
        Config.EffectFx f = src == 1 ? fx().mace : fx().pop;
        Config.Kill s = STYLE[src];
        s.anim = f.anim; s.size = f.size; s.amount = f.amount; s.speed = f.speed;
        if (f.look == null) f.look = new Config.FxLook();
        s.color = f.color; s.color2 = f.color2; s.twoColors = f.twoColors; s.rainbow = !f.custom; s.look = f.look;
        return s;
    }

    /** Effect time for one run, in ms (slower / faster with Speed). */
    static double duration(Config.Kill k, int anim) {
        double base = anim == 1 ? 2200 : 1800;
        return base * 100.0 / Math.max(10, k.speed <= 0 ? 100 : k.speed);
    }

    /** Draws an effect of a source (mace / totem pop) at a spot, without sound. */
    static void showAt(Minecraft mc, double x, double y, double z, double height, int src) {
        if (mc.level == null) return;
        Config.Kill k = style(src);
        synchronized (SHOWN) {
            SHOWN.add(new double[]{x, y, z, height, System.currentTimeMillis(), Math.max(0, Math.min(ANIMS.length - 1, k.anim)), src});
            while (SHOWN.size() > 12) SHOWN.remove(0);
        }
    }

    /** Mace smash by you (falling while you hit with a mace): plays the mace effect at the target. */
    static void onMaceHit(Minecraft mc, Entity target) {
        Config.EffectFx f = fx().mace;
        if (!f.on && !f.soundOn || target == null || mc.player == null) return;
        if (f.players && !(target instanceof net.minecraft.world.entity.player.Player)) return;
        if (!mc.player.getMainHandItem().is(net.minecraft.world.item.Items.MACE)) return;
        if (mc.player.fallDistance < f.minFall / 10.0 || mc.player.onGround()) return;
        if (f.on) showAt(mc, target.getX(), target.getY(), target.getZ(), target.getBbHeight(), 1);
        if (f.soundOn) sound(mc, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), f.sound, f.volume, f.pitch);
    }

    /** Plays the effect at a spot (also when the player there was already taken away by the server). */
    static void playAt(Minecraft mc, double x, double y, double z, double height) {
        Config.Kill k = Config.get().kill;
        if (mc.level == null) return;
        synchronized (SHOWN) {   // drawn by the mod itself too (works with any particle setting)
            SHOWN.add(new double[]{x, y, z, height, System.currentTimeMillis(), Math.max(0, Math.min(ANIMS.length - 1, k.anim)), 0});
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
        SoundEvent ev = event(s);
        if (mc.level == null || ev == null) return;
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
        if (k == null || !k.popSoundOn || playingOwn) return false;
        // with a totem sound picked in Extras > Sounds, the normal sound goes to Sounds.replace (it plays the picked one)
        Config.Snd sc = Sounds.cfg();
        String tp = sc.ev.get("totem");
        return !(sc.on && tp != null && !tp.isEmpty());
    }

    /** Every totem pop (server signal): plays the chosen pop sound at that player. */
    /** Totem pops: entity id -> time and last spot. A pop is NOT a death - no kill animation for it. */
    private static final java.util.Map<Integer, long[]> POPPED = new java.util.HashMap<>();
    private static final java.util.List<double[]> POP_SPOTS = new java.util.ArrayList<>();

    /** True when this entity popped a totem in the last 2 seconds. */
    static boolean poppedRecently(int id) {
        long[] t = POPPED.get(id);
        return t != null && System.currentTimeMillis() - t[0] < 3000;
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
        // Effects > Totem Pop: the chosen effect at the player who popped
        Config.EffectFx pf = fx().pop;
        if (pf.on && e != null && (pf.own || e != mc.player) && near(mc, e.getX(), e.getY(), e.getZ(), pf.range)) showAt(mc, e.getX(), e.getY(), e.getZ(), e.getBbHeight(), 2);
        Config.Kill k = Config.get().kill;
        if (k == null || !k.popSoundOn || e == null || !near(mc, e.getX(), e.getY(), e.getZ(), pf.range)) return;
        // Extras > Sounds has its own totem pop sound: that one plays instead, never both
        Config.Snd sc = Sounds.cfg();
        String tp = sc.ev.get("totem");
        if (sc.on && tp != null && !tp.isEmpty()) return;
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
        // plain and dark with a calm floor, so the colours stand out
        Ui.fill(x, y, w, h, 0xFF0D0E13);
        int ground = y + h - h / 4;
        g.fillGradient(x, ground - 14, x + w, y + h, 0xFF0D0E13, 0xFF1B1C24);
        Ui.border(x, y, w, h, 0x22FFFFFF);
        long loop = (long) duration(k, 0);             // one loop every 1.8 s at Speed 100 %
        double t = (System.currentTimeMillis() % loop) / (double) loop;
        int cx = x + w / 2;
        int fh = Math.max(34, ground - y - 24);        // height of the player in the picture
        // the same drawing code as in the world, only with a simple camera: what you see here is what you get
        PV = true; PV_X = cx; PV_Y = ground; PV_S = fh / 1.8; P_W = w * 4;
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        try {
            boolean floor = anim == 0 || anim == 1;    // rings on the ground go behind the player
            if (floor) draw(0, 0, 0, 1.8, k, anim, t, PV_S);
            // your own skin in the middle (falls back to a simple figure outside a world)
            Minecraft mc = Minecraft.getInstance();
            int py = ground - fh;
            boolean skin = false;
            if (mc.player != null) {
                try {
                    Bridge.menuPreview = true;
                    V.menuPlayer(g, cx - fh, py - 4, cx + fh, ground + 2, (int) (fh / 1.95), 0.0625f, (float) Ui.mx, (float) Ui.my, mc.player);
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
            if (!floor) draw(0, 0, 0, 1.8, k, anim, t, PV_S);
        } finally {
            PV = false;
            g.disableScissor();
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
        if (mc.level == null || mc.player == null || Config.get().kill == null) return;
        List<double[]> list;
        synchronized (SHOWN) { if (SHOWN.isEmpty()) return; list = new ArrayList<>(SHOWN); }
        net.minecraft.client.Camera cam = de.xletxzx.styles.V.camera(mc);
        net.minecraft.world.phys.Vec3 cp = de.xletxzx.styles.V.pos(cam);
        org.joml.Vector3fc fw = cam.forwardVector(), up = cam.upVector(), lf = cam.leftVector();
        int gw = g.guiWidth(), gh = g.guiHeight();
        double F = (gh / 2.0) / Math.tan(Math.toRadians(Math.max(30, Math.min(110, mc.options.fov().get()))) / 2.0);
        long now = System.currentTimeMillis();
        GuiGraphics old = Ui.g;
        Ui.g = g;
        try {
            for (double[] e : list) {
                int anim = (int) e[5];
                Config.Kill k = style(e.length > 6 ? (int) e[6] : 0);
                double one = duration(k, 0), dur = duration(k, anim);
                double age = now - e[4];
                if (age > dur) { synchronized (SHOWN) { SHOWN.remove(e); } continue; }
                if (Ego.hidden(ExtrasPanel.EFFECTS)) continue;
                if (Walls.on()) {   // "Nothing through walls": behind blocks the effect is not drawn
                    long key = 0x4B1L << 48 ^ Double.doubleToLongBits(e[4]) ^ Double.doubleToLongBits(e[0] * 31 + e[2]);
                    if (!Walls.see(key, e[0], e[1] + e[3] * 0.5, e[2]) && !Walls.see(key ^ 1, e[0], e[1] + e[3], e[2])
                            && !Walls.see(key ^ 2, e[0], e[1] + 0.2, e[2])) continue;
                }
                // EVERY effect is built in the world (3D, each point placed at a real spot): it does not turn with
                // your view, does not drift up and stays exactly where the player died
                PV = false; P_CP = cp; P_FW = fw; P_UP = up; P_LF = lf; P_F = F; P_W = gw; P_H = gh;
                double dx = e[0] - cp.x, dy = e[1] - cp.y, dz = e[2] - cp.z;
                draw(e[0], e[1], e[2], e[3], k, anim, Math.min(1, age / one), F / Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz)));
            }
        } finally {
            Ui.g = old;
        }
    }

    // menu preview: simple camera from the front, a little from above
    private static boolean PV;
    private static double PV_X, PV_Y, PV_S;
    // camera of the current frame for the world
    private static net.minecraft.world.phys.Vec3 P_CP;
    private static org.joml.Vector3fc P_FW, P_UP, P_LF;
    private static double P_F;
    private static int P_W, P_H;

    private static double[] p3(double x, double y, double z) {
        if (PV) return new double[]{PV_X + x * PV_S, PV_Y - y * PV_S + z * PV_S * 0.25};
        return proj(x, y, z, P_CP, P_FW, P_UP, P_LF, P_F, P_W, P_H);
    }

    // ---------------------------------------------------------------- drawing: smooth lines and dots with a soft light
    private static Config.FxLook LOOK = new Config.FxLook();

    /** Saturation, brightness and opacity from the settings, used for every colour of every effect. */
    private static int tune(int c) {
        int a = (c >>> 24) * Math.max(0, Math.min(100, LOOK.alpha)) / 100;
        if (LOOK.sat != 100 || LOOK.bright != 100) {
            float[] h = Ui.toHsv(c);
            float v = h[2] * LOOK.bright / 100f;
            c = Ui.hsv(h[0], Math.max(0f, Math.min(1f, h[1] * LOOK.sat / 100f)), Math.min(1f, v));
            if (v > 1f) c = Ui.mix(c, 0xFFFFFFFF, Math.min(0.7f, (v - 1f) * 0.7f));
        }
        return Ui.alpha(c, a);
    }

    /** A box from (0, -th/2) to (len, th/2), turned by ang around (x, y). */
    private static void quad(double x, double y, double ang, double len, double th, int c) {
        if ((c >>> 24) < 3 || len <= 0) return;
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate((float) x, (float) y);
        Ui.g.pose().rotate((float) ang);
        Ui.g.pose().scale((float) len, (float) th);
        Ui.g.pose().translate(0f, -0.5f);
        Ui.g.fill(0, 0, 1, 1, c);
        Ui.g.pose().popMatrix();
    }

    /** One straight smooth line between two screen spots, th = thickness. */
    private static void line(double[] a, double[] b, double th, int color) {
        if (a == null || b == null) return;                 // behind the camera
        double dx = b[0] - a[0], dy = b[1] - a[1], len = Math.sqrt(dx * dx + dy * dy);
        if (len > P_W * 2 || len < 0.01) return;
        int c = tune(color), al = c >>> 24;
        double ang = Math.atan2(dy, dx);
        float gl = LOOK.glow / 100f;
        if (gl > 0.02f) {
            quad(a[0], a[1], ang, len, th * 7, Ui.alpha(c, (int) (al * 0.06f * gl)));
            quad(a[0], a[1], ang, len, th * 4, Ui.alpha(c, (int) (al * 0.13f * gl)));
            quad(a[0], a[1], ang, len, th * 2.2, Ui.alpha(c, (int) (al * 0.28f * gl)));
        }
        quad(a[0], a[1], ang, len, th, Ui.alpha(Ui.mix(c | 0xFF000000, 0xFFFFFFFF, 0.3f * gl), al));
    }

    private static void line3(double x1, double y1, double z1, double x2, double y2, double z2, double th, int c) {
        line(p3(x1, y1, z1), p3(x2, y2, z2), th, c);
    }

    /** One dot at a world spot, s = size. */
    private static void dot3(double x, double y, double z, double s, int color) {
        double[] p = p3(x, y, z);
        if (p == null) return;
        int c = tune(color), al = c >>> 24;
        float gl = LOOK.glow / 100f;
        if (gl > 0.02f) {
            double b = s * 3.4, m = s * 2.2, q = Math.sqrt(0.5);
            quad(p[0] - b / 2, p[1], 0, b, b, Ui.alpha(c, (int) (al * 0.08f * gl)));
            quad(p[0] - m / 2 * q, p[1] - m / 2 * q, Math.PI / 4, m, m, Ui.alpha(c, (int) (al * 0.22f * gl)));
        }
        quad(p[0] - s / 2, p[1], 0, s, s, c);
    }

    private static final int[][] HEART = {{1, 0, 1}, {3, 0, 1}, {0, 1, 5}, {0, 2, 5}, {1, 3, 3}, {2, 4, 1}};   // x, y, width

    private static void heart3(double x, double y, double z, double s, int color) {
        double[] p = p3(x, y, z);
        if (p == null) return;
        int c = tune(color);
        double u = s * 0.55;
        for (int[] r : HEART) quad(p[0] + (r[0] - 2.5) * u, p[1] + (r[1] - 2) * u, 0, r[2] * u, u, c);
    }

    /** A smooth flat ring. color = its colour (Rainbow runs around the ring instead). */
    private static void ring(double cx, double y, double cz, double r, double th, double ppb, int color, boolean rainbow, int alpha) {
        if (alpha < 4 || r <= 0) return;
        int seg = Math.max(32, Math.min(96, (int) (r * ppb * 1.1)));
        double[] prev = null;
        float run = System.currentTimeMillis() % 3000 / 3000f;
        for (int i = 0; i <= seg; i++) {
            double ang = i * Math.PI * 2 / seg;
            double[] p = p3(cx + Math.cos(ang) * r, y, cz + Math.sin(ang) * r);
            if (i > 0) line(prev, p, th, Ui.alpha(rainbow ? Ui.hsv(i / (float) seg + run, 0.8f, 1f) : color, alpha));
            prev = p;
        }
    }

    /** Colour of one line: your colour, or a mix of both (f = 0..1), or rainbow. */
    private static int lineCol(Config.Kill k, double f) {
        if (k.rainbow) return Ui.hsv((float) f + System.currentTimeMillis() % 3000 / 3000f, 0.8f, 1f);
        return 0xFF000000 | (k.twoColors ? Ui.mix(k.color, k.color2, (float) f) : k.color);
    }

    /** True when the effect is drawn in your colours. */
    private static boolean mine(int anim) { return colored(anim) || LOOK.tint; }

    /**
     * Draws one effect around a spot, t = 0..1 its time, ppb = screen points per block there.
     * Used in the world and for the preview in the menu.
     */
    private static void draw(double cx, double cy, double cz, double h, Config.Kill k, int anim, double t, double ppb) {
        LOOK = k.look == null ? new Config.FxLook() : k.look;
        cy += LOOK.height / 100.0;
        double U = 1.8 / 34.0 * (k.size / 100.0), mid = cy + h / 2, wd = LOOK.width / 100.0;
        double th = Math.max(0.6, Math.min(9, 0.042 * ppb * wd)), ds = Math.max(1, Math.min(12, 0.08 * ppb * wd));
        int n = (int) (26 * k.amount / 100.0) + 6;
        double out = Math.min(1, (1 - t) / 0.3);            // soft end for the effects that stand still
        switch (anim) {
            case 0, 1 -> {       // shockwave: thin glowing rings inside each other grow flat over the ground
                int rings = Math.max(1, Math.min(5, LOOK.rings));
                for (int wave = 0; wave <= anim; wave++) {
                    double q = (t - wave * 0.25) / 0.75;
                    if (q < 0 || q > 1) continue;
                    double r = (0.3 + (1 - (1 - q) * (1 - q)) * 2.8) * (k.size / 100.0) * (wave == 1 ? 0.8 : 1);
                    int a = (int) (255 * Math.pow(1 - q, 1.3) * Math.min(1, q * 10));
                    for (int i = 0; i < rings; i++) {
                        double f = rings == 1 ? 0 : i / (double) (rings - 1);   // 0 = outside, 1 = the smallest
                        ring(cx, cy + 0.04, cz, r * (1 - 0.64 * f), th * (1 - 0.25 * f), ppb, lineCol(k, f), k.rainbow, (int) (a * (1 - 0.2 * f)));
                    }
                }
            }
            case 9 -> {          // spiral: two smooth lines going up around the spot, they fade out behind
                double tip = t * 30;
                for (int arm = 0; arm < 2; arm++) {
                    double[] prev = null;
                    for (int i = 0; i <= 72; i++) {
                        double u = i / 3.0;
                        if (u > tip) break;
                        double ang = u * 0.55 + arm * Math.PI;
                        double[] p = p3(cx + Math.cos(ang) * 14 * U, cy + u * 3 * U, cz + Math.sin(ang) * 14 * U);
                        double a = Math.max(0, 1 - (tip - u) / 18) * out;
                        if (i > 0) line(prev, p, th * 1.2, Ui.alpha(lineCol(k, k.rainbow ? i / 72.0 : arm), (int) (255 * a)));
                        prev = p;
                    }
                }
            }
            case 10 -> {         // pillar of light out of the ground
                double top = cy + h * 2.5 * (k.size / 100.0) * Math.min(1, t * 2);
                line3(cx, cy, cz, cx, top, cz, th * 5, Ui.alpha(lineCol(k, 1), (int) (110 * out)));
                line3(cx, cy, cz, cx, top, cz, th * 1.8, Ui.alpha(Ui.mix(lineCol(k, 0), 0xFFFFFFFF, 0.6f), (int) (235 * out)));
            }
            case 13 -> {         // galaxy: a turning flat disc at body height
                for (int i = 0; i < n * 2; i++) {
                    double f = i / (double) (n * 2), rr = f * 36 * U;
                    double ang = f * 5.4 + t * Math.PI * 2 + (i % 3) * Math.PI * 2 / 3;
                    dot3(cx + Math.cos(ang) * rr, mid, cz + Math.sin(ang) * rr, ds * (1 - 0.4 * f), Ui.alpha(lineCol(k, f), (int) (255 * out * Math.min(1, t * 6))));
                }
            }
            case 18 -> {         // halo above the head
                int rings = Math.max(1, Math.min(5, LOOK.rings));
                int a = (int) (255 * out * Math.min(1, t * 6));
                for (int i = 0; i < rings; i++) {
                    double f = rings == 1 ? 0 : i / (double) (rings - 1);
                    ring(cx, cy + h + 0.3, cz, 9 * U * (1 - 0.4 * f), th * (1 - 0.25 * f), ppb, lineCol(k, f), k.rainbow, (int) (a * (1 - 0.3 * f)));
                }
            }
            case 16 -> {         // souls rise straight up from the spot
                int m = Math.max(2, 10 * k.amount / 100);
                for (int i = 0; i < m; i++) {
                    double p = (t + i / (double) m) % 1.0;
                    dot3(cx + (hash(i) - 0.5) * 20 * U, cy + p * 50 * U, cz + (hash(i + 30) - 0.5) * 20 * U, ds * 1.3,
                         Ui.alpha(mine(anim) ? col(k, i, m) : BURST_COLS[anim], (int) (220 * (1 - p) * out)));
                }
            }
            default -> {         // bursts: pieces fly out in every direction from the body, fast first and then slower
                double p = Math.min(1, t * 1.4), fly = 1 - (1 - p) * (1 - p);
                int a = (int) (255 * Math.max(0, 1 - p));
                if (a > 4) for (int i = 0; i < n; i++) {
                    double ang = hash(i) * Math.PI * 2, vy = (hash(i + 77) - 0.5) * 1.6, sp = (10 + hash(i + 50) * 32) * U;
                    double hl = Math.sqrt(Math.max(0, 1 - vy * vy * 0.25));
                    double px = cx + Math.cos(ang) * hl * sp * fly, pz = cz + Math.sin(ang) * hl * sp * fly;
                    double py = mid + vy * 0.5 * sp * fly - (anim == 12 || anim == 21 ? p * 18 * U : 0);   // confetti / petals fall
                    int c = Ui.alpha(mine(anim) ? col(k, i, n) : BURST_COLS[anim], a);
                    double s = ds * (0.7 + 0.6 * hash(i + 120)) * (1 - 0.4 * p);
                    if (anim == 6) heart3(px, py, pz, s * 1.3, c); else dot3(px, py, pz, s, c);
                }
                if (anim == 2 && t < 0.25) {   // lightning bolt from the sky down to the body
                    double by = cy + h * 3.5, bx = cx, bz = cz;
                    int c = Ui.alpha(mine(anim) ? lineCol(k, 0) : 0xFFDDF4FF, (int) (238 * (1 - t * 2)));
                    for (int s = 0; by > mid; s++) {
                        double ny = by - 0.3, nx = cx + (hash(s * 3 + 1) - 0.5) * 0.5, nz = cz + (hash(s * 3 + 2) - 0.5) * 0.5;
                        line3(bx, by, bz, nx, ny, nz, th * 1.5, c);
                        bx = nx; by = ny; bz = nz;
                    }
                }
                if (anim == 19 && t < 0.5)     // sonic boom: a ring that goes out at body height
                    ring(cx, mid, cz, t * 80 * U, th * 1.5, ppb, mine(anim) ? lineCol(k, 0) : 0xFF2BD4C6, mine(anim) && k.rainbow, (int) (200 * (1 - t * 2)));
            }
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
