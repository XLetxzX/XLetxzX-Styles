package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * PVP page: pick the texture of every PvP item from any of your resource packs
 * (copied into one generated pack, XLetxzX_Mix, on top), plus the texture pack manager.
 */
final class PacksPanel {
    static final String MIX = "XLetxzX_Mix";

    static final class Tile {
        final String id, name; final Item icon; final String[] paths; ItemStack stack; boolean cube;
        Tile(String id, String name, Item icon, String[] paths) { this.id = id; this.name = name; this.icon = icon; this.paths = paths; }
        ItemStack stack() { if (stack == null) stack = new ItemStack(icon); return stack; }
    }

    static final class Cat {
        final String name, desc; final Item icon; final String[] tiles; ItemStack stack;
        Cat(String name, String desc, Item icon, String... tiles) { this.name = name; this.desc = desc; this.icon = icon; this.tiles = tiles; }
        ItemStack stack() { if (stack == null) stack = new ItemStack(icon); return stack; }
    }

    static final Map<String, Tile> TILES = new LinkedHashMap<>();

    private static void t(String id, String name, Item icon, String... paths) {
        String[] p = new String[paths.length];
        for (int i = 0; i < paths.length; i++) p[i] = "textures/" + paths[i] + ".png";
        TILES.put(id, new Tile(id, name, icon, p));
    }

    private static void cube(String id) { TILES.get(id).cube = true; }

    static {
        t("crystal", "Crystal", Items.END_CRYSTAL, "item/end_crystal", "entity/end_crystal/end_crystal");
        t("obsidian", "Obsidian", Items.OBSIDIAN, "block/obsidian");
        cube("obsidian");
        t("anchor", "Anchor", Items.RESPAWN_ANCHOR, "block/respawn_anchor_top", "block/respawn_anchor_side4",
            "block/respawn_anchor_top_off", "block/respawn_anchor_side0", "block/respawn_anchor_side1",
            "block/respawn_anchor_side2", "block/respawn_anchor_side3", "block/respawn_anchor_bottom");
        cube("anchor");
        t("glowstone", "Glowstone", Items.GLOWSTONE, "block/glowstone");
        cube("glowstone");
        t("crying_obsidian", "Crying Obsidian", Items.CRYING_OBSIDIAN, "block/crying_obsidian");
        cube("crying_obsidian");
        t("explosion", "Explosion", Items.FIRE_CHARGE, "particle/explosion_0", "particle/explosion_1", "particle/explosion_2",
            "particle/explosion_3", "particle/explosion_4", "particle/explosion_5", "particle/explosion_6", "particle/explosion_7",
            "particle/explosion_8", "particle/explosion_9", "particle/explosion_10", "particle/explosion_11", "particle/explosion_12",
            "particle/explosion_13", "particle/explosion_14", "particle/explosion_15");
        t("hit_particles", "Hit Particles", Items.IRON_SWORD, "particle/critical_hit", "particle/enchanted_hit");
        t("crystal_beam", "Crystal Beam", Items.END_ROD, "entity/end_crystal/end_crystal_beam");
        t("totem", "Totem", Items.TOTEM_OF_UNDYING, "item/totem_of_undying");
        t("netherite_armor", "Netherite Armor", Items.NETHERITE_CHESTPLATE, "item/netherite_chestplate", "item/netherite_helmet",
            "item/netherite_leggings", "item/netherite_boots", "entity/equipment/humanoid/netherite",
            "entity/equipment/humanoid_leggings/netherite");
        t("diamond_armor", "Diamond Armor", Items.DIAMOND_CHESTPLATE, "item/diamond_chestplate", "item/diamond_helmet",
            "item/diamond_leggings", "item/diamond_boots", "entity/equipment/humanoid/diamond",
            "entity/equipment/humanoid_leggings/diamond");
        // every armour piece on its own: the item picture + only its part of the worn armour (see copyPiece)
        for (String m : new String[]{"diamond", "netherite"}) {
            String M = m.substring(0, 1).toUpperCase(Locale.ROOT) + m.substring(1);
            t(m + "_helmet", M + " Helmet", m.equals("diamond") ? Items.DIAMOND_HELMET : Items.NETHERITE_HELMET,
                "item/" + m + "_helmet", "entity/equipment/humanoid/" + m);
            t(m + "_chestplate", M + " Chestplate", m.equals("diamond") ? Items.DIAMOND_CHESTPLATE : Items.NETHERITE_CHESTPLATE,
                "item/" + m + "_chestplate", "entity/equipment/humanoid/" + m);
            t(m + "_leggings", M + " Leggings", m.equals("diamond") ? Items.DIAMOND_LEGGINGS : Items.NETHERITE_LEGGINGS,
                "item/" + m + "_leggings", "entity/equipment/humanoid_leggings/" + m);
            t(m + "_boots", M + " Boots", m.equals("diamond") ? Items.DIAMOND_BOOTS : Items.NETHERITE_BOOTS,
                "item/" + m + "_boots", "entity/equipment/humanoid/" + m);
        }
        t("gapple", "Gapple", Items.GOLDEN_APPLE, "item/golden_apple");
        // enchanted gapple: vanilla uses the gapple picture, so it gets its own texture + model (pack's own one, else its gapple)
        t("egapple", "Enchanted Gapple", Items.ENCHANTED_GOLDEN_APPLE, "item/enchanted_golden_apple", "item/golden_apple");
        t("pearl", "Pearl", Items.ENDER_PEARL, "item/ender_pearl");
        t("xp", "XP Bottle", Items.EXPERIENCE_BOTTLE, "item/experience_bottle");
        t("glint", "Glint", Items.ENCHANTED_BOOK, "misc/enchanted_glint_item", "misc/enchanted_glint_armor");
        // the three glints of a texture pack, each on its own
        t("glint_item", "Item Glint", Items.ENCHANTED_BOOK, "misc/enchanted_glint_item");
        t("glint_armor", "Armor Glint", Items.NETHERITE_CHESTPLATE, "misc/enchanted_glint_armor");
        t("glint_entity", "Entity Glint", Items.TRIDENT, "misc/enchanted_glint_entity");
        t("cobweb", "Cobweb", Items.COBWEB, "block/cobweb");
        t("ender_chest", "Ender Chest", Items.ENDER_CHEST, "entity/chest/ender");
        t("shulker", "Shulker", Items.SHULKER_BOX, "block/shulker_box", "entity/shulker/shulker");
        t("netherite_sword", "Netherite Sword", Items.NETHERITE_SWORD, "item/netherite_sword");
        t("diamond_sword", "Diamond Sword", Items.DIAMOND_SWORD, "item/diamond_sword");
        t("netherite_axe", "Netherite Axe", Items.NETHERITE_AXE, "item/netherite_axe");
        t("diamond_axe", "Diamond Axe", Items.DIAMOND_AXE, "item/diamond_axe");
        t("mace", "Mace", Items.MACE, "item/mace");
        //#if MC >= 1.21.11
        t("netherite_spear", "Netherite Spear", Items.NETHERITE_SPEAR, "item/netherite_spear", "item/netherite_spear_in_hand");
        t("diamond_spear", "Diamond Spear", Items.DIAMOND_SPEAR, "item/diamond_spear", "item/diamond_spear_in_hand");
        t("iron_spear", "Iron Spear", Items.IRON_SPEAR, "item/iron_spear", "item/iron_spear_in_hand");
        //#endif
        t("wind_charge", "Wind Charge", Items.WIND_CHARGE, "item/wind_charge", "entity/projectiles/wind_charge");
        t("potion", "Potions", Items.SPLASH_POTION, "item/splash_potion", "item/potion", "item/potion_overlay", "item/lingering_potion");
        t("steak", "Steak", Items.COOKED_BEEF, "item/cooked_beef");
        t("golden_carrot", "Golden Carrot", Items.GOLDEN_CARROT, "item/golden_carrot");
        t("elytra", "Elytra", Items.ELYTRA, "item/elytra", "entity/equipment/wings/elytra", "item/elytra_broken");
        t("firework", "Firework", Items.FIREWORK_ROCKET, "item/firework_rocket");
        t("shield", "Shield", Items.SHIELD, "entity/shield_base", "entity/shield_base_nopattern");
        t("bow", "Bow", Items.BOW, "item/bow", "item/bow_pulling_0", "item/bow_pulling_1", "item/bow_pulling_2");
        t("crossbow", "Crossbow", Items.CROSSBOW, "item/crossbow_standby", "item/crossbow_pulling_0",
            "item/crossbow_pulling_1", "item/crossbow_pulling_2", "item/crossbow_arrow", "item/crossbow_firework");
        t("arrow", "Arrow", Items.ARROW, "item/arrow", "entity/projectiles/arrow");
        t("tnt_cart", "TNT Cart", Items.TNT_MINECART, "item/tnt_minecart", "block/tnt_side", "block/tnt_top", "block/tnt_bottom");
        t("tnt", "TNT", Items.TNT, "block/tnt_top", "block/tnt_side", "block/tnt_bottom");
        cube("tnt");
        t("rail", "Rail", Items.RAIL, "block/rail", "block/rail_corner");
        t("activator_rail", "Activator Rail", Items.ACTIVATOR_RAIL, "block/activator_rail", "block/activator_rail_on");
        t("flint", "Flint & Steel", Items.FLINT_AND_STEEL, "item/flint_and_steel");
        t("fire", "Fire", Items.FIRE_CHARGE, "block/fire_0", "block/fire_1");
        t("hearts", "Hearts", Items.POPPY, "gui/sprites/hud/heart/full", "gui/sprites/hud/heart/half",
            "gui/sprites/hud/heart/container", "gui/sprites/hud/heart/hardcore_full");
        t("hunger", "Hunger", Items.COOKED_CHICKEN, "gui/sprites/hud/food_full", "gui/sprites/hud/food_half", "gui/sprites/hud/food_empty");
        t("armor_bar", "Armor Bar", Items.IRON_CHESTPLATE, "gui/sprites/hud/armor_full", "gui/sprites/hud/armor_half", "gui/sprites/hud/armor_empty");
        t("hotbar", "Hotbar", Items.ITEM_FRAME, "gui/sprites/hud/hotbar", "gui/sprites/hud/hotbar_selection",
            "gui/sprites/hud/hotbar_offhand_left", "gui/sprites/hud/hotbar_offhand_right");
        t("inventory", "Inventory", Items.CHEST, "gui/container/inventory", "gui/container/generic_54", "gui/container/shulker_box");
        t("crosshair", "Crosshair", Items.TARGET, "gui/sprites/hud/crosshair");
        //#if MC >= 26.1
        //$$ t("xp_bar", "XP Bar", Items.DYE.lime(), "gui/sprites/hud/experience_bar_background", "gui/sprites/hud/experience_bar_progress");
        //#else
        t("xp_bar", "XP Bar", Items.LIME_DYE, "gui/sprites/hud/experience_bar_background", "gui/sprites/hud/experience_bar_progress");
        //#endif
        t("air", "Air Bubbles", Items.GLASS_BOTTLE, "gui/sprites/hud/air", "gui/sprites/hud/air_bursting");
        t("jump_bar", "Jump Bar", Items.SADDLE, "gui/sprites/hud/jump_bar_background", "gui/sprites/hud/jump_bar_progress");
        t("effects", "Effect Icons", Items.BEACON, "gui/sprites/hud/effect_background", "gui/sprites/hud/effect_background_ambient");
        t("boss_bar", "Boss Bar", Items.DRAGON_HEAD, "gui/sprites/boss_bar/pink_background", "gui/sprites/boss_bar/pink_progress");
        t("buttons", "Buttons", Items.STONE_BUTTON, "gui/sprites/widget/button", "gui/sprites/widget/button_highlighted", "gui/sprites/widget/button_disabled");
        t("crafting", "Crafting Table", Items.CRAFTING_TABLE, "gui/container/crafting_table");
        t("furnace", "Furnace", Items.FURNACE, "gui/container/furnace");
        t("anvil", "Anvil", Items.ANVIL, "gui/container/anvil");
        t("enchanting", "Enchanting Table", Items.ENCHANTING_TABLE, "gui/container/enchanting_table");
        t("grass", "Grass Block", Items.GRASS_BLOCK, "block/grass_block_top", "block/grass_block_side");
        cube("grass");
        t("dirt", "Dirt", Items.DIRT, "block/dirt");
        cube("dirt");
        t("stone", "Stone", Items.STONE, "block/stone");
        cube("stone");
        t("cobblestone", "Cobblestone", Items.COBBLESTONE, "block/cobblestone");
        cube("cobblestone");
        t("bedrock", "Bedrock", Items.BEDROCK, "block/bedrock");
        cube("bedrock");
        t("blackstone", "Blackstone", Items.BLACKSTONE, "block/blackstone_top", "block/blackstone");
        cube("blackstone");
        t("deepslate", "Deepslate", Items.DEEPSLATE, "block/deepslate_top", "block/deepslate");
        cube("deepslate");
        t("netherrack", "Netherrack", Items.NETHERRACK, "block/netherrack");
        cube("netherrack");
        t("end_stone", "End Stone", Items.END_STONE, "block/end_stone");
        cube("end_stone");
        t("sand", "Sand", Items.SAND, "block/sand");
        cube("sand");
        t("gravel", "Gravel", Items.GRAVEL, "block/gravel");
        cube("gravel");
        t("oak_planks", "Oak Planks", Items.OAK_PLANKS, "block/oak_planks");
        cube("oak_planks");
        t("netherite_block", "Netherite Block", Items.NETHERITE_BLOCK, "block/netherite_block");
        cube("netherite_block");
        t("diamond_block", "Diamond Block", Items.DIAMOND_BLOCK, "block/diamond_block");
        cube("diamond_block");
        t("gold_block", "Gold Block", Items.GOLD_BLOCK, "block/gold_block");
        cube("gold_block");
        t("iron_block", "Iron Block", Items.IRON_BLOCK, "block/iron_block");
        cube("iron_block");
        t("ice", "Ice", Items.PACKED_ICE, "block/packed_ice");
        cube("ice");
        // half snow = snow layers: vanilla shares the snow picture, so the layers get their own texture + models
        t("half_snow", "Half Snow", Items.SNOW, "block/snow");
        t("snow", "Snow", Items.SNOW_BLOCK, "block/snow");
        cube("snow");
        t("glass", "Glass", Items.GLASS, "block/glass", "block/glass_pane_top");
        cube("glass");
        // for the kits (UHC ...)
        t("water_bucket", "Water Bucket", Items.WATER_BUCKET, "item/water_bucket");
        t("lava_bucket", "Lava Bucket", Items.LAVA_BUCKET, "item/lava_bucket");
        t("fishing_rod", "Fishing Rod", Items.FISHING_ROD, "item/fishing_rod", "item/fishing_rod_cast");
    }

