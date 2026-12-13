package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * Items on the HUD (inventory, armour, counters). Minecraft looks up the model of every item again in every single frame;
 * here that is done when the item changes and otherwise only 5 times a second - the rest of the time the finished model is
 * used again. Looks the same, but costs much less with 30 items on the screen.
 */
final class HudItems {
    private HudItems() {}

    private static boolean broken;
    private static final int PLACES = 64;

    //#if MC >= 1.21.6 && MC < 26.1
    private static final ItemStack[] OF = new ItemStack[PLACES];
    private static final long[] AT = new long[PLACES];
    private static final int[] DAMAGE = new int[PLACES];
    private static final String[] NAME = new String[PLACES];
    private static final net.minecraft.client.renderer.item.TrackingItemStackRenderState[] MODEL = new net.minecraft.client.renderer.item.TrackingItemStackRenderState[PLACES];
    //#endif

    /** place = a fixed number for this spot of the HUD (0 - 63). */
    static void draw(GuiGraphics g, ItemStack s, int place, int x, int y) {
        if (s == null || s.isEmpty()) return;
        //#if MC >= 1.21.6 && MC < 26.1
        if (!broken && place >= 0 && place < PLACES) {
            try {
                Minecraft mc = Minecraft.getInstance();
                long now = System.currentTimeMillis();
                if (MODEL[place] == null || OF[place] != s || DAMAGE[place] != s.getDamageValue() || now - AT[place] > 200 || now < AT[place]) {
                    var m = new net.minecraft.client.renderer.item.TrackingItemStackRenderState();
                    mc.getItemModelResolver().updateForTopItem(m, s, net.minecraft.world.item.ItemDisplayContext.GUI, mc.level, mc.player, 0);
                    if (OF[place] == null || OF[place].getItem() != s.getItem()) NAME[place] = s.getItem().toString();
                    MODEL[place] = m; OF[place] = s; DAMAGE[place] = s.getDamageValue(); AT[place] = now;
                }
                ((de.xletxzx.visuals.mixin.GuiStateAccess) (Object) g).xletxzx$state().submitItem(new net.minecraft.client.gui.render.state.GuiItemRenderState(
                    NAME[place], new org.joml.Matrix3x2f(g.pose()), MODEL[place], x, y, null));
                return;
            } catch (Throwable t) {
                broken = true;   // from now on the normal way
                System.err.println("[XLetxzX] quick HUD items not available: " + t);
            }
        }
        //#endif
        g.renderItem(s, x, y);
    }
}
