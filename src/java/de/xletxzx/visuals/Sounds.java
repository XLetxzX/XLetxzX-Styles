package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Extras > Sounds: your own hit sound for every kind of item, and your own sound for many actions
 * (menu click, eating, drinking, spear lunge, bow, pearl, level up ...). Every Minecraft sound goes through
 * replace(): when you picked a sound for it, Minecraft's sound is left out and yours plays instead.
 */
public final class Sounds {
    private Sounds() {}

    /** Built-in sounds you can pick: {name, minecraft sound id}. "" = Default (Minecraft's own), "-" = Silent. */
    public static final String[][] LIB = {
        {"Default", ""}, {"Silent", "-"},
        // hits
        {"Crit", "entity.player.attack.crit"}, {"Strong Hit", "entity.player.attack.strong"}, {"Sweep", "entity.player.attack.sweep"},
        {"Knockback", "entity.player.attack.knockback"}, {"Weak Hit", "entity.player.attack.weak"}, {"No Damage", "entity.player.attack.nodamage"},
        {"Arrow Ding", "entity.arrow.hit_player"}, {"Arrow Hit", "entity.arrow.hit"}, {"Trident Hit", "item.trident.hit"},
        {"Spear Hit", "item.spear.hit"}, {"Spear Attack", "item.spear.attack"}, {"Spear Lunge", "item.spear.lunge_1"},
        {"Mace Smash", "item.mace.smash_ground_heavy"}, {"Mace Light", "item.mace.smash_ground"}, {"Mace Air", "item.mace.smash_air"},
        {"Shield Block", "item.shield.block"}, {"Shield Break", "item.shield.break"}, {"Anvil Land", "block.anvil.land"},
        {"Anvil Use", "block.anvil.use"}, {"Glass Break", "block.glass.break"}, {"Iron Golem Hit", "entity.iron_golem.attack"},
        {"Warden Impact", "entity.warden.attack_impact"}, {"Slime Squish", "entity.slime.squish"},
        // note blocks
        {"Pling", "block.note_block.pling"}, {"Bell", "block.note_block.bell"}, {"Chime", "block.note_block.chime"},
        {"Xylophone", "block.note_block.xylophone"}, {"Iron Xylophone", "block.note_block.iron_xylophone"}, {"Harp", "block.note_block.harp"},
        {"Bass", "block.note_block.bass"}, {"Bass Drum", "block.note_block.basedrum"}, {"Snare", "block.note_block.snare"},
        {"Hi-Hat", "block.note_block.hat"}, {"Flute", "block.note_block.flute"}, {"Guitar", "block.note_block.guitar"},
        {"Cow Bell", "block.note_block.cow_bell"}, {"Didgeridoo", "block.note_block.didgeridoo"}, {"Bit", "block.note_block.bit"},
        {"Banjo", "block.note_block.banjo"},
        // shiny
        {"Amethyst Chime", "block.amethyst_block.chime"}, {"Amethyst Hit", "block.amethyst_block.hit"}, {"Big Bell", "block.bell.use"},
        {"XP Orb", "entity.experience_orb.pickup"}, {"Level Up", "entity.player.levelup"}, {"Item Pickup", "entity.item.pickup"},
        {"Challenge Complete", "ui.toast.challenge_complete"}, {"Toast", "ui.toast.in"}, {"Button Click", "ui.button.click"},
        {"Bubble Pop", "ui.hud.bubble_pop"}, {"Stonecutter", "ui.stonecutter.take_result"}, {"Loom", "ui.loom.select_pattern"},
        {"Beacon On", "block.beacon.activate"}, {"Beacon Off", "block.beacon.deactivate"}, {"Beacon Power", "block.beacon.power_select"},
        {"Conduit", "block.conduit.activate"}, {"End Portal", "block.end_portal.spawn"}, {"Portal", "block.portal.trigger"},
        // boom
        {"Thunder", "entity.lightning_bolt.thunder"}, {"Lightning", "entity.lightning_bolt.impact"}, {"Explosion", "entity.generic.explode"},
        {"Firework Blast", "entity.firework_rocket.blast"}, {"Firework Twinkle", "entity.firework_rocket.twinkle"}, {"Firework Launch", "entity.firework_rocket.launch"},
        {"Totem", "item.totem.use"}, {"Sonic Boom", "entity.warden.sonic_boom"}, {"Wind Burst", "entity.wind_charge.wind_burst"},
        {"Breeze Shoot", "entity.breeze.shoot"}, {"Blaze Shoot", "entity.blaze.shoot"}, {"Ghast Shoot", "entity.ghast.shoot"},
        {"Fire Charge", "item.firecharge.use"}, {"Wither Spawn", "entity.wither.spawn"}, {"Wither Shoot", "entity.wither.shoot"},
        {"Dragon Growl", "entity.ender_dragon.growl"}, {"Trident Thunder", "item.trident.thunder"}, {"Respawn Anchor", "block.respawn_anchor.charge"},
        // teleport / magic
        {"Ender Pearl", "entity.ender_pearl.throw"}, {"Enderman Teleport", "entity.enderman.teleport"}, {"Chorus Teleport", "item.chorus_fruit.teleport"},
        {"Evoker Spell", "entity.evoker.cast_spell"}, {"Zombie Cure", "entity.zombie_villager.cure"}, {"Ender Eye", "entity.ender_eye.death"},
        // everyday
        {"Eat", "entity.generic.eat"}, {"Drink", "entity.generic.drink"}, {"Honey Drink", "item.honey_bottle.drink"}, {"Burp", "entity.player.burp"},
        {"Splash", "entity.generic.splash"}, {"Lava Pop", "block.lava.pop"}, {"Fire Out", "block.fire.extinguish"},
        {"Chest Open", "block.chest.open"}, {"Chest Close", "block.chest.close"}, {"Ender Chest", "block.ender_chest.open"},
        {"Shulker Box", "block.shulker_box.open"}, {"Wood Door", "block.wooden_door.open"}, {"Iron Door", "block.iron_door.open"},
        {"Lever", "block.lever.click"}, {"Stone Button", "block.stone_button.click_on"}, {"Dispenser", "block.dispenser.dispense"},
        {"Bottle Fill", "item.bottle.fill"}, {"Bucket Fill", "item.bucket.fill"}, {"Item Break", "entity.item.break"},
        {"Netherite Equip", "item.armor.equip_netherite"}, {"Elytra Equip", "item.armor.equip_elytra"}, {"Villager Yes", "entity.villager.yes"},
        {"Villager No", "entity.villager.no"}, {"Cat Meow", "entity.cat.ambient"}, {"Chicken Egg", "entity.chicken.egg"},
        {"Allay Give", "entity.allay.item_given"}, {"Bow Shoot", "entity.arrow.shoot"}, {"Crossbow Shoot", "item.crossbow.shoot"}
    };

