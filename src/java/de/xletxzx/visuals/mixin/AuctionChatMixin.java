package de.xletxzx.visuals.mixin;

import de.xletxzx.visuals.Auction;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Extras > Games > Auction: every chat line is read for payments (only while an auction runs). Changes nothing. */
@Mixin(ChatComponent.class)
public abstract class AuctionChatMixin {
    //#if MC >= 26.1
    //$$ @ModifyVariable(method = "addMessage", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    //#else
    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
        at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    //#endif
    private Component xletxzx$auction(Component msg) {
        try { if (msg != null) Auction.onChat(msg.getString()); } catch (Throwable ignored) {}
        try { if (msg != null) de.xletxzx.visuals.Giveaway.onChat(msg.getString()); } catch (Throwable ignored) {}
        try { if (msg != null) de.xletxzx.visuals.ChatGames.onChat(msg.getString()); } catch (Throwable ignored) {}
        return msg;
    }
}
