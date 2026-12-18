package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.xletxzx.visuals.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extras > View Model: moves, turns and sizes each hand that holds an item in first person (an empty hand stays normal). */
@Mixin(ItemInHandRenderer.class)
public abstract class ViewModelMixin {
    // renderArmWithItem(player, partialTicks, pitch, hand, swing, stack, equip, pose, nodes, light)
    //#if MC >= 26.1
    //$$ @Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
    //#else
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), require = 0)
    //#endif
    //#if MC >= 26.3
    //$$ private void xletxzx$vmHead(net.minecraft.client.renderer.state.level.PlayerRenderState pl, net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState hs, float pt,
    //#else
    private void xletxzx$vmHead(AbstractClientPlayer pl, float pt,
    //#endif
                                float pitch, InteractionHand hand, float swing, ItemStack st,
                                float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        de.xletxzx.visuals.CleanerHit.hand = st;
        pose.pushPose();
        try {
            Config.ViewModel vm = Config.get().vm;
            if (vm == null || !vm.on) return;
            if (st == null || st.isEmpty()) return;   // empty hand: exactly where Minecraft puts it
            Config.VmHand h = hand == InteractionHand.MAIN_HAND ? vm.main : vm.off;
            // forward = away from you (the camera looks along -Z)
            pose.translate(h.x / 100f, h.y / 100f, -h.z / 100f);
            if (h.rotX != 0) pose.mulPose(Axis.XP.rotationDegrees(h.rotX));
            if (h.rotY != 0) pose.mulPose(Axis.YP.rotationDegrees(h.rotY));
            if (h.rotZ != 0) pose.mulPose(Axis.ZP.rotationDegrees(h.rotZ));
            if (h.scale != 100) { float s = h.scale / 100f; pose.scale(s, s, s); }
        } catch (Throwable ignored) {}
    }

    //#if MC >= 26.1
    //$$ @Inject(method = "submitArmWithItem", at = @At("RETURN"), require = 0)
    //#else
    @Inject(method = "renderArmWithItem", at = @At("RETURN"), require = 0)
    //#endif
    //#if MC >= 26.3
    //$$ private void xletxzx$vmTail(net.minecraft.client.renderer.state.level.PlayerRenderState pl, net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState hs, float pt,
    //#else
    private void xletxzx$vmTail(AbstractClientPlayer pl, float pt,
    //#endif
                                float pitch, InteractionHand hand, float swing, ItemStack st,
                                float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
