package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/**
 * Aura (Extras): a trail behind you while you walk - coloured dust, flames, hearts, notes, snow ...
 * The particles are only made on your own screen, so only you see them.
 */
public final class AuraTrail {
    private AuraTrail() {}

    /** name, minecraft item for the picture, true = the colour settings are used */
    static final Object[][] STYLES = {
        {"Colour Dust", "#palette", true}, {"Sparkles", "#sparkles", true}, {"Rainbow Ring", "#rainbow", true},
        {"Fade Trail", "#comet", true}, {"Flames", "#fire", false}, {"Soul Fire", "soul_lantern", false},
        {"Hearts", "#heart", false}, {"Music Notes", "#note", false}, {"Magic", "#potion", false},
        {"Enchant", "enchanting_table", false}, {"Snow", "#snow", false}, {"Cherry Petals", "#flower", false},
        {"Ender", "ender_pearl", false}, {"Bubbles", "#water", false}, {"Electric", "#bolt", false},
        {"Clouds", "#cloud", false}, {"Totem", "totem_of_undying", false}, {"Glow", "#gem", false},
        {"Fireflies", "#bulb", false}, {"Sculk Souls", "#ghost", false}, {"Smoke", "#wind", false},
        {"Happy", "#smile", false}, {"Crits", "#impact", false}, {"End Rod", "#star", false}
    };

    private static final java.util.Random RND = new java.util.Random();
    private static int tickN;

    static boolean usesColour(int style) { return style >= 0 && style < STYLES.length && (Boolean) STYLES[style][2]; }

    /** The colour right now (rainbow / fade change over time). */
    static int colour(Config.Trail t, float phase) { return Tone.rgb(ExtrasPanel.AURA, colour0(t, phase)); }

    private static int colour0(Config.Trail t, float phase) {
        double time = System.currentTimeMillis() / 1000.0 * t.colorSpeed / 100.0 + phase;
        if (t.colorMode == 1) return Ui.hsv((float) ((time * 0.25) % 1.0), 0.85f, 1f) & 0xFFFFFF;
        if (t.colorMode == 2) return Ui.mix(t.color | 0xFF000000, t.color2 | 0xFF000000, (float) (0.5 + 0.5 * Math.sin(time * 2))) & 0xFFFFFF;
        return t.color & 0xFFFFFF;
    }

    static void tick(Minecraft mc) {
        Config.Trail t = Config.get().trail;
        LocalPlayer pl = mc.player;
        if (t == null || !t.on || pl == null || mc.level == null || pl.isSpectator() || pl.isInvisible()) return;
        if (!t.firstPerson && mc.options.getCameraType().isFirstPerson()) return;
        tickN++;
        double vx = pl.getX() - pl.xo, vz = pl.getZ() - pl.zo;
        double speed = Math.sqrt(vx * vx + vz * vz);
        boolean moving = speed > 0.02;
        if (t.onlySprint && !pl.isSprinting()) return;
        if (t.onlyMoving && !moving && !t.standing) return;
        if (!moving && !t.standing) return;
        float sz = t.size / 100f, sp = sz * t.spread / 100f;
        int n = Math.max(1, t.density);
        // when standing the aura is calmer: only every other tick
        if (!moving && (tickN & 1) == 1) return;
        double bx = -vx / Math.max(speed, 1e-4), bz = -vz / Math.max(speed, 1e-4);   // direction behind you
        for (int i = 0; i < n; i++) {
            double ox, oy, oz;
            if (t.height == 2 || t.style == 2) {   // ring around you
                double a = (tickN * 0.35 + i * Math.PI * 2 / n);
                ox = Math.cos(a) * 0.7 * sp; oz = Math.sin(a) * 0.7 * sp; oy = t.height == 1 ? RND.nextDouble() * 1.6 : 0.1;
            } else {
                double back = moving ? 0.25 + RND.nextDouble() * 0.35 : 0;
                ox = (moving ? bx * back : 0) + (RND.nextDouble() - 0.5) * 0.5 * sp;
                oz = (moving ? bz * back : 0) + (RND.nextDouble() - 0.5) * 0.5 * sp;
                oy = t.height == 1 ? 0.1 + RND.nextDouble() * 1.6 : 0.05 + RND.nextDouble() * 0.15;
            }
            double x = pl.getX() + ox, y = pl.getY() + oy, z = pl.getZ() + oz;
            spawn(mc, t, x, y, z, sz, i * 0.13f);
        }
    }

    private static void spawn(Minecraft mc, Config.Trail t, double x, double y, double z, float sz, float phase) {
        try {
            int col = colour(t, phase);
            ParticleOptions p;
            double vy = t.rise / 100.0 * 0.15;
            switch (t.style) {
                case 0: p = new DustParticleOptions(col, 1.0f * sz); break;
                case 1: {   // sparkles: tiny bright dust that floats up
                    int bright = Ui.mix(0xFFFFFFFF, col | 0xFF000000, 0.5f) & 0xFFFFFF;
                    p = new DustParticleOptions(RND.nextBoolean() ? col : bright, 0.5f * sz); vy += 0.05; break;
                }
                case 2: p = new DustParticleOptions(col, 0.8f * sz); break;
                case 3: p = new DustColorTransitionOptions(Tone.rgb(ExtrasPanel.AURA, t.color), Tone.rgb(ExtrasPanel.AURA, t.color2), 1.1f * sz); break;
                case 4: p = ParticleTypes.FLAME; break;
                case 5: p = ParticleTypes.SOUL_FIRE_FLAME; break;
                case 6: p = ParticleTypes.HEART; if (RND.nextInt(3) != 0) return; break;
                case 7: mc.level.addParticle(ParticleTypes.NOTE, true, true, x, y + 0.3, z, RND.nextInt(25) / 24.0, 0, 0); return;
                case 8: p = ParticleTypes.WITCH; break;
                case 9: p = ParticleTypes.ENCHANT; break;
                case 10: p = ParticleTypes.SNOWFLAKE; break;
                case 11: p = ParticleTypes.CHERRY_LEAVES; break;
                case 12: p = ParticleTypes.PORTAL; break;
                case 13: p = ParticleTypes.BUBBLE_POP; break;
                case 14: p = ParticleTypes.ELECTRIC_SPARK; break;
                case 15: p = ParticleTypes.CLOUD; break;
                case 16: p = ParticleTypes.TOTEM_OF_UNDYING; break;
                case 17: p = ParticleTypes.GLOW; break;
                //#if MC >= 1.21.5
                case 18: p = ParticleTypes.FIREFLY; break;
                //#else
                //$$ case 18: p = ParticleTypes.END_ROD; break;
                //#endif
                case 19: p = ParticleTypes.SCULK_SOUL; break;
                case 20: p = ParticleTypes.SMOKE; break;
                case 21: p = ParticleTypes.HAPPY_VILLAGER; break;
                case 22: p = ParticleTypes.CRIT; break;
                default: p = ParticleTypes.END_ROD; break;
            }
            // force = true: also shown when Minecraft's "Particles" option is on Minimal (then normal particles are thrown away)
            mc.level.addParticle(p, true, true, x, y, z, 0, vy, 0);
        } catch (Throwable ignored) {}
    }
}
