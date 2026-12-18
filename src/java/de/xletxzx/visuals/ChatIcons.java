package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Chat: the mod icon in front of a line that was written by a player who uses the mod (same switch as the icons next
 * to names). Servers send chat as plain text, so the writer is read from the start of the line:
 * "<Name> hi", "RANK Name: hi", "Name » hi", "[Name -> me] hi" ... Other lines (joined, results ...) stay as they are.
 */
public final class ChatIcons {
    private ChatIcons() {}

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    /** What may stand between the name and its message: closing brackets, a short tag like [Clan], then : > » ... */
    private static final Pattern AFTER = Pattern.compile("^[\\])}]?(?: ?[\\[(][^\\])]{1,16}[\\])])? ?(?::|->|>|[»›→➜➤➥⇨▶▸])");
    /** The name is over when one of these came before: what follows is the message (or the second name of a private message). */
    private static final Pattern DONE = Pattern.compile(": |[»→➜➤➥⇨]|->");
    private static final int HEAD = 90;   // the name is in the first letters of the line

    /** The message with the icon in front, or the same message. */
    public static Component decorate(Component msg) {
        try {
            Config.ChatHeads ch = Config.get().chatHeads;
            boolean star = Config.get().privacy.icons && ch.star;
            if (msg == null || !star && !ch.ownHead) return msg;
            String plain = msg.getString();
            if (plain.isEmpty() || plain.charAt(0) == '\n' || plain.charAt(0) == '') return msg;   // boxes of the server / has it already
            Minecraft mc = Minecraft.getInstance();
            String self = mc.player == null ? "" : mc.player.getGameProfile().name();
            String who = writer(plain, self, star);
            if (who == null) return msg;
            Component out = star ? OnlineCounter.withIcon(msg, OnlineCounter.isOwnerName(who)) : msg;
            if (ch.ownHead && who.equalsIgnoreCase(self) && mc.player != null) out = withHead(out, mc);
            return out;
        } catch (Throwable t) {
            return msg;
        }
    }

    /** Chat Heads: your own Minecraft head in front of your own chat lines (needs Minecraft 1.21.9 or newer). */
    private static Component withHead(Component msg, Minecraft mc) {
        //#if MC >= 1.21.9
        return Component.empty()
            .append(Component.object(new net.minecraft.network.chat.contents.objects.PlayerSprite(
                net.minecraft.world.item.component.ResolvableProfile.createResolved(mc.player.getGameProfile()), true)))
            .append(Component.literal(" ")).append(msg);
        //#else
        //$$ return msg;
        //#endif
    }

    /** Name of the mod player who wrote this line, or null. */
    private static String writer(String raw, String self, boolean others) {
        String p = raw.replaceAll("§.", "");
        Matcher m = NAME.matcher(p);
        while (m.find() && m.start() < HEAD) {
            if (DONE.matcher(p.substring(0, m.start())).find()) return null;
            String n = m.group();
            if (!n.equalsIgnoreCase(self) && (!others || !OnlineCounter.isModUser(n))) continue;
            if (!AFTER.matcher(p.substring(m.end())).find()) continue;
            if (m.start() == 1 && p.charAt(0) == '[' && p.endsWith("]")) return null;   // "[Name: Set own game mode ...]"
            return n;
        }
        return null;
    }
}
