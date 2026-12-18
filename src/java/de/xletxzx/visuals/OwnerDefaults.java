package de.xletxzx.visuals;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * The owner's settings as the start settings for every player (made by tools/make-defaults.ps1, without Protection /
 * online counter, own packs, own pictures, presets, language and menu key). Taken over one time per DEF_VER: by new
 * players and by everyone after the update. A setting that cannot be read is skipped, the player's one stays.
 */
public final class OwnerDefaults {
    /** Raise this to give the owner's settings to everyone again. */
    public static final int DEF_VER = 1;

    private OwnerDefaults() {}

    /** Puts the settings of /xletxzx_defaults/<name> into target. Objects are merged one level deep. */
    public static void apply(Object target, String name, Gson gson) {
        JsonObject d;
        try (InputStream in = OwnerDefaults.class.getResourceAsStream("/xletxzx_defaults/" + name)) {
            if (in == null) return;
            d = JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            System.err.println("[XLetxzX] start settings not readable: " + e);
            return;
        }
        JsonObject cur = gson.toJsonTree(target).getAsJsonObject();
        int ok = 0;
        for (Map.Entry<String, JsonElement> e : d.entrySet()) {
            try {
                Field f = target.getClass().getField(e.getKey());
                if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) continue;
                JsonElement v = e.getValue();
                JsonElement old = cur.get(e.getKey());
                if (v.isJsonObject() && old != null && old.isJsonObject()) {
                    JsonObject m = old.getAsJsonObject().deepCopy();
                    for (Map.Entry<String, JsonElement> s : v.getAsJsonObject().entrySet()) m.add(s.getKey(), s.getValue());
                    v = m;
                }
                Object val = gson.fromJson(v, f.getGenericType());
                if (val != null || !f.getType().isPrimitive()) { f.set(target, val); ok++; }
            } catch (Throwable t) {
                System.err.println("[XLetxzX] start setting skipped: " + e.getKey() + " (" + t + ")");
            }
        }
        System.out.println("[XLetxzX] start settings taken over: " + ok + " of " + d.size() + " (" + name + ")");
    }
}
