package de.xletxzx.visuals;

import net.minecraft.resources.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * "Freeze animated textures" (also part of the performance level Low) stops water, lava ... - but the textures picked
 * in TXT keep moving. Every animated picture is asked once, when the textures are loaded.
 */
public interface AnimKeep {
    void xletxzx$keep(boolean keep);

    /** True when this animated picture comes from the mix pack (the textures picked in TXT). */
    static boolean picked(Identifier name) {
        try {
            if (name == null || !name.getNamespace().equals("minecraft")) return false;
            Path tex = Tweaks.dir().resolve("assets/minecraft/textures");
            for (String dir : new String[]{"", "gui/sprites/", "particle/"})
                if (Files.exists(tex.resolve(dir + name.getPath() + ".png.mcmeta"))) return true;
        } catch (Throwable ignored) {}
        return false;
    }
}
