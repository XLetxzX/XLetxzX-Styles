package de.xletxzx.visuals.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads the position of a particle (for the particle distance limit). */
@Mixin(Particle.class)
public interface ParticleAccess {
    @Accessor("x") double xletxzx$x();
    @Accessor("y") double xletxzx$y();
    @Accessor("z") double xletxzx$z();
}
