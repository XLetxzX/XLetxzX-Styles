package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.OnlineCounter;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tab list: the XLetxzX Visual´s icon in front of the name of every player who uses the mod. */
@Mixin(PlayerTabOverlay.class)
public abstract class TabIconMixin {
    // getNameForDisplay(PlayerInfo)
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true, require = 0)
    private void xletxzx$icon(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        try {
            if (info == null) return;
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            boolean self = mc.player != null && info.getProfile().id().equals(mc.player.getUUID());
            Component name = cir.getReturnValue();
            // Nick: your own line in the tab list shows your nick too
            de.xletxzx.visuals.Config.Nick n = de.xletxzx.visuals.Config.get().nick;
            if (self && n != null && n.on && n.name != null && !n.name.isBlank()) name = Component.literal(n.name);
            boolean icon = de.xletxzx.visuals.Config.get().privacy.icons && (self || OnlineCounter.isModUser(info.getProfile().name()));
            if (icon) cir.setReturnValue(OnlineCounter.withTabIcon(name, OnlineCounter.isOwnerName(info.getProfile().name())));
            else if (name != cir.getReturnValue()) cir.setReturnValue(name);
        } catch (Throwable ignored) {}
    }
}
