package de.xletxzx.visuals.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.xletxzx.visuals.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Extras > Fullbright: the light map uses a very high brightness instead of your Brightness setting, so caves and
 * nights are bright. No Night Vision effect is given (no potion icon, no blue sky, no flashing).
 * (No @Redirect: with MixinExtras 0.5.4 - Modrinth / plain Fabric - a @Redirect here crashed the game start.)
 */
//#if MC >= 26.1
//$$ @Mixin(net.minecraft.client.renderer.LightmapRenderStateExtractor.class)
//#else
@Mixin(net.minecraft.client.renderer.LightTexture.class)
//#endif
public abstract class LightMixin {
    // the gamma (Brightness) option read while the light map is made
    //#if MC >= 26.1
    //$$ @ModifyExpressionValue(method = "extract",
    //$$     at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 1),
    //#elif MC >= 1.21.11
    @ModifyExpressionValue(method = "updateLightTexture",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 2),
    //#else
    //$$ @ModifyExpressionValue(method = "updateLightTexture",
    //$$     at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 1),
    //#endif
        require = 0)
    private Object xletxzx$gamma(Object v) {
        try {
            Config.Light l = Config.get().light;
            if (l != null && l.fullbright) {
                double base = v instanceof Double d ? d : 1.0;
                double full = 15.0 * Math.max(10, Math.min(100, l.brightness)) / 100.0;
                return Math.max(base, full);
            }
        } catch (Throwable ignored) {}
        return v;
    }
}
