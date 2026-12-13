package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Durability Guard: an item you chose cannot mine, attack or be used any more once its durability is at or below
 * the percent you set - so your good pickaxe, sword or mace never breaks by accident.
 *
 * Entries: "netherite_sword" = every item of that kind, "netherite_sword|Excalibur" = only the item with exactly
 * that name (custom items of a server, added with "Item in hand").
 */
public final class DurabilityGuard {
    private DurabilityGuard() {}

    private static long lastWarn;
    /** "Durability: 120/500", "Haltbarkeit 120 / 500" ... in the lore of server items */
    private static final Pattern LORE = Pattern.compile("(\\d[\\d.,]*)\\s*/\\s*(\\d[\\d.,]*)");

    public static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(); }

    public static String name(ItemStack s) {
        return net.minecraft.ChatFormatting.stripFormatting(s.getHoverName().getString()).trim();
    }

    /** Key for "Item in hand": with the name when the item has its own name (server item), else only the kind. */
    public static String key(ItemStack s) {
        boolean custom = s.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)
            || s.has(net.minecraft.core.component.DataComponents.ITEM_NAME);
        return custom ? id(s) + "|" + name(s) : id(s);
    }

    private static int num(String t) {
        try { return Integer.parseInt(t.replace(".", "").replace(",", "")); } catch (Exception e) { return -1; }
    }

    /**
     * Percent of durability left (100 = new), or -1 when the item shows none. Normal items: Minecraft's durability
     * (also servers that give any item a durability). Server items without it: "x / y" in a lore line that talks
     * about durability.
     */
    public static int percent(ItemStack s) {
        if (s == null || s.isEmpty()) return -1;
        if (s.isDamageableItem() && s.getMaxDamage() > 0)
            return (int) Math.floor((s.getMaxDamage() - s.getDamageValue()) * 100.0 / s.getMaxDamage());
        try {
            net.minecraft.world.item.component.ItemLore lore = s.get(net.minecraft.core.component.DataComponents.LORE);
            if (lore == null) return -1;
            for (Component line : lore.lines()) {
                String t = net.minecraft.ChatFormatting.stripFormatting(line.getString());
                String low = t.toLowerCase();
                if (!(low.contains("durab") || low.contains("haltbar") || low.contains("uses") || low.contains("haltbarkeit"))) continue;
                Matcher m = LORE.matcher(t);
                if (m.find()) {
                    int cur = num(m.group(1)), max = num(m.group(2));
                    if (cur >= 0 && max > 0) return (int) Math.floor(cur * 100.0 / max);
                }
            }
        } catch (Throwable ignored) {}
        return -1;
    }

    /** The lowest percent set for this stack: exact entry (kind + name) first, then the kind. */
    static Integer limit(Config.DurGuard d, ItemStack s) {
        String id = id(s);
        Integer v = d.items.get(id + "|" + name(s));
        return v != null ? v : d.items.get(id);
    }

    /** True when this stack must not be used now. Shows a short message (at most once a second). */
    public static boolean blocked(ItemStack s) {
        Config.DurGuard d = Config.get().dur;
        if (d == null || !d.on || s == null || s.isEmpty() || d.items.isEmpty()) return false;
        Integer min = limit(d, s);
        if (min == null) return false;
        int p = percent(s);
        if (p < 0 || p > min) return false;
        if (d.warn || d.sound) {
            long now = System.currentTimeMillis();
            if (now - lastWarn > 1000) {
                lastWarn = now;
                Minecraft mc = Minecraft.getInstance();
                if (d.sound) mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(), 0.7f, 0.5f));
                if (d.warn && mc.player != null) de.xletxzx.visuals.V.msg(mc.player, Component.literal("⚠ Durability Guard: ")
                    .withStyle(net.minecraft.ChatFormatting.RED)
                    .append(Component.literal(name(s) + " has only " + p + "% left")
                        .withStyle(net.minecraft.ChatFormatting.WHITE)), true);
            }
        }
        return true;
    }

    public static boolean blocked(Player p, InteractionHand hand) {
        return p != null && Config.get().dur != null && Config.get().dur.use && blocked(p.getItemInHand(hand));
    }

    public static boolean mainBlocked(Player p) {
        return p != null && Config.get().dur != null && Config.get().dur.hit && blocked(p.getMainHandItem());
    }
}
