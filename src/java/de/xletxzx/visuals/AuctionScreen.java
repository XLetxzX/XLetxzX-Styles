package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Extras > Games: the Auction / Giveaway window. Clean see-through look, big timer, big item, player heads,
 * TPA / HERE / Copy, "advertise" in the chat and a gear button with design choices (colour theme, see-through,
 * corners, heads, dark background).
 */
public class AuctionScreen extends Screen {
    /** 0 = Auction, 1 = Giveaway (stays while the game runs) */
    static int tab;
    private boolean design;
    private int listScroll;
    private String toast = ""; private long toastUntil;
    private static long lastAd;

    // theme: main colour (pill, chips, end button, money), highlight (bid, time bar, first place), tint of the window
    private static final int[][] THEMES = {
        {0xFFFF4D6A, 0xFFFFD24A, 0xFF3A0A14},
        {0xFF4D8DFF, 0xFF7FE3FF, 0xFF0A1838},
        {0xFFB04DFF, 0xFFFF9BF0, 0xFF1E0A34},
        {0xFF3DDC84, 0xFFE8FF6A, 0xFF0A2816},
        {0xFFFF8A3D, 0xFFFFE07A, 0xFF34200A},
        {0xFFE8E8F0, 0xFFFFFFFF, 0xFF101114},
        {0, 0, 0},   // mod colour
    };
    private static final String[][] THEME_NAMES = {{"Red", "Rot"}, {"Blue", "Blau"}, {"Purple", "Lila"}, {"Green", "Grün"},
        {"Orange", "Orange"}, {"White", "Weiß"}, {"Mod colour", "Mod-Farbe"}};
    private static final String[] KEYWORDS = {"join", "!join", "gw", "mitmachen", "ich", "+"};
    private static final int[] TIMES = {15, 30, 45, 60, 90, 120, 180, 300, 600};

    private int RED, GOLD, TINT;

