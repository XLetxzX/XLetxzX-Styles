package de.xletxzx.visuals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

/** CPvP options: hide explosion particles and totem / crystal sounds (client side only). */
public final class Cpvp {
    private Cpvp() {}

    private static final List<double[]> RECENT = new ArrayList<>();
    private static final int KEEP = 6 * 8;

    static void tick(Minecraft mc) {
        Config.Cpvp c = Config.get().cpvp;
        if (mc.level == null || !(c.noCrystalExpl || c.noCrystalSnd)) { RECENT.clear(); ANCH_NOW = new ArrayList<>(); ANCH_PREV = new ArrayList<>(); return; }
        try {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof EndCrystal) {
                    RECENT.add(new double[]{e.getX(), e.getY() + 0.5, e.getZ()});
                }
            }
        } catch (Throwable ignored) {}
        while (RECENT.size() > KEEP) RECENT.remove(0);
        // respawn anchors near the player (they explode like crystals)
        if (mc.player != null && (mc.level.getGameTime() & 1) == 0) {
            ANCH_PREV = ANCH_NOW;
            ANCH_NOW = new ArrayList<>();
            net.minecraft.core.BlockPos.MutableBlockPos mp = new net.minecraft.core.BlockPos.MutableBlockPos();
            int px = mc.player.getBlockX(), py = mc.player.getBlockY(), pz = mc.player.getBlockZ();
            // FPS: only the 16x16x16 chunk sections that can contain a respawn anchor at all are searched (Minecraft
            // knows which blocks a section has) - normally none, so almost no block is looked at any more
            for (int scx = (px - 8) >> 4; scx <= (px + 8) >> 4; scx++)
            for (int scz = (pz - 8) >> 4; scz <= (pz + 8) >> 4; scz++)
            for (int scy = (py - 6) >> 4; scy <= (py + 6) >> 4; scy++) {
                try {
                    net.minecraft.world.level.chunk.LevelChunk ch = mc.level.getChunk(scx, scz);
                    int si = mc.level.getSectionIndexFromSectionY(scy);
                    if (ch == null || si < 0 || si >= ch.getSections().length) continue;
                    net.minecraft.world.level.chunk.LevelChunkSection sec = ch.getSections()[si];
                    if (sec == null || sec.hasOnlyAir() || !sec.maybeHas(s -> s.is(net.minecraft.world.level.block.Blocks.RESPAWN_ANCHOR))) continue;
                    int x0 = Math.max(px - 8, scx << 4), x1 = Math.min(px + 8, (scx << 4) + 15);
                    int y0 = Math.max(py - 6, scy << 4), y1 = Math.min(py + 6, (scy << 4) + 15);
                    int z0 = Math.max(pz - 8, scz << 4), z1 = Math.min(pz + 8, (scz << 4) + 15);
                    for (int bx = x0; bx <= x1; bx++) for (int by = y0; by <= y1; by++) for (int bz = z0; bz <= z1; bz++) {
                        mp.set(bx, by, bz);
                        if (mc.level.getBlockState(mp).is(net.minecraft.world.level.block.Blocks.RESPAWN_ANCHOR))
                            ANCH_NOW.add(new double[]{bx + 0.5, by + 0.5, bz + 0.5});
                    }
                } catch (Throwable ignored) {}
            }
        }
    }

    private static List<double[]> ANCH_NOW = new ArrayList<>(), ANCH_PREV = new ArrayList<>();

    static boolean nearCrystal(double x, double y, double z) {
        for (double[] p : RECENT) {
            double dx = p[0] - x, dy = p[1] - y, dz = p[2] - z;
            if (dx * dx + dy * dy + dz * dz < 4.0) return true;
        }
        for (List<double[]> l : List.of(ANCH_NOW, ANCH_PREV)) for (double[] p : l) {
            double dx = p[0] - x, dy = p[1] - y, dz = p[2] - z;
            if (dx * dx + dy * dy + dz * dz < 4.0) return true;
        }
        return false;
    }

    /** True when this particle should not be spawned. */
    public static boolean blockParticle(Object options, double x, double y, double z) {
        Config.Cpvp c = Config.get().cpvp;
        if (!(c.noExpl || c.noCrystalExpl)) return false;
        try {
            net.minecraft.core.particles.ParticleOptions po = (net.minecraft.core.particles.ParticleOptions) options;
            String p = BuiltInRegistries.PARTICLE_TYPE.getKey(po.getType()).getPath();
            if (!(p.equals("explosion") || p.equals("explosion_emitter"))) return false;
            return c.noExpl || nearCrystal(x, y, z);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Totem pop sent by the server (entity event 35). */
    public static void onTotemPop(net.minecraft.world.entity.Entity e) {
        try { PopCounter.onPop(e); } catch (Throwable ignored) {}
        try { PopChams.onPop(e); } catch (Throwable ignored) {}
        try { KillFx.onPop(net.minecraft.client.Minecraft.getInstance(), e); } catch (Throwable ignored) {}
    }

    /** True when this sound should not be played. */
    public static boolean blockSound(String id, double x, double y, double z) {
        Config.Cpvp c = Config.get().cpvp;
        if (id.endsWith("item.totem.use")) {
            if (KillFx.playingOwn) return false;                    // our own chosen sound
            if (c.noTotemSnd || KillFx.blocksTotemSound()) return true;   // normal pop sound out
        }
        if (id.endsWith("entity.generic.explode")) {
            if (c.noExpl) return true;
            if (c.noCrystalSnd) return true;
        }
        return false;
    }
}
