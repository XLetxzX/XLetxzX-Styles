//#file MC < 26.1
package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import de.xletxzx.visuals.NameBgState;
import de.xletxzx.visuals.SelfArmor;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Names: remembers while YOUR name tag is being handed over, so its dark background can be left out. */
@Mixin(EntityRenderer.class)
public abstract class NameBgMixin {
    //#if MC >= 1.21.9
    @Inject(method = "submitNameTag", at = @At("HEAD"))
    private void xletxzx$start(EntityRenderState state, PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector c, net.minecraft.client.renderer.state.CameraRenderState cam, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderNameTag", at = @At("HEAD"))
    //$$ private void xletxzx$start(EntityRenderState state, net.minecraft.network.chat.Component name, PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buf, int light, CallbackInfo ci) {
    //#endif
        Config.Names n = Config.get().names;
        NameBgState.noBg = n.noBgAll || (n.noBg && SelfArmor.isMine(state));
    }

    //#if MC >= 1.21.9
    @Inject(method = "submitNameTag", at = @At("RETURN"))
    private void xletxzx$end(EntityRenderState state, PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector c, net.minecraft.client.renderer.state.CameraRenderState cam, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderNameTag", at = @At("RETURN"))
    //$$ private void xletxzx$end(EntityRenderState state, net.minecraft.network.chat.Component name, PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buf, int light, CallbackInfo ci) {
    //#endif
        NameBgState.noBg = false;
    }

    //#if MC < 1.21.9
    //$$ // before 1.21.9 the background is drawn right inside renderNameTag
    //$$ @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "renderNameTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getBackgroundOpacity(F)F"), require = 0)
    //$$ private float xletxzx$bg(float v) { return NameBgState.noBg ? 0f : v; }
    //#endif
}
