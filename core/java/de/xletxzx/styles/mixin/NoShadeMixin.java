package de.xletxzx.styles.mixin;

import de.xletxzx.styles.Config;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Extras > Simply No Shading: every side of a block is equally bright (no darker sides / bottoms). */
@Mixin(ClientLevel.class)
public abstract class NoShadeMixin {
    @Inject(method = "method_24852", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$noShade(Direction dir, boolean shade, CallbackInfoReturnable<Float> cir) {
        try {
            Config.Light l = Config.get().light;
            if (l != null && l.noShade) cir.setReturnValue(1.0f);
        } catch (Throwable ignored) {}
    }
}
