package de.xletxzx.styles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All settings of XLetxzX Styles. Saved to config/xletxzx_styles.json. */
public class Config {
    /** Settings of one HUD module. */
    public static class Hud {
        public boolean on;
        public boolean center = true;           // lyrics: current line right below the crosshair
        public boolean overlay;          // lyrics: separate window above all apps
        public int ox = 80, oy = 80;     // overlay window position
        public int x, y;
        public int color = 0xFFFFFFFF;
        public float scale = 1.0f;
        public boolean bg = true;
        public int bgColor = 0xFF0B0D18;
        public int bgAlpha = 150;
        public boolean shadow = false;
        public boolean border = false;
        public int borderColor = 0xFF8B3DFF;
        public boolean label = true;     // show the "FPS:" style prefix
        public boolean chroma = false;   // rainbow text
        public boolean showBar = true;   // Spotify progress bar
        public boolean cx = true, cy = true, cz = true;   // coordinates: which axes to show
        public Hud() {}
    }

    /** Keystrokes look and extra keys. */
    public static class Keys {
        public int style = 0;                 // 0 rounded, 1 square, 2 outline, 3 text only
        public boolean mouse = true, space = true;
        public int idle = 0xFF000000, down = 0xFF8B3DFF, text = 0xFFB070FF, downText = 0xFFFFFFFF;
        public int opacity = 120;
        public java.util.List<String> extra = new java.util.ArrayList<>();
    }

    /** Tweaks that are applied through an auto-generated resource pack. */
    public static class Tweaks {
        public boolean lowFire;      public int fireDrop = 6;      // pixels of 16
        public boolean noFireEgo;    // no fire overlay at all in first person (Ego view)
        public boolean lowShield;    public int shieldDrop = 4;    // model units
        public boolean lowTotem;     public int totemDrop = 3;     // model units
        public boolean lowTotemPop;  public int popScale = 60;     // percent
        public boolean hideArmor;
        public boolean noPumpkin;
        public boolean noVignette;
        public boolean noNausea;
        public boolean smallShield; public int shieldScale = 70;  // percent
    }

    /** Client features that work without a resource pack. */
    public static class Fx {
        public boolean fullbright;
        public boolean zoom = false;
        public int zoomKey = 67;     // GLFW_KEY_C
        public int zoomFov = 30;
        public boolean killAnim;
        public int killType = 0;
        public boolean killSound = true;
        public boolean discord = false;
        public int menuKey = 344;    // GLFW_KEY_RIGHT_SHIFT
        public boolean englishSet = false;   // the language was switched to English once - never again
        public boolean forceEnglish = false;
        public boolean noBob;
        public boolean hideMyArmor;
        public boolean noSprintFov;
    }

    /** Block highlight (outline + fill of the block you look at). */
    /** One outline layer of the block highlight. */
    public static class Layer {
        public boolean on = false, grad = false, rainbow = false;
        public int c1 = 0xFF8B3DFF, c2 = 0xFF3DD5FF;
        public int opacity = 100;
        public int width = 20;         // tenths of a pixel
        public int sizePct = 100;      // 50..200
        public int blocks = 0;         // hundredths of a block, -50..50
        public int cutCorner = 0, cutCenter = 0, outerMul = 100, innerMul = 100;   // subdivision
        Layer() {}
        Layer(boolean on, int c1, int c2, int opacity, int width, int cutCenter, int outerMul, int innerMul) {
            this.on = on; this.c1 = c1; this.c2 = c2; this.grad = true; this.opacity = opacity; this.width = width;
            this.cutCenter = cutCenter; this.outerMul = outerMul; this.innerMul = innerMul;
        }
    }

    public static class Hl {
        public boolean renderOn = false;       // Enable mod rendering (off for new players: nothing is set at the start)
        public boolean keepVanilla = false;    // Show vanilla outline
        public Layer o = new Layer(true, 0xFF3D3C3C, 0xFF787272, 50, 25, 25, 100, 100),
            o2 = new Layer(true, 0xFFFFFFFF, 0xFF4A4A4A, 100, 50, 25, 200, 50),
            o3 = new Layer(false, 0xFF000000, 0xFFFFFFFF, 100, 20, 0, 100, 100);
        public int oMode = 0;          // 0 All, 1 Edges, 2 Air Exposed, 3 Concealed Faces
        public int shape = 0;          // 0 Collision Shape, 1 Full Block
        public boolean fill = false;
        public int fColor = 0xFF8B3DFF, fColor2 = 0xFF3DD5FF;
        public boolean fGradient = false;
        public int fOpacity = 25;
        public boolean fRainbow = false;
        public int fMode = 0;          // 0 Fill, 1 Air Exposed, 2 Concealed Faces, 3 Locked Fill
        public boolean pulse = false;
        public int rainbowSpeed = 5;   // 1..10
        public int rbDelay = 250, rbSat = 100, rbBri = 100;
        void fix() {
            if (o == null) o = new Layer();
            if (o2 == null) o2 = new Layer(true, 0xFFFFFFFF, 0xFF4A4A4A, 100, 50, 25, 200, 50);
            if (o3 == null) o3 = new Layer(false, 0xFF000000, 0xFFFFFFFF, 100, 20, 0, 100, 100);
            if (rbSat <= 0) rbSat = 100;
            if (rbBri <= 0) rbBri = 100;
            for (Layer l : new Layer[]{o, o2, o3}) {
                if (l.outerMul <= 0) l.outerMul = 100;
                if (l.innerMul <= 0) l.innerMul = 100;
            }
            if (o.sizePct < 50) o.sizePct = 100;
            if (o2.sizePct < 50) o2.sizePct = 100;
            if (o3.sizePct < 50) o3.sizePct = 100;
        }
    }

