package de.xletxzx.styles;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Tiny helper that runs after Minecraft is closed (started by {@link Updater}, without a window):
 * waits until the game process is gone, deletes the old mod jar and moves the new one into the mods folder.
 * Arguments: game pid, old jar, new jar, target jar, pending file.
 */
public final class UpdateSwap {
    private UpdateSwap() {}

    public static void main(String[] a) throws Exception {
        long pid = Long.parseLong(a[0]);
        Path old = Path.of(a[1]), neu = Path.of(a[2]), target = Path.of(a[3]), pend = Path.of(a[4]);
        ProcessHandle.of(pid).ifPresent(p -> {
            try { p.onExit().get(); } catch (Exception ignored) {}
        });
        for (int i = 0; i < 120; i++) {   // up to one minute: the file can stay locked a moment after the game ended
            try {
                Files.deleteIfExists(old);
                Files.move(neu, target, StandardCopyOption.REPLACE_EXISTING);
                Files.deleteIfExists(pend);
                System.out.println("XLetxzX Styles updated: " + target);
                return;
            } catch (Exception e) {
                Thread.sleep(500);
            }
        }
        System.out.println("XLetxzX Styles update could not be installed (file locked).");
    }
}
