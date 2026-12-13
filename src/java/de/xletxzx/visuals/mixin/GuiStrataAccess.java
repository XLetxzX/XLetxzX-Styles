//#file MC >= 1.21.11 && MC < 26.1
package de.xletxzx.visuals.mixin;

import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** HudCache: the levels of Minecraft's GUI list. */
@Mixin(GuiRenderState.class)
public interface GuiStrataAccess {
    @Accessor("strata")
    java.util.List<?> xletxzx$strata();
}
