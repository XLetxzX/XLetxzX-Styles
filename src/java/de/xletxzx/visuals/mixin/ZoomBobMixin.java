package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.xletxzx.visuals.Zoom;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zoom: less view bobbing the more you zoom (the bobbing is mixed with the picture without it). */
@Mixin(GameRenderer.class)
public abstract class ZoomBobMixin {
    @Unique private final Matrix4f xletxzx$still = new Matrix4f();

    @Inject(method = "bobView", at = @At("HEAD"), require = 0)
    //#if MC >= 26.1
    //$$ private void xletxzx$before(net.minecraft.client.renderer.state.CameraRenderState cam, PoseStack pose, CallbackInfo ci) {
    //#else
    private void xletxzx$before(PoseStack pose, float partial, CallbackInfo ci) {
    //#endif
        xletxzx$still.set(pose.last().pose());
    }

    @Inject(method = "bobView", at = @At("RETURN"), require = 0)
    //#if MC >= 26.1
    //$$ private void xletxzx$after(net.minecraft.client.renderer.state.CameraRenderState cam, PoseStack pose, CallbackInfo ci) {
    //#else
    private void xletxzx$after(PoseStack pose, float partial, CallbackInfo ci) {
    //#endif
        float left = Zoom.bob();
        if (left < 1f) {
            Matrix4f now = new Matrix4f(pose.last().pose());
            pose.last().pose().set(xletxzx$still).lerp(now, left);
        }
    }
}