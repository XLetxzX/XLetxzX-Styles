package de.xletxzx.styles.mixin;

import de.xletxzx.styles.Cosmetics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cosmetics pets: you can not hit them, aim at them or be pushed by them. */
@Mixin(LivingEntity.class)
public abstract class PetMixin {
    @Inject(method = "method_5863", at = @At("HEAD"), cancellable = true)
    private void xletxzx$noPick(CallbackInfoReturnable<Boolean> cir) {
        if (Cosmetics.isPet((Entity) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "method_5810", at = @At("HEAD"), cancellable = true)
    private void xletxzx$noPush(CallbackInfoReturnable<Boolean> cir) {
        if (Cosmetics.isPet((Entity) (Object) this)) cir.setReturnValue(false);
    }
}
