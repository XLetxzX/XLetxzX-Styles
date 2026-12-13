package de.xletxzx.visuals;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.phys.Vec3;

/**
 * Version bridge: the few things Minecraft does differently in 1.21.4 / 1.21.8 / 1.21.11 / 26.2.
 * The rest of the mod calls these, so its code is the same for every version.
 * (Lines between //#if and //#endif are only used in the versions the condition names.)
 */
public final class V {
    private V() {}

    /** The open screen (null = in game). */
    public static Screen screen(Minecraft mc) {
        //#if MC >= 26.1
        //$$ return mc.gui.screen();
        //#else
        return mc.screen;
        //#endif
    }

    public static void setScreen(Minecraft mc, Screen s) {
        //#if MC >= 26.1
        //$$ mc.gui.setScreen(s);
        //#else
        mc.setScreen(s);
        //#endif
    }

    /** F1: the HUD is hidden. */
    public static boolean hideGui(Minecraft mc) {
        //#if MC >= 26.1
        //$$ return mc.gui.hud.isHidden();
        //#else
        return mc.options.hideGui;
        //#endif
    }

    public static void setHideGui(Minecraft mc, boolean hide) {
        //#if MC >= 26.1
        //$$ if (mc.gui.hud.isHidden() != hide) mc.gui.hud.toggle();
        //#else
        mc.options.hideGui = hide;
        //#endif
    }

    public static Camera camera(Minecraft mc) {
        //#if MC >= 26.1
        //$$ return mc.gameRenderer.mainCamera();
        //#else
        return mc.gameRenderer.getMainCamera();
        //#endif
    }

    public static Vec3 pos(Camera c) {
        //#if MC >= 1.21.8
        return c.position();
        //#else
        //$$ return c.getPosition();
        //#endif
    }

    /** Camera position of this frame. */
    public static Vec3 camPos(Minecraft mc) { return pos(camera(mc)); }

    /** Loading overlay (resource reload), null when none. */
    public static net.minecraft.client.gui.screens.Overlay overlay(Minecraft mc) {
        //#if MC >= 26.1
        //$$ return mc.gui.overlay();
        //#else
        return mc.getOverlay();
        //#endif
    }

    /** A font for Style.withFont(...). */
    //#if MC >= 1.21.9
    public static net.minecraft.network.chat.FontDescription font(net.minecraft.resources.Identifier id) { return new net.minecraft.network.chat.FontDescription.Resource(id); }
    //#else
    //$$ public static net.minecraft.resources.Identifier font(net.minecraft.resources.Identifier id) { return id; }
    //#endif

    /** Is this player skin the slim (Alex) model? s = the PlayerSkin of this version. */
    public static boolean slim(Object s) {
        //#if MC >= 1.21.9
        return s instanceof net.minecraft.world.entity.player.PlayerSkin p && p.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        //#else
        //$$ return s instanceof net.minecraft.client.resources.PlayerSkin p && p.model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        //#endif
    }

    /** Skin texture of a PlayerSkin of this version. */
    public static net.minecraft.resources.Identifier skinTexture(Object s) {
        //#if MC >= 1.21.9
        return s instanceof net.minecraft.world.entity.player.PlayerSkin p ? p.body().texturePath() : null;
        //#else
        //$$ return s instanceof net.minecraft.client.resources.PlayerSkin p ? p.texture() : null;
        //#endif
    }

    /** Selected hotbar slot (0..8). */
    public static int selectedSlot(net.minecraft.world.entity.player.Inventory inv) {
        //#if MC >= 1.21.5
        return inv.getSelectedSlot();
        //#else
        //$$ return inv.selected;
        //#endif
    }

    /** Minecraft's own Options screen. */
    public static Screen optionsScreen(Screen parent, Minecraft mc) {
        //#if MC >= 26.1 && MC < 26.3
        //$$ return new net.minecraft.client.gui.screens.options.OptionsScreen(parent, mc.options, mc.level != null);
        //#else
        return new net.minecraft.client.gui.screens.options.OptionsScreen(parent, mc.options);
        //#endif
    }

    /** Part of the current tick that has passed (0..1), for smooth positions. */
    public static float partial(Minecraft mc) { return mc.getDeltaTracker().getGameTimeDeltaPartialTick(true); }

    public static net.minecraft.client.gui.components.toasts.ToastManager toasts(Minecraft mc) {
        //#if MC >= 26.1
        //$$ return mc.gui.toastManager();
        //#else
        return mc.getToastManager();
        //#endif
    }

    /** Name of the graphics card. */
    public static String gpuName() {
        //#if MC >= 26.1
        //$$ return com.mojang.blaze3d.systems.RenderSystem.getDevice().getDeviceInfo().name();
        //#elif MC >= 1.21.5
        return com.mojang.blaze3d.systems.RenderSystem.getDevice().getRenderer();
        //#else
        //$$ return org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
        //#endif
    }

