package de.xletxzx.visuals;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Extras > Games > Games: small chat games with other players. You start a round, the mod writes the task in the
 * chat, the players answer in the chat and the mod finds the winner.
 * 0 Guess the number, 1 Word race, 2 Scrambled word, 3 Maths quiz, 4 Dice (highest roll wins), 5 Reaction (first to write the code).
 */
public final class ChatGames {
    private ChatGames() {}

    public static final String[][] NAMES = {{"Guess the number", "Zahl raten"}, {"Word race", "Wort-Rennen"}, {"Scrambled word", "Wort-Salat"},
        {"Maths quiz", "Mathe-Quiz"}, {"Dice", "Würfeln"}, {"Reaction", "Reaktion"}};
    public static final String[][] HOW = {
        {"Guess my number from 1 to 100", "Errate meine Zahl von 1 bis 100"},
        {"Type the word first", "Schreib das Wort als Erster"},
        {"Unscramble the word", "Errate das durcheinandere Wort"},
        {"Solve the sum first", "Rechne als Erster richtig"},
        {"Write \"roll\" - highest roll wins", "Schreib \"würfeln\" - die höchste Zahl gewinnt"},
        {"Write the code first", "Schreib den Code als Erster"}};
    private static final String[] WORDS_DE = {"Diamant", "Creeper", "Enderperle", "Netherit", "Totem", "Kristall", "Schwert", "Spitzhacke",
        "Obsidian", "Elytra", "Dreizack", "Lohenrute", "Smaragd", "Werkbank", "Schmelzofen", "Zaubertisch", "Kürbis", "Wither",
        "Enderdrache", "Leuchtfeuer", "Schildkröte", "Fallschirm", "Feuerwerk", "Redstone", "Kolben", "Trank", "Schulkerkiste"};
    private static final String[] WORDS_EN = {"Diamond", "Creeper", "Enderpearl", "Netherite", "Totem", "Crystal", "Sword", "Pickaxe",
        "Obsidian", "Elytra", "Trident", "Blazerod", "Emerald", "Workbench", "Furnace", "Beacon", "Pumpkin", "Wither",
        "Enderdragon", "Firework", "Redstone", "Piston", "Potion", "Shulkerbox", "Anvil", "Lantern", "Compass"};

    public static int game;
    public static Auction.State state = Auction.State.OFF;
    public static long endAt, durationMs, lastHit;
    /** what is shown / written in the chat, and the right answer */
    public static String question = "", answer = "";
    public static String winner;
    /** this round: name -> guess / roll (numbers) */
    public static final Map<String, Integer> ROUND = new LinkedHashMap<>();
    /** wins of all rounds since the game was started */
    public static final Map<String, Integer> SCORES = new LinkedHashMap<>();
    private static final Random RND = new Random();

    static boolean de() {
        try { String c = Minecraft.getInstance().options.languageCode; return c != null && c.startsWith("de"); } catch (Throwable t) { return false; }
    }
    static String L(String en, String de) { return de() ? de : en; }
    public static String name(int g) { return NAMES[Math.max(0, Math.min(NAMES.length - 1, g))][de() ? 1 : 0]; }
    public static String how(int g) { return HOW[Math.max(0, Math.min(HOW.length - 1, g))][de() ? 1 : 0]; }

    public static void begin(int g) {
        game = Math.max(0, Math.min(NAMES.length - 1, g));
        ROUND.clear();
        winner = null;
        lastHit = 0;
        switch (game) {
            case 0 -> { answer = String.valueOf(1 + RND.nextInt(100)); question = "1 - 100"; }
            case 1 -> { answer = word(); question = answer; }
            case 2 -> { answer = word(); question = scramble(answer); }
            case 3 -> {
                int op = RND.nextInt(3), a, b, r;
                if (op == 0) { a = 10 + RND.nextInt(90); b = 10 + RND.nextInt(90); r = a + b; question = a + " + " + b; }
                else if (op == 1) { a = 50 + RND.nextInt(100); b = 10 + RND.nextInt(a - 9); r = a - b; question = a + " - " + b; }
                else { a = 2 + RND.nextInt(11); b = 2 + RND.nextInt(11); r = a * b; question = a + " x " + b; }
                answer = String.valueOf(r);
            }
            case 4 -> { answer = ""; question = L("roll", "würfeln"); }
            default -> {
                String abc = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
                StringBuilder s = new StringBuilder();
                for (int i = 0; i < 5; i++) s.append(abc.charAt(RND.nextInt(abc.length())));
                answer = s.toString(); question = answer;
            }
        }
        durationMs = Math.max(10, Config.get().auction.gameSeconds) * 1000L;
        endAt = System.currentTimeMillis() + durationMs;
        state = Auction.State.RUNNING;
        say(announce());
    }