    static final Cat[] PVP = {
        new Cat("Crystal PvP", "Crystals, obsidian, anchors, explosions, fire and more", Items.END_CRYSTAL,
            "crystal", "obsidian", "crying_obsidian", "anchor", "glowstone", "bedrock", "cobweb",
            "explosion", "fire", "hit_particles", "crystal_beam", "totem", "gapple", "pearl", "xp"),
        new Cat("Totems & items", "Totems, gapples, pearls, potions and food", Items.TOTEM_OF_UNDYING,
            "totem", "gapple", "egapple", "pearl", "xp", "potion", "wind_charge", "firework", "steak", "golden_carrot"),
        //#if MC >= 1.21.11
        new Cat("Spear PvP", "Spears, mace, axes, wind charges and shields", Items.NETHERITE_SPEAR,
            "netherite_spear", "diamond_spear", "iron_spear", "mace", "netherite_axe", "diamond_axe", "wind_charge", "shield", "elytra", "firework"),
        //#endif
        new Cat("Swords & axes", "Swords, axes and the mace", Items.NETHERITE_SWORD,
            "netherite_sword", "diamond_sword", "netherite_axe", "diamond_axe", "mace"),
        new Cat("Armor", "Netherite, diamond, elytra, shield and glint", Items.NETHERITE_CHESTPLATE,
            "netherite_armor", "netherite_helmet", "netherite_chestplate", "netherite_leggings", "netherite_boots",
            "diamond_armor", "diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots",
            "elytra", "shield", "glint_item", "glint_armor"),
        new Cat("Bows", "Bow, crossbow and arrows", Items.BOW,
            "bow", "crossbow", "arrow"),
        new Cat("Cart PvP", "TNT carts, rails and fire", Items.TNT_MINECART,
            "tnt_cart", "tnt", "rail", "activator_rail", "flint", "fire"),
    };
    static final Cat[] ALL = {
        new Cat("Glints", "Item glint, armor glint and entity glint", Items.ENCHANTED_BOOK,
            "glint_item", "glint_armor", "glint_entity"),
        new Cat("Chests & shulkers", "Ender chest and shulker boxes", Items.ENDER_CHEST,
            "ender_chest", "shulker"),
        new Cat("HUD & screen", "Hearts, hunger, hotbar, inventory and crosshair", Items.FILLED_MAP,
            "hearts", "hunger", "armor_bar", "hotbar", "inventory", "crosshair", "xp_bar", "buttons", "air", "jump_bar", "effects", "boss_bar", "crafting", "furnace", "anvil", "enchanting"),
        new Cat("Blocks", "Grass, bedrock, stone, blackstone and more", Items.GRASS_BLOCK,
            "grass", "dirt", "stone", "cobblestone", "bedrock", "blackstone", "deepslate", "netherrack", "end_stone", "sand", "gravel", "oak_planks", "netherite_block", "diamond_block", "gold_block", "iron_block", "ice", "half_snow", "snow", "glass"),
    };
    /** Every PvP kit: all textures you see while playing that kit. */
    static final Cat[] KITS = {
        new Cat("Crystal (Vanilla)", "Crystals, obsidian, anchors, totems and netherite", Items.END_CRYSTAL,
            "crystal", "obsidian", "anchor", "glowstone", "totem", "gapple", "pearl", "xp", "netherite_armor", "netherite_sword", "explosion", "fire", "crystal_beam", "hit_particles"),
        new Cat("Sword", "Diamond sword and armour", Items.DIAMOND_SWORD,
            "diamond_sword", "diamond_armor", "hit_particles"),
        new Cat("Axe", "Axe, sword, shield, bow and crossbow", Items.DIAMOND_AXE,
            "diamond_axe", "diamond_sword", "shield", "bow", "crossbow", "arrow", "diamond_armor", "hit_particles"),
        new Cat("UHC", "Sword, axe, bows, buckets, rod, gapples and blocks", Items.LAVA_BUCKET,
            "diamond_sword", "diamond_axe", "bow", "crossbow", "arrow", "shield", "water_bucket", "lava_bucket", "fishing_rod",
            "gapple", "cobweb", "cobblestone", "oak_planks", "diamond_armor"),
        new Cat("Pot", "Diamond gear, splash potions and food", Items.SPLASH_POTION,
            "diamond_sword", "diamond_armor", "potion", "steak", "golden_carrot", "pearl"),
        new Cat("NethOP", "Netherite gear, potions, totems and gapples", Items.NETHERITE_SWORD,
            "netherite_sword", "netherite_armor", "potion", "totem", "gapple", "pearl", "xp", "golden_carrot"),
        new Cat("SMP", "Netherite gear, shield, totems, pearls and cobwebs", Items.NETHERITE_CHESTPLATE,
            "netherite_sword", "netherite_axe", "netherite_armor", "shield", "totem", "gapple", "pearl", "xp", "potion", "cobweb", "wind_charge"),
        new Cat("Diamond SMP", "Diamond gear, shield, gapples and pearls", Items.DIAMOND_CHESTPLATE,
            "diamond_sword", "diamond_axe", "diamond_armor", "shield", "gapple", "pearl", "xp", "potion", "cobweb"),
        new Cat("Mace", "Mace, wind charges, elytra and fireworks", Items.MACE,
            "mace", "wind_charge", "elytra", "firework", "netherite_sword", "netherite_armor", "shield", "totem", "pearl", "cobweb"),
        //#if MC >= 1.21.11
        new Cat("Spear", "Spears, mace, wind charges and shield", Items.NETHERITE_SPEAR,
            "netherite_spear", "diamond_spear", "iron_spear", "mace", "wind_charge", "shield", "elytra", "netherite_armor"),
        //#endif
        new Cat("Cart", "TNT carts, rails, fire and bows", Items.TNT_MINECART,
            "tnt_cart", "tnt", "rail", "activator_rail", "flint", "fire", "bow", "crossbow", "arrow"),
    };
    private static final String[] FILTERS = {"All", "Yours", "★"};
    private static final String[] PACK_FILTERS = {"All", "Active", "Off"};

