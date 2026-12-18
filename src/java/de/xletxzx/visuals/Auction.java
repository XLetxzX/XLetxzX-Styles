package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extras > Games > Auction: you auction the item in your hand, players pay you with /pay and the mod reads the
 * payment messages from the chat. Works on any server: the message is cleaned first (colours, fancy fonts like
 * small caps or wide letters), then the amount ($67,000 / 67k / 1.5m ...) and the paying player are searched.
 */
public final class Auction {
    private Auction() {}

    public static final class Payment {
        public final String name; public final long amount; public final long at;
        Payment(String name, long amount, long at) { this.name = name; this.amount = amount; this.at = at; }
    }

    public enum State { OFF, RUNNING, ENDED }

    public static State state = State.OFF;
    public static ItemStack item = ItemStack.EMPTY;
    public static long start, step, endAt, startedAt, durationMs;
    public static int snipe;
    public static boolean stack;
    public static final List<Payment> PAYMENTS = new ArrayList<>();
    /** last time a payment came in (for the little flash in the window) */
    public static long lastPay;

    /** Starts a new auction with the item in your main hand. Returns false when the hand is empty. */
    public static boolean begin(Minecraft mc) {
        if (mc.player == null) return false;
        ItemStack h = mc.player.getMainHandItem();
        if (h == null || h.isEmpty()) return false;
        Config.Auction c = Config.get().auction;
        item = h.copy();
        start = Math.max(0, c.start);
        step = Math.max(1, c.step);
        snipe = Math.max(0, c.snipe);
        stack = c.stack;
        durationMs = Math.max(10, c.seconds) * 1000L;
        startedAt = System.currentTimeMillis();
        endAt = startedAt + durationMs;
        PAYMENTS.clear();
        lastPay = 0;
        state = State.RUNNING;
        return true;
    }

    public static void end() { if (state == State.RUNNING) { state = State.ENDED; endAt = System.currentTimeMillis(); } }

    public static void reset() { state = State.OFF; PAYMENTS.clear(); item = ItemStack.EMPTY; }

    public static void tick() {
        if (state == State.RUNNING && System.currentTimeMillis() >= endAt) {
            state = State.ENDED;
            Minecraft mc = Minecraft.getInstance();
            ping(mc, true);
        }
    }

    public static long left() { return state == State.RUNNING ? Math.max(0, endAt - System.currentTimeMillis()) : 0; }

    // ---------------------------------------------------------------- who leads
    /** name -> what counts for this player (all payments added up with Stacking, else the biggest one) */
    public static Map<String, Long> bids() {
        Map<String, Long> m = new LinkedHashMap<>();
        for (Payment p : PAYMENTS) {
            Long o = m.get(p.name);
            m.put(p.name, o == null ? p.amount : stack ? o + p.amount : Math.max(o, p.amount));
        }
        return m;
    }

    /** The leading player, or null. Only a bid of at least the start price can lead. */
    public static String leader() {
        String best = null; long b = -1;
        // the first one to reach a height keeps it (a later equal bid does not take over)
        for (Map.Entry<String, Long> e : bids().entrySet())
            if (e.getValue() >= start && e.getValue() > b) { b = e.getValue(); best = e.getKey(); }
        return best;
    }

    public static long highest() { String l = leader(); return l == null ? 0 : bids().get(l); }

    public static long nextMin() { String l = leader(); return l == null ? start : highest() + step; }

    public static long earnings() { long s = 0; for (Payment p : PAYMENTS) s += p.amount; return s; }