    /** Hit sounds: kinds of items. {key, name, item for the icon} */
    public static final String[][] HIT = {
        {"sword", "Sword", "diamond_sword"}, {"axe", "Axe", "diamond_axe"}, {"mace", "Mace", "mace"}, {"spear", "Spear", "trident"},
        {"trident", "Trident", "trident"}, {"pickaxe", "Pickaxe", "diamond_pickaxe"}, {"shovel", "Shovel", "diamond_shovel"},
        {"hoe", "Hoe", "diamond_hoe"}, {"fist", "Fist (empty hand)", "player_head"}, {"other", "Other items", "stick"}};

    /** Actions: {key, name, item for the icon, Minecraft sound ids it replaces (start of the id)} */
    public static final String[][] EVENTS = {
        {"click", "Menu click", "stone_button", "ui.button.click"},
        {"eat", "Eating", "golden_apple", "entity.generic.eat"},
        {"drink", "Drinking", "potion", "entity.generic.drink|item.honey_bottle.drink"},
        {"burp", "Burp (done eating)", "cooked_beef", "entity.player.burp"},
        {"lunge", "Spear lunge", "trident", "item.spear.lunge_"},
        {"spearhit", "Spear hit", "trident", "item.spear.hit|item.spear_wood.hit|item.spear.attack|item.spear_wood.attack"},
        {"bow", "Bow shoot", "bow", "entity.arrow.shoot"},
        {"crossbow", "Crossbow shoot", "crossbow", "item.crossbow.shoot"},
        {"ding", "Arrow hit (ding)", "arrow", "entity.arrow.hit_player"},
        {"trident", "Trident throw", "trident", "item.trident.throw|item.trident.riptide"},
        {"pearl", "Ender pearl throw", "ender_pearl", "entity.ender_pearl.throw"},
        {"wind", "Wind charge", "wind_charge", "entity.wind_charge.throw|entity.wind_charge.wind_burst"},
        {"mace", "Mace smash", "mace", "item.mace.smash_"},
        {"shield", "Shield block", "shield", "item.shield.block"},
        {"shieldbreak", "Shield break", "shield", "item.shield.break"},
        {"levelup", "Level up", "experience_bottle", "entity.player.levelup"},
        {"xp", "XP pickup", "experience_bottle", "entity.experience_orb.pickup"},
        {"pickup", "Item pickup", "hopper", "entity.item.pickup"},
        {"break", "Item breaks", "iron_pickaxe", "entity.item.break"},
        {"equip", "Armor equip", "diamond_chestplate", "item.armor.equip_"},
        {"hurt", "You get hurt", "red_dye", "entity.player.hurt"},
        {"death", "Player death", "skeleton_skull", "entity.player.death"},
        {"explode", "Explosion / crystal", "end_crystal", "entity.generic.explode"},
        {"anchor", "Respawn anchor", "respawn_anchor", "block.respawn_anchor."},
        {"totem", "Totem pop", "totem_of_undying", "item.totem.use"},
        {"toast", "Toast (advancement)", "knowledge_book", "ui.toast.in|ui.toast.challenge_complete"},
        {"chest", "Chest open / close", "chest", "block.chest.open|block.chest.close|block.ender_chest.open|block.ender_chest.close"},
        {"door", "Doors and trapdoors", "oak_door", "block.wooden_door.|block.iron_door.|block.wooden_trapdoor.|block.iron_trapdoor."},
        {"portal", "Nether portal", "obsidian", "block.portal."},
    };

