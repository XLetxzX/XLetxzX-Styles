package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Scoreboard;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Own scoreboard on: the scoreboard of the server is not drawn any more (the own one is drawn instead). */
@Mixin(Gui.class)
public abstract class SidebarMixin {
    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void xletxzx$hide(GuiGraphics g, Objective objective, CallbackInfo ci) {
        if (Scoreboard.replacing()) ci.cancel();
    }
}
