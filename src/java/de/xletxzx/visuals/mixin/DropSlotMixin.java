package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.DropTweaks;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Drop Tweaks: picked items cannot be dropped out of the hotbar slots of an open inventory. */
@Mixin(MultiPlayerGameMode.class)
public abstract class DropSlotMixin {
    //#if MC >= 26.1
    //$$ @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true, require = 0)
    //$$ private void xletxzx$dropClick(int menu, int slot, int button, net.minecraft.world.inventory.ContainerInput type, Player player, CallbackInfo ci) {
    //$$     if (DropTweaks.lockedClick(player, slot, type == net.minecraft.world.inventory.ContainerInput.THROW, type == net.minecraft.world.inventory.ContainerInput.PICKUP)) ci.cancel();
    //$$ }
    //#else
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true, require = 0)
    private void xletxzx$dropClick(int menu, int slot, int button, net.minecraft.world.inventory.ClickType type, Player player, CallbackInfo ci) {
        if (DropTweaks.lockedClick(player, slot, type == net.minecraft.world.inventory.ClickType.THROW, type == net.minecraft.world.inventory.ClickType.PICKUP)) ci.cancel();
    }
    //#endif
}
