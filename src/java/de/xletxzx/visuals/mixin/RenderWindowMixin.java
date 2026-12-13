package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.ShieldSync;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marks the moment Minecraft fills the render state of an entity (Shield Fixes changes only what is drawn). */
@Mixin(EntityRenderDispatcher.class)
public abstract class RenderWindowMixin {
    @Inject(method = "extractEntity", at = @At("HEAD"), require = 0)
    private void xletxzx$start(CallbackInfoReturnable<?> cir) {
        ShieldSync.rendering = true;
        if (!ShieldSync.hookLogged) { ShieldSync.hookLogged = true; System.out.println("[XLetxzX] shield fixes: render hook active"); }
    }

    @Inject(method = "extractEntity", at = @At("RETURN"), require = 0)
    private void xletxzx$end(CallbackInfoReturnable<?> cir) { ShieldSync.rendering = false; }
}
