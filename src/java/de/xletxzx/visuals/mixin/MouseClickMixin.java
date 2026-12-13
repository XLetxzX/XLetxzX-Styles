//#file MC >= 26.3
package de.xletxzx.visuals.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** CPS: every press of a mouse button is counted before Minecraft gets it (older versions: XLetxzXVisuals.hookClicks). */
@Mixin(MouseHandler.class)
public abstract class MouseClickMixin {
    @Inject(method = "onButton", at = @At("HEAD"), require = 0)
    private void xletxzx$click(long window, MouseButtonInfo b, int action, CallbackInfo ci) {
        if (action == 1 && (b.button() == 1 || b.button() == 3)) de.xletxzx.visuals.XLetxzXVisuals.clicked(b.button() == 1);
    }
}
