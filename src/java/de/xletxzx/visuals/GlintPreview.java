package de.xletxzx.visuals;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Objects;

/**
 * TXT glint preview: while a glint is only previewed, the game's glint textures are swapped for the
 * pack's ones, so the skin in the menu shows how it looks. Afterwards the real ones are loaded again.
 */
final class GlintPreview {
    private GlintPreview() {}

    /** Leave this glint as the game really uses it. */
    static final String KEEP = "\u0000keep";
    /** The vanilla glint. */
    static final String VANILLA = "\u0000vanilla";

    private static final String[] PATHS = {"textures/misc/enchanted_glint_armor.png", "textures/misc/enchanted_glint_item.png"};
    /** What is shown right now for armour and item glint (KEEP = the real one). */
    private static final String[] shown = {KEEP, KEEP};

    /** A glint texture that repeats (the glint scrolls over the item) and is smooth like the original. */
    private static final class Repeat extends DynamicTexture {
        Repeat(NativeImage img) {
            super(() -> "xletxzx glint preview", img);
            //#if MC >= 1.21.9
            try { this.sampler = RenderSystem.getSamplerCache().getRepeat(com.mojang.blaze3d.textures.FilterMode.LINEAR); } catch (Throwable ignored) {}
            //#endif
        }
    }

    /** armor / item: a pack file, VANILLA, or KEEP (= the glint the game really uses). */
    static void show(String armor, String item) {
        String[] want = {armor, item};
        Minecraft mc = Minecraft.getInstance();
        TextureManager tm = mc.getTextureManager();
        for (int i = 0; i < 2; i++) {
            if (Objects.equals(want[i], shown[i])) continue;
            Identifier id = Identifier.withDefaultNamespace(PATHS[i]);
            try {
                if (KEEP.equals(want[i])) {
                    tm.registerAndLoad(id, new SimpleTexture(id));   // the real glint again
                } else {
                    byte[] b = VANILLA.equals(want[i]) ? null : PackFiles.read(want[i], "assets/minecraft/" + PATHS[i]);
                    if (b == null) {
                        var r = Tweaks.vanilla(mc.getResourceManager(), PATHS[i]);
                        if (r != null) try (InputStream in = r.open()) { b = in.readAllBytes(); }
                    }
                    if (b != null) tm.register(id, new Repeat(NativeImage.read(new ByteArrayInputStream(b))));
                }
            } catch (Throwable t) {
                System.err.println("[XLetxzX] Glint preview failed: " + t);
            }
            shown[i] = want[i];
        }
    }

    /** Back to the glints the game really uses. */
    static void restore() {
        if (KEEP.equals(shown[0]) && KEEP.equals(shown[1])) return;
        show(KEEP, KEEP);
    }
}
