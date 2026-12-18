package de.xletxzx.visuals;

import net.fabricmc.loader.api.FabricLoader;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Textures that come with the mod (totems, pearls, swords ... in many colours). They are only offered in TXT,
 * they are no resource packs: they never show up in the pack list. Inside the jar they are one zip
 * (xletxzx_pre/preinstalled.zip, made by tools/make-preinstalled.ps1); it is unpacked once into the cache folder.
 */
final class Preinstalled {
    private Preinstalled() {}

    /** Start of the id of a preinstalled texture set in the TXT choices, e.g. "pre:totem/Totem blau". */
    static final String PREFIX = "pre:";

    static boolean is(String file) { return file != null && file.startsWith(PREFIX); }

    private static Path root() { return FabricLoader.getInstance().getGameDir().resolve("xletxzx_cache").resolve("preinstalled"); }

    /** German words in the set names -> English (used when the game / mod language is not German). */
    private static final java.util.Map<String, String> EN = java.util.Map.ofEntries(
        java.util.Map.entry("animiert", "Animated"), java.util.Map.entry("hellgrün", "Light Green"), java.util.Map.entry("pink", "Pink"),
        java.util.Map.entry("hellblau", "Light Blue"), java.util.Map.entry("hellgrau", "Light Gray"), java.util.Map.entry("türkis", "Turquoise"),
        java.util.Map.entry("schwarz", "Black"), java.util.Map.entry("weiß", "White"), java.util.Map.entry("violett", "Violet"),
        java.util.Map.entry("grün", "Green"), java.util.Map.entry("braun", "Brown"), java.util.Map.entry("dunkelgrün", "Dark Green"),
        java.util.Map.entry("beige", "Beige"), java.util.Map.entry("blau", "Blue"), java.util.Map.entry("gelb", "Yellow"),
        java.util.Map.entry("grau", "Gray"), java.util.Map.entry("dunkelrot", "Dark Red"), java.util.Map.entry("flieder", "Lilac"),
        java.util.Map.entry("oliv", "Olive"), java.util.Map.entry("lila", "Purple"), java.util.Map.entry("rot", "Red"),
        java.util.Map.entry("orange", "Orange"), java.util.Map.entry("petrol", "Teal"), java.util.Map.entry("magenta", "Magenta"),
        java.util.Map.entry("limette", "Lime"), java.util.Map.entry("koralle", "Coral"), java.util.Map.entry("lachs", "Salmon"),
        java.util.Map.entry("himmelblau", "Sky Blue"), java.util.Map.entry("mint", "Mint"), java.util.Map.entry("marineblau", "Navy Blue"),
        java.util.Map.entry("feuer", "Fire"), java.util.Map.entry("enderglühen", "Ender Glow"), java.util.Map.entry("eis", "Ice"),
        java.util.Map.entry("blaulicht", "Police Lights"), java.util.Map.entry("lava", "Lava"), java.util.Map.entry("amethyst", "Amethyst"),
        java.util.Map.entry("blut", "Blood"), java.util.Map.entry("kupfer", "Copper"), java.util.Map.entry("donner", "Thunder"),
        java.util.Map.entry("candy", "Candy"), java.util.Map.entry("frühling", "Spring"), java.util.Map.entry("toxisch", "Toxic"),
        java.util.Map.entry("sternenhimmel", "Starry Sky"), java.util.Map.entry("weihnachten", "Christmas"), java.util.Map.entry("rubin", "Ruby"),
        java.util.Map.entry("saphir", "Sapphire"), java.util.Map.entry("schatten", "Shadow"), java.util.Map.entry("sonnenuntergang", "Sunset"),
        java.util.Map.entry("smaragd", "Emerald"), java.util.Map.entry("polarlicht", "Aurora"), java.util.Map.entry("goldglanz", "Gold Shine"),
        java.util.Map.entry("neon", "Neon"), java.util.Map.entry("galaxie", "Galaxy"), java.util.Map.entry("gift", "Poison"),
        java.util.Map.entry("herbst", "Autumn"), java.util.Map.entry("kirschblüte", "Cherry Blossom"), java.util.Map.entry("ozean", "Ocean"));

