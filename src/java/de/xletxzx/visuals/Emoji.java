package de.xletxzx.visuals;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * The mod's own emojis and symbols (drawn by tools/EmojiSheet.java, names: see EmojiNames). There is one big original
 * (128 x 128 pixels each); for every size on the screen an exact picture is made from it once, so one picture pixel is
 * always one screen pixel and they are sharp and smooth at every GUI scale.
 */
public final class Emoji {
    private Emoji() {}

    private static final int CELL = 128;
    private static final Map<String, Integer> INDEX = new HashMap<>();
    static { for (int i = 0; i < EmojiNames.ALL.length; i++) INDEX.put(EmojiNames.ALL[i], i); }

    private static NativeImage sheet;
    private static boolean broken;
    /** emoji number * 1000 + size in screen pixels -> texture */
    private static final Map<Integer, Identifier> MADE = new HashMap<>();

    public static boolean has(String name) { return name != null && INDEX.containsKey(name); }

    private static Identifier texture(int i, int n) {
        Identifier id = MADE.get(i * 1000 + n);
        if (id != null || broken) return id;
        try {
            if (sheet == null) try (InputStream in = Emoji.class.getResourceAsStream("/assets/xletxzx/textures/emoji/emoji_128.png")) { sheet = NativeImage.read(in); }
            int ox = i % EmojiNames.COLS * CELL, oy = i / EmojiNames.COLS * CELL;
            int[] src = new int[CELL * CELL];
            for (int y = 0; y < CELL; y++) for (int x = 0; x < CELL; x++) src[y * CELL + x] = sheet.getPixel(ox + x, oy + y);
            int[] px = EmojiPixels.scale(src, CELL, n);
            NativeImage img = new NativeImage(n, n, true);
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) img.setPixel(x, y, px[y * n + x]);
            id = Identifier.fromNamespaceAndPath("xletxzx", "dyn/emoji_" + i + "_" + n);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "xletxzx emoji", img));
            MADE.put(i * 1000 + n, id);
            return id;
        } catch (Throwable t) {
            broken = true;
            System.err.println("[XLetxzX] emojis not available: " + t);
            return null;
        }
    }

    public static void draw(GuiGraphics g, String name, float x, float y, float size) { draw(g, name, x, y, size, 0xFFFFFFFF); }

    /** Draws an emoji, size points wide and high. col is multiplied onto it (white symbols get their colour with it). */
    public static void draw(GuiGraphics g, String name, float x, float y, float size, int col) {
        Integer i = INDEX.get(name);
        if (i == null || (col >>> 24) == 0) return;
        float s = Math.max(1, Math.round((float) Minecraft.getInstance().getWindow().getGuiScale())) * V.menuZoom;   // screen pixels per point
        int want = Math.max(6, Math.round(size * s)), n = Math.min(CELL, want);
        Identifier id = texture(i, n);
        if (id == null) return;
        g.pose().pushMatrix();
        g.pose().translate(Math.round(x * s) / s, Math.round(y * s) / s);   // always on whole screen pixels
        g.pose().scale(want / (n * s), want / (n * s));
        g.blit(RenderPipelines.GUI_TEXTURED, id, 0, 0, 0f, 0f, n, n, n, n, n, n, col);
        g.pose().popMatrix();
    }

    /** Emoji for the heading of a group (Settings, Look and the Extras pages), null = none. */
    public static String forSection(String s) { return SECTIONS.get(s.toLowerCase(java.util.Locale.ROOT)); }

    private static final Map<String, String> SECTIONS = new HashMap<>();
    private static void s(String emoji, String... names) { for (String n : names) SECTIONS.put(n.toLowerCase(java.util.Locale.ROOT), emoji); }
    static {
        s("bolt", "Actions", "Quick", "Quick add");
        s("keycap", "Add keys");
        s("star", "Add more", "Shape");
        s("sparkles", "All particles", "Effects", "Effects & Animation");
        s("dance", "Animation", "Animations");
        s("comet", "Around you");
        s("shield", "Blocking", "Shield");
        s("rocket", "Boost settings", "Engine boost");
        s("palette", "Color", "Colour", "Colours", "Text colour");
        s("lock", "Disabled");
        s("hammer", "Durability", "Items and lowest durability");
        s("brush", "Editor", "Paint color", "Look", "Style", "Styles");
        s("fire", "Fire");
        s("font", "Font");
        s("gear", "General");
        s("monitor", "Graphics", "Menus", "Window");
        s("speaker", "Hit sounds", "Sound", "Sounds", "Totem Pop Sound");
        s("gem", "How it glows", "What glows");
        s("smile", "Icons", "Players (like hitboxes)");
        s("ruler", "Item sizes", "Size");
        s("box", "Items");
        s("board", "Lines", "Rules (a message that matches one rule goes into this window)");
        s("scroll", "Lyrics");
        s("sliders", "Miscellaneous", "Panels & buttons");
        s("tag", "Name");
        s("creeper", "On your body");
        s("frame", "Outline");
        s("armor", "Pieces");
        s("arrows", "Position");
        s("folder", "Presets");
        s("rainbow", "Rainbow");
        s("check", "Ready");
        s("reset", "Rotation");
        s("layers", "Secondary layer", "Tertiary layer");
        s("note", "Spotify HUD");
        s("clock", "Timing", "When");
        s("eye", "Visual");
        s("warn", "Warning when almost broken");
        s("cloud", "Your skys");
        s("pin", "Your waypoints");
        s("camera", "Zoom");
        s("image", "Background", "My images");
        s("christmas", "Themes");
        s("globe", "Languages");
    }
}
