package de.xletxzx.visuals.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import de.xletxzx.visuals.Config;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Engine boost: lower FPS while the game window is not in front (Alt+Tab, Discord, browser ...).
 * Asks the window itself (GLFW) whether it has the focus - only a few times a second, never every frame -
 * so it can never slow the game down while you play.
 */
@Mixin(FramerateLimitTracker.class)
public abstract class BgFpsMixin {
    @Unique private static long xletxzx$checked;
    @Unique private static boolean xletxzx$focused = true;

    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void xletxzx$bgFps(CallbackInfoReturnable<Integer> cir) {
        Config.Perf p = Config.get().perf;
        if (!p.bgFps) return;
        long now = System.currentTimeMillis();
        if (now - xletxzx$checked > 250) {
            xletxzx$checked = now;
            try {
                Minecraft mc = Minecraft.getInstance();
                long win = de.xletxzx.visuals.V.window(mc);
                xletxzx$focused = win == 0 || GLFW.glfwGetWindowAttrib(win, GLFW.GLFW_FOCUSED) != 0;
            } catch (Throwable t) { xletxzx$focused = true; }
        }
        if (xletxzx$focused) return;
        int lim = Math.max(5, p.bgFpsLimit);
        if (cir.getReturnValueI() > lim) cir.setReturnValue(lim);
    }
}
