package de.xletxzx.visuals;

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

    /** "Pack" that stands for Minecraft's own textures (never the ones of an active resource pack). */
    static final String VANILLA = ":vanilla:";

    private static byte[] vanilla(String path) {
        byte[] b = vanilla0(path);
        if (b == null || !path.endsWith("textures/item/splash_potion.png")) return b;
        // the bottle and the liquid are two pictures, the game puts them together and colours the liquid
        try {
            byte[] liquid = vanilla0("assets/minecraft/textures/item/potion_overlay.png");
            if (liquid == null) return b;
            var bottle = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(b));
            var over = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(liquid));
            int w = bottle.getWidth(), h = bottle.getHeight();
            var out = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int c = bottle.getRGB(x, y), o = x < over.getWidth() && y < over.getHeight() ? over.getRGB(x, y) : 0;
                if ((o >>> 24) > 0 && (c >>> 24) < 255) {   // liquid (red like healing) behind the bottle
                    int t = (o & 0xFF000000) | (((o >> 16) & 255) * 0xF8 / 255) << 16 | (((o >> 8) & 255) * 0x24 / 255) << 8 | (o & 255) * 0x23 / 255;
                    float a = (c >>> 24) / 255f;
                    int r = Math.round(((c >> 16) & 255) * a + ((t >> 16) & 255) * (1 - a)), g = Math.round(((c >> 8) & 255) * a + ((t >> 8) & 255) * (1 - a)), bl = Math.round((c & 255) * a + (t & 255) * (1 - a));
                    c = (Math.max(c >>> 24, o >>> 24) << 24) | r << 16 | g << 8 | bl;
                }
                out.setRGB(x, y, c);
            }
            var bo = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(out, "png", bo);
            return bo.toByteArray();
        } catch (Throwable t) { return b; }
    }

    private static byte[] vanilla0(String path) {
        String in = path.startsWith("assets/minecraft/") ? path.substring(17) : path;
        try (InputStream s = net.minecraft.client.Minecraft.class.getResourceAsStream("/assets/minecraft/" + in)) {   // straight from the game
            if (s != null) return s.readAllBytes();
        } catch (Throwable ignored) {}
        try {
            var res = Tweaks.vanilla(net.minecraft.client.Minecraft.getInstance().getResourceManager(), in);
            if (res != null && "vanilla".equals(res.sourcePackId())) try (InputStream s = res.open()) { return s.readAllBytes(); }
        } catch (Throwable ignored) {}
        return null;
    }

    /** Where a pack really is on disk. */
    static Path location(String pack) {
        PackManager.Pack p = PackManager.get(pack);
        if (p != null && p.real != null) return p.real;
        if (pack.startsWith("ext:")) return Path.of(pack.substring(4));
        Path own = PackManager.dir().resolve(pack);
        if (!Files.exists(own) && !pack.contains("/")) {   // from a shared code: only the file name is known
            for (PackManager.Pack x : PackManager.packs) if (x.real != null && x.real.getFileName().toString().equals(pack)) return x.real;
        }
        return own;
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
        if (VANILLA.equals(pack)) return vanilla(path);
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
