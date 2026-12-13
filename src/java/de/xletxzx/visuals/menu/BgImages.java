package de.xletxzx.visuals.menu;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Own background pictures for the menu: kept in the folder "XLetxzX Backgrounds" in the game folder. */
final class BgImages {
    private BgImages() {}

    private static final class Img { Identifier id; int w, h; int color; }

    /** The main colour of a picture (for matching buttons), 0 = grey picture / unknown. */
    static int color(String name) {
        if (name == null || name.isEmpty()) return 0;
        return get(name).color;
    }

    /** Strongest colour of the picture: hue weighted by how colourful and bright each spot is. */
    private static int mainColor(java.awt.image.BufferedImage bi) {
        if (bi == null) return 0;
        double sx = 0, sy = 0, wsum = 0, n = 0;
        int stepX = Math.max(1, bi.getWidth() / 48), stepY = Math.max(1, bi.getHeight() / 48);
        float[] hsb = new float[3];
        for (int y = 0; y < bi.getHeight(); y += stepY) {
            for (int x = 0; x < bi.getWidth(); x += stepX) {
                int p = bi.getRGB(x, y);
                java.awt.Color.RGBtoHSB((p >> 16) & 255, (p >> 8) & 255, p & 255, hsb);
                double w = hsb[1] * hsb[2] * hsb[1];
                sx += Math.cos(hsb[0] * Math.PI * 2) * w;
                sy += Math.sin(hsb[0] * Math.PI * 2) * w;
                wsum += w;
                n++;
            }
        }
        if (n == 0 || wsum / n < 0.03) return 0;   // almost grey picture: keep the theme colour
        double hue = Math.atan2(sy, sx) / (Math.PI * 2);
        if (hue < 0) hue += 1;
        return java.awt.Color.HSBtoRGB((float) hue, 0.62f, 0.98f) & 0xFFFFFF;
    }
    private static final Map<String, Img> CACHE = new HashMap<>();
    private static int counter;

    static Path dir() { return FabricLoader.getInstance().getGameDir().resolve("XLetxzX Backgrounds"); }

