import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/**
 * Draws the mod's own emojis (all shapes are made here, no pictures from anywhere else) and writes
 *   <res>/assets/xletxzx/textures/emoji/emoji_128.png                 one big sheet; the game makes the exact screen size from it
 *   <java>/de/xletxzx/visuals/EmojiNames.java                          the names in the order of the sheet
 * Run: java EmojiSheet.java <res folder> <java folder> <preview png>
 * Every emoji is drawn on a 64 x 64 canvas.
 */
public class EmojiSheet {
    static Graphics2D g;
    static final Map<String, Runnable> ALL = new LinkedHashMap<>();
    static final int COLS = 10;

    // ------------------------------------------------------------------ helpers
    static Color c(int rgb) { return new Color(rgb); }
    static Color a(int rgb, int al) { return new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, al); }
    static int mix(int x, int y, double t) {
        int r = (int) (((x >> 16) & 255) * (1 - t) + ((y >> 16) & 255) * t), gg = (int) (((x >> 8) & 255) * (1 - t) + ((y >> 8) & 255) * t), b = (int) ((x & 255) * (1 - t) + (y & 255) * t);
        return (r << 16) | (gg << 8) | b;
    }
    /** Fills a shape with its colour, lighter at the top and darker at the bottom. */
    static void f(Shape s, int col) {
        Rectangle2D b = s.getBounds2D();
        g.setPaint(new GradientPaint(0, (float) b.getMinY(), c(mix(col, 0xFFFFFF, 0.28)), 0, (float) Math.max(b.getMinY() + 1, b.getMaxY()), c(mix(col, 0x000000, 0.14))));
        g.fill(s);
    }
    static void flat(Shape s, int col) { g.setPaint(c(col)); g.fill(s); }
    static void flat(Shape s, int col, int al) { g.setPaint(a(col, al)); g.fill(s); }
    static void st(Shape s, double w, int col) {
        g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(c(col)); g.draw(s);
    }
    static Shape rr(double x, double y, double w, double h, double r) { return new RoundRectangle2D.Double(x, y, w, h, 2 * r, 2 * r); }
    static Shape o(double cx, double cy, double r) { return new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r); }
    static Shape el(double cx, double cy, double rx, double ry) { return new Ellipse2D.Double(cx - rx, cy - ry, 2 * rx, 2 * ry); }
    static Shape ln(double x1, double y1, double x2, double y2) { return new Line2D.Double(x1, y1, x2, y2); }
    static Shape arc(double cx, double cy, double r, double from, double len) { return new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, from, len, Arc2D.OPEN); }
    static Shape pie(double cx, double cy, double r, double from, double len) { return new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, from, len, Arc2D.PIE); }
    static Area sub(Shape p, Shape q) { Area x = new Area(p); x.subtract(new Area(q)); return x; }
    static Area add(Shape... p) { Area x = new Area(); for (Shape q : p) x.add(new Area(q)); return x; }
    static Area cut(Shape p, Shape q) { Area x = new Area(p); x.intersect(new Area(q)); return x; }
    static Shape rot(Shape s, double deg, double cx, double cy) { return AffineTransform.getRotateInstance(Math.toRadians(deg), cx, cy).createTransformedShape(s); }
    static Shape wide(Shape s, double w) { return new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(s); }
    /** The same shape with soft corners. */
    static Area soft(Shape s, double r) { Area x = new Area(s); x.add(new Area(wide(s, 2 * r))); return x; }
    static void turn(double deg, Runnable r) { AffineTransform t = g.getTransform(); g.rotate(Math.toRadians(deg), 32, 32); r.run(); g.setTransform(t); }
    static void move(double x, double y, double s, Runnable r) { AffineTransform t = g.getTransform(); g.translate(x, y); g.scale(s, s); r.run(); g.setTransform(t); }

    /** Path: M L H V C Q Z with absolute numbers. */
    static Path2D p(String d) {
        Path2D.Double q = new Path2D.Double();
        Scanner s = new Scanner(d.replaceAll("([A-Z])", " $1 ").replace(',', ' ')).useLocale(Locale.ROOT);
        String cmd = "";
        double x = 0, y = 0;
        while (s.hasNext()) {
            if (!s.hasNextDouble()) { cmd = s.next(); if (cmd.equals("Z")) { q.closePath(); continue; } }
            switch (cmd) {
                case "M": x = s.nextDouble(); y = s.nextDouble(); q.moveTo(x, y); cmd = "L"; break;
                case "L": x = s.nextDouble(); y = s.nextDouble(); q.lineTo(x, y); break;
                case "H": x = s.nextDouble(); q.lineTo(x, y); break;
                case "V": y = s.nextDouble(); q.lineTo(x, y); break;
                case "Q": { double x1 = s.nextDouble(), y1 = s.nextDouble(); x = s.nextDouble(); y = s.nextDouble(); q.quadTo(x1, y1, x, y); break; }
                case "C": { double x1 = s.nextDouble(), y1 = s.nextDouble(), x2 = s.nextDouble(), y2 = s.nextDouble(); x = s.nextDouble(); y = s.nextDouble(); q.curveTo(x1, y1, x2, y2, x, y); break; }
                default: throw new IllegalStateException(d);
            }
        }
        return q;
    }
    /** Star with n points. */
    static Path2D star(double cx, double cy, int n, double ro, double ri, double deg) {
        Path2D.Double q = new Path2D.Double();
        for (int i = 0; i < 2 * n; i++) {
            double an = Math.toRadians(deg - 90 + i * 180.0 / n), r = i % 2 == 0 ? ro : ri;
            if (i == 0) q.moveTo(cx + Math.cos(an) * r, cy + Math.sin(an) * r); else q.lineTo(cx + Math.cos(an) * r, cy + Math.sin(an) * r);
        }
        q.closePath();
        return q;
    }
    /** Four-pointed sparkle. */
    static Path2D spark(double x, double y, double r) {
        double k = r * 0.16;
        return p("M" + x + "," + (y - r) + " Q" + (x + k) + "," + (y - k) + " " + (x + r) + "," + y + " Q" + (x + k) + "," + (y + k) + " " + x + "," + (y + r)
            + " Q" + (x - k) + "," + (y + k) + " " + (x - r) + "," + y + " Q" + (x - k) + "," + (y - k) + " " + x + "," + (y - r) + " Z");
    }
    static void text(String t, double cx, double base, float size, int col) {
        Font fo = new Font("SansSerif", Font.BOLD, 10).deriveFont(size);
        Shape s = fo.createGlyphVector(g.getFontRenderContext(), t).getOutline();
        Rectangle2D b = s.getBounds2D();
        flat(AffineTransform.getTranslateInstance(cx - b.getCenterX(), base).createTransformedShape(s), col);
    }
    static void face(int col) { f(o(32, 32, 27), col); flat(el(32, 15, 15, 5), 0xFFFFFF, 60); }

    static final int RED = 0xFF4D5E, ORANGE = 0xFF8A34, GOLD = 0xFFC23D, GREEN = 0x37D67A, TEAL = 0x2FD3C0, BLUE = 0x4A90FF, SKY = 0x56C8FF, PURPLE = 0xA06BFF, PINK = 0xFF6FB5,
        GREY = 0x9AA3B8, DARK = 0x2A3044, WHITE = 0xF3F6FF, BROWN = 0xB97A48;

    static final Path2D SHIELD = p("M32,5 C40,11 49,13 56,13 C57,34 51,50 32,60 C13,50 7,34 8,13 C15,13 24,11 32,5 Z");
    static final Path2D HEART = p("M32,57 C10,42 5,31 6,22 C8,10 24,6 32,19 C40,6 56,10 58,22 C59,31 54,42 32,57 Z");
    static final Path2D FLAME = p("M33,4 C36,16 53,22 53,41 C53,53 43,60 32,60 C21,60 11,53 11,41 C11,32 16,27 19,20 C23,24 24,27 24,30 C30,24 34,15 33,4 Z");
    static final Path2D BOLT = p("M37,4 L12,36 L28,36 L24,60 L52,25 L35,25 Z");

    static void e(String name, Runnable r) { if (ALL.put(name, r) != null) throw new IllegalStateException(name); }

    static void cube(int top, int left, int right) {
        f(p("M32,6 L56,18 L32,30 L8,18 Z"), top);
        f(p("M8,18 L32,30 L32,58 L8,46 Z"), left);
        f(p("M56,18 L32,30 L32,58 L56,46 Z"), right);
    }
    static void sword(int blade) {
        flat(p("M32,3 L37,11 L37,42 L27,42 L27,11 Z"), mix(blade, 0xFFFFFF, 0.15));
        flat(p("M32,3 L37,11 L37,42 L32,42 Z"), mix(blade, 0, 0.18));
        f(rr(18, 41, 28, 6, 3), GOLD);
        f(rr(29, 46, 6, 11, 2), BROWN);
        f(o(32, 59, 4), GOLD);
    }
    static void bubble(double x, double y, double w, double h, int col, boolean right) {
        Shape tail = right ? p("M" + (x + w - 18) + "," + (y + h - 4) + " L" + (x + w - 6) + "," + (y + h + 9) + " L" + (x + w - 5) + "," + (y + h - 10) + " Z")
            : p("M" + (x + 18) + "," + (y + h - 4) + " L" + (x + 6) + "," + (y + h + 9) + " L" + (x + 5) + "," + (y + h - 10) + " Z");
        f(add(rr(x, y, w, h, 9), soft(tail, 1)), col);
    }

    static void define() {
        // ------------------------------------------------ pages
        e("grid", () -> { f(rr(6, 6, 24, 24, 7), BLUE); f(rr(34, 6, 24, 24, 7), GREEN); f(rr(6, 34, 24, 24, 7), GOLD); f(rr(34, 34, 24, 24, 7), PINK); });
        e("star", () -> f(soft(star(32, 34, 5, 26, 12, 0), 3), GOLD));
        e("sliders", () -> {
            int[] col = {RED, GOLD, GREEN}; double[] k = {42, 20, 36};
            for (int i = 0; i < 3; i++) { double y = 14 + i * 18; st(ln(8, y, 56, y), 6, 0x4A5270); st(ln(8, y, k[i], y), 6, col[i]); f(o(k[i], y, 8), WHITE); }
        });
        e("rocket", () -> turn(40, () -> {
            f(p("M25,44 C24,54 28,58 32,63 C36,58 40,54 39,44 Z"), ORANGE); flat(p("M28,44 C28,50 30,53 32,56 C34,53 36,50 36,44 Z"), 0xFFE07A);
            f(p("M20,30 L11,42 L12,50 L22,44 Z"), RED); f(p("M44,30 L53,42 L52,50 L42,44 Z"), RED);
            f(p("M32,1 C43,10 46,26 42,46 L22,46 C18,26 21,10 32,1 Z"), WHITE);
            f(cut(p("M32,1 C43,10 46,26 42,46 L22,46 C18,26 21,10 32,1 Z"), rr(10, 0, 44, 16, 0)), RED);
            f(o(32, 26, 7), 0x3E5A8C); f(o(32, 26, 4.6), SKY);
        }));
        e("bulb", () -> {
            f(p("M32,4 C18,4 10,14 10,25 C10,34 17,38 21,46 L43,46 C47,38 54,34 54,25 C54,14 46,4 32,4 Z"), GOLD);
            st(p("M25,27 L29,33 L32,27 L35,33 L39,27"), 3, 0xFFF6D8); f(rr(22, 47, 20, 6, 3), GREY); f(rr(25, 54, 14, 6, 3), 0x707A94);
        });
        e("sun", () -> { for (int i = 0; i < 8; i++) { final int k = i; turn(k * 45, () -> f(rr(29, 2, 6, 12, 3), ORANGE)); } f(o(32, 32, 15), GOLD); });
        e("moon", () -> { f(sub(o(31, 33, 26), o(43, 24, 22)), 0xFFE08A); flat(spark(47, 18, 7), 0xFFFFFF); flat(spark(53, 38, 4), 0xFFFFFF); });
        e("frame", () -> { cube(0x5BD6FF, 0x2C86D8, 0x3FA6F2); st(p("M32,6 L56,18 L56,46 L32,58 L8,46 L8,18 Z"), 4, 0xFFFFFF); st(p("M8,18 L32,30 L56,18 M32,30 L32,58"), 3, 0xFFFFFF); });
        e("font", () -> { f(rr(5, 5, 54, 54, 14), PINK); text("Aa", 32, 43, 32, 0xFFFFFF); });
        e("crosshair", () -> { st(o(32, 32, 19), 6, GREEN); st(ln(32, 4, 32, 20), 6, WHITE); st(ln(32, 44, 32, 60), 6, WHITE); st(ln(4, 32, 20, 32), 6, WHITE); st(ln(44, 32, 60, 32), 6, WHITE); f(o(32, 32, 5), RED); });
        e("impact", () -> { f(soft(star(32, 32, 9, 28, 17, 8), 1.5), RED); f(soft(star(32, 32, 9, 18, 11, 20), 1), GOLD); flat(o(32, 32, 6), 0xFFFFFF); });
        e("tag", () -> { f(sub(soft(p("M8,10 L32,8 L57,33 L34,57 L9,33 Z"), 3), o(19, 20, 5)), ORANGE); st(ln(29, 33, 40, 22), 4, 0xFFFFFF); st(ln(35, 42, 45, 32), 4, 0xFFFFFF); });
        e("marker", () -> { flat(rr(6, 53, 52, 7, 3), 0xFFE25A); turn(38, () -> { f(rr(23, 2, 18, 34, 5), GREEN); f(p("M24,35 L40,35 L37,46 L27,46 Z"), DARK); f(p("M27,46 L37,46 L35,55 L29,51 Z"), 0xFFE25A); }); });
        e("board", () -> { f(rr(8, 6, 48, 54, 9), PURPLE); flat(rr(14, 16, 36, 38, 5), 0x1D2233); f(rr(21, 2, 22, 11, 5), GOLD); int[] q = {RED, GREEN, SKY};
            for (int i = 0; i < 3; i++) { flat(o(21, 25 + i * 10, 3), q[i]); flat(rr(27, 23 + i * 10, 18 - i * 4, 4, 2), 0xFFFFFF); } });
        e("shield", () -> { f(SHIELD, BLUE); flat(cut(SHIELD, new Rectangle2D.Double(32, 0, 32, 64)), 0xFFFFFF, 60); st(SHIELD, 3, 0xCFE2FF); });
        e("shieldcheck", () -> { f(SHIELD, GREEN); st(SHIELD, 3, 0xD2FFE4); st(p("M20,33 L29,42 L45,23"), 7, 0xFFFFFF); });
        e("box", () -> { cube(0xE8B27A, 0xB97A48, 0xCF9160); flat(p("M20,12 L44,24 L44,34 L38,37 L38,27 L14,15 Z"), 0xFFE3B8); });
        e("wind", () -> { st(p("M6,22 H36 C48,22 48,7 38,7 C33,7 30,10 30,13"), 6, SKY); st(p("M6,34 H48 C61,34 60,18 50,19"), 6, WHITE); st(p("M6,46 H32 C43,46 43,60 33,60 C29,60 26,57 26,54"), 6, TEAL); });
        e("palette", () -> { f(sub(p("M32,6 C14,6 4,18 4,32 C4,47 16,58 30,58 C37,58 37,52 35,48 C33,42 37,39 43,39 H50 C57,39 60,35 60,29 C60,15 48,6 32,6 Z"), o(26, 46, 0.1)), 0xF0C79A);
            f(o(18, 25, 5.5), RED); f(o(30, 17, 5.5), GOLD); f(o(44, 20, 5.5), GREEN); f(o(16, 39, 5.5), BLUE); });
        e("swords", () -> { turn(45, () -> sword(0x9FE8FF)); turn(-45, () -> sword(0xC9D2E6)); });
        e("sword", () -> turn(40, () -> sword(0x7FE9E0)));
        e("eye", () -> { f(p("M3,32 C14,14 24,11 32,11 C40,11 50,14 61,32 C50,50 40,53 32,53 C24,53 14,50 3,32 Z"), WHITE); f(o(32, 32, 14), PURPLE); flat(o(32, 32, 7), 0x151827); flat(o(37, 27, 3.5), 0xFFFFFF); });
        e("hand", () -> {
            f(add(rr(17, 12, 9, 30, 4.5), rr(27, 6, 9, 34, 4.5), rr(37, 9, 9, 32, 4.5), rr(47, 18, 8.5, 26, 4.2), rr(17, 28, 38.5, 30, 14), soft(p("M20,50 L7,36 L11,32 L24,42 Z"), 2.5)), 0xFFCB57);
            for (double x : new double[]{26.5, 36.5, 46.7}) st(ln(x, 25, x, 31), 1.6, 0xD99A2B);
        });
        e("note", () -> { f(add(p("M22,12 L54,5 L54,15 L22,22 Z"), rr(22, 12, 6, 38, 2), rr(48, 6, 6, 36, 2), rot(el(18, 50, 11, 8), -15, 18, 50), rot(el(44, 43, 11, 8), -15, 44, 43)), 0x1ED760); });
        e("skull", () -> { f(add(p("M32,5 C15,5 6,16 6,29 C6,38 11,43 17,45 L17,56 C17,58 18,59 20,59 H44 C46,59 47,58 47,56 L47,45 C53,43 58,38 58,29 C58,16 49,5 32,5 Z")), WHITE);
            flat(el(21, 30, 7.5, 8.5), 0x1B2030); flat(el(43, 30, 7.5, 8.5), 0x1B2030); flat(soft(p("M32,38 L28,45 L36,45 Z"), 1), 0x1B2030); st(ln(26, 52, 26, 58), 2.6, 0x8791AB); st(ln(32, 52, 32, 58), 2.6, 0x8791AB); st(ln(38, 52, 38, 58), 2.6, 0x8791AB); });
        e("minus", () -> { bubble(4, 8, 56, 38, RED, false); text("-1", 32, 38, 30, 0xFFFFFF); });
        e("cloud", () -> { f(o(42, 22, 14), GOLD); f(add(o(20, 40, 14), o(34, 34, 15), o(47, 42, 11), rr(12, 40, 44, 14, 7)), WHITE); });
        e("ghost", () -> { f(p("M32,4 C17,4 9,15 9,29 V56 C9,61 14,60 17,56 C20,52 23,52 25,56 C28,61 36,61 39,56 C41,52 44,52 47,56 C50,60 55,61 55,56 V29 C55,15 47,4 32,4 Z"), 0xC9B4FF);
            flat(el(24, 27, 4.5, 6.5), 0x2A2050); flat(el(41, 27, 4.5, 6.5), 0x2A2050); flat(el(32.5, 40, 4.5, 5), 0x2A2050); flat(o(17, 36, 3), PINK); flat(o(48, 36, 3), PINK); });
        e("hammer", () -> turn(-40, () -> { f(rr(28, 20, 8, 42, 4), BROWN); f(rr(12, 5, 34, 18, 5), GREY); f(p("M46,7 L57,12 L57,18 L46,21 Z"), 0x7C869F); }));
        e("sparkles", () -> { f(spark(26, 36, 24), GOLD); f(spark(49, 16, 13), PINK); f(spark(51, 48, 9), SKY); });
        e("armor", () -> { f(soft(p("M10,10 L22,7 C24,16 40,16 42,7 L54,10 L58,27 L48,30 L48,55 C40,59 24,59 16,55 L16,30 L6,27 Z"), 2), 0x45DDE0); flat(p("M32,20 L42,26 L38,44 L32,50 L26,44 L22,26 Z"), 0xFFFFFF, 80); });
        e("gem", () -> { f(p("M16,10 H48 L60,26 L32,58 L4,26 Z"), 0x4BE0F0); flat(p("M16,10 L22,26 H4 Z"), 0xFFFFFF, 120); flat(p("M22,26 H42 L32,58 Z"), 0xFFFFFF, 90); flat(p("M32,10 L42,26 H22 Z"), 0xFFFFFF, 60); flat(p("M48,10 L60,26 H42 Z"), 0x0A5E8C, 50); });
        e("keycap", () -> { f(rr(6, 8, 52, 50, 12), 0x5B6584); f(rr(12, 8, 40, 38, 9), WHITE); text("Z", 32, 37, 26, DARK); });
        e("crown", () -> { f(soft(p("M8,20 L21,32 L32,11 L43,32 L56,20 L51,49 H13 Z"), 2.5), GOLD); f(rr(11, 50, 42, 8, 3), ORANGE); f(o(32, 40, 5), RED); f(o(19, 42, 3), SKY); f(o(45, 42, 3), SKY); f(o(8, 18, 4), GOLD); f(o(56, 18, 4), GOLD); f(o(32, 9, 4.5), GOLD); });
        e("comet", () -> { flat(p("M40,18 L4,44 L34,34 Z"), SKY, 170); flat(p("M44,24 L12,60 L42,40 Z"), PURPLE, 190); flat(p("M42,20 L6,54 L40,36 Z"), PINK, 210); f(soft(star(43, 22, 5, 17, 8, 12), 2), GOLD); });
        e("monitor", () -> { f(rr(27, 46, 10, 9, 1), 0x7C869F); f(rr(18, 53, 28, 6, 3), GREY); f(rr(4, 6, 56, 42, 7), DARK); f(rr(8, 10, 48, 34, 4), BLUE); flat(soft(p("M27,19 L41,27 L27,35 Z"), 2), 0xFFFFFF); });
        e("bomb", () -> { f(o(28, 38, 22), 0x3A425C); f(rr(36, 13, 12, 10, 2), 0x525C7A); st(p("M44,15 C46,6 54,8 55,13"), 4, BROWN); f(spark(55, 13, 9), ORANGE); flat(spark(55, 13, 5), 0xFFF0B0); flat(el(20, 30, 5, 7), 0xFFFFFF, 90); });
        e("speaker", () -> { f(soft(p("M6,24 H17 L32,11 V53 L17,40 H6 Z"), 2.5), SKY); st(arc(33, 32, 11, -45, 90), 5, WHITE); st(arc(33, 32, 21, -45, 90), 5, WHITE); });
        e("pin", () -> { flat(el(32, 58, 13, 4), 0, 70); f(p("M32,58 C20,42 11,34 11,23 C11,11 20,3 32,3 C44,3 53,11 53,23 C53,34 44,42 32,58 Z"), RED); f(o(32, 23, 9), WHITE); });
        e("gift", () -> { f(rr(8, 28, 48, 31, 5), PURPLE); f(rr(4, 18, 56, 13, 4), mix(PURPLE, 0xFFFFFF, 0.12)); f(rr(27, 18, 10, 41, 1), GOLD); st(p("M32,17 C22,17 17,5 24,4 C30,3 32,12 32,17 C32,12 34,3 40,4 C47,5 42,17 32,17 Z"), 4.5, GOLD); });
        e("door", () -> { f(rr(7, 4, 34, 56, 4), BROWN); flat(rr(13, 10, 22, 18, 2), 0x8A552C); flat(rr(13, 34, 22, 20, 2), 0x8A552C); f(o(35, 33, 2.8), GOLD); st(ln(36, 44, 56, 44), 5, RED); st(p("M49,36 L57,44 L49,52"), 5, RED); });
        e("chat", () -> { bubble(18, 4, 42, 27, 0x5B6584, true); bubble(4, 18, 46, 30, GREEN, false); for (int i = 0; i < 3; i++) flat(o(16 + i * 11, 33, 3.4), 0xFFFFFF); });
        e("dance", () -> { f(o(35, 10, 8), 0xFFCB57); st(p("M33,21 L30,38"), 9, PINK); st(p("M33,23 L18,30 L9,20"), 6, 0xFFCB57); st(p("M33,23 L47,30 L56,19"), 6, 0xFFCB57); st(p("M30,39 L41,46 L38,59"), 7, BLUE); st(p("M30,39 L22,49 L9,53"), 7, BLUE); });
        e("drop", () -> { f(rr(6, 52, 52, 8, 3), GREEN); st(ln(32, 6, 32, 34), 8, GOLD); st(p("M19,27 L32,41 L45,27"), 8, GOLD); });
        e("code", () -> { f(rr(4, 8, 56, 48, 9), 0x303852); flat(o(12, 16, 2.5), RED); flat(o(20, 16, 2.5), GOLD); flat(o(28, 16, 2.5), GREEN); st(p("M22,29 L14,38 L22,47"), 4.5, SKY); st(p("M42,29 L50,38 L42,47"), 4.5, SKY); st(ln(35, 27, 29, 49), 4.5, PINK); });
        // ------------------------------------------------ HUD modules
        e("gauge", () -> { f(pie(32, 40, 28, -15, 210), DARK); st(arc(32, 40, 22, 120, 60), 7, GREEN); st(arc(32, 40, 22, 60, 48), 7, GOLD); st(arc(32, 40, 22, 0, 48), 7, RED); st(ln(32, 40, 43, 25), 4.5, 0xFFFFFF); f(o(32, 40, 6), WHITE); });
        e("wifi", () -> { st(arc(32, 50, 38, 48, 84), 6.5, GREEN); st(arc(32, 50, 26, 48, 84), 6.5, GREEN); st(arc(32, 50, 14, 48, 84), 6.5, GREEN); f(o(32, 50, 5.5), GREEN); });
        e("server", () -> { for (int i = 0; i < 3; i++) { f(rr(6, 5 + i * 19, 52, 16, 5), 0x5B6584); flat(o(15, 13 + i * 19, 3.2), i == 2 ? GOLD : GREEN); flat(rr(26, 11 + i * 19, 24, 4, 2), 0xCBD3E8); } });
        e("map", () -> { f(p("M5,12 L23,6 V52 L5,58 Z"), 0x7BDC8B); f(p("M23,6 L41,12 V58 L23,52 Z"), 0x9FEBA8); f(p("M41,12 L59,6 V52 L41,58 Z"), 0x7BDC8B); st(p("M11,42 C20,32 26,48 36,36"), 3.4, 0xFFFFFF); st(ln(44, 22, 52, 30), 4.5, RED); st(ln(52, 22, 44, 30), 4.5, RED); });
        e("compass", () -> { f(o(32, 32, 28), 0x5B6584); f(o(32, 32, 22), WHITE); turn(35, () -> { flat(p("M32,12 L38,32 L26,32 Z"), RED); flat(p("M32,52 L38,32 L26,32 Z"), 0x8B95AE); }); flat(o(32, 32, 3), DARK); });
        e("bolt", () -> f(soft(BOLT, 2), GOLD));
        e("mouse", () -> { f(rr(14, 4, 36, 56, 18), WHITE); flat(cut(rr(14, 4, 36, 56, 18), new Rectangle2D.Double(0, 0, 31, 26)), 0x4A90FF); st(ln(14, 27, 50, 27), 2.6, 0x6B7590); st(ln(32, 5, 32, 26), 2.6, 0x6B7590); f(rr(29, 12, 6, 12, 3), DARK); });
        e("clock", () -> { f(o(32, 32, 28), ORANGE); f(o(32, 32, 22), WHITE); st(p("M32,17 V32 L42,38"), 4.8, DARK); flat(o(32, 32, 3), RED); });
        e("timer", () -> { f(rr(26, 1, 12, 8, 3), GREY); f(o(32, 36, 25), TEAL); f(o(32, 36, 19), WHITE); flat(pie(32, 36, 15, 0, 90), RED); st(ln(32, 36, 32, 22), 4, DARK); });
        e("chip", () -> { for (int i = 0; i < 4; i++) { double q = 17 + i * 10; st(ln(q, 4, q, 60), 4, GOLD); st(ln(4, q, 60, q), 4, GOLD); } f(rr(11, 11, 42, 42, 7), 0x2E8C62); f(rr(21, 21, 22, 22, 4), DARK); flat(o(26, 26, 2.2), 0xFFFFFF); });
        e("memory", () -> { f(rr(3, 16, 58, 28, 4), GREEN); for (int i = 0; i < 3; i++) f(rr(9 + i * 17, 22, 12, 14, 2), DARK); for (int i = 0; i < 8; i++) f(rr(7 + i * 6.6, 42, 4, 8, 1), GOLD); });
        e("gpu", () -> { f(rr(3, 13, 58, 34, 6), 0x46506E); f(o(21, 30, 12), DARK); f(o(45, 30, 12), DARK); for (int i = 0; i < 6; i++) { double q = Math.toRadians(i * 60); st(ln(21, 30, 21 + Math.cos(q) * 8, 30 + Math.sin(q) * 8), 3, SKY); st(ln(45, 30, 45 + Math.cos(q) * 8, 30 + Math.sin(q) * 8), 3, SKY); } f(rr(12, 47, 30, 6, 1), GOLD); });
        e("heart", () -> { f(HEART, RED); flat(rot(el(20, 22, 6, 4), -35, 20, 22), 0xFFFFFF, 150); });
        e("food", () -> { st(ln(42, 42, 54, 54), 7, WHITE); f(o(55, 50, 5), WHITE); f(o(50, 56, 5), WHITE); f(rot(el(26, 26, 23, 18), 45, 26, 26), 0xD9803F); flat(rot(el(20, 19, 9, 4.5), -45, 20, 19), 0xFFFFFF, 90); });
        e("xp", () -> { f(o(32, 32, 26), 0x8BEA3A); flat(o(32, 32, 17), 0xE6FF9A, 130); flat(o(25, 23, 7), 0xFFFFFF, 220); });
        e("calendar", () -> { f(rr(6, 9, 52, 50, 8), WHITE); f(add(rr(6, 9, 52, 16, 8), rr(6, 17, 52, 8, 0)), RED); st(ln(19, 5, 19, 14), 5, DARK); st(ln(45, 5, 45, 14), 5, DARK); text("24", 32, 51, 24, DARK); });
        e("potion", () -> { Shape b = add(rr(25, 8, 14, 20, 2), o(32, 41, 19)); f(b, 0xD5E2FF); flat(cut(o(32, 41, 15.5), new Rectangle2D.Double(0, 36, 64, 30)), 0xFF5FC4); flat(o(27, 45, 3), 0xFFFFFF, 190); flat(o(37, 49, 2.2), 0xFFFFFF, 190); f(rr(22, 2, 20, 8, 3), BROWN); });
        e("combo", () -> { f(soft(star(32, 32, 8, 28, 21, 0), 2), ORANGE); text("x3", 32, 41, 25, 0xFFFFFF); });
        e("bow", () -> { st(p("M16,8 C52,8 56,44 56,48"), 6, BROWN); st(p("M16,8 L56,48"), 2, WHITE); st(ln(10, 54, 44, 20), 4, 0xE5D3B8); f(soft(p("M50,14 L48,26 L38,16 Z"), 1.5), GREY); st(p("M8,46 L10,54 L18,56"), 4, RED); });
        e("bag", () -> { st(arc(32, 14, 9, 0, 180), 5, BROWN); f(rr(10, 12, 44, 48, 13), ORANGE); f(rr(16, 35, 32, 20, 6), mix(ORANGE, 0, 0.2)); flat(rr(27, 33, 10, 8, 3), 0xFFE3B8); flat(rr(18, 22, 28, 4, 2), 0xFFE3B8); });
        // ------------------------------------------------ menu and sections
        e("gear", () -> { Area q = new Area(o(32, 32, 20)); for (int i = 0; i < 8; i++) q.add(new Area(rot(rr(26, 3, 12, 14, 3), i * 45, 32, 32))); f(sub(q, o(32, 32, 9)), GREY); });
        e("image", () -> { f(rr(4, 8, 56, 48, 9), WHITE); Shape in = rr(9, 13, 46, 38, 5); f(in, SKY); f(o(21, 25, 5.5), GOLD); f(cut(p("M5,54 L24,32 L36,46 L44,37 L60,54 Z"), in), GREEN); });
        e("scroll", () -> { f(rr(13, 6, 38, 50, 5), 0xFFE9C4); f(rr(7, 3, 50, 11, 5.5), 0xE5B877); f(rr(7, 50, 50, 11, 5.5), 0xE5B877); for (int i = 0; i < 4; i++) st(ln(20, 22 + i * 7.5, i == 3 ? 34 : 44, 22 + i * 7.5), 3, 0xA5763F); });
        e("cap", () -> { f(p("M16,32 V46 C22,54 42,54 48,46 V32 Z"), 0x3E4868); f(soft(p("M32,11 L60,25 L32,39 L4,25 Z"), 1.5), 0x5B6BA8); st(p("M32,25 L54,30 V45"), 3, GOLD); f(o(54, 48, 4.5), GOLD); });
        e("brush", () -> turn(42, () -> { f(rr(27, 1, 10, 32, 5), BROWN); f(rr(24, 31, 16, 9, 2), GREY); f(p("M24,40 H40 C43,52 36,56 32,63 C28,56 21,52 24,40 Z"), PINK); }));
        e("folder", () -> { f(add(rr(5, 10, 26, 16, 5), rr(5, 16, 54, 40, 6)), ORANGE); f(rr(5, 24, 54, 32, 6), GOLD); });
        e("lock", () -> { st(p("M19,30 V20 C19,3 45,3 45,20 V30"), 6.5, GREY); f(rr(10, 27, 44, 33, 8), GOLD); f(o(32, 41, 5), DARK); f(rr(29.5, 42, 5, 10, 2), DARK); });
        e("globe", () -> { f(o(32, 32, 28), BLUE); st(el(32, 32, 12, 27), 2.6, 0xD5E6FF); st(ln(5, 32, 59, 32), 2.6, 0xD5E6FF); st(p("M9,18 C22,24 42,24 55,18"), 2.6, 0xD5E6FF); st(p("M9,46 C22,40 42,40 55,46"), 2.6, 0xD5E6FF); });
        e("fire", () -> { f(FLAME, ORANGE); f(p("M32,30 C36,38 43,41 43,48 C43,55 38,58 32,58 C26,58 21,55 21,48 C21,42 28,39 32,30 Z"), 0xFFE07A); });
        e("snow", () -> { for (int i = 0; i < 3; i++) turn(i * 60, () -> { st(ln(32, 5, 32, 59), 4.6, SKY); st(p("M24,9 L32,17 L40,9"), 4.2, SKY); st(p("M24,55 L32,47 L40,55"), 4.2, SKY); }); f(o(32, 32, 5), WHITE); });
        e("camera", () -> { f(add(rr(4, 16, 56, 40, 9), rr(21, 8, 22, 14, 5)), 0x5B6584); f(o(32, 36, 15), WHITE); f(o(32, 36, 11), BLUE); flat(o(28, 32, 3.5), 0xFFFFFF, 210); flat(o(51, 24, 3), RED); });
        e("rainbow", () -> { int[] q = {RED, ORANGE, GOLD, GREEN, BLUE, PURPLE}; for (int i = 0; i < 6; i++) { g.setStroke(new BasicStroke(4.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND)); g.setPaint(c(q[i])); g.draw(arc(32, 46, 27 - i * 4, 0, 180)); } f(add(o(9, 47, 7), o(17, 49, 6)), WHITE); f(add(o(55, 47, 7), o(47, 49, 6)), WHITE); });
        e("reset", () -> { st(arc(32, 33, 21, 60, 285), 7.5, SKY); f(soft(p("M39,5 L56,14 L41,25 Z"), 1.5), SKY); });
        e("ruler", () -> turn(-45, () -> { f(rr(0, 21, 64, 22, 4), GOLD); for (int i = 0; i < 7; i++) st(ln(8 + i * 8, 23, 8 + i * 8, i % 2 == 0 ? 33 : 29), 2.6, 0x8A5A12); }));
        e("arrows", () -> { st(ln(32, 9, 32, 55), 6, TEAL); st(ln(9, 32, 55, 32), 6, TEAL); for (int i = 0; i < 4; i++) turn(i * 90, () -> f(soft(p("M32,4 L41,15 L23,15 Z"), 1.5), TEAL)); });
        e("key", () -> turn(-45, () -> { f(sub(o(32, 16, 14), o(32, 14, 5)), GOLD); f(rr(28.5, 28, 7, 34, 2), GOLD); f(rr(34, 46, 10, 5, 1.5), GOLD); f(rr(34, 55, 8, 5, 1.5), GOLD); }));
        e("layers", () -> { f(soft(p("M32,30 L58,44 L32,58 L6,44 Z"), 1), PURPLE); f(soft(p("M32,18 L58,32 L32,46 L6,32 Z"), 1), PINK); f(soft(p("M32,6 L58,20 L32,34 L6,20 Z"), 1), GOLD); });
        e("check", () -> { f(rr(5, 5, 54, 54, 15), GREEN); st(p("M18,33 L28,43 L47,22"), 7.5, 0xFFFFFF); });
        e("warn", () -> { f(soft(p("M32,8 L58,54 L6,54 Z"), 4), GOLD); flat(rr(29, 22, 6, 18, 3), 0x3A2A08); flat(o(32, 48, 3.6), 0x3A2A08); });
        e("question", () -> { f(o(32, 32, 28), BLUE); text("?", 32, 46, 38, 0xFFFFFF); });
        // ------------------------------------------------ faces and cosmetics
        e("cool", () -> { face(GOLD); flat(add(rr(10, 22, 20, 14, 6), rr(34, 22, 20, 14, 6), rr(26, 23, 12, 4, 1)), 0x1B2030); flat(rot(rr(14, 25, 5, 3, 1.5), -20, 16, 26), 0xFFFFFF, 150); flat(rot(rr(38, 25, 5, 3, 1.5), -20, 40, 26), 0xFFFFFF, 150); st(p("M22,44 C28,50 38,50 44,43"), 4, 0x7A4A08); });
        e("smile", () -> { face(GOLD); flat(el(22, 27, 4, 6), 0x3A2A08); flat(el(42, 27, 4, 6), 0x3A2A08); f(p("M17,39 H47 C46,52 18,52 17,39 Z"), 0x8A2A2A); flat(rr(21, 39, 22, 4.5, 1), 0xFFFFFF); });
        e("cape", () -> { f(p("M16,8 C26,14 38,14 48,8 L58,56 C50,60 45,53 39,57 C34,61 29,61 25,57 C19,53 14,60 6,56 Z"), RED); f(rr(14, 5, 36, 7, 3.5), GOLD); st(p("M25,17 L21,48"), 2.6, 0xB8283A); st(p("M39,17 L43,48"), 2.6, 0xB8283A); });
        e("wings", () -> { Path2D q = p("M30,46 C28,24 20,10 4,8 C4,18 7,22 11,24 C7,25 7,30 10,33 C8,36 11,41 15,42 C15,48 24,52 30,46 Z"); f(q, WHITE); f(new AffineTransform(-1, 0, 0, 1, 64, 0).createTransformedShape(q), WHITE); st(p("M11,24 C18,25 23,30 25,36"), 2.4, 0xA9B6D6); st(p("M53,24 C46,25 41,30 39,36"), 2.4, 0xA9B6D6); });
        e("hat", () -> { f(p("M17,8 H47 L45,44 H19 Z"), 0x3A425C); f(rr(18.5, 33, 27, 9, 1), RED); f(el(32, 47, 28, 8), 0x2E354C); flat(p("M19,41 H45 V45 C40,48 24,48 19,45 Z"), 0x3A425C); });
        e("bandana", () -> { f(p("M6,22 C20,12 44,12 58,22 L57,37 C44,29 20,29 7,37 Z"), RED); f(p("M46,30 L61,40 L55,57 L43,36 Z"), mix(RED, 0, 0.15)); for (int i = 0; i < 4; i++) flat(o(15 + i * 11, 25 - (i == 1 || i == 2 ? 3 : 0), 2.6), 0xFFFFFF); });
        e("glasses", () -> { f(rr(4, 22, 25, 21, 8), PURPLE); f(rr(35, 22, 25, 21, 8), PURPLE); st(p("M28,28 C30,25 34,25 36,28"), 5, GOLD); flat(rot(rr(9, 26, 9, 4, 2), -20, 13, 28), 0xFFFFFF, 140); flat(rot(rr(40, 26, 9, 4, 2), -20, 44, 28), 0xFFFFFF, 140); });
        e("halo", () -> { face(GOLD); flat(el(23, 34, 3.6, 5), 0x3A2A08); flat(el(41, 34, 3.6, 5), 0x3A2A08); st(p("M23,45 C28,50 36,50 41,45"), 3.6, 0x7A4A08); st(el(32, 9, 18, 5.5), 4.6, 0xFFF0A8); });
        e("scarf", () -> { f(rr(8, 12, 48, 17, 8.5), PINK); f(p("M34,24 L50,24 L54,58 L37,58 Z"), mix(PINK, 0, 0.12)); for (int i = 0; i < 3; i++) { st(ln(17 + i * 12, 14, 14 + i * 12, 27), 3, 0xFFFFFF); } st(ln(38, 40, 51, 40), 3, 0xFFFFFF); st(ln(38.5, 49, 52, 49), 3, 0xFFFFFF); });
        e("bird", () -> { f(p("M14,26 C14,12 26,5 37,7 C48,9 53,18 51,30 C49,46 38,55 22,57 C12,58 8,54 12,50 C18,44 14,36 14,26 Z"), GREEN); f(p("M26,30 C38,28 42,38 33,50 C26,50 22,40 26,30 Z"), mix(GREEN, 0, 0.25)); f(soft(p("M49,17 L60,23 L50,28 Z"), 1), ORANGE); flat(o(40, 18, 5), 0xFFFFFF); flat(o(41.5, 18, 2.6), 0x151827); });
        e("paw", () -> { f(p("M32,30 C42,30 50,41 49,49 C48,57 39,56 32,54 C25,56 16,57 15,49 C14,41 22,30 32,30 Z"), 0xD9A06A); f(rot(el(11, 28, 6, 8), -25, 11, 28), 0xD9A06A); f(el(24, 15, 6.5, 9), 0xD9A06A); f(el(41, 15, 6.5, 9), 0xD9A06A); f(rot(el(53, 28, 6, 8), 25, 53, 28), 0xD9A06A); });
        e("creeper", () -> { f(rr(6, 6, 52, 52, 8), 0x58C95A); flat(new Rectangle2D.Double(15, 19, 12, 12), 0x10240F); flat(new Rectangle2D.Double(37, 19, 12, 12), 0x10240F); flat(p("M27,31 H37 V36 H43 V52 H37 V46 H27 V52 H21 V36 H27 Z"), 0x10240F); });
        e("flower", () -> { for (int i = 0; i < 5; i++) turn(i * 72, () -> f(el(32, 16, 10, 13), PINK)); f(o(32, 32, 9), GOLD); });
        e("water", () -> { f(p("M32,3 C40,17 53,28 53,41 C53,53 43,61 32,61 C21,61 11,53 11,41 C11,28 24,17 32,3 Z"), BLUE); st(p("M20,42 C20,48 24,52 29,53"), 4, 0xFFFFFF); });
        e("portal", () -> { f(el(32, 32, 24, 29), 0x5A2BC7); f(el(32, 32, 17, 22), PURPLE); f(el(32, 32, 10, 14), PINK); flat(el(32, 32, 4, 6), 0xFFFFFF); });
        e("atom", () -> { for (int i = 0; i < 3; i++) st(rot(el(32, 32, 28, 10), i * 60, 32, 32), 4, i == 0 ? SKY : i == 1 ? PINK : GREEN); f(o(32, 32, 7), GOLD); });
        e("christmas", () -> { f(rr(27, 50, 10, 11, 2), BROWN); f(soft(p("M32,30 L52,51 H12 Z"), 2), 0x2BAF5E); f(soft(p("M32,18 L48,38 H16 Z"), 2), 0x35C46C); f(soft(p("M32,8 L43,25 H21 Z"), 2), 0x45D77C); f(star(32, 8, 5, 8, 3.6, 0), GOLD); flat(o(26, 33, 2.6), RED); flat(o(39, 35, 2.6), SKY); flat(o(22, 46, 2.8), GOLD); flat(o(34, 46, 2.8), PINK); flat(o(44, 47, 2.6), RED); });
    }

    static final int W1 = 0xFFFFFF;
    static void w(Shape s) { flat(s, W1); }
    static void ws(Shape s, double t) { st(s, t, W1); }

    /** White symbols (buttons, icons at the top right): they get their colour in the game. */
    static void symbols() {
        e("i_check", () -> ws(p("M10,34 L26,50 L55,16"), 9.5));
        e("i_cross", () -> { ws(ln(14, 14, 50, 50), 9.5); ws(ln(50, 14, 14, 50), 9.5); });
        e("i_plus", () -> { ws(ln(32, 9, 32, 55), 9.5); ws(ln(9, 32, 55, 32), 9.5); });
        e("i_minus", () -> ws(ln(9, 32, 55, 32), 9.5));
        e("i_left", () -> { ws(ln(12, 32, 56, 32), 9); ws(p("M30,12 L10,32 L30,52"), 9); });
        e("i_right", () -> { ws(ln(8, 32, 52, 32), 9); ws(p("M34,12 L54,32 L34,52"), 9); });
        e("i_up", () -> { ws(ln(32, 12, 32, 56), 9); ws(p("M12,30 L32,10 L52,30"), 9); });
        e("i_down", () -> { ws(ln(32, 8, 32, 52), 9); ws(p("M12,34 L32,54 L52,34"), 9); });
        e("i_play", () -> w(soft(p("M16,10 L52,32 L16,54 Z"), 4)));
        e("i_warn", () -> { w(rr(27, 5, 10, 36, 5)); w(o(32, 53, 6)); });
        e("i_info", () -> { w(o(32, 11, 6)); w(rr(27, 23, 10, 36, 5)); });
        e("i_reset", () -> { ws(arc(32, 34, 21, 65, 285), 8.5); w(soft(p("M38,3 L57,14 L39,26 Z"), 1.5)); });
        e("i_search", () -> { ws(o(27, 27, 18), 8.5); ws(ln(41, 41, 56, 56), 9.5); });
        e("i_copy", () -> { ws(rr(22, 22, 34, 34, 7), 7.5); ws(p("M13,42 C9,42 8,40 8,36 V15 C8,10 10,8 15,8 H36 C40,8 42,9 42,13"), 7.5); });
        e("i_trash", () -> { ws(ln(9, 15, 55, 15), 7.5); ws(p("M24,13 V7 H40 V13"), 6.5); ws(p("M15,17 L18,56 H46 L49,17"), 7.5); ws(ln(27, 27, 28, 45), 5.5); ws(ln(37, 27, 36, 45), 5.5); });
        e("i_chevright", () -> ws(p("M23,11 L44,32 L23,53"), 10.5));
        e("i_chevdown", () -> ws(p("M11,23 L32,44 L53,23"), 10.5));
        e("i_update", () -> { ws(arc(32, 33, 21, 60, 285), 6.5); w(soft(p("M38,4 L56,14 L40,25 Z"), 1.5)); });
        e("i_presets", () -> w(soft(p("M15,8 H49 V56 L32,42 L15,56 Z"), 4)));
        e("i_pen", () -> { w(soft(p("M9,55 L13,40 L41,12 L52,23 L24,51 Z"), 1.8)); w(soft(p("M46,7 L49,5 C52,3 61,12 59,15 L57,18 Z"), 1.5)); });
        e("i_image", () -> { ws(rr(6, 10, 52, 44, 8), 6.2); w(o(21, 24, 5)); w(cut(p("M8,52 L25,32 L36,44 L43,36 L57,50 V54 H8 Z"), rr(6, 10, 52, 44, 8))); });
        e("i_import", () -> { ws(ln(32, 7, 32, 38), 6.8); ws(p("M19,27 L32,40 L45,27"), 6.8); ws(p("M8,42 V50 C8,55 10,57 15,57 H49 C54,57 56,55 56,50 V42"), 6.8); });
        e("i_gear", () -> { Area q = new Area(o(32, 32, 20)); for (int i = 0; i < 8; i++) q.add(new Area(rot(rr(26, 3, 12, 14, 3), i * 45, 32, 32))); w(sub(q, o(32, 32, 9))); });
    }

    // ------------------------------------------------------------------ the same scaling as Emoji.java (Lanczos, sharp and smooth)
    static double lz(double x) { x = Math.abs(x); if (x < 1e-6) return 1; if (x >= 3) return 0; double q = Math.PI * x; return 3 * Math.sin(q) * Math.sin(q / 3) / (q * q); }
    static int[] scale(int[] s, int a, int n) {
        double r = a / (double) n;
        float[][] w = new float[n][];
        int[] from = new int[n];
        for (int i = 0; i < n; i++) {
            double m = (i + 0.5) * r;
            int x0 = Math.max(0, (int) Math.floor(m - 3 * r)), x1 = Math.min(a - 1, (int) Math.ceil(m + 3 * r));
            from[i] = x0;
            w[i] = new float[x1 - x0 + 1];
            double t = 0;
            for (int x = x0; x <= x1; x++) t += w[i][x - x0] = (float) lz((x + 0.5 - m) / r);
            for (int k = 0; k < w[i].length; k++) w[i][k] /= t;
        }
        float[] mid = new float[n * a * 4];
        for (int y = 0; y < a; y++) for (int i = 0; i < n; i++) {
            float A = 0, R = 0, G = 0, B = 0;
            for (int k = 0; k < w[i].length; k++) {
                int c = s[y * a + from[i] + k];
                float al = (c >>> 24) / 255f * w[i][k];
                A += al; R += al * ((c >> 16) & 255); G += al * ((c >> 8) & 255); B += al * (c & 255);
            }
            int q = (y * n + i) * 4;
            mid[q] = A; mid[q + 1] = R; mid[q + 2] = G; mid[q + 3] = B;
        }
        int[] out = new int[n * n];
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            float A = 0, R = 0, G = 0, B = 0;
            for (int k = 0; k < w[y].length; k++) {
                int q = ((from[y] + k) * n + x) * 4;
                A += mid[q] * w[y][k]; R += mid[q + 1] * w[y][k]; G += mid[q + 2] * w[y][k]; B += mid[q + 3] * w[y][k];
            }
            if (A < 0.004f) continue;
            out[y * n + x] = (b(A * 255) << 24) | (b(R / A) << 16) | (b(G / A) << 8) | b(B / A);
        }
        return out;
    }
    static int b(float v) { return Math.max(0, Math.min(255, Math.round(v))); }

    static BufferedImage sheet(int cell) {
        int rows = (ALL.size() + COLS - 1) / COLS;
        BufferedImage im = new BufferedImage(COLS * cell, rows * cell, BufferedImage.TYPE_INT_ARGB);
        int i = 0;
        for (Runnable r : ALL.values()) {
            // drawn four times bigger and made smaller in one step: the cleanest edges in the small sizes
            int big = cell * 4;
            BufferedImage one = new BufferedImage(big, big, BufferedImage.TYPE_INT_ARGB);
            g = one.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.scale(big / 68.0, big / 68.0);   // 2 points of air on every side
            g.translate(2, 2);
            r.run();
            g.dispose();
            int ox = (i % COLS) * cell, oy = (i / COLS) * cell;
            for (int y = 0; y < cell; y++) for (int x = 0; x < cell; x++) {
                double al = 0, rr = 0, gg = 0, bb = 0;
                for (int yy = 0; yy < 4; yy++) for (int xx = 0; xx < 4; xx++) {
                    int q = one.getRGB(x * 4 + xx, y * 4 + yy), qa = q >>> 24;
                    al += qa; rr += qa * ((q >> 16) & 255); gg += qa * ((q >> 8) & 255); bb += qa * (q & 255);
                }
                if (al > 0) im.setRGB(ox + x, oy + y, ((int) Math.round(al / 16) << 24) | ((int) Math.round(rr / al) << 16) | ((int) Math.round(gg / al) << 8) | (int) Math.round(bb / al));
            }
            i++;
        }
        return im;
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        define();
        symbols();
        Path dir = Path.of(args[0], "assets/xletxzx/textures/emoji");
        Files.createDirectories(dir);
        BufferedImage big = sheet(128);
        ImageIO.write(big, "png", dir.resolve("emoji_128.png").toFile());
        StringBuilder b = new StringBuilder("package de.xletxzx.visuals;\n\n/** Made by tools/EmojiSheet.java: the emojis in the order of the sheets. */\nfinal class EmojiNames {\n    private EmojiNames() {}\n    static final int COLS = " + COLS + ";\n    static final String[] ALL = {");
        int n = 0;
        for (String k : ALL.keySet()) b.append(n == 0 ? "" : ", ").append(n++ % 12 == 0 ? "\n        " : "").append('"').append(k).append('"');
        Files.writeString(Path.of(args[1], "de/xletxzx/visuals/EmojiNames.java"), b.append("\n    };\n}\n").toString());

        // preview with names: big, and in the real sizes of GUI scale 1 - 3
        List<String> names = new ArrayList<>(ALL.keySet());
        int rows = (names.size() + COLS - 1) / COLS, cw = 150, chh = 76;
        BufferedImage pv = new BufferedImage(COLS * cw, rows * chh, BufferedImage.TYPE_INT_RGB);
        Graphics2D q = pv.createGraphics();
        q.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        q.setColor(new Color(0x12141D)); q.fillRect(0, 0, pv.getWidth(), pv.getHeight());
        for (int i = 0; i < names.size(); i++) {
            int x = (i % COLS) * cw, y = (i / COLS) * chh, u = i % COLS, v = i / COLS;
            int[] one = big.getRGB(u * 128, v * 128, 128, 128, null, 0, 128);
            int xx = x + 4;
            for (int k : new int[]{48, 36, 27, 18}) {
                BufferedImage im = new BufferedImage(k, k, BufferedImage.TYPE_INT_ARGB);
                im.setRGB(0, 0, k, k, scale(one, 128, k), 0, k);
                q.drawImage(im, xx, y + 4 + (48 - k) / 2, null);
                xx += k + 5;
            }
            q.setColor(new Color(0xB8BED0)); q.setFont(new Font("SansSerif", Font.PLAIN, 12)); q.drawString(names.get(i), x + 8, y + 68);
        }
        ImageIO.write(pv, "png", new File(args[2]));
        System.out.println(names.size() + " emojis");
    }
}
