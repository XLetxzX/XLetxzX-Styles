package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Armor HUD warning: when a worn armour piece is almost broken, a small box at the top right shows which piece
 * and how much durability is left - with a quiet warning sound (once, and again when it gets even lower).
 */
public final class ArmorWarn {
    private ArmorWarn() {}

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    static final String[] NAMES = {"Helmet", "Chestplate", "Leggings", "Boots"};
    /** per piece: the lowest warning step already played (100 = none yet) */
    private static final int[] PLAYED = {100, 100, 100, 100};
    private static final String[] LAST_ITEM = {"", "", "", ""};
    /** per piece: until when its warning is shown (only a short time, then it goes away until it gets lower) */
    private static final long[] SHOW_UNTIL = new long[4];
    private static long test;   // "Test" button on the page: show the warning for a moment

    static void test() {
        test = System.currentTimeMillis() + Math.max(1, Math.min(30, Config.get().armorHud.warnSecs == 0 ? 4 : Config.get().armorHud.warnSecs)) * 1000L;
        sound(Minecraft.getInstance(), false);
    }

    static void tick(Minecraft mc) {
        Config.ArmorHud a = Config.get().armorHud;
        if (mc.player == null || a == null || !a.warn) { java.util.Arrays.fill(PLAYED, 100); return; }
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getItemBySlot(SLOTS[i]);
            String id = st.isEmpty() ? "" : DurabilityGuard.id(st) + st.getMaxDamage();
            if (!id.equals(LAST_ITEM[i])) { LAST_ITEM[i] = id; PLAYED[i] = 100; }   // other piece put on
            int p = DurabilityGuard.percent(st);
            if (p < 0 || p > a.warnAt) { if (p > a.warnAt) PLAYED[i] = 100; continue; }
            // steps: at the limit, then at half of it, then at 1 % (or last uses)
            int step = p <= 1 ? 1 : p <= a.warnAt / 2 ? a.warnAt / 2 : a.warnAt;
            if (step < PLAYED[i]) {
                PLAYED[i] = step;
                SHOW_UNTIL[i] = System.currentTimeMillis() + Math.max(1, a.warnSecs) * 1000L;   // the box comes for a moment
                if (a.warnSound) sound(mc, step <= 1);
            }
        }
    }

    private static void sound(Minecraft mc, boolean urgent) {
        try {
            float vol = Math.max(0.02f, Config.get().armorHud.warnVolume / 100f) * 0.6f;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), urgent ? 0.7f : 1.0f, vol));
            if (urgent) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), 0.6f, vol * 0.8f));
        } catch (Throwable ignored) {}
    }

    /** The warning box at the top right (below the potion effect icons). */
    static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config.ArmorHud a = Config.get().armorHud;
        if (mc.player == null || a == null || !a.warn || de.xletxzx.visuals.V.hideGui(mc)) return;
        boolean testing = System.currentTimeMillis() < test;
        if (!testing && Ego.hidden(ExtrasPanel.ARMORT)) return;
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        long now = System.currentTimeMillis();
        float fade = testing ? Math.min(1f, (test - now) / 400f) : 0f;
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getItemBySlot(SLOTS[i]);
            int p = DurabilityGuard.percent(st);
            if (testing && rows.isEmpty() && i == 1) {   // example row for the test button
                ItemStack ex = st.isEmpty() ? new ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE) : st;
                rows.add(new Object[]{ex, NAMES[i], 24, 528, 4});
                continue;
            }
            if (p < 0 || p > a.warnAt) continue;
            if (a.warnSecs > 0 && now >= SHOW_UNTIL[i]) continue;   // shown only for a short time
            if (a.warnSecs > 0) fade = Math.max(fade, Math.min(1f, (SHOW_UNTIL[i] - now) / 400f));
            else fade = 1f;
            int left = st.isDamageableItem() ? st.getMaxDamage() - st.getDamageValue() : -1;
            rows.add(new Object[]{st, NAMES[i], left, st.isDamageableItem() ? st.getMaxDamage() : -1, p});
        }
        if (rows.isEmpty()) return;
        var font = mc.font;
        int sw = g.guiWidth();
        int w = 0;
        for (Object[] r : rows) w = Math.max(w, font.width(text(r)) + 30);
        w = Math.max(w, font.width("Armor almost broken!") + 12);
        int h = 14 + rows.size() * 18;
        // at the end it slides out to the right
        float out = 1f - fade;
        int x = sw - w - 4 + Math.round(out * out * (w + 8)), y = 4 +(mc.player.getActiveEffects().isEmpty() ? 0 : 52);
        float t = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 180.0));
        int edge = Ui.mix(0xFFFF2A2A, 0xFFFFB02E, t);
        Tone.fill(g, x, y, x + w, y + h, 0xC0101018);
        Tone.fill(g, x, y, x + w, y + 1, edge);
        Tone.fill(g, x, y + h - 1, x + w, y + h, edge);
        Tone.fill(g, x, y, x + 1, y + h, edge);
        Tone.fill(g, x + w - 1, y, x + w, y + h, edge);
        Tone.text(g, font, "⚠ Armor almost broken!", x + 5, y + 4, 0xFFFF5A5A);
        int ry = y + 14;
        for (Object[] r : rows) {
            g.renderItem((ItemStack) r[0], x + 4, ry);
            int p = (int) r[4];
            int col = p <= 3 ? 0xFFFF4040 : p <= 7 ? 0xFFFF8A3D : 0xFFFFD23D;
            Tone.text(g, font, text(r), x + 24, ry + 5, col);
            ry += 18;
        }
    }

    private static String text(Object[] r) {
        int left = (int) r[2], max = (int) r[3], p = (int) r[4];
        return r[1] + ": " + (left >= 0 ? left + " / " + max + "  (" + p + "%)" : p + "%");
    }
}
