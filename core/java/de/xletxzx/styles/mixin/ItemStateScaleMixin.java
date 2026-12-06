package de.xletxzx.styles.mixin;

import de.xletxzx.styles.ThirdItem;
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
    @Inject(method = "method_65614", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/class_804;method_23075(ZLnet/minecraft/class_4587$class_4665;)V", shift = At.Shift.AFTER), require = 0)
    private void xletxzx$scale(PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, int outline, CallbackInfo ci) {
        float s = ThirdItem.scale * ThirdItem.first;
        if (s == 1f) return;
        pose.translate(0.5f, 0.5f, 0.5f);   // middle of the item model
        pose.scale(s, s, s);
        pose.translate(-0.5f, -0.5f, -0.5f);
    }
}
