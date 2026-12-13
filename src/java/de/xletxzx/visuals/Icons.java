package de.xletxzx.visuals;

import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

/**
 * Small symbols drawn with pixels (arrows, check, cross, plus ...), so buttons and messages are not only
 * Minecraft items. They look the same in every font. All icons are 7 x 7 pixels (scale 1).
 */
public final class Icons {
    private Icons() {}

    private static final Map<String, String[]> ICONS = new HashMap<>();

    static {
        put("check", ".......", "......#", ".....##", "#...##.", "##.##..", ".###...", "..#....");
        put("cross", "#.....#", "##...##", ".##.##.", "..###..", ".##.##.", "##...##", "#.....#");
        put("plus", "...#...", "...#...", "...#...", "#######", "...#...", "...#...", "...#...");
        put("minus", ".......", ".......", ".......", "#######", ".......", ".......", ".......");
        put("left", "...#...", "..##...", ".######", "#######", ".######", "..##...", "...#...");
        put("right", "...#...", "...##..", "######.", "#######", "######.", "...##..", "...#...");
        put("down", "..###..", "..###..", "..###..", "#######", ".#####.", "..###..", "...#...");
        put("up", "...#...", "..###..", ".#####.", "#######", "..###..", "..###..", "..###..");
        put("play", "#......", "###....", "#####..", "#######", "#####..", "###....", "#......");
        put("warn", "...#...", "..###..", "..###..", "..###..", "...#...", ".......", "...#...");
        put("info", "...#...", ".......", "..##...", "...#...", "...#...", "...#...", "..###..");
        put("reset", "..####.", ".#....#", "#......", "#...###", "#....##", ".#...#.", "..###..");
        put("search", ".###...", "#...#..", "#...#..", "#...#..", ".####..", ".....#.", "......#");
        put("copy", "####...", "#..#...", "#.####.", "#.#..#.", "###..#.", "..#..#.", "..####.");
        put("trash", ".#####.", "#######", ".#.#.#.", ".#.#.#.", ".#.#.#.", ".#.#.#.", "..###..");
    }

    private static void put(String name, String... rows) { ICONS.put(name, rows); }

    public static boolean has(String name) { return name != null && ICONS.containsKey(name); }

    /** Draws icon name at x, y (7 x 7 * scale). */
    public static void draw(GuiGraphics g, String name, int x, int y, int scale, int col) {
        if (Emoji.has("i_" + name)) {   // smooth symbol, a little bigger than the old pixel one
            Emoji.draw(g, "i_" + name, x - scale, y - scale, 9 * scale, col);
            return;
        }
        String[] rows = ICONS.get(name);
        if (rows == null) return;
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            int c = 0;
            while (c < row.length()) {   // one fill per run of pixels
                if (row.charAt(c) != '#') { c++; continue; }
                int s = c;
                while (c < row.length() && row.charAt(c) == '#') c++;
                g.fill(x + s * scale, y + r * scale, x + c * scale, y + (r + 1) * scale, col);
            }
        }
    }

    public static void draw(GuiGraphics g, String name, int x, int y, int col) { draw(g, name, x, y, 1, col); }

    /** Tiny check mark (5 x 4) for switch knobs. */
    public static void tick(GuiGraphics g, int x, int y, int col) {
        if (Emoji.has("i_check")) { Emoji.draw(g, "i_check", x - 0.5f, y - 1, 6, col); return; }
        g.fill(x + 4, y, x + 5, y + 1, col);
        g.fill(x + 3, y + 1, x + 4, y + 2, col);
        g.fill(x, y + 2, x + 1, y + 3, col);
        g.fill(x + 2, y + 2, x + 3, y + 3, col);
        g.fill(x + 1, y + 3, x + 2, y + 4, col);
    }

    /**
     * Which icon a button label gets, and the text that is left. Returns {icon, text}; icon is null for none.
     * "X" -> cross, "<" / ">" -> arrows, "+  Add ..." -> plus, "Added" / "Done" / "Apply" -> check, "Back" -> arrow ...
     */
    public static String[] forLabel(String label) {
        if (label == null) return new String[]{null, ""};
        String l = label.trim();
        switch (l) {
            case "X": case "x": case "✕": case "✖": return new String[]{"cross", ""};
            case "<": case "◀": case "←": return new String[]{"left", ""};
            case ">": case "▶": case "→": return new String[]{"right", ""};
            case "^": case "▲": case "↑": return new String[]{"up", ""};
            case "v": case "▼": case "↓": return new String[]{"down", ""};
            case "+": return new String[]{"plus", ""};
            case "-": return new String[]{"minus", ""};
            default: break;
        }
        if (l.startsWith("+ ")) return new String[]{"plus", l.substring(1).trim()};
        if (l.startsWith("< ")) return new String[]{"left", l.substring(1).trim()};
        if (l.startsWith("✔ ") || l.startsWith("✓ ")) return new String[]{"check", l.substring(1).trim()};
        if (l.equals("Added") || l.equals("Done") || l.equals("Saved") || l.equals("Copied") || l.startsWith("Apply")) return new String[]{"check", l};
        if (l.equals("Back")) return new String[]{"left", l};
        if (l.equals("Next")) return new String[]{"right", l};
        if (l.equals("Delete") || l.equals("Remove")) return new String[]{"trash", l};
        if (l.equals("Close")) return new String[]{"cross", l};
        if (l.equals("Copy")) return new String[]{"copy", l};
        if (l.startsWith("Reset")) return new String[]{"reset", l};
        return new String[]{null, label};
    }

    /** Icon for a short message: check when it worked, cross / warning when not. */
    public static String forMessage(String msg) {
        if (msg == null) return null;
        String m = msg.toLowerCase();
        if (m.contains("error") || m.contains("failed") || m.contains("could not") || m.contains("can't") || m.contains("cannot") || m.startsWith("nothing")) return "cross";
        if (m.contains("at most") || m.contains("but ") || m.contains("first") || m.contains("not ")) return "warn";
        if (m.contains("added") || m.contains("saved") || m.contains("copied") || m.contains("applied") || m.contains("reset") || m.contains("done")
            || m.contains("moved") || m.contains("removed") || m.contains("deleted") || m.contains("loaded") || m.contains("set") || m.contains("imported")) return "check";
        return "info";
    }

    public static int color(String icon) {
        switch (icon == null ? "" : icon) {
            case "check": return 0xFF4ADE80;
            case "cross": return 0xFFFF5C5C;
            case "warn": return 0xFFFFC94A;
            default: return 0xFF8FB8FF;
        }
    }
}
