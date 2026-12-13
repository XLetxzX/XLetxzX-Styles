package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Zoom;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Zoom: the mouse turns your own player slower while zoomed. */
@Mixin(Entity.class)
public abstract class ZoomTurnMixin {
    @ModifyVariable(method = "turn", at = @At("HEAD"), ordinal = 0, argsOnly = true, require = 0)
    private double xletxzx$turnX(double v) { return v * Zoom.mouse(this); }

    @ModifyVariable(method = "turn", at = @At("HEAD"), ordinal = 1, argsOnly = true, require = 0)
    private double xletxzx$turnY(double v) { return v * Zoom.mouse(this); }
}