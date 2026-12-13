package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import de.xletxzx.visuals.XTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Whenever Minecraft opens its normal title screen, the clean XLetxzX Visual´s title screen is shown instead. */
//#if MC >= 26.1
//$$ @Mixin(net.minecraft.client.gui.Gui.class)
//#else
@Mixin(Minecraft.class)
//#endif
public abstract class TitleSwapMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true, require = 0)
    private Screen xletxzx$cleanTitle(Screen s) {
        try {
            if (s != null && s.getClass() == TitleScreen.class && Config.get().cleanTitle) return new XTitleScreen();
            // switched to Minecraft's own title screen in the settings: also when going back to the old one
            if (s != null && s.getClass() == XTitleScreen.class && !Config.get().cleanTitle) return new TitleScreen();
        } catch (Throwable t) { System.err.println("[XLetxzX] title screen: " + t); }
        return s;
    }
}
