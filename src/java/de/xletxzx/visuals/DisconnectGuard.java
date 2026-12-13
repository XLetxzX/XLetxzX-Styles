package de.xletxzx.visuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Disconnect Cooldown: the "Disconnect" / "Save and Quit to Title" button of the pause menu either needs a second
 * click, or it stays grey for a few seconds (with a countdown) - so you never leave by accident.
 */
final class DisconnectGuard {
    private DisconnectGuard() {}

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof PauseScreen)) return;
            Button b = find(screen);
            if (b == null) return;
            Component orig = b.getMessage();
            long opened = System.currentTimeMillis();
            long[] armed = {0};
            if (Config.get().dc.on && Config.get().dc.mode == 1) b.active = false;

            ScreenEvents.afterRender(screen).register((sc, g, mx, my, dt) -> {
                try {
                    Config.Dc d = Config.get().dc;
                    long now = System.currentTimeMillis();
                    if (!d.on) { if (!b.active || armed[0] != 0) { b.active = true; armed[0] = 0; b.setMessage(orig); } return; }
                    if (d.mode == 1) {
                        long left = opened + Math.max(1, Math.min(30, d.secs)) * 1000L - now;
                        if (left > 0) {
                            b.active = false;
                            b.setMessage(Component.empty().append(orig).append(" (" + (int) Math.ceil(left / 1000.0) + ")"));
                        } else if (!b.active) { b.active = true; b.setMessage(orig); }
                    } else if (armed[0] != 0 && now > armed[0]) {
                        armed[0] = 0; b.setMessage(orig);
                    }
                } catch (Throwable ignored) {}
            });

            //#if MC >= 1.21.9
            ScreenMouseEvents.allowMouseClick(screen).register((sc, ev) -> {
                double mx = ev.x(), my = ev.y(); int button = ev.button();
            //#else
            //$$ ScreenMouseEvents.allowMouseClick(screen).register((sc, mx, my, button) -> {
            //#endif
                if (button != 0 || !b.visible || !b.active || !b.isMouseOver(mx, my)) return true;
                return pass(b, armed);
            });

            //#if MC >= 1.21.9
            ScreenKeyboardEvents.allowKeyPress(screen).register((sc, ev) -> {
                int key = ev.key();
            //#else
            //$$ ScreenKeyboardEvents.allowKeyPress(screen).register((sc, key, scancode, mods) -> {
            //#endif
                boolean enter = key == 257 || key == 335 || key == 32;   // Enter, keypad Enter, Space
                if (!enter || !b.isFocused() || !b.active) return true;
                return pass(b, armed);
            });
        });
    }

    /** True = the click may leave the world. Click-twice mode: the first click only arms the button. */
    private static boolean pass(Button b, long[] armed) {
        try {
            Config.Dc d = Config.get().dc;
            if (!d.on || d.mode != 0) return true;
            long now = System.currentTimeMillis();
            if (armed[0] != 0 && now <= armed[0]) { armed[0] = 0; return true; }   // second click
            armed[0] = now + Math.max(1, d.wait) * 1000L;
            b.setMessage(Component.literal("Click again to leave").withStyle(ChatFormatting.RED));
            if (d.sound) Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
            return false;
        } catch (Throwable t) {
            return true;
        }
    }

    /** The Disconnect (server) or Save and Quit (singleplayer) button of the pause menu. */
    private static Button find(Screen sc) {
        for (var e : sc.children()) {
            if (e instanceof Button b && b.getMessage().getContents() instanceof TranslatableContents tc) {
                String k = tc.getKey();
                if (k.equals("menu.disconnect") || k.equals("menu.returnToMenu")) return b;
            }
        }
        return null;
    }
}
