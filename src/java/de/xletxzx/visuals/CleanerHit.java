package de.xletxzx.visuals;

import net.minecraft.world.item.ItemStack;

/** Extras > Cleaner Hit: which item is drawn in first person right now, and whether it swings like in Bedrock. */
public final class CleanerHit {
    private CleanerHit() {}

    /** The item of the hand that is drawn right now (set by ViewModelMixin before every hand). */
    public static ItemStack hand = ItemStack.EMPTY;

    public static boolean use() {
        Config.CleanerHit c = Config.get().chit;
        if (c == null || !c.on) return false;
        ItemStack s = hand;
        return s != null && !s.isEmpty() && c.items.contains(DropTweaks.key(s));
    }
}
