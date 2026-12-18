package de.xletxzx.visuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** The XLetxzX Visual´s icon on the left of the inventory and the creative inventory - one click opens the mod. */
final class InvIcon {
    private InvIcon() {}
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("xletxzx", "icon.png");
    private static final int S = 14;
    private static float hover;
    private static long last;

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen || screen instanceof net.minecraft.client.gui.screens.PauseScreen)) return;
            ScreenEvents.afterRender(screen).register((sc, g, mx, my, dt) -> { try { draw(sc, g, mx, my); } catch (Throwable ignored) {} });
            //#if MC >= 1.21.9
            ScreenMouseEvents.allowMouseClick(screen).register((sc, ev) -> {
                double mx = ev.x(), my = ev.y(); int button = ev.button();
            //#else
            //$$ ScreenMouseEvents.allowMouseClick(screen).register((sc, mx, my, button) -> {
            //#endif
                try {
                    if (!Config.get().invIcon || button != 0) return true;
                    int[] p = pos(sc);
                    if (p != null && mx >= p[0] && mx < p[0] + S && my >= p[1] && my < p[1] + S) {
                        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
                            net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
                        XTitleScreen.openModMenu(sc);
                        return false;   // the click does not reach the inventory
                    }
                } catch (Throwable ignored) {}
                return true;
            });
        });
    }

    /**
     * Top-left corner of the icon - always on the LEFT: left of the inventory window (at its top, and left of the
     * recipe book when that is open) or left of the first pause menu button ("Back to Game", even when a server
     * renamed it). Never on top of a button or the creative tabs.
     */
    private static int[] pos(Screen sc) {
        if (sc instanceof net.minecraft.client.gui.screens.PauseScreen) {
            net.minecraft.client.gui.components.AbstractWidget first = null;
            for (var e : sc.children()) {
                if (!(e instanceof net.minecraft.client.gui.components.AbstractWidget b) || !b.visible) continue;
                if (b.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tc
                    && tc.getKey().equals("menu.returnToGame")) { first = b; break; }
                if (b instanceof net.minecraft.client.gui.components.Button && (first == null || b.getY() < first.getY())) first = b;
            }
            if (first == null) return null;
            return new int[]{Math.max(2, first.getX() - S - 6), first.getY() + (first.getHeight() - S) / 2};
        }
        if (!(sc instanceof AbstractContainerScreen<?>)) return null;
        de.xletxzx.visuals.mixin.ContainerScreenAccess a = (de.xletxzx.visuals.mixin.ContainerScreenAccess) sc;
        int left = a.xletxzx$left(), top = a.xletxzx$top();
        if (sc instanceof CreativeModeInventoryScreen) top += 6;   // creative: next to the item area, not the tab row
        try {
            if (sc instanceof net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen<?>
                && ((de.xletxzx.visuals.mixin.RecipeBookScreenAccess) sc).xletxzx$book().isVisible()) {
                // the open recipe book is 147 wide; when there is room it sits 86 px left of the middle
                int book = (sc.width - 147) / 2 - (left > (sc.width - a.xletxzx$imageWidth()) / 2 ? 86 : 0);
                left = Math.min(left, book);
            }
        } catch (Throwable ignored) {}
        return new int[]{Math.max(2, left - S - 4), top + 4};
    }

    private static void draw(Screen sc, GuiGraphics g, int mx, int my) {
        if (!Config.get().invIcon) return;
        int[] p = pos(sc);
        if (p == null) return;
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;
        boolean h = mx >= p[0] && mx < p[0] + S && my >= p[1] && my < p[1] + S;
        // "Slide buttons everywhere" off = the head does not move on hover either
        hover = Config.get().slideButtons ? hover + ((h ? 1f : 0f) - hover) * Math.min(1f, dt * 12f) : 0f;
        // just the icon (your head) - no box, no border lines; it grows a little on hover
        int x = p[0] - Math.round(hover * 2), y = p[1];
        int ls = S + Math.round(hover * 2);
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, de.xletxzx.visuals.ModLogo.icon(), x + (S - ls) / 2, y + (S - ls) / 2, 0f, 0f, ls, ls, 256, 256, 256, 256);
        if (h) {
            var f = net.minecraft.client.Minecraft.getInstance().font;
            String t = "XLetxzX Visual´s";
            int w = f.width(t) + 8;
            g.fill(mx + 8, my - 16, mx + 8 + w, my - 3, 0xEE0C0E16);
            g.drawString(f, Component.literal(t), mx + 12, my - 13, 0xFFFFFFFF, false);
        }
    }
}
