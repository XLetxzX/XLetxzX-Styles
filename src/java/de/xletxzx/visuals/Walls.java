package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * "Nothing through walls": is a point in the world really visible from the camera, or is a block in between?
 * One ray per thing and game tick, the answer is reused for every frame of that tick.
 */
public final class Walls {
    private Walls() {}

    /** key -> {game tick, 1 visible / 0 hidden} */
    private static final java.util.Map<Long, long[]> SEEN = new java.util.HashMap<>();

    /** Always on: seeing things through walls would be a cheat. Only waypoints and the lyrics may be seen through walls. */
    public static boolean on() { return true; }

    /** True when the point can be seen (always true when the option is off). key = any number unique for the thing. */
    public static boolean see(long key, double x, double y, double z) {
        if (!on()) return true;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return true;
            long tick = mc.level.getGameTime();
            long[] c = SEEN.get(key);
            if (c != null && c[0] == tick) return c[1] == 1;
            if (SEEN.size() > 1024) SEEN.clear();
            Vec3 from = V.camPos(mc), to = new Vec3(x, y, z);
            BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(from, to,
                net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE,
                net.minecraft.world.phys.shapes.CollisionContext.empty()));
            boolean vis = hit == null || hit.getType() == HitResult.Type.MISS
                || hit.getLocation().distanceToSqr(from) >= to.distanceToSqr(from) - 0.01;
            SEEN.put(key, new long[]{tick, vis ? 1 : 0});
            return vis;
        } catch (Throwable t) {
            return true;
        }
    }

    /** Entity: visible when its head, middle or feet can be seen. */
    public static boolean see(net.minecraft.world.entity.Entity e, float pt) {
        if (!on()) return true;
        Vec3 p = e.getPosition(pt);
        double h = e.getBbHeight();
        long k = 0x5EE0000000000000L ^ e.getId();
        return see(k, p.x, p.y + h * 0.9, p.z) || see(k ^ 0x100000000L, p.x, p.y + h * 0.5, p.z) || see(k ^ 0x200000000L, p.x, p.y + 0.1, p.z);
    }
}
