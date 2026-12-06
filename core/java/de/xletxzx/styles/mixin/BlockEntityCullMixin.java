package de.xletxzx.styles.mixin;

import de.xletxzx.styles.Config;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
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
    @Shadow private Vec3 cameraPos;

    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity, S extends BlockEntityRenderState> void xletxzx$cull(E be, float partial, ModelFeatureRenderer.CrumblingOverlay overlay, CallbackInfoReturnable<S> cir) {
        Config.Perf p = Config.get().perf;
        if (!p.beCull || cameraPos == null) return;
        double d = p.beDist;
        if (be.getBlockPos().distToCenterSqr(cameraPos) > d * d) cir.setReturnValue(null);
    }
}
