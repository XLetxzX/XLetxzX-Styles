package de.xletxzx.styles;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 3D cosmetics on your own player: built-in hats, glasses, halos, wings ... plus 3D models from the internet
 * (Blockbench .bbmodel or Minecraft .json models) and your own pictures as the look of any of them.
 * Only drawn on YOUR player on YOUR screen.
 */
public final class Cosmetics3D {
    private Cosmetics3D() {}

    /** Places on the body. Head places follow the head, the others the body. */
    static final String[] SLOTS = {"hat", "face", "above", "wings", "back", "body", "shoulderL", "shoulderR", "aura"};
    static final String[] SLOT_NAMES = {"Hat / Head", "Face", "Above head", "Wings", "Back", "Neck / Chest", "Left shoulder", "Right shoulder", "Aura"};
    static boolean onBody(String slot) { return !(slot.equals("hat") || slot.equals("face") || slot.equals("above") || slot.equals("aura")); }
    /** The aura is not on a body part: around the whole player (feet at y 24, waist at 12, head top at -8). */
    static boolean isAura(String slot) { return slot.equals("aura"); }
    /** Which built-in list a place uses (both shoulders share the shoulder animals). */
    static String kind(String slot) { return slot.startsWith("shoulder") ? "shoulder" : slot; }

    // anchor point of each place (model pixels; y goes DOWN, -z is the front)
    static float[] anchor(String slot) {
        switch (slot) {
            // on top of the arm (arms are x 4..8, top at y 0); a little higher so the sleeve does not cut the feet
            case "shoulderL": return new float[]{6, -0.4f, 0.3f};
            case "shoulderR": return new float[]{-6, -0.4f, 0.3f};
            case "face": return new float[]{0, -4, -4.3f};
            case "above": return new float[]{0, -11, 0};
            case "back": case "wings": return new float[]{0, 5, 2.1f};
            case "body": return new float[]{0, 2, -2.1f};
            case "aura": return new float[]{0, 12, 0};
            default: return new float[]{0, -8, 0};
        }
    }

    // ================================================================ geometry
    static final int A_NONE = 0, A_FLAP_L = 1, A_FLAP_R = 2, A_SPIN = 3, A_BOB = 4, A_WAG = 5, A_FLICKER = 6, A_SPIN_REV = 7, A_FALL = 8, A_SPIN_FAST = 9, A_RISE = 10;

    static final class Box {
        float x0, y0, z0, x1, y1, z1;
        int col = 0xFFFFFFFF;
        float px, py, pz, rx, ry, rz;   // rotation (degrees, X then Y then Z) around the pivot
        int anim;
        int tex;                         // texture index (imported models)
        float[][] uv;                    // per face north,south,west,east,up,down: u0,v0,u1,v1 (0..1); null = whole picture
        Box copy() {
            Box b = new Box();
            b.x0 = x0; b.y0 = y0; b.z0 = z0; b.x1 = x1; b.y1 = y1; b.z1 = z1; b.col = col;
            b.px = px; b.py = py; b.pz = pz; b.rx = rx; b.ry = ry; b.rz = rz; b.anim = anim; b.tex = tex; b.uv = uv;
            return b;
        }
    }

    static final class Shape {
        final String key, name, slot;
        final List<Box> boxes = new ArrayList<>();
        // imported models only
        final List<Identifier> textures = new ArrayList<>();
        final List<int[]> texPix = new ArrayList<>();   // the pixels of those textures (for the menu pictures), null = white
        boolean imported;
        float minX, minY, minZ, maxX, maxY, maxZ;
        String error;
        Shape(String key, String name, String slot) { this.key = key; this.name = name; this.slot = slot; }

        void bounds() {
            minX = minY = minZ = Float.MAX_VALUE; maxX = maxY = maxZ = -Float.MAX_VALUE;
            for (Box b : boxes) {
                minX = Math.min(minX, b.x0); minY = Math.min(minY, b.y0); minZ = Math.min(minZ, b.z0);
                maxX = Math.max(maxX, b.x1); maxY = Math.max(maxY, b.y1); maxZ = Math.max(maxZ, b.z1);
            }
        }
    }

