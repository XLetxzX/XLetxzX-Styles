package de.xletxzx.visuals;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/**
 * Glow Items: dropped items (and XP orbs if wanted) glow - soft haze, sparkles, a turning ring, a light beam
 * and / or an outline. What glows and the colour can be chosen. Only on your screen.
 */
public final class Glow {
    private Glow() {}

    private static final java.util.Map<Integer, double[]> TRACK = new java.util.HashMap<>();
    private static final java.util.Random RND = new java.util.Random();
    /** dropped items you can actually see right now (no wall in between) - only these get the outline */
    private static final java.util.Set<Integer> VISIBLE = new java.util.HashSet<>();
    private static final java.util.Map<Integer, Integer> OUTLINE_COL = new java.util.HashMap<>();

    // ---------------------------------------------------------------- groups
    static final int G_NONE = 0, G_VALUABLE = 1, G_PVP = 2, G_ENCHANTED = 3, G_RARE = 4, G_ORES = 5, G_FOOD = 6, G_LIST = 7, G_XP = 8;

    private static final java.util.Set<String> VALUABLE = java.util.Set.of("diamond", "diamond_block", "emerald", "emerald_block", "gold_ingot",
        "gold_block", "netherite_ingot", "netherite_scrap", "netherite_block", "ancient_debris", "totem_of_undying", "elytra", "nether_star", "beacon",
        "heart_of_the_sea", "trident", "mace", "heavy_core", "dragon_egg", "enchanted_golden_apple", "golden_apple", "conduit", "echo_shard",
        "music_disc_pigstep", "trial_key", "ominous_trial_key", "sniffer_egg", "wither_skeleton_skull", "dragon_head", "end_crystal");
    private static final java.util.Set<String> PVP = java.util.Set.of("end_crystal", "obsidian", "respawn_anchor", "glowstone", "totem_of_undying",
        "ender_pearl", "golden_apple", "enchanted_golden_apple", "experience_bottle", "potion", "splash_potion", "lingering_potion", "arrow",
        "tipped_arrow", "spectral_arrow", "shield", "cobweb", "wind_charge", "mace", "crossbow", "bow", "firework_rocket", "chorus_fruit", "tnt",
        "tnt_minecart", "flint_and_steel");
    private static final java.util.Set<String> ORES = java.util.Set.of("raw_iron", "raw_gold", "raw_copper", "coal", "iron_ingot", "copper_ingot",
        "lapis_lazuli", "redstone", "quartz", "amethyst_shard", "iron_nugget", "gold_nugget", "charcoal");

    /** Which group an item belongs to (first that fits), G_NONE if none of the switched-on ones. */
    static int group(ItemStack st, Config.Glow g) {
        String p = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
        if (g.gValuable && (VALUABLE.contains(p) || p.startsWith("netherite_") || p.endsWith("shulker_box"))) return G_VALUABLE;
        if (g.gPvp && PVP.contains(p)) return G_PVP;
        if (g.gEnchanted && (st.isEnchanted() || st.has(DataComponents.STORED_ENCHANTMENTS))) return G_ENCHANTED;
        if (g.gRare && st.getRarity() != Rarity.COMMON) return G_RARE;
        if (g.gOres && (ORES.contains(p) || p.endsWith("_ore"))) return G_ORES;
        if (g.gFood && st.has(DataComponents.FOOD)) return G_FOOD;
        Boolean on = g.items.get(p);
        if (on != null && on) return G_LIST;
        return G_NONE;
    }

    private static boolean chosen(Entity e) {
        if (Ego.hidden(ExtrasPanel.DROPS)) return false;
        Config.Glow g = Config.get().glow;
        if (e instanceof ExperienceOrb) return g.xp;
        if (!(e instanceof ItemEntity ie)) return false;
        if (g.what == 0) return true;
        if (g.what == 1) { Boolean on = g.items.get(BuiltInRegistries.ITEM.getKey(ie.getItem().getItem()).getPath()); return on != null && on; }
        return group(ie.getItem(), g) != G_NONE;
    }

    // ---------------------------------------------------------------- colours
    static final int[] GROUP_COL = {0xFFFFFF, 0xFFD23D, 0xFF4A4A, 0xC77DFF, 0x55FFFF, 0x9AD8FF, 0x6BE06B, 0xFFFFFF, 0x7CFF3D};

