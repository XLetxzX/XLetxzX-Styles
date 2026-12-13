package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Bridge;
import de.xletxzx.visuals.SelfArmor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import de.xletxzx.visuals.Config;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the render state of the local player after it was filled. */
@Mixin(LivingEntityRenderer.class)
public abstract class SelfStateMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void xletxzx$mark(LivingEntity entity, LivingEntityRenderState state, float partial, CallbackInfo ci) {
        boolean self = entity == Minecraft.getInstance().player;
        SelfArmor.mark(state, self);
        if (self && Bridge.menuPreview) {
            // skin preview in the XLetxzX menu: always just the plain skin. "Hide armor" works here too -
            // only the TXT glint preview shows the armour (that is what it is for)
            if (Bridge.glintPreview) SelfArmor.mark(state, false);
            state.displayFireAnimation = false;
            state.nameTag = null;
            //#if MC >= 1.21.9
            state.outlineColor = 0;
            //#endif
            state.isInvisible = false;
            state.isInvisibleToPlayer = false;
            state.hasRedOverlay = Bridge.hitPreview;   // Hit Color page: shows the hit colour on your skin
            state.deathTime = 0;
            state.isFullyFrozen = false;
            if (state instanceof AvatarRenderState a) {
                a.arrowCount = 0;
                a.stingerCount = 0;
                a.scoreText = null;
            }
            return;
        }
        if (self) {
            Config.Nick n = Config.get().nick;
            if (n.on && n.name != null && !n.name.isBlank() && !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                state.nameTag = Component.literal(n.name);
                state.nameTagAttachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partial));
            }
            // Names: your own (real) name above your head in F5. The nick above wins when it is on.
            Config.Names nm = Config.get().names;
            net.minecraft.client.CameraType cam = Minecraft.getInstance().options.getCameraType();
            if (nm.own && state.nameTag == null && !cam.isFirstPerson() && !de.xletxzx.visuals.V.hideGui(Minecraft.getInstance())
                    && (nm.front || !cam.isMirrored()) && (nm.sneak || !entity.isDiscrete()) && !entity.isInvisible()) {
                state.nameTag = entity.getDisplayName();
                state.nameTagAttachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partial));
            }
        }
        // "Nothing through walls": no name tag while the entity is behind blocks
        try {
            if (state.nameTag != null && !self && de.xletxzx.visuals.Walls.on() && !de.xletxzx.visuals.Walls.see(entity, partial))
                state.nameTag = null;
        } catch (Throwable ignored) {}
        // the XLetxzX Visual´s head right in front of the name: it is a letter of the name tag itself, so it has
        // exactly the size, height and spacing of the name (NoRisk puts its own icon in front of it).
        // Name tags made by servers (text displays, armor stands) are drawn by ModIcons.
        try {
            if (state.nameTag != null && entity instanceof net.minecraft.world.entity.player.Player p && !p.isCrouching()
                    && Config.get().privacy.icons
                    && (self || de.xletxzx.visuals.OnlineCounter.isModUser(p.getGameProfile().name()))
                    && de.xletxzx.visuals.ModIcons.nameVisible(Minecraft.getInstance(), p, partial))   // not through walls
                state.nameTag = Component.empty().append(de.xletxzx.visuals.OnlineCounter.icon(
                    de.xletxzx.visuals.OnlineCounter.isOwnerName(p.getGameProfile().name()))).append(state.nameTag);
        } catch (Throwable ignored) {}
    }
}
