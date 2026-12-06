package de.xletxzx.styles.mixin;

import de.xletxzx.styles.Cosmetics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cosmetics: your chosen cape - only on your own player, only on your own screen. */
@Mixin(AbstractClientPlayer.class)
public abstract class CapeMixin {
    @Inject(method = "method_52814", at = @At("RETURN"), cancellable = true)
    private void xletxzx$cape(CallbackInfoReturnable<PlayerSkin> cir) {
        if ((Object) this != Minecraft.getInstance().player) return;
        Identifier id = Cosmetics.capeId();
        PlayerSkin s = cir.getReturnValue();
        if (id == null || s == null) return;
        ClientAsset.ResourceTexture t = new ClientAsset.ResourceTexture(id, id);
        cir.setReturnValue(new PlayerSkin(s.body(), t, null, s.model(), s.secure()));
    }
}