    private static int rarityCol(ItemStack st) {
        Rarity r = st.getRarity();
        if (r == Rarity.EPIC) return 0xFF55FF;
        if (r == Rarity.RARE) return 0x55FFFF;
        if (r == Rarity.UNCOMMON) return 0xFFFF55;
        return st.isEnchanted() ? 0x55FFFF : 0xFFFFFF;
    }

    /** Colour (RGB) of one entity's glow, with pulse and strength. */
    static int colorOf(Entity e) {
        Config.Glow g = Config.get().glow;
        int col;
        switch (g.colorMode) {
            case 1: col = Ui.rainbow(e.getId() * 37); break;
            case 2: col = e instanceof ItemEntity ie ? rarityCol(ie.getItem()) : 0x7CFF3D; break;
            case 3: {
                if (e instanceof ExperienceOrb) { col = GROUP_COL[G_XP]; break; }
                int gr = e instanceof ItemEntity ie ? group(ie.getItem(), g) : G_NONE;
                col = gr == G_NONE || gr == G_LIST ? g.color : GROUP_COL[gr];
                break;
            }
            default: col = g.color;
        }
        return finish(col, e.getId());
    }

    /** Pulse + strength on top of a colour. */
    private static int finish(int col, int seed) {
        Config.Glow g = Config.get().glow;
        if (g.pulse) {
            double speed = 80 + (100 - g.pulseSpeed) * 6;   // 50 % = like before
            float t = 0.55f + 0.45f * (float) Math.sin(System.currentTimeMillis() / speed + seed * 0.7);
            col = Ui.mix(0xFF000000, col | 0xFF000000, t);
        }
        col = Ui.mix(0xFF000000, col | 0xFF000000, Math.max(0.1f, Math.min(1f, g.power / 100f)));
        return Tone.rgb(ExtrasPanel.DROPS, col);
    }

    /** Colour of the glow page's own colour (menu preview). */
    public static int color() { return finish(Config.get().glow.colorMode == 1 ? Ui.rainbow(0) : Config.get().glow.color, 0); }

