package de.xletxzx.styles.menu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Look of the XLetxzX Styles menu. Saved to config/xletxzx_styles_menu.json. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("xletxzx_styles_menu.json");
    /** The file of older versions: read once, so nothing is lost. */
    private static final Path OLD_FILE = FabricLoader.getInstance().getConfigDir().resolve("xletxzx_visuals.json");

    public int theme = 0;
    public int background = 0;
    public int bgIndex = 0;
    public String bgImage = "";      // own background picture (file in "XLetxzX Backgrounds"), "" = none
    public boolean mode3d = false;
    public boolean matchBg = true;   // buttons, borders and panels take the colour of the chosen background
    public int btnColor = 0;         // own button colour (RGB), 0 = automatic
    public int winScale = 100;   // window size in percent
    public boolean tourAuto = true;  // show the tour automatically until it was finished or skipped
    public boolean tutoDone = false; // new longer tutorial: shown once again for everyone

    private static Config instance = new Config();

    public static Config get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Config.class);
            else if (Files.exists(OLD_FILE)) { instance = GSON.fromJson(Files.readString(OLD_FILE), Config.class); save(); }
        } catch (Exception e) {
            // keep a copy of a file that could not be read, so the look is never lost silently
            try { Files.copy(FILE, FILE.resolveSibling("xletxzx_styles_menu.broken.json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } catch (Exception ignored) {}
            instance = new Config();
        }
        if (instance == null) instance = new Config();
    }

    /** Saves safely (temporary file first, then replaced in one step), so a crash cannot break the file. */
    public static synchronized void save() {
        try {
            Path tmp = FILE.resolveSibling("xletxzx_styles_menu.json.tmp");
            Files.writeString(tmp, GSON.toJson(instance));
            try {
                Files.move(tmp, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception e) {
                Files.move(tmp, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception ignored) {}
    }
}
