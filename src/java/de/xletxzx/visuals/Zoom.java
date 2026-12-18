package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;

/**
 * Zoom (Extras > Zoom): glides in and out with a chosen time and movement, mouse wheel for more or less zoom, a second
 * zoom with its own key, slower mouse and less bobbing while zoomed, spyglass picture and sound.
 * Worked out per frame; the FOV option of Minecraft itself is never changed.
 */
public final class Zoom {
    private Zoom() {}

    static final String[] EASE = {"Instant", "Linear", "Ease in sine", "Ease out sine", "Ease in + out sine",
        "Ease in quad", "Ease out quad", "Ease in + out quad", "Ease in cubic", "Ease out cubic", "Ease in + out cubic",
        "Ease in exponential", "Ease out exponential", "Ease in + out exponential"};

    /** Progress k (0..1) -> how far the zoom is (0..1). */
    static float ease(int kind, float k) {
        if (kind <= 0 || k >= 1f) return 1f;
        if (k <= 0f) return 0f;
        if (kind == 1) return k;
        int family = (kind - 2) / 3, way = (kind - 2) % 3;
        if (way == 0) return in(family, k);
        if (way == 1) return 1f - in(family, 1f - k);
        return k < 0.5f ? in(family, k * 2f) / 2f : 1f - in(family, 2f - k * 2f) / 2f;
    }

    private static float in(int family, float k) {
        return switch (family) {
            case 0 -> (float) (1.0 - Math.cos(k * Math.PI / 2));
            case 1 -> k * k;
            case 2 -> k * k * k;
            default -> k <= 0f ? 0f : (float) Math.pow(2, 10 * k - 10);
        };
    }

    /** One zoom that glides between 0 (off) and 1 (fully zoomed). Changing the direction on the way never jumps. */
    static final class Glide {
        private boolean want;
        /** progress 0..1 that moves at a steady speed (like Zoomify), val = the eased zoom */
        private float p, val;
        private long lastT;

        float get(boolean on, long now, int inTime, int outTime, int inEase, int outEase) {
            float dt = lastT == 0 ? 0f : Math.min(0.1f, (now - lastT) / 1.0e9f);
            lastT = now;
            // direction changed on the way: go on from the zoom you see right now (no jump, only the rest of the time)
            if (on != want) { want = on; p = invert(on, val, inEase, outEase); }
            int time = on ? inTime : outTime;   // tenths of a second
            float step = time <= 0 ? 1f : dt / (time / 10f);
            p = on ? Math.min(1f, p + step) : Math.max(0f, p - step);
            val = p <= 0f ? 0f : p >= 1f ? 1f : curve(on, p, inEase, outEase);
            return val;
        }

        private static float curve(boolean on, float p, int inEase, int outEase) {
            return on ? ease(inEase, p) : 1f - ease(outEase, 1f - p);
        }

        private static float invert(boolean on, float v, int inEase, int outEase) {
            if (v <= 0f) return 0f;
            if (v >= 1f) return 1f;
            float lo = 0f, hi = 1f;
            for (int i = 0; i < 30; i++) {
                float mid = (lo + hi) / 2f;
                if (curve(on, mid, inEase, outEase) < v) lo = mid; else hi = mid;
            }
            return (lo + hi) / 2f;
        }
    }

    private static final Glide MAIN = new Glide(), SECOND = new Glide();
    private static boolean active, second;      // zooming right now (worked out every tick)
    private static boolean prevKey, toggled, prevKey2, toggled2;
    private static int steps;                   // mouse wheel
    private static float wheel = 0f;            // what the wheel adds to the zoom, glides
    private static long last;
    private static Boolean smoothBefore;        // Minecraft's own setting before the cinematic camera
    private static boolean hudHidden;

    /** Every tick: keys, spyglass, camera and HUD. */
    static void tick(Minecraft mc) {
        Config.Zm z = Config.get().zm;
        LocalPlayer p = mc.player;
        boolean free = p != null && V.screen(mc) == null;
        boolean key = Bridge.zoomDown && free, key2 = Bridge.zoom2Down && free;
        if (key && !prevKey) toggled = !toggled;
        if (key2 && !prevKey2) toggled2 = !toggled2;
        prevKey = key; prevKey2 = key2;
        if (!z.on || p == null || !z.toggle) toggled = toggled2 = false;
        boolean was = active;
        boolean on = z.on && free && (z.toggle ? toggled : key);
        if (z.on && p != null) {
            if (z.spy == 1 && p.isScoping()) on = true;
            if (on && (z.spy == 2 && !holding(p) || z.spy == 3 && !carrying(p))) on = false;
        }
        active = on;
        second = z.on && free && (z.toggle ? toggled2 : key2);

        if (was != active && p != null && !p.isScoping() && (z.sound == 1 || z.sound == 0 && overlay(p, z)))
            p.playSound(active ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1f, 1f);

        boolean film = z.cinematic && (active || second);
        if (film && smoothBefore == null) { smoothBefore = mc.options.smoothCamera; mc.options.smoothCamera = true; }
        else if (!film && smoothBefore != null) { mc.options.smoothCamera = smoothBefore; smoothBefore = null; }

        boolean hide = second && z.hideHud;
        if (hide && !hudHidden && !V.hideGui(mc)) { hudHidden = true; V.setHideGui(mc, true); }
        else if (!hide && hudHidden) { hudHidden = false; V.setHideGui(mc, false); }
    }

