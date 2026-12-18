package de.xletxzx.visuals;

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
    static final int HUD = 1, FEATURES = 2, TWEAKS = 3, PERF = 4, PACKLIST = 5, BLOCK = 6, FONTS = 7, CROSS = 8, HIT = 9, NICK = 10, ITEMHL = 11, SCORE = 12, SHIELD = 13, PHYS = 14, BLUR = 15, SATU = 16, CPVP = 17, OPAC = 18, VIEWMODEL = 19, SPOTIFY = 20, KILL = 21, POP = 22, SKY = 23, HAND = 24, CHAMS = 25, SFIX = 26, SHADE = 27, FULLB = 28, NAMES = 29, DURA = 30, PARTS = 31, ARMORT = 32, GLOWT = 33, CHATK = 34, COS = 35, AURA = 36, TITLE = 37, EFFECTS = 38, SOUNDS = 39, WAYPOINTS = 40, LOOT = 41, DISC = 42, SCHAT = 43, NEA = 44, DROPS = 45, CLEANF3 = 46, DROPT = 47, GLOWH = 48, INVSEE = 49, ZOOM = 50, ICONT = 51, GAMES = 52, CHATH = 53, CHIT = 54;
    /** The order of the cards. */
    static final int[] SIDE_TABS = {
        HUD, ARMORT, WAYPOINTS, SPOTIFY, DURA, SCORE,                                   // HUD & Info
        CPVP, HAND, GLOWH, POP, CHAMS, SHIELD, SFIX, HIT, CHIT, CROSS, VIEWMODEL, OPAC, ITEMHL,      // PvP
        BLOCK, SKY, DROPS, PHYS, PARTS, SHADE, FULLB, BLUR, SATU, FONTS,                // Look & World
        COS, ICONT, AURA, NEA, NICK, NAMES, EFFECTS, SOUNDS,                                   // Player & Style
        CHATK, CHATH, SCHAT, DISC, INVSEE,                                                            // Chat & Server
        ZOOM, GAMES, FEATURES, TWEAKS, DROPT, CLEANF3};                                                            // Game
    static final String[] TABS = {"", "HUD Modules", "Features", "Tweaks", "Performance", "Pack list", "Block Highlight", "Fonts", "Crosshair", "Hit Color", "Nick", "Item Highlighter", "Scoreboard", "Shield Status", "Item Physics", "Motion Blur", "Colour Saturation", "CPvP", "Opacity Editor", "View Model", "Spotify HUD + Lyrics", "Kill Animation", "Pop Counter", "Skys", "Small Handheld Items", "Pop Chams", "Shield Fixes", "Simply No Shading", "Fullbright", "Names", "Durability Guard", "Particles", "Armor HUD", "Glow Items", "Chat Hotkeys", "Cosmetics", "Aura", "Title Screen", "Effects", "Sounds", "Waypoints", "Fancy Loot", "Disconnect Cooldown", "Second Chat", "Not Enough Animations", "Item drops", "Clean F3", "Drop Tweaks", "Glow outline", "Invsee Counter", "Zoom", "Icon", "Games", "Chat Heads", "Cleaner Hit"};
    static final String[] GLYPH = {"","#grid","#star","#sliders","#rocket","#folder","#frame","#font","#crosshair","#impact","#cool","#marker","#board","#shield","#box","#wind","#palette","#swords","#eye","#camera","#note","#skull","#minus","#cloud","#hand","#ghost","#shieldcheck","#moon","#bulb","#tag","#hammer","#sparkles","#armor","#gem","#keycap","#crown","#comet","#monitor","#bomb","#speaker","#pin","#gift","#door","#chat","#dance","#drop","#code","#lock","#atom","#folder","#camera","#star","#hammer","#smile","#swords"};
    private static final int[] GCOL = {0, 0xFF3D8BFF, 0xFFFFB02E, 0xFFFF5C5C, 0xFFFF8A3D, 0xFFB07CFF, 0xFF3DD5FF, 0xFFFF4FA3, 0xFF3DDC84, 0xFFFF5C5C, 0xFFFFB02E, 0xFF3DD5FF, 0xFFB07CFF, 0xFF3D8BFF, 0xFFFFB02E, 0xFF3DD5FF, 0xFFFF4FA3, 0xFFFF5C5C, 0xFFB07CFF, 0xFF3DDC84, 0xFF1DB954, 0xFFFF4040, 0xFFFFB02E, 0xFF3DD5FF, 0xFF3DDC84, 0xFFB07CFF, 0xFF3D8BFF, 0xFF9A9CB8, 0xFFFFC83D, 0xFF3DD5FF, 0xFFFF8A3D, 0xFFFFB02E, 0xFF3DD5FF, 0xFF3DDC84, 0xFFFFB02E, 0xFFFF4FA3, 0xFFB07CFF, 0xFFFFC84A, 0xFFB48CFF, 0xFF3DD5FF, 0xFFFF5C5C, 0xFF3DD5FF, 0xFFFF5C5C, 0xFF3DDC84, 0xFFFFB02E, 0xFFB07CFF, 0xFF7DD3FC, 0xFFFFC83D, 0xFFB07CFF, 0xFF3DDC84, 0xFF3D8BFF, 0xFFFFC83D, 0xFFFFD24A, 0xFF3DDC84, 0xFF3DD5FF};
    private static final String[] MODES = {"Text", "Border", "Background"};

    static int tab = HUD;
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
        if (home) {   // the wheel goes through the cards: down = to the right
            wheel -= syy;
            int s = (int) wheel;
            if (s != 0) { wheel -= s; hold = false; target += s; }
            return true;
        }
        int d = (int) (syy * 20);
        if (tab == HUD) {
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
        boolean cards = home && !packList;
        int cx = x0, cy = y0, cw = W, ch = H;
        if (!packList && !cards) {
            cw = Math.min(W - 16, 540); cx = x0 + (W - cw) / 2;
            pageBar(cx, y0 + 2, cw);
            cy = y0 + 28; ch = H - 32;
        }
        if (cards) {
            overview(x0, y0, W, H);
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
            int egoW = Ego.can(tab) ? egoRow(cx, py) + 10 : 0;
            if (cw - 96 - Ui.w("Share this page:") - 6 > egoW) Ui.text("Share this page:", cx + cw - 96 - Ui.w("Share this page:") - 6, py + 4, Ui.muted());
            py += 22;
            if (Tone.can(tab)) py = toneRow(cx, py, cw);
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
                case WAYPOINTS: end = waypointsTab(cx, py, cw); break;
                case COS: end = cosTab(cx, py, cw); break;
                case AURA: end = auraTab(cx, py, cw); break;
                case TITLE: end = titleTab(cx, py, cw); break;
                case ITEMHL: end = items(cx, py, cw); break;
                case SHIELD: end = shieldTab(cx, py, cw); break;
                case PHYS: end = physTab(cx, py, cw); break;
                case LOOT: end = lootTab(cx, py, cw); break;
                case DISC: end = discTab(cx, py, cw); break;
                case NEA: end = neaTab(cx, py, cw); break;
                case DROPS: end = dropsTab(cx, py, cw); break;
                case CLEANF3: end = f3Tab(cx, py, cw); break;
                case SCHAT: end = schatTab(cx, py, cw); break;
                case DROPT: end = dropTweaksTab(cx, py, cw); break;
                case INVSEE: end = invseeTab(cx, py, cw); break;
                case ZOOM: end = zoomTab(cx, py, cw); break;
                case ICONT: end = iconTab(cx, py, cw); break;
                case GAMES: end = gamesTab(cx, py, cw); break;
                case CHATH: end = chatHeadsTab(cx, py, cw); break;
                case CHIT: end = cleanerHitTab(cx, py, cw); break;
                case GLOWH: end = glowHandsTab(cx, py, cw); break;
                case BLUR: end = blurTab(cx, py, cw); break;
                case SATU: end = satTab(cx, py, cw); break;
                case CPVP: end = cpvpTab(cx, py, cw); break;
                case OPAC: end = opacTab(cx, py, cw); break;
                case VIEWMODEL: end = viewModelTab(cx, py, cw); break;
                case SPOTIFY: end = spotifyTab(cx, py, cw); break;
                case KILL: KillFx.fx().sub = 0; tab = EFFECTS; end = effectsTab(cx, py, cw); break;
                case EFFECTS: end = effectsTab(cx, py, cw); break;
                case SOUNDS: end = soundsTab(cx, py, cw); break;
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
            scroll = Ui.vbar("ex" + tab, cx + cw + 1, cy, ch, scroll, maxScroll);
        }

        if (Ui.released) Config.save();
        if (System.currentTimeMillis() < toastUntil) {
            Ui.toastBox(toast, x0 + W / 2, y0 + H - 18, c.radius, 0xFFFFD27A);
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
        pScroll = Ui.vbar("perf", x + w + 1, y, h, pScroll, pMax);
        if (System.currentTimeMillis() < toastUntil) {
            Ui.toastBox(toast, x + w / 2, y + h - 18, 2, 0xFFFFD27A);
        }
        if (after != null) { Runnable r = after; after = null; r.run(); }
    }

    void scrollPerf(double amount) { pScroll = Math.max(0, Math.min(pMax, pScroll - (int) (amount * 20))); }

    private void setTab(int t) { if (t == GLOWT) { t = DROPS; dropSub = 0; } else if (t == LOOT) { t = DROPS; dropSub = 1; } tab = t; scroll = 0; scrollL = 0; scrollR = 0; rebinding = 0; home = false; seeNew(t); }

    /**
     * Pages with a "NEW" mark in the list: page -> tag. The mark goes away once the page is opened (remembered in
     * Config.seenNew). For a page that gets something new later, give it a NEW tag (e.g. "nea2") and it shows again.
     */
    static final java.util.Map<Integer, String> NEW_TAG = newTags(
        AURA, "ego1", ICONT, "new1", GAMES, "new1", CHATH, "new1", ZOOM, "new1", DROPT, "lock1", CHIT, "new1", GLOWH, "items1", INVSEE, "new1", EFFECTS, "snd1", POP, "set1", CROSS, "set1", ITEMHL, "set1", PHYS, "set1");

    private static java.util.Map<Integer, String> newTags(Object... kv) {
        java.util.Map<Integer, String> m = new java.util.HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) m.put((Integer) kv[i], (String) kv[i + 1]);
        return m;
    }

    static boolean isNew(int t) {
        String tag = NEW_TAG.get(t);
        return tag != null && NewMarks.isNew(t + ":" + tag);
    }

    static void seeNew(int t) {
        String tag = NEW_TAG.get(t);
        if (tag != null && Config.get().seenNew.add(t + ":" + tag)) Config.save();
    }

    /** Yellow "!", right-aligned at rx. Returns its width. */
    static int newPill(int rx, int y) {
        NewMarks.draw(Ui.g, rx - 9, y + 1);
        return 8;
    }

    // ================================================================ cards
    static int viewTop, viewBot;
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
        if (ctxId.startsWith("sc")) { String s = scGet(ctxId); if (s != null) return s; }
        if (ctxId.equals("wpnew")) return wpNew;
        if (ctxId.startsWith("wpk")) {
            try { Waypoints.Wp p = Waypoints.cfg().list.get(Integer.parseInt(ctxId.substring(3))); return p.x + " " + p.y + " " + p.z; } catch (Exception e) { return ""; }
        }
        if (ctxId.startsWith("wpn")) {
            try { return Waypoints.cfg().list.get(Integer.parseInt(ctxId.substring(3))).name; } catch (Exception e) { return ""; }
        }
        return ctxText0();
    }

    private static String ctxText0() { return "nick".equals(ctxId) ? Config.get().nick.name : "sbtitle".equals(ctxId) ? Config.get().sb.sbTitle : "ttitle".equals(ctxId) ? XTitleScreen.cfg().text : "sbip".equals(ctxId) ? Config.get().sb.sbIp :"preset".equals(ctxId) ? PresetsPanel.name : "pcode".equals(ctxId) ? PresetsPanel.code : itemQ; }

    static void setCtx(String t) {
        if (ctxId.startsWith("chk")) {
            try { Config.get().chatKeys.list.get(Integer.parseInt(ctxId.substring(3))).text = t == null ? "" : t; } catch (Exception ignored) {}
        }
        else if (ctxId.startsWith("scn") || ctxId.startsWith("scr") || ctxId.startsWith("scs")) scSet(ctxId, t == null ? "" : t);
        else if (ctxId.equals("wpnew")) wpNew = t == null ? "" : t;
        else if (ctxId.startsWith("wpk")) {   // own coordinates of a waypoint: used as soon as X Y Z are complete
            try {
                int[] c = parseCoords(t);
                if (c != null) { Waypoints.Wp p = Waypoints.cfg().list.get(Integer.parseInt(ctxId.substring(3))); p.x = c[0]; p.y = c[1]; p.z = c[2]; Waypoints.save(); }
            } catch (Exception ignored) {}
        }
        else if (ctxId.startsWith("wpn")) {
            try { Waypoints.cfg().list.get(Integer.parseInt(ctxId.substring(3))).name = t == null ? "" : (t.length() > 40 ? t.substring(0, 40) : t); } catch (Exception ignored) {}
        }
        else if ("nick".equals(ctxId)) Config.get().nick.name = t == null ? "" : t;
        else if ("sbtitle".equals(ctxId)) Config.get().sb.sbTitle = t == null ? "" : t;
        else if ("ttitle".equals(ctxId)) XTitleScreen.cfg().text = t == null ? "" : t;
        else if ("sbip".equals(ctxId)) Config.get().sb.sbIp = t == null ? "" : t;
        else if ("preset".equals(ctxId)) PresetsPanel.name = t == null ? "" : t;
        else if ("pcode".equals(ctxId)) PresetsPanel.code = t == null ? "" : t;
        else if ("items".equals(ctxId) || "glow".equals(ctxId) || "isize".equals(ctxId) || "iopac".equals(ctxId) || "dur".equals(ctxId) || "parts".equals(ctxId) || "neaq".equals(ctxId) || "dropt".equals(ctxId) || "glowh".equals(ctxId) || "invsee".equals(ctxId)) itemQ = t == null ? "" : t;
    }

    // ---- start of the Extras: all pages as cards in one row in the middle, left / right through them, a click opens one
    static boolean home = true;
    private float pos;              // which card is in the middle right now (glides to target; no start and no end)
    private int target;
    private long homeAt;
    private boolean hold, dragged;  // the row is being pulled with the mouse
    private float holdX, holdPos;
    private double wheel;
    private boolean waitUp;

    private static int sideIndex(int t) {
        for (int k = 0; k < SIDE_TABS.length; k++) if (SIDE_TABS[k] == t) return k;
        return -1;
    }

    /** Back to the cards, with the page that was open in the middle. */
    void goHome() {
        int k = sideIndex(tab);
        if (k >= 0) { target = k; pos = k; }
        home = true; hold = false; waitUp = true; homeAt = 0; rebinding = 0;
    }

    /** Arrow keys and Enter on the cards. */
    boolean key(int key) {
        if (!home) return false;
        if (key == GLFW.GLFW_KEY_LEFT) { hold = false; target--; return true; }
        if (key == GLFW.GLFW_KEY_RIGHT) { hold = false; target++; return true; }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { setTab(SIDE_TABS[Math.floorMod(target, SIDE_TABS.length)]); return true; }
        return false;
    }

    private void overview(int x0, int y0, int W, int H) {
        Config c = Config.get();
        int n = SIDE_TABS.length, mid = x0 + W / 2;
        long now = System.nanoTime();
        float dt = homeAt == 0 ? 0.016f : Math.max(0.001f, Math.min(0.1f, (now - homeAt) / 1.0e9f));
        homeAt = now;
        int top = y0 + 8, bot = y0 + H - 18, cy = (top + bot) / 2;
        int bh = Math.max(64, Math.min(150, bot - top - 8)), bw = Math.round(bh * 0.86f);   // card in the middle
        int sh = Math.round(bh * 0.8f), sw = Math.round(bw * 0.8f), step = sw + 8;           // the cards next to it

        if (waitUp) { Ui.pressed = false; if (!Ui.down) waitUp = false; }   // the click that brought us here does not open a card
        if (arrow(true, x0 + 2, cy - 11)) target--;
        if (arrow(false, x0 + W - 24, cy - 11)) target++;

        // pull the row with the mouse; a short click opens the card
        boolean inside = Ui.hover(x0 + 28, cy - bh / 2, W - 56, bh);
        if (Ui.pressed && inside) { Ui.pressed = false; hold = true; dragged = false; holdX = Ui.mx; holdPos = pos; }
        if (hold && Ui.down) {
            if (Math.abs(Ui.mx - holdX) > 4) dragged = true;
            if (dragged) { pos = holdPos - (Ui.mx - holdX) / step; target = Math.round(pos); }
        }
        boolean pull = hold && Ui.down && dragged, click = hold && !Ui.down && !dragged;
        if (!Ui.down) hold = false;
        if (!pull) {
            pos += (target - pos) * Math.min(1f, dt * 11f);
            if (Math.abs(target - pos) < 0.004f) pos = target;
        }
        if (pos == target && !pull) { target = Math.floorMod(target, n); pos = target; }   // keep the numbers small

        int hudOn = 0;
        for (String k : HudRenderer.KEYS) if (inHudList(k) && c.hud.get(k).on) hudOn++;
        int r = Math.min((n - 2) / 2, W / 2 / step + 1), open = 0;
        for (int k = (int) Math.floor(pos) - r; k <= (int) Math.floor(pos) + r + 1; k++) {
            float rel = k - pos, t = Math.max(0f, 1f - Math.abs(rel));   // t: 1 = in the middle, 0 = next to it or further
            float mx = rel * step + Math.signum(rel) * Math.min(1f, Math.abs(rel)) * (bw - sw) / 2f;
            float f = Math.max(0f, Math.min(1f, (W / 2f - 26 - Math.abs(mx) - sw * 0.35f) / (sw * 0.5f)));   // fades out before the arrows
            if (f < 0.05f) continue;
            int i = SIDE_TABS[Math.floorMod(k, n)];
            int w = Math.round(sw + (bw - sw) * t), h = Math.round(sh + (bh - sh) * t);
            float fx = mid + mx - w / 2f;
            int ix = pos == target ? Math.round(fx) : (int) Math.floor(fx);
            boolean hv = !pull && inside && Ui.hover(ix, cy - h / 2, w, h);
            Ui.g.pose().pushMatrix();
            Ui.g.pose().translate(pos == target ? 0f : fx - ix, 0f);
            extraCard(i, ix, cy - h / 2, w, h, t, f, hv, sw, bw, count(i, hudOn));
            Ui.g.pose().popMatrix();
            if (click && hv) open = i;
        }
        Ui.textC((Math.floorMod(Math.round(pos), n) + 1) + " / " + n, mid, y0 + H - 12, Ui.muted());
        if (open != 0) setTab(open);
    }

    /** Round arrow button at the left / right end of the cards. */
    private boolean arrow(boolean left, int x, int y) {
        boolean hv = Ui.hover(x - 2, y - 14, 26, 50);
        float a = Ui.anim(Ui.key("exarrow", left ? 0 : 1, 0), hv ? 1f : 0f, 14f);
        XTitleScreen.round(Ui.g, x, y, 22, 22, 11, Ui.alpha(0xFFFFFFFF, (int) (14 + 26 * a)), false);
        Emoji.draw(Ui.g, left ? "i_left" : "i_right", x + 6 + (left ? -a : a), y + 6, 10, Ui.mix(0xFFB8BACB, 0xFFFFFFFF, a));
        if (hv && Ui.pressed) { Ui.pressed = false; hold = false; return true; }
        return false;
    }

    /** One page as a card: big icon, name, in the corner a dot (bright = on) or how many are on. t = 1: in the middle, f = how visible. */
    private void extraCard(int i, int x, int y, int w, int h, float t, float f, boolean hv, int sw, int bw, String count) {
        float a = Ui.anim(Ui.key("excard", i, 0), hv ? 1f : 0f, 14f);
        int s2 = Ui.surface2();
        int fill = Ui.mix(Ui.mix(0xFF000000 | s2, Ui.accent(), 0.10f * t), 0xFFFFFFFF, 0.03f * t + 0.06f * a);
        XTitleScreen.round(Ui.g, x, y, w, h, Ui.corner(9), Ui.alpha(fill, (int) ((s2 >>> 24) * f)), false);
        if (t > 0.02f) XTitleScreen.round(Ui.g, x, y, w, h, Ui.corner(9), Ui.alpha(Ui.accent(), (int) (130 * t * f)), true);

        // name: one size for all cards, a long one gets two lines
        String name = Tr.t(sideName(i)), second = null;
        int max = sw - 12;
        if (Ui.w(name) > max) {
            int cut = name.lastIndexOf(' ');
            while (cut > 0 && Ui.w(name.substring(0, cut)) > max) cut = name.lastIndexOf(' ', cut - 1);
            if (cut > 0) { second = Ui.fit(name.substring(cut + 1), max); name = name.substring(0, cut); }
            else name = Ui.fit(name, max);
        }
        int big = Math.round(bw * 0.40f), small = Math.round(bw * 0.31f);
        float size = small + (big - small) * t;
        int textH = second == null ? 8 : 18;
        float iy = y + (h - size - 9 - textH) / 2f;
        int cx = x + w / 2, white = Ui.alpha(0xFFFFFFFF, (int) (255 * f));
        String glyph = GLYPH[i].substring(1);
        if (t <= 0f || t >= 1f) Emoji.draw(Ui.g, glyph, x + (w - size) / 2f, iy, size, white);
        else {   // on the way: the big picture made smaller, so not every size in between has to be made
            Ui.g.pose().pushMatrix();
            Ui.g.pose().translate(x + (w - size) / 2f, iy);
            Ui.g.pose().scale(size / big, size / big);
            Emoji.draw(Ui.g, glyph, 0, 0, big, white);
            Ui.g.pose().popMatrix();
        }
        int ty = Math.round(iy + size) + 9;
        int tc = Ui.alpha(Ui.mix(0xFFC8CAD8, 0xFFFFFFFF, Math.max(t, a)), Math.max(8, (int) (255 * f)));
        int sl = Math.round(Math.min(6, de.xletxzx.visuals.menu.Config.get().slide) * a);   // the name slides a little under the mouse
        Ui.textC(name, cx + sl, ty, tc);
        if (second != null) Ui.textC(second, cx + sl, ty + 10, tc);

        int right = x + w - 8;
        if (isNew(i)) { if (f > 0.5f) newPill(right + 2, y + 6); }
        else if (count.equals("on") || count.equals("off")) XTitleScreen.round(Ui.g, right - 5, y + 8, 5, 5, 3, count.equals("on") ? Ui.alpha(Ui.accent(), (int) (255 * f)) : Ui.alpha(0xFFFFFFFF, (int) (44 * f)), false);
        else if (!count.isEmpty()) Ui.textR(count, right, y + 7, Ui.alpha(0xFF8F91A8, Math.max(8, (int) (255 * f))));
    }

    /** Thin line above an open page: back to the cards on the left, the page before / after it on the right. */
    private void pageBar(int x, int y, int w) {
        if (Ui.button("< Extras", x, y, 70, 16, false)) { goHome(); return; }
        int k = sideIndex(tab), n = SIDE_TABS.length;
        if (k < 0) return;
        String at = (k + 1) + " / " + n;
        int tw = Ui.w("00 / 00");
        if (Ui.button(">", x + w - 18, y, 18, 16, false)) setTab(SIDE_TABS[(k + 1) % n]);
        Ui.textC(at, x + w - 18 - 6 - tw / 2, y + 4, Ui.muted());
        if (Ui.button("<", x + w - 18 - 12 - tw - 18, y, 18, 16, false)) setTab(SIDE_TABS[(k + n - 1) % n]);
    }

    /** Text on the right of a page in the list: on / off or how many are on. */
    private String count(int i, int hudOn) {
        return i == ZOOM ? (Config.get().zm.on ? "on" : "off") : i == HUD ? hudOn + "/" + listedHud()
                : i == FEATURES ? featuresOn() + "/2" : i == KILL ? (Config.get().kill.on ? "on" : "off") : i == SOUNDS ? (Sounds.cfg().on ? (Sounds.cfg().hit.values().stream().filter(v -> v != null && !v.isEmpty()).count() + Sounds.cfg().ev.values().stream().filter(v -> v != null && !v.isEmpty()).count()) + " set" : "off") : i == EFFECTS ? ((Config.get().kill.on ? 1 : 0) + (KillFx.fx().mace.on ? 1 : 0) + (KillFx.fx().pop.on ? 1 : 0)) + "/3" : i == POP ? (Config.get().cpvp.popCounter ? "on" : "off") : i == SKY ? String.valueOf(Skys.found.size()) : i == SPOTIFY ? ((Config.get().hud.get("spotify").on ? 1 : 0) + (Config.get().hud.get("lyrics").on ? 1 : 0)) + "/2" : i == TWEAKS ? tweaksOn() + "/5" : i == BLOCK ? blockOn() + "/4" : i == CROSS ? (Config.get().cross.on ? "on" : "off") : i == HIT ? (Config.get().hit.on ? "on" : "off") : i == NICK ? (Config.get().nick.on ? "on" : "off") : i == NAMES ? (Config.get().names.own ? "on" : "off") : i == SCORE ? (Config.get().sb.replace ? "on" : "off") : i == DURA ? (Config.get().dur.on ? "on" : "off") : i == ARMORT ? (Config.get().hud.get("armor").on ? "on" : "off") : i == CHATK ? Config.get().chatKeys.list.size() + "/10" : i == WAYPOINTS ? (Waypoints.cfg().on ? String.valueOf(Waypoints.cfg().list.size()) : "off") : i == COS ? cosOn() : i == AURA ? (Config.get().trail.on ? "on" : "off") : i == TITLE ? (Config.get().cleanTitle ? "on" : "off") :i == GLOWT ? (Config.get().hud.get("glow").on ? "on" : "off") :i == PARTS ? String.valueOf(partsOff()) :i == ITEMHL ? (Config.get().ihl.on ? "on" : "off") : i == SHIELD ? (Config.get().shield.on ? "on" : "off") : i == PHYS ? (Config.get().phys.on ? "on" : "off") : i == LOOT ? (Config.get().loot.on ? "on" : "off") : i == DISC ? (Config.get().dc.on ? "on" : "off") : i == NEA ? (Config.get().nea.on ? "on" : "off") : i == GLOWH ? (Config.get().glowH.on ? "on" : "off") : i == INVSEE ? (Config.get().invsee.on ? String.valueOf(Config.get().invsee.items.size()) : "off") : i == DROPT ? (Config.get().dropT.on ? String.valueOf(Config.get().dropT.items.size()) : "off") : i == CLEANF3 ? (Config.get().f3.on ? "on" : "off") : i == DROPS ? ((Config.get().hud.get("glow").on ? 1 : 0) + (Config.get().loot.on ? 1 : 0)) + "/2" : i == SCHAT ? (Config.get().schat.on ? String.valueOf(Config.get().schat.wins.size()) : "off") : i == BLUR ? (Config.get().post.blurOn ? "on" : "off") : i == SATU ? (Config.get().post.satOn ? "on" : "off") : i == CPVP ? cpvpOn() + "/7" : i == CHAMS ? (Config.get().cpvp.popChams ? "on" : "off") : i == SFIX ? (Config.get().shieldFix.on ? "on" : "off") : i == SHADE ? (Config.get().light.noShade ? "on" : "off") : i == FULLB ? (Config.get().light.fullbright ? "on" : "off") : i == HAND ? handOn() + "/6" : i == OPAC ? (Config.get().opac.any() ? "on" : "off") : i == VIEWMODEL ? (Config.get().vm.on ? "on" : "off") : i == ICONT ? (Config.get().icon == 1 ? "hat" : "star") : i == GAMES ? (Auction.state == Auction.State.RUNNING ? "live" : "") : i == CHATH ? ((Config.get().chatHeads.star ? 1 : 0) + (Config.get().chatHeads.ownHead ? 1 : 0)) + "/2" : i == CHIT ? (Config.get().chit.on ? "on" : "off") : "";
    }

