//#file MC >= 26.3
package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Glow Hands (26.3): Minecraft's outline picture has no getter any more. */
@Mixin(LevelRenderer.class)
public interface GlowOutlineAccess {
    @Accessor("entityOutlineTarget")
    RenderTarget xletxzx$outline();
}
