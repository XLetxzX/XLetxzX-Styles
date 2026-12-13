package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.DurabilityGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Durability Guard: no mining, attacking or using with a chosen item that is almost broken. */
@Mixin(MultiPlayerGameMode.class)
public abstract class DurabilityMixin {
    @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void xletxzx$start(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
        if (DurabilityGuard.mainBlocked(Minecraft.getInstance().player)) cir.setReturnValue(false);
    }

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void xletxzx$cont(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
        if (DurabilityGuard.mainBlocked(Minecraft.getInstance().player)) cir.setReturnValue(false);
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void xletxzx$attack(Player player, Entity target, CallbackInfo ci) {
        if (DurabilityGuard.mainBlocked(player)) ci.cancel();
    }

    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void xletxzx$use(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (DurabilityGuard.blocked(player, hand)) cir.setReturnValue(InteractionResult.FAIL);
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void xletxzx$useOn(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (DurabilityGuard.blocked(player, hand)) cir.setReturnValue(InteractionResult.FAIL);
    }
}
