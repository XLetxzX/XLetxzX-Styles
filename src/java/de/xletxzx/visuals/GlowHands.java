package de.xletxzx.visuals;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Glow Hands: a glowing line around the items and blocks in your own hands (first person, only your screen).
 *
 * Minecraft's own outline technique is used: the held item is also drawn as a flat shape into the outline picture,
 * then assets/xletxzx_visuals/post_effect/hand_glow.json turns the shape into a line with a glow, and Minecraft puts
 * that picture over the game. The order in one frame:
 *   color()      while the hands are drawn: which colour the shape of this item gets (0 = none)
 *   flush()      hands are done: outlines of the world are shown first, the picture is emptied, the shapes go in
 *   finish()     right before Minecraft shows the picture: shape -> line + glow
 *   clean()      afterwards: the picture is emptied again
 */
public final class GlowHands {
    private GlowHands() {}

    private static boolean drawn, pending, inside, failed, said;
    private static com.mojang.blaze3d.resource.CrossFrameResourcePool pool;

    private static void fail(Throwable t) {
        failed = true; drawn = pending = inside = false;
        System.err.println("[XLetxzX] glow hands not available: " + t);
    }

    /** Colour of the line around the item in this hand, 0 = no line. */
    public static int color(ItemDisplayContext ctx, net.minecraft.world.item.ItemStack st) {
        if (failed) return 0;
        Config.GlowH g = Config.get().glowH;
        if (g == null || !g.on || ctx == null || st == null || st.isEmpty()) return 0;
        boolean right = ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        if (!right && ctx != ItemDisplayContext.FIRST_PERSON_LEFT_HAND) return 0;
        boolean main = right == (Minecraft.getInstance().options.mainHand().get() == HumanoidArm.RIGHT);
        if (!(main ? g.main : g.off)) return 0;
        Config.GlowItem it = g.items == null || g.items.isEmpty() ? null : g.items.get(DropTweaks.key(st));
        if (it == null && (g.onlyPicked || !g.shield && ThirdItem.isShield(st))) return 0;   // a picked shield glows always
        drawn = true;
        boolean own = it != null && it.own;
        int side = right ? 1 : 0;
        LINE[side] = Math.max(1, Math.min(8, own ? it.width : g.width));
        GLOW[side] = Math.max(0, Math.min(16, own ? it.glow : g.glow));
        if (!own) return now(g, main ? 0 : 1);
        return 0xFF000000 | Tone.rgb(ExtrasPanel.GLOWH, it.rainbow ? rainbow(it.speed, main ? 0 : 1) : it.color);
    }

    /** Line and glow in pixels of the item in the left (0) and the right hand (1). */
    private static final int[] LINE = {3, 3}, GLOW = {9, 9};

    private static int rainbow(int speed, int hand) { return Ui.hsv((float) ((System.currentTimeMillis() / 1000.0 * speed / 250.0 + hand * 0.12) % 1.0), 0.75f, 1f); }

    /** The colour right now (rainbow changes over time); hand 1 = the other hand, a little further in the rainbow. */
    static int now(Config.GlowH g, int hand) {
        int c = g.rainbow ? rainbow(g.speed, hand)
            : hand == 1 && g.two ? g.color2 : g.color;
        return 0xFF000000 | Tone.rgb(ExtrasPanel.GLOWH, c);
    }

    private static boolean own;

    //#if MC >= 1.21.11 && MC < 26.1
    /** 1.21.11: the fast way (GlowFast) - only small boxes around the items, nothing over the whole screen. */
    private static boolean FAST = true;
    /** The world's outline picture must be emptied before the shapes go in (at the start and after the world used it). */
    private static boolean dirty = true;
    //#else
    //$$ private static final boolean FAST = false;
    //#endif

    public static boolean capturing() {
        //#if MC >= 1.21.11 && MC < 26.1
        return GlowFast.capturing;
        //#else
        //$$ return false;
        //#endif
    }

    //#if MC >= 1.21.11 && MC < 26.1
    public static void capture(com.mojang.blaze3d.vertex.MeshData mesh, com.mojang.blaze3d.vertex.VertexFormat fmt) {
        try { GlowFast.capture(mesh, fmt); } catch (Throwable e) { GlowFast.capturing = false; fail(e); }
    }

    private static boolean worldGlows(Minecraft mc) {
        try { return ((de.xletxzx.visuals.mixin.GlowLevelAccess) mc.levelRenderer).xletxzx$state().haveGlowingEntities; }
        catch (Throwable e) { return true; }   // not known: the safe way
    }
    //#endif

    /**
     * Minecraft only hands out its outline picture while it draws the world; afterwards entityOutlineTarget() is null and
     * everything meant for it lands on the screen itself. While this is true GlowHandShowMixin hands it out anyway.
     */
    public static boolean own() { return own; }

    public static RenderTarget target() {
        //#if MC >= 26.3
        //$$ return ((de.xletxzx.visuals.mixin.GlowOutlineAccess) Minecraft.getInstance().levelRenderer).xletxzx$outline();
        //#else
        boolean old = own;
        own = true;
        try { return Minecraft.getInstance().levelRenderer.entityOutlineTarget(); } finally { own = old; }
        //#endif
    }

