package de.xletxzx.styles;

import de.xletxzx.styles.Config;
import net.minecraft.world.item.ItemStack;

/** Size of the item that is being drawn in a hand seen from outside. */
public final class ThirdItem {
    public static float scale = 1f;
    /** Size of the item in your hand in first person (while it is drawn). */
    public static float first = 1f;
    /** True while the hand item of YOUR OWN player is drawn from outside (F5). */
    public static boolean self;
    /** Opacity (percent) of the item that is being drawn right now. */
    public static int alpha = 100;
    /** True once an item layer got an extra see-through tint slot (until then the opacity hook does nothing). */
    public static volatile boolean anyExt;
    public static final java.util.Map<int[], Boolean> EXT = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    /** Tint arrays of item layers that must be drawn translucent -> percent. */
    public static final java.util.Map<int[], Integer> ALPHA = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private ThirdItem() {}

    /** Size of an item in a hand seen from outside: your own hands in F5 or the hands of other players. */
    public static float of(ItemStack st, boolean me) {
        Config.Cpvp c = Config.get().cpvp;
        java.util.Map<String, Integer> m = c.sizes(me ? 2 : 1);
        if (st == null || m == null || m.isEmpty()) return 1f;
        Integer v = m.get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath());
        return v == null ? 1f : v / 100f;
    }

    public static int alphaOf(ItemStack st) {
        try {
            Config.Opac o = Config.get().opac;
            if (st == null || o.items == null || o.items.isEmpty()) return 100;
            Integer v = o.items.get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath());
            return v == null ? 100 : Math.max(0, Math.min(100, v));
        } catch (Throwable t) { return 100; }
    }
}
