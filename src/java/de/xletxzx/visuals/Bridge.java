package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Link between the XLetxzX Visual´s menu (de.xletxzx.visuals.menu) and the features in this package.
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
        de.xletxzx.visuals.menu.Config m = de.xletxzx.visuals.menu.Config.get();   // Settings > Colours & background
        if (m.panelCol != 0) { c.panel = 0xFF000000 | m.panelCol; c.bg = Ui.mix(c.panel, 0xFF000000, 0.45f); }
        c.text = m.textCol == 0 ? 0xFFFFFFFF : 0xFF000000 | m.textCol;
        c.radius = Math.round(m.corner / 3f);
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
    /** Closes Minecraft normally (same as "Quit Game"). */
    public static void updQuit() { Minecraft.getInstance().stop(); }

    /** True while the menu draws your skin preview: then fire, name tags, arrows ... are left out. */
    public static volatile boolean menuPreview;
    /** True while TXT shows the glint preview: armour is shown there even with "Hide armor" on. */
    public static volatile boolean glintPreview;
    /** True while the Hit Color page draws your skin "being hit". */
    public static volatile boolean hitPreview;

    public static void setMenuPreview(boolean on) { menuPreview = on; }

    //#if MC >= 1.21.9
    private static java.util.function.Supplier<net.minecraft.world.entity.player.PlayerSkin> skinLookup;
    //#else
    //$$ private static java.util.function.Supplier<net.minecraft.client.resources.PlayerSkin> skinLookup;
    //#endif
    //#if MC >= 26.1
    //$$ private static net.minecraft.client.model.Model.Simple skinWide, skinSlim;
    //#else
    private static net.minecraft.client.model.player.PlayerModel skinWide, skinSlim;
    //#endif
    private static net.minecraft.client.model.geom.ModelPart partsWide, partsSlim;

    private static void turn(net.minecraft.client.model.geom.ModelPart p, float x, float y, float z) { p.xRot = x; p.yRot = y; p.zRot = z; }

    /** Pose of the skin: t = seconds since the movement started (below 0 = stands still), headX / headY = where the head looks. */
    private static void pose(net.minecraft.client.model.geom.ModelPart r, float t, float headX, float headY) {
        float br = t < 0 ? 0 : (float) Math.sin(t * 1.9) * 0.035f, rest = t < 0 ? 0 : 0.07f;
        float rx = 0, rz = rest + br, lx = 0, lz = -rest - br, leg = 0, body = 0;
        if (t >= 0) {
            float c = t % 16f;
            float wave = part(c, 0.3f, 3.0f), walk = part(c, 5.0f, 9.0f), cheer = part(c, 11.5f, 14.0f);
            // waves with one arm
            rz += wave * (2.45f + 0.32f * (float) Math.sin(t * 9.5));
            // walks on the spot
            float st = (float) Math.sin(t * 6.2) * walk;
            leg = st * 0.75f; rx -= st * 0.7f; lx += st * 0.7f; body += st * 0.06f;
            // both arms up
            float up = cheer * (2.7f + 0.18f * (float) Math.sin(t * 11));
            rz += up; lz -= up;
        }
        turn(r.getChild("head"), headX, headY, 0);
        turn(r.getChild("body"), 0, body, 0);
        turn(r.getChild("right_arm"), rx, body, rz);
        turn(r.getChild("left_arm"), lx, body, lz);
        turn(r.getChild("right_leg"), leg, 0, t < 0 ? 0 : 0.03f);
        turn(r.getChild("left_leg"), -leg, 0, t < 0 ? 0 : -0.03f);
    }

    /** 0 outside of from - to, 1 inside, soft at both ends. */
    private static float part(float c, float from, float to) {
        float v = Math.max(0f, Math.min(1f, Math.min(c - from, to - c) / 0.35f));
        return v * v * (3 - 2 * v);
    }
    /** Your skin texture id and model: "namespace:path|slim" or "...|wide" (null when not known yet). */
    public static String skinInfo() {
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            //#if MC >= 1.21.9
            if (skinLookup == null) skinLookup = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
            net.minecraft.world.entity.player.PlayerSkin s = skinLookup.get();
            if (s == null) return null;
            return s.body().texturePath() + "|" + (s.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM ? "slim" : "wide");
            //#else
            //$$ if (skinLookup == null) skinLookup = mc.getSkinManager().lookupInsecure(mc.getGameProfile());
            //$$ net.minecraft.client.resources.PlayerSkin s = skinLookup.get();
            //$$ if (s == null) return null;
            //$$ return s.texture() + "|" + (s.model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM ? "slim" : "wide");
            //#endif
        } catch (Throwable t) { return null; }
    }

    /**
     * Your own Minecraft skin as a 3D model (also on the title screen, where there is no player yet).
     * gg = the GuiGraphics, box in screen pixels, rotX / rotY in degrees.
     */
    public static boolean drawSkin(Object gg, int x0, int y0, int x1, int y1, float rotX, float rotY) {
        return drawSkin((net.minecraft.client.gui.GuiGraphics) gg, x0, y0, x1, y1, rotX, rotY, 0.97f, -1f, 0f, 0f);
    }

    /** The same with movement (see pose); size = part of the box height your skin is high. */
    static boolean drawSkin(net.minecraft.client.gui.GuiGraphics g, int x0, int y0, int x1, int y1, float rotX, float rotY, float size, float t, float headX, float headY) {
        //#if MC >= 1.21.6
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            //#if MC >= 1.21.9
            if (skinLookup == null) skinLookup = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
            //#else
            //$$ if (skinLookup == null) skinLookup = mc.getSkinManager().lookupInsecure(mc.getGameProfile());
            //#endif
            Object s = skinLookup.get();
            net.minecraft.resources.Identifier tex = V.skinTexture(s);
            if (tex == null) return false;
            if (skinWide == null) {
                partsWide = mc.getEntityModels().bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER);
                partsSlim = mc.getEntityModels().bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM);
                //#if MC >= 26.1
                //$$ skinWide = new net.minecraft.client.model.Model.Simple(partsWide, net.minecraft.client.renderer.rendertype.RenderTypes::entityTranslucent);
                //$$ skinSlim = new net.minecraft.client.model.Model.Simple(partsSlim, net.minecraft.client.renderer.rendertype.RenderTypes::entityTranslucent);
                //#else
                skinWide = new net.minecraft.client.model.player.PlayerModel(partsWide, false);
                skinSlim = new net.minecraft.client.model.player.PlayerModel(partsSlim, true);
                //#endif
            }
            boolean slim = V.slim(s);
            pose(slim ? partsSlim : partsWide, t, headX, headY);
            float scale = size * (y1 - y0) / 2.125f;
            g.submitSkinRenderState(slim ? skinSlim : skinWide, tex, scale * V.menuZoom, rotX, rotY, -1.0625f, V.mz(x0), V.mz(y0), V.mz(x1), V.mz(y1));
            return true;
        } catch (Throwable e) {
            return false;
        }
        //#else
        //$$ return false;   // (1.21.4 cannot do this: the menu draws the flat skin instead)
        //#endif
    }
    /** Zoom key state from the Minecraft key binding (set by the menu every tick). */
    public static volatile boolean zoomDown;
    /** Display name of the zoom key binding, e.g. "C" or "Mouse Button 4". */
    public static volatile String zoomKeyName = "";

    /** The same for the second zoom key. */
    public static volatile boolean zoom2Down;
    public static volatile String zoom2KeyName = "";

    public static void setZoom2State(boolean down, String name) {
        zoom2Down = down;
        zoom2KeyName = name == null ? "" : name;
    }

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

    /** Settings > Colours & background. */
    public static void renderLook(Object g, int x, int y, int w, int h, int mx, int my, int accent) {
        theme(accent);
        Ui.begin((GuiGraphics) g, Minecraft.getInstance().font, mx, my);
        LookPanel.render(x, y, w, h);
    }
    public static void scrollLook(double amount) { LookPanel.scroll(amount); }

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

    /** Extras: back to the cards (tab / tile clicked), and the arrow keys + Enter there. */
    public static void extrasHome() { extras().goHome(); }
    public static boolean extrasKey(int key) { return extras().key(key); }
    /** Search under the icons: draws the results, returns what the menu has to open (null = nothing). */
    public static String renderSearch(Object g, int x, int y, int w, int h, int mx, int my, int accent, String q, boolean enter) {
        theme(accent);
        Ui.begin((GuiGraphics) g, Minecraft.getInstance().font, mx, my);
        return SearchPanel.render(x, y, w, h, q, enter);
    }
    public static void scrollSearch(double amount) { SearchPanel.scroll(amount); }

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

    /** True while the "everything in Protection is on" tip still has to be confirmed. */
    public static boolean protectTip() { return Config.get().privacy.tipVer < 3; }

    /** Confirm on the tip: Discord status, online counter and mod icons on. */
    public static void confirmProtect() {
        Config c = Config.get();
        c.privacy.icons = true;
        c.fx.discord = true;
        c.privacy.tipVer = 3;
        setOnlineCounter(true);   // also saves
    }

    /** Title screen: true = the XLetxzX one, false = Minecraft's own. */
    public static boolean cleanTitle() { return Config.get().cleanTitle; }
    public static void setCleanTitle(boolean on) { Config.get().cleanTitle = on; Config.save(); }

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
    /** True in the Owner jar (marker file), also without an owner key. */
    public static boolean ownerBuild() { return OnlineCounter.ownerBuild(); }
    public static int onlineCount() { return OnlineCounter.online(); }
    public static int onlineTotal() { return OnlineCounter.total(); }
    public static int onlineAllTime() { return OnlineCounter.allTime(); }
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
        if (on) XLetxzXVisuals.forceEnglish(Minecraft.getInstance());
    }

    public static int menuAlpha() { return Config.get().bgAlpha; }

    public static String language() { return Minecraft.getInstance().options.languageCode; }

    public static void setLanguage(String code) {
        Config.get().fx.forceEnglish = "en_us".equals(code);
        Config.save();
        XLetxzXVisuals.setLang(Minecraft.getInstance(), code);
    }

    public static int perfLevel() { return Config.get().perf.level; }
    public static void clearPerfLevel() { Config.get().perf.level = 0; Config.save(); }
    public static void fpsBoost() { XLetxzXVisuals.applyFpsBoost(Minecraft.getInstance()); }

    public static int hudOn() {
        int n = 0;
        for (String k : HudRenderer.KEYS) if (Config.get().hud.get(k).on) n++;
        return n;
    }

    /** Everything that is on: "name TAB page TAB HUD key". */
    public static String[] modulesOn() { return extras().active(); }
    public static void openExtras(int page, String hudKey) { extras().open(page, hudKey); }

    /** TXT: choices that are only previewed, and using them now. */
    public static int mixPending() { return PacksPanel.pending(); }
    public static void applyPending() { packs().commit(); }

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
    public static int textColor() { int t = de.xletxzx.visuals.menu.Config.get().textCol; return t == 0 ? 0xFFFFFFFF : t; }
    public static void setTextColor(int c) { de.xletxzx.visuals.menu.Config.get().textCol = c == 0xFFFFFFFF ? 0 : c; de.xletxzx.visuals.menu.Config.save(); }
    public static void setMenuAlpha(int a) { Config.get().bgAlpha = Math.max(25, Math.min(255, a)); Config.save(); }
}
