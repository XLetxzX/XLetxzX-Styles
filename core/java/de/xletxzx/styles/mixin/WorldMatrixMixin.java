package de.xletxzx.styles.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import de.xletxzx.styles.WorldView;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the exact camera Minecraft draws the world with this frame (with view bobbing, hurt shake and the real
 * FOV), so things the mod draws on the screen stay glued to their spot in the world.
 */
@Mixin(LevelRenderer.class)
public abstract class WorldMatrixMixin {
    @Inject(method = "method_22710", at = @At("HEAD"), require = 0)
    private void xletxzx$matrices(GraphicsResourceAllocator alloc, DeltaTracker dt, boolean outline, Camera camera,
                                  Matrix4f view, Matrix4f projection, Matrix4f cullProjection, GpuBufferSlice fog,
                                  Vector4f fogColor, boolean sky, CallbackInfo ci) {
        try { WorldView.capture(camera, view, projection); } catch (Throwable ignored) {}
    }
}
