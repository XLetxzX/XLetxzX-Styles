//#file MC >= 1.21.11 && MC < 26.1
package de.xletxzx.visuals.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Glow Hands: does anything in the world glow this frame? Only then the world's outline picture has to be shown first. */
@Mixin(LevelRenderer.class)
public interface GlowLevelAccess {
    @Accessor("levelRenderState")
    LevelRenderState xletxzx$state();
}
