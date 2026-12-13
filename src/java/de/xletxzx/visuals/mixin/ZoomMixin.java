package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Zoom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zoom: changes the field of view of the world (not of the hand) in every frame, see {@link Zoom}. */
//#if MC >= 26.1
//$$ @Mixin(net.minecraft.client.Camera.class)
//#else
@Mixin(net.minecraft.client.renderer.GameRenderer.class)
//#endif
public abstract class ZoomMixin {
    //#if MC >= 26.1
    //$$ @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true, require = 0)
    //$$ private void xletxzx$zoom(float partial, CallbackInfoReturnable<Float> cir) {
    //#else
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void xletxzx$zoom(net.minecraft.client.Camera camera, float partial, boolean world, CallbackInfoReturnable<Float> cir) {
        if (!world) return;
    //#endif
        float f = Zoom.factor();
        if (f != 1f) cir.setReturnValue(cir.getReturnValue() * f);
    }
}