    public static Config.Snd cfg() {
        Config c = Config.get();
        if (c.snd == null) c.snd = new Config.Snd();
        if (c.snd.hit == null) c.snd.hit = new java.util.LinkedHashMap<>();
        if (c.snd.ev == null) c.snd.ev = new java.util.LinkedHashMap<>();
        return c.snd;
    }

    public static String name(String id) {
        if (id == null || id.isEmpty()) return "Default";
        for (String[] s : LIB) if (s[1].equals(id)) return s[0];
        return id;
    }

    /** True while the mod plays its own sound (so it is not replaced again). */
    private static boolean own;
    private static final Map<Integer, Long> LAST_HIT = new HashMap<>();

    private static SoundEvent event(String id) {
        return SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(id));
    }

    /** Which kind of item this is for the hit sounds. */
    static String kind(ItemStack st) {
        if (st == null || st.isEmpty()) return "fist";
        String p = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
        if (p.contains("spear")) return "spear";
        if (p.endsWith("_sword")) return "sword";
        if (p.endsWith("_axe")) return "axe";
        if (p.equals("mace")) return "mace";
        if (p.equals("trident")) return "trident";
        if (p.endsWith("_pickaxe")) return "pickaxe";
        if (p.endsWith("_shovel")) return "shovel";
        if (p.endsWith("_hoe")) return "hoe";
        return "other";
    }

    /** Plays a sound from the list for you (menu preview). */
    public static void preview(String id) {
        if (id == null || id.isEmpty() || id.equals("-")) return;
        Config.Snd c = cfg();
        own = true;
        try {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event(id), Math.max(0.5f, c.pitch / 100f), Math.max(0.05f, c.volume / 100f)));
        } catch (Throwable ignored) {
        } finally { own = false; }
    }

    /**
     * Called for every sound before Minecraft plays it. True = Minecraft's sound is left out
     * (because your own sound was played instead, or you picked "Silent").
     */
    public static boolean replace(SoundInstance s) {
        if (own || s == null || KillFx.playingOwn) return false;
        Config.Snd c = cfg();
        String path = s.getIdentifier().getPath();
        if (KillFx.mutesMace(path)) return true;
        if (!c.on) return false;
        String id = null;

        // hit sounds: Minecraft's attack sounds -> the sound you picked for the item in the hitter's hand
        // (spears make their own hit sounds instead of the normal attack sounds)
        boolean spearHit = path.startsWith("item.spear.hit") || path.startsWith("item.spear.attack")
            || path.startsWith("item.spear_wood.hit") || path.startsWith("item.spear_wood.attack");
        String spearPick = c.hit.get("spear");
        if (path.startsWith("entity.player.attack.") || (spearHit && spearPick != null && !spearPick.isEmpty())) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return false;
            Player hitter = null;
            double best = 2.5 * 2.5;
            for (Player p : mc.level.players()) {
                double d = p.distanceToSqr(s.getX(), s.getY(), s.getZ());
                if (d < best) { best = d; hitter = p; }
            }
            if (hitter == null) return false;
            if (!c.hitOthers && hitter != mc.player) return false;
            String pick = c.hit.get(kind(hitter.getMainHandItem()));
            if (pick == null || pick.isEmpty()) return false;
            // one hit makes several sounds (strong + crit + sweep): play yours only once
            long now = System.currentTimeMillis();
            Long last = LAST_HIT.get(hitter.getId());
            LAST_HIT.put(hitter.getId(), now);
            if (LAST_HIT.size() > 100) LAST_HIT.clear();
            if (last != null && now - last < 150) return true;
            id = pick;
        } else {
            for (String[] e : EVENTS) {
                String pick = c.ev.get(e[0]);
                if (pick == null || pick.isEmpty()) continue;
                for (String m : e[3].split("\\|")) if (path.startsWith(m)) { id = pick; break; }
                if (id != null) break;
            }
            if (id == null) return false;
        }
        if (id.equals("-")) return true;   // Silent
        own = true;
        try {
            float vol = Math.max(0.05f, c.volume / 100f), pitch = Math.max(0.5f, c.pitch / 100f);
            Minecraft mc = Minecraft.getInstance();
            if (s.isRelative() || mc.level == null) mc.getSoundManager().play(SimpleSoundInstance.forUI(event(id), pitch, vol));
            else mc.level.playLocalSound(s.getX(), s.getY(), s.getZ(), event(id), s.getSource() != null ? s.getSource() : SoundSource.PLAYERS, vol, pitch, false);
        } catch (Throwable ignored) {
            return false;
        } finally { own = false; }
        return true;
    }
}
