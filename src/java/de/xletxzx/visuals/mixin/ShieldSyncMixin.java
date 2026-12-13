package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.ShieldSync;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shield Fixes: the shown "is blocking" state of other players (only while their render state is filled). */
@Mixin(LivingEntity.class)
public abstract class ShieldSyncMixin {
    @Inject(method = "isUsingItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$using(CallbackInfoReturnable<Boolean> cir) {
        if (!ShieldSync.rendering) return;
        try { Boolean b = ShieldSync.isUsing((LivingEntity) (Object) this); if (b != null) cir.setReturnValue(b); } catch (Throwable ignored) {}
    }

    @Inject(method = "getUseItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$useItem(CallbackInfoReturnable<ItemStack> cir) {
        if (!ShieldSync.rendering) return;
        try { ItemStack s = ShieldSync.useItem((LivingEntity) (Object) this); if (s != null) cir.setReturnValue(s); } catch (Throwable ignored) {}
    }

    @Inject(method = "getUsedItemHand", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$hand(CallbackInfoReturnable<InteractionHand> cir) {
        if (!ShieldSync.rendering) return;
        try { InteractionHand h = ShieldSync.hand((LivingEntity) (Object) this); if (h != null) cir.setReturnValue(h); } catch (Throwable ignored) {}
    }

    @Inject(method = "getTicksUsingItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$ticks(CallbackInfoReturnable<Integer> cir) {
        if (!ShieldSync.rendering) return;
        try { Integer t = ShieldSync.ticks((LivingEntity) (Object) this); if (t != null) cir.setReturnValue(t); } catch (Throwable ignored) {}
    }
}