    private static boolean holding(LocalPlayer p) {
        return p.getMainHandItem().is(Items.SPYGLASS) || p.getOffhandItem().is(Items.SPYGLASS);
    }

    private static boolean carrying(LocalPlayer p) {
        if (holding(p)) return true;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(Items.SPYGLASS)) return true;
        return false;
    }

    private static boolean overlay(LocalPlayer p, Config.Zm z) {
        return z.overlay == 2 || z.overlay == 0 && holding(p) || z.overlay == 1 && carrying(p);
    }

    /** How many times bigger everything is right now (1 = no zoom). */
    static float times() {
        Config.Zm z = Config.get().zm;
        long now = System.nanoTime();
        float dt = last == 0 ? 0f : Math.min(0.1f, (now - last) / 1.0e9f);
        last = now;
        float a = MAIN.get(active, now, z.inTime, z.outTime, z.inEase, z.outEase);
        float b = SECOND.get(second, now, z.inTime2, z.outTime2, z.inEase, z.outEase);
        if (!active && a == 0f) {
            if (!z.remember) steps = 0;
            wheel = wheelGoal(z);
        } else if (active) {
            float goal = wheelGoal(z);
            wheel = z.smooth <= 0 ? goal : wheel + (goal - wheel) * (1f - (float) Math.exp(-dt / (z.smooth * 0.0018f)));
        }
        if (a == 0f && b == 0f) return 1f;
        float m = 1f + (Math.max(1f, z.amount / 10f + wheel) - 1f) * a;
        return Math.min(500f, m * (1f + (z.amount2 / 10f - 1f) * b));
    }

    /** Like Zoomify: every wheel step adds the same amount of zoom. */
    private static float wheelGoal(Config.Zm z) { return z.scroll ? steps * z.perStep / 10f : 0f; }

    /** Mouse wheel while zooming. True = used here, the hotbar stays as it is. */
    public static boolean scroll(double dir) {
        Config.Zm z = Config.get().zm;
        if (!active || !z.scroll || dir == 0 || V.screen(Minecraft.getInstance()) != null) return false;
        int least = -(int) Math.floor(Math.max(0.0, z.amount / 10.0 - 1.0) / Math.max(0.1, z.perStep / 10.0));
        steps = Math.max(least, Math.min(z.steps, steps + (dir > 0 ? 1 : -1)));
        return true;
    }

    /** Field of view right now, without sprinting and other effects of the game. */
    static double fov(Minecraft mc) { return mc.options.fov().get() * (double) factor(); }

    /** What the field of view of the world is multiplied with (1 = no zoom). */
    public static float factor() {
        try { return 1f / times(); } catch (Throwable t) { return 1f; }
    }

    /** The same for the hand. */
    public static float handFactor() { return Config.get().zm.hand ? factor() : 1f; }

    /** Mouse: slower the more you zoom. */
    public static double mouse(Object entity) {
        Config.Zm z = Config.get().zm;
        if (!z.on || z.sens <= 0 || entity != Minecraft.getInstance().player) return 1.0;
        return 1.0 + (factor() - 1.0) * z.sens / 100.0;
    }

    /** How much of the view bobbing is left. */
    public static float bob() { return Config.get().zm.lessBob ? factor() : 1f; }

    /** "Override": the spyglass zooms with these settings instead of Minecraft's own. */
    public static boolean ownSpyglass(Object player) {
        Config.Zm z = Config.get().zm;
        return z.on && z.spy == 1 && player == Minecraft.getInstance().player && Minecraft.getInstance().player.isScoping();
    }

    private static final Identifier SCOPE = Identifier.withDefaultNamespace("textures/misc/spyglass_scope.png");

    /** Spyglass picture while zooming with the key. */
    static void drawOverlay(GuiGraphics g) {
        Config.Zm z = Config.get().zm;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (!active || p == null || p.isScoping() || !mc.options.getCameraType().isFirstPerson() || !overlay(p, z)) return;
        int w = g.guiWidth(), h = g.guiHeight(), s = Math.min(w, h), x = (w - s) / 2, y = (h - s) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, SCOPE, x, y, 0f, 0f, s, s, s, s, s, s);
        g.fill(0, 0, w, y, 0xFF000000);
        g.fill(0, y + s, w, h, 0xFF000000);
        g.fill(0, y, x, y + s, 0xFF000000);
        g.fill(x + s, y, w, y + s, 0xFF000000);
    }
}
