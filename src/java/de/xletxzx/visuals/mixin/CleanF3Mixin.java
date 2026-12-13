package de.xletxzx.visuals.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Clean F3: the lines of the debug screen are drawn by CleanF3 instead of Minecraft (when it is on). */
@Mixin(DebugScreenOverlay.class)
public abstract class CleanF3Mixin {
    @Shadow @Final private Font font;

    //#if MC >= 26.3
    //$$ @Inject(method = "extractLines", at = @At("HEAD"), cancellable = true, require = 0)
    //$$ private void xletxzx$cleanF3(GuiGraphics g, List<String> lines, boolean left, int more, CallbackInfo ci) {
    //#else
    @Inject(method = "renderLines(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;Z)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$cleanF3(GuiGraphics g, List<String> lines, boolean left, CallbackInfo ci) {
    //#endif
        try { if (de.xletxzx.visuals.CleanF3.render(g, font, lines, left)) ci.cancel(); } catch (Throwable t) { /* fall back to Minecraft's own */ }
    }
}
