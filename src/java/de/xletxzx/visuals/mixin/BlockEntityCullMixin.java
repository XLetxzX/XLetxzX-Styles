package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Engine boost: chests, signs, banners, heads, beds ... further away than the set distance are not drawn. */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityCullMixin {
    //#if MC >= 1.21.9
    @Shadow private Vec3 cameraPos;

    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    //#if MC >= 26.1
    //$$ private <E extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void xletxzx$cull(E be, float partial, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay, boolean b, CallbackInfoReturnable<S> cir) {
    //#else
    private <E extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void xletxzx$cull(E be, float partial, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay, CallbackInfoReturnable<S> cir) {
    //#endif
        Config.Perf p = Config.get().perf;
        if (!p.beCull || cameraPos == null) return;
        double d = p.beDist;
        if (be.getBlockPos().distToCenterSqr(cameraPos) > d * d) cir.setReturnValue(null);
    }
    //#else
    //$$ @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    //$$ private <E extends BlockEntity> void xletxzx$cull(E be, float partial, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
    //$$     Config.Perf p = Config.get().perf;
    //$$     if (!p.beCull) return;
    //$$     Vec3 cam = de.xletxzx.visuals.V.camPos(net.minecraft.client.Minecraft.getInstance());
    //$$     double d = p.beDist;
    //$$     if (be.getBlockPos().distToCenterSqr(cam) > d * d) ci.cancel();
    //$$ }
    //#endif
}
