package de.xletxzx.styles.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("xletxzx", "icon.png");
    private static final String VERSION = "1.5";
    private static final String DISCORD_URL = "https://discord.gg/kwnCPZ4YKe";

    private static final String[] TABS = {"HOME", "TXT", "EXTRAS"};
    private static final int[] TAB_PAGES = {0, 9, 1};
    private static final int HOME = 0, EXTRAS = 1, DESIGN = 2, CREDITS = 3, IMPORT = 4, SETTINGS = 5,
            MODLIST = 6, CHANGELOG = 7, PRESETS = 8, PACKS = 9, PRIVACY = 10, UPDATES = 11;
    /** Update state the buttons of the Updates page were made for (they are rebuilt when it changes). */
    private int updShown = -1;

    // ---- Tuto (tutorial). Targets: 0 = centre panel, 1 = tabs, 2 = TXT tab, 3 = EXTRAS tab, 4 = look icon,
    //      5 = settings icon, 6 = HOME tab, 7 = tiles, 8 = presets icon, 9 = changelog icon, 10 = texture packs icon,
    //      11 = bottom bar
    private static final String[][] TOUR = {
        {"Welcome to XLetxzX Styles", "This tutorial shows you everything the mod can do, step by step. Click Next to go on - you can skip it at any time."},
        {"The main pages", "HOME, TXT and EXTRAS at the top are the three main pages of the mod. Click a tab to switch."},
        {"HOME", "This is the start page. You always land here when you open the menu."},
        {"Quick buttons", "Continue closes the menu and brings you back into the game. TXT textures and Credits open those pages directly."},
        {"Shortcuts", "These tiles take you straight to Extras, TXT, Settings, Look and the Changelog. They also show how many HUD modules are on and how many textures you changed. Tuto starts this tutorial again."},
        {"TXT - your own texture pack", "Mix the PvP textures from all your resource packs: sword, totem, crystal, shield, pearls, potions, blocks and more."},
        {"How TXT works", "Click an item, then pick the pack you like. The texture is only previewed first. Nothing changes until you click Apply changes - Discard preview throws it away."},
        {"EXTRAS", "HUD modules (FPS, CPS, armour, potions ...), Spotify HUD with lyrics, zoom, crosshair, totem pop chams, kill effects and lots of small tweaks."},
        {"Extras tips", "Use the search box on the Extras page to find any option fast. Scroll with the mouse wheel to see everything."},
        {"Presets", "Save your whole setup as a preset and load it again with one click."},
        {"Changelog", "See what is new in every version of XLetxzX Styles."},
        {"Look & backgrounds", "Themes, colours, fonts and animated backgrounds for this menu. Make it look the way you like."},
        {"Texture packs", "See and search all your resource packs. Drag new packs into the Minecraft window to add them."},
        {"Settings", "FPS boost, language, keybinds, credits and Data protection. The menu and zoom keys are in Minecraft: Options > Controls > Key Binds > XLetxzX Styles."},
        {"Your mod icon", "Switch this on and other XLetxzX Styles players see the mod icon next to your name - and you see theirs. Only your Minecraft name and the mod version are sent. You can switch it on or off here or any time in Settings > Data protection.", "online"},
        {"Need help?", "Join the Discord at the bottom of the menu if something does not work. That's it - have fun with XLetxzX Styles!"}
    };
    private static final int[] TOUR_TARGET = {0, 1, 6, 0, 7, 2, 2, 3, 3, 8, 9, 4, 10, 5, 5, 11};
    private int tourStep = -1;
    private boolean tourOffered;
    private String[] presetNames = new String[0], presetInfo = new String[0];

    private static final String[] LOOK_NAMES = {"Modern", "Minecraft", "Classic", "Glass", "Flat"};
    private static final String[] BG_NAMES = {
        "Winter night", "Gradient", "Dark", "Image",
        "Aurora", "Starfield", "Matrix rain", "Nether embers", "Ocean waves", "Cyber grid",
        "Bubbles", "Fireflies", "Rain", "Plasma", "Warp speed", "Snowfall", "Disco", "Pulse rings",
        "Meteors", "Sunset sky",
        "Midnight Blue", "Charcoal", "Forest", "Crimson", "Deep Ocean", "Sunset", "Violet Haze",
        "Mint", "Slate", "Sakura",
        "Christmas Night",
        // 31 - 40: Christmas (animated)
        "Santa's Sleigh", "Snowy Village", "Christmas Lights", "Candy Cane", "Gift Rain",
        "Northern Christmas", "Snow Globe", "Fireplace", "Golden Stars", "Christmas Tree",
        // 41 - 60: animated
        "Lava Lamp", "Galaxy", "Confetti", "Hearts", "Thunderstorm", "Neon Waves", "Pixel Pulse",
        "Clouds", "Sakura Petals", "Autumn Leaves", "Underwater", "Synthwave", "Ender Particles",
        "Nether Portal", "End Void", "Rainbow Flow", "Equalizer", "DNA Helix", "Fog", "Fireworks",
        // 61 - 67: no animation
        "Ice", "Gold", "Royal Purple", "Pure Black", "Christmas Red", "Christmas Green", "Peach",
        // 68: nothing at all - you see the game behind the menu
        "No background",
        // 69 - 78: themed (textures and small animations)
        "Stone", "Neon", "Oak Wood", "Ocean", "Nether", "Ender", "Emerald", "Gold", "Christmas", "Winter",
        // 79 - 86: strong colours
        "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink",
        // 87 - 92: Christmas lights and falling snowflakes
        "Lights Night", "Lights Red", "Lights Green", "Lights Blue", "Lights Purple", "Lights Gold",
        // 93 - 118: clean animated backgrounds
        "Midnight Glow", "Mesh Gradient", "Ocean Glow", "Sunrise Glow", "Mint Breeze",
        "Silk Waves", "Deep Sea Waves", "Rose Waves", "Floating Dust", "Constellation",
        "Northern Lights", "Nebula", "Light Beams", "Glass Grid", "Dot Pulse",
        "Ripple", "Bokeh Warm", "Bokeh Blue", "Quiet Snow", "Lava Glow",
        "Vapor Sun", "Star Drift", "Prism", "Monochrome", "Royal Gold", "Cyber Scan"
    };
    private static final int NO_BG = 68;
    /** 79 - 86: strong colour gradients {top, bottom} */
    private static final int[][] COLOR_BG = {
        {0xFFFF3B3B, 0xFF7A0A0A}, {0xFFFF8C1A, 0xFF7A3300}, {0xFFFFD21F, 0xFF7A5A00}, {0xFF2EE064, 0xFF0A5E24},
        {0xFF1FE3FF, 0xFF00596E}, {0xFF3B74FF, 0xFF0B1F7A}, {0xFFA64BFF, 0xFF350A7A}, {0xFFFF4FB4, 0xFF7A0F52}
    };
    /** Order of the background tiles: "No background" comes last. */
    private static int bgOrder(int pos) {
        if (pos < NO_BG) return pos;
        return pos == BG_NAMES.length - 1 ? NO_BG : pos + 1;
    }
    private static final int[][] STATIC_BG2 = {
        {0xFFBFE6FF, 0xFF4C8DC8}, {0xFFF6D365, 0xFF8A5A12}, {0xFF4B1D8F, 0xFF12052B}, {0xFF050505, 0xFF000000},
        {0xFFB3121F, 0xFF3A0508}, {0xFF1C7A3A, 0xFF062712}, {0xFFFFC8A8, 0xFFE07A6A}
    };
    // static gradients, index = background index - 20
    private static final int[][] STATIC_BG = {
        {0xFF0B1030, 0xFF1B2A6B}, {0xFF1A1A1F, 0xFF2E2E36}, {0xFF0B2A14, 0xFF1F5A2C},
        {0xFF2A0508, 0xFF6B1018}, {0xFF021A2E, 0xFF0B4A6B}, {0xFF2B1038, 0xFFFF8A4D},
        {0xFF1E1038, 0xFF5B3A9E}, {0xFF0B2A2A, 0xFF2FB38E}, {0xFF20252E, 0xFF4A5566},
        {0xFF3A1230, 0xFFFF9EC8}
    };
    private static final String[] THEME_NAMES = {
        "Purple Night", "Classic Christmas", "Snowy Winter", "Christmas Night", "Golden Christmas",
        "Aurora Glass", "Sunset", "Deep Ocean", "Nether", "The End", "Forest", "Candy",
        "Midnight", "Terminal", "Paper", "Vanilla"
    };
    // {accent color, background, look}
    private static final int[][] THEME_VALS = {
        {0xFF8A5CFF, 0, 0}, {0xFFE8433F, 0, 0}, {0xFF9FD3FF, 0, 3}, {0xFF3DDC84, 30, 0},
        {0xFFFFC857, 0, 0}, {0xFF5CFFC8, 1, 3}, {0xFFFF8A4D, 1, 4}, {0xFF3D8BFF, 1, 0},
        {0xFFFF4D5A, 2, 1}, {0xFFB36BFF, 2, 3}, {0xFF3DDC84, 0, 4}, {0xFFFF5CC8, 1, 0},
        {0xFF5C7CFF, 2, 0}, {0xFF39FF14, 2, 4}, {0xFF444444, 2, 2}, {0xFFAAAAAA, 2, 1}
    };

    // {display name, mod id} - click opens the mod settings
    private static final String[][] FPS_MODS = {
        {"Sodium", "sodium"}, {"Sodium Extra", "sodium-extra"}, {"Entity Culling", "entityculling"},
        {"More Culling", "moreculling"}, {"Dynamic FPS", "dynamic_fps"}, {"ImmediatelyFast", "immediatelyfast"},
        {"Lithium", "lithium"}, {"FerriteCore", "ferritecore"}, {"Krypton", "krypton"},
        {"Bobby", "bobby"}, {"Clumps", "clumps"}, {"Smooth Scroll", "smoothscroll"}
    };
    private static final String[][] VISUAL_MODS = {
        {"Skin Layers 3D", "skinlayers3d"}, {"Wavey Capes", "waveycapes"}, {"More Cosmetics", "morecosmetics"},
        {"Skyboxify", "skyboxify"}, {"LambDynamicLights", "lambdynlights"}, {"Item Physic", "itemphysic"},
        {"Natural Motion Blur", "naturalmotionblur"}, {"No Texture Rotations", "notexturerotations"},
        {"Block Highlight", "custom-block-highlight"}, {"Not Enough Animations", "notenoughanimations"},
        {"Zoomify", "zoomify"}, {"Freelook", "freelook"}, {"Gamma Utils", "gammautils"},
        {"Toggle Name Tags", "togglenametags"}, {"Creamy Keys", "creamykeys"}
    };
    private static final String[] CAT_NAMES = {"FPS & PERFORMANCE", "VISUALS"};
    private static final int[] CAT_COLORS = {0xFF3DDC84, 0xFF8A5CFF};
    private static final String[][][] CATS = {FPS_MODS, VISUAL_MODS};

    // Mods whose settings live inside the Sodium video settings screen
    private static final java.util.Set<String> SODIUM_PAGES = java.util.Set.of(
        "sodium", "sodium-extra", "moreculling", "bobby", "notexturerotations");

    // styled button record (drawn by us, clicked through an invisible vanilla button)
    private static class Btn {
        int x, y, w, h, kind, look;
        int color;   // 0 = normal look, otherwise a coloured button (Updates page)
        String label;
        boolean selected;
        net.minecraft.item.ItemStack icon;
    }

    private static final java.util.Set<String> startupMods = new java.util.HashSet<>();

    /** Remembers which jars were in the mods folder when the game started (to flag new ones after a rescan). */
    public static void snapshotMods() {
        try (java.util.stream.Stream<Path> st = Files.list(FabricLoader.getInstance().getGameDir().resolve("mods"))) {
            st.forEach(p -> startupMods.add(p.getFileName().toString()));
        } catch (Exception ignored) {
        }
    }

    private final List<Btn> btns = new ArrayList<>();
    private final int[] secY = new int[4];
    private int W, H, OX, OY;
    private int dScroll, dMax;
    private boolean listenKey;
    private boolean designClick, designDown, mPrev;
    private String dragId = "";
    private int bgPage = 0;
    private float rawMx, rawMy;
    private final List<int[]> headers = new ArrayList<>();
    private List<String> modFiles = new ArrayList<>();
    private TextFieldWidget searchField;
    private TextFieldWidget linkField;
    private static Text lit(String s) { return Text.literal(Core.tr(s)); }
    private int tw(String s) { return textRenderer.getWidth(Core.tr(s)); }
    private TextFieldWidget packSearch;
    private TextFieldWidget extrasSearch;
    private TextFieldWidget extrasCtx;
    private String ctxLastId = "";
    private static String packQuery = "";
    private static String texQuery = "";
    private String search = "";
    private int scroll = 0;
    private int maxScroll = 0;
    private int listTop = 0, listBottom = 0;
    private final Screen parent;
    private int page = HOME;
    private String note = "";
    private long noteUntil = 0;

    public MenuScreen(Screen parent) {
        super(lit("XLetxzX Styles"));
        this.parent = parent;
    }

    // ---- settings stored in the existing config fields: theme = theme index,
    // ---- background = look * 10 + background mode
    private static int themeAccent() { return THEME_VALS[Config.get().theme % THEME_VALS.length][0]; }

    /**
     * Button / accent colour: your own button colour if you chose one, otherwise (with "Menu matches background")
     * the colour of the chosen background or picture, otherwise the theme colour.
     */
    private static int accent() {
        Config c = Config.get();
        if (c.btnColor != 0) return 0xFF000000 | c.btnColor;
        if (c.matchBg) {
            int bc = hasBgImage() ? BgImages.color(c.bgImage) : BG_ACCENT[bgMode() % BG_ACCENT.length];
            if (bc != 0) return 0xFF000000 | bc;
        }
        return themeAccent();
    }

    /** True when the menu takes its colours from the background / your button colour. */
    private static boolean styled() {
        Config c = Config.get();
        if (c.btnColor != 0) return true;
        if (!c.matchBg) return false;
        return hasBgImage() ? BgImages.color(c.bgImage) != 0 : BG_ACCENT[bgMode() % BG_ACCENT.length] != 0;
    }

    private static int mixCol(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (a & 0xFF000000) | (r << 16) | (g << 8) | bl;
    }

    /** A dark menu colour, tinted with the accent when the menu matches the background. */
    private static int tint(int base, float t) { return styled() ? mixCol(base, accent(), t) : base; }

    // the menu's dark colours (buttons, borders, panels) - tinted like the background
    private static int cBtn() { return tint(0xFF1C1F2E | 0, 0.16f); }
    private static int cBtnHov() { return tint(0xFF262A3C | 0, 0.26f); }
    private static int cBorder() { return tint(0xFF3B4056 | 0, 0.42f); }
    private static int cPanel() { return tint(0xDD0D0F1A | 0, 0.12f); }
    private static int cSel() { return tint(0xFF2A2250 | 0, 0.35f); }
    private static int cCalm() { return tint(0xFF2E3246 | 0, 0.28f); }
    private static int cFrame() { return tint(0xFF2A2E44 | 0, 0.3f); }

    /** Matching button colour of every background (0 = keep the theme colour). */
    private static final int[] BG_ACCENT = {
        0, 0, 0, 0,                                                                   // 0-3 classic: theme colour
        0x5CFFC8, 0x9FB4FF, 0x39FF14, 0xFF7A2E, 0x3DA5FF, 0xFF4FD8, 0x5CD6FF, 0xFFE066, 0x7FA8D6, 0xB36BFF,
        0x6FA8FF, 0xBFE6FF, 0xFF5CC8, 0x3DD5FF, 0xFF9A3D, 0xFF8A4D,                     // 4-19
        0x3D6BFF, 0x9A9AAA, 0x3DDC84, 0xFF4D5A, 0x2FA8E0, 0xFF8A4D, 0xA77BFF, 0x2FD3A0, 0x7A8BA6, 0xFF8CC0,   // 20-29
        0xE8433F,                                                                     // 30 Christmas Night
        0xE8433F, 0xFFC857, 0xE8433F, 0xFF4D6A, 0xFFC857, 0x3DDC84, 0x9FD3FF, 0xFF7A2E, 0xFFC857, 0x2FB35A,   // 31-40
        0xFF6A3D, 0xB36BFF, 0xFF5CC8, 0xFF4D7A, 0x9FB4FF, 0x3DFFE0, 0x5C7CFF, 0x7FC4FF, 0xFF9EC8, 0xFF9A2E,   // 41-50
        0x2FC4D6, 0xFF4FD8, 0xB36BFF, 0xA03DFF, 0xD6CC8A, 0xFF5C8A, 0x3DDC84, 0x3DD5FF, 0xAAB4C8, 0xFFC857,   // 51-60
        0x5CB8FF, 0xFFC857, 0x9A5CFF, 0xCCCCCC, 0xFF4D5A, 0x3DDC84, 0xFF9A7A,           // 61-67
        0,                                                                            // 68 no background
        0xA8AAB0, 0x00E5FF, 0xD9A066, 0x3DB4FF, 0xFF6A3D, 0xCC5CFF, 0x3DE07F, 0xFFD24A, 0xFF4D5A, 0xBFE6FF,   // 69-78 themed
        0xFF6B6B, 0xFFA64D, 0xFFE066, 0x5CF08A, 0x5CEEFF, 0x6B9BFF, 0xC28AFF, 0xFF85CC,                       // 79-86 colours
        0xFFD25A, 0xFF5A5A, 0x6BE08A, 0x5AB4FF, 0xB36BFF, 0xFFD25A,                                             // 87-92 lights
        0x7A8CFF, 0xFF7AC8, 0x3DD5C8, 0xFF9A5C, 0x5CE0A8, 0xB08CFF, 0x3D9BFF, 0xFF7A9A, 0xCFD8FF, 0x9FC4FF,     // 93-102 clean
        0x5CFFB4, 0xD36BFF, 0xFFE6A0, 0x7FD3FF, 0x5CC8FF, 0x5CB8FF, 0xFFB45C, 0x5C9BFF, 0xCFE6FF, 0xFF6A3D,     // 103-112
        0xFF6AC8, 0xBFD0FF, 0xC88CFF, 0xBBBBBB, 0xFFC857, 0x00E5FF                                              // 113-118
    };

    /** Button colours to choose from on the Look page (0 = automatic). */
    private static final int[] BTN_COLS = {0x8A5CFF, 0xE8433F, 0x3DDC84, 0x3D8BFF, 0xFFC857, 0xFF8A4D, 0xFF5CC8, 0x3DD5FF, 0x9FD3FF, 0xAAAAAA};
    private static int look() { return Math.floorMod(Config.get().background / 10, 5); }
    private static int bgMode() { return Math.floorMod(Config.get().bgIndex, BG_NAMES.length); }
    private static void setLook(int l) { Config.get().background = l * 10; Config.save(); }
    private static void setBg(int b) { Config.get().bgIndex = b; Config.get().bgImage = ""; Config.save(); }

    private static boolean hasBgImage() { String s = Config.get().bgImage; return s != null && !s.isEmpty(); }

    private static List<String> bgList = new ArrayList<>();
    private static long bgListAt;

    /** Own pictures in the folder (read again every 2 seconds, so new files show up by themselves). */
    private static List<String> bgImages() {
        long now = System.currentTimeMillis();
        if (now - bgListAt > 2000) { bgListAt = now; bgList = BgImages.list(); }
        return bgList;
    }

    private void importBgImages(List<Path> files) {
        String last = null;
        int n = 0;
        for (Path p : files) { String s = BgImages.importFile(p); if (s != null) { last = s; n++; } }
        if (last != null) {
            Config.get().bgImage = last;
            Config.save();
            bgListAt = 0;
            showNote(n == 1 ? "Background set: " + last : n + " pictures added - the last one is your background now.");
        } else if (!files.isEmpty()) showNote("Only pictures (PNG, JPG, BMP, GIF) can be used as background.");
    }

    private void showNote(String s) {
        note = s;
        noteUntil = System.currentTimeMillis() + 5000;
    }

    private void openConfig(String name, String modId) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!modId.equals("sodium") && !modId.equals("sodium-extra")) {
            try {
                Class<?> c = Class.forName("com.terraformersmc.modmenu.ModMenu");
                Object s = c.getMethod("getConfigScreen", String.class, Screen.class).invoke(null, modId, this);
                if (s instanceof Screen scr) {
                    mc.setScreen(scr);
                    return;
                }
            } catch (Throwable t) {
                System.err.println("[XLetxzX] config screen error for " + modId + ": " + t);
            }
        }
        if (SODIUM_PAGES.contains(modId)) {
            try {
                mc.setScreen(new VideoOptionsScreen(this, mc, mc.options));
                return;
            } catch (Throwable t) {
                System.err.println("[XLetxzX] video settings error: " + t);
            }
        }
        showNote(name + " has no in-game settings screen (config file only).");
    }

    /** Opens the vanilla keybind screen (the XLetxzX menu key is listed under "Miscellaneous"). */
    private void openKeybinds() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.setScreen(new KeybindsScreen(this, mc.options));
        } catch (Throwable t) {
            showNote("Could not open the keybind screen.");
        }
    }

    private void openModList() {
        try {
            Class<?> c = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            Object s = c.getConstructor(Screen.class).newInstance(this);
            if (s instanceof Screen scr) {
                MinecraftClient.getInstance().setScreen(scr);
                return;
            }
        } catch (Throwable ignored) {
        }
        showNote("Could not open Mod Menu.");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setLastEnum(SimpleOption opt) {
        try {
            Object cur = opt.getValue();
            if (cur instanceof Enum<?> e) {
                Object[] all = e.getDeclaringClass().getEnumConstants();
                opt.setValue(all[all.length - 1]);
            }
        } catch (Throwable ignored) {
        }
    }

    private void applyFpsPreset() {
        try {
            GameOptions o = MinecraftClient.getInstance().options;
            o.getViewDistance().setValue(8);
            o.getSimulationDistance().setValue(6);
            setLastEnum(o.getParticles());
            o.getEntityDistanceScaling().setValue(0.5);
            o.getMaxFps().setValue(260);
            o.getEnableVsync().setValue(false);
            o.getBiomeBlendRadius().setValue(1);
            o.write();
            showNote("FPS boost applied (render distance 8, minimal particles, VSync off).");
        } catch (Throwable t) {
            showNote("Could not apply FPS boost.");
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setEnumIndex(SimpleOption opt, int index) {
        try {
            Object cur = opt.getValue();
            if (cur instanceof Enum<?> e) {
                Object[] all = e.getDeclaringClass().getEnumConstants();
                int i = index < 0 ? all.length + index : Math.min(index, all.length - 1);
                opt.setValue(all[Math.max(0, i)]);
            }
        } catch (Throwable ignored) {
        }
    }

    /** level 0 = balanced, 1 = maximum, -1 = restore defaults. */
    private void applyFps(int level) {
        try {
            GameOptions o = MinecraftClient.getInstance().options;
            if (level < 0) {
                o.getViewDistance().setValue(12);
                o.getSimulationDistance().setValue(12);
                setEnumIndex(o.getParticles(), 0);
                o.getEntityDistanceScaling().setValue(1.0);
                o.getEnableVsync().setValue(true);
                o.getBiomeBlendRadius().setValue(2);
                o.getEntityShadows().setValue(true);
                setEnumIndex(o.getCloudRenderMode(), -1);
                o.write();
                showNote("Video settings restored.");
                return;
            }
            boolean max = level == 1;
            o.getViewDistance().setValue(max ? 6 : 8);
            o.getSimulationDistance().setValue(max ? 5 : 6);
            setEnumIndex(o.getParticles(), -1);
            o.getEntityDistanceScaling().setValue(max ? 0.5 : 0.75);
            o.getMaxFps().setValue(260);
            o.getEnableVsync().setValue(false);
            o.getBiomeBlendRadius().setValue(max ? 0 : 1);
            o.getEntityShadows().setValue(false);
            setEnumIndex(o.getCloudRenderMode(), 0);
            o.write();
            showNote(max ? "FPS boost: maximum applied." : "FPS boost: balanced applied.");
        } catch (Throwable t) {
            showNote("Could not apply FPS boost.");
        }
    }

    private Btn add(int kind, int x, int y, int w, int h, String label, boolean sel, Runnable r) {
        Btn b = new Btn();
        b.kind = kind; b.x = x; b.y = y; b.w = w; b.h = h; b.label = label; b.selected = sel;
        btns.add(b);
        // during the tour only the tour bubble can be clicked
        if (tourStep < 0 && !iconAsk) addDrawableChild(ButtonWidget.builder(Text.empty(), btn -> r.run()).dimensions(x + OX, y + OY, w, h).build());
        return b;
    }

    private void applyTheme(int i) {
        Config c = Config.get();
        c.theme = i;
        c.background = THEME_VALS[i][2] * 10;
        c.bgIndex = THEME_VALS[i][1];
        Config.save();
        clearAndInit();
    }


    private void startTour() {
        page = HOME;
        tourStep = 0;
        tourOffered = true;
        clearAndInit();
    }

    /** Ends the tour (finished or skipped); it will not open by itself again. */
    private void endTour() {
        tourStep = -1;
        Config.get().tutoDone = true;
        Config.save();
        clearAndInit();
    }

    // ---------------------------------------------------------------- data protection

    /** Draws wrapped text, returns the y below it. */
    private int para(DrawContext ctx, String s, int x, int y, int w, int color) {
        for (net.minecraft.text.OrderedText l : textRenderer.wrapLines(lit(s), w)) {
            ctx.drawText(textRenderer, l, x, y, color, false);
            y += 10;
        }
        return y;
    }

    private void drawPrivacyPage(DrawContext ctx, int acc) {
        int w = Math.min(420, W - 40);
        ctx.drawText(textRenderer, lit("Data protection"), 90, 40, 0xFFFFFFFF, false);
        para(ctx, "Shows your Discord friends that you play Minecraft with XLetxzX Styles (with a DOWNLOAD button to the XLetxzX Discord). Only works with the Discord app on this PC.", 20, 62, w, 0xFF9EA0B8);
        int y = para(ctx, "Counts how many people play with the mod. Sends your Minecraft name and the mod version every 20 seconds while you are in a world (leaving the world shows you as offline at once). Nothing else - no IP addresses are stored, no chat, no worlds. Turning it off removes your name at once; names not seen for 30 days are deleted.", 20, 118 - 2 + 46, w, 0xFF9EA0B8);
        y = para(ctx, "Only the creator of the mod can see the list. Other XLetxzX Styles players on the same server see the mod icon next to your name while this is on.", 20, y + 2, w, 0xFF6F7290);
        y = para(ctx, "Shows the XLetxzX Styles icon next to the names of players who use the mod (above their head and in the tab list). To find them, the names in your tab list are sent to the counter - they are only compared, not saved.", 20, y + 40, w, 0xFF9EA0B8);
        // who you can see
        para(ctx, "Note: you only see the icon at players who also switched on the online counter. Players who switched it off use the mod too, but stay hidden.", 20, Math.max(y, 246) + 26, w, 0xFFFFC857);
    }

    private boolean ownerListOpen, ownerClickUsed;
    private boolean iconAsk, iconAskChecked;
    private int logScroll, logMax;   // Changelog page

    /** "Show your icon?" - asked once when the menu opens (new players, and players who said no before v1.5). */
    private void drawIconAsk(DrawContext ctx, int mx, int my, boolean click, int acc) {
        ctx.fill(0, 0, W, H, 0xC0000000);
        int bw = Math.min(280, W - 40);
        String txt = "Other XLetxzX Styles players see the mod icon next to your name - and you see theirs. "
            + "For this, your Minecraft name and the mod version are sent every 20 seconds while you play. "
            + "Nothing else. The creator of the mod can see who plays.";
        String small = "You can change this any time in Settings > Data protection.";
        List<net.minecraft.text.OrderedText> lines = textRenderer.wrapLines(lit(txt), bw - 20);
        List<net.minecraft.text.OrderedText> lines2 = textRenderer.wrapLines(lit(small), bw - 20);
        int bh = 40 + lines.size() * 10 + 6 + lines2.size() * 10 + 12 + 24 + 22;
        int bx = (W - bw) / 2, by = Math.max(8, (H - bh) / 2);
        ctx.fill(bx + 3, by + 3, bx + bw + 3, by + bh + 3, 0x66000000);
        box(ctx, bx, by, bw, bh, acc, 0xF2141722, true);
        ctx.fill(bx + 1, by + 1, bx + bw - 1, by + 3, acc);
        ctx.drawText(textRenderer, lit("Show your XLetxzX icon?"), bx + 10, by + 12, 0xFFFFFFFF, true);
        int ty = by + 30;
        for (net.minecraft.text.OrderedText l : lines) { ctx.drawText(textRenderer, l, bx + 10, ty, 0xFFC8CAD8, false); ty += 10; }
        ty += 6;
        for (net.minecraft.text.OrderedText l : lines2) { ctx.drawText(textRenderer, l, bx + 10, ty, 0xFF8F91A8, false); ty += 10; }
        // big Yes button over the whole width, small "No thanks" below
        int yy = ty + 12;
        String yes = "Yes, show my icon";
        boolean hy = inRect(mx, my, bx + 10, yy, bw - 20, 20);
        box(ctx, bx + 10, yy, bw - 20, 20, acc, hy ? (acc | 0xFF303030) : acc, true);
        ctx.drawText(textRenderer, lit(yes), bx + (bw - tw(yes)) / 2, yy + 6, 0xFFFFFFFF, true);
        String no = "No thanks";
        int nx = bx + (bw - tw(no)) / 2, ny = yy + 28;
        boolean hn = inRect(mx, my, nx - 4, ny - 3, tw(no) + 8, 14);
        ctx.drawText(textRenderer, lit(no), nx, ny, hn ? 0xFFFFFFFF : 0xFF8F91A8, false);
        if (click && (hy || hn)) {
            Core.call("setOnlineCounter", hy);
            iconAsk = false;
            clearAndInit();
        }
    }

    /** Owner only: who plays with the mod right now (opened by clicking "N online" at the top). */
    private void drawOwnerList(DrawContext ctx, int mx, int my, boolean click, int acc) {
        Object n = Core.call("onlineNames");
        String all = n == null ? "" : n.toString();
        List<String> names = new ArrayList<>();
        for (String s : all.split(",\\s*")) if (!s.isBlank()) names.add(s.trim());
        int total = Core.num("onlineTotal");
        int cols = names.size() > 12 ? 2 : 1, colW = 110;
        int rows = Math.max(1, (names.size() + cols - 1) / cols);
        int bw = Math.max(200, cols * colW + 20), bh = 46 + Math.min(rows, 16) * 12 + 22;
        int bx = 28, by = 30;
        ctx.fill(bx + 3, by + 3, bx + bw + 3, by + bh + 3, 0x66000000);
        box(ctx, bx, by, bw, bh, acc, 0xF2141722, true);
        ctx.fill(bx + 1, by + 1, bx + bw - 1, by + 3, 0xFF3DDC84);
        ctx.drawText(textRenderer, lit("Playing right now: " + names.size()), bx + 10, by + 10, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, lit("refreshed every 20 seconds"), bx + 10, by + 22, 0xFF8F91A8, false);
        int y0 = by + 38;
        if (names.isEmpty()) ctx.drawText(textRenderer, lit("Nobody is online right now."), bx + 10, y0, 0xFFC8CAD8, false);
        for (int i = 0; i < names.size() && i / cols < 16; i++) {
            int cx = bx + 10 + (i % cols) * colW, cy = y0 + (i / cols) * 12;
            ctx.fill(cx, cy + 2, cx + 4, cy + 6, 0xFF3DDC84);
            String nm = names.get(i);
            while (nm.length() > 2 && tw(nm) > colW - 14) nm = nm.substring(0, nm.length() - 1);
            ctx.drawText(textRenderer, lit(nm), cx + 8, cy, 0xFFE6E6F2, false);
        }
        if (names.size() > cols * 16) ctx.drawText(textRenderer, lit("+ " + (names.size() - cols * 16) + " more"), bx + 10, by + bh - 30, 0xFF8F91A8, false);
        if (total >= 0) ctx.drawText(textRenderer, lit(total + " players in the last 30 days"), bx + 10, by + bh - 16, 0xFF8F91A8, false);
        // a click outside the list closes it
        if (click && !inRect(mx, my, bx, by, bw, bh)) ownerListOpen = false;
    }

    /** Tab width: smaller in a narrow window, so the tabs never run into the icons at the top right. */
    private int tabW() { return Math.max(40, Math.min(60, (W - 152 - 118 - (TABS.length - 1) * 4) / TABS.length)); }

    private int tabX0() {
        int all = TABS.length * tabW() + (TABS.length - 1) * 4;
        return Math.max(118, Math.min((W - all) / 2, W - 152 - all));
    }

    /** Area of the start page the current tour step points at (window coordinates). */
    private int[] tourRect() {
        int t = TOUR_TARGET[Math.max(0, Math.min(TOUR_TARGET.length - 1, tourStep))];
        int tx0 = tabX0(), ts = tabW() + 4;
        switch (t) {
            case 1: return new int[]{tx0 - 2, 3, TABS.length * ts, 22};
            case 2: return new int[]{tx0 + ts - 2, 3, ts, 22};
            case 3: return new int[]{tx0 + 2 * ts - 2, 3, ts, 22};
            case 4: return new int[]{W - 78, 3, 24, 22};
            case 5: return new int[]{W - 30, 3, 24, 22};
            case 6: return new int[]{tx0 - 2, 3, ts, 22};
            case 7: return new int[]{W - 170, 42, 164, 132};
            case 8: return new int[]{W - 126, 3, 24, 22};
            case 9: return new int[]{W - 102, 3, 24, 22};
            case 10: return new int[]{W - 54, 3, 24, 22};
            case 11: return new int[]{0, H - 24, W, 24};
            default: {
                int img = (W - 176) / 3;
                int cx = (20 + img + 20 + W - 176 - 10) / 2;
                int gy = H < 300 ? 25 : 28;
                int by = Math.max(80, H / 2 - 10 - (H < 300 ? 28 : 0));
                return new int[]{cx - 117, by - 64, 234, gy * 2 + 22 + 62 + 36};
            }
        }
    }

    private boolean inRect(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Tour overlay: dims everything except the highlighted area and shows a text bubble. */
    private void drawTour(DrawContext ctx, int mx, int my, boolean click, int acc) {
        int[] r = tourRect();
        int dim = 0xB0000000;
        ctx.fill(0, 0, W, r[1], dim);
        ctx.fill(0, r[1] + r[3], W, H, dim);
        ctx.fill(0, r[1], r[0], r[1] + r[3], dim);
        ctx.fill(r[0] + r[2], r[1], W, r[1] + r[3], dim);
        frame(ctx, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, acc);
        frame(ctx, r[0] - 2, r[1] - 2, r[2] + 4, r[3] + 4, (acc & 0x00FFFFFF) | 0x66000000);

        String[] step = TOUR[tourStep];
        boolean toggle = step.length > 2 && "online".equals(step[2]);
        int bw = Math.min(240, W - 40);
        List<net.minecraft.text.OrderedText> lines = textRenderer.wrapLines(lit(step[1]), bw - 20);
        int bh = 52 + lines.size() * 10 + 22 + (toggle ? 24 : 0);
        int bx, by;
        if (r[0] + r[2] + 14 + bw <= W - 8) {          // right of the highlight
            bx = r[0] + r[2] + 14;
            by = Math.max(36, Math.min(H - 30 - bh, r[1] + Math.min(r[3], 40) / 2 - 20));
        } else if (r[0] - 14 - bw >= 8 && r[3] > 30) {  // left of a big highlight (tiles)
            bx = r[0] - 14 - bw;
            by = Math.max(36, Math.min(H - 30 - bh, r[1]));
        } else if (r[1] > H / 2) {                       // above the bottom bar
            bx = (W - bw) / 2;
            by = r[1] - 14 - bh;
        } else if (r[3] <= 30) {                          // below a small highlight at the top
            bx = Math.max(8, Math.min(W - bw - 8, r[0] + r[2] / 2 - bw / 2));
            by = r[1] + r[3] + 12;
        } else {                                          // centred on the window
            bx = (W - bw) / 2;
            by = Math.max(36, (H - bh) / 2);
        }
        ctx.fill(bx + 2, by + 3, bx + bw + 2, by + bh + 3, 0x66000000);
        box(ctx, bx, by, bw, bh, acc, 0xF2141722, true);
        ctx.fill(bx + 1, by + 1, bx + bw - 1, by + 3, acc);
        ctx.drawText(textRenderer, lit("Tuto  ·  " + (tourStep + 1) + " / " + TOUR.length), bx + 10, by + 9, acc, false);
        // progress bar
        int pbw = bw - 20 - tw("Tuto  ·  00 / 00") - 10;
        if (pbw > 20) {
            int pbx = bx + bw - 10 - pbw;
            ctx.fill(pbx, by + 12, pbx + pbw, by + 14, 0xFF2A2E42);
            ctx.fill(pbx, by + 12, pbx + pbw * (tourStep + 1) / TOUR.length, by + 14, acc);
        }
        ctx.drawText(textRenderer, lit(step[0]), bx + 10, by + 22, 0xFFFFFFFF, true);
        int ty = by + 36;
        for (net.minecraft.text.OrderedText l : lines) { ctx.drawText(textRenderer, l, bx + 10, ty, 0xFFC8CAD8, false); ty += 10; }

        // online counter switch (in the tutorial instead of a pop-up at start)
        boolean ht = false;
        if (toggle) {
            boolean on = Core.bool("onlineCounter");
            String tl = "Online counter: " + (on ? "ON" : "OFF");
            int tW = tw(tl) + 20, tY = ty + 4;
            ht = inRect(mx, my, bx + 10, tY, tW, 16);
            box(ctx, bx + 10, tY, tW, 16, on ? acc : cBorder(), on ? (ht ? (acc | 0xFF303030) : acc) : (ht ? cBtnHov() : cBtn()), true);
            ctx.drawText(textRenderer, lit(tl), bx + 20, tY + 4, 0xFFFFFFFF, false);
        }

        // buttons
        boolean last = tourStep == TOUR.length - 1;
        String next = last ? "Done" : "Next";
        int nw = Math.max(44, tw(next) + 16), by2 = by + bh - 24;
        int nx = bx + 10;
        boolean hn = inRect(mx, my, nx, by2, nw, 16);
        box(ctx, nx, by2, nw, 16, acc, hn ? (acc | 0xFF303030) : acc, true);
        ctx.drawText(textRenderer, lit(next), nx + (nw - tw(next)) / 2, by2 + 4, 0xFFFFFFFF, true);
        int px = nx + nw + 6, pw2 = Math.max(40, tw("Back") + 14);
        boolean hb = tourStep > 0 && inRect(mx, my, px, by2, pw2, 16);
        if (tourStep > 0) {
            box(ctx, px, by2, pw2, 16, hb ? acc : cBorder(), hb ? cBtnHov() : cBtn(), true);
            ctx.drawText(textRenderer, lit("Back"), px + (pw2 - tw("Back")) / 2, by2 + 4, 0xFFDDDDEE, false);
        }
        String skip = "Skip";
        int sx = bx + bw - tw(skip) - 10;
        boolean hs = inRect(mx, my, sx - 3, by2, tw(skip) + 6, 16);
        ctx.drawText(textRenderer, lit(skip), sx, by2 + 4, hs ? 0xFFFFFFFF : 0xFF8F91A8, false);

        if (click) {
            if (ht) Core.call("setOnlineCounter", !Core.bool("onlineCounter"));
            else if (hn) { if (last) endTour(); else tourStep++; }
            else if (hb) tourStep--;
            else if (hs) endTour();
        }
    }

    private void openModsFolder() {
        try {
            Files.createDirectories(modsDir());
            net.minecraft.util.Util.getOperatingSystem().open(modsDir().toUri());
        } catch (Throwable t) {
            showNote("Could not open the folder: " + t.getMessage());
        }
    }

    private void computeWindow() {
        int sw = this.width, sh = this.height;
        W = Math.min(sw - 8, Math.max(480, Math.min(900, sw * 84 / 100)));
        W = Math.max(Math.min(400, sw - 8), Math.min(sw - 8, W * Math.max(60, Math.min(130, Config.get().winScale)) / 100));
        H = Math.min(sh - 8, Math.max(300, Math.min(460, sh * 80 / 100)));
        OX = (sw - W) / 2;
        OY = (sh - H) / 2;
    }


    private Path modsDir() {
        return FabricLoader.getInstance().getGameDir().resolve("mods");
    }

    private static boolean isFabricMod(Path p) {
        try (java.util.zip.ZipFile z = new java.util.zip.ZipFile(p.toFile())) {
            return z.getEntry("fabric.mod.json") != null;
        } catch (Exception e) {
            return false;
        }
    }

    private List<String> listMods() {
        try (java.util.stream.Stream<Path> st = Files.list(modsDir())) {
            List<String> out = new ArrayList<>();
            st.forEach(p -> {
                String n = p.getFileName().toString();
                if (n.toLowerCase().endsWith(".jar")) out.add(n);
            });
            java.util.Collections.sort(out);
            return out;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /** Drag & drop of .jar files onto the window copies them into the mods folder. */
    @Override
    public void onFilesDropped(List<Path> paths) {
        int ok = 0;
        String last = "";
        // pictures dropped onto the window become your menu background
        List<Path> pics = new ArrayList<>();
        for (Path p : paths) if (BgImages.isImage(p.getFileName().toString())) pics.add(p);
        if (!pics.isEmpty()) {
            importBgImages(pics);
            page = DESIGN;
            clearAndInit();
            paths = new ArrayList<>(paths);
            paths.removeAll(pics);
        }
        for (Path p : paths) {
            String n = p.getFileName().toString();
            if (n.toLowerCase().endsWith(".zip")) {
                try {
                    Path rp = FabricLoader.getInstance().getGameDir().resolve("resourcepacks");
                    Files.createDirectories(rp);
                    Files.copy(p, rp.resolve(n), StandardCopyOption.REPLACE_EXISTING);
                    showNote("Added texture pack " + n);
                    Core.call("rescanPacks");
                    page = IMPORT;
                    clearAndInit();
                } catch (Exception e) {
                    showNote("Import failed: " + e.getMessage());
                }
                continue;
            }
            if (!n.toLowerCase().endsWith(".jar")) { showNote("Drop a texture pack (.zip) or a mod (.jar)."); continue; }
            if (!isFabricMod(p)) { showNote(n + " is not a Fabric mod."); continue; }
            try {
                Files.createDirectories(modsDir());
                Files.copy(p, modsDir().resolve(n), StandardCopyOption.REPLACE_EXISTING);
                ok++;
                last = n;
            } catch (Exception e) {
                showNote("Import failed: " + e.getMessage());
            }
        }
        if (ok > 0) {
            showNote(ok == 1 ? "Imported " + last + " - restart the game to load it."
                    : "Imported " + ok + " mods - restart the game to load them.");
            page = IMPORT;
            clearAndInit();
        }
    }

    /** Downloads a mod from a direct https link into the mods folder. */
    private void downloadMod(String raw) {
        final String link = raw == null ? "" : raw.trim();
        if (link.isEmpty()) { showNote("Paste a direct download link first."); return; }
        showNote("Downloading...");
        Thread th = new Thread(() -> {
            String msg;
            try {
                URI u = URI.create(link);
                if (!"https".equalsIgnoreCase(u.getScheme())) throw new IllegalStateException("the link must start with https://");
                HttpClient hc = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
                HttpRequest req = HttpRequest.newBuilder(u).header("User-Agent", "XLetxzX-Styles").build();
                HttpResponse<InputStream> resp = hc.send(req, HttpResponse.BodyHandlers.ofInputStream());
                if (resp.statusCode() != 200) throw new IllegalStateException("server answered " + resp.statusCode());
                String path = resp.uri().getPath();
                String fn = path.substring(path.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9._+-]", "_");
                if (!fn.toLowerCase().endsWith(".jar")) throw new IllegalStateException("the link must point to a .jar file");
                Path dir = modsDir();
                Files.createDirectories(dir);
                Path tmp = dir.resolve(fn + ".part");
                long max = 100L * 1024 * 1024;
                try (InputStream in = resp.body(); OutputStream out = Files.newOutputStream(tmp)) {
                    byte[] buf = new byte[8192];
                    long total = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > max) throw new IllegalStateException("file is too big");
                        out.write(buf, 0, n);
                    }
                }
                if (!isFabricMod(tmp)) {
                    Files.deleteIfExists(tmp);
                    throw new IllegalStateException("that file is not a Fabric mod");
                }
                Files.move(tmp, dir.resolve(fn), StandardCopyOption.REPLACE_EXISTING);
                msg = "Imported " + fn + " - restart the game to load it.";
            } catch (Exception e) {
                msg = "Download failed: " + e.getMessage();
            }
            final String m = msg;
            MinecraftClient.getInstance().execute(() -> {
                showNote(m);
                if (page == IMPORT) clearAndInit();
            });
        }, "XLetxzX-Import");
        th.setDaemon(true);
        th.start();
    }

    private int contentHeight(int cols, String q) {
        int h = 0;
        for (int c = 0; c < CATS.length; c++) {
            int n = 0;
            for (String[] m : CATS[c]) if (m[0].toLowerCase().contains(q)) n++;
            if (n == 0) continue;
            h += 20 + ((n + cols - 1) / cols) * 30 + 6;
        }
        return h;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (page == MODLIST) {
            scroll = (int) Math.max(0, scroll - verticalAmount * 28);
            clearAndInit();
            return true;
        }
        if (page == DESIGN) {
            dScroll = Math.max(0, Math.min(dMax, dScroll - (int) (verticalAmount * 28)));
            return true;
        }
        if (page == CHANGELOG) {
            logScroll = Math.max(0, Math.min(logMax, logScroll - (int) (verticalAmount * 28)));
            return true;
        }
        if (page == EXTRAS || page == PACKS || page == SETTINGS || page == IMPORT || page == PRESETS) {
            Core.call("scroll", page == EXTRAS ? 1 : page == PACKS ? 2 : page == SETTINGS ? 3 : page == PRESETS ? 5 : 4, mouseX, mouseY, verticalAmount);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    protected void init() {
        Core.clearTr();
        computeWindow();
        btns.clear();
        headers.clear();
        searchField = null;
        linkField = null;
        packSearch = null;
        extrasSearch = null;
        extrasCtx = null;
        ctxLastId = "";
        Config c = Config.get();
        int areaW = W - 40;

        Core.call("updAutoCheck");   // once per game start, only when "check when the menu opens" is on
        // first: the "show your icon?" question (new players and players who said no in an older version)
        if (page == HOME && !iconAskChecked) {
            iconAskChecked = true;
            iconAsk = Core.bool("iconAskNeeded");
        }
        // the tutorial starts by itself the first time (until it was finished or skipped)
        if (page == HOME && tourStep < 0 && !iconAsk && !tourOffered && c.tourAuto && !c.tutoDone) {
            tourOffered = true;
            tourStep = 0;
        }

        // tabs
        int tabW = tabW();
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            int tx0 = tabX0();
            add(5, tx0 + i * (tabW + 4), 5, tabW, 18, TABS[i], page == TAB_PAGES[i], () -> { page = TAB_PAGES[idx]; scroll = 0; clearAndInit(); });
        }
        // icons (top right)
        add(16, W - 148, 5, 20, 18, "Updates", page == UPDATES, () -> { page = UPDATES; clearAndInit(); });
        add(15, W - 124, 5, 20, 18, "Presets", page == PRESETS, () -> { page = PRESETS; clearAndInit(); });
        add(13, W - 100, 5, 20, 18, "Changelog", page == CHANGELOG, () -> { page = CHANGELOG; clearAndInit(); });
        add(14, W - 76, 5, 20, 18, "Look & backgrounds", page == DESIGN, () -> { page = DESIGN; clearAndInit(); });
        add(6, W - 52, 5, 20, 18, "Texture packs", page == IMPORT, () -> { page = IMPORT; clearAndInit(); });
        add(8, W - 28, 5, 20, 18, "Settings", page == SETTINGS, () -> { page = SETTINGS; clearAndInit(); });

        if (page == HOME) {
            int img = (W - 176) / 3;
            int regionStart = 20 + img + 20;
            int regionEnd = W - 176 - 10;
            int bx = (regionStart + regionEnd) / 2 - 95;
            int gy = H < 300 ? 25 : 28;
            int bh = H < 300 ? 20 : 22;
            int by = Math.max(80, H / 2 - 10 - (H < 300 ? 28 : 0));
            add(1, bx, by, 190, bh, "Continue", false, this::close);
            add(0, bx, by + gy, 190, bh, "TXT textures", false, () -> { page = PACKS; clearAndInit(); });
            add(0, bx, by + gy * 2, 190, bh, "Credits", false, () -> { page = CREDITS; clearAndInit(); });
            // tiles: 2 columns x 3 rows, all the same size, each with an item icon
            int tx = W - 168, ty = 44, tw = 78, th = 40, tg = 4;
            add(10, tx, ty, tw, th, "Extras|" + Core.num("hudOn") + " HUD on", false, () -> { page = EXTRAS; clearAndInit(); }).icon = new net.minecraft.item.ItemStack(net.minecraft.item.Items.NETHER_STAR);
            add(10, tx + tw + tg, ty, tw, th, "TXT|" + Core.num("mixChanged") + " changed", false, () -> { page = PACKS; clearAndInit(); }).icon = new net.minecraft.item.ItemStack(net.minecraft.item.Items.END_CRYSTAL);
            add(10, tx, ty + th + tg, tw, th, "Settings|FPS & keys", false, () -> { page = SETTINGS; clearAndInit(); }).icon = new net.minecraft.item.ItemStack(net.minecraft.item.Items.COMPARATOR);
            add(10, tx + tw + tg, ty + th + tg, tw, th, "Look|Themes", false, () -> { page = DESIGN; clearAndInit(); }).icon = new net.minecraft.item.ItemStack(net.minecraft.item.Items.PAINTING);
            add(10, tx, ty + 2 * (th + tg), tw, th, "Changelog|What's new", false, () -> { page = CHANGELOG; clearAndInit(); }).icon = new net.minecraft.item.ItemStack(net.minecraft.item.Items.WRITABLE_BOOK);
            add(10, tx + tw + tg, ty + 2 * (th + tg), tw, th, "Tuto|How it works", false, this::startTour).icon = new net.minecraft.item.ItemStack(net.minecraft.item.Items.COMPASS);
        } else if (page == DESIGN) {
            add(0, 20, 36, 60, 16, "< Back", false, () -> { page = HOME; clearAndInit(); });
        } else if (page == SETTINGS) {
            boolean dc = Core.bool("discord");
            int bw = 170;
            // menu width (60 - 130 %), right next to the title
            int ws = Math.max(60, Math.min(130, c.winScale));
            add(0, 86, 36, 18, 16, "-", false, () -> { c.winScale = Math.max(60, ws - 5); Config.save(); clearAndInit(); });
            add(0, 106, 36, 76, 16, "Width " + ws + "%", false, () -> { c.winScale = 100; Config.save(); clearAndInit(); });
            add(0, 184, 36, 18, 16, "+", false, () -> { c.winScale = Math.min(130, ws + 5); Config.save(); clearAndInit(); });
            add(0, 20, 76, bw, 20, "Keybinds", false, this::openKeybinds);
            add(2, 20, 100, bw, 20, "Tuto at start: " + (c.tourAuto ? "ON" : "OFF"), c.tourAuto, () -> {
                c.tourAuto = !c.tourAuto;
                if (c.tourAuto) c.tutoDone = false;   // switched on again: show it next time
                Config.save(); clearAndInit();
            });
            add(0, 20, 124, bw, 20, "Credits", false, () -> { page = CREDITS; clearAndInit(); });
            add(2, 20, 148, bw, 20, "3D mode: " + (c.mode3d ? "ON" : "OFF"), c.mode3d, () -> {
                c.mode3d = !c.mode3d;
                Config.save(); clearAndInit();
            });
            add(0, 20, 172, bw, 20, "Data protection  >", false, () -> { page = PRIVACY; clearAndInit(); });
            add(0, 20, 196, bw, 20, "Restore video settings", false, () -> applyFps(-1));
            add(2, 20, 220, bw, 20, listenKey ? "Press a key..." : "Menu key: " + XLetxzXStylesMenu.keyName(), listenKey, () -> { listenKey = !listenKey; clearAndInit(); });
            Object cur = Core.call("language");
            for (int i = 0; i < LANG_CODES.length; i++) {
                final String code = LANG_CODES[i];
                add(2, 20 + (i % 3) * 57, 240 + (i / 3) * 22, 56, 20, "    " + LANG_NAMES[i], code.equals(cur), () -> {
                    Core.call("setLanguage", code); clearAndInit();
                });
            }
        } else if (page == PRIVACY) {
            add(0, 20, 36, 60, 16, "< Back", false, () -> { page = SETTINGS; clearAndInit(); });
            boolean dcOn = Core.bool("discord"), onOn = Core.bool("onlineCounter");
            int bw = Math.min(260, W - 40);
            add(2, 20, 84, bw, 20, "Discord status: " + (dcOn ? "ON" : "OFF"), dcOn, () -> {
                Core.call("setDiscord", !dcOn); clearAndInit();
            });
            add(2, 20, 140, bw, 20, "Online counter: " + (onOn ? "ON" : "OFF"), onOn, () -> {
                Core.call("setOnlineCounter", !onOn); clearAndInit();
            });
            boolean icOn = Core.bool("modIcons");
            add(2, 20, 246, bw, 20, "Mod icons next to names: " + (icOn ? "ON" : "OFF"), icOn, () -> {
                Core.call("setModIcons", !icOn); clearAndInit();
            });
        } else if (page == PRESETS) {
            add(0, 20, 36, 60, 16, "< Back", false, () -> { page = HOME; clearAndInit(); });
            ctxLastId = "";
            extrasCtx = new TextFieldWidget(textRenderer, OX + 24, OY + 90, 200, 16, lit("Input"));
            extrasCtx.setMaxLength(60000);   // preset / page codes are long
            extrasCtx.setVisible(false);
            extrasCtx.setChangedListener(t -> Core.call("setExtrasCtxText", t));
            addDrawableChild(extrasCtx);
        } else if (page == CREDITS) {
            add(0, 20, H - 50, 120, 18, "Back", false, () -> { page = HOME; clearAndInit(); });
        } else if (page == EXTRAS) {
            int[] r = (int[]) Core.call("extrasSearchRect", OX + 12, OY + 36);
            if (r != null) {
                extrasSearch = new TextFieldWidget(textRenderer, r[0], r[1], r[2], r[3], lit("Search"));
                extrasSearch.setMaxLength(30);
                extrasSearch.setPlaceholder(lit("Search settings..."));
                Object q0 = Core.call("extrasQuery");
                extrasSearch.setText(q0 == null ? "" : q0.toString());
                extrasSearch.setChangedListener(t -> Core.call("setExtrasQuery", t));
                addDrawableChild(extrasSearch);
                extrasCtx = new TextFieldWidget(textRenderer, r[0], r[1], 100, 16, lit("Input"));
                extrasCtx.setMaxLength(256);   // chat hotkeys can be long commands
                extrasCtx.setVisible(false);
                extrasCtx.setChangedListener(t -> Core.call("setExtrasCtxText", t));
                addDrawableChild(extrasCtx);
            }
        } else if (page == IMPORT) {
            int[] r = (int[]) Core.call("packSearchRect", OX + 12, OY + 36, W - 24);
            if (r != null) {
                packSearch = new TextFieldWidget(textRenderer, r[0], r[1], r[2], r[3], lit("Search"));
                packSearch.setMaxLength(40);
                packSearch.setPlaceholder(lit("Search packs..."));
                packSearch.setText(texQuery);
                packSearch.setChangedListener(t -> texQuery = t);
                addDrawableChild(packSearch);
            }
        } else if (page == MODLIST) {
            // MODS: all mods in one list
            int top = 64;
            int bottom = H - 30;
            listTop = top;
            listBottom = bottom;
            searchField = new TextFieldWidget(textRenderer, 20 + OX, 38 + OY, 150, 18, lit("Search"));
            searchField.setMaxLength(40);
            searchField.setPlaceholder(lit("Search mods..."));
            searchField.setText(search);
            searchField.setChangedListener(t -> {
                if (!t.equals(search)) {
                    search = t;
                    scroll = 0;
                    clearAndInit();
                }
            });
            addDrawableChild(searchField);
            if (!search.isEmpty()) setInitialFocus(searchField);
            add(1, 176, 38, 70, 18, "FPS boost", false, () -> applyFps(0));
            add(0, 252, 38, 70, 18, "Mod Menu", false, this::openModList);
            add(0, 328, 38, 70, 18, "Import", false, () -> { page = IMPORT; clearAndInit(); });

            int cols = Math.max(2, Math.min(4, areaW / 150));
            int gap = 6;
            int cw = (areaW - gap * (cols - 1)) / cols;
            int ch = 24;
            String q = search.toLowerCase().trim();
            maxScroll = Math.max(0, contentHeight(cols, q) - (bottom - top));
            scroll = Math.min(scroll, maxScroll);
            int y = top - scroll;
            for (int cat = 0; cat < CATS.length; cat++) {
                List<String[]> vis = new ArrayList<>();
                for (String[] m : CATS[cat]) if (m[0].toLowerCase().contains(q)) vis.add(m);
                if (vis.isEmpty()) continue;
                if (y >= top - 2 && y + 14 <= bottom) headers.add(new int[]{y, cat});
                y += 20;
                for (int i = 0; i < vis.size(); i++) {
                    final String name = vis.get(i)[0];
                    final String id = vis.get(i)[1];
                    int x = 20 + (i % cols) * (cw + gap);
                    int yy = y + (i / cols) * (ch + gap);
                    if (yy >= top && yy + ch <= bottom) {
                        boolean inst = FabricLoader.getInstance().isModLoaded(id);
                        Btn b = add(7, x, yy, cw, ch, name, inst, inst ? () -> openConfig(name, id)
                                : () -> ConfirmLinkScreen.open(this, "https://modrinth.com/mods?q=" + name.replace(" ", "+")));
                        b.look = cat;
                    }
                }
                y += ((vis.size() + cols - 1) / cols) * (ch + gap) + 6;
            }
        } else if (page == PACKS) {
            int[] r = (int[]) Core.call("packSearchRect", OX + 12, OY + 36, W - 24);
            if (r != null) {
                packSearch = new TextFieldWidget(textRenderer, r[0], r[1], r[2], r[3], lit("Search"));
                packSearch.setMaxLength(40);
                packSearch.setPlaceholder(lit("Search packs..."));
                packSearch.setText(packQuery);
                packSearch.setChangedListener(t -> packQuery = t);
                addDrawableChild(packSearch);
            }
        } else if (page == CHANGELOG) {
            add(0, 20, 36, 60, 16, "< Back", false, () -> { page = HOME; clearAndInit(); });
        } else if (page == UPDATES) {
            add(0, 20, 36, 60, 16, "< Back", false, () -> { page = HOME; clearAndInit(); });
            int us = Core.num("updState");
            updShown = us;
            int[] L = updLayout();
            int lx = L[0], lw = L[1], bw = (lw - 6) / 2;
            boolean wide = bw >= 112;
            boolean busy = us == 1 || us == 4;
            add(busy || us == 5 ? 2 : 1, lx, 124, bw, 20, us == 1 ? "Checking..." : wide ? "Check for updates" : "Check", false, () -> {
                int s = Core.num("updState");
                if (s != 1 && s != 4 && s != 5) Core.call("updCheck");
            }).color = UPD_BLUE;
            if (us == 5) {
                // downloaded: close the game right here, the new version is put into mods while it closes
                add(1, lx + bw + 6, 124, bw, 20, "Close Minecraft", false, () -> Core.call("updQuit")).color = UPD_ORANGE;
            } else {
                String dl = us == 4 ? "Downloading..." : wide ? "Download & install" : "Download";
                add(us == 3 ? 1 : 2, lx + bw + 6, 124, bw, 20, dl, false, () -> {
                    if (Core.num("updState") == 3) Core.call("updDownload");
                }).color = UPD_GREEN;
            }
            add(0, lx, 148, bw, 20, wide ? "Release page" : "Releases", false,
                () -> ConfirmLinkScreen.open(this, "https://github.com/XLetxzX/XLetxzX-Styles/releases")).color = UPD_PURPLE;
            add(0, lx + bw + 6, 148, bw, 20, wide ? "Open mods folder" : "Mods folder", false, () -> Core.call("updOpenMods")).color = UPD_YELLOW;
        }

        // help on Discord, right next to Close
        String dcLabel = "Join Discord for help";
        int dcW = tw(dcLabel) + 23 + 14;
        add(4, W - 66 - 6 - dcW, H - 20, dcW, 16, dcLabel, false, () -> ConfirmLinkScreen.open(this, DISCORD_URL));
        add(0, W - 66, H - 20, 60, 16, "Close", false, this::close);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // custom background is drawn in render()
    }

    private void drawCentered(DrawContext ctx, String s, int cx, int y, int color) {
        ctx.drawText(textRenderer, lit(s), cx - tw(s) / 2, y, color, true);
    }

    private static int[] palette(int look, boolean hov) {
        return switch (look) {
            case 1 -> new int[]{hov ? 0xFF7A7A8A : 0xFF6B6B6B, 0xFF000000, 0xFFFFFFFF};
            case 2 -> new int[]{hov ? 0xFFE0E0E0 : 0xFFC8C8C8, 0xFF333333, 0xFF202020};
            case 3 -> new int[]{hov ? 0x88FFFFFF : 0x55FFFFFF, 0x99FFFFFF, 0xFFFFFFFF};
            case 4 -> new int[]{hov ? 0xFF2C2C38 : 0xFF1E1E26, 0xFF1E1E26, 0xFFFFFFFF};
            default -> new int[]{hov ? 0xFF2E2E3C : 0xFF23232E, 0xFF3A3A4C, 0xFFFFFFFF};
        };
    }

    /** Outline only, nothing inside. */
    private void frame(DrawContext ctx, int x, int y, int w, int h, int col) {
        ctx.fill(x, y, x + w, y + 1, col);
        ctx.fill(x, y + h - 1, x + w, y + h, col);
        ctx.fill(x, y, x + 1, y + h, col);
        ctx.fill(x + w - 1, y, x + w, y + h, col);
    }

    private float opNow = 1f;
    private float bgA = 1f;

    private int ba(int c) {
        if (bgA >= 0.999f) return c;
        return (Math.max(0, (int) (((c >>> 24) & 255) * bgA)) << 24) | (c & 0xFFFFFF);
    }

    private void fa(DrawContext ctx, int x1, int y1, int x2, int y2, int c) { ctx.fill(x1, y1, x2, y2, ba(c)); }

    private void fg(DrawContext ctx, int x1, int y1, int x2, int y2, int c1, int c2) { ctx.fillGradient(x1, y1, x2, y2, ba(c1), ba(c2)); }

    private int ao(int c) {
        if (opNow >= 0.97f) return c;
        return (Math.max(0, (int) (((c >>> 24) & 255) * (0.25f + 0.75f * opNow))) << 24) | (c & 0xFFFFFF);
    }

    private void box(DrawContext ctx, int x, int y, int w, int h, int border, int bg, boolean round) {
        border = ao(border);
        bg = ao(bg);
        if (round) {
            ctx.fill(x + 1, y, x + w - 1, y + h, border);
            ctx.fill(x, y + 1, x + w, y + h - 1, border);
        } else {
            ctx.fill(x, y, x + w, y + h, border);
        }
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
    }

    private void drawBtn(DrawContext ctx, Btn b, int mx, int my) {
        boolean hov = mx >= b.x && mx < b.x + b.w && my >= b.y && my < b.y + b.h;
        int acc = accent();
        int look = look();
        if (b.kind == 9) {
            if (hov) ctx.fill(b.x, b.y, b.x + b.w, b.y + b.h, 0x22FFFFFF);
            return;
        }
        if (b.kind == 10) { drawTile(ctx, b, hov, acc); return; }
        if (b.kind == 12) { drawToggleRow(ctx, b, hov, acc); return; }
        if (b.kind == 15) { drawPresetIcon(ctx, b, hov, acc); return; }
        if (b.kind == 13) { drawPenIcon(ctx, b, hov, acc); return; }
        if (b.kind == 3) {
            drawCard(ctx, b, hov, acc);
            return;
        }
        if (b.kind == 6) {
            drawImportIcon(ctx, b, hov, acc);
            return;
        }
        if (b.kind == 7) {
            drawModCard(ctx, b, hov, acc);
            return;
        }
        if (b.kind == 14) {
            drawLookIcon(ctx, b, hov, acc);
            return;
        }
        if (b.kind == 8) {
            drawGearIcon(ctx, b, hov, acc);
            return;
        }
        if (b.kind == 16) {
            drawUpdateIcon(ctx, b, hov, acc);
            return;
        }
        boolean d3 = Config.get().mode3d && (b.kind == 0 || b.kind == 1 || b.kind == 2 || b.kind == 4);
        int origY = b.y;
        if (d3 && hov) b.y -= 2;
        int bg, border, text;
        boolean round = look != 1 && look != 2;
        if (b.kind == 4) {
            bg = hov ? 0xFF6D79F5 : 0xFF5865F2; border = bg; text = 0xFFFFFFFF;
        } else if (b.kind == 1) {
            bg = hov ? (acc | 0xFF303030) : acc; border = acc; text = 0xFFFFFFFF;
        } else if (b.kind == 2) {
            bg = hov ? cBtnHov() : cBtn(); border = (b.selected || hov) ? acc : cBorder(); text = 0xFFDDDDEE;
        } else if (b.kind == 5) {
            bg = hov ? cBtnHov() : 0x00000000; border = 0x00000000; text = b.selected ? 0xFFFFFFFF : 0xFFAAAACC;
        } else {
            int[] p = palette(look, hov);
            bg = p[0]; border = p[1]; text = p[2];
        }
        if (b.color != 0 && b.kind != 4 && b.kind != 5) {
            if (b.kind == 2) {   // not usable right now: dim version of its colour
                bg = cBtn(); border = (b.color & 0x00FFFFFF) | 0x77000000; text = blend(b.color, 0xFF8F91A8, 0.55f);
            } else {
                bg = blend(b.color, 0xFF141724, hov ? 0.48f : 0.30f); border = b.color; text = 0xFFFFFFFF;
            }
        }
        if (b.kind == 5) {
            if (hov || b.selected) ctx.fill(b.x, b.y, b.x + b.w, b.y + b.h, hov ? 0x33FFFFFF : 0x22FFFFFF);
            if (b.selected) ctx.fill(b.x, b.y + b.h - 2, b.x + b.w, b.y + b.h, acc);
        } else {
            if (d3) ctx.fill(b.x, b.y + 3, b.x + b.w, b.y + b.h + 3, 0xFF05050A);
            if (b.kind == 0 && b.selected) border = acc;
            if (b.kind == 0 && !hov && !b.selected && look == 0 && b.color == 0) border = cCalm();   // calm outline
            box(ctx, b.x, b.y, b.w, b.h, border, bg, round);
            if (look == 1 && b.kind == 0) ctx.fill(b.x + 1, b.y + 1, b.x + b.w - 1, b.y + 2, 0x55FFFFFF);
        }
        int tw = tw(b.label);
        int tx = b.x + (b.w - tw) / 2;
        if (b.kind == 4) {
            int ix = b.x + (b.w - (23 + tw)) / 2;
            drawDiscordIcon(ctx, ix, b.y + (b.h - 15) / 2);
            tx = ix + 23;
        }
        ctx.drawText(textRenderer, lit(b.label), tx, b.y + (b.h - 8) / 2, text, false);
        b.y = origY;
    }

    /** Mixes colour a into colour b (t = share of a), result fully opaque. */
    private static int blend(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * t + ((b >> 16) & 255) * (1 - t));
        int g = (int) (((a >> 8) & 255) * t + ((b >> 8) & 255) * (1 - t));
        int bl = (int) ((a & 255) * t + (b & 255) * (1 - t));
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Cuts a text to a width and adds ".." when it is too long. */
    private String fitText(String s, int maxW) {
        String t = Core.tr(s);
        if (textRenderer.getWidth(t) <= maxW) return t;
        while (t.length() > 1 && textRenderer.getWidth(t + "..") > maxW) t = t.substring(0, t.length() - 1);
        return t + "..";
    }

    /** Start page tile: icon top right, title and a short line below, accent strip on hover. */
    private void drawTile(DrawContext ctx, Btn b, boolean hov, int acc) {
        box(ctx, b.x, b.y, b.w, b.h, hov ? (acc & 0x00FFFFFF) | 0xCC000000 : 0xFF262A3B, hov ? 0xF01C2030 : 0xE6141722, true);
        if (hov) ctx.fill(b.x + 1, b.y + 4, b.x + 3, b.y + b.h - 4, acc);
        boolean icon = b.icon != null && !b.icon.isEmpty();
        if (icon) ctx.drawItem(b.icon, b.x + b.w - 20, b.y + 5);
        String[] parts = b.label.split("\\|", 2);
        int textW = b.w - 14 - (icon ? 20 : 0);
        boolean two = parts.length > 1;
        int ty = two ? b.y + (b.h - 20) / 2 : b.y + (b.h - 8) / 2;
        ctx.drawText(textRenderer, Text.literal(fitText(parts[0], textW)), b.x + 8, ty, 0xFFFFFFFF, false);
        if (two) ctx.drawText(textRenderer, Text.literal(fitText(parts[1], b.w - 14)), b.x + 8, ty + 12, hov ? 0xFFB8BACB : 0xFF8487A3, false);
    }

    private void drawToggleRow(DrawContext ctx, Btn b, boolean hov, int acc) {
        box(ctx, b.x, b.y, b.w, b.h, hov ? acc : 0xFF2B2F42, hov ? 0xFF1F2336 : 0xFF161926, true);
        ctx.drawText(textRenderer, lit(b.label), b.x + 10, b.y + (b.h - 8) / 2, 0xFFE6E6F2, false);
        int sw = 26, sh = 12;
        int sx = b.x + b.w - sw - 10, sy = b.y + (b.h - sh) / 2;
        ctx.fill(sx, sy, sx + sw, sy + sh, b.selected ? acc : cBorder());
        int kx = b.selected ? sx + sw - 10 : sx + 2;
        ctx.fill(kx, sy + 2, kx + 8, sy + sh - 2, 0xFFFFFFFF);
    }

    private void drawPenIcon(DrawContext ctx, Btn b, boolean hov, int acc) {
        box(ctx, b.x, b.y, b.w, b.h, (hov || b.selected) ? acc : cBorder(), hov ? cBtnHov() : cBtn(), true);
        int px = b.x + 5, py = b.y + 3;
        for (int i = 0; i < 9; i++) ctx.fill(px + i, py + 9 - i, px + i + 2, py + 10 - i, 0xFFFFFFFF);
        ctx.fill(px - 1, py + 10, px + 3, py + 12, 0xFFFFC857);
        ctx.fill(px + 9, py, px + 11, py + 2, 0xFFFF7A8A);
        if (hov) {
            int tw = tw(b.label);
            ctx.fill(b.x + b.w - tw - 10, b.y + b.h + 4, b.x + b.w, b.y + b.h + 18, 0xEE0B0B12);
            ctx.drawText(textRenderer, lit(b.label), b.x + b.w - tw - 5, b.y + b.h + 8, 0xFFFFFFFF, false);
        }
    }

    /** Small pixel-art Discord face. */
    private static final Identifier DISCORD = Identifier.of("xletxzx", "discord.png");

    private void drawDiscordIcon(DrawContext ctx, int x, int y) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, DISCORD, x, y, 0f, 0f, 20, 15, 40, 30, 40, 30);
    }

    private void drawImportIcon(DrawContext ctx, Btn b, boolean hov, int acc) {
        box(ctx, b.x, b.y, b.w, b.h, (hov || b.selected) ? acc : cBorder(), hov ? cBtnHov() : cBtn(), true);
        int cx = b.x + b.w / 2;
        int col = 0xFFFFFFFF;
        ctx.fill(cx - 1, b.y + 3, cx + 1, b.y + 9, col);
        for (int i = 0; i < 4; i++) ctx.fill(cx - 3 + i, b.y + 8 + i, cx + 3 - i, b.y + 9 + i, col);
        ctx.fill(b.x + 4, b.y + b.h - 5, b.x + b.w - 4, b.y + b.h - 4, col);
        ctx.fill(b.x + 4, b.y + b.h - 8, b.x + 5, b.y + b.h - 4, col);
        ctx.fill(b.x + b.w - 5, b.y + b.h - 8, b.x + b.w - 4, b.y + b.h - 4, col);
        if (hov) {
            int tw = tw(b.label);
            ctx.fill(b.x + b.w - tw - 10, b.y + b.h + 4, b.x + b.w, b.y + b.h + 18, 0xEE0B0B12);
            ctx.drawText(textRenderer, lit(b.label), b.x + b.w - tw - 5, b.y + b.h + 8, 0xFFFFFFFF, false);
        }
    }

    /** Small painting icon for looks & backgrounds. */
    private void drawLookIcon(DrawContext ctx, Btn b, boolean hov, int acc) {
        box(ctx, b.x, b.y, b.w, b.h, (hov || b.selected) ? acc : cBorder(), hov ? cBtnHov() : cBtn(), true);
        int x = b.x + 4, y = b.y + 3, w = b.w - 8, h = b.h - 6;
        ctx.fill(x, y, x + w, y + h, 0xFFFFFFFF);
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF3D8BFF);
        ctx.fill(x + 1, y + h - 5, x + w - 1, y + h - 1, 0xFF3DDC84);
        ctx.fill(x + 3, y + h - 8, x + 7, y + h - 5, 0xFF2E9E5E);
        ctx.fill(x + w - 5, y + 2, x + w - 2, y + 5, 0xFFFFD27A);
        if (hov) {
            int tw = tw(b.label);
            ctx.fill(b.x + b.w - tw - 10, b.y + b.h + 4, b.x + b.w, b.y + b.h + 18, 0xEE0B0B12);
            ctx.drawText(textRenderer, lit(b.label), b.x + b.w - tw - 5, b.y + b.h + 8, 0xFFFFFFFF, false);
        }
    }

    private void drawPresetIcon(DrawContext ctx, Btn b, boolean hov, int acc) {
        int bg = hov ? cBtnHov() : cBtn();
        box(ctx, b.x, b.y, b.w, b.h, (hov || b.selected) ? acc : cBorder(), bg, true);
        int cx = b.x + b.w / 2, cy = b.y + b.h / 2, col = 0xFFFFFFFF;
        ctx.fill(cx - 4, cy - 6, cx + 4, cy + 6, col);
        for (int r = 0; r < 4; r++) ctx.fill(cx - r, cy + 3 + r, cx + r + 1, cy + 4 + r, bg);
        if (hov) {
            int tw = tw(b.label);
            ctx.fill(b.x + b.w - tw - 10, b.y + b.h + 4, b.x + b.w, b.y + b.h + 18, 0xEE0B0B12);
            ctx.drawText(textRenderer, lit(b.label), b.x + b.w - tw - 5, b.y + b.h + 8, 0xFFFFFFFF, false);
        }
    }

    /** Updates page columns: {left x, left width, right x, right width}. */
    private int[] updLayout() {
        int lw = (W - 40 - 12) / 2;
        return new int[]{20, lw, 20 + lw + 12, W - 40 - 12 - lw};
    }

    private static final int UPD_CARD_BG = 0xE00D0F18, UPD_CARD_BORDER = 0xFF262A3B;
    private static final int UPD_GREEN = 0xFF3DDC84, UPD_ORANGE = 0xFFFFA23D, UPD_BLUE = 0xFF5AA8FF,
            UPD_RED = 0xFFFF6B6B, UPD_YELLOW = 0xFFFFD27A, UPD_GREY = 0xFF8F91A8, UPD_PURPLE = 0xFFB07CFF;

    /** Card with an optional coloured strip on the left. */
    private void updCard(DrawContext ctx, int x, int y, int w, int h, int strip) {
        box(ctx, x, y, w, h, UPD_CARD_BORDER, UPD_CARD_BG, true);
        if (strip != 0) ctx.fill(x + 1, y + 3, x + 3, y + h - 3, strip);
    }

    /** Heading in the accent colour with a thin line after it. */
    private void updHead(DrawContext ctx, String s, int x, int y, int w, int col) {
        ctx.drawText(textRenderer, lit(s), x, y, col, false);
        int e = x + tw(s) + 6;
        if (e < x + w) ctx.fill(e, y + 4, x + w, y + 5, (col & 0x00FFFFFF) | 0x33000000);
    }

    /** Wrapped text, stops at maxY. Returns the next y. */
    private int updText(DrawContext ctx, String s, int x, int y, int w, int col, int maxY) {
        for (net.minecraft.text.OrderedText line : textRenderer.wrapLines(lit(s), w)) {
            if (y + 9 > maxY) return y;
            ctx.drawText(textRenderer, line, x, y, col, false);
            y += 11;
        }
        return y;
    }

    private int updLines(String s, int w) { return Math.max(1, textRenderer.wrapLines(lit(s), w).size()); }

    /** Small coloured label like NEW / FIX. Returns its width. */
    private int updChip(DrawContext ctx, String s, int x, int y, int col, boolean draw) {
        String t = Core.tr(s);
        int w = textRenderer.getWidth(t) + 8;
        if (draw) {
            ctx.fill(x + 1, y - 2, x + w - 1, y + 9, (col & 0x00FFFFFF) | 0x40000000);
            ctx.fill(x, y - 1, x + w, y + 8, (col & 0x00FFFFFF) | 0x40000000);
            ctx.drawText(textRenderer, Text.literal(t), x + 4, y, col, false);
        }
        return w;
    }

    /** Label (grey) and value (coloured) in one row. */
    private void updRow(DrawContext ctx, String label, String value, int x, int vx, int y, int w, int col) {
        ctx.drawText(textRenderer, lit(label), x, y, UPD_GREY, false);
        ctx.drawText(textRenderer, Text.literal(fitText(value, w - (vx - x))), vx, y, col, false);
    }

    private void updatesPage(DrawContext ctx, int acc) {
        ctx.drawText(textRenderer, lit("Updates"), 90, 40, 0xFFFFFFFF, false);
        int[] L = updLayout();
        int lx = L[0], lw = L[1], rx = L[2], rw = L[3];
        int us = Core.num("updState");
        String local = String.valueOf(Core.call("updLocal")), remote = String.valueOf(Core.call("updRemote"));
        String checked = String.valueOf(Core.call("updChecked")), size = String.valueOf(Core.call("updSize"));
        String pub = String.valueOf(Core.call("updPublished"));
        boolean owner = Core.bool("updOwner");
        int[] scol = {UPD_GREY, UPD_YELLOW, UPD_GREEN, UPD_ORANGE, UPD_BLUE, UPD_GREEN, UPD_RED};
        int si = Math.max(0, Math.min(6, us));
        int sc = scol[si];

        // ---- status card: strip in the colour of the state
        updCard(ctx, lx, 58, lw, 62, sc);
        ctx.drawText(textRenderer, lit("XLetxzX Styles"), lx + 10, 64, acc, true);
        String[] badges = {"NOT CHECKED", "CHECKING...", "UP TO DATE", "UPDATE AVAILABLE", "DOWNLOADING", "RESTART NEEDED", "ERROR"};
        String badge = Core.tr(badges[si]);
        int bwd = textRenderer.getWidth(badge) + 10, bx = lx + lw - 8 - bwd;
        ctx.fill(bx + 1, 62, bx + bwd - 1, 75, sc);
        ctx.fill(bx, 63, bx + bwd, 74, sc);
        ctx.fill(bx + 1, 63, bx + bwd - 1, 74, 0xFF0B0D16);
        ctx.fill(bx + 1, 63, bx + bwd - 1, 74, (sc & 0x00FFFFFF) | 0x26000000);
        ctx.drawText(textRenderer, Text.literal(badge), bx + 5, 65, sc, false);
        int vx = lx + 10 + Math.max(tw("Installed"), Math.max(tw("Game"), tw("Newest"))) + 10;
        updRow(ctx, "Installed", VERSION + "  ·  build " + local, lx + 10, vx, 80, lw - 18, 0xFFFFFFFF);
        updRow(ctx, "Game", "Minecraft " + Core.call("updMc") + "  ·  Fabric  ·  " + (owner ? "Owner" : "Normal"),
            lx + 10, vx, 92, lw - 18, 0xFFCCCCDD);
        if (checked.isEmpty()) {
            updRow(ctx, "Newest", "not checked yet", lx + 10, vx, 104, lw - 18, UPD_GREY);
        } else {
            String ck = Core.tr("checked") + " " + checked;
            int ckw = textRenderer.getWidth(ck);
            updRow(ctx, "Newest", "build " + remote, lx + 10, vx, 104, lw - 18 - ckw - 8, us == 3 || us == 4 || us == 5 ? UPD_ORANGE : UPD_GREEN);
            ctx.drawText(textRenderer, Text.literal(ck), lx + lw - 8 - ckw, 104, UPD_GREY, false);
        }

        // ---- message / progress card: tinted in the colour of the state
        String msg, icon;
        switch (us) {
            case 1: msg = "Looking on GitHub for a new version..."; icon = "•"; break;
            case 2: msg = "Everything is up to date - you have the newest version."; icon = "✔"; break;
            case 3: msg = "Build " + remote + " is ready" + (size.isEmpty() ? "" : " (" + size + ")") + " - press Download & install."; icon = "↓"; break;
            case 4: msg = "Downloading " + Core.call("updDone") + (size.isEmpty() ? "" : " / " + size) + "  (" + Core.num("updProgress") + "%)"; icon = "↓"; break;
            case 5: msg = "Downloaded and checked. Press Close Minecraft - the new version goes into your mods folder. Then start Minecraft again."; icon = "✔"; break;
            case 6: msg = "Could not update: " + Core.call("updError") + ". Check your internet and try again."; icon = "✖"; break;
            default: msg = "Press Check for updates to look for a new version."; icon = "•"; break;
        }
        int bottom = H - 28;
        int my = 174, tx0 = lx + 22, tw0 = lw - 30;
        int mh = us == 4 ? 30 : 12 + updLines(msg, tw0) * 11;
        updCard(ctx, lx, my, lw, mh, sc);
        ctx.fill(lx + 3, my + 1, lx + lw - 1, my + mh - 1, (sc & 0x00FFFFFF) | 0x14000000);
        ctx.drawText(textRenderer, Text.literal(icon), lx + 10, my + 7, sc, false);
        if (us == 4) {
            ctx.drawText(textRenderer, Text.literal(fitText(msg, tw0)), tx0, my + 6, sc, false);
            int p = Math.max(0, Math.min(100, Core.num("updProgress")));
            ctx.fill(tx0, my + 19, tx0 + tw0, my + 24, 0x33FFFFFF);
            ctx.fill(tx0, my + 19, tx0 + tw0 * p / 100, my + 24, sc);
        } else {
            updText(ctx, msg, tx0, my + 7, tw0, sc, my + mh);
        }

        // ---- how it works: numbered steps, step name white, explanation grey
        String[][] steps = {
            {"Check", "asks GitHub if there is a newer build."},
            {"Download", "the file is downloaded and its checksum is checked."},
            {"Close Minecraft", "the old version is removed, the new one goes into mods."},
            {"Start again", "done. Your settings stay the same."}
        };
        int sx = lx + 26, sw = lw - 34;
        int hy = my + mh + 6, hh = 24;
        for (String[] s : steps) hh += updLines(s[0] + " - " + s[1], sw) * 11 + 3;
        int leftBottom = my + mh;
        if (hy + hh <= bottom) {
            updCard(ctx, lx, hy, lw, hh, acc);
            updHead(ctx, "HOW IT WORKS", lx + 10, hy + 7, lw - 18, acc);
            int y = hy + 22;
            for (int i = 0; i < steps.length; i++) {
                // number in a small accent box
                ctx.fill(lx + 10, y - 2, lx + 21, y + 9, (acc & 0x00FFFFFF) | 0x55000000);
                ctx.drawText(textRenderer, Text.literal(String.valueOf(i + 1)), lx + 13, y, 0xFFFFFFFF, false);
                String name = Core.tr(steps[i][0]);
                ctx.drawText(textRenderer, Text.literal(name), sx, y, 0xFFFFFFFF, false);
                int nx = sx + textRenderer.getWidth(name + " ");
                String rest = "- " + Core.tr(steps[i][1]);
                if (nx + textRenderer.getWidth(rest) <= sx + sw) {
                    ctx.drawText(textRenderer, Text.literal(rest), nx, y, 0xFFAAAACC, false);
                    y += 14;
                } else {
                    y = updText(ctx, rest, sx, y + 11, sw, 0xFFAAAACC, hy + hh) + 3;
                }
            }
            leftBottom = hy + hh;
        }

        // ---- right column: measure first, then one card exactly as high as needed (at least as the left side)
        int rh = updRight(ctx, false, rx, rw, us, remote, checked, owner, acc, 0) - 58 + 4;
        int cardBottom = Math.min(bottom, Math.max(leftBottom, 58 + rh));
        updCard(ctx, rx, 58, rw, cardBottom - 58, us == 3 ? UPD_ORANGE : acc);
        updRight(ctx, true, rx, rw, us, remote, checked, owner, acc, cardBottom - 4);
    }

    /** Right column of the Updates page. Only measures when draw is false. Returns the y after the last line. */
    private int updRight(DrawContext ctx, boolean draw, int rx, int rw, int us, String remote, String checked, boolean owner, int acc, int maxY) {
        int y = 65, tx = rx + 10, w = rw - 18;
        if (!draw) maxY = Integer.MAX_VALUE;
        Object notes = Core.call("updNotes");
        boolean have = notes instanceof String n0 && !n0.isBlank() && !checked.isEmpty();
        String head = !have ? "WHAT'S NEW" : us == 2 ? "IN YOUR VERSION" : "WHAT'S NEW IN BUILD " + remote;
        if (draw) updHead(ctx, head, tx, y, w, us == 3 ? UPD_ORANGE : acc);
        y += 16;
        if (have) {
            for (String part : ((String) notes).replace("\r", "").split("\n")) {
                String s = part.trim();
                if (s.isEmpty()) continue;
                if (s.startsWith("- ") || s.startsWith("* ")) s = s.substring(2).trim();
                // coloured label from the start of the line: "New:" / "Fix:" / anything else = change
                String chip = "CHANGE"; int cc = UPD_BLUE;
                String low = s.toLowerCase(java.util.Locale.ROOT);
                if (low.startsWith("new:")) { chip = "NEW"; cc = UPD_GREEN; s = s.substring(4).trim(); }
                else if (low.startsWith("fix:")) { chip = "FIX"; cc = UPD_ORANGE; s = s.substring(4).trim(); }
                if (draw && y + 9 > maxY) break;
                int cw = updChip(ctx, chip, tx, y, cc, draw);
                int ex = tx + cw + 6, ew = w - cw - 6;
                y = (draw ? updText(ctx, s, ex, y, ew, 0xFFE6E6F2, maxY) : y + updLines(s, ew) * 11) + 5;
            }
        } else {
            y = (draw ? updText(ctx, "Press Check for updates to see what's new in the newest version.", tx, y, w, 0xFFCCCCDD, maxY)
                      : y + updLines("Press Check for updates to see what's new in the newest version.", w) * 11) + 4;
        }
        y += 6;
        String[] info = {
            "Your settings, presets and texture choices stay when you update.",
            "Updates only come from the official XLetxzX Styles GitHub page.",
            "Only one XLetxzX Styles file stays in your mods folder.",
            owner ? "Owner version: it stays an owner version after updating." : "Nothing is downloaded without your click.",
            "At every start the mod asks GitHub once for an update. Nothing about you is sent."
        };
        if (draw && y + 9 <= maxY) updHead(ctx, "GOOD TO KNOW", tx, y, w, acc);
        y += 16;
        for (String s : info) {
            if (draw && y + 9 > maxY) break;
            if (draw) ctx.drawText(textRenderer, Text.literal("✔"), tx, y, UPD_GREEN, false);
            y = (draw ? updText(ctx, s, tx + 12, y, w - 12, 0xFFB8BACB, maxY) : y + updLines(s, w - 12) * 11) + 3;
        }
        return y;
    }

    /** Round "refresh" arrow for updates; a green dot when a new version was found. */
    private void drawUpdateIcon(DrawContext ctx, Btn b, boolean hov, int acc) {
        box(ctx, b.x, b.y, b.w, b.h, (hov || b.selected) ? acc : cBorder(), hov ? cBtnHov() : cBtn(), true);
        int cx = b.x + b.w / 2, cy = b.y + b.h / 2, col = 0xFFFFFFFF;
        for (int a = 40; a < 340; a += 12) {   // circle with a gap at the top right
            double r = Math.toRadians(a - 90);
            int px = cx + (int) Math.round(Math.cos(r) * 5), py = cy + (int) Math.round(Math.sin(r) * 5);
            ctx.fill(px - 1, py - 1, px + 1, py + 1, col);
        }
        // arrow head at the end of the circle (top right, pointing down)
        int ax = cx + 4, ay = cy - 5;
        ctx.fill(ax - 3, ay, ax + 3, ay + 1, col);
        ctx.fill(ax - 2, ay + 1, ax + 2, ay + 2, col);
        ctx.fill(ax - 1, ay + 2, ax + 1, ay + 3, col);
        if (Core.num("updState") == 3) ctx.fill(b.x + b.w - 5, b.y + 1, b.x + b.w - 1, b.y + 5, 0xFF3DDC84);
        if (hov) {
            int tw = tw(b.label);
            ctx.fill(b.x + b.w - tw - 10, b.y + b.h + 4, b.x + b.w, b.y + b.h + 18, 0xEE0B0B12);
            ctx.drawText(textRenderer, lit(b.label), b.x + b.w - tw - 5, b.y + b.h + 8, 0xFFFFFFFF, false);
        }
    }

    private void drawGearIcon(DrawContext ctx, Btn b, boolean hov, int acc) {
        int bg = hov ? cBtnHov() : cBtn();
        box(ctx, b.x, b.y, b.w, b.h, (hov || b.selected) ? acc : cBorder(), bg, true);
        int cx = b.x + b.w / 2, cy = b.y + b.h / 2;
        int col = 0xFFFFFFFF;
        ctx.fill(cx - 4, cy - 4, cx + 4, cy + 4, col);
        ctx.fill(cx - 1, cy - 6, cx + 1, cy + 6, col);
        ctx.fill(cx - 6, cy - 1, cx + 6, cy + 1, col);
        ctx.fill(cx - 5, cy - 5, cx - 3, cy - 3, col);
        ctx.fill(cx + 3, cy - 5, cx + 5, cy - 3, col);
        ctx.fill(cx - 5, cy + 3, cx - 3, cy + 5, col);
        ctx.fill(cx + 3, cy + 3, cx + 5, cy + 5, col);
        ctx.fill(cx - 2, cy - 2, cx + 2, cy + 2, bg);
        if (hov) {
            int tw = tw(b.label);
            ctx.fill(b.x + b.w - tw - 10, b.y + b.h + 4, b.x + b.w, b.y + b.h + 18, 0xEE0B0B12);
            ctx.drawText(textRenderer, lit(b.label), b.x + b.w - tw - 5, b.y + b.h + 8, 0xFFFFFFFF, false);
        }
    }

    private void drawModCard(DrawContext ctx, Btn b, boolean hov, int acc) {
        int cat = CAT_COLORS[Math.floorMod(b.look, CAT_COLORS.length)];
        if (Config.get().mode3d) ctx.fill(b.x, b.y + 3, b.x + b.w, b.y + b.h + 3, 0xFF05050A);
        box(ctx, b.x, b.y, b.w, b.h, hov ? acc : 0xFF2B2F42, hov ? 0xFF1F2336 : 0xFF161926, true);
        ctx.fill(b.x + 1, b.y + 3, b.x + 3, b.y + b.h - 3, cat);
        String label = b.label;
        int maxW = b.w - 44;
        while (label.length() > 3 && tw(label) > maxW) label = label.substring(0, label.length() - 2);
        if (!label.equals(b.label)) label = label + "..";
        boolean inst = b.selected;
        ctx.fill(b.x + 9, b.y + (b.h - 4) / 2, b.x + 13, b.y + (b.h + 4) / 2, inst ? 0xFF3DDC84 : 0xFF555566);
        ctx.drawText(textRenderer, lit(label), b.x + 17, b.y + (b.h - 8) / 2, inst ? 0xFFE6E6F2 : 0xFF777788, false);
        if (inst) {
            ctx.drawText(textRenderer, lit("\u203A"), b.x + b.w - 12, b.y + (b.h - 8) / 2, hov ? acc : 0xFF666680, false);
        } else {
            ctx.drawText(textRenderer, lit("Get"), b.x + b.w - 24, b.y + (b.h - 8) / 2, hov ? acc : 0xFF8888AA, false);
        }
    }

    private void drawCard(DrawContext ctx, Btn b, boolean hov, int acc) {
        int l = b.look;
        int[] panel = {0xFF1A1A22, 0xFF3A3A3A, 0xFFC8C8C8, 0xFF262640, 0xFF16161C};
        boolean dark = l != 2;
        int border = b.selected ? 0xFFFFFFFF : (hov ? acc : 0xFF2A2A36);
        box(ctx, b.x, b.y, b.w, b.h, border, panel[l], true);
        int lineCol = dark ? 0xFFDDDDEE : 0xFF555555;
        ctx.fill(b.x + 8, b.y + 8, b.x + 8 + b.w / 3, b.y + 10, lineCol);
        ctx.fill(b.x + 8, b.y + 13, b.x + 8 + b.w / 2, b.y + 14, dark ? 0xFF888899 : 0xFF888888);
        int[] p = palette(l, false);
        int bx = b.x + b.w / 5, bw = b.w * 3 / 5, by = b.y + b.h / 2 - 4, bh = Math.max(8, b.h / 5);
        if (l == 0) {
            ctx.fill(bx, by, bx + bw, by + bh, 0xFF8A6CFF);
        } else if (l == 4) {
            ctx.fill(bx, by, bx + bw, by + bh, 0xFF5C8DEB);
        } else if (l == 3) {
            ctx.fill(bx, by, bx + bw, by + bh, 0xFFC8C8D8);
        } else {
            box(ctx, bx, by, bw, bh, p[1], p[0], false);
        }
        ctx.drawText(textRenderer, lit(b.label), b.x + (b.w - tw(b.label)) / 2,
                b.y + b.h - 12, dark ? 0xFFFFFFFF : 0xFF202020, false);
    }

    private static final String[] LANG_CODES = {"de_de", "en_us", "es_es", "pl_pl", "fr_fr", "it_it", "ru_ru"};
    private static final String[] LANG_NAMES = {"Deutsch", "English", "Español", "Polski", "Français", "Italiano", "Русский"};

    /** Small flag (10x7) drawn from plain rectangles. */
    private void drawFlag(DrawContext ctx, int i, int x, int y) {
        int w = 10, h = 7;
        switch (i) {
            case 0 -> { // Germany
                ctx.fill(x, y, x + w, y + 2, 0xFF000000);
                ctx.fill(x, y + 2, x + w, y + 5, 0xFFDD0000);
                ctx.fill(x, y + 5, x + w, y + h, 0xFFFFCE00);
            }
            case 1 -> { // United Kingdom (simplified)
                ctx.fill(x, y, x + w, y + h, 0xFF012169);
                for (int k = 0; k < w; k++) {
                    int d = k * h / w;
                    ctx.fill(x + k, y + d, x + k + 1, y + d + 1, 0xFFFFFFFF);
                    ctx.fill(x + w - 1 - k, y + d, x + w - k, y + d + 1, 0xFFFFFFFF);
                }
                ctx.fill(x, y + 2, x + w, y + 5, 0xFFFFFFFF);
                ctx.fill(x + 4, y, x + 6, y + h, 0xFFFFFFFF);
                ctx.fill(x, y + 3, x + w, y + 4, 0xFFC8102E);
                ctx.fill(x + 4, y, x + 5, y + h, 0xFFC8102E);
                ctx.fill(x + 5, y, x + 6, y + h, 0xFFC8102E);
            }
            case 2 -> { // Spain
                ctx.fill(x, y, x + w, y + h, 0xFFAA151B);
                ctx.fill(x, y + 2, x + w, y + 5, 0xFFF1BF00);
            }
            case 3 -> { // Poland
                ctx.fill(x, y, x + w, y + 4, 0xFFFFFFFF);
                ctx.fill(x, y + 4, x + w, y + h, 0xFFDC143C);
            }
            case 4 -> { // France
                ctx.fill(x, y, x + 3, y + h, 0xFF0055A4);
                ctx.fill(x + 3, y, x + 7, y + h, 0xFFFFFFFF);
                ctx.fill(x + 7, y, x + w, y + h, 0xFFEF4135);
            }
            case 5 -> { // Italy
                ctx.fill(x, y, x + 3, y + h, 0xFF009246);
                ctx.fill(x + 3, y, x + 7, y + h, 0xFFFFFFFF);
                ctx.fill(x + 7, y, x + w, y + h, 0xFFCE2B37);
            }
            default -> { // Russia
                ctx.fill(x, y, x + w, y + 2, 0xFFFFFFFF);
                ctx.fill(x, y + 2, x + w, y + 5, 0xFF0039A6);
                ctx.fill(x, y + 5, x + w, y + h, 0xFFD52B1E);
            }
        }
    }

    private void drawSection(DrawContext ctx, String label, int y) { drawSection(ctx, label, y, W - 20); }

    private void drawSection(DrawContext ctx, String label, int y, int endX) {
        ctx.drawText(textRenderer, lit(label), 20, y, 0xFF8888AA, false);
        ctx.fill(20 + tw(label) + 8, y + 4, endX, y + 5, 0x33FFFFFF);
    }

    private void drawTree(DrawContext ctx, int cx, int baseY, int h, int color) {
        fa(ctx, cx - Math.max(1, h / 14), baseY, cx + Math.max(1, h / 14) + 1, baseY + 8, 0xFF2A1A12);
        for (int row = 0; row < h; row++) {
            float f = row / (float) h;
            float local = (f * 3f) % 1f;
            int half = (int) ((0.25f + 0.75f * local) * (h * 0.12f + f * h * 0.22f));
            fa(ctx, cx - half, baseY - h + row, cx + half + 1, baseY - h + row + 1, color);
        }
    }

    private void drawWinter(DrawContext ctx, long t) {
        fg(ctx, 0, 0, W, H, 0xFF1B2250, 0xFF0A0E22);
        int mr = Math.max(18, H / 9);
        int mx = (int) (W * 0.38), my = (int) (H * 0.38);
        for (int dy = -mr; dy <= mr; dy++) {
            int dx = (int) Math.sqrt(mr * mr - dy * dy);
            fa(ctx, mx - dx, my + dy, mx + dx, my + dy + 1, 0x22FFFFFF);
        }
        for (int i = 0; i < 60; i++) {
            int x = (int) (((i * 7919) % 1000) / 1000f * W);
            int y = (int) (((i * 104729) % 1000) / 1000f * H * 0.7f);
            int a = 0x55 + (int) (0x44 * Math.sin(t / 700.0 + i));
            fa(ctx, x, y, x + 1, y + 1, (a << 24) | 0x00FFFFFF);
        }
        int n = 9, base = H - 24;
        for (int i = 0; i < n; i++) {
            int cx = (int) (W * (i + 1f) / n);
            int h = (int) (H * (0.2f + ((i * 53) % 25) / 100f) * 1.15f);
            drawTree(ctx, cx, base, h, 0xFF111A33);
        }
        for (int i = 0; i < n; i++) {
            int cx = (int) (W * (i + 0.5f) / n) + ((i * 37) % 20 - 10);
            int h = (int) (H * (0.18f + ((i * 53) % 25) / 100f));
            drawTree(ctx, cx, base, h, 0xFF0A0E1A);
            int top = base - h;
            fa(ctx, cx - 2, top, cx + 3, top + 1, 0xAAFFD27A);
            fa(ctx, cx, top - 2, cx + 1, top + 3, 0xAAFFD27A);
        }
    }

    private void panel(DrawContext ctx, int x, int y, int w, int h, int acc) {
        fa(ctx, x + 3, y + 3, x + w + 3, y + h + 3, 0x55000000);
        box(ctx, x, y, w, h, 0x55FFFFFF, cPanel(), true);
        fa(ctx, x + 2, y, x + w - 2, y + 2, acc);
    }

    // ------------------------------------------------------------------
    // Backgrounds
    // ------------------------------------------------------------------
    private static float hash(int n) {
        int x = n * 374761393 + 668265263;
        x = (x ^ (x >>> 13)) * 1274126177;
        x ^= (x >>> 16);
        return (x & 0xFFFF) / 65535f;
    }

    private static int hsv(double h, double s, double v, int a) {
        h = h - Math.floor(h);
        double c = v * s;
        double x = c * (1 - Math.abs((h * 6) % 2 - 1));
        double m = v - c;
        double r, g, b;
        switch ((int) (h * 6)) {
            case 0: r = c; g = x; b = 0; break;
            case 1: r = x; g = c; b = 0; break;
            case 2: r = 0; g = c; b = x; break;
            case 3: r = 0; g = x; b = c; break;
            case 4: r = x; g = 0; b = c; break;
            default: r = c; g = 0; b = x; break;
        }
        return ((a & 0xFF) << 24) | ((int) ((r + m) * 255) << 16) | ((int) ((g + m) * 255) << 8) | (int) ((b + m) * 255);
    }

    private void disc(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.sqrt(r * r - dy * dy);
            fa(ctx, cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
    }

    private boolean dHit(int x, int y, int w, int h, int mx, int my) {
        return mx >= x && mx < x + w && my >= y && my < y + h && my >= 56 && my < H - 6;
    }

    private int dSection(DrawContext ctx, String label, int y) {
        ctx.drawText(textRenderer, lit(label), 20, y, 0xFF8888AA, false);
        ctx.fill(20 + tw(label) + 8, y + 4, W - 20, y + 5, 0x33FFFFFF);
        return y + 16;
    }

    private static final int[] TEXT_COLS = {0xFFFFFFFF, 0xFFEBDDFF, 0xFFFFDD88, 0xFFB6F5C6, 0xFFB8E1FF, 0xFFFFB8D8, 0xFFDDDDDD, 0xFF1A1A1A};

    /** Draws the whole Look page (scrolls) and reacts to clicks in the same pass. */
    private void designPage(DrawContext ctx, int mx, int my, boolean click, long t, int acc) {
        final int top = 58, bot = H - 6, x0 = 20, cw = W - 40, gap = 8;
        ctx.enableScissor(0, top, W, bot);
        int y = top + 2 - dScroll;

        // LOOK
        y = dSection(ctx, "LOOK", y);
        int cardH = 50, lw = Math.min(140, (cw - gap * 4) / 5);
        for (int i = 0; i < 5; i++) {
            Btn b = new Btn();
            b.kind = 3; b.look = i; b.label = LOOK_NAMES[i]; b.selected = look() == i;
            b.x = x0 + i * (lw + gap); b.y = y; b.w = lw; b.h = cardH;
            boolean hov = dHit(b.x, b.y, b.w, b.h, mx, my);
            drawCard(ctx, b, hov, acc);
            if (click && hov) { setLook(i); }
        }
        y += cardH + 14;

        // THEMES
        y = dSection(ctx, "THEMES", y);
        int x = x0;
        for (int i = 0; i < THEME_NAMES.length; i++) {
            int w = tw(THEME_NAMES[i]) + 16;
            if (x + w > x0 + cw) { x = x0; y += 22; }
            boolean sel = Config.get().theme == i && look() == THEME_VALS[i][2] && bgMode() == THEME_VALS[i][1];
            boolean hov = dHit(x, y, w, 18, mx, my);
            box(ctx, x, y, w, 18, (sel || hov) ? acc : cBorder(), hov ? cBtnHov() : cBtn(), true);
            ctx.drawText(textRenderer, lit(THEME_NAMES[i]), x + 8, y + 5, 0xFFDDDDEE, false);
            if (click && hov) applyTheme(i);
            x += w + 6;
        }
        y += 30;

        // FONT
        y = dSection(ctx, "FONT", y);
        Object fno = Core.call("fontNames");
        String[] fonts = fno instanceof String[] fa ? fa : new String[0];
        int curFont = Core.num("fontIndex");
        int fcols = Math.max(2, Math.min(4, cw / 150));
        int fw = (cw - gap * (fcols - 1)) / fcols, fh = 36;
        for (int i = 0; i < fonts.length; i++) {
            int fx = x0 + (i % fcols) * (fw + gap), fy = y + (i / fcols) * (fh + 6);
            boolean sel = curFont == i, hov = dHit(fx, fy, fw, fh, mx, my);
            box(ctx, fx, fy, fw, fh, sel ? acc : hov ? 0xFF6A7090 : cBorder(), sel ? cSel() : cBtn(), true);
            Core.call("drawFontSample", ctx, i, "XLetxzX Styles 123", fx + 10, fy + 8, 0xFFFFFFFF);
            ctx.drawText(textRenderer, lit(fonts[i]), fx + 10, fy + 24, 0xFF8888AA, false);
            if (sel) ctx.fill(fx + fw - 12, fy + 6, fx + fw - 6, fy + 12, acc);
            if (click && hov) Core.call("setFont", i);
        }
        y += ((fonts.length + fcols - 1) / fcols) * (fh + 6) + 4;
        String[] flags = {"Bold", "Italic", "Underlined"};
        x = x0;
        for (int k = 0; k < 3; k++) {
            boolean on = Core.call("fontFlag", k) instanceof Boolean bo && bo;
            int w = tw(flags[k]) + 16;
            boolean hov = dHit(x, y, w, 18, mx, my);
            box(ctx, x, y, w, 18, (on || hov) ? acc : cBorder(), on ? cSel() : cBtn(), true);
            ctx.drawText(textRenderer, lit(flags[k]), x + 8, y + 5, 0xFFDDDDEE, false);
            if (click && hov) Core.call("setFontFlag", k, !on);
            x += w + 6;
        }
        y += 30;

        // TEXT COLOUR
        y = dSection(ctx, "TEXT COLOUR", y);
        int curCol = Core.num("textColor");
        boolean autoHov = dHit(x0, y, 40, 18, mx, my);
        box(ctx, x0, y, 40, 18, (curCol == 0xFFFFFFFF || autoHov) ? acc : cBorder(), cBtn(), true);
        ctx.drawText(textRenderer, lit("Auto"), x0 + 8, y + 5, 0xFFDDDDEE, false);
        if (click && autoHov) Core.call("setTextColor", 0xFFFFFFFF);
        for (int i = 0; i < TEXT_COLS.length; i++) {
            int cx = x0 + 60 + i * 26, cy = y + 9;
            boolean hov = dHit(cx - 10, cy - 10, 20, 20, mx, my);
            if (curCol == TEXT_COLS[i] && i > 0 || hov) disc(ctx, cx, cy, 10, 0xFFFFFFFF);
            disc(ctx, cx, cy, 8, 0xFF000000 | TEXT_COLS[i]);
            if (click && hov) Core.call("setTextColor", TEXT_COLS[i]);
        }
        y += 34;

        // BACKGROUND
        y = dSection(ctx, "BACKGROUND", y);
        // the menu takes the look of the background: buttons, borders and panels in its colour
        {
            Config mc = Config.get();
            String lbl = "Menu matches background";
            int w = tw(lbl) + 30;
            boolean hov = dHit(x0, y, w, 18, mx, my);
            box(ctx, x0, y, w, 18, (mc.matchBg || hov) ? acc : cBorder(), mc.matchBg ? cSel() : cBtn(), true);
            ctx.fill(x0 + 7, y + 6, x0 + 13, y + 12, mc.matchBg ? acc : 0xFF55586A);
            ctx.drawText(textRenderer, lit(lbl), x0 + 20, y + 5, 0xFFDDDDEE, false);
            if (click && hov) { mc.matchBg = !mc.matchBg; Config.save(); }
            y += 24;
            ctx.drawText(textRenderer, lit("Button colour"), x0, y + 5, 0xFFDDDDEE, false);
            int bx = x0 + tw("Button colour") + 10;
            boolean autoH = dHit(bx, y, 40, 18, mx, my);
            box(ctx, bx, y, 40, 18, (mc.btnColor == 0 || autoH) ? acc : cBorder(), cBtn(), true);
            ctx.drawText(textRenderer, lit("Auto"), bx + 8, y + 5, 0xFFDDDDEE, false);
            if (click && autoH) { mc.btnColor = 0; Config.save(); }
            for (int i = 0; i < BTN_COLS.length; i++) {
                int cx = bx + 60 + i * 26, cy = y + 9;
                boolean hv = dHit(cx - 10, cy - 10, 20, 20, mx, my);
                if (mc.btnColor == BTN_COLS[i] || hv) disc(ctx, cx, cy, 10, 0xFFFFFFFF);
                disc(ctx, cx, cy, 8, 0xFF000000 | BTN_COLS[i]);
                if (click && hv) { mc.btnColor = BTN_COLS[i]; Config.save(); }
            }
            y += 22;
            ctx.drawText(textRenderer, lit(mc.btnColor != 0 ? "Your button colour is used everywhere in the menu."
                : mc.matchBg ? "Buttons and panels take the colours of the background you choose."
                : "Buttons use the colour of your theme."), x0, y, 0xFF8F91A8, false);
            y += 16;
        }
        int bcols = Math.max(3, (cw + gap) / (126 + gap));
        int tW = (cw - gap * (bcols - 1)) / bcols, tH = tW * 56 / 100;
        for (int pos = 0; pos < BG_NAMES.length; pos++) {
            int i = bgOrder(pos);
            int tx = x0 + (pos % bcols) * (tW + gap), ty = y + (pos / bcols) * (tH + 18);
            boolean sel = !hasBgImage() && bgMode() == i, hov = dHit(tx, ty, tW, tH, mx, my);
            if (ty + tH >= top && ty <= bot) {
                int sw = W, sh = H;
                W = 300; H = 168;
                ctx.enableScissor(tx, Math.max(ty, top), tx + tW, Math.min(ty + tH, bot));
                ctx.getMatrices().pushMatrix();
                ctx.getMatrices().translate((float) tx, (float) ty);
                float sc = tW / 300f;
                ctx.getMatrices().scale(sc, sc);
                drawBackgroundMode(ctx, t, acc, i);
                ctx.getMatrices().popMatrix();
                ctx.disableScissor();
                W = sw; H = sh;
                frame(ctx, tx - 1, ty - 1, tW + 2, tH + 2, sel ? 0xFFFFFFFF : hov ? acc : cFrame());
                if (sel) frame(ctx, tx - 2, ty - 2, tW + 4, tH + 4, 0xFFFFFFFF);
                ctx.drawText(textRenderer, lit(BG_NAMES[i]), tx, ty + tH + 4, sel ? 0xFFFFFFFF : 0xFFAAAACC, false);
            }
            if (click && hov) setBg(i);
        }
        y += ((BG_NAMES.length + bcols - 1) / bcols) * (tH + 18) + 6;

        // MY IMAGES: own pictures from the folder "XLetxzX Backgrounds"
        y = dSection(ctx, "MY IMAGES", y);
        ctx.drawText(textRenderer, lit("Add your own pictures (PNG, JPG ...) - or drag them into this window."), x0, y, 0xFF8F91A8, false);
        y += 14;
        List<String> imgs = bgImages();
        int total = imgs.size() + 2;   // + "Add picture" and "Open folder"
        String delete = null;
        for (int i = 0; i < total; i++) {
            int tx = x0 + (i % bcols) * (tW + gap), ty = y + (i / bcols) * (tH + 18);
            boolean hov = dHit(tx, ty, tW, tH, mx, my);
            if (ty + tH < top || ty > bot) continue;
            if (i < imgs.size()) {
                String name = imgs.get(i);
                boolean sel = hasBgImage() && name.equals(Config.get().bgImage);
                ctx.enableScissor(tx, Math.max(ty, top), tx + tW, Math.min(ty + tH, bot));
                if (!BgImages.draw(ctx, name, tx, ty, tW, tH)) fa(ctx, tx, ty, tW, tH, cBtn());
                ctx.disableScissor();
                frame(ctx, tx - 1, ty - 1, tW + 2, tH + 2, sel ? 0xFFFFFFFF : hov ? acc : cFrame());
                if (sel) frame(ctx, tx - 2, ty - 2, tW + 4, tH + 4, 0xFFFFFFFF);
                // (no file name under your own pictures)
                // small X to remove the picture
                boolean hx = dHit(tx + tW - 14, ty + 2, 12, 12, mx, my);
                if (hov) {
                    box(ctx, tx + tW - 14, ty + 2, 12, 12, hx ? 0xFFFF5C5C : cBorder(), 0xE0101018, true);
                    ctx.drawText(textRenderer, lit("x"), tx + tW - 11, ty + 3, 0xFFFFFFFF, false);
                }
                if (click && hx) delete = name;
                else if (click && hov) { Config.get().bgImage = name; Config.save(); }
            } else {
                boolean add = i == imgs.size();
                box(ctx, tx, ty, tW, tH, hov ? acc : cBorder(), hov ? cBtnHov() : cBtn(), true);
                String big = add ? "+" : "▤", sub = add ? "Add picture" : "Open folder";
                ctx.getMatrices().pushMatrix();
                ctx.getMatrices().translate((float) (tx + tW / 2), (float) (ty + tH / 2 - 10));
                ctx.getMatrices().scale(2f, 2f);
                ctx.drawText(textRenderer, lit(big), -tw(big) / 2, -4, 0xFFFFFFFF, false);
                ctx.getMatrices().popMatrix();
                ctx.drawText(textRenderer, lit(sub), tx + (tW - tw(sub)) / 2, ty + tH / 2 + 6, 0xFFDDDDEE, false);
                if (click && hov) {
                    if (add) BgImages.pick(this::importBgImages);
                    else {
                        try { Files.createDirectories(BgImages.dir()); net.minecraft.util.Util.getOperatingSystem().open(BgImages.dir().toUri()); } catch (Throwable ignored) {}
                        bgListAt = 0;
                    }
                }
            }
        }
        if (delete != null) {
            if (delete.equals(Config.get().bgImage)) { Config.get().bgImage = ""; Config.save(); }
            BgImages.delete(delete);
            bgListAt = 0;
            showNote("Picture removed.");
        }
        y += ((total + bcols - 1) / bcols) * (tH + 18) + 6;

        // WINDOW
        y = dSection(ctx, "WINDOW", y);
        y = dSlider(ctx, "size", "Window size", Config.get().winScale, 60, 130, y, mx, my, click, acc);
        y = dSlider(ctx, "alpha", "Window opacity", Core.num("menuAlpha") * 100 / 255, 20, 100, y, mx, my, click, acc);
        y += 8;

        int content = y + dScroll - top;
        dMax = Math.max(0, content - (bot - top));
        dScroll = Math.max(0, Math.min(dMax, dScroll));
        ctx.disableScissor();
        if (dMax > 0) {
            int trackH = bot - top;
            int barH = Math.max(20, trackH * trackH / (trackH + dMax));
            int barY = top + (int) ((trackH - barH) * (dScroll / (float) dMax));
            ctx.fill(W - 8, top, W - 6, bot, 0x22FFFFFF);
            ctx.fill(W - 8, barY, W - 6, barY + barH, acc);
        }
    }

    /** One slider row with - and + buttons. Returns the next y. */
    private int dSlider(DrawContext ctx, String id, String label, int val, int min, int max, int y, int mx, int my, boolean click, int acc) {
        int x0 = 20, tw0 = W - 40 - 56, h = 18;
        boolean overBar = dHit(x0, y, tw0, h, mx, my);
        if (click && overBar) dragId = id;
        if (!designDown) {
            if (dragId.equals(id)) {
                dragId = "";
                if (id.equals("size")) clearAndInit();
            }
        }
        if (dragId.equals(id)) {
            int v = min + Math.round((mx - x0) / (float) tw0 * (max - min));
            v = Math.max(min, Math.min(max, v));
            if (v != val) { val = v; setWin(id, v); }
        }
        box(ctx, x0, y, tw0, h, cFrame(), cBtn(), true);
        int fillW = (int) ((tw0 - 2) * (val - min) / (float) (max - min));
        ctx.fill(x0 + 1, y + 1, x0 + 1 + fillW, y + h - 1, 0xFF6B3FD0);
        String txt = label + ": " + val + "%";
        ctx.drawText(textRenderer, lit(txt), x0 + (tw0 - tw(txt)) / 2, y + 5, 0xFFFFFFFF, false);
        for (int k = 0; k < 2; k++) {
            int bx = x0 + tw0 + 6 + k * 26;
            boolean hov = dHit(bx, y, 22, h, mx, my);
            box(ctx, bx, y, 22, h, hov ? acc : cBorder(), cBtn(), true);
            ctx.drawText(textRenderer, lit(k == 0 ? "-" : "+"), bx + 9, y + 5, 0xFFFFFFFF, false);
            if (click && hov) {
                int v = Math.max(min, Math.min(max, val + (k == 0 ? -5 : 5)));
                if (v != val) { setWin(id, v); if (id.equals("size")) clearAndInit(); }
            }
        }
        return y + h + 8;
    }

    private void setWin(String id, int v) {
        if (id.equals("size")) { Config.get().winScale = v; Config.save(); }
        else Core.call("setMenuAlpha", Math.max(40, v * 255 / 100));
    }

    private void drawBackground(DrawContext ctx, long t, int acc) {
        if (hasBgImage()) {   // own picture (see-through like every background)
            fa(ctx, 0, 0, W, H, 0xFF000000);
            if (BgImages.draw(ctx, Config.get().bgImage, 0, 0, W, H, (int) (255 * bgA))) return;
        }
        drawBackgroundMode(ctx, t, acc, bgMode());
    }

    private void drawBackgroundMode(DrawContext ctx, long t, int acc, int bg) {
        double sec = t / 1000.0;
        if (bg == NO_BG) {   // no background: only a faint pattern in the small preview tile, nothing in the menu
            if (W == 300 && H == 168) {
                for (int yy = 0; yy < H; yy += 12) for (int xx = (yy / 12) % 2 * 12; xx < W; xx += 24) fa(ctx, xx, yy, xx + 12, yy + 12, 0x22FFFFFF);
            }
            return;
        }
        if (bg == 30) {
            drawXmasNight(ctx, sec);
            return;
        }
        if (bg > NO_BG) { drawThemed(ctx, sec, bg); return; }
        if (bg > 30) { drawMore(ctx, sec, acc, bg); return; }
        if (bg >= 20) {
            int[] pair = STATIC_BG[Math.min(bg - 20, STATIC_BG.length - 1)];
            fg(ctx, 0, 0, W, H, pair[0], pair[1]);
            return;
        }
        switch (bg) {
            case 0 -> drawWinter(ctx, t);
            case 1 -> fg(ctx, 0, 0, W, H, (acc & 0x00FFFFFF) | 0xFF000000, 0xFF06060A);
            case 2 -> fa(ctx, 0, 0, W, H, 0xFF101018);
            case 3 -> {
                fa(ctx, 0, 0, W, H, 0xFF000000);
                int sz = Math.min(W, H);
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, (W - sz) / 2, (H - sz) / 2,
                        0f, 0f, sz, sz, 256, 256, 256, 256, ((int) (255 * bgA) << 24) | 0xFFFFFF);
                fa(ctx, 0, 0, W, H, 0xC0000000);
            }
            case 4 -> drawAurora(ctx, sec);
            case 5 -> drawStarfield(ctx, sec);
            case 6 -> drawMatrix(ctx, sec);
            case 7 -> drawEmbers(ctx, sec);
            case 8 -> drawOcean(ctx, sec);
            case 9 -> drawGrid(ctx, sec, acc);
            case 10 -> drawBubbles(ctx, sec);
            case 11 -> drawFireflies(ctx, sec);
            case 12 -> drawRain(ctx, sec);
            case 13 -> drawPlasma(ctx, sec);
            case 14 -> drawWarp(ctx, sec);
            case 15 -> drawSnowfall(ctx, sec);
            case 16 -> drawDisco(ctx, sec);
            case 17 -> drawRings(ctx, sec, acc);
            case 18 -> drawMeteors(ctx, sec);
            case 19 -> drawSunset(ctx, sec);
            default -> fa(ctx, 0, 0, W, H, 0xFF101018);
        }
    }

    private static final int[] BULBS = {0xFFFF5A5A, 0xFFFFD25A, 0xFF5AB4FF, 0xFF6BE08A};

    private void lightString(DrawContext ctx, double sec, int y0, int amp, int step, int seed) {
        int prevX = 0, prevY = y0;
        for (int x = 0; x <= W; x += step) {
            int yy = y0 + (int) (Math.sin(x * Math.PI / (W / 4.0)) * amp);
            fa(ctx, Math.min(prevX, x), Math.min(prevY, yy), Math.max(prevX, x) + 1, Math.max(prevY, yy) + 1, 0xFF1C2A1C);
            prevX = x; prevY = yy;
        }
        int n = 0;
        for (int x = step / 2; x < W; x += step, n++) {
            int yy = y0 + (int) (Math.sin(x * Math.PI / (W / 4.0)) * amp);
            boolean on = Math.sin(sec * 2.2 + n * 1.7 + seed) > -0.4;
            int c = BULBS[n % 4];
            if (on) {
                fa(ctx, x - 2, yy, x + 3, yy + 6, (c & 0x00FFFFFF) | 0xFF000000);
                fa(ctx, x - 4, yy - 2, x + 5, yy + 8, (c & 0x00FFFFFF) | 0x33000000);
            } else {
                fa(ctx, x - 2, yy, x + 3, yy + 6, 0xFF2A2A2A);
            }
        }
    }

    private void litTree(DrawContext ctx, double sec, int cx, int base, int h, int color, int seed) {
        drawTree(ctx, cx, base, h, color);
        for (int k = 0; k < 7; k++) {
            float f = (k + 1) / 8f;
            int ty = base - (int) (h * (1 - f)) + (int) (hash(seed + k) * 4);
            int half = (int) (h * 0.12f * (1 - f) + 3);
            int lx = cx + (int) ((hash(seed + k * 3) - 0.5f) * 2f * half);
            boolean on = Math.sin(sec * 2 + k + seed) > -0.3;
            int c = BULBS[(k + seed) % 4];
            fa(ctx, lx, ty, lx + 2, ty + 2, on ? ((c & 0x00FFFFFF) | 0xFF000000) : 0xFF222222);
        }
        fa(ctx, cx - 1, base - h - 2, cx + 2, base - h + 1, 0xFFFFD27A);
    }

    private void snowFall(DrawContext ctx, double sec, int count, int color) {
        for (int i = 0; i < count; i++) {
            float spd = 8 + hash(i + 9) * 14;
            int x = (int) (hash(i) * W + Math.sin(sec * 0.8 + i) * 4);
            int y = (int) ((hash(i + 50) * H + sec * spd) % H);
            int sz = hash(i + 3) > 0.8f ? 2 : 1;
            fa(ctx, x, y, x + sz, y + sz, color);
        }
    }

    // ------------------------------------------------------------------ themed backgrounds (69 - 86)
    private void drawThemed(DrawContext ctx, double sec, int bg) {
        if (bg >= 93) { drawClean(ctx, sec, bg - 93); return; }
        if (bg >= 87) {   // 87 - 92: rows of Christmas lights and falling snowflakes on a colour
            int[] p = LIGHTS_BG[Math.min(bg - 87, LIGHTS_BG.length - 1)];
            fg(ctx, 0, 0, W, H, p[0], p[1]);
            stars(ctx, sec, 30, 1f);
            festive(ctx, sec, bg);
            return;
        }
        drawThemedBase(ctx, sec, bg);
    }

    /** 87 - 92: background colours {top, bottom} under the Christmas lights. */
    private static final int[][] LIGHTS_BG = {
        {0xFF0B1230, 0xFF04060F}, {0xFF6E0F16, 0xFF22040A}, {0xFF0E4A26, 0xFF03160B},
        {0xFF123A7A, 0xFF050F2A}, {0xFF3A1470, 0xFF100422}, {0xFF6A4A0E, 0xFF1E1404}
    };

    /** Rows of blinking Christmas lights across the background and snowflakes falling down. */
    private void festive(DrawContext ctx, double sec, int seed) {
        int rows = 4, amp = Math.max(3, H / 40), step = Math.max(14, W / 18);
        for (int r = 0; r < rows; r++) lightString(ctx, sec, (int) (H * (0.08f + r * 0.25f)), amp, step, seed + r * 5);
        snowFall(ctx, sec, 80, 0xDDFFFFFF);
    }

    private void drawThemedBase(DrawContext ctx, double sec, int bg) {
        if (bg >= 79) {   // strong colours, a soft light from the top
            int[] p = COLOR_BG[Math.min(bg - 79, COLOR_BG.length - 1)];
            fg(ctx, 0, 0, W, H, p[0], p[1]);
            fg(ctx, 0, 0, W, H / 3, 0x22FFFFFF, 0x00FFFFFF);
            vignette(ctx);
            return;
        }
        int bs = Math.max(4, W / 60);   // size of one texture pixel
        switch (bg) {
            case 69 -> {   // Stone: grey stone texture
                noise(ctx, bs, 0xFF6F7075, 0xFF55565B, 0xFF8A8B90, 69);
                vignette(ctx);
            }
            case 70 -> {   // Neon: dark city night, glowing cyan and pink tubes
                fg(ctx, 0, 0, W, H, 0xFF0B0522, 0xFF05020F);
                for (int x = 0; x < W; x += bs * 6) fa(ctx, x, 0, x + 1, H, 0x14FF4FD8);
                for (int y = 0; y < H; y += bs * 6) fa(ctx, 0, y, W, y + 1, 0x1400E5FF);
                float a = 0.75f + 0.25f * (float) Math.sin(sec * 3);
                neonBar(ctx, H / 3, 0xFF00E5FF, a);
                neonBar(ctx, H * 2 / 3, 0xFFFF2FD0, 1.75f - a);
                vignette(ctx);
            }
            case 71 -> {   // Oak Wood: planks
                // always exactly 7 planks that end at the bottom edge of the menu (like the preview),
                // so the last plank is never cut off and nothing seems to go on further down
                final int rows = 7;
                for (int r = 0; r < rows; r++) {
                    int y = H * r / rows, ph = H * (r + 1) / rows - y;
                    fa(ctx, 0, y, W, y + ph, r % 2 == 0 ? 0xFF9C6B36 : 0xFF8E6131);
                    for (int g = 0; g < W / (bs * 3); g++) {   // grain
                        float h = hash(r * 97 + g * 13 + 5);
                        if (h < 0.45f) continue;
                        int gx = (int) (hash(r * 31 + g * 7) * W), gy = y + bs + (int) (hash(r * 11 + g * 3) * Math.max(0, ph - bs * 2));
                        fa(ctx, gx, gy, gx + bs * (2 + (int) (h * 5)), gy + Math.max(1, bs / 3), 0x55432A12);
                    }
                    int off = (int) (hash(r + 300) * W / 2);
                    for (int sx = off % (W / 2); sx < W; sx += W / 2) fa(ctx, sx, y, sx + Math.max(1, bs / 2), y + ph, 0x88432A12);
                    fa(ctx, 0, y + ph - Math.max(1, bs / 2), W, y + ph, 0xAA3A2410);   // gap between planks
                }
                vignette(ctx);
            }
            case 72 -> {   // Ocean: deep water, light rays, rising bubbles
                fg(ctx, 0, 0, W, H, 0xFF1A7FC8, 0xFF031A3A);
                for (int i = 0; i < 6; i++) {
                    int rx = (int) (W * (i + 0.5f) / 6 + Math.sin(sec * 0.6 + i) * W * 0.04);
                    fg(ctx, rx - W / 30, 0, rx + W / 30, H * 3 / 4, 0x22FFFFFF, 0x00FFFFFF);
                }
                for (int i = 0; i < 40; i++) {
                    float spd = 10 + hash(i + 5) * 20;
                    int x = (int) (hash(i) * W + Math.sin(sec + i) * 3);
                    int y = H - (int) ((hash(i + 60) * H + sec * spd) % H);
                    int s = hash(i + 7) > 0.7f ? 3 : 2;
                    fa(ctx, x, y, x + s, y + s, 0x88CFEFFF);
                }
                vignette(ctx);
            }
            case 73 -> {   // Nether: netherrack, lava glow, embers
                noise(ctx, bs, 0xFF6E1B1B, 0xFF4A0D10, 0xFF8C2C25, 73);
                fg(ctx, 0, H / 2, W, H, 0x00FF5A00, 0x99FF5A00);
                for (int i = 0; i < 45; i++) {
                    float spd = 12 + hash(i + 3) * 25;
                    int x = (int) (hash(i + 20) * W + Math.sin(sec * 1.3 + i) * 5);
                    int y = H - (int) ((hash(i + 40) * H + sec * spd) % H);
                    fa(ctx, x, y, x + 2, y + 2, hash(i) > 0.5f ? 0xFFFFB13B : 0xFFFF6A1A);
                }
                vignette(ctx);
            }
            case 74 -> {   // Ender: dark purple void with ender particles
                fg(ctx, 0, 0, W, H, 0xFF1C0B33, 0xFF07020F);
                for (int i = 0; i < 70; i++) {
                    double ph = sec * (0.3 + hash(i + 2) * 0.5) + hash(i) * 6.28;
                    int x = (int) (hash(i + 10) * W + Math.sin(ph) * W * 0.03);
                    int y = (int) ((hash(i + 30) * H - sec * (6 + hash(i + 4) * 10)) % H + H) % H;
                    int c = hash(i + 50) > 0.5f ? 0xFFCC5CFF : 0xFF8A3DFF;
                    fa(ctx, x, y, x + 2, y + 2, ca((int) (140 + 110 * Math.sin(ph * 2)), c));
                }
                vignette(ctx);
            }
            case 75 -> {   // Emerald: green gem with twinkling sparkles
                fg(ctx, 0, 0, W, H, 0xFF19B85C, 0xFF04381B);
                for (int i = 0; i < 8; i++) {   // big facets
                    int fx = (int) (hash(i + 90) * W), fw = W / 5;
                    fg(ctx, fx, 0, fx + fw, H, 0x18FFFFFF, 0x00FFFFFF);
                }
                sparkles(ctx, sec, 26, 0xFFD8FFE6);
                vignette(ctx);
            }
            case 76 -> {   // Gold: gold block with a moving shine
                noise(ctx, bs, 0xFFE9B52E, 0xFFC08A1C, 0xFFFFE27A, 76);
                int sx = (int) ((sec * W * 0.35) % (W * 2)) - W / 2;
                for (int k = 0; k < H; k += bs) fa(ctx, sx + k / 2, k, sx + k / 2 + W / 10, k + bs, 0x30FFFFFF);
                sparkles(ctx, sec, 14, 0xFFFFFFFF);
                vignette(ctx);
            }
            case 77 -> {   // Christmas: deep red, a string of lights, snow
                fg(ctx, 0, 0, W, H, 0xFFA3141E, 0xFF35060A);
                lightString(ctx, sec, Math.max(6, H / 14), Math.max(3, H / 40), Math.max(14, W / 18), 3);
                snowFall(ctx, sec, 70, 0xDDFFFFFF);
                vignette(ctx);
            }
            case 78 -> {   // Winter: icy blue, icicles, snow
                fg(ctx, 0, 0, W, H, 0xFF5E9BD6, 0xFF143A66);
                stars(ctx, sec, 30, 0.5f);
                int iw = Math.max(4, W / 50);
                fa(ctx, 0, 0, W, Math.max(3, H / 40), 0xFFEAF6FF);
                for (int x = 0; x < W; x += iw) {
                    int len = (int) (H * (0.04f + hash(x / iw + 600) * 0.12f));
                    for (int k = 0; k < len; k++) {
                        int half = Math.max(0, (int) (iw / 2f * (1 - k / (float) len)));
                        fa(ctx, x + iw / 2 - half, Math.max(3, H / 40) + k, x + iw / 2 + half + 1, Math.max(3, H / 40) + k + 1, k < len / 3 ? 0xFFEAF6FF : 0xCCBFE3FF);
                    }
                }
                snowHills(ctx, H - 16);
                snowFall(ctx, sec, 90, 0xEEFFFFFF);
            }
            default -> fa(ctx, 0, 0, W, H, 0xFF101018);
        }
    }

    // ------------------------------------------------------------------ clean animated backgrounds (93 - 118)
    private void drawClean(DrawContext ctx, double sec, int n) {
        int big = Math.max(W, H);
        switch (n) {
            case 0 -> orbs(ctx, sec, 0xFF070A1E, 0xFF02030A, new int[]{0x3D5CFF, 0x8A3DFF, 0x00B8D4});           // Midnight Glow
            case 1 -> orbs(ctx, sec, 0xFF140A1E, 0xFF07040C, new int[]{0xFF4FA3, 0xFF9A3D, 0x8A5CFF, 0x3DC8FF}); // Mesh Gradient
            case 2 -> orbs(ctx, sec, 0xFF03161E, 0xFF01070C, new int[]{0x00C8B4, 0x0090FF, 0x3DFFD5});           // Ocean Glow
            case 3 -> orbs(ctx, sec, 0xFF1E0A0E, 0xFF0A0306, new int[]{0xFF7A2E, 0xFF3D7A, 0xFFC83D});           // Sunrise Glow
            case 4 -> orbs(ctx, sec, 0xFF06160F, 0xFF020806, new int[]{0x3DE09A, 0x00C8A0, 0xA0FF6A});           // Mint Breeze
            case 5 -> waves(ctx, sec, 0xFF120E26, 0xFF06040F, new int[]{0x5A3DB4, 0x7A5CE0, 0xB08CFF});          // Silk Waves
            case 6 -> waves(ctx, sec, 0xFF041428, 0xFF01060F, new int[]{0x0B3D7A, 0x1A6BC8, 0x3DA5FF});          // Deep Sea Waves
            case 7 -> waves(ctx, sec, 0xFF200A16, 0xFF0A0308, new int[]{0x7A1E4A, 0xC83D7A, 0xFF7AA8});          // Rose Waves
            case 8 -> {   // Floating Dust
                fg(ctx, 0, 0, W, H, 0xFF14161E, 0xFF07080C);
                for (int i = 0; i < 70; i++) {
                    float spd = 3 + hash(i + 11) * 9;
                    int x = (int) ((hash(i) * W + sec * spd) % W);
                    int y = (int) (hash(i + 99) * H + Math.sin(sec * 0.4 + i) * H * 0.04);
                    int s = hash(i + 5) > 0.85f ? 3 : hash(i + 5) > 0.5f ? 2 : 1;
                    fa(ctx, x, y, x + s, y + s, ca((int) (70 + 90 * (0.5 + 0.5 * Math.sin(sec * 0.9 + i * 1.3))), 0xFFF2E6D0));
                }
                vignette(ctx);
            }
            case 9 -> {   // Constellation
                fg(ctx, 0, 0, W, H, 0xFF050818, 0xFF0C1230);
                for (int i = 0; i < 110; i++) {
                    int x = (int) ((hash(i + 700) * W + sec * 2) % W), y = (int) (hash(i + 800) * H);
                    fa(ctx, x, y, x + 1, y + 1, ca(0x50 + (int) (0x60 * Math.sin(sec * 1.3 + i)), 0xFFFFFF));
                }
                sparkles(ctx, sec, 14, 0xFFCFE0FF);
                vignette(ctx);
            }
            case 10 -> {   // Northern Lights
                fg(ctx, 0, 0, W, H, 0xFF020812, 0xFF061A24);
                stars(ctx, sec, 60, 0.6f);
                curtain(ctx, sec, 0x3DFFA0, 0.0, 150);
                curtain(ctx, sec, 0x6A5CFF, 2.0, 90);
                fg(ctx, 0, H * 4 / 5, W, H, 0x00000000, 0xAA000000);
            }
            case 11 -> {   // Nebula
                orbs(ctx, sec, 0xFF0A0518, 0xFF03020A, new int[]{0xB43DFF, 0xFF3DA0, 0x3D5CFF});
                stars(ctx, sec, 80, 1f);
            }
            case 12 -> {   // Light Beams
                fg(ctx, 0, 0, W, H, 0xFF101420, 0xFF06070C);
                int bw = Math.max(10, W / 14);
                for (int i = 0; i < 6; i++) {
                    double bx = ((hash(i + 3) * W * 1.5 + sec * (8 + i * 3)) % (W * 1.5)) - W * 0.5;
                    int a = 14 + (int) (10 * Math.sin(sec * 0.7 + i));
                    for (int y = 0; y < H; y += 4) {
                        int x = (int) (bx + y * 0.45);
                        fa(ctx, x, y, x + bw, y + 4, ca(a, 0xFFF6E6));
                    }
                }
                vignette(ctx);
            }
            case 13 -> {   // Glass Grid
                fg(ctx, 0, 0, W, H, 0xFF0E1420, 0xFF060910);
                int sx = (int) (W * (0.5 + 0.35 * Math.sin(sec * 0.25))), sy = (int) (H * (0.5 + 0.3 * Math.cos(sec * 0.2)));
                softDisc(ctx, sx, sy, big / 3, 0x5CB8FF, 90);
                int gs = Math.max(16, W / 22);
                for (int x = 0; x < W; x += gs) fa(ctx, x, 0, x + 1, H, 0x14FFFFFF);
                for (int y = 0; y < H; y += gs) fa(ctx, 0, y, W, y + 1, 0x14FFFFFF);
                vignette(ctx);
            }
            case 14 -> {   // Dot Pulse
                fa(ctx, 0, 0, W, H, 0xFF080A12);
                int gs = Math.max(10, W / 34), cx = W / 2, cy = H / 2;
                for (int y = gs / 2; y < H; y += gs) for (int x = gs / 2; x < W; x += gs) {
                    double d = Math.hypot(x - cx, y - cy);
                    double v = 0.5 + 0.5 * Math.sin(d * 0.045 - sec * 2.4);
                    fa(ctx, x, y, x + 2, y + 2, ca(25 + (int) (v * 150), 0x5CC8FF));
                }
                vignette(ctx);
            }
            case 15 -> {   // Ripple
                fg(ctx, 0, 0, W, H, 0xFF06101E, 0xFF02050C);
                double maxR = Math.hypot(W, H) / 2;
                for (int i = 0; i < 6; i++) {
                    double r = (sec * 28 + i * maxR / 6) % maxR;
                    ring(ctx, W / 2, H / 2, (int) r, ca((int) (150 * (1 - r / maxR)), 0x5CB8FF));
                }
                softDisc(ctx, W / 2, H / 2, big / 8, 0x5CB8FF, 70);
            }
            case 16 -> bokeh(ctx, sec, 0xFF1A0F08, 0xFF080403, new int[]{0xFFB45C, 0xFF7A3D, 0xFFE0A0});      // Bokeh Warm
            case 17 -> bokeh(ctx, sec, 0xFF060E1E, 0xFF02040A, new int[]{0x5C9BFF, 0x3DD5FF, 0x9F8CFF});      // Bokeh Blue
            case 18 -> {   // Quiet Snow
                fg(ctx, 0, 0, W, H, 0xFF0A1430, 0xFF1C2C52);
                softDisc(ctx, (int) (W * 0.8), (int) (H * 0.2), big / 6, 0xFFF6DC, 80);
                disc(ctx, (int) (W * 0.8), (int) (H * 0.2), Math.max(6, H / 14), 0xFFF4F1E0);
                for (int layer = 0; layer < 3; layer++) {
                    int s = layer + 1;
                    for (int i = 0; i < 35; i++) {
                        float spd = 6 + layer * 9 + hash(i + layer * 50) * 6;
                        int x = (int) (hash(i + layer * 70 + 3) * W + Math.sin(sec * 0.6 + i) * (3 + layer * 3));
                        int y = (int) ((hash(i + layer * 90 + 7) * H + sec * spd) % H);
                        fa(ctx, x, y, x + s, y + s, ca(90 + layer * 60, 0xFFFFFF));
                    }
                }
            }
            case 19 -> {   // Lava Glow
                orbs(ctx, sec, 0xFF1A0503, 0xFF060101, new int[]{0xFF3D00, 0xFF8A00, 0xC80020});
                for (int i = 0; i < 45; i++) {
                    float spd = 10 + hash(i + 3) * 22;
                    int x = (int) (hash(i + 20) * W + Math.sin(sec * 1.2 + i) * 5);
                    int y = H - (int) ((hash(i + 40) * H + sec * spd) % H);
                    fa(ctx, x, y, x + 2, y + 2, ca(200, hash(i) > 0.5f ? 0xFFB13B : 0xFF6A1A));
                }
            }
            case 20 -> {   // Vapor Sun
                fg(ctx, 0, 0, W, H * 2 / 3, 0xFF1A0838, 0xFFB83D8A);
                fg(ctx, 0, H * 2 / 3, W, H, 0xFF14062A, 0xFF05020C);
                int r = Math.max(14, H / 4), cx = W / 2, cy = H * 2 / 3;
                for (int dy = -r; dy <= 0; dy++) {
                    double f = (dy + r) / (double) r;
                    if (dy > -r / 2 && ((int) (dy + sec * 6) % 7 + 7) % 7 < 2) continue;   // moving stripes
                    int dx = (int) Math.sqrt(r * r - dy * dy);
                    fa(ctx, cx - dx, cy + dy, cx + dx, cy + dy + 1, lerpCol(0xFFFFE066, 0xFFFF3D8A, f));
                }
                for (int k = 0; k < 10; k++) {   // floor lines moving towards you
                    double p = ((k + (sec * 0.6) % 1) / 10.0);
                    int y = cy + (int) ((H - cy) * p * p);
                    fa(ctx, 0, y, W, y + 1, ca((int) (60 + 150 * p), 0xFF4FD8));
                }
            }
            case 21 -> {   // Star Drift
                fg(ctx, 0, 0, W, H, 0xFF04060F, 0xFF0A0F24);
                for (int layer = 0; layer < 3; layer++) {
                    for (int i = 0; i < 45; i++) {
                        int x = (int) (W - (hash(i + layer * 100) * W + sec * (3 + layer * 7)) % W);
                        int y = (int) (hash(i + layer * 100 + 50) * H);
                        int s = layer == 2 ? 2 : 1;
                        fa(ctx, x, y, x + s, y + s, ca(70 + layer * 70, 0xDDE6FF));
                    }
                }
            }
            case 22 -> {   // Prism
                for (int y = 0; y < H; y += 3) {
                    float h = (float) ((y / (double) H * 0.35 + sec * 0.025) % 1.0);
                    fa(ctx, 0, y, W, y + 3, hsv(h, 0.55f, 0.32f));
                }
                fg(ctx, 0, 0, W, H, 0x22FFFFFF, 0x00000000);
                vignette(ctx);
            }
            case 23 -> orbs(ctx, sec, 0xFF121214, 0xFF060607, new int[]{0xFFFFFF, 0x9A9AA6, 0xD0D0D8});           // Monochrome
            case 24 -> {   // Royal Gold
                orbs(ctx, sec, 0xFF120D04, 0xFF050402, new int[]{0xFFC83D, 0xC8961E, 0xFFE6A0});
                sparkles(ctx, sec, 18, 0xFFFFE6A0);
            }
            default -> {   // Cyber Scan
                fg(ctx, 0, 0, W, H, 0xFF040A14, 0xFF02040A);
                int gs = Math.max(16, W / 24);
                for (int x = 0; x < W; x += gs) fa(ctx, x, 0, x + 1, H, 0x1200E5FF);
                for (int y = 0; y < H; y += gs) fa(ctx, 0, y, W, y + 1, 0x1200E5FF);
                int sy = (int) ((sec * H * 0.25) % (H + 40)) - 20;
                fg(ctx, 0, sy - 30, W, sy, 0x0000E5FF, 0x4400E5FF);
                fa(ctx, 0, sy, W, sy + 2, 0xCC00E5FF);
                vignette(ctx);
            }
        }
    }

    /** Big soft glowing lights that slowly float around on a dark gradient. */
    private void orbs(DrawContext ctx, double sec, int top, int bottom, int[] cols) {
        fg(ctx, 0, 0, W, H, top, bottom);
        int r = (int) (Math.max(W, H) * 0.42);
        for (int i = 0; i < cols.length; i++) {
            double sp = 0.11 + i * 0.035;
            int cx = (int) (W * (0.5 + 0.38 * Math.sin(sec * sp + i * 2.1)));
            int cy = (int) (H * (0.5 + 0.32 * Math.cos(sec * sp * 0.8 + i * 1.3)));
            softDisc(ctx, cx, cy, r, cols[i], 110);
        }
        vignette(ctx);
    }

    /** A soft round glow: several see-through discs, brightest in the middle. */
    private void softDisc(DrawContext ctx, int cx, int cy, int r, int rgb, int alpha) {
        int layers = 6;
        for (int k = 0; k < layers; k++) {
            int rr = (int) (r * (1 - k / (float) layers));
            if (rr < 2) break;
            int step = Math.max(1, rr / 18);
            int a = alpha / layers;
            for (int dy = -rr; dy <= rr; dy += step) {
                int dx = (int) Math.sqrt(Math.max(0, rr * rr - dy * dy));
                fa(ctx, cx - dx, cy + dy, cx + dx, cy + dy + step, ca(a, rgb));
            }
        }
    }

    /** Smooth layered waves that roll slowly. */
    private void waves(DrawContext ctx, double sec, int top, int bottom, int[] cols) {
        fg(ctx, 0, 0, W, H, top, bottom);
        for (int l = 0; l < cols.length; l++) {
            double base = H * (0.42 + l * 0.15), sp = 0.5 + l * 0.22;
            for (int x = 0; x < W; x += 3) {
                int y = (int) (base + Math.sin(x * 0.011 + sec * sp + l * 1.7) * H * 0.055 + Math.sin(x * 0.027 - sec * 0.35 + l) * H * 0.02);
                fg(ctx, x, y, x + 3, H, ca(150 + l * 30, cols[l]), ca(230, bottom));
            }
        }
        fg(ctx, 0, 0, W, H / 3, 0x18FFFFFF, 0x00FFFFFF);
    }

    /** Polar light curtain. */
    private void curtain(DrawContext ctx, double sec, int rgb, double phase, int alpha) {
        for (int x = 0; x < W; x += 3) {
            double h = H * (0.32 + 0.14 * Math.sin(x * 0.012 + sec * 0.45 + phase));
            int y0 = (int) (H * 0.12 + Math.sin(x * 0.006 + sec * 0.28 + phase) * H * 0.08);
            int a = (int) (alpha * (0.6 + 0.4 * Math.sin(x * 0.03 + sec * 0.9 + phase)));
            fg(ctx, x, y0, x + 3, y0 + (int) h, ca(a, rgb), ca(0, rgb));
        }
    }

    /** Big soft out-of-focus circles that rise slowly. */
    private void bokeh(DrawContext ctx, double sec, int top, int bottom, int[] cols) {
        fg(ctx, 0, 0, W, H, top, bottom);
        float u = Math.max(W, H) / 300f;
        for (int i = 0; i < 18; i++) {
            int r = (int) ((8 + hash(i + 4) * 26) * u);
            float spd = 4 + hash(i + 8) * 8;
            int x = (int) (hash(i) * W + Math.sin(sec * 0.3 + i) * 10 * u);
            int y = (int) (H + r - ((hash(i + 20) * (H + 2 * r) + sec * spd) % (H + 2 * r)));
            int a = 30 + (int) (25 * Math.sin(sec * 0.8 + i));
            int c = cols[i % cols.length];
            int step = Math.max(1, r / 20);
            for (int dy = -r; dy <= r; dy += step) {
                int dx = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
                fa(ctx, x - dx, y + dy, x + dx, y + dy + step, ca(a, c));
            }
            ring(ctx, x, y, r, ca(a + 30, c));
        }
        vignette(ctx);
    }

    /** Thin circle outline. */
    private void ring(DrawContext ctx, int cx, int cy, int r, int col) {
        if (r < 1) return;
        int pts = Math.max(24, Math.min(120, r));
        for (int i = 0; i < pts; i++) {
            double a = i * Math.PI * 2 / pts;
            int x = cx + (int) (Math.cos(a) * r), y = cy + (int) (Math.sin(a) * r);
            fa(ctx, x, y, x + 2, y + 1, col);
        }
    }

    private static int lerpCol(int a, int b, double f) {
        f = Math.max(0, Math.min(1, f));
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * f);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * f);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** A pixel texture: base colour with darker and lighter pixels (stone, netherrack, gold ...). */
    private void noise(DrawContext ctx, int bs, int base, int dark, int light, int seed) {
        fa(ctx, 0, 0, W, H, base);
        for (int cy = 0; cy * bs < H; cy++) {
            for (int cx = 0; cx * bs < W; cx++) {
                float v = hash(seed * 7919 + cx * 131 + cy * 977);
                if (v < 0.22f) fa(ctx, cx * bs, cy * bs, cx * bs + bs, cy * bs + bs, dark);
                else if (v > 0.84f) fa(ctx, cx * bs, cy * bs, cx * bs + bs, cy * bs + bs, light);
            }
        }
    }

    /** Darker edges, so the middle (where the menu is) stands out. */
    private void vignette(DrawContext ctx) {
        fg(ctx, 0, H * 2 / 3, W, H, 0x00000000, 0x55000000);
        fg(ctx, 0, 0, W, H / 5, 0x33000000, 0x00000000);
    }

    /** A glowing neon tube across the screen. */
    private void neonBar(DrawContext ctx, int y, int c, float a) {
        a = Math.max(0.3f, Math.min(1f, a));
        int g = Math.max(3, H / 40);
        fa(ctx, 0, y - g * 2, W, y + g * 2 + 2, ca((int) (30 * a), c));
        fa(ctx, 0, y - g, W, y + g + 2, ca((int) (70 * a), c));
        fa(ctx, 0, y, W, y + 2, ca((int) (255 * a), c));
    }

    /** Small twinkling crosses. */
    private void sparkles(DrawContext ctx, double sec, int n, int c) {
        for (int i = 0; i < n; i++) {
            double s = Math.sin(sec * (1.5 + hash(i + 7))+ hash(i) * 6.28);
            if (s < 0.2) continue;
            int x = (int) (hash(i + 400) * W), y = (int) (hash(i + 500) * H), r = s > 0.8 ? 3 : 2;
            int col = ca((int) (255 * s), c);
            fa(ctx, x - r, y, x + r + 1, y + 1, col);
            fa(ctx, x, y - r, x + 1, y + r + 1, col);
        }
    }

    // ------------------------------------------------------------------ more backgrounds (31 - 67)
    private static int ca(int a, int rgb) { return (Math.max(0, Math.min(255, a)) << 24) | (rgb & 0xFFFFFF); }

    private static int hsv(float h, float s, float v) { return 0xFF000000 | (java.awt.Color.HSBtoRGB(h, s, v) & 0xFFFFFF); }

    private void drawMore(DrawContext ctx, double sec, int acc, int bg) {
        if (bg >= 61) {   // no animation
            int[] p = STATIC_BG2[Math.min(bg - 61, STATIC_BG2.length - 1)];
            fg(ctx, 0, 0, W, H, p[0], p[1]);
            if (bg == 61) festive(ctx, sec, 61);   // Ice: Christmas lights and falling snowflakes
            return;
        }
        switch (bg) {
            case 31 -> bgSleigh(ctx, sec);
            case 32 -> bgVillage(ctx, sec);
            case 33 -> bgLights(ctx, sec);
            case 34 -> bgCandy(ctx, sec);
            case 35 -> bgGifts(ctx, sec);
            case 36 -> { drawAurora(ctx, sec); for (int i = 0; i < 7; i++) drawTree(ctx, (int) (W * (i + 0.5f) / 7), H - 14, (int) (H * (0.22f + hash(i + 40) * 0.18f)), 0xFF07120E); snowHills(ctx, H - 16); snowFall(ctx, sec, 70, 0xCCFFFFFF); }
            case 37 -> bgGlobe(ctx, sec);
            case 38 -> bgFire(ctx, sec);
            case 39 -> bgGoldStars(ctx, sec);
            case 40 -> { fg(ctx, 0, 0, W, H, 0xFF0A1330, 0xFF1A2A52); stars(ctx, sec, 40, 0.6f); snowHills(ctx, H - 16); litTree(ctx, sec, W / 2, H - 14, (int) (H * 0.72f), 0xFF1E6B34, 7); snowFall(ctx, sec, 80, 0xDDFFFFFF); }
            case 41 -> bgLava(ctx, sec);
            case 42 -> bgGalaxy(ctx, sec);
            case 43 -> bgConfetti(ctx, sec);
            case 44 -> bgHearts(ctx, sec);
            case 45 -> bgStorm(ctx, sec);
            case 46 -> bgNeonWaves(ctx, sec);
            case 47 -> bgPulse(ctx, sec, acc);
            case 48 -> bgClouds(ctx, sec);
            case 49 -> bgFalling(ctx, sec, 0xFFFFD6E7, 0xFFE8A0C0, new int[]{0xFFFFB7D5, 0xFFFF8FBF, 0xFFFFFFFF});
            case 50 -> bgFalling(ctx, sec, 0xFFF0A050, 0xFF6A2A10, new int[]{0xFFD9480F, 0xFFF59F00, 0xFF8C2F0A, 0xFFE8590C});
            case 51 -> bgUnderwater(ctx, sec);
            case 52 -> bgSynthwave(ctx, sec);
            case 53 -> bgEnder(ctx, sec);
            case 54 -> bgPortal(ctx, sec);
            case 55 -> bgEndVoid(ctx, sec);
            case 56 -> bgRainbow(ctx, sec);
            case 57 -> bgEqualizer(ctx, sec, acc);
            case 58 -> bgDna(ctx, sec);
            case 59 -> bgFog(ctx, sec);
            case 60 -> bgFireworks(ctx, sec);
            default -> fa(ctx, 0, 0, W, H, 0xFF101018);
        }
    }

    private void stars(DrawContext ctx, double sec, int n, float hf) {
        for (int i = 0; i < n; i++) {
            int x = (int) (hash(i + 700) * W), y = (int) (hash(i + 800) * H * hf);
            fa(ctx, x, y, x + 1, y + 1, ca(0x60 + (int) (0x50 * Math.sin(sec * 1.7 + i)), 0xFFFFFF));
        }
    }

    private void snowHills(DrawContext ctx, int baseY) {
        for (int x = 0; x < W; x += 2) {
            int y = baseY + (int) (Math.sin(x * 0.02) * 5 + Math.sin(x * 0.007 + 1) * 8);
            fa(ctx, x, y, x + 2, H, 0xFFDCE6F4);
            fa(ctx, x, y, x + 2, y + 1, 0xFFFFFFFF);
        }
    }

    private void bgSleigh(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF070B24, 0xFF1B2450);
        stars(ctx, sec, 60, 0.7f);
        int mr = Math.max(8, H / 9);
        disc(ctx, (int) (W * 0.78), (int) (H * 0.22), mr + 3, 0x22FFF6C8);
        disc(ctx, (int) (W * 0.78), (int) (H * 0.22), mr, 0xFFF4F1D0);
        double p = (sec * 0.07) % 1.5 - 0.25;
        int sx = (int) (p * W), sy = (int) (H * 0.36 + Math.sin(sec * 1.6) * H * 0.04);
        int sil = 0xFF04060F;
        fa(ctx, sx - 22, sy, sx - 6, sy + 5, sil);               // sleigh
        fa(ctx, sx - 24, sy + 6, sx - 4, sy + 7, sil);           // runner
        fa(ctx, sx - 20, sy - 4, sx - 15, sy, sil);              // santa
        for (int k = 0; k < 4; k++) {                            // reindeer
            int rx = sx + 2 + k * 11, ry = sy - 2 + (int) (Math.sin(sec * 6 + k) * 1.5);
            fa(ctx, rx, ry, rx + 7, ry + 3, sil);
            fa(ctx, rx + 6, ry - 3, rx + 8, ry, sil);
            fa(ctx, rx + 1, ry + 3, rx + 2, ry + 6, sil);
            fa(ctx, rx + 5, ry + 3, rx + 6, ry + 6, sil);
        }
        fa(ctx, sx + 46, sy - 3, sx + 48, sy - 1, 0xFFFF3030);   // rudolph's nose
        for (int k = 0; k < 14; k++) {                           // sparkle trail
            int tx = sx - 26 - k * 6, ty = sy + 3 + (int) (Math.sin(sec * 3 + k) * 2);
            fa(ctx, tx, ty, tx + 1, ty + 1, ca(200 - k * 13, 0xFFE38A));
        }
        snowHills(ctx, H - 18);
        snowFall(ctx, sec, 70, 0xCCFFFFFF);
    }

    private void bgVillage(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF0C1433, 0xFF2A3A6A);
        stars(ctx, sec, 40, 0.5f);
        int base = H - 22, n = Math.max(4, W / 70);
        for (int k = 0; k < n; k++) {
            int hw = 26 + (int) (hash(k + 5) * 16), hh = 18 + (int) (hash(k + 9) * 12);
            int hx = (int) ((k + 0.5f) * W / n) - hw / 2;
            fa(ctx, hx, base - hh, hx + hw, base, 0xFF3A2418);
            for (int r = 0; r < hw / 2 + 3; r++) fa(ctx, hx - 3 + r, base - hh - r / 1 + 0, hx + hw + 3 - r, base - hh - r + 1, 0xFFE8EEF8);   // snowy roof
            boolean lit = Math.sin(sec * 0.5 + k * 2.1) > -0.6;
            fa(ctx, hx + 5, base - hh + 5, hx + 11, base - hh + 11, lit ? 0xFFFFD27A : 0xFF2A1A10);
            fa(ctx, hx + hw - 11, base - hh + 5, hx + hw - 5, base - hh + 11, 0xFFFFC85A);
            fa(ctx, hx + hw / 2 - 3, base - 10, hx + hw / 2 + 3, base, 0xFF1A0F08);
            for (int s = 0; s < 5; s++) {   // smoke
                double ph = (sec * 0.35 + s * 0.2 + k * 0.13) % 1.0;
                int cx = hx + hw - 6 + (int) (Math.sin(ph * 6 + k) * 4), cy = base - hh - (hw / 2) - (int) (ph * 40);
                disc(ctx, cx, cy, 2 + (int) (ph * 4), ca((int) (90 * (1 - ph)), 0xCCCCDD));
            }
        }
        fa(ctx, 0, base, W, H, 0xFFE8EEF8);
        snowFall(ctx, sec, 90, 0xDDFFFFFF);
    }

    private void bgLights(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF3A0A10, 0xFF0C0204);
        for (int r = 0; r < 4; r++) lightString(ctx, sec, (int) (H * (0.12f + r * 0.22f)), Math.max(4, H / 24), Math.max(14, W / 22), r * 5);
        snowFall(ctx, sec, 40, 0x88FFFFFF);
    }

    private void bgCandy(DrawContext ctx, double sec) {
        int band = Math.max(10, W / 24), off = (int) (sec * 18) % (band * 2);
        for (int y = 0; y < H; y += 6) {
            for (int x = -band * 2 - y; x < W; x += band * 2) {
                int x1 = x + off + y, x2 = x1 + band;
                fa(ctx, Math.max(0, x1), y, Math.min(W, x2), y + 6, 0xFFD7263D);
                fa(ctx, Math.max(0, x2), y, Math.min(W, x2 + band), y + 6, 0xFFF8F4F0);
            }
        }
        fg(ctx, 0, 0, W, H, 0x33000000, 0x88000000);
        snowFall(ctx, sec, 50, 0xCCFFFFFF);
    }

    private void bgGifts(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF111A3C, 0xFF241238);
        stars(ctx, sec, 30, 1f);
        int[] cols = {0xFFE03131, 0xFF2F9E44, 0xFF1C7ED6, 0xFFF59F00, 0xFFAE3EC9};
        for (int i = 0; i < 26; i++) {
            int s = 6 + (int) (hash(i + 3) * 8);
            int x = (int) (hash(i) * (W - s)) + (int) (Math.sin(sec + i) * 4);
            int y = (int) ((hash(i + 50) * (H + 40) + sec * (14 + hash(i + 7) * 16)) % (H + 40)) - 20;
            fa(ctx, x, y, x + s, y + s, cols[i % cols.length]);
            fa(ctx, x + s / 2 - 1, y, x + s / 2 + 1, y + s, 0xFFFFE066);
            fa(ctx, x, y + s / 2 - 1, x + s, y + s / 2 + 1, 0xFFFFE066);
            fa(ctx, x + s / 2 - 2, y - 2, x + s / 2 + 2, y, 0xFFFFE066);
        }
    }

    private void bgGlobe(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF141024, 0xFF2A1E40);
        int r = (int) (Math.min(W, H) * 0.38), cx = W / 2, cy = H / 2 - r / 8;
        disc(ctx, cx, cy, r, 0x33A8D8FF);
        disc(ctx, cx, cy, r - 2, 0x2283B5E8);
        fa(ctx, cx - r / 2, cy + r - 4, cx + r / 2, cy + r + 12, 0xFF5A3A22);
        fa(ctx, cx - r / 2 - 6, cy + r + 8, cx + r / 2 + 6, cy + r + 16, 0xFF3A2414);
        drawTree(ctx, cx, cy + r - 8, r, 0xFF1E6B34);
        for (int i = 0; i < 80; i++) {
            double a = hash(i) * Math.PI * 2 + sec * (0.3 + hash(i + 9) * 0.6);
            double rr = Math.sqrt(hash(i + 20)) * (r - 6);
            int x = cx + (int) (Math.cos(a) * rr), y = cy + (int) (Math.sin(a) * rr * 0.9 + Math.sin(sec + i) * 3);
            fa(ctx, x, y, x + 2, y + 2, 0xDDFFFFFF);
        }
        fa(ctx, cx - r / 2, cy - r + r / 5, cx - r / 2 + 3, cy - r / 3, 0x33FFFFFF);
    }

    private void bgFire(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF2A1208, 0xFF0C0503);
        for (int y = 0; y < H; y += 10)   // bricks
            for (int x = (y / 10) % 2 * 12; x < W; x += 24) fa(ctx, x, y, x + 22, y + 9, 0xFF3A1A0E);
        int fw = Math.max(80, W / 3), fx = (W - fw) / 2, base = H - 18;
        fa(ctx, fx - 14, base - (int) (H * 0.45f), fx + fw + 14, H, 0xFF120806);
        fg(ctx, 0, base - (int) (H * 0.6f), W, H, 0x00FF7A1A, 0x55FF7A1A);
        for (int x = 0; x < fw; x += 3) {
            double n = Math.sin(x * 0.15 + sec * 7) * 0.5 + Math.sin(x * 0.07 - sec * 5) * 0.5;
            int fh = (int) ((H * 0.28f) * (0.55 + 0.45 * n) * (1 - Math.abs(x - fw / 2.0) / (fw / 1.6)));
            if (fh <= 0) continue;
            fg(ctx, fx + x, base - fh, fx + x + 3, base, 0x00FFE066, 0xFFFF6A00);
            fg(ctx, fx + x, base - fh / 2, fx + x + 3, base, 0x00FFF3BF, 0xAAFFD43B);
        }
        fa(ctx, fx, base, fx + fw, base + 6, 0xFF4A2A14);
    }

    private void bgGoldStars(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF0D3B22, 0xFF041A0E);
        for (int i = 0; i < 45; i++) {
            int x = (int) (hash(i + 400) * W) + (int) (Math.sin(sec * 0.7 + i) * 6);
            int y = (int) ((hash(i + 500) * H + sec * (6 + hash(i) * 10)) % H);
            int s = 1 + (int) (hash(i + 600) * 3);
            int a = 150 + (int) (100 * Math.sin(sec * 3 + i));
            fa(ctx, x - s, y, x + s + 1, y + 1, ca(a, 0xFFD43B));
            fa(ctx, x, y - s, x + 1, y + s + 1, ca(a, 0xFFD43B));
        }
    }

    private void bgLava(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF3B0A45, 0xFFB3261E);
        for (int i = 0; i < 8; i++) {
            int r = (int) (Math.min(W, H) * (0.06 + hash(i) * 0.08));
            int x = (int) (W * (0.1 + hash(i + 3) * 0.8) + Math.sin(sec * 0.4 + i) * 20);
            int y = (int) (H * 0.5 + Math.sin(sec * (0.25 + hash(i + 7) * 0.3) + i * 2) * H * 0.4);
            disc(ctx, x, y, r, 0xCCFF8A3D);
            disc(ctx, x, y, Math.max(1, r - 3), 0xFFFFB347);
        }
    }

    private void bgGalaxy(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF05030F, 0xFF120828);
        stars(ctx, sec, 50, 1f);
        int cx = W / 2, cy = H / 2;
        double R = Math.min(W, H) * 0.48;
        for (int i = 0; i < 360; i++) {
            double rr = hash(i) * R;
            double a = rr * 0.045 + sec * 0.25 + (i % 3) * Math.PI * 2 / 3 + (hash(i + 9) - 0.5) * 0.6;
            int x = cx + (int) (Math.cos(a) * rr), y = cy + (int) (Math.sin(a) * rr * 0.55);
            int c = hsv(0.62f + (float) (rr / R) * 0.25f, 0.6f, 1f);
            fa(ctx, x, y, x + 1, y + 1, ca(255 - (int) (rr / R * 160), c));
        }
        disc(ctx, cx, cy, 5, 0xCCFFF3D6);
    }

    private void bgConfetti(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF17122E, 0xFF0B0A18);
        for (int i = 0; i < 90; i++) {
            int x = (int) (hash(i) * W + Math.sin(sec * 1.3 + i) * 8);
            int y = (int) ((hash(i + 30) * H + sec * (25 + hash(i + 2) * 30)) % H);
            boolean flip = Math.sin(sec * 5 + i) > 0;
            fa(ctx, x, y, x + (flip ? 4 : 2), y + (flip ? 2 : 4), hsv(hash(i + 60), 0.75f, 1f));
        }
    }

    private void heart(DrawContext ctx, int x, int y, int s, int c) {
        disc(ctx, x - s / 2, y, s / 2 + 1, c);
        disc(ctx, x + s / 2, y, s / 2 + 1, c);
        for (int r = 0; r <= s; r++) fa(ctx, x - s + r, y + r, x + s - r + 1, y + r + 1, c);
    }

    private void bgHearts(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF3A0A2A, 0xFF120412);
        for (int i = 0; i < 24; i++) {
            int s = 3 + (int) (hash(i) * 5);
            int x = (int) (hash(i + 10) * W + Math.sin(sec + i) * 10);
            int y = H - (int) ((hash(i + 20) * (H + 30) + sec * (12 + hash(i + 5) * 14)) % (H + 30)) + 10;
            heart(ctx, x, y, s, ca(140 + (int) (hash(i + 3) * 115), i % 3 == 0 ? 0xFFFFFF : 0xFF5C8A));
        }
    }

    private void bgStorm(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF1A1E26, 0xFF07090D);
        for (int i = 0; i < 120; i++) {
            int x = (int) ((hash(i) * W + sec * 60) % W), y = (int) ((hash(i + 40) * H + sec * 260) % H);
            fa(ctx, x, y, x + 1, y + 6, 0x557A8AA0);
        }
        double cyc = sec % 6.0;
        if (cyc < 0.35) {
            int a = (int) (110 * (1 - cyc / 0.35));
            fa(ctx, 0, 0, W, H, ca(a, 0xDDE6FF));
            int x = (int) (hash((int) (sec / 6)) * W), y = 0;
            while (y < H * 0.75) {
                int nx = x + (int) ((hash(y + (int) sec) - 0.5) * 24), ny = y + 10;
                fa(ctx, Math.min(x, nx), y, Math.max(x, nx) + 2, ny, 0xFFF1F5FF);
                x = nx; y = ny;
            }
        }
    }

    private void bgNeonWaves(DrawContext ctx, double sec) {
        fa(ctx, 0, 0, W, H, 0xFF07060F);
        for (int l = 0; l < 6; l++) {
            int c = hsv((float) ((l * 0.13 + sec * 0.05) % 1.0), 0.8f, 1f);
            for (int x = 0; x < W; x += 2) {
                int y = (int) (H / 2 + Math.sin(x * 0.02 + sec * (1 + l * 0.3) + l) * H * (0.12 + l * 0.04));
                fa(ctx, x, y, x + 2, y + 2, c);
            }
        }
    }

    private void bgPulse(DrawContext ctx, double sec, int acc) {
        fa(ctx, 0, 0, W, H, 0xFF08080E);
        int cs = Math.max(10, W / 40);
        double cx = W / 2.0, cy = H / 2.0;
        for (int y = 0; y < H; y += cs) for (int x = 0; x < W; x += cs) {
            double d = Math.hypot(x - cx, y - cy) / cs;
            int a = (int) (60 + 60 * Math.sin(d * 0.6 - sec * 3));
            fa(ctx, x + 1, y + 1, x + cs - 1, y + cs - 1, ca(a, acc));
        }
    }

    private void cloud(DrawContext ctx, int x, int y, int s, int c) {
        disc(ctx, x, y, s, c); disc(ctx, x + s, y - s / 2, s, c); disc(ctx, x + 2 * s, y, s, c); fa(ctx, x, y, x + 2 * s, y + s, c);
    }

    private void bgClouds(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF4FA3E8, 0xFFBFE3FF);
        disc(ctx, (int) (W * 0.85), (int) (H * 0.18), Math.max(8, H / 10), 0xFFFFF3B0);
        for (int i = 0; i < 9; i++) {
            int s = 8 + (int) (hash(i) * 14);
            int x = (int) ((hash(i + 5) * (W + 120) + sec * (6 + hash(i + 8) * 10)) % (W + 120)) - 60;
            int y = (int) (H * (0.15 + hash(i + 12) * 0.6));
            cloud(ctx, x, y, s, 0xEEFFFFFF);
        }
    }

    private void bgFalling(DrawContext ctx, double sec, int top, int bottom, int[] cols) {
        fg(ctx, 0, 0, W, H, top, bottom);
        for (int i = 0; i < 55; i++) {
            int x = (int) (hash(i) * W + Math.sin(sec * 1.1 + i) * 16);
            int y = (int) ((hash(i + 30) * H + sec * (12 + hash(i + 2) * 16)) % H);
            boolean f = Math.sin(sec * 3 + i) > 0;
            int c = cols[i % cols.length];
            fa(ctx, x, y, x + (f ? 4 : 3), y + (f ? 3 : 4), c);
            fa(ctx, x + 1, y + 1, x + 2, y + 2, ca(120, 0xFFFFFF));
        }
    }

    private void bgUnderwater(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF1C7ED6, 0xFF061A3A);
        for (int i = 0; i < 6; i++) {
            int x = (int) (W * (i + 0.5) / 6 + Math.sin(sec * 0.5 + i) * 20);
            fg(ctx, x - 8, 0, x + 8, H, 0x30FFFFFF, 0x00FFFFFF);
        }
        for (int i = 0; i < 40; i++) {
            int x = (int) (hash(i) * W + Math.sin(sec * 2 + i) * 4);
            int y = H - (int) ((hash(i + 9) * H + sec * (18 + hash(i + 4) * 20)) % H);
            int r = 1 + (int) (hash(i + 3) * 3);
            disc(ctx, x, y, r, 0x88DFF6FF);
        }
        fa(ctx, 0, H - 10, W, H, 0xFFC2A25E);
    }

    private void bgSynthwave(DrawContext ctx, double sec) {
        int hz = (int) (H * 0.55);
        fg(ctx, 0, 0, W, hz, 0xFF1A0533, 0xFFB0245E);
        int sr = Math.max(12, H / 5), scx = W / 2, scy = hz - sr / 3;
        disc(ctx, scx, scy, sr, 0xFFFFB347);
        for (int k = 0; k < 5; k++) fa(ctx, scx - sr, scy + k * sr / 5, scx + sr + 1, scy + k * sr / 5 + Math.max(1, k), 0xFF8A1A52);
        fa(ctx, 0, hz, W, H, 0xFF12031F);
        double off = (sec * 0.6) % 1.0;
        for (int k = 0; k < 12; k++) {
            double z = (k + off) / 12.0;
            int y = hz + (int) ((H - hz) * z * z);
            fa(ctx, 0, y, W, y + 1, 0xFFFF2FB9);
        }
        for (int k = -12; k <= 12; k++) {
            int xb = W / 2 + k * W / 10;
            for (int y = hz; y < H; y += 2) {
                double f = (y - hz) / (double) (H - hz);
                int x = (int) (W / 2 + (xb - W / 2) * f);
                fa(ctx, x, y, x + 1, y + 2, 0xFFFF2FB9);
            }
        }
    }

    private void bgEnder(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF12051E, 0xFF050208);
        for (int i = 0; i < 110; i++) {
            int x = (int) (hash(i) * W + Math.sin(sec * 1.5 + i) * 6);
            int y = H - (int) ((hash(i + 9) * H + sec * (10 + hash(i + 4) * 18)) % H);
            int c = i % 3 == 0 ? 0xFFE15BFF : i % 3 == 1 ? 0xFF9B3DFF : 0xFF5A1FA8;
            fa(ctx, x, y, x + 2, y + 2, ca(120 + (int) (100 * Math.sin(sec * 4 + i)), c));
        }
    }

    private void bgPortal(DrawContext ctx, double sec) {
        int cs = Math.max(8, W / 50);
        for (int y = 0; y < H; y += cs) for (int x = 0; x < W; x += cs) {
            double v = Math.sin(x * 0.03 + sec * 1.3) + Math.sin(y * 0.04 - sec * 1.1) + Math.sin((x + y) * 0.02 + sec);
            float b = (float) (0.35 + 0.2 * v / 3);
            fa(ctx, x, y, x + cs, y + cs, hsv(0.78f + (float) v * 0.02f, 0.85f, Math.max(0.1f, Math.min(1f, b + 0.3f))));
        }
        fa(ctx, 0, 0, W, H, 0x33000000);
    }

    private void bgEndVoid(DrawContext ctx, double sec) {
        fa(ctx, 0, 0, W, H, 0xFF030308);
        stars(ctx, sec, 90, 1f);
        int cx = W / 2, cy = (int) (H * 0.45);
        for (int b = 0; b < 8; b++) {
            double a = b * Math.PI / 4 + sec * 0.15;
            for (int k = 0; k < 60; k++) {
                int x = cx + (int) (Math.cos(a) * k * 4), y = cy + (int) (Math.sin(a) * k * 4);
                fa(ctx, x, y, x + 2, y + 2, ca(80 - k, 0xC77DFF));
            }
        }
        fa(ctx, cx - W / 5, H - 18, cx + W / 5, H, 0xFFDAD69C);
        fa(ctx, cx - W / 7, H - 24, cx + W / 7, H - 18, 0xFFCFCB8E);
    }

    private void bgRainbow(DrawContext ctx, double sec) {
        int bh = Math.max(4, H / 40);
        for (int y = 0; y < H; y += bh) fa(ctx, 0, y, W, y + bh, hsv((float) ((y / (double) H + sec * 0.08) % 1.0), 0.55f, 0.9f));
        fa(ctx, 0, 0, W, H, 0x44000000);
    }

    private void bgEqualizer(DrawContext ctx, double sec, int acc) {
        fg(ctx, 0, 0, W, H, 0xFF0E0A1C, 0xFF05040A);
        int bw = Math.max(6, W / 48);
        for (int x = 0, k = 0; x < W; x += bw, k++) {
            double v = Math.abs(Math.sin(sec * 3.1 + k * 0.5) * 0.6 + Math.sin(sec * 1.7 + k * 0.23) * 0.4);
            int h = (int) (H * 0.7 * v) + 4;
            fg(ctx, x + 1, H - h, x + bw - 1, H, (acc & 0xFFFFFF) | 0xFF000000, 0xFF2A1A55);
        }
    }

    private void bgDna(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF061826, 0xFF020810);
        int amp = H / 4;
        for (int x = 0; x < W; x += 3) {
            double a = x * 0.04 + sec * 1.5;
            int y1 = H / 2 + (int) (Math.sin(a) * amp), y2 = H / 2 - (int) (Math.sin(a) * amp);
            boolean front = Math.cos(a) > 0;
            fa(ctx, x, y1, x + 3, y1 + 3, front ? 0xFF3DD5FF : 0x883DD5FF);
            fa(ctx, x, y2, x + 3, y2 + 3, front ? 0x88FF5C8A : 0xFFFF5C8A);
            if (x % 15 == 0) fa(ctx, x + 1, Math.min(y1, y2), x + 2, Math.max(y1, y2), 0x55FFFFFF);
        }
    }

    private void bgFog(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF5A6270, 0xFF1E232B);
        for (int l = 0; l < 7; l++) {
            int y = (int) (H * (0.15 + l * 0.12)), h = Math.max(12, H / 8);
            int x = (int) ((sec * (8 + l * 3) + l * 97) % (W * 2)) - W;
            fg(ctx, x, y, x + W * 2, y + h, 0x00FFFFFF, 0x28FFFFFF);
            fg(ctx, x, y + h, x + W * 2, y + h * 2, 0x28FFFFFF, 0x00FFFFFF);
        }
    }

    private void bgFireworks(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF050718, 0xFF141A3A);
        stars(ctx, sec, 40, 0.8f);
        for (int f = 0; f < 5; f++) {
            double cyc = 2.6, t = (sec + f * 0.53) % cyc;
            int seed = (int) ((sec + f * 0.53) / cyc) * 7 + f;
            int cx = (int) (W * (0.15 + hash(seed) * 0.7)), cy = (int) (H * (0.2 + hash(seed + 1) * 0.35));
            int c = hsv(hash(seed + 2), 0.7f, 1f);
            if (t < 0.6) {   // rocket going up
                int y = H - (int) ((H - cy) * (t / 0.6));
                fa(ctx, cx, y, cx + 1, y + 4, 0xFFFFE6A8);
            } else {
                double p = (t - 0.6) / (cyc - 0.6);
                int a = (int) (255 * (1 - p));
                for (int k = 0; k < 24; k++) {
                    double ang = k * Math.PI * 2 / 24;
                    double r = p * Math.min(W, H) * 0.22;
                    int x = cx + (int) (Math.cos(ang) * r), y = cy + (int) (Math.sin(ang) * r + p * p * 20);
                    fa(ctx, x, y, x + 2, y + 2, ca(a, c));
                }
            }
        }
    }

    private void drawXmasNight(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF0B1238, 0xFF1D2C5E);
        for (int i = 0; i < 36; i++) {
            int x = (int) (hash(i + 200) * W), y = (int) (hash(i + 300) * H * 0.7f);
            int a = 0x55 + (int) (0x44 * Math.sin(sec * 1.4 + i));
            fa(ctx, x, y, x + 1, y + 1, (a << 24) | 0xFFFFFF);
        }
        snowFall(ctx, sec, 70, 0xCCFFFFFF);
        int base = H - 6;
        fa(ctx, 0, base - 2, W, H, 0xFF18254E);
        litTree(ctx, sec, (int) (W * 0.2f), base, (int) (H * 0.34f), 0xFF0F3A2A, 11);
        litTree(ctx, sec, (int) (W * 0.62f), base, (int) (H * 0.3f), 0xFF0F3A2A, 23);
        for (int i = 0; i < 4; i++) {
            int x = (int) (W * (0.05f + hash(i + 60) * 0.12f)), y = base - 4 - (int) (hash(i + 70) * 14);
            fa(ctx, x, y, x + 2, y + 2, 0xFFFFC857);
        }
        int gs = Math.max(8, H / 10);
        fa(ctx, W - gs - 8, base - gs, W - 8, base, 0xFF2EBE55);
        fa(ctx, W - gs / 2 - 8 - 1, base - gs, W - gs / 2 - 8 + 1, base, 0xFFFFE08A);
    }




    private void drawAurora(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF040816, 0xFF0A1C2E);
        for (int i = 0; i < 40; i++) {
            int x = (int) (hash(i) * W), y = (int) (hash(i + 77) * H * 0.6f);
            fa(ctx, x, y, x + 1, y + 1, 0x88FFFFFF);
        }
        for (int i = 0; i < 3; i++) {
            for (int x = 0; x < W; x += 4) {
                double wave = Math.sin(x / 60.0 + sec * 0.7 + i * 2.0) * 22 + Math.sin(x / 23.0 - sec * 1.3 + i) * 8;
                int y = (int) (H * (0.18 + 0.13 * i) + wave);
                int len = (int) (H * 0.30 + 16 * Math.sin(x / 40.0 + sec + i));
                double hue = 0.36 + 0.14 * i + 0.05 * Math.sin(sec * 0.5 + x / 200.0);
                fg(ctx, x, y, x + 4, y + len, hsv(hue, 0.75, 1.0, 0x55), hsv(hue, 0.75, 1.0, 0x00));
            }
        }
    }

    private void drawStarfield(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF02030A, 0xFF0A1030);
        for (int i = 0; i < 130; i++) {
            double speed = 4 + hash(i * 3 + 2) * 16;
            int x = (int) (((hash(i * 3) * W - sec * speed) % W + W) % W);
            int y = (int) (hash(i * 3 + 1) * H);
            int sz = hash(i * 5 + 7) > 0.85f ? 2 : 1;
            int a = (int) (120 + 135 * (0.5 + 0.5 * Math.sin(sec * 2 + i)));
            fa(ctx, x, y, x + sz, y + sz, (a << 24) | 0xFFFFFF);
        }
    }

    private void drawMatrix(DrawContext ctx, double sec) {
        fa(ctx, 0, 0, W, H, 0xFF020A04);
        int cols = W / 8;
        for (int c = 0; c < cols; c++) {
            double speed = 40 + hash(c) * 70;
            double head = (sec * speed + hash(c + 991) * (H + 160)) % (H + 160) - 40;
            for (int k = 0; k < 12; k++) {
                int y = (int) (head - k * 8);
                if (y < -8 || y > H) continue;
                int a = (int) (230 * (1 - k / 12.0));
                int col = k == 0 ? 0xCCFFCC : 0x2BFF5A;
                fa(ctx, c * 8, y, c * 8 + 5, y + 6, (a << 24) | col);
            }
        }
    }

    private void drawEmbers(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF1A0505, 0xFF541408);
        for (int i = 0; i < 90; i++) {
            double speed = 12 + hash(i * 3) * 34;
            double p = (sec * speed + hash(i * 3 + 1) * H) % H;
            int y = (int) (H - p);
            int x = (int) (hash(i * 3 + 2) * W + Math.sin(sec * 1.2 + i) * 10);
            int sz = 1 + (int) (hash(i + 500) * 3);
            int a = (int) (220 * (1 - p / H));
            int col = hash(i + 900) > 0.5f ? 0xFF8A1E : 0xFFC84A;
            fa(ctx, x, y, x + sz, y + sz, (a << 24) | col);
        }
    }

    private void drawOcean(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF03203A, 0xFF0A5C8A);
        int[] cols = {0x4430A0D8, 0x5520709E, 0x66103C66};
        for (int l = 0; l < 3; l++) {
            for (int x = 0; x < W; x += 3) {
                int y = (int) (H * (0.55 + 0.12 * l) + Math.sin(x / 38.0 + sec * (0.8 + 0.3 * l) + l * 1.7) * 7
                        + Math.sin(x / 17.0 - sec * 1.1) * 3);
                fa(ctx, x, y, x + 3, H, cols[l]);
            }
        }
    }

    private void drawGrid(DrawContext ctx, double sec, int acc) {
        fg(ctx, 0, 0, W, H, 0xFF0A0420, 0xFF2A0A4A);
        int hz = (int) (H * 0.55);
        int rad = (int) (H * 0.16);
        for (int dy = 0; dy < rad; dy++) {
            int dx = (int) Math.sqrt(rad * rad - dy * dy);
            fa(ctx, W / 2 - dx, hz - dy - 1, W / 2 + dx, hz - dy, hsv(0.95 - 0.12 * dy / (double) rad, 0.8, 1.0, 0xFF));
        }
        fa(ctx, 0, hz, W, H, 0xFF0A0418);
        int gc = (acc & 0xFFFFFF) | 0xAA000000;
        double phase = (sec * 0.35) % 1.0;
        for (int r2 = 0; r2 < 12; r2++) {
            double f = (r2 + phase) / 12.0;
            int y = (int) (hz + (H - hz) * f * f);
            fa(ctx, 0, y, W, y + 1, gc);
        }
        for (int k = -8; k <= 8; k++) {
            for (int y = hz; y < H; y += 6) {
                int x = (int) (W / 2.0 + k * (y - hz) * W / (double) (H - hz) / 9.0);
                fa(ctx, x, y, x + 1, y + 6, gc);
            }
        }
    }

    private void drawBubbles(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF04263B, 0xFF0C6B8F);
        for (int i = 0; i < 40; i++) {
            int rad = 2 + (int) (hash(i) * 6);
            double speed = 14 + hash(i + 50) * 30;
            double p = (sec * speed + hash(i + 100) * H) % (H + 20);
            int y = (int) (H + 10 - p);
            int x = (int) (hash(i + 200) * W + Math.sin(sec + i) * 8);
            disc(ctx, x, y, rad, 0x33FFFFFF);
            fa(ctx, x - rad / 2, y - rad / 2, x - rad / 2 + 1, y - rad / 2 + 1, 0x99FFFFFF);
        }
    }

    private void drawFireflies(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF04100A, 0xFF0C2A18);
        for (int i = 0; i < 45; i++) {
            int x = (int) (hash(i) * W + Math.sin(sec * 0.6 + i) * 20);
            int y = (int) (hash(i + 90) * H + Math.cos(sec * 0.5 + i * 1.7) * 15);
            double pulse = 0.5 + 0.5 * Math.sin(sec * 1.5 + i * 1.9);
            int a = (int) (255 * pulse);
            fa(ctx, x - 2, y - 2, x + 3, y + 3, ((a / 6) << 24) | 0xFFF59E);
            fa(ctx, x - 1, y - 1, x + 2, y + 2, ((a / 3) << 24) | 0xFFF59E);
            fa(ctx, x, y, x + 1, y + 1, (a << 24) | 0xFFFFD0);
        }
    }

    private void drawRain(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF0B0F1A, 0xFF1A2434);
        for (int i = 0; i < 140; i++) {
            double speed = 260 + hash(i) * 220;
            int y = (int) ((sec * speed + hash(i + 300) * H) % (H + 24)) - 12;
            int x = (int) (hash(i + 700) * W);
            fa(ctx, x, y, x + 1, y + 9, 0x66AFC8E8);
        }
        double fl = Math.sin(sec * 1.3) * Math.sin(sec * 7.1) - 0.85;
        if (fl > 0) fa(ctx, 0, 0, W, H, (((int) Math.min(0x50, fl * 600)) << 24) | 0xFFFFFF);
    }

    private void drawPlasma(DrawContext ctx, double sec) {
        for (int x = 0; x < W; x += 16) {
            for (int y = 0; y < H; y += 16) {
                double v = Math.sin(x / 50.0 + sec) + Math.sin(y / 40.0 - sec * 0.8) + Math.sin((x + y) / 70.0 + sec * 0.5);
                fa(ctx, x, y, x + 16, y + 16, hsv(0.72 + v * 0.07, 0.8, 0.28 + 0.1 * (v + 3) / 6.0, 0xFF));
            }
        }
    }

    private void drawWarp(DrawContext ctx, double sec) {
        fa(ctx, 0, 0, W, H, 0xFF02030A);
        double cx = W / 2.0, cy = H / 2.0, maxR = Math.hypot(cx, cy);
        for (int i = 0; i < 160; i++) {
            double ang = hash(i) * Math.PI * 2;
            double p = (sec * 0.45 + hash(i + 400)) % 1.0;
            double rad = p * p * maxR;
            int x = (int) (cx + Math.cos(ang) * rad);
            int y = (int) (cy + Math.sin(ang) * rad);
            int sz = p > 0.7 ? 2 : 1;
            int a = (int) (60 + 195 * p);
            fa(ctx, x, y, x + sz, y + sz, (a << 24) | 0xCFE0FF);
            double rad2 = Math.max(0, p - 0.04);
            rad2 = rad2 * rad2 * maxR;
            int xm = (int) (cx + Math.cos(ang) * (rad + rad2) / 2);
            int ym = (int) (cy + Math.sin(ang) * (rad + rad2) / 2);
            fa(ctx, xm, ym, xm + 1, ym + 1, ((a / 2) << 24) | 0xCFE0FF);
        }
    }

    private void drawSnowfall(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF1B2A44, 0xFF8FA6C8);
        for (int i = 0; i < 150; i++) {
            int sz = 1 + (int) (hash(i) * 3);
            double speed = 15 + sz * 14;
            int y = (int) ((sec * speed + hash(i + 60) * H) % H);
            int x = (int) (hash(i + 120) * W + Math.sin(sec * 0.8 + i) * 10);
            fa(ctx, x, y, x + sz, y + sz, 0xCCFFFFFF);
        }
    }

    private void drawDisco(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, hsv(sec * 0.05, 0.7, 0.30, 0xFF), hsv(sec * 0.05 + 0.35, 0.7, 0.18, 0xFF));
        for (int i = 0; i < 5; i++) {
            int x = (int) (W / 2.0 + Math.sin(sec * 0.8 + i * 1.3) * W * 0.4);
            double hue = sec * 0.1 + i * 0.2;
            fg(ctx, x - 10, 0, x + 10, H, hsv(hue, 0.6, 1.0, 0x55), hsv(hue, 0.6, 1.0, 0x00));
        }
    }

    private void drawRings(DrawContext ctx, double sec, int acc) {
        fg(ctx, 0, 0, W, H, 0xFF08060F, 0xFF120A24);
        double cx = W / 2.0, cy = H / 2.0, maxR = Math.max(W, H) * 0.65;
        for (int i = 0; i < 5; i++) {
            double p = (sec * 0.25 + i / 5.0) % 1.0;
            double rad = p * maxR;
            int a = (int) (180 * (1 - p));
            for (int k = 0; k < 140; k++) {
                double ang = k * Math.PI * 2 / 140;
                int x = (int) (cx + Math.cos(ang) * rad);
                int y = (int) (cy + Math.sin(ang) * rad);
                fa(ctx, x, y, x + 2, y + 2, (a << 24) | (acc & 0xFFFFFF));
            }
        }
    }

    private void drawMeteors(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF03050E, 0xFF0B1230);
        for (int i = 0; i < 70; i++) {
            int x = (int) (hash(i) * W), y = (int) (hash(i + 140) * H);
            int a = (int) (60 + 120 * (0.5 + 0.5 * Math.sin(sec * 1.7 + i)));
            fa(ctx, x, y, x + 1, y + 1, (a << 24) | 0xFFFFFF);
        }
        for (int i = 0; i < 6; i++) {
            double period = 3.0 + hash(i) * 2.5;
            double p = ((sec + hash(i + 20) * period) % period) / period;
            if (p > 0.5) continue;
            double q = p / 0.5;
            double hx = hash(i + 30) * W * 0.9 + q * W * 0.35;
            double hy = hash(i + 40) * H * 0.4 + q * H * 0.45;
            for (int k = 0; k < 16; k++) {
                int x = (int) (hx - k * 3);
                int y = (int) (hy - k * 2.2);
                int a = (int) (230 * (1 - k / 16.0) * (1 - q * 0.5));
                fa(ctx, x, y, x + 2, y + 2, (a << 24) | 0xD8E8FF);
            }
        }
    }

    private void drawSunset(DrawContext ctx, double sec) {
        fg(ctx, 0, 0, W, H, 0xFF241044, 0xFFFF8A4D);
        int hz = (int) (H * 0.68);
        int rad = Math.max(16, (int) (H * 0.13));
        int sy = hz - (int) (Math.sin(sec * 0.25) * 6) - rad / 3;
        disc(ctx, W / 2, sy, rad, 0xFFFFD27A);
        for (int i = 0; i < 6; i++) {
            double speed = 4 + hash(i) * 8;
            int cx = (int) (((hash(i + 10) * W + sec * speed) % (W + 120)) - 60);
            int cy = (int) (H * (0.12 + 0.4 * hash(i + 20)));
            fa(ctx, cx, cy, cx + 60, cy + 6, 0x55FFC9A0);
            fa(ctx, cx + 10, cy - 5, cx + 44, cy, 0x55FFC9A0);
            fa(ctx, cx + 20, cy + 6, cx + 54, cy + 10, 0x33FFC9A0);
        }
        fa(ctx, 0, hz, W, H, 0xFF1A0A2A);
        for (int k = 0; k < 6; k++) {
            fa(ctx, W / 2 - rad + k * 4, hz + 4 + k * 6, W / 2 + rad - k * 4, hz + 6 + k * 6, 0x66FFB46A);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int acc = accent();
        long t = System.currentTimeMillis();
        if (page == UPDATES) {
            int us = Core.num("updState");
            if (us != updShown) clearAndInit();
        }

        rawMx = mouseX;
        rawMy = mouseY;
        boolean mdown = false;
        try { mdown = org.lwjgl.glfw.GLFW.glfwGetMouseButton(MinecraftClient.getInstance().getWindow().getHandle(), 0) == 1; } catch (Throwable ignored) {}
        if (listenKey) {
            try {
                long wh = MinecraftClient.getInstance().getWindow().getHandle();
                for (int k = 32; k <= 348; k++) {
                    if (org.lwjgl.glfw.GLFW.glfwGetKey(wh, k) == 1) {
                        listenKey = false;
                        if (k != 256) XLetxzXStylesMenu.rebind(k);
                        clearAndInit();
                        break;
                    }
                }
            } catch (Throwable ignored) { listenKey = false; }
        }
        designClick = mdown && !mPrev;
        designDown = mdown;
        mPrev = mdown;
        final float op = Core.num("menuAlpha") / 255f;
        opNow = op;
        final boolean airy = op < 0.97f;
        // "No background": nothing behind the menu, you see the game
        final boolean noBg = !hasBgImage() && bgMode() == NO_BG;
        if (!noBg) ctx.fill(0, 0, this.width, this.height, airy ? ((int) (0x99 * op) << 24) : 0x99000000);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) OX, (float) OY);
        mouseX -= OX;
        mouseY -= OY;
        if (!noBg) ctx.fill(-3, -3, W + 3, H + 3, airy ? 0x22000000 : 0x55000000);
        // the chosen background (also on the Extras page); the opacity slider makes EVERY background and picture
        // more see-through
        bgA = op < 0.97f ? Math.max(0.08f, op) : 1f;
        drawBackground(ctx, t, acc);
        // soft vignette
        if (!noBg) {
            fg(ctx, 0, 0, W, 60, 0x66000000, 0x00000000);
            fg(ctx, 0, H - 70, W, H, 0x00000000, 0x77000000);
        }

        // snow (classic backgrounds only)
        if (!hasBgImage() && bgMode() <= 3) {
            for (int i = 0; i < 70; i++) {
                int x = (int) ((((i * 61) % 100) / 100f) * W + Math.sin(t / 900.0 + i) * 6);
                int y = (int) (((t / (20 + (i % 5) * 8)) + i * 53L) % Math.max(1, H));
                fa(ctx, x, y, x + 2, y + 2, 0xAAFFFFFF);
            }
        }
        bgA = 1f;

        // header: calm bar, thin accent line
        ctx.fill(0, 0, W, 28, ao(0xE60B0B14));
        ctx.fill(0, 28, W, 29, (acc & 0x00FFFFFF) | 0xAA000000);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, 6, 4, 0f, 0f, 20, 20, 256, 256, 256, 256);
        ctx.drawText(textRenderer, lit("XLetxzX Styles"), 32, 6, 0xFFFFFFFF, false);
        // owner only: how many play with the mod right now (instead of the Minecraft version)
        String sub = "v" + VERSION + "  ·  1.21.11";
        boolean owner = Core.bool("isOwner");
        int onl = owner ? Core.num("onlineCount") : -1;
        if (owner) sub = "v" + VERSION + "  ·  " + (onl < 0 ? "... online" : onl + " online");
        ctx.drawText(textRenderer, lit(sub), 32, 17, owner ? 0xFF3DDC84 : 0xFF7C7F9A, false);
        // owner: click "N online" to see who is playing right now
        if (owner) {
            boolean hovH = mouseX >= 30 && mouseX < 34 + tw(sub) && mouseY >= 14 && mouseY < 28;
            if (hovH || ownerListOpen) ctx.fill(32, 26, 32 + tw(sub), 27, 0xFF3DDC84);
            if (hovH && designClick) { ownerListOpen = !ownerListOpen; ownerClickUsed = true; }
        } else ownerListOpen = false;

        // bottom bar
        ctx.fill(0, H - 24, W, H, ao(0xE60B0B14));
        ctx.fill(0, H - 24, W, H - 23, 0x1FFFFFFF);
        if (page == HOME) {
            int img = (W - 176) / 3;
            int boxH = H - 90;
            MinecraftClient mc = MinecraftClient.getInstance();
            String who = "XLetxzX";
            if (mc.player != null) {
                ctx.getMatrices().popMatrix();
                float emx = rawMx, emy = rawMy;
                int sc = (int) Math.min(boxH * 0.47f, img * 0.9f);
                // show the skin with empty hands: swap the hand slots only for this draw (no equip sound)
                net.minecraft.entity.player.PlayerInventory inv = mc.player.getInventory();
                int sel = inv.getSelectedSlot();
                net.minecraft.item.ItemStack mainHand = inv.getStack(sel), offHand = inv.getStack(40);
                int arrows = 0, stingers = 0;
                try {
                    inv.setStack(sel, net.minecraft.item.ItemStack.EMPTY);
                    inv.setStack(40, net.minecraft.item.ItemStack.EMPTY);
                    Core.call("setMenuPreview", true);   // plain skin: no fire, name tag, arrows ...
                    arrows = mc.player.getStuckArrowCount();
                    stingers = mc.player.getStingerCount();
                    if (arrows != 0) mc.player.setStuckArrowCount(0);
                    if (stingers != 0) mc.player.setStingerCount(0);
                    InventoryScreen.drawEntity(ctx, OX + 20, OY + 40, OX + 20 + img, OY + 40 + boxH,
                            sc, 0.0625f, emx, emy, mc.player);
                } finally {
                    Core.call("setMenuPreview", false);
                    if (arrows != 0) mc.player.setStuckArrowCount(arrows);
                    if (stingers != 0) mc.player.setStingerCount(stingers);
                    inv.setStack(sel, mainHand);
                    inv.setStack(40, offHand);
                }
                ctx.getMatrices().pushMatrix();
                ctx.getMatrices().translate((float) OX, (float) OY);
                who = mc.getSession().getUsername();
            } else {
                int ls = Math.min(img, boxH);
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, 20 + (img - ls) / 2, 40, 0f, 0f, ls, ls, 256, 256, 256, 256);
            }
            ctx.fill(20, 40 + boxH + 6, 20 + img, 40 + boxH + 8, acc);
            drawCentered(ctx, who, 20 + img / 2, 40 + boxH + 14, 0xFFFFFFFF);

            int regionStart = 20 + img + 20;
            int regionEnd = W - 176 - 10;
            int cx = (regionStart + regionEnd) / 2;
            int gy = H < 300 ? 25 : 28;
            int by = Math.max(80, H / 2 - 10 - (H < 300 ? 28 : 0));
            panel(ctx, cx - 115, by - 62, 230, gy * 2 + 22 + 62 + 32, acc);
            drawCentered(ctx, "XLetxzX Styles", cx, by - 50, acc);
            drawCentered(ctx, "v" + VERSION, cx, by - 38, 0xFF8888AA);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime xmas = LocalDateTime.of(now.getYear(), 12, 25, 0, 0);
            if (now.isAfter(xmas)) xmas = xmas.plusYears(1);
            Duration d = Duration.between(now, xmas);
            drawCentered(ctx, "Christmas in " + d.toDays() + "d " + d.toHoursPart() + "h " + d.toMinutesPart() + "m",
                    cx, by - 24, 0xFFFFD27A);
        } else if (page == DESIGN) {
            ctx.drawText(textRenderer, lit("Look"), 90, 40, 0xFFFFFFFF, false);
            designPage(ctx, mouseX, mouseY, designClick, t, acc);
        } else if (page == SETTINGS) {
            ctx.drawText(textRenderer, lit("Settings"), 20, 40, 0xFFFFFFFF, false);
            drawSection(ctx, "GENERAL", 62, 190);
            drawSection(ctx, "LANGUAGES", 226, 190);
        } else if (page == PRESETS) {
            ctx.drawText(textRenderer, lit("Presets"), 90, 40, 0xFFFFFFFF, false);
        } else if (page == CREDITS) {
            ctx.drawText(textRenderer, lit("Credits"), 20, 44, acc, true);
            String[] lines = {
                "XLetxzX Styles - made by XLetxzX",
                "",
                "Thanks for playing!"
            };
            for (int i = 0; i < lines.length; i++) {
                ctx.drawText(textRenderer, lit(lines[i]), 20, 66 + i * 12, 0xFFCCCCCC, false);
            }
        } else if (page == MODLIST) {
            // MODS
            for (int[] h : headers) {
                String label = CAT_NAMES[h[1]];
                ctx.fill(20, h[0] + 3, 24, h[0] + 11, CAT_COLORS[h[1]]);
                ctx.drawText(textRenderer, lit(label), 30, h[0] + 3, 0xFF9999BB, false);
                ctx.fill(30 + tw(label) + 8, h[0] + 7, W - 20, h[0] + 8, 0x22FFFFFF);
            }
            boolean anyCard = false;
            for (Btn bb : btns) if (bb.kind == 7) { anyCard = true; break; }
            if (!anyCard) {
                drawCentered(ctx, "No mods found", W / 2, H / 2, 0xFF888899);
            }
            if (maxScroll > 0) {
                int trackH = listBottom - listTop;
                int barH = Math.max(20, trackH * trackH / (trackH + maxScroll));
                int barY = listTop + (int) ((trackH - barH) * (scroll / (float) maxScroll));
                ctx.fill(W - 10, listTop, W - 8, listBottom, 0x22FFFFFF);
                ctx.fill(W - 10, barY, W - 8, barY + barH, acc);
            }
        } else if (page == UPDATES) {
            updatesPage(ctx, acc);
        } else if (page == CHANGELOG) {
            ctx.drawText(textRenderer, lit("Changelog"), 90, 40, 0xFFFFFFFF, false);
            String[] log = {
                "v" + VERSION + " - XLetxzX Styles",
                "* Version 1.5",
                "+ Cosmetics: big extra pack - 22 hats (jester, samurai, astronaut, knight, UFO, burger, snowman, pumpkin, unicorn, antlers, dino hood ...), 8 face items, 7 above-head items, 6 back items, 4 neck items and 6 more shoulder animals",
                "+ Cosmetics: sections - Capes, Wings, Hats, Face, Above Head, Back, Neck, Shoulders, Auras, Effects, Pets, My Files",
                "+ Cosmetics: own place for Wings with 12 new wings (phoenix, ice, rainbow, golden, raven, crystal, cupid, galaxy, bat, mech, fairy, bee)",
                "+ Extras > Aura: a trail behind you while you walk - 24 looks (colour dust, sparkles, rainbow ring, flames, hearts, notes, snow ...), colours, amount, size, shape",
                "+ Cosmetics: body effects over your skin - Creeper Charge, Wither Shield, Wind, Enchanted Shine (colour, strength, speed)",
                "+ Cosmetics: 20 new hats (sombrero, gift box, cake, chimney, pyramids, wolf head, pirate hat, mushroom ...), a beard and 13 auras around you (rings, orbs, fire, hearts, snow, vortex, rune circle ...)",
                "! Cosmetics: every choice is now a picture tile with a 3D picture of the cosmetic (it turns when you point at it) - names only as a small tooltip",
                "! Cosmetics: shoulder animals now sit on the left / right shoulder and halo, star, cloud ... float above the head (both were stuck in the middle)",
                "+ Armor HUD: warning at the top right when a piece is almost broken (which piece + durability left) with a quiet warning sound",
                "! Pets: animals that walk stay on the ground when you fly up (only flying pets follow you into the air)",
                "+ Glow Items: choose what glows (every item, your list or groups: valuable, PvP, enchanted, rare, ores, food, XP orbs) and how (haze, sparkles, turning ring, light beam, outline)",
                "+ Glow Items: colour per item name (rarity) or per group, pulse speed, size, range and outline through walls",
                "! Chat Hotkeys: while choosing a key, the key is taken for the hotkey (no more typing into the search, Esc only cancels)",
                "+ Cosmetics: 3D hats, glasses, halos, wings, backpacks, scarves and animals on your shoulders - plus a live preview of your player that you can turn",
                "+ Cosmetics: your own pictures for every cosmetic and 3D models from the internet (Blockbench .bbmodel / .json) in the folder \"XLetxzX Cosmetics\"",
                "! Cosmetics: own pictures are shown sharp in the menu and as capes (no more blocky preview)",
                "+ Extras > Cosmetics: 34 capes, your own pictures as capes (folder \"XLetxzX Capes\") and up to 3 pets that follow you - only you can see them",
                "+ Extras > Chat Hotkeys: up to 10 keys that send a message or command (e.g. Z = /rtp) - Mode Send (at once) or Type (chat opens with the text)",
                "! Mod icon: head is 8x8 now (was 9x9) - in name tags, the tab list and server name tags",
                "+ Lyrics: Words per second - Auto (fits the song) or a fixed 1 to 10 words per second",
                "+ Presets: All Presets button - copies your whole setup of the mod (everything except the TXT textures) as one code",
                "! Kill Animation + kill sound only when somebody really dies: no more for normal chat messages with \"by\" / \"von\" / \"gewonnen\", ender pearls, players who just walk away or vanish with hearts left, or when the player is still standing there alive",
                "+ TXT: Fire is now also in Crystal PvP and in the Crystal (Vanilla) kit",
                "! Kill Animation: a totem pop never plays the kill animation any more (also after pop messages in the chat or a pop a bit away from the spot) - the totem pop sound stays",
                "! Durability Guard: choosing items works again; search shows every item",
                "+ Durability Guard: Item in hand - also custom server items (kept with their name); durability of server items is also read from \"Durability: x / y\" in their text",
                "+ Extras > Armor HUD: own page - glint on/off, armor trims on/off, side by side, durability as number / percent / bar / nothing, each piece shown or hidden with its own colour",
                "+ Extras > Glow Items: own page (Armor HUD and Glow Items are no longer in the HUD Modules list)",
                "+ Tweaks: No fire in Ego - no fire on your screen in first person (you still burn)",
                "+ CPvP: new Fire section - No fire, Low fire (with fire drop) and No fire on my body",
                "! New Discord link: discord.gg/kwnCPZ4YKe (menu button, Discord status button and mod info)",
                "+ Extras > Durability Guard: choose items and a lowest durability in % - below it they cannot mine, hit or be used (warning above the hotbar)",
                "+ Extras > Particles: hide particles by group (mace smash, crits, sweep, damage hearts, clouds, explosions, totem ...) or one by one - hidden ones are not made at all",
                "! Mod icon is no longer seen through walls",
                "! More FPS (measured): respawn anchor search only looks at chunk sections that can have one, scoreboard size is worked out once per tick, fewer text copies per tick",
                "! Oak Wood background: always 7 whole planks that fit the menu exactly (the last one is no longer cut off at the bottom)",
                "+ Scoreboard: add more lines - K/D, totem pops, ping, FPS, health, coordinates, players online, clock and the other lines of the server's scoreboard",
                "! FPS like before: \"Lower FPS in the background\" is off by default (it could slow the game while playing) and now asks the window directly; playtime is saved only once a minute",
                "! Scoreboard: Rank, Money, Kills, Deaths and Playtime are taken from each server's own scoreboard; Playtime is otherwise your time on that server (saved), not since the game started",
                "+ Extras > Names: no dark background behind your own name (on), optional for all names",
                "! Scoreboard: the title is now the Server Name and the bottom line the Server Address from your server list (nothing to type any more)",
                "+ Extras > Scoreboard: own scoreboard (your title, server IP, name + ping, rank, money, kills, deaths, playtime) that replaces the scoreboard of every server",
                "+ Extras > Names: see your own name above your head in F5 (Nick still works and is shown instead)",
                "+ Performance > Engine boost: lower FPS in the background, particle limit, no far particles, hide far chests / signs, simple far players, hide far dropped items",
                "! Updates page in colour: coloured buttons, headings, labels and list points",
                "+ Extras > Fullbright: Bright menus - the world behind inventory, chests and other menus is not darkened (darkness slider)",
                "! More FPS, fewer drops (measured): Session HUD and K/D built once per tick instead of twice per frame, faster settings look-ups in the HUD",
                "! Fix: game start crash with Modrinth / plain Fabric (MixinExtras 0.5.4) - Fullbright and hotbar opacity hook in a different way now",
                "- TXT: Fast start removed again - all packs simply stay in the resourcepacks folder",
                "+ TXT: Fast start (off by default) - unused resource packs wait in resourcepacks-parked while Minecraft starts and come back right after the title screen",
                "! Faster game start: the resource pack scan waits until the title screen is there and runs with low priority",
                "! More FPS: items are drawn without extra work when nothing is see-through, HUD texts are built once per tick, settings are saved in the background (no small stutter every 3 seconds)",
                "! Updates page with colours: status colour strips, NEW / FIX / CHANGE labels, numbered steps, green checks",
                "+ Updates: after the download a Close Minecraft button closes the game, so the new version is installed",
                "+ Updates: at every start the mod looks for a new update and shows a message (top right and in the chat) when there is one",
                "! Simply No Shading: no more Sodium warning about the XLetxzX Styles resource pack",
                "! Updates page cleaner: readable status badge, cards only as high as their text",
                "! Updates page redesigned: status card, download progress in MB, release page and mods folder buttons, what's new, how it works, check when the menu opens (off by default)",
                "+ Updates: new icon at the top right - check for a new version and download it with one click; it replaces the old mod when you close Minecraft",
                "! New players: nothing is switched on at the start (no HUD, block highlight, zoom, Discord, pop counter or English)",
                "+ Look: 18 new backgrounds - Stone, Neon, Oak Wood, Ocean, Nether, Ender, Emerald, Gold, Christmas, Winter and 8 strong colours",
                "+ Look: Ice and 6 new Lights backgrounds have rows of blinking Christmas lights and falling snowflakes",
                "! Mod icon: now part of the name tag itself - right in front of the name, same size and height as the letters (NoRisk icon before it)",
                "! Mod icon: new head picture, always exactly as high as the letters on every server, 2 pixels away from the name",
                "! Mod icon: new 6x6 head picture, sits on the line of the letters, 2 pixels away from the name",
                "! Mod icon: new clean 7x7 head, exactly as high as the letters, brighter, 2 pixels away from the name",
                "+ Look: almost all new backgrounds have blinking Christmas lights and falling snowflakes (then only Ice and the 6 Lights backgrounds)",
                "! Kill Animation: only when a player really dies - never for a totem pop (a pop and then a real death still plays)",
                "! Simply No Shading: now no shading anywhere - also players, mobs, items, chests and clouds; new option \"No corner shadows\" (removes the dark corners between blocks)",
                "! Mod icon: bigger head (9x9) - as high as the whole text line and centred on the name, on every server (normal name tags, server name tags, armor stands, tab list)",
                "! Nick: your nick also shows in the tab list, with the mod icon; your own icon is always in the tab list",
                "+ Extras: new page \"Simply No Shading\" - every side of a block is equally bright",
                "+ Extras: new page \"Fullbright\" - everything bright without the Night Vision effect, with a strength slider",
                "+ Look: 23 new fonts - Roboto (Light, Medium, Bold, Black, Condensed, Italic), Droid Sans / Serif (Bold, Italic), Fira Code (Bold), JetBrains Mono (ExtraBold, Light), Inter Tight Light and small versions (Poppins, Roboto, Roboto Bold, Fira Sans, JetBrains Mono)",
                "! Extras: long page names in the side list are written smaller so they fit",
                "! Chat command: only /XLetxzXStyles (the small /xletxzxstyles is gone)",
                "+ Look: 26 new clean animated backgrounds - Midnight Glow, Mesh Gradient, Ocean Glow, Sunrise Glow, Mint Breeze, Silk Waves, Deep Sea Waves, Rose Waves, Floating Dust, Constellation, Northern Lights, Nebula, Light Beams, Glass Grid, Dot Pulse, Ripple, Bokeh Warm, Bokeh Blue, Quiet Snow, Lava Glow, Vapor Sun, Star Drift, Prism, Monochrome, Royal Gold, Cyber Scan",
                "! Kill Animation: the effect (Shockwave ...) stays exactly on the spot where the player died - no more sliding up or to the side when you walk, sprint or get hit",
                "! Pop Counter: the counts only go back to 0 when you reset them (key or new button \"Reset pop counter now\") - not on death, leaving or a new world",
                "+ Kill Animation: Sound range - the kill sound only plays for deaths near you (default 16 blocks)",
                "! Shield Fixes: an opponent who hits and then blocks keeps his shield up (it was wrongly shown down); hits from behind no longer pull the shield down; missed blocks stay up longer, no flicker",
                "! Changelog: the whole list can be scrolled now - every entry since version 1.0 is there",
                "+ Mod icon: new question when the menu opens - \"Show your XLetxzX icon?\" (players who said no before are asked once more)",
                "+ Data protection: note that you only see the icon at players who switched on the online counter",
                "+ New Extras page \"Shield Fixes\": other players' shields are shown up only while they really block - stuck shields go down, missed blocks are shown",
                "! Online counter: reports every 20 seconds - players are shown as offline (no icon) 60 seconds after they stop playing, at once when they leave",
                "! Kill animation (Any death): plays at every death on every server - also when the loser is removed and you are teleported at once, also your own death, up to 64 blocks away",
                "! Settings: also saved when the game is ended hard, so item sizes stay after a restart",
                "! Mod icon: shows again (your own icon in F5 always; server team settings read like Minecraft does)",
                "! Mod icon: hidden while the player is sneaking",
                "! Mod icon: always in front of the whole name tag (before ranks like \"PLAYER\"), never inside the text; with NoRisk it sits where the NoRisk icon is",
                "! Settings always stay as you set them: saved automatically every few seconds and saved safely (a crash can no longer reset them)",
                "! Small handheld items work like before again; item sizes now grow / shrink around the middle of the item, so it does not move",
                "+ Extras > Skys: shows the sky you have on right now",
                "! Totems above the hotbar: also counts server totems (items that save you from death or look like a totem)",
                "! Item sizes: separate for In my hand (first person), Other players and Me in F5 - each only changes its own view",
                "+ Extras > Pop Chams: own page with your skin and the ghost it leaves (moved from CPvP); now exact on every server",
                "! Extras previews: your own skin holding the matching items on every page (View Model, CPvP, Shield, Opacity ...)",
                "+ Extras > Small Handheld Items: own page for small items, small shield, small totem, shield views and item sizes (moved from CPvP)",
                "+ Look: the menu matches your background - buttons, borders and panels take its colours (also own pictures)",
                "+ Look: choose your own button colour (Auto = from the background)",
                "! Extras previews: your own skin - Pop Counter, Nick, Hit Color (real hit colour), arms in View Model / Tweaks",
                "+ Extras > Skys: finds your own sky packs and switches them on (needs Skyboxify, linked on the page)",
                "+ Kill Animation: Totem Pop Sound - choose your own pop sound, the normal one is taken out",
                "! Mod icon + pop counter: also right next to names made of text displays (custom server name tags)",
                "! Mod icon: always right next to the shown name on every server (ranks, clan tags, score below name, server name tags)",
                "! Glow Items: the outline is no longer visible through walls",
                "! Pop counter: exact on every server (uses the server's totem signal, not the sound)",
                "! Pop counter: total totems at the bottom now also counts offhand and the item on your cursor",
                "+ Chat command /XLetxzXStyles opens the XLetxzX Styles menu",
                "! Mod icon: now also shows on big servers (more than 100 players)",
                "! Mod icon and Pop Counter: exactly on the name line when a player sneaks (no longer too high)",
                "! Mod icon and Pop Counter: stay in the right place when a player sneaks",
                "! Mod icon: on the same line as the name, exactly over the NoRisk lightning",
                "! Mod icon: sits right next to the name and covers the NoRisk icon",
                "! Pop Counter: the number is centred directly above the head (no longer off to the right)",
                "! Mod icon: always on your own name (F5), also found on servers with a custom tab list",
                "! Lyrics: \"Lyrics size\" (25 - 500 %) is now right at the top of the lyrics settings",
                "! Pop Counter: the number sits right on the name tag (just behind the name) and has no background",
                "! Kill Animation: stays exactly where it happens (no Minecraft particles floating upwards any more)",
                "! Mod icon above the head: the mod draws it itself left of the name, so it shows with every client (also NoRisk)",
                "+ Look: new background \"No background\" - nothing behind the menu, you see the game",
                "+ Pop Counter: totem with your totem count in the middle above the hotbar (green, orange from 5, red from 2)",
                "+ Extras: the Pop Counter has its own page (under CPvP) with a live preview",
                "! Kill Animation: the mod now draws the effect itself at the spot in the world (exactly like the preview) - it shows no matter what your particle settings or other mods do",
                "- HUD Modules: Spotify HUD and Lyrics are no longer in this list (they have their own page)",
                "- Extras: \"HUD Editor\" and \"Reset HUD\" removed from the bottom of the side list (HUD Editor stays on the HUD Modules page)",
                "- Look: no file name under your own pictures",
                "! Mod icon: now part of the player's name itself, so it also shows with clients that draw their own name tags (NoRisk ...)",
                "+ Owner: click \"N online\" at the top to see who plays with the mod right now; mod icons and the count refresh every 20 seconds",
                "+ XLetxzX Styles icon next to the names of players who use the mod (above the head and in the tab list), on every server",
                "+ Discord status: DOWNLOAD button that leads to the XLetxzX Discord",
                "! Updates install without any window popping up",
                "+ Controls > Key Binds > XLetxzX Styles: new key \"Reset pop counter\" (not bound at first)",
                "! Everything inside the mod is now called XLetxzX Styles (the old inner name \"Visuals\" is gone); your menu settings are kept",
                "! Nothing is reset at game start any more: the zoom key in Controls and your language stay as you set them; settings are saved again when the game closes",
                "! Kill Animation: now visible even with Particles set to Minimal; no false animation when you die or get teleported",
                "! Extras: all pages are in one list under Modules",
                "+ Kill Animation: \"Any death\" (on by default) - plays whenever someone near you dies, no matter who killed them",
                "! Kill Animation: kills with anything count - also without a chat message (a player near you dies or vanishes right after taking damage while you fight)",
                "+ CPvP: Pop Counter - \"-1\", \"-2\" ... above the head for every totem a player pops (orange from 5, red from 10), size and colour",
                "! Kill Animation: every death message \"... by <you>\" counts as your kill - crystal and anchor kills work now too",
                "! Kill Animation: kills with spear (charged), mace, bow ... count too - a chat message like \"You killed X\" with a player near you is enough",
                "! Kill Animation: now also works on duel / PvP servers (player taken away after the last hit, or a kill message in the chat)",
                "+ Kill Animation: bigger preview with your own skin",
                "+ Presets: new look (coloured cards, star = default, chips), \"Use a code\" field to type or paste codes",
                "+ Extras: \"Copy code\" on every page copies just that page's settings as a code (paste it on the Presets page)",
                "+ Extras: new page Kill Animation - 22 animations (Shockwave, Double Shockwave, Spiral, Galaxy, Halo, Pillar of Light, Sonic Boom ...), your own colours / rainbow, size, amount, 30 sounds with volume and pitch, live preview",
                "+ Extras: every page (except HUD Modules) now shows a live picture of how it looks",
                "! Lyrics: follow the real camera (smooth, no jumping, correct in F5); colours are at the top with one-click colour dots",
                "! Lyrics: now hang in the Minecraft world beside you (not in your face) and can be seen through walls; distance, side and height can be set",
                "! Lyrics: songs with Russian / other letters show up even with a font that has no such letters (Minecraft font is used then)",
                "+ Extras: new page \"Spotify HUD + Lyrics\" with all Spotify and lyrics settings (moved out of Features)",
                "+ Look: 37 new backgrounds - 10 Christmas ones (Santa's Sleigh, Snowy Village, Christmas Lights, Snow Globe, Fireplace, Christmas Tree ...), 20 more animated ones and 7 calm ones",
                "! Look: your background now also shows on the Extras page; Window opacity makes every background and every own picture see-through",
                "! Extras: the side list stopped after CPvP - fixed (View Model, Block Highlight and the rest are back)",
                "+ Lyrics: next to the crosshair (left and right in turn), right on time, word by word; font, size, bold / italic, ALL CAPS, outline, box, next line, animations, colours, timing",
                "+ Extras: new page View Model - move, turn and size each hand in first person",
                "+ Look: MY IMAGES - your own pictures as background (Add picture, drag into the window, Open folder)",
                "! Hide armor now also works in the skin preview of the menu",
                "+ TXT: new category Glints (Item, Armor and Entity glint); old glint file names are found too; skin preview with enchanted netherite armour",
                "! Armor HUD shows your armour without glint",
                "! CPS: every click is counted, also very fast clicking",
                "+ HUD Modules: CPU and GPU",
                "! Combo goes back to 0 after 3 seconds without a hit",
                "+ TXT: Kits (Crystal, Sword, Axe, UHC, Pot, NethOP, SMP, Diamond SMP, Mace, Spear, Cart); TxT is now called TXT",
                "+ CPvP: Shield look for your hand, other players and yourself in F5; quick item sizes for your hand",
                "! TXT: blocks show the texture of every pack again (they showed the vanilla item)",
                "! FPS boost and Max FPS no longer change your settings or your Extras by themselves",
                "+ Settings: menu width; Tutorial (Tuto) is longer and starts at the first open",
                "! Opacity Editor: item opacity in your hand reworked (marker carried in the item tint data); name shown as \"Opacity Editor\" everywhere",
                "! CPvP: Small shield now scales the shield model itself, so the shield in your hand gets smaller too",
                "! Opacity Editor: shield (special-model items) now supports opacity too",
                "+ License: the mod and its code may not be copied, sold or given away (All Rights Reserved)",
                "! Opacity Editor: held-item opacity reworked again - works through the item's own tint data, independent of Sodium",
                "- Pixel editor removed completely",
                "+ TXT > HUD & screen: new Buttons tile (menu button textures)",
                "! CPvP: Small shield now shrinks the shield in your hand directly (first and third person), no resource reload needed",
                "! Opacity Editor: item opacity hook now runs before Sodium's item renderer (third attempt)",
                "+ Opacity Editor: \"No fire on my body\" hides flames on your own player; TXT: new category Blocks (grass, bedrock, stone, blackstone, deepslate ...) and more HUD & screen buttons (air bubbles, jump bar, effects, boss bar, crafting, furnace, anvil, enchanting)",
                "! Opacity Editor: held-item opacity now draws the item itself with reduced alpha (second attempt)",
                "! Spotify HUD: removed the \"Spotify\" text at the bottom",
                "! Opacity Editor: tab renamed; item preview fades with the slider; duplicate options removed from Tweaks (Totem pop size lives in CPvP, pumpkin overlay = Opacity Editor at 0 %)",
                "+ CPvP & Opacity Editor: new clean layout with page header and a description under every option",
                "+ Opacity Editor (Extras): clean rows with item picture; add any item (totem, shield ...) and set its opacity in your hand (new, untested); slider labels no longer sit inside icons",
                "+ CPvP: Small totem (size of the totem in your hand, adjustable); Discord button icon redrawn sharper",
                "! TXT: HUD & screen tiles (hearts, hunger, hotbar, crosshair ...) now show their own pack texture",
                "+ Spotify HUD: new look with cover tile, progress knob, time left and an equalizer",
                "+ Extras > Opacity: sliders to make fire, underwater view, pumpkin overlay and the hotbar see-through",
                "+ Discord button: now with the real icon, centred and sharp",
                "+ Backgrounds keep working when the menu is see-through (they just fade with the opacity slider)",
                "+ Look: background previews fixed; lower Window opacity makes the whole menu (buttons, tiles, panels) see-through",
                "! Lyrics now float in the world around you (not fixed on the screen) and drift; old lyrics box removed",
                "+ Lyrics at crosshair: the current line shows right below where you look and changes with the song",
                "+ Lyrics window: lyrics float in their own window above all apps, drag it anywhere (Extras > Spotify)",
                "! Fixed crash when holding items (third person item size)",
                "+ CPvP: Item sizes - pick items and set the size of each one in your hand",
                "   (also in third person and on other players)",
                "+ Look page: font cards (13 fonts), text colour, backgrounds with",
                "   live previews, a Christmas Night backdrop, window size",
                "   and opacity; the window is wider",
                "+ Settings: Menu key button - press any key to change it",
                "+ Presets (top right): save your setup under a name with a",
                "   color, share codes, import, apply at game start",
                "+ Fix: every pack in the picker now shows its own texture",
                "+ Previews are sharp again (no blur)",
                "+ Crystal previews are drawn as a crystal, not as the raw skin",
                "+ Russian language",
                "+ Home: your skin fills the left side; Keybinds and",
                "   Customize the look buttons removed",
                "+ TXT: pick a pack and stay in the picker; your skin",
                "   holds the item; smooth previews; shield and elytra",
                "   shown as items; each tile shows the pack's texture",
                "+ CPvP: small shield, totem pop size, small hand items,",
                "   no explosions / crystal / totem / break effects",
                "+ Glow Items: soft glow + small cloud for dropped items",
                "+ Colour picker everywhere (square, hue bar, palette)",
                "+ Potion effects HUD is hidden when you have none",
                "+ One resource pack \"XLetxzX Styles\" with the mod icon",
                "+ HUD modules can be moved while chat is open",
                "+ Shield Status, Item Physics, Motion Blur, Saturation",
                "+ Spear PvP category, Keystrokes styles and extra keys",
                "+ Home with skin preview, looks, themes, 30 backgrounds",
                "+ TXT: pick the texture of every PvP item, pixel editor",
                "+ EXTRAS: HUD modules, Spotify HUD + lyrics, Zoom,",
                "   Kill animation, Tweaks, FPS boost, Discord status",
                "+ Import mods by drag and drop"
            };
            // every entry stays: the list scrolls (mouse wheel) and long lines wrap
            int top = 62, bottom = H - 26, wrapW = W - 50;
            int yy = top - logScroll;
            for (String entry : log) {
                boolean ver = entry.startsWith("v");
                for (net.minecraft.text.OrderedText line : textRenderer.wrapLines(lit(entry), wrapW)) {
                    if (yy >= top - 2 && yy + 9 <= bottom) ctx.drawText(textRenderer, line, 20, yy, ver ? acc : 0xFFCCCCCC, ver);
                    yy += 11;
                }
                yy += 1;
            }
            logMax = Math.max(0, yy + logScroll - bottom);
            logScroll = Math.max(0, Math.min(logMax, logScroll));
            if (logMax > 0) {
                int trackH = bottom - top, barH = Math.max(14, trackH * trackH / (trackH + logMax));
                int barY = top + (int) ((trackH - barH) * (logScroll / (float) logMax));
                ctx.fill(W - 10, top, W - 8, bottom, 0x22FFFFFF);
                ctx.fill(W - 10, barY, W - 8, barY + barH, acc);
            }
        }

        for (Btn b : new ArrayList<>(btns)) drawBtn(ctx, b, mouseX, mouseY);
        if (tourStep >= 0 && page == HOME) drawTour(ctx, mouseX, mouseY, designClick, acc);
        if (iconAsk) drawIconAsk(ctx, mouseX, mouseY, designClick, acc);
        if (ownerListOpen) drawOwnerList(ctx, mouseX, mouseY, designClick && !ownerClickUsed, acc);
        ownerClickUsed = false;
        if (page == PRIVACY) drawPrivacyPage(ctx, acc);
        if (page == SETTINGS) {
            for (int i = 0; i < LANG_CODES.length; i++) drawFlag(ctx, i, 23 + (i % 3) * 57, 247 + (i / 3) * 22);
        }
        ctx.getMatrices().popMatrix();
        if (page == SETTINGS) {
            Core.call("renderPerf", ctx, OX + 210, OY + 40, W - 230, H - 72, (int) rawMx, (int) rawMy, accent());
        }
        if (page == PRESETS) {
            Core.call("renderPresets", ctx, OX + 12, OY + 60, W - 24, H - 88, (int) rawMx, (int) rawMy, acc);
        }
        if (page == EXTRAS) {
            Core.call("renderExtras", ctx, OX + 12, OY + 36, W - 24, H - 64, (int) rawMx, (int) rawMy, acc);
        } else if (page == IMPORT) {
            Core.call("renderTexturePacks", ctx, OX + 12, OY + 36, W - 24, H - 64, (int) rawMx, (int) rawMy, accent(), texQuery);
        } else if (page == PACKS) {
            Core.call("renderPacks", ctx, OX + 12, OY + 36, W - 24, H - 64, (int) rawMx, (int) rawMy, acc, packQuery);
        }
        if (extrasSearch != null) {
            Object q1 = Core.call("extrasQuery");
            String qs = q1 == null ? "" : q1.toString();
            if (!qs.equals(extrasSearch.getText())) extrasSearch.setText(qs);
            extrasSearch.render(ctx, (int) rawMx, (int) rawMy, delta);
        }
        if (extrasCtx != null) {
            int[] cr = (int[]) Core.call("extrasCtx");
            if (cr == null) {
                extrasCtx.setVisible(false);
                if (extrasCtx.isFocused()) extrasCtx.setFocused(false);
            } else {
                Object idO = Core.call("extrasCtxId"), txO = Core.call("extrasCtxText");
                String id = idO == null ? "" : idO.toString(), tx = txO == null ? "" : txO.toString();
                extrasCtx.setVisible(true);
                extrasCtx.setX(cr[0]);
                extrasCtx.setY(cr[1]);
                extrasCtx.setWidth(cr[2]);
                if (!id.equals(ctxLastId)) {
                    ctxLastId = id;
                    Object hO = Core.call("extrasCtxHint");
                    extrasCtx.setPlaceholder(lit(hO == null ? "" : hO.toString()));
                    extrasCtx.setText(tx);
                } else if (!extrasCtx.isFocused() && !tx.equals(extrasCtx.getText())) {
                    extrasCtx.setText(tx);
                }
                extrasCtx.render(ctx, (int) rawMx, (int) rawMy, delta);
            }
        }
        if (packSearch != null) packSearch.render(ctx, (int) rawMx, (int) rawMy, delta);
        if (searchField != null) searchField.render(ctx, (int) rawMx, (int) rawMy, delta);
        if (linkField != null) linkField.render(ctx, (int) rawMx, (int) rawMy, delta);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) OX, (float) OY);

        if (System.currentTimeMillis() < noteUntil) {
            int nw = tw(note) + 16;
            ctx.fill(W / 2 - nw / 2, H - 46, W / 2 + nw / 2, H - 30, 0xEE0B0B14);
            ctx.fill(W / 2 - nw / 2, H - 46, W / 2 - nw / 2 + 2, H - 30, acc);
            drawCentered(ctx, note, W / 2, H - 42, 0xFFFFD27A);
        }
        // thin, quiet window outline
        int edge = (acc & 0x00FFFFFF) | 0x66000000;
        ctx.fill(0, 0, W, 1, edge);
        ctx.fill(0, H - 1, W, H, edge);
        ctx.fill(0, 0, 1, H, edge);
        ctx.fill(W - 1, 0, W, H, edge);
        ctx.getMatrices().popMatrix();
    }

    /** Chat Hotkeys: while "Press a key..." waits, the key goes there - not into the search field, Esc only cancels. */
    private boolean capturingKey() {
        return page == EXTRAS && Boolean.TRUE.equals(Core.call("extrasKeyCapture"));
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if (capturingKey()) {
            Core.call("extrasCaptureKey", input.key());
            if (extrasSearch != null) extrasSearch.setFocused(false);
            setFocused(null);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharInput input) {
        if (capturingKey()) return true;
        return super.charTyped(input);
    }

    @Override
    public void close() {
        Core.call("menuClosed");
        if (client != null) client.setScreen(parent);
    }
}
