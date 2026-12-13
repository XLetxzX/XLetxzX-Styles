package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Extras > Fullbright > Bright menus: the dark layer Minecraft puts over the world behind an inventory, chest or
 * any other menu is left out (or only as dark as the player wants).
 */
@Mixin(Screen.class)
public abstract class ScreenBgMixin {
    @Inject(method = "renderTransparentBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$brightMenus(GuiGraphics g, CallbackInfo ci) {
        Config.Light l = Config.get().light;
        if (l == null || !l.brightMenus) return;
        ci.cancel();
        int d = Math.max(0, Math.min(100, l.menuDark));
        if (d == 0) return;
        // the normal layer (0xC0101010 -> 0xD0101010), as dark as chosen
        int a1 = 0xC0 * d / 100, a2 = 0xD0 * d / 100;
        g.fillGradient(0, 0, g.guiWidth(), g.guiHeight(), (a1 << 24) | 0x101010, (a2 << 24) | 0x101010);
    }

    /** The dark menu texture that is drawn behind menus while you are in a world. */
    @Inject(method = "renderMenuBackground(Lnet/minecraft/client/gui/GuiGraphics;IIII)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$brightMenuTexture(GuiGraphics g, int x, int y, int w, int h, CallbackInfo ci) {
        Config.Light l = Config.get().light;
        if (l == null || !l.brightMenus || net.minecraft.client.Minecraft.getInstance().level == null) return;
        ci.cancel();
        int d = Math.max(0, Math.min(100, l.menuDark));
        if (d > 0) g.fill(x, y, x + w, y + h, ((0x80 * d / 100) << 24) | 0x101010);
    }
}
