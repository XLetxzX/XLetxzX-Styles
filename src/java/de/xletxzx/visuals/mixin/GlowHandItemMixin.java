package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.GlowHands;
import de.xletxzx.visuals.ThirdItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Glow Hands: the items in your hands also get a flat shape in Minecraft's outline picture. */
@Mixin(ItemInHandRenderer.class)
public abstract class GlowHandItemMixin {
    //#if MC >= 1.21.9
    // the last number of submit is the outline colour (ThirdItem.ctx = which hand, set by HandScaleMixin)
    //#if MC >= 26.3
    //$$ @ModifyArg(method = "submitArmWithItem", at = @At(value = "INVOKE",
    //#else
    @ModifyArg(method = "renderItem", at = @At(value = "INVOKE",
    //#endif
        target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"), index = 4, require = 0)
    private int xletxzx$outline(int old) {
        int c = GlowHands.color(ThirdItem.ctx, ThirdItem.item);
        return c != 0 ? c : old;
    }
    //#else
    //$$ @ModifyVariable(method = "renderItem", at = @At("HEAD"), argsOnly = true, require = 0)
    //$$ private net.minecraft.client.renderer.MultiBufferSource xletxzx$outline(net.minecraft.client.renderer.MultiBufferSource old, LivingEntity e, ItemStack st, ItemDisplayContext ctx
    //#if MC < 1.21.5
    //$$     , boolean left
    //#endif
    //$$     , PoseStack pose, net.minecraft.client.renderer.MultiBufferSource same, int light) {
    //$$     int c = GlowHands.color(ctx, st);
    //$$     if (c == 0) return old;
    //$$     net.minecraft.client.renderer.OutlineBufferSource o = Minecraft.getInstance().renderBuffers().outlineBufferSource();
    //$$     o.setColor((c >> 16) & 255, (c >> 8) & 255, c & 255, 255);
    //$$     return o;
    //$$ }
    //#endif

    //#if MC < 26.1
    @Inject(method = "renderHandsWithItems", at = @At("RETURN"), require = 0)
    private void xletxzx$done(CallbackInfo ci) {
        GlowHands.flush(() -> Minecraft.getInstance().renderBuffers().outlineBufferSource().endOutlineBatch());
    }
    //#endif
}
