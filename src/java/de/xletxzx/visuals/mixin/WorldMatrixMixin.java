package de.xletxzx.visuals.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.xletxzx.visuals.WorldView;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the exact camera Minecraft draws the world with this frame (with view bobbing, hurt shake and the real
 * FOV), so things the mod draws on the screen stay glued to their spot in the world.
 * (@Local picks the camera and the first two matrices = view and projection; the other arguments are different
 * in every Minecraft version, so they are not listed.)
 */
@Mixin(LevelRenderer.class)
public abstract class WorldMatrixMixin {
    //#if MC >= 26.1
    //$$ @Inject(method = "render", at = @At("HEAD"), require = 0)
    //$$ private void xletxzx$matrices(CallbackInfo ci, @Local(argsOnly = true) net.minecraft.client.renderer.state.level.CameraRenderState cs) {
    //$$     try { if (cs != null && cs.pos != null) WorldView.capture(cs.pos, cs.viewRotationMatrix, cs.projectionMatrix); } catch (Throwable ignored) {}
    //$$ }
    //#else
    @Inject(method = "renderLevel", at = @At("HEAD"), require = 0)
    private void xletxzx$matrices(CallbackInfo ci, @Local(argsOnly = true) Camera camera,
                                  @Local(argsOnly = true, ordinal = 0) Matrix4f view, @Local(argsOnly = true, ordinal = 1) Matrix4f projection) {
        try { WorldView.capture(camera, view, projection); } catch (Throwable ignored) {}
    }
    //#endif
}