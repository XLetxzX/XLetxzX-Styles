package de.xletxzx.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The little "how it looks" picture at the top of every Extras page (not HUD Modules - that one has the HUD Editor).
 * Each picture follows the settings live.
 */
final class Previews {
    private Previews() {}

    static final int H = 100;

    /** Draws the preview of a page; returns the y below it (unchanged when the page has its own preview). */
    static int draw(int tab, int x, int y, int w) {
        if (!has(tab)) return y;
        Ui.rrect(x, y, w, H, 4, 0xFF10121C);
        Ui.border(x, y, w, H, 0x22FFFFFF);
        // your own skin on the left, holding the items this page is about (sizes, opacity, shield ... show on it)
        ItemStack[] hold = holds(tab);
        if (hold != null) {
            int sw = 84;
            Ui.g.fillGradient(x + 1, y + 1, x + sw, y + H - 1, 0xFF0B0E1E, 0xFF1A1530);
            if (!skin(x + 1, y + 12, x + sw, y + H - 2, (H - 18) / 2, hold[0], hold[1], false)) figure(x + sw / 2, y + 20, H - 26);
            Ui.fill(x + sw, y + 4, 1, H - 8, 0x22FFFFFF);
            x += sw + 4;
            w -= sw + 4;
        }
        try {
            switch (tab) {
                case ExtrasPanel.FEATURES -> features(x, y, w);
                case ExtrasPanel.TWEAKS -> tweaks(x, y, w);
                case ExtrasPanel.PERF -> perf(x, y, w);
                case ExtrasPanel.HAND -> cpvp(x, y, w);
                case ExtrasPanel.VIEWMODEL -> viewModel(x, y, w);
                case ExtrasPanel.BLOCK -> block(x, y, w);
                case ExtrasPanel.SHIELD -> shield(x, y, w);
                case ExtrasPanel.PHYS -> phys(x, y, w);
                case ExtrasPanel.BLUR -> blur(x, y, w);
                case ExtrasPanel.SATU -> satu(x, y, w);
                case ExtrasPanel.OPAC -> opac(x, y, w);
                case ExtrasPanel.ITEMHL -> itemHl(x, y, w);
                case ExtrasPanel.SPOTIFY -> spotify(x, y, w);
                default -> { }
            }
        } catch (Throwable ignored) {}
        Ui.text("Preview", x + 6, y + 4, 0x88FFFFFF);
        return y + H + 8;
    }

    /** Items your skin holds in the preview of a page {main hand, off hand}; null = no skin on that page. */
    private static ItemStack[] holds(int tab) {
        Item m, o;
        switch (tab) {
            case ExtrasPanel.FEATURES -> { m = Items.SPYGLASS; o = null; }
            case ExtrasPanel.TWEAKS -> { m = Items.TOTEM_OF_UNDYING; o = Items.SHIELD; }
            case ExtrasPanel.HAND -> { m = Items.END_CRYSTAL; o = Items.TOTEM_OF_UNDYING; }
            case ExtrasPanel.VIEWMODEL -> { m = Items.NETHERITE_SWORD; o = Items.TOTEM_OF_UNDYING; }
            case ExtrasPanel.BLOCK -> { m = Items.NETHERITE_PICKAXE; o = null; }
            case ExtrasPanel.SHIELD -> { m = Items.NETHERITE_SWORD; o = Items.SHIELD; }
            case ExtrasPanel.PHYS -> { m = Items.GOLDEN_APPLE; o = null; }
            case ExtrasPanel.BLUR, ExtrasPanel.SATU -> { m = Items.NETHERITE_SWORD; o = null; }
            case ExtrasPanel.OPAC -> { m = Items.TOTEM_OF_UNDYING; o = Items.SHIELD; }
            case ExtrasPanel.ITEMHL -> { m = Items.SPLASH_POTION; o = Items.GOLDEN_APPLE; }
            case ExtrasPanel.PERF -> { m = Items.NETHERITE_SWORD; o = null; }
            case ExtrasPanel.SPOTIFY -> { m = Items.MUSIC_DISC_CAT; o = null; }
            default -> { return null; }
        }
        return new ItemStack[]{new ItemStack(m), o == null ? ItemStack.EMPTY : new ItemStack(o)};
    }

