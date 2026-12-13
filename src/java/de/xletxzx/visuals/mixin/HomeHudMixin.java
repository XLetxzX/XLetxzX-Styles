package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.menu.MenuScreen;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The HUD (hotbar, scoreboard, mod HUD) is hidden while the start page of the menu is open - it comes back by itself. */
//#if MC < 26.1
@Mixin(Gui.class)
public abstract class HomeHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$homeHud(net.minecraft.client.gui.GuiGraphics g, net.minecraft.client.DeltaTracker d, CallbackInfo ci) {
        if (MenuScreen.homeOpen()) ci.cancel();
    }
}
//#endif
