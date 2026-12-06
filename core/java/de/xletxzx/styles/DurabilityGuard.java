package de.xletxzx.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Durability Guard: an item you chose cannot mine, attack or be used any more once its durability is at or below
 * the percent you set - so your good pickaxe, sword or mace never breaks by accident.
 */
public final class DurabilityGuard {
    private DurabilityGuard() {}

    private static long lastWarn;

    /** Percent of durability left (100 = new), or -1 for items without durability. */
    public static int percent(ItemStack s) {
        if (s == null || s.isEmpty() || !s.isDamageableItem() || s.getMaxDamage() <= 0) return -1;
        return (int) Math.floor((s.getMaxDamage() - s.getDamageValue()) * 100.0 / s.getMaxDamage());
    }

    /** True when this stack must not be used now. Shows a short message (at most once a second). */
    public static boolean blocked(ItemStack s) {
        Config.DurGuard d = Config.get().dur;
        if (d == null || !d.on || s == null || s.isEmpty() || d.items.isEmpty()) return false;
        int p = percent(s);
        if (p < 0) return false;
        Integer min = d.items.get(BuiltInRegistries.ITEM.getKey(s.getItem()).getPath());
        if (min == null || p > min) return false;
        if (d.warn) {
            long now = System.currentTimeMillis();
            if (now - lastWarn > 1000) {
                lastWarn = now;
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) mc.player.displayClientMessage(Component.literal("⚠ Durability Guard: ")
                    .withStyle(net.minecraft.ChatFormatting.RED)
                    .append(Component.literal(s.getHoverName().getString() + " has only " + p + "% left")
                        .withStyle(net.minecraft.ChatFormatting.WHITE)), true);
            }
        }
        return true;
    }

    public static boolean blocked(Player p, InteractionHand hand) {
        return p != null && blocked(p.getItemInHand(hand));
    }

    public static boolean mainBlocked(Player p) {
        return p != null && blocked(p.getMainHandItem());
    }
}
