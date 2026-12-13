package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.function.Consumer;

/**
 * FPS: the HUD (modules, scoreboard, second chat ...) is worked out only some times a second, not in every single frame.
 * In between its finished parts (boxes, prepared texts, item models) are handed to Minecraft again as they are. That
 * also skips Minecraft's search "what lies above what", which costs a lot with many small parts on the screen.
 * A pressed key or mouse button always updates it at once. Only while playing: in menus everything is drawn normally.
 */
public final class HudCache {
    private HudCache() {}

    private static boolean broken;

    //#if MC >= 1.21.11 && MC < 26.1
    /** Parts that may be drawn together; every next layer lies above the one before. */
    private static final class Layer {
        final java.util.List<net.minecraft.client.gui.render.state.GuiElementRenderState> shapes = new java.util.ArrayList<>();
        final java.util.List<net.minecraft.client.gui.render.state.GuiItemRenderState> items = new java.util.ArrayList<>();
        final java.util.List<net.minecraft.client.gui.render.state.GuiTextRenderState> texts = new java.util.ArrayList<>();
        final java.util.List<net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState> pictures = new java.util.ArrayList<>();
        final java.util.List<net.minecraft.client.gui.navigation.ScreenRectangle> bounds = new java.util.ArrayList<>();
    }

    /** Takes the place of Minecraft's list while the HUD is drawn and remembers everything in layers. */
    private static final class Recorder extends net.minecraft.client.gui.render.state.GuiRenderState {
        final java.util.List<Layer> layers = new java.util.ArrayList<>();
        private int floor;   // a new stratum starts here: nothing goes below it any more

        /** The layer for something with these bounds: right above the highest thing it touches (like Minecraft does it). */
        private Layer at(net.minecraft.client.gui.navigation.ScreenRectangle b) {
            if (b == null) return null;
            int put = floor;
            search:
            for (int i = layers.size() - 1; i >= floor; i--)
                for (net.minecraft.client.gui.navigation.ScreenRectangle o : layers.get(i).bounds) if (o.intersects(b)) { put = i + 1; break search; }
            while (layers.size() <= put) layers.add(new Layer());
            Layer l = layers.get(put);
            l.bounds.add(b);
            return l;
        }

        @Override public void submitGuiElement(net.minecraft.client.gui.render.state.GuiElementRenderState s) { Layer l = at(s.bounds()); if (l != null) l.shapes.add(s); }
        @Override public void submitItem(net.minecraft.client.gui.render.state.GuiItemRenderState s) { Layer l = at(s.bounds()); if (l != null) l.items.add(s); }
        @Override public void submitText(net.minecraft.client.gui.render.state.GuiTextRenderState s) { Layer l = at(s.bounds()); if (l != null) l.texts.add(s); }
        @Override public void submitPicturesInPictureState(net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState s) { Layer l = at(s.bounds()); if (l != null) l.pictures.add(s); }
        @Override public void nextStratum() { if (layers != null) floor = layers.size(); else super.nextStratum(); }   // (null: called by the constructor)
    }

    private static Recorder last;
    private static long at;
    private static int key;

    /** Changes with everything you press and with the size of the screen: then the HUD is worked out again at once. */
    private static int key(Minecraft mc, GuiGraphics g) {
        var o = mc.options;
        int k = (o.keyUp.isDown() ? 1 : 0) | (o.keyLeft.isDown() ? 2 : 0) | (o.keyDown.isDown() ? 4 : 0) | (o.keyRight.isDown() ? 8 : 0)
            | (o.keyJump.isDown() ? 16 : 0) | (o.keyAttack.isDown() ? 32 : 0) | (o.keyUse.isDown() ? 64 : 0) | (o.keyShift.isDown() ? 128 : 0) | (o.keySprint.isDown() ? 256 : 0);
        return ((k * 31 + g.guiWidth()) * 31 + g.guiHeight()) * 31 + V.selectedSlot(mc.player.getInventory());
    }

    private static boolean identity(org.joml.Matrix3x2fc m) {
        return m.m00() == 1f && m.m11() == 1f && m.m01() == 0f && m.m10() == 0f && m.m20() == 0f && m.m21() == 0f;
    }
    //#endif

    static void draw(GuiGraphics g, Consumer<GuiGraphics> hud) {
        //#if MC >= 1.21.11 && MC < 26.1
        Minecraft mc = Minecraft.getInstance();
        int rate = Config.get().perf.hudRate;
        // menus, loading (fonts may be thrown away there) and "every frame": the normal way
        if (broken || rate > 60 || mc.player == null || V.screen(mc) != null || V.overlay(mc) != null || !identity(g.pose())) {
            last = null;
            hud.accept(g);
            return;
        }
        try {
            long now = System.currentTimeMillis();
            int k = key(mc, g);
            if (last == null || k != key || now - at >= 1000 / Math.max(5, rate) || now < at) {
                Recorder r = new Recorder();
                hud.accept(new GuiGraphics(mc, r, 0, 0));
                last = r; at = now; key = k;
            }
        } catch (Throwable t) {
            fail(t);
            hud.accept(g);
            return;
        }
        try { hand(((de.xletxzx.visuals.mixin.GuiStateAccess) (Object) g).xletxzx$state(), last); } catch (Throwable t) { fail(t); }
        //#else
        //$$ hud.accept(g);
        //#endif
    }

    private static void fail(Throwable t) {
        broken = true;   // from now on the normal way
        System.err.println("[XLetxzX] quick HUD not available: " + t);
    }

    //#if MC >= 1.21.11 && MC < 26.1
    /** Hands the finished parts to Minecraft: every layer gets its own level, so nothing has to be searched. */
    private static void hand(net.minecraft.client.gui.render.state.GuiRenderState st, Recorder r) {
        if (r.layers.isEmpty()) return;
        var access = (de.xletxzx.visuals.mixin.GuiStrataAccess) st;
        for (Layer l : r.layers) {
            st.nextStratum();
            java.util.List<?> strata = access.xletxzx$strata();
            var node = (de.xletxzx.visuals.mixin.GuiNodeAccess) strata.get(strata.size() - 1);
            for (var s : l.shapes) node.xletxzx$shape(s);
            for (var s : l.items) { st.getItemModelIdentities().add(s.itemStackRenderState().getModelIdentity()); node.xletxzx$item(s); }
            for (var s : l.texts) node.xletxzx$text(s);
            for (var s : l.pictures) node.xletxzx$picture(s);
        }
        st.nextStratum();   // what Minecraft draws after it lies above
    }

    private static long glintAt;
    private static boolean glint = true;
    /** Once per frame: may the shine of enchanted items in the hotbar / HUD move in this frame? */
    public static void glintFrame() {
        Minecraft mc = Minecraft.getInstance();
        int rate = Config.get().perf.hudRate;
        if (rate > 60 || V.screen(mc) != null || V.overlay(mc) != null) { glint = true; return; }
        long now = System.currentTimeMillis();
        glint = now - glintAt >= 1000 / Math.max(5, rate) || now < glintAt;
        if (glint) glintAt = now;
    }
    public static boolean glint() { return glint; }
    //#endif
}
