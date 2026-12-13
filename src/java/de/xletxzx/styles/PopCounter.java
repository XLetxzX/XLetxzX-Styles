package de.xletxzx.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Pop counter: how many totems a player has popped, shown above the head as "-1", "-2" ...
 * Orange from 5 pops, red from 10. Starts again when the player dies or is gone.
 */
final class PopCounter {
    private PopCounter() {}

    /** player UUID -> pops (UUID, so the count survives when the player is briefly out of sight) */
    private static final Map<java.util.UUID, Integer> POPS = new HashMap<>();
    /** player UUID -> time of the last pop (for the little bounce) */
    private static final Map<java.util.UUID, Long> LAST = new HashMap<>();
    /** world the counts belong to; a new world / server starts again at 0 */
    private static Object lastLevel;

    /**
     * Called for every totem pop the server sends (entity event 35, the same signal that plays the totem animation).
     * Exact on every server: no sound, no distance guess, one event = one totem.
     */
    static void onPop(net.minecraft.world.entity.Entity e) {
        Config.Cpvp c = Config.get().cpvp;
        if (!c.popCounter || !(e instanceof Player p)) return;
        Minecraft mc = Minecraft.getInstance();
        if (p == mc.player && !c.popCounterSelf) return;
        synchronized (POPS) {
            POPS.merge(p.getUUID(), 1, Integer::sum);
            LAST.put(p.getUUID(), System.currentTimeMillis());
        }
    }

