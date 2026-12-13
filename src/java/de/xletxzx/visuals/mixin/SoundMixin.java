package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Cpvp;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** CPvP: optionally mutes totem and explosion sounds. */
@Mixin(SoundEngine.class)
public abstract class SoundMixin {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true, require = 0)
    //#if MC >= 1.21.5
    private void xletxzx$mute(SoundInstance s, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
    //#else
    //$$ private void xletxzx$mute(SoundInstance s, org.spongepowered.asm.mixin.injection.callback.CallbackInfo cir) {
    //#endif
        try { de.xletxzx.visuals.ShieldSync.sound(s.getIdentifier().getPath(), s.getX(), s.getY(), s.getZ()); } catch (Throwable ignored) {}
        try {
            if (Cpvp.blockSound(s.getIdentifier().getPath(), s.getX(), s.getY(), s.getZ())) { stop(cir); return; }
        } catch (Throwable ignored) {}
        // Extras > Sounds: your own hit sounds and action sounds
        try {
            if (de.xletxzx.visuals.Sounds.replace(s)) stop(cir);
        } catch (Throwable ignored) {}
    }

    //#if MC >= 1.21.5
    private static void stop(CallbackInfoReturnable<SoundEngine.PlayResult> cir) { cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED); }
    //#else
    //$$ private static void stop(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) { ci.cancel(); }
    //#endif
}
