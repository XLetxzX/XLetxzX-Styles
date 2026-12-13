//#file MC >= 1.21.6 && MC < 26.1
package de.xletxzx.visuals.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** HudItems: finished item pictures are handed to Minecraft directly. */
@Mixin(GuiGraphics.class)
public interface GuiStateAccess {
    @Accessor("guiRenderState")
    GuiRenderState xletxzx$state();
}
