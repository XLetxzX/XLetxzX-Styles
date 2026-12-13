package de.xletxzx.visuals.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Animations: after Minecraft posed a player model, the pose is changed (eat, ladder, boat, horse, map, lantern). */
@Mixin(HumanoidModel.class)
public abstract class NeaMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void xletxzx$nea(HumanoidRenderState state, CallbackInfo ci) {
        try { de.xletxzx.visuals.Nea.apply((HumanoidModel<?>) (Object) this, state); } catch (Throwable t) { de.xletxzx.visuals.Nea.error(t); }
    }
}
