package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.ShieldFx;
import de.xletxzx.visuals.ThirdItem;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import de.xletxzx.visuals.Config;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Tints the held shield by its state and applies the Opacity Editor opacity. */
@Mixin(targets = "net.minecraft.client.renderer.special.ShieldSpecialRenderer")
public abstract class ShieldMixin {
    private static int xletxzx$logs;

    /** Small shield: scales the shield model itself (works in hand and from outside). */
    //#if MC >= 26.1
    //$$ @Inject(method = "submit", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$smallHead(DataComponentMap m, PoseStack p, SubmitNodeCollector n, int l, int o, boolean f, int out, CallbackInfo ci) {
    //$$     ItemDisplayContext c = ThirdItem.ctx;
    //#elif MC >= 1.21.9
    @Inject(method = "submit", at = @At("HEAD"), require = 0)
    private void xletxzx$smallHead(DataComponentMap m, ItemDisplayContext c, PoseStack p, SubmitNodeCollector n, int l, int o, boolean f, int out, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "render(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$smallHead(DataComponentMap m, ItemDisplayContext c, PoseStack p, SubmitNodeCollector n, int l, int o, boolean f, CallbackInfo ci) {
    //#endif
        p.pushPose();
        try {
            Config.Tweaks t = Config.get().tweaks;
            // CPvP > Shield: own look for the hand, other players and yourself in F5
            int view = -1;
            if (c == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || c == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) view = 0;
            else if (c == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || c == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) view = ThirdItem.self ? 2 : 1;
            if (view >= 0) {
                Config.ShieldView v = Config.get().cpvp.shieldViews[view];
                if (v != null && v.on) {
                    boolean left = c == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || c == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                    p.translate((left ? -v.x : v.x) / 16f, v.y / 16f, -v.z / 16f);
                    if (v.tilt != 0) p.mulPose(com.mojang.math.Axis.XP.rotationDegrees(v.tilt));
                    float s = v.size / 100f;
                    if (s != 1f) p.scale(s, s, s);
                }
            }
            if (t.smallShield && view == 0) {
                float s = t.shieldScale / 100f;
                p.scale(s, s, s);
            }
        } catch (Throwable ignored) {
        }
    }

    //#if MC >= 26.1
    //$$ @Inject(method = "submit", at = @At("RETURN"), require = 0)
    //$$ private void xletxzx$smallTail(DataComponentMap m, PoseStack p, SubmitNodeCollector n, int l, int o, boolean f, int out, CallbackInfo ci) {
    //$$     ItemDisplayContext c = ThirdItem.ctx;
    //#elif MC >= 1.21.9
    @Inject(method = "submit", at = @At("RETURN"), require = 0)
    private void xletxzx$smallTail(DataComponentMap m, ItemDisplayContext c, PoseStack p, SubmitNodeCollector n, int l, int o, boolean f, int out, CallbackInfo ci) {
    //#else
    //$$ @Inject(method = "render(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V", at = @At("RETURN"), require = 0)
    //$$ private void xletxzx$smallTail(DataComponentMap m, ItemDisplayContext c, PoseStack p, SubmitNodeCollector n, int l, int o, boolean f, CallbackInfo ci) {
    //#endif
        p.popPose();
    }

    //#if MC >= 26.1
    //$$ // shield colour (26.x: the whole shield model is handed over, opacity does not work there)
    //#if MC >= 26.3
    //$$ @org.spongepowered.asm.mixin.injection.ModifyArg(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;IIILnet/minecraft/client/resources/model/sprite/SpriteId;Lnet/minecraft/client/resources/model/sprite/SpriteGetter;I)V"), index = 5, require = 0)
    //$$ private int xletxzx$tint(int tint) { try { return ShieldFx.tint(tint); } catch (Throwable t) { return tint; } }
    //$$ @org.spongepowered.asm.mixin.injection.ModifyArg(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"), index = 6, require = 0)
    //$$ private int xletxzx$tint2(int tint) { try { return ShieldFx.tint(tint); } catch (Throwable t) { return tint; } }
    //#else
    //$$ @org.spongepowered.asm.mixin.injection.ModifyArg(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;IIILnet/minecraft/client/resources/model/sprite/SpriteId;Lnet/minecraft/client/resources/model/sprite/SpriteGetter;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"), index = 5, require = 0)
    //$$ private int xletxzx$tint(int tint) { try { return ShieldFx.tint(tint); } catch (Throwable t) { return tint; } }
    //#endif
    //#elif MC >= 1.21.9
    // shield colour / opacity (1.21.9+: the model part is handed over as a submit node)
    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "submit",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ZZILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;I)V"),
        require = 0)
    private void xletxzx$shield(SubmitNodeCollector nodes, net.minecraft.client.model.geom.ModelPart part, PoseStack pose, net.minecraft.client.renderer.rendertype.RenderType type,
                                int light, int overlay, TextureAtlasSprite sprite, boolean sheeted, boolean foil, int tint,
                                net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling, int outline,
                                com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original) {
        int col = tint;
        net.minecraft.client.renderer.rendertype.RenderType rt = type;
        boolean last = false;
        try {
            col = ShieldFx.tint(tint);
            int al = ThirdItem.alpha;
            if (al < 100 && sprite != null) {
                int a = Math.max(0, Math.min(255, al * 255 / 100));
                col = (a << 24) | (col & 0xFFFFFF);
                last = ThirdItem.outside();
                rt = last ? RenderTypes.entityNoOutline(sprite.atlasLocation()) : RenderTypes.entityTranslucent(sprite.atlasLocation());
                if (xletxzx$logs++ < 3) System.out.println("[XLetxzX] shield opacity applied, alpha=" + al);
            }
        } catch (Throwable ex) {
            col = tint; rt = type; last = false;
            if (xletxzx$logs++ < 3) System.out.println("[XLetxzX] shield opacity error: " + ex);
        }
        // a see-through shield of a player: after everybody's body and armour, and it never hides what is behind it
        if (last) nodes.order(ThirdItem.LAST).submitModelPart(part, pose, rt, light, overlay, sprite, sheeted, false, col, crumbling, 0);   // no outline: entityNoOutline would crash
        else original.call(nodes, part, pose, rt, light, overlay, sprite, sheeted, foil, col, crumbling, outline);
    }
    //#endif
}