    // ---------------------------------------------------------------- pack index
    /** pack file -> (tile id -> texture paths the pack has for it, in tile order) */
    private static final Map<String, Map<String, List<String>>> index = new ConcurrentHashMap<>();
    private static final Map<String, String> names = new ConcurrentHashMap<>();
    private static final Map<String, String> descs = new ConcurrentHashMap<>();
    private static volatile int scanDone, scanTotal;
    private static volatile boolean scanning;
    private static boolean scannedOnce;
    private static Map<String, String> applied;
    static boolean dirty;
    /**
     * Choices that are only previewed, not used yet (tile id -> pack file, null = vanilla).
     * They become real with "Apply" or when the menu is closed.
     */
    private static final Map<String, String> PENDING = new LinkedHashMap<>();

    /** The pack a tile shows: the previewed choice if there is one, otherwise the used one. */
    private static String choice(String tile) { return PENDING.containsKey(tile) ? PENDING.get(tile) : mix().get(tile); }

    private static boolean hasChoice(String tile) { return choice(tile) != null; }

    /** Remembers a choice as preview only. */
    private static void pick(String tile, String pack) {
        if (Objects.equals(pack, mix().get(tile))) PENDING.remove(tile); else PENDING.put(tile, pack);
        dirty = !PENDING.isEmpty();
    }

    /** How many choices are only previewed (the menu shows "Apply" at the bottom right then). */
    static int pending() { return PENDING.size(); }

    /** "Apply": the previewed choices are used from now on. */
    void commit() {
        for (Map.Entry<String, String> e : PENDING.entrySet()) {
            if (e.getValue() == null) mix().remove(e.getKey()); else mix().put(e.getKey(), e.getValue());
        }
        PENDING.clear();
        Config.save();
        apply();
    }

    private final Minecraft mc = Minecraft.getInstance();
    private final Font font = mc.font;
    private Cat cat = PVP[0];
    private int filter = 0, packFilter = 0;
    private String picking;
    private int scroll, maxScroll, pickScroll, pickMax, sideScroll, sideMax, listScroll, listMax;
    private String search = "";
    private String toast = "";
    private long toastUntil;
    private Runnable after;
    private int sideX, sideW;
    private long lastSelRead;
    private Set<String> selected = new HashSet<>();

    void toast(String s) { toast = s; toastUntil = System.currentTimeMillis() + 3500; }

    private static Map<String, String> applied() {
        if (applied == null) applied = new HashMap<>(Config.get().mix);
        return applied;
    }

    /** Finds all packs and reads which textures each one has. Runs in the background (also once at game start). */
    static void rescanPacks() {
        if (scanning) return;
        scanning = true;
        scannedOnce = true;
        scanTotal = 0;
        scanDone = 0;
        Thread th = new Thread(() -> {
            try { PackManager.scan(); } catch (Throwable t) { System.err.println("[XLetxzX] Pack scan failed: " + t); }
            Gfx.forget();
            List<PackManager.Pack> list = new ArrayList<>(PackManager.packs);
            list.addAll(PackManager.pre);   // textures that come with the mod
            scanTotal = list.size();
            Map<String, Map<String, List<String>>> out = new HashMap<>();
            for (PackManager.Pack p : list) {
                Map<String, List<String>> found = new HashMap<>();
                try {
                    Path f = p.real != null ? p.real : PackManager.dir().resolve(p.file);
                    String pre = p.prefix == null ? "" : p.prefix;
                    Set<String> entries = new HashSet<>();
                    if (p.dir) {
                        for (Tile t : TILES.values())
                            for (String tp : t.paths) {
                                String full = "assets/minecraft/" + tp;
                                if (Files.exists(f.resolve(pre + full))) { entries.add(full); continue; }
                                for (String alt : PackFiles.aliases(full))
                                    if (Files.exists(f.resolve(pre + alt))) { entries.add(full); break; }
                            }
                    } else {
                        try (ZipFile z = PackManager.openZip(f)) {
                            Enumeration<? extends ZipEntry> en = z.entries();
                            String want = pre + "assets/minecraft/textures/";
                            while (en.hasMoreElements()) {
                                String n = en.nextElement().getName();
                                if (n.startsWith(want)) entries.add(n.substring(pre.length()));
                            }
                        }
                    }
                    for (Tile t : TILES.values()) {
                        List<String> have = new ArrayList<>();
                        for (String tp : t.paths) {
                            String full = "assets/minecraft/" + tp;
                            boolean ok = entries.contains(full);
                            if (!ok) for (String alt : PackFiles.aliases(full)) if (entries.contains(alt)) { ok = true; break; }
                            if (ok) have.add(full);   // saved under the new 1.21.11 name
                        }
                        if (!have.isEmpty()) found.put(t.id, have);
                    }
                } catch (Exception ignored) {}
                names.put(p.file, p.name);
                descs.put(p.file, PackFiles.description(p.file));
                if (!found.isEmpty()) out.put(p.file, found);
                scanDone++;
            }
            index.clear();
            index.putAll(out);
            scanning = false;
        }, "XLetxzX-PackScan");
        th.setDaemon(true);
        th.setPriority(Thread.MIN_PRIORITY);   // never takes CPU away from the game
        th.start();
    }

