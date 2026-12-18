package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * The big update message: comes by itself over the title screen after the start when a newer build is out.
 * Download, progress, then "Close Minecraft" installs it. "Later" goes back; it comes again at the next start.
 */
final class UpdateScreen extends XTitleScreen {
    private final Screen parent;

    UpdateScreen(Screen parent) { this.parent = parent; }

    private void back() { V.setScreen(minecraft, parent); }

    private void centred(GuiGraphics g, Component c, int y, int color) { g.drawString(font, c, width / 2 - font.width(c) / 2, y, color, false); }

    /** The first lines of "what's new" from GitHub, without list signs. */
    private static List<String> news(int max) {
        List<String> out = new ArrayList<>();
        for (String l : (Updater.notes == null ? "" : Updater.notes).replace("\r", "").split("\n")) {
            String s = l.trim().replaceFirst("^[-*#]+\\s*", "").replace("**", "");
            if (!s.isEmpty() && out.size() < max) out.add(s);
        }
        return out;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;
        float in = ease((now - opened) / 500f);
        int a = (int) (in * 255);
        background(g, width, height, mx, my, now);

        long win = GLFW.glfwGetCurrentContext();
        boolean d = win != 0 && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean click = d && !prevDown && now - opened > 400;
        prevDown = d;

        int st = Updater.state;
        boolean small = height < 300;
        int hs = small ? 32 : 52, cw = Math.min(360, width - 32), lines = small ? 2 : 5;
        List<String> news = news(lines);
        int newsH = news.isEmpty() ? 0 : 14 + news.size() * 12 + 10;
        int total = hs + 22 + 24 + 20 + newsH + 14 + 24;
        int top = Math.max(8, (height - total) / 2) + (int) ((1 - in) * 16), cx = width / 2, y = top;

        // card
        rr(g, cx - cw / 2, top - 14, cw, total + 28, 10, Ui.alpha(0xFF0C0C0C, (int) (a * 0.80f)));
        border(g, cx - cw / 2, top - 14, cw, total + 28, 10, Ui.alpha(0xFFFFFFFF, (int) (a * 0.22f)));
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, de.xletxzx.visuals.ModLogo.icon(), cx - hs / 2, y, 0f, 0f, hs, hs, 256, 256, 256, 256, Ui.alpha(0xFFFFFFFF, a));
        y += hs + 22 + 12;
        String head = st == Updater.READY ? Tr.t("DOWNLOADED") : Tr.t("NEW UPDATE");
        g.pose().pushMatrix();
        g.pose().translate(cx, y);
        g.pose().scale(0.75f, 0.75f);
        bigText(g, head, 0, 0, Ui.alpha(0xFFFFFFFF, a));
        g.pose().popMatrix();
        y += 18;
        String mb = Updater.size > 0 ? "  ·  " + String.format(java.util.Locale.ROOT, "%.1f MB", Updater.size / 1048576.0) : "";
        String line = switch (st) {
            case Updater.CHECKING -> Tr.t("Checking...");
            case Updater.DOWNLOADING -> Tr.t("Downloading...") + " " + Updater.progress + " %";
            case Updater.READY -> Tr.t("Close Minecraft - the new version is installed by itself.");
            case Updater.ERROR -> Tr.t("Download failed: ") + " " + Updater.error;
            default -> "XLetxzX Visual´s  ·  Build " + Updater.nice(Updater.remoteBuild) + mb;
        };
        centred(g, btn(cut(line, cw - 24)), y, Ui.alpha(st == Updater.ERROR ? 0xFFFF8A8A : 0xFFA8A8A8, a));
        y += 16;
        if (!news.isEmpty()) {
            g.fill(cx - cw / 2 + 16, y, cx + cw / 2 - 16, y + 1, Ui.alpha(0xFFFFFFFF, a / 9));
            y += 10;
            for (String n : news) {
                rr(g, cx - cw / 2 + 18, y + 2, 3, 3, 1, Ui.alpha(0xFFFFFFFF, a));
                g.drawString(font, btn(cut(n, cw - 48)), cx - cw / 2 + 28, y, Ui.alpha(0xFFDCDCDC, a), false);
                y += 12;
            }
        }
        y = top + total - 24;

        int gap = 6, bw = (cw - 32 - gap) / 2, bx = cx - cw / 2 + 16;
        boolean later, go = false;
        if (st == Updater.DOWNLOADING || st == Updater.CHECKING) {
            int full = bw;
            rr(g, bx, y + 8, full, 6, 3, Ui.alpha(0xFFFFFFFF, a / 8));
            int pw = full * Math.max(0, Math.min(100, Updater.progress)) / 100;
            if (st == Updater.DOWNLOADING && pw > 1) rr(g, bx, y + 8, pw, 6, 3, Ui.alpha(0xFFFFFFFF, a));
        } else {
            String label = st == Updater.READY ? "Close Minecraft" : st == Updater.ERROR ? "Try again" : "Download";
            go = button(g, Tr.t(label), "go", bx, y, bw, 22, a, mx, my, click, dt, false, true);
        }
        later = button(g, Tr.t("Later"), "later", bx + bw + gap, y, bw, 22, a, mx, my, click, dt, false, false);

        if (later) { sound(); back(); }
        else if (go) {
            sound();
            if (st == Updater.READY) minecraft.stop();
            else if (st == Updater.ERROR) Updater.check();
            else if (st == Updater.AVAILABLE) Updater.download();
            else back();
        }
    }

    private String cut(String s, int w) {
        if (font.width(btn(s)) <= w) return s;
        while (s.length() > 1 && font.width(btn(s + "...")) > w) s = s.substring(0, s.length() - 1);
        return s.trim() + "...";
    }

    private static void sound() {
        try {
            Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
        } catch (Throwable ignored) {}
    }

    @Override
    //#if MC >= 1.21.9
    public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
        if (e.key() == GLFW.GLFW_KEY_ESCAPE) { back(); return true; }
        return super.keyPressed(e);
    }
    //#else
    //$$ public boolean keyPressed(int key, int scan, int mods) {
    //$$     if (key == GLFW.GLFW_KEY_ESCAPE) { back(); return true; }
    //$$     return super.keyPressed(key, scan, mods);
    //$$ }
    //#endif
}
