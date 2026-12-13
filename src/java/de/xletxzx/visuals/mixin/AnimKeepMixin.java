package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.AnimKeep;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marks the animations of the textures picked in TXT, so AnimMixin does not freeze them. */
@Mixin(SpriteContents.class)
public abstract class AnimKeepMixin {
    //#if MC >= 1.21.9
    @Inject(method = "createAnimationState", at = @At("RETURN"), require = 0)
    //#else
    //$$ @Inject(method = "createTicker", at = @At("RETURN"), require = 0)
    //#endif
    private void xletxzx$mark(CallbackInfoReturnable<?> cir) {
        if (cir.getReturnValue() instanceof AnimKeep k) k.xletxzx$keep(AnimKeep.picked(((SpriteContents) (Object) this).name()));
    }
}
