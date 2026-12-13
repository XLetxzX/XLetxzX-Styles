package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.xletxzx.visuals.Config;
import de.xletxzx.visuals.ThirdItem;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CPvP: small held items (first person). The size is only remembered here; LayerScaleMixin applies it around the
 * middle of the item, so the item stays exactly where it is and only gets bigger or smaller.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class HandScaleMixin {
    //#if MC >= 26.3
    //$$ // 26.3 has no renderItem any more: the arm with its item is drawn in one go
    //$$ @Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$head(net.minecraft.client.renderer.state.level.PlayerRenderState pl, net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState hs, float pt, float pitch,
    //$$                           net.minecraft.world.InteractionHand hand, float swing, ItemStack st, float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
    //$$     boolean rightMain = net.minecraft.client.Minecraft.getInstance().options.mainHand().get() == net.minecraft.world.entity.HumanoidArm.RIGHT;
    //$$     ItemDisplayContext ctx = (hand == net.minecraft.world.InteractionHand.MAIN_HAND) == rightMain ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
    //#elif MC >= 1.21.5
    @Inject(method = "renderItem", at = @At("HEAD"), require = 0)
    private void xletxzx$head(LivingEntity e, ItemStack st, ItemDisplayContext ctx, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderItem", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$head(LivingEntity e, ItemStack st, ItemDisplayContext ctx, boolean left, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
    //#endif
        ThirdItem.alpha = ThirdItem.alphaOf(st);
        Config.Cpvp c = Config.get().cpvp;
        float s = 1f;
        if (c.smallHand) s = c.handScale / 100f;
        if (c.itemSizes != null && !c.itemSizes.isEmpty() && st != null) {
            Integer v = c.itemSizes.get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath());
            if (v != null) s = v / 100f;
        }
        ThirdItem.first = s;
        ThirdItem.ctx = ctx;
        ThirdItem.shield = ThirdItem.isShield(st);
        ThirdItem.item = st;
    }

    //#if MC >= 26.3
    //$$ @Inject(method = "submitArmWithItem", at = @At("RETURN"), require = 0)
    //$$ private void xletxzx$tail(CallbackInfo ci) {
    //#elif MC >= 1.21.5
    @Inject(method = "renderItem", at = @At("RETURN"), require = 0)
    private void xletxzx$tail(LivingEntity e, ItemStack st, ItemDisplayContext ctx, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderItem", at = @At("RETURN"), require = 0)
    //$$ private void xletxzx$tail(LivingEntity e, ItemStack st, ItemDisplayContext ctx, boolean left, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
    //#endif
        ThirdItem.first = 1f;
        ThirdItem.ctx = null;
        ThirdItem.shield = false;
        ThirdItem.item = null;
        ThirdItem.alpha = 100;
    }
}