    /** Time of day in ticks (day count = / 24000). */
    public static long dayTime(net.minecraft.world.level.Level level) {
        //#if MC >= 26.1
        //$$ return level.getOverworldClockTime();
        //#else
        return level.getDayTime();
        //#endif
    }

    /** Builds all chunks again (after a light / AO change). */
    public static void reloadChunks(Minecraft mc) {
        if (mc.levelRenderer == null) return;
        //#if MC >= 26.1
        //$$ if (mc.level != null) mc.levelRenderer.invalidateCompiledGeometry(mc.level, mc.options, camera(mc), mc.getBlockColors());
        //#else
        mc.levelRenderer.allChanged();
        //#endif
    }

    /** A message for the player: in the chat, or (overlay) above the hotbar. */
    public static void msg(net.minecraft.world.entity.player.Player p, net.minecraft.network.chat.Component c, boolean overlay) {
        if (p == null) return;
        //#if MC >= 26.1
        //$$ if (overlay) p.sendOverlayMessage(c); else p.sendSystemMessage(c);
        //#else
        p.displayClientMessage(c, overlay);
        //#endif
    }

    // ------------------------------------------------------------------ world drawing
    /** Geometry for one render type, in camera-relative coordinates. */
    public interface Geo { void draw(com.mojang.blaze3d.vertex.PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer vc); }

    /**
     * Draws world geometry during a Fabric world-render event. ctx is that event's context
     * (WorldRenderContext / LevelRenderContext - its type is different in every version).
     */
    public static void drawWorld(Object ctx, net.minecraft.client.renderer.rendertype.RenderType rt, Geo g) {
        //#if MC >= 26.1
        //$$ var c = (net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext) ctx;
        //$$ if (c.poseStack() == null || c.submitNodeCollector() == null) return;
        //$$ c.submitNodeCollector().submitCustomGeometry(c.poseStack(), rt, g::draw);
        //#elif MC >= 1.21.11
        var c = (net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext) ctx;
        if (c.matrices() == null || c.consumers() == null) return;
        g.draw(c.matrices().last(), c.consumers().getBuffer(rt));
        //#else
        //$$ var c = (net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext) ctx;
        //$$ if (c.matrixStack() == null || c.consumers() == null) return;
        //$$ g.draw(c.matrixStack().last(), c.consumers().getBuffer(rt));
        //#endif
    }

    /** Blurs everything drawn so far (the game behind the menu). Nothing in versions that cannot do it here. */
    public static void blur(net.minecraft.client.gui.GuiGraphics g) {
        //#if MC >= 1.21.6 && MC < 26.1
        try { g.blurBeforeThisStratum(); } catch (Throwable ignored) {}   // only one blur per frame is allowed
        //#endif
    }

    // ------------------------------------------------------------------ menu size
    /** The menu is drawn this much smaller than the GUI scale (full screen, 1 = not). Only set while the menu is open. */
    public static float menuZoom = 1f;

    /** Menu coordinate -> GUI coordinate: player pictures ignore the zoom of the menu, so they get finished numbers. */
    public static int mz(int v) { return Math.round(v * menuZoom); }

    /** Your player in the menu, looking at the mouse (box, size and mouse in menu coordinates). */
    public static void menuPlayer(net.minecraft.client.gui.GuiGraphics g, int x1, int y1, int x2, int y2, int size, float yOff,
                                  float mx, float my, net.minecraft.world.entity.LivingEntity e) {
        float z = menuZoom;
        g.pose().pushMatrix();
        try {
            if (z != 1f) g.pose().scale(1f / z, 1f / z);
            net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(
                g, mz(x1), mz(y1), mz(x2), mz(y2), Math.max(1, mz(size)), yOff, mx * z, my * z, e);
        } finally { g.pose().popMatrix(); }
    }

    /** Opens a web address in the browser. */
    public static void openUri(String uri) {
        //#if MC >= 26.3
        //$$ com.mojang.blaze3d.Blaze3D.openUri(java.net.URI.create(uri));
        //#else
        net.minecraft.util.Util.getPlatform().openUri(uri);
        //#endif
    }

    /** Opens a folder or a file. */
    public static void openPath(java.nio.file.Path p) {
        //#if MC >= 26.3
        //$$ com.mojang.blaze3d.Blaze3D.openPath(p);
        //#else
        net.minecraft.util.Util.getPlatform().openPath(p);
        //#endif
    }

    /** Minecraft's "do you want to open this link" screen. */
    public static void confirmLink(Screen parent, String uri) {
        //#if MC >= 26.3
        //$$ net.minecraft.client.gui.screens.ConfirmLinkScreen.confirmLinkNow(parent, java.net.URI.create(uri));
        //#else
        net.minecraft.client.gui.screens.ConfirmLinkScreen.confirmLinkNow(parent, uri);
        //#endif
    }

    /** GLFW window handle. */
    public static long window(Minecraft mc) {
        //#if MC >= 1.21.9
        return mc.getWindow().handle();
        //#else
        //$$ return mc.getWindow().getWindow();
        //#endif
    }
}
