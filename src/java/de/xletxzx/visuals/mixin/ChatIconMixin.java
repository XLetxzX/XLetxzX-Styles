package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.ChatIcons;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Chat: the XLetxzX Visual´s icon in front of messages of players who use the mod. */
@Mixin(ChatComponent.class)
public abstract class ChatIconMixin {
    //#if MC >= 26.1
    //$$ @ModifyVariable(method = "addMessage", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    //#else
    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
        at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    //#endif
    private Component xletxzx$chatIcon(Component msg) { return ChatIcons.decorate(msg); }
}
