package de.xletxzx.visuals;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Tiny helper that runs after Minecraft is closed (started by {@link Updater}, without a window): waits until the game
 * process is gone, moves the new jar into the mods folder and deletes every older jar of this mod there, so exactly
 * one file "XLetxzX-Visuals-..." is left. It always runs from the NEW jar - so it also cleans up for old builds.
 * Arguments: game pid, old jar, new jar, target jar, pending file - or: game pid, "clean", loaded jar.
 * Only plain Java in here: Minecraft, Fabric and Gson are not there when it runs.
 */
public final class UpdateSwap {
    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"(?:xletxzx_visuals|" + OldName.ID + ")\"");
    private static final Pattern MC = Pattern.compile("-(\\d+(?:\\.\\d+)+)(?:-Owner)?(?: ?\\(\\d+\\))?\\.jar$");

    private UpdateSwap() {}

    /** One jar of this mod. */
    record Jar(Path file, long build, String mc, boolean owner) {}

    /** Reads a jar; null when it is not XLetxzX Visual´s (other mods are never touched). */
    static Jar read(Path p) {
        if (!Files.isRegularFile(p) || !p.getFileName().toString().endsWith(".jar")) return null;
        try (ZipFile z = new ZipFile(p.toFile())) {
            String json = text(z, "fabric.mod.json");
            if (json == null || !ID.matcher(json).find()) return null;
            long b = 0;
            String s = text(z, "xletxzx_build.txt");
            if (s != null) try { b = Long.parseLong(s.trim()); } catch (NumberFormatException ignored) {}
            String mc = text(z, "xletxzx_target.txt");
            if (mc == null || mc.isBlank()) {   // builds before 10.12.2026 do not say it
                Matcher m = MC.matcher(p.getFileName().toString());
                mc = m.find() ? m.group(1) : "1.21.11";
            }
            return new Jar(p, b, mc.trim(), z.getEntry("xletxzx_owner_build.txt") != null);
        } catch (Exception e) {
            return null;
        }
    }

    private static String text(ZipFile z, String name) throws Exception {
        ZipEntry e = z.getEntry(name);
        if (e == null) return null;
        try (InputStream in = z.getInputStream(e)) { return new String(in.readAllBytes(), StandardCharsets.UTF_8); }
    }

    /** Only a mods folder is cleaned, never e.g. a download folder the mod was started from. */
    static boolean modsFolder(Path dir) {
        return dir != null && dir.getFileName() != null && dir.getFileName().toString().toLowerCase(java.util.Locale.ROOT).startsWith("mods");
    }

    /** The other jars of this mod for the same Minecraft version in the folder of this jar. */
    static List<Jar> others(Jar own) {
        List<Jar> l = new ArrayList<>();
        Path dir = own.file().toAbsolutePath().getParent();
        if (!modsFolder(dir)) return l;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir, "*.jar")) {
            for (Path p : ds) {
                if (p.getFileName().equals(own.file().getFileName())) continue;
                Jar j = read(p);
                if (j != null && j.mc().equals(own.mc())) l.add(j);
            }
        } catch (Exception ignored) {}
        return l;
    }

    /** Old name or "... (1).jar" -> "XLetxzX-Visuals-1.5-1.21.11.jar"; a name the player made up stays. */
    static String niceName(String n) {
        if (!n.endsWith(".jar") || !n.startsWith(OldName.JAR) && !n.startsWith("XLetxzX-Visuals-")) return n;
        if (n.startsWith(OldName.JAR)) n = "XLetxzX-Visuals-" + n.substring(OldName.JAR.length());
        return n.replaceFirst(" ?\\(\\d+\\)\\.jar$", ".jar");
    }

    /** Keeps only the newest jar (same build: the loaded one) and gives it the right name. False: a file is still locked. */
    static boolean clean(Path loaded) {
        Path dir = loaded.toAbsolutePath().getParent();
        if (!modsFolder(dir)) return true;
        Jar best = read(loaded);
        if (best == null) return !Files.exists(loaded);
        List<Jar> all = others(best);
        all.add(best);
        for (Jar j : all) if (j.build() > best.build()) best = j;
        boolean ok = true;
        for (Jar j : all) {
            if (j == best) continue;
            try { Files.deleteIfExists(j.file()); System.out.println("old file deleted: " + j.file().getFileName()); }
            catch (Exception e) { ok = false; }
        }
        String now = best.file().getFileName().toString(), nice = niceName(now);
        if (ok && !nice.equals(now)) {
            try {
                Path to = best.file().resolveSibling(nice);
                if (!Files.exists(to)) { Files.move(best.file(), to); System.out.println("renamed: " + nice); }
            } catch (Exception e) { ok = false; }
        }
        return ok;
    }

    /** Puts the new jar in and deletes the old ones. The new one goes in first, so there is never a moment without the mod. */
    static boolean install(Path old, Path neu, Path target, Path pend) {
        target = target.resolveSibling(niceName(target.getFileName().toString()));
        try {
            if (Files.exists(neu)) Files.move(neu, target, StandardCopyOption.REPLACE_EXISTING);
            if (!Files.exists(target)) return false;
            if (!old.toAbsolutePath().equals(target.toAbsolutePath())) Files.deleteIfExists(old);
            Files.deleteIfExists(pend);
        } catch (Exception e) {
            return false;
        }
        return clean(target);
    }

    public static void main(String[] a) throws Exception {
        long pid = Long.parseLong(a[0]);
        ProcessHandle.of(pid).ifPresent(p -> {
            try { p.onExit().get(); } catch (Exception ignored) {}
        });
        boolean only = a[1].equals("clean");
        for (int i = 0; i < 120; i++) {   // up to one minute: the file can stay locked a moment after the game ended
            if (only ? clean(Path.of(a[2])) : install(Path.of(a[1]), Path.of(a[2]), Path.of(a[3]), Path.of(a[4]))) {
                System.out.println("XLetxzX Visual´s: done");
                return;
            }
            Thread.sleep(500);
        }
        System.out.println("XLetxzX Visual´s: not finished (file locked).");
    }
}
