package de.xletxzx.visuals;

import de.xletxzx.visuals.mixin.ContainerScreenAccess;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Invsee Counter: after you typed /invsee the window the server opens is counted - how many of the items you picked
 * the other player has, written on the left of the window. Works on every server that has the command for you; only
 * what the server shows in that window is counted, your own inventory below it is left out.
 */
public final class InvseeCounter {
    private InvseeCounter() {}

    private static final Set<String> INV = Set.of("invsee", "inventorysee", "openinv", "oi", "inspect", "seeinv");
    private static final Set<String> ENDER = Set.of("endersee", "ecsee", "enderchestsee", "openender", "oe", "enderchest", "ec", "echest", "endersechest");

    /** The window of a typed command has to open until then. */
    private static long until;
    private static Screen shown;
    private static long closedAt;

    static void register() {
        ClientSendMessageEvents.COMMAND.register(InvseeCounter::command);
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof AbstractContainerScreen<?> cs) || screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) return;
            long now = System.currentTimeMillis();
            // the window of the command, the same one again (new size), or the next page of it (closed and opened at once)
            boolean mine = now < until || screen == shown || shown == null && now - closedAt < 600;
            if (!mine && !Config.get().invsee.every) return;
            if (mine) {
                until = 0;
                shown = screen;
                ScreenEvents.remove(screen).register(sc -> { if (shown == sc) { shown = null; closedAt = System.currentTimeMillis(); } });
            }
            countedAt = 0;
            ScreenEvents.afterRender(screen).register((sc, g, mx, my, dt) -> {
                try { draw(cs, g); } catch (Throwable ignored) {}
            });
        });
    }

    /** A command you sent, without the "/". */
    static void command(String c) {
        if (opens(c, Config.get().invsee)) until = System.currentTimeMillis() + 8000;
    }

    static boolean opens(String c, Config.Invsee s) {
        if (c == null || s == null || !s.on) return false;
        String[] p = c.trim().split("\\s+");
        String n = p[0].toLowerCase(Locale.ROOT);
        if (n.startsWith("/")) n = n.substring(1);
        n = n.substring(n.indexOf(':') + 1);   // "essentials:invsee"
        return INV.contains(n) || s.ender && p.length > 1 && ENDER.contains(n);   // "/ec" without a name is your own one
    }

    // ---------------------------------------------------------------- counting
    private static final Map<String, Integer> COUNT = new HashMap<>();
    private static long countedAt;

    /** Adds one stack (and what is inside of it, e.g. a shulker box). */
    static void add(Map<String, Integer> to, ItemStack s, boolean inside) {
        if (s == null || s.isEmpty()) return;
        to.merge(DropTweaks.key(s), s.getCount(), Integer::sum);
        if (!inside) return;
        var box = s.get(net.minecraft.core.component.DataComponents.CONTAINER);
        if (box == null) return;
        //#if MC >= 26.1
        //$$ box.nonEmptyItemCopyStream().forEach(i -> to.merge(DropTweaks.key(i), i.getCount() * s.getCount(), Integer::sum));
        //#else
        for (ItemStack i : box.nonEmptyItems()) to.merge(DropTweaks.key(i), i.getCount() * s.getCount(), Integer::sum);
        //#endif
    }

    private static void count(AbstractContainerScreen<?> cs, Config.Invsee c) {
        long now = System.currentTimeMillis();
        if (now - countedAt < 100 && now >= countedAt) return;   // ten times a second is enough
        countedAt = now;
        COUNT.clear();
        for (Slot s : cs.getMenu().slots) if (!(s.container instanceof Inventory inv && inv.player == Minecraft.getInstance().player)) add(COUNT, s.getItem(), c.boxes);
    }

    // ---------------------------------------------------------------- drawing
    private static final Map<String, DropTweaks.Entry> ENTRY = new HashMap<>();
    private static List<DropTweaks.Entry> entriesOf;

    static DropTweaks.Entry entry(String id) {
        List<DropTweaks.Entry> all = DropTweaks.all();
        if (all != entriesOf) { ENTRY.clear(); for (DropTweaks.Entry e : all) ENTRY.put(e.id(), e); entriesOf = all; }
        return ENTRY.get(id);
    }

    private static void draw(AbstractContainerScreen<?> cs, GuiGraphics g) {
        Config.Invsee c = Config.get().invsee;
        if (!c.on || c.items.isEmpty() || shown != cs && !c.every) return;
        count(cs, c);
        int left;
        try { left = ((ContainerScreenAccess) cs).xletxzx$left(); } catch (Throwable t) { left = (cs.width - 176) / 2; }
        int[] old = Tone.begin(ExtrasPanel.INVSEE);
        list(g, Minecraft.getInstance().font, c, COUNT, c.x, cs.height / 2 - c.y, c.fit ? left - c.x - 4 : Integer.MAX_VALUE, c.size / 100f);
        Tone.end(old);
    }

    /** The list, its middle at cy. room = how wide it may be at most (it gets smaller then). Also used for the preview. */
    static void list(GuiGraphics g, Font f, Config.Invsee c, Map<String, Integer> n, int x, int cy, int room, float scale) {
        List<String> ids = new ArrayList<>();
        int w = 0;
        for (String id : c.items) {
            DropTweaks.Entry e = entry(id);
            int k = n.getOrDefault(id, 0);
            if (e == null || k == 0 && !c.zero) continue;
            ids.add(id);
            w = Math.max(w, f.width(label(e, c)) + f.width(number(k, c)));
        }
        if (ids.isEmpty()) return;
        int row = c.icons ? 18 : 12, ix = c.icons ? 20 : 0, pad = c.bg ? 4 : 0;
        w += ix;
        float s = Math.max(0.4f, Math.min(scale, room / (float) (w + 2 * pad)));
        int h = ids.size() * row;
        g.pose().pushMatrix();
        g.pose().translate((float) x, cy - (h + 2 * pad) * s / 2f);
        g.pose().scale(s, s);
        if (c.bg) Tone.fill(g, 0, 0, w + 2 * pad, h + 2 * pad, (c.bgAlpha * 255 / 100) << 24 | c.bgColor & 0xFFFFFF);
        int y = pad;
        for (String id : ids) {
            DropTweaks.Entry e = entry(id);
            int k = n.getOrDefault(id, 0);
            if (c.icons) g.renderItem(e.stack(), pad, y + 1);
            String a = label(e, c);
            int ty = y + (row - 8) / 2;
            Tone.text(g, f, a, pad + ix, ty, 0xFF000000 | c.nameColor, c.shadow);
            Tone.text(g, f, number(k, c), pad + ix + f.width(a), ty, 0xFF000000 | (k == 0 ? c.zeroColor : c.countColor), c.shadow);
            y += row;
        }
        g.pose().popMatrix();
    }

    private static String label(DropTweaks.Entry e, Config.Invsee c) { return c.names ? e.name() + ": " : ""; }

    /** "130", or with stacks "130 (2x64 + 2)". */
    static String number(int k, Config.Invsee c) {
        if (!c.stacks || k < 64) return String.valueOf(k);
        int r = k % 64;
        return k + " (" + k / 64 + "x64" + (r > 0 ? " + " + r : "") + ")";
    }
}
