package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Zoom;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zoom: the mouse wheel zooms while the zoom key is held, the hotbar does not move then. */
@Mixin(MouseHandler.class)
public abstract class ZoomScrollMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$scroll(long window, double dx, double dy, CallbackInfo ci) {
        if (Zoom.scroll(dy)) ci.cancel();
    }
}