package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Engine boost: armour, held items, capes ... of far mobs and players are not drawn (the body still is). */
@Mixin(LivingEntityRenderer.class)
public abstract class LayerLodMixin {
    @Inject(method = "shouldRenderLayers", at = @At("HEAD"), cancellable = true)
    private void xletxzx$lod(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
        Config.Perf p = Config.get().perf;
        if (!p.layerLod) return;
        double d = p.layerDist;
        if (state.distanceToCameraSq > d * d) cir.setReturnValue(false);
    }
}
