package de.xletxzx.styles.mixin;

import de.xletxzx.styles.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Engine boost: no more particles than the limit at once, and (optional) no particles far away from you.
 * Huge explosions / crystal spam then no longer drop the FPS.
 */
@Mixin(ParticleGroup.class)
public abstract class ParticleCapMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void xletxzx$cap(Particle particle, CallbackInfo ci) {
        Config.Perf p = Config.get().perf;
        if (p.particleCap && ((ParticleGroup<?>) (Object) this).size() >= p.particleMax) { ci.cancel(); return; }
        if (p.particleCull) {
            try {
                Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().position();
                ParticleAccess a = (ParticleAccess) particle;
                double dx = a.xletxzx$x() - cam.x, dy = a.xletxzx$y() - cam.y, dz = a.xletxzx$z() - cam.z;
                double d = p.particleDist;
                if (dx * dx + dy * dy + dz * dz > d * d) ci.cancel();
            } catch (Throwable ignored) {}
        }
    }
}