    /** Small helper to write the built-in shapes. */
    private static final class D {
        final Shape s;
        int mark;
        D(String key, String name, String slot) { s = new Shape(key, name, slot); }
        D b(float x0, float y0, float z0, float x1, float y1, float z1, int col) {
            Box b = new Box();
            b.x0 = Math.min(x0, x1); b.x1 = Math.max(x0, x1); b.y0 = Math.min(y0, y1); b.y1 = Math.max(y0, y1);
            b.z0 = Math.min(z0, z1); b.z1 = Math.max(z0, z1); b.col = 0xFF000000 | col;
            s.boxes.add(b);
            return this;
        }
        /** Like b(), but the colour keeps its own alpha (see-through, for auras). */
        D ba(float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
            b(x0, y0, z0, x1, y1, z1, 0);
            s.boxes.get(s.boxes.size() - 1).col = argb;
            return this;
        }
        /** n small cubes on a circle (radius r, height y) around (0, y, 0) - all turn with anim around the middle. */
        D circle(float r, float y, int n, float size, int argb, int anim) {
            int start = s.boxes.size();
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n;
                float cx = (float) (Math.cos(a) * r), cz = (float) (Math.sin(a) * r), h = size / 2;
                ba(cx - h, y - h, cz - h, cx + h, y + h, cz + h, argb);
            }
            for (int i = start; i < s.boxes.size(); i++) { Box b = s.boxes.get(i); b.px = 0; b.py = y; b.pz = 0; b.anim = anim; }
            return this;
        }
        /** Start a group (for rot / mirror). */
        D g() { mark = s.boxes.size(); return this; }
        D rot(float px, float py, float pz, float rx, float ry, float rz, int anim) {
            for (int i = mark; i < s.boxes.size(); i++) { Box b = s.boxes.get(i); b.px = px; b.py = py; b.pz = pz; b.rx = rx; b.ry = ry; b.rz = rz; b.anim = anim; }
            return this;
        }
        D anim(int a) { for (int i = mark; i < s.boxes.size(); i++) { Box b = s.boxes.get(i); if (b.anim == 0) b.anim = a; } return this; }
        /** Adds a left/right mirrored copy of the boxes of the group. */
        D mirror() {
            int end = s.boxes.size();
            for (int i = mark; i < end; i++) {
                Box b = s.boxes.get(i).copy();
                float x0 = -b.x1, x1 = -b.x0; b.x0 = x0; b.x1 = x1;
                b.px = -b.px; b.ry = -b.ry; b.rz = -b.rz;
                if (b.anim == A_FLAP_L) b.anim = A_FLAP_R; else if (b.anim == A_FLAP_R) b.anim = A_FLAP_L;
                s.boxes.add(b);
            }
            return this;
        }
        /** Thin ring around the head (y0..y1 high). */
        D ring(float r, float y0, float y1, float t, int col) {
            b(-r, y0, -r, r, y1, -r + t, col); b(-r, y0, r - t, r, y1, r, col);
            b(-r, y0, -r + t, -r + t, y1, r - t, col); b(r - t, y0, -r + t, r, y1, r - t, col);
            return this;
        }
        Shape done() { s.bounds(); return s; }
    }

    static final List<Shape> BUILTIN = new ArrayList<>();
    static {
        // ---------------- HATS (head top is y = -8, the head is 8 wide: x/z -4..4)
        BUILTIN.add(new D("tophat", "Top Hat", "hat").b(-6, -8.6f, -6, 6, -8, 6, 0x141414).b(-4, -15, -4, 4, -8.6f, 4, 0x1A1A1A).b(-4.1f, -10, -4.1f, 4.1f, -8.6f, 4.1f, 0xB0122A).done());
        D crown = new D("crown", "Crown", "hat");
        crown.ring(4.4f, -10.5f, -8, 0.6f, 0xFFC83D);
        for (float x : new float[]{-4.4f, -0.6f, 3.2f}) { crown.b(x, -12, -4.4f, x + 1.2f, -10.5f, -3.8f, 0xFFC83D); crown.b(x, -12, 3.8f, x + 1.2f, -10.5f, 4.4f, 0xFFC83D); }
        crown.b(-4.4f, -12, -0.6f, -3.8f, -10.5f, 0.6f, 0xFFC83D).b(3.8f, -12, -0.6f, 4.4f, -10.5f, 0.6f, 0xFFC83D);
        crown.b(-0.7f, -10, -4.6f, 0.7f, -8.6f, -4.3f, 0xE0203A).b(-3, -9.8f, -4.6f, -2, -8.8f, -4.3f, 0x2A7AFF).b(2, -9.8f, -4.6f, 3, -8.8f, -4.3f, 0x2AD67A);
        BUILTIN.add(crown.done());
        BUILTIN.add(new D("witch", "Witch Hat", "hat").b(-7, -8.6f, -7, 7, -8, 7, 0x2A1240).b(-4, -11, -4, 4, -8.6f, 4, 0x34184F).b(-4.1f, -9.6f, -4.1f, 4.1f, -8.6f, 4.1f, 0x6BD620)
            .b(-3, -13.5f, -2.5f, 3, -11, 3.5f, 0x34184F).b(-2, -15.5f, -1, 2, -13.5f, 3.5f, 0x34184F).b(-1, -17.5f, 1, 1, -15.5f, 4, 0x34184F).done());
        BUILTIN.add(new D("santa", "Santa Hat", "hat").b(-4.5f, -9.6f, -4.5f, 4.5f, -8, 4.5f, 0xF4F4F4).b(-4, -12, -4, 4, -9.6f, 4, 0xD01A20)
            .b(-3, -14, -2, 3, -12, 4, 0xD01A20).b(-2, -15, 0, 2, -14, 5.5f, 0xD01A20).b(-1.5f, -14.5f, 5, 1.5f, -11.5f, 8, 0xFFFFFF).done());
        BUILTIN.add(new D("beanie", "Beanie", "hat").b(-4.3f, -8.8f, -4.3f, 4.3f, -6, 4.3f, 0x2A5AD6).b(-4.5f, -6.2f, -4.5f, 4.5f, -4.8f, 4.5f, 0x1E3F9A).b(-1.5f, -11, -1.5f, 1.5f, -8.8f, 1.5f, 0xFFFFFF).done());
        BUILTIN.add(new D("cap", "Cap", "hat").b(-4.3f, -9, -4.3f, 4.3f, -6.6f, 4.3f, 0xD02A2A).b(-4, -7, -8.5f, 4, -6.6f, -4.3f, 0xA01E1E).b(-0.8f, -9.6f, -0.8f, 0.8f, -9, 0.8f, 0xA01E1E).done());
        BUILTIN.add(new D("party", "Party Hat", "hat").b(-3, -10, -3, 3, -8, 3, 0xFF4FA3).b(-2.2f, -12, -2.2f, 2.2f, -10, 2.2f, 0xFFD23D).b(-1.4f, -14, -1.4f, 1.4f, -12, 1.4f, 0x3DD5FF)
            .b(-0.7f, -15.5f, -0.7f, 0.7f, -14, 0.7f, 0x3DDC84).b(-1.2f, -17, -1.2f, 1.2f, -15.5f, 1.2f, 0xFFFFFF).done());
        BUILTIN.add(new D("viking", "Viking Helmet", "hat").b(-4.5f, -9.4f, -4.5f, 4.5f, -6.5f, 4.5f, 0x8A8F99).b(-3.2f, -10.4f, -3.2f, 3.2f, -9.4f, 3.2f, 0x8A8F99).b(-0.6f, -9, -4.8f, 0.6f, -3.5f, -4.4f, 0x6A6F79)
            .g().b(-7, -9, -1, -4.5f, -7.8f, 1, 0xEEE4C8).b(-8.2f, -12.5f, -0.8f, -7, -7.8f, 0.8f, 0xEEE4C8).b(-8, -14, -0.5f, -7.2f, -12.5f, 0.5f, 0xEEE4C8).mirror().done());
        BUILTIN.add(new D("catears", "Cat Ears", "hat").g().b(-4, -10, -0.8f, -1.4f, -8, 0.2f, 0x2A2A2A).b(-3.5f, -11.2f, -0.8f, -2, -10, 0.2f, 0x2A2A2A).b(-3.4f, -9.8f, -0.95f, -2, -8.2f, -0.8f, 0xFF9AC8).mirror().done());
        BUILTIN.add(new D("bunny", "Bunny Ears", "hat").g().b(-3, -16, -0.6f, -1.3f, -8, 0.6f, 0xF4F4F4).b(-2.7f, -15, -0.75f, -1.6f, -9, -0.6f, 0xFFB0D0).rot(-2, -8, 0, 0, 0, -10, A_NONE).mirror().done());
        BUILTIN.add(new D("horns", "Devil Horns", "hat").g().b(-3.6f, -10, -1, -2, -8, 1, 0xC01818).b(-4.2f, -11.6f, -0.6f, -3.2f, -10, 0.6f, 0xC01818).b(-4.6f, -12.6f, -0.3f, -4, -11.6f, 0.3f, 0x801010).mirror().done());
        BUILTIN.add(new D("headphones", "Headphones", "hat").b(-4.7f, -9.2f, -1, 4.7f, -8.4f, 1, 0x1A1A1A).g().b(-5.1f, -8.4f, -1, -4.4f, -5, 1, 0x1A1A1A).b(-5.8f, -5.6f, -2, -4.3f, -2, 2, 0x3D8BFF).mirror().done());
        BUILTIN.add(new D("chef", "Chef Hat", "hat").b(-4.3f, -11, -4.3f, 4.3f, -8, 4.3f, 0xF6F6F6).b(-5.2f, -14, -5.2f, 5.2f, -11, 5.2f, 0xFFFFFF).done());
        BUILTIN.add(new D("propeller", "Propeller Cap", "hat").b(-4.3f, -9, -4.3f, 0, -7, 0, 0xE02030).b(0, -9, -4.3f, 4.3f, -7, 0, 0x2A6AE0).b(-4.3f, -9, 0, 0, -7, 4.3f, 0x2A6AE0).b(0, -9, 0, 4.3f, -7, 4.3f, 0xFFC81A)
            .b(-0.4f, -11, -0.4f, 0.4f, -9, 0.4f, 0x888888).g().b(-5, -11.6f, -0.6f, 5, -11, 0.6f, 0xFFC81A).b(-0.6f, -11.6f, -5, 0.6f, -11, 5, 0xE02030).rot(0, 0, 0, 0, 0, 0, A_SPIN).done());
        D flowers = new D("flowers", "Flower Crown", "hat");
        flowers.ring(4.35f, -9, -8.2f, 0.5f, 0x3DAA4A);
        int[] fc = {0xFF4FA3, 0xFFD23D, 0xFFFFFF, 0xB07CFF, 0xFF6A3D};
        int fi = 0;
        for (float a = -3.5f; a <= 3.6f; a += 1.75f) {
            flowers.b(a - 0.6f, -9.8f, -4.7f, a + 0.6f, -8.6f, -4.1f, fc[fi++ % 5]); flowers.b(a - 0.6f, -9.8f, 4.1f, a + 0.6f, -8.6f, 4.7f, fc[fi++ % 5]);
            flowers.b(-4.7f, -9.8f, a - 0.6f, -4.1f, -8.6f, a + 0.6f, fc[fi++ % 5]); flowers.b(4.1f, -9.8f, a - 0.6f, 4.7f, -8.6f, a + 0.6f, fc[fi++ % 5]);
        }
        BUILTIN.add(flowers.done());
        BUILTIN.add(new D("cowboy", "Cowboy Hat", "hat").b(-7, -8.6f, -6.5f, 7, -8, 6.5f, 0x8A5A2A).g().b(-7.5f, -9.6f, -6.5f, -6, -8.6f, 6.5f, 0x8A5A2A).mirror()
            .b(-4, -11.5f, -4, 4, -8.6f, 4, 0x9A6A3A).b(-4.1f, -9.6f, -4.1f, 4.1f, -8.6f, 4.1f, 0x3A2410).b(-1, -11.6f, -4, 1, -11.4f, 4, 0x7A4A1A).done());
        BUILTIN.add(new D("wizard", "Wizard Hat", "hat").b(-6.5f, -8.6f, -6.5f, 6.5f, -8, 6.5f, 0x1E2A8A).b(-4, -11, -4, 4, -8.6f, 4, 0x24339E).b(-3, -14, -3, 3, -11, 3, 0x24339E)
            .b(-2, -17, -2, 2, -14, 2, 0x24339E).b(-1, -19.5f, -1, 1, -17, 1, 0x24339E).b(-2.4f, -12.6f, -3.1f, -1.4f, -11.6f, -3, 0xFFE04A).b(1, -15, -2.1f, 2, -14, -2, 0xFFE04A).done());

        // ---------------- more hats
        BUILTIN.add(new D("sombrero", "Sombrero", "hat").b(-8.5f, -8.6f, -8.5f, 8.5f, -8, 8.5f, 0xE8C46A).ring(8.5f, -9.4f, -8.6f, 0.7f, 0xC89A3A)
            .b(-3.6f, -12.5f, -3.6f, 3.6f, -8.6f, 3.6f, 0xEED07A).b(-2.6f, -13.3f, -2.6f, 2.6f, -12.5f, 2.6f, 0xEED07A).b(-3.7f, -10, -3.7f, 3.7f, -8.6f, 3.7f, 0xC0302A)
            .b(-2.6f, -9.7f, -3.8f, -1.6f, -8.9f, -3.7f, 0x3DAA4A).b(-0.5f, -9.7f, -3.8f, 0.5f, -8.9f, -3.7f, 0xFFFFFF).b(1.6f, -9.7f, -3.8f, 2.6f, -8.9f, -3.7f, 0x3DAA4A).done());
        BUILTIN.add(new D("gift", "Gift Box", "hat").b(-4.2f, -12.5f, -4.2f, 4.2f, -8, 4.2f, 0xD0202A).b(-0.8f, -12.6f, -4.3f, 0.8f, -8, 4.3f, 0xFFD23D).b(-4.3f, -12.6f, -0.8f, 4.3f, -8, 0.8f, 0xFFD23D)
            .g().b(-3.2f, -14.4f, -0.6f, -0.7f, -12.6f, 0.6f, 0xFFC020).rot(-0.7f, -12.6f, 0, 0, 0, 25, A_NONE).mirror().b(-0.9f, -13.6f, -0.9f, 0.9f, -12.5f, 0.9f, 0xFFB000).done());
        D cake = new D("cake", "Birthday Cake", "hat");
        cake.b(-4.3f, -10.5f, -4.3f, 4.3f, -8, 4.3f, 0xF4D8B0).b(-4.4f, -11.3f, -4.4f, 4.4f, -10.5f, 4.4f, 0xFF9AC8).b(-3.2f, -12.6f, -3.2f, 3.2f, -11.3f, 3.2f, 0xFFF4E8).b(-3.3f, -13, -3.3f, 3.3f, -12.6f, 3.3f, 0xFF9AC8);
        for (float x : new float[]{-3.5f, -1, 1.5f, 3.6f}) cake.b(x - 0.4f, -10.5f, -4.45f, x + 0.4f, -9.6f, -4.35f, 0xFF9AC8);
        int[] cc = {0x3DD5FF, 0xFFD23D, 0x3DDC84};
        for (int i = 0; i < 3; i++) { float x = -2 + i * 2; cake.b(x - 0.3f, -15, -0.3f, x + 0.3f, -13, 0.3f, cc[i]); cake.g().b(x - 0.25f, -15.9f, -0.25f, x + 0.25f, -15, 0.25f, 0xFFB02E).anim(A_FLICKER); }
        BUILTIN.add(cake.done());
        D chim = new D("chimney", "Brick Chimney", "hat");
        chim.b(-4, -14, -4, 4, -8, 4, 0xB0482A);
        for (float y : new float[]{-9.5f, -11, -12.5f}) chim.ring(4.05f, y, y + 0.3f, 0.3f, 0xD8C8B0);
        for (float x : new float[]{-2, 2}) chim.b(x - 0.15f, -11, -4.06f, x + 0.15f, -9.5f, -4, 0xD8C8B0).b(x - 0.15f, -11, 4, x + 0.15f, -9.5f, 4.06f, 0xD8C8B0);
        chim.b(0 - 0.15f, -12.5f, -4.06f, 0.15f, -11, -4, 0xD8C8B0).b(-4.6f, -15, -4.6f, 4.6f, -14, 4.6f, 0x8A3A20).b(-3, -14.2f, -3, 3, -14, 3, 0x222222)
            .g().ba(-1.5f, -17, -1.5f, 1.5f, -15.5f, 1.5f, 0xB0B4BCC8).ba(-1, -19.5f, -0.5f, 1.2f, -18, 1.7f, 0x90A0A4AC).anim(A_BOB);
        BUILTIN.add(chim.done());
        BUILTIN.add(new D("pyramid", "Golden Pyramid", "hat").b(-4.4f, -9.5f, -4.4f, 4.4f, -8, 4.4f, 0xFFC83D).b(-3.4f, -11, -3.4f, 3.4f, -9.5f, 3.4f, 0xE0A020).b(-2.4f, -12.5f, -2.4f, 2.4f, -11, 2.4f, 0xFFC83D)
            .b(-1.4f, -14, -1.4f, 1.4f, -12.5f, 1.4f, 0xE0A020).b(-0.5f, -15, -0.5f, 0.5f, -14, 0.5f, 0xFFF0A0).b(-0.8f, -10.7f, -3.6f, 0.8f, -9.7f, -3.35f, 0x3DE0FF).done());
        BUILTIN.add(new D("temple", "Brick Temple", "hat").b(-4.4f, -9.5f, -4.4f, 4.4f, -8, 4.4f, 0xC0583A).b(-3.4f, -11, -3.4f, 3.4f, -9.5f, 3.4f, 0x9A4020).b(-2.4f, -12.5f, -2.4f, 2.4f, -11, 2.4f, 0xC0583A)
            .b(-1.6f, -14, -1.6f, 1.6f, -12.5f, 1.6f, 0x9A4020).b(-0.7f, -12.4f, -2.5f, 0.7f, -11.1f, -2.35f, 0x2A1A10).b(-1, -9.4f, -4.5f, 1, -8, -4.4f, 0x2A1A10).done());
        BUILTIN.add(new D("newyear", "New Year Hat", "hat").b(-6, -8.6f, -6, 6, -8, 6, 0x111111).b(-4, -15, -4, 4, -8.6f, 4, 0x1A1A1A).b(-4.1f, -10.2f, -4.1f, 4.1f, -8.6f, 4.1f, 0xFFC83D)
            .b(-2.6f, -13.6f, -4.15f, -1.8f, -12.2f, -4.05f, 0xFFD23D).b(-1.2f, -13.6f, -4.15f, -0.4f, -12.2f, -4.05f, 0xFFD23D).b(0.4f, -13.6f, -4.15f, 1.2f, -12.2f, -4.05f, 0xFFD23D).b(1.8f, -13.6f, -4.15f, 2.6f, -12.2f, -4.05f, 0xFFD23D)
            .b(-0.6f, -15.4f, -0.6f, 0.6f, -15, 0.6f, 0xFFFFFF).done());
        BUILTIN.add(new D("turkey", "Roast Turkey", "hat").b(-5, -8.5f, -5, 5, -8, 5, 0xF4F4F4).b(-3.5f, -11, -3, 3.5f, -8.5f, 3.5f, 0xC8742A).b(-2.8f, -12, -2.5f, 2.8f, -11, 3, 0xD8843A)
            .g().b(-3.2f, -12, 3.2f, -2, -10.8f, 6, 0xB0621E).b(-3, -12.2f, 6, -2.2f, -11.4f, 7.2f, 0xF4F0E0).mirror().done());
        BUILTIN.add(new D("wolfhat", "Wolf Head", "hat").b(-4.5f, -13, -4.5f, 4.5f, -8, 4.5f, 0xC8CCD4).b(-1.5f, -13.05f, -4.5f, 1.5f, -12.95f, 2, 0x6A6E78).b(-2, -11, -7, 2, -8.5f, -4.5f, 0xF4F4F4)
            .b(-0.8f, -11, -7.2f, 0.8f, -10.2f, -6.9f, 0x111111).g().b(-3, -12, -4.6f, -1.8f, -11, -4.5f, 0x3DA8FF).b(-4, -15, -1, -2, -13, 1, 0x9A9EA8).b(-3.6f, -14.4f, -1.05f, -2.4f, -13, -0.95f, 0xFFB0C8).mirror().done());
        BUILTIN.add(new D("antennae", "Antennae", "hat").b(-4.5f, -8.4f, -1, 4.5f, -7.8f, 1, 0x333333)
            .g().b(-2.6f, -13, -0.3f, -2, -8.4f, 0.3f, 0x333333).ba(-3.2f, -14.4f, -0.8f, -1.4f, -12.6f, 0.8f, 0xFFE02030).rot(-2.3f, -8.4f, 0, 0, 0, -15, A_NONE).mirror().done());
        BUILTIN.add(new D("pillow", "Royal Cushion", "hat").b(-4.5f, -9.5f, -4.5f, 4.5f, -8, 4.5f, 0x6A2AC8).b(-4, -10.2f, -4, 4, -9.5f, 4, 0x7A3AD8).ring(4.6f, -9.2f, -8.8f, 0.2f, 0xFFFFFF)
            .b(-4.9f, -9, -4.9f, -4.3f, -7.4f, -4.3f, 0xFFC83D).b(4.3f, -9, -4.9f, 4.9f, -7.4f, -4.3f, 0xFFC83D).b(-4.9f, -9, 4.3f, -4.3f, -7.4f, 4.9f, 0xFFC83D).b(4.3f, -9, 4.3f, 4.9f, -7.4f, 4.9f, 0xFFC83D).done());
        BUILTIN.add(new D("pirate", "Pirate Hat", "hat").b(-6, -8.8f, -4.5f, 6, -8, 4.5f, 0x1A1A1A).b(-4, -11.5f, -3.5f, 4, -8.8f, 3.5f, 0x1A1A1A).b(-6, -12.5f, -4.6f, 6, -8.8f, -4, 0x222222)
            .b(-1, -11.4f, -4.75f, 1, -9.6f, -4.6f, 0xFFFFFF).b(-0.6f, -10.9f, -4.8f, -0.2f, -10.5f, -4.75f, 0x111111).b(0.2f, -10.9f, -4.8f, 0.6f, -10.5f, -4.75f, 0x111111).ring(6, -9.1f, -8.8f, 0.3f, 0xFFC83D).done());
        BUILTIN.add(new D("grad", "Graduation Cap", "hat").b(-4.2f, -9.5f, -4.2f, 4.2f, -8, 4.2f, 0x111111).b(-6, -10.2f, -6, 6, -9.5f, 6, 0x1A1A1A).b(-0.6f, -10.6f, -0.6f, 0.6f, -10.2f, 0.6f, 0xFFC83D)
            .b(0, -10.4f, -0.2f, 5.6f, -10.2f, 0.2f, 0xFFC83D).b(5.4f, -10.2f, -0.3f, 6, -6.5f, 0.3f, 0xFFC83D).done());
        D mush = new D("mushroom", "Mushroom Cap", "hat");
        mush.b(-6, -11, -6, 6, -8.5f, 6, 0xD02020).b(-4.5f, -12.5f, -4.5f, 4.5f, -11, 4.5f, 0xD02020).b(-4.5f, -8.6f, -4.5f, 4.5f, -8, 4.5f, 0xF0E0C8);
        float[][] spots = {{-3, -12.6f, -1}, {1.5f, -12.6f, 1.5f}, {-1, -12.6f, 2.5f}, {2.5f, -12.6f, -2.5f}};
        for (float[] sp : spots) mush.b(sp[0] - 0.8f, sp[1] - 0.15f, sp[2] - 0.8f, sp[0] + 0.8f, sp[1] + 0.1f, sp[2] + 0.8f, 0xFFFFFF);
        mush.b(-6.1f, -10.4f, -2, -6, -9, 0, 0xFFFFFF).b(6, -10.2f, 1, 6.1f, -9, 2.6f, 0xFFFFFF).b(-1, -10.2f, -6.1f, 1, -9, -6, 0xFFFFFF);
        BUILTIN.add(mush.done());
        BUILTIN.add(new D("froghat", "Frog Hat", "hat").b(-4.3f, -10.5f, -4.3f, 4.3f, -8, 4.3f, 0x5AB83A).b(-3, -9.2f, -4.4f, 3, -8.8f, -4.3f, 0x2A6A1E)
            .g().b(-3.8f, -12.2f, -4, -1.4f, -10.5f, -1.6f, 0x5AB83A).b(-3.4f, -11.8f, -4.1f, -1.8f, -10.8f, -4, 0xFFFFFF).b(-2.9f, -11.6f, -4.15f, -2.2f, -11, -4.1f, 0x111111).mirror().done());
        BUILTIN.add(new D("bucket", "Bucket Hat", "hat").b(-4.4f, -10.8f, -4.4f, 4.4f, -8, 4.4f, 0xD8C8A0).b(-6, -8.4f, -6, 6, -7.8f, 6, 0xC8B890).b(-4.5f, -9, -4.5f, 4.5f, -8.4f, 4.5f, 0x6A5A3A).done());
        BUILTIN.add(new D("police", "Police Cap", "hat").b(-4.6f, -10.5f, -4.6f, 4.6f, -8.8f, 4.6f, 0x1E2A5A).b(-4.3f, -8.8f, -4.4f, 4.3f, -7.6f, 4.4f, 0x111111).b(-4, -7.8f, -7, 4, -7.4f, -4.4f, 0x111111)
            .b(-1, -10, -4.75f, 1, -8.8f, -4.6f, 0xFFC83D).done());
        BUILTIN.add(new D("icecream", "Ice Cream", "hat").b(-3.6f, -11, -3.6f, 3.6f, -8, 3.6f, 0xFF9AC8).b(-3, -13.8f, -3, 3, -11, 3, 0x9AF0C8).b(-2.4f, -16, -2.4f, 2.4f, -13.8f, 2.4f, 0x8A5A3A)
            .b(-0.6f, -17.2f, -0.6f, 0.6f, -16, 0.6f, 0xE02030).b(-3.7f, -9.5f, -3.75f, -2.5f, -8.5f, -3.6f, 0xFF7AB0).b(1.5f, -10, -3.75f, 2.6f, -9, -3.6f, 0xFF7AB0).done());
        BUILTIN.add(new D("halohorns", "Angel & Devil", "hat").g().b(-3.6f, -10, -1, -2, -8, 1, 0xC01818).b(-4.2f, -11.6f, -0.6f, -3.2f, -10, 0.6f, 0xC01818).mirror().ring(3.6f, -13.6f, -13.1f, 0.6f, 0xFFE46A).done());

        // ---------------- FACE (the face is z = -4, eyes around y -5..-3)
        BUILTIN.add(new D("beard", "Beard", "face").b(-4.2f, -3, -4.6f, 4.2f, 1.5f, -4.1f, 0xF2F2F2).b(-3.2f, 1.5f, -4.5f, 3.2f, 3.5f, -4, 0xE8E8E8).b(-1.8f, 3.5f, -4.4f, 1.8f, 4.8f, -4, 0xE0E0E0)
            .b(-2.6f, -2.8f, -4.75f, 2.6f, -1.8f, -4.55f, 0xFFFFFF).b(-1.2f, -1.4f, -4.7f, 1.2f, -0.8f, -4.55f, 0x9A5A5A).done());
        BUILTIN.add(new D("sunglasses", "Sunglasses", "face").b(-4.2f, -5.4f, -4.55f, 4.2f, -5, -4.25f, 0x111111).b(-3.8f, -5, -4.6f, -0.6f, -3.2f, -4.25f, 0x0A0A0A).b(0.6f, -5, -4.6f, 3.8f, -3.2f, -4.25f, 0x0A0A0A)
            .g().b(-4.4f, -5.4f, -4.25f, -4.15f, -5, 0.5f, 0x111111).mirror().done());
        BUILTIN.add(new D("3dglasses", "3D Glasses", "face").b(-4.2f, -5.4f, -4.55f, 4.2f, -5, -4.25f, 0xF4F4F4).b(-3.8f, -5, -4.6f, -0.6f, -3.2f, -4.25f, 0xE02030).b(0.6f, -5, -4.6f, 3.8f, -3.2f, -4.25f, 0x2AC8E0)
            .g().b(-4.4f, -5.4f, -4.25f, -4.15f, -5, 0.5f, 0xF4F4F4).mirror().done());
        BUILTIN.add(new D("nerd", "Round Glasses", "face").g().b(-3.8f, -5.2f, -4.5f, -0.8f, -4.8f, -4.3f, 0x2A2A2A).b(-3.8f, -3.2f, -4.5f, -0.8f, -2.8f, -4.3f, 0x2A2A2A).b(-3.8f, -4.8f, -4.5f, -3.4f, -3.2f, -4.3f, 0x2A2A2A)
            .b(-1.2f, -4.8f, -4.5f, -0.8f, -3.2f, -4.3f, 0x2A2A2A).b(-4.3f, -5, -4.3f, -4.1f, -4.6f, 0.5f, 0x2A2A2A).mirror().b(-0.8f, -4.4f, -4.5f, 0.8f, -4.1f, -4.3f, 0x2A2A2A).done());
        BUILTIN.add(new D("mustache", "Mustache", "face").b(-2.5f, -2.6f, -4.45f, 2.5f, -1.8f, -4.15f, 0x3A2410).g().b(-3.4f, -2.2f, -4.45f, -2.5f, -1.2f, -4.15f, 0x3A2410).mirror().done());
        BUILTIN.add(new D("ninja", "Ninja Mask", "face").b(-4.3f, -3.3f, -4.35f, 4.3f, 0.1f, 4.3f, 0x1A1A1A).done());
        BUILTIN.add(new D("clown", "Clown Nose", "face").b(-0.9f, -3.5f, -5.4f, 0.9f, -1.9f, -4.1f, 0xE02020).done());
        BUILTIN.add(new D("eyepatch", "Eye Patch", "face").b(0.8f, -5.2f, -4.45f, 3.4f, -2.8f, -4.2f, 0x111111).b(-4.3f, -6.4f, -4.35f, 4.3f, -6, -4.15f, 0x111111).done());

        // ---------------- ABOVE the head
        BUILTIN.add(new D("halo", "Halo", "above").g().ring(3.6f, -0.4f, 0, 0.8f, 0xFFE46A).anim(A_BOB).done());
        BUILTIN.add(new D("star", "Spinning Star", "above").g().b(-0.6f, -3, -0.6f, 0.6f, 0, 0.6f, 0xFFD23D).b(-1.5f, -2.1f, -0.5f, 1.5f, -0.9f, 0.5f, 0xFFD23D).rot(0, -1.5f, 0, 0, 0, 0, A_SPIN).done());
        BUILTIN.add(new D("heart", "Heart", "above").g().b(-2, -3, -0.5f, -0.2f, -1.6f, 0.5f, 0xFF2A5A).b(0.2f, -3, -0.5f, 2, -1.6f, 0.5f, 0xFF2A5A).b(-1.6f, -1.6f, -0.5f, 1.6f, -0.6f, 0.5f, 0xFF2A5A)
            .b(-0.8f, -0.6f, -0.5f, 0.8f, 0.2f, 0.5f, 0xFF2A5A).rot(0, -1.4f, 0, 0, 0, 0, A_SPIN).done());
        BUILTIN.add(new D("cloud", "Rain Cloud", "above").g().b(-4, -4, -2.5f, 4, -1.5f, 2.5f, 0xC8CCD8).b(-2.5f, -5.5f, -2, 2.5f, -4, 2, 0xDDE0EA).anim(A_BOB)
            .b(-3, -0.5f, -1, -2.6f, 1, -0.6f, 0x3D8BFF).b(-0.2f, 0.5f, 0.6f, 0.2f, 2, 1, 0x3D8BFF).b(2.4f, -0.2f, -0.4f, 2.8f, 1.3f, 0, 0x3D8BFF).done());
        BUILTIN.add(new D("minicrown", "Floating Crown", "above").g().ring(2.5f, -2, 0, 0.5f, 0xFFC83D).b(-2.5f, -3, -2.5f, -1.8f, -2, -1.8f, 0xFFC83D).b(1.8f, -3, -2.5f, 2.5f, -2, -1.8f, 0xFFC83D)
            .b(-2.5f, -3, 1.8f, -1.8f, -2, 2.5f, 0xFFC83D).b(1.8f, -3, 1.8f, 2.5f, -2, 2.5f, 0xFFC83D).rot(0, -1, 0, 0, 0, 0, A_SPIN).done());

        // ---------------- BACK (the back of the body is z = +2, body y 0..12)
        BUILTIN.add(new D("angel", "Angel Wings", "wings").g().b(1, 0, 2.4f, 12, 4, 2.9f, 0xFFFFFF).b(1, 4, 2.4f, 10, 8, 2.9f, 0xF2F2FA).b(1, 8, 2.4f, 7, 12, 2.9f, 0xE6E6F2)
            .rot(1, 2, 2.6f, 0, -25, 0, A_FLAP_L).mirror().done());
        BUILTIN.add(new D("devil", "Devil Wings", "wings").g().b(1, 0, 2.4f, 11, 1, 2.9f, 0x3A0A0A).b(1, 1, 2.4f, 11, 5, 2.8f, 0x8A1414).b(1, 5, 2.4f, 8, 9, 2.8f, 0x8A1414).b(10, -1, 2.4f, 11.5f, 1, 2.9f, 0x3A0A0A)
            .rot(1, 2, 2.6f, 0, -25, 0, A_FLAP_L).mirror().done());
        BUILTIN.add(new D("butterfly", "Butterfly Wings", "wings").g().b(0.5f, -2, 2.4f, 9, 5, 2.7f, 0x3DB5FF).b(2, -1, 2.35f, 7, 3, 2.75f, 0xFFB02E).b(0.5f, 5, 2.4f, 6, 11, 2.7f, 0x8A5AF0)
            .rot(0.5f, 4, 2.5f, 0, -20, 0, A_FLAP_L).mirror().done());
        BUILTIN.add(new D("dragon", "Dragon Wings", "wings").g().b(1, 0, 2.4f, 13, 1, 3, 0x1A3A1A).b(1, 1, 2.45f, 13, 5, 2.85f, 0x2A6A2A).b(1, 5, 2.45f, 10, 9, 2.85f, 0x2A6A2A).b(1, 9, 2.45f, 6, 12, 2.85f, 0x2A6A2A)
            .b(12, -1.5f, 2.4f, 13.5f, 0, 3, 0xEEE4C8).rot(1, 2, 2.6f, 0, -28, 0, A_FLAP_L).mirror().done());
        BUILTIN.add(new D("backpack", "Backpack", "back").b(-3.5f, 1, 2, 3.5f, 10, 5.5f, 0x8A5A2A).b(-2.5f, 5, 5.5f, 2.5f, 9, 6.4f, 0x7A4A1A).b(-3.5f, 1, 2, 3.5f, 2.5f, 5.6f, 0x6A3A12)
            .g().b(-3, 0, -2.3f, -2, 7, 2, 0x5A3010).mirror().done());
        BUILTIN.add(new D("jetpack", "Jetpack", "back").g().b(-3.6f, 1, 2, -0.4f, 10, 5.2f, 0x9AA0AA).b(-3.3f, 0, 2.3f, -0.7f, 1, 4.9f, 0x6A6F79).b(-3, 10, 2.6f, -1, 11, 4.6f, 0x4A4F59).mirror()
            .g().b(-2.8f, 11, 2.8f, -1.2f, 13.5f, 4.4f, 0xFF8A1A).mirror().anim(A_FLICKER).done());
        BUILTIN.add(new D("sword", "Sword on Back", "back").g().b(-0.6f, -7, 2.2f, 0.6f, 8, 2.8f, 0xD8DCE6).b(-2.5f, 8, 2.1f, 2.5f, 9, 2.9f, 0x6A4A2A).b(-0.5f, 9, 2.2f, 0.5f, 13, 2.8f, 0x3A2410)
            .rot(0, 3, 2.5f, 0, 0, 40, A_NONE).done());
        BUILTIN.add(new D("tail", "Fox Tail", "back").g().b(-1.5f, 10, 2, 1.5f, 13, 8, 0xE8781E).b(-1.5f, 10, 8, 1.5f, 13, 10, 0xFFFFFF).rot(0, 11, 2, -25, 0, 0, A_WAG).done());

        // ---------------- NECK / CHEST (the front of the body is z = -2)
        BUILTIN.add(new D("scarf", "Scarf", "body").b(-4.4f, -0.4f, -2.4f, 4.4f, 1.8f, 2.4f, 0xD02A2A).b(1, 1.8f, -2.7f, 3, 8, -2.3f, 0xD02A2A).b(1, 6, -2.75f, 3, 6.6f, -2.65f, 0xFFFFFF).done());
        BUILTIN.add(new D("bowtie", "Bow Tie", "body").b(-0.6f, 0.6f, -2.6f, 0.6f, 1.8f, -2.1f, 0xA01010).g().b(-2.6f, 0.2f, -2.5f, -0.6f, 2.2f, -2.15f, 0xD02020).mirror().done());
        BUILTIN.add(new D("tie", "Tie", "body").b(-0.9f, 0.4f, -2.5f, 0.9f, 1.6f, -2.1f, 0x1E3F9A).b(-0.7f, 1.6f, -2.4f, 0.7f, 8, -2.1f, 0x2A5AD6).done());
        BUILTIN.add(new D("medal", "Gold Medal", "body").g().b(-2.2f, 0, -2.3f, -1.7f, 4.5f, -2.1f, 0x2A5AD6).mirror().b(-1.7f, 4, -2.3f, 1.7f, 4.6f, -2.1f, 0x2A5AD6)
            .b(-1.4f, 4.6f, -2.6f, 1.4f, 7.4f, -2.1f, 0xFFC83D).done());
        BUILTIN.add(new D("necklace", "Diamond Necklace", "body").b(-3, 0, -2.3f, 3, 0.4f, -2.1f, 0xE0E4EA).b(-0.8f, 0.4f, -2.5f, 0.8f, 2.2f, -2.1f, 0x4AE8E0).done());

        // ---------------- SHOULDER ANIMALS (feet at y = 0, the front is -z; small like a parrot)
        BUILTIN.add(eyes(new D("s_parrot", "Parrot", "shoulder").b(-1.5f, -5.5f, -1, 1.5f, -1, 2, 0xE02A2A).b(-1.5f, -8, -2, 1.5f, -5.5f, 1, 0xE02A2A).b(-0.5f, -7.2f, -3, 0.5f, -5.8f, -2, 0x3A3A3A)
            .b(-0.5f, -8.8f, -1, 0.5f, -8, 0.5f, 0xFFC81A).b(-1, -1.5f, 2, 1, 1.5f, 2.8f, 0x2A6AE0).b(-1, 0, -0.2f, -0.3f, 0.2f, 0.8f, 0x3A3A3A).b(0.3f, 0, -0.2f, 1, 0.2f, 0.8f, 0x3A3A3A)
            .g().b(-2, -5.2f, -0.6f, -1.5f, -1.8f, 2, 0x2A6AE0).mirror(), -7.4f, -2.05f).done());
        BUILTIN.add(eyes(new D("s_cat", "Cat", "shoulder").b(-1.5f, -3.5f, -1, 1.5f, 0, 3, 0xE8961E).b(-2, -6.5f, -2.5f, 2, -3.5f, 0.5f, 0xE8961E).b(-1, -4.8f, -2.7f, 1, -3.8f, -2.5f, 0xFFF0DC)
            .g().b(-2, -7.5f, -1, -1, -6.5f, 0, 0xE8961E).mirror().b(-0.5f, -1.5f, 3, 0.5f, -0.5f, 6, 0xC8761A), -5.6f, -2.55f).done());
        BUILTIN.add(eyes(new D("s_fox", "Fox", "shoulder").b(-1.5f, -3.5f, -1, 1.5f, 0, 3, 0xE8781E).b(-1, -3.3f, -1.1f, 1, -1, -1, 0xFFFFFF).b(-2, -6.5f, -2.5f, 2, -3.5f, 0.5f, 0xE8781E)
            .b(-1, -5, -3.6f, 1, -3.6f, -2.5f, 0xFFFFFF).b(-0.4f, -5, -3.8f, 0.4f, -4.4f, -3.6f, 0x111111).g().b(-2, -7.8f, -1, -0.8f, -6.5f, 0, 0xE8781E).mirror()
            .b(-1.2f, -2, 3, 1.2f, 0, 6, 0xE8781E).b(-1.2f, -2, 6, 1.2f, 0, 7, 0xFFFFFF), -5.6f, -2.55f).done());
        BUILTIN.add(eyes(new D("s_bunny", "Bunny", "shoulder").b(-1.5f, -3, -1, 1.5f, 0, 2.5f, 0xF0F0F0).b(-1.5f, -5.5f, -2.2f, 1.5f, -3, 0.5f, 0xF0F0F0).b(-0.3f, -4.2f, -2.4f, 0.3f, -3.8f, -2.2f, 0xFF9AC8)
            .g().b(-1.3f, -9, -0.6f, -0.5f, -5.5f, 0.2f, 0xF0F0F0).mirror().b(-0.7f, -1.8f, 2.5f, 0.7f, -0.4f, 3.4f, 0xFFFFFF), -4.7f, -2.25f).done());
        BUILTIN.add(eyes(new D("s_chick", "Chick", "shoulder").b(-1.5f, -3.5f, -1.5f, 1.5f, 0, 1.5f, 0xFFE04A).b(-0.6f, -2.6f, -2.3f, 0.6f, -1.8f, -1.5f, 0xFF8A1A)
            .g().b(-2, -2.8f, -0.8f, -1.5f, -1, 1, 0xF0C83A).mirror(), -2.9f, -1.55f).done());
        BUILTIN.add(eyes(new D("s_frog", "Frog", "shoulder").b(-2, -2, -2, 2, 0, 2, 0x4AA83A).b(-2, -2.6f, -2, 2, -2, 0.5f, 0x4AA83A).g().b(-1.8f, -3.4f, -1.8f, -0.6f, -2.6f, -0.6f, 0x4AA83A).mirror()
            .b(-1.6f, -0.8f, -2.05f, 1.6f, -0.5f, -2, 0x2A6A1E), -3.1f, -1.85f).done());
        BUILTIN.add(eyes(new D("s_axolotl", "Axolotl", "shoulder").b(-1.2f, -2, -1, 1.2f, 0, 4, 0xFF9AC8).b(-1.8f, -3.5f, -3, 1.8f, -0.5f, -0.5f, 0xFF9AC8).b(-0.3f, -2.6f, 4, 0.3f, -0.4f, 6.5f, 0xFF7AB0)
            .g().b(-2.8f, -3.8f, -1.5f, -1.8f, -1.2f, -1, 0xE04A8A).mirror().b(-1.5f, -4.4f, -1.5f, 1.5f, -3.5f, -1, 0xE04A8A), -2.6f, -3.05f).done());
        BUILTIN.add(eyes(new D("s_bee", "Bee", "shoulder").g().b(-1.5f, -4, -2, 1.5f, -1, 2.5f, 0xFFC81A).b(-1.55f, -4.05f, -0.5f, 1.55f, -0.95f, 0.3f, 0x1A1A1A).b(-1.55f, -4.05f, 1.2f, 1.55f, -0.95f, 1.8f, 0x1A1A1A)
            .b(-0.2f, -2.8f, 2.5f, 0.2f, -2.2f, 3.2f, 0x1A1A1A).anim(A_BOB).g().b(-3.5f, -4.4f, -0.5f, -0.5f, -4.1f, 1.5f, 0xCFE8FF).rot(-0.5f, -4.2f, 0, 0, 0, -15, A_FLAP_L).mirror(), -3, -2.05f).done());
        BUILTIN.add(eyes(new D("s_penguin", "Penguin", "shoulder").b(-1.5f, -5, -1.2f, 1.5f, 0, 1.5f, 0x1A1A2A).b(-1.1f, -4, -1.3f, 1.1f, -0.3f, -1.2f, 0xF4F4F4).b(-0.5f, -4, -2, 0.5f, -3.4f, -1.2f, 0xFF9A1A)
            .g().b(-1.9f, -4, -0.5f, -1.5f, -1.2f, 1, 0x1A1A2A).mirror().b(-1, 0, -1.6f, -0.2f, 0.2f, 0, 0xFF9A1A).b(0.2f, 0, -1.6f, 1, 0.2f, 0, 0xFF9A1A), -4.4f, -1.25f).done());
        BUILTIN.add(eyes(new D("s_dragon", "Mini Dragon", "shoulder").b(-1.3f, -3.5f, -1, 1.3f, -0.8f, 3, 0x6A2AC8).b(-1.2f, -6, -2.6f, 1.2f, -3.5f, -0.2f, 0x6A2AC8).b(-0.8f, -5, -3.8f, 0.8f, -3.8f, -2.6f, 0x5A1AB0)
            .g().b(-1, -7, -1, -0.5f, -6, 0, 0xEEE4C8).mirror().b(-0.4f, -1.6f, 3, 0.4f, -0.8f, 6, 0x5A1AB0).g().b(-0.8f, -0.8f, -0.5f, -0.2f, 0, 0.4f, 0x5A1AB0).mirror()
            .g().b(1.3f, -4.6f, 0, 5, -4.2f, 2.5f, 0xB07CFF).rot(1.3f, -4.4f, 1, 0, 0, -20, A_FLAP_R).mirror(), -5.2f, -2.65f).done());
        BUILTIN.add(eyes(new D("s_owl", "Owl", "shoulder").b(-1.8f, -5.5f, -1.5f, 1.8f, 0, 1.5f, 0x8A6A4A).b(-1.2f, -4, -1.6f, 1.2f, -0.5f, -1.5f, 0xD8C8A8).b(-0.3f, -4.6f, -1.9f, 0.3f, -3.9f, -1.5f, 0xFFB02E)
            .g().b(-1.8f, -6.3f, -0.5f, -1, -5.5f, 0.3f, 0x6A4A2A).b(-2.2f, -4.8f, -1, -1.8f, -1, 1.2f, 0x6A4A2A).mirror(), -4.9f, -1.55f).done());
        BUILTIN.add(eyes(new D("s_slime", "Slime", "shoulder").b(-2, -4, -2, 2, 0, 2, 0x6AD65A).b(-1.2f, -1.6f, -2.05f, 0.2f, -1.2f, -2, 0x2A7A2A), -2.9f, -2.05f).done());
    }

    static {
        // ---------------- AURAS (around the whole player: feet y 24, waist y 12, head top y -8). See-through and glowing.
        BUILTIN.add(new D("a_rings", "Magic Rings", "aura").circle(9, 23.6f, 28, 0.9f, 0xC03DE0FF, A_SPIN).circle(7.5f, 12, 24, 0.7f, 0xA0B07CFF, A_SPIN_REV)
            .circle(6, -1, 20, 0.6f, 0x903DE0FF, A_SPIN).done());
        D orbs = new D("a_orbs", "Orbiting Orbs", "aura");
        int[] oc = {0xE0FF4FA3, 0xE03DD5FF, 0xE0FFD23D, 0xE03DDC84, 0xE0B07CFF, 0xE0FF8A3D};
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6;
            float cx = (float) (Math.cos(a) * 9), cz = (float) (Math.sin(a) * 9), y = 8 + (i % 3) * 3;
            orbs.g().ba(cx - 1, y - 1, cz - 1, cx + 1, y + 1, cz + 1, oc[i]).ba(cx - 1.5f, y - 1.5f, cz - 1.5f, cx + 1.5f, y + 1.5f, cz + 1.5f, oc[i] & 0x40FFFFFF).rot(0, y, 0, 0, 0, 0, A_SPIN);
        }
        BUILTIN.add(orbs.done());
        D fire = new D("a_fire", "Fire Aura", "aura");
        for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2 * i / 18;
            float r = 6.5f + (i % 3), cx = (float) (Math.cos(a) * r), cz = (float) (Math.sin(a) * r), h = 3 + (i * 7 % 5);
            fire.g().ba(cx - 0.6f, 24 - h, cz - 0.6f, cx + 0.6f, 24, cz + 0.6f, i % 2 == 0 ? 0xD0FF8A1A : 0xD0FFD23D).rot(0, 24, 0, 0, 0, 0, A_FLICKER);
            fire.g().ba(cx - 0.3f, 22, cz - 0.3f, cx + 0.3f, 22.6f, cz + 0.3f, 0xC0FFB02E).rot(0, 22, 0, 0, 0, 0, A_RISE);
        }
        BUILTIN.add(fire.done());
        D hearts = new D("a_hearts", "Heart Aura", "aura");
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 * i / 5;
            float cx = (float) (Math.cos(a) * 9), cz = (float) (Math.sin(a) * 9), y = 6 + (i % 2) * 6;
            hearts.g().ba(cx - 1.6f, y - 1.2f, cz - 0.4f, cx - 0.2f, y, cz + 0.4f, 0xE0FF2A5A).ba(cx + 0.2f, y - 1.2f, cz - 0.4f, cx + 1.6f, y, cz + 0.4f, 0xE0FF2A5A)
                .ba(cx - 1.3f, y, cz - 0.4f, cx + 1.3f, y + 0.9f, cz + 0.4f, 0xE0FF2A5A).ba(cx - 0.6f, y + 0.9f, cz - 0.4f, cx + 0.6f, y + 1.6f, cz + 0.4f, 0xE0FF2A5A)
                .rot(0, y, 0, 0, 0, 0, A_SPIN);
        }
        BUILTIN.add(hearts.done());
        D snow = new D("a_snow", "Snow Aura", "aura");
        java.util.Random rs = new java.util.Random(7);
        for (int i = 0; i < 40; i++) {
            double a = rs.nextDouble() * Math.PI * 2; float r = 5 + rs.nextFloat() * 5, cx = (float) (Math.cos(a) * r), cz = (float) (Math.sin(a) * r), s = 0.35f + rs.nextFloat() * 0.3f;
            snow.g().ba(cx - s, -3 - s, cz - s, cx + s, -3 + s, cz + s, 0xE0FFFFFF).anim(A_FALL);
        }
        BUILTIN.add(snow.done());
        D gal = new D("a_galaxy", "Star Ring", "aura");
        gal.circle(10, 6, 36, 0.5f, 0xE0FFFFFF, A_SPIN).circle(8.5f, 6.5f, 30, 0.8f, 0xA0B07CFF, A_SPIN).circle(11.5f, 5.5f, 30, 0.6f, 0x903D8BFF, A_SPIN);
        for (int i = gal.s.boxes.size() - 96; i < gal.s.boxes.size(); i++) gal.s.boxes.get(i).rx = 18;   // a tilted ring
        BUILTIN.add(gal.done());
        D zap = new D("a_zap", "Electric Aura", "aura");
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            float cx = (float) (Math.cos(a) * 8), cz = (float) (Math.sin(a) * 8);
            zap.g().ba(cx - 0.3f, 2, cz - 0.3f, cx + 0.3f, 8, cz + 0.3f, 0xE0FFF36A).ba(cx - 0.3f, 7.4f, cz - 0.3f, cx + 2, 8, cz + 0.3f, 0xE0FFF36A)
                .ba(cx + 1.4f, 8, cz - 0.3f, cx + 2, 15, cz + 0.3f, 0xE0FFF36A).rot(0, 8, 0, 0, 0, 0, A_FLICKER);
        }
        zap.circle(9, 23.6f, 24, 0.6f, 0xC0FFF36A, A_SPIN_FAST);
        BUILTIN.add(zap.done());
        D bubbles = new D("a_bubbles", "Bubbles", "aura");
        java.util.Random rb = new java.util.Random(3);
        for (int i = 0; i < 24; i++) {
            double a = rb.nextDouble() * Math.PI * 2; float r = 5 + rb.nextFloat() * 5, cx = (float) (Math.cos(a) * r), cz = (float) (Math.sin(a) * r), s = 0.5f + rb.nextFloat() * 0.6f;
            bubbles.g().ba(cx - s, 22 - s, cz - s, cx + s, 22 + s, cz + s, 0x903DD5FF).anim(A_RISE);
        }
        BUILTIN.add(bubbles.done());
        D vortex = new D("a_vortex", "Vortex", "aura");   // a spiral of lights from the feet up
        for (int i = 0; i < 30; i++) {
            double a = i * 0.55; float r = 9 - i * 0.12f, y = 24 - i * 0.95f;
            float cx = (float) (Math.cos(a) * r), cz = (float) (Math.sin(a) * r);
            int cl = Ui.mix(0xFF3DD5FF, 0xFFB07CFF, i / 30f);
            vortex.g().ba(cx - 0.45f, y - 0.45f, cz - 0.45f, cx + 0.45f, y + 0.45f, cz + 0.45f, (0xD0 << 24) | (cl & 0xFFFFFF)).rot(0, y, 0, 0, 0, 0, A_SPIN_FAST);
        }
        BUILTIN.add(vortex.done());
        D rune = new D("a_rune", "Rune Circle", "aura");   // a magic circle on the ground
        rune.circle(10, 23.8f, 40, 0.5f, 0xD0B07CFF, A_SPIN).circle(7.5f, 23.8f, 30, 0.4f, 0xC03DD5FF, A_SPIN_REV);
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6; float cx = (float) (Math.cos(a) * 8.8), cz = (float) (Math.sin(a) * 8.8);
            rune.g().ba(cx - 0.9f, 23.6f, cz - 0.9f, cx + 0.9f, 24, cz + 0.9f, 0xE0FFD23D).rot(0, 23.8f, 0, 0, 0, 0, A_SPIN);
        }
        BUILTIN.add(rune.done());
        D leaves = new D("a_leaves", "Falling Leaves", "aura");
        java.util.Random rl = new java.util.Random(11);
        int[] lc = {0xE0E8781E, 0xE0D0402A, 0xE0FFB02E, 0xE07AB83A};
        for (int i = 0; i < 26; i++) {
            double a = rl.nextDouble() * Math.PI * 2; float r = 5 + rl.nextFloat() * 5, cx = (float) (Math.cos(a) * r), cz = (float) (Math.sin(a) * r);
            leaves.g().ba(cx - 0.7f, -3 - 0.15f, cz - 0.5f, cx + 0.7f, -3 + 0.15f, cz + 0.5f, lc[i % 4]).anim(A_FALL);
        }
        BUILTIN.add(leaves.done());
        D crownL = new D("a_lightcrown", "Light Pillar", "aura");   // soft light column around you
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12; float cx = (float) (Math.cos(a) * 8), cz = (float) (Math.sin(a) * 8);
            crownL.g().ba(cx - 0.3f, -6, cz - 0.3f, cx + 0.3f, 24, cz + 0.3f, 0x40FFF0A0).rot(0, 9, 0, 0, 0, 0, A_SPIN);
        }
        crownL.circle(8, 24, 24, 0.7f, 0xA0FFE46A, A_SPIN).circle(8, -6, 24, 0.7f, 0xA0FFE46A, A_SPIN);
        BUILTIN.add(crownL.done());
    }

    /**
     * Feather wings: rows of plates (top row longest), one colour (ARGB) per row, both sides, flapping.
     * len = length of the top row, step = how much shorter each row gets, angle = how far they open.
     */
    private static Shape wings(String key, String name, int[] rows, float len, float step, float rowH, float angle) {
        D d = new D(key, name, "wings").g();
        for (int i = 0; i < rows.length; i++) {
            float l = Math.max(2, len - i * step), y0 = -1 + i * rowH;
            d.ba(1, y0, 2.4f, 1 + l, y0 + rowH, 2.9f, rows[i]);
            d.ba(1 + l - 1.2f, y0 + rowH - 0.6f, 2.45f, 1 + l + 0.4f, y0 + rowH + 0.4f, 2.85f, rows[i]);   // feather tip
        }
        return d.rot(1, 2, 2.6f, 0, -angle, 0, A_FLAP_L).mirror().done();
    }

    static {
        // ---------------- WINGS
        BUILTIN.add(wings("phoenix", "Phoenix Wings", new int[]{0xFFFFE04A, 0xFFFFB02E, 0xFFFF7A1A, 0xFFE8421A, 0xFFB01A10}, 14, 2, 2.6f, 25));
        BUILTIN.add(wings("ice", "Ice Wings", new int[]{0xD0E8F8FF, 0xC0BFE8FF, 0xB09AD8FF, 0xA07AC8FF}, 12, 2.2f, 3, 25));
        BUILTIN.add(wings("rainbow", "Rainbow Wings", new int[]{0xFFFF4A4A, 0xFFFFA02E, 0xFFFFE04A, 0xFF4AD66A, 0xFF3DA8FF, 0xFFA05AF0}, 13, 1.6f, 2.1f, 25));
        BUILTIN.add(wings("golden", "Golden Wings", new int[]{0xFFFFF0A0, 0xFFFFD23D, 0xFFE8B020, 0xFFC89010}, 13, 2, 3, 22));
        BUILTIN.add(wings("raven", "Raven Wings", new int[]{0xFF2A2A34, 0xFF1E1E26, 0xFF16161C, 0xFF101014}, 13, 1.8f, 3, 28));
        BUILTIN.add(wings("crystal", "Crystal Wings", new int[]{0xC0E8C8FF, 0xB0C89AFF, 0xA0A86AF0, 0x909A4AE0}, 12, 2, 3, 24));
        BUILTIN.add(wings("cupid", "Cupid Wings", new int[]{0xFFFFFFFF, 0xFFFFE6F0, 0xFFFFCCE0}, 7, 1.5f, 2.4f, 20));
        BUILTIN.add(wings("galaxyw", "Galaxy Wings", new int[]{0xFF2A1A5A, 0xFF3A1A7A, 0xFF4A2A9A, 0xFF2A1A6A}, 13, 1.8f, 3, 25));
        Shape gw = BUILTIN.get(BUILTIN.size() - 1);   // a few stars on the galaxy wings
        java.util.Random rw = new java.util.Random(5);
        for (int i = 0; i < 14; i++) {
            Box b = new Box(); float sx = 2 + rw.nextFloat() * 9, sy = rw.nextFloat() * 10;
            b.x0 = sx; b.x1 = sx + 0.4f; b.y0 = sy; b.y1 = sy + 0.4f; b.z0 = 2.95f; b.z1 = 3.05f; b.col = 0xFFFFFFFF;
            b.px = 1; b.py = 2; b.pz = 2.6f; b.ry = -25; b.anim = A_FLAP_L;
            gw.boxes.add(b);
            Box m = b.copy(); m.x0 = -b.x1; m.x1 = -b.x0; m.px = -1; m.ry = 25; m.anim = A_FLAP_R; gw.boxes.add(m);
        }
        gw.bounds();
        D bat = new D("bat", "Bat Wings", "wings").g();
        bat.b(1, 0, 2.4f, 12, 0.8f, 3, 0x2A2A2A).b(4, 0.8f, 2.45f, 4.6f, 9, 2.95f, 0x2A2A2A).b(8, 0.8f, 2.45f, 8.6f, 7, 2.95f, 0x2A2A2A)
            .b(1, 0.8f, 2.5f, 12, 5, 2.9f, 0x4A3A4A).b(1, 5, 2.5f, 8.6f, 8, 2.9f, 0x4A3A4A).b(1, 8, 2.5f, 4.6f, 10, 2.9f, 0x4A3A4A)
            .rot(1, 2, 2.6f, 0, -28, 0, A_FLAP_L).mirror();
        BUILTIN.add(bat.done());
        D mecha = new D("mecha", "Mech Wings", "wings").g();
        mecha.b(1, 0, 2.3f, 3, 3, 3.2f, 0x6A6F79).b(3, 0.5f, 2.4f, 13, 2, 3, 0x9AA0AA).b(3, 2.5f, 2.4f, 11, 4, 3, 0x9AA0AA).b(3, 4.5f, 2.4f, 9, 6, 3, 0x9AA0AA)
            .ba(12, 0.8f, 2.35f, 13, 1.7f, 3.05f, 0xFF3DE0FF).ba(10, 2.8f, 2.35f, 11, 3.7f, 3.05f, 0xFF3DE0FF).ba(8, 4.8f, 2.35f, 9, 5.7f, 3.05f, 0xFF3DE0FF)
            .rot(1, 2, 2.6f, 0, -20, 0, A_FLAP_L).mirror();
        BUILTIN.add(mecha.done());
        BUILTIN.add(new D("fairy", "Fairy Wings", "wings").g().ba(0.5f, -3, 2.4f, 8, 4, 2.6f, 0xA0FFB0E0).ba(1.5f, -2, 2.35f, 6, 2.5f, 2.65f, 0xB0B0E8FF)
            .ba(0.5f, 4, 2.4f, 5.5f, 10, 2.6f, 0xA0C8A8FF).rot(0.5f, 3, 2.5f, 0, -22, 0, A_FLAP_L).mirror().done());
        BUILTIN.add(new D("beew", "Bee Wings", "wings").g().ba(0.5f, 0, 2.4f, 6, 3, 2.55f, 0xA0E8F4FF).ba(0.5f, 3, 2.4f, 4.5f, 5, 2.55f, 0x90E8F4FF)
            .rot(0.5f, 2, 2.5f, 0, -15, 0, A_FLAP_L).mirror().done());
    }

    static {
        // ================= big extra pack =================
        // ---- HATS (head top y -8, x/z -4..4, front -z)
        BUILTIN.add(new D("jester", "Jester Hat", "hat").b(-4.4f, -9.5f, -4.4f, 4.4f, -8, 4.4f, 0x6A2AC8)
            .g().b(-4.4f, -11.5f, -2, -1, -9.5f, 2, 0xD02A2A).b(-7, -12.5f, -1.5f, -4, -10.5f, 1.5f, 0xD02A2A).b(-8.4f, -12, -0.9f, -7, -10.6f, 0.9f, 0xFFD23D).mirror()
            .b(-1.5f, -12.5f, -1.5f, 1.5f, -9.5f, 1.5f, 0x3DAA4A).b(-0.9f, -14, -0.9f, 0.9f, -12.5f, 0.9f, 0xFFD23D).done());
        BUILTIN.add(new D("fez", "Fez", "hat").b(-3, -12, -3, 3, -8, 3, 0xC01A20).b(-0.3f, -12.2f, -0.3f, 0.3f, -12, 0.3f, 0x111111).b(0, -12.1f, -0.2f, 3.3f, -11.8f, 0.2f, 0x111111)
            .b(3, -11.8f, -0.4f, 3.6f, -9.5f, 0.4f, 0x111111).done());
        BUILTIN.add(new D("samurai", "Samurai Helmet", "hat").b(-4.6f, -9.6f, -4.6f, 4.6f, -6.5f, 4.6f, 0x2A2A34).b(-3.6f, -10.8f, -3.6f, 3.6f, -9.6f, 3.6f, 0x2A2A34)
            .g().b(-6.5f, -8, -4.8f, -4.5f, -4.5f, 4.6f, 0x3A3A48).mirror().b(-4.6f, -7, 4.5f, 4.6f, -3, 5.3f, 0x3A3A48)
            .g().b(-4, -13.5f, -4.8f, -0.3f, -12.8f, -4.4f, 0xFFC83D).b(-4.4f, -15, -4.8f, -3.6f, -12.8f, -4.4f, 0xFFC83D).mirror().b(-0.6f, -11, -4.8f, 0.6f, -9.6f, -4.5f, 0xFFC83D).done());
        BUILTIN.add(new D("astronaut", "Astronaut Helmet", "hat").ba(-5, -9, -5, 5, 1, 5, 0x60BFE8FF).b(-5.2f, 0.5f, -5.2f, 5.2f, 1.5f, 5.2f, 0xE8E8EE)
            .b(-5.2f, -9.4f, -5.2f, 5.2f, -8.8f, 5.2f, 0xE8E8EE).b(4.8f, -6, -1, 5.6f, -3, 1, 0xD02A2A).b(-5.6f, -6, -1, -4.8f, -3, 1, 0x3D8BFF).done());
        BUILTIN.add(new D("knight", "Knight Helmet", "hat").b(-4.6f, -9, -4.6f, 4.6f, 0.4f, 4.6f, 0xA8ACB8).b(-4.7f, -5.2f, -4.75f, 4.7f, -4.4f, -4.6f, 0x1A1A1A)
            .b(-0.4f, -4.4f, -4.75f, 0.4f, -1, -4.6f, 0x1A1A1A).b(-0.6f, -13, -1, 0.6f, -9, 3, 0xD02A2A).b(-4.8f, -9.2f, -4.8f, 4.8f, -8.6f, 4.8f, 0x8A8E98).done());
        BUILTIN.add(new D("headband", "Ninja Headband", "hat").ring(4.3f, -7, -5.5f, 0.3f, 0xD02020).b(-1.4f, -6.9f, -4.4f, 1.4f, -5.6f, -4.3f, 0xB8BCC8)
            .g().b(-1, -6.8f, 4.3f, 0, -5.8f, 8, 0xD02020).rot(-0.5f, -6.3f, 4.3f, 25, 0, 0, A_WAG).g().b(0.4f, -6.6f, 4.3f, 1.4f, -5.6f, 7, 0xD02020).rot(0.9f, -6.1f, 4.3f, 35, 0, 0, A_WAG).done());
        BUILTIN.add(new D("flowerpot", "Flower Pot", "hat").b(-3, -11, -3, 3, -8, 3, 0x9A4A2A).b(-3.4f, -11.8f, -3.4f, 3.4f, -11, 3.4f, 0xB05A32).b(-2.6f, -11.9f, -2.6f, 2.6f, -11.8f, 2.6f, 0x5A3A1A)
            .b(-0.3f, -16, -0.3f, 0.3f, -11.8f, 0.3f, 0x3DAA4A).b(-1.6f, -14, -0.2f, -0.3f, -13.4f, 0.2f, 0x3DAA4A).b(-1.3f, -18, -1.3f, 1.3f, -16, 1.3f, 0xFF4FA3).b(-0.5f, -17.4f, -1.4f, 0.5f, -16.6f, -1.3f, 0xFFD23D).done());
        BUILTIN.add(new D("cactus", "Tiny Cactus", "hat").b(-2.6f, -10, -2.6f, 2.6f, -8, 2.6f, 0xC06A3A).b(-1.4f, -16, -1.4f, 1.4f, -10, 1.4f, 0x3D9A3A)
            .b(1.4f, -14, -0.7f, 3, -13, 0.7f, 0x3D9A3A).b(2.2f, -15.5f, -0.7f, 3, -14, 0.7f, 0x3D9A3A).b(-3, -12.5f, -0.7f, -1.4f, -11.5f, 0.7f, 0x3D9A3A).b(-3, -13.6f, -0.7f, -2.2f, -12.5f, 0.7f, 0x3D9A3A)
            .b(-0.5f, -16.8f, -0.5f, 0.5f, -16, 0.5f, 0xFF4FA3).done());
        BUILTIN.add(eyes(new D("cathead", "Cat on Head", "hat").b(-3.5f, -11, -3, 3.5f, -8, 3.5f, 0xF0A04A).b(-3.6f, -11.1f, -1, 3.6f, -10.8f, 0, 0xC8762A)
            .b(-2.5f, -13.5f, -5, 2.5f, -10, -1.5f, 0xF0A04A).g().b(-2.5f, -14.5f, -3.6f, -1.3f, -13.5f, -2.6f, 0xF0A04A).mirror().b(2.8f, -10, 0, 5.5f, -9, 1, 0xC8762A), -12, -5.05f).done());
        BUILTIN.add(eyes(new D("duckhead", "Duck on Head", "hat").b(-2.6f, -11, -2.5f, 2.6f, -8, 3.5f, 0xFFE04A).b(-1.8f, -14, -2.6f, 1.8f, -11, 0.4f, 0xFFE04A)
            .b(-1, -12.6f, -4, 1, -11.8f, -2.6f, 0xFF8A1A).b(-0.8f, -11, 3.5f, 0.8f, -10, 4.6f, 0xF0C83A), -13, -2.65f).done());
        BUILTIN.add(new D("cone", "Traffic Cone", "hat").b(-4.6f, -8.6f, -4.6f, 4.6f, -8, 4.6f, 0x1A1A1A).b(-3.4f, -11, -3.4f, 3.4f, -8.6f, 3.4f, 0xFF6A1A)
            .b(-2.6f, -12.4f, -2.6f, 2.6f, -11, 2.6f, 0xF4F4F4).b(-1.9f, -14.4f, -1.9f, 1.9f, -12.4f, 1.9f, 0xFF6A1A).b(-1.2f, -15.6f, -1.2f, 1.2f, -14.4f, 1.2f, 0xF4F4F4)
            .b(-0.6f, -16.6f, -0.6f, 0.6f, -15.6f, 0.6f, 0xFF6A1A).done());
        BUILTIN.add(new D("burger", "Burger", "hat").b(-4.2f, -9.4f, -4.2f, 4.2f, -8, 4.2f, 0xD8963A).b(-4.5f, -10.2f, -4.5f, 4.5f, -9.4f, 4.5f, 0x6A3A1A)
            .b(-4.6f, -10.6f, -4.6f, 4.6f, -10.2f, 4.6f, 0x5AC83A).b(-4.4f, -11.1f, -4.4f, 4.4f, -10.6f, 4.4f, 0xE03A2A).b(-4.5f, -11.5f, -4.5f, 4.5f, -11.1f, 4.5f, 0xFFC83D)
            .b(-4.2f, -13.4f, -4.2f, 4.2f, -11.5f, 4.2f, 0xD8963A).b(-3.2f, -14, -3.2f, 3.2f, -13.4f, 3.2f, 0xD8963A).b(-1.5f, -14.1f, -1, -1, -14, -0.6f, 0xFFF4D8).b(1, -14.1f, 0.5f, 1.5f, -14, 0.9f, 0xFFF4D8).done());
        BUILTIN.add(new D("watermelon", "Watermelon", "hat").b(-4.5f, -11.5f, -4.5f, 4.5f, -8, 4.5f, 0x2A8A2A).b(-4.55f, -11.5f, -2, 4.55f, -8, -1, 0x1A6A1A).b(-4.55f, -11.5f, 1, 4.55f, -8, 2, 0x1A6A1A)
            .b(-4.4f, -11.6f, -4.4f, 4.4f, -11.5f, 4.4f, 0xE83A4A).b(-2, -11.7f, -1, -1.5f, -11.6f, -0.5f, 0x111111).b(1, -11.7f, 1.5f, 1.5f, -11.6f, 2, 0x111111).done());
        BUILTIN.add(new D("ufo", "UFO", "hat").g().b(-5.5f, -10, -5.5f, 5.5f, -9, 5.5f, 0x9AA0AA).b(-3.5f, -11, -3.5f, 3.5f, -10, 3.5f, 0xB8BCC8).ba(-2.4f, -13, -2.4f, 2.4f, -11, 2.4f, 0x903DE0FF)
            .b(-5.6f, -9.8f, -0.4f, -5.5f, -9.2f, 0.4f, 0xFFD23D).b(5.5f, -9.8f, -0.4f, 5.6f, -9.2f, 0.4f, 0xFFD23D).b(-0.4f, -9.8f, 5.5f, 0.4f, -9.2f, 5.6f, 0x3DDC84).b(-0.4f, -9.8f, -5.6f, 0.4f, -9.2f, -5.5f, 0xFF4FA3)
            .rot(0, 0, 0, 0, 0, 0, A_SPIN).b(-1.5f, -9, -1.5f, 1.5f, -8, 1.5f, 0x6A6F79).done());
        BUILTIN.add(eyes(new D("snowman", "Snowman Head", "hat").b(-3.5f, -14, -3.5f, 3.5f, -8, 3.5f, 0xF4F8FF).b(-0.5f, -11.5f, -6, 0.5f, -10.6f, -3.5f, 0xFF8A1A)
            .b(-4, -14.4f, -4, 4, -14, 4, 0x1A1A1A).b(-2.6f, -17.5f, -2.6f, 2.6f, -14.4f, 2.6f, 0x1A1A1A).b(-2.7f, -15.2f, -2.7f, 2.7f, -14.4f, 2.7f, 0xD02A2A), -12.3f, -3.55f).done());
        BUILTIN.add(new D("pumpkinhead", "Pumpkin Head", "hat").b(-4.6f, -8.6f, -4.6f, 4.6f, 0.4f, 4.6f, 0xE8821A).b(-4.7f, -8.6f, -2.5f, 4.7f, 0.4f, -1.8f, 0xC8661A).b(-4.7f, -8.6f, 1.8f, 4.7f, 0.4f, 2.5f, 0xC8661A)
            .b(-0.6f, -10.5f, -0.6f, 0.6f, -8.6f, 0.6f, 0x4A6A1A).g().b(-3.4f, -6, -4.75f, -1.4f, -4, -4.6f, 0x2A1A0A).mirror().b(-3, -2.6f, -4.75f, 3, -1.4f, -4.6f, 0x2A1A0A)
            .b(-0.5f, -3.6f, -4.75f, 0.5f, -2.6f, -4.6f, 0x2A1A0A).done());
        BUILTIN.add(new D("unicorn", "Unicorn Horn", "hat").b(-1.2f, -10, -3.5f, 1.2f, -8, -1.1f, 0xFFF4D8).b(-0.9f, -12, -3.2f, 0.9f, -10, -1.4f, 0xFFB0E0).b(-0.6f, -14, -2.9f, 0.6f, -12, -1.7f, 0xB0E8FF)
            .b(-0.3f, -15.6f, -2.6f, 0.3f, -14, -2, 0xFFE46A).g().b(-3.6f, -10, -0.8f, -2, -8, 0.6f, 0xF4F4F4).mirror().b(-1.5f, -8.6f, 0, 1.5f, -8, 4.2f, 0xFFB0E0).done());
        BUILTIN.add(new D("antlers", "Deer Antlers", "hat").g().b(-3, -11, -0.4f, -2.2f, -8, 0.4f, 0x8A5A2A).b(-5, -11.5f, -0.4f, -2.2f, -10.7f, 0.4f, 0x8A5A2A).b(-5, -14, -0.4f, -4.2f, -11, 0.4f, 0x8A5A2A)
            .b(-3.4f, -14, -0.4f, -2.6f, -11, 0.4f, 0x8A5A2A).b(-7, -13, -0.4f, -5, -12.2f, 0.4f, 0x8A5A2A).mirror().done());
        BUILTIN.add(eyes(new D("dinohood", "Dino Hood", "hat").b(-4.6f, -9, -4.6f, 4.6f, -2, 4.6f, 0x4AA83A).b(-4.7f, -2, -4.7f, 4.7f, -1, 4.7f, 0x3A8A2A)
            .b(-0.6f, -11, -2, 0.6f, -9, 0, 0xFFD23D).b(-0.6f, -10.5f, 1, 0.6f, -9, 3, 0xFFD23D).b(-0.6f, -10, 3.5f, 0.6f, -6, 5, 0xFFD23D)
            .g().b(-3.6f, -9.1f, -4.75f, -2.6f, -8.5f, -4.6f, 0xFFFFFF).mirror(), -10.1f, -4.65f).done());
        BUILTIN.add(new D("shark", "Shark Hat", "hat").b(-4.5f, -10, -4.5f, 4.5f, -8, 4.5f, 0x6A7A8A).b(-4.55f, -9, -4.6f, 4.55f, -8, -3.6f, 0xF4F4F4)
            .b(-0.6f, -14, -1, 0.6f, -10, 2.5f, 0x6A7A8A).b(-0.6f, -15, 0.8f, 0.6f, -14, 2.2f, 0x6A7A8A)
            .g().b(-4, -8.6f, -4.65f, -3.4f, -8, -4.55f, 0xFFFFFF).b(-2.6f, -8.6f, -4.65f, -2, -8, -4.55f, 0xFFFFFF).b(-1.2f, -8.6f, -4.65f, -0.6f, -8, -4.55f, 0xFFFFFF).mirror().done());
        BUILTIN.add(new D("candles", "Candle Crown", "hat").ring(4.3f, -9, -8, 0.5f, 0x8A5A2A).g().b(-4, -12, -0.4f, -3.2f, -9, 0.4f, 0xF4F0E0).b(-0.4f, -12, -4, 0.4f, -9, -3.2f, 0xF4F0E0).mirror()
            .b(-0.4f, -12, 3.2f, 0.4f, -9, 4, 0xF4F0E0).g().b(-3.8f, -13, -0.2f, -3.4f, -12, 0.2f, 0xFFB02E).b(-0.2f, -13, -3.8f, 0.2f, -12, -3.4f, 0xFFB02E).mirror()
            .b(-0.2f, -13, 3.4f, 0.2f, -12, 3.8f, 0xFFB02E).anim(A_FLICKER).done());
        BUILTIN.add(new D("vikinghorns", "Viking Horns", "hat").g().b(-6, -9, -0.8f, -4, -8, 0.8f, 0xEEE4C8).b(-7, -11, -0.7f, -6, -8.5f, 0.7f, 0xEEE4C8).b(-7.4f, -13, -0.5f, -6.6f, -11, 0.5f, 0xE0D4B8).mirror().done());

        // ---- FACE
        BUILTIN.add(new D("pixelshades", "Pixel Shades", "face").b(-4.4f, -5.6f, -4.6f, 4.4f, -5, -4.3f, 0x0A0A0A).b(-3.8f, -5, -4.6f, -0.6f, -3.8f, -4.3f, 0x0A0A0A).b(0.6f, -5, -4.6f, 3.8f, -3.8f, -4.3f, 0x0A0A0A)
            .b(-3.4f, -4.9f, -4.65f, -2.6f, -4.5f, -4.6f, 0xFFFFFF).b(1, -4.9f, -4.65f, 1.8f, -4.5f, -4.6f, 0xFFFFFF).g().b(-4.5f, -5.6f, -4.3f, -4.2f, -5, 0.5f, 0x0A0A0A).mirror().done());
        BUILTIN.add(new D("heartglasses", "Heart Glasses", "face").g().b(-3.8f, -5.4f, -4.6f, -2.4f, -4.6f, -4.3f, 0xFF2A5A).b(-2.2f, -5.4f, -4.6f, -0.8f, -4.6f, -4.3f, 0xFF2A5A)
            .b(-3.6f, -4.6f, -4.6f, -1, -3.8f, -4.3f, 0xFF2A5A).b(-2.8f, -3.8f, -4.6f, -1.8f, -3.2f, -4.3f, 0xFF2A5A).b(-4.4f, -5.2f, -4.3f, -4.2f, -4.8f, 0.5f, 0xFF7A9A).mirror()
            .b(-0.8f, -5, -4.5f, 0.8f, -4.7f, -4.3f, 0xFF7A9A).done());
        BUILTIN.add(new D("gasmask", "Gas Mask", "face").b(-3.4f, -5.6f, -4.6f, 3.4f, -0.6f, -4.1f, 0x3A3E3A).g().b(-3, -5.2f, -4.8f, -0.8f, -3.4f, -4.5f, 0x9AD8FF).mirror()
            .b(-1.4f, -2.6f, -6, 1.4f, 0, -4.5f, 0x2A2E2A).b(-1, -2.2f, -6.2f, 1, -0.4f, -6, 0x5A5E5A).ring(4.3f, -5.2f, -4.6f, 0.2f, 0x1A1A1A).done());
        BUILTIN.add(new D("monocle", "Monocle", "face").b(1, -5.4f, -4.55f, 3.6f, -5.1f, -4.3f, 0xFFC83D).b(1, -2.9f, -4.55f, 3.6f, -2.6f, -4.3f, 0xFFC83D).b(1, -5.1f, -4.55f, 1.3f, -2.9f, -4.3f, 0xFFC83D)
            .b(3.3f, -5.1f, -4.55f, 3.6f, -2.9f, -4.3f, 0xFFC83D).ba(1.3f, -5.1f, -4.5f, 3.3f, -2.9f, -4.4f, 0x50BFE8FF).b(3.4f, -2.6f, -4.5f, 3.6f, 1, -4.3f, 0xFFC83D).done());
        BUILTIN.add(new D("mask", "Face Mask", "face").b(-3.6f, -3.6f, -4.45f, 3.6f, -0.4f, -4.15f, 0x9AD8F4).b(-3.6f, -2.6f, -4.5f, 3.6f, -2.3f, -4.45f, 0x7AB8D8)
            .g().b(-4.35f, -3.4f, -4.2f, -4.15f, -2.8f, 0, 0xF4F4F4).mirror().done());
        BUILTIN.add(new D("whiskers", "Cat Whiskers", "face").b(-0.6f, -3.4f, -4.4f, 0.6f, -2.8f, -4.15f, 0xFF9AC8).g().b(-4.4f, -3, -4.35f, -1.2f, -2.85f, -4.2f, 0x2A2A2A)
            .b(-4.2f, -2.4f, -4.35f, -1.2f, -2.25f, -4.2f, 0x2A2A2A).mirror().done());
        BUILTIN.add(new D("vampire", "Vampire Fangs", "face").g().b(-1.2f, -1.6f, -4.4f, -0.6f, -0.4f, -4.15f, 0xFFFFFF).mirror().b(-1.6f, -1.8f, -4.35f, 1.6f, -1.5f, -4.15f, 0x8A1A1A).done());
        BUILTIN.add(new D("starglasses", "Star Glasses", "face").g().b(-3.6f, -5.2f, -4.6f, -1, -4, -4.3f, 0xFFD23D).b(-2.8f, -6, -4.6f, -1.8f, -3.2f, -4.3f, 0xFFD23D)
            .b(-4.4f, -5, -4.3f, -4.2f, -4.6f, 0.5f, 0xFFD23D).mirror().b(-1, -4.8f, -4.5f, 1, -4.5f, -4.3f, 0xFFD23D).done());

        // ---- ABOVE HEAD (built around 0,0,0)
        BUILTIN.add(new D("sun", "Little Sun", "above").g().b(-1.5f, -3, -1.5f, 1.5f, 0, 1.5f, 0xFFD23D).b(-2.5f, -1.8f, -0.4f, 2.5f, -1.2f, 0.4f, 0xFFB02E)
            .b(-0.4f, -4, -0.4f, 0.4f, 1, 0.4f, 0xFFB02E).b(-0.4f, -1.8f, -2.5f, 0.4f, -1.2f, 2.5f, 0xFFB02E).rot(0, -1.5f, 0, 0, 0, 0, A_SPIN).done());
        BUILTIN.add(new D("moon", "Moon", "above").g().b(-1.5f, -4, -0.5f, 0.5f, 0, 0.5f, 0xFFF4C8).b(0.5f, -4.4f, -0.5f, 1.5f, -3, 0.5f, 0xFFF4C8).b(0.5f, -1, -0.5f, 1.5f, 0.4f, 0.5f, 0xFFF4C8)
            .anim(A_BOB).done());
        BUILTIN.add(new D("thunder", "Thunder Cloud", "above").g().b(-4, -4, -2.5f, 4, -1.5f, 2.5f, 0x5A5E6A).b(-2.5f, -5.5f, -2, 2.5f, -4, 2, 0x6A6E7A).anim(A_BOB)
            .g().b(-0.4f, -1.5f, -0.3f, 0.4f, 0.5f, 0.3f, 0xFFF36A).b(-0.4f, 0.2f, -0.3f, 1.4f, 0.8f, 0.3f, 0xFFF36A).b(0.6f, 0.5f, -0.3f, 1.4f, 2.6f, 0.3f, 0xFFF36A).anim(A_FLICKER).done());
        BUILTIN.add(new D("exclaim", "Exclamation Mark", "above").g().b(-0.6f, -5, -0.6f, 0.6f, -1.4f, 0.6f, 0xFFD23D).b(-0.6f, -0.8f, -0.6f, 0.6f, 0.4f, 0.6f, 0xFFD23D).anim(A_BOB).done());
        BUILTIN.add(new D("question", "Question Mark", "above").g().b(-1.4f, -5, -0.5f, 1.4f, -4, 0.5f, 0x3DD5FF).b(0.6f, -4, -0.5f, 1.4f, -2.6f, 0.5f, 0x3DD5FF)
            .b(-0.4f, -2.8f, -0.5f, 1, -2, 0.5f, 0x3DD5FF).b(-0.4f, -2, -0.5f, 0.4f, -1.2f, 0.5f, 0x3DD5FF).b(-0.4f, -0.6f, -0.5f, 0.4f, 0.2f, 0.5f, 0x3DD5FF).anim(A_BOB).done());
        BUILTIN.add(new D("note", "Music Note", "above").g().b(-1.6f, -1.4f, -0.4f, 0, 0, 0.4f, 0x1A1A1A).b(-0.4f, -5, -0.4f, 0, -1.2f, 0.4f, 0x1A1A1A).b(-0.4f, -5, -0.4f, 1.6f, -4.4f, 0.4f, 0x1A1A1A)
            .b(1, -4.4f, -0.4f, 1.6f, -3.6f, 0.4f, 0x1A1A1A).rot(0, -2, 0, 0, 0, 0, A_SPIN).done());
        BUILTIN.add(new D("starcrown", "Star Crown", "above").circle(3.5f, -0.5f, 8, 0.9f, 0xFFFFE46A, A_SPIN).circle(3.5f, -0.5f, 8, 0.4f, 0xFFFFFFFF, A_SPIN_REV).done());

        // ---- BACK
        BUILTIN.add(new D("guitar", "Guitar", "back").g().b(-2.5f, 5, 2.2f, 2.5f, 11, 3.6f, 0xB0622A).b(-1.8f, 3, 2.2f, 1.8f, 5, 3.6f, 0xB0622A).b(-0.6f, 5.5f, 3.6f, 0.6f, 6.7f, 3.7f, 0x2A1A0A)
            .b(-0.5f, -6, 2.6f, 0.5f, 3, 3.2f, 0x5A3A1A).b(-0.8f, -8, 2.5f, 0.8f, -6, 3.3f, 0x3A2410).b(-0.15f, -6, 3.2f, 0.15f, 9, 3.3f, 0xE8E8E8).rot(0, 4, 2.9f, 0, 0, 30, A_NONE).done());
        BUILTIN.add(new D("quiver", "Quiver", "back").g().b(-1.5f, 1, 2, 1.5f, 10, 4, 0x8A5A2A).b(-1.6f, 1, 1.9f, 1.6f, 1.8f, 4.1f, 0x6A3A12)
            .b(-1, -2, 2.6f, -0.6f, 1, 3, 0x9A7A4A).b(0, -2.5f, 2.8f, 0.4f, 1, 3.2f, 0x9A7A4A).b(0.8f, -1.6f, 2.4f, 1.2f, 1, 2.8f, 0x9A7A4A)
            .b(-1.3f, -3, 2.4f, -0.3f, -2, 3.2f, 0xF4F4F4).b(-0.3f, -3.5f, 2.6f, 0.7f, -2.5f, 3.4f, 0xD02A2A).b(0.5f, -2.6f, 2.2f, 1.5f, -1.6f, 3, 0xF4F4F4)
            .rot(0, 5, 3, 0, 0, -25, A_NONE).done());
        BUILTIN.add(new D("shieldback", "Shield on Back", "back").b(-4, 0, 2.2f, 4, 10, 3, 0xA8743A).b(-4.2f, -0.2f, 2.15f, 4.2f, 0.6f, 3.05f, 0x8A8E98).b(-4.2f, 9.4f, 2.15f, 4.2f, 10.2f, 3.05f, 0x8A8E98)
            .b(-0.6f, 0.6f, 3, 0.6f, 9.4f, 3.1f, 0xD02A2A).b(-4, 4.4f, 3, 4, 5.6f, 3.1f, 0xD02A2A).done());
        BUILTIN.add(new D("turtleshell", "Turtle Shell", "back").b(-4, 0.5f, 2, 4, 11, 4, 0x3A8A3A).b(-3.4f, 1.5f, 4, 3.4f, 10, 5, 0x4AA84A).b(-2.4f, 3, 5, 2.4f, 8.5f, 5.6f, 0x5AC85A)
            .b(-0.2f, 1.5f, 5, 0.2f, 10, 5.1f, 0x2A6A2A).b(-3.4f, 5.6f, 5, 3.4f, 6, 5.1f, 0x2A6A2A).done());
        BUILTIN.add(new D("rocket", "Rocket Pack", "back").b(-2, 0, 2, 2, 9, 6, 0xF4F4F4).b(-1.5f, -2, 2.5f, 1.5f, 0, 5.5f, 0xD02A2A).b(-0.8f, -3, 3.2f, 0.8f, -2, 4.8f, 0xD02A2A)
            .g().b(-3.5f, 6, 3, -2, 10, 5, 0xD02A2A).mirror().ba(-0.6f, 2, 5.9f, 0.6f, 3.2f, 6.1f, 0xFF3DD5FF)
            .g().b(-1.4f, 9, 2.6f, 1.4f, 12, 5.4f, 0xFF8A1A).anim(A_FLICKER).done());
        BUILTIN.add(new D("bow", "Big Bow", "back").b(-1, 1, 2.1f, 1, 3, 3, 0xFF4FA3).g().b(-5, -0.5f, 2.2f, -1, 4.5f, 2.9f, 0xFF7AB8).b(-3, 3, 2.3f, -1.5f, 9, 2.8f, 0xFF4FA3).mirror().done());

        // ---- NECK
        BUILTIN.add(new D("goldchain", "Gold Chain", "body").b(-3.4f, 0, -2.35f, 3.4f, 0.6f, -2.1f, 0xFFC83D).g().b(-3.4f, 0.6f, -2.35f, -2.8f, 4, -2.1f, 0xFFC83D).mirror()
            .b(-2.8f, 3.6f, -2.35f, 2.8f, 4.2f, -2.1f, 0xFFC83D).b(-1.2f, 4.2f, -2.6f, 1.2f, 6.6f, -2.1f, 0xFFD23D).b(-0.5f, 4.8f, -2.65f, 0.5f, 6, -2.6f, 0xE0A020).done());
        BUILTIN.add(new D("lei", "Flower Lei", "body").b(-3.6f, -0.2f, -2.5f, -2.2f, 1.2f, -2.1f, 0xFF4FA3).b(-2.2f, 1, -2.5f, -0.8f, 2.4f, -2.1f, 0xFFD23D).b(-0.8f, 1.6f, -2.5f, 0.8f, 3, -2.1f, 0xFF6A3D)
            .b(0.8f, 1, -2.5f, 2.2f, 2.4f, -2.1f, 0xB07CFF).b(2.2f, -0.2f, -2.5f, 3.6f, 1.2f, -2.1f, 0xFF4FA3).b(-4.2f, -0.2f, -2, -3.4f, 1.2f, 2, 0xFFD23D).b(3.4f, -0.2f, -2, 4.2f, 1.2f, 2, 0xFF6A3D).done());
        BUILTIN.add(new D("bandana", "Bandana", "body").b(-4.3f, -0.4f, -2.4f, 4.3f, 1, 2.4f, 0xD02020).b(-2.6f, 1, -2.5f, 2.6f, 2.6f, -2.2f, 0xD02020).b(-1.2f, 2.6f, -2.5f, 1.2f, 4, -2.2f, 0xD02020)
            .b(-1.6f, 1.5f, -2.55f, -1, 2.1f, -2.5f, 0xFFFFFF).b(1, 1.5f, -2.55f, 1.6f, 2.1f, -2.5f, 0xFFFFFF).done());
        BUILTIN.add(new D("bell", "Bell Collar", "body").b(-4.3f, -0.4f, -2.4f, 4.3f, 0.8f, 2.4f, 0xD02A2A).b(-1, 0.8f, -2.9f, 1, 2.6f, -2.2f, 0xFFC83D).b(-0.3f, 2.2f, -3, 0.3f, 2.6f, -2.9f, 0x2A2A2A).done());

        // ---- SHOULDER ANIMALS (feet at 0,0,0)
        BUILTIN.add(eyes(new D("s_ghast", "Mini Ghast", "shoulder").g().b(-2, -6, -2, 2, -2, 2, 0xF4F4F4).b(-1.6f, -2, -1.6f, -1, 0, -1, 0xE8E8E8).b(1, -2, 1, 1.6f, 0.4f, 1.6f, 0xE8E8E8)
            .b(-0.3f, -2, -0.3f, 0.3f, 0.8f, 0.3f, 0xE8E8E8).b(-1.2f, -3.4f, -2.05f, 1.2f, -2.8f, -2, 0x2A2A2A).anim(A_BOB), -4.4f, -2.05f).done());
        BUILTIN.add(eyes(new D("s_chicken", "Chicken", "shoulder").b(-1.5f, -3.5f, -1.5f, 1.5f, -0.5f, 2.5f, 0xF4F4F4).b(-1, -5.5f, -2.2f, 1, -3.5f, -0.5f, 0xF4F4F4)
            .b(-0.5f, -4.6f, -3, 0.5f, -4, -2.2f, 0xFF9A1A).b(-0.3f, -4, -2.6f, 0.3f, -3.4f, -2.2f, 0xD02020).b(-0.3f, -6.1f, -1.6f, 0.3f, -5.5f, -0.6f, 0xD02020)
            .b(-1, -0.5f, 0, -0.5f, 0, 0.4f, 0xFF9A1A).b(0.5f, -0.5f, 0, 1, 0, 0.4f, 0xFF9A1A), -5, -2.25f).done());
        BUILTIN.add(eyes(new D("s_turtle", "Baby Turtle", "shoulder").b(-2, -2, -1.5f, 2, -0.5f, 2.5f, 0x3A8A3A).b(-1.5f, -2.6f, -1, 1.5f, -2, 2, 0x4AA84A)
            .b(-0.8f, -1.8f, -3, 0.8f, -0.6f, -1.5f, 0x8AC86A).g().b(-2.4f, -0.8f, -1.4f, -1.8f, 0, -0.6f, 0x8AC86A).b(-2.4f, -0.8f, 1.4f, -1.8f, 0, 2.2f, 0x8AC86A).mirror(), -1.4f, -3.05f).done());
        BUILTIN.add(new D("s_creeper", "Mini Creeper", "shoulder").b(-1.2f, -5, -0.8f, 1.2f, -1.5f, 0.8f, 0x4FB33F).b(-1.5f, -7.8f, -1.5f, 1.5f, -5, 1.5f, 0x5AC84A)
            .b(-1.1f, -7.2f, -1.55f, -0.4f, -6.5f, -1.5f, 0x0F1F0F).b(0.4f, -7.2f, -1.55f, 1.1f, -6.5f, -1.5f, 0x0F1F0F).b(-0.4f, -6.5f, -1.55f, 0.4f, -5.6f, -1.5f, 0x0F1F0F)
            .g().b(-1.2f, -1.5f, -1.6f, -0.2f, 0, -0.6f, 0x3D9A30).b(-1.2f, -1.5f, 0.6f, -0.2f, 0, 1.6f, 0x3D9A30).mirror().done());
        BUILTIN.add(new D("s_enderman", "Mini Enderman", "shoulder").b(-0.8f, -5, -0.5f, 0.8f, -2.5f, 0.5f, 0x141414).b(-1.2f, -7, -1.2f, 1.2f, -5, 1.2f, 0x141414)
            .b(-1, -6.2f, -1.25f, -0.3f, -5.8f, -1.2f, 0xE07AFF).b(0.3f, -6.2f, -1.25f, 1, -5.8f, -1.2f, 0xE07AFF)
            .g().b(-0.6f, -2.5f, -0.2f, -0.2f, 0, 0.2f, 0x141414).b(-1.3f, -5, -0.2f, -0.9f, -1, 0.2f, 0x141414).mirror().done());
        BUILTIN.add(eyes(new D("s_pig", "Piglet", "shoulder").b(-1.5f, -3, -1.5f, 1.5f, -0.5f, 2.5f, 0xF4A8B8).b(-1.4f, -4.6f, -2.5f, 1.4f, -2, -0.5f, 0xF4A8B8)
            .b(-0.7f, -3.6f, -2.9f, 0.7f, -2.6f, -2.5f, 0xE88AA0).g().b(-1.2f, -0.5f, -1.2f, -0.6f, 0, -0.6f, 0xE88AA0).b(-1.2f, -0.5f, 1.6f, -0.6f, 0, 2.2f, 0xE88AA0).mirror(), -4, -2.55f).done());
    }

    /** Two black eyes on the front of a shoulder animal (y = eye height, z = front face). */
    private static D eyes(D d, float y, float z) {
        return d.g().b(-1.1f, y - 0.5f, z - 0.05f, -0.4f, y + 0.3f, z + 0.05f, 0x111111).mirror();
    }

    static Shape builtin(String key) { for (Shape s : BUILTIN) if (s.key.equals(key)) return s; return null; }

    // ================================================================ imported models
    static final Map<String, Shape> MODELS = new LinkedHashMap<>();   // file name -> model
    private static boolean loaded;
    private static int texCounter;

    static void reload() {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread()) { mc.execute(Cosmetics3D::reload); return; }
        for (Shape s : MODELS.values()) for (Identifier id : s.textures) { try { mc.getTextureManager().release(id); } catch (Throwable ignored) {} }
        MODELS.clear();
        for (Identifier id : PIC_TEX.values()) { try { mc.getTextureManager().release(id); } catch (Throwable ignored) {} }
        PIC_TEX.clear();
        loaded = true;
        try {
            Path dir = Cosmetics.folder3d();
            Files.createDirectories(dir);
            try (var s = Files.list(dir)) {
                for (Path p : s.sorted().toList()) {
                    String n = p.getFileName().toString(), l = n.toLowerCase();
                    if (!(l.endsWith(".bbmodel") || l.endsWith(".json"))) continue;
                    Shape sh = new Shape(n, n.substring(0, n.lastIndexOf('.')), "");
                    sh.imported = true;
                    try {
                        JsonObject o = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
                        if (l.endsWith(".bbmodel")) readBb(o, sh, dir); else readJson(o, sh, p);
                        if (sh.boxes.isEmpty()) sh.error = "no cubes found";
                    } catch (Throwable t) { sh.error = "could not be read"; }
                    sh.bounds();
                    MODELS.put(n, sh);
                    if (MODELS.size() >= 60) break;
                }
            }
        } catch (Throwable ignored) {}
    }

    static java.util.Collection<Shape> models() { if (!loaded) reload(); return MODELS.values(); }

    private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }

    /** Blockbench project file: cubes + pictures inside the file. */
    private static void readBb(JsonObject o, Shape sh, Path dir) {
        float resW = 16, resH = 16;
        if (o.has("resolution")) { JsonObject r = o.getAsJsonObject("resolution"); resW = r.get("width").getAsFloat(); resH = r.get("height").getAsFloat(); }
        List<float[]> texSize = new ArrayList<>();
        if (o.has("textures")) {
            for (JsonElement te : o.getAsJsonArray("textures")) {
                JsonObject t = te.getAsJsonObject();
                float uw = t.has("uv_width") ? t.get("uv_width").getAsFloat() : resW, uh = t.has("uv_height") ? t.get("uv_height").getAsFloat() : resH;
                texSize.add(new float[]{uw, uh});
                NativeImage img = null;
                try {
                    String src = t.has("source") ? t.get("source").getAsString() : "";
                    if (src.startsWith("data:")) img = NativeImage.read(Base64.getDecoder().decode(src.substring(src.indexOf(',') + 1)));
                    else if (t.has("name")) { Path f = dir.resolve(t.get("name").getAsString()); if (Files.exists(f)) img = NativeImage.read(Files.readAllBytes(f)); }
                } catch (Throwable ignored) {}
                sh.texPix.add(img == null ? null : pix(img));
                sh.textures.add(img == null ? white() : register(img));
            }
        }
        if (sh.textures.isEmpty()) { sh.textures.add(white()); sh.texPix.add(null); texSize.add(new float[]{resW, resH}); }
        boolean boxUv = o.has("meta") && o.getAsJsonObject("meta").has("box_uv") && o.getAsJsonObject("meta").get("box_uv").getAsBoolean();
        if (!o.has("elements")) return;
        for (JsonElement ee : o.getAsJsonArray("elements")) {
            JsonObject e = ee.getAsJsonObject();
            if (e.has("type") && !"cube".equals(e.get("type").getAsString())) continue;
            if (e.has("visibility") && !e.get("visibility").getAsBoolean()) continue;
            if (!e.has("from") || !e.has("to")) continue;
            JsonArray fr = e.getAsJsonArray("from"), to = e.getAsJsonArray("to");
            float inf = e.has("inflate") ? e.get("inflate").getAsFloat() : 0;
            Box b = new Box();
            float x0 = f(fr, 0) - inf, y0 = f(fr, 1) - inf, z0 = f(fr, 2) - inf, x1 = f(to, 0) + inf, y1 = f(to, 1) + inf, z1 = f(to, 2) + inf;
            convert(b, x0, y0, z0, x1, y1, z1);
            if (e.has("origin")) { JsonArray og = e.getAsJsonArray("origin"); b.px = f(og, 0) - 8; b.py = -f(og, 1); b.pz = f(og, 2) - 8; }
            if (e.has("rotation") && e.get("rotation").isJsonArray()) { JsonArray r = e.getAsJsonArray("rotation"); b.rx = -f(r, 0); b.ry = f(r, 1); b.rz = -f(r, 2); }
            int tex = 0;
            float[][] uv = new float[6][];
            JsonObject faces = e.has("faces") ? e.getAsJsonObject("faces") : null;
            String[] names = {"north", "south", "west", "east", "up", "down"};
            for (int i = 0; i < 6; i++) {
                if (faces == null || !faces.has(names[i])) continue;
                JsonObject fc = faces.getAsJsonObject(names[i]);
                if (fc.has("texture") && !fc.get("texture").isJsonNull()) { try { tex = Math.max(0, Math.min(sh.textures.size() - 1, fc.get("texture").getAsInt())); } catch (Throwable ignored) {} }
                else if (fc.has("texture")) { uv[i] = new float[]{-1, -1, -1, -1}; continue; }   // face without texture: not drawn
                if (fc.has("uv")) { JsonArray u = fc.getAsJsonArray("uv"); float[] ts = texSize.get(Math.min(tex, texSize.size() - 1)); uv[i] = new float[]{f(u, 0) / ts[0], f(u, 1) / ts[1], f(u, 2) / ts[0], f(u, 3) / ts[1]}; }
            }
            if (boxUv && e.has("uv_offset")) {
                JsonArray off = e.getAsJsonArray("uv_offset");
                float[] ts = texSize.get(Math.min(tex, texSize.size() - 1));
                boxUvs(uv, f(off, 0), f(off, 1), (float) Math.floor(f(to, 0) - f(fr, 0)), (float) Math.floor(f(to, 1) - f(fr, 1)), (float) Math.floor(f(to, 2) - f(fr, 2)), ts[0], ts[1]);
            }
            b.tex = tex;
            b.uv = uv;
            sh.boxes.add(b);
        }
    }

    /** Minecraft model (.json): cubes; the picture is a .png with the same name next to it. */
    private static void readJson(JsonObject o, Shape sh, Path p) {
        String base = p.getFileName().toString();
        base = base.substring(0, base.lastIndexOf('.'));
        Identifier tex = null;
        int[] tw = {16, 16};
        try {
            Path png = p.resolveSibling(base + ".png");
            if (!Files.exists(png)) {   // otherwise: the first picture named like one of the model's textures
                if (o.has("textures")) for (Map.Entry<String, JsonElement> te : o.getAsJsonObject("textures").entrySet()) {
                    String v = te.getValue().getAsString();
                    String nm = v.substring(v.lastIndexOf('/') + 1).replace("minecraft:", "");
                    Path c = p.resolveSibling(nm + ".png");
                    if (Files.exists(c)) { png = c; break; }
                }
            }
            if (Files.exists(png)) { NativeImage img = NativeImage.read(Files.readAllBytes(png)); sh.texPix.add(pix(img)); tex = register(img); }
        } catch (Throwable ignored) {}
        if (o.has("texture_size")) { JsonArray ts = o.getAsJsonArray("texture_size"); tw[0] = ts.get(0).getAsInt(); tw[1] = ts.get(1).getAsInt(); }
        if (tex == null) sh.texPix.add(null);
        sh.textures.add(tex == null ? white() : tex);
        if (!o.has("elements")) return;
        for (JsonElement ee : o.getAsJsonArray("elements")) {
            JsonObject e = ee.getAsJsonObject();
            JsonArray fr = e.getAsJsonArray("from"), to = e.getAsJsonArray("to");
            Box b = new Box();
            convert(b, f(fr, 0), f(fr, 1), f(fr, 2), f(to, 0), f(to, 1), f(to, 2));
            if (e.has("rotation")) {
                JsonObject r = e.getAsJsonObject("rotation");
                JsonArray og = r.getAsJsonArray("origin");
                b.px = f(og, 0) - 8; b.py = -f(og, 1); b.pz = f(og, 2) - 8;
                float ang = r.get("angle").getAsFloat();
                switch (r.get("axis").getAsString()) { case "x": b.rx = -ang; break; case "y": b.ry = ang; break; default: b.rz = -ang; }
            }
            float[][] uv = new float[6][];
            String[] names = {"north", "south", "west", "east", "up", "down"};
            JsonObject faces = e.has("faces") ? e.getAsJsonObject("faces") : new JsonObject();
            for (int i = 0; i < 6; i++) {
                if (!faces.has(names[i])) { uv[i] = new float[]{-1, -1, -1, -1}; continue; }   // missing face = not drawn
                JsonObject fc = faces.getAsJsonObject(names[i]);
                if (fc.has("uv")) { JsonArray u = fc.getAsJsonArray("uv"); uv[i] = new float[]{f(u, 0) / 16f, f(u, 1) / 16f, f(u, 2) / 16f, f(u, 3) / 16f}; }
                else uv[i] = autoUv(i, f(fr, 0), f(fr, 1), f(fr, 2), f(to, 0), f(to, 1), f(to, 2));
            }
            b.uv = uv;
            sh.boxes.add(b);
        }
    }

    /** Blockbench / Minecraft coordinates (y up, 0..16, centre 8) to model pixels (y down, centre 0). */
    private static void convert(Box b, float x0, float y0, float z0, float x1, float y1, float z1) {
        b.x0 = Math.min(x0, x1) - 8; b.x1 = Math.max(x0, x1) - 8;
        b.y0 = -Math.max(y0, y1); b.y1 = -Math.min(y0, y1);
        b.z0 = Math.min(z0, z1) - 8; b.z1 = Math.max(z0, z1) - 8;
        b.px = 0; b.py = 0; b.pz = 0;
    }

    private static float[] autoUv(int face, float x0, float y0, float z0, float x1, float y1, float z1) {
        switch (face) {
            case 0: case 1: return new float[]{x0 / 16f, (16 - y1) / 16f, x1 / 16f, (16 - y0) / 16f};
            case 2: case 3: return new float[]{z0 / 16f, (16 - y1) / 16f, z1 / 16f, (16 - y0) / 16f};
            default: return new float[]{x0 / 16f, z0 / 16f, x1 / 16f, z1 / 16f};
        }
    }

    /** Classic "box UV" layout (like Minecraft's own models). */
    private static void boxUvs(float[][] uv, float u, float v, float w, float h, float d, float tw, float th) {
        float[][] r = {
            {u + d, v + d, u + d + w, v + d + h},                 // north
            {u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h}, // south
            {u + d + w, v + d, u + 2 * d + w, v + d + h},         // west
            {u, v + d, u + d, v + d + h},                         // east
            {u + d, v, u + d + w, v + d},                         // up
            {u + d + w, v + d, u + d + 2 * w, v}                  // down
        };
        for (int i = 0; i < 6; i++) if (uv[i] == null) uv[i] = new float[]{r[i][0] / tw, r[i][1] / th, r[i][2] / tw, r[i][3] / th};
    }

    // ================================================================ textures
    private static Identifier whiteId;
    private static final Map<String, Identifier> PIC_TEX = new HashMap<>();

    /** Copy of a picture as {w, h, argb...}. */
    static int[] pix(NativeImage img) {
        int w = img.getWidth(), h = img.getHeight();
        int[] a = new int[w * h + 2];
        a[0] = w; a[1] = h;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) a[2 + y * w + x] = img.getPixel(x, y);
        return a;
    }

    private static Identifier register(NativeImage img) {
        Identifier id = Identifier.fromNamespaceAndPath("xletxzx_styles", "cosmetics/tex_" + (texCounter++));
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "xletxzx cosmetic", img));
        return id;
    }

    static Identifier white() {
        if (whiteId == null) {
            NativeImage img = new NativeImage(16, 16, true);
            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) img.setPixel(x, y, 0xFFFFFFFF);
            whiteId = Identifier.fromNamespaceAndPath("xletxzx_styles", "cosmetics/white");
            Minecraft.getInstance().getTextureManager().register(whiteId, new DynamicTexture(() -> "xletxzx white", img));
        }
        return whiteId;
    }

    /** Texture of one of your pictures (whole picture, up to 512 pixels), made once. Null if it is not there. */
    static Identifier picture(String file) {
        if (file == null || file.isEmpty()) return null;
        Identifier id = PIC_TEX.get(file);
        if (id != null) return id;
        int[] px = Cosmetics.picPixels(file);
        if (px == null) return null;
        int w = px[0], h = px[1];
        int step = Math.max(1, (int) Math.ceil(Math.max(w, h) / 512.0));
        int nw = Math.max(1, w / step), nh = Math.max(1, h / step);
        NativeImage img = new NativeImage(nw, nh, true);
        for (int y = 0; y < nh; y++) for (int x = 0; x < nw; x++) img.setPixel(x, y, px[2 + (y * step) * w + x * step]);
        id = register(img);
        PIC_TEX.put(file, id);
        return id;
    }

    /** Size (w, h) of the texture picture() makes for a picture. */
    static int[] pictureTexSize(String file) {
        int[] px = Cosmetics.picPixels(file);
        if (px == null) return null;
        int step = Math.max(1, (int) Math.ceil(Math.max(px[0], px[1]) / 512.0));
        return new int[]{Math.max(1, px[0] / step), Math.max(1, px[1] / step)};
    }

    // ================================================================ what is worn
    static Shape resolve(String v) {
        if (v == null || v.isEmpty()) return null;
        if (v.startsWith("gen:")) return builtin(v.substring(4));
        if (v.startsWith("model:")) { models(); Shape s = MODELS.get(v.substring(6)); return s == null || s.boxes.isEmpty() ? null : s; }
        return null;
    }

    static String nameOf(String v) {
        Shape s = resolve(v);
        if (s != null) return s.name;
        return v == null || v.isEmpty() ? "none" : v.replaceFirst("^(gen|model):", "");
    }

    // ================================================================ drawing
    /** Puts the pose into place for this slot (after the head / body part transform). */
    static void place(PoseStack ps, String slot, Shape s) {
        Config.Cosmetics c = Config.get().cos;
        float[] a = anchor(slot);
        float scale = c.slotScale.getOrDefault(slot, 100) / 100f;
        float up = c.slotY.getOrDefault(slot, 0);
        int turn = c.slotTurn.getOrDefault(slot, 0);
        float rx, ry, rz, fit = 1;
        if (s.imported) {
            float w = Math.max(0.1f, Math.max(s.maxX - s.minX, s.maxZ - s.minZ));
            float target = slot.equals("back") || slot.equals("wings") ? 14 : slot.equals("face") ? 9 : slot.equals("body") ? 8 : slot.equals("above") ? 8 : slot.startsWith("shoulder") ? 5 : 10;
            fit = target / w;
            rx = (s.minX + s.maxX) / 2; rz = (s.minZ + s.maxZ) / 2; ry = (s.minY + s.maxY) / 2;
            switch (slot) {
                case "hat": case "above": case "shoulderL": case "shoulderR": ry = s.maxY; break;
                case "face": rz = s.maxZ; break;
                case "back": case "wings": rz = s.minZ; break;
                case "body": rz = s.maxZ; break;
                default: break;
            }
        } else if (kind(slot).equals("shoulder") || slot.equals("above")) {
            // shoulder animals and "above head" things are built around their own (0,0,0): move that point to the place
            rx = 0; ry = 0; rz = 0;
        } else { rx = a[0]; ry = a[1]; rz = a[2]; }
        float k = fit * scale;
        ps.translate(a[0] / 16f, (a[1] - up) / 16f, a[2] / 16f);
        if (turn != 0) ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(turn));
        ps.scale(k, k, k);
        ps.translate(-rx / 16f, -ry / 16f, -rz / 16f);
    }

    private static final float[][] FACE_N = {{0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}};

    /** Draws all boxes of the shape that use texture index tex. pic = whole-picture look for every face. */
    static void draw(PoseStack.Pose pose, VertexConsumer vc, Shape s, int texIdx, boolean pic, int light) {
        float t = (System.currentTimeMillis() % 1_000_000L) / 1000f;
        boolean anim = Config.get().cos.animate;
        float[] p = new float[3], n = new float[3];
        for (Box b : s.boxes) {
            if (!pic && s.imported && b.tex != texIdx) continue;
            float rx = b.rx, ry = b.ry, rz = b.rz, dy = 0, sy = 1;
            if (anim) {
                switch (b.anim) {
                    case A_FLAP_L: ry += (float) Math.sin(t * 3) * 10; break;
                    case A_FLAP_R: ry -= (float) Math.sin(t * 3) * 10; break;
                    case A_SPIN: ry += (t * 90) % 360; break;
                    case A_BOB: dy = (float) Math.sin(t * 2) * 0.5f; break;
                    case A_WAG: ry += (float) Math.sin(t * 2.5) * 15; break;
                    case A_FLICKER: sy = 0.7f + 0.3f * (float) Math.abs(Math.sin(t * 17 + b.x0 * 3)); break;
                    case A_SPIN_REV: ry -= (t * 60) % 360; break;
                    case A_SPIN_FAST: ry += (t * 200) % 360; break;
                    case A_FALL: { float ph = Math.abs(b.x0 * 13.7f + b.z0 * 7.3f); dy = ((t * 6 + ph) % 26f); break; }   // snow: falls 26 px, again and again
                    case A_RISE: { float ph = Math.abs(b.x0 * 11.3f + b.z0 * 5.9f); dy = -((t * 5 + ph) % 20f); break; }  // sparks / flames: rise up
                    default: break;
                }
            }
            int col = s.imported ? 0xFFFFFFFF : pic ? (0x00FFFFFF | (b.col & 0xFF000000)) : b.col;
            float y0 = b.y0, y1 = b.y0 + (b.y1 - b.y0) * sy;
            float[][] c = {
                {b.x1, y0, b.z0, b.x0, y0, b.z0, b.x0, y1, b.z0, b.x1, y1, b.z0},   // north
                {b.x0, y0, b.z1, b.x1, y0, b.z1, b.x1, y1, b.z1, b.x0, y1, b.z1},   // south
                {b.x0, y0, b.z0, b.x0, y0, b.z1, b.x0, y1, b.z1, b.x0, y1, b.z0},   // west
                {b.x1, y0, b.z1, b.x1, y0, b.z0, b.x1, y1, b.z0, b.x1, y1, b.z1},   // east
                {b.x0, y0, b.z0, b.x1, y0, b.z0, b.x1, y0, b.z1, b.x0, y0, b.z1},   // up
                {b.x0, y1, b.z1, b.x1, y1, b.z1, b.x1, y1, b.z0, b.x0, y1, b.z0}    // down
            };
            for (int f = 0; f < 6; f++) {
                float u0 = 0, v0 = 0, u1 = 1, v1 = 1;
                if (!pic && b.uv != null && b.uv[f] != null) {
                    if (b.uv[f][0] < 0) continue;
                    u0 = b.uv[f][0]; v0 = b.uv[f][1]; u1 = b.uv[f][2]; v1 = b.uv[f][3];
                }
                float[] uu = {u0, u1, u1, u0}, vv = {v0, v0, v1, v1};
                n[0] = FACE_N[f][0]; n[1] = FACE_N[f][1]; n[2] = FACE_N[f][2];
                rotate(n, 0, 0, 0, rx, ry, rz);
                for (int i = 0; i < 4; i++) {
                    p[0] = c[f][i * 3]; p[1] = c[f][i * 3 + 1] + dy; p[2] = c[f][i * 3 + 2];
                    rotate(p, b.px, b.py, b.pz, rx, ry, rz);
                    vc.addVertex(pose, p[0] / 16f, p[1] / 16f, p[2] / 16f).setColor(col).setUv(uu[i], vv[i])
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, n[0], n[1], n[2]);
                }
            }
        }
    }

    /** Rotates p around the pivot: X, then Y, then Z (degrees). */
    static void rotate(float[] p, float px, float py, float pz, float rx, float ry, float rz) {
        if (rx == 0 && ry == 0 && rz == 0) return;
        float x = p[0] - px, y = p[1] - py, z = p[2] - pz;
        if (rx != 0) { double a = Math.toRadians(rx); float c = (float) Math.cos(a), s = (float) Math.sin(a); float ny = y * c - z * s, nz = y * s + z * c; y = ny; z = nz; }
        if (ry != 0) { double a = Math.toRadians(ry); float c = (float) Math.cos(a), s = (float) Math.sin(a); float nx = x * c + z * s, nz = -x * s + z * c; x = nx; z = nz; }
        if (rz != 0) { double a = Math.toRadians(rz); float c = (float) Math.cos(a), s = (float) Math.sin(a); float nx = x * c - y * s, ny = x * s + y * c; x = nx; y = ny; }
        p[0] = x + px; p[1] = y + py; p[2] = z + pz;
    }

    // ================================================================ preview in the menu
    /**
     * Your own player in the menu, turned by yaw degrees (0 = front, 180 = back) - drawn by Minecraft itself,
     * so the cape and all cosmetics look exactly like in the game.
     */
    static boolean preview(int x0, int y0, int x1, int y1, int scale, float yaw) {
        Minecraft mc = Minecraft.getInstance();
        net.minecraft.client.player.LocalPlayer pl = mc.player;
        if (pl == null) return false;
        float bo = pl.yBodyRot, bro = pl.yBodyRotO, yr = pl.getYRot(), yro = pl.yRotO, xr = pl.getXRot(), xro = pl.xRotO, hr = pl.yHeadRot, hro = pl.yHeadRotO;
        try {
            Bridge.menuPreview = true;
            float a = 180 + yaw;
            pl.yBodyRot = a; pl.yBodyRotO = a; pl.setYRot(a); pl.yRotO = a; pl.setXRot(0); pl.xRotO = 0; pl.yHeadRot = a; pl.yHeadRotO = a;
            org.joml.Quaternionf q = new org.joml.Quaternionf().rotateZ((float) Math.PI);
            org.joml.Quaternionf cam = new org.joml.Quaternionf();
            float s = pl.getScale();
            org.joml.Vector3f v = new org.joml.Vector3f(0, pl.getBbHeight() / 2f + 0.0625f * s, 0);
            var renderer = mc.getEntityRenderDispatcher().getRenderer(pl);
            net.minecraft.client.renderer.entity.state.EntityRenderState st = renderer.createRenderState(pl, 1f);
            st.lightCoords = 15728880;
            st.shadowPieces.clear();
            st.outlineColor = 0;
            Ui.g.submitEntityRenderState(st, scale / s, v, q, cam, x0, y0, x1, y1);
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            Bridge.menuPreview = false;
            pl.yBodyRot = bo; pl.yBodyRotO = bro; pl.setYRot(yr); pl.yRotO = yro; pl.setXRot(xr); pl.xRotO = xro; pl.yHeadRot = hr; pl.yHeadRotO = hro;
        }
    }
}
