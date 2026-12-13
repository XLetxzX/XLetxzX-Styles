package de.xletxzx.visuals;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Particles page: particle types you switched off are not made at all (so they also cost no FPS).
 * The chosen types are kept in a small set that is only rebuilt when the settings change.
 */
public final class Particles {
    private Particles() {}

    /** Groups shown with an item picture: {name, item, particle ids ...}. */
    static final String[][] GROUPS = {
        {"Mace smash", "mace", "dust_pillar", "gust", "small_gust", "gust_emitter_small", "gust_emitter_large"},
        {"Crits", "diamond_sword", "crit"},
        {"Enchanted hits", "enchanted_book", "enchanted_hit"},
        {"Sweep attack", "iron_sword", "sweep_attack"},
        {"Damage hearts", "red_dye", "damage_indicator"},
        {"Clouds / poof", "white_wool", "cloud", "poof"},
        {"Wind charge", "wind_charge", "gust", "small_gust", "gust_emitter_small", "gust_emitter_large"},
        {"Explosions", "tnt", "explosion", "explosion_emitter"},
        {"Totem pop", "totem_of_undying", "totem_of_undying"},
        {"Potion swirls", "potion", "entity_effect", "effect", "instant_effect", "witch"},
        {"Smoke", "campfire", "smoke", "large_smoke", "campfire_cosy_smoke", "campfire_signal_smoke", "white_smoke"},
        {"Fire / flames", "blaze_powder", "flame", "small_flame", "soul_fire_flame", "lava"},
        {"Water / rain", "water_bucket", "rain", "splash", "bubble", "bubble_pop", "dripping_water", "falling_water"},
        {"Hearts / love", "poppy", "heart"},
        {"Angry / happy villagers", "emerald", "angry_villager", "happy_villager"},
        {"Portal", "obsidian", "portal", "reverse_portal"},
        {"Ender", "ender_pearl", "portal", "dragon_breath"},
        {"Sculk", "sculk_sensor", "sculk_charge", "sculk_charge_pop", "sculk_soul", "shriek", "vibration"},
        {"Notes", "note_block", "note"},
        {"Snow", "snowball", "snowflake", "item_snowball"},
        {"Slime", "slime_ball", "item_slime", "item_cobweb"},
        {"Experience", "experience_bottle", "enchant"},
    };

    private static Set<ParticleType<?>> hidden = Collections.emptySet();
    private static int builtHash = Integer.MIN_VALUE;

    /** True when this particle type is switched off. Called for every new particle: only a set look-up. */
    public static boolean hidden(ParticleType<?> t) {
        Set<ParticleType<?>> h = hidden;
        return !h.isEmpty() && h.contains(t);
    }

    /** Every tick: rebuilds the set when the settings changed (cheap: only a hash of the map). */
    static void tick() {
        try {
            Map<String, Boolean> m = Config.get().parts.hidden;
            int hash = m.hashCode();
            if (hash == builtHash) return;
            builtHash = hash;
            Set<ParticleType<?>> s = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Map.Entry<String, Boolean> e : m.entrySet()) {
                if (e.getValue() == null || !e.getValue()) continue;
                Identifier id = Identifier.tryParse("minecraft:" + e.getKey());
                if (id == null || !BuiltInRegistries.PARTICLE_TYPE.containsKey(id)) continue;
                ParticleType<?> t = BuiltInRegistries.PARTICLE_TYPE.getValue(id);
                if (t != null) s.add(t);
            }
            hidden = s;
        } catch (Throwable ignored) {}
    }

    static boolean groupOn(String[] g) {
        Map<String, Boolean> m = Config.get().parts.hidden;
        for (int i = 2; i < g.length; i++) if (!Boolean.TRUE.equals(m.get(g[i]))) return false;
        return true;
    }

    static void setGroup(String[] g, boolean hide) {
        Map<String, Boolean> m = Config.get().parts.hidden;
        for (int i = 2; i < g.length; i++) { if (hide) m.put(g[i], true); else m.remove(g[i]); }
    }
}
