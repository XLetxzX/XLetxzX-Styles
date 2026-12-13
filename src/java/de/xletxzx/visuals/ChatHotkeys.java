package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Chat Hotkeys (Extras): a key sends a chat message or a command, e.g. Z = /rtp, J = /spawn.
 * Only while no menu / chat is open, once per key press (holding the key does not repeat it).
 */
public final class ChatHotkeys {
    private ChatHotkeys() {}

    public static final int MAX = 10;
    private static final boolean[] DOWN = new boolean[MAX];
    private static long lastSend;

    static void tick(Minecraft mc) {
        Config.ChatKeys c = Config.get().chatKeys;
        if (c == null || !c.on || mc.player == null || mc.getConnection() == null) { java.util.Arrays.fill(DOWN, true); return; }
        long win = de.xletxzx.visuals.V.window(mc);
        boolean free = de.xletxzx.visuals.V.screen(mc) == null;
        for (int i = 0; i < c.list.size() && i < MAX; i++) {
            Config.ChatKey k = c.list.get(i);
            boolean down = k.key >= 0 && GLFW.glfwGetKey(win, k.key) == GLFW.GLFW_PRESS;
            boolean pressed = down && !DOWN[i];
            DOWN[i] = down;
            if (!pressed || !free || k.text == null || k.text.isBlank()) continue;
            run(mc, k);
        }
    }

    private static void run(Minecraft mc, Config.ChatKey k) {
        String t = k.text.trim();
        if (k.mode == 1) {   // open the chat with the text, you send it with Enter
            de.xletxzx.visuals.V.setScreen(mc, new net.minecraft.client.gui.screens.ChatScreen(t, false));
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastSend < 300) return;   // never spam the server
        lastSend = now;
        if (t.startsWith("/")) mc.getConnection().sendCommand(t.substring(1));
        else mc.getConnection().sendChat(t);
    }

    /** Readable name of a key (Z, J, F6, Left Shift ...). */
    public static String keyName(int key) {
        if (key < 0) return "Click, then press a key";
        try {
            return com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
        } catch (Throwable t) {
            String n = GLFW.glfwGetKeyName(key, 0);
            return n == null ? "Key " + key : n.toUpperCase();
        }
    }

    /** While a key is being chosen: the first key pressed now (Esc = cancel -> -2), or -1 when none. */
    public static int pressedKey(Minecraft mc) {
        long win = de.xletxzx.visuals.V.window(mc);
        if (GLFW.glfwGetKey(win, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS) return -2;
        for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
            if (key == GLFW.GLFW_KEY_ESCAPE) continue;
            try { if (GLFW.glfwGetKey(win, key) == GLFW.GLFW_PRESS) return key; } catch (Throwable ignored) {}
        }
        return -1;
    }
}
