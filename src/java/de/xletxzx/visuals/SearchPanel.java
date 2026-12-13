package de.xletxzx.visuals;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Results of the search under the icons at the top right: finds everything in the mod and uses the whole page. */
final class SearchPanel {
    private SearchPanel() {}

    private static final String[] GROUPS = {"Extras", "Textures", "Texture packs", "Menu"};

    private static final class Hit {
        int group, rank;
        boolean fresh;   // new: yellow "!"
        String name, sub;
        ItemStack icon = ItemStack.EMPTY;
        String emoji;   // own emoji instead of an item
        /** What a click does: "ex|page|hud key|option", "tex|tile" or a code for the menu. */
        String go;
    }

    /** Pages and settings of the menu itself: name, where it is, item, code for the menu. */
    private static final String[][] MENU = {
        {"Settings", "Menu", "#gear", "5"}, {"FPS boost", "Settings", "#rocket", "perf"}, {"Low (weak PC)", "Performance", "#rocket", "perf"}, {"Middle", "Performance", "#sliders", "perf"}, {"Hard (strong PC)", "Performance", "#gem", "perf"}, {"Performance", "Settings", "#rocket", "perf"},
        {"Keybinds", "Settings", "#keycap", "keys"}, {"Menu key", "Settings", "#keycap", "perf"}, {"Languages", "Settings", "#globe", "perf"},
        {"Full screen", "Settings", "#image", "perf"}, {"3D buttons", "Settings", "#box", "perf"}, {"Title screen", "Settings", "#monitor", "perf"},
        {"Restore video settings", "Settings", "#reset", "perf"}, {"Window size", "Settings", "#image", "perf"},
        {"Protection", "Settings", "#lock", "10"}, {"Discord status", "Protection", "#lock", "10"}, {"Online counter", "Protection", "#lock", "10"},
        {"Mod icons next to names", "Protection", "#tag", "10"},
        {"Colours & background", "Settings", "#palette", "look"}, {"Button colour", "Colours & background", "#palette", "look"},
        {"Panel colour", "Colours & background", "#palette", "look"}, {"Line colour", "Colours & background", "#palette", "look"},
        {"Text colour", "Colours & background", "#palette", "look"}, {"Name colour", "Colours & background", "#palette", "look"},
        {"Background colour", "Colours & background", "#palette", "look"}, {"See-through", "Colours & background", "#eye", "look"},
        {"Blur the game behind", "Colours & background", "#eye", "look"}, {"Background effect (snow, stars, rain)", "Colours & background", "#snow", "look"},
        {"Outlines", "Colours & background", "#frame", "look"}, {"Round corners", "Colours & background", "#frame", "look"},
        {"Slide under the mouse", "Colours & background", "#wind", "look"},
        {"Look & backgrounds", "Menu", "#image", "2"}, {"Themes", "Look", "#image", "2"}, {"Font", "Look", "#font", "2"},
        {"Backgrounds", "Look", "#image", "2"}, {"Own pictures", "Look", "#image", "2"}, {"Window opacity", "Look", "#eye", "2"},
        {"Presets", "Menu", "#folder", "8"}, {"Changelog", "Menu", "#scroll", "7"}, {"Updates", "Menu", "#drop", "11"},
        {"Texture packs", "Menu", "#folder", "4"}, {"TXT textures", "Menu", "#brush", "9"}, {"Extras", "Menu", "#star", "1"},
        {"Credits", "Menu", "#heart", "3"}, {"Tuto", "Menu", "#cap", "tour"}};

    private static String last;
    private static Object lastPacks;
    private static List<Hit> hits = new ArrayList<>();
    private static int scroll, max;

    static void scroll(double amount) { scroll = Math.max(0, Math.min(max, scroll - (int) (amount * 26))); }

    private static String low(String s) { return s.toLowerCase(Locale.ROOT); }

    /** How well a name fits: 0 = starts with it, 1 = a word starts with it, 2 = inside, 3 = only the page fits, -1 = not at all. */
    private static int rank(String name, String sub, String[] words) {
        String n = low(name), t = low(Tr.t(name)), all = n + " " + t + " " + low(sub) + " " + low(Tr.t(sub));
        for (String w : words) if (!all.contains(w)) return -1;
        String w = words[0];
        if (n.startsWith(w) || t.startsWith(w)) return 0;
        if (n.contains(" " + w) || t.contains(" " + w)) return 1;
        return n.contains(w) || t.contains(w) ? 2 : 3;
    }

