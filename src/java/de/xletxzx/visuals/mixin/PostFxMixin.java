//#file MC >= 26.3
package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.PostFx;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Motion Blur / Saturation (26.3): Minecraft has a list of effects for each frame now, ours is added at the end. */
@Mixin(GameRenderer.class)
public abstract class PostFxMixin {
    @Shadow @Final private GameRenderState gameRenderState;

    @Inject(method = "extract", at = @At("RETURN"), require = 0)
    private void xletxzx$effect(CallbackInfo ci) {
        if (PostFx.want != null && gameRenderState.shouldRenderLevel) gameRenderState.requestedPostEffects.add(PostFx.want);
    }
}
