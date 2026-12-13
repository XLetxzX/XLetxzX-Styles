//#file MC < 1.21.6
package de.xletxzx.visuals;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Minecraft 1.21.4 only: the GUI still uses a 3D PoseStack. This gives it the 2D methods of the newer
 * Matrix3x2fStack (pushMatrix, translate(x, y) ...), so the drawing code is the same for every version.
 * (versions/1.21.4/swaps.txt turns "g.pose()" into "GuiPose.of(g)".)
 */
public final class GuiPose {
    private final PoseStack ps;
    private GuiPose(PoseStack ps) { this.ps = ps; }

    public static GuiPose of(GuiGraphics gfx) { return new GuiPose(gfx.pose()); }

    public GuiPose pushMatrix() { ps.pushPose(); return this; }
    public GuiPose popMatrix() { ps.popPose(); return this; }
    public GuiPose translate(float x, float y) { ps.translate(x, y, 0f); return this; }
    public GuiPose scale(float x, float y) { ps.scale(x, y, 1f); return this; }
    public GuiPose scale(float s) { ps.scale(s, s, 1f); return this; }
    public GuiPose rotate(float radians) { ps.mulPose(com.mojang.math.Axis.ZP.rotation(radians)); return this; }
    public GuiPose mul(org.joml.Matrix3x2fc m) {
        org.joml.Matrix4f m4 = new org.joml.Matrix4f(
            m.m00(), m.m01(), 0f, 0f,
            m.m10(), m.m11(), 0f, 0f,
            0f, 0f, 1f, 0f,
            m.m20(), m.m21(), 0f, 1f);
        ps.last().pose().mul(m4);
        return this;
    }
    public PoseStack stack() { return ps; }
}
