package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.ThirdItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Item sizes in the hands of players seen from outside (third person, other players). */
@Mixin(ItemInHandLayer.class)
public abstract class ThirdItemMixin {
    //#if MC >= 1.21.9
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
    private void xletxzx$head(ArmedEntityRenderState s, ItemStackRenderState r, ItemStack st, HumanoidArm a, PoseStack p, SubmitNodeCollector n, int l, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderArmWithItem", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$head(ArmedEntityRenderState s, ItemStackRenderState r, HumanoidArm a, PoseStack p, SubmitNodeCollector n, int l, CallbackInfo ci) {
    //$$     ItemStack st = stackOf(s, a);
    //#endif
        boolean me = false;
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            me = mc.player != null && s instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState av && av.id == mc.player.getId();
        } catch (Throwable ignored) {}
        ThirdItem.self = me;
        ThirdItem.ctx = a == HumanoidArm.LEFT ? net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND : net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        ThirdItem.scale = ThirdItem.of(st, me);   // "Me in F5" sizes for you, "Other players" sizes for everyone else
        ThirdItem.alpha = ThirdItem.alphaOf(st);
    }

    //#if MC >= 1.21.9
    @Inject(method = "submitArmWithItem", at = @At("RETURN"), require = 0)
    private void xletxzx$tail(ArmedEntityRenderState s, ItemStackRenderState r, ItemStack st, HumanoidArm a, PoseStack p, SubmitNodeCollector n, int l, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderArmWithItem", at = @At("RETURN"), require = 0)
    //$$ private void xletxzx$tail(ArmedEntityRenderState s, ItemStackRenderState r, HumanoidArm a, PoseStack p, SubmitNodeCollector n, int l, CallbackInfo ci) {
    //#endif
        ThirdItem.scale = 1f;
        ThirdItem.alpha = 100;
        ThirdItem.self = false;
        ThirdItem.ctx = null;
    }

    //#if MC < 1.21.9
    //$$ /** Before 1.21.9 the item stack is not handed over: take it from the player (other entities: none). */
    //$$ private static ItemStack stackOf(ArmedEntityRenderState s, HumanoidArm a) {
    //$$     try {
    //$$         net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
    //$$         if (mc.level != null && s instanceof net.minecraft.client.renderer.entity.state.PlayerRenderState ps
    //$$                 && mc.level.getEntity(ps.id) instanceof net.minecraft.world.entity.LivingEntity le)
    //$$             return a == le.getMainArm() ? le.getMainHandItem() : le.getOffhandItem();
    //$$     } catch (Throwable ignored) {}
    //$$     return ItemStack.EMPTY;
    //$$ }
    //#endif
}