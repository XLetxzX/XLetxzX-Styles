//#file MC >= 26.1
package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.GlowHands;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Glow Hands (Minecraft 26.x): after the hands were drawn their outline shapes are drawn, too (Minecraft leaves them out). */
@Mixin(FeatureRenderDispatcher.PreparedFrame.class)
public abstract class GlowHandFrameMixin {
    //#if MC >= 26.3
    //$$ // 26.3: everything is drawn inside a render pass, a second one can only start when that one is closed -
    //$$ // the frame of the hands is closed right after its pass
    //$$ @Inject(method = "close", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$done(CallbackInfo ci) {
    //$$     GlowHands.flush(() -> {
    //$$         try (com.mojang.renderpearl.api.commands.RenderPass pass = com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder().createRenderPass(
    //$$                 () -> "XLetxzX glow hands", GlowHands.target().getColorTextureView(), java.util.Optional.empty(), null, java.util.OptionalDouble.empty())) {
    //$$             com.mojang.blaze3d.systems.RenderSystem.bindDefaultUniforms(pass);
    //$$             ((FeatureRenderDispatcher.PreparedFrame) (Object) this).executeOutline(pass);
    //$$         }
    //$$     });
    //$$ }
    //#else
    @Inject(method = "executeAlwaysOnTop", at = @At("RETURN"), require = 0)
    private void xletxzx$done(CallbackInfo ci) {
        GlowHands.flush(() -> ((FeatureRenderDispatcher.PreparedFrame) (Object) this).executeOutline());
    }
    //#endif
}