    public AuctionScreen() { super(Component.literal("Auction")); }
    public AuctionScreen(int tab) { this(); AuctionScreen.tab = tab; }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { Config.save(); super.onClose(); }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        listScroll = Math.max(0, listScroll - (int) Math.signum(sy));
        return true;
    }

    private static boolean de() {
        try { String c = Minecraft.getInstance().options.languageCode; return c != null && c.startsWith("de"); } catch (Throwable t) { return false; }
    }
    private static String L(String en, String de) { return de() ? de : en; }

    private Config.Auction cfg() { return Config.get().auction; }
    private int r(int base) { return Math.max(0, Math.round(base * cfg().round / 6f)); }

    private void colours() {
        int t = Math.max(0, Math.min(THEMES.length - 1, cfg().theme));
        if (t == THEMES.length - 1) {
            int a = 0xFF000000 | Ui.accent();
            RED = a; GOLD = Ui.mix(a, 0xFFFFFFFF, 0.45f); TINT = Ui.mix(0xFF0B0C12, a, 0.25f);
        } else { RED = THEMES[t][0]; GOLD = THEMES[t][1]; TINT = THEMES[t][2]; }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float dt) {
        Ui.begin(g, this.font, mx, my);
        colours();
        Minecraft mc = Minecraft.getInstance();
        Config.Auction c = cfg();
        if (c.dim) g.fill(0, 0, width, height, 0x66000000);
        int W = Math.min(width - 16, 470), H = Math.min(height - 16, 300);
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        int op = Math.max(15, Math.min(100, c.opacity));
        Ui.rrect(x0, y0, W, H, r(10), Ui.alpha(Ui.mix(0xFF0B0C12, TINT, 0.55f), op * 255 / 100));
        ring(x0, y0, W, H, r(10), 0x30FFFFFF);

        // a click with the design box open goes only to the box
        boolean click = Ui.pressed;
        if (design) Ui.pressed = false;

        String me = mc.player == null ? "You" : mc.player.getGameProfile().name();
        boolean ga = tab == 1, gm = tab == 2;
        Auction.State st = gm ? ChatGames.state : ga ? Giveaway.state : Auction.state;
        long left = gm ? ChatGames.left() : ga ? Giveaway.left() : Auction.left();
        long dur = gm ? ChatGames.durationMs : ga ? Giveaway.durationMs : Math.max(Auction.durationMs, Auction.endAt - Auction.startedAt);
        long now = System.currentTimeMillis();

        // ---------------- top row: earnings / players, title, tabs
        String bl = gm ? L("PLAYING", "SPIELEN MIT") : ga ? L("PLAYERS", "TEILNEHMER") : L("EARNINGS", "EINNAHMEN");
        String bv = gm ? String.valueOf(ChatGames.ROUND.size()) : ga ? String.valueOf(Giveaway.PLAYERS.size()) : Auction.money(Auction.earnings());
        int ew = Math.max(84, Math.max(Ui.w(bl), Ui.w(bv)) + 16);
        Ui.rrect(x0 + 8, y0 + 8, ew, 28, r(6), 0x22000000);
        ring(x0 + 8, y0 + 8, ew, 28, r(6), 0x18FFFFFF);
        Ui.text(bl, x0 + 14, y0 + 12, 0xFFC9CBDA);
        Ui.text(bv, x0 + 14, y0 + 24, GOLD);

        String t3 = L("Games", "Spiele");
        int tabW1 = Ui.w(L("Auction", "Auktion")) + 18, tabW2 = Ui.w("Giveaway") + 18, tabW3 = Ui.w(t3) + 18;
        int tx = x0 + W - 8 - tabW3 - 4 - tabW2 - 4 - tabW1;
        if (tabPill(L("Auction", "Auktion"), tx, y0 + 12, tabW1, tab == 0)) { tab = 0; listScroll = 0; }
        if (tabPill("Giveaway", tx + tabW1 + 4, y0 + 12, tabW2, ga)) { tab = 1; listScroll = 0; }
        if (tabPill(t3, tx + tabW1 + 4 + tabW2 + 4, y0 + 12, tabW3, gm)) { tab = 2; listScroll = 0; }

        String title = me + (gm ? "'s " + ChatGames.name(st == Auction.State.OFF ? c.game : ChatGames.game) : ga ? "'s Giveaway" : L("'s Auction", "'s Auktion"));
        int midL = x0 + 8 + ew + 6, midR = tx - 6;
        float ts = Ui.w(title) * 1.5f <= midR - midL ? 1.5f : 1f;
        big(Ui.fit(title, (int) ((midR - midL) / ts)), (midL + midR) / 2, y0 + 16, ts, 0xFFFFFFFF, 1);

        // ---------------- status row
        int sy = y0 + 44;
        String pill = "● " + (st == Auction.State.RUNNING ? L("RUNNING", "LÄUFT") : st == Auction.State.ENDED ? L("ENDED", "VORBEI") : L("READY", "BEREIT"));
        int pc = st == Auction.State.RUNNING ? RED : st == Auction.State.ENDED ? 0xFF3DDC84 : 0xFF9A9CB8;
        int pw = Ui.w(pill) + 14;
        Ui.rrect(sx(x0), sy, pw, 14, 7, Ui.alpha(pc, 26));
        ring(sx(x0), sy, pw, 14, 7, Ui.alpha(pc, 200));
        Ui.text(pill, sx(x0) + 7, sy + 3, pc);

        String time = String.format("%02d:%02d", left / 60000, (left / 1000) % 60);
        int timeW = Ui.w(time) * 2;
        big(time, x0 + W - 10, sy - 1, 2f, left > 0 && left < 10_000 ? RED : 0xFFFFFFFF, 2);

        String info, join;
        if (gm) {
            info = st == Auction.State.ENDED ? (ChatGames.winner == null ? L("Nobody won", "Keiner hat gewonnen") : L("Winner: ", "Gewinner: ") + ChatGames.winner)
                : st == Auction.State.RUNNING ? ChatGames.how(ChatGames.game) : L("Pick a game and start", "Wähle ein Spiel und starte");
            join = st == Auction.State.RUNNING && ChatGames.game != 0 && ChatGames.game != 4 ? ChatGames.question : "";
        } else if (ga) {
            info = st == Auction.State.ENDED ? (Giveaway.winner == null ? L("Nobody joined", "Keiner hat mitgemacht") : L("Winner: ", "Gewinner: ") + Giveaway.winner)
                : st == Auction.State.RUNNING ? Giveaway.PLAYERS.size() + L(" joined", " machen mit") : L("Hold the prize in your hand and start", "Halte den Preis in der Hand und starte");
            join = st == Auction.State.RUNNING ? L("Join: write \"", "Mach mit: schreib \"") + Giveaway.keyword() + L("\" in the chat", "\" in den Chat") : "";
        } else {
            String lead = Auction.leader();
            info = lead == null ? (st == Auction.State.RUNNING ? L("No bid yet", "Noch kein Gebot") : st == Auction.State.ENDED ? L("No winner", "Kein Gewinner") : L("Hold the item in your hand and start", "Halte das Item in der Hand und starte"))
                : (st == Auction.State.ENDED ? L("Winner: ", "Gewinner: ") : L("Highest bid: ", "Höchstgebot: ")) + lead + L(" with ", " mit ") + Auction.money(Auction.highest());
            join = st == Auction.State.RUNNING ? L("Join: /pay ", "Mach mit: /pay ") + me : "";
        }
        int ix = sx(x0) + pw + 8, iw = W - (ix - x0) - timeW - 18;
        String fi = Ui.fit(info, iw);
        Ui.text(fi, ix, sy + 3, GOLD);
        int used = Ui.w(fi);
        if (!join.isEmpty() && used + Ui.w("  ·  " + join) < iw) Ui.text("  ·  " + join, ix + used, sy + 3, 0xFFB7B9CC);

        int by = sy + 20, bw = W - 16;
        Ui.rrect(x0 + 8, by, bw, 3, 1, 0x26FFFFFF);
        float f = st == Auction.State.RUNNING && dur > 0 ? Math.min(1f, left / (float) dur) : 0f;
        if (f > 0) Ui.rrect(x0 + 8, by, Math.max(2, Math.round(bw * f)), 3, 1, GOLD);

        // ---------------- left: item card
        int cy = by + 10, lw = Math.min(176, W * 37 / 100), lh = (y0 + H - 30) - cy;
        int ih = lh * 55 / 100;
        box(x0 + 8, cy, lw, ih);
        if (gm) gameCard(x0 + 8, cy, lw, ih, st);
        else {
        ItemStack item = ga ? Giveaway.item : Auction.item;
        if (st == Auction.State.OFF && mc.player != null) item = mc.player.getMainHandItem();
        int fs = Math.min(44, Math.max(28, ih - 64));
        int fx = x0 + 8 + lw / 2 - fs / 2, fy = cy + 8;
        Ui.rrect(fx, fy, fs, fs, r(4), 0x55000000);
        ring(fx, fy, fs, fs, r(4), 0xFFE8E8F0);
        ring(fx + 1, fy + 1, fs - 2, fs - 2, r(3), 0x88E8E8F0);
        if (item != null && !item.isEmpty()) {
            float is = (fs - 8) / 16f;
            g.pose().pushMatrix();
            g.pose().translate(fx + 4, fy + 4);
            g.pose().scale(is, is);
            g.renderItem(item, 0, 0);
            g.renderItemDecorations(this.font, item, 0, 0);
            g.pose().popMatrix();
        }
        int cxm = x0 + 8 + lw / 2, ny = fy + fs + 6;
        String iname = item == null || item.isEmpty() ? L("Hold an item in your hand", "Halte ein Item in der Hand") : item.getHoverName().getString();
        Ui.textC(Ui.fit(iname, lw - 10), cxm, ny, 0xFFFFFFFF);
        String sub = ga ? (st == Auction.State.RUNNING ? L("Write \"", "Schreib \"") + Giveaway.keyword() + L("\" to join", "\" zum Mitmachen") : L("Prize of the giveaway", "Preis vom Giveaway"))
            : L("Next bid from ", "Nächstes Gebot ab ") + Auction.money(st == Auction.State.OFF ? c.start : Auction.nextMin());
        Ui.textC(Ui.fit(sub, lw - 10), cxm, ny + 11, 0xFFB7B9CC);
        List<String> chips = new ArrayList<>();
        if (ga) {
            chips.add(L("Keyword: ", "Wort: ") + Giveaway.keyword());
            chips.add(Ui.w("x") > 0 ? auSecs(st == Auction.State.OFF ? c.gaSeconds : (int) (Giveaway.durationMs / 1000)) : "");
        } else {
            if (st == Auction.State.OFF ? c.stack : Auction.stack) chips.add(L("Stacking", "Stacken"));
            int sn = st == Auction.State.OFF ? c.snipe : Auction.snipe;
            if (sn > 0) chips.add("Anti-Snipe +" + sn + " s");
        }
        int chw = -4; for (String s : chips) chw += Ui.w(s) + 12 + 4;
        int chx = cxm - chw / 2, chy = Math.min(cy + ih - 18, ny + 26);
        for (String s : chips) {
            int w = Ui.w(s) + 12;
            Ui.rrect(chx, chy, w, 13, 6, Ui.alpha(RED, 22));
            ring(chx, chy, w, 13, 6, Ui.alpha(RED, 150));
            Ui.text(s, chx + 6, chy + 3, 0xFFE8E8F0);
            chx += w + 4;
        }
        }

        // ---------------- left: leader / winner card
        int ly = cy + ih + 6, lh2 = lh - ih - 6;
        box(x0 + 8, ly, lw, lh2);
        String who = gm ? ChatGames.winner : ga ? Giveaway.winner : Auction.leader();
        Ui.text(ga || gm ? L("WINNER", "GEWINNER") : st == Auction.State.ENDED ? L("WINNER", "GEWINNER") : L("LEADING", "FÜHRT"), x0 + 16 + (c.heads ? 26 : 0), ly + 7, 0xFF9A9CB8);
        if (who != null) {
            int hx = x0 + 16;
            if (c.heads) head(who, hx, ly + 8, 22);
            int nx = hx + (c.heads ? 26 : 0);
            Ui.text(Ui.fit(who, lw - 20 - (c.heads ? 26 : 0)), nx, ly + 18, 0xFFFFFFFF);
            if (gm) Ui.text(ChatGames.SCORES.getOrDefault(who, 0) + L(" wins", " Siege") + (ChatGames.game == 4 && ChatGames.ROUND.containsKey(who) ? "  ·  " + ChatGames.ROUND.get(who) : ""), nx, ly + 29, RED);
            else if (!ga) Ui.text(Auction.money(Auction.highest()), nx, ly + 29, RED);
            int bty = Math.max(ly + 42, ly + lh2 - 20);
            if (bty + 14 <= ly + lh2) {
                int bx = hx;
                if (flat("TPA", bx, bty, Ui.w("TPA") + 14, 14)) cmd(mc, "tpa " + who);
                bx += Ui.w("TPA") + 18;
                if (flat("HERE", bx, bty, Ui.w("HERE") + 14, 14)) cmd(mc, "tpahere " + who);
                bx += Ui.w("HERE") + 18;
                String cp = L("Copy", "Kopieren");
                if (flat(cp, bx, bty, Ui.w(cp) + 14, 14)) {
                    try { mc.keyboardHandler.setClipboard(who); flash(L("Copied ", "Kopiert: ") + who); } catch (Throwable ignored) {}
                }
            }
        } else Ui.text((ga || gm) && st == Auction.State.RUNNING ? gm ? L("Nobody yet", "Noch keiner") : L("Drawn at the end", "Wird am Ende gezogen") : L("Nobody yet", "Noch keiner"), x0 + 16, ly + 19, 0xFF9A9CB8);

        // ---------------- right: list
        int rx = x0 + 8 + lw + 8, rw = W - (rx - x0) - 8;
        box(rx, cy, rw, lh);
        List<String[]> rows = new ArrayList<>();   // name, right text
        String first;
        if (gm) {
            boolean round = st == Auction.State.RUNNING && !ChatGames.ROUND.isEmpty();
            if (round) {
                List<Map.Entry<String, Integer>> l = new ArrayList<>(ChatGames.ROUND.entrySet());
                if (ChatGames.game == 4) l.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
                int ans = 0; try { ans = Integer.parseInt(ChatGames.answer); } catch (Exception ignored) {}
                for (Map.Entry<String, Integer> e : l) {
                    String v = ChatGames.game == 4 ? String.valueOf(e.getValue())
                        : ChatGames.game == 0 || ChatGames.game == 3 ? e.getValue() + (ChatGames.game == 0 ? (e.getValue() > ans ? L(" too high", " zu hoch") : L(" too low", " zu niedrig")) : L(" wrong", " falsch"))
                        : L("wrong", "falsch");
                    rows.add(new String[]{e.getKey(), v});
                }
                first = ChatGames.game == 4 && !l.isEmpty() ? l.get(0).getKey() : null;
            } else {
                List<Map.Entry<String, Integer>> l = new ArrayList<>(ChatGames.SCORES.entrySet());
                l.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
                for (Map.Entry<String, Integer> e : l) rows.add(new String[]{e.getKey(), e.getValue() + (e.getValue() == 1 ? L(" win", " Sieg") : L(" wins", " Siege"))});
                first = l.isEmpty() ? null : l.get(0).getKey();
            }
            Ui.text(round ? L("THIS ROUND", "DIESE RUNDE") : L("LEADERBOARD", "RANGLISTE"), rx + 8, cy + 7, 0xFF9A9CB8);
            int n = rows.size();
            Ui.textR(n + L(" players", " Spieler"), rx + rw - 8, cy + 7, 0xFF9A9CB8);
        } else if (ga) {
            for (String n : Giveaway.PLAYERS) rows.add(new String[]{n, ""});
            first = Giveaway.winner;
            Ui.text(L("PLAYERS", "TEILNEHMER"), rx + 8, cy + 7, 0xFF9A9CB8);
            int n = rows.size();
            Ui.textR(n + (n == 1 ? L(" player", " Spieler") : L(" players", " Spieler")), rx + rw - 8, cy + 7, 0xFF9A9CB8);
        } else {
            List<Map.Entry<String, Long>> bids = new ArrayList<>(Auction.bids().entrySet());
            bids.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
            for (Map.Entry<String, Long> e : bids) rows.add(new String[]{e.getKey(), Auction.money(e.getValue()), e.getValue() < Auction.start ? "low" : ""});
            first = Auction.leader();
            Ui.text(L("PAYMENTS", "ZAHLUNGEN"), rx + 8, cy + 7, 0xFF9A9CB8);
            int n = Auction.PAYMENTS.size();
            Ui.textR(n + (n == 1 ? L(" payment", " Zahlung") : L(" payments", " Zahlungen")), rx + rw - 8, cy + 7, 0xFF9A9CB8);
        }
        int rowH = 20, top = cy + 21, vis = Math.max(1, (lh - 25) / rowH);
        listScroll = Math.max(0, Math.min(listScroll, Math.max(0, rows.size() - vis)));
        boolean flashNew = now - (gm ? ChatGames.lastHit : ga ? Giveaway.lastJoin : Auction.lastPay) < 600;
        for (int i = listScroll; i < rows.size() && i < listScroll + vis; i++) {
            String[] e = rows.get(i);
            int ry = top + (i - listScroll) * rowH;
            boolean isFirst = e[0].equals(first);
            boolean low = e.length > 2 && "low".equals(e[2]);
            Ui.rrect(rx + 6, ry, rw - 12, rowH - 3, r(5), isFirst ? Ui.alpha(GOLD, flashNew ? 70 : 38) : 0x0EFFFFFF);
            if (isFirst) ring(rx + 6, ry, rw - 12, rowH - 3, r(5), Ui.alpha(GOLD, 70));
            int bx = rx + 10;
            Ui.rrect(bx, ry + 3, 13, 11, 3, isFirst ? GOLD : 0x30FFFFFF);
            Ui.textC(String.valueOf(i + 1), bx + 7, ry + 5, isFirst ? 0xFF1A1A1A : 0xFFFFFFFF);
            int tx2 = bx + 18;
            if (c.heads) { head(e[0], tx2, ry + 3, 11); tx2 += 15; }
            String label = (isFirst && !gm ? (ga ? L("Winner: ", "Gewinner: ") : st == Auction.State.ENDED ? L("Winner: ", "Gewinner: ") : L("Highest bidder: ", "Höchstbietender: ")) : "")
                + e[0] + (low ? L("  (below start price)", "  (unter Startpreis)") : "");
            Ui.text(Ui.fit(label, rx + rw - 14 - tx2 - Ui.w(e[1]) - 8), tx2, ry + 5, isFirst ? GOLD : low ? 0xFF9A9CB8 : 0xFFFFFFFF);
            if (!e[1].isEmpty()) Ui.textR(e[1], rx + rw - 14, ry + 5, isFirst ? RED : 0xFFE8E8F0);
        }
        if (rows.isEmpty()) {
            String em = gm ? (st == Auction.State.RUNNING ? L("Waiting for answers in the chat ...", "Warte auf Antworten im Chat ...") : L("No winners yet", "Noch keine Gewinner"))
                : st == Auction.State.RUNNING ? (ga ? L("Waiting for \"", "Warte auf \"") + Giveaway.keyword() + L("\" in the chat ...", "\" im Chat ...")
                : L("Waiting for the first /pay ...", "Warte auf das erste /pay ...")) : ga ? L("Nobody yet", "Noch keiner") : L("No payments", "Keine Zahlungen");
            Ui.textC(em, rx + rw / 2, cy + lh / 2, 0xFF9A9CB8);
        }

        // ---------------- bottom row
        int fy2 = y0 + H - 23;
        int bx = x0 + 8;
        if (st == Auction.State.RUNNING) {
            String l = ga ? L("Draw now", "Jetzt ziehen") : L("End", "Beenden");
            int w = Ui.w(l) + 26;
            if (redPill(l, bx, fy2, w, 16)) { if (gm) ChatGames.end(); else if (ga) Giveaway.end(); else Auction.end(); }
            bx += w + 6;
        } else {
            if (st == Auction.State.ENDED && ga) {
                String l = L("Draw again", "Neu ziehen");
                int w = Ui.w(l) + 26;
                if (redPill(l, bx, fy2, w, 16)) { Giveaway.draw(); flash(Giveaway.winner == null ? L("Nobody joined", "Keiner hat mitgemacht") : L("Winner: ", "Gewinner: ") + Giveaway.winner); }
                bx += w + 6;
            }
            String l = gm ? (st == Auction.State.ENDED ? L("Next round", "Nächste Runde") : L("Start", "Starten"))
                : st == Auction.State.ENDED ? L("New", "Neu starten") : L("Start", "Starten");
            int w = Ui.w(l) + 26;
            boolean red = !(st == Auction.State.ENDED && ga);
            if (red ? redPill(l, bx, fy2, w, 16) : outlinePill(l, bx, fy2, w, 16)) {
                if (gm) { ChatGames.begin(c.game); lastAd = System.currentTimeMillis(); }
                else if (!(ga ? Giveaway.begin(mc) : Auction.begin(mc))) flash(L("Hold the item in your hand", "Halte das Item in der Hand"));
            }
            bx += w + 6;
        }
        String ad = L("Advertise", "Werbung machen");
        int adw = Ui.w(ad) + 24;
        if (outlinePill(ad, bx, fy2, adw, 16)) advertise(mc, me);
        bx += adw + 6;
        if (gear(bx + 8, fy2 + 8, design)) { design = !design; click = false; }
        String cl = L("Close", "Schließen");
        int clw = Ui.w(cl) + 24;
        if (outlinePill(cl, x0 + W - 8 - clw, fy2, clw, 16)) onClose();

        if (now < toastUntil) Ui.toastBox(toast, x0 + W / 2, fy2 - 20, 6, 0xFFFFD27A);

        // ---------------- design box (gear)
        if (design) {
            Ui.pressed = click;
            int dw = 190, dh = ga ? 222 : gm ? 220 : 182;
            int dx = Math.min(x0 + W - dw - 8, bx - 40), dy = fy2 - dh - 6;
            Ui.rrect(dx, dy, dw, dh, r(8), Ui.alpha(Ui.mix(0xFF0B0C12, TINT, 0.4f), 245));
            ring(dx, dy, dw, dh, r(8), 0x40FFFFFF);
            boolean inside = Ui.hover(dx, dy, dw, dh);
            int px = dx + 10, pw2 = dw - 20, yy = dy + 9;
            Ui.text("Design", px, yy, 0xFFFFFFFF);
            int ti = Math.max(0, Math.min(THEMES.length - 1, c.theme));
            Ui.textR(THEME_NAMES[ti][de() ? 1 : 0], px + pw2, yy, GOLD);
            yy += 14;
            int sw = (pw2 - (THEMES.length - 1) * 4) / THEMES.length;
            for (int i = 0; i < THEMES.length; i++) {
                int sx2 = px + i * (sw + 4);
                int col = i == THEMES.length - 1 ? 0xFF000000 | Ui.accent() : THEMES[i][0];
                int col2 = i == THEMES.length - 1 ? Ui.mix(col, 0xFFFFFFFF, 0.45f) : THEMES[i][1];
                Ui.rrect(sx2, yy, sw, 14, 7, col);
                Ui.rrect(sx2 + sw / 2, yy + 4, sw / 2 - 3, 6, 3, col2);
                if (i == ti) ring(sx2 - 1, yy - 1, sw + 2, 16, 8, 0xFFFFFFFF);
                if (Ui.hover(sx2, yy, sw, 14) && Ui.pressed) { Ui.pressed = false; c.theme = i; }
            }
            yy += 22;
            c.opacity = Ui.slider("au_op", L("See-through", "Durchsichtig"), (100 - c.opacity) + " %", px, yy, pw2, 100 - c.opacity, 0, 85) * -1 + 100;
            yy += 26;
            c.round = Ui.slider("au_rd", L("Round corners", "Runde Ecken"), String.valueOf(c.round), px, yy, pw2, c.round, 0, 12);
            yy += 28;
            yy = toggleRow(L("Player heads", "Spielerköpfe"), px, yy, pw2, c.heads, v -> c.heads = v);
            yy = toggleRow(L("Darker background", "Hintergrund abdunkeln"), px, yy, pw2, c.dim, v -> c.dim = v);
            yy = toggleRow(L("Show on screen", "Oben im Spiel anzeigen"), px, yy, pw2, c.hud, v -> c.hud = v);
            if (ga) {
                yy += 2;
                if (flat(L("Keyword: ", "Wort: ") + Giveaway.keyword(), px, yy, pw2, 16)) {
                    int k = 0; for (int i = 0; i < KEYWORDS.length; i++) if (KEYWORDS[i].equalsIgnoreCase(Giveaway.keyword())) k = i;
                    c.keyword = KEYWORDS[(k + 1) % KEYWORDS.length];
                }
                yy += 20;
                if (flat(L("Time: ", "Zeit: ") + auSecs(c.gaSeconds), px, yy, pw2, 16)) {
                    int k = 0; for (int i = 0; i < TIMES.length; i++) if (TIMES[i] == c.gaSeconds) k = i;
                    c.gaSeconds = TIMES[(k + 1) % TIMES.length];
                }
            }
            if (gm) {
                yy = toggleRow(L("Say the winner in the chat", "Gewinner im Chat ansagen"), px, yy, pw2, c.announce, v -> c.announce = v);
                yy += 2;
                if (flat(L("Time per round: ", "Zeit pro Runde: ") + auSecs(c.gameSeconds), px, yy, pw2, 16)) {
                    int k = 0; for (int i = 0; i < TIMES.length; i++) if (TIMES[i] == c.gameSeconds) k = i;
                    c.gameSeconds = TIMES[(k + 1) % TIMES.length];
                }
            }
            if (Ui.pressed && !inside) { design = false; Ui.pressed = false; }
        }
        super.render(g, mx, my, dt);
    }

    private interface Set { void set(boolean v); }

    /** Games tab, left card: pick a game (2 x 3 buttons) and the task of the round in big letters. */
    private void gameCard(int x, int y, int w, int h, Auction.State st) {
        Config.Auction c = cfg();
        boolean run = st == Auction.State.RUNNING;
        int sel = run ? ChatGames.game : c.game;
        int bw = (w - 20) / 2, bh = 14;
        for (int i = 0; i < ChatGames.NAMES.length; i++) {
            int bx = x + 8 + (i % 2) * (bw + 4), by = y + 8 + (i / 2) * (bh + 4);
            boolean on = i == sel, hv = !run && Ui.hover(bx, by, bw, bh);
            Ui.rrect(bx, by, bw, bh, r(4), on ? Ui.alpha(RED, 90) : hv ? 0x40FFFFFF : 0x22FFFFFF);
            if (on) ring(bx, by, bw, bh, r(4), Ui.alpha(RED, 220));
            Ui.textC(Ui.fit(ChatGames.name(i), bw - 6), bx + bw / 2, by + 3, on ? 0xFFFFFFFF : run ? 0xFF8A8CA0 : 0xFFE8E8F0);
            if (hv && Ui.pressed) { Ui.pressed = false; c.game = i; }
        }
        int ty = y + 8 + 3 * (bh + 4) + 4;
        int cx = x + w / 2;
        String big = run ? (ChatGames.game == 0 ? "? / 100" : ChatGames.game == 4 ? "🎲" : ChatGames.question)
            : st == Auction.State.ENDED ? (ChatGames.answer.isEmpty() ? "-" : ChatGames.answer) : "";
        if (big.equals("🎲")) big = L("roll", "würfeln");
        if (!big.isEmpty() && ty + 18 < y + h) {
            float s = Ui.w(big) * 2f <= w - 12 ? 2f : 1f;
            big(Ui.fit(big, (int) ((w - 12) / s)), cx, ty + 4, s, GOLD, 1);
            ty += 22;
        }
        if (ty + 10 < y + h) Ui.textC(Ui.fit(ChatGames.how(sel), w - 10), cx, ty, 0xFFB7B9CC);
    }

    private int toggleRow(String label, int x, int y, int w, boolean on, Set s) {
        Ui.text(label, x, y + 2, 0xFFE8E8F0);
        if (Ui.toggle(x + w - 24, y, on)) s.set(!on);
        return y + 17;
    }

    private static int sx(int x0) { return x0 + 8; }

    private static String auSecs(int s) { return s < 60 ? s + " s" : s % 60 == 0 ? (s / 60) + " min" : (s / 60) + " min " + (s % 60) + " s"; }

    private void flash(String s) { toast = s; toastUntil = System.currentTimeMillis() + 1800; }

    private void cmd(Minecraft mc, String c) {
        try { if (mc.getConnection() != null) { mc.getConnection().sendCommand(c); flash("/" + c); } } catch (Throwable ignored) {}
    }

    /** One chat message about the auction / giveaway (not more than one every 4 seconds). */
    private void advertise(Minecraft mc, String me) {
        long now = System.currentTimeMillis();
        if (now - lastAd < 4000) { flash(L("Wait a moment", "Warte kurz")); return; }
        boolean ga = tab == 1;
        Auction.State st = tab == 2 ? ChatGames.state : ga ? Giveaway.state : Auction.state;
        if (st == Auction.State.OFF) { flash(L("Start first", "Erst starten")); return; }
        if (tab == 2) { ChatGames.say(ChatGames.announce()); lastAd = now; flash(L("Sent in the chat", "Im Chat gesendet")); return; }
        ItemStack it = ga ? Giveaway.item : Auction.item;
        String item = it.isEmpty() ? "?" : it.getHoverName().getString() + (it.getCount() > 1 ? " x" + it.getCount() : "");
        long left = ga ? Giveaway.left() : Auction.left();
        String time = (left / 60000) + ":" + String.format("%02d", (left / 1000) % 60);
        String msg;
        if (ga) {
            msg = st == Auction.State.RUNNING
                ? L("[Giveaway] " + item + " | Write \"" + Giveaway.keyword() + "\" in the chat to join | " + time + " left",
                    "[Giveaway] " + item + " | Schreib \"" + Giveaway.keyword() + "\" in den Chat zum Mitmachen | noch " + time)
                : Giveaway.winner == null ? L("[Giveaway] " + item + " - nobody joined", "[Giveaway] " + item + " - keiner hat mitgemacht")
                : L("[Giveaway] " + Giveaway.winner + " won " + item + "! GG", "[Giveaway] " + Giveaway.winner + " hat " + item + " gewonnen! GG");
        } else {
            String lead = Auction.leader();
            if (st == Auction.State.RUNNING)
                msg = L("[Auction] " + item + " | " + (lead == null ? "Start price " + Auction.money(Auction.start) : "Highest bid " + Auction.money(Auction.highest()) + " (" + lead + ")")
                        + " | Bid: /pay " + me + " from " + Auction.money(Auction.nextMin()) + " | " + time + " left",
                    "[Auktion] " + item + " | " + (lead == null ? "Startpreis " + Auction.money(Auction.start) : "Höchstgebot " + Auction.money(Auction.highest()) + " (" + lead + ")")
                        + " | Bieten: /pay " + me + " ab " + Auction.money(Auction.nextMin()) + " | noch " + time);
            else msg = lead == null ? L("[Auction] " + item + " - no winner", "[Auktion] " + item + " - kein Gewinner")
                : L("[Auction] " + lead + " won " + item + " for " + Auction.money(Auction.highest()) + "! GG",
                    "[Auktion] " + lead + " hat " + item + " für " + Auction.money(Auction.highest()) + " gewonnen! GG");
        }
        if (msg.length() > 250) msg = msg.substring(0, 250);
        try {
            if (mc.getConnection() != null) { mc.getConnection().sendChat(msg); lastAd = now; flash(L("Sent in the chat", "Im Chat gesendet")); }
        } catch (Throwable ignored) {}
    }

    // ---------------------------------------------------------------- drawing
    /** Text in a bigger size. align 0 = left, 1 = middle, 2 = right. */
    private static void big(String s, int x, int y, float scale, int col, int align) {
        float w = Ui.w(s) * scale;
        float ax = align == 1 ? x - w / 2 : align == 2 ? x - w : x;
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(ax, y - (scale - 1) * 4);
        Ui.g.pose().scale(scale, scale);
        Ui.text(s, 0, 0, col);
        Ui.g.pose().popMatrix();
    }

    /** Thin rounded outline (1 px). */
    static void ring(int x, int y, int w, int h, int r, int col) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r <= 1) { Ui.border(x, y, w, h, col); return; }
        Ui.fill(x + r, y, w - 2 * r, 1, col);
        Ui.fill(x + r, y + h - 1, w - 2 * r, 1, col);
        Ui.fill(x, y + r, 1, h - 2 * r, col);
        Ui.fill(x + w - 1, y + r, 1, h - 2 * r, col);
        int prev = r;
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int dx = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            int end = Math.max(dx + 1, prev), len = end - dx;
            Ui.fill(x + dx, y + i, len, 1, col);
            Ui.fill(x + w - end, y + i, len, 1, col);
            Ui.fill(x + dx, y + h - 1 - i, len, 1, col);
            Ui.fill(x + w - end, y + h - 1 - i, len, 1, col);
            prev = dx;
        }
    }

    private void box(int x, int y, int w, int h) {
        Ui.rrect(x, y, w, h, r(8), 0x14FFFFFF);
        ring(x, y, w, h, r(8), 0x22FFFFFF);
    }

    private boolean tabPill(String label, int x, int y, int w, boolean sel) {
        boolean hv = Ui.hover(x, y, w, 16);
        Ui.rrect(x, y, w, 16, 8, sel ? 0xFFFFFFFF : hv ? 0x40FFFFFF : 0x26FFFFFF);
        Ui.textC(label, x + w / 2, y + 4, sel ? 0xFF101218 : 0xFFE8E8F0);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    /** Grey flat button (TPA / HERE / Copy). */
    private boolean flat(String label, int x, int y, int w, int h) {
        boolean hv = Ui.hover(x, y, w, h);
        Ui.rrect(x, y, w, h, r(4), hv ? 0x50FFFFFF : 0x2EFFFFFF);
        Ui.textC(label, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    private boolean redPill(String label, int x, int y, int w, int h) {
        boolean hv = Ui.hover(x, y, w, h);
        Ui.rrect(x, y, w, h, h / 2, hv ? Ui.mix(RED, 0xFFFFFFFF, 0.18f) : RED);
        int lum = (((RED >> 16) & 255) * 3 + ((RED >> 8) & 255) * 6 + (RED & 255)) / 10;
        Ui.textC(label, x + w / 2, y + (h - 8) / 2, lum > 170 ? 0xFF101218 : 0xFFFFFFFF);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    private boolean outlinePill(String label, int x, int y, int w, int h) {
        boolean hv = Ui.hover(x, y, w, h);
        Ui.rrect(x, y, w, h, h / 2, hv ? 0x30FFFFFF : 0x18FFFFFF);
        ring(x, y, w, h, h / 2, hv ? 0x90FFFFFF : 0x55FFFFFF);
        Ui.textC(label, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    /** Round gear button, cx / cy = middle. */
    private boolean gear(int cx, int cy, boolean open) {
        boolean hv = Ui.hover(cx - 9, cy - 9, 18, 18);
        Ui.rrect(cx - 9, cy - 9, 18, 18, 9, open ? Ui.alpha(RED, 120) : hv ? 0x30FFFFFF : 0x18FFFFFF);
        ring(cx - 9, cy - 9, 18, 18, 9, hv || open ? 0x90FFFFFF : 0x55FFFFFF);
        int col = 0xFFE8E8F0;
        Ui.rrect(cx - 4, cy - 4, 8, 8, 4, col);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            int tx = cx + (int) Math.round(Math.cos(a) * 5) - 1, ty = cy + (int) Math.round(Math.sin(a) * 5) - 1;
            Ui.fill(tx, ty, 2, 2, col);
        }
        Ui.rrect(cx - 2, cy - 2, 4, 4, 2, open ? Ui.mix(RED, 0xFF000000, 0.3f) : 0xFF2A2C36);
        if (hv && Ui.pressed) { Ui.pressed = false; return true; }
        return false;
    }

    /** Face of a player (skin of the tab list, else a plain head). */
    static void head(String name, int x, int y, int s) {
        net.minecraft.resources.Identifier tex = null;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getConnection() != null) {
                net.minecraft.client.multiplayer.PlayerInfo p = mc.getConnection().getPlayerInfo(name);
                if (p == null && name.startsWith(".")) p = mc.getConnection().getPlayerInfo(name.substring(1));
                if (p != null) tex = de.xletxzx.visuals.V.skinTexture(p.getSkin());
            }
        } catch (Throwable ignored) {}
        if (tex == null) {
            Ui.fill(x, y, s, s, 0xFFB98A6A);
            Ui.fill(x, y, s, Math.max(1, s / 4), 0xFF3B2414);
            int e = Math.max(1, s / 8);
            Ui.fill(x + e, y + s / 2, e * 2, e, 0xFFFFFFFF);
            Ui.fill(x + s - 3 * e, y + s / 2, e * 2, e, 0xFFFFFFFF);
            Ui.fill(x + 2 * e, y + s / 2, e, e, 0xFF4A3A8A);
            Ui.fill(x + s - 3 * e, y + s / 2, e, e, 0xFF4A3A8A);
            return;
        }
        Ui.g.pose().pushMatrix();
        Ui.g.pose().translate(x, y);
        Ui.g.pose().scale(s / 8f, s / 8f);
        Ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, tex, 0, 0, 8, 8, 8, 8, 64, 64);
        Ui.g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, tex, 0, 0, 40, 8, 8, 8, 64, 64);
        Ui.g.pose().popMatrix();
    }

    /** Small line at the top while an auction / giveaway runs and the window is closed. */
    public static void hud(GuiGraphics g) {
        if (!Config.get().auction.hud) return;
        Minecraft mc = Minecraft.getInstance();
        if (V.screen(mc) instanceof AuctionScreen || V.hideGui(mc)) return;
        int y = 4;
        if (Auction.state == Auction.State.RUNNING) {
            long left = Auction.left();
            String lead = Auction.leader();
            String s = L("Auction ", "Auktion ") + String.format("%02d:%02d", left / 60000, (left / 1000) % 60) + "  ·  "
                + (lead == null ? L("no bid yet", "noch kein Gebot") : lead + " " + Auction.money(Auction.highest()));
            line(g, mc, s, y, left / (float) Math.max(1, Auction.durationMs));
            y += 18;
        }
        if (Giveaway.state == Auction.State.RUNNING) {
            long left = Giveaway.left();
            String s = "Giveaway " + String.format("%02d:%02d", left / 60000, (left / 1000) % 60) + "  ·  "
                + Giveaway.PLAYERS.size() + L(" joined", " machen mit");
            line(g, mc, s, y, left / (float) Math.max(1, Giveaway.durationMs));
            y += 18;
        }
        if (ChatGames.state == Auction.State.RUNNING) {
            long left = ChatGames.left();
            String s = ChatGames.name(ChatGames.game) + " " + String.format("%02d:%02d", left / 60000, (left / 1000) % 60)
                + (ChatGames.game == 0 || ChatGames.game == 4 ? "" : "  ·  " + ChatGames.question);
            line(g, mc, s, y, left / (float) Math.max(1, ChatGames.durationMs));
        }
    }

    private static void line(GuiGraphics g, Minecraft mc, String s, int y, float f) {
        int w = mc.font.width(s) + 12, x = (g.guiWidth() - w) / 2;
        g.fill(x, y, x + w, y + 14, 0xAA14161F);
        g.fill(x, y + 13, x + Math.round(w * Math.min(1f, f)), y + 14, 0xFFFFD24A);
        g.drawString(mc.font, s, x + 6, y + 3, 0xFFFFFFFF, false);
    }
}
