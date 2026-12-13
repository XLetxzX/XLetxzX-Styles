package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Engine boost: no more particles than the limit at once, and (optional) no particles far away from you.
 * Huge explosions / crystal spam then no longer drop the FPS.
 */
//#if MC >= 1.21.9
@Mixin(net.minecraft.client.particle.ParticleGroup.class)
//#else
//$$ @Mixin(net.minecraft.client.particle.ParticleEngine.class)
//#endif
public abstract class ParticleCapMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    //#if MC >= 26.1
    //$$ private void xletxzx$cap(Particle particle, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci) {
    //#else
    private void xletxzx$cap(Particle particle, CallbackInfo ci) {
    //#endif
        Config.Perf p = Config.get().perf;
        //#if MC >= 1.21.9
        if (p.particleCap && ((net.minecraft.client.particle.ParticleGroup<?>) (Object) this).size() >= p.particleMax) { xletxzx$stop(ci); return; }
        //#endif
        if (p.particleCull) {
            try {
                Vec3 cam = de.xletxzx.visuals.V.camPos(Minecraft.getInstance());
                ParticleAccess a = (ParticleAccess) particle;
                double dx = a.xletxzx$x() - cam.x, dy = a.xletxzx$y() - cam.y, dz = a.xletxzx$z() - cam.z;
                double d = p.particleDist;
                if (dx * dx + dy * dy + dz * dz > d * d) xletxzx$stop(ci);
            } catch (Throwable ignored) {}
        }
    }

    @org.spongepowered.asm.mixin.Unique
    //#if MC >= 26.1
    //$$ private static void xletxzx$stop(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci) { ci.setReturnValue(false); }
    //#else
    private static void xletxzx$stop(CallbackInfo ci) { ci.cancel(); }
    //#endif
}
