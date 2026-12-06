package de.xletxzx.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Link between the XLetxzX Styles menu (de.xletxzx.styles.menu) and the features in this package.
 * The menu calls these methods by name; the draw context is passed as a plain Object.
 */
public final class Bridge {
    /** GLFW key code of the menu key (set by the menu every tick). */
    public static volatile int menuKey = 344;

    private static ExtrasPanel extras;
    private static PacksPanel packs;

    private Bridge() {}

    static ExtrasPanel extras() {
        if (extras == null) extras = new ExtrasPanel();
        return extras;
    }

    static PacksPanel packs() {
        if (packs == null) packs = new PacksPanel();
        return packs;
    }

    /** Uses the colors of the menu theme for all panels. */
    private static void theme(int accent) {
        Config c = Config.get();
        c.accent = accent;
        c.bg = Ui.mix(0xFF0C0E17, accent, 0.05f);
        c.panel = Ui.mix(0xFF171A28, accent, 0.10f);
        c.text = 0xFFFFFFFF;
        c.radius = 2;
    }

    public static void setMenuKey(int key) { menuKey = key; }

    // ---------- updates ----------
    public static Integer updState() { return Updater.state; }
    public static void updCheck() { Updater.check(); }
    public static void updDownload() { Updater.download(); }
    public static Integer updProgress() { return Updater.progress; }
    public static String updLocal() { return Updater.nice(Updater.localBuild()); }
    public static String updRemote() { return Updater.nice(Updater.remoteBuild); }
    public static String updNotes() { return Updater.notes == null ? "" : Updater.notes; }
    public static String updError() { return Updater.error == null ? "" : Updater.error; }
    public static String updChecked() {
        long t = Updater.lastCheck;
        return t == 0 ? "" : new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date(t));
    }
    public static String updSize() { return mb(Updater.size); }
    public static String updDone() { return mb(Updater.done); }
    private static String mb(long b) { return b <= 0 ? "" : String.format(java.util.Locale.ROOT, "%.1f MB", b / 1048576.0); }
    public static String updPublished() {
        String p = Updater.published;
        if (p == null || p.length() < 10) return "";
        try { return Integer.parseInt(p.substring(8, 10)) + "." + Integer.parseInt(p.substring(5, 7)) + "." + p.substring(0, 4); }
        catch (Exception e) { return p; }
    }
    public static String updMc() {
        try { return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("minecraft").get().getMetadata().getVersion().getFriendlyString(); }
        catch (Throwable t) { return "?"; }
    }
    public static Boolean updOwner() { return OnlineCounter.ownerBuild(); }
    public static Boolean updAuto() { return Config.get().updAutoCheck; }
    public static void setUpdAuto(boolean on) { Config.get().updAutoCheck = on; Config.save(); }
    public static void updAutoCheck() { Updater.autoCheck(); }
    public static void updOpenMods() { Updater.openModsFolder(); }
    /** Closes Minecraft normally (same as "Quit Game"); the downloaded update is installed right after. */
    public static void updQuit() { Minecraft.getInstance().stop(); }

    /** True while the menu draws your skin preview: then fire, name tags, arrows ... are left out. */
    public static volatile boolean menuPreview;
    /** True while TXT shows the glint preview: armour is shown there even with "Hide armor" on. */
    public static volatile boolean glintPreview;
    /** True while the Hit Color page draws your skin "being hit". */
    public static volatile boolean hitPreview;

    public static void setMenuPreview(boolean on) { menuPreview = on; }

    /** Zoom key state from the Minecraft key binding (set by the menu every tick). */
    public static volatile boolean zoomDown;
    /** Display name of the zoom key binding, e.g. "C" or "Mouse Button 4". */
    public static volatile String zoomKeyName = "";

    public static void setZoomState(boolean down, String name) {
        zoomDown = down;
        zoomKeyName = name == null ? "" : name;
    }

    /** Zoom key from older configs (only used once to move it into the Minecraft key binding). */
    public static int zoomKey() { return Config.get().fx.zoomKey; }

    /** "Reset pop counter" key: every counter starts at 0 again. */
    public static void resetPopCounter() { PopCounter.reset(); }

    /** The old zoom key was taken over into the Minecraft key binding once: never again. */
    public static void clearOldZoomKey() { Config.get().fx.zoomKey = 67; Config.save(); }

    public static void renderExtras(Object g, int x, int y, int w, int h, int mx, int my, int accent) {
        theme(accent);
        GuiGraphics gg = (GuiGraphics) g;
        Ui.begin(gg, Minecraft.getInstance().font, mx, my);
        extras().render(gg, x, y, w, h, mx, my, false);
    }

    public static void renderPacks(Object g, int x, int y, int w, int h, int mx, int my, int accent, String search) {
        theme(accent);
        GuiGraphics gg = (GuiGraphics) g;
        Ui.begin(gg, Minecraft.getInstance().font, mx, my);
        packs().render(gg, x, y, w, h, mx, my, search);
    }

    public static void renderPerf(Object g, int x, int y, int w, int h, int mx, int my, int accent) {
        theme(accent);
        GuiGraphics gg = (GuiGraphics) g;
        Ui.begin(gg, Minecraft.getInstance().font, mx, my);
        extras().renderPerf(x, y, w, h);
    }

    public static void renderTexturePacks(Object g, int x, int y, int w, int h, int mx, int my, int accent, String search) {
        theme(accent);
        GuiGraphics gg = (GuiGraphics) g;
        Ui.begin(gg, Minecraft.getInstance().font, mx, my);
        packs().renderManager(gg, x, y, w, h, search);
    }

    /** x, y, w, h of the pack search field inside the PACKS area. */
    public static int[] packSearchRect(int x, int y, int w) { return PacksPanel.searchRect(x, y, w); }

    public static int[] extrasSearchRect(int x, int y) { return new int[]{x + 6, y + 32, ExtrasPanel.SIDE - 12, 16}; }
    public static void setExtrasQuery(String q) { ExtrasPanel.query = q == null ? "" : q; }
    public static String extrasQuery() { return ExtrasPanel.query; }
    /** Chat Hotkeys: a key is being chosen - the menu sends every key here instead of typing it into the search. */
    public static boolean extrasKeyCapture() { return ExtrasPanel.keyCapture(); }
    public static void extrasCaptureKey(int key) { ExtrasPanel.captureKey(key); }

    public static int[] extrasCtx() { return ExtrasPanel.ctxOn ? new int[]{ExtrasPanel.ctxX, ExtrasPanel.ctxY, ExtrasPanel.ctxW} : null; }
    public static String extrasCtxId() { return ExtrasPanel.ctxId; }
    public static String extrasCtxHint() { return ExtrasPanel.ctxHint; }
    public static String extrasCtxText() { return ExtrasPanel.ctxText(); }
    public static void setExtrasCtxText(String t) { ExtrasPanel.setCtx(t); }

    public static String tr(String s) { return Tr.t(s); }

    /** page 1 = extras, 2 = packs. */
    public static void scroll(int page, double mx, double my, double amount) {
        if (page == 1) extras().mouseScrolled(mx, my, 0, amount);
        else if (page == 3) extras().scrollPerf(amount);
        else if (page == 4) packs().scrollManager(amount);
        else if (page == 5) PresetsPanel.scrollBy(amount);
        else packs().scroll(mx, my, amount);
    }

    public static void menuClosed() {
        if (extras != null) extras.closed();
        if (packs != null) packs.closed();
    }

    public static void rescanPacks() { PacksPanel.rescanPacks(); }

    // ---- data protection / online counter
    public static boolean privacyAsked() { return Config.get().privacy.asked; }
    public static boolean onlineCounter() { return Config.get().privacy.online; }

    public static boolean modIcons() { return Config.get().privacy.icons; }

    /** The "show your icon?" question: new players, and players who said no in an older version, are asked once. */
    public static boolean iconAskNeeded() {
        Config.Privacy p = Config.get().privacy;
        return !p.online && p.askedVer < 2;
    }

    public static void setModIcons(boolean on) { Config.get().privacy.icons = on; Config.save(); }

    public static void setOnlineCounter(boolean on) {
        Config.Privacy p = Config.get().privacy;
        boolean was = p.online;
        p.asked = true;
        p.askedVer = 2;
        p.online = on;
        Config.save();
        if (was && !on) OnlineCounter.forget();
        if (!was && on) OnlineCounter.pingSoon();
    }

    public static boolean isOwner() { return OnlineCounter.isOwner(); }
    public static int onlineCount() { return OnlineCounter.online(); }
    public static int onlineTotal() { return OnlineCounter.total(); }
    public static String onlineNames() { return String.join(", ", OnlineCounter.names()); }

    public static boolean discord() { return Config.get().fx.discord; }

    public static void setDiscord(boolean on) {
        Config.get().fx.discord = on;
        Config.save();
        DiscordRpc.setEnabled(on);
    }

    public static boolean english() { return Config.get().fx.forceEnglish; }

    public static void setEnglish(boolean on) {
        Config.get().fx.forceEnglish = on;
        Config.save();
        if (on) XLetxzXStyles.forceEnglish(Minecraft.getInstance());
    }

    public static int menuAlpha() { return Config.get().bgAlpha; }

    public static String language() { return Minecraft.getInstance().options.languageCode; }

    public static void setLanguage(String code) {
        Config.get().fx.forceEnglish = "en_us".equals(code);
        Config.save();
        XLetxzXStyles.setLang(Minecraft.getInstance(), code);
    }

    public static void fpsBoost() { XLetxzXStyles.applyFpsBoost(Minecraft.getInstance()); }

    public static int hudOn() {
        int n = 0;
        for (String k : HudRenderer.KEYS) if (Config.get().hud.get(k).on) n++;
        return n;
    }

    public static int mixChanged() { return Config.get().mix.size(); }

    /** Rebuilds the generated pack from the saved texture choices and reloads (Home > Apply textures). */
    public static void applyTextures() {
        PacksPanel.syncMix();
        PacksPanel.dirty = false;
        Tweaks.rebuild(true);
    }

    public static void renderPresets(Object g, int x, int y, int w, int h, int mx, int my, int accent) {
        theme(accent);
        GuiGraphics gg = (GuiGraphics) g;
        Ui.begin(gg, Minecraft.getInstance().font, mx, my);
        PresetsPanel.render(x, y, w, h);
    }

    public static String[] fontNames() { return Ui.FONTS; }
    public static int fontIndex() { return Config.get().font; }
    public static void setFont(int i) { Config.get().font = i; Config.save(); }
    public static boolean fontFlag(int k) { Config c = Config.get(); return k == 0 ? c.fontBold : k == 1 ? c.fontItalic : c.fontUnderline; }
    public static void setFontFlag(int k, boolean v) {
        Config c = Config.get();
        if (k == 0) c.fontBold = v; else if (k == 1) c.fontItalic = v; else c.fontUnderline = v;
        Config.save();
    }
    public static void drawFontSample(Object g, int i, String s, int x, int y, int color) { Ui.sample((GuiGraphics) g, i, s, x, y, color); }
    public static int textColor() { return Config.get().text; }
    public static void setTextColor(int c) { Config.get().text = c; Config.save(); }
    public static void setMenuAlpha(int a) { Config.get().bgAlpha = Math.max(40, Math.min(255, a)); Config.save(); }
}
