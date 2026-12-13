package de.xletxzx.visuals;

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
            case ExtrasPanel.TITLE: return new String[]{"title"};
            case ExtrasPanel.ITEMHL: return new String[]{"ihl"};
            case ExtrasPanel.SHIELD: return new String[]{"shield"};
            case ExtrasPanel.PHYS: return new String[]{"phys"};
            case ExtrasPanel.LOOT: return new String[]{"loot"};
            case ExtrasPanel.DISC: return new String[]{"dc"};
            case ExtrasPanel.NEA: return new String[]{"nea"};
            case ExtrasPanel.DROPS: return new String[]{"glow", "loot"};
            case ExtrasPanel.SCHAT: return new String[]{"schat"};
            case ExtrasPanel.GLOWH: return new String[]{"glowH"};
            case ExtrasPanel.INVSEE: return new String[]{"invsee"};
            case ExtrasPanel.DROPT: return new String[]{"dropT"};
            case ExtrasPanel.ZOOM: return new String[]{"zm"};
            case ExtrasPanel.CLEANF3: return new String[]{"f3"};
            case ExtrasPanel.BLUR: case ExtrasPanel.SATU: return new String[]{"post"};
            case ExtrasPanel.CPVP: case ExtrasPanel.POP: case ExtrasPanel.HAND: case ExtrasPanel.CHAMS: return new String[]{"cpvp"};
            case ExtrasPanel.OPAC: return new String[]{"opac"};
            case ExtrasPanel.VIEWMODEL: return new String[]{"vm"};
            case ExtrasPanel.SPOTIFY: return new String[]{"lyr"};
            case ExtrasPanel.KILL: return new String[]{"kill"};
            case ExtrasPanel.EFFECTS: return new String[]{"kill", "effects"};
            case ExtrasPanel.SOUNDS: return new String[]{"snd"};
            default: return null;
        }
    }

    // ---------------------------------------------------------------- short codes (XS2): only what differs from the defaults
    /** Prefix of the short codes. Old XSP1 / XSM1 codes still work. */
    static final String SHORT = "XS2:";

    private static JsonObject defaults() { return JsonParser.parseString(Config.toJson(new Config())).getAsJsonObject(); }

    /** Only the values of cur that are not the same as in def (objects go deeper, everything else as a whole). */
    private static JsonObject diff(JsonObject cur, JsonObject def) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, com.google.gson.JsonElement> e : cur.entrySet()) {
            com.google.gson.JsonElement d = def == null ? null : def.get(e.getKey());
            com.google.gson.JsonElement v = e.getValue();
            if (v.equals(d)) continue;
            if (v.isJsonObject() && d != null && d.isJsonObject()) {
                JsonObject sub = diff(v.getAsJsonObject(), d.getAsJsonObject());
                if (sub.size() > 0) out.add(e.getKey(), sub);
            } else out.add(e.getKey(), v);
        }
        return out;
    }

    /** Puts every value of src into dst (objects merged deeper). */
    private static void merge(JsonObject dst, JsonObject src) {
        for (Map.Entry<String, com.google.gson.JsonElement> e : src.entrySet()) {
            com.google.gson.JsonElement d = dst.get(e.getKey());
            if (e.getValue().isJsonObject() && d != null && d.isJsonObject()) merge(d.getAsJsonObject(), e.getValue().getAsJsonObject());
            else dst.add(e.getKey(), e.getValue());
        }
    }

    /** Strongest compression without any header, then URL-safe Base64. */
    private static String pack(String s) {
        java.util.zip.Deflater d = new java.util.zip.Deflater(java.util.zip.Deflater.BEST_COMPRESSION, true);
        d.setInput(s.getBytes(StandardCharsets.UTF_8));
        d.finish();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        while (!d.finished()) bo.write(buf, 0, d.deflate(buf));
        d.end();
        return SHORT + Base64.getUrlEncoder().withoutPadding().encodeToString(bo.toByteArray());
    }

    private static JsonObject unpack(String code) throws Exception {
        byte[] b = Base64.getUrlDecoder().decode(code.substring(SHORT.length()));
        java.util.zip.Inflater in = new java.util.zip.Inflater(true);
        in.setInput(b);
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        while (!in.finished()) { int n = in.inflate(buf); if (n == 0 && (in.needsInput() || in.needsDictionary())) break; bo.write(buf, 0, n); }
        in.end();
        return JsonParser.parseString(bo.toString(StandardCharsets.UTF_8)).getAsJsonObject();
    }

    /** Short code of a preset JSON ({v, color, textures, config, mix}). */
    private static String shortPreset(JsonObject o) {
        JsonObject s = new JsonObject();
        s.addProperty("k", "p");
        if (o.has("color")) s.add("c", o.get("color"));
        if (o.has("textures") && o.get("textures").getAsBoolean()) s.addProperty("t", true);
        JsonObject cfg = o.getAsJsonObject("config");
        for (String k : new String[]{"mix", "installedPacks", "favTiles", "editPack", "presetLast", "presetDefault"}) cfg.remove(k);
        s.add("d", diff(cfg, defaults()));
        if (o.has("mix") && s.has("t")) {
            JsonObject m = new JsonObject();   // a code is shared with others: only file names, no folders of this PC
            for (Map.Entry<String, com.google.gson.JsonElement> e : o.getAsJsonObject("mix").entrySet()) {
                String f = e.getValue().getAsString();
                m.addProperty(e.getKey(), f.startsWith("ext:") ? f.substring(f.lastIndexOf('/') + 1) : f);
            }
            s.add("m", m);
        }
        return pack(s.toString());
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
            JsonObject def = defaults();
            JsonObject d = new JsonObject();
            for (String k : keys) if (all.has(k)) d.add(k, all.get(k));
            JsonObject o = new JsonObject();
            o.addProperty("k", "m");
            o.addProperty("n", name);
            o.add("s", GSON.toJsonTree(keys));          // which settings the page has (they go back to default first)
            o.add("d", diff(d, def));
            return pack(o.toString());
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
        if (t.startsWith(SHORT)) {
            try {
                JsonObject o = unpack(t);
                if ("m".equals(o.has("k") ? o.get("k").getAsString() : "")) {
                    // one Extras page: its settings go back to default, then the code's changes go on top
                    java.util.Set<String> allowed = new java.util.HashSet<>();
                    for (int tab = 0; tab < 64; tab++) { String[] k = moduleKeys(tab); if (k != null) java.util.Collections.addAll(allowed, k); }
                    JsonObject all = JsonParser.parseString(Config.toJson(Config.get())).getAsJsonObject();
                    JsonObject def = defaults();
                    int n = 0;
                    if (o.has("s")) for (com.google.gson.JsonElement k : o.getAsJsonArray("s")) {
                        String key = k.getAsString();
                        if (allowed.contains(key) && def.has(key)) { all.add(key, def.get(key).deepCopy()); n++; }
                    }
                    JsonObject d = o.has("d") ? o.getAsJsonObject("d") : new JsonObject();
                    JsonObject part = new JsonObject();
                    for (Map.Entry<String, com.google.gson.JsonElement> e : d.entrySet()) if (allowed.contains(e.getKey())) { part.add(e.getKey(), e.getValue()); n++; }
                    merge(all, part);
                    Config c = Config.fromJson(all.toString());
                    if (c == null || n == 0) return "That code does not work.";
                    Config.restore(c);
                    try { Tweaks.apply(); } catch (Throwable ignored) {}
                    return "Applied: " + (o.has("n") ? o.get("n").getAsString() : "settings");
                }
            } catch (Exception e) {
                return "That code does not work.";
            }
        }
        if (t.startsWith("XSM1:")) {
            try {
                JsonObject o = JsonParser.parseString(ungz(t.substring(5))).getAsJsonObject();
                JsonObject d = o.getAsJsonObject("data");
                java.util.Set<String> allowed = new java.util.HashSet<>();
                for (int tab = 0; tab < 64; tab++) { String[] k = moduleKeys(tab); if (k != null) java.util.Collections.addAll(allowed, k); }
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
        String n = importText(t.startsWith("XSP1:") || t.startsWith(SHORT) ? t : text.trim());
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
            return shortPreset(JsonParser.parseString(Files.readString(dir().resolve(name + ".json"))).getAsJsonObject());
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
            return shortPreset(wrap(0xFF8B3DFF, false));
        } catch (Exception e) {
            return null;
        }
    }

    /** Imports a share code or a preset file text; returns the new name or null. */
    static String importText(String text) {
        try {
            String t = text == null ? "" : text.trim();
            String json;
            if (t.startsWith(SHORT)) {
                // short code: defaults + the changes in the code -> a normal preset file
                JsonObject s = unpack(t);
                if (!"p".equals(s.has("k") ? s.get("k").getAsString() : "")) return null;
                JsonObject cfg = defaults();
                if (s.has("d")) merge(cfg, s.getAsJsonObject("d"));
                JsonObject o = new JsonObject();
                o.addProperty("v", 1);
                o.add("color", s.has("c") ? s.get("c") : new com.google.gson.JsonPrimitive(0xFF8B3DFF));
                o.addProperty("textures", s.has("t") && s.has("m"));
                o.add("config", cfg);
                if (s.has("m")) o.add("mix", s.get("m"));
                json = o.toString();
            } else if (t.startsWith("XSP1:")) {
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
