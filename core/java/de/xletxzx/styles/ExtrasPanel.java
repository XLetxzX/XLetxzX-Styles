package de.xletxzx.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** EXTRAS content of the XLetxzX menu (drawn inside the menu window). */
final class ExtrasPanel {
    static final int HUD = 1, FEATURES = 2, TWEAKS = 3, PERF = 4, PACKLIST = 5, BLOCK = 6, FONTS = 7, CROSS = 8, HIT = 9, NICK = 10, ITEMHL = 11, SCORE = 12, SHIELD = 13, PHYS = 14, BLUR = 15, SATU = 16, CPVP = 17, OPAC = 18, VIEWMODEL = 19, SPOTIFY = 20, KILL = 21, POP = 22, SKY = 23, HAND = 24, CHAMS = 25, SFIX = 26, SHADE = 27, FULLB = 28, NAMES = 29, DURA = 30, PARTS = 31, ARMORT = 32, GLOWT = 33, CHATK = 34, COS = 35, AURA = 36;
    static final int[] SIDE_TABS = {HUD, COS, AURA, ARMORT, GLOWT, FEATURES, CHATK, SPOTIFY, KILL, SKY, TWEAKS, PERF, CPVP, HAND, DURA, PARTS, POP, CHAMS, VIEWMODEL, BLOCK, CROSS, HIT, SHIELD, SFIX, SHADE, FULLB, PHYS, BLUR, SATU, OPAC, NICK, NAMES, SCORE, ITEMHL, FONTS};
    private static final String[] TABS = {"", "HUD Modules", "Features", "Tweaks", "Performance", "Pack list", "Block Highlight", "Fonts", "Crosshair", "Hit Color", "Nick", "Item Highlighter", "Scoreboard", "Shield Status", "Item Physics", "Motion Blur", "Colour Saturation", "CPvP", "Opacity Editor", "View Model", "Spotify HUD + Lyrics", "Kill Animation", "Pop Counter", "Skys", "Small Handheld Items", "Pop Chams", "🛡 Shield Fixes", "Simply No Shading", "Fullbright", "Names", "Durability Guard", "Particles", "Armor HUD", "Glow Items", "Chat Hotkeys", "Cosmetics", "Aura"};
    private static final String[] GLYPH = {"","@crafting_table","@nether_star","@comparator","@firework_rocket","@bookshelf","@glowstone","@spectral_arrow","@diamond_sword","@name_tag","@spyglass","@oak_sign","@writable_book","@shield","@dropper","@ender_eye","@red_dye","@end_crystal","@glass","@armor_stand","@music_disc_cat","@wither_skeleton_skull","@totem_of_undying","@daylight_detector","@iron_sword","@ghast_tear","@shield","@white_concrete","@glowstone","@player_head","@anvil","@blaze_powder","@diamond_chestplate","@glow_ink_sac","@writable_book","@elytra","@amethyst_shard"};
    private static final int[] GCOL = {0, 0xFF3D8BFF, 0xFFFFB02E, 0xFFFF5C5C, 0xFFFF8A3D, 0xFFB07CFF, 0xFF3DD5FF, 0xFFFF4FA3, 0xFF3DDC84, 0xFFFF5C5C, 0xFFFFB02E, 0xFF3DD5FF, 0xFFB07CFF, 0xFF3D8BFF, 0xFFFFB02E, 0xFF3DD5FF, 0xFFFF4FA3, 0xFFFF5C5C, 0xFFB07CFF, 0xFF3DDC84, 0xFF1DB954, 0xFFFF4040, 0xFFFFB02E, 0xFF3DD5FF, 0xFF3DDC84, 0xFFB07CFF, 0xFF3D8BFF, 0xFF9A9CB8, 0xFFFFC83D, 0xFF3DD5FF, 0xFFFF8A3D, 0xFFFFB02E, 0xFF3DD5FF, 0xFF3DDC84, 0xFFFFB02E, 0xFFFF4FA3, 0xFFB07CFF};
    private static final String[] MODES = {"Text", "Border", "Background"};
    static final int SIDE = 130;

    static int tab = HUD;
    static String query = "";
    private static String filter = "All";
    private static int mode = 0;
    private static String hudSel = "fps";

    private final Minecraft minecraft = Minecraft.getInstance();
    private final Font font = minecraft.font;
    private int scroll, maxScroll, scrollL, maxL, scrollR, maxR, splitX;
    private int rebinding; // 0 = none, 1 = zoom key
    private Runnable after;
    private String toast = "";
    private long toastUntil;
    private Set<String> sel = new HashSet<>();

    ExtrasPanel() {}

    boolean mouseScrolled(double x, double y, double sxx, double syy) {
        int d = (int) (syy * 20);
        if (x < sideX1) { sideScroll = Math.max(0, Math.min(sideMax, sideScroll - d)); return true; }
        if (tab == HUD && query.trim().isEmpty()) {
            if (x < splitX) scrollL = Math.max(0, Math.min(maxL, scrollL - d));
            else scrollR = Math.max(0, Math.min(maxR, scrollR - d));
        } else {
            scroll = Math.max(0, Math.min(maxScroll, scroll - d));
        }
        return true;
    }

    void toast(String s) { toast = s; toastUntil = System.currentTimeMillis() + 3500; }

    // ================================================================ render
    /** Draws the EXTRAS page into the given rectangle (absolute screen coordinates). */
    void render(GuiGraphics g, int x0, int y0, int W, int H, int mx, int my, boolean packList) {
        if (packList) tab = PACKLIST; else if (tab == PACKLIST) tab = HUD;
        if (tab == PACKLIST || tab == HUD) sel = PackManager.selected();
        Config c = Config.get();
        ctxOn = false;
        int cx, cy, cw, ch;
        if (packList) {
            cx = x0; cy = y0; cw = W; ch = H;
        } else {
            sidebar(x0, y0, H);
            cx = x0 + SIDE + 12; cy = y0 + 4; cw = W - SIDE - 16; ch = H - 8;
        }
        if (!packList && !query.trim().isEmpty()) {
            results(cx, cy, cw, ch);
        } else if (tab == HUD) {
            hudTab(cx, cy, cw, ch);
            copyCode(cx + cw / 2 - 45, cy - 2, 90);
        } else if (tab == PACKLIST) {
            packs(cx, cy, cw, ch);
        } else {
            viewTop = cy; viewBot = cy + ch;
            Ui.clip(cx - 2, cy - 2, cw + 4, ch + 4);
            int end;
            // "how it looks" picture at the top of the page (HUD Modules has the HUD Editor instead)
            int py = cy - scroll;
            // the settings of this page as a code (pasted again on the Presets page)
            copyCode(cx + cw - 96, py, 96);
            Ui.text("Share this page:", cx + cw - 96 - Ui.w("Share this page:") - 6, py + 4, Ui.muted());
            py += 22;
            py = Previews.draw(tab, cx, py, cw);
            switch (tab) {
                case FEATURES: end = features(cx, py, cw); break;
                case TWEAKS: end = tweaks(cx, py, cw); break;
                case BLOCK: end = block(cx, py, cw); break;
                case FONTS: end = fonts(cx, py, cw); break;
                case CROSS: end = cross(cx, py, cw); break;
                case HIT: end = hit(cx, py, cw); break;
                case NICK: end = nick(cx, py, cw); break;
                case NAMES: end = namesTab(cx, py, cw); break;
                case SCORE: end = scoreTab(cx, py, cw); break;
                case DURA: end = duraTab(cx, py, cw); break;
                case PARTS: end = partsTab(cx, py, cw); break;
                case ARMORT: end = armorTab(cx, py, cw); break;
                case GLOWT: end = glowTab(cx, py, cw); break;
                case CHATK: end = chatKeysTab(cx, py, cw); break;
                case COS: end = cosTab(cx, py, cw); break;
                case AURA: end = auraTab(cx, py, cw); break;
                case ITEMHL: end = items(cx, py, cw); break;
                case SHIELD: end = shieldTab(cx, py, cw); break;
                case PHYS: end = physTab(cx, py, cw); break;
                case BLUR: end = blurTab(cx, py, cw); break;
                case SATU: end = satTab(cx, py, cw); break;
                case CPVP: end = cpvpTab(cx, py, cw); break;
                case OPAC: end = opacTab(cx, py, cw); break;
                case VIEWMODEL: end = viewModelTab(cx, py, cw); break;
                case SPOTIFY: end = spotifyTab(cx, py, cw); break;
                case KILL: end = killTab(cx, py, cw); break;
                case POP: end = popTab(cx, py, cw); break;
                case SKY: end = skyTab(cx, py, cw); break;
                case HAND: end = handTab(cx, py, cw); break;
                case CHAMS: end = chamsTab(cx, py, cw); break;
                case SFIX: end = sfixTab(cx, py, cw); break;
                case SHADE: end = shadeTab(cx, py, cw); break;
                case FULLB: end = fullbTab(cx, py, cw); break;
                default: end = perf(cx, py, cw); break;
            }
            Ui.unclip();
            maxScroll = Math.max(0, end + scroll - (cy + ch));
            scroll = Math.max(0, Math.min(maxScroll, scroll));
            if (maxScroll > 0) {
                int bh = Math.max(14, ch * ch / (ch + maxScroll));
                Ui.rrect(cx + cw + 1, cy + (int) ((ch - bh) * (scroll / (float) maxScroll)), 2, bh, 1, Ui.alpha(Ui.accent(), 200));
            }
        }

        if (Ui.released) Config.save();
        if (System.currentTimeMillis() < toastUntil) {
            int tw = Ui.w(toast) + 16;
            int tx = x0 + (W - tw) / 2, ty = y0 + H - 18;
            Ui.rrect(tx, ty, tw, 16, c.radius, 0xEE0B0B14);
            Ui.fill(tx, ty, 2, 16, Ui.accent());
            Ui.textC(toast, tx + tw / 2, ty + 4, 0xFFFFD27A);
        }
        if (after != null) { Runnable r = after; after = null; r.run(); }
    }

    private int pScroll, pMax;

    /** Performance settings (shown on the Settings page of the menu). */
    void renderPerf(int x, int y, int w, int h) {
        Ui.clip(x - 2, y - 2, w + 4, h + 4);
        int end = perf(x, y - pScroll, w);
        Ui.unclip();
        pMax = Math.max(0, end + pScroll - (y + h));
        pScroll = Math.max(0, Math.min(pMax, pScroll));
        if (pMax > 0) {
            int bh = Math.max(14, h * h / (h + pMax));
            Ui.rrect(x + w + 1, y + (int) ((h - bh) * (pScroll / (float) pMax)), 2, bh, 1, Ui.alpha(Ui.accent(), 200));
        }
        if (System.currentTimeMillis() < toastUntil) {
            int tw = Ui.w(toast) + 16;
            int tx = x + (w - tw) / 2, ty = y + h - 18;
            Ui.rrect(tx, ty, tw, 16, 2, 0xEE0B0B14);
            Ui.textC(toast, tx + tw / 2, ty + 4, 0xFFFFD27A);
        }
        if (after != null) { Runnable r = after; after = null; r.run(); }
    }

    void scrollPerf(double amount) { pScroll = Math.max(0, Math.min(pMax, pScroll - (int) (amount * 20))); }

    private void setTab(int t) { tab = t; scroll = 0; scrollL = 0; scrollR = 0; rebinding = 0; }

    // ================================================================ sidebar
    static int sideScroll, sideMax, sideX1, viewTop, viewBot;
    static boolean ctxOn;
    static int ctxX, ctxY, ctxW;
    static String ctxId = "", ctxHint = "", itemQ = "";

    private void ctx(String id, String hint, int x, int y, int w) {
        if (y >= viewTop - 2 && y + 16 <= viewBot + 2) { ctxOn = true; ctxId = id; ctxHint = hint; ctxX = x; ctxY = y; ctxW = w; }
    }

    static String ctxText() {
        if (ctxId.startsWith("chk")) {
            try { return Config.get().chatKeys.list.get(Integer.parseInt(ctxId.substring(3))).text; } catch (Exception e) { return ""; }
        }
        return ctxText0();
    }

    private static String ctxText0() { return "nick".equals(ctxId) ? Config.get().nick.name : "sbtitle".equals(ctxId) ? Config.get().sb.sbTitle : "sbip".equals(ctxId) ? Config.get().sb.sbIp :"preset".equals(ctxId) ? PresetsPanel.name : "pcode".equals(ctxId) ? PresetsPanel.code : itemQ; }

    static void setCtx(String t) {
        if (ctxId.startsWith("chk")) {
            try { Config.get().chatKeys.list.get(Integer.parseInt(ctxId.substring(3))).text = t == null ? "" : t; } catch (Exception ignored) {}
        }
        else if ("nick".equals(ctxId)) Config.get().nick.name = t == null ? "" : t;
        else if ("sbtitle".equals(ctxId)) Config.get().sb.sbTitle = t == null ? "" : t;
        else if ("sbip".equals(ctxId)) Config.get().sb.sbIp = t == null ? "" : t;
        else if ("preset".equals(ctxId)) PresetsPanel.name = t == null ? "" : t;
        else if ("pcode".equals(ctxId)) PresetsPanel.code = t == null ? "" : t;
        else if ("items".equals(ctxId) || "glow".equals(ctxId) || "isize".equals(ctxId) || "iopac".equals(ctxId) || "dur".equals(ctxId) || "parts".equals(ctxId)) itemQ = t == null ? "" : t;
    }

    private void sidebar(int x0, int y0, int H) {
        Config c = Config.get();
        Ui.card(x0, y0, SIDE, H, false, false);
        Ui.text("Extras", x0 + 10, y0 + 8, 0xFFFFFFFF);
        int hudOn = 0;
        for (String k : HudRenderer.KEYS) if (inHudList(k) && c.hud.get(k).on) hudOn++;
        Ui.text(hudOn + " modules on", x0 + 10, y0 + 19, Ui.accent());
        int top = y0 + 58, bot = y0 + H - 6;   // the list uses the whole height now
        sideX1 = x0 + SIDE;
        int total = SIDE_TABS.length * 20 + 16;
        sideMax = Math.max(0, total - (bot - top));
        sideScroll = Math.max(0, Math.min(sideMax, sideScroll));
        Ui.clip(x0, top - 2, SIDE, bot - top + 2);
        int y = top - sideScroll;
        for (int i : SIDE_TABS) {
            String head = i == HUD ? "Modules" : null;   // every page is in one list: Modules
            if (head != null) {
                Ui.text(Tr.t(head).toUpperCase(), x0 + 10, y + 5, Ui.muted());
                Ui.fill(x0 + 8, y + 14, SIDE - 16, 1, 0x22FFFFFF);
                y += 16;
            }
            String count = i == HUD ? hudOn + "/" + listedHud()
                : i == FEATURES ? featuresOn() + "/2" : i == KILL ? (Config.get().kill.on ? "on" : "off") : i == POP ? (Config.get().cpvp.popCounter ? "on" : "off") : i == SKY ? String.valueOf(Skys.found.size()) : i == SPOTIFY ? ((Config.get().hud.get("spotify").on ? 1 : 0) + (Config.get().hud.get("lyrics").on ? 1 : 0)) + "/2" : i == TWEAKS ? tweaksOn() + "/5" : i == BLOCK ? blockOn() + "/4" : i == CROSS ? (Config.get().cross.on ? "on" : "off") : i == HIT ? (Config.get().hit.on ? "on" : "off") : i == NICK ? (Config.get().nick.on ? "on" : "off") : i == NAMES ? (Config.get().names.own ? "on" : "off") : i == SCORE ? (Config.get().sb.replace ? "on" : "off") : i == DURA ? (Config.get().dur.on ? "on" : "off") : i == ARMORT ? (Config.get().hud.get("armor").on ? "on" : "off") : i == CHATK ? Config.get().chatKeys.list.size() + "/10" : i == COS ? cosOn() : i == AURA ? (Config.get().trail.on ? "on" : "off") :i == GLOWT ? (Config.get().hud.get("glow").on ? "on" : "off") :i == PARTS ? String.valueOf(partsOff()) :i == ITEMHL ? (Config.get().ihl.on ? "on" : "off") : i == SHIELD ? (Config.get().shield.on ? "on" : "off") : i == PHYS ? (Config.get().phys.on ? "on" : "off") : i == BLUR ? (Config.get().post.blurOn ? "on" : "off") : i == SATU ? (Config.get().post.satOn ? "on" : "off") : i == CPVP ? cpvpOn() + "/7" : i == CHAMS ? (Config.get().cpvp.popChams ? "on" : "off") : i == SFIX ? (Config.get().shieldFix.on ? "on" : "off") : i == SHADE ? (Config.get().light.noShade ? "on" : "off") : i == FULLB ? (Config.get().light.fullbright ? "on" : "off") : i == HAND ? handOn() + "/6" : i == OPAC ? (Config.get().opac.any() ? "on" : "off") : i == VIEWMODEL ? (Config.get().vm.on ? "on" : "off") : "";
            if (y + 19 > top - 2 && y < bot && navRow(i, x0 + 4, y, SIDE - 8, 19, count)) { setTab(i); query = ""; }
            y += 20;
        }
        Ui.unclip();
        if (sideMax > 0) {
            int bh = Math.max(12, (bot - top) * (bot - top) / total);
            Ui.rrect(x0 + SIDE - 3, top + (int) ((bot - top - bh) * (sideScroll / (float) sideMax)), 2, bh, 1, Ui.alpha(Ui.accent(), 200));
        }
        // (HUD Editor is on the HUD Modules page; "HUD Editor" / "Reset HUD" are no longer at the bottom here)
    }

    private int featuresOn() {
        Config.Fx f = Config.get().fx;
        return (f.zoom ? 1 : 0) + (f.noBob ? 1 : 0);
    }

    private int blockOn() {
        Config.Hl h = Config.get().hl;
        return (h.o.on ? 1 : 0) + (h.o2.on ? 1 : 0) + (h.o3.on ? 1 : 0) + (h.fill ? 1 : 0);
    }

    private int tweaksOn() {
        Config.Tweaks t = Config.get().tweaks;
        boolean[] b = {t.lowFire || t.noFireEgo, t.lowShield, t.lowTotem, t.noVignette, Config.get().fx.hideMyArmor};
        int n = 0;
        for (boolean v : b) if (v) n++;
        return n;
    }

    // ================================================================ helpers
    private static final java.util.Map<String, net.minecraft.world.item.ItemStack> ICON = new java.util.HashMap<>();