/** Everything that is switched on right now: "name TAB page TAB HUD key" (for the modules list in the menu). */
String[] active() {
    List<String> out = new ArrayList<>();
    Config c = Config.get();
    for (int k = 0; k < HudRenderer.KEYS.length; k++) {
        String key = HudRenderer.KEYS[k];
        if (!c.hud.get(key).on) continue;
        int page = key.equals("armor") ? ARMORT : key.equals("spotify") || key.equals("lyrics") ? SPOTIFY : key.equals("glow") ? DROPS : HUD;
        out.add(HudRenderer.LABELS[k] + "\t" + page + "\t" + key);
    }
    for (int i : SIDE_TABS) {
        boolean on;
        switch (i) {
            case HUD: case ARMORT: case SPOTIFY: case SKY: case PARTS: case FONTS: case PERF: case TITLE: on = false; break;   // shown above or not a module
            case BLOCK: on = c.hl.renderOn && blockOn() > 0; break;
            case WAYPOINTS: on = Waypoints.cfg().on; break;
            case SCHAT: on = c.schat.on; break;
            case DROPS: on = c.loot.on; break;
            default: {
                String n = count(i, 0);
                on = n.equals("on") || !n.isEmpty() && n.charAt(0) >= '1' && n.charAt(0) <= '9';
            }
        }
        if (on) out.add((i == DROPS ? TABS[LOOT] : TABS[i]) + "\t" + i + "\t");
    }
    return out.toArray(new String[0]);
}

/** Opens one page (and selects a HUD module on it). */
void open(int page, String hudKey) {
    setTab(page);
    if (page == HUD && hudKey != null && !hudKey.isEmpty()) hudSel = hudKey;
}

// ---- opened from the search: the page scrolls to the option and it lights up for a moment
private static String findOpt = "";
private static boolean findJump;
private static long findUntil;

void find(String option) {
    findOpt = option == null ? "" : option;
    findJump = !findOpt.isEmpty();
    findUntil = System.currentTimeMillis() + 2600;
}

/** Called for every option that is drawn. */
private void mark(String label, int x, int y, int w, int h) {
    if (findOpt.isEmpty() || !label.trim().startsWith(findOpt)) return;
    long left = findUntil - System.currentTimeMillis();
    if (left <= 0) { findOpt = ""; return; }
    if (findJump) { findJump = false; scroll = Math.max(0, scroll + y - viewTop - 40); return; }
    Ui.rrect(x - 4, y - 3, w + 6, h, 4, Ui.alpha(Ui.accent(), (int) (90 * Math.min(1f, left / 900f))));
}

