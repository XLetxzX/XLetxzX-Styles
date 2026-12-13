package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Zoom;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zoom > Spyglass "Override": Minecraft's own spyglass zoom is left out, the zoom of the mod takes its place. */
@Mixin(AbstractClientPlayer.class)
public abstract class ZoomSpyglassMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true, require = 0)
    private void xletxzx$spyglass(boolean firstPerson, float effects, CallbackInfoReturnable<Float> cir) {
        if (firstPerson && Zoom.ownSpyglass(this)) cir.setReturnValue(1f);
    }
}