    private static void add(int group, String name, String sub, Object icon, String go, String[] words) {
        int r = rank(name, sub, words);
        if (r < 0) return;
        Hit h = new Hit();
        h.group = group; h.rank = r; h.name = name; h.sub = sub; h.go = go;
        if (icon instanceof ItemStack st) h.icon = st;
        else if (((String) icon).startsWith("#")) h.emoji = ((String) icon).substring(1);
        else h.icon = ExtrasPanel.iconStack(((String) icon).substring(1));
        if (go.startsWith("ex|")) {
            String[] q = go.split("\\|", -1);
            h.fresh = q[3].isEmpty() ? sub.equals("Extras") && ExtrasPanel.isNew(Integer.parseInt(q[1])) : NewMarks.option(Integer.parseInt(q[1]), q[3]);
        }
        hits.add(h);
    }

    private static String pageName(int page) { return ExtrasPanel.TABS[page]; }
    private static String pageIcon(int page) { return ExtrasPanel.GLYPH[page]; }

    private static void find(String q) {
        hits = new ArrayList<>();
        String[] words = low(q).trim().split("\\s+");
        if (words[0].isEmpty()) return;

        // ---- Extras: pages, HUD modules, every switch and slider, other words for them
        Set<String> seen = new HashSet<>();
        for (int p : ExtrasPanel.SIDE_TABS) {
            add(0, pageName(p), "Extras", pageIcon(p), "ex|" + p + "||", words);
            seen.add(p + low(pageName(p)));
            if (Tone.can(p)) for (int i = 0; i < Tone.count(p); i++) if (seen.add(p + low(Tone.NAMES[i]))) add(0, Tone.NAMES[i], pageName(p), "#palette", "ex|" + p + "||" + Tone.NAMES[i], words);
            if (Ego.can(p)) add(0, Ego.LABEL, pageName(p), "#eye", "ex|" + p + "||" + Ego.LABEL, words);
        }
        for (int i = 0; i < HudRenderer.KEYS.length; i++)
            if (ExtrasPanel.inHudList(HudRenderer.KEYS[i]))
                add(0, HudRenderer.LABELS[i], "HUD Modules", ExtrasPanel.HUD_GLYPH[i], "ex|" + ExtrasPanel.HUD + "|" + HudRenderer.KEYS[i] + "|", words);
        for (Map.Entry<Integer, String[]> e : SearchIndex.OPTIONS.entrySet()) {
            int p = e.getKey();
            for (String n : e.getValue()) if (seen.add(p + low(n))) add(0, n, pageName(p), pageIcon(p), "ex|" + p + "||" + n, words);
        }
        for (String[] it : ExtrasPanel.ITEMS) {
            int p = Integer.parseInt(it[1]);
            String n = low(it[0]);
            boolean known = false;
            for (String s : seen) if (s.startsWith(p + n)) { known = true; break; }
            if (!known && seen.add(p + n)) add(0, it[0], pageName(p), pageIcon(p), "ex|" + p + "||", words);
        }

        // ---- textures of the TXT page (also by the pack that is used)
        for (PacksPanel.Tile t : PacksPanel.TILES.values())
            if (PacksPanel.catOf(t.id) != null) add(1, t.name, PacksPanel.usedPack(t.id), t.stack(), "tex|" + t.id, words);

        // ---- texture packs
        for (PackManager.Pack p : PackManager.packs) add(2, p.name, "Texture packs", "#folder", "4|" + p.name, words);

        // ---- the menu itself
        for (String[] m : MENU) add(3, m[0], m[1], m[2], m[3], words);

        hits.sort((a, b) -> a.group != b.group ? a.group - b.group : a.rank - b.rank);
    }

