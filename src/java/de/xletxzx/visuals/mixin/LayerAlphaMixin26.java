//#file MC >= 26.1 && MC < 26.3
package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.xletxzx.visuals.ThirdItem;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Opacity Editor (Minecraft 26.x): the held item is drawn translucent through the normal tint path - every quad gets
 * a tint slot whose alpha is the chosen opacity and a translucent render type.
 */
@Mixin(ItemStackRenderState.LayerRenderState.class)
public abstract class LayerAlphaMixin26 {
    private static final java.util.Map<Object, Boolean> XLETXZX$EXT = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static int xletxzx$logs;

    private static RenderType xletxzx$translucent(RenderType rt) {
        if (rt == Sheets.cutoutBlockItemSheet()) return Sheets.translucentBlockItemSheet();
        if (rt == Sheets.cutoutItemSheet()) return Sheets.translucentItemSheet();
        return rt;
    }

    @Inject(method = "submit", at = @At("HEAD"), require = 0)
    private void xletxzx$head(PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, int outline, CallbackInfo ci) {
        try {
            ItemStackRenderState.LayerRenderState me = (ItemStackRenderState.LayerRenderState) (Object) this;
            int al = ThirdItem.alpha;
            IntList t = me.tintLayers();
            if (t == null) return;
            boolean ext = XLETXZX$EXT.containsKey(t);
            if (al >= 100) {
                if (ext && !t.isEmpty()) t.set(t.size() - 1, -1);
                return;
            }
            if (!ext) {
                t.add(-1);
                XLETXZX$EXT.put(t, Boolean.TRUE);
            }
            int a = Math.max(0, Math.min(255, al * 255 / 100));
            int n = t.size() - 1;
            for (int i = 0; i < n; i++) t.set(i, (t.getInt(i) & 0xFFFFFF) | (a << 24));
            t.set(n, (a << 24) | 0xFFFFFF);
            List<BakedQuad> list = me.prepareQuadList();
            for (int i = 0; i < list.size(); i++) {
                BakedQuad q = list.get(i);
                BakedQuad.MaterialInfo m = q.materialInfo();
                int tint = m.isTinted() ? m.tintIndex() : n;
                RenderType rt = xletxzx$translucent(m.itemRenderType());
                if (tint == m.tintIndex() && rt == m.itemRenderType()) continue;
                list.set(i, new BakedQuad(q.position0(), q.position1(), q.position2(), q.position3(),
                    q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), q.direction(),
                    new BakedQuad.MaterialInfo(m.sprite(), m.layer(), rt, tint, m.shade(), m.lightEmission())));
            }
        } catch (Throwable ex) {
            if (xletxzx$logs++ < 3) System.out.println("[XLetxzX] opacity layer error: " + ex);
        }
    }
}
