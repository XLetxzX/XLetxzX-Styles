package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.AnimKeep;
import de.xletxzx.visuals.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** FPS boost: freeze animated textures (water, lava, fire ...) so they are not re-uploaded every tick. Textures picked in TXT keep moving. */
//#if MC >= 1.21.9
@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$AnimationState")
//#else
//$$ @Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$Ticker")
//#endif
public abstract class AnimMixin implements AnimKeep {
    @Unique private boolean xletxzx$keep;
    @Override public void xletxzx$keep(boolean keep) { xletxzx$keep = keep; }

    //#if MC >= 1.21.9
    @Shadow private boolean isDirty;
    //#endif

    //#if MC >= 1.21.9
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    //#else
    //$$ @Inject(method = "tickAndUpload", at = @At("HEAD"), cancellable = true)
    //#endif
    private void xletxzx$tick(CallbackInfo ci) {
        if (xletxzx$keep || !Config.get().perf.noAnim) return;
        //#if MC >= 1.21.9
        isDirty = false;   // else the same picture is drawn into the atlas again every tick
        //#endif
        ci.cancel();
    }
}
