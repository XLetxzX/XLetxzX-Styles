package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Drop Tweaks: the drop key does nothing while you hold an item you picked. In an open inventory everything can be
 * dropped (also out of the hotbar) - except when "everywhere" is on. The game simply does not send the drop.
 */
public final class DropTweaks {
    private DropTweaks() {}

    /** One item of the game for the picker. */
    record Entry(String id, String name, String find, ItemStack stack) {}

    private static List<Entry> all;
    private static String allLang = "";

    /** Every item of the game with its name in your language (made once). */
    static List<Entry> all() {
        String lang = Minecraft.getInstance().options.languageCode;
        if (all == null || !lang.equals(allLang)) {
            List<Entry> l = new ArrayList<>();
            for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
                try {
                    ItemStack s = new ItemStack(BuiltInRegistries.ITEM.getValue(id));
                    if (s.isEmpty()) continue;
                    String name = s.getHoverName().getString();
                    l.add(new Entry(key(id), name, (name + " " + id.getPath().replace('_', ' ')).toLowerCase(java.util.Locale.ROOT), s));
                } catch (Throwable ignored) {}
            }
            all = l;
            allLang = lang;
        }
        return all;
    }

    /** Items of Minecraft by their short name, items of other mods with the name of the mod. */
    private static String key(Identifier id) { return id.getNamespace().equals("minecraft") ? id.getPath() : id.toString(); }
    static String key(ItemStack s) { return key(BuiltInRegistries.ITEM.getKey(s.getItem())); }

    /** True when this stack must not be dropped. */
    public static boolean locked(ItemStack s) {
        Config.DropT d = Config.get().dropT;
        return d != null && d.on && s != null && !s.isEmpty() && d.items.contains(key(s));
    }

    /**
     * A click in an open inventory that would drop something: the drop key over a slot or a click outside with an item
     * on the mouse. Only locked with "everywhere".
     */
    public static boolean lockedClick(Player p, int slot, boolean isThrow, boolean isPickup) {
        if (p == null || p.containerMenu == null || !isThrow && !isPickup) return false;
        Config.DropT d = Config.get().dropT;
        if (d == null || !d.everywhere) return false;
        if (slot == -999) return locked(p.containerMenu.getCarried());
        return isThrow && slot >= 0 && slot < p.containerMenu.slots.size() && locked(p.containerMenu.getSlot(slot).getItem());
    }
}
