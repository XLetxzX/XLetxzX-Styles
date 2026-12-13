//#file MC >= 1.21.11 && MC < 26.1
package de.xletxzx.visuals;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.OptionalInt;

/**
 * Glow Hands, the fast way (Minecraft 1.21.11): the line and the glow are only worked out inside two small boxes around
 * the held items (one per half of the screen), not over the whole screen. The boxes come from the item shapes themselves,
 * read while Minecraft draws them (GlowHandMeshMixin).
 */
final class GlowFast {
    private GlowFast() {}

    /** True while the item shapes of the hands are drawn: their corners make the boxes. */
    static boolean capturing;

    /** Boxes in screen pixels, from the bottom: left half {x0, y0, x1, y1}, right half {x0, y0, x1, y1}. */
    private static final float[] BOX = new float[8];
    private static int w, h;
    private static final Matrix4f M = new Matrix4f();
    private static final Vector4f V = new Vector4f();

    /** The boxes that have to be emptied again after Minecraft showed the picture. */
    private static final int[][] SHOWN = new int[2][];

    private static RenderPipeline pipeH, pipeV, pipeZero;
    private static TextureTarget swap;
    /** Line and glow of the left and the right half (each hand can have its own). */
    private static final GpuBuffer[] PARAMS = new GpuBuffer[2];
    private static final int[] KEYS = {-1, -1};

