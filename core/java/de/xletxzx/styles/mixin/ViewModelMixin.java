package de.xletxzx.styles.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.xletxzx.styles.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extras > View Model: moves, turns and sizes each hand (with its item) in first person. */
@Mixin(ItemInHandRenderer.class)
public abstract class ViewModelMixin {
    // renderArmWithItem(player, partialTicks, pitch, hand, swing, stack, equip, pose, nodes, light)
    @Inject(method = "method_3228", at = @At("HEAD"), require = 0)
    private void xletxzx$vmHead(AbstractClientPlayer pl, float pt, float pitch, InteractionHand hand, float swing, ItemStack st,
                                float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        pose.pushPose();
        try {
            Config.ViewModel vm = Config.get().vm;
            if (vm == null || !vm.on) return;
            Config.VmHand h = hand == InteractionHand.MAIN_HAND ? vm.main : vm.off;
            // forward = away from you (the camera looks along -Z)
            pose.translate(h.x / 100f, h.y / 100f, -h.z / 100f);
            if (h.rotX != 0) pose.mulPose(Axis.XP.rotationDegrees(h.rotX));
            if (h.rotY != 0) pose.mulPose(Axis.YP.rotationDegrees(h.rotY));
            if (h.rotZ != 0) pose.mulPose(Axis.ZP.rotationDegrees(h.rotZ));
            if (h.scale != 100) { float s = h.scale / 100f; pose.scale(s, s, s); }
        } catch (Throwable ignored) {}
    }

    @Inject(method = "method_3228", at = @At("RETURN"), require = 0)
    private void xletxzx$vmTail(AbstractClientPlayer pl, float pt, float pitch, InteractionHand hand, float swing, ItemStack st,
                                float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
