package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.xletxzx.visuals.Config;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Fire: lowers only the fire overlay of your own screen (world and enemy fire stay untouched). Also the fire and underwater opacity. */
@Mixin(ScreenEffectRenderer.class)
public abstract class FireMixin {
    //#if MC >= 26.1
    //$$ @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    //$$ private static void xletxzx$fireDown(PoseStack ps, net.minecraft.client.renderer.SubmitNodeCollector buf, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, CallbackInfo ci) {
    //#elif MC >= 1.21.11
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void xletxzx$fireDown(PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    //$$ private static void xletxzx$fireDown(PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, CallbackInfo ci) {
    //#endif
        Config.Tweaks t = Config.get().tweaks;
        // No fire in Ego: the fire overlay in first person is not drawn at all (you still burn, the world fire stays)
        if (t.noFireEgo) { ci.cancel(); return; }
        if (!t.lowFire) return;
        ps.pushPose();
        ps.translate(0.0, -t.fireDrop / 16.0, 0.0);
    }

    /** Opacity editor: fire overlay strength. */
    //#if MC >= 26.1
    //$$ @ModifyConstant(method = {"submitFire", "lambda$submitFire$0"}, constant = @Constant(floatValue = 0.9f), require = 0)
    //#else
    @ModifyConstant(method = "renderFire", constant = @Constant(floatValue = 0.9f), require = 0)
    //#endif
    private static float xletxzx$fireAlpha(float v) {
        return v * Config.get().opac.fire / 100f;
    }

    /** Opacity editor: dark overlay while your head is under water. */
    //#if MC >= 26.1
    //$$ @ModifyConstant(method = {"submitWater", "lambda$submitWater$0"}, constant = @Constant(floatValue = 0.1f), require = 0)
    //#else
    @ModifyConstant(method = "renderWater", constant = @Constant(floatValue = 0.1f), require = 0)
    //#endif
    private static float xletxzx$waterAlpha(float v) {
        return v * Config.get().opac.under / 100f;
    }

    //#if MC >= 26.1
    //$$ @Inject(method = "submitFire", at = @At("RETURN"))
    //$$ private static void xletxzx$fireUp(PoseStack ps, net.minecraft.client.renderer.SubmitNodeCollector buf, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, CallbackInfo ci) {
    //#elif MC >= 1.21.11
    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void xletxzx$fireUp(PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "renderFire", at = @At("RETURN"))
    //$$ private static void xletxzx$fireUp(PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, CallbackInfo ci) {
    //#endif
        if (Config.get().tweaks.lowFire && !Config.get().tweaks.noFireEgo) ps.popPose();
    }
}