    /** Custom crosshair. */
    public static class Cross {
        public boolean on = false;
        public int color = 0xFFFFFFFF;
        public int size = 6, gap = 3, thick = 1, opacity = 100;
        public boolean dot = false, outline = true, rainbow = false, tShape = false;
        public boolean custom = false;
        public int cscale = 2;
        public int[] cust = new int[225];
        /** The bar under the crosshair that shows when your sword / spear is fully charged again. */
        public boolean cooldown = true;
    }

    /** Color of the flash on hit entities. */
    public static class Hit {
        public boolean on = false;
        public int color = 0xFFFF0000;
        public int opacity = 70;
        public boolean rainbow = false;
    }

    /** Custom name that only you see above your own head. */
    public static class Nick {
        public boolean on = false;
        public String name = "";
    }

    /** Names: see your own name above your head in F5 (the nick is shown instead when it is on). */
    public static class Names {
        public boolean own = false;      // show your own name in third person
        public boolean front = true;     // also in the front view (F5 twice)
        public boolean sneak = true;     // also while sneaking
        public boolean noBg = true;      // no dark box behind your own name
        public boolean noBgAll = false;  // no dark box behind every name
    }
    public Names names = new Names();

    /** Durability Guard: chosen items cannot be used any more when their durability is at or below the limit. */
    public static class DurGuard {
        public boolean on = false;
        public boolean warn = true;                                   // short message above the hotbar
        public Map<String, Integer> items = new LinkedHashMap<>();    // item id -> lowest durability in percent
    }
    public DurGuard dur = new DurGuard();

    /** Particles: particle types you do not want to see (id -> true = hidden). */
    public static class Parts {
        public Map<String, Boolean> hidden = new LinkedHashMap<>();
    }
    public Parts parts = new Parts();

    /** Armor HUD page: what the armour HUD shows. Pieces: 0 helmet, 1 chestplate, 2 leggings, 3 boots. */
    public static class ArmorHud {
        public boolean glint = false;        // enchantment glint on the icons
        public boolean trims = true;         // armour trims on the icons
        public boolean horizontal = false;   // pieces side by side instead of below each other
        public int dura = 0;                 // 0 number, 1 percent, 2 bar, 3 nothing
        public boolean[] show = {true, true, true, true};
        public boolean[] ownColor = {false, false, false, false};
        public int[] color = {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
        /** Warning at the top right when a piece is almost broken (also when the Armor HUD itself is off). */
        public boolean warn = true, warnSound = true;
        public int warnAt = 10;        // percent left
        public int warnVolume = 30;    // percent - quiet by default
    }
    public ArmorHud armorHud = new ArmorHud();

    /** Chat Hotkeys: a key sends a chat message / command (or opens the chat with it). Up to 10. */
    public static class ChatKey {
        public int key = -1;        // GLFW key code, -1 = none yet
        public String text = "";
        public int mode = 0;        // 0 = send at once, 1 = open the chat with the text (you press Enter)
    }
    public static class ChatKeys {
        public boolean on = false;
        public List<ChatKey> list = new ArrayList<>();
    }
    public ChatKeys chatKeys = new ChatKeys();