    /** Pages that get this picture (Fonts, Nick, Hit Color, Crosshair and Kill Animation have their own). */
    static boolean has(int tab) {
        return tab == ExtrasPanel.FEATURES || tab == ExtrasPanel.TWEAKS || tab == ExtrasPanel.PERF || tab == ExtrasPanel.HAND
            || tab == ExtrasPanel.VIEWMODEL || tab == ExtrasPanel.BLOCK || tab == ExtrasPanel.SHIELD || tab == ExtrasPanel.PHYS
            || tab == ExtrasPanel.BLUR || tab == ExtrasPanel.SATU || tab == ExtrasPanel.OPAC || tab == ExtrasPanel.ITEMHL
            || tab == ExtrasPanel.SPOTIFY;
    }

    // ---------------------------------------------------------------- helpers
    private static void item(Item it, float cx, float cy, float scale) {
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(cx, cy);
        Ui.g.pose().scale(scale, scale);
        Ui.g.renderItem(new ItemStack(it), -8, -8);
        Ui.g.pose().popMatrix();
    }

    /**
     * Your own skin (the real player model, follows the mouse) in a box, holding the given items.
     * hurt = shown with the hit colour (like when you get hit). False outside a world.
     */
    static boolean skin(int x0, int y0, int x1, int y1, int scale, ItemStack main, ItemStack off, boolean hurt) {
        Minecraft mc = Minecraft.getInstance();
        net.minecraft.client.player.LocalPlayer pl = mc.player;
        if (pl == null) return false;
        net.minecraft.world.entity.EquipmentSlot MH = net.minecraft.world.entity.EquipmentSlot.MAINHAND, OH = net.minecraft.world.entity.EquipmentSlot.OFFHAND;
        ItemStack oldMain = pl.getItemBySlot(MH), oldOff = pl.getItemBySlot(OH);
        try {
            if (main != null) pl.setItemSlot(MH, main);
            if (off != null) pl.setItemSlot(OH, off);
            Bridge.hitPreview = hurt;
            Bridge.menuPreview = true;   // plain skin: no fire, name tag ...
            Ui.g.enableScissor(x0, y0, x1, y1);
            net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(
                Ui.g, x0, y0, x1, y1, scale, 0.0625f, (float) Ui.mx, (float) Ui.my, pl);
            Ui.g.disableScissor();
            return true;
        } catch (Throwable t) {
            try { Ui.g.disableScissor(); } catch (Throwable ignored) {}
            return false;
        } finally {
            Bridge.menuPreview = false;
            Bridge.hitPreview = false;
            if (main != null) pl.setItemSlot(MH, oldMain);
            if (off != null) pl.setItemSlot(OH, oldOff);
        }
    }

    /** Simple figure when there is no world (no own skin available). */
    static void figure(int cx, int top, int h) {
        int u = Math.max(1, h / 34);
        Ui.fill(cx - 4 * u, top, 8 * u, 8 * u, 0xFFC99A6B);
        Ui.fill(cx - 4 * u, top + 8 * u, 8 * u, 12 * u, 0xFF3D6FD6);
        Ui.fill(cx - 4 * u, top + 20 * u, 8 * u, 14 * u, 0xFF2A3A6A);
    }

