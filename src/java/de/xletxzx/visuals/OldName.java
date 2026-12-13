package de.xletxzx.visuals;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The only place that still knows the name the mod had before 12.12.2026. It is needed to find and rename or delete the
 * old files of the players (settings, resource pack, jars) and so that older builds can still update to this one.
 * Only plain Java in here: {@link UpdateSwap} uses it without Minecraft.
 */
public final class OldName {
    static final String ID = "xletxzx_styles";
    static final String JAR = "XLetxzX-Styles-";
    static final String PACK = "XLetxzX Styles", TWEAKS_PACK = "XLetxzX_Styles_Tweaks";
    /** Address of the releases: GitHub still has the old name, builds that are already out there only accept this one. */
    static final String REPO = "XLetxzX/XLetxzX-Styles";

    private OldName() {}

    /** Settings file with the new name; a file with the old name is renamed once, so all settings are kept. */
    public static Path settings(Path dir, boolean menu) {
        Path now = dir.resolve(menu ? "xletxzx_visuals_menu.json" : "xletxzx_visuals_main.json");
        Path old = dir.resolve(ID + (menu ? "_menu.json" : ".json"));
        try {
            if (!Files.exists(now) && Files.exists(old)) Files.move(old, now);
        } catch (Exception e) {
            System.err.println("[XLetxzX] Could not rename " + old.getFileName() + ": " + e);
            try { if (!Files.exists(now)) Files.copy(old, now); } catch (Exception ignored) {}
        }
        return now;
    }
}