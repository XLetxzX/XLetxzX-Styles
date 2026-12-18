package de.xletxzx.visuals;

import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The yellow "!" at everything that is new. What was seen is remembered in Config.seenNew:
 *  - a page of the Extras: until it was opened (ExtrasPanel.NEW_TAG)
 *  - an option on such a page (OPTIONS below): until the mouse was on it for a moment
 *  - things of the menu ("search1", "title2", "log:build"): until they were used once
 * Something new later: add it to OPTIONS and give its page a new tag in ExtrasPanel.NEW_TAG.
 */
public final class NewMarks {
    private NewMarks() {}

    /** Page -> labels of options that did not exist before. Only really new ones, nothing that was only changed. */
    private static final Map<Integer, List<String>> OPTIONS = new HashMap<>();
    static {
        OPTIONS.put(ExtrasPanel.EFFECTS, List.of("Own mace sound", "Lowest fall height", "Only players", "Only this close to me"));
        OPTIONS.put(ExtrasPanel.GLOWH, List.of("The shield too", "Own look for this item"));
        OPTIONS.put(ExtrasPanel.POP, List.of("Higher / lower", "Jump on a new pop", "Second colour from", "Third colour from", "Totem size", "Left / right", "Up / down"));
        OPTIONS.put(ExtrasPanel.CROSS, List.of("Also in F5", "Other colour when you aim at someone", "Dot size"));
        OPTIONS.put(ExtrasPanel.ITEMHL, List.of("Frame width", "Pulse", "Rainbow", "Own colour for the frame"));
        OPTIONS.put(ExtrasPanel.DROPT, List.of("Red lock in the inventory", "Red lock in the hotbar"));
        OPTIONS.put(ExtrasPanel.PHYS,List.of("Size", "Every item turned differently", "Blocks stand upright"));
    }

    /** Keys of everything that has a mark right now. */
    static void seeAll(Config c) {
        c.seenNew.addAll(List.of("search1", "title2", "o:ego1", "level1", "tone1", "log:" + Updater.localBuild()));
        ExtrasPanel.NEW_TAG.forEach((page, tag) -> c.seenNew.add(page + ":" + tag));
        OPTIONS.forEach((page, l) -> l.forEach(s -> c.seenNew.add(key(page, s))));
    }

    public static boolean isNew(String key) {
        Config c = Config.get();
        if (c.markAll) { c.markAll = false; seeAll(c); Config.save(); }
        return !c.seenNew.contains(key);
    }

    public static void see(String key) { if (Config.get().seenNew.add(key)) Config.save(); }

    private static String logKey() { return "log:" + Updater.localBuild(); }
    public static boolean newLog() { return isNew(logKey()); }
    /** The changelog of this build was opened (only the newest one is remembered). */
    public static void seeLog() {
        if (!newLog()) return;
        Config.get().seenNew.removeIf(s -> s.startsWith("log:"));
        see(logKey());
    }

    /** Is any page of the Extras new? */
    public static boolean extras() {
        for (int p : ExtrasPanel.SIDE_TABS) if (ExtrasPanel.isNew(p)) return true;
        return false;
    }

    private static String key(int page, String label) { return label.equals(Ego.LABEL) ? "o:ego1" : "o:" + page + ":" + label; }

    static boolean option(int page, String label) {
        List<String> l = OPTIONS.get(page);
        return (label.equals(Ego.LABEL) || l != null && l.contains(label)) && isNew(key(page, label));
    }

    private static String hoverKey = "";
    private static long hoverSince;

    /** The "!" behind the text of an option (x = end of the text). over = the mouse is on the option. */
    static void option(int page, String label, int x, int y, boolean over) {
        label = label.trim();
        if (!option(page, label)) return;
        draw(Ui.g, x, y);
        String k = key(page, label);
        if (over) {
            if (!k.equals(hoverKey)) { hoverKey = k; hoverSince = System.currentTimeMillis(); }
            else if (System.currentTimeMillis() - hoverSince > 700) { see(k); hoverKey = ""; }
        } else if (k.equals(hoverKey)) hoverKey = "";
    }

    /** Yellow "!", about 4 points wide and as high as the text; it glows softly. x, y = top left like a text. */
    public static void draw(GuiGraphics g, float x, float y) {
        int a = 205 + (int) (50 * Math.sin(System.currentTimeMillis() / 300.0));
        Emoji.draw(g, "i_warn", x - 3, y - 2, 12, (a << 24) | 0xFFD21F);
    }
}
