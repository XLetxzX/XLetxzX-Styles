package de.xletxzx.styles.mixin;

import de.xletxzx.styles.Config;
import de.xletxzx.styles.NameBgState;
import de.xletxzx.styles.SelfArmor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Names: remembers while YOUR name tag is being handed over, so its dark background can be left out. */
@Mixin(EntityRenderer.class)
public abstract class NameBgMixin {
    @Inject(method = "submitNameTag", at = @At("HEAD"))
    private void xletxzx$start(EntityRenderState state, PoseStack pose, SubmitNodeCollector c, CameraRenderState cam, CallbackInfo ci) {
        Config.Names n = Config.get().names;
        NameBgState.noBg = n.noBgAll || (n.noBg && SelfArmor.isMine(state));
    }

    @Inject(method = "submitNameTag", at = @At("RETURN"))
    private void xletxzx$end(EntityRenderState state, PoseStack pose, SubmitNodeCollector c, CameraRenderState cam, CallbackInfo ci) {
        NameBgState.noBg = false;
    }
}
