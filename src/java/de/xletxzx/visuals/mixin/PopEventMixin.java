package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Cpvp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pop counter: the server sends entity event 35 for every totem pop (this is what makes the totem animation).
 * Works on every server and does not depend on sounds or distance.
 */
@Mixin(ClientPacketListener.class)
public abstract class PopEventMixin {
    @Inject(method = "handleEntityEvent", at = @At("RETURN"), require = 0)
    private void xletxzx$pop(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        try {
            if (packet.getEventId() != 35) return;
            Minecraft mc = Minecraft.getInstance();
            if (!mc.isSameThread() || mc.level == null) return;
            Entity e = packet.getEntity(mc.level);
            if (e != null) Cpvp.onTotemPop(e);
        } catch (Throwable ignored) {}
    }
}
