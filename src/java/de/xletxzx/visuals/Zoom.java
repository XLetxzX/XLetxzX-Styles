package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;

/**
 * Zoom: glides from the normal field of view to the zoomed one and back, as slowly as the player wants
 * (Extras > Features > Zoom). Worked out per frame, the FOV option of Minecraft itself is never changed.
 */
public final class Zoom {
    private Zoom() {}

    /** The zoom key is held (set every tick). */
    static boolean on;
    private static float part;   // 0 = normal, 1 = fully zoomed
    private static long last;

    private static float part() {
        long now = System.nanoTime();
        float dt = last == 0 ? 0f : Math.min(0.1f, (now - last) / 1.0e9f);
        last = now;
        float want = on ? 1f : 0f;
        if (part == want) return part;
        int time = Config.get().fx.zoomTime;   // tenths of a second
        if (time <= 0) return part = want;
        float step = dt * 10f / time;
        part = on ? Math.min(1f, part + step) : Math.max(0f, part - step);
        return part;
    }

    /** Field of view right now, without sprinting and other effects of the game. */
    static double fov(Minecraft mc) {
        double normal = mc.options.fov().get();
        float t = part();
        if (t <= 0f) return normal;
        double zoomed = Math.max(30, Math.min(110, Config.get().fx.zoomFov));
        return normal + (zoomed - normal) * (t * t * (3f - 2f * t));   // soft start and end
    }

    /** What the field of view of the game is multiplied with (1 = no zoom). */
    public static float factor() {
        try {
            Minecraft mc = Minecraft.getInstance();
            return (float) (fov(mc) / mc.options.fov().get());
        } catch (Throwable t) { return 1f; }
    }
}