    // ---------------------------------------------------------------- outline
    /** True when a straight line from the camera reaches the item without hitting a block. */
    private static boolean canSee(net.minecraft.client.Minecraft mc, net.minecraft.world.phys.Vec3 eye, Entity ie) {
        double[] ys = {0.15, 0.4, 0.02};
        for (double oy : ys) {
            net.minecraft.world.phys.Vec3 to = new net.minecraft.world.phys.Vec3(ie.getX(), ie.getY() + oy, ie.getZ());
            net.minecraft.world.phys.BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(eye, to,
                net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return true;
        }
        return false;
    }

    /** Every tick: which items get the outline (visible ones, or all in range when "through walls" is on). */
    private static void updateVisible(net.minecraft.client.Minecraft mc) {
        VISIBLE.clear();
        OUTLINE_COL.clear();
        Config.Glow g = Config.get().glow;
        if (!g.outline) return;
        net.minecraft.world.phys.Vec3 eye = de.xletxzx.visuals.V.camPos(mc);
        double r = Math.max(16, g.range) * 1.5;
        int n = 0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof ItemEntity || e instanceof ExperienceOrb) || e.isRemoved() || !chosen(e)) continue;
            if (e.distanceToSqr(eye) > r * r) continue;
            if (n++ > 200) break;
            if (canSee(mc, eye, e)) { VISIBLE.add(e.getId()); OUTLINE_COL.put(e.getId(), colorOf(e)); }
        }
    }

    public static boolean matches(Object entity) {
        if (!(entity instanceof ItemEntity || entity instanceof ExperienceOrb)) return false;
        Config c = Config.get();
        if (!c.glow.outline) return false;
        Config.Hud h = c.hud.get("glow");
        if (h == null || !h.on) return false;
        return VISIBLE.contains(((Entity) entity).getId());
    }

    /** Outline colour of an entity that matches(). */
    public static int outlineColor(Object entity) {
        Integer c = OUTLINE_COL.get(((Entity) entity).getId());
        return c != null ? c : color();
    }

    // ---------------------------------------------------------------- particles
    static void tick(net.minecraft.client.Minecraft mc) {
        Config c = Config.get();
        Config.Hud h = c.hud.get("glow");
        if (mc.level == null || mc.player == null || h == null || !h.on) { TRACK.clear(); VISIBLE.clear(); OUTLINE_COL.clear(); return; }
        try { updateVisible(mc); } catch (Throwable t) { VISIBLE.clear(); }
        Config.Glow g = c.glow;
        java.util.Set<Integer> now = new java.util.HashSet<>();
        int count = 0;
        float sz = g.size / 100f;
        float scale = (0.8f + g.power / 100f) * sz;
        int per = 1 + g.power / 50;
        double range = Math.max(8, g.range);
        long time = System.currentTimeMillis();
        try {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (!(e instanceof ItemEntity || e instanceof ExperienceOrb) || e.isRemoved()) continue;
                if (e.distanceToSqr(mc.player) > range * range || !chosen(e)) continue;
                if (count++ > 48) break;
                now.add(e.getId());
                int rgb = colorOf(e);
                TRACK.put(e.getId(), new double[]{e.getX(), e.getY(), e.getZ(), rgb});
                double x = e.getX(), y = e.getY(), z = e.getZ();
                if (g.haze) {
                    for (int i = 0; i < per; i++) {
                        double a = RND.nextDouble() * Math.PI * 2, r = Math.sqrt(RND.nextDouble()) * 0.4 * sz;
                        mc.level.addParticle(new DustParticleOptions(rgb, scale), x + Math.cos(a) * r, y + 0.03 + RND.nextDouble() * 0.2, z + Math.sin(a) * r, 0, 0.003, 0);
                    }
                }
                if (g.sparkles && RND.nextInt(3) == 0) {   // small bright sparks that float up
                    double a = RND.nextDouble() * Math.PI * 2, r = 0.15 + RND.nextDouble() * 0.3 * sz;
                    int bright = Ui.mix(0xFFFFFFFF, rgb | 0xFF000000, 0.45f) & 0xFFFFFF;
                    mc.level.addParticle(new DustParticleOptions(bright, 0.45f * sz), x + Math.cos(a) * r, y + 0.1, z + Math.sin(a) * r, 0, 0.04 + RND.nextDouble() * 0.03, 0);
                }
                if (g.ring) {   // two points that turn around the item
                    double base = (time / 350.0) + e.getId();
                    for (int k = 0; k < 2; k++) {
                        double a = base + k * Math.PI;
                        mc.level.addParticle(new DustParticleOptions(rgb, 0.6f * sz), x + Math.cos(a) * 0.5 * sz, y + 0.12, z + Math.sin(a) * 0.5 * sz, 0, 0, 0);
                    }
                }
                if (g.beam) {   // a light beam straight up, like loot in other games
                    for (int k = 0; k < 3; k++) {
                        double hy = RND.nextDouble() * 2.6 * sz;
                        float ps = (float) (0.9 - hy / (2.6 * sz) * 0.6) * sz;
                        mc.level.addParticle(new DustParticleOptions(rgb, Math.max(0.2f, ps)), x + (RND.nextDouble() - 0.5) * 0.06, y + 0.2 + hy, z + (RND.nextDouble() - 0.5) * 0.06, 0, 0.01, 0);
                    }
                }
            }
            java.util.Iterator<java.util.Map.Entry<Integer, double[]>> it = TRACK.entrySet().iterator();
            while (it.hasNext()) {
                java.util.Map.Entry<Integer, double[]> en = it.next();
                if (now.contains(en.getKey())) continue;
                double[] p = en.getValue();
                it.remove();
                if (!g.poof) continue;
                double dx = p[0] - mc.player.getX(), dy = p[1] - mc.player.getY(), dz = p[2] - mc.player.getZ();
                if (dx * dx + dy * dy + dz * dz > 30 * 30) continue;
                int col = (int) p[3];
                for (int i = 0; i < 8; i++) {
                    mc.level.addParticle(new DustParticleOptions(col, 1.3f * sz),
                        p[0], p[1] + 0.15, p[2], (RND.nextDouble() - 0.5) * 0.08, 0.02 + RND.nextDouble() * 0.03, (RND.nextDouble() - 0.5) * 0.08);
                }
                for (int i = 0; i < 2; i++) {
                    mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.POOF,
                        p[0], p[1] + 0.15, p[2], (RND.nextDouble() - 0.5) * 0.03, 0.01, (RND.nextDouble() - 0.5) * 0.03);
                }
            }
        } catch (Throwable t) {
            TRACK.clear();
        }
    }
}
