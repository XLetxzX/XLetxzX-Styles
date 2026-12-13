package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Extras > Title Screen > Slide buttons: every button and slider in the whole game (pause menu, options,
 * multiplayer list, inventory buttons ...) slides a little to the right when the mouse goes over it,
 * with a soft light fill and a thin line that grows in from the left - like the buttons on the title screen.
 */
@Mixin(AbstractWidget.class)
public abstract class WidgetSlideMixin {
    @Unique private float xletxzx$slide;
    @Unique private long xletxzx$last;
    @Unique private boolean xletxzx$pushed;

    //#if MC >= 26.1
    //$$ @Inject(method = "extractRenderState", at = @At("HEAD"), require = 0)
    //#else
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    //#endif
    private void xletxzx$slideStart(GuiGraphics g, int mx, int my, float pt, CallbackInfo ci) {
        xletxzx$pushed = false;
        AbstractWidget w = (AbstractWidget) (Object) this;
        if (!(w instanceof AbstractButton || w instanceof AbstractSliderButton) || !w.visible) return;
        Config c = Config.get();
        if (c == null || !c.slideButtons) { xletxzx$slide = 0f; return; }
        // the start screen always stays exactly as it is (own title screen or Minecraft's) - never touched here
        if (de.xletxzx.visuals.V.screen(net.minecraft.client.Minecraft.getInstance()) instanceof net.minecraft.client.gui.screens.TitleScreen) { xletxzx$slide = 0f; return; }
        boolean hover = w.active && mx >= w.getX() && my >= w.getY() && mx < w.getX() + w.getWidth() && my < w.getY() + w.getHeight();
        long now = System.nanoTime();
        float dt = xletxzx$last == 0 ? 0f : Math.min(0.1f, (now - xletxzx$last) / 1_000_000_000f);
        xletxzx$last = now;
        xletxzx$slide += ((hover ? 1f : 0f) - xletxzx$slide) * Math.min(1f, dt * 14f);
        if (xletxzx$slide < 0.003f) { xletxzx$slide = 0f; return; }
        float e = xletxzx$slide * xletxzx$slide * (3f - 2f * xletxzx$slide);   // smooth in and out
        g.pose().pushMatrix();
        g.pose().translate(e * 3f, 0f);
        xletxzx$pushed = true;
    }

    //#if MC >= 26.1
    //$$ @Inject(method = "extractRenderState", at = @At("RETURN"), require = 0)
    //#else
    @Inject(method = "render", at = @At("RETURN"), require = 0)
    //#endif
    private void xletxzx$slideEnd(GuiGraphics g, int mx, int my, float pt, CallbackInfo ci) {
        if (!xletxzx$pushed) return;
        xletxzx$pushed = false;
        AbstractWidget w = (AbstractWidget) (Object) this;
        float e = xletxzx$slide * xletxzx$slide * (3f - 2f * xletxzx$slide);
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        // a soft light fill and a thin white line that slide in from the left
        int fw = Math.round(bw * e);
        if (fw > 0) {
            g.fill(x, y, x + fw, y + bh, (Math.round(0x22 * e) << 24) | 0xFFFFFF);
            g.fill(x, y + bh - 1, x + fw, y + bh, (Math.round(0xE0 * e) << 24) | 0xFFFFFF);
        }
        g.pose().popMatrix();
    }
}