    private static int count(String tile) {
        int n = 0;
        for (Map<String, List<String>> m : index.values()) if (m.containsKey(tile)) n++;
        return n;
    }

    private static List<String> offering(String tile) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<String>>> e : index.entrySet()) if (e.getValue().containsKey(tile)) out.add(e.getKey());
        out.sort(Comparator.comparing(f -> packName(f).toLowerCase(Locale.ROOT)));
        return out;
    }

    private static String packName(String file) {   // never the path
        String n = names.get(file);
        if (n == null) return Tr.fileName(file);
        return Preinstalled.is(file) ? Preinstalled.display(n) : n;
    }

    // ---------------------------------------------------------------- drawing helpers
    private void drawItem(ItemStack st, int cx, int cy, float scale) {
        scale = Math.max(1, Math.round(scale));   // whole-number scale keeps every pixel the same size
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate((float) cx, (float) cy);
        Ui.g.pose().scale(scale, scale);
        Ui.g.renderItem(st, -8, -8);
        Ui.g.pose().popMatrix();
    }

    /**
     * Front of model textures (64 x 64 skins): {tile, texture file, parts {u, v, w, h, dx, dy}..., width, height}.
     * The parts are where Minecraft's models take their front faces from.
     */
    private static final Object[][] MODEL_FRONTS = {
        // shield plate: 12 x 22, front face starts at (1, 1)
        {"shield", "entity/shield_base_nopattern.png", new int[]{1, 1, 12, 22, 0, 0}, 12, 22},
        {"shield", "entity/shield_base.png", new int[]{1, 1, 12, 22, 0, 0}, 12, 22},
        // chest: lid front (14 x 5) on top of the base front (14 x 10), lock (2 x 4) in the middle
        {"ender_chest", "entity/chest/ender.png", new int[]{14, 14, 14, 5, 0, 0, 14, 33, 14, 10, 0, 5, 1, 1, 2, 4, 6, 3}, 14, 15},
        // shulker: shell front (16 x 12) on top of the base front (16 x 8)
        {"shulker", "entity/shulker/shulker.png", new int[]{16, 16, 16, 12, 0, 0, 16, 44, 16, 8, 0, 12}, 16, 20},
        // armour worn by a player (64 x 32 layer): helmet, chest plate and both arms seen from the front
        {"netherite_armor", "entity/equipment/humanoid/netherite.png", new int[]{8, 8, 8, 8, 4, 0, 20, 20, 8, 12, 4, 8, 44, 20, 4, 12, 0, 8, 44, 20, 4, 12, 12, 8}, 16, 20},
        {"diamond_armor", "entity/equipment/humanoid/diamond.png", new int[]{8, 8, 8, 8, 4, 0, 20, 20, 8, 12, 4, 8, 44, 20, 4, 12, 0, 8, 44, 20, 4, 12, 12, 8}, 16, 20},
        // elytra (64 x 32): the outer face of the wing, twice side by side
        {"elytra", "entity/equipment/wings/elytra.png", new int[]{24, 2, 10, 20, 0, 0, 24, 2, 10, 20, 10, 0}, 20, 20},
    };

    /** Which of the files of a tile Minecraft itself has (read once in the background, null = not known yet). */
    private static final Map<String, List<String>> VANILLA_HAVE = new ConcurrentHashMap<>();
    private static boolean vanillaAsked;

    private static List<String> vanillaHave(Tile t) {
        if (!vanillaAsked) {
            vanillaAsked = true;
            Thread th = new Thread(() -> {
                for (Tile x : TILES.values()) {
                    List<String> l = new ArrayList<>();
                    for (String p : x.paths) if (PackFiles.read(PackFiles.VANILLA, "assets/minecraft/" + p) != null) l.add("assets/minecraft/" + p);
                    VANILLA_HAVE.put(x.id, l);
                }
            }, "XLetxzX-Vanilla");
            th.setDaemon(true);
            th.start();
        }
        return VANILLA_HAVE.get(t.id);
    }

    /** Draws the texture a pack has for a tile (3D block, animated). Falls back to the item. */
    private void drawPreview(Tile t, String pack, int cx, int cy, int size) {
        size = Math.max(16, size / 16 * 16);
        if (t.id.equals("crystal")) {
            // crystal: normal obsidian block with the (pack's) end crystal turning above it, like in the game
            String ent = null;
            if (pack != null) {
                Map<String, List<String>> m = index.get(pack);
                List<String> have = m == null ? null : m.get(t.id);
                if (have != null) for (String hp : have) if (hp.endsWith("entity/end_crystal/end_crystal.png")) ent = hp;
            }
            if (Gfx.crystalScene(Ui.g, ent == null ? null : pack, ent, cx, cy, size)) return;
        }
        // vanilla: the same drawing with Minecraft's own files, so it never shows the textures of an active pack
        List<String> have;
        if (pack == null) { pack = PackFiles.VANILLA; have = vanillaHave(t); }
        else { Map<String, List<String>> m = index.get(pack); have = m == null ? null : m.get(t.id); }
        // shield, ender chest, shulker: packs only have the unwrapped model skin - show its front like the model does
        if (pack != null) {
            if (have != null) {
                boolean hasItem = false;
                for (String hp : have) if (hp.contains("textures/item/")) { hasItem = true; break; }
                for (Object[] view : MODEL_FRONTS) {
                    if (!t.id.equals(view[0])) continue;
                    // armour / elytra: the pack's own item picture is nicer - the model front only when there is none
                    if (hasItem && ((String) view[1]).startsWith("entity/equipment/")) continue;
                    String ent = null;
                    for (String hp : have) if (hp.endsWith((String) view[1])) { ent = hp; break; }
                    if (ent != null && Gfx.parts(Ui.g, pack, ent, (int[]) view[2], (int) view[3], (int) view[4], cx, cy, size)) return;
                }
            }
        }
        if (pack != null) {
            if (have != null && !have.isEmpty()) {
                boolean ok;
                if (t.cube) {
                    // glass: the pane edge is no side of the block - every side shows the glass itself
                    String top = have.get(0), side = have.size() > 1 && !have.get(1).endsWith("_pane_top.png") ? have.get(1) : top;
                    if (top.endsWith("_pane_top.png")) side = top = have.size() > 1 ? have.get(1) : top;
                    // grass top is grey in every pack and coloured by the game: colour it like plains grass
                    int tint = top.endsWith("grass_block_top.png") ? 0xFF91BD59 : 0xFFFFFFFF;
                    ok = Gfx.cube(Ui.g, pack, top, side, cx, cy, size, tint);
                } else {
                    // only flat item / block textures; entity textures (shield, elytra ...) are unwrapped model skins
                    String flat = null;
                    for (String hp : have) if (hp.contains("textures/item/") || hp.contains("textures/block/") || hp.contains("textures/gui/")
                            || hp.contains("textures/particle/") || hp.contains("textures/misc/") || hp.contains("textures/entity/projectiles/")
                            || hp.endsWith("end_crystal_beam.png")) { flat = hp; break; }
                    if (flat != null) {
                        int[] d = flat.contains("textures/gui/") ? pngSize(pack, flat) : null;
                        if (d != null && d[0] > 0 && d[1] > 0 && d[0] != d[1]) {
                            // screen sprites keep their own proportions
                            int w = d[0] >= d[1] ? size : Math.max(2, size * d[0] / d[1]);
                            int h = d[0] >= d[1] ? Math.max(2, size * d[1] / d[0]) : size;
                            ok = Gfx.draw(Ui.g, pack, flat, cx - w / 2, cy - h / 2, w, h);
                        } else ok = Gfx.draw(Ui.g, pack, flat, cx - size / 2, cy - size / 2, size, size);
                    }
                    else if (t.id.equals("crystal")) {
                        String ent = null;
                        for (String hp : have) if (hp.contains("entity/end_crystal/end_crystal.png")) ent = hp;
                        ok = ent != null && Gfx.crystal(Ui.g, pack, ent, cx, cy, size);
                    } else ok = false;
                }
                if (ok) return;
            }
        }
        drawItem(t.stack(), cx, cy, size / 16f);
    }

    private static final Map<String, int[]> DIMS = new ConcurrentHashMap<>();

    /** Width and height of a PNG inside a pack (read once from its header). */
    private static int[] pngSize(String pack, String path) {
        String k = pack + "|" + path;
        int[] d = DIMS.get(k);
        if (d != null) return d;
        d = new int[]{0, 0};
        try {
            byte[] b = PackFiles.read(pack, path);
            if (b != null && b.length > 24) {
                d[0] = ((b[16] & 255) << 24) | ((b[17] & 255) << 16) | ((b[18] & 255) << 8) | (b[19] & 255);
                d[1] = ((b[20] & 255) << 24) | ((b[21] & 255) << 16) | ((b[22] & 255) << 8) | (b[23] & 255);
            }
        } catch (Throwable ignored) {}
        DIMS.put(k, d);
        return d;
    }

    private static Map<String, String> mix() { return Config.get().mix; }

    // ---------------------------------------------------------------- search of the menu
    static void scanOnce() { if (!scannedOnce) rescanPacks(); }

    /** The list a texture is in (null = it is in none). */
    static Cat catOf(String id) {
        for (Cat[] cs : new Cat[][]{PVP, ALL, KITS}) for (Cat c : cs) if (Arrays.asList(c.tiles).contains(id)) return c;
        return null;
    }

    static String usedPack(String id) { String f = choice(id); return f == null ? "Vanilla" : packName(f); }

    /** Opens one texture: all packs that have it. */
    void open(String id) {
        Cat c = catOf(id);
        if (c == null) return;
        cat = c; filter = 0; scroll = 0; picking = id; pickScroll = 0;
    }

    private static int changed(Cat c) {
        int n = 0;
        for (String t : c.tiles) if (hasChoice(t)) n++;
        return n;
    }

    private List<Tile> visibleTiles() {
        List<Tile> out = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT).trim();
        for (String id : cat.tiles) {
            Tile t = TILES.get(id);
            String chosen = choice(id);
            if (filter == 1 && chosen == null) continue;
            if (filter == 2 && !Config.get().favTiles.contains(id)) continue;
            if (!q.isEmpty() && !t.name.toLowerCase(Locale.ROOT).contains(q)
                && (chosen == null || !packName(chosen).toLowerCase(Locale.ROOT).contains(q))) continue;
            out.add(t);
        }
        return out;
    }

    private boolean chip(String label, int x, int y, int w, boolean on) {
        boolean hv = Ui.hover(x, y, w, 14);
        if (on) {
            Ui.grad(x, y, w, 14, Ui.alpha(Ui.accent(), 150), Ui.alpha(Ui.accent(), 90));
            Ui.border(x, y, w, 14, Ui.accent());
        } else {
            Ui.card(x, y, w, 14, hv, false);
        }
        Ui.textC(label, x + w / 2, y + 3, 0xFFFFFFFF);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    private void drawToast(int x, int w, int y) {
        if (System.currentTimeMillis() >= toastUntil) return;
        Ui.toastBox(toast, x + w / 2, y, 4, 0xFFFFE6A8);
    }

    // ---------------------------------------------------------------- PVP page
    void render(GuiGraphics g, int x0, int y0, int W, int H, int mx, int my, String search) {
        this.search = search == null ? "" : search;
        if (!scannedOnce) rescanPacks();
        if (picking == null || !picking.startsWith("glint")) GlintPreview.restore();   // glint preview only while the glint is open
        sideX = x0; sideW = 142;
        sidebar(x0, y0, sideW, H);
        int cx = x0 + sideW + 10, cw = W - sideW - 10;
        if (picking != null) chooser(cx, y0, cw, H);
        else grid(cx, y0, cw, H);
        drawToast(cx, cw, y0 + H - 34);
        if (after != null) { Runnable r = after; after = null; r.run(); }
    }

    /** Rectangle of the search field (drawn by the menu): x, y, w, h. */
    static int[] searchRect(int x0, int y0, int W) { return new int[]{x0 + W - 130, y0 + 2, 128, 16}; }

    private void sidebar(int x, int y, int w, int h) {
        Ui.card(x, y, w, h, false, false);
        Set<String> all = new HashSet<>();
        for (Cat c : PVP) Collections.addAll(all, c.tiles);
        for (Cat c : ALL) Collections.addAll(all, c.tiles);
        for (Cat c : KITS) Collections.addAll(all, c.tiles);
        int ch = 0;
        for (String t : all) if (hasChoice(t)) ch++;
        Ui.text("Your TXT setup", x + 9, y + 8, 0xFFFFFFFF);
        Ui.text(ch + " / " + all.size() + " changed", x + 9, y + 19, Ui.accent());
        int bw = w - 18;
        Ui.fill(x + 9, y + 30, bw, 2, 0x22FFFFFF);
        Ui.fill(x + 9, y + 30, bw * ch / Math.max(1, all.size()), 2, Ui.accent());

        int listTop = y + 38, listH = h - (listTop - y) - 5;
        int rows = 3 * 13 + (KITS.length + PVP.length + ALL.length) * 19;
        sideMax = Math.max(0, rows - listH);
        sideScroll = Math.max(0, Math.min(sideMax, sideScroll));
        Ui.clip(x + 1, listTop, w - 2, listH);
        int ry = listTop - sideScroll;
        Ui.text("COMBAT", x + 9, ry + 2, Ui.dim()); ry += 13;
        for (Cat c : PVP) { catRow(c, x + 4, ry, w - 8); ry += 19; }
        Ui.text("KITS", x + 9, ry + 2, Ui.dim()); ry += 13;
        for (Cat c : KITS) { catRow(c, x + 4, ry, w - 8); ry += 19; }
        Ui.text("MORE", x + 9, ry + 2, Ui.dim()); ry += 13;
        for (Cat c : ALL) { catRow(c, x + 4, ry, w - 8); ry += 19; }
        Ui.unclip();
        sideScroll = Ui.vbar("txts", x + w - 3, listTop, listH, sideScroll, sideMax);

    }

    /**
     * Top right, next to the filters: how many packs were found and "Reset all" ("Discard" while something is only
     * previewed). right = right edge, minX = the count is left out when it would go further left. Returns the left edge.
     */
    private int tools(int right, int y, int minX) {
        String s = dirty ? "Discard" : "Reset all";
        int bw = Ui.w(s) + 14, bx = right - bw;
        if (chip(s, bx, y, bw, false)) {
            if (dirty) { PENDING.clear(); dirty = false; toast("Preview discarded."); }
            else { for (String k : new ArrayList<>(mix().keySet())) PENDING.put(k, null); dirty = !PENDING.isEmpty(); if (dirty) toast("Preview: all vanilla - click Apply to use it."); }
        }
        String n = index.size() + " packs found";
        int nx = bx - 8 - Ui.w(n);
        if (nx < minX) return bx;
        Ui.text(n, nx, y + 3, Ui.dim());
        return nx;
    }

    private void catRow(Cat c, int x, int y, int w) {
        boolean on = c == cat, hv = Ui.hover(x, y, w, 18);
        if (on) {
            Ui.grad(x, y, w, 18, Ui.alpha(Ui.accent(), 120), Ui.alpha(Ui.accent(), 50));
            Ui.fill(x, y, 2, 18, Ui.accent());
        } else if (hv) {
            Ui.fill(x, y, w, 18, 0x1AFFFFFF);
        }
        Ui.g.renderItem(c.stack(), x + 4, y + 1);
        Ui.text(Ui.fit(c.name, w - 60), x + 24, y + 5, on || hv ? 0xFFFFFFFF : 0xFFD6D8EA);
        Ui.textR(changed(c) + "/" + c.tiles.length, x + w - 5, y + 5, on ? 0xFFFFFFFF : Ui.accent());
        if (hv && Ui.pressed) { Ui.pressed = false; cat = c; picking = null; scroll = 0; }
    }

    private void grid(int x, int y, int w, int h) {
        Ui.text(cat.name, x, y + 4, 0xFFFFFFFF);
        int fx = x + w;
        for (int i = FILTERS.length - 1; i >= 0; i--) {
            int bw = font.width(FILTERS[i]) + 14;
            fx -= bw;
            if (chip(FILTERS[i], fx, y + 21, bw, filter == i)) { filter = i; scroll = 0; }
            fx -= 3;
        }
        fx = tools(fx - 5, y + 21, x + Math.min(110, Ui.w(cat.desc)) + 10);
        Ui.text(Ui.fit(cat.desc, fx - x - 10), x, y + 16, Ui.dim());

        int top = y + 40, gh = h - 40 - 14;
        List<Tile> list = visibleTiles();
        int gap = 7;
        int cols = Math.max(2, Math.min(6, (w + gap) / (96 + gap)));
        int tw = (w - gap * (cols - 1) - 4) / cols;
        int th = Math.max(78, Math.min(110, tw + 4));
        int rows = (list.size() + cols - 1) / cols;
        maxScroll = Math.max(0, rows * (th + gap) - gap - gh);
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        Ui.clip(x - 2, top - 2, w + 4, gh + 4);
        for (int i = 0; i < list.size(); i++) {
            int tx = x + (i % cols) * (tw + gap), ty = top + (i / cols) * (th + gap) - scroll;
            if (ty + th < top || ty > top + gh) continue;
            tile(list.get(i), tx, ty, tw, th);
        }
        Ui.unclip();
        if (list.isEmpty()) {
            Ui.textC(scanning ? "Reading packs..." : "Nothing here", x + w / 2, top + gh / 2 - 12, Ui.dim());
            if (!scanning && filter != 0 && Ui.button("Show all", x + w / 2 - 40, top + gh / 2 + 2, 80, 16, true)) filter = 0;
        }
        scroll = Ui.vbar("txt", x + w - 1, top, gh, scroll, maxScroll);
        status(x, y + h - 11, w);
    }

    private void status(int x, int y, int w) {
        String s = scanning ? "Reading packs " + scanDone + "/" + scanTotal
            : PackManager.packs.size() + " packs  ·  " + index.keySet().stream().filter(f -> !Preinstalled.is(f)).count() + " with textures for TXT";
        int sw = font.width(s);
        Ui.text(s, x + w - sw, y, Ui.dim());
        if (scanning && scanTotal > 0) {
            Ui.fill(x + w - sw, y + 9, sw, 1, 0x33FFFFFF);
            Ui.fill(x + w - sw, y + 9, sw * scanDone / Math.max(1, scanTotal), 1, Ui.accent());
        }
    }

    private void tile(Tile t, int x, int y, int w, int h) {
        String chosen = choice(t.id);
        boolean hv = Ui.hover(x, y, w, h);
        Ui.card(x, y, w, h, hv, chosen != null);

        // how many packs offer this texture: small calm pill
        String n = String.valueOf(count(t.id));
        int tw = Ui.w(n), nw = Math.max(16, tw + 10), bx = x + w - nw - 6, by = y + 6;
        Ui.rrect(bx, by, nw, 12, 6, 0x66000000);
        Ui.text(n, bx + (nw - tw) / 2, by + 2, 0xFFC8CAD8);
        boolean fav = Config.get().favTiles.contains(t.id);
        boolean shv = Ui.hover(x + 4, y + 6, 11, 11);
        if (fav || hv) Ui.text("★", x + 6, y + 8, fav ? 0xFFFFD27A : (shv ? 0xFFFFFFFF : 0x66FFFFFF));

        int area = h - 36;
        int size = Math.max(24, Math.min(area - 6, w - 34));
        int cx = x + w / 2, cy = y + 8 + area / 2;
        drawPreview(t, chosen, cx, cy, size);   // vanilla (null) is drawn in the same style as pack textures

        Ui.text(Ui.fit(t.name, w - 12), x + 7, y + h - 25, 0xFFFFFFFF);
        String sub = chosen == null ? "Vanilla" : packName(chosen);
        if (PENDING.containsKey(t.id)) sub = "Preview: " + sub;
        Ui.text(Ui.fit(sub, w - 12), x + 7, y + h - 13, chosen == null && !PENDING.containsKey(t.id) ? Ui.dim() : Ui.accent());

        if (hv && Ui.pressed) {
            Ui.pressed = false;
            if (shv) {
                if (fav) Config.get().favTiles.remove(t.id); else Config.get().favTiles.add(t.id);
                Config.save();
            } else {
                picking = t.id; pickScroll = 0;
            }
        }
        if (hv && Ui.rpressed && chosen != null) {
            Ui.rpressed = false;
            pick(t.id, null);
        }
    }

    // ---------------------------------------------------------------- chooser
    private void chooser(int x, int y, int w, int h) {
        Tile t = TILES.get(picking);
        String chosen = choice(t.id);
        Ui.g.renderItem(t.stack(), x, y + 3);
        Ui.text(t.name, x + 21, y + 4, 0xFFFFFFFF);
        Ui.text("Pick a style", x + 21, y + 16, Ui.dim());
        if (Ui.button("Back", x + w - 52, y + 21, 52, 15, false)) { picking = null; return; }
        tools(x + w - 52 - 6, y + 21, x + 21 + Ui.w("Pick a style") + 10);

        String q = search.toLowerCase(Locale.ROOT).trim();
        // the player's own packs first (with Vanilla), then the textures that come with the mod (same grid, yellow badge)
        List<String> packs = new ArrayList<>(), pre = new ArrayList<>();
        packs.add(null);
        for (String f : offering(t.id)) if (q.isEmpty() || packName(f).toLowerCase(Locale.ROOT).contains(q)) (Preinstalled.is(f) ? pre : packs).add(f);

        int top = y + 42, gh = h - 42 - 14, gap = 7;
        int sideW = w >= 330 ? Math.max(120, Math.min(170, w * 26 / 100)) : 0;
        int gx = x + (sideW > 0 ? sideW + 8 : 0), gw = w - (gx - x);
        if (sideW > 0) skinPreview(t, x, top, sideW, gh);
        int cols = Math.max(2, Math.min(6, (gw + gap) / (100 + gap)));
        int cw = (gw - gap * (cols - 1) - 4) / cols, chh = Math.max(84, Math.min(104, cw));
        packs.addAll(pre);                                  // one list: the preinstalled ones get a yellow badge on their card
        int total = (packs.size() + cols - 1) / cols * (chh + gap) - gap;
        pickMax = Math.max(0, total - gh);
        pickScroll = Math.max(0, Math.min(pickMax, pickScroll));
        Ui.clip(x - 2, top - 2, w + 4, gh + 4);
        for (int i = 0; i < packs.size(); i++) {
            int px = gx + (i % cols) * (cw + gap), py = top + (i / cols) * (chh + gap) - pickScroll;
            if (py + chh < top || py > top + gh) continue;
            String f = packs.get(i);
            boolean sel = Objects.equals(f, chosen), hv = Ui.hover(px, py, cw, chh);
            Ui.card(px, py, cw, chh, hv, sel);
            int size = Math.max(24, Math.min(chh - 38, cw - 30));
            int cx = px + cw / 2, cy = py + 6 + (chh - 30) / 2;
            drawPreview(t, f, cx, cy, size);
            if (f != null && Preinstalled.is(f)) preBadge(px + cw - 4, py + 4);
            Ui.text(Ui.fit(f == null ? "Vanilla" : packName(f), cw - 12), px + 7, py + chh - 24, 0xFFFFFFFF);
            boolean used = Objects.equals(f, mix().get(t.id));
            String st = sel ? (used ? "In use" : "Preview - not applied") : (used ? "In use" : (f == null ? "Default" : "Click to preview"));
            Ui.text(Ui.fit(st, cw - 12), px + 7, py + chh - 12, sel ? Ui.accent() : Ui.dim());
            if (hv && Ui.pressed) {
                Ui.pressed = false;
                pick(t.id, f);
            }
        }
        Ui.unclip();
        if (packs.size() == 1) Ui.textC(scanning ? "Reading packs..." : "No pack has this texture", gx + gw / 2, top + 110, Ui.dim());
        pickScroll = Ui.vbar("txtp", x + w - 1, top, gh, pickScroll, pickMax);
        status(x, y + h - 11, w);
    }

    /** Small yellow "PREINSTALLED" badge; (right, y) = its top right corner. Drawn over the preview. */
    private static void preBadge(int right, int y) {
        String s = "PREINSTALLED";
        float k = 0.6f;
        int tw = Math.round(Ui.w(s) * k), bw = tw + 6, bh = 8, bx = right - bw;
        Ui.g.fill(bx, y, bx + bw, y + bh, 0xFFFFC107);
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(bx + 3f, y + 1.6f);
        Ui.g.pose().scale(k, k);
        Ui.g.drawString(Minecraft.getInstance().font, s, 0, 0, 0xFF1A1A1A, false);
        Ui.g.pose().popMatrix();
    }

    // ---------------------------------------------------------------- texture pack manager
    void renderManager(GuiGraphics g, int x, int y, int w, int h, String search) {
        if (!scannedOnce) rescanPacks();
        long now = System.currentTimeMillis();
        if (now - lastSelRead > 500) { selected = PackManager.selected(); lastSelRead = now; }
        String q = search == null ? "" : search.toLowerCase(Locale.ROOT).trim();

        Ui.text("Texture packs", x, y + 4, 0xFFFFFFFF);
        int active = 0;
        for (PackManager.Pack p : PackManager.packs) if (selected.contains(p.id())) active++;
        Ui.text(PackManager.packs.size() + " packs, " + active + " active", x, y + 16, Ui.dim());

        int bx = x + 150;
        if (Ui.button(scanning ? "Scanning..." : "Rescan", bx, y + 2, 64, 16, true)) { rescanPacks(); toast("Packs rescanned."); }
        if (Ui.button("Folder", bx + 68, y + 2, 52, 16, false)) { try { OpenUtil.open(PackManager.dir()); } catch (Exception ignored) {} }
        if (Ui.button("All off", bx + 124, y + 2, 52, 16, false)) PackManager.disableAll();
        Config cfg = Config.get();
        String ev = cfg.packsEverywhere ? "Other folders: on" : "Other folders: off";
        if (Ui.button(ev, bx + 180, y + 2, Ui.w(ev) + 14, 16, cfg.packsEverywhere)) {
            cfg.packsEverywhere = !cfg.packsEverywhere;
            Config.save();
            rescanPacks();
            toast(cfg.packsEverywhere ? "Also showing packs from your other Minecraft folders." : "Only your own pack folder.");
        }
        int fx = x + w;
        for (int i = PACK_FILTERS.length - 1; i >= 0; i--) {
            int bw = font.width(PACK_FILTERS[i]) + 14;
            fx -= bw;
            if (chip(PACK_FILTERS[i], fx, y + 22, bw, packFilter == i)) { packFilter = i; listScroll = 0; }
            fx -= 3;
        }

        List<PackManager.Pack> list = new ArrayList<>();
        for (PackManager.Pack p : PackManager.packs) {
            boolean on = selected.contains(p.id());
            if (packFilter == 1 && !on) continue;
            if (packFilter == 2 && on) continue;
            if (!q.isEmpty() && !p.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            list.add(p);
        }

        int top = y + 42, lh = h - 42 - 2, gap = 6;
        int cols = w >= 460 ? 2 : 1;
        int cw = (w - gap * (cols - 1) - 4) / cols, rh = 46;
        int rows = (list.size() + cols - 1) / cols;
        listMax = Math.max(0, rows * (rh + gap) - gap - lh);
        listScroll = Math.max(0, Math.min(listMax, listScroll));
        Ui.clip(x - 2, top - 2, w + 4, lh + 4);
        for (int i = 0; i < list.size(); i++) {
            int px = x + (i % cols) * (cw + gap), py = top + (i / cols) * (rh + gap) - listScroll;
            if (py + rh < top || py > top + lh) continue;
            PackManager.Pack p = list.get(i);
            boolean on = selected.contains(p.id()), hv = Ui.hover(px, py, cw, rh);
            Ui.card(px, py, cw, rh, hv, on);
            if (on) Ui.fill(px + 1, py + 1, 2, rh - 2, Ui.accent());
            Ui.fill(px + 6, py + 6, 34, 34, 0x66000000);
            if (!Gfx.draw(Ui.g, p.file, "pack.png", px + 7, py + 7, 32, 32)) {
                Ui.grad(px + 7, py + 7, 32, 32, Ui.mix(Ui.accent(), 0xFF000000, 0.3f), Ui.mix(Ui.accent(), 0xFF000000, 0.7f));
                Ui.textC(p.name.isEmpty() ? "?" : p.name.substring(0, 1).toUpperCase(Locale.ROOT), px + 23, py + 19, 0xFFFFFFFF);
            }
            Ui.text(Ui.fit(p.name, cw - 86), px + 46, py + 9, 0xFFFFFFFF);
            String d = descs.getOrDefault(p.file, "");
            Ui.text(Ui.fit(d.isEmpty() ? PackManager.sizeText(p) : d, cw - 86), px + 46, py + 22, Ui.dim());
            if (p.nested()) {
                Ui.text("\u25B8 " + Ui.fit(p.folder.isEmpty() ? "TXT only" : p.folder, cw - 140), px + 46, py + 33, Ui.dim());
                if (p.movable() && Ui.button("Use", px + cw - 44, py + 15, 38, 15, false)) {
                    PackManager.Pack fp = p;
                    boolean copy = fp.external || fp.virtual;
                    after = () -> {
                        if (PackManager.moveToTop(fp)) { rescanPacks(); toast(copy ? "Copied to your main pack folder." : "Moved to your main pack folder."); }
                        else toast("Could not use the pack (maybe it is already there).");
                    };
                }
            } else {
                Ui.text(on ? "Active" : "", px + 46, py + 33, Ui.accent());
                if (Ui.toggle(px + cw - 34, py + 16, on)) PackManager.toggle(p);
            }
        }
        Ui.unclip();
        if (list.isEmpty()) Ui.textC(scanning ? "Reading packs..." : "No packs found", x + w / 2, top + 60, Ui.dim());
        listScroll = Ui.vbar("txtm", x + w - 1, top, lh, listScroll, listMax);
        drawToast(x, w, y + h - 20);
        if (after != null) { Runnable r = after; after = null; r.run(); }
    }

    void scroll(double mx, double my, double amount) {
        int d = (int) (amount * 26);
        if (mx < sideX + sideW) { sideScroll = Math.max(0, Math.min(sideMax, sideScroll - d)); return; }
        if (picking != null) pickScroll = Math.max(0, Math.min(pickMax, pickScroll - d));
        else scroll = Math.max(0, Math.min(maxScroll, scroll - d));
    }

    void scrollManager(double amount) { listScroll = Math.max(0, Math.min(listMax, listScroll - (int) (amount * 26))); }

    /**
     * Left box: when a style is only previewed, it is shown big here (how it would look);
     * otherwise your own skin holding the item as it is now.
     */
    private void skinPreview(Tile t, int x, int y, int w, int h) {
        Ui.card(x, y, w, h, false, false);
        if (t.id.startsWith("glint")) { glintPreview(t, x, y, w, h); return; }
        GlintPreview.restore();
        if (PENDING.containsKey(t.id)) {
            String f = PENDING.get(t.id);
            int size = Math.max(32, Math.min(w - 16, h - 56));
            drawPreview(t, f, x + w / 2, y + 10 + (h - 40) / 2, size);
            Ui.textC("Preview", x + w / 2, y + 8, Ui.accent());
            Ui.textC(Ui.fit(f == null ? "Vanilla" : packName(f), w - 8), x + w / 2, y + h - 24, 0xFFFFFFFF);
            Ui.textC("Apply to use it", x + w / 2, y + h - 13, Ui.dim());
            return;
        }
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        net.minecraft.client.player.LocalPlayer pl = mc.player;
        if (pl == null) return;
        net.minecraft.world.entity.player.Inventory inv = pl.getInventory();
        int sel = de.xletxzx.visuals.V.selectedSlot(inv);
        ItemStack mainHand = inv.getItem(sel), offHand = inv.getItem(40);
        try {
            inv.setItem(sel, t.stack().copy());
            inv.setItem(40, ItemStack.EMPTY);
            Bridge.menuPreview = true;   // plain skin: no fire, name tag ...
            // as big as the box allows (a player is about 2 blocks high, the item sticks out to the side)
            int sc = Math.max(24, Math.min((int) ((h - 30) * 0.46f), (int) (w * 0.62f)));
            Ui.g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
            V.menuPlayer(
                Ui.g, x + 2, y + 4, x + w - 2, y + h - 20, sc, 0.0625f, (float) Ui.mx, (float) Ui.my, pl);
            Ui.g.disableScissor();
        } catch (Throwable ignored) {
        } finally {
            Bridge.menuPreview = false;
            inv.setItem(sel, mainHand);
            inv.setItem(40, offHand);
        }
        Ui.textC(Ui.fit(t.name, w - 8), x + w / 2, y + h - 24, 0xFFFFFFFF);
        Ui.textC("In your hand now", x + w / 2, y + h - 13, Ui.dim());
    }

    /**
     * Glint: your skin in enchanted netherite armour with an enchanted netherite sword, so you see how the glint
     * looks. A previewed (not applied) glint is swapped in for the preview only.
     */
    /** What the preview shows for one glint: the previewed pack (or VANILLA), else KEEP. */
    private static String glintSpec(String... tiles) {
        for (String id : tiles) if (PENDING.containsKey(id)) { String f = PENDING.get(id); return f == null ? GlintPreview.VANILLA : f; }
        return GlintPreview.KEEP;
    }

    private void glintPreview(Tile t, int x, int y, int w, int h) {
        boolean pending = PENDING.containsKey(t.id);
        // armour glint and item glint can be previewed on their own; the old "Glint" tile sets both
        GlintPreview.show(glintSpec("glint_armor", "glint"), glintSpec("glint_item", "glint"));
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        net.minecraft.client.player.LocalPlayer pl = mc.player;
        if (pl == null) return;
        net.minecraft.world.entity.EquipmentSlot[] slots = {
            net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
            net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET,
            net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.entity.EquipmentSlot.OFFHAND};
        net.minecraft.world.item.Item[] gear = {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS,
            Items.NETHERITE_BOOTS, Items.NETHERITE_SWORD, null};
        ItemStack[] old = new ItemStack[slots.length];
        try {
            for (int i = 0; i < slots.length; i++) {
                old[i] = pl.getItemBySlot(slots[i]);
                ItemStack st = gear[i] == null ? ItemStack.EMPTY : new ItemStack(gear[i]);
                if (!st.isEmpty()) st.set(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
                pl.setItemSlot(slots[i], st);
            }
            Bridge.menuPreview = true;   // plain skin: no fire, name tag ...
            Bridge.glintPreview = true;  // armour visible even with "Hide armor"
            int sc = Math.max(24, Math.min((int) ((h - 30) * 0.46f), (int) (w * 0.62f)));
            Ui.g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
            V.menuPlayer(
                Ui.g, x + 2, y + 4, x + w - 2, y + h - 20, sc, 0.0625f, (float) Ui.mx, (float) Ui.my, pl);
            Ui.g.disableScissor();
        } catch (Throwable ignored) {
        } finally {
            Bridge.menuPreview = false;
            Bridge.glintPreview = false;
            for (int i = 0; i < slots.length; i++) if (old[i] != null) pl.setItemSlot(slots[i], old[i]);
        }
        String f = choice(t.id);
        Ui.textC(Ui.fit(f == null ? "Vanilla" : packName(f), w - 8), x + w / 2, y + h - 24, 0xFFFFFFFF);
        String sub = t.id.equals("glint_entity") ? "Only used by older versions"
            : pending ? "Preview - Apply to use it" : t.name + " in use now";
        Ui.textC(Ui.fit(sub, w - 8), x + w / 2, y + h - 13, pending ? Ui.accent() : Ui.dim());
    }

    // ---------------------------------------------------------------- build the mix pack
    /** After the texture choices were replaced from outside (presets). */
    static void syncMix() { applied = null; }

    static Map<String, String> currentMix() { return applied != null ? applied : new HashMap<>(Config.get().mix); }

    /** Copies the chosen textures into the generated pack folder. */
    static void copyMix(Path out) throws Exception {
        // the old combined "glint" tile first, so the single glints (item / armor) win
        List<Map.Entry<String, String>> order = new ArrayList<>(currentMix().entrySet());
        // and the whole armour sets before the single pieces, so a piece wins over its set
        order.sort(Comparator.comparingInt(e -> e.getKey().equals("glint") ? 0 : PIECE.containsKey(e.getKey()) ? 2 : 1));
        for (Map.Entry<String, String> e : order) {
            Tile t = TILES.get(e.getKey());
            if (t == null) continue;
            if (PIECE.containsKey(t.id)) { copyPiece(t, e.getValue(), out); continue; }
            if (t.id.equals("egapple")) { copyEgapple(e.getValue(), out); continue; }
            if (t.id.equals("half_snow")) { copyHalfSnow(e.getValue(), out); continue; }
            for (String p : t.paths) {
                for (String q : new String[]{p, p + ".mcmeta"}) {
                    byte[] b = PackFiles.read(e.getValue(), "assets/minecraft/" + q);
                    if (b == null) continue;
                    Path dst = out.resolve("assets/minecraft/" + q);
                    Files.createDirectories(dst.getParent());
                    Files.write(dst, b);
                }
            }
        }
    }

    /** Armour pieces: their part of the worn armour picture (64 x 32 layout: x, y, w, h); null = the whole leggings picture. */
    private static final Map<String, int[]> PIECE = new HashMap<>();
    static {
        for (String m : new String[]{"diamond", "netherite"}) {
            PIECE.put(m + "_helmet", new int[]{0, 0, 64, 16});       // head + hat layer
            PIECE.put(m + "_chestplate", new int[]{16, 16, 40, 16}); // body + arms
            PIECE.put(m + "_leggings", null);
            PIECE.put(m + "_boots", new int[]{0, 16, 16, 16});      // feet
        }
    }

    /** One armour piece: its item picture, and only its part of the worn armour on top of what is there already. */
    private static void copyPiece(Tile t, String pack, Path out) throws Exception {
        String item = "assets/minecraft/" + t.paths[0], sheet = "assets/minecraft/" + t.paths[1];
        for (String q : new String[]{item, item + ".mcmeta"}) {
            byte[] b = PackFiles.read(pack, q);
            if (b == null) continue;
            Path dst = out.resolve(q);
            Files.createDirectories(dst.getParent());
            Files.write(dst, b);
        }
        byte[] src = PackFiles.read(pack, sheet);
        if (src == null) return;
        Path dst = out.resolve(sheet);
        Files.createDirectories(dst.getParent());
        int[] r = PIECE.get(t.id);
        if (r == null) { Files.write(dst, src); return; }
        byte[] baseB = Files.exists(dst) ? Files.readAllBytes(dst) : PackFiles.read(PackFiles.VANILLA, sheet);
        java.awt.image.BufferedImage s = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(src));
        java.awt.image.BufferedImage b = baseB == null ? null : javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(baseB));
        if (s == null) return;
        int sw = s.getWidth(), bw = b == null ? 0 : b.getWidth();
        int W = Math.max(sw, bw), H = W / 2, k = W / 64;
        if (k < 1) return;
        java.awt.image.BufferedImage o = new java.awt.image.BufferedImage(W, H, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = o.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (b != null) g.drawImage(b, 0, 0, W, H, null);                 // the rest stays as it was
        g.setComposite(java.awt.AlphaComposite.Src);                     // the piece replaces its part completely
        int fs = sw / 64;                                                // pixels per unit in the pack's picture
        if (fs < 1) { g.dispose(); return; }
        g.drawImage(s, r[0] * k, r[1] * k, (r[0] + r[2]) * k, (r[1] + r[3]) * k,
            r[0] * fs, r[1] * fs, (r[0] + r[2]) * fs, (r[1] + r[3]) * fs, null);
        g.dispose();
        javax.imageio.ImageIO.write(o, "png", dst.toFile());
    }

    /** Enchanted gapple: the pack's own picture (or its normal gapple) as its own texture, and a model that uses it. */
    private static void copyEgapple(String pack, Path out) throws Exception {
        String tex = "assets/minecraft/textures/item/enchanted_golden_apple.png";
        byte[] b = PackFiles.read(pack, tex);
        byte[] meta = b != null ? PackFiles.read(pack, tex + ".mcmeta") : null;
        if (b == null) {
            b = PackFiles.read(pack, "assets/minecraft/textures/item/golden_apple.png");
            meta = PackFiles.read(pack, "assets/minecraft/textures/item/golden_apple.png.mcmeta");
        }
        if (b == null) return;
        Path dst = out.resolve(tex);
        Files.createDirectories(dst.getParent());
        Files.write(dst, b);
        if (meta != null) Files.write(out.resolve(tex + ".mcmeta"), meta);
        Path model = out.resolve("assets/minecraft/models/item/enchanted_golden_apple.json");
        Files.createDirectories(model.getParent());
        Files.writeString(model, "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"minecraft:item/enchanted_golden_apple\"}}");
    }

    /** Half snow: the pack's snow picture as an own texture, and Minecraft's snow layer models (2..14) pointing to it. */
    private static void copyHalfSnow(String pack, Path out) throws Exception {
        byte[] b = PackFiles.read(pack, "assets/minecraft/textures/block/snow.png");
        if (b == null) return;
        Path dst = out.resolve("assets/minecraft/textures/block/xletxzx_half_snow.png");
        Files.createDirectories(dst.getParent());
        Files.write(dst, b);
        for (int h = 2; h <= 14; h += 2) {
            String name = "assets/minecraft/models/block/snow_height" + h + ".json";
            String json;
            try (java.io.InputStream in = net.minecraft.client.Minecraft.class.getResourceAsStream("/" + name)) {
                if (in == null) continue;
                json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            }
            json = json.replaceAll("\"(minecraft:)?block/snow\"", "\"minecraft:block/xletxzx_half_snow\"");
            Path m = out.resolve(name);
            Files.createDirectories(m.getParent());
            Files.writeString(m, json);
        }
    }

    void apply() {
        try {
            dirty = false;
            applied = new HashMap<>(mix());
            boolean any = !mix().isEmpty();
            Tweaks.rebuild(true);
            toast(any ? "Textures applied - reloading..." : "Vanilla textures - reloading...");
        } catch (Exception e) {
            toast("Could not build the pack: " + e.getClass().getSimpleName());
        }
    }

    /** Closing the menu uses the picked textures too, even without clicking "Apply". */
    void closed() {
        GlintPreview.restore();
        if (!PENDING.isEmpty()) commit();
        else if (dirty) apply();
    }
}