    /** Cosmetics: only you see them, on your own screen. */
    public static class Cosmetics {
        public String cape = "";                       // "" = none, "gen:<name>" = built-in, "file:<file name>" = own picture
        public List<String> pets = new ArrayList<>();  // entity ids, up to 3
        public boolean babies = true;                  // pets as cute babies (when the animal has one)
        public int petDist = 2;                        // blocks behind you
        /** 3D cosmetics per place (hat, face, above, back, body): "gen:<key>" built-in or "model:<file>" imported. */
        public java.util.Map<String, String> slot = new java.util.HashMap<>();
        /** Own picture per place ("" = the normal colours). The cosmetic gets the picture as its look. */
        public java.util.Map<String, String> slotPic = new java.util.HashMap<>();
        public java.util.Map<String, Integer> slotScale = new java.util.HashMap<>();  // percent
        public java.util.Map<String, Integer> slotY = new java.util.HashMap<>();      // pixels up/down
        public java.util.Map<String, Integer> slotTurn = new java.util.HashMap<>();   // 0/90/180/270 degrees
        public boolean hideUnderHelmet = true;
        public boolean animate = true;
        /** Body effect over your whole skin: "" none, "creeper" (charged creeper), "wither", "wind", "glint". */
        public String effect = "";
        public int effectColor = 0xFF5AB4FF, effectSpeed = 100, effectStrength = 60;
        public boolean effectRainbow = false;
        void fix() {
            if (pets == null) pets = new ArrayList<>();
            if (slot == null) slot = new java.util.HashMap<>(); else slot = new java.util.HashMap<>(slot);
            if (slotPic == null) slotPic = new java.util.HashMap<>(); else slotPic = new java.util.HashMap<>(slotPic);
            if (slotScale == null) slotScale = new java.util.HashMap<>(); else slotScale = new java.util.HashMap<>(slotScale);
            if (slotY == null) slotY = new java.util.HashMap<>(); else slotY = new java.util.HashMap<>(slotY);
            if (slotTurn == null) slotTurn = new java.util.HashMap<>(); else slotTurn = new java.util.HashMap<>(slotTurn);
            if (cape == null) cape = "";
            // wings used to be under "back": move them to their own place
            String bk = slot.get("back");
            if (bk != null && (bk.equals("gen:angel") || bk.equals("gen:devil") || bk.equals("gen:butterfly") || bk.equals("gen:dragon"))) {
                slot.remove("back");
                if (!slot.containsKey("wings")) slot.put("wings", bk);
            }
        }
    }
    public Cosmetics cos = new Cosmetics();

    /** Aura (Extras): a trail of particles behind you while you walk - only you see it. */
    public static class Trail {
        public boolean on = false;
        public int style = 0;                       // see AuraTrail.STYLES
        public int colorMode = 0;                   // 0 one colour, 1 rainbow, 2 fade between two colours
        public int color = 0xFF3DD5FF, color2 = 0xFFB07CFF;
        public int density = 4, size = 100;
        public int height = 0;                      // 0 at the feet, 1 whole body, 2 ring around you
        public boolean onlyMoving = true, onlySprint = false, firstPerson = true, standing = false;
    }
    public Trail trail = new Trail();

    /** Custom scoreboard (sidebar). */
    public static class Sb {
        public boolean on = false, numbers = true, bg = true, shadow = true, title = true, customColor = false;
        public int bgAlpha = 40, scale = 100, offX = 0, offY = 0;
        public int color = 0xFFFFFFFF, bgColor = 0xFF000000;
        /** Own scoreboard: replaces the scoreboard of every server (new switch, so old settings never turn it on). */
        public boolean replace = false;
        public String sbTitle = "XLetxzX SMP", sbIp = "";
        public int titleColor = 0xFFFF55FF, nameColor = 0xFFFF77DD;
        /** Seconds played on each server (key: server address in lower case), counted by the mod. */
        public Map<String, Long> playtime = new LinkedHashMap<>();
        public boolean showName = true, showRank = true, showMoney = true, showKills = true, showDeaths = true, showTime = true;
        /** Extra lines you can add. */
        public boolean showKd = false, showPops = false, showPing = false, showFps = false, showCoords = false,
            showClock = false, showOnline = false, showHealth = false, showServerLines = false;
    }

    /** Shield tint by state (own shield). */
    public static class Shield {
        public boolean on = false, fade = true, tintReady = true, tintBlock = true, tintRaise = true, tintDisabled = true;
        public int ready = 0xFF3DDC84, block = 0xFF3D8BFF, raise = 0xFFFFD800, disabled = 0xFFFF4040;
    }

    /** Screen effects: motion blur and colour saturation. */
    public static class Post {
        public boolean blurOn = false, satOn = false;
        public int blur = 3, sat = 6;
    }

    /** Dropped items lie flat on the ground. */
    public static class Phys {
        public boolean on = false, flat = true;
    }

    /** Highlights chosen items in inventories. */
    public static class ItemHl {
        public boolean on = false;
        public int color = 0xFFFFD800, opacity = 45;
        public Map<String, Boolean> items = new LinkedHashMap<>();
        public ItemHl() {
            items.put("potion", true); items.put("splash_potion", true);
            items.put("golden_apple", true); items.put("totem_of_undying", true);
        }
    }

    /** CPvP visuals and sounds. */
    public static class Cpvp {
        public boolean noCrystalExpl, noExpl, noTotemSnd, noCrystalSnd, smallHand, noBreakParticles;
        public int handScale = 70;
        public boolean sizeThird = true;
        public Map<String, Integer> itemSizes = new LinkedHashMap<>();   // item id -> size in percent (in my hand, first person)
        public Map<String, Integer> itemSizesOthers = new LinkedHashMap<>();   // in the hands of other players
        public Map<String, Integer> itemSizesF5 = new LinkedHashMap<>();       // my own hands seen in F5
        public boolean sizesSplit = false;   // sizes were split into the three views

