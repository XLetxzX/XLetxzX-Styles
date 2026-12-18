package de.xletxzx.visuals;

import de.xletxzx.visuals.mixin.ContainerScreenAccess;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Drop Tweaks: a small red lock in the top right corner of every item that cannot be dropped (inventory and / or hotbar). */
final class DropLock {
    private DropLock() {}

    private static final int RED = 0xFFE5393B, DARK = 0xFF5A0A0C, SHADE = 0x99000000;

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AbstractContainerScreen<?> cs) {
                ScreenEvents.afterRender(screen).register((sc, g, mx, my, dt) -> { try { inventory(cs, g); } catch (Throwable ignored) {} });
            }
        });
    }

    private static boolean active() {
        Config.DropT d = Config.get().dropT;
        return d != null && d.on && !d.items.isEmpty();
    }

    private static void inventory(AbstractContainerScreen<?> cs, GuiGraphics g) {
        if (!active() || !Config.get().dropT.lockInv) return;
        int left, top;
        try {
            ContainerScreenAccess a = (ContainerScreenAccess) cs;
            left = a.xletxzx$left();
            top = a.xletxzx$top();
        } catch (Throwable t) {
            left = (cs.width - 176) / 2;
            top = (cs.height - 166) / 2;
        }
        begin(g);
        for (Slot s : cs.getMenu().slots) {
            ItemStack st = s.getItem();
            if (DropTweaks.locked(st)) lock(g, left + s.x, top + s.y);
        }
        end(g);
    }

    /** Over the hotbar of the HUD. */
    static void hotbar(GuiGraphics g) {
        if (!active() || !Config.get().dropT.lockHotbar) return;
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || p.isSpectator() || mc.options.hideGui) return;
        int x0 = g.guiWidth() / 2 - 91 + 3, y = g.guiHeight() - 19;
        begin(g);
        for (int i = 0; i < 9; i++) {
            if (DropTweaks.locked(p.getInventory().getItem(i))) lock(g, x0 + i * 20, y);
        }
        end(g);
    }

    private static void begin(GuiGraphics g) {
        //#if MC < 1.21.6
        //$$ g.pose().stack().pushPose(); g.pose().stack().translate(0f, 0f, 300f);
        //#endif
    }

    private static void end(GuiGraphics g) {
        //#if MC < 1.21.6
        //$$ g.pose().stack().popPose();
        //#endif
    }

    /** A tiny lock (drawn at half size: 4 x 5 pixels on screen) in the top right corner of the 16 x 16 slot at (x, y). */
    private static void lock(GuiGraphics g, int x, int y) {
        g.pose().pushMatrix();
        g.pose().translate(x + 12f, y);
        g.pose().scale(0.5f, 0.5f);
        // soft shadow, so it is seen on every item
        g.fill(-1, 3, 8, 11, SHADE);
        // shackle
        g.fill(2, 0, 5, 1, RED);
        g.fill(1, 1, 2, 4, RED);
        g.fill(5, 1, 6, 4, RED);
        // body with a keyhole
        g.fill(0, 4, 7, 10, RED);
        g.fill(3, 5, 4, 8, DARK);
        g.pose().popMatrix();
    }
}
