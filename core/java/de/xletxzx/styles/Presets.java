package de.xletxzx.styles;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Saved setups: all EXTRAS settings under one name (and, if wanted, the picked textures). */
final class Presets {
    static final class Entry {
        String name;
        int color = 0xFF8B3DFF;
        boolean textures;
        int modules;
    }

    private static final Gson GSON = new Gson();
    private static List<Entry> cache;

    private Presets() {}

    static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("xletxzx_presets"); }

    static void refresh() { cache = null; }

    // ---------------------------------------------------------------- module codes (one Extras page)
    /** Which settings belong to which Extras page. */
    private static String[] moduleKeys(int tab) {
        switch (tab) {
            case ExtrasPanel.HUD: return new String[]{"hud", "keys"};
            case ExtrasPanel.FEATURES: return new String[]{"fx"};
            case ExtrasPanel.TWEAKS: return new String[]{"tweaks"};
            case ExtrasPanel.PERF: return new String[]{"perf"};
            case ExtrasPanel.BLOCK: return new String[]{"hl"};
            case ExtrasPanel.FONTS: return new String[]{"font", "fontItalic", "fontUnderline", "fontBold"};
            case ExtrasPanel.CROSS: return new String[]{"cross"};
            case ExtrasPanel.HIT: return new String[]{"hit"};
            case ExtrasPanel.NICK: return new String[]{"nick"};
            case ExtrasPanel.NAMES: return new String[]{"names"};
            case ExtrasPanel.SCORE: return new String[]{"sb"};
            case ExtrasPanel.DURA: return new String[]{"dur"};
            case ExtrasPanel.PARTS: return new String[]{"parts"};
            case ExtrasPanel.ARMORT: return new String[]{"armorHud"};
            case ExtrasPanel.GLOWT: return new String[]{"glow"};
            case ExtrasPanel.CHATK: return new String[]{"chatKeys"};
            case ExtrasPanel.COS: return new String[]{"cos"};
            case ExtrasPanel.AURA: return new String[]{"trail"};
            case ExtrasPanel.ITEMHL: return new String[]{"ihl"};
            case ExtrasPanel.SHIELD: return new String[]{"shield"};
            case ExtrasPanel.PHYS: return new String[]{"phys"};
            case ExtrasPanel.BLUR: case ExtrasPanel.SATU: return new String[]{"post"};
            case ExtrasPanel.CPVP: case ExtrasPanel.POP: case ExtrasPanel.HAND: case ExtrasPanel.CHAMS: return new String[]{"cpvp"};
            case ExtrasPanel.OPAC: return new String[]{"opac"};
            case ExtrasPanel.VIEWMODEL: return new String[]{"vm"};
            case ExtrasPanel.SPOTIFY: return new String[]{"lyr"};
            case ExtrasPanel.KILL: return new String[]{"kill"};
            default: return null;
        }
    }

    private static String gz(String s) throws Exception {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        try (GZIPOutputStream g = new GZIPOutputStream(bo)) { g.write(s.getBytes(StandardCharsets.UTF_8)); }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bo.toByteArray());
    }

    private static String ungz(String s) throws Exception {
        byte[] b = Base64.getUrlDecoder().decode(s.trim());
        try (GZIPInputStream g = new GZIPInputStream(new ByteArrayInputStream(b))) { return new String(g.readAllBytes(), StandardCharsets.UTF_8); }
    }

    /** The settings of one Extras page as a code ("XSM1:..."), or null. */
    static String moduleCode(int tab, String name) {
        String[] keys = moduleKeys(tab);
        if (keys == null) return null;
        try {
            JsonObject all = JsonParser.parseString(Config.toJson(Config.get())).getAsJsonObject();
            JsonObject d = new JsonObject();
            for (String k : keys) if (all.has(k)) d.add(k, all.get(k));
            JsonObject o = new JsonObject();
            o.addProperty("v", 1);
            o.addProperty("module", name);
            o.add("data", d);
            return "XSM1:" + gz(o.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Uses a code that was pasted on the Presets page: a page code (XSM1) changes only that page's settings,
     * a preset code (XSP1) or preset file text is saved as a new preset. Returns a message for the player.
     */
    static String useCode(String text) {
        String t = text == null ? "" : text.trim().replaceAll("\\s+", "");
        if (t.isEmpty()) return "Type or paste a code first.";
        if (t.startsWith("XSM1:")) {
            try {
                JsonObject o = JsonParser.parseString(ungz(t.substring(5))).getAsJsonObject();
                JsonObject d = o.getAsJsonObject("data");
                java.util.Set<String> allowed = new java.util.HashSet<>();
                for (int tab = 0; tab < 40; tab++) { String[] k = moduleKeys(tab); if (k != null) java.util.Collections.addAll(allowed, k); }
                JsonObject all = JsonParser.parseString(Config.toJson(Config.get())).getAsJsonObject();
                int n = 0;
                for (Map.Entry<String, com.google.gson.JsonElement> e : d.entrySet()) if (allowed.contains(e.getKey())) { all.add(e.getKey(), e.getValue()); n++; }
                Config c = Config.fromJson(all.toString());
                if (c == null || n == 0) return "That code does not work.";
                Config.restore(c);
                try { Tweaks.apply(); } catch (Throwable ignored) {}
                return "Applied: " + (o.has("module") ? o.get("module").getAsString() : "settings");
            } catch (Exception e) {
                return "That code does not work.";
            }
        }
        String n = importText(t.startsWith("XSP1:") ? t : text.trim());
        return n != null ? "New preset: " + n : "That code does not work.";
    }

    static List<Entry> list() {
        if (cache != null) return cache;
        List<Entry> out = new ArrayList<>();
        try {
            if (Files.isDirectory(dir()))
                try (Stream<Path> s = Files.list(dir())) {
                    List<Path> files = new ArrayList<>();
                    s.filter(p -> p.getFileName().toString().endsWith(".json")).sorted().forEach(files::add);
                    for (Path p : files) {
                        try {
                            JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
                            Entry e = new Entry();
                            String fn = p.getFileName().toString();
                            e.name = fn.substring(0, fn.length() - 5);
                            if (o.has("color")) e.color = o.get("color").getAsInt();
                            if (o.has("textures")) e.textures = o.get("textures").getAsBoolean();
                            Config c = Config.fromJson(o.get("config").toString());
                            if (c != null && c.hud != null) for (Config.Hud h : c.hud.values()) if (h.on) e.modules++;
                            out.add(e);
                        } catch (Exception ignored) {}
                    }
                }
        } catch (Exception ignored) {}
        cache = out;
        return out;
    }

    private static String safe(String n) {
        String s = n.replaceAll("[\\\\/:*?\"<>|]", "").trim();
        return s.isEmpty() ? "Preset" : (s.length() > 32 ? s.substring(0, 32) : s);
    }

    private static JsonObject wrap(int color, boolean textures) {
        JsonObject o = new JsonObject();
        o.addProperty("v", 1);
        o.addProperty("color", color);
        o.addProperty("textures", textures);
        o.add("config", JsonParser.parseString(Config.toJson(Config.get())));
        if (textures) o.add("mix", GSON.toJsonTree(new LinkedHashMap<>(Config.get().mix)));
        return o;
    }

    /** Saves the current setup; returns the final name or null. */
    static String save(String name, int color, boolean textures) {
        try {
            Files.createDirectories(dir());
            String base = safe(name), n = base;
            int i = 2;
            while (Files.exists(dir().resolve(n + ".json"))) n = base + " " + i++;
            Files.writeString(dir().resolve(n + ".json"), wrap(color, textures).toString());
            refresh();
            return n;
        } catch (Exception e) {
            return null;
        }
    }

    static void delete(String name) {
        try { Files.deleteIfExists(dir().resolve(name + ".json")); } catch (Exception ignored) {}
        Config c = Config.get();
        if (name.equals(c.presetDefault)) c.presetDefault = "";
        if (name.equals(c.presetLast)) c.presetLast = "";
        Config.save();
        refresh();
    }

    static boolean apply(String name) {
        try {
            JsonObject o = JsonParser.parseString(Files.readString(dir().resolve(name + ".json"))).getAsJsonObject();
            Config n = Config.fromJson(o.get("config").toString());
            if (n == null) return false;
            boolean tex = o.has("textures") && o.get("textures").getAsBoolean() && o.has("mix");
            Map<String, String> mix = null;
            if (tex) {
                mix = new LinkedHashMap<>();
                for (Map.Entry<String, com.google.gson.JsonElement> e : o.getAsJsonObject("mix").entrySet()) mix.put(e.getKey(), e.getValue().getAsString());
            }
            Config.restore(n);
            Config c = Config.get();
            if (mix != null) { c.mix.clear(); c.mix.putAll(mix); PacksPanel.syncMix(); }
            c.presetLast = name;
            Config.save();
            try { Tweaks.apply(); } catch (Throwable ignored) {}
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static String share(String name) {
        try {
            byte[] raw = Files.readAllBytes(dir().resolve(name + ".json"));
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            try (GZIPOutputStream gz = new GZIPOutputStream(bo)) { gz.write(raw); }
            return "XSP1:" + Base64.getUrlEncoder().withoutPadding().encodeToString(bo.toByteArray());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * "All Presets": your whole current setup of the mod as one code (XSP1), without the TXT textures
     * (texture choices, installed packs and favourite tiles are left out).
     */
    static String allCode() {
        try {
            JsonObject o = wrap(0xFF8B3DFF, false);
            JsonObject cfg = o.getAsJsonObject("config");
            for (String k : new String[]{"mix", "installedPacks", "favTiles", "editPack", "presetLast", "presetDefault"}) cfg.remove(k);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            try (GZIPOutputStream gz = new GZIPOutputStream(bo)) { gz.write(o.toString().getBytes(StandardCharsets.UTF_8)); }
            return "XSP1:" + Base64.getUrlEncoder().withoutPadding().encodeToString(bo.toByteArray());
        } catch (Exception e) {
            return null;
        }
    }

    /** Imports a share code or a preset file text; returns the new name or null. */
    static String importText(String text) {
        try {
            String t = text == null ? "" : text.trim();
            String json;
            if (t.startsWith("XSP1:")) {
                byte[] b = Base64.getUrlDecoder().decode(t.substring(5));
                try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(b))) { json = new String(gz.readAllBytes(), StandardCharsets.UTF_8); }
            } else json = t;
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            if (!o.has("config") || Config.fromJson(o.get("config").toString()) == null) return null;
            Files.createDirectories(dir());
            String n = "Imported";
            int i = 2;
            while (Files.exists(dir().resolve(n + ".json"))) n = "Imported " + i++;
            Files.writeString(dir().resolve(n + ".json"), o.toString());
            refresh();
            return n;
        } catch (Exception e) {
            return null;
        }
    }

    /** At game start: apply the last or the default preset, as chosen. */
    static void startup() {
        Config c = Config.get();
        String n = c.presetStart == 1 ? c.presetLast : c.presetStart == 2 ? c.presetDefault : "";
        if (n != null && !n.isEmpty() && Files.exists(dir().resolve(n + ".json"))) apply(n);
    }
}