    static boolean isImage(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".bmp") || n.endsWith(".gif");
    }

    /** All pictures in the folder, sorted by name. */
    static List<String> list() {
        List<String> out = new ArrayList<>();
        try {
            Files.createDirectories(dir());
            try (var st = Files.list(dir())) {
                st.filter(Files::isRegularFile).map(p -> p.getFileName().toString()).filter(BgImages::isImage).sorted(String.CASE_INSENSITIVE_ORDER).forEach(out::add);
            }
        } catch (Exception ignored) {}
        return out;
    }

    /** Copies a picture into the folder; returns its name there, or null. */
    static String importFile(Path src) {
        try {
            String n = src.getFileName().toString();
            if (!isImage(n)) return null;
            Files.createDirectories(dir());
            Path dst = dir().resolve(n);
            if (!src.toAbsolutePath().normalize().equals(dst.toAbsolutePath().normalize()))
                Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
            CACHE.remove(n);
            return n;
        } catch (Exception e) {
            return null;
        }
    }

    static void delete(String name) {
        try { Files.deleteIfExists(dir().resolve(name)); } catch (Exception ignored) {}
        Img i = CACHE.remove(name);
        if (i != null && i.id != null) Minecraft.getInstance().getTextureManager().release(i.id);
    }

    /** Opens the normal Windows "open file" window (in the background, the game keeps running). */
    static void pick(Consumer<List<Path>> done) {
        //#if MC >= 26.3
        //$$ // SDL's own window: it runs next to the game and calls back when you are done
        //$$ try {
        //$$     java.nio.ByteBuffer name = org.lwjgl.system.MemoryUtil.memUTF8("Pictures"), types = org.lwjgl.system.MemoryUtil.memUTF8("png;jpg;jpeg;bmp;gif");
        //$$     org.lwjgl.sdl.SDL_DialogFileFilter.Buffer filter = org.lwjgl.sdl.SDL_DialogFileFilter.calloc(1);
        //$$     filter.get(0).name(name).pattern(types);
        //$$     if (pickCallback != null) pickCallback.free();
        //$$     pickCallback = org.lwjgl.sdl.SDL_DialogFileCallback.create((user, files, f) -> {
        //$$         List<Path> out = new ArrayList<>();
        //$$         try {
        //$$             if (files != 0) for (long p = files, s; (s = org.lwjgl.system.MemoryUtil.memGetAddress(p)) != 0; p += org.lwjgl.system.Pointer.POINTER_SIZE) out.add(Path.of(org.lwjgl.system.MemoryUtil.memUTF8(s)));
        //$$         } catch (Throwable e) { System.err.println("[XLetxzX] File window failed: " + e); }
        //$$         filter.free(); org.lwjgl.system.MemoryUtil.memFree(name); org.lwjgl.system.MemoryUtil.memFree(types);
        //$$         Minecraft.getInstance().execute(() -> done.accept(out));
        //$$     });
        //$$     org.lwjgl.sdl.SDLDialog.SDL_ShowOpenFileDialog(pickCallback, 0L, Minecraft.getInstance().getWindow().handle(), filter, System.getProperty("user.home"), true);
        //$$ } catch (Throwable e) { System.err.println("[XLetxzX] File window failed: " + e); }
        //#else
        Thread t = new Thread(() -> {
            List<Path> out = new ArrayList<>();
            try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
                org.lwjgl.PointerBuffer f = stack.mallocPointer(5);
                for (String s : new String[]{"*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif"}) f.put(stack.UTF8(s));
                f.flip();
                String r = org.lwjgl.util.tinyfd.TinyFileDialogs.tinyfd_openFileDialog("Choose background pictures",
                    System.getProperty("user.home") + java.io.File.separator, f, "Pictures", true);
                if (r != null) for (String s : r.split("\\|")) if (!s.isBlank()) out.add(Path.of(s));
            } catch (Throwable e) {
                System.err.println("[XLetxzX] File window failed: " + e);
            }
            Minecraft.getInstance().execute(() -> done.accept(out));
        }, "XLetxzX-PickImage");
        t.setDaemon(true);
        t.start();
        //#endif
    }
    //#if MC >= 26.3
    //$$ private static org.lwjgl.sdl.SDL_DialogFileCallback pickCallback;
    //#endif

    private static Img get(String name) {
        Img i = CACHE.get(name);
        if (i != null) return i;
        i = new Img();
        CACHE.put(name, i);
        try {
            byte[] b = Files.readAllBytes(dir().resolve(name));
            if (!name.toLowerCase(Locale.ROOT).endsWith(".png")) b = toPng(b);   // JPG, BMP, GIF -> PNG
            // very big pictures are made smaller (the menu never needs more than 2560 pixels)
            java.awt.image.BufferedImage bi = javax.imageio.ImageIO.read(new ByteArrayInputStream(b));
            try { i.color = mainColor(bi); } catch (Throwable ignored) {}
            if (bi != null && Math.max(bi.getWidth(), bi.getHeight()) > 2560) {
                double s = 2560.0 / Math.max(bi.getWidth(), bi.getHeight());
                int w = (int) (bi.getWidth() * s), h = (int) (bi.getHeight() * s);
                java.awt.image.BufferedImage sm = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                java.awt.Graphics2D g = sm.createGraphics();
                g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(bi, 0, 0, w, h, null);
                g.dispose();
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                javax.imageio.ImageIO.write(sm, "png", bo);
                b = bo.toByteArray();
            }
            NativeImage img = NativeImage.read(new ByteArrayInputStream(b));
            i.w = img.getWidth();
            i.h = img.getHeight();
            i.id = Identifier.fromNamespaceAndPath("xletxzx", "bg/img" + (counter++));
            Minecraft.getInstance().getTextureManager().register(i.id, new DynamicTexture(() -> "xletxzx bg " + name, img));
        } catch (Throwable e) {
            i.id = null;
        }
        return i;
    }

    private static byte[] toPng(byte[] b) throws Exception {
        java.awt.image.BufferedImage bi = javax.imageio.ImageIO.read(new ByteArrayInputStream(b));
        if (bi == null) throw new IllegalArgumentException("unknown picture format");
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        javax.imageio.ImageIO.write(bi, "png", bo);
        return bo.toByteArray();
    }

    /** Draws the picture so it fills the area completely (cut at the sides, never stretched). False if it cannot. */
    static boolean draw(GuiGraphics ctx, String name, int x, int y, int w, int h) { return draw(ctx, name, x, y, w, h, 255); }

    /** alpha 0..255: how visible the picture is (window opacity). */
    static boolean draw(GuiGraphics ctx, String name, int x, int y, int w, int h, int alpha) {
        if (name == null || name.isEmpty()) return false;
        Img i = get(name);
        if (i.id == null || i.w <= 0 || i.h <= 0) return false;
        float s = Math.max(w / (float) i.w, h / (float) i.h);
        int rw = Math.max(1, Math.round(w / s)), rh = Math.max(1, Math.round(h / s));
        int u = (i.w - rw) / 2, v = (i.h - rh) / 2;
        int a = Math.max(0, Math.min(255, alpha));
        ctx.blit(RenderPipelines.GUI_TEXTURED, i.id, x, y, (float) u, (float) v, w, h, rw, rh, i.w, i.h, (a << 24) | 0xFFFFFF);
        return true;
    }
}
