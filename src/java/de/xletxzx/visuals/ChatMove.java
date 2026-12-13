package de.xletxzx.visuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;

/** While the chat is open, HUD modules can be dragged with the mouse. */
final class ChatMove {
    private ChatMove() {}

    private static String dragging;
    private static int offX, offY;

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof ChatScreen) {
                dragging = null;
                ScreenEvents.afterRender(screen).register((sc, g, mx, my, dt) -> draw(g, mx, my, sc.width, sc.height));
            }
        });
    }

    private static void draw(GuiGraphics g, int mx, int my, int sw, int sh) {
        try {
            Minecraft mc = Minecraft.getInstance();
            Ui.begin(g, mc.font, mx, my);
            Config c = Config.get();
            String hoverKey = null;
            for (String k : HudRenderer.KEYS) {
                if (k.equals("glow")) continue;
                Config.Hud h = c.hud.get(k);
                if (!h.on) continue;
                int[] sz = HudRenderer.sizeS(k);
                boolean hv = Ui.hover(h.x, h.y, sz[0], sz[1]);
                if (hv) hoverKey = k;
                if (Ui.pressed && hv && dragging == null) {
                    dragging = k; offX = mx - h.x; offY = my - h.y;
                }
                if (k.equals(dragging) && Ui.down) {
                    h.x = Math.max(0, Math.min(sw - sz[0], mx - offX));
                    h.y = Math.max(0, Math.min(sh - sz[1], my - offY));
                }
                int oc = k.equals(dragging) ? 0xFFFFFFFF : (hv ? Ui.accent() : Ui.alpha(Ui.accent(), 110));
                g.fill(h.x - 1, h.y - 1, h.x + sz[0] + 1, h.y, oc);
                g.fill(h.x - 1, h.y + sz[1], h.x + sz[0] + 1, h.y + sz[1] + 1, oc);
                g.fill(h.x - 1, h.y, h.x, h.y + sz[1], oc);
                g.fill(h.x + sz[0], h.y, h.x + sz[0] + 1, h.y + sz[1], oc);
            }
            // Second Chat windows: grab the box and move it
            Config.SChat scc = c.schat;
            if (scc.on) for (int i = 0; i < scc.wins.size(); i++) {
                Config.SWin sw2 = scc.wins.get(i);
                if (!sw2.visible) continue;
                int[] r = SecondChat.rect(sw2, sw, sh);
                String key = "schat" + i;
                boolean hv = Ui.hover(r[0], r[1] - 10, r[2], r[3] + 10);
                if (Ui.pressed && hv && dragging == null) { dragging = key; offX = mx - r[0]; offY = my - r[1]; }
                if (key.equals(dragging) && Ui.down) {
                    sw2.x = Math.max(0, Math.min(sw - r[2], mx - offX));
                    sw2.y = Math.max(10, Math.min(sh - r[3], my - offY));
                    r = SecondChat.rect(sw2, sw, sh);
                }
                int oc = key.equals(dragging) ? 0xFFFFFFFF : (hv ? Ui.accent() : Ui.alpha(Ui.accent(), 110));
                g.fill(r[0] - 1, r[1] - 1, r[0] + r[2] + 1, r[1], oc);
                g.fill(r[0] - 1, r[1] + r[3], r[0] + r[2] + 1, r[1] + r[3] + 1, oc);
                g.fill(r[0] - 1, r[1], r[0], r[1] + r[3], oc);
                g.fill(r[0] + r[2], r[1], r[0] + r[2] + 1, r[1] + r[3], oc);
            }
            if (hoverKey != null && dragging == null) {
                Config.Hud h = c.hud.get(hoverKey);
                Ui.text(HudRenderer.LABELS[HudRenderer.indexOf(hoverKey)], h.x, Math.max(0, h.y - 11), 0xFFFFFFFF);
            }
            if (Ui.released && dragging != null) { dragging = null; Config.save(); }
        } catch (Throwable t) {
            dragging = null;
        }
    }
}