    /** The name to show: German as it is in German, else every German word in English, every word with a capital letter. */
    static String display(String name) {
        String lc = "";
        try { lc = net.minecraft.client.Minecraft.getInstance().options.languageCode; } catch (Throwable ignored) {}
        boolean de = lc != null && lc.toLowerCase(java.util.Locale.ROOT).startsWith("de");
        StringBuilder b = new StringBuilder();
        for (String wd : name.split("[ _]+")) {
            if (wd.isEmpty()) continue;
            String low = wd.toLowerCase(java.util.Locale.ROOT);
            String o = !de && EN.containsKey(low) ? EN.get(low)
                : (de ? wd.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + wd.substring(1)
                      : low.equals("xp") || low.equals("tnt") ? low.toUpperCase(java.util.Locale.ROOT)
                      : low.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + low.substring(1));
            if (b.length() > 0) b.append(' ');
            b.append(o);
        }
        return b.toString();
    }

    /** All preinstalled sets (slow the first time: call it off the render thread). Never null. */
    static List<PackManager.Pack> packs() {
        List<PackManager.Pack> out = new ArrayList<>();
        try (InputStream in = Preinstalled.class.getResourceAsStream("/xletxzx_pre/preinstalled.bin")) {
            if (in == null) return out;
            byte[] zip = in.readAllBytes();
            CRC32 crc = new CRC32();
            crc.update(zip);
            String stamp = Long.toHexString(crc.getValue()) + "_" + zip.length;
            Path root = root(), mark = root.resolve("stamp.txt");
            if (!Files.exists(mark) || !Files.readString(mark).trim().equals(stamp)) unpack(zip, root, stamp);
            Path names = root.resolve("names.txt");
            if (!Files.exists(names)) return out;
            for (String line : Files.readAllLines(names, StandardCharsets.UTF_8)) {
                String[] p = line.split("\t");
                if (p.length < 3) continue;
                Path dir = root.resolve(p[0]);
                if (!Files.isDirectory(dir)) continue;
                PackManager.Pack pk = new PackManager.Pack();
                pk.file = PREFIX + p[1] + "/" + p[2];
                pk.name = p[2];
                pk.folder = p[1];
                pk.cat = "Other";
                pk.dir = true;
                pk.real = dir;
                pk.pre = true;
                out.add(pk);
            }
        } catch (Exception e) {
            System.err.println("[XLetxzX] Preinstalled textures failed: " + e);
        }
        return out;
    }

    private static void unpack(byte[] zip, Path root, String stamp) throws Exception {
        if (Files.exists(root)) {
            try (Stream<Path> s = Files.walk(root)) {
                for (Path p : (Iterable<Path>) s.sorted(Comparator.reverseOrder())::iterator) Files.deleteIfExists(p);
            }
        }
        Files.createDirectories(root);
        Path base = root.toAbsolutePath().normalize();
        // preinstalled.bin (tools/PreinstalledPack.java): names.txt, every file once, then "pNNN/textures/..." -> file
        try (java.io.DataInputStream d = new java.io.DataInputStream(new ByteArrayInputStream(zip))) {
            byte[] magic = new byte[5];
            d.readFully(magic);
            if (!"XPRE1".equals(new String(magic, StandardCharsets.US_ASCII))) throw new java.io.IOException("bad preinstalled.bin");
            byte[] names = new byte[d.readInt()];
            d.readFully(names);
            Files.write(base.resolve("names.txt"), names);
            byte[][] blobs = new byte[d.readInt()][];
            for (int i = 0; i < blobs.length; i++) { blobs[i] = new byte[d.readInt()]; d.readFully(blobs[i]); }
            int n = d.readInt();
            for (int i = 0; i < n; i++) {
                String p = d.readUTF();
                int b = d.readInt();
                int s = p.indexOf('/');
                if (s < 0 || b < 0 || b >= blobs.length) continue;
                Path dst = base.resolve(p.substring(0, s) + "/assets/minecraft/" + p.substring(s + 1)).normalize();
                if (!dst.startsWith(base)) continue;   // never outside the folder
                Files.createDirectories(dst.getParent());
                Files.write(dst, blobs[b]);
            }
        }
        Files.writeString(root.resolve("stamp.txt"), stamp);
    }
}
