package de.xletxzx.visuals.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * First person: a sword (or any other non-shield item that "blocks") stays in its normal place while right click
 * is held. Minecraft would turn it into the old block pose, which together with the View Model looked broken.
 * Shields still go up as normal.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class SwordUseMixin {
    //#if MC >= 26.1
    //$$ @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE",
    //#else
    @ModifyExpressionValue(method = "renderArmWithItem", at = @At(value = "INVOKE",
    //#endif
        target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"), require = 0)
    private ItemUseAnimation xletxzx$noSwordBlock(ItemUseAnimation an) {
        return an == ItemUseAnimation.BLOCK ? xletxzx$shieldOrNone() : an;
    }

    private static ItemUseAnimation xletxzx$shieldOrNone() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null && mc.player.getUseItem().is(net.minecraft.world.item.Items.SHIELD)) return ItemUseAnimation.BLOCK;
        return ItemUseAnimation.NONE;
    }
}
