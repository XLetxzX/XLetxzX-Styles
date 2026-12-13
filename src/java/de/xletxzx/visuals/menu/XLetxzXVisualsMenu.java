package de.xletxzx.visuals.menu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * XLetxzX menu: open with the "Open menu" key (Right Shift). All keys of the mod live in their own
 * category "XLetxzX Visual´s" under Options > Controls > Key Binds and can be changed there.
 */
public class XLetxzXVisualsMenu implements ClientModInitializer {
    public static final String MOD_ID = "xletxzx";
    private static KeyMapping openKey, zoomKey, zoom2Key, popResetKey;
    private static boolean prevTitleKey = true;
    private static boolean zoomMigrated;

    /** Human readable name of the current menu key. */
    static String keyName() {
        try { return openKey.getTranslatedKeyMessage().getString(); } catch (Throwable t) { return "?"; }
    }

    /** Binds the menu key (same as changing it in Controls) and saves the options. */
    static void rebind(int code) {
        try {
            openKey.setKey(InputConstants.Type.KEYSYM.getOrCreate(code));
            KeyMapping.resetMapping();
            net.minecraft.client.Minecraft.getInstance().options.save();
        } catch (Throwable t) {
            System.err.println("[XLetxzX] rebind failed: " + t);
        }
    }

    private static volatile boolean openFromCommand;

    @Override
    public void onInitializeClient() {
        Config.load();
        MenuScreen.snapshotMods();
        //#if MC >= 1.21.9
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        //#else
        //$$ String cat = "key.categories.xletxzx";
        //#endif
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.xletxzx.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.xletxzx.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));
        zoom2Key = KeyBindingHelper.registerKeyBinding(new KeyMapping(   // not bound at first
                "key.xletxzx.zoom2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
        // not bound at first - choose your key in Controls > Key Binds > XLetxzX Visual´s
        popResetKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.xletxzx.popreset", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
        // chat command /XLetxzXVisuals opens the menu (only exactly this spelling)
        net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal("XLetxzXVisuals")
                .executes(c -> { openFromCommand = true; return 1; })));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // opened one tick later, after the chat has closed itself
            if (openFromCommand && !(de.xletxzx.visuals.V.screen(client) instanceof net.minecraft.client.gui.screens.ChatScreen)) {
                openFromCommand = false;
                de.xletxzx.visuals.V.setScreen(client, new MenuScreen(null));
            }
            int code = KeyBindingHelper.getBoundKeyOf(openKey).getValue();
            Core.call("setMenuKey", code);
            migrateZoomKey(client);
            Core.call("setZoomState", zoomKey.isDown(), zoomKey.getTranslatedKeyMessage().getString());
            Core.call("setZoom2State", zoom2Key.isDown(), zoom2Key.getTranslatedKeyMessage().getString());
            while (popResetKey.consumeClick()) Core.call("resetPopCounter");
            while (openKey.consumeClick()) {
                if (de.xletxzx.visuals.V.screen(client) == null) de.xletxzx.visuals.V.setScreen(client, new MenuScreen(null));
            }
            // also on the title screen
            long w = GLFW.glfwGetCurrentContext();
            boolean down = w != 0 && code > 0 && GLFW.glfwGetKey(w, code) == GLFW.GLFW_PRESS;
            if (down && !prevTitleKey && de.xletxzx.visuals.V.screen(client) instanceof TitleScreen t) de.xletxzx.visuals.V.setScreen(client, new MenuScreen(t));
            prevTitleKey = down;
        });
    }

    /**
     * Older versions stored the zoom key in the mod config. Once, take that key over into the
     * Minecraft key binding (only if the binding is still on its default).
     */
    private static void migrateZoomKey(net.minecraft.client.Minecraft client) {
        if (zoomMigrated) return;
        zoomMigrated = true;
        try {
            int old = Core.num("zoomKey");
            boolean isDefault = zoomKey.isDefault();
            if (isDefault && old > 0 && old != GLFW.GLFW_KEY_C) {
                zoomKey.setKey(InputConstants.Type.KEYSYM.getOrCreate(old));
                KeyMapping.resetMapping();
                client.options.save();
            }
            // only ONCE ever: forget the old key, so a key you set later in Controls is never changed again
            if (old != GLFW.GLFW_KEY_C) Core.call("clearOldZoomKey");
        } catch (Throwable t) {
            System.err.println("[XLetxzX] zoom key migration failed: " + t);
        }
    }
}