private int featuresOn() {
        Config.Fx f = Config.get().fx;
        return (f.noSprintFov ? 1 : 0) + (f.noBob ? 1 : 0);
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

    static net.minecraft.world.item.ItemStack iconStack(String id) {
        return ICON.computeIfAbsent(id, k -> {
            net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(k));
            return it == null ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(it);
        });
    }

    /** A picture, size points wide: own emoji ("#name") or Minecraft item. */
    private static void pic(String id, float x, float y, float size) {
        if (id.startsWith("#")) { Emoji.draw(Ui.g, id.substring(1), x, y, size); return; }
        net.minecraft.world.item.ItemStack st = iconStack(id);
        if (st.isEmpty()) return;
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(x, y);
        Ui.g.pose().scale(size / 16f, size / 16f);
        Ui.g.renderItem(st, 0, 0);
        Ui.g.pose().popMatrix();
    }

    /** Icon tile: own emoji ("#name") or a real item picture ("@item_id") on a dark rounded square; falls back to a glyph. */
    private void badge(String glyph, int col, int x, int y) {
        if (glyph.startsWith("#")) { Emoji.draw(Ui.g, glyph.substring(1), x - 1, y - 1, 18); return; }   // own emoji, no tile behind it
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

    /** Short names for the cards, so every name has the same size (the page itself shows the whole name). */
    private static String sideName(int i) {
        return switch (i) {
            case SPOTIFY -> "Spotify";
            case HAND -> "Small Items";
            case NEA -> "Animations";
            case DISC -> "Disconnect";
            case SHADE -> "No Shading";
            case SATU -> "Saturation";
            default -> TABS[i];
        };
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
     * Options > Controls > Key Binds (category "XLetxzX Visual´s").
     */
    private void keyButton(int which, int x, int y, int w) {
        String name = which == 2 ? Bridge.zoom2KeyName : Bridge.zoomKeyName;
        if (name == null || name.isEmpty()) name = which == 2 ? "?" : keyName(Config.get().fx.zoomKey);
        if (Ui.button(name + "  - change", x, y, w, 16, false)) {
            Minecraft mc = Minecraft.getInstance();
            net.minecraft.client.gui.screens.Screen back = de.xletxzx.visuals.V.screen(mc);
            mc.execute(() -> de.xletxzx.visuals.V.setScreen(mc, new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(back, mc.options)));
        }
    }

    private static final java.util.Map<String, Object[]> EMOJI = new java.util.LinkedHashMap<>();
    static {
        Object[][] m = {
            {"fullbright", "#bulb", 0xFFFFC83D}, {"visual", "#eye", 0xFF3DD5FF}, {"zoom", "#camera", 0xFF3D8BFF},
            {"kill", "#skull", 0xFFFF5C5C}, {"sound", "#speaker", 0xFFB07CFF}, {"spotify", "#note", 0xFF3DDC84},
            {"low fire", "#fire", 0xFFFF8A3D}, {"low shield", "#shield", 0xFF3D8BFF}, {"low totem", "@totem_of_undying", 0xFFFFC83D},
            {"hide armor", "#armor", 0xFF9A9CB8}, {"pumpkin", "@carved_pumpkin", 0xFFFF8A3D}, {"vignette", "#moon", 0xFF9A9CB8},
            {"nausea", "#portal", 0xFF3DDC84}, {"bobbing", "#dance", 0xFF3DD5FF}, {"fov", "#eye", 0xFFFF8A3D},
            {"enabled", "#check", 0xFF3DDC84}, {"gradient", "#palette", 0xFFB07CFF},
            {"rainbow", "#rainbow", 0xFFFF4FA3}, {"color", "#palette", 0xFFFF4FA3}, {"miscellaneous", "#sliders", 0xFF9A9CB8},
            {"pulse", "#heart", 0xFFFF5C5C}, {"vanilla", "@grass_block", 0xFF9A9CB8}, {"extras", "#star", 0xFFFFC83D},
            {"tweaks", "#sliders", 0xFFFF5C5C}, {"lyrics", "#scroll", 0xFF3DDC84}, {"hud", "#grid", 0xFF3D8BFF},
            {"outline", "#frame", 0xFFB07CFF}, {"center dot", "#crosshair", 0xFFFFFFFF}, {"shape", "#star", 0xFF3DDC84},
            {"theme", "#image", 0xFFFF4FA3}, {"custom", "#brush", 0xFFFF4FA3}, {"look", "#brush", 0xFF3DD5FF},
            {"label", "#tag", 0xFF3D8BFF}, {"bold", "#font", 0xFFFFC83D}, {"font", "#font", 0xFFFFC83D}, {"background", "#image", 0xFF9A9CB8}, {"shadow", "#moon", 0xFF9A9CB8},
            {"border", "#frame", 0xFFB07CFF}, {"progress", "#timer", 0xFF3DDC84}, {"size", "#ruler", 0xFF3D8BFF},
            {"opacity", "#eye", 0xFFB07CFF}, {"position", "#arrows", 0xFF3DD5FF}, {"reset", "#reset", 0xFFFF5C5C},
            {"line width", "#ruler", 0xFF3D8BFF}, {"speed", "#bolt", 0xFFFF8A3D}, {"distance", "#ruler", 0xFF3D8BFF},
            {"key", "#key", 0xFF3D8BFF}, {"effect", "#sparkles", 0xFFFF4FA3}, {"corner", "#frame", 0xFF9A9CB8},
            {"snow", "#snow", 0xFF3DD5FF}, {"gap", "#arrows", 0xFF3D8BFF}, {"thick", "#ruler", 0xFF3D8BFF}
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

    /** "Hide in first person" at the top of a page: text and switch. Returns its width. */
    private int egoRow(int x, int y) {
        int tw = Ui.w(Ego.LABEL), w = tw + 34;
        mark(Ego.LABEL, x, y, w, 18);
        boolean hv = Ui.hover(x - 2, y - 1, w + 2, 18), on = Ego.on(tab);
        Ui.text(Ego.LABEL, x, y + 4, hv || on ? 0xFFFFFFFF : 0xFFC8CAD8);
        boolean fresh = NewMarks.option(tab, Ego.LABEL);
        NewMarks.option(tab, Ego.LABEL, x + tw + 1, y + 4, hv);
        boolean click = Ui.toggle(x + tw + (fresh ? 12 : 8), y + 2, on);
        if (!click && hv && Ui.pressed) { Ui.pressed = false; click = true; }
        if (click) Ego.set(tab, !on);
        return w + 4;
    }

    /** Saturation, brightness and (if it has one) opacity of everything this extra draws. Returns the y below. */
    private int toneRow(int x, int y, int w) {
        int n = Tone.count(tab), gap = 14, sw = (w - 24 - gap * (n - 1)) / n;
        for (int i = 0; i < n; i++) {
            int sx = x + i * (sw + gap), v = Tone.get(tab, i);
            mark(Tone.NAMES[i], sx, y, sw, 24);
            int now = Ui.slider("tone" + i, Tone.NAMES[i], v + " %", sx, y + 1, sw, v, Tone.MIN[i], Tone.MAX[i]);
            if (Math.abs(now - 100) < 4 && Tone.MAX[i] > 100) now = 100;   // catches at "normal"
            if (now != v) { Tone.set(tab, i, now); NewMarks.see("tone1"); }
            if (i == 0 && NewMarks.isNew("tone1")) NewMarks.draw(Ui.g, sx + Ui.w(Tone.NAMES[0]) + 2, y + 1);
        }
        if (Tone.of(tab) != null && Ui.button("Reset", x + w - 18, y + 6, 18, 16, false)) Tone.clear(tab);
        return y + 32;
    }

    /** Collapsible header row. Returns true while the group is open. */
    private boolean fold(String id, String label, int x, int y, int w, int swatch) {
        boolean open = OPEN.contains(id);
        boolean hov = Ui.hover(x, y, w, 16);
        Ui.rrect(x, y, w, 16, 3, hov ? Ui.surface2() : Ui.surface());
        String lt = label.stripLeading();
        int ind = (label.length() - lt.length()) * 2;   // labels starting with spaces stay indented
        Ui.chevron(x + 6 + ind, y + (open ? 6 : 4), open, hov ? 0xFFFFFFFF : Ui.muted());
        Ui.text(lt, x + 16 + ind, y + 4, Ui.text());
        if (swatch != 0) {
            Ui.rrect(x + w - 26, y + 3, 20, 10, 2, 0xFF000000 | swatch);
        }
        if (hov && Ui.pressed) { Ui.pressed = false; if (open) OPEN.remove(id); else OPEN.add(id); }
        return open;
    }

    private int section(String s, int x, int y, int w) {
        y += 6;   // a little air above every group, so the pages read cleaner
        String own = Emoji.forSection(s);
        int o = own != null ? 22 : emoji(s, x, y + 3);
        if (own != null) Emoji.draw(Ui.g, own, x, y - 1, 16);
        // calm section title: small accent dot, label, a line that fades out
        int ty = y + (o > 0 ? 3 : 0);
        boolean dot = o == 0;
        if (dot) { Ui.rrect(x, ty + 2, 4, 4, 2, Ui.accent()); o = 8; }
        Ui.text(Tr.t(s).toUpperCase(), x + o, ty, Ui.alpha(Ui.mix(Ui.muted(), Ui.accent(), 0.25f), 240));
        int tw = o + Ui.w(Tr.t(s).toUpperCase());
        int lx = x + tw + 8, lw = Math.max(0, w - tw - 8);
        for (int k = 0; k < lw; k += 4) Ui.fill(lx + k, y + (dot ? 4 : 7), Math.min(4, lw - k), 1, Ui.alpha(Ui.accent(), Math.max(0, 70 - 70 * k / Math.max(1, lw))));
        o = dot ? 0 : o;
        return y + (o > 0 ? 22 : 16);
    }

    private int sl(String id, String label, String vt, int x, int y, int w, int v, int min, int max) {
        mark(label, x, y, w, 26);
        int o = emoji(label.trim(), x, y - 1);
        NewMarks.option(tab, label, x + o + Ui.w(label) + 2, y, Ui.hover(x - 4, y - 3, w + 8, 24));
        return Ui.slider(id, label, vt, x + o, y, w - o, v, min, max);
    }

    private void rowLabel(String label, int x, int y) {
        int o = emoji(label, x, y + 1);
        Ui.text(label, x + o, y + 4, Ui.text());
    }

    private boolean tog(String label, int x, int y, int w, boolean v) {
        mark(label, x, y, w, 18);
        // the whole row lights up softly and can be clicked
        boolean rowHv = Ui.hover(x - 4, y - 3, w + 6, 18);
        float rh = Ui.anim(Ui.key("tgrow" + label, x, y), rowHv ? 1f : 0f, 16f);
        if (rh > 0.01f) Ui.rrect(x - 4, y - 3, w + 6, 18, 4, Ui.alpha(0xFFFFFFFF, (int) (12 * rh)));
        int o = emoji(label.trim(), x, y + 1);
        Ui.text(label, x + o + Math.round(de.xletxzx.visuals.menu.Config.get().slide * rh), y + 3, Ui.text());
        NewMarks.option(tab, label, x + o + Math.round(de.xletxzx.visuals.menu.Config.get().slide * rh) + Ui.w(label) + 2, y + 3, rowHv);
        if (Ui.toggle(x + w - 26, y, v)) return !v;
        if (rowHv && Ui.pressed) { Ui.pressed = false; return !v; }
        return v;
    }

    private void card(int x, int y, int w, String label, String value) {
        Ui.rrect(x, y, w, 50, Config.get().radius, Ui.panel());
        Ui.rrect(x, y + 6, 2, 38, 1, Ui.accent());
        Ui.text(label, x + 10, y + 9, Ui.muted());
        Ui.text(value, x + 10, y + 26, Ui.text());
    }

    static String keyName(int code) {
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
    static final String[] HUD_GLYPH = {"#gauge","#wifi","#server","#map","#compass","#bolt","#mouse","#clock","#timer","#memory","#chip","#gpu","#bulb","#globe","#heart","#food","#xp","#calendar","#potion","#combo","#sword","#hammer","#armor","@totem_of_undying","@end_crystal","@golden_apple","@ender_pearl","@splash_potion","#bow","#bag","#keycap","#note","#scroll","#gem"};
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
        int egoW = Ui.w(Ego.LABEL) + 40;
        egoRow(x + w - egoW + 4, by);
        if (Ui.button("HUD Editor", x, by, w - egoW - 6, 16, true)) after = () -> de.xletxzx.visuals.V.setScreen(minecraft, new HudEditorScreen(de.xletxzx.visuals.V.screen(minecraft)));

        int top = toneRow(x, by + 22, w), lh = y + h - top;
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
        scrollL = Ui.vbar("hudl", x + lw + 1, top, lh, scrollL, maxL);

        // right: settings of the selected module (own scroll)
        Ui.card(rx - 5, top - 3, rw + 10, lh + 6, false, false);
        Ui.clip(rx - 5, top - 3, rw + 10, lh + 6);
        viewTop = top - 3; viewBot = top + lh + 3;
        int end = hudSettings(rx, top - scrollR, rw);
        Ui.unclip();
        maxR = Math.max(0, end + scrollR - (top + lh));
        scrollR = Math.max(0, Math.min(maxR, scrollR));
        scrollR = Ui.vbar("hudr", rx + rw + 2, top, lh, scrollR, maxR);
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
        y += 22;

        y = section("Menus", x, y, w);
        c.slideButtons = togD("Slide buttons everywhere", "Every button slides when the mouse goes over it. Off = nothing slides (start screen always stays).", x, y, w, c.slideButtons); y += 30;
        c.invIcon = togD("Your head in inventory and pause menu", "Left of the inventory, creative inventory and the first pause button - one click opens the mod.", x, y, w, c.invIcon); y += 34;

        return y;
    }

    // ================================================================ ZOOM
    private static String tenths(int v, String unit) { return String.format(java.util.Locale.ROOT, "%.1f", v / 10f) + unit; }
    private static String secs(int v) { return v <= 0 ? Tr.t("at once") : tenths(v, " s"); }

    private int zoomTab(int x, int y, int w) {
        Config.Zm c = Config.get().zm;
        y = header("#camera", "Zoom", "Hold the key and look closer - the mouse wheel zooms further in and out", x, y, w);
        c.on = tog("Zoom", x, y, w, c.on); y += 22;
        rowLabel("Zoom key", x, y); keyButton(1, x + w - 110, y, 110); y += 22;
        c.toggle = togD("Press once instead of holding", "One press zooms in, the next one zooms out.", x, y, w, c.toggle); y += 32;

        y = section("Zoom", x, y, w);
        c.amount = sl("zma", "Zoom amount", tenths(c.amount, "x"), x, y, w, c.amount, 11, 200); y += 28;
        c.inTime = sl("zmi", "Zoom in time", secs(c.inTime), x, y, w, c.inTime, 0, 50); y += 28;
        c.outTime = sl("zmo", "Zoom out time", secs(c.outTime), x, y, w, c.outTime, 0, 50); y += 28;
        c.inEase = cycle("Zoom in movement", Zoom.EASE, c.inEase, x, y, w); y += 28;
        c.outEase = cycle("Zoom out movement", Zoom.EASE, c.outEase, x, y, w); y += 28;
        c.hand = togD("Zoom the hand too", "Off = your hand keeps its size.", x, y, w, c.hand); y += 32;

        y = section("Mouse wheel", x, y, w);
        c.scroll = togD("Zoom with the mouse wheel", "While you zoom - the hotbar does not move then.", x, y, w, c.scroll); y += 30;
        if (c.scroll) {
            c.steps = sl("zms", "Most steps", String.valueOf(c.steps), x, y, w, c.steps, 1, 30); y += 28;
            c.perStep = sl("zmp", "Zoom per step", "+" + tenths(c.perStep, "x"), x, y, w, c.perStep, 5, 30); y += 28;
            c.smooth = sl("zmw", "Smooth wheel", c.smooth + " %", x, y, w, c.smooth, 0, 100); y += 28;
            c.remember = togD("Remember the steps", "The next zoom starts where the last one ended.", x, y, w, c.remember); y += 32;
        }

        y = section("Mouse and camera", x, y, w);
        c.sens = sl("zmm", "Slower mouse", c.sens + " %", x, y, w, c.sens, 0, 100); y += 28;
        c.lessBob = togD("Less view bobbing", "The more you zoom, the less the picture shakes while walking.", x, y, w, c.lessBob); y += 30;
        c.cinematic = togD("Cinematic camera", "The camera glides softly while you zoom.", x, y, w, c.cinematic); y += 32;

        y = section("Spyglass", x, y, w);
        c.spy = cycle("Zoom and spyglass", new String[]{"Combine", "Override", "Only while holding one", "Only while carrying one"}, c.spy, x, y, w); y += 28;
        c.overlay = cycle("Spyglass picture", new String[]{"Holding", "Carrying", "Always", "Never"}, c.overlay, x, y, w); y += 28;
        c.sound = cycle("Spyglass sound", new String[]{"With the picture", "Always", "Never"}, c.sound, x, y, w); y += 32;

        y = section("Second zoom", x, y, w);
        rowLabel("Second zoom key", x, y); keyButton(2, x + w - 110, y, 110); y += 24;
        c.amount2 = sl("zm2a", "Second zoom amount", tenths(c.amount2, "x"), x, y, w, c.amount2, 11, 200); y += 28;
        c.inTime2 = sl("zm2i", "Second zoom in time", secs(c.inTime2), x, y, w, c.inTime2, 0, 300); y += 28;
        c.outTime2 = sl("zm2o", "Second zoom out time", secs(c.outTime2), x, y, w, c.outTime2, 0, 300); y += 28;
        c.hideHud = togD("Hide the HUD", "While the second zoom is on - for pictures and videos.", x, y, w, c.hideHud); y += 34;

        if (Ui.button("Reset Zoom", x, y, w, 16, false)) { Config.Zm n = new Config.Zm(); n.on = c.on; n.moved = true; Config.get().zm = n; toast("Zoom reset."); }
        return y + 28;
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
        y = header("#minus", "Pop Counter", "\"-1\", \"-2\" ... above the head for every totem a player pops", x, y, w);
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
            String s = PopCounter.text(pops);
            float sc = Math.max(0.6f, p.popCounterSize / 100f);
            int sw = font.width(s);
            Ui.g.pose().pushMatrix();
            Ui.g.pose().translate((float) cx, (float) (top - 23));   // right above the name, like in the game
            Ui.g.pose().scale(sc, sc);
            Ui.g.drawString(font, s, -sw / 2, -4, PopCounter.color(pops), true);
            Ui.g.pose().popMatrix();
        } else Ui.textC("Pop counter is off", cx, y + 8, Ui.muted());
        y += ph + 8;
        p.popCounter = togD("Pop counter", "Shows above a player's head how many totems they popped.", x, y, w, p.popCounter); y += 30;
        if (p.popCounter) {
            p.popCounterSelf = togD("Also my own pops", "Shows your own counter in F5.", x, y, w, p.popCounterSelf); y += 30;

            y = section("Look", x, y, w);
            p.popText = modes(PopCounter.TEXTS, p.popText, x, y, w); y += 24;
            p.popCounterSize = sl("pcs", "Size", p.popCounterSize + " %", x, y, w, p.popCounterSize, 50, 250); y += 28;
            p.popUp = sl("pcu", "Higher / lower", String.valueOf(p.popUp), x, y, w, p.popUp, -20, 40); y += 28;
            p.popBounce = togD("Jump on a new pop", "The number gets bigger for a moment when a totem pops.", x, y, w, p.popBounce); y += 30;

            y = section("Colours", x, y, w);
            p.popCounterColor = colourRow("pcc1", "First colour", p.popCounterColor, x, y, w); y = nextY;
            p.popMidColor = colourRow("pcc2", "Second colour: from " + p.popMid + " pops", p.popMidColor, x, y, w); y = nextY;
            p.popHighColor = colourRow("pcc3", "Third colour: from " + p.popHigh + " pops", p.popHighColor, x, y, w); y = nextY + 4;
            p.popMid = sl("pcm", "Second colour from", p.popMid + " pops", x, y, w, p.popMid, 2, 20); y += 28;
            p.popHigh = Math.max(p.popMid + 1, sl("pch", "Third colour from", p.popHigh + " pops", x, y, w, p.popHigh, 3, 40)); y += 28;

            y = section("Totems above the hotbar", x, y, w);
            p.popHotbar = togD("Totems above the hotbar", "A totem with how many totems you have. Orange from 5, red from 2.", x, y, w, p.popHotbar); y += 30;
            if (p.popHotbar) {
                p.popHbSize = sl("phs", "Totem size", p.popHbSize + " %", x, y, w, p.popHbSize, 50, 300); y += 28;
                p.popHbX = sl("phx", "Left / right", String.valueOf(p.popHbX), x, y, w, p.popHbX, -200, 200); y += 28;
                p.popHbY = sl("phy", "Up / down", String.valueOf(p.popHbY), x, y, w, p.popHbY, -40, 200); y += 28;
            }

            y = section("Reset", x, y, w);
            Ui.text("The counters never go back to 0 by themselves - only when you reset them:", x, y, Ui.muted()); y += 12;
            Ui.text("here or with the key in Controls > Key Binds > XLetxzX Visual´s > \"Reset pop counter\"", x, y, Ui.muted()); y += 14;
            if (Ui.button("Reset pop counter now", x, y, w, 16, false)) { after = PopCounter::reset; toast("Pop counter reset."); }
            y += 20;
        }
        return y + 24;
    }

    // ================================================================ SOUNDS (hit sounds per item + action sounds)
    /** Which row has its sound list open: "hit:sword", "ev:eat" ... or null. */
    private static String sndPick = null;

    private int soundsTab(int x, int y, int w) {
        Config.Snd c = Sounds.cfg();
        y = header("#speaker", "Sounds", "Your own hit sound for every item and your own sound for menu, eating, spear lunge ...", x, y, w);
        c.on = togD("Custom sounds", "Plays the sounds you pick below instead of Minecraft's. \"Default\" = Minecraft's own sound.", x, y, w, c.on); y += 30;
        c.volume = sl("sndv", "Volume", c.volume + " %", x, y, w, c.volume, 10, 200); y += 28;
        c.pitch = sl("sndp", "Pitch", c.pitch + " %", x, y, w, c.pitch, 50, 200); y += 28;
        Ui.text(Ui.fit(Sounds.LIB.length - 2 + " sounds built in. Click a row to pick, the small button plays it.", w), x, y, Ui.muted()); y += 16;

        y = section("Hit sounds", x, y, w);
        c.hitOthers = togD("Also other players' hits", "Off = only your own hits get your sound.", x, y, w, c.hitOthers); y += 30;
        for (String[] h : Sounds.HIT) y = soundRow("hit:" + h[0], h[1], h[2], c.hit, h[0], x, y, w);

        y = section("Actions", x, y, w);
        for (String[] e : Sounds.EVENTS) y = soundRow("ev:" + e[0], e[1], e[2], c.ev, e[0], x, y, w);

        y += 6;
        if (Ui.button("Reset all sounds to Default", x, y, w, 16, false)) { c.hit.clear(); c.ev.clear(); sndPick = null; Config.save(); toast("All sounds are Minecraft's own again."); }
        y += 22;
        Ui.text(Ui.fit("by XLetxzX Visual´s", w), x, y, Ui.dim()); y += 12;
        return y + 24;
    }

    /** One row: item icon, name, the picked sound (click = open the list), play button. Returns the next y. */
    private int soundRow(String id, String label, String item, java.util.Map<String, String> map, String key, int x, int y, int w) {
        String cur = map.getOrDefault(key, "");
        boolean open = id.equals(sndPick);
        try {
            net.minecraft.world.item.Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(item));
            Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x, y + 1);
        } catch (Throwable ignored) {}
        Ui.text(Ui.fit(label, w / 2 - 24), x + 22, y + 6, Ui.text());
        int bx = x + w / 2, bw = w - w / 2 - 24;
        if (Ui.button(Sounds.name(cur) + (open ? "  ▲" : "  ▼"), bx, y + 1, bw, 16, open || !cur.isEmpty())) sndPick = open ? null : id;
        if (Ui.button("▶", x + w - 20, y + 1, 20, 16, false)) { final String s = cur; after = () -> Sounds.preview(s); }
        y += 20;
        if (open) {
            int cols = Math.max(2, w / 100), cw = (w - (cols - 1) * 3) / cols;
            for (int i = 0; i < Sounds.LIB.length; i++) {
                String[] s = Sounds.LIB[i];
                int gx = x + (i % cols) * (cw + 3), gy = y + (i / cols) * 18;
                if (Ui.button(s[0], gx, gy, cw, 16, s[1].equals(cur))) {
                    if (s[1].isEmpty()) map.remove(key); else map.put(key, s[1]);
                    Config.save();
                    final String play = s[1];
                    after = () -> Sounds.preview(play);
                }
            }
            y += ((Sounds.LIB.length + cols - 1) / cols) * 18 + 8;
        }
        return y;
    }

    // ================================================================ small building blocks for the pages
    private int nextY;   // where the next row goes after colourRow / soundPick

    /** A row of buttons, one of them is chosen (24 high). */
    private int modes(String[] names, int cur, int x, int y, int w) {
        int n = names.length, bw = (w - 4 * (n - 1)) / n;
        for (int i = 0; i < n; i++)
            if (Ui.button(Ui.fit(Tr.t(names[i]), bw - 6), x + i * (bw + 4), y, i == n - 1 ? w - i * (bw + 4) : bw, 18, cur == i)) cur = i;
        return cur;
    }

    /** One colour: a closed row with the colour at its right end, a click opens the editor. Sets nextY. */
    private int colourRow(String id, String label, int c, int x, int y, int w) {
        if (fold(id, label, x, y, w, c)) { y += 22; c = Ui.colorEditor(id + "e", x, y, w, c); y += 132; } else y += 22;
        nextY = y;
        return c;
    }

    /** One sound: a closed row with its name and a Play button, a click opens the list. Sets nextY. */
    private int soundPick(String id, String none, int cur, int vol, int pitch, int x, int y, int w) {
        cur = Math.max(0, Math.min(KillFx.SOUNDS.length - 1, cur));
        boolean open = fold(id, "Sound: " + (cur == 0 ? none : KillFx.SOUNDS[cur]), x, y, w - 54, 0);
        int play = Ui.button("Play", x + w - 50, y, 50, 16, false) ? cur : -1;
        y += 22;
        if (open) {
            int cols = Math.max(2, w / 105), bw = (w - (cols - 1) * 4) / cols;
            for (int i = 0; i < KillFx.SOUNDS.length; i++) {
                int bx = x + (i % cols) * (bw + 4), by = y + (i / cols) * 19;
                if (by > viewBot + 20 || by < viewTop - 20) continue;   // outside the visible part
                if (Ui.button(Ui.fit(i == 0 ? none : KillFx.SOUNDS[i], bw - 6), bx, by, bw, 16, cur == i)) { cur = i; play = i; }
            }
            y += ((KillFx.SOUNDS.length + cols - 1) / cols) * 19 + 4;
        }
        if (play > 0) { final int p = play; after = () -> KillFx.test(p, vol, pitch); }
        nextY = y;
        return cur;
    }

    // ================================================================ EFFECTS (Kill / Mace / Totem Pop)
    private int fgX, fgY, fgW, fgI;   // sliders of the Effects page: two next to each other when there is room

    private void fxGrid(int x, int y, int w) { fgX = x; fgY = y; fgW = w; fgI = 0; }

    private int fxSl(String id, String label, String vt, int v, int min, int max) {
        boolean two = fgW >= 290;
        int cw = two ? (fgW - 18) / 2 : fgW, i = fgI++;
        return sl(id, label, vt, fgX + (two && i % 2 == 1 ? cw + 18 : 0), fgY + (two ? i / 2 : i) * 28, cw, v, min, max);
    }

    private int fxEnd() { return fgY + (fgW >= 290 ? (fgI + 1) / 2 : fgI) * 28; }

    private int effectsTab(int x, int y, int w) {
        Config.Effects e = KillFx.fx();
        int sub = Math.max(0, Math.min(2, e.sub));
        y = header("#bomb", "Effects", "An effect when you kill, smash with a mace or someone pops a totem", x, y, w);

        // Kill / Mace / Totem Pop
        String[] subs = {"Kill", "Mace", "Totem Pop"};
        int tw = (w - 8) / 3;
        for (int i = 0; i < 3; i++) if (Ui.button(subs[i], x + i * (tw + 4), y, i == 2 ? w - 2 * (tw + 4) : tw, 20, sub == i)) { e.sub = i; sub = i; }
        y += 28;

        Config.EffectFx f = sub == 1 ? e.mace : e.pop;
        Config.Kill k = KillFx.style(sub);   // Kill: the settings themselves, Mace / Totem Pop: a copy that is written back below
        Config.FxLook l = k.look;
        String id = "ef" + sub;
        if (sub == 0) k.on = togD("Effect enabled", "Plays the effect when something dies near you.", x, y, w, k.on);
        else f.on = togD("Effect enabled", sub == 1 ? "Plays the effect when you hit something with a mace while falling (smash)." : "Plays the effect at a player who pops a totem.", x, y, w, f.on);
        y += 32;

        // preview right at the top: every change below can be seen at once
        int anim = Math.max(0, Math.min(KillFx.ANIMS.length - 1, k.anim));
        KillFx.preview(Ui.g, x, y, w, 130, k, anim);
        y += 134;
        int hw = (w - 4) / 2;
        final int src = sub;
        if (Ui.button("Test in the world", x, y, hw, 16, true)) {
            after = () -> {
                if (minecraft.player == null) { toast("Not in a world."); return; }
                if (src == 0) KillFx.play(minecraft, minecraft.player);
                else KillFx.showAt(minecraft, minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), minecraft.player.getBbHeight(), src);
            };
        }
        boolean reset = Ui.button("Reset look", x + hw + 4, y, w - hw - 4, 16, false);
        y += 22;

        // which effect: one row, the list opens with a click
        if (fold(id + "list", "Effect: " + KillFx.ANIMS[anim], x, y, w, 0)) {
            y += 20;
            int cols = Math.max(2, w / 105), bw = (w - (cols - 1) * 4) / cols;
            for (int i = 0; i < KillFx.ANIMS.length; i++)
                if (Ui.button(KillFx.ANIMS[i], x + (i % cols) * (bw + 4), y + (i / cols) * 19, bw, 16, anim == i)) anim = i;
            y += ((KillFx.ANIMS.length + cols - 1) / cols) * 19 + 4;
        } else y += 22;
        k.anim = anim;

        // ---- colour
        y = section("Colour", x, y, w);
        boolean has = KillFx.colored(anim);   // false: the effect has colours of its own (Totem, Flames ...)
        int mode = !has && !l.tint ? 2 : k.rainbow ? 1 : 0;
        String[] modes = has ? new String[]{"My colour", "Rainbow"} : new String[]{"My colour", "Rainbow", "Original"};
        int mw = (w - (modes.length - 1) * 4) / modes.length;
        for (int i = 0; i < modes.length; i++) if (Ui.button(modes[i], x + i * (mw + 4), y, mw, 16, mode == i)) {
            mode = i;
            if (!has) l.tint = i < 2;
            if (i < 2) k.rainbow = i == 1;
        }
        y += 22;
        if (mode == 0) {
            if (fold(id + "c1", "Colour", x, y, w, k.color)) { y += 22; k.color = Ui.colorEditor(id + "c1e", x, y, w, k.color); y += 130; } else y += 20;
            k.twoColors = tog("Second colour", x, y + 3, w, k.twoColors); y += 24;
            if (k.twoColors) { if (fold(id + "c2", "Colour 2", x, y, w, k.color2)) { y += 22; k.color2 = Ui.colorEditor(id + "c2e", x, y, w, k.color2); y += 130; } else y += 22; }
        }
        y += 2;
        fxGrid(x, y, w);
        l.sat = fxSl(id + "sat", "Saturation", l.sat + " %", l.sat, 0, 200);
        l.bright = fxSl(id + "bri", "Brightness", l.bright + " %", l.bright, 20, 200);
        l.alpha = fxSl(id + "alp", "Opacity", l.alpha + " %", l.alpha, 10, 100);
        l.glow = fxSl(id + "glo", "Glow", l.glow + " %", l.glow, 0, 100);
        y = fxEnd();

        // ---- shape: only what this effect really uses
        y = section("Shape", x, y, w);
        boolean rings = anim == 0 || anim == 1 || anim == 18, lines = rings || anim == 9 || anim == 10;
        int spd = k.speed <= 0 ? 100 : k.speed;
        fxGrid(x, y, w);
        k.size = fxSl(id + "siz", "Size", k.size + " %", k.size, 30, 300);
        l.width = fxSl(id + "wid", "Thickness", l.width + " %", l.width, 30, 300);
        k.speed = fxSl(id + "spd", "Speed", spd + " %", spd, 25, 300);
        l.height = fxSl(id + "hei", "Height", String.format(java.util.Locale.ROOT, "%.1f blocks", l.height / 100f), l.height, 0, 200);
        if (rings) l.rings = fxSl(id + "rin", "Rings", String.valueOf(l.rings), l.rings, 1, 5);
        if (!lines) k.amount = fxSl(id + "amo", "Density", k.amount + " %", k.amount, 20, 300);
        y = fxEnd();

        // ---- when
        y = section("When", x, y, w);
        if (sub == 0) {
            k.anyDeath = togD("Any death", "Plays whenever anyone near you dies (you too). Off = only your own kills.", x, y, w, k.anyDeath); y += 30;
            k.players = !togD("Mob kills", "Also when mobs die - off = only players.", x, y, w, !k.players); y += 30;
        } else if (sub == 1) {
            f.players = togD("Only players", "Only when you hit a player, not for mobs.", x, y, w, f.players); y += 30;
            f.minFall = sl(id + "mf", "Lowest fall height", String.format(java.util.Locale.ROOT, "%.1f blocks", f.minFall / 10f), x, y, w, f.minFall, 5, 200); y += 28;
        } else {
            f.own = togD("My own pops", "Also when you pop a totem yourself.", x, y, w, f.own); y += 30;
            f.range = sl(id + "ra", "Only this close to me", f.range + " blocks", x, y, w, f.range, 4, 64); y += 28;
        }

        // ---- sound: every effect has its own
        y = section("Sound", x, y, w);
        Config.Kill kk = Config.get().kill;   // the totem pop sound is saved there
        if (sub == 0) {
            k.sound = soundPick(id + "snd", "No sound", k.sound, k.volume, k.pitch, x, y, w); y = nextY + 4;
            if (k.sound > 0) {
                fxGrid(x, y, w);
                k.volume = fxSl(id + "vo", "Volume", k.volume + " %", k.volume, 5, 100);
                k.pitch = fxSl(id + "pi", "Pitch", k.pitch + " %", k.pitch, 50, 200);
                k.soundRange = fxSl(id + "sr", "Sound range", k.soundRange + " blocks", k.soundRange, 4, 64);
                y = fxEnd();
            }
        } else if (sub == 1) {
            f.soundOn = togD("Own mace sound", "Plays your sound when you smash with the mace - also without the effect.", x, y, w, f.soundOn); y += 30;
            if (f.soundOn) {
                f.sound = soundPick(id + "snd", "Silent", f.sound, f.volume, f.pitch, x, y, w); y = nextY + 4;
                fxGrid(x, y, w);
                f.volume = fxSl(id + "vo", "Volume", f.volume + " %", f.volume, 5, 100);
                f.pitch = fxSl(id + "pi", "Pitch", f.pitch + " %", f.pitch, 50, 200);
                y = fxEnd();
                f.mute = togD("Without Minecraft's mace sound", "Off = you hear both, Minecraft's smash and yours.", x, y, w, f.mute); y += 30;
            }
        } else {
            kk.popSoundOn = togD("Own totem pop sound", "Every totem pop plays your sound, Minecraft's is left out - also without the effect.", x, y, w, kk.popSoundOn); y += 30;
            if (kk.popSoundOn) {
                kk.popSound = soundPick(id + "snd", "Silent", kk.popSound, kk.popVolume, kk.popPitch, x, y, w); y = nextY + 4;
                fxGrid(x, y, w);
                kk.popVolume = fxSl(id + "vo", "Volume", kk.popVolume + " %", kk.popVolume, 5, 100);
                kk.popPitch = fxSl(id + "pi", "Pitch", kk.popPitch + " %", kk.popPitch, 50, 200);
                y = fxEnd();
            }
        }

        if (reset) {
            Config.Kill d = new Config.Kill();
            k.look = d.look; k.size = d.size; k.amount = d.amount; k.speed = d.speed; k.rainbow = false; k.twoColors = false;
            toast("Look reset.");
        }
        if (sub != 0) {
            f.anim = k.anim; f.size = k.size; f.amount = k.amount; f.speed = k.speed; f.look = k.look;
            f.color = k.color; f.color2 = k.color2; f.twoColors = k.twoColors; f.custom = !k.rainbow;
        }
        return y + 24;
    }

    // ================================================================ POP CHAMS
    private int chamsTab(int x, int y, int w) {
        Config.Cpvp p = Config.get().cpvp;
        y = header("#ghost", "Pop Chams", "A coloured ghost stays where a player popped a totem", x, y, w);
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
                int rise = p.popRise ? (int) (k * fh * 0.35f * p.popRiseH / 60f) : 0;
                int a = (int) (255 * p.popOpacity / 100f * (1f - k));
                int col = ((p.popRainbow ? Ui.hsv((float) ((System.currentTimeMillis() / 3000.0) % 1.0), 0.8f, 1f) : p.popColor) & 0xFFFFFF) | (Math.max(0, Math.min(255, a)) << 24);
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
            p.popGrow = sl("pcg", "Grows while it fades", p.popGrow + " %", x, y, w, p.popGrow, 0, 400); y += 28;
            p.popRise = togD("Float up", "The ghost slowly rises while it fades.", x, y, w, p.popRise); y += 30;
            if (p.popRise) { p.popRiseH = sl("pcrh", "How high", String.format(java.util.Locale.ROOT, "%.1f blocks", p.popRiseH / 100f), x, y, w, p.popRiseH, 10, 300); y += 28; }
            p.popSelf = togD("Also my own pops", "Shows a ghost for your own totem pops too.", x, y, w, p.popSelf); y += 30;
            y = section("Colour", x, y, w);
            p.popRainbow = tog("Rainbow", x, y, w, p.popRainbow); y += 22;
            if (!p.popRainbow) { p.popColor = colourRow("pcc", "Colour", p.popColor, x, y, w); y = nextY; }
        }
        return y + 24;
    }

    private int shadeTab(int x, int y, int w) {
        Config.Light l = Config.get().light;
        y = header("#moon", "Simply No Shading", "Every side of a block is equally bright - no darker sides or bottoms", x, y, w);
        boolean was = l.noShade;
        l.noShade = togD("Simply No Shading", "No shading anywhere: blocks, players, mobs, items, chests and clouds are equally bright on every side.", x, y, w, l.noShade); y += 30;
        if (was != l.noShade) after = () -> { Tweaks.apply(); toast("Simply No Shading - reloading resources..."); };
        boolean aoWas = l.noAo;
        l.noAo = togD("No corner shadows", "Also removes the dark corners between blocks (Smooth Lighting / ambient occlusion). Your setting comes back when you switch it off.", x, y, w, l.noAo); y += 30;
        if (aoWas != l.noAo) after = () -> {
            var ao = minecraft.options.ambientOcclusion();
            if (l.noAo) { l.aoBefore = ao.get(); ao.set(false); } else ao.set(l.aoBefore);
            minecraft.options.save();
            de.xletxzx.visuals.V.reloadChunks(minecraft);
        };
        Ui.text("Resources are reloaded once when you switch it.", x, y + 4, Ui.muted()); y += 18;
        return y + 24;
    }

    private int fullbTab(int x, int y, int w) {
        Config.Light l = Config.get().light;
        y = header("#bulb", "Fullbright", "Everything is bright - caves and nights too", x, y, w);
        l.fullbright = togD("Fullbright", "Everything is bright instead of dark. No Night Vision effect: no potion icon, no blue sky, no flashing when it runs out.", x, y, w, l.fullbright); y += 30;
        if (l.fullbright) { l.brightness = sl("fbb", "Strength", l.brightness + " %", x, y, w, l.brightness, 10, 100); y += 28; }
        Ui.text("Some servers do not allow fullbright - check their rules.", x, y + 4, Ui.muted()); y += 26;
        l.brightMenus = togD("Bright menus", "Inventory, chests, crafting and every other menu in a world: the world behind it is not made dark any more.", x, y, w, l.brightMenus); y += 30;
        if (l.brightMenus) { l.menuDark = sl("mdk", "Darkness behind menus", l.menuDark + " %", x, y, w, l.menuDark, 0, 100); y += 28; }
        return y + 24;
    }

    private int sfixTab(int x, int y, int w) {
        Config.ShieldFix f = Config.get().shieldFix;
        y = header("#shieldcheck", "Shield Fixes", "See at once if an opponent really blocks with his shield", x, y, w);
        f.on = togD("Shield Fixes", "Other players' shields are shown up only while they really block. Not blocking = the shield is just held in the hand.", x, y, w, f.on); y += 30;
        if (f.on) {
            f.unstick = togD("Fix stuck shields", "A player who starts attacking while his shield is shown up cannot be blocking: shown down while he attacks.", x, y, w, f.unstick); y += 30;
            if (f.unstick) { f.downMs = sl("sfd", "Shown down for", String.format(java.util.Locale.ROOT, "%.1f s", f.downMs / 1000f), x, y, w, f.downMs / 100, 2, 20) * 100; y += 28; }
            f.blockSound = togD("Show missed blocks", "When a hit is blocked but the server did not show the shield, it is shown up for a moment.", x, y, w, f.blockSound); y += 30;
            if (f.blockSound) { f.upMs = sl("sfu", "Shown up for", String.format(java.util.Locale.ROOT, "%.1f s", f.upMs / 1000f), x, y, w, f.upMs / 100, 2, 20) * 100; y += 28; }
        }
        Ui.text("Only changes what you see - it works on every server.", x, y + 4, Ui.muted()); y += 18;
        return y + 24;
    }

    // ================================================================ SKYS
    private int skyTab(int x, int y, int w) {
        Config c = Config.get();
        y = header("#cloud", "Skys", "Your own sky packs - switch them on here", x, y, w);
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
        y = header("#note", "Spotify HUD + Lyrics", "The song you are listening to and its lyrics", x, y, w);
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
        ly.on = togD("Spotify Lyrics", "The lyrics of the song in the world around you.", x, y, w, ly.on); y += 30;
        if (ly.on) {
            // what the lyrics are doing right now, so you can see why nothing shows
            String ls = Lyrics.status();
            boolean ok = info != null && ls.isEmpty();
            String lt = info == null ? "Lyrics: no song from Spotify found" : ok ? "Lyrics: loaded (" + Lyrics.count() + " lines" + (Lyrics.estimated() ? ", times estimated)" : ")") : "Lyrics: " + ls;
            Ui.text(Ui.fit(lt, w), x, y, ok ? Ui.accent() : Ui.muted());
            y += 16;
            Config.LyricsStyle lst = Config.get().lyr;
            lst.notice = togD("\"No lyrics found\" message", "Short message on your screen when a song has no lyrics or they could not be loaded.", x, y, w, lst.notice); y += 30;
            y = lyricsSettings(x, y, w);
        }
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

    private static final String[] LYR_ANIMS = {"Slide + fade", "Fade", "Pop", "None", "Drop in", "Slide in", "Zoom in"};
    private static final String[] LYR_OUT = {"Fade", "Float up", "Shrink", "Slide away", "Fall down", "Gone at once"};

    /** Draws a lyrics line in style s, centred at cx / cy (animated like in game: the words are sung one by one). */
    private void lyPreview(Config.LyricsStyle s, String text, int cx, int cy, float scale) {
        String t = s.upper ? text.toUpperCase(java.util.Locale.ROOT) : text;
        net.minecraft.network.chat.Style st = Ui.style(s.font, s.bold, s.italic, s.underline);
        int words = t.trim().split("\\s+").length;
        long now = System.currentTimeMillis();
        long per = 380, cyc = (words + 3) * per;
        long into = now % cyc;
        int sung = s.words ? (int) (into / per) : Integer.MAX_VALUE;
        float prog = s.words ? (into % per) / (float) per : 1f;
        int tw = LyricsFx.width(font, t, st);
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(cx - tw * scale / 2f, cy - 4 * scale);
        Ui.g.pose().scale(scale, scale);
        LyricsFx.draw(Ui.g, font, s, st, t, sung, prog, 1f);
        Ui.g.pose().popMatrix();
    }

    /** Ready-made lyrics styles: each tile shows its name in its own look. */
    private int lyPresets(Config.LyricsStyle s, int x, int y, int w) {
        y = section("Styles", x, y, w);
        int cols = 2, gap = 4, tw = (w - gap * (cols - 1)) / cols, th = 30;
        for (int i = 0; i < LyricsFx.PRESETS.length; i++) {
            int tx = x + (i % cols) * (tw + gap), ty = y + (i / cols) * (th + gap);
            boolean hv = Ui.hover(tx, ty, tw, th);
            Ui.card(tx, ty, tw, th, hv, s.preset == i);
            Config.LyricsStyle look = new Config.LyricsStyle();
            look.words = false;
            LyricsFx.applyPreset(look, i);
            look.words = false;
            lyPreview(look, LyricsFx.PRESETS[i], tx + tw / 2, ty + th / 2, 1.35f);
            if (hv && Ui.pressed) { Ui.pressed = false; LyricsFx.applyPreset(s, i); toast(LyricsFx.PRESETS[i] + " set."); }
        }
        y += ((LyricsFx.PRESETS.length + cols - 1) / cols) * (th + gap) + 4;
        // live preview with all your settings
        Ui.card(x, y, w, 44, false, false);
        Ui.text("Preview", x + 6, y + 4, Ui.muted());
        lyPreview(s, "Sing along with your music", x + w / 2, y + 26, 1.4f);
        return y + 52;
    }

    /** Lyrics: where they are, colours, word by word and timing. */
    private int lyricsSettings(int x, int y, int w) {
        Config.LyricsStyle s = Config.get().lyr;
        y = lyPresets(s, x, y, w);
        y = section("Lyrics", x, y, w);
        s.size = sl("lys", "Lyrics size", s.size + " %", x, y, w, s.size, 25, 500); y += 28;
        s.side = cycle("Position", LYR_SIDES, s.side, x, y, w); y += 22;
        Ui.text("The lyrics hang in the world beside you (always visible, also through walls).", x, y, Ui.muted()); y += 14;
        s.dist = sl("lyd", "Distance", s.dist + " blocks", x, y, w, s.dist, 2, 16); y += 28;
        s.angle = sl("lya", "How far to the side", s.angle + "°", x, y, w, s.angle, 0, 70); y += 28;
        s.yOff = sl("lyy", "Height", (s.yOff > 0 ? "+" : "") + (s.yOff / 10.0) + " blocks", x, y, w, s.yOff, -30, 30); y += 28;

        y = section("Colours", x, y, w);
        s.rainbow = tog("Rainbow", x, y, w, s.rainbow); y += 22;
        if (s.rainbow || s.fx == 2) {
            Ui.text("Rainbow is on - pick a colour below and your own colours are used again.", x, y, Ui.muted()); y += 14;
        }
        // own colours: always shown; picking one turns rainbow off, so the colour really shows
        int oldC = s.color, oldN = s.nowColor;
        Ui.text(s.fx == 4 ? "Gradient colour 1" : "Text colour", x, y + 4, Ui.text());
        s.color = swatches(x + 90, y, w - 90, s.color); y += 20;
        if (fold("lyc", "  More colours", x, y, w, s.color)) { y += 22; s.color = Ui.colorEditor("lyce", x, y, w, s.color); y += 132; } else y += 24;
        if (s.words) {
            Ui.text("Word sung now", x, y + 4, Ui.text());
            s.nowColor = swatches(x + 90, y, w - 90, s.nowColor); y += 20;
            if (fold("lyn", "  More colours", x, y, w, s.nowColor)) { y += 22; s.nowColor = Ui.colorEditor("lyne", x, y, w, s.nowColor); y += 132; } else y += 24;
        }
        if ((s.color != oldC || s.nowColor != oldN) && (Ui.down || Ui.released)) {   // only a real click / drag
            s.preset = -1;
            if (s.rainbow || s.fx == 2) {
                s.rainbow = false;
                if (s.fx == 2) s.fx = 1;   // rainbow wave -> wave: it keeps moving, now in your colours
                toast("Rainbow off - your colours are used now.");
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

        y = section("Effects & Animation", x, y, w);
        // text effect: every effect as a button
        Ui.text("Text effect", x, y, Ui.text()); y += 13;
        {
            int cols = 4, gap = 3, bw = (w - gap * (cols - 1)) / cols;
            for (int i = 0; i < LyricsFx.EFFECTS.length; i++) {
                if (Ui.button(LyricsFx.EFFECTS[i], x + (i % cols) * (bw + gap), y + (i / cols) * 20, bw, 17, s.fx == i)) { s.fx = i; s.preset = -1; }
            }
            y += ((LyricsFx.EFFECTS.length + cols - 1) / cols) * 20 + 6;
        }
        if (s.fx != 0) {
            s.fxSpeed = sl("lyfxs", "  Effect speed", s.fxSpeed + " %", x, y, w, s.fxSpeed, 20, 300); y += 28;
            s.fxStrength = sl("lyfxt", "  Effect strength", s.fxStrength + " %", x, y, w, s.fxStrength, 20, 300); y += 28;
        }
        if (s.fx == 4) {
            Ui.text("  Gradient colour 1", x, y + 4, Ui.text());
            s.color = swatches(x + 110, y, w - 110, s.color); y += 22;
            Ui.text("  Gradient colour 2", x, y + 4, Ui.text());
            s.color2 = swatches(x + 110, y, w - 110, s.color2); y += 20;
            if (fold("lyg2", "  More colours", x, y, w, s.color2)) { y += 22; s.color2 = Ui.colorEditor("lyg2e", x, y, w, s.color2); y += 132; } else y += 24;
        }
        if (s.fx == 3) {
            Ui.text("  Glow colour", x, y + 4, Ui.text());
            s.glowColor = swatches(x + 110, y, w - 110, s.glowColor); y += 20;
            if (fold("lygl", "  More colours", x, y, w, s.glowColor)) { y += 22; s.glowColor = Ui.colorEditor("lygle", x, y, w, s.glowColor); y += 132; } else y += 24;
        }
        Ui.card(x, y, w, 30, false, false);
        lyPreview(s, "Sing along with your music", x + w / 2, y + 15, 1.3f);
        y += 38;
        s.anim = cycle("New line comes in", LYR_ANIMS, Math.max(0, Math.min(LYR_ANIMS.length - 1, s.anim)), x, y, w); y += 22;
        if (s.anim != 3) { s.fadeMs = sl("lyfm", "  Come-in time", s.fadeMs + " ms", x, y, w, s.fadeMs, 50, 1000); y += 28; }
        s.outAnim = cycle("Old line goes away", LYR_OUT, Math.max(0, Math.min(LYR_OUT.length - 1, s.outAnim)), x, y, w); y += 22;
        if (s.outAnim != 5) { s.outMs = sl("lyom", "  Go-away time", s.outMs + " ms", x, y, w, s.outMs, 50, 1500); y += 28; }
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

    /** Choose one option by pulling the knob left / right. */
    private int cycle(String label, String[] opts, int v, int x, int y, int w) {
        mark(label, x, y, w, 26);
        NewMarks.option(tab, label, x + Ui.w(label) + 2, y, Ui.hover(x - 4, y - 3, w + 8, 24));
        return Ui.choice("cy:" + label, label, opts, v, x, y, w);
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
            y = section("Players (like hitboxes)", x, y, w);
            h.players = togD("On players", "Outline on the hitbox of the player you can hit right now (only in reach, never through walls).", x, y, w, h.players); y += 30;
            h.mobs = togD("On mobs too", "Also animals and monsters you can hit.", x, y, w, h.mobs); y += 30;
            h.playerFill = togD("Fill on players", "Also the fill colour on the player (off = only the outline).", x, y, w, h.playerFill); y += 30;
            h.playerLayers = togD("2nd / 3rd layer on players", "Also the extra outline layers (off = one clean line).", x, y, w, h.playerLayers); y += 30;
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
            y = section("Animation", x, y, w);
            h.animMove = tog("Glide to the next block", x, y, w, h.animMove); y += 20;
            h.animGrow = tog("Grow in", x, y, w, h.animGrow); y += 20;
            h.animFade = tog("Fade in", x, y, w, h.animFade); y += 22;
            h.animSpeed = sl("hlas", "Animation speed", h.animSpeed + "", x, y, w, h.animSpeed, 1, 30); y += 30;
        }
        return y;
    }

    // ================================================================ SEARCH
    static final String[][] ITEMS = {
        {"Zoom", "50", "Zoom"}, {"Kill animation", "21", "Kill Animation"}, {"Shockwave", "38", "Effects"}, {"Effect saturation", "38", "Effects"}, {"Effect glow", "38", "Effects"}, {"Effect colour", "38", "Effects"}, {"Kill sound", "21", "Kill Animation"}, {"Spotify", "20", "Spotify HUD + Lyrics"}, {"Lyrics", "20", "Spotify HUD + Lyrics"},
        {"Opacity Editor", "18", "Extras"}, {"View Model", "19", "Extras"}, {"Hand position", "19", "View Model"}, {"Low Fire", "3", "Tweaks"}, {"Low Shield", "3", "Tweaks"}, {"Low Totem", "3", "Tweaks"}, {"Low Totem Pop", "17", "CPvP"}, {"Totem Pop Chams", "17", "CPvP"}, {"Pop Counter", "22", "Pop Counter"}, {"Shield Fixes", "26", "Shield Fixes"}, {"Simply No Shading", "27", "Simply No Shading"}, {"No shading", "27", "Simply No Shading"}, {"Fullbright", "28", "Fullbright"}, {"Brightness", "28", "Fullbright"}, {"Stuck shield", "26", "Shield Fixes"},
        {"No Pumpkin overlay", "3", "Tweaks"}, {"No fire in Ego", "3", "Tweaks"}, {"No fire", "17", "CPvP"}, {"Fire", "17", "CPvP"}, {"No Vignette", "3", "Tweaks"}, {"Hide my armor", "3", "Tweaks"},
        {"Render distance", "4", "Performance"}, {"Simulation distance", "4", "Performance"}, {"VSync", "4", "Performance"}, {"Unlimited FPS", "4", "Performance"},
        {"Shadows", "4", "Performance"}, {"Particles", "4", "Performance"}, {"Clouds", "4", "Performance"}, {"Cull entities", "4", "Performance"}, {"Engine boost", "4", "Performance"},
        {"Background FPS", "4", "Performance"}, {"Particle limit", "4", "Performance"}, {"Far particles", "4", "Performance"}, {"Hide far chests", "4", "Performance"}, {"Far players simple", "4", "Performance"}, {"Dropped items", "4", "Performance"},
        {"Names", "29", "Names"}, {"Own name in F5", "29", "Names"},
        {"Title Screen", "37", "Title Screen"}, {"Main menu", "37", "Title Screen"}, {"Startbildschirm", "37", "Title Screen"}, {"Aura", "36", "Aura"}, {"Trail", "36", "Aura"}, {"Particle trail", "36", "Aura"}, {"Creeper Charge", "35", "Cosmetics"}, {"Body effects", "35", "Cosmetics"}, {"Cosmetics", "35", "Cosmetics"}, {"Cape", "35", "Cosmetics"}, {"Capes", "35", "Cosmetics"}, {"Pets", "35", "Cosmetics"}, {"Kuscheltiere", "35", "Cosmetics"}, {"Hats", "35", "Cosmetics"}, {"Wings", "35", "Cosmetics"}, {"Halo", "35", "Cosmetics"}, {"Glasses", "35", "Cosmetics"}, {"Shoulder pet", "35", "Cosmetics"}, {"Parrot on shoulder", "35", "Cosmetics"}, {"Blockbench model", "35", "Cosmetics"}, {"3D Cosmetics", "35", "Cosmetics"}, {"Own cape picture", "35", "Cosmetics"}, {"Chat Hotkeys", "34", "Chat Hotkeys"}, {"Hotkey", "34", "Chat Hotkeys"}, {"Command key", "34", "Chat Hotkeys"},
        {"Armor HUD", "32", "Armor HUD"}, {"Armor warning", "32", "Armor HUD"}, {"Armor almost broken", "32", "Armor HUD"}, {"Armor glint", "32", "Armor HUD"}, {"Armor trims", "32", "Armor HUD"}, {"Glow Items", "33", "Glow Items"}, {"Light beam", "33", "Glow Items"}, {"Sparkles", "33", "Glow Items"}, {"Glow outline", "33", "Glow Items"}, {"XP orbs glow", "33", "Glow Items"},
        {"Durability Guard", "30", "Durability Guard"}, {"Durability", "30", "Durability Guard"}, {"Particles", "31", "Particles"}, {"Mace particles", "31", "Particles"}, {"Hit particles", "31", "Particles"}, {"Scoreboard", "12", "Scoreboard"}, {"Replace server scoreboard", "12", "Scoreboard"},
        {"Block Highlight outline", "6", "Block Highlight"}, {"Block Highlight layers", "6", "Block Highlight"}, {"Block Highlight fill", "6", "Block Highlight"},
        {"Block Highlight shape", "6", "Block Highlight"}, {"Block Highlight rainbow", "6", "Block Highlight"},
        {"Waypoint coordinates", "40", "Waypoints"}, {"Disconnect Cooldown", "42", "Disconnect Cooldown"}, {"Animations", "44", "Not Enough Animations"}, {"Not Enough Animations", "44", "Not Enough Animations"}, {"Eating animation", "44", "Not Enough Animations"}, {"Ladder animation", "44", "Not Enough Animations"}, {"Item drops", "45", "Item drops"}, {"Leave confirm", "42", "Disconnect Cooldown"}, {"Second Chat", "43", "Second Chat"}, {"Chat filter", "43", "Second Chat"}, {"Extra chat window", "43", "Second Chat"}, {"Coords waypoint", "40", "Waypoints"},{"Fancy Loot", "41", "Fancy Loot"}, {"Dropped items style", "41", "Fancy Loot"}, {"2D items", "41", "Fancy Loot"},
        {"Highlight players", "6", "Block Highlight"}, {"Player hitbox outline", "6", "Block Highlight"},
        {"Fonts", "7", "Fonts"}, {"Bold text", "7", "Fonts"}, {"Italic text", "7", "Fonts"}, {"Underlined text", "7", "Fonts"},
        {"Menu opacity", "7", "Fonts"}, {"Corner radius", "7", "Fonts"}, {"Snow in menu", "7", "Fonts"},
        {"Hit Color", "9", "Hit Color"}, {"Hit flash color", "9", "Hit Color"}, {"Hit opacity", "9", "Hit Color"},
        {"Shield Status", "13", "Shield Status"}, {"Shield tint", "13", "Shield Status"}, {"Item Physics", "14", "Item Physics"}, {"Motion Blur", "15", "Motion Blur"}, {"Colour Saturation", "16", "Colour Saturation"}, {"Color saturation", "16", "Colour Saturation"}, {"CPvP", "17", "CPvP"}, {"Totem pop size", "17", "CPvP"}, {"Small shield", "17", "CPvP"}, {"No crystal explosion", "17", "CPvP"}, {"No explosions", "17", "CPvP"}, {"No totem sounds", "17", "CPvP"}, {"No crystal sounds", "17", "CPvP"}, {"Small handheld items", "17", "CPvP"}, {"No block break particles", "17", "CPvP"}, {"Nick", "10", "Nick"}, {"Custom name", "10", "Nick"}, {"Item Highlighter", "11", "Item Highlighter"}, {"Highlight items", "11", "Item Highlighter"},
        
        {"Crosshair", "8", "Crosshair"}, {"Custom crosshair", "8", "Crosshair"}, {"Crosshair color", "8", "Crosshair"}, {"Crosshair size", "8", "Crosshair"},
        {"Center dot", "8", "Crosshair"}, {"T shape", "8", "Crosshair"}, {"Cooldown bar", "8", "Crosshair"}
    };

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
        if (fold("sbtc", "  More colours (title)", x, y, w, s.titleColor)) { y += 22; s.titleColor = Ui.colorEditor("sbtcol", x, y, w, s.titleColor); y += 132; } else y += 22;
        Ui.text("Name colour", x, y + 3, Ui.text());
        for (int i = 0; i < cols.length; i++) {
            int bx = sx + i * (sw + 3);
            Ui.rrect(bx, y, sw, sw, 2, cols[i]);
            if (s.nameColor == cols[i]) Ui.border(bx - 1, y - 1, sw + 2, sw + 2, 0xFFFFFFFF);
            if (Ui.hover(bx, y, sw, sw) && Ui.pressed) { Ui.pressed = false; s.nameColor = cols[i]; }
        }
        y += 20;
        if (fold("sbnc", "  More colours (name)", x, y, w, s.nameColor)) { y += 22; s.nameColor = Ui.colorEditor("sbncol", x, y, w, s.nameColor); y += 132; } else y += 24;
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
            a.warnSecs = sl("awsec", "Show the warning for", a.warnSecs == 0 ? "the whole time" : a.warnSecs + (a.warnSecs == 1 ? " second" : " seconds"), x, y, w, a.warnSecs, 0, 30); y += 28;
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
    static boolean keyCapture() { return tab == CHATK && !home && chkListen >= 0; }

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

    // ================================================================ WAYPOINTS
    private static int wpEdit = -1;
    private static boolean wpListen;
    /** typed coordinates for a new waypoint, and which field of the open editor takes typing (0 name, 1 coords) */
    static String wpNew = "";
    private static int wpField = 0, wpLastEdit = -1;

    /**
     * "X Y Z" (also with commas, "x: 1 y: 2", "~" for where you are) -> {x, y, z}. Only X Z: Y is your height
     * (or 64). Null while it is not complete.
     */
    static int[] parseCoords(String s) {
        if (s == null) return null;
        java.util.List<String> parts = new java.util.ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("~-?\\d*(?:\\.\\d+)?|-?\\d+(?:\\.\\d+)?").matcher(s);
        while (m.find()) parts.add(m.group());
        if (parts.size() != 2 && parts.size() != 3) return null;
        net.minecraft.client.player.LocalPlayer pl = net.minecraft.client.Minecraft.getInstance().player;
        int[] here = pl == null ? new int[]{0, 64, 0} : new int[]{pl.getBlockX(), pl.getBlockY(), pl.getBlockZ()};
        if (parts.size() == 2) parts.add(1, "~");
        int[] out = new int[3];
        for (int i = 0; i < 3; i++) {
            String p = parts.get(i);
            try {
                if (p.startsWith("~")) out[i] = here[i] + (p.length() > 1 ? (int) Math.floor(Double.parseDouble(p.substring(1))) : 0);
                else out[i] = (int) Math.floor(Double.parseDouble(p));
            } catch (NumberFormatException e) { return null; }
        }
        if (out[1] < -64 || out[1] > 320) out[1] = Math.max(-64, Math.min(320, out[1]));
        return out;
    }

    /** A text box that is not typed into right now: shows the text, a click makes it the live one. */
    private boolean fakeBox(String text, String hint, int x, int y, int w) {
        boolean hv = Ui.hover(x, y, w, 16);
        Ui.outlined(x - 1, y - 1, w + 2, 18, 3, 0xFF0E1018, hv ? Ui.accent() : Ui.alpha(Ui.line(), 255));
        boolean empty = text == null || text.isEmpty();
        Ui.g.drawString(minecraft.font, Ui.fit(empty ? hint : text, w - 8), x + 4, y + 4, empty ? 0xFF707070 : 0xFFE0E0E0, false);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    private int waypointsTab(int x, int y, int w) {
        Waypoints.Data d = Waypoints.cfg();
        Ui.text("Waypoints", x, y, Ui.text());
        y += 16;
        boolean old = d.on;
        d.on = togD("Enable Waypoints", "Markers with name and distance in the world. Only you see them.", x, y, w, d.on); y += 30;
        boolean changed = old != d.on;
        old = d.deathPoints;
        d.deathPoints = togD("Death Waypoints", "When you die a waypoint is made where you died.", x, y, w, d.deathPoints); y += 30;
        changed |= old != d.deathPoints;
        old = d.removeDeathNear;
        d.removeDeathNear = togD("Remove when reached", "A death waypoint is deleted when you walk to it (your items are back).", x, y, w, d.removeDeathNear); y += 30;
        changed |= old != d.removeDeathNear;
        old = d.distance;
        d.distance = togD("Show distance", "Blocks to the waypoint next to its name.", x, y, w, d.distance); y += 30;
        changed |= old != d.distance;
        old = d.coords;
        d.coords = togD("Show coordinates", "X Y Z above the name.", x, y, w, d.coords); y += 30;
        changed |= old != d.coords;

        int v = d.maxDeaths;
        d.maxDeaths = sl("wp_maxd", "Keep death waypoints", d.maxDeaths + "", x, y, w, d.maxDeaths, 1, 20); y += 26;
        changed |= v != d.maxDeaths;
        v = d.scale;
        d.scale = sl("wp_scale", "Marker size", d.scale + "%", x, y, w, d.scale, 50, 200); y += 26;
        changed |= v != d.scale;
        v = d.maxDist;
        d.maxDist = sl("wp_dist", "Hide when further than", d.maxDist == 0 ? "always show" : d.maxDist * 100 + " blocks", x, y, w, d.maxDist, 0, 100); y += 26;
        if (d.maxDist != v) changed = true;
        // (slider steps of 100 blocks; stored as hundreds)
        y += 4;

        // key that makes a waypoint where you stand
        if (wpListen) {
            int k = ChatHotkeys.pressedKey(minecraft);
            if (k == -2) wpListen = false;
            else if (k >= 0) { d.addKey = k; wpListen = false; changed = true; }
        }
        Ui.text("Key: waypoint where you stand", x, y + 6, Ui.text());
        int kw = 110;
        if (Ui.button(wpListen ? "Press a key..." : (d.addKey < 0 ? "None" : ChatHotkeys.keyName(d.addKey)), x + w - kw - 54, y, kw, 20, wpListen)) wpListen = !wpListen;
        if (Ui.button("Clear", x + w - 50, y, 50, 20, false)) { d.addKey = -1; wpListen = false; changed = true; }
        y += 30;

        // list
        y = section("Your waypoints", x, y, w);
        boolean inWorld = minecraft.level != null && minecraft.player != null;
        String world = Waypoints.worldKey(minecraft), dim = Waypoints.dimKey(minecraft);
        if (Ui.button("+  Add waypoint here", x, y, 150, 20, false)) {
            if (!inWorld) toast("Join a world first");
            else {
                if (!d.on) { d.on = true; changed = true; }   // making one means you want to see it
                Waypoints.addHere(minecraft); wpEdit = d.list.size() - 1; toast("Waypoint made - type a name and pick a colour");
            }
        }
        if (Ui.button(d.onlyThisWorld ? "This world" : "All worlds", x + 156, y, 90, 20, d.onlyThisWorld)) { d.onlyThisWorld = !d.onlyThisWorld; changed = true; }
        if (Ui.button("Delete deaths", x + w - 90, y, 90, 20, false)) {
            d.list.removeIf(p -> p.death && (!d.onlyThisWorld || p.world.equals(world)));
            wpEdit = -1; changed = true; toast("Death waypoints deleted");
        }
        y += 28;

        // waypoint at typed coordinates (X Y Z, or only X Z)
        int fw = w - 156;
        if (wpEdit < 0) ctx("wpnew", "X Y Z   e.g. 120 64 -300", x + 1, y + 2, fw - 2);
        else if (fakeBox(wpNew, "X Y Z   e.g. 120 64 -300", x + 1, y + 2, fw - 2)) wpEdit = -1;
        if (Ui.button("+  Add at coordinates", x + fw + 6, y, 150, 20, false)) {
            int[] cc = parseCoords(wpNew);
            if (!inWorld) toast("Join a world first");
            else if (cc == null) toast("Type X Y Z (or only X Z)");
            else {
                if (!d.on) d.on = true;
                Waypoints.Wp np = new Waypoints.Wp();
                np.x = cc[0]; np.y = cc[1]; np.z = cc[2];
                np.world = world; np.dim = dim; np.made = System.currentTimeMillis();
                int n = 1;
                for (Waypoints.Wp o : d.list) if (!o.death) n++;
                np.name = "Waypoint " + n;
                np.color = Waypoints.COLORS[(n - 1) % Waypoints.COLORS.length];
                d.list.add(np);
                wpNew = ""; wpEdit = d.list.size() - 1; wpField = 0; changed = true;
                toast("Waypoint at " + cc[0] + " " + cc[1] + " " + cc[2] + " - type a name");
            }
        }
        y += 28;
        if (wpEdit != wpLastEdit) { wpLastEdit = wpEdit; wpField = 0; }

        int sw = 16, eyeW = 44, delW = 22, gap = 4;
        int remove = -1, shown = 0;
        for (int i = 0; i < d.list.size(); i++) {
            Waypoints.Wp p = d.list.get(i);
            if (d.onlyThisWorld && inWorld && !p.world.equals(world)) continue;
            shown++;
            boolean here = inWorld && Waypoints.here(p, world, dim);
            boolean open = wpEdit == i;
            int editH = open ? 214 : 0;
            Ui.rrect(x - 2, y - 2, w + 4, 36 + editH, 3, Ui.alpha(p.color, here ? 34 : 18));
            // colour square: click = open the editor (name + colour picker)
            boolean hv = Ui.hover(x, y + 2, sw, sw);
            Ui.fill(x - (hv ? 1 : 0), y + 2 - (hv ? 1 : 0), sw + (hv ? 2 : 0), sw + (hv ? 2 : 0), hv ? 0xFFFFFFFF : 0xFF000000);
            Ui.fill(x + 1, y + 3, sw - 2, sw - 2, p.color | 0xFF000000);
            if (hv && Ui.pressed) { Ui.pressed = false; wpEdit = open ? -1 : i; }
            // name: click to edit
            int tx = x + sw + gap + 2, tw = w - sw - eyeW - delW - gap * 4 - 2;
            if (open && wpField == 0) {
                ctx("wpn" + i, "Name of the waypoint", tx, y + 2, tw);
            } else if (open) {
                if (fakeBox(p.name, "Name of the waypoint", tx, y + 2, tw)) wpField = 0;
            } else {
                boolean hn = Ui.hover(tx, y, tw, 20);
                Ui.rrect(tx, y, tw, 20, 2, hn ? 0xFF1E1E2A : 0xFF14141C);
                Ui.border(tx, y, tw, 20, 0x33FFFFFF);
                String nm = p.name == null || p.name.isEmpty() ? "(no name)" : p.name;
                Ui.g.drawString(minecraft.font, Ui.fit((p.death ? "☠ " : "") + nm, tw - 22), tx + 5, y + 6, p.name == null || p.name.isEmpty() ? Ui.muted() : 0xFFFFFFFF, false);
                Ui.g.drawString(minecraft.font, "✎", tx + tw - 12, y + 6, hn ? 0xFFFFFFFF : Ui.muted(), false);
                if (hn && Ui.pressed) { Ui.pressed = false; wpEdit = i; }
            }
            if (Ui.button(p.visible ? "Shown" : "Hidden", x + w - eyeW - delW - gap, y, eyeW, 20, p.visible)) { p.visible = !p.visible; changed = true; }
            if (Ui.button("X", x + w - delW, y, delW, 20, false)) remove = i;
            String info = p.x + " " + p.y + " " + p.z + "  ·  " + Waypoints.dimName(p.dim);
            if (!here || !d.onlyThisWorld) info += "  ·  " + Waypoints.worldName(p.world);
            if (here && minecraft.player != null) info += "  ·  " + (int) Math.sqrt(minecraft.player.distanceToSqr(p.x + 0.5, p.y, p.z + 0.5)) + " m";
            Ui.g.drawString(minecraft.font, Ui.fit(info, w - sw - gap - 4), tx, y + 23, 0xFF9A9CB8, false);
            if (open) {
                // ---- editor: own colour (picker + hex + palette), quick colours, position
                int ey = y + 38;
                Ui.text("Colour", x + 4, ey, Ui.text());
                int nc = Ui.colorEditor("wpc" + i, x + 4, ey + 12, Math.min(w - 8, 300), p.color);
                if ((nc & 0xFFFFFF) != (p.color & 0xFFFFFF)) { p.color = nc; changed = true; }
                int qy = ey + 12 + 122;
                Ui.text("Quick colours", x + 4, qy, Ui.muted());
                for (int k = 0; k < Waypoints.COLORS.length; k++) {
                    int qx = x + 4 + k * 22;
                    boolean sel = (Waypoints.COLORS[k] & 0xFFFFFF) == (p.color & 0xFFFFFF);
                    if (sel) Ui.fill(qx - 1, qy + 11, 18, 18, 0xFFFFFFFF);
                    Ui.fill(qx, qy + 12, 16, 16, Waypoints.COLORS[k]);
                    if (Ui.hover(qx, qy + 12, 16, 16) && Ui.pressed) { Ui.pressed = false; p.color = Waypoints.COLORS[k]; changed = true; }
                }
                int by = qy + 34;
                if (Ui.button("Move here", x + 4, by, 80, 20, false)) {
                    if (!inWorld) toast("Join a world first");
                    else { p.x = minecraft.player.getBlockX(); p.y = minecraft.player.getBlockY(); p.z = minecraft.player.getBlockZ(); p.world = world; p.dim = dim; changed = true; toast("Waypoint moved to you"); }
                }
                // own coordinates: type X Y Z, the waypoint moves there
                int kx = x + 90, kw2 = w - 90 - 72;
                if (wpField == 1) ctx("wpk" + i, "X Y Z", kx + 1, by + 2, kw2 - 2);
                else if (fakeBox(p.x + " " + p.y + " " + p.z, "X Y Z", kx + 1, by + 2, kw2 - 2)) wpField = 1;                if (Ui.button("Done", x + w - 64, by, 60, 20, true)) { wpEdit = -1; changed = true; }
                y += editH;
            }
            y += 40;
        }
        if (remove >= 0) {
            d.list.remove(remove);
            wpEdit = -1;
            changed = true;
        }
        if (shown == 0) {
            Ui.text(inWorld || !d.onlyThisWorld ? "No waypoints yet - click \"Add waypoint here\" or die once :)" : "Join a world to see its waypoints (or click \"This world\").", x, y + 2, Ui.muted());
            y += 18;
        }
        y += 6;
        Ui.text("Click a name or the colour square: type a name and pick any colour you like.", x, y, Ui.muted());
        y += 12;
        Ui.text("Coordinates: type X Y Z (or only X Z) and click \"Add at coordinates\". ~ means where you stand.", x, y, Ui.muted());
        y += 12;
        Ui.text("Waypoints are saved per world / server and dimension.", x, y, Ui.muted());
        if (changed || Ui.released) Waypoints.save();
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
        y = header("#crown", "Cosmetics", "Capes, hats, wings, shoulder animals and pets - only you can see them", x, y, w);
        Ui.rrect(x, y, w, 30, 4, 0x2232D27A);
        Ui.text(Ui.fit("Only on your screen: other players never see this - not even other XLetxzX Visual´s users.", w - 16), x + 8, y + 5, 0xFF3DDC84);
        Ui.text(Ui.fit("Cape not showing? Options > Skin Customization > Cape must be ON.", w - 16), x + 8, y + 17, Ui.muted());
        y += 38;
        y = cosPreview(x, y, w);

        // ---- sections: one at a time (Capes, Wings, Hats ...)
        String[][] cats = {{"capes", "Capes", "#cape"}, {"wings", "Wings", "#wings"}, {"hat", "Hats", "#hat"}, {"bandana", "Bandanas", "#bandana"}, {"face", "Face", "#glasses"},
            {"above", "Above Head", "#halo"}, {"back", "Back", "#bag"}, {"body", "Neck", "#scarf"}, {"shoulder", "Shoulders", "#bird"},
            {"aura", "Auras", "#atom"}, {"effects", "Effects", "#creeper"}, {"pets", "Pets", "#paw"}, {"files", "My Files", "#folder"}};
        int cbw = Math.max(84, Math.min(118, (w - 3 * 4) / 4)), cx0 = x, cy0 = y;
        for (String[] ct : cats) {
            if (cx0 + cbw > x + w) { cx0 = x; cy0 += 24; }
            boolean on = ct[0].equals(cosCat), hv = Ui.hover(cx0, cy0, cbw, 20);
            Ui.rrect(cx0, cy0, cbw, 20, 4, on ? Ui.alpha(Ui.accent(), 150) : hv ? 0xFF2C3040 : 0xFF1B1E29);
            Ui.border(cx0, cy0, cbw, 20, on ? 0xFF3DDC84 : 0x30FFFFFF);
            badge(ct[2], 0xFF3DDC84, cx0 + 2, cy0 + 2);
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
            String[][] fx = {{"", "None", ""}, {"creeper", "Creeper Charge", "#creeper"}, {"wither", "Wither Shield", "#skull"},
                {"wind", "Wind", "#wind"}, {"glint", "Enchanted Shine", "#sparkles"}};
            int fs = 48, fgap = 6;
            for (int i = 0; i < fx.length; i++) {
                int bx = x + i * (fs + fgap);
                boolean on = fx[i][0].equals(c.effect == null ? "" : c.effect);
                if (cosTile(bx, y, fs, on, fx[i][1])) { c.effect = fx[i][0]; Config.save(); }
                if (y + fs >= viewTop && y <= viewBot) {
                    if (fx[i][2].isEmpty()) Ui.textC("✕", bx + fs / 2, y + fs / 2 - 4, 0xFFFF6A6A);
                    else pic(fx[i][2], bx + fs / 2f - 16, y + fs / 2f - 16, 32);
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
            if (cosCat.equals("aura")) {
                Ui.text(Ui.fit("Auras stay around you (see them in F5). For a trail behind you while walking see Extras > Aura.", w), x, y, Ui.muted()); y += 16;
                // ---- auras ON your body: a glowing shell over your skin (Creeper Lightning ...)
                y = section("On your body", x, y, w);
                int bs = 48, bg = 6, bcols = Math.max(1, (w + bg) / (bs + bg)), brow = 0, bcol = 0;
                for (String[] ba : Cosmetics3D.BODY_AURAS) {
                    int bx = x + bcol * (bs + bg), by = y + brow * (bs + bg);
                    boolean on = ba[0].equals(c.bodyAura == null ? "" : c.bodyAura);
                    if (cosTile(bx, by, bs, on, ba[1])) { c.bodyAura = ba[0]; Config.save(); }
                    if (by + bs >= viewTop && by <= viewBot) {
                        if (ba[2].isEmpty()) Ui.textC("✕", bx + bs / 2, by + bs / 2 - 4, 0xFFFF6A6A);
                        else {
                            pic(ba[2], bx + bs / 2f - 16, by + bs / 2f - 16, 32);
                            if (!ba[0].equals("glint")) Ui.rrect(bx + bs - 10, by + 4, 6, 6, 3, c.bodyAuraRainbow ? Ui.hsv((System.currentTimeMillis() % 3000) / 3000f, 0.8f, 1f) : 0xFF000000 | c.bodyAuraColor);
                        }
                    }
                    if (++bcol >= bcols) { bcol = 0; brow++; }
                }
                y += (brow + (bcol > 0 ? 1 : 0)) * (bs + bg) + 6;
                if (c.bodyAura != null && !c.bodyAura.isEmpty()) {
                    if (!c.bodyAura.equals("glint")) {
                        c.bodyAuraRainbow = tog("Rainbow colours", x, y, w, c.bodyAuraRainbow); y += 22;
                        if (!c.bodyAuraRainbow) {
                            if (fold("cbac", "Body aura colour (any colour you want)", x, y, w, c.bodyAuraColor)) { y += 22; c.bodyAuraColor = Ui.colorEditor("cbacol", x, y, w, c.bodyAuraColor); y += 130; } else y += 24;
                        }
                        c.bodyAuraStrength = sl("cbas", "Strength", c.bodyAuraStrength + " %", x, y, w, c.bodyAuraStrength, 10, 100); y += 28;
                    }
                    c.bodyAuraSpeed = sl("cbav", "Speed", c.bodyAuraSpeed + " %", x, y, w, c.bodyAuraSpeed, 10, 400); y += 30;
                }
                y = section("Around you", x, y, w);
                c.auraTint = togD("Own colour", "Give the aura around you any colour you want (or rainbow).", x, y, w, c.auraTint); y += 30;
                if (c.auraTint) {
                    c.auraRainbow = tog("Rainbow", x, y, w, c.auraRainbow); y += 22;
                    if (!c.auraRainbow) {
                        if (fold("cauc", "Aura colour", x, y, w, c.auraColor)) { y += 22; c.auraColor = Ui.colorEditor("caucol", x, y, w, c.auraColor); y += 130; } else y += 24;
                    }
                }
            }
            if (cosCat.equals("shoulder")) {
                c.shoulderMove = togD("Alive", "They breathe, look around, blink, wag and hop when you walk.", x, y, w, c.shoulderMove); y += 30;
            }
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
            case "aura": return !c.slot.getOrDefault("aura", "").isEmpty() || (c.bodyAura != null && !c.bodyAura.isEmpty());
            default: return !c.slot.getOrDefault(cat, "").isEmpty();
        }
    }

    // ================================================================ AURA (trail)
    private int auraTab(int x, int y, int w) {
        Config.Trail t = Config.get().trail;
        y = header("#comet", "Aura", "A trail behind you while you walk - only you see it", x, y, w);
        t.on = togD("Aura trail", "Particles behind you while you walk. Only on your screen.", x, y, w, t.on); y += 32;

        y = section("Look", x, y, w);
        int ts = 40, tg = 6, cols = Math.max(1, (w + tg) / (ts + tg)), row = 0, col = 0;
        for (int i = 0; i < AuraTrail.STYLES.length; i++) {
            int bx = x + col * (ts + tg), by = y + row * (ts + tg);
            if (cosTile(bx, by, ts, t.style == i, (String) AuraTrail.STYLES[i][0])) { t.style = i; Config.save(); }
            if (by + ts >= viewTop && by <= viewBot) {
                pic((String) AuraTrail.STYLES[i][1], bx + ts / 2f - 12, by + ts / 2f - 12, 24);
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
        t.size = sl("trs", "Size", t.size + " %", x, y, w, t.size, 25, 250); y += 28;
        t.spread = sl("trsp", "Spread", t.spread + " %", x, y, w, t.spread, 10, 400); y += 28;
        t.rise = sl("trr", "Rises", t.rise == 0 ? "off" : t.rise + " %", x, y, w, t.rise, 0, 100); y += 28;
        if (t.colorMode != 0 && AuraTrail.usesColour(t.style)) { t.colorSpeed = sl("trcs", "Colour speed", t.colorSpeed + " %", x, y, w, t.colorSpeed, 10, 400); y += 28; }
        y += 2;

        y = section("When", x, y, w);
        t.onlySprint = togD("Only while sprinting", "No trail while you walk slowly.", x, y, w, t.onlySprint); y += 30;
        t.standing = togD("Also while standing", "A calm aura around you when you do not move.", x, y, w, t.standing); y += 30;
        Ui.text(Ui.fit("Tip: Cosmetics > 3D Cosmetics > Aura has auras that stay around you (rings, orbs, fire ...).", w), x, y, Ui.muted()); y += 14;
        cosTooltip();
        return y + 24;
    }

    // ================================================================ TITLE SCREEN
    private int titleTab(int x, int y, int w) {
        Config c = Config.get();
        y = header("#monitor", "Title Screen", "The clean XLetxzX Visual´s main menu", x, y, w);
        c.cleanTitle = togD("Clean title screen", "Big XLetxzX Visual´s title, Play / Options / Quit, Discord - instead of Minecraft's menu.", x, y, w, c.cleanTitle); y += 30;
        c.invIcon = togD("Mod icon in inventory and pause menu", "Your head left of the inventory, creative inventory and \"Back to Game\".", x, y, w, c.invIcon); y += 30;
        c.slideButtons = togD("Slide buttons everywhere", "Every button in Minecraft slides a little when the mouse goes over it.", x, y, w, c.slideButtons); y += 34;
        Ui.text(Ui.fit("Title colour: click the small colour button bottom left on the title screen.", w), x, y, Ui.muted()); y += 14;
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

    // ================================================================ GLOW HANDS
    private static final long[] PRICES = {0, 10, 50, 100, 250, 500, 1_000, 2_500, 5_000, 10_000, 25_000, 50_000, 100_000, 250_000, 500_000,
        1_000_000, 2_500_000, 5_000_000, 10_000_000, 25_000_000, 50_000_000, 100_000_000, 250_000_000, 500_000_000, 1_000_000_000};
    private static final int[] TIMES = {10, 15, 20, 30, 45, 60, 90, 120, 180, 300, 600, 900, 1800};

    private static int nearest(long[] a, long v) { int b = 0; for (int i = 0; i < a.length; i++) if (Math.abs(a[i] - v) < Math.abs(a[b] - v)) b = i; return b; }
    private static int nearest(int[] a, int v) { int b = 0; for (int i = 0; i < a.length; i++) if (Math.abs(a[i] - v) < Math.abs(a[b] - v)) b = i; return b; }
    private static String auSecs(int s) { return s < 60 ? s + " s" : s % 60 == 0 ? (s / 60) + " min" : (s / 60) + " min " + (s % 60) + " s"; }

    /** Extras > Games: things to do with other players. Auction: players pay you with /pay, the mod reads the chat. */
    private int gamesTab(int x, int y, int w) {
        Config.Auction a = Config.get().auction;
        y = header("#hammer", "Games", "Auction: auction the item in your hand - players pay you with /pay", x, y, w);
        boolean run = Auction.state == Auction.State.RUNNING;
        if (Ui.button(run ? "Open auction" : "Start auction with the item in your hand", x, y, w, 18, true)) {
            if (run || Auction.begin(minecraft)) after = () -> de.xletxzx.visuals.V.setScreen(minecraft, new AuctionScreen(0));
            else { toast = "Hold the item you want to auction in your hand"; toastUntil = System.currentTimeMillis() + 2000; }
        }
        y += 24;
        int hw = (w - 6) / 2;
        if (Ui.button("Giveaway", x, y, hw, 18, false)) after = () -> de.xletxzx.visuals.V.setScreen(minecraft, new AuctionScreen(1));
        if (Ui.button("Chat minigames", x + hw + 6, y, w - hw - 6, 18, false)) after = () -> de.xletxzx.visuals.V.setScreen(minecraft, new AuctionScreen(2));
        y += 24;
        if (Auction.state == Auction.State.ENDED) {
            if (Ui.button("Show the last auction", x, y, w, 16, false)) after = () -> de.xletxzx.visuals.V.setScreen(minecraft, new AuctionScreen(0));
            y += 22;
        }
        Ui.text(Ui.fit("Works on every server: the payment messages in the chat are read, whatever colours or letters they use.", w), x, y, Ui.muted()); y += 14;

        y = section("Auction", x, y, w);
        int si = sl("aust", "Start price", Auction.money(a.start), x, y, w, nearest(PRICES, a.start), 0, PRICES.length - 1); a.start = PRICES[si]; y += 28;
        int ri = sl("aust2", "Raise at least", Auction.money(a.step), x, y, w, nearest(PRICES, a.step), 1, PRICES.length - 1); a.step = PRICES[Math.max(1, ri)]; y += 28;
        int ti = sl("autime", "Time", auSecs(a.seconds), x, y, w, nearest(TIMES, a.seconds), 0, TIMES.length - 1); a.seconds = TIMES[ti]; y += 28;
        a.snipe = sl("ausn", "Anti-Snipe", a.snipe == 0 ? "off" : "+" + a.snipe + " s", x, y, w, a.snipe, 0, 30); y += 30;
        a.stack = togD("Stacking", "Several payments of one player are added up. Off: only the biggest payment counts.", x, y, w, a.stack); y += 34;
        a.hud = togD("Show on screen", "A small line at the top with the time and the highest bid while the window is closed.", x, y, w, a.hud); y += 34;
        return y + 6;
    }

    /** Extras > Chat Heads: the mod icon in the chat on / off, your own Minecraft head in front of your chat lines. */
    private int chatHeadsTab(int x, int y, int w) {
        Config.ChatHeads c = Config.get().chatHeads;
        y = header("#smile", "Chat Heads", "What stands in front of names in the chat", x, y, w);
        c.star = togD("Mod icon in the chat", "The star in front of chat lines of players who use the mod (you too).", x, y, w, c.star); y += 34;
        c.ownHead = togD("Your own head", "Your Minecraft head in front of your own chat lines - only on your screen.", x, y, w, c.ownHead); y += 34;
        return y + 6;
    }

    /** Extras > Cleaner Hit: the hit swing of Bedrock Edition in first person. */
    private int cleanerHitTab(int x, int y, int w) {
        Config.CleanerHit c = Config.get().chit;
        y = header("#swords", "Cleaner Hit", "The hit swing of Bedrock Edition", x, y, w);
        c.on = togD("Enable Cleaner Hit", "The selected items swing like in Bedrock: the flat side turns to you and the tip goes up, no Java chop.", x, y, w, c.on); y += 34;
        if (!c.on) return y + 6;
        c.strength = twSlider("chs", "  Strength", " %", x, y, w, c.strength, 20, 200); y += 26;
        return itemPicker("chit", c.items, x, y, w);
    }

    /** Extras > Icon: pick the mod icon - it is used everywhere in your game (menu, title screen, window, next to names). */
    private int iconTab(int x, int y, int w) {
        y = header("#star", "Icon", "Pick your mod icon - it is used everywhere in your game", x, y, w);
        int old = Config.get().icon;
        int now = modes(new String[]{"Star", "Star with hat"}, old == 1 ? 1 : 0, x, y, w); y += 24;
        if (now != old) Config.get().icon = now;
        int sz = Math.min(64, (w - 12) / 2), gap = (w - 2 * sz) / 3;
        for (int i = 0; i < 2; i++) {
            int ix = x + gap + i * (sz + gap);
            boolean sel = Config.get().icon == i;
            Ui.g.fill(ix - 3, y - 3, ix + sz + 3, y + sz + 3, sel ? 0x55FFC83D : 0x22FFFFFF);
            Ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, net.minecraft.resources.Identifier.fromNamespaceAndPath("xletxzx", i == 1 ? "icon_hat.png" : "icon.png"),
                ix, y, 0f, 0f, sz, sz, 256, 256, 256, 256);
        }
        y += sz + 10;
        Ui.text(Ui.fit("Shown in the menu, on the title screen, in the window and next to your name. The window icon changes after a restart.", w), x, y, Ui.muted());
        return y + 20;
    }

    private int glowHandsTab(int x, int y, int w) {
        Config.GlowH g = Config.get().glowH;
        y = header("#atom", "Glow outline", "A glowing line around the items and blocks in your hands", x, y, w);
        g.on = togD("Glow outline", "Only in first person and only on your screen. Hold an item: you see it live behind the menu.", x, y, w, g.on); y += 34;

        y = section("Which hand", x, y, w);
        g.main = tog("Main hand", x, y, w, g.main); y += 20;
        g.off = tog("Other hand (totem ...)", x, y, w, g.off); y += 20;
        g.shield = tog("The shield too", x, y, w, g.shield); y += 26;

        y = section("Which items", x, y, w);
        g.onlyPicked = modes(new String[]{"Every item", "Only picked items"}, g.onlyPicked ? 1 : 0, x, y, w) == 1; y += 24;
        Ui.text(Ui.fit("Click an item to pick it - then you can give it its own colour and line.", w), x, y, Ui.muted()); y += 14;
        y = glowItems(g, x, y, w);

        y = section("Line (all items without an own look)", x, y, w);
        g.width = sl("ghw", "Line width", g.width + " px", x, y, w, g.width, 1, 8); y += 28;
        g.glow = sl("ghg", "Glow around the line", g.glow == 0 ? "off" : g.glow + " px", x, y, w, g.glow, 0, 16); y += 32;

        y = section("Colour", x, y, w);
        g.rainbow = tog("Rainbow", x, y, w, g.rainbow); y += 22;
        if (g.rainbow) { g.speed = sl("ghs", "Rainbow speed", g.speed + " %", x, y, w, g.speed, 5, 200); return y + 34; }
        g.two = tog("Own colour for the other hand", x, y, w, g.two); y += 24;
        g.color = Ui.colorEditor("ghc", x, y, w, g.color); y += 128;
        if (g.two) {
            Ui.text("Other hand", x, y, Ui.muted()); y += 13;
            g.color2 = Ui.colorEditor("ghc2", x, y, w, g.color2); y += 128;
        }
        return y + 6;
    }

    /** The picked item of Glow Hands that is changed right now. */
    private static String glowSel = "";
    private static String glowQ = "\u0000", glowLang = "";
    private static List<DropTweaks.Entry> glowHits = List.of();
    private String glowTip;

    /** Glow Hands: hotbar, picked items with their own look, and every item of the game with a search. */
    private int glowItems(Config.GlowH g, int x, int y, int w) {
        if (g.items == null) g.items = new java.util.LinkedHashMap<>();
        glowTip = null;
        int cell = 22, cols = Math.max(1, w / cell);
        List<DropTweaks.Entry> all = DropTweaks.all();
        if (minecraft.player != null) {
            Ui.text("Your hotbar", x, y, Ui.muted()); y += 12;
            for (int i = 0; i < 9; i++) {
                ItemStack s = minecraft.player.getInventory().getItem(i);
                glowCell(g, s, s.isEmpty() ? "" : s.getHoverName().getString(), x + i * cell, y);
            }
            y += cell + 6;
        }
        DropTweaks.Entry now = null;
        if (!g.items.isEmpty()) {
            Ui.text("Picked - click one to change it", x, y, Ui.muted()); y += 12;
            int i = 0;
            for (DropTweaks.Entry e : all) {
                if (!g.items.containsKey(e.id())) continue;
                if (e.id().equals(glowSel)) now = e;
                glowCell(g, e.stack(), e.name(), x + (i % cols) * cell, y + (i / cols) * cell);
                i++;
            }
            y += (i + cols - 1) / cols * cell + 6;
        }
        Config.GlowItem it = now == null ? null : g.items.get(glowSel);
        if (it != null) {   // the chosen item: its own look
            int top = y, ix = x + 8, iw = w - 16;
            Ui.rrect(x, top, w, glowBoxH, Ui.corner(6), Ui.alpha(0xFFFFFFFF, 14));
            y += 8;
            Ui.g.renderItem(now.stack(), ix, y - 2);
            Ui.text(Ui.fit(now.name(), iw - 100), ix + 22, y + 3, Ui.text());
            boolean remove = Ui.button("Remove", ix + iw - 66, y - 1, 66, 16, false);
            y += 22;
            boolean was = it.own;
            it.own = togD("Own look for this item", "Off = it looks like all the others.", ix, y, iw, it.own); y += 30;
            if (it.own && !was && it.color == 0xFFFF2BD6) { it.color = g.color; it.width = g.width; it.glow = g.glow; }   // starts like the others
            if (it.own) {
                it.width = sl("gi_w", "Line width", it.width + " px", ix, y, iw, it.width, 1, 8); y += 28;
                it.glow = sl("gi_g", "Glow around the line", it.glow == 0 ? "off" : it.glow + " px", ix, y, iw, it.glow, 0, 16); y += 28;
                it.rainbow = tog("Rainbow", ix, y, iw, it.rainbow); y += 22;
                if (it.rainbow) { it.speed = sl("gi_s", "Rainbow speed", it.speed + " %", ix, y, iw, it.speed, 5, 200); y += 28; }
                else { it.color = Ui.colorEditor("gi_c" + glowSel, ix, y, iw, it.color); y += 128; }
            }
            y += 4;
            glowBoxH = y - top;
            y += 8;
            if (remove) { g.items.remove(glowSel); glowSel = ""; }
        }
        ctx("glowh", "Search an item...", x, y, w);
        y += 24;
        String q = "glowh".equals(ctxId) ? itemQ.trim().toLowerCase(java.util.Locale.ROOT).replace('_', ' ') : "";
        String lang = minecraft.options.languageCode;
        if (!q.equals(glowQ) || !lang.equals(glowLang)) {
            glowQ = q; glowLang = lang;
            List<DropTweaks.Entry> l = new ArrayList<>();
            for (DropTweaks.Entry e : all) if (e.find().contains(q)) l.add(e);
            glowHits = l;
        }
        // all items are many: closed until you search or open them
        boolean open = !q.isEmpty() || fold("ghall", "All items", x, y, w, 0);
        if (q.isEmpty()) y += 22;
        if (open) {
            if (glowHits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
            for (int i = 0; i < glowHits.size(); i++) {
                int cy = y + (i / cols) * cell;
                if (cy + cell < viewTop || cy > viewBot) continue;
                DropTweaks.Entry e = glowHits.get(i);
                glowCell(g, e.stack(), e.name(), x + (i % cols) * cell, cy);
            }
            y += (glowHits.size() + cols - 1) / cols * cell + 4;
        }
        if (glowTip != null) {
            int tw = Ui.w(glowTip) + 10, tx = Math.max(x, Math.min(x + w - tw, Ui.mx - tw / 2)), ty = Ui.my - 20 < viewTop ? Ui.my + 14 : Ui.my - 20;
            Ui.rrect(tx, ty, tw, 15, 4, 0xF00B0D14);
            Ui.text(glowTip, tx + 5, ty + 4, 0xFFFFFFFF);
        }
        return y + 4;
    }

    private int glowBoxH = 60;

    /** One item: a click picks it, a click on a picked one opens its look. */
    private void glowCell(Config.GlowH g, ItemStack s, String name, int x, int y) {
        boolean hv = Ui.hover(x, y, 20, 20);
        String id = s.isEmpty() ? null : DropTweaks.key(s);
        Config.GlowItem it = id == null ? null : g.items.get(id);
        Ui.rrect(x, y, 20, 20, Ui.corner(5), it != null ? Ui.alpha(Ui.accent(), hv ? 130 : 95) : hv && id != null ? Ui.alpha(0xFFFFFFFF, 46) : Ui.surface2());
        if (id == null) return;
        if (it != null && id.equals(glowSel)) Ui.border(x, y, 20, 20, 0xFFFFFFFF);
        Ui.g.renderItem(s, x + 2, y + 2);
        if (it != null && it.own) Ui.rrect(x + 14, y + 14, 5, 5, 2, 0xFF000000 | (it.rainbow ? Ui.rainbow(0) : it.color));   // its own colour
        if (hv) glowTip = name;
        if (hv && Ui.pressed) {
            Ui.pressed = false;
            if (it == null) g.items.put(id, new Config.GlowItem());
            glowSel = id;
        }
    }

    // ================================================================ INVSEE COUNTER
    private int invseeTab(int x, int y, int w) {
        Config.Invsee c = Config.get().invsee;
        y = header("#folder", "Invsee Counter", "/invsee and you see at once how many of your items a player has", x, y, w);
        c.on = togD("Invsee Counter", "Type /invsee <player> - the list is on the left of the window. For every server where you may use it.", x, y, w, c.on); y += 34;

        // preview with your look
        int ph = Math.max(60, Math.min(150, (int) (Math.min(6, c.items.size()) * (c.icons ? 18 : 12) * Math.min(1.6f, c.size / 100f)) + 24));
        Ui.g.fillGradient(x, y, x + w, y + ph, 0xFF0B0E1E, 0xFF1A1530);
        Ui.border(x, y, w, ph, 0x33FFFFFF);
        int gx = x + w - Math.min(176, w / 3), gy = y + 10;
        Ui.rrect(gx, gy, x + w - 10 - gx, ph - 20, 3, 0xFFC6C6C6);   // the window
        for (int sy = gy + 6; sy + 16 < gy + ph - 24; sy += 18) for (int sx = gx + 6; sx + 16 < x + w - 14; sx += 18) Ui.fill(sx, sy, 16, 16, 0xFF8B8B8B);
        if (c.items.isEmpty()) Ui.text("Pick items below", x + 10, y + ph / 2 - 4, Ui.muted());
        else {
            java.util.Map<String, Integer> n = new java.util.HashMap<>();
            int[] some = {128, 7, 1, 0, 24, 64};
            int i = 0;
            Config.Invsee shown = c;
            if (c.items.size() > 6) { shown = new com.google.gson.Gson().fromJson(new com.google.gson.Gson().toJson(c), Config.Invsee.class); shown.items = new java.util.LinkedHashSet<>(new ArrayList<>(c.items).subList(0, 6)); }
            for (String id : shown.items) n.put(id, some[i++ % some.length]);
            Ui.g.enableScissor(x + 1, y + 1, x + w - 1, y + ph - 1);
            int[] o = Tone.begin(INVSEE);
            InvseeCounter.list(Ui.g, font, shown, n, x + 10, y + ph / 2, gx - x - 16, Math.min(1.6f, c.size / 100f));
            Tone.end(o);
            Ui.g.disableScissor();
        }
        y += ph + 8;

        y = section("Items", x, y, w);
        y = pickGrid(c.items, "invsee", x, y, w);

        y = section("Size and place", x, y, w);
        c.size = sl("ivs", "Size", c.size + " %", x, y, w, c.size, 50, 400); y += 28;
        c.x = sl("ivx", "Left / right", c.x + " px", x, y, w, c.x, 0, 400); y += 28;
        c.y = sl("ivy", "Up / down", String.valueOf(c.y), x, y, w, c.y, -200, 200); y += 28;
        c.fit = togD("Never cover the window", "Gets smaller by itself when there is not enough room on the left.", x, y, w, c.fit); y += 30;

        y = section("What you see", x, y, w);
        c.icons = tog("Item pictures", x, y, w, c.icons); y += 20;
        c.names = tog("Item names", x, y, w, c.names); y += 24;
        c.zero = togD("Also items with 0", "Off = only what the player really has.", x, y, w, c.zero); y += 30;
        c.stacks = togD("Show stacks", "130 (2x64 + 2) instead of 130.", x, y, w, c.stacks); y += 30;
        c.shadow = tog("Text shadow", x, y, w, c.shadow); y += 22;
        c.bg = tog("Background", x, y, w, c.bg); y += 22;
        if (c.bg) { c.bgAlpha = sl("iva", "Background opacity", c.bgAlpha + " %", x, y, w, c.bgAlpha, 5, 100); y += 28; }

        y = section("Colours", x, y, w);
        c.nameColor = colourRow("ivc1", "Name", c.nameColor, x, y, w); y = nextY;
        c.countColor = colourRow("ivc2", "Number", c.countColor, x, y, w); y = nextY;
        if (c.zero) { c.zeroColor = colourRow("ivc3", "Number when it is 0", c.zeroColor, x, y, w); y = nextY; }
        if (c.bg) { c.bgColor = colourRow("ivc4", "Background colour", c.bgColor, x, y, w); y = nextY; }

        y = section("What is counted", x, y, w);
        c.boxes = togD("Look into shulker boxes", "Items inside of shulker boxes count, too.", x, y, w, c.boxes); y += 30;
        c.ender = togD("Ender chests too", "Also after /endersee, /ecsee, /ec ...", x, y, w, c.ender); y += 30;
        c.every = togD("In every chest", "Counts in every chest, barrel or shulker box you open, not only after /invsee.", x, y, w, c.every); y += 34;
        if (Ui.button("Reset the look (keeps your items)", x, y, w, 16, false)) {
            Config.Invsee n = new Config.Invsee(); n.on = c.on; n.items = c.items; Config.get().invsee = n; toast("Invsee Counter reset.");
        }
        return y + 28;
    }

    private static String pickQ = "\u0000", pickLang = "", pickCtx = "";
    private static List<DropTweaks.Entry> pickHits = List.of();

    /** Items to click on and off: your hotbar, the picked ones, and every item of the game with a search. */
    private int pickGrid(Set<String> items, String ctxName, int x, int y, int w) {
        String tip = null;
        int cell = 22, cols = Math.max(1, w / cell);
        List<DropTweaks.Entry> all = DropTweaks.all();
        if (minecraft.player != null) {
            Ui.text("Your hotbar", x, y, Ui.muted()); y += 12;
            for (int i = 0; i < 9; i++) {
                ItemStack s = minecraft.player.getInventory().getItem(i);
                if (pickCell(s, x + i * cell, y, items)) tip = s.getHoverName().getString();
            }
            y += cell + 6;
        }
        if (!items.isEmpty()) {
            Ui.text("Picked - click to remove", x, y, Ui.muted()); y += 12;
            int i = 0;
            for (String id : new ArrayList<>(items)) {
                DropTweaks.Entry e = InvseeCounter.entry(id);
                if (e == null) continue;
                if (pickCell(e.stack(), x + (i % cols) * cell, y + (i / cols) * cell, items)) tip = e.name();
                i++;
            }
            y += (i + cols - 1) / cols * cell + 6;
        }
        ctx(ctxName, "Search an item...", x, y, w);
        y += 24;
        String q = ctxName.equals(ctxId) ? itemQ.trim().toLowerCase(java.util.Locale.ROOT).replace('_', ' ') : "";
        String lang = minecraft.options.languageCode;
        if (!q.equals(pickQ) || !lang.equals(pickLang) || !ctxName.equals(pickCtx)) {
            pickQ = q; pickLang = lang; pickCtx = ctxName;
            List<DropTweaks.Entry> l = new ArrayList<>();
            for (DropTweaks.Entry e : all) if (e.find().contains(q)) l.add(e);
            pickHits = l;
        }
        boolean open = !q.isEmpty() || fold("pick" + ctxName, "All items", x, y, w, 0);
        if (q.isEmpty()) y += 22;
        if (open) {
            if (pickHits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
            for (int i = 0; i < pickHits.size(); i++) {
                int cy = y + (i / cols) * cell;
                if (cy + cell < viewTop || cy > viewBot) continue;
                DropTweaks.Entry e = pickHits.get(i);
                if (pickCell(e.stack(), x + (i % cols) * cell, cy, items)) tip = e.name();
            }
            y += (pickHits.size() + cols - 1) / cols * cell + 4;
        }
        if (tip != null) {
            int tw = Ui.w(tip) + 10, tx = Math.max(x, Math.min(x + w - tw, Ui.mx - tw / 2)), ty = Ui.my - 20 < viewTop ? Ui.my + 14 : Ui.my - 20;
            Ui.rrect(tx, ty, tw, 15, 4, 0xF00B0D14);
            Ui.text(tip, tx + 5, ty + 4, 0xFFFFFFFF);
        }
        return y + 4;
    }

    private boolean pickCell(ItemStack s, int x, int y, Set<String> items) {
        boolean hv = Ui.hover(x, y, 20, 20);
        String id = s.isEmpty() ? null : DropTweaks.key(s);
        boolean on = id != null && items.contains(id);
        Ui.rrect(x, y, 20, 20, Ui.corner(5), on ? Ui.alpha(Ui.accent(), hv ? 130 : 95) : hv && id != null ? Ui.alpha(0xFFFFFFFF, 46) : Ui.surface2());
        if (id == null) return false;
        Ui.g.renderItem(s, x + 2, y + 2);
        if (hv && Ui.pressed) { Ui.pressed = false; if (on) items.remove(id); else items.add(id); }
        return hv;
    }

    // ================================================================ DROP TWEAKS
    private static String dropQ = "\u0000", dropLang = "";
    private static List<DropTweaks.Entry> dropHits = List.of();

    /** Items that cannot be dropped: your hotbar, the picked ones and every item of the game, with a search. */
    private int dropTweaksTab(int x, int y, int w) {
        Config.DropT d = Config.get().dropT;
        Ui.text("Drop Tweaks", x, y, Ui.text());
        Ui.textR(d.items.size() + " picked", x + w, y, Ui.muted());
        y += 16;
        d.on = togD("Picked items cannot be dropped", "The drop key does nothing while you hold one of them.", x, y, w, d.on); y += 30;
        d.everywhere = togD("Also in an open inventory", "Off = in the inventory you can drop everything, also out of the hotbar.", x, y, w, d.everywhere); y += 30;
        d.lockInv = togD("Red lock in the inventory", "A small red lock on picked items in every open inventory.", x, y, w, d.lockInv); y += 30;
        d.lockHotbar = togD("Red lock in the hotbar", "A small red lock on picked items in your hotbar.", x, y, w, d.lockHotbar); y += 30;

        String tip = null;
        int cell = 22, cols = Math.max(1, w / cell);
        if (minecraft.player != null) {
            y = section("Your hotbar", x, y, w);
            for (int i = 0; i < 9; i++) {
                ItemStack s = minecraft.player.getInventory().getItem(i);
                if (dropCell(s, x + i * cell, y, d.items)) tip = s.getHoverName().getString();
            }
            y += cell + 8;
        }
        List<DropTweaks.Entry> all = DropTweaks.all();
        if (!d.items.isEmpty()) {
            y = section("Picked", x, y, w);
            int i = 0;
            for (DropTweaks.Entry e : all) {
                if (!d.items.contains(e.id())) continue;
                if (dropCell(e.stack(), x + (i % cols) * cell, y + (i / cols) * cell, d.items)) tip = e.name();
                i++;
            }
            y += (i + cols - 1) / cols * cell + 4;
            if (Ui.button("Remove all", x, y, 90, 16, false)) d.items.clear();
            y += 24;
        }
        y = section("All items", x, y, w);
        ctx("dropt", "Search an item...", x, y, w);
        y += 24;
        String q = "dropt".equals(ctxId) ? itemQ.trim().toLowerCase(java.util.Locale.ROOT).replace('_', ' ') : "";
        String lang = minecraft.options.languageCode;
        if (!q.equals(dropQ) || !lang.equals(dropLang)) {
            dropQ = q; dropLang = lang;
            List<DropTweaks.Entry> l = new ArrayList<>();
            for (DropTweaks.Entry e : all) if (e.find().contains(q)) l.add(e);
            dropHits = l;
        }
        if (dropHits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
        for (int i = 0; i < dropHits.size(); i++) {
            int cy = y + (i / cols) * cell;
            if (cy + cell < viewTop || cy > viewBot) continue;   // only what is on the screen
            DropTweaks.Entry e = dropHits.get(i);
            if (dropCell(e.stack(), x + (i % cols) * cell, cy, d.items)) tip = e.name();
        }
        y += (dropHits.size() + cols - 1) / cols * cell + 10;
        if (tip != null) {   // name of the item under the mouse
            int tw = Ui.w(tip) + 10, tx = Math.max(x, Math.min(x + w - tw, Ui.mx - tw / 2)), ty = Ui.my - 20 < viewTop ? Ui.my + 14 : Ui.my - 20;
            Ui.rrect(tx, ty, tw, 15, 4, 0xF00B0D14);
            Ui.text(tip, tx + 5, ty + 4, 0xFFFFFFFF);
        }
        return y;
    }

    private static List<DropTweaks.Entry> chitHits = List.of();
    private static String chitQ = null, chitLang = "";
    private static boolean chitOnlySel = false;

    private static int countSel(java.util.Set<String> set, String q) {
        int n = 0;
        for (DropTweaks.Entry e : DropTweaks.all()) if (set.contains(e.id()) && e.find().contains(q)) n++;
        return n;
    }

    /** Your hotbar, the picked items and every item of the game with a search: click an item to pick it or not. */
    private int itemPicker(String id, java.util.Set<String> set, int x, int y, int w) {
        String tip = null;
        int cell = 22, cols = Math.max(1, w / cell);
        List<DropTweaks.Entry> all = DropTweaks.all();
        y = section("Cleaner Hit Items", x, y, w);
        Ui.textR(set.size() + " selected", x + w, y - 14, Ui.muted());
        ctx(id, "Search an item...", x, y, w);
        y += 24;
        String q = id.equals(ctxId) ? itemQ.trim().toLowerCase(java.util.Locale.ROOT).replace('_', ' ') : "";
        // Select All / Select None / Show Selected
        int bw = Math.min(110, (w - 8) / 3);
        boolean changed = false;
        if (Ui.button("Select All", x, y, bw, 16, false)) {
            if (q.isEmpty()) for (DropTweaks.Entry e : all) set.add(e.id());
            else for (DropTweaks.Entry e : chitHits) set.add(e.id());   // with a search: only what was found
            changed = true;
        }
        if (Ui.button("Select None", x + bw + 4, y, bw, 16, false)) {
            if (q.isEmpty()) set.clear();
            else for (DropTweaks.Entry e : chitHits) set.remove(e.id());
            changed = true;
        }
        if (Ui.button("Show Selected", x + 2 * (bw + 4), y, bw, 16, chitOnlySel)) { chitOnlySel = !chitOnlySel; changed = true; }
        y += 22;
        String lang = minecraft.options.languageCode;
        if (changed || !q.equals(chitQ) || !lang.equals(chitLang) || chitOnlySel && chitHits.size() != countSel(set, q)) {
            chitQ = q; chitLang = lang;
            List<DropTweaks.Entry> l = new ArrayList<>();
            for (DropTweaks.Entry e : all) if (e.find().contains(q) && (!chitOnlySel || set.contains(e.id()))) l.add(e);
            chitHits = l;
        }
        Ui.text(set.size() + " of " + all.size() + " selected  |  Results: " + chitHits.size(), x, y, Ui.muted());
        y += 14;
        if (chitHits.isEmpty()) { Ui.text("Nothing found.", x, y + 2, Ui.muted()); y += 20; }
        for (int i = 0; i < chitHits.size(); i++) {
            int cy = y + (i / cols) * cell;
            if (cy + cell < viewTop || cy > viewBot) continue;   // only what is on the screen
            DropTweaks.Entry e = chitHits.get(i);
            if (dropCell(e.stack(), x + (i % cols) * cell, cy, set)) tip = e.name();
        }
        y += (chitHits.size() + cols - 1) / cols * cell + 10;
        if (tip != null) {   // name of the item under the mouse
            int tw = Ui.w(tip) + 10, tx = Math.max(x, Math.min(x + w - tw, Ui.mx - tw / 2)), ty = Ui.my - 20 < viewTop ? Ui.my + 14 : Ui.my - 20;
            Ui.rrect(tx, ty, tw, 15, 4, 0xF00B0D14);
            Ui.text(tip, tx + 5, ty + 4, 0xFFFFFFFF);
        }
        return y;
    }

    /** One item to click on or off. Returns true while the mouse is on it. */
    private boolean dropCell(ItemStack s, int x, int y, java.util.Set<String> set) {
        boolean hv = Ui.hover(x, y, 20, 20);
        String id = s.isEmpty() ? null : DropTweaks.key(s);
        boolean on = id != null && set.contains(id);
        Ui.rrect(x, y, 20, 20, Ui.corner(5), on ? Ui.alpha(Ui.accent(), hv ? 130 : 95) : hv && id != null ? Ui.alpha(0xFFFFFFFF, 46) : Ui.surface2());
        if (id == null) return false;
        Ui.g.renderItem(s, x + 2, y + 2);
        if (hv && Ui.pressed) { Ui.pressed = false; if (on) set.remove(id); else set.add(id); }
        return hv;
    }

    // ================================================================ DURABILITY GUARD    /** Tools, weapons and armour you can add with one click. */
    private static final String[] DUR_QUICK = {"netherite_sword", "netherite_pickaxe", "netherite_axe", "netherite_shovel", "netherite_hoe",
        "mace", "netherite_spear", "trident", "bow", "crossbow", "shield", "elytra", "diamond_sword", "diamond_pickaxe", "diamond_axe",
        "diamond_shovel", "netherite_helmet", "netherite_chestplate", "netherite_leggings", "netherite_boots", "shears", "flint_and_steel", "fishing_rod"};

    private int duraTab(int x, int y, int w) {
        Config.DurGuard d = Config.get().dur;
        y = header("#hammer", "Durability Guard", "Your good items never break by accident", x, y, w);
        d.on = togD("Durability Guard", "Chosen items cannot mine, hit or be used when their durability is too low.", x, y, w, d.on); y += 30;
        d.warn = togD("Show a warning", "A short message above the hotbar when an item is blocked.", x, y, w, d.warn); y += 30;
        d.sound = togD("Warning sound", "A short bell when an item is blocked.", x, y, w, d.sound); y += 30;
        y = section("What is blocked", x, y, w);
        d.hit = togD("Hitting and mining", "No hits and no breaking blocks with the item.", x, y, w, d.hit); y += 30;
        d.use = togD("Using", "No right click with the item (bow, shield, rod ...).", x, y, w, d.use); y += 30;
        d.start = sl("durst", "Limit for newly added items", d.start + " %", x, y, w, d.start, 1, 50); y += 30;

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
            if (hv && Ui.pressed) { Ui.pressed = false; if (has) d.items.remove(id); else d.items.put(id, d.start); }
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
                d.items.putIfAbsent(k, d.start);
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
                if (Ui.button(has ? "Added" : "Add", x + w - 56, y + 1, 52, 18, has) && !has) { d.items.put(path, d.start); itemQ = ""; }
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
        y = header("#shield", "Shield Status", "Your shield shows with its colour if it is ready", x, y, w);
        c.on = togD("Shield Status", "Colours your own shield in first person. How strong: Opacity at the top.", x, y, w, c.on); y += 30;
        c.fade = togD("Fade over cooldown", "The colour gets weaker the sooner the shield is back.", x, y, w, c.fade); y += 30;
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
        y = header("#wind", "Motion Blur", "The picture smears a little when you look around", x, y, w);
        c.blurOn = togD("Motion Blur", "Softer movement on your screen.", x, y, w, c.blurOn); y += 30;
        c.blur = sl("blurv", "Strength", (c.blur * 20) + " %", x, y, w, c.blur, 1, 5); y += 30;
        y = section("When", x, y, w);
        c.blurFast = togD("Only when you are fast", "Only while you sprint or fly.", x, y, w, c.blurFast); y += 30;
        c.blurMenus = togD("Also in menus", "Off = no blur while a menu or an inventory is open.", x, y, w, c.blurMenus); y += 34;
        if (Ui.button("Reset Motion Blur", x, y, w, 16, false)) { c.blur = 3; c.blurFast = false; c.blurMenus = true; toast("Motion Blur reset."); }
        return y + 28;
    }

    private int satTab(int x, int y, int w) {
        Config.Post c = Config.get().post;
        y = header("#palette", "Colour Saturation", "Stronger or weaker colours in the whole game", x, y, w);
        c.satOn = togD("Colour Saturation", "100 % = normal, 0 % = black and white.", x, y, w, c.satOn); y += 30;
        c.sat = sl("satv", "Saturation", (c.sat * 25) + " %", x, y, w, c.sat, 0, 8); y += 30;
        c.satMenus = togD("Also in menus", "Off = normal colours while a menu or an inventory is open.", x, y, w, c.satMenus); y += 34;
        if (Ui.button("Reset", x, y, w, 16, false)) { c.sat = 4; c.satOn = false; c.satMenus = true; toast("Saturation reset."); }
        return y + 28;
    }

    // ================================================================ ITEM PHYSICS
    private int physTab(int x, int y, int w) {
        Config.Phys c = Config.get().phys;
        y = header("#box", "Item Physics", "Dropped items lie on the ground instead of floating", x, y, w);
        c.on = togD("Item Physics", "Only on your screen.", x, y, w, c.on); y += 30;
        c.size = sl("phsz", "Size", c.size + " %", x, y, w, c.size, 30, 300); y += 30;
        y = section("On the ground", x, y, w);
        c.flat = togD("Lay items flat on the ground", "Off = they float and spin like in Minecraft, only with your size.", x, y, w, c.flat); y += 30;
        if (c.flat) {
            c.turn = togD("Every item turned differently", "Off = all items point in the same direction.", x, y, w, c.turn); y += 30;
            c.upright = togD("Blocks stand upright", "Off = blocks lie on their side.", x, y, w, c.upright); y += 30;
        }
        if (Config.get().loot.on) { Ui.text(Ui.fit("Fancy Loot (Item drops) is on and is used instead of Item Physics.", w), x, y, Ui.accent()); y += 16; }
        y += 4;
        if (Ui.button("Reset Item Physics", x, y, w, 16, false)) { boolean on = c.on; Config.get().phys = new Config.Phys(); Config.get().phys.on = on; toast("Item Physics reset."); }
        return y + 28;
    }

    // ================================================================ FANCY LOOT
    static final String[] LOOT_STYLES = {"Normal", "2D (turns to you)", "2D spinning", "Lying flat", "Standing still", "Flat tiles"};
    private static final String[] LOOT_INFO = {
        "Like Minecraft: spins and bobs - only size and speed change.",
        "A flat picture like in the inventory that always faces you, does not move.",
        "A flat picture that spins and bobs.",
        "Items lie flat on the ground, each turned a bit differently.",
        "Items stand still: no spinning, no bobbing.",
        "Paper thin tiles lying on the ground."};

    private int lootTab(int x, int y, int w) {
        Config.Loot l = Config.get().loot;
        Ui.text("Fancy Loot", x, y, Ui.text());
        y += 12;
        Ui.text("How dropped items look on the ground (only on your screen).", x, y, Ui.muted());
        y += 16;
        l.on = togD("Fancy Loot", "Pick how items on the ground look.", x, y, w, l.on); y += 32;
        // style tiles: one click picks a style
        int cols = 3, gap = 4, bw = (w - gap * (cols - 1)) / cols;
        for (int i = 0; i < LOOT_STYLES.length; i++) {
            int bx = x + (i % cols) * (bw + gap), by = y + (i / cols) * 22;
            if (Ui.button(Ui.fit(LOOT_STYLES[i], bw - 6), bx, by, bw, 18, l.style == i)) l.style = i;
        }
        y += ((LOOT_STYLES.length + cols - 1) / cols) * 22 + 2;
        Ui.text(LOOT_INFO[Math.max(0, Math.min(LOOT_INFO.length - 1, l.style))], x, y, Ui.muted()); y += 18;
        l.size = sl("lts", "Size", l.size + " %", x, y, w, l.size, 30, 300); y += 28;
        if (l.style == 0 || l.style == 2) { l.speed = sl("ltp", "Spin speed", l.speed + " %", x, y, w, l.speed, 0, 300); y += 28; }
        if (Config.get().phys.on) { Ui.text("Fancy Loot is used instead of Item Physics while it is on.", x, y, Ui.muted()); y += 14; }
        if (Ui.button("Reset Fancy Loot", x, y + 4, w, 16, false)) { Config.get().loot = new Config.Loot(); toast("Fancy Loot reset."); }
        return y + 30;
    }

    // ================================================================ ITEM DROPS (Glow Items + Fancy Loot)
    private static int dropSub = 0;

    private int dropsTab(int x, int y, int w) {
        Ui.text("Item drops", x, y, Ui.text());
        y += 12;
        Ui.text("Everything about items lying on the ground: outlines and how they look.", x, y, Ui.muted());
        y += 16;
        int bw = (w - 4) / 2;
        if (Ui.button("Glow Items", x, y, bw, 20, dropSub == 0)) { dropSub = 0; scroll = 0; }
        if (Ui.button("Fancy Loot", x + bw + 4, y, bw, 20, dropSub == 1)) { dropSub = 1; scroll = 0; }
        y += 30;
        return dropSub == 0 ? glowTab(x, y, w) : lootTab(x, y, w);
    }

    // ================================================================ ANIMATIONS (like Not Enough Animations)
    private static List<String> neaAll;
    static String neaSel = "";
    private static String neaLastQ = "";
    private static int neaPage;
    private static boolean neaOnlySet;

    private static net.minecraft.world.item.Item itemOf(String path) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(path));
    }

    /** Tile for the item in one of your hands: click = choose it below. */
    private void neaHandTile(String label, net.minecraft.world.item.ItemStack st, int x, int y, int w) {
        boolean empty = st == null || st.isEmpty();
        String path = empty ? "" : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
        boolean hv = !empty && Ui.hover(x, y, w, 26), sel = !empty && path.equals(neaSel);
        Ui.card(x, y, w, 26, hv, sel);
        Ui.rrect(x + 4, y + 3, 20, 20, 4, Ui.alpha(0xFF000000, 90));
        if (!empty) Ui.g.renderItem(st, x + 6, y + 5);
        Ui.text(label, x + 30, y + 4, Ui.muted());
        Ui.text(Ui.fit(empty ? "Empty" : pretty(path), w - 36), x + 30, y + 15, empty ? Ui.muted() : Ui.text());
        if (hv && Ui.pressed) { Ui.pressed = false; neaSel = path; }
    }

    private int neaTab(int x, int y, int w) {
        Config.Nea n = Config.get().nea;
        if (n.poses == null) n.poses = Config.Nea.defaultPoses();
        Ui.text("Not Enough Animations", x, y, Ui.text());
        y += 12;
        Ui.text("Better third person animations for players (F5 and other players). Only on your screen.", x, y, Ui.muted());
        y += 16;
        n.on = tog("Enabled", x, y, w, n.on); y += 22;
        if (n.on) {   // live status: does it run, is a pose shown right now, did something go wrong?
            long now = System.currentTimeMillis();
            String icon, msg; int col;
            if (!Nea.lastError.isEmpty()) { icon = "cross"; col = 0xFFFF5C5C; msg = "Error: " + Nea.lastError + " (written to the log)"; }
            else if (now - Nea.lastRun > 2000) { icon = "warn"; col = 0xFFFFC94A; msg = "Not seen yet - press F5 (third person) to see your player"; }
            else if (now - Nea.lastPose < 1500) { icon = "check"; col = 0xFF4ADE80; msg = "Working - an animation is playing right now"; }
            else { icon = "check"; col = 0xFF4ADE80; msg = "Working - hold an item with a pose, eat, climb, ride or fall"; }
            Ui.rrect(x, y, w, 16, 4, Ui.alpha(col, 34));
            Icons.draw(Ui.g, icon, x + 5, y + 4, col);
            Ui.text(Ui.fit(msg, w - 20), x + 16, y + 4, col);
            y += 20;
        }
        Ui.text("You see it in third person (F5) and on other players.", x, y, Ui.muted());
        y += 14;

        // ---- items at the top: your hands, search, every item in a grid
        y = section("Items", x, y, w);
        net.minecraft.client.player.LocalPlayer pl = net.minecraft.client.Minecraft.getInstance().player;
        int hw = (w - 4) / 2;
        neaHandTile("Main hand", pl == null ? null : pl.getMainHandItem(), x, y, hw);
        neaHandTile("Offhand", pl == null ? null : pl.getOffhandItem(), x + hw + 4, y, w - hw - 4);
        y += 32;
        ctx("neaq", "Search any item...", x, y, w);
        y += 24;
        if (neaAll == null) {
            neaAll = new ArrayList<>();
            for (net.minecraft.resources.Identifier id : net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet())
                if (!id.getPath().equals("air")) neaAll.add(id.getPath());
            java.util.Collections.sort(neaAll);
        }
        String q = "neaq".equals(ctxId) ? itemQ.trim().toLowerCase().replace(' ', '_') : "";
        if (!q.equals(neaLastQ)) { neaLastQ = q; neaPage = 0; }
        // "All items": one pose for every item at once
        {
            boolean allSel = "*".equals(neaSel);
            String al = "All items" + (n.allPose > 0 ? ": " + Nea.POSES[Math.min(Nea.POSES.length - 1, n.allPose)] : "");
            if (Ui.button(al, x, y, w, 18, allSel || n.allPose > 0)) neaSel = allSel ? "" : "*";
            y += 24;
        }
        List<String> list = new ArrayList<>();
        for (String p : neaAll) {
            if (!q.isEmpty() && !p.contains(q)) continue;
            if (neaOnlySet && !n.poses.containsKey(p)) continue;
            list.add(p);
        }
        int cell = 22, cols = Math.max(1, w / cell), rows = 5, per = cols * rows;
        int pages = Math.max(1, (list.size() + per - 1) / per);
        neaPage = Math.max(0, Math.min(pages - 1, neaPage));
        String hovered = null;
        for (int i = 0; i < per && neaPage * per + i < list.size(); i++) {
            String p = list.get(neaPage * per + i);
            int cx = x + (i % cols) * cell, cy = y + (i / cols) * cell;
            boolean hv = Ui.hover(cx, cy, 20, 20), set = n.poses.containsKey(p);
            Ui.card(cx, cy, 20, 20, hv, p.equals(neaSel));
            net.minecraft.world.item.Item it = itemOf(p);
            if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), cx + 2, cy + 2);
            if (set) Ui.rrect(cx + 14, cy + 1, 5, 5, 2, Ui.accent());   // dot = this item has a pose
            if (hv) { hovered = p; if (Ui.pressed) { Ui.pressed = false; neaSel = p; } }
        }
        if (list.isEmpty()) Ui.text("Nothing found.", x, y + 4, Ui.muted());
        y += rows * cell + 2;
        Ui.text(Ui.fit(hovered != null ? pretty(hovered) : list.size() + " items", w), x, y, hovered != null ? Ui.text() : Ui.muted());
        y += 13;
        if (Ui.button("<", x, y, 24, 18, false) && neaPage > 0) neaPage--;
        Ui.textC((neaPage + 1) + " / " + pages, x + 54, y + 5, Ui.text());
        if (Ui.button(">", x + 84, y, 24, 18, false) && neaPage < pages - 1) neaPage++;
        if (Ui.button("Only set ones", x + w - 100, y, 100, 18, neaOnlySet)) { neaOnlySet = !neaOnlySet; neaPage = 0; }
        y += 26;

        // ---- the chosen item: pick its pose
        if ("*".equals(neaSel)) {   // the "All items" pose
            Ui.card(x, y, w, 62, false, false);
            Ui.rrect(x + 6, y + 6, 24, 24, 4, Ui.alpha(0xFF000000, 90));
            Ui.g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHEST), x + 10, y + 10);
            Ui.text("All items", x + 38, y + 8, Ui.text());
            Ui.text(Ui.fit("Every item without its own pose is held like this.", w - 44), x + 38, y + 19, Ui.muted());
            int bw = (w - 12 - 16) / 5;
            for (int i = 0; i < Nea.POSES.length; i++)
                if (Ui.button(i == 0 ? "Off" : Nea.POSES[i], x + 6 + i * (bw + 4), y + 38, bw, 18, n.allPose == i)) n.allPose = i;
            y += 70;
        } else if (!neaSel.isEmpty()) {
            Ui.card(x, y, w, 62, false, false);
            Ui.rrect(x + 6, y + 6, 24, 24, 4, Ui.alpha(0xFF000000, 90));
            net.minecraft.world.item.Item it = itemOf(neaSel);
            if (it != null) Ui.g.renderItem(new net.minecraft.world.item.ItemStack(it), x + 10, y + 10);
            Ui.text(pretty(neaSel), x + 38, y + 8, Ui.text());
            Ui.text("How do players hold it?", x + 38, y + 19, Ui.muted());
            int cur = n.poses.getOrDefault(neaSel, n.allPose);
            int bw = (w - 12 - 16) / 5;
            for (int i = 0; i < Nea.POSES.length; i++) {
                if (Ui.button(Nea.POSES[i], x + 6 + i * (bw + 4), y + 38, bw, 18, cur == i)) {
                    // "Normal" while "All items" is on: remember it, so this item stays normal
                    if (i == 0 && n.allPose == 0) n.poses.remove(neaSel); else n.poses.put(neaSel, i);
                }
            }
            y += 70;
        } else {
            Ui.text("Click an item (or your hand) to choose how it is held.", x, y, Ui.muted());
            y += 18;
        }

        y = section("Animations", x, y, w);
        n.held = togD("Item poses", "Items from the list above are held the way you chose.", x, y, w, n.held); y += 30;
        n.still = togD("Still hands while walking", "Arms that hold an item no longer swing when you walk. Empty hands stay normal.", x, y, w, n.still); y += 30;
        n.smooth = togD("Smooth", "Poses blend in and out instead of jumping.", x, y, w, n.smooth); y += 30;
        n.others = togD("Also on other players", "Off = only your own player gets the animations.", x, y, w, n.others); y += 30;
        n.eat = togD("Eating and drinking", "The hand goes to the mouth; food is chewed.", x, y, w, n.eat); y += 30;
        n.ladder = togD("Climbing ladders", "Arms and legs reach up one after another on ladders and vines.", x, y, w, n.ladder); y += 30;
        n.boat = togD("Rowing a boat", "Both hands on the paddles, they move while the boat moves.", x, y, w, n.boat); y += 30;
        n.horse = togD("Riding (reins)", "On horses, donkeys, mules and camels the hands hold the reins.", x, y, w, n.horse); y += 30;
        n.fall = togD("Falling", "When you fall from high up, the arms go up and flail.", x, y, w, n.fall); y += 30;
        if (Ui.button("Reset Animations", x, y + 4, w, 16, false)) { Config.get().nea = new Config.Nea(); neaSel = ""; toast("Animations reset."); }
        return y + 30;
    }

    // ================================================================ CLEAN F3
    private int f3Tab(int x, int y, int w) {
        Config.F3 c = Config.get().f3;
        y = header("#code", "Clean F3", "The debug screen (F3) tidy and in your colours", x, y, w);
        c.on = togD("Clean F3", "F3 is drawn in groups with your colours instead of grey boxes. Charts stay Minecraft's.", x, y, w, c.on); y += 30;

        y = section("Look", x, y, w);
        String[] st = {"Cards", "Lines", "No background"};
        int bw = (w - 8) / 3;
        for (int i = 0; i < 3; i++) if (Ui.button(st[i], x + i * (bw + 4), y, i == 2 ? w - 2 * (bw + 4) : bw, 18, c.style == i)) c.style = i;
        y += 26;
        c.bar = togD("Colour bar", "A thin bar in your colour next to every group.", x, y, w, c.bar); y += 30;
        c.shadow = togD("Text shadow", "Easier to read on bright worlds.", x, y, w, c.shadow); y += 30;
        c.compact = togD("Compact", "Less space between lines and groups.", x, y, w, c.compact); y += 30;
        c.onlyLeft = togD("Only the left side", "Hides the right side (Java, CPU, GPU, targeted block ...).", x, y, w, c.onlyLeft); y += 30;
        c.scale = sl("f3s", "Size", c.scale + " %", x, y, w, c.scale, 50, 150); y += 28;
        if (c.style != 2) { c.bgOpacity = sl("f3o", "Background", c.bgOpacity + " %", x, y, w, c.bgOpacity, 0, 100); y += 28; }

        y = section("Colours", x, y, w);
        c.rainbow = togD("Rainbow", "The names and the bar slowly go through the rainbow.", x, y, w, c.rainbow); y += 30;
        if (!c.rainbow) {
            Ui.text("Names", x, y + 4, Ui.muted());
            c.accent = swatches(x + 130, y, w - 130, c.accent); y += 20;
            if (fold("f3c1", "  More colours", x, y, w, c.accent)) { y += 22; c.accent = Ui.colorEditor("f3col1", x, y, w, c.accent); y += 132; } else y += 26;
        }
        Ui.text("Values", x, y + 4, Ui.muted());
        c.valueColor = swatches(x + 130, y, w - 130, c.valueColor); y += 20;
        if (fold("f3c2", "  More colours", x, y, w, c.valueColor)) { y += 22; c.valueColor = Ui.colorEditor("f3col2", x, y, w, c.valueColor); y += 132; } else y += 26;
        Ui.text("Other text", x, y + 4, Ui.muted());
        c.textColor = swatches(x + 130, y, w - 130, c.textColor); y += 20;
        if (fold("f3c3", "  More colours", x, y, w, c.textColor)) { y += 22; c.textColor = Ui.colorEditor("f3col3", x, y, w, c.textColor); y += 132; } else y += 26;
        if (c.style != 2) {
            Ui.text("Background", x, y + 4, Ui.muted());
            c.bgColor = swatches(x + 130, y, w - 130, c.bgColor); y += 20;
            if (fold("f3c4", "  More colours", x, y, w, c.bgColor)) { y += 22; c.bgColor = Ui.colorEditor("f3col4", x, y, w, c.bgColor); y += 132; } else y += 26;
        }
        if (Ui.button("Reset Clean F3", x, y + 4, w, 16, false)) { boolean was = c.on; Config.get().f3 = new Config.F3(); Config.get().f3.on = was; toast("Clean F3 reset."); }
        return y + 30;
    }

    // ================================================================ DISCONNECT COOLDOWN
    private int discTab(int x, int y, int w) {
        Config.Dc d = Config.get().dc;
        y = header("#door", "Disconnect Cooldown", "Never leave a server or your world by accident", x, y, w);
        d.on = togD("Disconnect Cooldown", "For \"Disconnect\" on servers and \"Save and Quit to Title\" in singleplayer.", x, y, w, d.on); y += 30;
        y = section("How it works", x, y, w);
        d.mode = modes(new String[]{"Click twice", "Countdown"}, d.mode, x, y, w); y += 26;
        if (d.mode == 0) {
            Ui.text(Ui.fit("The first click only shows \"Click again to leave\", the second one really leaves.", w), x, y, Ui.muted()); y += 16;
            d.wait = sl("dcw", "Time for the second click", d.wait + (d.wait == 1 ? " second" : " seconds"), x, y, w, d.wait, 1, 15); y += 28;
            d.sound = togD("Click sound", "A click at the first click.", x, y, w, d.sound); y += 30;
        } else {
            Ui.text(Ui.fit("The button is grey and counts down when the pause menu opens, then you can click it.", w), x, y, Ui.muted()); y += 16;
            d.secs = sl("dcs", "Countdown", d.secs + (d.secs == 1 ? " second" : " seconds"), x, y, w, d.secs, 1, 30); y += 28;
        }
        return y + 28;
    }

    // ================================================================ SECOND CHAT
    private static int scSel = 0;
    private static String scLive = "";

    /** id = scn<i> (name), scr<i>_<j> (rule text), scs<i>_<j> (rule server) */
    private static String scGet(String id) {
        try {
            Config.SChat c = Config.get().schat;
            if (id.startsWith("scn")) return c.wins.get(Integer.parseInt(id.substring(3))).name;
            if (id.startsWith("scr") || id.startsWith("scs")) {
                String[] p = id.substring(3).split("_");
                Config.SRule r = c.wins.get(Integer.parseInt(p[0])).rules.get(Integer.parseInt(p[1]));
                return id.startsWith("scr") ? r.text : r.server;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private static void scSet(String id, String t) {
        try {
            Config.SChat c = Config.get().schat;
            if (id.startsWith("scn")) { c.wins.get(Integer.parseInt(id.substring(3))).name = t.length() > 30 ? t.substring(0, 30) : t; return; }
            String[] p = id.substring(3).split("_");
            Config.SRule r = c.wins.get(Integer.parseInt(p[0])).rules.get(Integer.parseInt(p[1]));
            if (id.startsWith("scr")) r.text = t; else r.server = t.trim();
        } catch (Exception ignored) {}
    }

    /** A text box of the Second Chat page: the one you clicked takes typing, the others show their text. */
    private void scField(String id, String hint, String value, int x, int y, int w) {
        if (id.equals(scLive)) ctx(id, hint, x + 1, y + 1, w - 2);
        else if (fakeBox(value, hint, x + 1, y + 1, w - 2)) scLive = id;
    }

    private int schatTab(int x, int y, int w) {
        Config.SChat c = Config.get().schat;
        Ui.text("Second Chat", x, y, Ui.text());
        y += 12;
        Ui.text("Extra chat windows. Messages that match a window's rules are shown there.", x, y, Ui.muted());
        y += 16;
        c.on = tog("Enabled", x, y, w, c.on); y += 24;

        if (Ui.button("+  Add chat window", x, y, 150, 20, false)) {
            if (c.wins.size() >= 6) toast("6 chat windows at most");
            else {
                Config.SWin nw = new Config.SWin();
                nw.name = "Chat " + (c.wins.size() + 2);
                nw.rules.add(new Config.SRule());
                c.wins.add(nw); scSel = c.wins.size() - 1; c.on = true;
                scLive = "scr" + scSel + "_0";
                toast("Chat window made - add a rule (e.g. a word or a player)");
            }
        }
        y += 28;
        if (c.wins.isEmpty()) {
            Ui.text("No chat windows yet - click \"Add chat window\".", x, y, Ui.muted());
            return y + 30;
        }
        scSel = Math.max(0, Math.min(c.wins.size() - 1, scSel));
        // one button per window
        int tabs = c.wins.size(), tw = Math.min(110, (w - (tabs - 1) * 4) / tabs);
        for (int i = 0; i < tabs; i++) {
            String nm = c.wins.get(i).name == null || c.wins.get(i).name.isBlank() ? "Chat " + (i + 1) : c.wins.get(i).name;
            if (Ui.button(Ui.fit(nm, tw - 6), x + i * (tw + 4), y, tw, 18, i == scSel)) { scSel = i; scLive = ""; }
        }
        y += 26;

        int i = scSel;
        Config.SWin win = c.wins.get(i);
        y = section("Window", x, y, w);
        Ui.text("Name", x, y + 4, Ui.text());
        int bw2 = 60;
        scField("scn" + i, "Name of the chat", win.name, x + 50, y, w - 50 - bw2 * 2 - 8);
        if (Ui.button(win.visible ? "Shown" : "Hidden", x + w - bw2 * 2 - 4, y, bw2, 18, win.visible)) win.visible = !win.visible;
        if (Ui.button("Delete", x + w - bw2, y, bw2, 18, false)) {
            c.wins.remove(i); SecondChat.clear(); scSel = Math.max(0, i - 1); scLive = "";
            toast("Chat window deleted");
            return y + 30;
        }
        y += 26;
        win.width = sl("scw" + i, "Width", win.width + " px", x, y, w, win.width, 100, 500); y += 26;
        win.lines = sl("scl" + i, "Lines", String.valueOf(win.lines), x, y, w, win.lines, 3, 30); y += 26;
        win.bg = sl("scb" + i, "Background", win.bg + " %", x, y, w, win.bg, 0, 100); y += 26;
        win.fade = sl("scf" + i, "Messages fade after", win.fade == 0 ? "never" : win.fade + " s", x, y, w, win.fade, 0, 60); y += 26;
        win.removeFromMain = togD("Remove from normal chat", "Messages that go into this window are no longer in the normal chat.", x, y, w, win.removeFromMain); y += 30;
        win.time = tog("Show time [12:34]", x, y, w, win.time); y += 22;
        Ui.text("Move it: open the chat (T) and drag the window with the mouse.", x, y + 2, Ui.muted());
        if (Ui.button("Reset position", x + w - 100, y - 2, 100, 16, false)) { win.x = -1; win.y = -1; }
        y += 22;

        y = section("Rules (a message that matches one rule goes into this window)", x, y, w);
        int remove = -1;
        for (int j = 0; j < win.rules.size(); j++) {
            Config.SRule r = win.rules.get(j);
            Ui.rrect(x - 2, y - 2, w + 4, 48, 3, 0x22FFFFFF);
            String hint = r.mode == 2 ? "Player name" : r.mode == 3 ? "Regex, e.g. ^\\[Party\\]" : "Word or text, e.g. [Party]";
            scField("scr" + i + "_" + j, hint, r.text, x, y, w - 26);
            if (Ui.button("X", x + w - 22, y, 22, 18, false)) remove = j;
            int mw = 92;
            if (Ui.button(SecondChat.MODES[Math.max(0, Math.min(3, r.mode))], x, y + 22, mw, 18, false)) r.mode = (r.mode + 1) % SecondChat.MODES.length;
            if (Ui.button("Aa", x + mw + 4, y + 22, 26, 18, r.caseSens)) r.caseSens = !r.caseSens;
            int sx = x + mw + 34;
            scField("scs" + i + "_" + j, "Only on server (empty = all)", r.server, sx, y + 22, w - (sx - x));
            y += 50;
            if (r.mode == 3 && !r.text.isEmpty() && !SecondChat.validRegex(r.text)) { Ui.text("This regex has a mistake - it matches nothing.", x, y - 1, 0xFFFF5C5C); y += 12; }
        }
        if (remove >= 0) { win.rules.remove(remove); scLive = ""; }
        if (Ui.button("+  Add rule", x, y, 100, 18, false)) {
            if (win.rules.size() >= 20) toast("20 rules at most");
            else { win.rules.add(new Config.SRule()); scLive = "scr" + i + "_" + (win.rules.size() - 1); }
        }
        y += 26;
        Ui.text("Left button = how the rule checks: Contains, Starts with, From player, Regex. Aa = upper/lower case must match.", x, y, Ui.muted()); y += 11;
        Ui.text("Server: e.g. hypixel.net - then the rule only works there.", x, y, Ui.muted());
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

    static String pretty(String path) {
        String n = path.replace('_', ' ');
        return n.isEmpty() ? n : Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    // ================================================================ OPACITY
    private int opacTab(int x, int y, int w) {
        Config.Opac o = Config.get().opac;
        if (o.items == null) o.items = new java.util.LinkedHashMap<>();
        y = header("#eye", "Opacity Editor", "100 % = normal, 0 % = invisible. Add any item below.", x, y, w);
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
        y = header("#swords", "CPvP", "Sizes, effects and sounds for crystal PvP", x, y, w);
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
        y = header("#hand", "Small Handheld Items", "Smaller items, shield and per-item sizes in your hand", x, y, w);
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
        y = header("#camera", "View Model", "Where your hands are in first person", x, y, w);
        vm.on = togD("View Model", "Moves hands that hold an item in first person. Empty hands stay normal.", x, y, w, vm.on); y += 30;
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
        y = header("#marker", "Item Highlighter", "Chosen items are marked in every inventory", x, y, w);
        h.on = togD("Item Highlighter", "Find your potions, apples and totems at once.", x, y, w, h.on); y += 30;
        y = section("Look", x, y, w);
        h.look = modes(new String[]{"Box and frame", "Only the box", "Only the frame"}, h.look, x, y, w); y += 24;
        if (h.look != 2) { h.opacity = sl("ihlo", "Opacity", h.opacity + " %", x, y, w, h.opacity, 10, 100); y += 28; }
        if (h.look != 1) { h.edge = sl("ihle", "Frame width", h.edge + " px", x, y, w, h.edge, 1, 4); y += 28; }
        h.pulse = togD("Pulse", "The mark slowly gets brighter and darker.", x, y, w, h.pulse); y += 30;
        y = section("Color", x, y, w);
        h.rainbow = tog("Rainbow", x, y, w, h.rainbow); y += 22;
        if (!h.rainbow) { h.color = colourRow("ihlcf", "Edit color", h.color, x, y, w); y = nextY; }
        if (h.look != 1) {
            h.ownEdge = tog("Own colour for the frame", x, y, w, h.ownEdge); y += 22;
            if (h.ownEdge) { h.edgeColor = colourRow("ihlef", "Frame colour", h.edgeColor, x, y, w); y = nextY; }
        }
        y = section("Items", x, y, w);
        y = itemPicker(h.items, "items", x, y, w);
        y += 4;
        if (Ui.button("Reset the look (keeps your items)", x, y, w, 16, false)) {
            Config.ItemHl n = new Config.ItemHl(); n.on = h.on; n.items = h.items; Config.get().ihl = n; toast("Item Highlighter reset.");
        }
        return y + 28;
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
        y = header("#impact", "Hit Color", "The flash of players and mobs when they are hit", x, y, w);
        h.on = togD("Hit Color", "Your colour instead of Minecraft's red.", x, y, w, h.on); y += 30;
        y = section("Color", x, y, w);
        h.rainbow = tog("Rainbow", x, y, w, h.rainbow); y += 22;
        if (h.rainbow) { h.speed = sl("hitsp", "Rainbow speed", h.speed + " %", x, y, w, h.speed, 10, 400); y += 28; }
        else { h.color = colourRow("hitcf", "Edit color", h.color, x, y, w); y = nextY; }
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

    private static boolean painting, eraser;
    private static int paintVal;
    private int cross(int x, int y, int w) {
        Config.Cross c = Config.get().cross;
        y = header("#crosshair", "Crosshair", "Your own crosshair: made with sliders or drawn by yourself", x, y, w);
        c.on = togD("Own crosshair", "Replaces Minecraft's crosshair.", x, y, w, c.on); y += 30;
        c.f5 = togD("Also in F5", "Shows it when you look at yourself, too.", x, y, w, c.f5); y += 30;
        boolean cd = togD("Cooldown bar under the crosshair", "Shows when your sword, axe or spear hits at full power again.", x, y, w, c.cooldown);
        if (cd != c.cooldown) { c.cooldown = cd; Crosshair.syncVanillaIndicator(); }
        y += 30;
        c.custom = tog("Custom crosshair (draw your own)", x, y, w, c.custom); y += 22;
        if (c.cust == null || c.cust.length != 225) c.cust = new int[225];
        if (c.custom) {
            // drawings from before the pixel colours: they get the colour they had
            for (int i = 0; i < 225; i++) if (c.cust[i] == 1) c.cust[i] = 0xFF000000 | (c.color & 0xFFFFFF);
            y = section("Paint color", x, y, w);
            if (Ui.pressed && Ui.hover(x, y, w, 14)) eraser = false;   // picking a colour ends the eraser
            c.pen = swatches(x, y, w, c.pen) | 0xFF000000; y += 20;
            if (Ui.button("Eraser", x + w - 64, y, 64, 16, eraser)) eraser = !eraser;
            if (fold("xhpf", "Own color", x, y, w - 68, c.pen)) {
                y += 22;
                int np = Ui.colorEditor("xhp", x, y, w, c.pen) | 0xFF000000;
                if (np != c.pen) { c.pen = np; eraser = false; }
                y += 130;
            } else y += 22;
            Ui.text(Ui.fit("Pick a color, paint, pick the next color, keep painting. Click a pixel again to remove it.", w), x, y, Ui.muted()); y += 14;
            y = section("Editor", x, y, w);
            int bw5 = (w - 4 * 4) / 5;
            if (Ui.button("Undo", x, y, bw5, 16, false) && !undo.isEmpty()) c.cust = undo.pop();
            if (Ui.button("Clear", x + (bw5 + 4), y, bw5, 16, false)) { pushUndo(c.cust); c.cust = new int[225]; }
            if (Ui.button("Copy", x + 2 * (bw5 + 4), y, bw5, 16, false)) { clipCross = c.cust.clone(); toast("Copied."); }
            if (Ui.button("Paste", x + 3 * (bw5 + 4), y, bw5, 16, false) && clipCross != null) { pushUndo(c.cust); c.cust = clipCross.clone(); }
            if (Ui.button("Invert", x + 4 * (bw5 + 4), y, bw5, 16, false)) { pushUndo(c.cust); for (int i = 0; i < 225; i++) c.cust[i] = c.cust[i] == 0 ? c.pen : 0; }
            y += 22;
            int cs = 11, gx = x, gy = y;
            Ui.rrect(gx - 2, gy - 2, 15 * cs + 4, 15 * cs + 4, 3, 0xFF0A0B12);
            for (int i = 0; i < 225; i++) {
                int px = gx + (i % 15) * cs, py = gy + (i / 15) * cs;
                boolean mid = i % 15 == 7 || i / 15 == 7;
                Ui.fill(px, py, cs - 1, cs - 1, c.cust[i] != 0 ? (0xFF000000 | (c.rainbow ? Ui.rainbow(0) : c.cust[i])) : (mid ? 0xFF22263A : 0xFF171A28));
                if (Ui.down && Ui.hover(px, py, cs, cs)) {
                    // same colour again = remove, another colour = paint over it
                    if (Ui.pressed) { pushUndo(c.cust); paintVal = eraser || c.cust[i] == c.pen ? 0 : c.pen; painting = true; Ui.pressed = false; }
                    if (painting) c.cust[i] = paintVal;
                }
            }
            if (!Ui.down) painting = false;
            int pvx = gx + 15 * cs + 16;
            Ui.text("Preview", pvx, gy, Ui.muted());
            int sc = Math.max(1, c.cscale), bw = 15 * sc + 8;
            Ui.rrect(pvx, gy + 12, bw, bw, 3, 0xFF3A4A3A);
            for (int i = 0; i < 225; i++) {
                if (c.cust[i] == 0) continue;
                Ui.fill(pvx + 4 + (i % 15) * sc, gy + 16 + (i / 15) * sc, sc, sc, 0xFF000000 | (c.rainbow ? Ui.rainbow(0) : c.cust[i]));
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
                if (hv && Ui.pressed) { Ui.pressed = false; pushUndo(c.cust); for (int i = 0; i < 225; i++) if (pr[i] != 0) pr[i] = c.pen; c.cust = pr; }
            }
            y += 32;
            c.cscale = sl("xcs", "Pixel size", String.valueOf(c.cscale), x, y, w, c.cscale, 1, 4); y += 28;
        }
        y = section("Color", x, y, w);
        c.rainbow = tog("Rainbow", x, y, w, c.rainbow); y += 20;
        if (c.custom) {   // every pixel has its own colour (picked above the editor)
            if (Ui.button("Paint everything in the picked color", x, y, w, 16, false)) { pushUndo(c.cust); for (int i = 0; i < 225; i++) if (c.cust[i] != 0) c.cust[i] = c.pen; }
            y += 24;
        } else if (!c.rainbow) {
            if (fold("xhcf", "Edit color", x, y, w, c.color)) { y += 22; c.color = Ui.colorEditor("xhc", x, y, w, c.color); y += 130; } else y += 24;
        }
        if (c.rainbow) { c.speed = sl("xhrs", "Rainbow speed", c.speed + " %", x, y, w, c.speed, 10, 400); y += 28; }
        c.target = togD("Other colour when you aim at someone", "Changes while a player or mob is close enough to hit.", x, y, w, c.target); y += 30;
        if (c.target) { c.targetColor = colourRow("xhtc", "Colour when aiming", c.targetColor, x, y, w); y = nextY; }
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
        if (c.dot) { y += 4; c.dotSize = sl("xhds", "Dot size", c.dotSize == 0 ? "like the lines" : c.dotSize + " px", x, y, w, c.dotSize, 0, 8); y += 28; }
        c.outline = tog("Outline", x, y, w, c.outline); y += 20;
        if (c.outline) { c.outlineColor = colourRow("xhoc", "Outline colour", c.outlineColor, x, y + 2, w); y = nextY; }
        c.tShape = tog("T shape (no top line)", x, y, w, c.tShape); y += 26;
        if (Ui.button("Reset crosshair", x, y, w, 16, false)) { Config.get().cross = new Config.Cross(); toast("Crosshair reset."); }
        return y + 28;
    }

    // ================================================================ TWEAKS

    /** Toggle with a muted description line below the label (clean text, no icon behind it). */
    private boolean togD(String label, String desc, int x, int y, int w, boolean v) {
        mark(label, x, y, w, 27);
        boolean rowHv = Ui.hover(x - 4, y - 3, w + 6, 27);
        float rh = Ui.anim(Ui.key("tgdrow" + label, x, y), rowHv ? 1f : 0f, 16f);
        if (rh > 0.01f) Ui.rrect(x - 4, y - 3, w + 6, 27, 4, Ui.alpha(0xFFFFFFFF, (int) (12 * rh)));
        int sl = Math.round(de.xletxzx.visuals.menu.Config.get().slide * rh);   // slides a little under the mouse
        Ui.text(label, x + sl, y + 1, Ui.text());
        NewMarks.option(tab, label, x + sl + Ui.w(label) + 2, y + 1, rowHv);
        Ui.text(Ui.fit(desc, w - 38), x + sl, y + 12, Ui.muted());
        if (Ui.toggle(x + w - 26, y + 3, v)) return !v;
        if (rowHv && Ui.pressed) { Ui.pressed = false; return !v; }
        return v;
    }

    /** Page header: item picture tile, title and description. */
    private int header(String itemId, String title, String desc, int x, int y, int w) {
        if (!itemId.startsWith("#")) Ui.rrect(x, y, 34, 34, 4, Ui.alpha(0xFF000000, 90));
        if (itemId.startsWith("#")) pic(itemId, x + 1, y + 1, 32); else pic(itemId, x + 9, y + 9, 16);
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
        // three levels, one click each
        String[] lv = {"Low", "Middle", "Hard"}, lt = {"For weak PCs - most FPS", "Good look and good FPS", "For strong PCs - best look"}, li = {"#rocket", "#sliders", "#gem"};
        int lw = (w - 12) / 3, lh = 44;
        for (int i = 0; i < 3; i++) {
            int lx = x + i * (lw + 6);
            boolean on = p.level == i + 1, hv = Ui.hover(lx, y, lw, lh);
            float a = Ui.anim(Ui.key("perflv", i, 0), hv ? 1f : 0f, 14f);
            int s2 = Ui.surface2();
            XTitleScreen.round(Ui.g, lx, y, lw, lh, Ui.corner(8), Ui.alpha(Ui.mix(Ui.mix(0xFF000000 | s2, Ui.accent(), on ? 0.18f : 0f), 0xFFFFFFFF, 0.05f * a), s2 >>> 24), false);
            if (on) XTitleScreen.round(Ui.g, lx, y, lw, lh, Ui.corner(8), Ui.accent(), true);
            int sx = lx + 8 + Math.round(Math.min(6, de.xletxzx.visuals.menu.Config.get().slide) * a);
            Emoji.draw(Ui.g, li[i].substring(1), sx, y + 6, 16);
            Ui.text(lv[i], sx + 21, y + 10, 0xFFFFFFFF);
            Ui.text(Ui.fit(lt[i], lw - 16), lx + 8, y + 29, on || hv ? 0xFFD2D4E2 : Ui.muted());
            if (NewMarks.isNew("level1") && i == 0) NewMarks.draw(Ui.g, lx + lw - 13, y + 8);
            if (hv && Ui.pressed) {
                Ui.pressed = false;
                NewMarks.see("level1");
                final int l = i + 1;
                after = () -> { XLetxzXVisuals.applyLevel(minecraft, l); toast(lv[l - 1] + " is on."); };
            }
        }
        y += lh + 10;
        p.keepDistances = tog("Keep my render and simulation distance", x, y, w, p.keepDistances); y += 18;
        Ui.text(Ui.fit(p.keepDistances ? "Off = the levels set it too. On weak PCs that gives the most FPS." : "Low 6 chunks, Middle 10, Hard 16.", w), x, y, Ui.muted()); y += 18;

        y = section("Boost settings", x, y, w);
        if (Ui.button("Apply settings below", x, y, w, 18, false)) after = () -> { p.level = 0; XLetxzXVisuals.applyFpsBoost(minecraft); toast("FPS Boost applied."); };
        y += 26;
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
        p.hudRate = sl("hudr", "HUD updates", p.hudRate > 60 ? "every frame" : p.hudRate + " per second", x, y, w, p.hudRate, 10, 61); y += 28;
        p.noAnim = togD("Freeze animated textures", "Water, lava ... stand still. Your TXT textures keep moving.", x, y, w, p.noAnim); y += 30;
        p.cullEntities = tog("Hide far entities", x, y, w, p.cullEntities); y += 20;
        if (p.cullEntities) { p.cullDist = sl("cd", "Entity cull distance", p.cullDist + " blocks", x, y, w, p.cullDist, 32, 128); y += 28; }
        y += 6;
        Ui.text("For the biggest boost also install Sodium (Settings > FPS & Performance mods).", x, y, Ui.muted());
        return y + 20;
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
        scroll = Ui.vbar("expl", x + w - 4, ly, lh, scroll, maxScroll);
        if (list.isEmpty()) Ui.text("No packs in this view.", x, ly + 6, Ui.muted());
    }

    void closed() {
        Config.save();
        if (Tweaks.dirty) Tweaks.apply();
    }
}