    // ---------------------------------------------------------------- chat
    /** Every chat line goes through here. Only while an auction runs. */
    public static void onChat(String raw) {
        if (state != State.RUNNING || raw == null || raw.isEmpty()) return;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            String me = mc.player.getGameProfile().name();
            Found f = parse(raw, onlineNames(mc), me);
            if (f == null) return;
            String before = leader();
            PAYMENTS.add(new Payment(f.name, f.amount, System.currentTimeMillis()));
            lastPay = System.currentTimeMillis();
            String now = leader();
            // anti-snipe: a new leading bid in the last seconds gives everyone a few seconds more
            if (now != null && f.name.equals(now) && snipe > 0 && (before == null || !before.equals(now) || stack))
                endAt = Math.max(endAt, System.currentTimeMillis() + snipe * 1000L);
            ping(mc, false);
        } catch (Throwable ignored) {}
    }

    static void ping(Minecraft mc, boolean done) {
        try {
            mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                done ? net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP : net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, done ? 1f : 1.4f));
        } catch (Throwable ignored) {}
    }

    static List<String> onlineNames(Minecraft mc) {
        List<String> l = new ArrayList<>();
        try {
            if (mc.getConnection() != null)
                for (net.minecraft.client.multiplayer.PlayerInfo p : mc.getConnection().getOnlinePlayers())
                    l.add(p.getProfile().name());
        } catch (Throwable ignored) {}
        return l;
    }

    public static final class Found { public final String name; public final long amount; Found(String n, long a) { name = n; amount = a; } }

    private static final String SMALL = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ";
    private static final String PLAIN = "abcdefghijklmnopqrstuvwxyz";

    /** Plain text: no colour codes, fancy letters turned into normal ones. */
    public static String clean(String s) {
        s = s.replaceAll("§.", "");
        s = Normalizer.normalize(s, Normalizer.Form.NFKC);   // wide letters, bold / script maths letters, ＄
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            int k = SMALL.indexOf(ch);
            b.append(k >= 0 ? PLAIN.charAt(k) : ch == '\u00A0' || ch == '\u202F' ? ' ' : ch);
        }
        return b.toString().replaceAll("\\s+", " ").trim();
    }

    // money: $67,000  $ 1.5k  67k$  67.000 €  1,000 coins
    private static final Pattern MONEY_PRE = Pattern.compile("[$€£]\\s?(\\d[\\d.,' ]*\\d|\\d)\\s?([kmb]|mio|mil)?\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern MONEY_POST = Pattern.compile("\\b(\\d[\\d.,']*\\d|\\d)\\s?([kmb]|mio|mil)?\\s?([$€£]|coins?|money|dollars?|münzen|geld|taler)", Pattern.CASE_INSENSITIVE);
    private static final Pattern MONEY_ANY = Pattern.compile("\\b(\\d[\\d.,']*\\d|\\d)\\s?([kmb])?\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern OUT = Pattern.compile("\\byou (have )?(paid|sent|gave|transferred|payed)\\b|\\bdu hast\\b(?!.*\\b(erhalten|bekommen)\\b)|\\b(paid|sent) to\\b|\\ban \\S+ (gesendet|bezahlt|überwiesen)", Pattern.CASE_INSENSITIVE);
    private static final Pattern IN = Pattern.compile("\\b(received|receive|got|erhalten|bekommen)\\b|\\b(paid|sent|gave|transferred|payed|pays|sends|gives) you\\b|\\bhat dir\\b|\\bdir\\b.*\\b(gesendet|bezahlt|gezahlt|überwiesen|gegeben|geschickt)\\b|\\bfrom\\b|\\bvon\\b|\\+\\s?[$€£]?\\d", Pattern.CASE_INSENSITIVE);
    private static final Pattern NAME_NEAR = Pattern.compile("(?:from|von|by)\\s+([.\\w]{3,17})|^([.\\w]{3,17})\\s+(?:has |hat )?(?:paid|sent|gave|transferred|payed|dir)", Pattern.CASE_INSENSITIVE);

    /** Reads one chat line. Null = not a payment to you. */
    public static Found parse(String raw, List<String> online, String me) {
        String t = clean(raw);
        if (t.length() < 4 || t.length() > 220) return null;
        String low = t.toLowerCase(Locale.ROOT);
        if (!IN.matcher(low).find() || OUT.matcher(low).find()) return null;
        // a player wrote this ("Name: ..."): never a payment, even when it looks like one
        int colon = indexOfAny(t, ':', '»', '>');
        if (colon > 0 && colon < 48) {
            // "[VIP] Bob: ..." / "<Bob> ...": the last word right before the ':' is a player name
            String head = t.substring(0, colon).replaceAll("\\[[^\\]]*\\]|\\([^)]*\\)", " ").replaceAll("[^\\w.]", " ").trim();
            String last = head.contains(" ") ? head.substring(head.lastIndexOf(' ') + 1) : head;
            for (String n : online) if (!n.isEmpty() && (n.equalsIgnoreCase(last) || ("." + last).equalsIgnoreCase(n))) return null;
        }
        long amount = amount(t);
        if (amount <= 0) return null;
        String name = null;
        // the payer: a player who is online and named in the line (not you), the longest name wins ("Bob" vs "Bobby")
        for (String n : online) {
            if (n == null || n.isEmpty() || n.equalsIgnoreCase(me)) continue;
            if (containsName(t, n) && (name == null || n.length() > name.length())) name = n;
        }
        if (name == null) {
            Matcher m = NAME_NEAR.matcher(t);
            if (m.find()) {
                String n = m.group(1) != null ? m.group(1) : m.group(2);
                String nl = n.toLowerCase(Locale.ROOT);
                if (!n.equalsIgnoreCase(me) && !nl.equals("you") && !nl.equals("the") && !nl.equals("dir") && !nl.equals("server")
                    && !nl.matches("\\d+")) name = n;
            }
        }
        return name == null ? null : new Found(name, amount);
    }

    private static int indexOfAny(String s, char... cs) {
        int best = -1;
        for (char c : cs) { int i = s.indexOf(c); if (i >= 0 && (best < 0 || i < best)) best = i; }
        return best;
    }

    /** The name as a whole word (no letter / digit / _ right before or after it). */
    static boolean containsName(String t, String n) {
        String tl = t.toLowerCase(Locale.ROOT), nl = n.toLowerCase(Locale.ROOT);
        int i = tl.indexOf(nl);
        while (i >= 0) {
            boolean a = i == 0 || !isNameChar(tl.charAt(i - 1));
            int e = i + nl.length();
            boolean b = e >= tl.length() || !isNameChar(tl.charAt(e));
            if (a && b) return true;
            i = tl.indexOf(nl, i + 1);
        }
        return false;
    }

    private static boolean isNameChar(char c) { return Character.isLetterOrDigit(c) || c == '_'; }

    /** The money in the line: with a currency first, else the only number in it. */
    static long amount(String t) {
        Matcher m = MONEY_PRE.matcher(t);
        if (m.find()) return num(m.group(1), m.group(2));
        m = MONEY_POST.matcher(t);
        if (m.find()) return num(m.group(1), m.group(2));
        // no currency sign: only when there is exactly one number (names with digits do not count)
        long found = -1; int count = 0;
        m = MONEY_ANY.matcher(t);
        while (m.find()) {
            int s = m.start();
            if (s > 0 && (Character.isLetter(t.charAt(s - 1)) || t.charAt(s - 1) == '_' || t.charAt(s - 1) == '.')) continue;
            count++; found = num(m.group(1), m.group(2));
        }
        return count == 1 ? found : -1;
    }

    /** "67,000" "67.000" "1.5" "1,5" "1 000" + k / m / b */
    static long num(String s, String suf) {
        s = s.replace("'", "").replace(" ", "");
        int dots = s.length() - s.replace(".", "").length(), commas = s.length() - s.replace(",", "").length();
        String n;
        if (dots > 0 && commas > 0) {   // both: the last one is the decimal mark
            boolean dotDec = s.lastIndexOf('.') > s.lastIndexOf(',');
            n = dotDec ? s.replace(",", "") : s.replace(".", "").replace(',', '.');
        } else if (dots + commas == 1) {   // one mark: 3 digits after it = thousands, else decimals
            char mk = dots == 1 ? '.' : ',';
            int after = s.length() - s.indexOf(mk) - 1;
            n = after == 3 && (suf == null || suf.isEmpty()) ? s.replace(String.valueOf(mk), "") : s.replace(mk, '.');
        } else n = s.replace(".", "").replace(",", "");   // 1,000,000 / 1.000.000
        double v;
        try { v = Double.parseDouble(n); } catch (Exception e) { return -1; }
        if (suf != null) switch (suf.toLowerCase(Locale.ROOT)) {
            case "k": v *= 1_000; break;
            case "m": case "mio": case "mil": v *= 1_000_000; break;
            case "b": v *= 1_000_000_000; break;
            default: break;
        }
        return Math.round(v);
    }

    /** $67,000 */
    public static String money(long v) { return "$" + String.format(Locale.ROOT, "%,d", v); }
}
