package de.xletxzx.styles.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.xletxzx.styles.Config;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Extras > Fullbright: the light map uses a very high brightness instead of your Brightness setting, so caves and
 * nights are bright. No Night Vision effect is given (no potion icon, no blue sky, no flashing).
 * (No @Redirect: with MixinExtras 0.5.4 - Modrinth / plain Fabric - a @Redirect here crashed the game start.)
 */
@Mixin(LightTexture.class)
public abstract class LightMixin {
    @ModifyExpressionValue(method = "method_3313",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/class_7172;method_41753()Ljava/lang/Object;", ordinal = 2),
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
