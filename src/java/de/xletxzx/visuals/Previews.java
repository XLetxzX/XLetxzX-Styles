package de.xletxzx.visuals;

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
        // clean frame: dark rounded card, thin outline, a soft accent light at the top
        Ui.rrect(x, y, w, H, 6, Ui.alpha(Ui.mix(0xFF2A2E44, Ui.accent(), 0.35f), 160));
        Ui.rrect(x + 1, y + 1, w - 2, H - 2, 5, 0xFF10121C);
        Ui.grad(x + 2, y + 2, w - 4, 16, Ui.alpha(Ui.accent(), 34), 0x00000000);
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
                case ExtrasPanel.NEA -> nea(x, y, w);
                case ExtrasPanel.DROPS -> drops(x, y, w);
                case ExtrasPanel.DISC -> disc(x, y, w);
                case ExtrasPanel.SCHAT -> schat(x, y, w);
                case ExtrasPanel.WAYPOINTS -> waypoints(x, y, w);
                case ExtrasPanel.ARMORT -> armor(x, y, w);
                case ExtrasPanel.CHATK -> chatKeys(x, y, w);
                case ExtrasPanel.CPVP -> cpvpPage(x, y, w);
                case ExtrasPanel.SOUNDS -> sounds(x, y, w);
                case ExtrasPanel.SKY -> sky(x, y, w);
                case ExtrasPanel.DURA -> dura(x, y, w);
                case ExtrasPanel.PARTS -> parts(x, y, w);
                case ExtrasPanel.SHADE -> shade(x, y, w);
                case ExtrasPanel.FULLB -> fullb(x, y, w);
                case ExtrasPanel.SFIX -> sfix(x, y, w);
                case ExtrasPanel.AURA -> aura(x, y, w);
                case ExtrasPanel.TITLE -> title(x, y, w);
                case ExtrasPanel.CLEANF3 -> f3(x, y, w);
                case ExtrasPanel.ZOOM -> zoom(x, y, w);
                default -> { }
            }
        } catch (Throwable ignored) {}
        // "PREVIEW" chip top right with a small live dot
        String pv = "PREVIEW";
        int pw = Minecraft.getInstance().font.width(pv) + 16;
        Ui.rrect(x + w - pw - 6, y + 4, pw, 11, 3, 0xAA000000);
        int dotA = 140 + (int) (100 * Math.sin(System.currentTimeMillis() / 400.0));
        Ui.rrect(x + w - pw - 2, y + 8, 4, 4, 2, Ui.alpha(0xFF4ADE80, dotA));
        Ui.text(pv, x + w - pw + 5, y + 6, 0xAAFFFFFF);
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
            case ExtrasPanel.NEA -> {   // the item chosen on the page (or a lantern), held with its pose
                Item s = ExtrasPanel.neaSel.isEmpty() || "*".equals(ExtrasPanel.neaSel) ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(ExtrasPanel.neaSel));
                m = s == null || s == Items.AIR ? Items.LANTERN : s; o = null;
            }
            case ExtrasPanel.ARMORT -> { m = Items.NETHERITE_SWORD; o = null; }
            case ExtrasPanel.CPVP -> { m = Items.END_CRYSTAL; o = Items.TOTEM_OF_UNDYING; }
            case ExtrasPanel.DURA -> { m = Items.NETHERITE_PICKAXE; o = null; }
            case ExtrasPanel.SFIX -> { m = Items.NETHERITE_AXE; o = Items.SHIELD; }
            default -> { return null; }
        }
        return new ItemStack[]{new ItemStack(m), o == null ? ItemStack.EMPTY : new ItemStack(o)};
    }

    /** Pages that get this picture (Fonts, Nick, Hit Color, Crosshair and Kill Animation have their own). */
    static boolean has(int tab) {
        return tab == ExtrasPanel.FEATURES || tab == ExtrasPanel.TWEAKS || tab == ExtrasPanel.PERF || tab == ExtrasPanel.HAND
            || tab == ExtrasPanel.VIEWMODEL || tab == ExtrasPanel.BLOCK || tab == ExtrasPanel.SHIELD || tab == ExtrasPanel.PHYS
            || tab == ExtrasPanel.BLUR || tab == ExtrasPanel.SATU || tab == ExtrasPanel.OPAC || tab == ExtrasPanel.ITEMHL
            || tab == ExtrasPanel.SPOTIFY || tab == ExtrasPanel.NEA || tab == ExtrasPanel.DROPS || tab == ExtrasPanel.DISC
            || tab == ExtrasPanel.SCHAT || tab == ExtrasPanel.WAYPOINTS || tab == ExtrasPanel.ARMORT || tab == ExtrasPanel.CHATK
            || tab == ExtrasPanel.CPVP || tab == ExtrasPanel.SOUNDS || tab == ExtrasPanel.SKY || tab == ExtrasPanel.DURA
            || tab == ExtrasPanel.PARTS || tab == ExtrasPanel.SHADE || tab == ExtrasPanel.FULLB || tab == ExtrasPanel.SFIX
            || tab == ExtrasPanel.AURA || tab == ExtrasPanel.TITLE || tab == ExtrasPanel.CLEANF3 || tab == ExtrasPanel.ZOOM;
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
            V.menuPlayer(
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
                Object sk = mc.player.getSkin();
                tex = de.xletxzx.visuals.V.skinTexture(sk);
                slim = de.xletxzx.visuals.V.slim(sk);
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
        tag(f.noBob ? "No bobbing" : "Bobbing", sx + sw - 70, sy + 3, f.noBob ? 0xFF3DDC84 : 0xFFAAAAAA);
    }

    private static final Zoom.Glide ZOOM = new Zoom.Glide();

    /** Zooms in and out by itself with your times and movements. */
    private static void zoom(int x, int y, int w) {
        Config.Zm c = Config.get().zm;
        int sw = Math.min(w - 12, 220), sx = x + (w - sw) / 2, sy = y + 14, sh = H - 20;
        long now = System.nanoTime(), in = c.inTime * 100L + 900, all = in + c.outTime * 100L + 900;
        float t = ZOOM.get(now / 1_000_000L % all < in, now, c.inTime, c.outTime, c.inEase, c.outEase);
        float z = 1f + (Math.min(6f, c.amount / 10f) - 1f) * t;
        Ui.g.enableScissor(sx, sy, sx + sw, sy + sh);
        Ui.g.fillGradient(sx, sy, sx + sw, sy + sh, 0xFF6FA8F5, 0xFFB9D9FF);
        int mx = sx + sw / 2, my = sy + sh / 2;
        int ground = my + Math.round(8 * z);
        Ui.fill(sx, ground, sw, Math.max(0, sy + sh - ground), 0xFF5E9E3A);
        Ui.fill(mx - Math.round(z), my, Math.max(2, Math.round(2 * z)), Math.round(8 * z), 0xFF5A3A22);
        Ui.fill(mx - Math.round(5 * z), my - Math.round(8 * z), Math.round(10 * z), Math.round(9 * z), 0xFF2F7A2A);
        Ui.g.disableScissor();
        tag(c.on ? String.format(java.util.Locale.ROOT, "%.1fx", 1f + (c.amount / 10f - 1f) * t) : "Zoom off", sx + 4, sy + sh - 15, c.on ? 0xFFFFFFFF : 0xFFAAAAAA);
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
            float size = p.on ? Math.max(0.3f, Math.min(1.6f, p.size / 100f)) : 1f;
            if (p.on && p.flat) {   // lying flat on the ground
                Ui.g.pose().pushMatrix();
                Ui.g.pose().translate(cx, g - 3 * size);
                Ui.g.pose().scale(2f * size, 0.6f * size);
                Ui.g.renderItem(new ItemStack(its[i]), -8, -8);
                Ui.g.pose().popMatrix();
            } else item(its[i], cx, (float) (g - 20 * size + bob), 1.8f * size);   // floating and turning like vanilla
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
            boolean mk = h.on && hl != null && hl;
            double time = System.currentTimeMillis() / 1000.0, beat = h.pulse ? 0.65 + 0.35 * Math.sin(time * 4) : 1;
            int col = h.rainbow ? Ui.hsv((float) ((time * 0.25) % 1.0), 0.85f, 1f) : h.color;
            if (mk && h.look != 2) Ui.fill(px + 1, sy + 1, slot - 4, slot - 4, Ui.alpha(col, (int) (255 * h.opacity / 100f * beat)));
            Ui.g.renderItem(new ItemStack(its[i]), px + 1, sy + 1);
            if (mk && h.look != 1) {
                int e = Ui.alpha(h.ownEdge ? h.edgeColor : col, (int) (255 * beat)), n = Math.max(1, Math.min(4, h.edge)), q = slot - 4;
                Ui.fill(px + 1, sy + 1, q, n, e); Ui.fill(px + 1, sy + 1 + q - n, q, n, e);
                Ui.fill(px + 1, sy + 1 + n, n, q - 2 * n, e); Ui.fill(px + 1 + q - n, sy + 1 + n, n, q - 2 * n, e);
            }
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
        // a lyrics line with your style and text effect, word by word (like in game)
        String line = l.upper ? "SING ALONG WITH YOUR MUSIC" : "Sing along with your music";
        net.minecraft.network.chat.Style st = Ui.style(l.font, l.bold, l.italic, l.underline);
        long now = System.currentTimeMillis(), per = 420;
        int sung = l.words ? (int) ((now % (8 * per)) / per) : Integer.MAX_VALUE;
        float prog = l.words ? (now % per) / (float) per : 1f;
        net.minecraft.client.gui.Font f = Minecraft.getInstance().font;
        int lw = LyricsFx.width(f, line, st);
        float sc = Math.min(1.3f, (w / 2f - 16) / Math.max(1, lw));
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(x + w * 3 / 4f - lw * sc / 2f, y + 30);
        Ui.g.pose().scale(sc, sc);
        LyricsFx.draw(Ui.g, f, l, st, line, sung, prog, 1f);
        Ui.g.pose().popMatrix();
        Ui.textC(l.fx > 0 ? LyricsFx.EFFECTS[Math.min(l.fx, LyricsFx.EFFECTS.length - 1)] : "No text effect", x + w * 3 / 4, y + H - 14, l.fx > 0 ? Ui.accent() : 0xFF777A90);
    }

    // ---------------------------------------------------------------- more pages
    private static void chip(String s, boolean on, int x, int y) {
        int tw = Minecraft.getInstance().font.width(s) + 10;
        Ui.rrect(x, y, tw, 12, 3, on ? Ui.alpha(Ui.accent(), 150) : 0xFF22263A);
        Ui.text(s, x + 5, y + 2, on ? 0xFFFFFFFF : 0xFF777A90);
    }

    private static int chips(String[] names, boolean[] on, int x, int y, int w) {
        int cx = x, cy = y;
        for (int i = 0; i < names.length; i++) {
            int tw = Minecraft.getInstance().font.width(names[i]) + 10;
            if (cx + tw > x + w) { cx = x; cy += 14; }
            chip(names[i], on[i], cx, cy);
            cx += tw + 4;
        }
        return cy + 14;
    }

    private static void nea(int x, int y, int w) {
        Config.Nea n = Config.get().nea;
        boolean all = "*".equals(ExtrasPanel.neaSel);
        String sel = ExtrasPanel.neaSel.isEmpty() ? "lantern" : ExtrasPanel.neaSel;
        Integer p = all || n.poses == null ? null : n.poses.get(sel);
        int pose = all ? n.allPose : p == null ? n.allPose : p;
        Ui.text(n.on ? "Your skin holds:" : "Not Enough Animations is off", x + 10, y + 18, n.on ? 0xFFFFFFFF : 0xFF777A90);
        Ui.text((all ? "All items" : ExtrasPanel.pretty(sel)) + "  -  " + Nea.POSES[Math.max(0, Math.min(Nea.POSES.length - 1, pose))], x + 10, y + 30, Ui.accent());
        chips(new String[]{"Smooth", "Eating", "Ladders", "Boat", "Riding", "Item poses", "Other players"},
            new boolean[]{n.smooth, n.eat, n.ladder, n.boat, n.horse, n.held, n.others}, x + 10, y + 46, w - 20);
    }

    private static void drops(int x, int y, int w) {
        Config.Glow gl = Config.get().glow;
        Config.Loot lo = Config.get().loot;
        int g = y + 62;
        Ui.fill(x + 10, g, w - 20, 2, 0xFF5E9E3A);
        Item[] its = {Items.TOTEM_OF_UNDYING, Items.DIAMOND, Items.ENCHANTED_GOLDEN_APPLE, Items.NETHERITE_INGOT, Items.ENDER_PEARL};
        int step = (w - 20) / its.length;
        long now = System.currentTimeMillis();
        for (int i = 0; i < its.length; i++) {
            int cx = x + 10 + step * i + step / 2;
            int col = gl.rainbow || gl.colorMode == 1 ? (0xFF000000 | java.awt.Color.HSBtoRGB(((now / 20 + i * 60) % 360) / 360f, 0.7f, 1f)) : gl.color;
            float pulse = gl.pulse ? 0.6f + 0.4f * (float) Math.sin(now / 250.0 + i) : 1f;
            for (int r = 16; r >= 4; r -= 3)   // soft glow under the item
                Ui.rrect(cx - r, g - 18 - r / 2, r * 2, r, r / 2, Ui.alpha(col, (int) (28 * pulse * gl.power / 100f)));
            float bob = (float) Math.sin(now / 300.0 + i) * 2f;
            item(its[i], cx, g - 14 + (lo.on ? 0 : bob), 1.6f);
        }
        String ls = lo.on ? "Fancy Loot on" : "Normal drops";
        tag("Glow", x + 10, y + 16, gl.color | 0xFF000000);
        tag(ls, x + w - 14 - Minecraft.getInstance().font.width(ls) - 8, y + 16, lo.on ? Ui.accent() : 0xFFAAAAAA);
        Ui.textC("Items on the ground glow in your colour", x + w / 2, y + H - 14, 0xFF9A9CB8);
    }

    private static void disc(int x, int y, int w) {
        Config.Dc d = Config.get().dc;
        int bw = Math.min(200, w - 40), bx = x + (w - bw) / 2, by = y + 30;
        long now = System.currentTimeMillis();
        String label;
        int col = 0xFF2A2E42;
        if (!d.on) label = "Disconnect";
        else if (d.mode == 0) {   // click twice
            boolean armed = (now / 1500) % 2 == 1;
            label = armed ? "Click again to leave" : "Disconnect";
            if (armed) col = 0xFF7A2A2A;
        } else {                  // countdown
            int secs = Math.max(1, d.secs);
            long left = secs - (now / 1000) % (secs + 2);
            label = left > 0 ? "Disconnect (" + left + ")" : "Disconnect";
            if (left > 0) col = 0xFF3A3020;
        }
        Ui.rrect(bx, by, bw, 20, 4, col);
        Ui.border(bx, by, bw, 20, 0x33FFFFFF);
        Ui.textC(label, bx + bw / 2, by + 6, 0xFFFFFFFF);
        Ui.textC(!d.on ? "Off: one click leaves at once" : d.mode == 0 ? "Click twice to leave" : "The button waits " + d.secs + " s", x + w / 2, y + H - 14, d.on ? Ui.accent() : 0xFF777A90);
    }

    private static void schat(int x, int y, int w) {
        Config.SChat s = Config.get().schat;
        int half = (w - 30) / 2;
        Ui.rrect(x + 10, y + 16, half, 64, 3, 0x88000000);
        Ui.text("Chat", x + 14, y + 19, 0xFF9A9CB8);
        Ui.text("<Steve> gg", x + 14, y + 34, 0xFFFFFFFF);
        Ui.text("<Alex> one more?", x + 14, y + 46, 0xFFFFFFFF);
        int sx = x + 20 + half;
        String name = s.wins != null && !s.wins.isEmpty() ? s.wins.get(0).name : "Second Chat";
        Ui.rrect(sx, y + 16, half, 64, 3, s.on ? Ui.alpha(Ui.accent(), 60) : 0x55000000);
        Ui.text(Ui.fit(name, half - 8), sx + 4, y + 19, s.on ? Ui.accent() : 0xFF777A90);
        Ui.text("[Party] Bob: ready", sx + 4, y + 34, s.on ? 0xFFFFFFFF : 0xFF777A90);
        Ui.text("[Server] Event starts", sx + 4, y + 46, s.on ? 0xFFFFFFFF : 0xFF777A90);
        Ui.textC(s.on ? "Messages that match your rules go to the second window" : "Second Chat is off", x + w / 2, y + H - 14, s.on ? 0xFF9A9CB8 : 0xFF777A90);
    }

    private static void waypoints(int x, int y, int w) {
        Waypoints.Data c = Waypoints.cfg();
        int sw = Math.min(w - 12, 240), sx = x + (w - sw) / 2, sy = y + 14, sh = H - 20;
        scene(sx, sy, sw, sh);
        String name = "Base";
        int col = 0xFF3DD5FF;
        if (c.list != null && !c.list.isEmpty()) { name = c.list.get(0).name; col = c.list.get(0).color; }
        int bx = sx + sw / 2;
        long now = System.currentTimeMillis();
        int a = 120 + (int) (40 * Math.sin(now / 400.0));
        Ui.g.fillGradient(bx - 2, sy, bx + 2, sy + sh * 2 / 3, Ui.alpha(col, 0), Ui.alpha(col, a));   // beam
        String lbl = name + (c.distance ? "  128m" : "");
        int tw = Minecraft.getInstance().font.width(lbl) + 8;
        Ui.rrect(bx - tw / 2, sy + 10, tw, 12, 3, 0xAA000000);
        Ui.rrect(bx - tw / 2, sy + 10, 2, 12, 1, col | 0xFF000000);
        Ui.text(lbl, bx - tw / 2 + 5, sy + 12, 0xFFFFFFFF);
        if (c.coords) Ui.textC("120 64 -300", bx, sy + 25, 0xFFDDDDDD);
    }

    private static void armor(int x, int y, int w) {
        Config.ArmorHud a = Config.get().armorHud;
        Item[] its = {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS};
        int[] pct = {92, 78, 64, 8};
        int bx = x + 14, by = y + 16;
        for (int i = 0; i < 4; i++) {
            if (!a.show[i]) continue;
            int px = a.horizontal ? bx + i * 46 : bx, py = a.horizontal ? by + 10 : by + i * 19;
            Ui.g.renderItem(new ItemStack(its[i]), px, py);
            int c = a.ownColor[i] ? a.color[i] : pct[i] <= a.warnAt ? 0xFFFF5C5C : pct[i] < 50 ? 0xFFFFC94A : 0xFF4ADE80;
            String v = a.dura == 0 ? String.valueOf(pct[i] * 4) : a.dura == 1 ? pct[i] + "%" : "";
            if (a.dura == 2) { Ui.fill(px + 18, py + 7, 22, 3, 0xFF22263A); Ui.fill(px + 18, py + 7, 22 * pct[i] / 100, 3, c); }
            else if (!v.isEmpty()) Ui.text(v, px + 18, py + 4, c);
        }
        if (a.warn) {   // the warning box top right
            String m = "Boots almost broken!";
            int tw = Minecraft.getInstance().font.width(m) + 22;
            int wx = x + w - tw - 8, wy = y + 16;
            Ui.rrect(wx, wy, tw, 16, 3, 0xEE1A0B0B);
            Ui.fill(wx, wy, 2, 16, 0xFFFF5C5C);
            Icons.draw(Ui.g, "warn", wx + 6, wy + 4, 0xFFFFC94A);
            Ui.text(m, wx + 16, wy + 4, 0xFFFFD0D0);
        }
    }

    private static void chatKeys(int x, int y, int w) {
        Config.ChatKeys c = Config.get().chatKeys;
        int key = -1; String text = "/spawn";
        if (c.list != null && !c.list.isEmpty()) { key = c.list.get(0).key; if (!c.list.get(0).text.isEmpty()) text = c.list.get(0).text; }
        String kn = key < 0 ? "G" : ExtrasPanel.keyName(key);
        int kw = Math.max(22, Minecraft.getInstance().font.width(kn) + 12);
        int cx = x + w / 2 - 70, cy = y + 30;
        boolean press = (System.currentTimeMillis() / 700) % 3 == 0;
        Ui.rrect(cx, cy + (press ? 2 : 0), kw, 20, 4, 0xFFE6E6F2);
        Ui.rrect(cx, cy + 18, kw, 4, 2, 0xFF9A9CB8);
        Ui.textC(kn, cx + kw / 2, cy + 6 + (press ? 2 : 0), 0xFF1A1C28);
        Icons.draw(Ui.g, "right", cx + kw + 10, cy + 7, Ui.accent());
        int mx = cx + kw + 26;
        String t = Ui.fit(text, w / 2);
        Ui.rrect(mx, cy + 2, Minecraft.getInstance().font.width(t) + 10, 16, 3, 0x88000000);
        Ui.text(t, mx + 5, cy + 6, press ? 0xFFFFFFFF : 0xFFBBBBCC);
        Ui.textC(c.on ? "One key sends your message" : "Chat Hotkeys are off", x + w / 2, y + H - 14, c.on ? Ui.accent() : 0xFF777A90);
    }

    // ---------------------------------------------------------------- pages (build 2026-12-11 night)
    /** A little block seen from the front-left: top, left side and right side in their own colours. */
    private static void cube(int cx, int cy, int a, int top, int left, int right) {
        for (int r = 0; r <= a; r++) {   // top (diamond)
            int half = r <= a / 2 ? r * 2 : (a - r) * 2;
            Ui.fill(cx - half, cy - a + r, half * 2, 1, top);
        }
        for (int r = 0; r < a; r++) {    // sides, slanted like the top edge
            for (int i = 0; i < a; i += 2) {
                int dy = i / 2;
                Ui.fill(cx - a + i, cy - a / 2 + dy + r, 2, 1, left);
                Ui.fill(cx + i, cy - dy + r, 2, 1, right);
            }
        }
    }

    private static void cpvpPage(int x, int y, int w) {
        Config.Cpvp c = Config.get().cpvp;
        Config.Tweaks t = Config.get().tweaks;
        long now = System.currentTimeMillis();
        int half = (w - 20) / 2;
        // left: the crystal blows up (or not, with "no crystal explosion")
        int cx = x + 10 + half / 2, cy = y + 50;
        double k = (now % 1600) / 1600.0;
        if (k < 0.5 || c.noCrystalExpl) item(Items.END_CRYSTAL, cx, cy, 2.2f);
        else {
            int r = (int) (6 + 30 * (k - 0.5) * 2);
            int a = (int) (200 * (1 - (k - 0.5) * 2));
            for (int i = 0; i < 10; i++) {
                double ang = i * Math.PI / 5 + k * 3;
                Ui.rrect(cx + (int) (Math.cos(ang) * r) - 3, cy + (int) (Math.sin(ang) * r * 0.7) - 3, 6, 6, 3, Ui.alpha(0xFFFFB347, Math.max(0, a)));
            }
            Ui.rrect(cx - r / 3, cy - r / 4, r * 2 / 3, r / 2, r / 4, Ui.alpha(0xFFFFFFFF, Math.max(0, a / 2)));
        }
        Ui.textC(c.noCrystalExpl ? "No explosion" : "Explosion", cx, y + H - 14, c.noCrystalExpl ? Ui.accent() : 0xFF777A90);
        // right: the totem pop, smaller with "Totem pop size"
        int tx = x + 20 + half + half / 2;
        float ps = t.lowTotemPop ? Math.max(0.1f, t.popScale / 100f) : 1f;
        float pk = (float) ((now % 1400) / 1400.0);
        float s = 3.2f * ps * (0.6f + 0.6f * (float) Math.sin(Math.min(1f, pk * 1.6f) * Math.PI / 2));
        item(Items.TOTEM_OF_UNDYING, tx, cy - 4, Math.max(0.4f, s));
        Ui.textC(t.lowTotemPop ? "Pop " + t.popScale + " %" : "Normal pop", tx, y + H - 14, t.lowTotemPop ? Ui.accent() : 0xFF777A90);
        chips(new String[]{"No fire", "Silent totem", "Silent crystal"}, new boolean[]{t.noFireEgo, c.noTotemSnd, c.noCrystalSnd}, x + 10, y + 4, w - 90);
    }

    private static void sounds(int x, int y, int w) {
        Config.Snd c = Sounds.cfg();
        long now = System.currentTimeMillis();
        item(Items.NOTE_BLOCK, x + 30, y + 46, 2.2f);
        // sound waves: higher with the volume, faster with the pitch
        int bars = Math.max(8, (w - 90) / 6), bx = x + 60;
        float vol = c.on ? c.volume / 100f : 0.35f, sp = c.pitch / 100f;
        for (int i = 0; i < bars; i++) {
            double v = Math.abs(Math.sin(i * 0.55 + now / (160.0 / sp))) * 0.7 + Math.abs(Math.sin(i * 1.3 - now / 300.0)) * 0.3;
            int h = Math.max(2, (int) (v * 30 * Math.min(2f, vol)));
            Ui.rrect(bx + i * 6, y + 46 - h / 2, 4, h, 2, c.on ? Ui.alpha(Ui.accent(), 120 + (int) (v * 135)) : 0xFF3A3E52);
        }
        String sw = Sounds.name(c.hit.getOrDefault("sword", ""));
        tag("Sword hit: " + sw, x + 60, y + 16, c.on ? 0xFFFFFFFF : 0xFFAAAAAA);
        Ui.textC(c.on ? "Volume " + c.volume + " %   Pitch " + c.pitch + " %" : "Custom sounds are off", x + w / 2 + 20, y + H - 14, c.on ? Ui.accent() : 0xFF777A90);
    }

    private static void sky(int x, int y, int w) {
        int sw = Math.min(w - 12, 260), sx = x + (w - sw) / 2, sy = y + 14, sh = H - 20;
        // day -> sunset -> night -> sunrise, looping
        double t = (System.currentTimeMillis() % 12000) / 12000.0;
        float night = (float) Math.max(0, Math.sin(t * Math.PI * 2));
        int top = Ui.mix(0xFF4F8FEA, 0xFF0A0E24, night), bot = Ui.mix(0xFFB9D9FF, 0xFF2A2350, night);
        Ui.g.fillGradient(sx, sy, sx + sw, sy + sh, top, bot);
        if (night > 0.2f) for (int i = 0; i < 26; i++) {   // stars
            int px = sx + (i * 73 % sw), py = sy + (i * 37 % (sh * 2 / 3));
            Ui.fill(px, py, 1, 1, Ui.alpha(0xFFFFFFFF, (int) (220 * night)));
        }
        double ang = t * Math.PI * 2;   // sun goes down, moon comes up
        int ox = sx + sw / 2, oy = sy + sh * 2 / 3, rad = sw / 2 - 16;
        int sunX = ox - (int) (Math.cos(ang) * rad), sunY = oy - (int) (Math.sin(-ang + Math.PI) * sh * 0.55);
        Ui.fill(sunX - 5, sunY - 5, 10, 10, 0xFFFFF3B0);
        Ui.fill(ox + (int) (Math.cos(ang) * rad) - 4, oy - (int) (Math.sin(ang) * sh * 0.55) - 4, 8, 8, 0xFFDDE3F0);
        int g = sy + sh * 2 / 3;
        for (int i = 0; i < sw; i += 4) Ui.fill(sx + i, g - (int) (Math.sin(i * 0.05) * 3) - 2, 4, 3, Ui.mix(0xFF5E9E3A, 0xFF1E3418, night));
        Ui.fill(sx, g, sw, sh - (g - sy), Ui.mix(0xFF5E9E3A, 0xFF1E3418, night));
        // the sky pack that is on, or what is missing
        String on = null;
        try {
            java.util.Collection<String> sel = Minecraft.getInstance().getResourcePackRepository().getSelectedIds();
            for (PackManager.Pack p : Skys.found) if (sel.contains(p.id())) { on = p.name; break; }
        } catch (Throwable ignored) {}
        boolean mod = Skys.skyboxify() || Skys.otherSkyMod() != null;
        if (!mod) tag("Skyboxify missing", sx + 4, sy + 3, 0xFFFF8A8A);
        else tag(on != null ? Ui.fit(on, sw - 20) : Skys.found.isEmpty() ? "No sky packs found" : Skys.found.size() + " sky packs - none on", sx + 4, sy + 3, on != null ? 0xFF3DDC84 : 0xFFAAAAAA);
    }

    private static void dura(int x, int y, int w) {
        Config.DurGuard d = Config.get().dur;
        Integer lim = d.items.get("netherite_pickaxe");
        if (lim == null && !d.items.isEmpty()) lim = d.items.values().iterator().next();
        int stop = lim == null ? 10 : lim;
        long now = System.currentTimeMillis();
        int pct = 100 - (int) ((now / 60) % 110);   // wears down, then starts again
        if (pct < 0) pct = 0;
        boolean blocked = d.on && pct <= stop;
        // the hotbar slot with the pickaxe and its durability bar
        int sx = x + w / 2 - 30, sy = y + 26;
        Ui.fill(sx, sy, 60, 40, 0xFF8B8B8B);
        Ui.fill(sx + 2, sy + 2, 56, 36, 0xFF373737);
        item(Items.NETHERITE_PICKAXE, sx + 30, sy + 18, 2f);
        int bc = 0xFF000000 | java.awt.Color.HSBtoRGB(pct / 300f, 1f, 1f);
        Ui.fill(sx + 6, sy + 32, 48, 3, 0xFF000000);
        Ui.fill(sx + 6, sy + 32, 48 * pct / 100, 2, bc);
        if (blocked) {
            Ui.fill(sx + 2, sy + 2, 56, 36, 0x88300000);
            Icons.draw(Ui.g, "cross", sx + 26, sy + 4, 0xFFFF5C5C);
            if (d.warn) {
                String m = "Pickaxe blocked: " + pct + " % left";
                int tw = Minecraft.getInstance().font.width(m) + 10;
                Ui.rrect(x + w / 2 - tw / 2, y + 10, tw, 12, 3, 0xCC1A0B0B);
                Ui.textC(m, x + w / 2, y + 12, 0xFFFFD0D0);
            }
        }
        Ui.textC(d.on ? pct + " %  -  stops at " + stop + " %" : "Durability Guard is off", x + w / 2, y + H - 14, d.on ? (blocked ? 0xFFFF5C5C : Ui.accent()) : 0xFF777A90);
    }

    private static void parts(int x, int y, int w) {
        // the quick groups as little falling particles; hidden ones do not show
        String[][] gs = Particles.GROUPS;
        int[] cols = {0xFFB0B0B0, 0xFFFFFFFF, 0xFF8A6CFF, 0xFFE0E0E0, 0xFFD02020, 0xFFF0F0F0, 0xFFA8D8FF, 0xFFFFB347, 0xFFF2D04A, 0xFF7AC2FF, 0xFF808080, 0xFFFF7A2A, 0xFF3D7DFF, 0xFFFF6A9A};
        long now = System.currentTimeMillis();
        int n = Math.min(gs.length, cols.length), shown = 0;
        Ui.g.enableScissor(x + 4, y + 4, x + w - 4, y + H - 18);
        for (int i = 0; i < n; i++) {
            boolean hidden = Particles.groupOn(gs[i]);
            if (hidden) continue;
            shown++;
            for (int j = 0; j < 3; j++) {
                int px = x + 10 + (int) (((i * 97 + j * 41) % 100) / 100.0 * (w - 20));
                int py = y + 4 + (int) (((now / 18 + i * 31 + j * 57) % (H - 20)));
                int sz = 2 + (i + j) % 3;
                Ui.fill(px, py, sz, sz, cols[i]);
            }
        }
        Ui.g.disableScissor();
        int hid = n - shown;
        Ui.textC(hid == 0 ? "All particles are shown" : hid + " of " + n + " groups hidden (less particles = more FPS)", x + w / 2, y + H - 14, hid == 0 ? 0xFF777A90 : Ui.accent());
    }

    private static void shade(int x, int y, int w) {
        Config.Light l = Config.get().light;
        int a = 22, cy = y + 48;
        int[] grass = {0xFF6FAE45, 0xFF8B5A33};
        // left: Minecraft's own (darker sides), right: how it looks with your setting
        int lx = x + w / 4, rx = x + w * 3 / 4;
        cube(lx, cy, a, grass[0], Ui.mix(grass[1], 0xFF000000, 0.2f), Ui.mix(grass[1], 0xFF000000, 0.4f));
        if (l.noShade) cube(rx, cy, a, grass[0], grass[1], grass[1]);
        else cube(rx, cy, a, grass[0], Ui.mix(grass[1], 0xFF000000, 0.2f), Ui.mix(grass[1], 0xFF000000, 0.4f));
        if (!l.noAo) {   // corner shadow under the block
            Ui.g.fillGradient(rx - a, cy + a / 2 + 2, rx + a, cy + a / 2 + 6, 0x66000000, 0x00000000);
        }
        Ui.textC("Minecraft", lx, y + H - 14, 0xFF777A90);
        Ui.textC(l.noShade ? "No shading" + (l.noAo ? " + no corners" : "") : "No Shading is off", rx, y + H - 14, l.noShade ? Ui.accent() : 0xFF777A90);
    }

    private static void fullb(int x, int y, int w) {
        Config.Light l = Config.get().light;
        int sw = Math.min(w - 12, 240), sx = x + (w - sw) / 2, sy = y + 14, sh = H - 20;
        // a cave: stone walls, ore and a torch-less tunnel
        Ui.fill(sx, sy, sw, sh, 0xFF6B6B6B);
        for (int i = 0; i < 40; i++) Ui.fill(sx + (i * 53 % sw), sy + (i * 29 % sh), 6, 6, (i % 7 == 0) ? 0xFF5BD3E8 : (i % 3 == 0 ? 0xFF555555 : 0xFF7A7A7A));
        Ui.fill(sx + sw / 2 - 20, sy + sh / 2 - 12, 40, 30, 0xFF2A2A2A);
        int dark = l.fullbright ? (int) (220 * (1f - l.brightness / 100f)) : 220;
        Ui.fill(sx, sy, sw, sh, Ui.alpha(0xFF000000, dark));
        tag(l.fullbright ? "Fullbright " + l.brightness + " %" : "Normal (dark)", sx + 4, sy + 3, l.fullbright ? 0xFFFFF3B0 : 0xFFAAAAAA);
        if (l.brightMenus) tag("Bright menus", sx + sw - Minecraft.getInstance().font.width("Bright menus") - 12, sy + 3, Ui.accent());
    }

    private static void sfix(int x, int y, int w) {
        Config.ShieldFix f = Config.get().shieldFix;
        long now = System.currentTimeMillis();
        boolean blocking = (now / 1200) % 2 == 0;
        int half = (w - 20) / 2;
        int ax = x + 10 + half / 2, bx = x + 20 + half + half / 2, cy = y + 44;
        // left: what the server says (often stuck up), right: what you see with Shield Fixes
        boolean shownLeft = true;
        boolean shownRight = f.on ? blocking : true;
        drawShield(ax, cy, shownLeft);
        drawShield(bx, cy, shownRight);
        Ui.textC("Without fix: always up", ax, y + H - 14, 0xFF777A90);
        Ui.textC(f.on ? (blocking ? "Really blocking" : "Not blocking - down") : "Shield Fixes off", bx, y + H - 14, f.on ? (blocking ? 0xFF3DDC84 : 0xFFFFC94A) : 0xFF777A90);
    }

    private static void drawShield(int cx, int cy, boolean up) {
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(cx, cy + (up ? 0 : 12));
        Ui.g.pose().rotate((float) Math.toRadians(up ? 0 : 35));
        Ui.g.pose().scale(2.2f, 2.2f);
        Ui.g.renderItem(new ItemStack(Items.SHIELD), -8, -8);
        Ui.g.pose().popMatrix();
    }

    private static void aura(int x, int y, int w) {
        Config.Trail t = Config.get().trail;
        int sx = x + w / 2 - 50, sy = y + 6;
        if (!skin(sx, sy + 6, sx + 100, y + H - 18, (H - 28) / 2, null, null, false)) figure(x + w / 2, y + 22, H - 44);
        if (!t.on) { Ui.textC("Aura is off", x + w / 2, y + H - 14, 0xFF777A90); return; }
        long now = System.currentTimeMillis();
        int n = 6 + t.density * 3, cx = x + w / 2, feet = y + H - 22;
        float sz = t.size / 100f;
        for (int i = 0; i < n; i++) {
            double ph = (now / 900.0 + i / (double) n) % 1.0;
            int px, py;
            if (t.height == 2) {   // ring around you
                double a = ph * Math.PI * 2;
                px = cx + (int) (Math.cos(a) * 34); py = feet - 20 + (int) (Math.sin(a) * 8);
            } else if (t.height == 1) {   // whole body, drifting up
                px = cx - 22 + (i * 37 % 44); py = feet - (int) (ph * 62);
            } else {   // trail at the feet, drifting behind you
                px = cx - (int) (ph * 60) + (i % 3) * 4; py = feet - (i % 4) * 2;
            }
            int col = AuraTrail.usesColour(t.style) ? (0xFF000000 | AuraTrail.colour(t, (float) ph)) : 0xFFFFE7A0;
            int s = Math.max(1, (int) (3 * sz));
            Ui.fill(px, py, s, s, Ui.alpha(col, (int) (255 * (1 - ph * 0.7))));
        }
        String st = (String) AuraTrail.STYLES[Math.max(0, Math.min(AuraTrail.STYLES.length - 1, t.style))][0];
        Ui.textC(st, x + w / 2, y + H - 14, Ui.accent());
    }

    private static void f3(int x, int y, int w) {
        Config.F3 c = Config.get().f3;
        Minecraft mc = Minecraft.getInstance();
        int fps = mc.getFps();
        java.util.List<String> left = java.util.List.of("Minecraft 1.21.11 (XLetxzX Visual´s)", fps + " fps T: 120 vsync", "",
            "XYZ: 120.500 / 64.000 / -300.250", "Block: 120 64 -301", "Facing: north (Towards negative Z)", "",
            "Biome: minecraft:plains");
        java.util.List<String> right = java.util.List.of("Java: 21.0.5 64bit", "Mem: 38% 1540/4096MB", "", "CPU: 12x Ryzen 5");
        scene(x + 4, y + 4, w - 8, H - 8);
        Ui.g.enableScissor(x + 4, y + 4, x + w - 4, y + H - 4);
        float sc = 0.75f;
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(x + 6, y + 8);
        Ui.g.pose().scale(sc, sc);
        int sw = (int) ((w - 12) / sc);
        net.minecraft.client.gui.Font f = mc.font;
        if (c.on) {
            CleanF3.draw(Ui.g, f, left, true, sw, 0, c);
            if (!c.onlyLeft) CleanF3.draw(Ui.g, f, right, false, sw, 0, c);
        } else {   // Minecraft's own look: grey box behind every line
            int ly = 0;
            for (String s : left) { if (!s.isEmpty()) { Ui.g.fill(1, ly - 1, 3 + f.width(s), ly + 8, 0x90505050); Ui.g.drawString(f, s, 2, ly, 0xFFE0E0E0, false); } ly += 9; }
            ly = 0;
            for (String s : right) { if (!s.isEmpty()) { int rx = sw - 2 - f.width(s); Ui.g.fill(rx - 1, ly - 1, rx + f.width(s) + 1, ly + 8, 0x90505050); Ui.g.drawString(f, s, rx, ly, 0xFFE0E0E0, false); } ly += 9; }
        }
        Ui.g.pose().popMatrix();
        Ui.g.disableScissor();
    }

    private static void title(int x, int y, int w) {
        Config c = Config.get();
        int sw = Math.min(w - 12, 220), sx = x + (w - sw) / 2, sy = y + 12, sh = H - 18;
        if (c.cleanTitle) {
            Ui.fill(sx, sy, sw, sh, 0xFF0C0C0C);
            Ui.textC("XLetxzX Visual´s", sx + sw / 2, sy + 10, 0xFFFFFFFF);
            String[] bt = {"Play", "Options", "Quit"};
            for (int i = 0; i < 3; i++) {
                int bw = 80, bx = sx + sw / 2 - bw / 2, by = sy + 26 + i * 18;
                boolean hv = (System.currentTimeMillis() / 900) % 3 == i;   // the hover slide, one button after the other
                int off = hv && c.slideButtons ? 4 : 0;
                Ui.rrect(bx + off, by, bw, 14, 3, hv ? 0xFF2A2A2A : 0xFF1A1A1A);
                Ui.textC(bt[i], bx + off + bw / 2, by + 3, 0xFFFFFFFF);
            }
        } else {
            scene(sx, sy, sw, sh);
            Ui.textC("Minecraft's own menu", sx + sw / 2, sy + sh / 2 - 4, 0xFFFFFFFF);
        }
    }
}