package de.xletxzx.visuals.menu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Look of the XLetxzX Visual´s menu. Saved to config/xletxzx_visuals_menu.json. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = de.xletxzx.visuals.OldName.settings(FabricLoader.getInstance().getConfigDir(), true);
    /** The file of older versions: read once, so nothing is lost. */
    private static final Path OLD_FILE = FabricLoader.getInstance().getConfigDir().resolve("xletxzx_visuals.json");

    public int theme = 0;
    public int background = 0;
    public int bgIndex = 68;         // 68 = no background: see-through, you see the game behind the menu
    public String bgImage = "";      // own background picture (file in "XLetxzX Backgrounds"), "" = none
    public boolean mode3d = true;
    public boolean matchBg = true;   // buttons, borders and panels take the colour of the chosen background
    public int btnColor = 0;         // own button colour (RGB), 0 = automatic
    public int winScale = 100;   // window size in percent
    public boolean fullScreen = true;  // the menu fills the whole screen (off = window in the middle)
    public int lookVer = 0;            // 2 = the new clean look was set once (see newLook)
    public int fsScale = 0;      // full screen: size of everything in percent (50 - 100), 0 = best size by itself
    public boolean autoScale = true; // the menu finds the best size for every screen + GUI scale by itself
    public boolean tourAuto = true;  // show the tour by itself the first time the menu opens, until it was finished or skipped
    public boolean tutoDone = false; // new longer tutorial: shown once again for everyone
    public int defVer = 0;           // OwnerDefaults.DEF_VER = the owner's menu look was taken over

    // ---- Settings > Colours & background. Colours: 0 = automatic, else 0xFFrrggbb
    public int panelCol = 0, lineCol = 0, textCol = 0;        // panels + buttons, outlines, text
    public int nameCol1 = 0, nameCol2 = 0;                    // name on the start page: left and right colour
    public int bgCol1 = 0, bgCol2 = 0;                        // colour over the world: top and bottom
    public int bgDark = 40;      // how strong that colour is (0 = you see the game, 100 = nothing of it)
    public int bgShade = 50;     // soft shade at the top and the bottom edge
    public int bgBlur = 0;       // blur of the game behind the menu (0 - 10)
    public int bgFx = 0;         // 0 nothing, 1 squares, 2 snow, 3 stars, 4 rain
    public int bgFxAmount = 40;
    public int glass = 40;       // how solid the see-through buttons are
    public int lineAlpha = 15;   // how strong the thin outlines are
    public int corner = 6;       // round corners (0 = square)
    public int slide = 5;        // how far texts slide under the mouse (0 = off)

    /** Back to the normal colours / background. */
    public void resetColours() { btnColor = panelCol = lineCol = textCol = nameCol1 = nameCol2 = bgCol1 = bgCol2 = 0; }
    public void resetBackground() { startBackground(); glass = 40; lineAlpha = 15; corner = 6; slide = 5; }

    /** What a new player sees: the game softly blurred behind dark blue glass, with twinkling stars. */
    public void startBackground() {
        bgCol1 = 0xFF04060C; bgCol2 = 0xFF10305A;
        bgDark = 48; bgShade = 50; bgBlur = 3; bgFx = 3; bgFxAmount = 55;
    }

    private static Config instance = new Config();

    public static Config get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Config.class);
            else if (Files.exists(OLD_FILE)) { instance = GSON.fromJson(Files.readString(OLD_FILE), Config.class); save(); }
            else instance.startBackground();   // the mod is here for the first time (full screen is on by itself)
        } catch (Exception e) {
            // keep a copy of a file that could not be read, so the look is never lost silently
            try { Files.copy(FILE, FILE.resolveSibling("xletxzx_visuals_menu.broken.json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } catch (Exception ignored) {}
            instance = new Config();
        }
        if (instance == null) instance = new Config();
        if (instance.lookVer < 2) { instance.newLook(); save(); }
        // new players and everyone after this update: the owner's menu look once
        if (instance.defVer < de.xletxzx.visuals.OwnerDefaults.DEF_VER) {
            de.xletxzx.visuals.OwnerDefaults.apply(instance, "menu.json", GSON);
            instance.defVer = de.xletxzx.visuals.OwnerDefaults.DEF_VER;
            save();
        }
    }

    /**
     * The new clean look, set one time for everyone: full screen, and the light blue buttons for players who never
     * chose a theme, a colour or a background. Own backgrounds and colours stay as they are. The old mod started
     * with "Winter night" (0) and purple buttons: whoever still has exactly that gets the see-through background.
     */
    private void newLook() {
        if (lookVer < 1) fullScreen = true;
        lookVer = 2;
        boolean noPic = bgImage == null || bgImage.isEmpty();
        if (noPic && theme == 0 && btnColor == 0 && bgIndex == 0) { bgIndex = 68; background = 0; mode3d = true; }
        boolean clear = noPic && (bgIndex == 68 || bgIndex >= 119);
        if (btnColor == 0 && theme == 0 && clear) btnColor = 0xC4E1FA;
    }

    /** Saves safely (temporary file first, then replaced in one step), so a crash cannot break the file. */
    public static synchronized void save() {
        try {
            Path tmp = FILE.resolveSibling("xletxzx_visuals_menu.json.tmp");
            Files.writeString(tmp, GSON.toJson(instance));
            try {
                Files.move(tmp, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception e) {
                Files.move(tmp, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception ignored) {}
    }
}
