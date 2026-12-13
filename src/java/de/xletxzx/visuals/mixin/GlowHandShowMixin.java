package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.GlowHands;
import net.minecraft.client.renderer.LevelRenderer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Glow Hands: Minecraft puts its outline picture over the game here. */
@Mixin(LevelRenderer.class)
public abstract class GlowHandShowMixin {
    //#if MC >= 26.1
    //$$ @Shadow @Final private RenderTarget entityOutlineTarget;
    //#else
    @Shadow private RenderTarget entityOutlineTarget;
    //#endif

    //#if MC >= 26.3
    //$$ // 26.3: Minecraft shows the picture only in frames in which something of the world glows
    //$$ @Shadow private boolean currentFrameRendersEntityOutline;
    //$$ @Inject(method = "blitEntityOutline", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$finish(CallbackInfo ci) { if (GlowHands.finish()) currentFrameRendersEntityOutline = true; }
    //$$ @Inject(method = "blitEntityOutline", at = @At("RETURN"), require = 0)
    //$$ private void xletxzx$clean(CallbackInfo ci) { GlowHands.clean(); }
    //#else
    /** Minecraft gives this picture away only while it draws the world - the hands come later. */
    @Inject(method = "entityOutlineTarget", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$picture(CallbackInfoReturnable<RenderTarget> cir) {
        if (GlowHands.own()) cir.setReturnValue(entityOutlineTarget);
    }

    @Inject(method = "doEntityOutline", at = @At("HEAD"), require = 0)
    private void xletxzx$finish(CallbackInfo ci) { GlowHands.finish(); }

    @Inject(method = "doEntityOutline", at = @At("RETURN"), require = 0)
    private void xletxzx$clean(CallbackInfo ci) { GlowHands.clean(); }
    //#endif
}
