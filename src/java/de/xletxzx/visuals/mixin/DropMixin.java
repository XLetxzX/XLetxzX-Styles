package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.DropTweaks;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Drop Tweaks: the drop key does nothing while you hold a picked item. */
//#if MC >= 26.3
//$$ @Mixin(net.minecraft.client.multiplayer.MultiPlayerGameMode.class)
//#else
@Mixin(LocalPlayer.class)
//#endif
public abstract class DropMixin {
    //#if MC >= 26.3
    //$$ @Inject(method = "dropItem", at = @At("HEAD"), cancellable = true, require = 0)
    //$$ private void xletxzx$drop(LocalPlayer pl, boolean all, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
    //$$     if (DropTweaks.locked(pl.getMainHandItem())) ci.cancel();
    //$$ }
    //#else
    @Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$drop(boolean all, CallbackInfoReturnable<Boolean> cir) {
        if (DropTweaks.locked(((LocalPlayer) (Object) this).getMainHandItem())) cir.setReturnValue(false);
    }
    //#endif
}