    /** One arm of YOUR skin (front side, with sleeve), w x h pixels at x, y. */
    static void arm(int x, int y, int w, int h, boolean right) {
        Minecraft mc = Minecraft.getInstance();
        boolean slim = false;
        net.minecraft.resources.Identifier tex = null;
        try {
            if (mc.player != null) {
                net.minecraft.world.entity.player.PlayerSkin sk = mc.player.getSkin();
                tex = sk.body().texturePath();
                slim = sk.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
            }
        } catch (Throwable ignored) {}
        if (tex == null) { Ui.fill(x, y, w, h, 0xFFC99A6B); return; }
        int aw = slim ? 3 : 4;
        int u = right ? 44 : 36, v = right ? 20 : 52, su = right ? 44 : 52, sv = right ? 36 : 52;
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(x, y);
        Ui.g.pose().scale(w / (float) aw, h / 12f);
        Ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, tex, 0, 0, u, v, aw, 12, 64, 64);
        Ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, tex, 0, 0, su, sv, aw, 12, 64, 64);   // sleeve
        Ui.g.pose().popMatrix();
    }

    /** A small Minecraft-like scene: sky, sun, hills and grass. */
    private static void scene(int x, int y, int w, int h) {
        Ui.g.fillGradient(x, y, x + w, y + h, 0xFF6FA8F5, 0xFFB9D9FF);
        Ui.fill(x + w - 22, y + 8, 10, 10, 0xFFFFF3B0);
        int g = y + h * 2 / 3;
        for (int i = 0; i < w; i += 4) Ui.fill(x + i, g - (int) (Math.sin(i * 0.05) * 3) - 2, 4, 3, 0xFF5E9E3A);
        Ui.fill(x, g, w, h - (g - y), 0xFF5E9E3A);
        Ui.fill(x, g + 4, w, h - (g - y) - 4, 0xFF7A5232);
    }

    private static void tag(String s, int x, int y, int col) {
        int tw = Minecraft.getInstance().font.width(s) + 8;
        Ui.rrect(x, y, tw, 12, 3, 0xAA000000);
        Ui.text(s, x + 4, y + 2, col);
    }

    // ---------------------------------------------------------------- pages
    private static void features(int x, int y, int w) {
        Config.Fx f = Config.get().fx;
        int sw = Math.min(w - 12, 220), sx = x + (w - sw) / 2, sy = y + 14, sh = H - 20;
        scene(sx, sy, sw, sh);
        // a tree in the distance
        int tx = sx + sw / 2, gy = sy + sh * 2 / 3;
        Ui.fill(tx - 1, gy - 8, 2, 8, 0xFF5A3A22);
        Ui.fill(tx - 5, gy - 16, 10, 9, 0xFF2F7A2A);
        if (f.zoom) {   // the zoom circle shows it bigger
            int r = 20, zx = sx + sw / 2, zy = sy + sh / 2;
            float z = 70f / Math.max(30, f.zoomFov);
            for (int dy = -r; dy <= r; dy++) { int dx = (int) Math.sqrt(r * r - dy * dy); Ui.fill(zx - dx, zy + dy, dx * 2, 1, 0x30FFFFFF); }
            int big = (int) (10 * z * 1.6);
            Ui.fill(zx - 2, zy + 4, 4, (int) (9 * z), 0xFF5A3A22);
            Ui.fill(zx - big / 2, zy - big / 2, big, big, 0xFF2F7A2A);
            tag("Zoom x" + String.format("%.1f", z * 1.0f), sx + 4, sy + sh - 15, 0xFFFFFFFF);
        } else tag("Zoom off", sx + 4, sy + sh - 15, 0xFFAAAAAA);
        tag(f.noBob ? "No bobbing" : "Bobbing", sx + sw - 70, sy + 3, f.noBob ? 0xFF3DDC84 : 0xFFAAAAAA);
    }

    private static void tweaks(int x, int y, int w) {
        Config.Tweaks t = Config.get().tweaks;
        int sw = Math.min(w - 12, 240), sx = x + (w - sw) / 2, sy = y + 14, sh = H - 20;
        scene(sx, sy, sw, sh);
        // fire on the screen: lower with "Low Fire"
        int fh = t.lowFire ? Math.max(4, sh / 2 - t.fireDrop * 2) : sh * 2 / 3;
        for (int i = 0; i < sw; i += 3) {
            int hh = (int) (fh * (0.6 + 0.4 * Math.sin(i * 0.3 + System.currentTimeMillis() / 120.0)));
            Ui.g.fillGradient(sx + i, sy + sh - hh, sx + i + 3, sy + sh, 0x00FF8A00, 0xAAFF5000);
        }
        // shield and totem in the hands: lower with "Low Shield" / "Low Totem"
        int shY = sy + sh - 18 + (t.lowShield ? t.shieldDrop * 2 : 0), toY = sy + sh - 18 + (t.lowTotem ? t.totemDrop * 2 : 0);
        Ui.g.enableScissor(sx, sy, sx + sw, sy + sh);
        arm(sx + 24, shY + 4, 12, 34, false);        // your own arms hold them, like in first person
        arm(sx + sw - 36, toY + 4, 12, 34, true);
        Ui.g.disableScissor();
        item(Items.SHIELD, sx + 30, shY, 2.2f);
        item(Items.TOTEM_OF_UNDYING, sx + sw - 30, toY, 2.2f);
        tag((t.lowFire ? "Low fire" : "Normal fire"), sx + sw / 2 - 30, sy + 3, 0xFFFFFFFF);
    }

    private static void perf(int x, int y, int w) {
        Minecraft mc = Minecraft.getInstance();
        int fps = mc.getFps();
        Ui.text(fps + " FPS", x + 12, y + 20, 0xFFFFFFFF);
        int bw = w - 24, fill = (int) (bw * Math.min(1.0, fps / 360.0));
        Ui.rrect(x + 12, y + 34, bw, 8, 3, 0xFF2A2E42);
        Ui.rrect(x + 12, y + 34, Math.max(4, fill), 8, 3, fps >= 144 ? 0xFF3DDC84 : fps >= 60 ? 0xFFFFD43B : 0xFFFF5C5C);
        Config.Perf p = Config.get().perf;
        String[] names = {"Particles min", "No clouds", "No smooth light", "Fast leaves", "No shadows", "VSync off"};
        boolean[] on = {p.particlesMin, p.cloudsOff, p.aoOff, p.fastLeaves, p.shadowsOff, p.vsyncOff};
        int cx = x + 12, cy = y + 50;
        for (int i = 0; i < names.length; i++) {
            int tw = Minecraft.getInstance().font.width(names[i]) + 10;
            if (cx + tw > x + w - 8) { cx = x + 12; cy += 14; }
            Ui.rrect(cx, cy, tw, 12, 3, on[i] ? Ui.alpha(Ui.accent(), 160) : 0xFF22263A);
            Ui.text(names[i], cx + 5, cy + 2, on[i] ? 0xFFFFFFFF : 0xFF777A90);
            cx += tw + 4;
        }
    }

    private static int size(Config.Cpvp c, String id) {
        Integer v = c.itemSizes == null ? null : c.itemSizes.get(id);
        if (v != null) return v;
        return c.smallHand ? c.handScale : 100;
    }

    private static void cpvp(int x, int y, int w) {
        Config.Cpvp c = Config.get().cpvp;
        Item[] its = {Items.END_CRYSTAL, Items.OBSIDIAN, Items.TOTEM_OF_UNDYING, Items.RESPAWN_ANCHOR, Items.SHIELD};
        String[] ids = {"end_crystal", "obsidian", "totem_of_undying", "respawn_anchor", "shield"};
        int n = its.length, step = (w - 20) / n;
        for (int i = 0; i < n; i++) {
            int pct = size(c, ids[i]);
            if (ids[i].equals("shield") && Config.get().tweaks.smallShield) pct = Config.get().tweaks.shieldScale;
            float s = 2.4f * pct / 100f;
            int cx = x + 10 + step * i + step / 2;
            item(its[i], cx, y + 40, Math.max(0.5f, Math.min(4.5f, s)));
            Ui.textC(pct + " %", cx, y + H - 14, pct == 100 ? 0xFF777A90 : Ui.accent());
        }
    }

    private static void viewModel(int x, int y, int w) {
        Config.ViewModel vm = Config.get().vm;
        int sw = Math.min(w - 12, 240), sx = x + (w - sw) / 2, sy = y + 14, sh = H - 20;
        scene(sx, sy, sw, sh);
        Ui.fill(sx + sw / 2 - 1, sy + sh / 2 - 4, 2, 9, 0xCCFFFFFF);
        Ui.fill(sx + sw / 2 - 4, sy + sh / 2 - 1, 9, 2, 0xCCFFFFFF);
        hand(vm.on ? vm.main : new Config.VmHand(), sx + sw - 46, sy + sh - 10, 1, Items.NETHERITE_SWORD);
        hand(vm.on ? vm.off : new Config.VmHand(), sx + 46, sy + sh - 10, -1, Items.TOTEM_OF_UNDYING);
    }

    private static void hand(Config.VmHand h, int bx, int by, int side, Item it) {
        float s = h.scale / 100f * (1f - h.z / 250f);
        int x = bx + h.x / 4 * side, y = by - h.y / 4 - h.z / 6;
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(x, y);
        Ui.g.pose().rotate((float) Math.toRadians(h.rotZ * side));
        Ui.g.pose().scale(s, s);
        arm(-6, -4, 12, 30, side > 0);   // your own arm (skin)
        Ui.g.pose().popMatrix();
        item(it, x, y - 10 * s, 2f * s);
    }

    private static void block(int x, int y, int w) {
        Config.Hl h = Config.get().hl;
        int cx = x + w / 2, cy = y + 44, a = 22;
        // a grass block seen from above-front
        int[][] top = {{0, -a}, {a, -a / 2}, {0, 0}, {-a, -a / 2}};
        for (int r = 0; r <= a; r++) {   // top face
            int half = r <= a / 2 ? r * 2 : (a - r) * 2;
            Ui.fill(cx - half, cy - a + r, half * 2, 1, 0xFF6FAE45);
        }
        for (int r = 0; r < a; r++) {    // two side faces
            Ui.fill(cx - a, cy - a / 2 + r + (0), a, 1, 0xFF8B5A33);
            Ui.fill(cx, cy - a / 2 + r + 0, a, 1, 0xFF6E4527);
        }
        if (h.fill) {
            int fc = (h.fColor & 0xFFFFFF) | ((int) (255 * h.fOpacity / 100f) << 24);
            Ui.fill(cx - a, cy - a, a * 2, a + a / 2, fc);
        }
        Config.Layer[] ls = {h.o3, h.o2, h.o};
        int pad = 3;
        for (Config.Layer l : ls) {
            if (!l.on) continue;
            int c = (l.c1 & 0xFFFFFF) | ((int) (255 * l.opacity / 100f) << 24);
            int t = Math.max(1, l.width / 10);
            Ui.fill(cx - a - pad, cy - a - pad, a * 2 + pad * 2, t, c);
            Ui.fill(cx - a - pad, cy + a / 2 + pad - t, a * 2 + pad * 2, t, c);
            Ui.fill(cx - a - pad, cy - a - pad, t, a + a / 2 + pad * 2, c);
            Ui.fill(cx + a + pad - t, cy - a - pad, t, a + a / 2 + pad * 2, c);
            pad += 3;
        }
    }

    private static void shield(int x, int y, int w) {
        Config.Shield s = Config.get().shield;
        String[] names = {"Ready", "Blocking", "Raising", "Disabled"};
        int[] cols = {s.ready, s.block, s.raise, s.disabled};
        int step = (w - 20) / 4;
        for (int i = 0; i < 4; i++) {
            int cx = x + 10 + step * i + step / 2;
            if (s.on) Ui.rrect(cx - 18, y + 18, 36, 36, 6, Ui.alpha(cols[i], 110));
            item(Items.SHIELD, cx, y + 36, 2f);
            Ui.textC(names[i], cx, y + H - 14, s.on ? cols[i] | 0xFF000000 : 0xFF777A90);
        }
    }

    private static void phys(int x, int y, int w) {
        Config.Phys p = Config.get().phys;
        int g = y + 56;
        Ui.fill(x + 10, g, w - 20, 2, 0xFF5E9E3A);
        Item[] its = {Items.TOTEM_OF_UNDYING, Items.DIAMOND_SWORD, Items.GOLDEN_APPLE, Items.ENDER_PEARL};
        int step = (w - 20) / its.length;
        double bob = Math.sin(System.currentTimeMillis() / 300.0) * 3;
        for (int i = 0; i < its.length; i++) {
            int cx = x + 10 + step * i + step / 2;
            if (p.on) {   // lying flat on the ground
                Ui.g.pose().pushMatrix();
                Ui.g.pose().translate(cx, g - 3);
                Ui.g.pose().scale(2f, 0.6f);
                Ui.g.renderItem(new ItemStack(its[i]), -8, -8);
                Ui.g.pose().popMatrix();
            } else item(its[i], cx, (float) (g - 20 + bob), 1.8f);   // floating and turning like vanilla
        }
        Ui.textC(p.on ? "Items lie flat" : "Vanilla floating items", x + w / 2, y + H - 14, p.on ? Ui.accent() : 0xFF777A90);
    }

    private static void blur(int x, int y, int w) {
        Config.Post p = Config.get().post;
        double t = (System.currentTimeMillis() % 2000) / 2000.0;
        int bx = x + 20 + (int) ((w - 60) * (0.5 + 0.5 * Math.sin(t * Math.PI * 2)));
        int trail = p.blurOn ? p.blur * 3 : 0;
        for (int i = trail; i >= 1; i--) {
            int px = x + 20 + (int) ((w - 60) * (0.5 + 0.5 * Math.sin((t - i * 0.006) * Math.PI * 2)));
            Ui.fill(px, y + 30, 20, 20, Ui.alpha(Ui.accent(), Math.max(10, 120 - i * 120 / Math.max(1, trail))));
        }
        Ui.fill(bx, y + 30, 20, 20, Ui.accent());
        Ui.textC(p.blurOn ? "Motion blur " + p.blur : "Motion blur off", x + w / 2, y + H - 14, p.blurOn ? Ui.accent() : 0xFF777A90);
    }

    private static void satu(int x, int y, int w) {
        Config.Post p = Config.get().post;
        float sat = p.satOn ? Math.max(0f, Math.min(1f, p.sat / 10f)) : 0.55f;
        int n = 12, bw = (w - 20) / n;
        for (int i = 0; i < n; i++) {
            int c = 0xFF000000 | (java.awt.Color.HSBtoRGB(i / (float) n, sat, 0.95f) & 0xFFFFFF);
            Ui.fill(x + 10 + i * bw, y + 22, bw - 1, 32, c);
        }
        Ui.textC(p.satOn ? "Saturation " + p.sat : "Saturation off (normal colours)", x + w / 2, y + H - 14, p.satOn ? Ui.accent() : 0xFF777A90);
    }

    private static void opac(int x, int y, int w) {
        Config.Opac o = Config.get().opac;
        Item[] its = {Items.TOTEM_OF_UNDYING, Items.SHIELD, Items.END_CRYSTAL, Items.NETHERITE_SWORD};
        String[] ids = {"totem_of_undying", "shield", "end_crystal", "netherite_sword"};
        int step = (w - 20) / (its.length + 1);
        for (int i = 0; i < its.length; i++) {
            int cx = x + 10 + step * i + step / 2;
            Integer v = o.items == null ? null : o.items.get(ids[i]);
            int pct = v == null ? 100 : v;
            item(its[i], cx, y + 36, 2f);
            if (pct < 100) Ui.fill(cx - 17, y + 19, 34, 34, Ui.alpha(0xFF10121C, (int) (255 * (100 - pct) / 100f)));
            Ui.textC(pct + " %", cx, y + H - 14, pct == 100 ? 0xFF777A90 : Ui.accent());
        }
        int fx = x + 10 + step * its.length + 4, fw = step - 8;   // fire overlay opacity
        for (int i = 0; i < fw; i += 3) Ui.g.fillGradient(fx + i, y + 20, fx + i + 3, y + 54, 0x00FF8A00, Ui.alpha(0xFFFF5000, (int) (2.2 * o.fire)));
        Ui.textC("Fire " + o.fire + "%", fx + fw / 2, y + H - 14, o.fire == 100 ? 0xFF777A90 : Ui.accent());
    }

    private static void itemHl(int x, int y, int w) {
        Config.ItemHl h = Config.get().ihl;
        Item[] its = {Items.NETHERITE_SWORD, Items.SPLASH_POTION, Items.GOLDEN_APPLE, Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL,
            Items.END_CRYSTAL, Items.OBSIDIAN, Items.POTION, Items.COOKED_BEEF};
        String[] ids = {"netherite_sword", "splash_potion", "golden_apple", "totem_of_undying", "ender_pearl", "end_crystal", "obsidian", "potion", "cooked_beef"};
        int slot = 20, sx = x + (w - its.length * slot) / 2, sy = y + 26;
        for (int i = 0; i < its.length; i++) {
            int px = sx + i * slot;
            Ui.fill(px, sy, slot - 2, slot - 2, 0xFF8B8B8B);
            Ui.fill(px + 1, sy + 1, slot - 4, slot - 4, 0xFF373737);
            Boolean hl = h.items == null ? null : h.items.get(ids[i]);
            if (h.on && hl != null && hl) Ui.fill(px + 1, sy + 1, slot - 4, slot - 4, Ui.alpha(h.color, (int) (255 * h.opacity / 100f)));
            Ui.g.renderItem(new ItemStack(its[i]), px + 1, sy + 1);
        }
        Ui.textC(h.on ? "Chosen items are highlighted" : "Item Highlighter off", x + w / 2, y + H - 14, h.on ? h.color | 0xFF000000 : 0xFF777A90);
    }

    private static void spotify(int x, int y, int w) {
        Config.LyricsStyle l = Config.get().lyr;
        int bx = x + 10, by = y + 16, bw = Math.min(170, w / 2 - 10);
        Ui.rrect(bx, by, bw, 36, 4, 0xE00B0D18);
        Ui.rrect(bx + 4, by + 4, 28, 28, 3, 0xFF1DB954);
        Ui.text("Song title", bx + 38, by + 6, 0xFFFFFFFF);
        Ui.text("Artist", bx + 38, by + 17, 0xFF9A9CB8);
        double t = (System.currentTimeMillis() % 8000) / 8000.0;
        Ui.fill(bx + 38, by + 29, bw - 44, 2, 0xFF2A2E42);
        Ui.fill(bx + 38, by + 29, (int) ((bw - 44) * t), 2, 0xFF1DB954);
        // a lyrics line in your colours, word by word
        String[] words = {"Never", "gonna", "give", "you", "up"};
        int sung = (int) ((System.currentTimeMillis() % 3000) / 600);
        int lx = x + w / 2 + 10, ly = y + 30;
        net.minecraft.network.chat.Style st = Ui.style(l.font, l.bold, l.italic, l.underline);
        for (int i = 0; i < words.length; i++) {
            int c = l.rainbow ? (0xFF000000 | java.awt.Color.HSBtoRGB(i / 5f, 0.6f, 1f)) : (!l.words || i < sung ? l.color : i == sung ? l.nowColor : l.nextColor);
            net.minecraft.network.chat.Component cp = net.minecraft.network.chat.Component.literal(words[i] + " ");
            if (st != null) cp = cp.copy().withStyle(st);
            Ui.g.drawString(Minecraft.getInstance().font, cp, lx, ly, c, l.shadow);
            lx += Minecraft.getInstance().font.width(cp);
        }
    }
}
