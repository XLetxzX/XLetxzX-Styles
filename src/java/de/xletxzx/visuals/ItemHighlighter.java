package de.xletxzx.visuals;

import de.xletxzx.visuals.mixin.ContainerScreenAccess;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Highlights chosen items in every inventory window. */
final class ItemHighlighter {
    private ItemHighlighter() {}

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AbstractContainerScreen<?> cs) {
                ScreenEvents.afterRender(screen).register((sc, g, mx, my, dt) -> { int[] o = Tone.begin(ExtrasPanel.ITEMHL); draw(cs, g); Tone.end(o); });
            }
        });
    }

    static String key(ItemStack st) {
        return BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
    }

    private static void draw(AbstractContainerScreen<?> cs, GuiGraphics g) {
        Config.ItemHl c = Config.get().ihl;
        if (!c.on || c.items.isEmpty()) return;
        int left, top;
        try {
            ContainerScreenAccess a = (ContainerScreenAccess) cs;
            left = a.xletxzx$left();
            top = a.xletxzx$top();
        } catch (Throwable t) {
            left = (cs.width - 176) / 2;
            top = (cs.height - 166) / 2;
        }
        double time = System.currentTimeMillis() / 1000.0;
        double beat = c.pulse ? 0.65 + 0.35 * Math.sin(time * 4) : 1;
        int a = Math.max(0, Math.min(255, (int) (c.opacity * 255 / 100 * beat)));
        int rgb = (c.rainbow ? Ui.hsv((float) ((time * 0.25) % 1.0), 0.85f, 1f) : c.color) & 0xFFFFFF;
        int fill = (a << 24) | rgb;
        int edge = ((int) (255 * beat) << 24) | (c.ownEdge ? c.edgeColor & 0xFFFFFF : rgb);
        int n = Math.max(1, Math.min(4, c.edge));
        for (Slot s : cs.getMenu().slots) {
            ItemStack st = s.getItem();
            if (st.isEmpty()) continue;
            Boolean on = c.items.get(key(st));
            if (on == null || !on) continue;
            int x = left + s.x, y = top + s.y;
            if (c.look != 2) Tone.fill(g, x, y, x + 16, y + 16, fill);
            if (c.look == 1) continue;
            Tone.fill(g, x, y, x + 16, y + n, edge);
            Tone.fill(g, x, y + 16 - n, x + 16, y + 16, edge);
            Tone.fill(g, x, y + n, x + n, y + 16 - n, edge);
            Tone.fill(g, x + 16 - n, y + n, x + 16, y + 16 - n, edge);
        }
    }
}