    /** All totems you have right now: inventory + hotbar + offhand + the one held with the mouse in an open inventory. */
    static int totems() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 0;
        net.minecraft.world.entity.player.Inventory inv = mc.player.getInventory();
        int n = 0;
        for (int i = 0; i < 36; i++) {
            net.minecraft.world.item.ItemStack s = inv.getItem(i);
            if (isTotem(s)) n += s.getCount();
        }
        net.minecraft.world.item.ItemStack off = mc.player.getOffhandItem();
        if (isTotem(off)) n += off.getCount();
        try {
            net.minecraft.world.item.ItemStack carried = mc.player.containerMenu.getCarried();
            if (isTotem(carried)) n += carried.getCount();
        } catch (Throwable ignored) {}
        return n;
    }

    /**
     * A totem: the normal totem, and every item a server made into a totem - servers (duel / practice servers ...)
     * can give other items the "saves you from death" power or the totem look. Those count too.
     */
    static boolean isTotem(net.minecraft.world.item.ItemStack s) {
        if (s == null || s.isEmpty()) return false;
        if (s.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) return true;
        try {
            if (s.has(net.minecraft.core.component.DataComponents.DEATH_PROTECTION)) return true;
            net.minecraft.resources.Identifier model = s.get(net.minecraft.core.component.DataComponents.ITEM_MODEL);
            if (model != null && model.getPath().contains("totem")) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Every tick. The counts are NEVER reset by themselves (not when a player dies or leaves, not on a new world or
     * server) - only the key "Reset pop counter" sets them back to 0.
     */
    static void tick(Minecraft mc) {
        lastLevel = mc.level;
    }

    /** Every counter back to 0 (key "Reset pop counter"). */
    static void reset() {
        synchronized (POPS) { POPS.clear(); LAST.clear(); }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) de.xletxzx.styles.V.msg(mc.player, net.minecraft.network.chat.Component.literal("§dPop counter reset"), true);
    }

    static int color(int pops) {
        Config.Cpvp c = Config.get().cpvp;
        if (pops >= c.popHigh) return c.popHighColor;   // red
        if (pops >= c.popMid) return c.popMidColor;     // orange
        return c.popCounterColor;
    }

    static final String[] TEXTS = {"-3", "3", "3x", "3 pops"};
    /** The number the way you want to read it. */
    static String text(int n) {
        return switch (Config.get().cpvp.popText) { case 1 -> "" + n; case 2 -> n + "x"; case 3 -> n + (n == 1 ? " pop" : " pops"); default -> "-" + n; };
    }

    /**
     * With the pop counter on: a totem with the number of totems you still have, in the middle above the hotbar
     * (between hearts and hunger). Green, orange from 5 or less, red from 2 or less.
     */
    static void renderHotbar(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config.Cpvp c = Config.get().cpvp;
        if (!c.popCounter || !c.popHotbar || mc.player == null || de.xletxzx.styles.V.hideGui(mc) || mc.player.isSpectator()) return;
        int n = totems();
        int x = g.guiWidth() / 2, y = g.guiHeight() - 50;
        if (mc.player.isCreative()) y += 14;   // no hearts in creative
        float hs = Math.max(0.5f, Math.min(3f, c.popHbSize / 100f));
        g.pose().pushMatrix();   // size around the middle of the totem, then your own position
        g.pose().translate((float) (x + c.popHbX), (float) (y + 8 - c.popHbY));
        g.pose().scale(hs, hs);
        g.pose().translate((float) -x, (float) -(y + 8));
        g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TOTEM_OF_UNDYING), x - 8, y);
        String s = String.valueOf(n);
        int col = n <= 2 ? 0xFFFF3B3B : n <= 5 ? 0xFFFF9A2E : 0xFF3DDC84;
        Tone.text(g, mc.font, s, x - mc.font.width(s) / 2 + 1, y + 11, col, true);
        g.pose().popMatrix();
    }

    /** Draws "-N" above the head of every player who popped (seen through walls too). */
    static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config.Cpvp c = Config.get().cpvp;
        if (!c.popCounter || mc.level == null || mc.player == null || de.xletxzx.styles.V.hideGui(mc)) return;
        Map<java.util.UUID, Integer> copy;
        synchronized (POPS) { if (POPS.isEmpty()) return; copy = new HashMap<>(POPS); }
        net.minecraft.client.Camera cam = de.xletxzx.styles.V.camera(mc);
        Vec3 cp = de.xletxzx.styles.V.pos(cam);
        org.joml.Vector3fc fw = cam.forwardVector(), up = cam.upVector(), lf = cam.leftVector();
        float pt = de.xletxzx.styles.V.partial(net.minecraft.client.Minecraft.getInstance());
        int gw = g.guiWidth(), gh = g.guiHeight();
        double F = (gh / 2.0) / Math.tan(Math.toRadians(Math.max(30, Math.min(110, mc.options.fov().get()))) / 2.0);
        long now = System.currentTimeMillis();
        for (Map.Entry<java.util.UUID, Integer> e : copy.entrySet()) {
            Player p = mc.level.getPlayerByUUID(e.getKey());
            if (p == null || p.isRemoved()) continue;
            if (p == mc.player && cam.isDetached() == false) continue;   // your own: only seen in F5
            if (p != mc.player && !Walls.see(p, pt)) continue;           // "Nothing through walls"
            Vec3 pos = p.getPosition(pt);
            // right on the name tag that is really shown (rank prefix, score below the name, server name entities)
            double ax = pos.x, ay = pos.y + p.getBbHeight() + (p.isCrouching() ? 0.36 : 0.5), az = pos.z;
            try {
                ModIcons.Tag t = ModIcons.tag(mc, p, pt);
                if (t != null && t.m != null) { Vec3 w = ModIcons.world(t, t.midX, t.iconY); ax = w.x; ay = w.y; az = w.z; }
                else if (t != null) { ax = t.x; ay = t.y; az = t.z; }
            } catch (Throwable ignored) {}
            double dx = ax - cp.x, dy = ay - cp.y, dz = az - cp.z;
            double depth = dx * fw.x() + dy * fw.y() + dz * fw.z();
            if (depth < 0.3) continue;
            double sx = gw / 2.0 - (dx * lf.x() + dy * lf.y() + dz * lf.z()) / depth * F;
            double sy = gh / 2.0 - (dx * up.x() + dy * up.y() + dz * up.z()) / depth * F;
            float s = (float) (F * 0.025 / depth);                 // GUI pixels per name tag pixel
            if (WorldView.ready()) {   // the real camera of this frame (sprint / zoom FOV, bobbing): stays on the name
                double[] q = WorldView.toScreen(ax, ay, az, gw, gh), r = WorldView.toScreen(ax + up.x() * 0.25, ay + up.y() * 0.25, az + up.z() * 0.25, gw, gh);
                if (q == null || r == null) continue;
                sx = q[0]; sy = q[1];
                s = (float) (Math.hypot(r[0] - q[0], r[1] - q[1]) / 10.0);
            }
            if (s < 0.15f) continue;
            float own = (float) (c.popCounterSize / 100.0);
            Long last = LAST.get(e.getKey());
            if (c.popBounce && last != null && now - last < 250) own *= 1f + 0.35f * (1f - (now - last) / 250f);   // little bounce on a new pop
            String txt = text(e.getValue());
            g.pose().pushMatrix();
            g.pose().translate((float) sx, (float) sy);
            g.pose().scale(s, s);
            g.pose().translate(0f, -13f - c.popUp);                           // centred, directly above the head / name line
            g.pose().scale(own, own);
            Tone.text(g, mc.font, txt, -mc.font.width(txt) / 2, -4, color(e.getValue()), true);   // no background, just the number
            g.pose().popMatrix();
        }
    }
}
