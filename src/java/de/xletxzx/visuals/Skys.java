package de.xletxzx.visuals;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Extras > Skys: finds your own sky resource packs (OptiFine / MCPatcher sky format and FabricSkyboxes format).
 * The skies themselves are drawn by the separate mod Skyboxify (linked on the page), this page only finds the
 * sky packs and switches them on and off.
 */
final class Skys {
    private Skys() {}

    static final String SKYBOXIFY_URL = "https://modrinth.com/mod/skyboxify";

    /** Sky folders inside a pack ("assets/..."). */
    private static final String[] SKY_DIRS = {
        "assets/minecraft/optifine/sky/", "assets/minecraft/mcpatcher/sky/", "assets/fabricskyboxes/sky/"};

    /** pack file + size -> number of sky files (0 = no sky) */
    private static final Map<String, Integer> CACHE = new HashMap<>();
    static volatile List<PackManager.Pack> found = new ArrayList<>();
    static volatile Map<String, Integer> skyCount = new HashMap<>();
    static volatile boolean scanning, scanned;

    /** True when Skyboxify (or another mod that draws OptiFine skies) is installed. */
    static boolean skyboxify() {
        try {
            if (FabricLoader.getInstance().isModLoaded("skyboxify")) return true;
            for (ModContainer m : FabricLoader.getInstance().getAllMods()) {
                String id = m.getMetadata().getId().toLowerCase(Locale.ROOT), n = m.getMetadata().getName().toLowerCase(Locale.ROOT);
                if (id.contains("skyboxify") || n.contains("skyboxify")) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /** Other sky mods that also show these packs. */
    static String otherSkyMod() {
        String[][] mods = {{"fabricskyboxes", "FabricSkyBoxes"}, {"nuit", "Nuit"}, {"horizon", "Horizon"}, {"skyboxed", "Skyboxed"}};
        for (String[] m : mods) if (FabricLoader.getInstance().isModLoaded(m[0])) return m[1];
        return null;
    }

    /** Reads all packs again and looks for skies (in the background). */
    static void rescan() {
        if (scanning) return;
        scanning = true;
        Thread th = new Thread(() -> {
            try {
                PackManager.scan();
                List<PackManager.Pack> out = new ArrayList<>();
                Map<String, Integer> counts = new HashMap<>();
                for (PackManager.Pack p : PackManager.packs) {
                    int n = skies(p);
                    if (n > 0) { out.add(p); counts.put(p.file, n); }
                }
                skyCount = counts;
                found = out;
            } catch (Throwable t) {
                System.err.println("[XLetxzX] Sky scan failed: " + t);
            } finally {
                scanning = false;
                scanned = true;
            }
        }, "XLetxzX sky scan");
        th.setDaemon(true);
        th.start();
    }

    /** Number of sky files in a pack (0 = this pack has no sky). */
    private static int skies(PackManager.Pack p) {
        if (p.real == null) return 0;
        String key = p.real.toAbsolutePath() + "|" + p.size + "|" + p.prefix;
        synchronized (CACHE) { Integer c = CACHE.get(key); if (c != null) return c; }
        int n = 0;
        try {
            if (p.dir) {
                for (String d : SKY_DIRS) {
                    Path sky = p.real.resolve(p.prefix + d);
                    if (!Files.isDirectory(sky)) continue;
                    try (Stream<Path> s = Files.walk(sky, 6)) {
                        n += (int) s.filter(f -> isSkyFile(f.getFileName().toString())).count();
                    }
                }
            } else {
                try (ZipFile z = PackManager.openZip(p.real)) {
                    Enumeration<? extends ZipEntry> en = z.entries();
                    while (en.hasMoreElements()) {
                        String name = en.nextElement().getName();
                        if (!name.startsWith(p.prefix)) continue;
                        String rel = name.substring(p.prefix.length()).toLowerCase(Locale.ROOT);
                        for (String d : SKY_DIRS) {
                            if (rel.startsWith(d) && isSkyFile(rel)) { n++; break; }
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        synchronized (CACHE) { CACHE.put(key, n); }
        return n;
    }

    /** Sky description files: OptiFine "skyN.properties", FabricSkyboxes "*.json". */
    private static boolean isSkyFile(String n) {
        n = n.toLowerCase(Locale.ROOT);
        return n.endsWith(".properties") || n.endsWith(".json");
    }

    /** Switches one sky pack on; with "only one sky" every other sky pack goes off. */
    static void use(PackManager.Pack p, boolean on, boolean onlyOne) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        List<String> others = new ArrayList<>();
        if (on && onlyOne) for (PackManager.Pack o : found) if (o != p) others.add(o.id());
        mc.execute(() -> {   // one change, one reload
            net.minecraft.server.packs.repository.PackRepository repo = mc.getResourcePackRepository();
            repo.reload();
            List<String> before = new ArrayList<>(repo.getSelectedIds());
            List<String> sel = new ArrayList<>(before);
            sel.removeAll(others);
            sel.remove(p.id());
            if (on && repo.getAvailableIds().contains(p.id())) sel.add(p.id());   // on top
            if (!sel.equals(before)) {
                repo.setSelected(sel);
                mc.options.updateResourcePacks(repo);
            }
        });
    }
}
