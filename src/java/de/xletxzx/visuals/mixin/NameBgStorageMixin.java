//#file MC >= 1.21.9
package de.xletxzx.visuals.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.xletxzx.visuals.Config;
import de.xletxzx.visuals.NameBgState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Names: no dark box behind the name tag (your own, or every one).
 * (No @Redirect: with MixinExtras 0.5.4 - Modrinth / plain Fabric - @Redirects crashed the game start.)
 */
@Mixin(targets = "net.minecraft.client.renderer.feature.NameTagFeatureRenderer$Storage")
public abstract class NameBgStorageMixin {
    @ModifyExpressionValue(method = "add", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getBackgroundOpacity(F)F"))
    private float xletxzx$bg(float original) {
        if (NameBgState.noBg || Config.get().names.noBgAll) return 0f;
        return original;
    }
}
