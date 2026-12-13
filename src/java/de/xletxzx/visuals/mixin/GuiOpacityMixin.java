package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Opacity editor: pumpkin overlay and hotbar. */
@Mixin(Gui.class)
public abstract class GuiOpacityMixin {
    private static boolean xletxzx$pumpkin;

    @Inject(method = "renderTextureOverlay", at = @At("HEAD"), require = 0)
    private void xletxzx$noteOverlay(GuiGraphics g, Identifier id, float a, CallbackInfo ci) {
        xletxzx$pumpkin = id != null && id.getPath().contains("pumpkinblur");
    }

    @ModifyVariable(method = "renderTextureOverlay", at = @At("HEAD"), argsOnly = true, require = 0)
    private float xletxzx$overlayAlpha(float a) {
        return xletxzx$pumpkin ? a * Config.get().opac.pumpkin / 100f : a;
    }

    // (no @Redirect: with MixinExtras 0.5.4 - Modrinth / plain Fabric - @Redirects crashed the game start)
    //#if MC >= 1.21.6
    @WrapOperation(method = "renderItemHotbar", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"), require = 0)
    private void xletxzx$hotbar(GuiGraphics g, com.mojang.blaze3d.pipeline.RenderPipeline p, Identifier id, int x, int y, int w, int h, Operation<Void> original) {
    //#else
    //$$ @WrapOperation(method = "renderItemHotbar", at = @At(value = "INVOKE",
    //$$     target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V"), require = 0)
    //$$ private void xletxzx$hotbar(GuiGraphics g, java.util.function.Function<Identifier, net.minecraft.client.renderer.RenderType> p, Identifier id, int x, int y, int w, int h, Operation<Void> original) {
    //#endif
        int o = Config.get().opac.hotbar;
        if (o >= 100) original.call(g, p, id, x, y, w, h);
        else if (o > 0) g.blitSprite(p, id, x, y, w, h, ((int) (o * 2.55f) << 24) | 0xFFFFFF);
    }
}