    /** Empties the outline picture. The colour of the empty part tells the shader how wide the line and the glow are. */
    private static void clear(RenderTarget t, int r, int g, int b) {
        //#if MC >= 26.1
        //$$ com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder().clearColorTexture(t.getColorTexture(), new org.joml.Vector4f(r / 255f, g / 255f, b / 255f, 0f));
        //#elif MC >= 1.21.5
        com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder().clearColorTexture(t.getColorTexture(), (r << 16) | (g << 8) | b);
        //#else
        //$$ t.setClearColor(r / 255f, g / 255f, b / 255f, 0f);
        //$$ t.clear();
        //$$ t.setClearColor(0f, 0f, 0f, 0f);
        //$$ Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        //#endif
    }

    /** The hands are drawn: their shapes go into the (emptied) outline picture. shapes = draws them. */
    public static void flush(Runnable shapes) {
        if (!drawn || failed) return;
        drawn = false;
        try {
            RenderTarget t = target();
            if (t == null) throw new IllegalStateException("no outline picture");   // never draw the plain shapes on the screen
            //#if MC >= 1.21.11 && MC < 26.1
            if (FAST) {
                Minecraft mc = Minecraft.getInstance();
                // only when something in the world glows, its outline picture has to be shown first and emptied
                if (worldGlows(mc)) {
                    inside = true;
                    try { mc.levelRenderer.doEntityOutline(); } finally { inside = false; }
                    dirty = true;
                }
                if (dirty || pending) { clear(t, 0, 0, 0); dirty = false; }   // (pending: the last picture was never shown)
                GlowFast.begin(t);
                pending = true;
                own = true;
                GlowFast.capturing = true;
                try { shapes.run(); } finally { own = false; GlowFast.capturing = false; }
                return;
            }
            //#endif
            inside = true;
            //#if MC >= 26.3
            //$$ try { Minecraft.getInstance().levelRenderer.blitEntityOutline(); } finally { inside = false; }
            //#else
            try { Minecraft.getInstance().levelRenderer.doEntityOutline(); } finally { inside = false; }   // glowing things of the world
            //#endif
            clear(t, Math.max(LINE[0], LINE[1]), Math.max(GLOW[0], GLOW[1]), 0);
            pending = true;
            own = true;
            try { shapes.run(); } finally { own = false; }
        } catch (Throwable e) { fail(e); }
    }

    /** Minecraft is about to show the outline picture. True = the line of the hands is in it and has to be shown. */
    public static boolean finish() {
        if (!pending || inside || failed) return false;
        finishNow();
        return !failed;
    }

    private static void finishNow() {
        try {
            Minecraft mc = Minecraft.getInstance();
            //#if MC >= 1.21.11 && MC < 26.1
            if (FAST) {
                if (!GlowFast.run(target(), LINE, GLOW)) {
                    // shapes were drawn but no box was found: never show them as they are - from now on the old way
                    clear(target(), 0, 0, 0);
                    pending = false;
                    FAST = false;
                    System.err.println("[XLetxzX] glow hands: no item boxes found, using the slower way");
                    return;
                }
                if (!said) { said = true; System.out.println("[XLetxzX] glow hands: first picture drawn (fast way, " + target().width + " x " + target().height + ")"); }
                return;
            }
            //#endif
            PostChain chain = mc.getShaderManager().getPostChain(Identifier.fromNamespaceAndPath("xletxzx_visuals", "hand_glow"), LevelTargetBundle.MAIN_TARGETS);
            if (chain == null) throw new IllegalStateException("effect file missing");
            if (pool == null) pool = new com.mojang.blaze3d.resource.CrossFrameResourcePool(3);
            //#if MC < 1.21.5
            //$$ com.mojang.blaze3d.systems.RenderSystem.disableBlend();
            //$$ com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
            //$$ com.mojang.blaze3d.systems.RenderSystem.resetTextureMatrix();
            //#endif
            chain.process(target(), pool);
            pool.endFrame();
            if (!said) { said = true; System.out.println("[XLetxzX] glow hands: first picture drawn (" + target().width + " x " + target().height + ")"); }
            //#if MC < 1.21.5
            //$$ mc.getMainRenderTarget().bindWrite(true);
            //#endif
        } catch (Throwable e) {
            try { clear(target(), 0, 0, 0); } catch (Throwable ignored) {}   // never the plain shapes on the screen
            fail(e);
        }
    }

    /** The picture was shown: nothing of it may stay for the next frame. */
    public static void clean() {
        if (!pending || inside) return;
        pending = false;
        //#if MC >= 1.21.11 && MC < 26.1
        if (FAST) {
            try { GlowFast.empty(target()); } catch (Throwable e) { dirty = true; try { clear(target(), 0, 0, 0); } catch (Throwable ignored) {} fail(e); }
            return;
        }
        //#endif
        try { clear(target(), 0, 0, 0); } catch (Throwable e) { fail(e); }
    }
}
