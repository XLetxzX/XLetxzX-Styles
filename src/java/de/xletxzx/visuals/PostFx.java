package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Motion blur and colour saturation through a vanilla post-effect chain. */
public final class PostFx {
    private PostFx() {}

    private static boolean ours;
    //#if MC >= 26.3
    //$$ /** The effect for the next frames, null = none (PostFxMixin hands it to Minecraft). */
    //$$ public static Identifier want;
    //#endif
    private static boolean failed;

    static void tick(Minecraft mc) {
        if (failed || mc.level == null || mc.gameRenderer == null) return;
        try {
            Config.Post p = Config.get().post;
            boolean menu = V.screen(mc) != null;
            boolean fast = mc.player != null && (mc.player.isSprinting() || mc.player.isFallFlying() || mc.player.getAbilities().flying);
            int b = p.blurOn && (p.blurMenus || !menu) && (!p.blurFast || fast) && !Ego.hidden(ExtrasPanel.BLUR) ? Math.max(0, Math.min(5, p.blur)) : 0;
            int s = p.satOn && (p.satMenus || !menu) && !Ego.hidden(ExtrasPanel.SATU) ? Math.max(0, Math.min(8, p.sat)) : 4;
            //#if MC >= 26.3
            //$$ want = b == 0 && s == 4 ? null : Identifier.fromNamespaceAndPath("xletxzx_visuals", "fx_b" + b + "_s" + s);
            //#else
            Identifier cur = mc.gameRenderer.currentPostEffect();
            if (b == 0 && s == 4) {
                if (ours) { mc.gameRenderer.clearPostEffect(); ours = false; }
                return;
            }
            Identifier want = Identifier.fromNamespaceAndPath("xletxzx_visuals", "fx_b" + b + "_s" + s);
            if (!want.equals(cur)) {
                ((de.xletxzx.visuals.mixin.GameRendererAccess) (Object) mc.gameRenderer).xletxzx$setPost(want);
                ours = true;
            }
            //#endif
        } catch (Throwable t) {
            failed = true;
            System.out.println("[XLetxzX Visual´s] post effects disabled: " + t);
        }
    }
}
