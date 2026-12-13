package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.menu.MenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Strength of the blur behind the XLetxzX menu (Settings > Colours & background). Minecraft's own setting stays as it is. */
@Mixin(Options.class)
public abstract class MenuBlurMixin {
    @Inject(method = "getMenuBackgroundBlurriness", at = @At("RETURN"), cancellable = true, require = 0)
    private void xletxzx$menuBlur(CallbackInfoReturnable<Integer> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || !(de.xletxzx.visuals.V.screen(mc) instanceof MenuScreen)) return;
        int b = de.xletxzx.visuals.menu.Config.get().bgBlur;
        if (b > 0) cir.setReturnValue(b);
    }
}