    /** Draws the results. Returns what the menu has to open (null = nothing was clicked). enter = the best result is opened. */
    static String render(int x, int y0, int w, int h, String q, boolean enter) {
        PacksPanel.scanOnce();
        if (!q.equals(last) || lastPacks != PackManager.packs) {
            if (!q.equals(last)) scroll = 0;
            last = q;
            lastPacks = PackManager.packs;
            find(q);
        }
        Hit best = null;
        for (Hit t : hits) if (best == null || t.rank < best.rank) best = t;
        if (enter && best != null) return go(best);

        Ui.text("Search", x, y0, 0xFFFFFFFF);
        Ui.text(hits.size() + " results", x + Ui.w("Search") + 8, y0, Ui.dim());
        if (hits.isEmpty()) {
            Ui.textC("Nothing found.", x + w / 2, y0 + h / 2 - 8, Ui.dim());
            return null;
        }

        int top = y0 + 16, vh = h - 16, gap = 5, ch = 26;
        int lw = w - 8, cols = Math.max(1, Math.min(6, (lw + gap) / (165 + gap))), cw = (lw - gap * (cols - 1)) / cols;
        Ui.clip(x - 2, top, w + 4, vh);
        int y = top + 2 - scroll;
        Hit clicked = null;
        int i = 0;
        while (i < hits.size()) {
            int g = hits.get(i).group, end = i;
            while (end < hits.size() && hits.get(end).group == g) end++;
            // group: name, how many, thin line
            String n = Tr.t(GROUPS[g]), c = String.valueOf(end - i);
            Ui.text(n, x, y + 4, Ui.accent());
            int lx = x + Ui.w(n) + 6;
            Ui.text(c, lx, y + 4, Ui.dim());
            lx += Ui.w(c) + 8;
            if (lx < x + lw) Ui.fill(lx, y + 8, x + lw - lx, 1, 0x28FFFFFF);
            y += 18;
            for (int k = i; k < end; k++) {
                int cx = x + ((k - i) % cols) * (cw + gap), cy = y + (k - i) / cols * (ch + gap);
                if (cy + ch < top || cy > top + vh) continue;
                if (card(hits.get(k), cx, cy, cw, ch, hits.get(k) == best)) clicked = hits.get(k);
            }
            y += (end - i + cols - 1) / cols * (ch + gap) + 6;
            i = end;
        }
        Ui.unclip();
        max = Math.max(0, y + scroll - (top + vh));
        scroll = Math.max(0, Math.min(max, scroll));
        scroll = Ui.vbar("find", x + w - 1, top, vh, scroll, max);
        return clicked == null ? null : go(clicked);
    }

    private static boolean card(Hit t, int x, int y, int w, int h, boolean best) {
        boolean hv = Ui.hover(x, y, w, h);
        float v = Ui.anim(Ui.key("find" + t.go + t.name, 0, 0), hv ? 1f : 0f, 14f);
        Ui.card(x, y, w, h, hv, false);
        int s = Math.round(v * Math.min(6, de.xletxzx.visuals.menu.Config.get().slide));   // slides a little under the mouse
        if (t.emoji != null) Emoji.draw(Ui.g, t.emoji, x + 5 + s, y + (h - 18) / 2, 18);
        else if (!t.icon.isEmpty()) Ui.g.renderItem(t.icon, x + 6 + s, y + (h - 16) / 2);
        int tx = x + 28 + s, room = w - 34 - (best ? 14 : 0) - s;
        Ui.text(Ui.fit(Tr.t(t.name), room), tx, y + 5, hv ? 0xFFFFFFFF : 0xFFE6E8F0);
        Ui.text(Ui.fit(Tr.t(t.sub), room), tx, y + 15, Ui.dim());
        if (t.fresh) NewMarks.draw(Ui.g, Math.min(tx + Ui.w(Ui.fit(Tr.t(t.name), room)) + 2, x + w - 22), y + 5);
        if (best) Icons.draw(Ui.g, "right", x + w - 14, y + (h - 7) / 2, Ui.alpha(Ui.accent(), hv ? 255 : 170));   // Enter opens this one
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    private static String go(Hit t) {
        String[] p = t.go.split("\\|", -1);
        if (p[0].equals("ex") && Integer.parseInt(p[1]) == ExtrasPanel.PERF) return "perf";   // only in the Settings now
        if (p[0].equals("ex")) {
            Bridge.extras().open(Integer.parseInt(p[1]), p[2]);
            Bridge.extras().find(p[3]);
            return "1";
        }
        if (p[0].equals("tex")) {
            Bridge.packs().open(p[1]);
            return "9";
        }
        return t.go;
    }
}
