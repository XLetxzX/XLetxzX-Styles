package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FPS boost: do not render entities that are further away than the configured distance. */
@Mixin(EntityRenderer.class)
public abstract class EntityCullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    //#if MC >= 26.3
    //$$ private void xletxzx$cull(Entity entity, Frustum frustum, double x, double y, double z, float partialTicks, CallbackInfoReturnable<Boolean> cir) {
    //#else
    private void xletxzx$cull(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
    //#endif
        Config.Perf p = Config.get().perf;
        if (!p.cullEntities && !p.itemCull) return;
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player || entity == mc.getCameraEntity()) return;
        double dist = entity.distanceToSqr(x, y, z);
        if (p.itemCull && entity instanceof net.minecraft.world.entity.item.ItemEntity && dist > (double) p.itemDist * p.itemDist) { cir.setReturnValue(false); return; }
        if (!p.cullEntities) return;
        double d = p.cullDist;
        if (dist > d * d) cir.setReturnValue(false);
    }
}
