package de.xletxzx.visuals;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Small 3D pictures of the cosmetics for the menu tiles: every cosmetic is drawn from the front-left and a bit from
 * above, with light and shadow, its colours, your picture or the model's own texture - so the menu shows pictures
 * instead of names. The tile under the mouse turns around.
 */
final class CosmeticIcons {
    private CosmeticIcons() {}

    static final int SIZE = 64, SS = 2;   // picture size, supersampling (smooth edges)
    private static final Map<String, Identifier> CACHE = new HashMap<>();
    private static int counter;
    private static DynamicTexture spinTex;
    private static Identifier spinId;
    private static String spinKey = "";
    private static long spinLast;

    /** Forget all pictures (pictures / models were reloaded). */
    static void clear() {
        Minecraft mc = Minecraft.getInstance();
        for (Identifier id : CACHE.values()) { try { mc.getTextureManager().release(id); } catch (Throwable ignored) {} }
        CACHE.clear();
        spinKey = "";
    }

    /** Texture with the picture of a cosmetic. spin = the turning version (only one at a time: the tile under the mouse). */
    static Identifier icon(Cosmetics3D.Shape s, String picFile, boolean spin) {
        if (s == null) return null;
        String key = s.key + "|" + (picFile == null ? "" : picFile);
        try {
            if (spin) {
                long now = System.currentTimeMillis();
                if (spinTex == null) {
                    spinTex = new DynamicTexture(() -> "xletxzx cosmetic spin", SIZE, SIZE, true);
                    spinId = Identifier.fromNamespaceAndPath("xletxzx_visuals", "cosmetics/icon_spin");
                    Minecraft.getInstance().getTextureManager().register(spinId, spinTex);
                }
                if (!key.equals(spinKey) || now - spinLast > 33) {
                    spinKey = key;
                    spinLast = now;
                    float yaw = 35 + (now % 6000) / 6000f * 360f;
                    paint(spinTex.getPixels(), s, picFile, yaw);
                    spinTex.upload();
                }
                return spinId;
            }
            Identifier id = CACHE.get(key);
            if (id != null) return id;
            NativeImage img = new NativeImage(SIZE, SIZE, true);
            paint(img, s, picFile, 35);
            id = Identifier.fromNamespaceAndPath("xletxzx_visuals", "cosmetics/icon_" + (counter++));
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "xletxzx cosmetic icon", img));
            CACHE.put(key, id);
            return id;
        } catch (Throwable t) {
            return null;
        }
    }

    // ================================================================ tiny 3D renderer
    private static final float[][] FACE_N = {{0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}};

    /** Draws the cosmetic into img (SIZE x SIZE): turned by yaw, seen a bit from above. */
    static void paint(NativeImage img, Cosmetics3D.Shape s, String picFile, float yaw) {
        int R = SIZE * SS;
        float[] zbuf = new float[R * R];
        int[] cbuf = new int[R * R];
        java.util.Arrays.fill(zbuf, Float.MAX_VALUE);
        int[] picPx = picFile == null || picFile.isEmpty() ? null : Cosmetics.picPixels(picFile);
        double ya = Math.toRadians(yaw), pa = Math.toRadians(24);
        float cy = (float) Math.cos(ya), sy = (float) Math.sin(ya), cp = (float) Math.cos(pa), sp = (float) Math.sin(pa);

        // all faces as quads in view space: x right, y down, z away from you
        java.util.List<float[]> quads = new java.util.ArrayList<>();   // 4 x (x,y,z,u,v) + normal(3) + colour + tex
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        float[] p = new float[3], n = new float[3];
        for (Cosmetics3D.Box b : s.boxes) {
            float[][] c = {
                {b.x1, b.y0, b.z0, b.x0, b.y0, b.z0, b.x0, b.y1, b.z0, b.x1, b.y1, b.z0},
                {b.x0, b.y0, b.z1, b.x1, b.y0, b.z1, b.x1, b.y1, b.z1, b.x0, b.y1, b.z1},
                {b.x0, b.y0, b.z0, b.x0, b.y0, b.z1, b.x0, b.y1, b.z1, b.x0, b.y1, b.z0},
                {b.x1, b.y0, b.z1, b.x1, b.y0, b.z0, b.x1, b.y1, b.z0, b.x1, b.y1, b.z1},
                {b.x0, b.y0, b.z0, b.x1, b.y0, b.z0, b.x1, b.y0, b.z1, b.x0, b.y0, b.z1},
                {b.x0, b.y1, b.z1, b.x1, b.y1, b.z1, b.x1, b.y1, b.z0, b.x0, b.y1, b.z0}
            };
            for (int f = 0; f < 6; f++) {
                float u0 = 0, v0 = 0, u1 = 1, v1 = 1;
                if (picPx == null && b.uv != null && b.uv[f] != null) {
                    if (b.uv[f][0] < 0) continue;
                    u0 = b.uv[f][0]; v0 = b.uv[f][1]; u1 = b.uv[f][2]; v1 = b.uv[f][3];
                }
                float[] uu = {u0, u1, u1, u0}, vv = {v0, v0, v1, v1};
                float[] q = new float[4 * 5 + 5];
                for (int i = 0; i < 4; i++) {
                    p[0] = c[f][i * 3]; p[1] = c[f][i * 3 + 1]; p[2] = c[f][i * 3 + 2];
                    Cosmetics3D.rotate(p, b.px, b.py, b.pz, b.rx, b.ry, b.rz);
                    view(p, cy, sy, cp, sp);
                    q[i * 5] = p[0]; q[i * 5 + 1] = p[1]; q[i * 5 + 2] = p[2]; q[i * 5 + 3] = uu[i]; q[i * 5 + 4] = vv[i];
                    minX = Math.min(minX, p[0]); maxX = Math.max(maxX, p[0]); minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]);
                }
                n[0] = FACE_N[f][0]; n[1] = FACE_N[f][1]; n[2] = FACE_N[f][2];
                Cosmetics3D.rotate(n, 0, 0, 0, b.rx, b.ry, b.rz);
                view(n, cy, sy, cp, sp);
                q[20] = n[0]; q[21] = n[1]; q[22] = n[2];
                q[23] = Float.intBitsToFloat(b.col);
                q[24] = b.tex;
                quads.add(q);
            }
        }
        if (quads.isEmpty()) { clearImg(img); return; }
        float w = Math.max(0.01f, maxX - minX), h = Math.max(0.01f, maxY - minY);
        float scale = R * 0.84f / Math.max(w, h);
        float ox = R / 2f - (minX + maxX) / 2f * scale, oy = R / 2f - (minY + maxY) / 2f * scale;

        // light from the front-left and above (view space, y down)
        float lx = -0.45f, ly = -0.8f, lz = -0.4f;
        float ll = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);
        lx /= ll; ly /= ll; lz /= ll;

        for (float[] q : quads) {
            // (lx, ly, lz) points towards the light: faces looking at it are bright, the others darker
            float bright = 0.5f + 0.55f * Math.max(0, q[20] * lx + q[21] * ly + q[22] * lz);
            int col = Float.floatToRawIntBits(q[23]);
            int tex = (int) q[24];
            int[] texPx = picPx != null ? picPx : s.imported && tex < s.texPix.size() ? s.texPix.get(tex) : null;
            boolean imported = s.imported && picPx == null;
            tri(q, 0, 1, 2, scale, ox, oy, R, zbuf, cbuf, bright, col, texPx, imported || picPx != null);
            tri(q, 0, 2, 3, scale, ox, oy, R, zbuf, cbuf, bright, col, texPx, imported || picPx != null);
        }

        // down-sample (smooth edges) + a soft dark outline so the picture stands out on the tile
        int[] out = new int[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
            int a = 0, r = 0, g = 0, bl = 0;
            for (int dy = 0; dy < SS; dy++) for (int dx = 0; dx < SS; dx++) {
                int c = cbuf[(y * SS + dy) * R + x * SS + dx];
                int ca = c >>> 24;
                a += ca; r += ((c >> 16) & 255) * ca; g += ((c >> 8) & 255) * ca; bl += (c & 255) * ca;
            }
            int n2 = SS * SS;
            out[y * SIZE + x] = a == 0 ? 0 : ((a / n2) << 24) | ((r / a) << 16) | ((g / a) << 8) | (bl / a);
        }
        for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
            int c = out[y * SIZE + x];
            if ((c >>> 24) > 20) { img.setPixel(x, y, c); continue; }
            boolean edge = false;
            for (int dy = -1; dy <= 1 && !edge; dy++) for (int dx = -1; dx <= 1; dx++) {
                int xx = x + dx, yy = y + dy;
                if (xx < 0 || yy < 0 || xx >= SIZE || yy >= SIZE) continue;
                if ((out[yy * SIZE + xx] >>> 24) > 120) { edge = true; break; }
            }
            img.setPixel(x, y, edge ? 0x70000000 : c);
        }
    }

    private static void clearImg(NativeImage img) { for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) img.setPixel(x, y, 0); }

    /** Turn around the vertical axis (yaw), then tip towards you (pitch: we look a bit from above). */
    private static void view(float[] p, float cy, float sy, float cp, float sp) {
        float x = p[0] * cy - p[2] * sy, z = p[0] * sy + p[2] * cy, y = p[1];
        float y2 = y * cp - z * sp, z2 = y * sp + z * cp;
        p[0] = x; p[1] = y2; p[2] = z2;
    }

    /** One triangle with depth test and texture / colour. */
    private static void tri(float[] q, int a, int b, int c, float scale, float ox, float oy, int R, float[] zbuf, int[] cbuf,
                            float bright, int col, int[] texPx, boolean textured) {
        float ax = q[a * 5] * scale + ox, ay = q[a * 5 + 1] * scale + oy, az = q[a * 5 + 2];
        float bx = q[b * 5] * scale + ox, by = q[b * 5 + 1] * scale + oy, bz = q[b * 5 + 2];
        float cx = q[c * 5] * scale + ox, cyy = q[c * 5 + 1] * scale + oy, cz = q[c * 5 + 2];
        float area = (bx - ax) * (cyy - ay) - (by - ay) * (cx - ax);
        if (Math.abs(area) < 1e-6f) return;
        int x0 = Math.max(0, (int) Math.floor(Math.min(ax, Math.min(bx, cx)))), x1 = Math.min(R - 1, (int) Math.ceil(Math.max(ax, Math.max(bx, cx))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(ay, Math.min(by, cyy)))), y1 = Math.min(R - 1, (int) Math.ceil(Math.max(ay, Math.max(by, cyy))));
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            float px = x + 0.5f, py = y + 0.5f;
            float w0 = ((bx - px) * (cyy - py) - (by - py) * (cx - px)) / area;
            float w1 = ((cx - px) * (ay - py) - (cyy - py) * (ax - px)) / area;
            float w2 = 1 - w0 - w1;
            if (w0 < 0 || w1 < 0 || w2 < 0) continue;
            float z = w0 * az + w1 * bz + w2 * cz;
            int i = y * R + x;
            if (z >= zbuf[i]) continue;
            int base;
            if (textured && texPx != null) {
                float u = w0 * q[a * 5 + 3] + w1 * q[b * 5 + 3] + w2 * q[c * 5 + 3];
                float v = w0 * q[a * 5 + 4] + w1 * q[b * 5 + 4] + w2 * q[c * 5 + 4];
                int tw = texPx[0], th = texPx[1];
                int tx = Math.max(0, Math.min(tw - 1, (int) (u * tw))), ty = Math.max(0, Math.min(th - 1, (int) (v * th)));
                base = texPx[2 + ty * tw + tx];
                if (!col_isOpaque(col)) base = (base & 0x00FFFFFF) | (Math.min(base >>> 24, col >>> 24) << 24);
            } else if (textured) base = 0xFFFFFFFF;
            else base = col;
            int al = base >>> 24;
            if (al < 16) continue;   // see-through part of a picture
            zbuf[i] = al > 200 ? z : zbuf[i];   // glass-like parts do not hide what is behind
            int r = Math.min(255, (int) (((base >> 16) & 255) * bright)), g = Math.min(255, (int) (((base >> 8) & 255) * bright)), bl = Math.min(255, (int) ((base & 255) * bright));
            int old = cbuf[i];
            if (al < 250 && (old >>> 24) > 0) {   // blend see-through colours over what is there
                float k = al / 255f;
                r = (int) (r * k + ((old >> 16) & 255) * (1 - k)); g = (int) (g * k + ((old >> 8) & 255) * (1 - k)); bl = (int) (bl * k + (old & 255) * (1 - k));
                al = Math.max(al, old >>> 24);
            }
            cbuf[i] = (al << 24) | (r << 16) | (g << 8) | bl;
        }
    }

    private static boolean col_isOpaque(int col) { return (col >>> 24) == 255; }
}
