package de.xletxzx.visuals;

import java.nio.file.Path;

/** Opens a link or a folder with the game's own helper. */
final class OpenUtil {
    private OpenUtil() {}

    static void open(String target) {
        try {
            if (target.startsWith("http://") || target.startsWith("https://")) V.openUri(target);
            else V.openPath(Path.of(target));
        } catch (Exception ignored) {}
    }

    static void open(Path p) {
        try { p.toFile().mkdirs(); } catch (Exception ignored) {}
        try { V.openPath(p.toAbsolutePath()); } catch (Exception ignored) {}
    }
}
