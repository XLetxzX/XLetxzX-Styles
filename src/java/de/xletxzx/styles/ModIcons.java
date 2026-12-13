package de.xletxzx.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the XLetxzX Visual´s icon left of the name of every player who uses the mod. The mod draws it itself,
 * so it also shows with clients that draw their own name tags (NoRisk ...), which ignore changes to the name.
 *
 * The icon follows the name that is really shown, on every server:
 *  - the normal name tag with the full shown name (rank / clan prefix and suffix from the server's teams)
 *  - the name moves up when the server shows a score below the name (like Minecraft does)
 *  - servers with their own name tags made of text displays: the line with the player's name is found and the
 *    icon is placed in front of it with the same position, rotation, scale and alignment Minecraft uses
 *  - servers that put the name on an entity riding the player (armor stand ...): the icon goes next to that name
 *  - no name shown at all: no icon
 */
public final class ModIcons {
    private ModIcons() {}

    private static final boolean NORISK = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("nrcclient");
    private static final net.minecraft.resources.Identifier TEX =
        net.minecraft.resources.Identifier.fromNamespaceAndPath("xletxzx", "textures/font/modicon.png");

    /** Where a player's shown name is. */
    static final class Tag {
        /** world position of the name line (normal name tags: where Minecraft puts the tag) */
        double x, y, z;
        net.minecraft.network.chat.Component text;
        boolean vanilla;   // the normal Minecraft name tag of the player
        /** text display only: text pixel -> world offset from (x, y, z) - else null */
        org.joml.Matrix4f m;
        /** text display only: top left of the icon in text pixels, and the middle of the name line */
        float iconX, iconY, midX;
        /** normal name tag: width in front of the player's name ("PLAYER | "), -1 = name not in the tag */
        int prefix = -1;
    }

    /** True when Minecraft would hide this player's name because of the server's team settings. */
    private static boolean teamHides(Minecraft mc, Player p) {
        try {
            net.minecraft.world.scores.PlayerTeam t = p.getTeam();
            if (t == null) return false;
            net.minecraft.world.scores.PlayerTeam mine = mc.player.getTeam();
            switch (t.getNameTagVisibility()) {
                case NEVER: return true;
                case HIDE_FOR_OTHER_TEAMS: return mine != null && !t.isAlliedTo(mine);   // like Minecraft: no own team = shown
                case HIDE_FOR_OWN_TEAM: return mine != null && t.isAlliedTo(mine);
                default: return false;
            }
        } catch (Throwable t) {
            return false;
        }
    }

    /** A riding entity that shows a name the normal way (armor stand ...), or null. */
    private static Entity nameRider(Entity e, int depth) {
        if (depth > 4) return null;
        for (Entity r : e.getPassengers()) {
            if (!(r instanceof Display) && r.isCustomNameVisible() && r.getCustomName() != null) return r;
            Entity deeper = nameRider(r, depth + 1);
            if (deeper != null) return deeper;
        }
        return null;
    }

    private static void riders(Entity e, java.util.List<Display.TextDisplay> out, int depth) {
        if (depth > 4) return;
        for (Entity r : e.getPassengers()) {
            if (r instanceof Display.TextDisplay td) out.add(td);
            riders(r, out, depth + 1);
        }
    }

    /**
     * Width (text pixels) of everything in front of the player's name in a shown line, e.g. "PLAYER | " in
     * "PLAYER | XLetxzX". -1 when the name is not in the line (custom nick ...).
     */
    static int prefixWidth(net.minecraft.client.gui.Font font, net.minecraft.util.FormattedCharSequence seq, String name) {
        java.util.List<Integer> cps = new java.util.ArrayList<>();
        java.util.List<net.minecraft.network.chat.Style> st = new java.util.ArrayList<>();
        seq.accept((i, style, cp) -> { cps.add(cp); st.add(style); return true; });
        StringBuilder sb = new StringBuilder();
        java.util.List<Integer> at = new java.util.ArrayList<>();   // char index -> code point index
        for (int i = 0; i < cps.size(); i++) { int before = sb.length(); sb.appendCodePoint(cps.get(i)); for (int k = before; k < sb.length(); k++) at.add(i); }
        int idx = sb.toString().toLowerCase(java.util.Locale.ROOT).indexOf(name.toLowerCase(java.util.Locale.ROOT));
        if (idx < 0) return -1;
        // whole word only (so "Max" is not found inside "Maxi")
        int end = idx + name.length();
        if (end < sb.length() && (Character.isLetterOrDigit(sb.charAt(end)) || sb.charAt(end) == '_')) return -1;
        final int n = at.get(idx);
        net.minecraft.util.FormattedCharSequence pre = sink -> {
            for (int i = 0; i < n; i++) if (!sink.accept(i, st.get(i), cps.get(i))) return false;
            return true;
        };
        return font.width(pre);
    }

    private static String plain(net.minecraft.util.FormattedCharSequence seq) {
        StringBuilder sb = new StringBuilder();
        seq.accept((i, style, cp) -> { sb.appendCodePoint(cp); return true; });
        return sb.toString();
    }

    /** The lines of a text display exactly as Minecraft splits them. */
    private static Display.TextDisplay.CachedInfo lines(Minecraft mc, Display.TextDisplay td) {
        return td.cacheDisplay((text, width) -> {
            java.util.List<net.minecraft.util.FormattedCharSequence> split = mc.font.split(text, width);
            java.util.List<Display.TextDisplay.CachedLine> out = new java.util.ArrayList<>(split.size());
            int max = 0;
            for (net.minecraft.util.FormattedCharSequence s : split) {
                int w = mc.font.width(s);
                max = Math.max(max, w);
                out.add(new Display.TextDisplay.CachedLine(s, w));
            }
            return new Display.TextDisplay.CachedInfo(out, max);
        });
    }

    /**
     * Text display name tag: finds the line with the player's name (or, for a display riding the player, its first
     * line) and builds the same transform Minecraft uses to draw it. Null when this display shows no name.
     */
    private static Tag displayTag(Minecraft mc, Player p, Display.TextDisplay td, boolean riding, float pt) {
        Display.RenderState rs = td.renderState();
        Display.TextDisplay.TextRenderState trs = td.textRenderState();
        if (rs == null || trs == null) return null;
        Display.TextDisplay.CachedInfo info = lines(mc, td);
        if (info == null || info.lines().isEmpty()) return null;
        String name = p.getGameProfile().name().toLowerCase(java.util.Locale.ROOT);
        int line = -1;
        for (int i = 0; i < info.lines().size(); i++) {
            if (plain(info.lines().get(i).contents()).toLowerCase(java.util.Locale.ROOT).contains(name)) { line = i; break; }
        }
        if (line < 0) {
            if (!riding) return null;   // a display that only floats nearby must show the name
            line = 0;
        }
        // 1. orientation like DisplayRenderer.calculateOrientation
        net.minecraft.client.Camera cam = de.xletxzx.styles.V.camera(mc);
        float rad = 0.017453292f;
        float eY = td.getYRot(pt), eX = td.getXRot(pt), cY = cam.yRot() - 180f, cX = -cam.xRot();
        org.joml.Quaternionf q = switch (rs.billboardConstraints()) {
            case FIXED -> new org.joml.Quaternionf().rotationYXZ(-rad * eY, rad * eX, 0f);
            case HORIZONTAL -> new org.joml.Quaternionf().rotationYXZ(-rad * eY, rad * cX, 0f);
            case VERTICAL -> new org.joml.Quaternionf().rotationYXZ(-rad * cY, rad * eX, 0f);
            case CENTER -> new org.joml.Quaternionf().rotationYXZ(-rad * cY, rad * cX, 0f);
        };
        // 2. the display's own transformation (translation, rotation, scale), 3. text space like TextDisplayRenderer
        float progress = td.calculateInterpolationProgress(pt);
        com.mojang.math.Transformation tf = rs.transformation().get(progress);
        org.joml.Matrix4f m = new org.joml.Matrix4f().rotate(q).mul(tf.getMatrix())
            .rotate((float) Math.PI, 0f, 1f, 0f).scale(-0.025f, -0.025f, -0.025f);
        int width = info.width();
        int lh = mc.font.lineHeight + 1;
        int height = info.lines().size() * lh - 1;
        m.translate(1f - width / 2f, -height, 0f);
        int lw = info.lines().get(line).width();
        float lx = switch (Display.TextDisplay.getAlign(trs.flags())) {
            case LEFT -> 0f;
            case RIGHT -> width - lw;
            case CENTER -> width / 2f - lw / 2f;
        };
        Vec3 pos = td.getPosition(pt);
        Tag t = new Tag();
        t.x = pos.x; t.y = pos.y; t.z = pos.z;
        t.m = m;
        // empty space at the start of the line does not count: the icon is right in front of the first letter
        final boolean[] text = {false};
        final java.util.List<Object[]> blank = new java.util.ArrayList<>();
        info.lines().get(line).contents().accept((i, style, cp) -> { if (!Character.isWhitespace(cp)) text[0] = true; if (!text[0]) blank.add(new Object[]{style, cp}); return true; });
        float lead = 0f;
        if (text[0] && !blank.isEmpty()) lead = mc.font.width((net.minecraft.util.FormattedCharSequence) sink -> {
            for (int i = 0; i < blank.size(); i++) if (!sink.accept(i, (net.minecraft.network.chat.Style) blank.get(i)[0], (Integer) blank.get(i)[1])) return false;
            return true;
        });
        t.iconX = lx + lead - 10f;   // 8 pixel icon + 2 pixel gap, in front of the whole name line (never inside the text)
        t.iconY = line * lh;
        t.midX = lx + lw / 2f;
        t.text = td.textRenderState().text();
        t.vanilla = false;
        return t;
    }

    /** A text display that shows this player's name: riding the player, or floating right above them. */
    private static Tag findDisplay(Minecraft mc, Player p, float pt) {
        // FPS: which text display shows the name is only searched once per game tick (on servers with such names it was
        // done for every player in every frame); its position is still worked out every frame, so it stays smooth
        long tick = mc.level.getGameTime();
        Object[] c = DISPLAY.get(p.getId());
        if (c != null && (Long) c[0] == tick) return c[1] == null ? null : displayTag(mc, p, (Display.TextDisplay) c[1], (Boolean) c[2], pt);
        Object[] found = findDisplay0(mc, p, pt);
        if (DISPLAY.size() > 256) DISPLAY.clear();
        DISPLAY.put(p.getId(), new Object[]{tick, found[0], found[1]});
        return (Tag) found[2];
    }

    private static final java.util.Map<Integer, Object[]> DISPLAY = new java.util.HashMap<>();

    /** {text display or null, first line only, tag} */
    private static Object[] findDisplay0(Minecraft mc, Player p, float pt) {
        java.util.List<Display.TextDisplay> ride = new java.util.ArrayList<>();
        riders(p, ride, 0);
        for (Display.TextDisplay td : ride) {   // first a riding display that names the player
            Tag t = displayTag(mc, p, td, false, pt);
            if (t != null) return new Object[]{td, false, t};
        }
        net.minecraft.world.phys.AABB box = p.getBoundingBox().inflate(1.0, 0, 1.0).expandTowards(0, 3.5, 0);
        for (Display.TextDisplay td : mc.level.getEntitiesOfClass(Display.TextDisplay.class, box)) {
            if (ride.contains(td)) continue;
            Tag t = displayTag(mc, p, td, false, pt);
            if (t != null) return new Object[]{td, false, t};
        }
        for (Display.TextDisplay td : ride) {   // a riding display without the name (nickname ...): its first line
            Tag t = displayTag(mc, p, td, true, pt);
            if (t != null) return new Object[]{td, true, t};
        }
        return new Object[]{null, false, null};
    }

    /** Finds the name that is really shown above this player, or null when no name is shown. */
    static Tag tag(Minecraft mc, Player p, float pt) {
        boolean own = p == mc.player;
        // your own name: always the normal tag (clients like NoRisk show it in F5 no matter what the server's team says)
        boolean vanillaShown = own || (!teamHides(mc, p) && !p.isInvisibleTo(mc.player));
        if (!vanillaShown) {
            try {
                Tag d = findDisplay(mc, p, pt);
                if (d != null) return d;
            } catch (Throwable ignored) {}
            Entity rider = nameRider(p, 0);
            if (rider == null) return null;
            Vec3 pos = rider.getPosition(pt);
            Tag t = new Tag();
            t.x = pos.x; t.y = pos.y + rider.getBbHeight() + 0.5; t.z = pos.z;
            t.text = rider.getDisplayName();
            return t;
        }
        Tag t = new Tag();
        Vec3 pos = p.getPosition(pt);
        // name tags sit 0.5 blocks above the head (a bit lower when sneaking, measured); 1 text pixel = 0.025 blocks
        double y = pos.y + p.getBbHeight() + (p.isCrouching() ? 0.36 : 0.5);
        // a score below the name (server scoreboard): Minecraft moves the name up by one line, within 10 blocks
        try {
            net.minecraft.world.scores.Scoreboard sb = mc.level.getScoreboard();
            if (sb.getDisplayObjective(net.minecraft.world.scores.DisplaySlot.BELOW_NAME) != null
                    && p.distanceToSqr(de.xletxzx.styles.V.camPos(mc)) < 100.0) {
                y += 9.0 * 1.15 * 0.025;
            }
        } catch (Throwable ignored) {}
        t.x = pos.x; t.y = y; t.z = pos.z;
        t.text = p.getDisplayName();   // exactly what the name tag shows (with rank / clan prefix and suffix)
        t.vanilla = true;

        return t;
    }

    /** World point of a text pixel of a text display tag. */
    static Vec3 world(Tag t, float tx, float ty) {
        org.joml.Vector3f v = t.m.transformPosition(new org.joml.Vector3f(tx, ty, 0f));
        return new Vec3(t.x + v.x, t.y + v.y, t.z + v.z);
    }

    /** Screen helper: world point -> GUI pixels, or null behind the camera. */
    private static final class Proj {
        final Vec3 cp; final org.joml.Vector3fc fw, up, lf; final double F, cx, cy;
        final int gw, gh;
        Proj(Minecraft mc, GuiGraphics g) {
            net.minecraft.client.Camera cam = de.xletxzx.styles.V.camera(mc);
            cp = de.xletxzx.styles.V.pos(cam); fw = cam.forwardVector(); up = cam.upVector(); lf = cam.leftVector();
            F = (g.guiHeight() / 2.0) / Math.tan(Math.toRadians(Math.max(30, Math.min(110, mc.options.fov().get()))) / 2.0);
            cx = g.guiWidth() / 2.0; cy = g.guiHeight() / 2.0;
            gw = g.guiWidth(); gh = g.guiHeight();
        }
        /** GUI pixels per name tag pixel (0.025 blocks) at this point, measured with the real camera. */
        double scale(double x, double y, double z) {
            double[] a = at(new Vec3(x, y, z)), b = at(new Vec3(x + up.x() * 0.25, y + up.y() * 0.25, z + up.z() * 0.25));
            return a == null || b == null ? 0 : Math.hypot(b[0] - a[0], b[1] - a[1]) / 10.0;
        }
        double depth(double x, double y, double z) {
            return (x - cp.x) * fw.x() + (y - cp.y) * fw.y() + (z - cp.z) * fw.z();
        }
        double[] at(Vec3 w) {
            double dx = w.x - cp.x, dy = w.y - cp.y, dz = w.z - cp.z;
            double d = dx * fw.x() + dy * fw.y() + dz * fw.z();
            if (d < 0.3) return null;
            // the exact camera of this frame (sprint / potion / zoom FOV, view bobbing, hurt shake): the icon stays
            // glued to the name. With the FOV of the options it was too big and far away from it.
            if (WorldView.ready()) {
                double[] s = WorldView.toScreen(w.x, w.y, w.z, gw, gh);
                return s == null ? null : new double[]{s[0], s[1], d};
            }
            return new double[]{cx - (dx * lf.x() + dy * lf.y() + dz * lf.z()) / d * F, cy - (dx * up.x() + dy * up.y() + dz * up.z()) / d * F, d};
        }
    }

    private static final net.minecraft.resources.Identifier TEX_OWNER =
        net.minecraft.resources.Identifier.fromNamespaceAndPath("xletxzx", "textures/font/modicon_owner.png");

    private static void icon(Minecraft mc, GuiGraphics g, int x, int y, boolean owner) {
        boolean drawn = false;
        g.pose().pushMatrix();
        try {   // the icon picture itself (does not depend on fonts); the owner gets the purple head
            // head (54x54 texture) drawn 8.5x8.5: it grows to the left and evenly up / down, the gap to the name stays 2 pixels
            g.pose().translate(x - 0.5f, y - 0.25f);
            g.pose().scale(8.5f / 8f, 8.5f / 8f);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, owner ? TEX_OWNER : TEX, 0, 0, 0f, 0f, 8, 8, 54, 54, 54, 54);
            drawn = true;
        } catch (Throwable ignored) {
        } finally {
            g.pose().popMatrix();
        }
        if (!drawn) g.drawString(mc.font, OnlineCounter.icon(owner), x, y, 0xFFFFFFFF, false);
    }

    // ---------------------------------------------------------------- not through walls
    /** entity id -> {game tick of the check, 1 = visible / 0 = behind blocks} */
    private static final java.util.Map<Integer, long[]> SEEN = new java.util.HashMap<>();

    /**
     * True when nothing solid is between the camera and this point (the icon is not drawn through walls).
     * One ray per player and game tick, the result is reused for every frame of that tick.
     */
    public static boolean visible(Minecraft mc, Entity e, double x, double y, double z) {
        try {
            if (mc.level == null) return true;
            long tick = mc.level.getGameTime();
            long[] c = SEEN.get(e.getId());
            if (c != null && c[0] == tick) return c[1] == 1;
            if (SEEN.size() > 512) SEEN.clear();
            Vec3 from = de.xletxzx.styles.V.camPos(mc), to = new Vec3(x, y, z);
            net.minecraft.world.phys.BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(from, to,
                net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE,
                net.minecraft.world.phys.shapes.CollisionContext.empty()));
            boolean vis = hit == null || hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS
                || hit.getLocation().distanceToSqr(from) >= to.distanceToSqr(from) - 0.01;
            SEEN.put(e.getId(), new long[]{tick, vis ? 1 : 0});
            return vis;
        } catch (Throwable t) {
            return true;
        }
    }

    /** Normal name tag of this player: is the place of the name visible (not behind blocks)? */
    public static boolean nameVisible(Minecraft mc, Player p, float pt) {
        Vec3 pos = p.getPosition(pt);
        return visible(mc, p, pos.x, pos.y + p.getBbHeight() + 0.5, pos.z);
    }

    private static boolean errorLogged;

    static void render(GuiGraphics g) {
        try {
            render0(g);
        } catch (Throwable t) {
            if (!errorLogged) { errorLogged = true; System.out.println("[XLetxzX] mod icon error: " + t); t.printStackTrace(System.out); }
        }
    }

    private static void render0(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || de.xletxzx.styles.V.hideGui(mc) || !Config.get().privacy.icons) return;
        net.minecraft.client.Camera cam = de.xletxzx.styles.V.camera(mc);
        float pt = de.xletxzx.styles.V.partial(net.minecraft.client.Minecraft.getInstance());
        Proj pr = new Proj(mc, g);
        for (Player p : mc.level.players()) {
            if (p == mc.player && !cam.isDetached()) continue;          // yourself only in F5
            if (p.distanceToSqr(pr.cp.x, pr.cp.y, pr.cp.z) > 64 * 64) continue;
            if (p.isCrouching()) continue;                              // sneaking: no icon
            String name = p.getGameProfile().name();
            if (p != mc.player && !OnlineCounter.isModUser(name)) continue;   // every player who uses the mod
            Tag t = tag(mc, p, pt);
            if (t == null) continue;                                    // no name shown -> no icon
            if (t.vanilla) continue;   // the normal name tag: the head is a letter of the name itself (SelfStateMixin)
            if (!visible(mc, p, t.x, t.y, t.z)) continue;               // behind a wall: no icon
            if (t.m != null) {
                // text display: map the icon's corners into the world exactly like the text, then onto the screen
                double[] a = pr.at(world(t, t.iconX, t.iconY));
                double[] b = pr.at(world(t, t.iconX + 8, t.iconY));
                double[] c = pr.at(world(t, t.iconX, t.iconY + 8));
                if (a == null || b == null || c == null) continue;
                float ux = (float) ((b[0] - a[0]) / 8), uy = (float) ((b[1] - a[1]) / 8);
                float vx = (float) ((c[0] - a[0]) / 8), vy = (float) ((c[1] - a[1]) / 8);
                if (Math.abs(ux * vy - uy * vx) < 0.02f) continue;     // too small / seen edge-on
                g.pose().pushMatrix();
                g.pose().mul(new org.joml.Matrix3x2f(ux, uy, vx, vy, (float) a[0], (float) a[1]));
                icon(mc, g, 0, 0, OnlineCounter.isOwnerName(name));
                g.pose().popMatrix();
                continue;
            }
            // the normal name tag: the head is a letter of the name itself (SelfStateMixin) - nothing to draw here
            if (t.vanilla) continue;
            double[] s0 = pr.at(new Vec3(t.x, t.y, t.z));
            if (s0 == null) continue;
            float s = (float) pr.scale(t.x, t.y, t.z);                  // GUI pixels per name tag pixel
            if (s < 0.15f) continue;
            int full = mc.font.width(t.text);
            int ix = -full / 2 - 10;   // name on an armor stand: right in front of it, 2 pixel gap
            g.pose().pushMatrix();
            g.pose().translate((float) s0[0], (float) s0[1]);
            g.pose().scale(s, s);
            icon(mc, g, ix, 0, OnlineCounter.isOwnerName(name));
            g.pose().popMatrix();
        }
    }
}
