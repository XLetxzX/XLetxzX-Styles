package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.ThirdItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Item sizes in the hand (first and third person): applied right after the item's own hand position, around the
 * MIDDLE of the item - so the item does not move, it only gets bigger or smaller where it is.
 */
@Mixin(ItemStackRenderState.LayerRenderState.class)
public abstract class ItemStateScaleMixin {
    //#if MC >= 26.1
    //$$ @Inject(method = "applyTransform", at = @At(value = "INVOKE",
    //$$     target = "Lnet/minecraft/client/resources/model/cuboid/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack$Pose;)V", shift = At.Shift.AFTER), require = 0)
    //$$ private void xletxzx$scale(PoseStack.Pose pose, CallbackInfo ci) {
    //#elif MC >= 1.21.9
    @Inject(method = "submit", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/block/model/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack$Pose;)V", shift = At.Shift.AFTER), require = 0)
    private void xletxzx$scale(PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, int outline, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "render", at = @At(value = "INVOKE",
    //#if MC >= 1.21.5
    //$$     target = "Lnet/minecraft/client/renderer/block/model/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack$Pose;)V", shift = At.Shift.AFTER), require = 0)
    //#else
    //$$     target = "Lnet/minecraft/client/renderer/block/model/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack;)V", shift = At.Shift.AFTER), require = 0)
    //#endif
    //$$ private void xletxzx$scale(PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, CallbackInfo ci) {
    //#endif
        float s = ThirdItem.scale * ThirdItem.first;
        if (s == 1f) return;
        pose.translate(0.5f, 0.5f, 0.5f);   // middle of the item model
        pose.scale(s, s, s);
        pose.translate(-0.5f, -0.5f, -0.5f);
    }
}