    private static net.minecraft.world.item.ItemStack iconStack(String id) {
        return ICON.computeIfAbsent(id, k -> {
            net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(k));
            return it == null ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(it);
        });
    }

    /** Icon tile: a real item picture ("@item_id") on a dark rounded square; falls back to a glyph. */
    private void badge(String glyph, int col, int x, int y) {
        if (glyph.startsWith("@")) {
            Ui.rrect(x, y, 16, 16, 3, Ui.alpha(0xFF000000, 90));
            Ui.rrect(x, y + 15, 16, 1, 0, Ui.alpha(col, 200));
            net.minecraft.world.item.ItemStack st = iconStack(glyph.substring(1));
            if (!st.isEmpty()) {
                Ui.g.pose().pushMatrix();
                Ui.g.pose().translate(x + 1, y + 1);
                Ui.g.pose().scale(0.875f, 0.875f);
                Ui.g.renderItem(st, 0, 0);
                Ui.g.pose().popMatrix();
                return;
            }
            glyph = "?";
        }
        Ui.rrect(x, y, 16, 16, 3, Ui.alpha(col, 215));
        Ui.textC(glyph, x + 8, y + 4, 0xFFFFFFFF);
    }

    /** Sidebar row: item icon, label, counter on the right, accent highlight when selected. */
    private boolean navRow(int i, int x, int y, int w, int h, String count) {
        boolean on = tab == i, hv = Ui.hover(x, y, w, h);
        if (on) {
            Ui.grad(x, y, w, h, Ui.alpha(Ui.accent(), 120), Ui.alpha(Ui.accent(), 50));
            Ui.fill(x, y, 2, h, Ui.accent());
        } else if (hv) {
            Ui.fill(x, y, w, h, 0x1AFFFFFF);
        }
        badge(GLYPH[i], GCOL[i], x + 5, y + (h - 16) / 2);
        // long names are written smaller so they fit next to the counter
        int room = w - 24 - (count.isEmpty() ? 4 : Ui.w(count) + 8);
        int tcol = on || hv ? 0xFFFFFFFF : 0xFFDDDDEE;
        if (Ui.w(TABS[i]) > room) {
            float sc = Math.max(0.6f, room / (float) Ui.w(TABS[i]));
            Ui.g.pose().pushMatrix();
            Ui.g.pose().translate(x + 24, y + (h - 8 * sc) / 2f);
            Ui.g.pose().scale(sc, sc);
            Ui.text(TABS[i], 0, 0, tcol);
            Ui.g.pose().popMatrix();
        } else Ui.text(TABS[i], x + 24, y + (h - 8) / 2, tcol);
        if (!count.isEmpty()) Ui.textR(count, x + w - 4, y + (h - 8) / 2, on ? 0xFFFFFFFF : Ui.accent());
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    private boolean toolRow(String glyph, int col, String label, int x, int y, int w) {
        boolean hv = Ui.hover(x, y, w, 20);
        if (hv) Ui.fill(x, y, w, 20, 0x22FFFFFF);
        badge(glyph, col, x + 5, y + 2);
        Ui.text(label, x + 24, y + 6, hv ? 0xFFFFFFFF : 0xFFBBBBCC);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    /**
     * Key binding button. The keys are normal Minecraft key bindings, so the button opens
     * Options > Controls > Key Binds (category "XLetxzX Styles").
     */
    private void keyButton(int which, int x, int y, int w) {
        String name = Bridge.zoomKeyName;
        if (name == null || name.isEmpty()) name = keyName(Config.get().fx.zoomKey);
        if (Ui.button(name + "  - change", x, y, w, 16, false)) {
            Minecraft mc = Minecraft.getInstance();
            net.minecraft.client.gui.screens.Screen back = mc.screen;
            mc.execute(() -> mc.setScreen(new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(back, mc.options)));
        }
    }

    private static final java.util.Map<String, Object[]> EMOJI = new java.util.LinkedHashMap<>();
    static {
        Object[][] m = {
            {"fullbright", "@glowstone", 0xFFFFC83D}, {"visual", "@ender_eye", 0xFF3DD5FF}, {"zoom", "@spyglass", 0xFF3D8BFF},
            {"kill", "@diamond_sword", 0xFFFF5C5C}, {"sound", "@note_block", 0xFFB07CFF}, {"spotify", "@music_disc_cat", 0xFF3DDC84},
            {"low fire", "@fire_charge", 0xFFFF8A3D}, {"low shield", "@shield", 0xFF3D8BFF}, {"low totem", "@totem_of_undying", 0xFFFFC83D},
            {"hide armor", "@iron_chestplate", 0xFF9A9CB8}, {"pumpkin", "@carved_pumpkin", 0xFFFF8A3D}, {"vignette", "@black_dye", 0xFF9A9CB8},
            {"nausea", "@fermented_spider_eye", 0xFF3DDC84}, {"bobbing", "@feather", 0xFF3DD5FF}, {"fov", "@ender_eye", 0xFFFF8A3D},
            {"enabled", "@lime_dye", 0xFF3DDC84}, {"gradient", "@purple_dye", 0xFFB07CFF},
            {"rainbow", "@firework_star", 0xFFFF4FA3}, {"color", "@red_dye", 0xFFFF4FA3}, {"miscellaneous", "@comparator", 0xFF9A9CB8},
            {"pulse", "@heart_of_the_sea", 0xFFFF5C5C}, {"vanilla", "@grass_block", 0xFF9A9CB8}, {"extras", "@nether_star", 0xFFFFC83D},
            {"tweaks", "@comparator", 0xFFFF5C5C}, {"lyrics", "@paper", 0xFF3DDC84}, {"hud", "@crafting_table", 0xFF3D8BFF},
            {"outline", "@item_frame", 0xFFB07CFF}, {"center dot", "@ender_pearl", 0xFFFFFFFF}, {"shape", "@stick", 0xFF3DDC84},
            {"theme", "@painting", 0xFFFF4FA3}, {"custom", "@name_tag", 0xFFFF4FA3}, {"look", "@ender_eye", 0xFF3DD5FF},
            {"label", "@name_tag", 0xFF3D8BFF}, {"bold", "@writable_book", 0xFFFFC83D}, {"font", "@book", 0xFFFFC83D}, {"background", "@black_concrete", 0xFF9A9CB8}, {"shadow", "@coal", 0xFF9A9CB8},
            {"border", "@item_frame", 0xFFB07CFF}, {"progress", "@experience_bottle", 0xFF3DDC84}, {"size", "@spyglass", 0xFF3D8BFF},
            {"opacity", "@glass", 0xFFB07CFF}, {"position", "@compass", 0xFF3DD5FF}, {"reset", "@barrier", 0xFFFF5C5C},
            {"line width", "@stick", 0xFF3D8BFF}, {"speed", "@sugar", 0xFFFF8A3D}, {"distance", "@spyglass", 0xFF3D8BFF},
            {"key", "@lever", 0xFF3D8BFF}, {"effect", "@potion", 0xFFFF4FA3}, {"corner", "@stone_slab", 0xFF9A9CB8},
            {"snow", "@snowball", 0xFF3DD5FF}, {"gap", "@stick", 0xFF3D8BFF}, {"thick", "@stick", 0xFF3D8BFF}
        };
        for (Object[] r : m) EMOJI.put((String) r[0], new Object[]{r[1], r[2]});
    }

    /** Small colored badge in front of a label. Returns the x offset for the text (0 if none). */
    private int emoji(String label, int x, int y) {
        String l = label.toLowerCase();
        for (java.util.Map.Entry<String, Object[]> e : EMOJI.entrySet()) {
            if (l.contains(e.getKey())) {
                badge((String) e.getValue()[0], (Integer) e.getValue()[1], x, y);
                return 22;
            }
        }
        return 0;
    }

    private static final java.util.Set<String> OPEN = new java.util.HashSet<>();

    /** Collapsible header row. Returns true while the group is open. */
    private boolean fold(String id, String label, int x, int y, int w, int swatch) {
        boolean open = OPEN.contains(id);
        boolean hov = Ui.hover(x, y, w, 16);
        Ui.rrect(x, y, w, 16, 3, hov ? Ui.surface2() : Ui.surface());
        Ui.text((open ? "- " : "+ ") + label, x + 6, y + 4, Ui.text());
        if (swatch != 0) {
            Ui.rrect(x + w - 26, y + 3, 20, 10, 2, 0xFF000000 | swatch);
        }
        if (hov && Ui.pressed) { Ui.pressed = false; if (open) OPEN.remove(id); else OPEN.add(id); }
        return open;
    }

    private int section(String s, int x, int y, int w) {
        int o = emoji(s, x, y + 3);
        // calm section title: small accent dot, label, faint line
        Ui.text(Tr.t(s).toUpperCase(), x + o, y + (o > 0 ? 3 : 0), Ui.alpha(Ui.muted(), 230));
        int tw = o + Ui.w(Tr.t(s).toUpperCase());
        Ui.fill(x + tw + 8, y + (o > 0 ? 7 : 4), Math.max(0, w - tw - 8), 1, Ui.alpha(Ui.muted(), 40));
        return y + (o > 0 ? 22 : 16);
    }

    private int sl(String id, String label, String vt, int x, int y, int w, int v, int min, int max) {
        int o = emoji(label.trim(), x, y - 1);
        return Ui.slider(id, label, vt, x + o, y, w - o, v, min, max);
    }

    private void rowLabel(String label, int x, int y) {
        int o = emoji(label, x, y + 1);
        Ui.text(label, x + o, y + 4, Ui.text());
    }

    private boolean tog(String label, int x, int y, int w, boolean v) {
        int o = emoji(label.trim(), x, y + 1);
        Ui.text(label, x + o, y + 3, Ui.text());
        return Ui.toggle(x + w - 26, y, v) ? !v : v;
    }

    private void card(int x, int y, int w, String label, String value) {
        Ui.rrect(x, y, w, 50, Config.get().radius, Ui.panel());
        Ui.rrect(x, y + 6, 2, 38, 1, Ui.accent());
        Ui.text(label, x + 10, y + 9, Ui.muted());
        Ui.text(value, x + 10, y + 26, Ui.text());
    }

    private static String keyName(int code) {
        if (code <= 0) return "None";
        String n = GLFW.glfwGetKeyName(code, 0);
        if (n != null) return n.toUpperCase();
        switch (code) {
            case GLFW.GLFW_KEY_LEFT_SHIFT: return "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL: return "LCTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return "RCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT: return "LALT";
            case GLFW.GLFW_KEY_SPACE: return "SPACE";
            case GLFW.GLFW_KEY_TAB: return "TAB";
            default: return "KEY " + code;
        }
    }

    // ================================================================ HUD MODULES
    private static final String[] HUD_GLYPH = {"@redstone","@lead","@clock","@map","@compass","@sugar","@lever","@clock","@writable_book","@redstone_lamp","@repeater","@observer","@torch","@ender_chest","@apple","@cooked_beef","@experience_bottle","@daylight_detector","@potion","@netherite_sword","@diamond_sword","@anvil","@diamond_chestplate","@totem_of_undying","@end_crystal","@golden_apple","@ender_pearl","@splash_potion","@arrow","@chest","@comparator","@music_disc_cat","@paper","@glowstone"};
    private static final int[] CAT_COL = {0xFF3D8BFF, 0xFFFF5C5C, 0xFFFFB02E, 0xFF3DDC84, 0xFFB07CFF, 0xFF3D8BFF, 0xFF9A9CB8, 0xFFFFC83D};

    /** Spotify HUD + lyrics, Armor HUD and Glow Items have their own pages, not in the HUD Modules list. */
    static boolean inHudList(String key) {
        return !key.equals("spotify") && !key.equals("lyrics") && !key.equals("armor") && !key.equals("glow");
    }

    static int listedHud() {
        int n = 0;
        for (String k : HudRenderer.KEYS) if (inHudList(k)) n++;
        return n;
    }

    private void hudTab(int x, int y, int w, int h) {
        Config c = Config.get();
        Ui.text("HUD Modules", x, y, Ui.text());
        Ui.textR(listedHud() + " modules", x + w, y, Ui.muted());
        int by = y + 14;
        if (Ui.button("HUD Editor", x, by, w, 16, true)) after = () -> minecraft.setScreen(new HudEditorScreen(minecraft.screen));

        int top = by + 22, lh = y + h - top;
        int lw = w / 2 - 14;
        int rx = x + lw + 10, rw = w - lw - 10;
        splitX = rx - 4;

        // left: module list grouped by category
        int rows = listedHud() * 22 + HudRenderer.CAT_NAMES.length * 14;
        maxL = Math.max(0, rows - lh);
        scrollL = Math.max(0, Math.min(maxL, scrollL));
        Ui.clip(x, top, lw + 4, lh);
        int ry = top - scrollL;
        for (int cat = 0; cat < HudRenderer.CAT_NAMES.length; cat++) {
            boolean any = false;
            for (int i = 0; i < HudRenderer.KEYS.length; i++) if (HudRenderer.CAT[i] == cat && inHudList(HudRenderer.KEYS[i])) any = true;
            if (!any) continue;   // e.g. "Media": Spotify HUD and lyrics have their own page now
            Ui.text(Tr.t(HudRenderer.CAT_NAMES[cat]).toUpperCase(), x + 2, ry + 1, Ui.muted());
            ry += 14;
            for (int i = 0; i < HudRenderer.KEYS.length; i++) {
                if (HudRenderer.CAT[i] != cat || !inHudList(HudRenderer.KEYS[i])) continue;
                String k = HudRenderer.KEYS[i];
                Config.Hud hh = c.hud.get(k);
                boolean selRow = k.equals(hudSel);
                Ui.card(x, ry, lw, 20, Ui.hover(x, ry, lw, 20), selRow);
                if (Ui.hover(x, ry, lw - 36, 20) && Ui.pressed) { hudSel = k; Ui.pressed = false; scrollR = 0; }
                badge(HUD_GLYPH[i], CAT_COL[HudRenderer.CAT[i]], x + 3, ry + 2);
                Ui.text(Ui.fit(HudRenderer.LABELS[i], lw - 76), x + 23, ry + 6, Ui.text());
                Ui.rrect(x + lw - 50, ry + 5, 10, 10, 2, hh.color);
                if (Ui.toggle(x + lw - 34, ry + 3, hh.on)) hh.on = !hh.on;
                ry += 22;
            }
        }
        Ui.unclip();
        if (maxL > 0) {
            int bh = Math.max(14, lh * lh / rows);
            Ui.rrect(x + lw + 1, top + (int) ((lh - bh) * (scrollL / (float) maxL)), 2, bh, 1, Ui.alpha(Ui.accent(), 200));
        }

        // right: settings of the selected module (own scroll)
        Ui.card(rx - 5, top - 3, rw + 10, lh + 6, false, false);
        Ui.clip(rx - 5, top - 3, rw + 10, lh + 6);
        viewTop = top - 3; viewBot = top + lh + 3;
        int end = hudSettings(rx, top - scrollR, rw);
        Ui.unclip();
        maxR = Math.max(0, end + scrollR - (top + lh));
        scrollR = Math.max(0, Math.min(maxR, scrollR));
        if (maxR > 0) {
            int bh = Math.max(14, lh * lh / (end + scrollR - top));
            Ui.rrect(rx + rw + 2, top + (int) ((lh - bh) * (scrollR / (float) maxR)), 2, bh, 1, Ui.alpha(Ui.accent(), 200));
        }
    }

    private int hudSettings(int rx, int py, int rw) {
        if (!inHudList(hudSel)) hudSel = "fps";   // a module that has its own page now
        Config.Hud sh = Config.get().hud.get(hudSel);
        int idx = HudRenderer.indexOf(hudSel);
        Ui.text(HudRenderer.LABELS[idx], rx, py, Ui.accent());
        py += 15;
        sh.on = tog("Enabled", rx, py, rw, sh.on);
        py += 20;
        return hudLook(hudSel, rx, py, rw);
    }

    /** Colour, size, position ... of one HUD module (also used by the Armor HUD page). */
    private int hudLook(String key, int rx, int py, int rw) {
        String keep = hudSel;
        hudSel = key;
        try { return hudLook0(rx, py, rw); } finally { hudSel = keep; }
    }

    private int hudLook0(int rx, int py, int rw) {
        Config.Hud sh = Config.get().hud.get(hudSel);
        if (hudSel.equals("coords")) {
            sh.cx = tog("Show X", rx, py, rw, sh.cx); py += 20;
            sh.cy = tog("Show Y", rx, py, rw, sh.cy); py += 20;
            sh.cz = tog("Show Z", rx, py, rw, sh.cz); py += 20;
            py += 4;
        }

        if (hudSel.equals("keystrokes")) py = keySettings(rx, py, rw);

        int cwid = (rw - 6) / 3;
        for (int i = 0; i < MODES.length; i++) {
            if (Ui.button(MODES[i], rx + i * (cwid + 3), py, cwid, 15, mode == i)) mode = i;
        }
        py += 20;
        int cur = mode == 0 ? sh.color : mode == 1 ? sh.borderColor : sh.bgColor;
        boolean ce = fold("hudcol", "Edit color", rx, py, rw, cur);
        py += 22;
        if (ce) {
            int nc = Ui.colorEditor("hud" + mode, rx, py, rw, cur);
            if (mode == 0) sh.color = nc; else if (mode == 1) sh.borderColor = nc; else sh.bgColor = nc;
            py += 132;
        }

        sh.chroma = tog("Rainbow text", rx, py, rw, sh.chroma); py += 20;
        sh.label = tog("Show label", rx, py, rw, sh.label); py += 20;
        sh.bg = tog("Background", rx, py, rw, sh.bg); py += 20;
        sh.shadow = tog("Text shadow", rx, py, rw, sh.shadow); py += 20;
        sh.border = tog("Border", rx, py, rw, sh.border); py += 20;
        if (hudSel.equals("spotify")) { sh.showBar = tog("Progress bar", rx, py, rw, sh.showBar); py += 20; }
        py += 4;
        int pct = Math.round(sh.scale * 100);
        pct = sl("scale", "Size", pct + "%", rx, py, rw, pct, 50, 300);
        sh.scale = pct / 100f;
        py += 26;
        sh.bgAlpha = sl("bga", "Background opacity", sh.bgAlpha * 100 / 255 + "%", rx, py, rw, sh.bgAlpha, 0, 255);
        py += 26;
        sh.x = sl("posx", "Position X", String.valueOf(sh.x), rx, py, rw, sh.x, 0, Math.max(10, minecraft.getWindow().getGuiScaledWidth() - 10));
        py += 26;
        sh.y = sl("posy", "Position Y", String.valueOf(sh.y), rx, py, rw, sh.y, 0, Math.max(10, minecraft.getWindow().getGuiScaledHeight() - 10));
        py += 30;
        if (Ui.button("↺  Reset this module", rx, py, rw, 16, false)) Config.resetModule(hudSel);
        return py + 26;
    }

    private static final String[] KEY_STYLES = {"Rounded", "Square", "Outline", "Text only"};

    private int keySettings(int rx, int py, int rw) {
        Config.Keys k = Config.get().keys;
        py = section("Style", rx, py, rw);
        int sw = (rw - 9) / 4;
        for (int i = 0; i < 4; i++) {
            if (Ui.button(KEY_STYLES[i], rx + i * (sw + 3), py, sw, 15, k.style == i)) k.style = i;
        }
        py += 20;
        k.mouse = tog("Mouse buttons", rx, py, rw, k.mouse); py += 20;
        k.space = tog("Space bar", rx, py, rw, k.space); py += 20;
        k.opacity = sl("kop", "Key opacity", k.opacity * 100 / 255 + "%", rx, py, rw, k.opacity, 20, 255); py += 26;
        if (fold("kidle", "Key color", rx, py, rw, k.idle)) { py += 22; k.idle = Ui.colorEditor("kic", rx, py, rw, k.idle); py += 132; } else py += 24;
        if (fold("ktext", "Text color", rx, py, rw, k.text)) { py += 22; k.text = Ui.colorEditor("ktc", rx, py, rw, k.text); py += 132; } else py += 24;
        if (fold("kdown", "Pressed color", rx, py, rw, k.down)) { py += 22; k.down = Ui.colorEditor("kdc", rx, py, rw, k.down); py += 132; } else py += 24;
        py = section("Add keys", rx, py, rw);
        int cw = (rw - 15) / 6;
        for (int i = 0; i < HudRenderer.EXTRA_KEYS.length; i++) {
            String name = HudRenderer.EXTRA_KEYS[i];
            int cx = rx + (i % 6) * (cw + 3), cy = py + (i / 6) * 19;
            boolean on = k.extra.contains(name);
            if (Ui.button(name, cx, cy, cw, 16, on)) {
                if (on) k.extra.remove(name); else k.extra.add(name);
            }
        }
        py += ((HudRenderer.EXTRA_KEYS.length + 5) / 6) * 19 + 6;
        return py;
    }

    // ================================================================ FEATURES
    private int features(int x, int y, int w) {
        Config c = Config.get();
        Config.Fx f = c.fx;
        Ui.text("Features", x, y, Ui.text());
        y += 18;

        y = section("Visual", x, y, w);
        f.noBob = tog("No view bobbing", x, y, w, f.noBob);
        y += 20;
        f.noSprintFov = tog("No sprint FOV effect", x, y, w, f.noSprintFov);
        y += 26;

        y = section("Zoom", x, y, w);
        f.zoom = tog("Zoom (hold key)", x, y, w, f.zoom);
        y += 20;
        rowLabel("Zoom key", x, y);
        keyButton(1, x + w - 110, y, 110);
        y += 24;
        f.zoomFov = sl("zfov", "Zoom FOV", String.valueOf(f.zoomFov), x, y, w, f.zoomFov, 30, 80);
        y += 30;

        Ui.text("The Kill Animation has its own page now (Extras > Kill Animation).", x, y, Ui.muted());
        y += 20;
        return y;
    }

    /** "Copy code": the settings of the open page go to the clipboard (paste them on the Presets page). */
    private void copyCode(int x, int y, int w) {
        if (Ui.button("Copy code", x, y, w, 16, false)) {
            String code = Presets.moduleCode(tab, TABS[tab]);
            if (code != null) {
                minecraft.keyboardHandler.setClipboard(code);
                toast("Code copied - paste it on the Presets page.");
            } else toast("This page has no settings to copy.");
        }
    }

    // ================================================================ POP COUNTER
    private int popTab(int x, int y, int w) {
        Config.Cpvp p = Config.get().cpvp;
        y = header("totem_of_undying", "Pop Counter", "\"-1\", \"-2\" ... above the head for every totem a player pops", x, y, w);
        // preview: YOUR skin with a totem, your name and the counter above it, counting up
        int ph = 130;
        Ui.g.fillGradient(x, y, x + w, y + ph, 0xFF0B0E1E, 0xFF1A1530);
        Ui.border(x, y, w, ph, 0x33FFFFFF);
        int cx = x + w / 2, pops = 1 + (int) ((System.currentTimeMillis() / 700) % 14);
        int top = y + 40, bottom = y + ph - 4;
        if (!Previews.skin(cx - 60, top - 8, cx + 60, bottom, (bottom - top) / 2,
                new net.minecraft.world.item.ItemStack(Items.TOTEM_OF_UNDYING), new net.minecraft.world.item.ItemStack(Items.TOTEM_OF_UNDYING), false))
            Previews.figure(cx, top, bottom - top);
        String me = minecraft.player != null ? minecraft.player.getGameProfile().name() : "Player";
        Ui.rrect(cx - font.width(me) / 2 - 3, top - 16, font.width(me) + 6, 11, 2, 0x55000000);   // name tag
        Ui.g.drawString(font, me, cx - font.width(me) / 2, top - 14, 0xFFFFFFFF, false);
        if (p.popCounter) {
            String s = "-" + pops;
            float sc = Math.max(0.6f, p.popCounterSize / 100f);
            int sw = font.width(s);
            Ui.g.pose().pushMatrix();
            Ui.g.pose().translate((float) cx, (float) (top - 23));   // right above the name, like in the game
            Ui.g.pose().scale(sc, sc);
            Ui.g.drawString(font, s, -sw / 2, -4, PopCounter.color(pops), true);
            Ui.g.pose().popMatrix();
        } else Ui.textC("Pop counter is off", cx, y + 8, Ui.muted());
        y += ph + 8;
        p.popCounter = togD("Pop counter", "Shows \"-1\", \"-2\" ... above a player's head for every totem they pop. Orange from 5, red from 10.", x, y, w, p.popCounter); y += 30;
        if (p.popCounter) {
            Ui.text("Colours", x, y, Ui.muted()); y += 12;
            int ex = x + 4;
            for (int n : new int[]{1, 3, 5, 8, 10, 14}) {
                String s = "-" + n;
                int sw = Ui.w(s) + 10;
                Ui.g.drawString(font, s, ex + 5, y + 3, PopCounter.color(n), true);
                ex += sw + 4;
            }
            y += 22;
            p.popCounterSize = sl("pcs", "Size", p.popCounterSize + " %", x, y, w, p.popCounterSize, 50, 250); y += 28;
            p.popCounterSelf = togD("Also my own pops", "Shows your own counter in F5.", x, y, w, p.popCounterSelf); y += 30;
            p.popHotbar = togD("Totems above the hotbar", "A totem with how many totems you have, between hearts and hunger. Orange from 5, red from 2.", x, y, w, p.popHotbar); y += 30;
            Ui.text("Colour below 5 pops", x, y + 4, Ui.text());
            p.popCounterColor = swatches(x + 130, y, w - 130, p.popCounterColor); y += 26;
            Ui.text("The counters never go back to 0 by themselves - only when you reset them:", x, y, Ui.muted()); y += 12;
            Ui.text("here or with the key in Controls > Key Binds > XLetxzX Styles > \"Reset pop counter\"", x, y, Ui.muted()); y += 14;
            if (Ui.button("Reset pop counter now", x, y, w, 16, false)) { after = PopCounter::reset; toast("Pop counter reset."); }
            y += 20;
        }
        return y + 24;
    }

    // ================================================================ KILL ANIMATION
    private int killHover = -1;

    private int killTab(int x, int y, int w) {
        Config.Kill k = Config.get().kill;
        y = header("wither_skeleton_skull", "Kill Animation", "An effect and a sound when you kill something", x, y, w);
        // live preview (hover over an animation below to see it here)
        int show = killHover >= 0 ? killHover : k.anim;
        Ui.text("Preview" + (killHover >= 0 ? ": " + KillFx.ANIMS[show] : ""), x, y, Ui.muted()); y += 12;
        KillFx.preview(Ui.g, x, y, w, 150, k, show);
        y += 156;
        int hw = (w - 4) / 2;
        if (Ui.button("Test in the world", x, y, hw, 16, true)) {
            after = () -> { if (minecraft.player != null) KillFx.play(minecraft, minecraft.player); else toast("Not in a world."); };
        }
        if (Ui.button("Test sound", x + hw + 4, y, w - hw - 4, 16, false)) {
            after = () -> { if (minecraft.player != null) KillFx.sound(minecraft, minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), k.sound, k.volume, k.pitch); };
        }
        y += 24;
        k.on = togD("Kill Animation", "Plays the effect and the sound when something you hit dies.", x, y, w, k.on); y += 30;
        k.anyDeath = togD("Any death", "Plays whenever anyone near you dies (you too) - no matter who killed them, on every server. Off = only your own kills.", x, y, w, k.anyDeath); y += 30;
        k.players = togD("Only players", "Only for players (not mobs).", x, y, w, k.players); y += 30;

        y = section("Animation", x, y, w);
        killHover = -1;
        int cols = Math.max(2, w / 110), bw = (w - (cols - 1) * 4) / cols;
        for (int i = 0; i < KillFx.ANIMS.length; i++) {
            int bx = x + (i % cols) * (bw + 4), by = y + (i / cols) * 20;
            if (Ui.hover(bx, by, bw, 18)) killHover = i;
            if (Ui.button(KillFx.ANIMS[i], bx, by, bw, 18, k.anim == i)) k.anim = i;
        }
        y += ((KillFx.ANIMS.length + cols - 1) / cols) * 20 + 6;
        k.size = sl("kls", "Size", k.size + " %", x, y, w, k.size, 30, 300); y += 28;
        k.amount = sl("kla", "Amount", k.amount + " %", x, y, w, k.amount, 20, 300); y += 28;

        y = section("Colours", x, y, w);
        if (!KillFx.colored(k.anim)) { Ui.text("This animation has its own colours. Colours work with Shockwave, Spiral, Galaxy, Halo, Blood ...", x, y, Ui.muted()); y += 16; }
        k.rainbow = tog("Rainbow", x, y, w, k.rainbow); y += 22;
        if (!k.rainbow) {
            Ui.text("Colour", x, y + 4, Ui.text());
            k.color = swatches(x + 90, y, w - 90, k.color); y += 20;
            if (fold("klc", "  More colours", x, y, w, k.color)) { y += 22; k.color = Ui.colorEditor("klce", x, y, w, k.color); y += 132; } else y += 24;
            k.twoColors = tog("Second colour", x, y, w, k.twoColors); y += 22;
            if (k.twoColors) {
                Ui.text("Colour 2", x, y + 4, Ui.text());
                k.color2 = swatches(x + 90, y, w - 90, k.color2); y += 20;
                if (fold("klc2", "  More colours", x, y, w, k.color2)) { y += 22; k.color2 = Ui.colorEditor("klce2", x, y, w, k.color2); y += 132; } else y += 24;
            }
        }

        y = section("Sound", x, y, w);
        for (int i = 0; i < KillFx.SOUNDS.length; i++) {
            int bx = x + (i % cols) * (bw + 4), by = y + (i / cols) * 20;
            if (Ui.button(KillFx.SOUNDS[i], bx, by, bw, 18, k.sound == i)) {
                k.sound = i;
                final int s = i;
                after = () -> { if (minecraft.player != null) KillFx.sound(minecraft, minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), s, k.volume, k.pitch); };
            }
        }
        y += ((KillFx.SOUNDS.length + cols - 1) / cols) * 20 + 6;
        if (k.sound > 0) {
            k.volume = sl("klv", "Volume", k.volume + " %", x, y, w, k.volume, 5, 100); y += 28;
            k.pitch = sl("klp", "Pitch", (k.pitch / 100.0) + "x", x, y, w, k.pitch, 50, 200); y += 28;
            k.soundRange = sl("klr", "Sound range", k.soundRange + " blocks", x, y, w, k.soundRange, 4, 64); y += 28;
        }

        y = section("Totem Pop Sound", x, y, w);
        k.popSoundOn = togD("Totem Pop Sound", "Every totem pop plays the sound you choose here. The normal totem pop sound is taken out.", x, y, w, k.popSoundOn); y += 30;
        if (k.popSoundOn) {
            for (int i = 0; i < KillFx.SOUNDS.length; i++) {
                int bx = x + (i % cols) * (bw + 4), by = y + (i / cols) * 20;
                String label = i == 0 ? "Silent" : KillFx.SOUNDS[i];
                if (Ui.button(label, bx, by, bw, 18, k.popSound == i)) {
                    k.popSound = i;
                    final int s = i;
                    after = () -> { if (minecraft.player != null) KillFx.sound(minecraft, minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), s, k.popVolume, k.popPitch); };
                }
            }
            y += ((KillFx.SOUNDS.length + cols - 1) / cols) * 20 + 6;
            if (k.popSound > 0) {
                k.popVolume = sl("kpv", "Volume", k.popVolume + " %", x, y, w, k.popVolume, 5, 100); y += 28;
                k.popPitch = sl("kpp", "Pitch", (k.popPitch / 100.0) + "x", x, y, w, k.popPitch, 50, 200); y += 28;
                if (Ui.button("Test pop sound", x, y, w, 16, false)) {
                    after = () -> { if (minecraft.player != null) KillFx.sound(minecraft, minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), k.popSound, k.popVolume, k.popPitch); };
                }
                y += 24;
            }
        }
        if (Ui.button("Reset Kill Animation", x, y, w, 16, false)) { boolean on = k.on; Config.get().kill = new Config.Kill(); Config.get().kill.on = on; toast("Kill Animation reset."); }
        return y + 24;
    }

    // ================================================================ POP CHAMS
    private int chamsTab(int x, int y, int w) {
        Config.Cpvp p = Config.get().cpvp;
        y = header("ghast_tear", "Pop Chams", "A coloured ghost stays where a player popped a totem", x, y, w);
        // preview: YOUR skin, and the ghost it leaves behind when you pop (in your colour, opacity, duration, float up)
        int ph = 140;
        Ui.g.fillGradient(x, y, x + w, y + ph, 0xFF0B0E1E, 0xFF1A1530);
        Ui.border(x, y, w, ph, 0x33FFFFFF);
        int top = y + 14, bottom = y + ph - 16, fh = bottom - top;
        int skinX = x + w / 2 - fh / 2, ghostX = x + w / 2 + fh / 2;
        if (!Previews.skin(skinX - 55, top - 6, skinX + 55, bottom, fh / 2,
                new net.minecraft.world.item.ItemStack(Items.TOTEM_OF_UNDYING), new net.minecraft.world.item.ItemStack(Items.TOTEM_OF_UNDYING), false))
            Previews.figure(skinX, top, fh);
        if (p.popChams) {
            long dur = Math.max(500, p.popTime * 100L), cycle = dur + 600;
            long t = System.currentTimeMillis() % cycle;
            if (t < dur) {
                float k = t / (float) dur;                              // 0 = just popped, 1 = gone
                float u = fh / 32f;                                     // screen pixels per model pixel
                int rise = p.popRise ? (int) (k * fh * 0.35f) : 0;
                int a = (int) (255 * p.popOpacity / 100f * (1f - k));
                int col = (p.popColor & 0xFFFFFF) | (Math.max(0, Math.min(255, a)) << 24);
                for (float[] pt : PopChams.parts()) {
                    int px0 = ghostX + (int) (pt[0] * u), px1 = ghostX + (int) (pt[3] * u);
                    int py0 = bottom - rise - (int) (pt[4] * u), py1 = bottom - rise - (int) (pt[1] * u);
                    Ui.fill(px0, py0, px1 - px0, py1 - py0, col);
                    Ui.border(px0, py0, px1 - px0, py1 - py0, (col & 0xFFFFFF) | (Math.min(255, a + 40) << 24));
                }
            }
            Ui.textC("Pop!", ghostX, y + ph - 12, t < 300 ? 0xFFFFD27A : Ui.muted());
        } else Ui.textC("Pop chams are off", ghostX, y + ph / 2, Ui.muted());
        y += ph + 8;
        p.popChams = togD("Totem pop chams", "A coloured ghost of the player stays where they popped a totem.", x, y, w, p.popChams); y += 30;
        if (p.popChams) {
            p.popOpacity = sl("pco", "Opacity", p.popOpacity + " %", x, y, w, p.popOpacity, 10, 100); y += 28;
            p.popTime = sl("pct", "Duration", String.format("%.1f s", p.popTime / 10f), x, y, w, p.popTime, 5, 50); y += 28;
            p.popRise = togD("Float up", "The ghost slowly rises while it fades.", x, y, w, p.popRise); y += 30;
            p.popSelf = togD("Also my own pops", "Shows a ghost for your own totem pops too.", x, y, w, p.popSelf); y += 30;
            Ui.text("Colour", x, y + 4, Ui.text());
            p.popColor = swatches(x + 90, y, w - 90, p.popColor); y += 20;
            if (fold("pcc", "  More colours", x, y, w, p.popColor)) { y += 22; p.popColor = Ui.colorEditor("pcce", x, y, w, p.popColor); y += 132; } else y += 24;
        }
        return y + 24;
    }

    private int shadeTab(int x, int y, int w) {
        Config.Light l = Config.get().light;
        y = header("white_concrete", "Simply No Shading", "Every side of a block is equally bright - no darker sides or bottoms", x, y, w);
        boolean was = l.noShade;
        l.noShade = togD("Simply No Shading", "No shading anywhere: blocks, players, mobs, items, chests and clouds are equally bright on every side.", x, y, w, l.noShade); y += 30;
        if (was != l.noShade) after = () -> { Tweaks.apply(); toast("Simply No Shading - reloading resources..."); };
        boolean aoWas = l.noAo;
        l.noAo = togD("No corner shadows", "Also removes the dark corners between blocks (Smooth Lighting / ambient occlusion). Your setting comes back when you switch it off.", x, y, w, l.noAo); y += 30;
        if (aoWas != l.noAo) after = () -> {
            var ao = minecraft.options.ambientOcclusion();
            if (l.noAo) { l.aoBefore = ao.get(); ao.set(false); } else ao.set(l.aoBefore);
            minecraft.options.save();
            if (minecraft.levelRenderer != null) minecraft.levelRenderer.allChanged();
        };
        Ui.text("Resources are reloaded once when you switch it.", x, y + 4, Ui.muted()); y += 18;
        return y + 24;
    }

    private int fullbTab(int x, int y, int w) {
        Config.Light l = Config.get().light;
        y = header("glowstone", "Fullbright", "Everything is bright - caves and nights too", x, y, w);
        l.fullbright = togD("Fullbright", "Everything is bright instead of dark. No Night Vision effect: no potion icon, no blue sky, no flashing when it runs out.", x, y, w, l.fullbright); y += 30;
        if (l.fullbright) { l.brightness = sl("fbb", "Strength", l.brightness + " %", x, y, w, l.brightness, 10, 100); y += 28; }
        Ui.text("Some servers do not allow fullbright - check their rules.", x, y + 4, Ui.muted()); y += 26;
        l.brightMenus = togD("Bright menus", "Inventory, chests, crafting and every other menu in a world: the world behind it is not made dark any more.", x, y, w, l.brightMenus); y += 30;
        if (l.brightMenus) { l.menuDark = sl("mdk", "Darkness behind menus", l.menuDark + " %", x, y, w, l.menuDark, 0, 100); y += 28; }
        return y + 24;
    }

    private int sfixTab(int x, int y, int w) {
        Config.ShieldFix f = Config.get().shieldFix;
        y = header("shield", "🛡 Shield Fixes", "See at once if an opponent really blocks with his shield", x, y, w);
        f.on = togD("Shield Fixes", "Other players' shields are shown up only while they really block. Not blocking = the shield is just held in the hand.", x, y, w, f.on); y += 30;
        if (f.on) {
            f.unstick = togD("Fix stuck shields", "A player who starts attacking while his shield is shown up cannot be blocking: shown down while he attacks.", x, y, w, f.unstick); y += 30;
            f.blockSound = togD("Show missed blocks", "When a hit is blocked but the server did not show the shield, it is shown up for a moment.", x, y, w, f.blockSound); y += 30;
        }
        Ui.text("Only changes what you see - it works on every server.", x, y + 4, Ui.muted()); y += 18;
        return y + 24;
    }

    // ================================================================ SKYS
    private int skyTab(int x, int y, int w) {
        Config c = Config.get();
        y = header("daylight_detector", "Skys", "Your own sky packs - switch them on here", x, y, w);
        if (!Skys.scanned && !Skys.scanning) Skys.rescan();

        // Skyboxify draws the skies; without it (or another sky mod) the packs show no sky
        boolean sbx = Skys.skyboxify();
        String other = Skys.otherSkyMod();
        Ui.rrect(x, y, w, 44, 4, sbx || other != null ? 0x2232D27A : 0x33FF5C5C);
        if (sbx) {
            Ui.text("Skyboxify is installed - your sky packs work.", x + 8, y + 8, 0xFF3DDC84);
            Ui.text("Skyboxify by lowercasebtw draws OptiFine skies on Fabric.", x + 8, y + 22, Ui.muted());
        } else if (other != null) {
            Ui.text(other + " is installed - sky packs in its format work.", x + 8, y + 8, 0xFF3DDC84);
            Ui.text("For OptiFine sky packs get Skyboxify.", x + 8, y + 22, Ui.muted());
        } else {
            Ui.text("Skyboxify is missing - without it the skies do not show.", x + 8, y + 8, 0xFFFF8A8A);
            Ui.text("Download it, put it in your mods folder, restart Minecraft.", x + 8, y + 22, Ui.muted());
        }
        y += 50;
        int hw = (w - 4) / 2;
        if (Ui.button(sbx ? "Skyboxify on Modrinth" : "Get Skyboxify (Modrinth)", x, y, hw, 16, !sbx)) OpenUtil.open(Skys.SKYBOXIFY_URL);
        if (Ui.button("Open mods folder", x + hw + 4, y, w - hw - 4, 16, false)) OpenUtil.open(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("mods"));
        y += 24;

        y = section("Your skys", x, y, w);
        c.skyOnlyOne = togD("Only one sky", "Switching a sky on switches the other sky packs off.", x, y, w, c.skyOnlyOne); y += 30;
        if (Ui.button(Skys.scanning ? "Searching ..." : "Search again", x, y, hw, 16, false) && !Skys.scanning) Skys.rescan();
        if (Ui.button("Open resourcepacks folder", x + hw + 4, y, w - hw - 4, 16, false)) OpenUtil.open(PackManager.dir());
        y += 24;
        List<PackManager.Pack> list = Skys.found;
        if (list.isEmpty()) {
            Ui.text(Skys.scanning || !Skys.scanned ? "Searching your packs for skys ..." : "No sky packs found. Put sky packs (OptiFine sky format) in your resourcepacks folder.", x, y, Ui.muted());
            return y + 30;
        }
        Set<String> on = PackManager.selected();
        {   // the sky you have right now (the highest sky pack that is switched on wins)
            String cur = null;
            for (String id : new ArrayList<>(Minecraft.getInstance().getResourcePackRepository().getSelectedIds()))
                for (PackManager.Pack p : list) if (p.id().equals(id)) cur = p.name;
            Ui.rrect(x, y, w, 22, 4, cur != null ? Ui.alpha(Ui.accent(), 70) : 0x14FFFFFF);
            Ui.text("Current sky: ", x + 8, y + 7, Ui.muted());
            Ui.text(Ui.fit(cur != null ? cur : "Normal Minecraft sky", w - 90), x + 8 + Ui.w("Current sky: "), y + 7, cur != null ? 0xFFFFFFFF : Ui.text());
            y += 28;
        }
        for (PackManager.Pack p : list) {
            boolean active = on.contains(p.id());
            Ui.rrect(x, y, w, 30, 4, active ? Ui.alpha(Ui.accent(), 60) : 0x14FFFFFF);
            Ui.text(Ui.fit(p.name, w - 110), x + 8, y + 5, active ? 0xFFFFFFFF : Ui.text());
            Integer n = Skys.skyCount.get(p.file);
            String info = (n == null ? "" : n + " sky file" + (n == 1 ? "" : "s")) + (p.folder.isEmpty() ? "" : "  -  " + p.folder);
            Ui.text(Ui.fit(info, w - 110), x + 8, y + 17, Ui.muted());
            if (p.nested()) {
                if (p.movable() && Ui.button("Use", x + w - 70, y + 7, 62, 16, false)) {
                    final PackManager.Pack fp = p;
                    after = () -> { if (PackManager.moveToTop(fp)) { toast("Moved to your resourcepacks - search again."); Skys.rescan(); } else toast("Could not move this pack."); };
                }
            } else if (Ui.toggle(x + w - 34, y + 8, active)) {
                final PackManager.Pack fp = p;
                final boolean nv = !active;
                after = () -> { Skys.use(fp, nv, Config.get().skyOnlyOne); toast(nv ? "Sky on: " + fp.name : "Sky off: " + fp.name); };
            }
            y += 34;
        }
        return y + 24;
    }

    // ================================================================ SPOTIFY HUD + LYRICS
    private int spotifyTab(int x, int y, int w) {
        Config c = Config.get();
        y = header("music_disc_cat", "Spotify HUD + Lyrics", "The song you are listening to and its lyrics", x, y, w);
        Config.Hud sp = c.hud.get("spotify"), ly = c.hud.get("lyrics");
        SpotifyService.Info info = SpotifyService.get();
        String st = !SpotifyService.supported() ? "Windows only"
            : info == null ? (sp.on || ly.on ? "Nothing playing" : "Off")
            : (info.playing ? "Playing: " : "Paused: ") + info.artist + " - " + info.title;
        Ui.text(Ui.fit(st, w), x, y, info != null && info.playing ? Ui.accent() : Ui.muted());
        y += 16;
        y = section("Spotify HUD", x, y, w);
        sp.on = togD("Spotify HUD", "Song, artist and progress bar on your screen. Move it in the HUD Editor.", x, y, w, sp.on); y += 30;
        y = section("Lyrics", x, y, w);
        ly.on = togD("Spotify Lyrics", "The lyrics of the song in the world around you (also through walls).", x, y, w, ly.on); y += 30;
        if (ly.on) y = lyricsSettings(x, y, w);
        return y + 20;
    }

    private static final String[] LYR_SIDES = {"Left & right", "Always left", "Always right", "In front, lower"};
    private static final int[] SWATCHES = {0xFFFFFFFF, 0xFFFF5C5C, 0xFFFF8A3D, 0xFFFFD43B, 0xFF3DDC84, 0xFF3DD5FF,
        0xFF3D8BFF, 0xFFB07CFF, 0xFFFF6FD8, 0xFF1DB954, 0xFF9A9CB8, 0xFF000000};

    /** One click colour dots; returns the chosen colour. */
    private int swatches(int x, int y, int w, int cur) {
        int n = SWATCHES.length, step = Math.max(14, Math.min(20, w / n));
        for (int i = 0; i < n; i++) {
            int cx = x + i * step;
            boolean hv = Ui.hover(cx, y, 14, 14), sel = (cur & 0xFFFFFF) == (SWATCHES[i] & 0xFFFFFF);
            if (sel || hv) Ui.fill(cx - 1, y - 1, 16, 16, sel ? 0xFFFFFFFF : Ui.accent());
            Ui.fill(cx, y, 14, 14, SWATCHES[i]);
            if (hv && Ui.pressed) { Ui.pressed = false; cur = (cur & 0xFF000000) | (SWATCHES[i] & 0xFFFFFF); if ((cur >>> 24) == 0) cur |= 0xFF000000; }
        }
        return cur;
    }

    private static final String[] LYR_ANIMS = {"Slide + fade", "Fade", "Pop", "None"};

    /** Lyrics: where they are, colours, word by word and timing. */
    private int lyricsSettings(int x, int y, int w) {
        Config.LyricsStyle s = Config.get().lyr;
        y = section("Lyrics", x, y, w);
        s.size = sl("lys", "Lyrics size", s.size + " %", x, y, w, s.size, 25, 500); y += 28;
        s.side = cycle("Position", LYR_SIDES, s.side, x, y, w); y += 22;
        Ui.text("The lyrics hang in the world beside you and can be seen through walls.", x, y, Ui.muted()); y += 14;
        s.dist = sl("lyd", "Distance", s.dist + " blocks", x, y, w, s.dist, 2, 16); y += 28;
        s.angle = sl("lya", "How far to the side", s.angle + "°", x, y, w, s.angle, 0, 70); y += 28;
        s.yOff = sl("lyy", "Height", (s.yOff > 0 ? "+" : "") + (s.yOff / 10.0) + " blocks", x, y, w, s.yOff, -30, 30); y += 28;

        y = section("Colours", x, y, w);
        s.rainbow = tog("Rainbow", x, y, w, s.rainbow); y += 22;
        if (!s.rainbow) {
            Ui.text("Text colour", x, y + 4, Ui.text());
            s.color = swatches(x + 90, y, w - 90, s.color); y += 20;
            if (fold("lyc", "  More colours", x, y, w, s.color)) { y += 22; s.color = Ui.colorEditor("lyce", x, y, w, s.color); y += 132; } else y += 24;
            if (s.words) {
                Ui.text("Word sung now", x, y + 4, Ui.text());
                s.nowColor = swatches(x + 90, y, w - 90, s.nowColor); y += 20;
                if (fold("lyn", "  More colours", x, y, w, s.nowColor)) { y += 22; s.nowColor = Ui.colorEditor("lyne", x, y, w, s.nowColor); y += 132; } else y += 24;
            }
        }
        if (s.words) {
            int na = (s.nextColor >>> 24) & 255;
            int nv = sl("lyna", "Words still to come", (na * 100 / 255) + " % visible", x, y, w, na * 100 / 255, 0, 100);
            s.nextColor = ((nv * 255 / 100) << 24) | (s.color & 0xFFFFFF);
            y += 28;
        }

        y = section("Timing", x, y, w);
        s.words = togD("Word by word", "The words come one after another, the word sung right now has its own colour.", x, y, w, s.words); y += 30;
        if (s.words) {
            Ui.text("Words per second", x, y + 1, Ui.text());
            Ui.textR(s.wps == 0 ? "Auto (fits the song)" : s.wps + (s.wps == 1 ? " word" : " words") + " per second", x + w, y + 1, Ui.muted());
            y += 13;
            int bw = (w - 10 * 3) / 11;
            if (Ui.button("Auto", x, y, bw, 16, s.wps == 0)) s.wps = 0;
            for (int i = 1; i <= 10; i++)
                if (Ui.button(String.valueOf(i), x + i * (bw + 3), y, bw, 16, s.wps == i)) s.wps = i;
            y += 22;
            if (s.wps == 0) { s.speed = sl("lysp", "Word speed", s.speed + " %", x, y, w, s.speed, 50, 200); y += 28; }
        }
        s.offsetMs = sl("lyo", "Timing (if they are early / late)", (s.offsetMs > 0 ? "+" : "") + s.offsetMs + " ms", x, y, w, s.offsetMs, -1500, 1500); y += 28;

        y = section("Font", x, y, w);
        s.font = cycle("Font", Ui.FONTS, Math.max(0, Math.min(Ui.FONTS.length - 1, s.font)), x, y, w); y += 22;
        {   // preview of the chosen font and style
            Ui.card(x, y, w, 22, false, false);
            String pv = s.upper ? "NEVER GONNA GIVE YOU UP" : "Never gonna give you up";
            net.minecraft.network.chat.Style ps = Ui.style(s.font, s.bold, s.italic, s.underline);
            net.minecraft.network.chat.Component pc = net.minecraft.network.chat.Component.literal(pv);
            if (ps != null) pc = pc.copy().withStyle(ps);
            Ui.g.drawString(font, pc, x + 8, y + 7, s.rainbow ? 0xFFB07CFF : s.color, s.shadow);
            y += 28;
        }
        s.bold = tog("Bold", x, y, w, s.bold); y += 20;
        s.italic = tog("Italic", x, y, w, s.italic); y += 20;
        s.underline = tog("Underlined", x, y, w, s.underline); y += 20;
        s.upper = tog("ALL CAPS", x, y, w, s.upper); y += 22;

        y = section("Look", x, y, w);
        s.shadow = tog("Text shadow", x, y, w, s.shadow); y += 20;
        s.outline = tog("Outline around the letters", x, y, w, s.outline); y += 22;
        if (s.outline) { if (fold("lyol", "  Outline colour", x, y, w, s.outlineColor)) { y += 22; s.outlineColor = Ui.colorEditor("lyole", x, y, w, s.outlineColor); y += 132; } else y += 24; }
        s.box = tog("Box behind the text", x, y, w, s.box); y += 22;
        if (s.box) {
            s.boxAlpha = sl("lyba", "  Box opacity", (s.boxAlpha * 100 / 255) + " %", x, y, w, s.boxAlpha, 0, 255); y += 28;
            s.pad = sl("lybp", "  Box padding", s.pad + " px", x, y, w, s.pad, 0, 12); y += 28;
            if (fold("lybc", "  Box colour", x, y, w, s.boxColor)) { y += 22; s.boxColor = Ui.colorEditor("lybce", x, y, w, s.boxColor); y += 132; } else y += 24;
            s.boxBorder = tog("  Box border", x, y, w, s.boxBorder); y += 22;
            if (s.boxBorder) { if (fold("lybb", "  Border colour", x, y, w, s.borderColor)) { y += 22; s.borderColor = Ui.colorEditor("lybbe", x, y, w, s.borderColor); y += 132; } else y += 24; }
        }
        s.nextLine = togD("Show the next line", "The next line is shown small and faint below.", x, y, w, s.nextLine); y += 30;
        if (s.nextLine) {
            s.nextSize = sl("lyns", "  Next line size", s.nextSize + " %", x, y, w, s.nextSize, 30, 100); y += 28;
            s.nextAlpha = sl("lyna2", "  Next line visible", s.nextAlpha + " %", x, y, w, s.nextAlpha, 10, 100); y += 28;
        }

        y = section("Animation", x, y, w);
        s.anim = cycle("Animation", LYR_ANIMS, Math.max(0, Math.min(LYR_ANIMS.length - 1, s.anim)), x, y, w); y += 22;
        if (s.anim != 3) { s.fadeMs = sl("lyfm", "  Fade time", s.fadeMs + " ms", x, y, w, s.fadeMs, 50, 600); y += 28; }
        if (s.words) { s.karaoke = togD("Karaoke", "Words that were already sung keep the \"sung now\" colour.", x, y, w, s.karaoke); y += 30; }

        if (Ui.button("Reset lyrics look", x, y, w, 16, false)) { Config.get().lyr = new Config.LyricsStyle(); toast("Lyrics reset."); }
        return y + 24;
    }

    // ================================================================ BLOCK HIGHLIGHT
    private static int hlTab = 0;
    private static final String[] HL_TABS = {"General", "Outline", "Layers", "Fill", "Shape"};
    private static final String[] O_MODES = {"All", "Edges", "Air Exposed", "Concealed Faces"};
    private static final String[] SHAPES = {"Collision Shape", "Full Block"};
    private static final String[] F_MODES = {"Fill", "Air Exposed", "Concealed Faces", "Locked Fill"};

    private int cycle(String label, String[] opts, int v, int x, int y, int w) {
        Ui.text(label, x, y + 4, Ui.text());
        int n = opts.length;
        if (Ui.button("<", x + w - 130, y, 18, 16, false)) v = (v + n - 1) % n;
        Ui.textC(opts[v], x + w - 65, y + 4, Ui.text());
        if (Ui.button(">", x + w - 18, y, 18, 16, false)) v = (v + 1) % n;
        return v;
    }

    private int layerEditor(Config.Layer l, String id, int x, int y, int w) {
        l.on = tog("Enabled", x, y, w, l.on); y += 22;
        if (fold(id + "c", "Color", x, y, w, l.c1)) {
            y += 22;
            Ui.text("Primary", x, y, Ui.muted()); y += 12;
            l.c1 = Ui.colorEditor(id + "1", x, y, w, l.c1); y += 126;
            l.grad = tog("Gradient (secondary color)", x, y, w, l.grad); y += 20;
            if (l.grad) {
                Ui.text("Secondary", x, y, Ui.muted()); y += 12;
                l.c2 = Ui.colorEditor(id + "2", x, y, w, l.c2); y += 126;
            }
            y += 4;
        } else y += 22;
        l.opacity = sl(id + "o", "Opacity", l.opacity + " %", x, y, w, l.opacity, 5, 100); y += 28;
        l.width = sl(id + "w", "Line width", String.format("%.1f px", l.width / 10f), x, y, w, l.width, 5, 100); y += 28;
        l.rainbow = tog("Rainbow", x, y, w, l.rainbow); y += 24;
        if (fold(id + "s", "Scaling", x, y, w, 0)) {
            y += 22;
            l.sizePct = sl(id + "p", "Size (percentage)", l.sizePct + " %", x, y, w, l.sizePct, 50, 200); y += 28;
            l.blocks = sl(id + "b", "Size (blocks)", String.format("%.2f", l.blocks / 100f), x, y, w, l.blocks, -50, 50); y += 30;
        } else y += 22;
        if (fold(id + "d", "Subdivision", x, y, w, 0)) {
            y += 22;
            l.cutCorner = sl(id + "cc", "Cut from corner", l.cutCorner + " %", x, y, w, l.cutCorner, 0, 45); y += 28;
            l.outerMul = sl(id + "om", "Outer thickness multiplier", l.outerMul + " %", x, y, w, l.outerMul, 25, 300); y += 28;
            l.cutCenter = sl(id + "cm", "Cut from center", l.cutCenter + " %", x, y, w, l.cutCenter, 0, 90); y += 28;
            l.innerMul = sl(id + "im", "Inner thickness multiplier", l.innerMul + " %", x, y, w, l.innerMul, 25, 300); y += 30;
        } else y += 24;
        return y;
    }

    private int block(int x, int y, int w) {
        Config.Hl h = Config.get().hl;
        Ui.text("Block Highlight", x, y, Ui.text());
        y += 16;
        int n = HL_TABS.length, bw = (w - 3 * (n - 1)) / n;
        for (int i = 0; i < n; i++) {
            if (Ui.button(HL_TABS[i], x + i * (bw + 3), y, bw, 16, hlTab == i)) hlTab = i;
        }
        y += 26;
        if (hlTab == 0) {
            y = section("General", x, y, w);
            h.renderOn = tog("Enable mod rendering", x, y, w, h.renderOn); y += 20;
            h.keepVanilla = tog("Show vanilla outline", x, y, w, h.keepVanilla); y += 20;
            h.pulse = tog("Pulse (breathing opacity)", x, y, w, h.pulse); y += 26;
            y = section("Rainbow", x, y, w);
            h.rainbowSpeed = sl("hlrs", "Speed", h.rainbowSpeed + "x", x, y, w, h.rainbowSpeed, 1, 10); y += 28;
            h.rbDelay = sl("hlrd", "Delay", h.rbDelay + " ms", x, y, w, h.rbDelay, 0, 1000); y += 28;
            h.rbSat = sl("hlrsa", "Saturation", h.rbSat + " %", x, y, w, h.rbSat, 0, 100); y += 28;
            h.rbBri = sl("hlrb", "Brightness", h.rbBri + " %", x, y, w, h.rbBri, 10, 100); y += 32;
            if (Ui.button("Reset block highlight", x, y, w, 16, false)) { Config.get().hl = new Config.Hl(); toast("Block highlight reset."); }
            y += 28;
        } else if (hlTab == 1) {
            y = section("Outline", x, y, w);
            y = layerEditor(h.o, "hl1", x, y, w);
        } else if (hlTab == 2) {
            y = section("Secondary layer", x, y, w);
            y = layerEditor(h.o2, "hl2", x, y, w);
            y = section("Tertiary layer", x, y, w);
            y = layerEditor(h.o3, "hl3", x, y, w);
        } else if (hlTab == 3) {
            h.fill = tog("Enabled", x, y, w, h.fill); y += 22;
            y = section("Color", x, y, w);
            if (fold("hlfc", "Color", x, y, w, h.fColor)) {
                y += 22;
                Ui.text("Primary", x, y, Ui.muted()); y += 12;
                h.fColor = Ui.colorEditor("hlf1", x, y, w, h.fColor); y += 126;
                h.fGradient = tog("Gradient (secondary color)", x, y, w, h.fGradient); y += 20;
                if (h.fGradient) {
                    Ui.text("Secondary", x, y, Ui.muted()); y += 12;
                    h.fColor2 = Ui.colorEditor("hlf2", x, y, w, h.fColor2); y += 126;
                }
                y += 4;
            } else y += 22;
            h.fOpacity = sl("hlfo", "Opacity", h.fOpacity + " %", x, y, w, h.fOpacity, 5, 100); y += 28;
            h.fRainbow = tog("Rainbow", x, y, w, h.fRainbow); y += 26;
            y = section("Miscellaneous", x, y, w);
            h.fMode = cycle("Mode", F_MODES, h.fMode, x, y, w); y += 28;
        } else {
            y = section("Miscellaneous", x, y, w);
            h.shape = cycle("Shape style", SHAPES, h.shape, x, y, w); y += 24;
            h.oMode = cycle("Face mode", O_MODES, h.oMode, x, y, w); y += 30;
        }
        return y;
    }

    // ================================================================ SEARCH
    private static final String[][] ITEMS = {
        {"Zoom", "2", "Features"}, {"Kill animation", "21", "Kill Animation"}, {"Shockwave", "21", "Kill Animation"}, {"Kill sound", "21", "Kill Animation"}, {"Spotify", "20", "Spotify HUD + Lyrics"}, {"Lyrics", "20", "Spotify HUD + Lyrics"},
        {"Opacity Editor", "18", "Extras"}, {"View Model", "19", "Extras"}, {"Hand position", "19", "View Model"}, {"Low Fire", "3", "Tweaks"}, {"Low Shield", "3", "Tweaks"}, {"Low Totem", "3", "Tweaks"}, {"Low Totem Pop", "17", "CPvP"}, {"Totem Pop Chams", "17", "CPvP"}, {"Pop Counter", "22", "Pop Counter"}, {"Shield Fixes", "26", "Shield Fixes"}, {"Simply No Shading", "27", "Simply No Shading"}, {"No shading", "27", "Simply No Shading"}, {"Fullbright", "28", "Fullbright"}, {"Brightness", "28", "Fullbright"}, {"Stuck shield", "26", "Shield Fixes"},
        {"No Pumpkin overlay", "3", "Tweaks"}, {"No fire in Ego", "3", "Tweaks"}, {"No fire", "17", "CPvP"}, {"Fire", "17", "CPvP"}, {"No Vignette", "3", "Tweaks"}, {"Hide my armor", "3", "Tweaks"},
        {"Render distance", "4", "Performance"}, {"Simulation distance", "4", "Performance"}, {"VSync", "4", "Performance"}, {"Unlimited FPS", "4", "Performance"},
        {"Shadows", "4", "Performance"}, {"Particles", "4", "Performance"}, {"Clouds", "4", "Performance"}, {"Cull entities", "4", "Performance"}, {"Engine boost", "4", "Performance"},
        {"Background FPS", "4", "Performance"}, {"Particle limit", "4", "Performance"}, {"Far particles", "4", "Performance"}, {"Hide far chests", "4", "Performance"}, {"Far players simple", "4", "Performance"}, {"Dropped items", "4", "Performance"},
        {"Names", "29", "Names"}, {"Own name in F5", "29", "Names"},
        {"Aura", "36", "Aura"}, {"Trail", "36", "Aura"}, {"Particle trail", "36", "Aura"}, {"Creeper Charge", "35", "Cosmetics"}, {"Body effects", "35", "Cosmetics"}, {"Cosmetics", "35", "Cosmetics"}, {"Cape", "35", "Cosmetics"}, {"Capes", "35", "Cosmetics"}, {"Pets", "35", "Cosmetics"}, {"Kuscheltiere", "35", "Cosmetics"}, {"Hats", "35", "Cosmetics"}, {"Wings", "35", "Cosmetics"}, {"Halo", "35", "Cosmetics"}, {"Glasses", "35", "Cosmetics"}, {"Shoulder pet", "35", "Cosmetics"}, {"Parrot on shoulder", "35", "Cosmetics"}, {"Blockbench model", "35", "Cosmetics"}, {"3D Cosmetics", "35", "Cosmetics"}, {"Own cape picture", "35", "Cosmetics"}, {"Chat Hotkeys", "34", "Chat Hotkeys"}, {"Hotkey", "34", "Chat Hotkeys"}, {"Command key", "34", "Chat Hotkeys"},
        {"Armor HUD", "32", "Armor HUD"}, {"Armor warning", "32", "Armor HUD"}, {"Armor almost broken", "32", "Armor HUD"}, {"Armor glint", "32", "Armor HUD"}, {"Armor trims", "32", "Armor HUD"}, {"Glow Items", "33", "Glow Items"}, {"Light beam", "33", "Glow Items"}, {"Sparkles", "33", "Glow Items"}, {"Glow outline", "33", "Glow Items"}, {"XP orbs glow", "33", "Glow Items"},
        {"Durability Guard", "30", "Durability Guard"}, {"Durability", "30", "Durability Guard"}, {"Particles", "31", "Particles"}, {"Mace particles", "31", "Particles"}, {"Hit particles", "31", "Particles"}, {"Scoreboard", "12", "Scoreboard"}, {"Replace server scoreboard", "12", "Scoreboard"},
        {"Block Highlight outline", "6", "Block Highlight"}, {"Block Highlight layers", "6", "Block Highlight"}, {"Block Highlight fill", "6", "Block Highlight"},
        {"Block Highlight shape", "6", "Block Highlight"}, {"Block Highlight rainbow", "6", "Block Highlight"},
        {"Fonts", "7", "Fonts"}, {"Bold text", "7", "Fonts"}, {"Italic text", "7", "Fonts"}, {"Underlined text", "7", "Fonts"},
        {"Menu opacity", "7", "Fonts"}, {"Corner radius", "7", "Fonts"}, {"Snow in menu", "7", "Fonts"},
        {"Hit Color", "9", "Hit Color"}, {"Hit flash color", "9", "Hit Color"}, {"Hit opacity", "9", "Hit Color"},
        {"Shield Status", "13", "Shield Status"}, {"Shield tint", "13", "Shield Status"}, {"Item Physics", "14", "Item Physics"}, {"Motion Blur", "15", "Motion Blur"}, {"Colour Saturation", "16", "Colour Saturation"}, {"Color saturation", "16", "Colour Saturation"}, {"CPvP", "17", "CPvP"}, {"Totem pop size", "17", "CPvP"}, {"Small shield", "17", "CPvP"}, {"No crystal explosion", "17", "CPvP"}, {"No explosions", "17", "CPvP"}, {"No totem sounds", "17", "CPvP"}, {"No crystal sounds", "17", "CPvP"}, {"Small handheld items", "17", "CPvP"}, {"No block break particles", "17", "CPvP"}, {"Nick", "10", "Nick"}, {"Custom name", "10", "Nick"}, {"Item Highlighter", "11", "Item Highlighter"}, {"Highlight items", "11", "Item Highlighter"},
        
        {"Crosshair", "8", "Crosshair"}, {"Custom crosshair", "8", "Crosshair"}, {"Crosshair color", "8", "Crosshair"}, {"Crosshair size", "8", "Crosshair"},
        {"Center dot", "8", "Crosshair"}, {"T shape", "8", "Crosshair"}, {"Cooldown bar", "8", "Crosshair"}
    };

    private void results(int x, int y, int w, int h) {
        String q = query.trim().toLowerCase();
        List<String[]> hits = new ArrayList<>();
        for (int i = 0; i < HudRenderer.KEYS.length; i++) {
            String lab = HudRenderer.LABELS[i];
            if (inHudList(HudRenderer.KEYS[i]) && lab.toLowerCase().contains(q)) hits.add(new String[]{lab, "1", "HUD Modules", HudRenderer.KEYS[i]});
        }
        for (String[] it : ITEMS) if (it[0].toLowerCase().contains(q) || it[2].toLowerCase().contains(q)) hits.add(it);
        Ui.text("Results for \"" + query.trim() + "\"", x, y, Ui.text());
        y += 16;
        if (hits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); return; }
        Ui.clip(x - 2, y - 2, w + 4, h - 20);
        int yy = y - scroll;
        for (String[] it : hits) {
            boolean hv = Ui.hover(x, yy, w, 20) && Ui.hover(x, y, w, h - 20);
            Ui.rrect(x, yy, w, 20, 3, hv ? Ui.surface2() : Ui.surface());
            int t = Integer.parseInt(it[1]);
            badge(GLYPH[t], GCOL[t], x + 3, yy + 2);
            Ui.text(it[0], x + 24, yy + 6, Ui.text());
            Ui.textR(it[2], x + w - 6, yy + 6, Ui.accent());
            if (hv && Ui.pressed) {
                Ui.pressed = false;
                if (t == HUD && it.length > 3) hudSel = it[3];
                setTab(t);
                query = "";
            }
            yy += 22;
        }
        Ui.unclip();
        maxScroll = Math.max(0, hits.size() * 22 - (h - 20));
        scroll = Math.max(0, Math.min(maxScroll, scroll));
    }

    // ================================================================ FONTS
    private int fonts(int x, int y, int w) {
        Config c = Config.get();
        Ui.text("Fonts", x, y, Ui.text());
        y += 16;
        y = section("Font", x, y, w);
        int fn = Ui.FONTS.length, cols = Math.max(2, Math.min(4, w / 120)), fw = (w - 4 * (cols - 1)) / cols;
        for (int i = 0; i < fn; i++) {
            int fx = x + (i % cols) * (fw + 4), fy = y + (i / cols) * 22;
            if (Ui.button("", fx, fy, fw, 18, c.font == i)) c.font = i;
            Ui.sample(Ui.g, i, Ui.fit(Ui.FONTS[i], fw - 8), fx + 4, fy + 5, 0xFFFFFFFF);
        }
        y += ((fn + cols - 1) / cols) * 22 + 6;
        c.fontBold = tog("Bold text", x, y, w, c.fontBold); y += 20;
        c.fontItalic = tog("Italic text", x, y, w, c.fontItalic); y += 20;
        c.fontUnderline = tog("Underlined text", x, y, w, c.fontUnderline); y += 20;
        Ui.text("Preview: The quick brown fox 0123456789", x, y + 2, Ui.muted()); y += 26;
        y = section("Look", x, y, w);
        c.bgAlpha = sl("cba", "Menu opacity", c.bgAlpha * 100 / 255 + " %", x, y, w, c.bgAlpha, 40, 255); y += 28;
        c.radius = sl("crd", "Corner radius", String.valueOf(c.radius), x, y, w, c.radius, 0, 8); y += 28;
        c.snow = tog("Snow in menu", x, y, w, c.snow); y += 26;
        if (Ui.button("Reset fonts", x, y, w, 16, false)) {
            c.font = 0; c.fontBold = false; c.fontItalic = false; c.fontUnderline = false; c.bgAlpha = 170;
            toast("Fonts reset.");
        }
        return y + 28;
    }

    // ================================================================ NICK
    private int nick(int x, int y, int w) {
        Config.Nick n = Config.get().nick;
        Ui.text("Nick", x, y, Ui.text());
        y += 16;
        n.on = tog("Enabled", x, y, w, n.on); y += 22;
        y = section("Name", x, y, w);
        ctx("nick", "Your nick...", x, y, w);
        y += 24;
        Ui.text("Preview", x, y, Ui.muted());
        y += 12;
        {   // your skin with the nick as name tag above it
            int ph = 120, cx = x + w / 2, top = y + 26, bottom = y + ph - 4;
            Ui.g.fillGradient(x, y, x + w, y + ph, 0xFF0B0E1E, 0xFF1A1530);
            Ui.border(x, y, w, ph, 0x33FFFFFF);
            if (!Previews.skin(cx - 55, top - 6, cx + 55, bottom, (bottom - top) / 2, null, null, false)) Previews.figure(cx, top, bottom - top);
            String real = minecraft.player != null ? minecraft.player.getGameProfile().name() : "Player";
            String shown = n.on && !n.name.isEmpty() ? n.name : real;
            Ui.rrect(cx - font.width(shown) / 2 - 3, top - 18, font.width(shown) + 6, 11, 2, 0x55000000);
            Ui.g.drawString(font, shown, cx - font.width(shown) / 2, top - 16, 0xFFFFFFFF, false);
            Ui.text(n.on ? "Others see your nick on your screen" : "Nick off - your real name", x + 6, y + ph - 12, Ui.muted());
            y += ph + 8;
        }
        if (Ui.button("Reset nick", x, y, w, 16, false)) { Config.get().nick = new Config.Nick(); toast("Nick reset."); }
        return y + 28;
    }

    // ================================================================ NAMES
    private int namesTab(int x, int y, int w) {
        Config.Names n = Config.get().names;
        Ui.text("Names", x, y, Ui.text());
        y += 16;
        n.own = togD("Show my own name in F5", "Your name above your head when you look at yourself (F5).", x, y, w, n.own); y += 30;
        n.front = togD("Also in the front view", "Also when the camera looks at your face (F5 twice).", x, y, w, n.front); y += 30;
        n.sneak = togD("Also while sneaking", "Off = the name hides while you sneak.", x, y, w, n.sneak); y += 30;
        n.noBg = togD("No background behind my name", "Removes the dark box behind your own name.", x, y, w, n.noBg); y += 30;
        n.noBgAll = togD("No background behind all names", "Also removes it behind the names of other players and mobs.", x, y, w, n.noBgAll); y += 30;
        Ui.text(Config.get().nick.on ? "Nick is on: your nick is shown instead of your real name." : "Nick is off: your real name is shown.", x, y, Ui.muted());
        y += 14;
        Ui.text("Only you see this. F1 hides it like every other name.", x, y, Ui.muted());
        return y + 24;
    }

    // ================================================================ SCOREBOARD
    private int scoreTab(int x, int y, int w) {
        Config.Sb s = Config.get().sb;
        Ui.text("Scoreboard", x, y, Ui.text());
        y += 16;
        s.replace = togD("ScoreBoard", "Hides the scoreboard of every server and shows this one instead.", x, y, w, s.replace); y += 32;

        Ui.text("Top: the Server Name from your server list (e.g. CentralPvP).", x, y, Ui.muted()); y += 12;
        Ui.text("Bottom: the Server Address as you wrote it (e.g. CentralPvP.net).", x, y, Ui.muted()); y += 18;

        Ui.text("Preview", x, y, Ui.muted());
        y += 12;
        {
            int ph = 110;
            Ui.g.fillGradient(x, y, x + w, y + ph, 0xFF0B0E1E, 0xFF1A1530);
            Ui.border(x, y, w, ph, 0x33FFFFFF);
            java.util.List<net.minecraft.network.chat.Component> l = Scoreboard.previewLines();
            int[] sz = Scoreboard.size(font, l, "");
            Scoreboard.draw(Ui.g, minecraft, x + w / 2 + sz[0] / 2, y + Math.max(4, ph / 2 - sz[1] / 2 - 5), l);
            y += ph + 8;
        }

        y = section("Lines", x, y, w);
        s.showName = tog("Name (ping)", x, y, w, s.showName); y += 20;
        s.showRank = tog("Rank (from the server)", x, y, w, s.showRank); y += 20;
        s.showMoney = tog("Money (from the server)", x, y, w, s.showMoney); y += 20;
        s.showKills = tog("Kills", x, y, w, s.showKills); y += 20;
        s.showDeaths = tog("Deaths", x, y, w, s.showDeaths); y += 20;
        s.showTime = tog("Playtime", x, y, w, s.showTime); y += 24;

        y = section("Add more", x, y, w);
        s.showKd = tog("K/D", x, y, w, s.showKd); y += 20;
        s.showPops = tog("Totem pops", x, y, w, s.showPops); y += 20;
        s.showPing = tog("Ping (own line)", x, y, w, s.showPing); y += 20;
        s.showFps = tog("FPS", x, y, w, s.showFps); y += 20;
        s.showHealth = tog("Health", x, y, w, s.showHealth); y += 20;
        s.showCoords = tog("Coordinates", x, y, w, s.showCoords); y += 20;
        s.showOnline = tog("Players online", x, y, w, s.showOnline); y += 20;
        s.showClock = tog("Clock", x, y, w, s.showClock); y += 20;
        s.showServerLines = tog("Other lines of the server's scoreboard", x, y, w, s.showServerLines); y += 24;

        y = section("Look", x, y, w);
        int[] cols = {0xFFFF55FF, 0xFFFF5555, 0xFFFFAA00, 0xFFFFFF55, 0xFF55FF55, 0xFF55FFFF, 0xFF5555FF, 0xFFFFFFFF};
        Ui.text("Title colour", x, y + 3, Ui.text());
        int sw = 14, sx = x + w - cols.length * (sw + 3);
        for (int i = 0; i < cols.length; i++) {
            int bx = sx + i * (sw + 3);
            Ui.rrect(bx, y, sw, sw, 2, cols[i]);
            if (s.titleColor == cols[i]) Ui.border(bx - 1, y - 1, sw + 2, sw + 2, 0xFFFFFFFF);
            if (Ui.hover(bx, y, sw, sw) && Ui.pressed) { Ui.pressed = false; s.titleColor = cols[i]; }
        }
        y += 20;
        Ui.text("Name colour", x, y + 3, Ui.text());
        for (int i = 0; i < cols.length; i++) {
            int bx = sx + i * (sw + 3);
            Ui.rrect(bx, y, sw, sw, 2, cols[i]);
            if (s.nameColor == cols[i]) Ui.border(bx - 1, y - 1, sw + 2, sw + 2, 0xFFFFFFFF);
            if (Ui.hover(bx, y, sw, sw) && Ui.pressed) { Ui.pressed = false; s.nameColor = cols[i]; }
        }
        y += 22;
        s.bg = tog("Background", x, y, w, s.bg); y += 20;
        s.shadow = tog("Text shadow", x, y, w, s.shadow); y += 22;
        s.bgAlpha = sl("sba", "Background opacity", s.bgAlpha + " %", x, y, w, s.bgAlpha, 0, 100); y += 26;
        s.scale = sl("sbs", "Size", s.scale + " %", x, y, w, s.scale, 50, 200); y += 26;
        s.offX = sl("sbx", "Move left / right", String.valueOf(s.offX), x, y, w, s.offX, -400, 0); y += 26;
        s.offY = sl("sby", "Move up / down", String.valueOf(s.offY), x, y, w, s.offY, -200, 200); y += 28;
        Ui.text("Rank, Money, Kills, Deaths and Playtime come from the server's own scoreboard.", x, y, Ui.muted());
        y += 12;
        Ui.text("Without them: Kills / Deaths of this session, Playtime counted on this server.", x, y, Ui.muted());
        y += 18;
        if (Ui.button("Reset scoreboard", x, y, w, 16, false)) { Config.get().sb = new Config.Sb(); toast("Scoreboard reset."); }
        return y + 28;
    }

    // ================================================================ ARMOR HUD
    private static final String[] PIECES = {"Helmet", "Chestplate", "Leggings", "Boots"};
    private static final String[] PIECE_ITEM = {"diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots"};
    private static final String[] DURA_MODES = {"Number", "Percent", "Bar", "Nothing"};

    private int armorTab(int x, int y, int w) {
        Config.Hud h = Config.get().hud.get("armor");
        Config.ArmorHud a = Config.get().armorHud;
        Ui.text("Armor HUD", x, y, Ui.text());
        y += 16;
        h.on = togD("Enabled", "Shows your armour and how much durability is left.", x, y, w, h.on); y += 32;

        y = section("Icons", x, y, w);
        a.glint = togD("Enchantment glint", "Off = the armour icons do not shine.", x, y, w, a.glint); y += 30;
        a.trims = togD("Armor trims", "Off = the icons are shown without their trim pattern.", x, y, w, a.trims); y += 30;
        a.horizontal = togD("Side by side", "Pieces in a row instead of below each other.", x, y, w, a.horizontal); y += 32;

        y = section("Durability", x, y, w);
        int mw = (w - 9) / 4;
        for (int i = 0; i < DURA_MODES.length; i++) if (Ui.button(DURA_MODES[i], x + i * (mw + 3), y, mw, 16, a.dura == i)) a.dura = i;
        y += 24;

        y = section("Warning when almost broken", x, y, w);
        a.warn = togD("Warning at the top right", "Shows which piece is almost broken and how much durability is left.", x, y, w, a.warn); y += 30;
        if (a.warn) {
            a.warnAt = sl("awat", "Warn at", a.warnAt + " % left", x, y, w, a.warnAt, 1, 50); y += 28;
            a.warnSound = togD("Warning sound", "A quiet bell - again when it gets even lower.", x, y, w, a.warnSound); y += 30;
            if (a.warnSound) { a.warnVolume = sl("awvol", "Sound volume", a.warnVolume + " %", x, y, w, a.warnVolume, 5, 100); y += 28; }
            if (Ui.button("Test warning", x, y, 110, 16, false)) ArmorWarn.test();
            Ui.text(Ui.fit("Works even when the Armor HUD itself is off.", w - 120), x + 118, y + 4, Ui.muted());
            y += 24;
        }

        y = section("Pieces", x, y, w);
        for (int i = 0; i < 4; i++) {
            net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(PIECE_ITEM[i]));
            if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x + 2, y + 1);
            Ui.text(PIECES[i], x + 24, y + 5, Ui.text());
            if (Ui.button(a.show[i] ? "Shown" : "Hidden", x + w - 138, y + 1, 62, 16, a.show[i])) a.show[i] = !a.show[i];
            if (Ui.button(a.ownColor[i] ? "Own colour" : "Auto colour", x + w - 72, y + 1, 72, 16, a.ownColor[i])) a.ownColor[i] = !a.ownColor[i];
            y += 22;
            if (a.ownColor[i] && a.show[i]) {
                if (fold("arc" + i, PIECES[i] + " colour", x, y, w, a.color[i])) { y += 22; a.color[i] = Ui.colorEditor("arcol" + i, x, y, w, a.color[i]); y += 130; } else y += 24;
            }
        }
        y += 6;
        Ui.text("Auto colour = green when new, red when almost broken.", x, y, Ui.muted());
        y += 18;
        y = section("Look", x, y, w);
        y = hudLook("armor", x, y, w);
        return y + 6;
    }

    // ================================================================ CHAT HOTKEYS
    private static int chkEdit = -1, chkListen = -1;

    /** True while a chat hotkey waits for its key: then every key goes there (not into the search field). */
    static boolean keyCapture() { return tab == CHATK && chkListen >= 0 && query.trim().isEmpty(); }

    /** A key was pressed while waiting (Esc = cancel). */
    static void captureKey(int key) {
        Config.ChatKeys c = Config.get().chatKeys;
        if (key == GLFW.GLFW_KEY_ESCAPE) { chkListen = -1; return; }
        if (chkListen >= 0 && chkListen < c.list.size() && key >= 0) { c.list.get(chkListen).key = key; Config.save(); }
        chkListen = -1;
    }
    private static final String[] CHK_MODES = {"Mode: Send", "Mode: Type"};

    private int chatKeysTab(int x, int y, int w) {
        Config.ChatKeys c = Config.get().chatKeys;
        Ui.text("Chat Hotkeys", x, y, Ui.text());
        y += 16;
        c.on = togD("Enable Chat Hotkeys", "A key sends a message or command, e.g. Z = /rtp (only when no menu or chat is open).", x, y, w, c.on); y += 32;

        // waiting for a key for one row
        if (chkListen >= 0) {
            int k = ChatHotkeys.pressedKey(minecraft);
            if (k == -2) chkListen = -1;
            else if (k >= 0 && chkListen < c.list.size()) { c.list.get(chkListen).key = k; chkListen = -1; Config.save(); }
        }

        boolean full = c.list.size() >= ChatHotkeys.MAX;
        int cbw = Math.min(w - 50, 190);
        if (Ui.button("+  Create New Chat Hotkey", x, y, cbw, 20, !full) && !full) {
            c.list.add(new Config.ChatKey());
            chkEdit = c.list.size() - 1;
            chkListen = -1;
        }
        Ui.text(c.list.size() + "/" + ChatHotkeys.MAX, x + cbw + 8, y + 6, Ui.muted());
        y += 28;

        int mw = 76, kw = 70, dw = 50, gap = 4;
        int tw = w - mw - kw - dw - gap * 3;
        int remove = -1;
        for (int i = 0; i < c.list.size(); i++) {
            Config.ChatKey k = c.list.get(i);
            Ui.rrect(x - 2, y - 2, w + 4, 24, 3, Ui.alpha(Ui.accent(), 25));
            int m = Math.max(0, Math.min(1, k.mode));
            if (Ui.button(CHK_MODES[m], x, y, mw, 20, false)) k.mode = 1 - m;
            boolean listening = chkListen == i;
            if (Ui.button(listening ? "Press a key..." : ChatHotkeys.keyName(k.key), x + mw + gap, y, kw, 20, listening)) {
                chkListen = listening ? -1 : i;
            }
            int tx = x + mw + kw + gap * 2;
            if (chkEdit == i) {
                ctx("chk" + i, "/command or message", tx, y + 2, tw);
            } else {
                boolean hv = Ui.hover(tx, y, tw, 20);
                Ui.rrect(tx, y, tw, 20, 2, hv ? 0xFF1E1E2A : 0xFF14141C);
                Ui.border(tx, y, tw, 20, 0x33FFFFFF);
                boolean empty = k.text == null || k.text.isEmpty();
                Ui.text(Ui.fit(empty ? "Click to type..." : k.text, tw - 10), tx + 5, y + 6, empty ? Ui.muted() : Ui.text());
                if (hv && Ui.pressed) { Ui.pressed = false; chkEdit = i; }
            }
            if (Ui.button("Delete", x + w - dw, y, dw, 20, false)) remove = i;
            y += 26;
        }
        if (remove >= 0) {
            c.list.remove(remove);
            chkEdit = -1; chkListen = -1;
            Config.save();
        }
        if (c.list.isEmpty()) { Ui.text("No hotkeys yet - click \"Create New Chat Hotkey\".", x, y + 2, Ui.muted()); y += 18; }
        y += 6;
        Ui.text("Mode: Send = sent at once. Mode: Type = the chat opens with the text, you press Enter.", x, y, Ui.muted());
        y += 12;
        Ui.text("Click the key field and press a key (Esc = cancel). Click a text field to edit it.", x, y, Ui.muted());
        return y + 24;
    }

    // ================================================================ COSMETICS
    private static float cosYaw = 160;
    private static boolean cosSpin = true, cosDrag;
    private static int cosLastMx;
    private static String cosSlot = "hat";

    private String cosOn() {
        Config.Cosmetics c = Config.get().cos;
        int n = (c.cape != null && !c.cape.isEmpty() ? 1 : 0) + c.pets.size();
        for (String v : c.slot.values()) if (v != null && !v.isEmpty()) n++;
        return n == 0 ? "off" : String.valueOf(n);
    }

    /** Draws a 10x16 cape picture, scale s per pixel. */
    private static void capePic(int[] px, int x, int y, int s) {
        for (int v = 0; v < 16; v++) for (int u = 0; u < 10; u++) Ui.fill(x + u * s, y + v * s, s, s, px[v * 10 + u]);
    }

    /** Your picture drawn sharp (full resolution, like in the game). crop = cut to the 10:16 cape shape. */
    private static boolean picture(String file, int x, int y, int w, int h, boolean crop) {
        try {
            net.minecraft.resources.Identifier id = Cosmetics3D.picture(file);
            int[] ts = Cosmetics3D.pictureTexSize(file);
            if (id == null || ts == null) return false;
            float tw = ts[0], th = ts[1];
            float rw = tw, rh = th;
            if (crop) { if (tw / th > w / (float) h) rw = th * w / (float) h; else rh = tw * h / (float) w; }
            else {   // whole picture, fitted into the box
                float sc = Math.min(w / tw, h / th);
                int dw = Math.max(1, Math.round(tw * sc)), dh = Math.max(1, Math.round(th * sc));
                x += (w - dw) / 2; y += (h - dh) / 2; w = dw; h = dh;
            }
            float u = (tw - rw) / 2f, v = (th - rh) / 2f;
            Ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, id, x, y, u, v, w, h, Math.round(rw), Math.round(rh), (int) tw, (int) th);
            return true;
        } catch (Throwable t) { return false; }
    }

    /** One cape tile; returns true when clicked. file != null: an own picture, drawn sharp. */
    private boolean capeTile(int[] px, String file, String name, boolean on, int x, int y, String[] hoverName) {
        if (y + 48 < viewTop || y - 2 > viewBot) return false;   // off screen: not drawn
        boolean hv = Ui.hover(x, y, 30, 44) && Ui.hover(x, viewTop, 30, viewBot - viewTop);
        Ui.rrect(x - 2, y - 2, 34, 48, 3, on ? Ui.alpha(Ui.accent(), 160) : hv ? 0x33FFFFFF : 0x18FFFFFF);
        if (file == null || !picture(file, x, y, 30, 44, true)) capePic(px, x, y, 3);
        if (hv) hoverName[0] = name;
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    private static String cosTip;
    private static int cosTipX, cosTipY;

    /** A picture tile (like a shop): green frame when chosen, name only as a small tooltip. True when clicked. */
    private boolean cosTile(int x, int y, int sz, boolean on, String name) {
        if (y + sz < viewTop || y > viewBot) return false;
        boolean hv = Ui.hover(x, y, sz, sz) && Ui.hover(x, viewTop, sz, viewBot - viewTop);
        Ui.rrect(x, y, sz, sz, 5, hv ? 0xFF2C3040 : 0xFF1B1E29);
        Ui.g.fillGradient(x + 1, y + 1, x + sz - 1, y + sz / 2, 0x14FFFFFF, 0x00FFFFFF);
        int fr = on ? 0xFF3DDC84 : hv ? 0x88FFFFFF : 0x30FFFFFF;
        Ui.border(x, y, sz, sz, fr);
        if (on) Ui.border(x + 1, y + 1, sz - 2, sz - 2, 0xAA3DDC84);
        if (hv) { cosTip = name; cosTipX = Ui.mx; cosTipY = Ui.my; }
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    /** The 3D picture of a cosmetic (the one under the mouse turns). */
    private static void cosIcon(Cosmetics3D.Shape s, String pic, boolean spin, int x, int y, int sz) {
        try {
            net.minecraft.resources.Identifier id = CosmeticIcons.icon(s, pic, spin);
            if (id == null) return;
            int t = CosmeticIcons.SIZE;
            Ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, sz, sz, t, t, t, t);
        } catch (Throwable ignored) {}
    }

    /** The small name box next to the mouse (drawn last, on top). */
    private static void cosTooltip() {
        if (cosTip == null) return;
        int w = Ui.w(cosTip) + 10, x = cosTipX + 10, y = cosTipY - 16;
        Ui.rrect(x, y, w, 14, 3, 0xF0101018);
        Ui.border(x, y, w, 14, 0x553DDC84);
        Ui.text(cosTip, x + 5, y + 3, 0xFFFFFFFF);
        cosTip = null;
    }

    /** Your player, turnable with the mouse, drawn by Minecraft itself (cape + cosmetics exactly like in the game). */
    private int cosPreview(int x, int y, int w) {
        int bw = Math.min(150, w / 2), bh = 180;
        Ui.rrect(x, y, bw, bh, 4, 0xFF10121C);
        Ui.border(x, y, bw, bh, 0x22FFFFFF);
        Ui.g.fillGradient(x + 1, y + 1, x + bw - 1, y + bh - 1, 0xFF0B0E1E, 0xFF1A1530);
        boolean hv = Ui.hover(x, y, bw, bh);
        if (hv && Ui.pressed) { Ui.pressed = false; cosDrag = true; cosLastMx = Ui.mx; }
        if (!Ui.down) cosDrag = false;
        if (cosDrag) { cosYaw += (Ui.mx - cosLastMx) * 1.5f; cosLastMx = Ui.mx; }
        else if (cosSpin) cosYaw += 0.6f;
        cosYaw = ((cosYaw % 360) + 360) % 360;
        boolean ok = false;
        try {
            Ui.g.enableScissor(x + 1, y + 1, x + bw - 1, y + bh - 1);
            ok = Cosmetics3D.preview(x, y + 6, x + bw, y + bh - 4, 62, cosYaw);
        } finally { try { Ui.g.disableScissor(); } catch (Throwable ignored) {} }
        if (!ok) Ui.textC("Join a world to see", x + bw / 2, y + bh / 2 - 4, Ui.muted());
        int cx = x + bw + 10, cw = w - bw - 10;
        Ui.text("Preview", cx, y + 2, Ui.text());
        Ui.text(Ui.fit("Exactly like in the game. Drag to turn.", cw), cx, y + 14, Ui.muted());
        int bwid = Math.min(70, (cw - 8) / 3);
        if (Ui.button("Front", cx, y + 30, bwid, 16, false)) { cosYaw = 0; cosSpin = false; }
        if (Ui.button("Side", cx + bwid + 4, y + 30, bwid, 16, false)) { cosYaw = 90; cosSpin = false; }
        if (Ui.button("Back", cx + 2 * (bwid + 4), y + 30, bwid, 16, false)) { cosYaw = 180; cosSpin = false; }
        cosSpin = tog("Turn by itself", cx, y + 54, cw, cosSpin);
        Config.Cosmetics c = Config.get().cos;
        c.animate = tog("Animations (wings, spinning ...)", cx, y + 76, cw, c.animate);
        c.hideUnderHelmet = tog("Hide hat when wearing a helmet", cx, y + 98, cw, c.hideUnderHelmet);
        Ui.text(Ui.fit("Wearing now:", cw), cx, y + 124, Ui.muted());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Cosmetics3D.SLOTS.length; i++) { String v = c.slot.get(Cosmetics3D.SLOTS[i]); if (v != null && !v.isEmpty()) sb.append(sb.length() > 0 ? ", " : "").append(Cosmetics3D.nameOf(v)); }
        if (c.cape != null && !c.cape.isEmpty()) sb.append(sb.length() > 0 ? ", " : "").append("Cape");
        String wear = sb.length() == 0 ? "nothing yet" : sb.toString();
        int ly = y + 136;
        while (!wear.isEmpty() && ly < y + bh) {   // simple line wrap
            String line = Ui.fit(wear, cw);
            if (line.length() < wear.length()) { int sp = line.lastIndexOf(' '); if (sp > 4) line = wear.substring(0, sp); else line = wear.substring(0, Math.max(1, line.length())); }
            Ui.text(line, cx, ly, Ui.accent());
            wear = wear.substring(Math.min(wear.length(), line.length())).trim();
            ly += 10;
        }
        return y + bh + 10;
    }

    private int cosTab(int x, int y, int w) {
        Config.Cosmetics c = Config.get().cos;
        y = header("elytra", "Cosmetics", "Capes, hats, wings, shoulder animals and pets - only you can see them", x, y, w);
        Ui.rrect(x, y, w, 30, 4, 0x2232D27A);
        Ui.text(Ui.fit("Only on your screen: other players never see this - not even other XLetxzX Styles users.", w - 16), x + 8, y + 5, 0xFF3DDC84);
        Ui.text(Ui.fit("Cape not showing? Options > Skin Customization > Cape must be ON.", w - 16), x + 8, y + 17, Ui.muted());
        y += 38;
        y = cosPreview(x, y, w);

        // ---- sections: one at a time (Capes, Wings, Hats ...)
        String[][] cats = {{"capes", "Capes", "red_banner"}, {"wings", "Wings", "elytra"}, {"hat", "Hats", "leather_helmet"}, {"face", "Face", "tinted_glass"},
            {"above", "Above Head", "nether_star"}, {"back", "Back", "chest"}, {"body", "Neck", "red_wool"}, {"shoulder", "Shoulders", "parrot_spawn_egg"},
            {"aura", "Auras", "amethyst_shard"}, {"effects", "Effects", "creeper_head"}, {"pets", "Pets", "bone"}, {"files", "My Files", "writable_book"}};
        int cbw = Math.max(84, Math.min(118, (w - 3 * 4) / 4)), cx0 = x, cy0 = y;
        for (String[] ct : cats) {
            if (cx0 + cbw > x + w) { cx0 = x; cy0 += 24; }
            boolean on = ct[0].equals(cosCat), hv = Ui.hover(cx0, cy0, cbw, 20);
            Ui.rrect(cx0, cy0, cbw, 20, 4, on ? Ui.alpha(Ui.accent(), 150) : hv ? 0xFF2C3040 : 0xFF1B1E29);
            Ui.border(cx0, cy0, cbw, 20, on ? 0xFF3DDC84 : 0x30FFFFFF);
            badge("@" + ct[2], 0xFF3DDC84, cx0 + 2, cy0 + 2);
            boolean worn = cosWorn(ct[0], c);
            Ui.text(Ui.fit(ct[1], cbw - 30), cx0 + 21, cy0 + 6, on || hv ? 0xFFFFFFFF : 0xFFDDDDEE);
            if (worn) Ui.rrect(cx0 + cbw - 7, cy0 + 3, 4, 4, 2, 0xFF3DDC84);
            if (hv && Ui.pressed) { Ui.pressed = false; cosCat = ct[0]; }
            cx0 += cbw + 4;
        }
        y = cy0 + 30;
        String catName = "";
        for (String[] ct : cats) if (ct[0].equals(cosCat)) catName = ct[1];
        y = section(catName, x, y, w);
        int row = 0, col = 0;

        if (cosCat.equals("capes")) {
            if (Ui.button("No cape", x, y, 80, 16, c.cape == null || c.cape.isEmpty())) { c.cape = ""; Config.save(); }
            String[] hn = {null};
            int cols = Math.max(1, (w + 6) / 38);
            int gy = y + 24;
            for (Cosmetics.Cape cp : Cosmetics.CAPES) {
                String key = "gen:" + cp.key;
                if (capeTile(cp.thumb(), null, cp.name, key.equals(c.cape), x + 2 + col * 38, gy + row * 50, hn)) { c.cape = key; Config.save(); }
                if (++col >= cols) { col = 0; row++; }
            }
            for (Cosmetics.Pic p : Cosmetics.pics()) {   // your pictures as capes, right after the built-in ones
                String key = "file:" + p.file;
                if (capeTile(p.thumb, p.file, p.file, key.equals(c.cape), x + 2 + col * 38, gy + row * 50, hn)) { c.cape = key; Config.save(); }
                if (++col >= cols) { col = 0; row++; }
            }
            y = gy + (row + (col > 0 ? 1 : 0)) * 50;
            String selName = "none";
            if (c.cape != null && c.cape.startsWith("gen:")) { Cosmetics.Cape cp = Cosmetics.cape(c.cape.substring(4)); if (cp != null) selName = cp.name; }
            else if (c.cape != null && c.cape.startsWith("file:")) selName = c.cape.substring(5);
            Ui.text(Ui.fit(hn[0] != null ? hn[0] : "Selected: " + selName, w - 90), x + 90, gy - 20, hn[0] != null ? 0xFFFFFFFF : Ui.accent());
            y += 6;
            Ui.text(Ui.fit("Your own pictures are here too - put them into \"My Files\".", w), x, y, Ui.muted()); y += 14;
        } else if (cosCat.equals("files")) {
            Ui.text(Ui.fit("Put pictures (PNG / JPG) into the folder \"XLetxzX Cosmetics\" - the mod makes a cape, hat, wings ... out of them.", w), x, y, Ui.muted()); y += 12;
            Ui.text(Ui.fit("3D models from the internet work too: Blockbench files (.bbmodel) or Minecraft models (.json + .png).", w), x, y, Ui.muted()); y += 12;
            Ui.text(Ui.fit("Pictures: pick one under \"Look\" of any cosmetic or as a cape. Models: they show up in every section.", w), x, y, Ui.muted()); y += 16;
            if (Ui.button("Open folder", x, y, 90, 16, false)) { after = () -> OpenUtil.open(Cosmetics.folder3d()); }
            if (Ui.button("Reload", x + 96, y, 70, 16, false)) { after = () -> { Cosmetics.rescan(); toast(Cosmetics.pics.size() + " pictures, " + Cosmetics3D.MODELS.size() + " models found."); }; }
            Ui.text(Cosmetics.pics().size() + " pictures, " + Cosmetics3D.models().size() + " models", x + 174, y + 4, Ui.accent());
            y += 24;
            for (Cosmetics3D.Shape m : Cosmetics3D.models()) {
                if (m.error == null) continue;
                Ui.text(Ui.fit(m.key + ": " + m.error, w), x, y, 0xFFFF6A6A); y += 11;
            }
            int ts = 48, tg = 6, tcols = Math.max(1, (w + tg) / (ts + tg));
            for (Cosmetics.Pic p : Cosmetics.pics()) {
                int bx = x + col * (ts + tg), by = y + row * (ts + tg);
                cosTile(bx, by, ts, false, p.file);
                if (by + ts >= viewTop && by <= viewBot) picture(p.file, bx + 3, by + 3, ts - 6, ts - 6, false);
                if (++col >= tcols) { col = 0; row++; }
            }
            for (Cosmetics3D.Shape m : Cosmetics3D.models()) {
                if (m.error != null) continue;
                int bx = x + col * (ts + tg), by = y + row * (ts + tg);
                boolean hv = Ui.hover(bx, by, ts, ts) && Ui.hover(bx, viewTop, ts, viewBot - viewTop);
                cosTile(bx, by, ts, false, m.name + " (3D model)");
                if (by + ts >= viewTop && by <= viewBot) cosIcon(m, "", hv, bx + 4, by + 4, ts - 8);
                if (++col >= tcols) { col = 0; row++; }
            }
            y += (row + (col > 0 ? 1 : 0)) * (ts + tg) + 6;
        } else if (cosCat.equals("effects")) {
            String[][] fx = {{"", "None", ""}, {"creeper", "Creeper Charge", "creeper_head"}, {"wither", "Wither Shield", "wither_skeleton_skull"},
                {"wind", "Wind", "wind_charge"}, {"glint", "Enchanted Shine", "enchanted_book"}};
            int fs = 48, fgap = 6;
            for (int i = 0; i < fx.length; i++) {
                int bx = x + i * (fs + fgap);
                boolean on = fx[i][0].equals(c.effect == null ? "" : c.effect);
                if (cosTile(bx, y, fs, on, fx[i][1])) { c.effect = fx[i][0]; Config.save(); }
                if (y + fs >= viewTop && y <= viewBot) {
                    if (fx[i][2].isEmpty()) Ui.textC("✕", bx + fs / 2, y + fs / 2 - 4, 0xFFFF6A6A);
                    else {
                        net.minecraft.world.item.ItemStack st = iconStack(fx[i][2]);
                        Ui.g.pose().pushMatrix();
                        Ui.g.pose().translate(bx + fs / 2f - 16, y + fs / 2f - 16);
                        Ui.g.pose().scale(2f, 2f);
                        Ui.g.renderItem(st, 0, 0);
                        Ui.g.pose().popMatrix();
                    }
                }
            }
            y += fs + 10;
            if (c.effect != null && !c.effect.isEmpty() && !c.effect.equals("glint")) {
                c.effectRainbow = tog("Rainbow colours", x, y, w, c.effectRainbow); y += 22;
                if (!c.effectRainbow) {
                    if (fold("cfxc", "Effect colour", x, y, w, c.effectColor)) { y += 22; c.effectColor = Ui.colorEditor("cfxcol", x, y, w, c.effectColor); y += 130; } else y += 24;
                }
                c.effectStrength = sl("cfxs", "Strength", c.effectStrength + " %", x, y, w, c.effectStrength, 10, 100); y += 28;
                c.effectSpeed = sl("cfxv", "Speed", c.effectSpeed + " %", x, y, w, c.effectSpeed, 10, 400); y += 30;
            } else if ("glint".equals(c.effect)) {
                c.effectSpeed = sl("cfxv", "Speed", c.effectSpeed + " %", x, y, w, c.effectSpeed, 10, 400); y += 30;
            }
        } else if (cosCat.equals("pets")) {
            Ui.text(Ui.fit("Up to " + Cosmetics.MAX_PETS + " animals follow you everywhere. Click one to add or remove it.", w), x, y, Ui.muted()); y += 14;
            Ui.text(c.pets.size() + "/" + Cosmetics.MAX_PETS + " chosen", x, y + 2, Ui.accent());
            if (!c.pets.isEmpty() && Ui.button("Remove all", x + w - 80, y - 2, 80, 16, false)) { c.pets.clear(); Config.save(); }
            y += 18;
            int ps = 40, pg = 6, pcols = Math.max(1, (w + pg) / (ps + pg));
            for (String[] p : Cosmetics.PETS) {
                boolean on = c.pets.contains(p[0]);
                int bx = x + col * (ps + pg), by = y + row * (ps + pg);
                if (cosTile(bx, by, ps, on, p[1])) {
                    if (on) c.pets.remove(p[0]);
                    else if (c.pets.size() >= Cosmetics.MAX_PETS) toast("At most " + Cosmetics.MAX_PETS + " pets - remove one first.");
                    else c.pets.add(p[0]);
                    Config.save();
                }
                if (by + ps >= viewTop && by <= viewBot) {   // the spawn egg, big
                    net.minecraft.world.item.ItemStack egg = iconStack(p[0] + "_spawn_egg");
                    if (!egg.isEmpty()) {
                        Ui.g.pose().pushMatrix();
                        Ui.g.pose().translate(bx + ps / 2f - 12, by + ps / 2f - 12);
                        Ui.g.pose().scale(1.5f, 1.5f);
                        Ui.g.renderItem(egg, 0, 0);
                        Ui.g.pose().popMatrix();
                    }
                }
                if (++col >= pcols) { col = 0; row++; }
            }
            y += (row + (col > 0 ? 1 : 0)) * (ps + pg) + 8;
            c.babies = togD("Baby animals", "Pets are small and cute (when the animal has a baby).", x, y, w, c.babies); y += 30;
            c.petDist = sl("cpd", "Distance behind you", c.petDist + " blocks", x, y, w, c.petDist, 1, 6); y += 28;
            Ui.text("Pets can not be hit, do not push you and make no sounds.", x, y + 2, Ui.muted()); y += 16;
        } else {
            // a place on the body: every choice is a 3D picture tile
            String slot = cosCat;
            if (cosCat.equals("shoulder")) {
                if (Ui.button("Left shoulder", x, y, 100, 16, cosShoulder.equals("shoulderL"))) cosShoulder = "shoulderL";
                if (Ui.button("Right shoulder", x + 104, y, 100, 16, cosShoulder.equals("shoulderR"))) cosShoulder = "shoulderR";
                y += 24;
                slot = cosShoulder;
            }
            if (cosCat.equals("aura")) { Ui.text(Ui.fit("Auras stay around you. For a trail behind you while walking see Extras > Aura.", w), x, y, Ui.muted()); y += 14; }
            String cur = c.slot.getOrDefault(slot, "");
            int ts = 48, tg = 6, tcols = Math.max(1, (w + tg) / (ts + tg));
            String lookPic = c.slotPic.getOrDefault(slot, "");
            List<Object[]> opts = new ArrayList<>();
            opts.add(new Object[]{"", "None", null});
            for (Cosmetics3D.Shape s : Cosmetics3D.BUILTIN) if (s.slot.equals(Cosmetics3D.kind(slot))) opts.add(new Object[]{"gen:" + s.key, s.name, s});
            for (Cosmetics3D.Shape m : Cosmetics3D.models()) if (m.error == null) opts.add(new Object[]{"model:" + m.key, m.name + " (3D model)", m});
            for (Object[] o : opts) {
                int bx = x + col * (ts + tg), by = y + row * (ts + tg);
                String key = (String) o[0];
                boolean on = key.equals(cur);
                boolean hv = Ui.hover(bx, by, ts, ts) && Ui.hover(bx, viewTop, ts, viewBot - viewTop);
                if (cosTile(bx, by, ts, on, (String) o[1])) {
                    if (key.isEmpty()) c.slot.remove(slot); else c.slot.put(slot, key);
                    Config.save();
                }
                if (by + ts >= viewTop && by <= viewBot) {
                    if (o[2] == null) Ui.textC("✕", bx + ts / 2, by + ts / 2 - 4, 0xFFFF6A6A);
                    else cosIcon((Cosmetics3D.Shape) o[2], on ? lookPic : "", hv, bx + 4, by + 4, ts - 8);
                }
                if (++col >= tcols) { col = 0; row++; }
            }
            y += (row + (col > 0 ? 1 : 0)) * (ts + tg) + 6;

            if (!cur.isEmpty()) {
                // the look: own colours or one of your pictures
                Ui.text("Look:", x, y + 8, Ui.text());
                String pic = c.slotPic.getOrDefault(slot, "");
                boolean model = cur.startsWith("model:");
                if (Ui.button(model ? "Model's own" : "Normal colours", x + 36, y + 3, 96, 16, pic.isEmpty())) { c.slotPic.remove(slot); Config.save(); }
                int px = x + 138;
                for (Cosmetics.Pic p : Cosmetics.pics()) {
                    if (px + 24 > x + w) { px = x + 36; y += 28; }
                    boolean on = p.file.equals(pic), phv = Ui.hover(px, y, 24, 24);
                    Ui.rrect(px - 1, y - 1, 26, 26, 3, on ? Ui.alpha(Ui.accent(), 180) : phv ? 0x44FFFFFF : 0x18FFFFFF);
                    if (!picture(p.file, px + 1, y + 1, 22, 22, false)) capePic(p.thumb, px + 7, y + 4, 1);
                    if (phv) { cosTip = p.file; cosTipX = Ui.mx; cosTipY = Ui.my; }
                    if (phv && Ui.pressed) { Ui.pressed = false; c.slotPic.put(slot, p.file); Config.save(); }
                    px += 28;
                }
                y += 30;
                if (Cosmetics.pics().isEmpty()) { Ui.text(Ui.fit("Put pictures into \"My Files\" to give it your own look.", w), x, y - 4, Ui.muted()); y += 10; }
                int sc = c.slotScale.getOrDefault(slot, 100);
                sc = sl("cs_" + slot, "Size", sc + " %", x, y + 4, w, sc, 25, 300); c.slotScale.put(slot, sc); y += 30;
                int up = c.slotY.getOrDefault(slot, 0);
                up = sl("cy_" + slot, "Higher / lower", up + " px", x, y + 4, w, up, -16, 16); c.slotY.put(slot, up); y += 30;
                int turn = c.slotTurn.getOrDefault(slot, 0);
                Ui.text("Turn", x, y + 4, Ui.text());
                if (Ui.button(turn + "°", x + w - 60, y, 60, 16, false)) { c.slotTurn.put(slot, (turn + 90) % 360); Config.save(); }
                y += 22;
                if (Ui.button("Reset size / height / turn", x, y, 170, 16, false)) { c.slotScale.remove(slot); c.slotY.remove(slot); c.slotTurn.remove(slot); Config.save(); }
                y += 22;
            }
        }
        cosTooltip();
        return y + 24;
    }

    private static String cosCat = "hat", cosShoulder = "shoulderL";

    /** True when something of this section is worn (small green dot on the section button). */
    private static boolean cosWorn(String cat, Config.Cosmetics c) {
        switch (cat) {
            case "capes": return c.cape != null && !c.cape.isEmpty();
            case "effects": return c.effect != null && !c.effect.isEmpty();
            case "pets": return !c.pets.isEmpty();
            case "files": return false;
            case "shoulder": return !c.slot.getOrDefault("shoulderL", "").isEmpty() || !c.slot.getOrDefault("shoulderR", "").isEmpty();
            default: return !c.slot.getOrDefault(cat, "").isEmpty();
        }
    }

    // ================================================================ AURA (trail)
    private int auraTab(int x, int y, int w) {
        Config.Trail t = Config.get().trail;
        y = header("amethyst_shard", "Aura", "A trail behind you while you walk - only you see it", x, y, w);
        t.on = togD("Aura trail", "Particles behind you while you walk. Only on your screen.", x, y, w, t.on); y += 32;

        y = section("Look", x, y, w);
        int ts = 40, tg = 6, cols = Math.max(1, (w + tg) / (ts + tg)), row = 0, col = 0;
        for (int i = 0; i < AuraTrail.STYLES.length; i++) {
            int bx = x + col * (ts + tg), by = y + row * (ts + tg);
            if (cosTile(bx, by, ts, t.style == i, (String) AuraTrail.STYLES[i][0])) { t.style = i; Config.save(); }
            if (by + ts >= viewTop && by <= viewBot) {
                net.minecraft.world.item.ItemStack st = iconStack((String) AuraTrail.STYLES[i][1]);
                if (st.isEmpty()) st = iconStack("blaze_powder");
                Ui.g.pose().pushMatrix();
                Ui.g.pose().translate(bx + ts / 2f - 12, by + ts / 2f - 12);
                Ui.g.pose().scale(1.5f, 1.5f);
                Ui.g.renderItem(st, 0, 0);
                Ui.g.pose().popMatrix();
                if (AuraTrail.usesColour(i)) Ui.rrect(bx + ts - 9, by + 3, 6, 6, 3, 0xFF000000 | AuraTrail.colour(t, 0));
            }
            if (++col >= cols) { col = 0; row++; }
        }
        y += (row + (col > 0 ? 1 : 0)) * (ts + tg) + 4;
        Ui.text(Ui.fit("Now: " + AuraTrail.STYLES[Math.max(0, Math.min(AuraTrail.STYLES.length - 1, t.style))][0]
            + (AuraTrail.usesColour(t.style) ? "  (uses your colours)" : "  (Minecraft's own colours)"), w), x, y, Ui.accent());
        y += 16;

        y = section("Colour", x, y, w);
        String[] cm = {"One colour", "Rainbow", "Two colours"};
        int bw = (w - 8) / 3;
        for (int i = 0; i < 3; i++) if (Ui.button(cm[i], x + i * (bw + 4), y, bw, 18, t.colorMode == i)) t.colorMode = i;
        y += 26;
        if (t.colorMode != 1) {
            if (fold("trc1", t.colorMode == 2 ? "First colour" : "Colour", x, y, w, t.color)) { y += 22; t.color = Ui.colorEditor("trcol1", x, y, w, t.color); y += 130; } else y += 24;
        }
        if (t.colorMode == 2 || t.style == 3) {
            if (fold("trc2", "Second colour", x, y, w, t.color2)) { y += 22; t.color2 = Ui.colorEditor("trcol2", x, y, w, t.color2); y += 130; } else y += 24;
        }
        if (!AuraTrail.usesColour(t.style)) { Ui.text(Ui.fit("This look has its own colours - pick Colour Dust, Sparkles, Rainbow Ring or Fade Trail for yours.", w), x, y, Ui.muted()); y += 14; }

        y = section("Shape", x, y, w);
        String[] hm = {"At the feet", "Whole body", "Ring around you"};
        for (int i = 0; i < 3; i++) if (Ui.button(hm[i], x + i * (bw + 4), y, bw, 18, t.height == i)) t.height = i;
        y += 26;
        t.density = sl("trd", "Amount", t.density + "", x, y, w, t.density, 1, 12); y += 28;
        t.size = sl("trs", "Size", t.size + " %", x, y, w, t.size, 25, 250); y += 30;

        y = section("When", x, y, w);
        t.onlySprint = togD("Only while sprinting", "No trail while you walk slowly.", x, y, w, t.onlySprint); y += 30;
        t.standing = togD("Also while standing", "A calm aura around you when you do not move.", x, y, w, t.standing); y += 30;
        t.firstPerson = togD("Also in first person", "Off = only in F5 (third person).", x, y, w, t.firstPerson); y += 32;
        Ui.text(Ui.fit("Tip: Cosmetics > 3D Cosmetics > Aura has auras that stay around you (rings, orbs, fire ...).", w), x, y, Ui.muted()); y += 14;
        cosTooltip();
        return y + 24;
    }

    // ================================================================ GLOW ITEMS
    private int glowTab(int x, int y, int w) {
        Config.Hud h = Config.get().hud.get("glow");
        Ui.text("Glow Items", x, y, Ui.text());
        y += 16;
        h.on = togD("Enabled", "Items lying on the ground glow, so you see them from far away.", x, y, w, h.on); y += 32;
        return glowSettings(x, y, w);
    }

    // ================================================================ DURABILITY GUARD
    /** Tools, weapons and armour you can add with one click. */
    private static final String[] DUR_QUICK = {"netherite_sword", "netherite_pickaxe", "netherite_axe", "netherite_shovel", "netherite_hoe",
        "mace", "netherite_spear", "trident", "bow", "crossbow", "shield", "elytra", "diamond_sword", "diamond_pickaxe", "diamond_axe",
        "diamond_shovel", "netherite_helmet", "netherite_chestplate", "netherite_leggings", "netherite_boots", "shears", "flint_and_steel", "fishing_rod"};

    private int duraTab(int x, int y, int w) {
        Config.DurGuard d = Config.get().dur;
        Ui.text("Durability Guard", x, y, Ui.text());
        y += 16;
        d.on = togD("Enabled", "Chosen items cannot mine, hit or be used when their durability is too low.", x, y, w, d.on); y += 30;
        d.warn = togD("Show a warning", "A short message above the hotbar when an item is blocked.", x, y, w, d.warn); y += 32;

        y = section("Quick add", x, y, w);
        int cell = 22, cols = Math.max(1, w / cell), i = 0;
        for (String id : DUR_QUICK) {
            net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(id));
            if (it == null || it == net.minecraft.world.item.Items.AIR) continue;
            int cx = x + (i % cols) * cell, cy = y + (i / cols) * cell;
            boolean has = d.items.containsKey(id), hv = Ui.hover(cx, cy, 20, 20);
            Ui.card(cx, cy, 20, 20, hv, has);
            if (has) Ui.border(cx, cy, 20, 20, Ui.accent());
            Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), cx + 2, cy + 2);
            if (hv && Ui.pressed) { Ui.pressed = false; if (has) d.items.remove(id); else d.items.put(id, 10); }
            i++;
        }
        y += ((i + cols - 1) / cols) * cell + 8;

        y = section("Items and lowest durability", x, y, w);
        // the item you hold right now - also custom items of a server (they are remembered with their name)
        net.minecraft.world.item.ItemStack held = minecraft.player == null ? net.minecraft.world.item.ItemStack.EMPTY : minecraft.player.getMainHandItem();
        if (Ui.button("Item in hand" + (held.isEmpty() ? "" : ": " + Ui.fit(DurabilityGuard.name(held), w - 120)), x, y, w, 18, true)) {
            if (held.isEmpty()) toast("Hold the item in your main hand first.");
            else {
                String k = DurabilityGuard.key(held);
                int p = DurabilityGuard.percent(held);
                d.items.putIfAbsent(k, 10);
                toast(p < 0 ? "Added - but this item shows no durability, so it is never blocked."
                    : "Added: " + DurabilityGuard.name(held) + " (" + p + "% left now)");
            }
        }
        y += 24;
        ctx("dur", "Search an item to add...", x, y, w);
        y += 24;
        String q = "dur".equals(ctxId) ? itemQ.trim().toLowerCase().replace(' ', '_') : "";
        if (!q.isEmpty()) {
            List<String> hits = new ArrayList<>();
            for (net.minecraft.resources.Identifier id : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) {
                String path = id.getPath();
                if (path.contains(q) && !path.equals("air")) hits.add(path);
            }
            java.util.Collections.sort(hits);
            int shown = 0;
            for (String path : hits) {
                if (shown++ >= 8) break;
                boolean has = d.items.containsKey(path);
                itemRow(path, x, y);
                if (Ui.button(has ? "Added" : "Add", x + w - 56, y + 1, 52, 18, has) && !has) { d.items.put(path, 10); itemQ = ""; }
                y += 24;
            }
            if (hits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
        } else {
            String remove = null;
            if (d.items.isEmpty()) { Ui.text("No items yet - Item in hand, click one above or search.", x, y + 2, Ui.muted()); y += 20; }
            for (java.util.Map.Entry<String, Integer> e : d.items.entrySet()) {
                String key = e.getKey();
                int bar = key.indexOf('|');
                String id = bar < 0 ? key : key.substring(0, bar);
                String label = bar < 0 ? id.replace('_', ' ') : key.substring(bar + 1);
                try {
                    net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(id));
                    if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x + 2, y + 2);
                } catch (Throwable ignored) {}
                int v = e.getValue() == null ? 10 : e.getValue();
                int nv = Ui.slider("dur_" + key, Ui.fit(label, w - 150) + ": stop at " + v + " %", "", x + 24, y, w - 24 - 40, v, 1, 50);
                e.setValue(nv);
                if (Ui.button("X", x + w - 36, y + 1, 36, 18, false)) remove = key;
                y += 28;
            }
            if (remove != null) d.items.remove(remove);
        }
        Ui.text("Items from \"Item in hand\" with their own name only count for that exact item.", x, y, Ui.muted());
        y += 12;
        Ui.text("Server items without normal durability: read from \"Durability: x / y\" in their text.", x, y, Ui.muted());
        y += 12;
        y += 6;
        Ui.text("Example: 10 % = the item stops working when only 10 % durability is left.", x, y, Ui.muted());
        return y + 24;
    }

    // ================================================================ PARTICLES
    private int partsOff() {
        int n = 0;
        for (Boolean b : Config.get().parts.hidden.values()) if (Boolean.TRUE.equals(b)) n++;
        return n;
    }

    private int partsTab(int x, int y, int w) {
        Config.Parts p = Config.get().parts;
        Ui.text("Particles", x, y, Ui.text());
        Ui.textR(partsOff() + " hidden", x + w, y, Ui.muted());
        y += 16;
        Ui.text("Click to hide - hidden particles are not made at all (that also gives FPS).", x, y, Ui.muted());
        y += 16;

        y = section("Quick", x, y, w);
        int cols = Math.max(1, (w + 4) / 150), cw = (w - 4 * (cols - 1)) / cols, i = 0;
        for (String[] g : Particles.GROUPS) {
            int cx = x + (i % cols) * (cw + 4), cy = y + (i / cols) * 24;
            boolean off = Particles.groupOn(g), hv = Ui.hover(cx, cy, cw, 22);
            Ui.card(cx, cy, cw, 22, hv, off);
            if (off) Ui.border(cx, cy, cw, 22, 0xFFFF5C5C);
            net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(g[1]));
            if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), cx + 3, cy + 3);
            Ui.text(Ui.fit(g[0], cw - 58), cx + 23, cy + 7, Ui.text());
            Ui.textR(off ? "HIDDEN" : "shown", cx + cw - 5, cy + 7, off ? 0xFFFF5C5C : Ui.muted());
            if (hv && Ui.pressed) { Ui.pressed = false; Particles.setGroup(g, !off); }
            i++;
        }
        y += ((i + cols - 1) / cols) * 24 + 8;

        y = section("All particles", x, y, w);
        ctx("parts", "Search particles...", x, y, w);
        y += 24;
        String q = "parts".equals(ctxId) ? itemQ.trim().toLowerCase().replace(' ', '_') : "";
        List<String> all = new ArrayList<>();
        for (net.minecraft.resources.Identifier id : net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.keySet())
            if (q.isEmpty() || id.getPath().contains(q)) all.add(id.getPath());
        java.util.Collections.sort(all);
        for (String id : all) {
            if (y > viewBot + 40 || y < viewTop - 40) { y += 22; continue; }   // outside the visible part: only keep the height
            boolean off = Boolean.TRUE.equals(p.hidden.get(id));
            Ui.text(id.replace('_', ' '), x + 4, y + 5, off ? 0xFFFF8A8A : Ui.text());
            if (Ui.button(off ? "HIDDEN" : "shown", x + w - 64, y + 1, 60, 18, off)) {
                if (off) p.hidden.remove(id); else p.hidden.put(id, true);
            }
            y += 22;
        }
        y += 6;
        if (Ui.button("Show all particles again", x, y, w, 16, false)) { p.hidden.clear(); toast("All particles shown again."); }
        return y + 28;
    }

    // ================================================================ SHIELD STATUS
    private int shieldTab(int x, int y, int w) {
        Config.Shield c = Config.get().shield;
        Ui.text("Shield Status", x, y, Ui.text());
        y += 16;
        c.on = tog("Enabled", x, y, w, c.on); y += 22;
        c.fade = tog("Fade over cooldown", x, y, w, c.fade); y += 22;
        y = section("Ready", x, y, w);
        c.tintReady = tog("Tint when ready", x, y, w, c.tintReady); y += 22;
        if (fold("shr", "Ready color", x, y, w, c.ready)) { y += 22; c.ready = Ui.colorEditor("shrc", x, y, w, c.ready); y += 130; } else y += 24;
        y = section("Blocking", x, y, w);
        c.tintBlock = tog("Tint while blocking", x, y, w, c.tintBlock); y += 22;
        if (fold("shb", "Blocking color", x, y, w, c.block)) { y += 22; c.block = Ui.colorEditor("shbc", x, y, w, c.block); y += 130; } else y += 24;
        c.tintRaise = tog("Tint while raising", x, y, w, c.tintRaise); y += 22;
        if (fold("shu", "Raising color", x, y, w, c.raise)) { y += 22; c.raise = Ui.colorEditor("shuc", x, y, w, c.raise); y += 130; } else y += 24;
        y = section("Disabled", x, y, w);
        c.tintDisabled = tog("Tint when disabled", x, y, w, c.tintDisabled); y += 22;
        if (fold("shd", "Disabled color", x, y, w, c.disabled)) { y += 22; c.disabled = Ui.colorEditor("shdc", x, y, w, c.disabled); y += 130; } else y += 24;
        if (Ui.button("Reset", x, y, w, 16, false)) { Config.get().shield = new Config.Shield(); toast("Shield Status reset."); }
        return y + 28;
    }

    private int blurTab(int x, int y, int w) {
        Config.Post c = Config.get().post;
        Ui.text("Motion Blur", x, y, Ui.text());
        y += 16;
        c.blurOn = tog("Enabled", x, y, w, c.blurOn); y += 22;
        c.blur = sl("blurv", "Strength", (c.blur * 20) + " %", x, y, w, c.blur, 1, 5);
        return y + 40;
    }

    private int satTab(int x, int y, int w) {
        Config.Post c = Config.get().post;
        Ui.text("Colour Saturation", x, y, Ui.text());
        y += 16;
        c.satOn = tog("Enabled", x, y, w, c.satOn); y += 22;
        c.sat = sl("satv", "Saturation", (c.sat * 25) + " %", x, y, w, c.sat, 0, 8);
        y += 28;
        if (Ui.button("Reset", x, y, w, 16, false)) { c.sat = 4; c.satOn = false; toast("Saturation reset."); }
        return y + 28;
    }

    // ================================================================ ITEM PHYSICS
    private int physTab(int x, int y, int w) {
        Config.Phys c = Config.get().phys;
        Ui.text("Item Physics", x, y, Ui.text());
        y += 16;
        c.on = tog("Enabled", x, y, w, c.on); y += 22;
        c.flat = tog("Lay items flat on the ground", x, y, w, c.flat); y += 22;
        return y + 28;
    }

    // ================================================================ OPACITY
    private boolean opRemove;

    /** One row of the Opacity editor: item picture on a tile, name + value above the slider, optional X. */
    private int opRow(String id, String itemId, String name, int v, int x, int y, int w, boolean removable) {
        Ui.rrect(x, y, w, 34, Config.get().radius, Ui.panel());
        Ui.rrect(x + 5, y + 5, 24, 24, 4, Ui.alpha(0xFF000000, 90));
        net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(itemId));
        if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x + 9, y + 9);
        if (v < 100) Ui.rrect(x + 5, y + 5, 24, 24, 4, Ui.alpha(0xFF101018, (100 - v) * 235 / 100));
        int rw = removable ? 34 : 0;
        int nv = Ui.slider(id, name, v + " %", x + 38, y + 6, w - 38 - 8 - rw, v, 0, 100);
        if (removable && Ui.button("X", x + w - 36, y + 8, 30, 18, false)) opRemove = true;
        return nv;
    }

    private static String pretty(String path) {
        String n = path.replace('_', ' ');
        return n.isEmpty() ? n : Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    // ================================================================ OPACITY
    private int opacTab(int x, int y, int w) {
        Config.Opac o = Config.get().opac;
        if (o.items == null) o.items = new java.util.LinkedHashMap<>();
        y = header("totem_of_undying", "Opacity Editor", "100 % = normal, 0 % = invisible. Add any item below.", x, y, w);
        o.fire = opRow("opf", "flint_and_steel", "Fire", o.fire, x, y, w, false); y += 38;
        o.hideOwnFire = togD("No fire on my body", "Hides the flames on your own player while you burn.", x, y, w, o.hideOwnFire); y += 32;
        o.under = opRow("opu", "water_bucket", "Underwater view", o.under, x, y, w, false); y += 38;
        o.pumpkin = opRow("opp", "carved_pumpkin", "Pumpkin overlay", o.pumpkin, x, y, w, false); y += 38;
        o.hotbar = opRow("oph", "chest", "Hotbar", o.hotbar, x, y, w, false); y += 42;
        y = section("Items", x, y, w);
        ctx("iopac", "Add an item (totem, shield, ...)", x, y, w);
        y += 24;
        String q = itemQ.trim().toLowerCase().replace(' ', '_');
        if (!q.isEmpty()) {
            List<String> hits = new ArrayList<>();
            for (net.minecraft.resources.Identifier id : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) {
                String path = id.getPath();
                if (path.contains(q) && !path.equals("air")) hits.add(path);
            }
            java.util.Collections.sort(hits);
            int shown = 0;
            for (String path : hits) {
                if (shown++ >= 8) break;
                boolean has = o.items.containsKey(path);
                itemRow(path, x, y);
                if (Ui.button(has ? "Added" : "Add", x + w - 56, y + 1, 52, 18, has) && !has) { o.items.put(path, 50); itemQ = ""; }
                y += 24;
            }
            if (hits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
        } else {
            opRemove = false;
            String remove = null;
            for (java.util.Map.Entry<String, Integer> e : o.items.entrySet()) {
                int v = e.getValue() == null ? 100 : e.getValue();
                e.setValue(opRow("opi_" + e.getKey(), e.getKey(), pretty(e.getKey()), v, x, y, w, true));
                if (opRemove) { remove = e.getKey(); opRemove = false; }
                y += 38;
            }
            if (remove != null) o.items.remove(remove);
            if (o.items.isEmpty()) { Ui.text("Items in your hand, with your pack texture.", x, y + 2, Ui.muted()); y += 20; }
        }
        y += 8;
        if (Ui.button("Reset all", x, y, w, 16, false)) { Config.get().opac = new Config.Opac(); toast("Opacity reset."); }
        return y + 28;
    }

    // ================================================================ CPVP
    private int cpvpOn() {
        Config.Cpvp p = Config.get().cpvp; Config.Tweaks t = Config.get().tweaks;
        return (t.lowTotemPop ? 1 : 0) + (t.lowFire || t.noFireEgo ? 1 : 0) + (p.noCrystalExpl ? 1 : 0) + (p.noTotemSnd ? 1 : 0) + (p.noCrystalSnd ? 1 : 0) + (p.noExpl ? 1 : 0) + (p.noBreakParticles ? 1 : 0);
    }

    private int handOn() {
        Config.Cpvp p = Config.get().cpvp; Config.Tweaks t = Config.get().tweaks;
        return (t.smallShield ? 1 : 0) + (p.smallHand ? 1 : 0) + (p.itemSizes.containsKey("totem_of_undying") ? 1 : 0)
            + (p.shieldViews[0].on ? 1 : 0) + (p.shieldViews[1].on ? 1 : 0) + (p.shieldViews[2].on ? 1 : 0);
    }

    private int cpvpTab(int x, int y, int w) {
        Config.Cpvp p = Config.get().cpvp;
        Config.Tweaks t = Config.get().tweaks;
        y = header("totem_of_undying", "CPvP", "Sizes, effects and sounds for crystal PvP", x, y, w);
        y = section("Size", x, y, w);
        { boolean n = togD("Totem pop size", "Makes the totem pop animation smaller.", x, y, w, t.lowTotemPop); if (n != t.lowTotemPop) Tweaks.dirty = true; t.lowTotemPop = n; y += 30; }
        if (t.lowTotemPop) { t.popScale = twSlider("ps", "  Pop size", " %", x, y, w, t.popScale, 10, 100); y += 26; }
        if (Tweaks.dirty) {
            if (Ui.button("Apply (reloads resources)", x, y, w, 16, true)) { Tweaks.apply(); toast("Applied."); }
            y += 22;
        }
        Ui.text("Small items, shield and item sizes in your hand: Extras > Small Handheld Items", x, y, Ui.muted()); y += 12;
        if (Ui.button("Open Small Handheld Items", x, y, w, 16, false)) { final int to = HAND; after = () -> setTab(to); }
        y += 26;
        y = section("Fire", x, y, w);
        t.noFireEgo = togD("No fire", "No fire on your screen in first person (Ego) - you still burn.", x, y, w, t.noFireEgo); y += 30;
        if (!t.noFireEgo) {
            t.lowFire = togD("Low fire", "The fire on your screen sits lower, so you see more.", x, y, w, t.lowFire); y += 30;
            if (t.lowFire) { t.fireDrop = sl("cfd", "  Fire drop", t.fireDrop + " px", x, y, w, t.fireDrop, 1, 12); y += 28; }
        }
        Config.Opac o = Config.get().opac;
        o.hideOwnFire = togD("No fire on my body", "Hides the flames on your own player in F5.", x, y, w, o.hideOwnFire); y += 34;
        y = section("Effects", x, y, w);
        return cpvpRest(p, x, y, w);
    }

    /** Extras > Small Handheld Items: everything about the size of what is in your hand. */
    private int handTab(int x, int y, int w) {
        Config.Cpvp p = Config.get().cpvp;
        Config.Tweaks t = Config.get().tweaks;
        y = header("iron_sword", "Small Handheld Items", "Smaller items, shield and per-item sizes in your hand", x, y, w);
        y = section("Size", x, y, w);
        p.smallHand = togD("Small handheld items", "Every item in your hand gets smaller.", x, y, w, p.smallHand); y += 30;
        if (p.smallHand) { p.handScale = sl("hsc", "  Item size", p.handScale + " %", x, y, w, p.handScale, 30, 100); y += 28; }
        { boolean n = togD("Small shield", "Your shield is drawn smaller in first person.", x, y, w, t.smallShield); if (n != t.smallShield) Tweaks.dirty = true; t.smallShield = n; y += 30; }
        if (t.smallShield) { t.shieldScale = twSlider("ss", "  Shield size", " %", x, y, w, t.shieldScale, 30, 100); y += 26; }
        boolean stOn = p.itemSizes.containsKey("totem_of_undying");
        boolean stNew = togD("Small totem", "The totem in your hand gets smaller.", x, y, w, stOn); y += 30;
        if (stNew && !stOn) p.itemSizes.put("totem_of_undying", 50);
        if (!stNew && stOn) p.itemSizes.remove("totem_of_undying");
        if (stNew) {
            int cur = p.itemSizes.get("totem_of_undying") == null ? 50 : p.itemSizes.get("totem_of_undying");
            p.itemSizes.put("totem_of_undying", sl("stt", "  Totem size", cur + " %", x, y, w, cur, 10, 200)); y += 28;
        }
        y += 4;
        y = shieldViews(p, x, y, w);
        y += 4;
        y = section("Item sizes", x, y, w);
        String[] where = {"In my hand: only you, in first person (Ego).", "Other players: only in the hands of other players.", "Me in F5: only your own hands when you look at yourself (F5)."};
        Ui.text("Editing: " + where[shieldView], x, y, Ui.accent()); y += 12;
        Ui.text("Switch with the buttons above (In my hand / Other players / Me in F5). Click an item to add it:", x, y, Ui.muted()); y += 14;
        java.util.Map<String, Integer> sizes = p.sizes(shieldView);
        y = quickSizes(sizes, x, y, w);
        y = sizePicker(sizes, "v" + shieldView, x, y, w);
        boolean d = Tweaks.dirty;
        if (d) {
            if (Ui.button("Apply (reloads resources)", x, y, w, 16, true)) { Tweaks.apply(); toast("Applied."); }
            y += 22;
        }
        return y + 24;
    }

    /** CPvP effects and sounds. */
    private int cpvpRest(Config.Cpvp p, int x, int y, int w) {
        p.noCrystalExpl = togD("No crystal explosion", "Hides the crystal explosion effect.", x, y, w, p.noCrystalExpl); y += 30;
        p.noExpl = togD("No explosions", "Hides all explosion particles.", x, y, w, p.noExpl); y += 30;
        p.noBreakParticles = togD("No block break particles", "Breaking a block shows no particles.", x, y, w, p.noBreakParticles); y += 30;
        if (Ui.button("Totem pop chams: Extras > Pop Chams", x, y, w, 16, false)) { final int to = CHAMS; after = () -> setTab(to); }
        y += 24;
        y = section("Sounds", x, y, w);
        p.noTotemSnd = togD("No totem sounds", "Mutes the totem pop sound.", x, y, w, p.noTotemSnd); y += 30;
        p.noCrystalSnd = togD("No crystal sounds", "Mutes crystal placing and explosion sounds.", x, y, w, p.noCrystalSnd); y += 30;
        return y + 24;
    }

    private int shieldView;
    private static final String[] SHIELD_VIEWS = {"In my hand", "Other players", "Me in F5"};

    // ================================================================ VIEW MODEL
    private int vmHand;   // 0 = main hand, 1 = off hand

    /** View Model: forward / back, sideways, height, rotation and size of each hand in first person. */
    private int viewModelTab(int x, int y, int w) {
        Config.ViewModel vm = Config.get().vm;
        y = header("armor_stand", "View Model", "Where your hands are in first person", x, y, w);
        vm.on = togD("View Model", "Moves your hands (with the items) in first person.", x, y, w, vm.on); y += 30;
        if (!vm.on) return y + 24;
        int bw = (w - 4) / 2;
        if (Ui.button("Main hand", x, y, bw, 18, vmHand == 0)) vmHand = 0;
        if (Ui.button("Off hand", x + bw + 4, y, bw, 18, vmHand == 1)) vmHand = 1;
        y += 26;
        Config.VmHand h = vmHand == 0 ? vm.main : vm.off;
        String k = vmHand == 0 ? "m" : "o";
        y = section("Position", x, y, w);
        h.z = sl("vmz" + k, "Forward / back", signed(h.z), x, y, w, h.z, -100, 100); y += 28;
        h.x = sl("vmx" + k, "Left / right", signed(h.x), x, y, w, h.x, -100, 100); y += 28;
        h.y = sl("vmy" + k, "Up / down", signed(h.y), x, y, w, h.y, -100, 100); y += 28;
        y = section("Rotation", x, y, w);
        h.rotX = sl("vmrx" + k, "Tilt forward", h.rotX + "°", x, y, w, h.rotX, -180, 180); y += 28;
        h.rotY = sl("vmry" + k, "Turn", h.rotY + "°", x, y, w, h.rotY, -180, 180); y += 28;
        h.rotZ = sl("vmrz" + k, "Roll", h.rotZ + "°", x, y, w, h.rotZ, -180, 180); y += 28;
        y = section("Size", x, y, w);
        h.scale = sl("vms" + k, "Size", h.scale + " %", x, y, w, h.scale, 10, 200); y += 28;
        int hw = (w - 4) / 2;
        if (Ui.button("Reset " + (vmHand == 0 ? "main hand" : "off hand"), x, y, hw, 16, false)) {
            if (vmHand == 0) vm.main = new Config.VmHand(); else vm.off = new Config.VmHand();
            toast("Hand reset.");
        }
        if (Ui.button("Copy to " + (vmHand == 0 ? "off hand" : "main hand"), x + hw + 4, y, w - hw - 4, 16, false)) {
            Config.VmHand c = new Config.VmHand();
            c.x = -h.x; c.y = h.y; c.z = h.z; c.rotX = h.rotX; c.rotY = -h.rotY; c.rotZ = -h.rotZ; c.scale = h.scale;   // mirrored
            if (vmHand == 0) vm.off = c; else vm.main = c;
            toast("Copied (mirrored) to the other hand.");
        }
        y += 22;
        Ui.text("Close the menu to see your hands in first person.", x, y, Ui.muted());
        return y + 24;
    }

    private static String signed(int v) { return (v > 0 ? "+" : "") + v; }

    /** Shield: its own size, position and tilt in your hand, on other players and on yourself in F5. */
    private int shieldViews(Config.Cpvp p, int x, int y, int w) {
        y = section("Shield", x, y, w);
        int bw = (w - 8) / 3;
        for (int i = 0; i < 3; i++) {
            Config.ShieldView sv = p.shieldViews[i];
            String lb = SHIELD_VIEWS[i] + (sv.on ? " •" : "");
            if (Ui.button(lb, x + i * (bw + 4), y, bw, 18, shieldView == i)) shieldView = i;
        }
        y += 24;
        Config.ShieldView v = p.shieldViews[shieldView];
        String[] what = {"Changes the shield you hold in first person.", "Changes the shield other players hold.", "Changes your own shield when you look at yourself (F5)."};
        v.on = togD("Custom shield (" + SHIELD_VIEWS[shieldView].toLowerCase() + ")", what[shieldView], x, y, w, v.on); y += 30;
        if (v.on) {
            v.size = sl("shs" + shieldView, "  Size", v.size + " %", x, y, w, v.size, 30, 150); y += 28;
            v.y = sl("shy" + shieldView, "  Height", (v.y > 0 ? "+" : "") + v.y, x, y, w, v.y, -16, 16); y += 28;
            v.x = sl("shx" + shieldView, "  Sideways", (v.x > 0 ? "+" : "") + v.x, x, y, w, v.x, -16, 16); y += 28;
            v.z = sl("shz" + shieldView, "  Forward / back", (v.z > 0 ? "+" : "") + v.z, x, y, w, v.z, -16, 16); y += 28;
            v.tilt = sl("sht" + shieldView, "  Tilt", v.tilt + "°", x, y, w, v.tilt, -60, 60); y += 28;
            if (Ui.button("Reset this view", x, y, w, 16, false)) { p.shieldViews[shieldView] = new Config.ShieldView(); p.shieldViews[shieldView].on = true; toast("Shield view reset."); }
            y += 22;
        }
        return y;
    }

    /** CPvP items and blocks you can make bigger or smaller in your hand with one click. */
    private static final String[] QUICK_ITEMS = {"end_crystal", "obsidian", "respawn_anchor", "glowstone", "totem_of_undying",
        "ender_pearl", "golden_apple", "experience_bottle", "netherite_sword", "diamond_sword", "netherite_axe", "mace",
        "wind_charge", "cobweb", "splash_potion", "shield", "bow", "crossbow", "tnt_minecart", "rail", "netherite_spear"};

    private int quickSizes(java.util.Map<String, Integer> sizes, int x, int y, int w) {
        int cell = 22, cols = Math.max(1, w / cell), i = 0;
        for (String id : QUICK_ITEMS) {
            net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(id));
            if (it == null || it == net.minecraft.world.item.Items.AIR) continue;
            int cx = x + (i % cols) * cell, cy = y + (i / cols) * cell;
            boolean has = sizes.containsKey(id), hv = Ui.hover(cx, cy, 20, 20);
            Ui.card(cx, cy, 20, 20, hv, has);
            if (has) Ui.border(cx, cy, 20, 20, Ui.accent());
            Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), cx + 2, cy + 2);
            if (hv && Ui.pressed) {
                Ui.pressed = false;
                if (has) sizes.remove(id); else sizes.put(id, 150);
            }
            i++;
        }
        return y + ((i + cols - 1) / cols) * cell + 6;
    }

    /** Per-item size of the item in your hand: search to add, slider per item, X to remove. */
    private int sizePicker(java.util.Map<String, Integer> sizes, String vk, int x, int y, int w) {
        ctx("isize", "Add an item...", x, y, w);
        y += 24;
        String q = itemQ.trim().toLowerCase().replace(' ', '_');
        if (!q.isEmpty()) {
            List<String> hits = new ArrayList<>();
            for (net.minecraft.resources.Identifier id : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) {
                String path = id.getPath();
                if (path.contains(q) && !path.equals("air")) hits.add(path);
            }
            java.util.Collections.sort(hits);
            int shown = 0;
            for (String path : hits) {
                if (shown++ >= 8) break;
                boolean has = sizes.containsKey(path);
                itemRow(path, x, y);
                if (Ui.button(has ? "Added" : "Add", x + w - 56, y + 1, 52, 18, has) && !has) { sizes.put(path, 50); itemQ = ""; }
                y += 24;
            }
            if (hits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
        } else {
            String remove = null;
            for (java.util.Map.Entry<String, Integer> e : sizes.entrySet()) {
                String key = e.getKey();
                net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(key));
                if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x + 2, y + 2);
                int v = e.getValue() == null ? 100 : e.getValue();
                String nm = key.replace('_', ' ');
                int nv = Ui.slider("isz_" + vk + "_" + key, nm + ": " + v + " %", "", x + 24, y, w - 24 - 40, v, 10, 200);
                e.setValue(nv);
                if (Ui.button("X", x + w - 36, y + 1, 36, 18, false)) remove = key;
                y += 28;
            }
            if (remove != null) sizes.remove(remove);
        }
        return y + 4;
    }

    // ================================================================ GLOW ITEMS (HUD module settings)
    private int glowSettings(int x, int py, int w) {
        Config.Glow g = Config.get().glow;
        int bw3 = (w - 8) / 3, bw4 = (w - 12) / 4;

        // ---- what glows
        py = section("What glows", x, py, w);
        String[] whats = {"Every item", "Only my list", "Groups + my list"};
        for (int i = 0; i < 3; i++) if (Ui.button(whats[i], x + i * (bw3 + 4), py, bw3, 18, g.what == i)) g.what = i;
        g.all = g.what == 0;
        py += 26;
        if (g.what == 2) {
            g.gValuable = togD("Valuable", "Diamonds, netherite, emeralds, gold, totems, elytra, shulker boxes ...", x, py, w, g.gValuable); py += 30;
            g.gPvp = togD("PvP items", "Crystals, obsidian, anchors, pearls, golden apples, potions, arrows ...", x, py, w, g.gPvp); py += 30;
            g.gEnchanted = togD("Enchanted items", "Every enchanted item and enchanted book.", x, py, w, g.gEnchanted); py += 30;
            g.gRare = togD("Rare items", "Items with a coloured name (uncommon, rare, epic) - like in Minecraft.", x, py, w, g.gRare); py += 30;
            g.gOres = togD("Ores and minerals", "Raw iron / gold / copper, ingots, coal, lapis, redstone, quartz ...", x, py, w, g.gOres); py += 30;
            g.gFood = togD("Food", "Everything you can eat.", x, py, w, g.gFood); py += 30;
        }
        g.xp = togD("XP orbs", "Experience orbs glow too.", x, py, w, g.xp); py += 32;

        // ---- colour
        py = section("Colour", x, py, w);
        String[] cols = {"One colour", "Rainbow", "Item name colour", "Per group"};
        for (int i = 0; i < 4; i++) if (Ui.button(Ui.fit(cols[i], bw4 - 6), x + i * (bw4 + 4), py, bw4, 18, g.colorMode == i)) g.colorMode = i;
        g.rainbow = g.colorMode == 1;
        py += 24;
        String cdesc = g.colorMode == 0 ? "Every item glows in your colour." : g.colorMode == 1 ? "Every item in a different rainbow colour."
            : g.colorMode == 2 ? "White, yellow, aqua or pink - the colour of the item's name in Minecraft." : "Valuable gold, PvP red, enchanted purple, rare aqua, ores light blue, food green.";
        Ui.text(Ui.fit(cdesc, w), x, py, Ui.muted()); py += 14;
        if (g.colorMode == 3) {   // small legend
            String[] ln = {"Valuable", "PvP", "Enchanted", "Rare", "Ores", "Food", "XP"};
            int[] li = {Glow.G_VALUABLE, Glow.G_PVP, Glow.G_ENCHANTED, Glow.G_RARE, Glow.G_ORES, Glow.G_FOOD, Glow.G_XP};
            int lx = x;
            for (int i = 0; i < ln.length; i++) {
                int lw = Ui.w(ln[i]) + 16;
                if (lx + lw > x + w) { lx = x; py += 12; }
                Ui.rrect(lx, py + 1, 8, 8, 2, 0xFF000000 | Glow.GROUP_COL[li[i]]);
                Ui.text(ln[i], lx + 11, py + 1, Ui.text());
                lx += lw + 4;
            }
            py += 14;
        }
        if (g.colorMode == 0 || g.colorMode == 3) {
            if (fold("glowc", g.colorMode == 3 ? "Colour for your list" : "Glow colour", x, py, w, g.color)) { py += 22; g.color = Ui.colorEditor("glowcol", x, py, w, g.color); py += 130; } else py += 24;
        }
        g.pulse = tog("Pulsing glow", x, py, w, g.pulse); py += 22;
        if (g.pulse) { g.pulseSpeed = sl("glowps", "Pulse speed", g.pulseSpeed + " %", x, py, w, g.pulseSpeed, 0, 100); py += 28; }

        // ---- look
        py = section("How it glows", x, py, w);
        g.haze = togD("Glow haze", "Soft coloured light around the item.", x, py, w, g.haze); py += 30;
        g.sparkles = togD("Sparkles", "Little bright sparks float up from the item.", x, py, w, g.sparkles); py += 30;
        g.ring = togD("Turning ring", "Two lights circle around the item.", x, py, w, g.ring); py += 30;
        g.beam = togD("Light beam", "A beam of light straight up - you find items from far away.", x, py, w, g.beam); py += 30;
        g.outline = togD("Outline", "A coloured line around the item (like the Glowing effect).", x, py, w, g.outline); py += 30;
        if (g.outline) { g.walls = togD("Outline through walls", "Also see the outline behind blocks.", x, py, w, g.walls); py += 30; }
        g.poof = togD("Cloud when picked up", "A small cloud in the glow colour when an item disappears.", x, py, w, g.poof); py += 32;
        g.power = sl("glowp", "Glow strength", g.power + " %", x, py, w, g.power, 10, 100); py += 28;
        g.size = sl("glows", "Size", g.size + " %", x, py, w, g.size, 25, 200); py += 28;
        g.range = sl("glowr", "Range", g.range + " blocks", x, py, w, g.range, 8, 96); py += 30;

        if (g.what == 0) return py + 12;
        py = section(g.what == 1 ? "My list" : "My list (glows too)", x, py, w);
        py = itemPicker(g.items, "glow", x, py, w);
        return py + 12;
    }

    // ================================================================ ITEM HIGHLIGHTER
    private int items(int x, int y, int w) {
        Config.ItemHl h = Config.get().ihl;
        Ui.text("Item Highlighter", x, y, Ui.text());
        y += 16;
        h.on = tog("Enabled", x, y, w, h.on); y += 22;
        y = section("Color", x, y, w);
        if (fold("ihlcf", "Edit color", x, y, w, h.color)) { y += 22; h.color = Ui.colorEditor("ihlc", x, y, w, h.color); y += 130; } else y += 24;
        h.opacity = sl("ihlo", "Opacity", h.opacity + " %", x, y, w, h.opacity, 10, 100); y += 28;
        y = section("Items", x, y, w);
        y = itemPicker(h.items, "items", x, y, w);
        return y + 12;
    }

    /** Search box + list of chosen items (shared by Item Highlighter and Glow Items). */
    private int itemPicker(java.util.Map<String, Boolean> items, String ctxName, int x, int y, int w) {
        ctx(ctxName, "Search items...", x, y, w);
        y += 24;
        String q = itemQ.trim().toLowerCase().replace(' ', '_');
        if (!q.isEmpty()) {
            List<String> hits = new ArrayList<>();
            for (net.minecraft.resources.Identifier id : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet()) {
                String path = id.getPath();
                if (path.contains(q) && !path.equals("air")) hits.add(path);
            }
            java.util.Collections.sort(hits);
            int shown = 0;
            for (String path : hits) {
                if (shown++ >= 8) break;
                boolean has = items.containsKey(path);
                itemRow(path, x, y);
                if (Ui.button(has ? "Added" : "Add", x + w - 56, y + 1, 52, 18, has) && !has) { items.put(path, true); itemQ = ""; }
                y += 24;
            }
            if (hits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
        } else {
            String remove = null;
            for (java.util.Map.Entry<String, Boolean> e : items.entrySet()) {
                itemRow(e.getKey(), x, y);
                boolean on = e.getValue() != null && e.getValue();
                if (Ui.button(on ? "ON" : "OFF", x + w - 80, y + 1, 36, 18, on)) e.setValue(!on);
                if (Ui.button("X", x + w - 40, y + 1, 36, 18, false)) remove = e.getKey();
                y += 24;
            }
            if (remove != null) items.remove(remove);
        }
        return y;
    }

    private void itemRow(String path, int x, int y) {
        net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(path));
        if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x + 2, y + 2);
        Ui.text(path.toUpperCase(), x + 24, y + 6, Ui.text());
    }

    // ================================================================ HIT COLOR
    private int hit(int x, int y, int w) {
        Config.Hit h = Config.get().hit;
        Ui.text("Hit Color", x, y, Ui.text());
        y += 16;
        h.on = tog("Enabled", x, y, w, h.on); y += 22;
        y = section("Color", x, y, w);
        if (fold("hitcf", "Edit color", x, y, w, h.color)) { y += 22; h.color = Ui.colorEditor("hitc", x, y, w, h.color); y += 130; } else y += 24;
        h.opacity = sl("hito", "Opacity", h.opacity + " %", x, y, w, h.opacity, 10, 100); y += 28;
        Ui.text("Preview", x, y, Ui.muted());
        y += 12;
        {   // your skin flashing in the hit colour every second, like when it gets hit
            int ph = 120, cx = x + w / 2, top = y + 10, bottom = y + ph - 4;
            Ui.g.fillGradient(x, y, x + w, y + ph, 0xFF0B0E1E, 0xFF1A1530);
            Ui.border(x, y, w, ph, 0x33FFFFFF);
            boolean hitNow = (System.currentTimeMillis() % 1000) < 350;
            if (!Previews.skin(cx - 55, top, cx + 55, bottom, (bottom - top) / 2,
                    new net.minecraft.world.item.ItemStack(Items.NETHERITE_SWORD), null, hitNow)) {
                Previews.figure(cx, top, bottom - top);
                if (hitNow) Ui.fill(cx - 10, top, 20, bottom - top, Ui.alpha(h.color, h.opacity * 255 / 100));
            }
            Ui.text(h.on ? "Hit colour" : "Hit colour off (normal red)", x + 6, y + ph - 12, Ui.muted());
            y += ph + 8;
        }
        if (Ui.button("Reset hit color", x, y, w, 16, false)) { Config.get().hit = new Config.Hit(); toast("Hit color reset."); }
        return y + 28;
    }

    // ================================================================ CROSSHAIR
    private static int by(int y, int i) { return y + 4 + (i / 15); }

    private static final java.util.ArrayDeque<int[]> undo = new java.util.ArrayDeque<>();
    private static int[] clipCross;

    private static void pushUndo(int[] cur) {
        undo.push(cur.clone());
        while (undo.size() > 30) undo.removeLast();
    }

    private static int[] presetCross(int n) {
        int[] g = new int[225];
        for (int yy = 0; yy < 15; yy++) {
            for (int xx = 0; xx < 15; xx++) {
                int dx = xx - 7, dy = yy - 7;
                double d = Math.sqrt(dx * dx + dy * dy);
                boolean on = false;
                switch (n) {
                    case 0: on = (dx == 0 || dy == 0) && Math.abs(dx + dy) >= 3 && Math.abs(dx + dy) <= 5; break;
                    case 1: on = (dx == 0 || dy == 0) && Math.abs(dx + dy) <= 4; break;
                    case 2: on = Math.abs(d - 5) < 0.6; break;
                    case 3: on = dx == 0 && dy == 0; break;
                    case 4: on = (Math.abs(dx) == 5 && Math.abs(dy) >= 3 && Math.abs(dy) <= 5) || (Math.abs(dy) == 5 && Math.abs(dx) >= 3 && Math.abs(dx) <= 5); break;
                    case 5: on = Math.abs(d - 5.5) < 0.6 || ((dx == 0 || dy == 0) && d <= 3); break;
                    case 6: on = Math.abs(d - 4) < 0.6 || ((dx == 0 || dy == 0) && d <= 2); break;
                    case 7: on = ((dx == 0 || dy == 0) && d >= 3 && d <= 6) || (dx == 0 && dy == 0); break;
                    default: on = Math.abs(d - 3.5) < 0.6 || (dx == 0 && dy == 0); break;
                }
                if (on) g[yy * 15 + xx] = 1;
            }
        }
        return g;
    }

    private static int paintVal = -1;
    private int cross(int x, int y, int w) {
        Config.Cross c = Config.get().cross;
        Ui.text("Crosshair", x, y, Ui.text());
        y += 16;
        c.on = tog("Enabled", x, y, w, c.on); y += 22;
        boolean cd = togD("Cooldown bar under the crosshair", "Shows when your sword, axe or spear hits at full power again.", x, y, w, c.cooldown);
        if (cd != c.cooldown) { c.cooldown = cd; Crosshair.syncVanillaIndicator(); }
        y += 30;
        c.custom = tog("Custom crosshair (draw your own)", x, y, w, c.custom); y += 22;
        if (c.cust == null || c.cust.length != 225) c.cust = new int[225];
        if (c.custom) {
            y = section("Editor", x, y, w);
            int bw5 = (w - 4 * 4) / 5;
            if (Ui.button("Undo", x, y, bw5, 16, false) && !undo.isEmpty()) c.cust = undo.pop();
            if (Ui.button("Clear", x + (bw5 + 4), y, bw5, 16, false)) { pushUndo(c.cust); c.cust = new int[225]; }
            if (Ui.button("Copy", x + 2 * (bw5 + 4), y, bw5, 16, false)) { clipCross = c.cust.clone(); toast("Copied."); }
            if (Ui.button("Paste", x + 3 * (bw5 + 4), y, bw5, 16, false) && clipCross != null) { pushUndo(c.cust); c.cust = clipCross.clone(); }
            if (Ui.button("Invert", x + 4 * (bw5 + 4), y, bw5, 16, false)) { pushUndo(c.cust); for (int i = 0; i < 225; i++) c.cust[i] = c.cust[i] == 0 ? 1 : 0; }
            y += 22;
            int cs = 11, gx = x, gy = y;
            Ui.rrect(gx - 2, gy - 2, 15 * cs + 4, 15 * cs + 4, 3, 0xFF0A0B12);
            for (int i = 0; i < 225; i++) {
                int px = gx + (i % 15) * cs, py = gy + (i / 15) * cs;
                boolean mid = i % 15 == 7 || i / 15 == 7;
                Ui.fill(px, py, cs - 1, cs - 1, c.cust[i] != 0 ? (0xFF000000 | (c.color & 0xFFFFFF)) : (mid ? 0xFF22263A : 0xFF171A28));
                if (Ui.down && Ui.hover(px, py, cs, cs)) {
                    if (Ui.pressed) { pushUndo(c.cust); paintVal = c.cust[i] == 0 ? 1 : 0; Ui.pressed = false; }
                    if (paintVal >= 0) c.cust[i] = paintVal;
                }
            }
            if (!Ui.down) paintVal = -1;
            int pvx = gx + 15 * cs + 16;
            Ui.text("Preview", pvx, gy, Ui.muted());
            int sc = Math.max(1, c.cscale), bw = 15 * sc + 8;
            Ui.rrect(pvx, gy + 12, bw, bw, 3, 0xFF3A4A3A);
            for (int i = 0; i < 225; i++) {
                if (c.cust[i] == 0) continue;
                Ui.fill(pvx + 4 + (i % 15) * sc, gy + 16 + (i / 15) * sc, sc, sc, 0xFF000000 | (c.color & 0xFFFFFF));
            }
            y = gy + 15 * cs + 8;
            Ui.text("Presets", x, y + 4, Ui.muted());
            int px0 = x + 52;
            for (int n = 0; n < 9; n++) {
                int bx = px0 + n * 26;
                boolean hv = Ui.hover(bx, y, 24, 24);
                Ui.rrect(bx, y, 24, 24, 3, hv ? Ui.surface2() : Ui.surface());
                int[] pr = presetCross(n);
                for (int i = 0; i < 225; i++) if (pr[i] != 0) Ui.fill(bx + 4 + (i % 15) * 1 + 0, by(y, i), 1, 1, 0xFFFFFFFF);
                if (hv && Ui.pressed) { Ui.pressed = false; pushUndo(c.cust); c.cust = pr; }
            }
            y += 32;
            c.cscale = sl("xcs", "Pixel size", String.valueOf(c.cscale), x, y, w, c.cscale, 1, 4); y += 28;
        }
        y = section("Color", x, y, w);
        c.rainbow = tog("Rainbow", x, y, w, c.rainbow); y += 20;
        if (!c.rainbow) {
            if (fold("xhcf", "Edit color", x, y, w, c.color)) { y += 22; c.color = Ui.colorEditor("xhc", x, y, w, c.color); y += 130; } else y += 24;
        }
        c.opacity = sl("xho", "Opacity", c.opacity + " %", x, y, w, c.opacity, 10, 100); y += 28;
        if (c.custom) {
            if (Ui.button("Reset crosshair", x, y, w, 16, false)) { Config.get().cross = new Config.Cross(); toast("Crosshair reset."); }
            return y + 28;
        }
        y = section("Shape", x, y, w);
        c.size = sl("xhs", "Size", String.valueOf(c.size), x, y, w, c.size, 1, 20); y += 28;
        c.gap = sl("xhg", "Gap", String.valueOf(c.gap), x, y, w, c.gap, 0, 12); y += 28;
        c.thick = sl("xht", "Thickness", String.valueOf(c.thick), x, y, w, c.thick, 1, 6); y += 28;
        c.dot = tog("Center dot", x, y, w, c.dot); y += 20;
        c.outline = tog("Outline", x, y, w, c.outline); y += 20;
        c.tShape = tog("T shape (no top line)", x, y, w, c.tShape); y += 26;
        if (Ui.button("Reset crosshair", x, y, w, 16, false)) { Config.get().cross = new Config.Cross(); toast("Crosshair reset."); }
        return y + 28;
    }

    // ================================================================ TWEAKS

    /** Toggle with a muted description line below the label (clean text, no icon behind it). */
    private boolean togD(String label, String desc, int x, int y, int w, boolean v) {
        Ui.text(label, x, y + 1, Ui.text());
        Ui.text(desc, x, y + 12, Ui.muted());
        return Ui.toggle(x + w - 26, y + 3, v) ? !v : v;
    }

    /** Page header: item picture tile, title and description. */
    private int header(String itemId, String title, String desc, int x, int y, int w) {
        Ui.rrect(x, y, 34, 34, 4, Ui.alpha(0xFF000000, 90));
        net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(itemId));
        if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x + 9, y + 9);
        Ui.text(title, x + 44, y + 5, Ui.text());
        Ui.text(desc, x + 44, y + 19, Ui.muted());
        return y + 44;
    }

    private boolean twTog(String label, int x, int y, int w, boolean v) {
        boolean nv = tog(label, x, y, w, v);
        if (nv != v) Tweaks.dirty = true;
        return nv;
    }

    private int twSlider(String id, String label, String unit, int x, int y, int w, int v, int min, int max) {
        int nv = sl(id, label, v + unit, x, y, w, v, min, max);
        if (nv != v) Tweaks.dirty = true;
        return nv;
    }

    private int tweaks(int x, int y, int w) {
        Config.Tweaks t = Config.get().tweaks;
        Ui.text("Tweaks", x, y, Ui.text());
        y += 18;

        t.noFireEgo = tog("No fire in Ego", x, y, w, t.noFireEgo); y += 20;
        if (!t.noFireEgo) {
            t.lowFire = tog("Low Fire (first person only)", x, y, w, t.lowFire); y += 20;
            if (t.lowFire) { t.fireDrop = sl("fd", "  Fire drop", t.fireDrop + " px", x, y, w, t.fireDrop, 1, 12); y += 26; }
        }
        t.lowShield = twTog("Low Shield", x, y, w, t.lowShield); y += 20;
        if (t.lowShield) { t.shieldDrop = twSlider("sd", "  Shield drop", "", x, y, w, t.shieldDrop, 1, 10); y += 26; }
        t.lowTotem = twTog("Low Totem (offhand)", x, y, w, t.lowTotem); y += 20;
        if (t.lowTotem) { t.totemDrop = twSlider("td", "  Totem drop", "", x, y, w, t.totemDrop, 1, 8); y += 26; }
        Config.get().fx.hideMyArmor = tog("Hide armor (only mine)", x, y, w, Config.get().fx.hideMyArmor); y += 20;
        t.noVignette = twTog("No vignette", x, y, w, t.noVignette); y += 28;

        boolean d = Tweaks.dirty;
        if (Ui.button(d ? "Apply tweaks (pending changes)" : "Apply tweaks", x, y, w, 20, d)) {
            after = () -> { Tweaks.apply(); toast("Tweaks applied - reloading resources..."); };
        }
        return y + 28;
    }

    // ================================================================ PERFORMANCE
    private int perf(int x, int y, int w) {
        Config.Perf p = Config.get().perf;
        Ui.text("Performance - FPS Boost", x, y, Ui.text());
        Ui.textR(minecraft.getFps() + " FPS", x + w, y, Ui.muted());
        y += 18;
        int hw = (w - 6) / 2;
        if (Ui.button("MAX FPS", x, y, hw, 22, true)) after = () -> {
            XLetxzXStyles.applyMaxFps(minecraft);
            toast("Max FPS + Engine boost on - distances and your Extras kept.");
        };
        if (Ui.button("Apply settings below", x + hw + 6, y, w - hw - 6, 22, false)) after = () -> { XLetxzXStyles.applyFpsBoost(minecraft); toast("FPS Boost applied."); };
        y += 26;
        Ui.text("Max FPS keeps your render and simulation distance.", x, y, Ui.muted());
        y += 18;

        y = section("Presets", x, y, w);
        int pw = (w - 8) / 3;
        if (Ui.button("Balanced", x, y, pw, 16, false)) { preset(p, 12, 8, 100, 1, 2, 5, false); toast("Balanced preset set - press Apply."); }
        if (Ui.button("Max FPS", x + pw + 4, y, pw, 16, false)) { preset(p, 8, 6, 75, 0, 0, 3, true); toast("Max FPS preset set - press Apply."); }
        if (Ui.button("Potato", x + 2 * (pw + 4), y, pw, 16, false)) { preset(p, 4, 5, 50, 0, 0, 3, true); toast("Potato preset set - press Apply."); }
        y += 26;

        y = section("Boost settings", x, y, w);
        p.keepDistances = tog("Keep my render and simulation distance", x, y, w, p.keepDistances); y += 22;
        if (!p.keepDistances) {
            p.renderDistance = sl("rd", "Render distance", p.renderDistance + " chunks", x, y, w, p.renderDistance, 2, 32); y += 26;
            p.simDistance = sl("sim", "Simulation distance", p.simDistance + " chunks", x, y, w, p.simDistance, 5, 32); y += 26;
        }
        p.entityDistance = sl("ed", "Entity distance", p.entityDistance + "%", x, y, w, p.entityDistance, 50, 200); y += 26;
        p.biomeBlend = sl("bb", "Biome blend", String.valueOf(p.biomeBlend), x, y, w, p.biomeBlend, 0, 7); y += 26;
        p.mipmap = sl("mm", "Mipmap levels", String.valueOf(p.mipmap), x, y, w, p.mipmap, 0, 4); y += 26;
        p.weather = sl("wr", "Weather radius", String.valueOf(p.weather), x, y, w, p.weather, 3, 10); y += 28;
        p.vsyncOff = tog("Turn VSync off", x, y, w, p.vsyncOff); y += 20;
        p.unlimitedFps = tog("Unlimited FPS", x, y, w, p.unlimitedFps); y += 20;
        p.shadowsOff = tog("Turn entity shadows off", x, y, w, p.shadowsOff); y += 24;

        y = section("Graphics", x, y, w);
        p.particlesMin = tog("Minimal particles", x, y, w, p.particlesMin); y += 20;
        p.cloudsOff = tog("Clouds off", x, y, w, p.cloudsOff); y += 20;
        p.aoOff = tog("Smooth lighting off", x, y, w, p.aoOff); y += 20;
        p.fastLeaves = tog("Fast leaves", x, y, w, p.fastLeaves); y += 20;
        p.noImprovedTrans = tog("Improved transparency off", x, y, w, p.noImprovedTrans); y += 20;
        p.noFade = tog("No chunk fade-in", x, y, w, p.noFade); y += 20;
        p.noMenuBlur = tog("No menu background blur", x, y, w, p.noMenuBlur); y += 24;
        y += 4;

        y = section("Engine boost", x, y, w);
        Ui.text("These work right away inside the game engine - no Apply needed.", x, y, Ui.muted()); y += 14;
        p.bgFps = togD("Lower FPS in the background", "While Minecraft is not the window in front (Alt+Tab).", x, y, w, p.bgFps); y += 30;
        if (p.bgFps) { p.bgFpsLimit = sl("bgf", "Background FPS", p.bgFpsLimit + " FPS", x, y, w, p.bgFpsLimit, 5, 60); y += 28; }
        p.particleCap = togD("Particle limit", "No FPS drops from explosions, crystal spam or big farms.", x, y, w, p.particleCap); y += 30;
        if (p.particleCap) { p.particleMax = sl("pmx", "Max particles (each kind)", String.valueOf(p.particleMax), x, y, w, p.particleMax, 200, 8000); y += 28; }
        p.particleCull = togD("No far particles", "Particles far away from you are not made at all.", x, y, w, p.particleCull); y += 30;
        if (p.particleCull) { p.particleDist = sl("pds", "Particle distance", p.particleDist + " blocks", x, y, w, p.particleDist, 8, 64); y += 28; }
        p.beCull = togD("Hide far chests, signs, banners", "Block entities further away are not drawn.", x, y, w, p.beCull); y += 30;
        if (p.beCull) { p.beDist = sl("bed", "Block entity distance", p.beDist + " blocks", x, y, w, p.beDist, 16, 128); y += 28; }
        p.layerLod = togD("Simple far players and mobs", "No armour, held items or capes far away (the body stays).", x, y, w, p.layerLod); y += 30;
        if (p.layerLod) { p.layerDist = sl("lld", "Detail distance", p.layerDist + " blocks", x, y, w, p.layerDist, 16, 96); y += 28; }
        p.itemCull = togD("Hide far dropped items", "Items lying on the ground far away are not drawn.", x, y, w, p.itemCull); y += 30;
        if (p.itemCull) { p.itemDist = sl("itd", "Dropped item distance", p.itemDist + " blocks", x, y, w, p.itemDist, 8, 64); y += 28; }
        p.noAnim = tog("Freeze animated textures", x, y, w, p.noAnim); y += 20;
        p.cullEntities = tog("Hide far entities", x, y, w, p.cullEntities); y += 20;
        if (p.cullEntities) { p.cullDist = sl("cd", "Entity cull distance", p.cullDist + " blocks", x, y, w, p.cullDist, 32, 128); y += 28; }
        y += 6;
        Ui.text("For the biggest boost also install Sodium (Settings > FPS & Performance mods).", x, y, Ui.muted());
        return y + 20;
    }

    private static void preset(Config.Perf p, int rd, int sim, int ed, int blend, int mip, int weather, boolean aggressive) {
        p.renderDistance = rd; p.simDistance = sim; p.entityDistance = ed; p.biomeBlend = blend;
        p.mipmap = mip; p.weather = weather;
        p.vsyncOff = true; p.unlimitedFps = true; p.shadowsOff = true;
        p.particlesMin = true; p.cloudsOff = true; p.fastLeaves = true;
        p.noImprovedTrans = true; p.noFade = true; p.noMenuBlur = true;
        p.aoOff = aggressive;
    }

    // ================================================================ PACKS
    private void packs(int x, int y, int w, int h) {
        Ui.text("Texture Packs", x, y, Ui.text());
        Ui.textR(PackManager.packs.size() + " packs", x + w, y, Ui.muted());
        int by = y + 15;
        if (Ui.button("Rescan", x, by, 54, 16, false)) PackManager.rescan();
        if (Ui.button("Folder", x + 58, by, 50, 16, false)) {
            try { OpenUtil.open(PackManager.dir()); } catch (Exception ignored) {}
        }
        if (Ui.button("All off", x + 112, by, 54, 16, false)) PackManager.disableAll();

        int fx = x, fy = by + 21;
        List<String> chips = new ArrayList<>();
        chips.add("All"); chips.add("Active");
        for (String cat : PackManager.CATS) chips.add(cat);
        for (String chip : chips) {
            int cwid = Ui.w(chip) + 12;
            if (fx + cwid > x + w) break;
            if (Ui.button(chip, fx, fy, cwid, 14, filter.equals(chip))) filter = chip;
            fx += cwid + 3;
        }

        List<PackManager.Pack> list = new ArrayList<>();
        for (PackManager.Pack p : PackManager.packs) {
            boolean on = sel.contains(p.id());
            if (filter.equals("All") || (filter.equals("Active") && on) || filter.equals(p.cat)) list.add(p);
        }

        int ly = fy + 20, lh = y + h - ly, rowH = 26;
        maxScroll = Math.max(0, list.size() * rowH - lh);
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        Ui.clip(x, ly, w, lh);
        int rw = w - (maxScroll > 0 ? 7 : 0);
        for (int i = 0; i < list.size(); i++) {
            int ry = ly + i * rowH - scroll;
            if (ry + rowH < ly || ry > ly + lh) continue;
            PackManager.Pack p = list.get(i);
            boolean on = sel.contains(p.id());
            boolean hv = Ui.hover(x, ry, rw, rowH - 3);
            Ui.rrect(x, ry, rw, rowH - 3, Config.get().radius, hv ? Ui.mix(Ui.panel(), 0xFFFFFFFF, 0.08f) : Ui.panel());
            int tile = Ui.mix(Ui.accent(), 0xFF000000, 0.35f + (Math.abs(p.name.hashCode()) % 40) / 100f);
            Ui.rrect(x + 4, ry + 3, 17, 17, 3, tile);
            Ui.textC(p.name.isEmpty() ? "?" : p.name.substring(0, 1).toUpperCase(), x + 12, ry + 8, 0xFFFFFFFF);
            Ui.text(Ui.fit(p.name, rw - 100), x + 28, ry + 3, Ui.text());
            Ui.text(p.cat + " - " + PackManager.sizeText(p), x + 28, ry + 13, Ui.muted());
            if (Ui.toggle(x + rw - 32, ry + 5, on)) PackManager.toggle(p);
        }
        Ui.unclip();
        if (maxScroll > 0) {
            int bh = Math.max(14, lh * lh / (list.size() * rowH));
            int bt = ly + (int) ((lh - bh) * (scroll / (float) maxScroll));
            Ui.rrect(x + w - 4, bt, 3, bh, 1, Ui.alpha(Ui.accent(), 200));
        }
        if (list.isEmpty()) Ui.text("No packs in this view.", x, ly + 6, Ui.muted());
    }

    void closed() {
        Config.save();
        if (Tweaks.dirty) Tweaks.apply();
    }
}