        /** Item sizes of one view: 0 = in my hand, 1 = other players, 2 = me in F5. */
        public Map<String, Integer> sizes(int view) { return view == 1 ? itemSizesOthers : view == 2 ? itemSizesF5 : itemSizes; }
        // totem pop chams
        public boolean popChams = false, popSelf = false, popRise = true;
        public int popColor = 0xFFB07CFF;
        public int popOpacity = 55;   // percent
        public int popTime = 20;      // tenths of a second
        // pop counter above the head ("-3"), orange from 5, red from 10
        public boolean popCounter = false, popCounterSelf = false;
        public int popCounterColor = 0xFFFFFFFF, popCounterSize = 100;
        public boolean popHotbar = true;   // totem icon with your totem count above the hotbar
        // shield: 0 = in your hand (first person), 1 = other players, 2 = yourself in F5
        public ShieldView[] shieldViews = {new ShieldView(), new ShieldView(), new ShieldView()};
    }

    /** Kill Animation: effect, colours and sound when you kill something. */
    public static class Kill {
        public boolean on = false;
        public int anim = 0;                 // KillFx.ANIMS
        public int color = 0xFFB07CFF, color2 = 0xFF3DD5FF;
        public boolean rainbow = false, twoColors = true;
        public int size = 100, amount = 100; // percent
        public int sound = 1;                // KillFx.SOUNDS, 0 = none
        public int volume = 70, pitch = 100; // percent
        public int soundRange = 16;          // blocks: the kill sound only plays for deaths this close to you
        public boolean players = false;      // only when you kill players
        public boolean anyDeath = true;      // every death near you, not only your own kills
        // totem pop sound: replaces the normal totem sound with a chosen one
        public boolean popSoundOn = false;
        public int popSound = 9;             // KillFx.SOUNDS, 0 = silent
        public int popVolume = 70, popPitch = 100;   // percent
    }

    public Kill kill;

    /** Shield Fixes: shows other players' shields the way they really are (up only while really blocking). */
    public static class ShieldFix {
        public boolean on = false;
        public boolean unstick = true;     // shield goes down when the player attacks or takes a real hit
        public boolean blockSound = true;  // "shield block" sound at a player: his shield is shown up
    }

    public ShieldFix shieldFix = new ShieldFix();

    /** Extras > Simply No Shading and Extras > Fullbright. */
    public static class Light {
        public boolean noShade = false;     // no shading: blocks, entities, items, clouds equally bright on every side
        public boolean noAo = false;        // also no dark corners (Smooth Lighting off while this is on)
        public boolean aoBefore = true;     // the player's Smooth Lighting setting before "No corner shadows"
        public boolean fullbright = false;  // everything bright, without the Night Vision effect
        public int brightness = 100;        // percent of the fullbright strength (10 - 100)
        public boolean brightMenus = false; // menus in a world: the world behind is not darkened
        public int menuDark = 0;            // how dark it still gets behind menus (0 = fully bright, 100 = normal)
    }

    public Light light = new Light();

    /** Extras > Skys: switching a sky on switches the other sky packs off. */
    public boolean skyOnlyOne = true;

    /** Lyrics next to the crosshair. */
    public static class LyricsStyle {
        public int side = 0;              // 0 = left and right in turn, 1 = always left, 2 = always right, 3 = below
        public int dist = 5;              // blocks away from you in the world
        public int angle = 25;            // degrees to the side of where you look
        public int gap = 14;              // pixels from the crosshair
        public int yOff = 0;              // up / down
        public int size = 100;            // percent
        public boolean words = true;      // word by word
        public int color = 0xFFFFFFFF;    // words already sung
        public int nowColor = 0xFFB07CFF; // the word that is sung right now
        public int nextColor = 0x66FFFFFF;// words still to come (only when word by word)
        public boolean shadow = true;
        public boolean rainbow = false;
        public int offsetMs = 0;          // earlier (-) or later (+) if the lyrics are not in time
        public int speed = 100;           // word speed in percent (higher = words come faster)
        public int wps = 0;               // words per second: 0 = auto (fits the song), 1 - 10 = fixed
        // font
        public int font = 0;              // number in Ui.FONTS
        public boolean bold, italic, underline, upper;
        // box behind the text
        public boolean box = false;
        public int boxColor = 0xFF0B0D18, boxAlpha = 140, pad = 4;
        public boolean boxBorder = false;
        public int borderColor = 0xFFB07CFF;
        // outline around the letters
        public boolean outline = false;
        public int outlineColor = 0xFF000000;
        // next line small below
        public boolean nextLine = false;
        public int nextSize = 70;         // percent of the main size
        public int nextAlpha = 50;        // percent visible
        // animation: 0 = slide + fade, 1 = fade, 2 = pop, 3 = none
        public int anim = 0;
        public int fadeMs = 150;
        // keep the words that were already sung in the "now" colour (karaoke)
        public boolean karaoke = false;
    }

