//#file MC >= 1.21.11 && MC < 26.1
package de.xletxzx.visuals.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.xletxzx.visuals.HudCache;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FPS: Minecraft draws every enchanted item of the hotbar and HUD again in every frame, only so that its shine moves.
 * Here the shine moves some times a second, in between the finished picture of the item is used.
 */
@Mixin(GuiRenderer.class)
public abstract class GuiGlintMixin {
    @Inject(method = "prepareItemElements", at = @At("HEAD"), require = 0)
    private void xletxzx$frame(CallbackInfo ci) { HudCache.glintFrame(); }

    @ModifyExpressionValue(method = "method_71055", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/item/TrackingItemStackRenderState;isAnimated()Z"), require = 0)
    private boolean xletxzx$moves(boolean animated) { return animated && HudCache.glint(); }
}
