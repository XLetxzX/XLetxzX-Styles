package de.xletxzx.styles;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Reads single files from resource packs (folders or ZIPs, also packs in a sub folder of the zip). */
final class PackFiles {
    private PackFiles() {}

    /** Where a pack really is on disk. */
    static Path location(String pack) {
        PackManager.Pack p = PackManager.get(pack);
        if (p != null && p.real != null) return p.real;
        if (pack.startsWith("ext:")) return Path.of(pack.substring(4));
        return PackManager.dir().resolve(pack);
    }

    static String prefix(String pack) {
        PackManager.Pack p = PackManager.get(pack);
        return p == null ? "" : p.prefix;
    }

    /**
     * Older file names that mean the same texture: many packs still use the glint names from before 1.19.4 /
     * 1.20.5. Minecraft 1.21.11 only loads the new names, so TXT reads the old ones and saves them under the new.
     */
    private static final Map<String, String[]> ALIASES = new HashMap<>();
    static {
        String m = "assets/minecraft/textures/misc/";
        // old names: enchanted_item_glint (up to 1.19.3) was used for items AND armour;
        // enchanted_entity_glint was the old name of enchanted_glint_entity
        ALIASES.put(m + "enchanted_glint_armor.png", new String[]{m + "enchanted_glint_entity.png", m + "enchanted_item_glint.png"});
        ALIASES.put(m + "enchanted_glint_item.png", new String[]{m + "enchanted_item_glint.png"});
        ALIASES.put(m + "enchanted_glint_entity.png", new String[]{m + "enchanted_entity_glint.png"});
        ALIASES.put(m + "enchanted_glint_armor.png.mcmeta", new String[]{m + "enchanted_glint_entity.png.mcmeta", m + "enchanted_item_glint.png.mcmeta"});
        ALIASES.put(m + "enchanted_glint_item.png.mcmeta", new String[]{m + "enchanted_item_glint.png.mcmeta"});
        ALIASES.put(m + "enchanted_glint_entity.png.mcmeta", new String[]{m + "enchanted_entity_glint.png.mcmeta"});
    }

    /** Other names the file can have in older packs (never null). */
    static String[] aliases(String path) { return ALIASES.getOrDefault(path, new String[0]); }

    /** path is relative to the pack root; also finds the file under an older name (see ALIASES). */
    static byte[] read(String pack, String path) {
        byte[] b = readExact(pack, path);
        if (b != null) return b;
        for (String alt : aliases(path)) {
            b = readExact(pack, alt);
            if (b != null) return b;
        }
        return null;
    }

    /** path is relative to the pack root, e.g. "pack.png" or "assets/minecraft/textures/item/totem_of_undying.png". */
    private static byte[] readExact(String pack, String path) {
        try {
            Path f = location(pack);
            String full = prefix(pack) + path;
            if (Files.isDirectory(f)) {
                Path p = f.resolve(full);
                return Files.exists(p) ? Files.readAllBytes(p) : null;
            }
            try (ZipFile z = PackManager.openZip(f)) {
                ZipEntry e = z.getEntry(full);
                if (e == null) return null;
                try (InputStream in = z.getInputStream(e)) { return in.readAllBytes(); }
            }
        } catch (Exception e) {
            return null;
        }
    }

    /** Plain text description from pack.mcmeta (formatting codes removed). */
    static String description(String pack) {
        byte[] b = read(pack, "pack.mcmeta");
        if (b == null) return "";
        try {
            JsonObject o = JsonParser.parseString(new String(b, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("pack");
            return clean(text(o.get("description")));
        } catch (Exception e) {
            return "";
        }
    }

    private static String text(JsonElement e) {
        if (e == null || e.isJsonNull()) return "";
        if (e.isJsonPrimitive()) return e.getAsString();
        if (e.isJsonArray()) {
            StringBuilder sb = new StringBuilder();
            for (JsonElement x : (JsonArray) e) sb.append(text(x));
            return sb.toString();
        }
        JsonObject o = e.getAsJsonObject();
        StringBuilder sb = new StringBuilder(o.has("text") ? o.get("text").getAsString() : "");
        if (o.has("extra")) sb.append(text(o.get("extra")));
        return sb.toString();
    }

    static String clean(String s) {
        return s.replaceAll("§.", "").replace('\n', ' ').trim();
    }
}