    public LyricsStyle lyr = new LyricsStyle();

    /** View Model: where your hands are in first person (each hand on its own). */
    public static class ViewModel {
        public boolean on = false;
        public VmHand main = new VmHand(), off = new VmHand();
    }

    public static class VmHand {
        public int x = 0, y = 0, z = 0;              // sideways / up / forward, in hundredths of a block
        public int rotX = 0, rotY = 0, rotZ = 0;     // degrees
        public int scale = 100;                      // percent
    }

    public ViewModel vm = new ViewModel();

    /** How the shield looks in one view: size, position and tilt. */
    public static class ShieldView {
        public boolean on = false;
        public int size = 100;        // percent
        public int x = 0, y = 0, z = 0;   // sideways / up / forward, in model pixels
        public int tilt = 0;          // degrees
    }

    /** Glow outline on chosen dropped items. */
    public static class Glow {
        public int color = 0xFFFFD800;
        public boolean rainbow = false, pulse = false, all = true, outline = false, poof = true;
        public int power = 100;
        public Map<String, Boolean> items = new LinkedHashMap<>();
        /** What glows: 0 every item, 1 only your list, 2 groups below (+ your list); -1 = not set yet (old settings). */
        public int what = -1;
        public boolean gValuable = true, gPvp = true, gEnchanted = true, gRare = true, gOres = false, gFood = false, xp = false;
        /** Colour: 0 one colour, 1 rainbow, 2 like the item name (rarity), 3 one colour per group; -1 = not set yet. */
        public int colorMode = -1;
        /** Effects around the item. */
        public boolean haze = true, sparkles = false, ring = false, beam = false, walls = false;
        public int range = 40, size = 100, pulseSpeed = 50;
        public Glow() {
            items.put("totem_of_undying", true); items.put("golden_apple", true); items.put("enchanted_golden_apple", true);
        }
    }

    /** FPS boost preset. */
    public static class Perf {
        public int renderDistance = 8;
        public int simDistance = 8;
        public boolean vsyncOff = true;
        public boolean unlimitedFps = true;
        public boolean shadowsOff = true;
        public int biomeBlend = 1;
        public int entityDistance = 75;   // percent
        public boolean particlesMin = true, cloudsOff = true, aoOff = true, fastLeaves = true;
        public boolean noImprovedTrans = true, noFade = true, noMenuBlur = true, autoApply = false;
        public int mipmap = 0, weather = 3;
        public boolean cullEntities = false, noAnim = false;
        public int cullDist = 64;
        /** Engine: lower FPS while the game window is in the background (saves CPU / GPU for other apps). */
        public boolean bgFps = false;
        public int engineVer = 0;
        public int bgFpsLimit = 30;
        /** Engine: at most this many particles of one kind at once (vanilla allows 16384). */
        public boolean particleCap = true;
        public int particleMax = 2000;
        /** Engine: particles further away than this are not made at all. */
        public boolean particleCull = false;
        public int particleDist = 32;
        /** Engine: chests, signs, banners, heads ... further away than this are not drawn. */
        public boolean beCull = false;
        public int beDist = 40;
        /** Engine: armour, held items and capes of far mobs / players are not drawn. */
        public boolean layerLod = false;
        public int layerDist = 32;
        /** Engine: dropped items further away than this are not drawn. */
        public boolean itemCull = false;
        public int itemDist = 24;
        /** The boost never changes your render / simulation distance. */
        public boolean keepDistances = true;
    }

    public int accent = 0xFF8B3DFF;
    public int bg = 0xFF12162B;
    public int panel = 0xFF1B2140;
    public int text = 0xFFFFFFFF;
    public int bgAlpha = 235;
    public int radius = 4;
    public boolean snow = true;
    public int bgIndex = 0;
    public Map<String, Hud> hud = new LinkedHashMap<>();
    /** See-through settings (100 = normal, 0 = invisible). */
    public static class Opac {
        public int fire = 100, under = 100, pumpkin = 100, hotbar = 100;
        public boolean hideOwnFire;
        public java.util.Map<String, Integer> items = new java.util.LinkedHashMap<>();
        boolean any() { return hideOwnFire || fire != 100 || under != 100 || pumpkin != 100 || hotbar != 100 || (items != null && !items.isEmpty()); }
    }
    public Opac opac = new Opac();
    public Tweaks tweaks = new Tweaks();
    public Fx fx = new Fx();
    public Perf perf = new Perf();
    public Hl hl = new Hl();
    public int hlVer = 0;
    public int uiVer = 0;
    public int font = 0;
    public boolean fontItalic = false, fontUnderline = false;
    public boolean fontBold = false;
    public transient boolean legacyTweaks;
    public Cross cross = new Cross();
    public Hit hit = new Hit();
    public Keys keys = new Keys();
    public Nick nick = new Nick();