    /** The text that is written in the chat for this round. */
    public static String announce() {
        String n = "[" + name(game) + "] ";
        long left = left();
        String t = (left / 60000) + ":" + String.format("%02d", (left / 1000) % 60);
        if (state != Auction.State.RUNNING) return result();
        return switch (game) {
            case 0 -> n + L("Guess my number from 1 to 100! Write it in the chat | " + t + " left", "Errate meine Zahl von 1 bis 100! Schreib sie in den Chat | noch " + t);
            case 1 -> n + L("Who types it first: " + question, "Wer es zuerst schreibt: " + question);
            case 2 -> n + L("Unscramble: " + question, "Welches Wort ist das: " + question);
            case 3 -> n + L("Who solves it first: " + question + " = ?", "Wer rechnet zuerst: " + question + " = ?");
            case 4 -> n + L("Write \"roll\" in the chat - highest roll wins | " + t + " left", "Schreib \"würfeln\" in den Chat - die höchste Zahl gewinnt | noch " + t);
            default -> n + L("Who writes this code first: " + question, "Wer schreibt zuerst diesen Code: " + question);
        };
    }

    private static String result() {
        String n = "[" + name(game) + "] ";
        if (winner == null) return n + L("Nobody won", "Keiner hat gewonnen") + (answer.isEmpty() ? "" : L(" - it was: ", " - es war: ") + answer);
        if (game == 4) return n + winner + L(" wins with a " + ROUND.get(winner) + "! GG", " gewinnt mit einer " + ROUND.get(winner) + "! GG");
        return n + winner + L(" won! It was: ", " hat gewonnen! Es war: ") + answer + " GG";
    }

    private static String word() { String[] w = de() ? WORDS_DE : WORDS_EN; return w[RND.nextInt(w.length)]; }

    private static String scramble(String w) {
        String s = w;
        for (int k = 0; k < 10 && s.equalsIgnoreCase(w); k++) {
            List<Character> l = new ArrayList<>();
            for (char c : w.toLowerCase(Locale.ROOT).toCharArray()) l.add(c);
            java.util.Collections.shuffle(l, RND);
            StringBuilder b = new StringBuilder();
            for (char c : l) b.append(c);
            s = b.toString();
        }
        return s.toUpperCase(Locale.ROOT);
    }

    public static void end() {
        if (state != Auction.State.RUNNING) return;
        if (game == 4) {   // dice: highest roll wins
            String best = null; int b = -1;
            for (Map.Entry<String, Integer> e : ROUND.entrySet()) if (e.getValue() > b) { b = e.getValue(); best = e.getKey(); }
            if (best != null) { win(best); return; }
        }
        state = Auction.State.ENDED;
        endAt = System.currentTimeMillis();
        Auction.ping(Minecraft.getInstance(), true);
        if (Config.get().auction.announce) say(result());
    }

    private static void win(String n) {
        winner = n;
        state = Auction.State.ENDED;
        endAt = System.currentTimeMillis();
        SCORES.merge(n, 1, Integer::sum);
        Auction.ping(Minecraft.getInstance(), true);
        if (Config.get().auction.announce) say(result());
    }

    public static void tick() {
        if (state == Auction.State.RUNNING && System.currentTimeMillis() >= endAt) end();
    }

    public static long left() { return state == Auction.State.RUNNING ? Math.max(0, endAt - System.currentTimeMillis()) : 0; }

    public static void onChat(String raw) {
        if (state != Auction.State.RUNNING) return;
        String[] p = Giveaway.playerLine(raw);
        if (p == null) return;
        String who = p[0], msg = p[1].trim();
        String low = msg.toLowerCase(Locale.ROOT);
        switch (game) {
            case 0, 3 -> {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("^-?\\d{1,6}$").matcher(low);
                if (!m.find()) return;
                int v = Integer.parseInt(low);
                ROUND.put(who, v);
                lastHit = System.currentTimeMillis();
                if (String.valueOf(v).equals(answer)) win(who);
            }
            case 4 -> {
                if (ROUND.containsKey(who)) return;
                if (!(low.contains("würfel") || low.contains("wurfel") || low.contains("roll") || low.contains("dice"))) return;
                ROUND.put(who, 1 + RND.nextInt(100));
                lastHit = System.currentTimeMillis();
                Auction.ping(Minecraft.getInstance(), false);
            }
            default -> {
                if (low.equals(answer.toLowerCase(Locale.ROOT))) win(who);
                else { ROUND.putIfAbsent(who, 0); lastHit = System.currentTimeMillis(); }
            }
        }
    }

    static void say(String msg) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (msg.length() > 250) msg = msg.substring(0, 250);
            if (mc.getConnection() != null) mc.getConnection().sendChat(msg);
        } catch (Throwable ignored) {}
    }
}
