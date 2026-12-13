package de.xletxzx.visuals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the lyrics of a song on LRCLIB. Tries the exact song first, then other spellings of the title and the artist
 * ("- Remastered", "(feat. ...)", several artists, YouTube titles). Knows nothing about Minecraft.
 */
final class LyricsFinder {
    private LyricsFinder() {}

    static final class Result {
        int[] times = new int[0];
        String[] texts = new String[0];
        /** The server could not be reached (try again later). */
        boolean netError;
        /** The server wants a break (too many requests): seconds to wait, 0 = no break. */
        int waitSec;
        boolean instrumental;
        /** No exact times for this version of the song: the times are calculated. */
        boolean estimated;
        boolean found() { return times.length > 0; }
    }

    private static final Pattern STAMP = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)]");
    private static final Pattern BRACKETS = Pattern.compile("\\s*[(\\[][^)\\]]*[)\\]]");
    private static final Pattern FEAT = Pattern.compile("(?i)\\s+(feat\\.?|ft\\.?|featuring)\\s.*$");
    private static final Pattern ARTIST_SPLIT = Pattern.compile("(?i)\\s*(?:,|;|/|&|•|\\bfeat\\.?\\s|\\bft\\.?\\s|\\sx\\s)\\s*");
    /** Up to this many seconds of difference the times of another upload still fit. */
    private static final double SAME = 4;

    static Result find(String artist, String title, String album, double dur) {
        Result r = new Result();
        List<JsonObject> all = new ArrayList<>();
        JsonElement e = json("get?artist_name=" + enc(artist) + "&track_name=" + enc(title)
            + (album.isEmpty() ? "" : "&album_name=" + enc(album)) + (dur > 0 ? "&duration=" + Math.round(dur) : ""), r);
        if (e != null && e.isJsonObject()) {
            all.add(e.getAsJsonObject());
            if (exact(all, dur, r)) return r;
        }
        // other spellings, the most exact first: {artist, title}
        String art = artist.replaceAll("(?i)\\s+-\\s+topic$|vevo$", "").trim();
        String first = first(art), clean = clean(title);
        Set<List<String>> tries = new LinkedHashSet<>();
        tries.add(List.of(art, title));
        tries.add(List.of(first, title));
        tries.add(List.of(first, clean));
        int dash = title.indexOf(" - ");
        if (dash > 0) {   // YouTube: "Artist - Title (Official Video)"
            String ya = first(title.substring(0, dash)), yt = clean(title.substring(dash + 3));
            if (!yt.isEmpty() && !ya.isEmpty()) tries.add(List.of(ya, yt));
        }
        for (List<String> t : tries) {
            if (t.get(1).isBlank()) continue;
            add(all, json("search?track_name=" + enc(t.get(1)) + (t.get(0).isBlank() ? "" : "&artist_name=" + enc(t.get(0))), r), t.get(0), t.get(1));
            if (exact(all, dur, r)) return r;
        }
        for (List<String> t : new ArrayList<>(tries).subList(tries.size() - 1, tries.size())) {   // free text search
            if (t.get(1).isBlank()) continue;
            add(all, json("search?q=" + enc((t.get(0) + " " + t.get(1)).trim()), r), t.get(0), t.get(1));
            if (exact(all, dur, r)) return r;
        }
        if (r.netError && r.waitSec > 0) return r;   // not searched to the end: again after the break
        // only other versions (other length) have times: stretch them to this song
        JsonObject best = best(all, dur, "syncedLyrics");
        if (best != null && parse(str(best, "syncedLyrics"), r)) {
            double d = num(best, "duration");
            if (dur > 0 && d > 0) for (int i = 0; i < r.times.length; i++) r.times[i] = (int) (r.times[i] * dur / d);
            r.estimated = true;
            r.netError = false;
            return r;
        }
        // text without times: spread the lines over the song
        best = best(all, dur, "plainLyrics");
        if (best != null) {
            spread(str(best, "plainLyrics"), dur > 0 ? dur : num(best, "duration"), r);
            if (r.found()) { r.estimated = true; r.netError = false; return r; }
        }
        for (JsonObject o : all) if (o.has("instrumental") && !o.get("instrumental").isJsonNull() && o.get("instrumental").getAsBoolean()) r.instrumental = true;
        return r;
    }

    private static boolean exact(List<JsonObject> all, double dur, Result r) {
        JsonObject b = best(all, dur, "syncedLyrics");
        if (b == null || diff(b, dur) > SAME || !parse(str(b, "syncedLyrics"), r)) return false;
        r.netError = false;
        return true;
    }

    /** The entry with this kind of lyrics whose length is closest to the song. */
    private static JsonObject best(List<JsonObject> all, double dur, String kind) {
        JsonObject best = null;
        for (JsonObject o : all) {
            if (str(o, kind).isBlank()) continue;
            if (best == null || diff(o, dur) < diff(best, dur)) best = o;
        }
        return best;
    }

    private static double diff(JsonObject o, double dur) {
        double d = num(o, "duration");
        return dur <= 0 ? 0 : d <= 0 ? 60 : Math.abs(d - dur);
    }

    /** Takes over the search results that really are this song (same artist and same title). */
    private static void add(List<JsonObject> all, JsonElement e, String artist, String title) {
        if (e == null || !e.isJsonArray()) return;
        String a = norm(artist), t = norm(clean(title));
        for (JsonElement x : e.getAsJsonArray()) {
            if (!x.isJsonObject()) continue;
            JsonObject o = x.getAsJsonObject();
            String oa = norm(str(o, "artistName")), ot = norm(clean(str(o, "trackName")));
            String fa = norm(first(str(o, "artistName")));
            boolean okA = a.isEmpty() || oa.contains(a) || !fa.isEmpty() && a.contains(fa);
            boolean okT = ot.equals(t) || t.length() > 3 && ot.contains(t);
            if (okA && okT) all.add(o);
        }
    }

    private static String first(String artist) {
        for (String s : ARTIST_SPLIT.split(artist)) if (!s.isBlank()) return s.trim();
        return artist.trim();
    }

    /** "Song (feat. X) - Remastered 2011" -> "Song". */
    static String clean(String title) {
        String s = FEAT.matcher(BRACKETS.matcher(title).replaceAll("")).replaceAll("");
        int i = s.indexOf(" - ");
        if (i > 0) s = s.substring(0, i);
        s = s.trim();
        return s.isEmpty() ? title.trim() : s;
    }

    private static String norm(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFKD).toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
    }

    private static boolean parse(String lrc, Result r) {
        List<int[]> l = new ArrayList<>();   // {time, text index}
        List<String> s = new ArrayList<>();
        boolean words = false;
        for (String line : lrc.split("\\R")) {
            Matcher m = STAMP.matcher(line);
            int end = 0, from = l.size();
            while (m.find()) {
                l.add(new int[]{(int) ((Integer.parseInt(m.group(1)) * 60 + Double.parseDouble(m.group(2))) * 1000), s.size()});
                end = m.end();
            }
            if (l.size() == from) continue;
            String txt = line.substring(end).replaceAll("<\\d+:\\d+(?:\\.\\d+)?>", "").trim();
            s.add(txt);
            words |= !txt.isEmpty();
        }
        if (!words) return false;
        l.sort((a, b) -> Integer.compare(a[0], b[0]));
        r.times = new int[l.size()];
        r.texts = new String[l.size()];
        for (int i = 0; i < l.size(); i++) { r.times[i] = l.get(i)[0]; r.texts[i] = s.get(l.get(i)[1]); }
        return true;
    }

    /** Lines without times: longer lines get more time, a bit of room at the start and the end. */
    private static void spread(String plain, double dur, Result r) {
        List<String> s = new ArrayList<>();
        double sum = 0;
        for (String line : plain.split("\\R")) {
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("[") && t.endsWith("]")) continue;
            s.add(t);
            sum += 12 + t.length();
        }
        if (s.isEmpty() || dur <= 0) return;
        double at = dur * 0.07, room = dur * 0.86;
        r.times = new int[s.size()];
        r.texts = s.toArray(new String[0]);
        for (int i = 0; i < r.times.length; i++) {
            r.times[i] = (int) (at * 1000);
            at += room * (12 + s.get(i).length()) / sum;
        }
    }

    // ---------------------------------------------------------------- web
    private static final java.net.http.HttpClient CLIENT = java.net.http.HttpClient.newBuilder()
        .connectTimeout(java.time.Duration.ofSeconds(8)).build();

    private static JsonElement json(String path, Result r) {
        if (r.waitSec > 0) return null;   // the server asked for a break
        for (int n = 0; n < 2; n++) {   // a short hiccup: one more try right away
            try {
                java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder(java.net.URI.create("https://lrclib.net/api/" + path))
                    .timeout(java.time.Duration.ofSeconds(12))
                    .header("User-Agent", "XLetxzX-Visuals/1.5 (Minecraft mod)").build();
                java.net.http.HttpResponse<String> a = CLIENT.send(req, java.net.http.HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (a.statusCode() == 200) return JsonParser.parseString(a.body());
                if (a.statusCode() == 429) {
                    int sec = 15;
                    try { sec = Integer.parseInt(a.headers().firstValue("retry-after").orElse("15").trim()); } catch (NumberFormatException ignored) {}
                    r.waitSec = Math.max(5, Math.min(120, sec));
                    break;
                }
                if (a.statusCode() < 500) return null;   // 404 = not in the list
            } catch (Exception e) {
                if (n == 1) System.err.println("[XLetxzX] Lyrics download failed: " + e);
            }
        }
        r.netError = true;
        return null;
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static String str(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : ""; }
    private static double num(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsDouble() : 0; }
}