    /** Data protection: online counter (asked once, can be switched off any time). */
    public static class Privacy {
        public boolean icons = true;   // show the mod icon next to players who use XLetxzX Styles
        public boolean asked = false;     // the first-start question was answered
        public boolean online = false;    // send "I am playing" (your Minecraft name) to the counter
        public int askedVer = 0;          // 2 = the "show your icon?" question (v1.5) was answered
    }
    public Privacy privacy = new Privacy();
    public Sb sb = new Sb();
    public ItemHl ihl = new ItemHl();
    public Cpvp cpvp = new Cpvp();
    public Glow glow = new Glow();
    public Shield shield = new Shield();
    public Phys phys = new Phys();
    public Post post = new Post();
    public int hudVer = 0;
    public boolean packMerged = false;
    /** Also use packs from other Minecraft folders / launcher profiles on this PC (read only). */
    public boolean packsEverywhere = true;
    /** TXT: apply a new texture choice right away (it shows in your hand without clicking Apply). */
    public boolean liveTextures = true;
    public String editPack = "";
    public List<String> installedPacks = new ArrayList<>();
    /** Texture mixer: tile id -> pack file name. */
    public Map<String, String> mix = new LinkedHashMap<>();
    public List<String> favTiles = new ArrayList<>();
    /** Updates page: look for a new version once when the menu is opened (off at the start). */
    public boolean updAutoCheck = false;    public int presetStart = 0;                 // 0 nothing, 1 last, 2 default
    public String presetLast = "", presetDefault = "";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config inst;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("xletxzx_styles.json");
    }

