package de.xletxzx.visuals;

import java.util.LinkedHashMap;
import java.util.Map;

import static de.xletxzx.visuals.ExtrasPanel.*;

/** Every switch and slider of the Extras pages, for the search (the names are exactly the labels in ExtrasPanel). */
final class SearchIndex {
    private SearchIndex() {}

    static final Map<Integer, String[]> OPTIONS = new LinkedHashMap<>();

    private static void o(int page, String... names) { OPTIONS.put(page, names); }

    static {
        o(FEATURES, "No view bobbing", "No sprint FOV effect", "Slide buttons everywhere", "Your head in inventory and pause menu");
        o(ZOOM, "Zoom", "Press once instead of holding", "Zoom amount", "Zoom in time", "Zoom out time", "Zoom in movement", "Zoom out movement", "Zoom the hand too", "Zoom with the mouse wheel", "Most steps", "Zoom per step", "Smooth wheel", "Remember the steps", "Slower mouse", "Less view bobbing", "Cinematic camera", "Zoom and spyglass", "Spyglass picture", "Spyglass sound", "Second zoom amount", "Second zoom in time", "Second zoom out time", "Hide the HUD");
        o(POP, "Pop counter", "Size", "Also my own pops", "Higher / lower", "Jump on a new pop", "Second colour from", "Third colour from", "Totems above the hotbar", "Totem size", "Left / right", "Up / down");
        o(SOUNDS, "Custom sounds", "Volume", "Pitch", "Also other players' hits");
        o(EFFECTS, "Effect enabled", "Second colour", "Any death", "Mob kills", "Only players", "Lowest fall height", "My own pops", "Only this close to me", "Volume", "Pitch", "Sound range", "Own mace sound", "Without Minecraft's mace sound", "Own totem pop sound");
        o(CHAMS, "Totem pop chams", "Opacity", "Duration", "Grows while it fades", "Float up", "How high", "Also my own pops", "Rainbow");
        o(SHADE, "Simply No Shading", "No corner shadows");
        o(FULLB, "Fullbright", "Strength", "Bright menus", "Darkness behind menus");
        o(SFIX, "Shield Fixes", "Fix stuck shields", "Shown down for", "Show missed blocks", "Shown up for");
        o(SKY, "Only one sky");
        o(SPOTIFY, "Spotify HUD", "Spotify Lyrics", "Lyrics size", "Position", "Distance", "How far to the side", "Height", "Rainbow", "Words still to come", "Word by word", "Word speed", "Timing (if they are early / late)", "Font", "Bold", "Italic", "Underlined", "ALL CAPS", "Text shadow", "Outline around the letters", "Box behind the text", "Box opacity", "Box padding", "Box border", "Show the next line", "Next line size", "Next line visible", "Effect speed", "Effect strength", "New line comes in", "Come-in time", "Old line goes away", "Go-away time", "Karaoke");
        o(BLOCK, "Gradient (secondary color)", "Rainbow", "Enable mod rendering", "Show vanilla outline", "Pulse (breathing opacity)", "On players", "On mobs too", "Fill on players", "2nd / 3rd layer on players", "Speed", "Delay", "Saturation", "Brightness", "Opacity", "Mode", "Shape style", "Face mode", "Glide to the next block", "Grow in", "Fade in", "Animation speed");
        o(FONTS, "Bold text", "Italic text", "Underlined text", "Menu opacity", "Corner radius", "Snow in menu");
        o(NAMES, "Show my own name in F5", "Also in the front view", "Also while sneaking", "No background behind my name", "No background behind all names");
        o(SCORE, "ScoreBoard", "Name (ping)", "Rank (from the server)", "Money (from the server)", "Kills", "Deaths", "Playtime", "K/D", "Totem pops", "Ping (own line)", "FPS", "Health", "Coordinates", "Players online", "Clock", "Other lines of the server's scoreboard", "Background", "Text shadow", "Background opacity", "Size", "Move left / right", "Move up / down");
        o(ARMORT, "Enchantment glint", "Armor trims", "Side by side", "Warning at the top right", "Warn at", "Show the warning for", "Warning sound", "Sound volume");
        o(CHATK, "Enable Chat Hotkeys");
        o(WAYPOINTS, "Enable Waypoints", "Death Waypoints", "Remove when reached", "Show distance", "Show coordinates", "Keep death waypoints", "Marker size", "Hide when further than");
        o(COS, "Rainbow colours", "Strength", "Speed", "Baby animals", "Distance behind you", "Own colour", "Rainbow", "Alive", "Size", "Higher / lower");
        o(AURA, "Aura trail", "Amount", "Size", "Spread", "Rises", "Colour speed", "Only while sprinting", "Also while standing");
        o(DURA, "Durability Guard", "Show a warning", "Warning sound", "Hitting and mining", "Using", "Limit for newly added items");
        o(SHIELD, "Fade over cooldown", "Tint when ready", "Tint while blocking", "Tint while raising", "Tint when disabled");
        o(BLUR, "Motion Blur", "Strength", "Only when you are fast", "Also in menus");
        o(SATU, "Saturation", "Also in menus");
        o(PHYS, "Item Physics", "Size", "Lay items flat on the ground", "Every item turned differently", "Blocks stand upright");
        o(LOOT, "Size", "Spin speed");
        o(NEA, "Item poses", "Still hands while walking", "Smooth", "Also on other players", "Eating and drinking", "Climbing ladders", "Rowing a boat", "Riding (reins)", "Falling");
        o(CLEANF3, "Clean F3", "Colour bar", "Text shadow", "Compact", "Only the left side", "Size", "Background", "Rainbow");
        o(DISC, "Disconnect Cooldown", "Time for the second click", "Click sound", "Countdown");
        o(GLOWH, "Glow outline", "Main hand", "Other hand (totem ...)", "The shield too", "Own look for this item", "Line width", "Glow around the line", "Rainbow", "Rainbow speed", "Own colour for the other hand");
        o(INVSEE, "Invsee Counter", "Size", "Left / right", "Up / down", "Item pictures", "Item names", "Also items with 0", "Show stacks", "Look into shulker boxes", "Ender chests too", "In every chest", "Never cover the window", "Background", "Text shadow");
        o(DROPT, "Picked items cannot be dropped", "Also in an open inventory");
        o(SCHAT, "Width", "Lines", "Background", "Messages fade after", "Remove from normal chat", "Show time [12:34]");
        o(OPAC, "No fire on my body");
        o(CPVP, "Totem pop size", "Pop size", "No fire", "Low fire", "Fire drop", "No fire on my body", "No crystal explosion", "No explosions", "No block break particles", "No totem sounds", "No crystal sounds");
        o(HAND, "Small handheld items", "Item size", "Small shield", "Shield size", "Small totem", "Totem size", "Custom shield", "Size", "Height", "Sideways", "Forward / back", "Tilt");
        o(VIEWMODEL, "View Model", "Forward / back", "Left / right", "Up / down", "Tilt forward", "Turn", "Roll", "Size");
        o(GLOWT, "Valuable", "PvP items", "Enchanted items", "Rare items", "Ores and minerals", "Food", "XP orbs", "Pulsing glow", "Pulse speed", "Glow haze", "Sparkles", "Turning ring", "Light beam", "Outline", "Cloud when picked up", "Glow strength", "Size", "Range");
        o(ITEMHL, "Item Highlighter", "Opacity", "Frame width", "Pulse", "Rainbow", "Own colour for the frame");
        o(HIT, "Hit Color", "Rainbow", "Rainbow speed", "Opacity");
        o(CROSS, "Own crosshair", "Also in F5", "Other colour when you aim at someone", "Rainbow speed", "Dot size", "Cooldown bar under the crosshair", "Custom crosshair (draw your own)", "Pixel size", "Rainbow", "Opacity", "Size", "Gap", "Thickness", "Center dot", "Outline", "T shape (no top line)");
        o(TWEAKS, "No fire in Ego", "Low Fire (first person only)", "Fire drop", "Low Shield", "Shield drop", "Low Totem (offhand)", "Totem drop", "Hide armor (only mine)", "No vignette");
        o(PERF, "Keep my render and simulation distance", "Render distance", "Simulation distance", "Entity distance", "Biome blend", "Mipmap levels", "Weather radius", "Turn VSync off", "Unlimited FPS", "Turn entity shadows off", "Minimal particles", "Clouds off", "Smooth lighting off", "Fast leaves", "Improved transparency off", "No chunk fade-in", "No menu background blur", "Lower FPS in the background", "Background FPS", "Particle limit", "Max particles (each kind)", "No far particles", "Particle distance", "Hide far chests, signs, banners", "Block entity distance", "Simple far players and mobs", "Detail distance", "Hide far dropped items", "Dropped item distance", "HUD updates", "Freeze animated textures", "Hide far entities", "Entity cull distance");
    }
}
