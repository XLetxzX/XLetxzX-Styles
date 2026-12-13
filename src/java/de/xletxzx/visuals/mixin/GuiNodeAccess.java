//#file MC >= 1.21.11 && MC < 26.1
package de.xletxzx.visuals.mixin;

import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiItemRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** HudCache: puts finished parts right into one level of the GUI list. */
@Mixin(targets = "net.minecraft.client.gui.render.state.GuiRenderState$Node")
public interface GuiNodeAccess {
    @Invoker("submitGuiElement") void xletxzx$shape(GuiElementRenderState s);
    @Invoker("submitItem") void xletxzx$item(GuiItemRenderState s);
    @Invoker("submitText") void xletxzx$text(GuiTextRenderState s);
    @Invoker("submitPicturesInPictureState") void xletxzx$picture(PictureInPictureRenderState s);
}
