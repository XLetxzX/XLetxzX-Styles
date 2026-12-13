//#file MC < 1.21.6
package de.xletxzx.visuals.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft 1.21.4: the custom crosshair takes the place of Minecraft's own (newer versions use the Fabric HUD API). */
@Mixin(Gui.class)
public abstract class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$crosshair(GuiGraphics g, net.minecraft.client.DeltaTracker dt, CallbackInfo ci) {
        try { if (de.xletxzx.visuals.Crosshair.replace(g)) ci.cancel(); } catch (Throwable ignored) {}
    }
}