//#file MC >= 26.3
package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.xletxzx.visuals.ThirdItem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Opacity Editor (Minecraft 26.3): while the held item is drawn it gets translucent faces and a tint whose alpha is the
 * chosen opacity. The faces are shared by all items now, so the real ones are put back right after it.
 */
@Mixin(ItemStackRenderState.LayerRenderState.class)
public abstract class LayerAlphaMixin263 {
    @Shadow private ItemQuads quads;
    @Shadow private IntList tintLayers;
    @Unique private ItemQuads xletxzx$quads;
    @Unique private IntList xletxzx$tints;
    @Unique private boolean xletxzx$swapped;
    @Unique private static int xletxzx$logs;

    @Unique
    private static RenderType xletxzx$translucent(RenderType rt) {
        if (rt == Sheets.cutoutBlockItemSheet()) return Sheets.translucentBlockItemSheet();
        if (rt == Sheets.cutoutItemSheet()) return Sheets.translucentItemSheet();
        if (rt == Sheets.cutoutBlockItemGlintSheet()) return Sheets.translucentBlockItemGlintSheet();
        if (rt == Sheets.cutoutItemGlintSheet()) return Sheets.translucentItemGlintSheet();
        if (rt == Sheets.cutoutBlockItemGlintSpecialSheet()) return Sheets.translucentBlockItemGlintSpecialSheet();
        if (rt == Sheets.cutoutItemGlintSpecialSheet()) return Sheets.translucentItemGlintSpecialSheet();
        return rt;
    }

    @Inject(method = "submit", at = @At("HEAD"), require = 0)
    private void xletxzx$head(PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, int outline, CallbackInfo ci) {
        int al = ThirdItem.alpha;
        if (al >= 100 || quads == null || quads.isEmpty()) return;
        try {
            int a = Math.max(0, Math.min(255, al * 255 / 100));
            IntList t = new IntArrayList();
            if (tintLayers != null) for (int i = 0; i < tintLayers.size(); i++) t.add((tintLayers.getInt(i) & 0xFFFFFF) | (a << 24));
            int n = t.size();
            t.add((a << 24) | 0xFFFFFF);
            List<BakedQuad> list = new ArrayList<>();
            for (BakedQuad q : quads.all()) {
                BakedQuad.MaterialInfo m = q.materialInfo();
                list.add(new BakedQuad(q.position0(), q.position1(), q.position2(), q.position3(),
                    q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), q.direction(),
                    new BakedQuad.MaterialInfo(m.sprite(), m.layer(), xletxzx$translucent(m.itemRenderType()), xletxzx$translucent(m.itemGlintRenderType()),
                        xletxzx$translucent(m.itemGlintSpecialRenderType()), m.isTinted() ? m.tintIndex() : n, m.shadeDirectionOverride(), m.lightEmission())));
            }
            ItemQuads made = new ItemQuads(list, List.of(), list);   // everything is translucent now
            xletxzx$quads = quads; xletxzx$tints = tintLayers; xletxzx$swapped = true;
            quads = made; tintLayers = t;
        } catch (Throwable ex) {
            if (xletxzx$logs++ < 3) System.out.println("[XLetxzX] opacity layer error: " + ex);
        }
    }

    @Inject(method = "submit", at = @At("RETURN"), require = 0)
    private void xletxzx$tail(CallbackInfo ci) {
        if (!xletxzx$swapped) return;
        quads = xletxzx$quads; tintLayers = xletxzx$tints;
        xletxzx$quads = null; xletxzx$tints = null; xletxzx$swapped = false;
    }
}