    private static void params(int s, int line, int glow) {
        int key = line * 100 + glow;
        if (PARAMS[s] != null && key == KEYS[s]) return;
        if (PARAMS[s] != null) PARAMS[s].close();
        ByteBuffer b = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder());
        b.putFloat(0, line).putFloat(4, glow);
        PARAMS[s] = RenderSystem.getDevice().createBuffer(() -> "xletxzx glow hands", GpuBuffer.USAGE_UNIFORM, b);
        KEYS[s] = key;
    }

    static void begin(RenderTarget t) {
        w = t.width; h = t.height;
        for (int s = 0; s < 2; s++) { BOX[s * 4] = BOX[s * 4 + 1] = Float.MAX_VALUE; BOX[s * 4 + 2] = BOX[s * 4 + 3] = -Float.MAX_VALUE; }
        // the projection of the hands: field of view 70, like Minecraft uses for them (small differences: the boxes have room)
        M.setPerspective((float) Math.toRadians(70.0 * Zoom.handFactor()), w / (float) Math.max(1, h), 0.05f, 100f).mul(RenderSystem.getModelViewMatrix());
    }

    /** The corners of one batch of item shapes. */
    static void capture(MeshData mesh, VertexFormat fmt) {
        ByteBuffer vb = mesh.vertexBuffer();
        int stride = fmt.getVertexSize(), base = vb.position(), n = stride <= 0 ? 0 : vb.remaining() / stride;
        for (int i = 0; i < n; i++) {
            int o = base + i * stride;
            V.set(vb.getFloat(o), vb.getFloat(o + 4), vb.getFloat(o + 8), 1f);
            M.transform(V);
            if (V.w < 0.01f) continue;
            float x = (V.x / V.w * 0.5f + 0.5f) * w, y = (V.y / V.w * 0.5f + 0.5f) * h;
            int s = x < w / 2f ? 0 : 4;
            BOX[s] = Math.min(BOX[s], x); BOX[s + 1] = Math.min(BOX[s + 1], y);
            BOX[s + 2] = Math.max(BOX[s + 2], x); BOX[s + 3] = Math.max(BOX[s + 3], y);
        }
    }

    private static RenderPipeline pipe(String name, boolean input) {
        RenderPipeline.Builder b = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("xletxzx_visuals", "pipeline/" + name))
            .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("xletxzx_visuals", "post/" + name));
        if (input) b = b.withSampler("InSampler").withUniform("HandGlow", UniformType.UNIFORM_BUFFER);
        return b.build();
    }

    private static int[] box(int s, int grow, int growY) {
        if (BOX[s * 4] > BOX[s * 4 + 2]) return null;
        int x0 = Math.max(0, (int) Math.floor(BOX[s * 4]) - grow), y0 = Math.max(0, (int) Math.floor(BOX[s * 4 + 1]) - grow - growY);
        int x1 = Math.min(w, (int) Math.ceil(BOX[s * 4 + 2]) + grow), y1 = Math.min(h, (int) Math.ceil(BOX[s * 4 + 3]) + grow + growY);
        return x1 <= x0 || y1 <= y0 ? null : new int[]{x0, y0, x1 - x0, y1 - y0};
    }

    /** Shapes -> line + glow, only inside the boxes. False = nothing was held. */
    static boolean run(RenderTarget t, int[] line, int[] glow) {
        int r = Math.max(line[0] + glow[0], line[1] + glow[1]), margin = r + 48;   // 48 pixels room: the boxes use the usual hand projection, an item may stick out a little
        int[] v0 = box(0, margin, 0), v1 = box(1, margin, 0);
        SHOWN[0] = v0; SHOWN[1] = v1;
        if (v0 == null && v1 == null) return false;
        int[] h0 = box(0, margin, r), h1 = box(1, margin, r);
        if (pipeH == null) { pipeH = pipe("hand_glow2_h", true); pipeV = pipe("hand_glow2_v", true); pipeZero = pipe("hand_glow_zero", false); }
        if (swap == null) swap = new TextureTarget("xletxzx glow hands", t.width, t.height, false);
        else if (swap.width != t.width || swap.height != t.height) swap.resize(t.width, t.height);
        for (int s = 0; s < 2; s++) params(s, line[s], glow[s]);
        var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        CommandEncoder enc = RenderSystem.getDevice().createCommandEncoder();
        try (RenderPass p = enc.createRenderPass(() -> "xletxzx glow hands 1", swap.getColorTextureView(), OptionalInt.empty())) {
            p.setPipeline(pipeH);
            RenderSystem.bindDefaultUniforms(p);
            p.bindTexture("InSampler", t.getColorTextureView(), sampler);
            draw(p, h0, h1);
        }
        try (RenderPass p = enc.createRenderPass(() -> "xletxzx glow hands 2", t.getColorTextureView(), OptionalInt.empty())) {
            p.setPipeline(pipeV);
            RenderSystem.bindDefaultUniforms(p);
            p.bindTexture("InSampler", swap.getColorTextureView(), sampler);
            draw(p, v0, v1);
        }
        return true;
    }

    private static void draw(RenderPass p, int[] left, int[] right) {
        // the boxes may overlap in the middle: each one stays in its own half there, so its line keeps its own width
        if (left != null && right != null && left[0] + left[2] > right[0]) {
            int mid = Math.max(right[0] + 1, Math.min(left[0] + left[2] - 1, w / 2));
            left = new int[]{left[0], left[1], Math.max(1, mid - left[0]), left[3]};
            right = new int[]{mid, right[1], Math.max(1, right[0] + right[2] - mid), right[3]};
        }
        int[][] b = {left, right};
        for (int s = 0; s < 2; s++) if (b[s] != null) {
            p.setUniform("HandGlow", PARAMS[s]);
            p.enableScissor(b[s][0], b[s][1], b[s][2], b[s][3]);
            p.draw(0, 3);
        }
    }

    /** Empties only the boxes again (instead of the whole picture). */
    static void empty(RenderTarget t) {
        if (SHOWN[0] == null && SHOWN[1] == null) return;
        try (RenderPass p = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "xletxzx glow hands 3", t.getColorTextureView(), OptionalInt.empty())) {
            p.setPipeline(pipeZero);
            RenderSystem.bindDefaultUniforms(p);
            for (int[] b : SHOWN) if (b != null) { p.enableScissor(b[0], b[1], b[2], b[3]); p.draw(0, 3); }
        }
        SHOWN[0] = SHOWN[1] = null;
    }
}
