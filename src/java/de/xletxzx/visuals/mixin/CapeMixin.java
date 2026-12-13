package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Cosmetics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cosmetics: your chosen cape - only on your own player, only on your own screen. */
@Mixin(AbstractClientPlayer.class)
public abstract class CapeMixin {
    //#if MC >= 1.21.9
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void xletxzx$cape(CallbackInfoReturnable<net.minecraft.world.entity.player.PlayerSkin> cir) {
        if ((Object) this != Minecraft.getInstance().player) return;
        Identifier id = Cosmetics.capeId();
        net.minecraft.world.entity.player.PlayerSkin s = cir.getReturnValue();
        if (id == null || s == null) return;
        net.minecraft.core.ClientAsset.ResourceTexture t = new net.minecraft.core.ClientAsset.ResourceTexture(id, id);
        cir.setReturnValue(new net.minecraft.world.entity.player.PlayerSkin(s.body(), t, null, s.model(), s.secure()));
    }
    //#else
    //$$ @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    //$$ private void xletxzx$cape(CallbackInfoReturnable<net.minecraft.client.resources.PlayerSkin> cir) {
    //$$     if ((Object) this != Minecraft.getInstance().player) return;
    //$$     Identifier id = Cosmetics.capeId();
    //$$     net.minecraft.client.resources.PlayerSkin s = cir.getReturnValue();
    //$$     if (id == null || s == null) return;
    //$$     cir.setReturnValue(new net.minecraft.client.resources.PlayerSkin(s.texture(), s.textureUrl(), id, null, s.model(), s.secure()));
    //$$ }
    //#endif
}
