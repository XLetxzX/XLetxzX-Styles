//#file MC >= 1.21.11 && MC < 26.1
package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Glow Hands (fast way): where on the screen the item shapes are, read while they are drawn. Changes nothing. */
@Mixin(RenderType.class)
public abstract class GlowHandMeshMixin {
    @Inject(method = "draw", at = @At("HEAD"), require = 0)
    private void xletxzx$where(MeshData mesh, CallbackInfo ci) {
        if (!de.xletxzx.visuals.GlowHands.capturing()) return;
        RenderType me = (RenderType) (Object) this;
        if (me.isOutline()) de.xletxzx.visuals.GlowHands.capture(mesh, me.format());
    }
}