    public static Config get() {
        if (inst == null) load();
        return inst;
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                String raw = Files.readString(file());
                inst = GSON.fromJson(raw, Config.class);
                lastSaved = raw;
            }
        } catch (Exception e) {
            // never lose the player's settings silently: keep a copy of the file that could not be read
            System.err.println("[XLetxzX] Could not read settings, keeping a backup: " + e);
            try { Files.copy(file(), file().resolveSibling("xletxzx_styles.broken.json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } catch (Exception ignored) {}
        }
        if (inst == null) inst = new Config();
        inst.fix();
        System.out.println("[XLetxzX] settings loaded - " + handInfo());
        // also save when the game is ended hard (launcher stop, task manager ...): nothing you set is lost
        try {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { if (inst != null && !GSON.toJson(inst).equals(lastSaved)) save(); } catch (Throwable ignored) {}
            }, "XLetxzX settings save"));
        } catch (Throwable ignored) {}
    }

    /** Small Handheld Items settings in one line (for the log, to see what was loaded and saved). */
    static String handInfo() {
        try {
            Cpvp c = inst.cpvp;
            return "small hand " + (c.smallHand ? c.handScale + "%" : "off") + ", my hand " + c.itemSizes
                + ", others " + c.itemSizesOthers + ", F5 " + c.itemSizesF5;
        } catch (Throwable t) { return "?"; }
    }

    /** Replaces the settings by n but keeps the texture choices, keys, language and look. */
    static void restore(Config n) {
        Config o = get();
        n.mix = o.mix; n.installedPacks = o.installedPacks; n.favTiles = o.favTiles; n.editPack = o.editPack;
        n.accent = o.accent; n.bg = o.bg; n.panel = o.panel; n.text = o.text; n.bgAlpha = o.bgAlpha; n.radius = o.radius;
        n.snow = o.snow; n.bgIndex = o.bgIndex; n.font = o.font; n.fontItalic = o.fontItalic; n.fontUnderline = o.fontUnderline;
        n.packMerged = o.packMerged;
        n.presetStart = o.presetStart; n.presetLast = o.presetLast; n.presetDefault = o.presetDefault;
        if (n.fx == null) n.fx = new Fx();
        n.fx.menuKey = o.fx.menuKey; n.fx.forceEnglish = o.fx.forceEnglish; n.fx.discord = o.fx.discord;
        n.fix();
        inst = n;
        save();
    }

    static String toJson(Config c) { return GSON.toJson(c); }

    static Config fromJson(String json) {
        try { return GSON.fromJson(json, Config.class); } catch (Exception e) { return null; }
    }

    private static volatile String lastSaved;
    private static long lastCheck;

    /**
     * Saves safely: first into a temporary file, then it replaces the real one in one step. So a crash or a
     * closed game while saving can never leave a broken (and then reset) settings file.
     */
    public static synchronized void save() {
        try {
            String json = GSON.toJson(get());
            java.nio.file.Path tmp = file().resolveSibling("xletxzx_styles.json.tmp");
            Files.writeString(tmp, json);
            try {
                Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception e) {
                Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            lastSaved = json;
        } catch (Exception e) {
            System.err.println("[XLetxzX] Could not save settings: " + e);
        }
    }

    /** Every few seconds: saves when anything changed (also typed text, keys ...), so nothing you set is lost. */
    static void autosave() {
        long now = System.currentTimeMillis();
        if (now - lastCheck < 3000 || inst == null || saving) return;
        lastCheck = now;
        // building the whole settings text takes a moment: done on a background thread, so the game never stutters
        saving = true;
        SAVER.execute(() -> {
            try {
                String json = GSON.toJson(inst);
                if (!json.equals(lastSaved)) save();
            } catch (Exception ignored) {   // changed while it was read: simply checked again in 3 seconds
            } finally { saving = false; }
        });
    }

    private static volatile boolean saving;
    private static final java.util.concurrent.ExecutorService SAVER = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "XLetxzX settings autosave");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    private static Hud defaultHud(String k) {
        int i = HudRenderer.indexOf(k);
        Hud h = new Hud();
        h.x = 4 + (i / 9) * 118;
        h.y = 4 + (i % 9) * 22;
        h.on = false;   // new players start with nothing switched on
        return h;
    }

    private void fix() {
        if (hud == null) hud = new LinkedHashMap<>();
        if (tweaks == null) tweaks = new Tweaks();
        if (fx == null) fx = new Fx();
        if (light == null) light = new Light();
        if (shieldFix == null) shieldFix = new ShieldFix();
        if (fx.menuKey <= 0) fx.menuKey = 344;
        // options removed because they gave an unfair advantage or a disadvantage
        if (tweaks.hideArmor || tweaks.noNausea || fx.fullbright) legacyTweaks = true;
        tweaks.hideArmor = false; tweaks.noNausea = false; fx.fullbright = false;
        if (perf != null && perf.cullDist < 32) perf.cullDist = 64;
        if (perf == null) perf = new Perf();
        if (hl == null) hl = new Hl();
        if (hlVer < 2) { hl = new Hl(); hlVer = 2; }
        hl.fix();
        if (uiVer < 1) { bgAlpha = 170; uiVer = 1; }
        if (cross == null) cross = new Cross();
        if (nick == null) nick = new Nick();
        if (names == null) names = new Names();
        if (dur == null) dur = new DurGuard();
        if (dur.items == null) dur.items = new LinkedHashMap<>();
        if (parts == null) parts = new Parts();
        if (armorHud == null) armorHud = new ArmorHud();
        if (cos == null) cos = new Cosmetics();
        cos.fix();
        if (cos.effect == null) cos.effect = "";
        if (trail == null) trail = new Trail();
        if (cos.cape == null) cos.cape = "";
        if (cos.pets == null) cos.pets = new ArrayList<>();
        if (chatKeys == null) chatKeys = new ChatKeys();
        if (chatKeys.list == null) chatKeys.list = new ArrayList<>();
        chatKeys.list.removeIf(k -> k == null);
        for (ChatKey k : chatKeys.list) if (k.text == null) k.text = "";
        while (chatKeys.list.size() > 10) chatKeys.list.remove(chatKeys.list.size() - 1);
        if (armorHud.show == null || armorHud.show.length != 4) armorHud.show = new boolean[]{true, true, true, true};
        if (armorHud.ownColor == null || armorHud.ownColor.length != 4) armorHud.ownColor = new boolean[4];
        if (armorHud.color == null || armorHud.color.length != 4) armorHud.color = new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
        if (parts.hidden == null) parts.hidden = new LinkedHashMap<>();
        if (perf.bgFpsLimit < 1) perf.bgFpsLimit = 30;
        // the first engine-boost build had "lower FPS in the background" on by itself: it could also slow the
        // game while playing, so it is switched off once (you can turn it on again)
        if (perf.engineVer < 1) { perf.bgFps = false; perf.engineVer = 1; }
        if (perf.particleMax < 100) perf.particleMax = 2000;
        if (perf.particleDist < 8) perf.particleDist = 32;
        if (perf.beDist < 8) perf.beDist = 40;
        if (perf.layerDist < 8) perf.layerDist = 32;
        if (perf.itemDist < 8) perf.itemDist = 24;
        if (privacy == null) privacy = new Privacy();
        if (sb == null) sb = new Sb();
        if (sb.sbTitle == null) sb.sbTitle = "XLetxzX SMP";
        if (sb.sbIp == null) sb.sbIp = "";
        if (sb.playtime == null) sb.playtime = new LinkedHashMap<>();
        if (sb.scale < 50 || sb.scale > 200) sb.scale = 100;
        if (ihl == null) ihl = new ItemHl();
        if (shield == null) shield = new Shield();
        if (phys == null) phys = new Phys();
        if (post == null) post = new Post();
        if (keys == null) keys = new Keys();
        if (keys.extra == null) keys.extra = new java.util.ArrayList<>();
        if (ihl.items == null) ihl.items = new LinkedHashMap<>();
        if (hit == null) hit = new Hit();
        if (cpvp == null) cpvp = new Cpvp();
        if (cpvp.itemSizes == null) cpvp.itemSizes = new LinkedHashMap<>();
        if (cpvp.itemSizesOthers == null) cpvp.itemSizesOthers = new LinkedHashMap<>();
        if (cpvp.itemSizesF5 == null) cpvp.itemSizesF5 = new LinkedHashMap<>();
        if (!cpvp.sizesSplit) {   // before: one list for everything ("Also in third person") - keep it for you in F5
            cpvp.sizesSplit = true;
            if (cpvp.sizeThird) cpvp.itemSizesF5.putAll(cpvp.itemSizes);
        }
        if (lyr == null) lyr = new LyricsStyle();
        if (kill == null) {   // first start with the new Kill Animation page: take over the old setting
            kill = new Kill();
            kill.on = fx.killAnim;
            kill.sound = fx.killSound ? 1 : 0;
        }
        if (vm == null) vm = new ViewModel();
        if (vm.main == null) vm.main = new VmHand();
        if (vm.off == null) vm.off = new VmHand();
        if (cpvp.shieldViews == null || cpvp.shieldViews.length < 3) {
            ShieldView[] v = {new ShieldView(), new ShieldView(), new ShieldView()};
            if (cpvp.shieldViews != null) for (int i = 0; i < cpvp.shieldViews.length; i++) if (cpvp.shieldViews[i] != null) v[i] = cpvp.shieldViews[i];
            cpvp.shieldViews = v;
        }
        for (int i = 0; i < 3; i++) if (cpvp.shieldViews[i] == null) cpvp.shieldViews[i] = new ShieldView();
        if (glow == null) glow = new Glow();
        if (glow.items == null) glow.items = new LinkedHashMap<>();
        if (glow.what < 0) glow.what = glow.all ? 0 : 1;              // old "Glow every item" switch
        if (glow.colorMode < 0) glow.colorMode = glow.rainbow ? 1 : 0; // old "Rainbow glow" switch
        if (glow.range < 8) glow.range = 40;
        if (glow.size < 25) glow.size = 100;
        if (editPack == null) editPack = "";
        if (installedPacks == null) installedPacks = new ArrayList<>();
        if (mix == null) mix = new LinkedHashMap<>();
        // the old "Glint" choice is now split into Item Glint and Armor Glint
        if (mix.containsKey("glint")) {
            String g = mix.remove("glint");
            if (g != null) { mix.putIfAbsent("glint_item", g); mix.putIfAbsent("glint_armor", g); }
        }
        if (favTiles == null) favTiles = new ArrayList<>();
        if (presetLast == null) presetLast = "";
        if (presetDefault == null) presetDefault = "";
        // Gson fills Map fields with its own tree map (slow look-ups, done many times per frame): use hash maps
        hud = new LinkedHashMap<>(hud);
        mix = new LinkedHashMap<>(mix);
        if (opac != null && opac.items != null) opac.items = new LinkedHashMap<>(opac.items);
        ihl.items = new LinkedHashMap<>(ihl.items);
        glow.items = new LinkedHashMap<>(glow.items);
        cpvp.itemSizes = new LinkedHashMap<>(cpvp.itemSizes);
        cpvp.itemSizesOthers = new LinkedHashMap<>(cpvp.itemSizesOthers);
        cpvp.itemSizesF5 = new LinkedHashMap<>(cpvp.itemSizesF5);
        for (String k : HudRenderer.KEYS) hud.putIfAbsent(k, defaultHud(k));
        if (hudVer < 1) {
            Hud se = hud.get("session");
            if (se != null) { se.color = 0xFFB98CFF; se.bg = true; se.border = true; se.bgColor = 0xFF1B1030; se.bgAlpha = 150; se.borderColor = 0xFF8B3DFF; }
            hudVer = 1;
        }
        if (hudVer < 2) { keys = new Keys(); hudVer = 2; }
        for (Hud h : hud.values()) if (h.scale < 0.3f || h.scale > 4f) h.scale = 1f;
    }

    public static void resetHudPositions() {
        for (String k : HudRenderer.KEYS) {
            Hud d = defaultHud(k), h = get().hud.get(k);
            h.x = d.x; h.y = d.y;
        }
        save();
    }

    public static void resetModule(String k) {
        Hud d = defaultHud(k);
        Hud h = get().hud.get(k);
        d.on = h.on;
        get().hud.put(k, d);
        save();
    }

    public static void setAll(boolean on) {
        for (Hud h : get().hud.values()) h.on = on;
        save();
    }
}
