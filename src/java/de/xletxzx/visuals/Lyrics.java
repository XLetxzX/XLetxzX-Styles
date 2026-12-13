package de.xletxzx.visuals;

import java.util.LinkedHashMap;
import java.util.Map;

/** Lyrics of the current song with their times (from LRCLIB: free, no account needed, see LyricsFinder). */
final class Lyrics {
    private static volatile String key = "";
    private static volatile int[] times = new int[0];
    private static volatile String[] texts = new String[0];
    private static volatile String status = "";
    private static volatile long statusAt;
    private static volatile boolean estimated;
    private static volatile boolean failed;
    private static volatile long retryAt;
    private static long goneSince;

    /** Songs of this session: a song that plays again has its lyrics at once, also without internet. */
    private static final Map<String, LyricsFinder.Result> CACHE = java.util.Collections.synchronizedMap(
        new LinkedHashMap<>(32, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, LyricsFinder.Result> e) { return size() > 100; }
        });

    /** Call regularly with the current song (or null). Starts a download when the song changes. */
    static void tick(SpotifyService.Info i) {
        long now = System.currentTimeMillis();
        if (i == null) {
            // Windows sometimes reports no song for a moment: keep the lyrics for a while
            if (key.isEmpty()) return;
            if (goneSince == 0) goneSince = now;
            else if (now - goneSince > 15_000) { key = ""; clear(""); }
            return;
        }
        goneSince = 0;
        String k = i.artist + "|" + i.title;
        boolean retry = failed && now > retryAt;   // the server could not be reached: again every 10 seconds
        if (k.equals(key) && !retry) return;
        key = k;
        failed = false;
        LyricsFinder.Result have = CACHE.get(k);
        if (have != null) { use(have); return; }
        clear("Loading lyrics...");
        final String artist = i.artist, title = i.title, album = i.album;
        final double dur = i.durMs / 1000.0;
        Thread t = new Thread(() -> load(k, artist, title, album, dur), "XLetxzX-Lyrics");
        t.setDaemon(true);
        t.start();
    }

    private static void clear(String st) {
        times = new int[0];
        texts = new String[0];
        estimated = false;
        status(st);
    }

    private static void status(String st) { status = st; statusAt = System.currentTimeMillis(); }

    private static void load(String k, String artist, String title, String album, double dur) {
        LyricsFinder.Result r;
        try {
            r = LyricsFinder.find(artist, title, album, dur);
        } catch (Throwable e) {
            System.err.println("[XLetxzX] Lyrics failed: " + e);
            r = new LyricsFinder.Result();
            r.netError = true;
        }
        if (r.found()) CACHE.put(k, r);
        if (!k.equals(key)) return; // song changed meanwhile
        if (r.found()) { use(r); return; }
        if (r.netError) {
            status("Could not reach lrclib.net - trying again...");
            retryAt = System.currentTimeMillis() + Math.max(10, r.waitSec + 1) * 1000L;
            failed = true;
        } else status(r.instrumental ? "This song has no words" : "No lyrics found for this song");
    }

    private static void use(LyricsFinder.Result r) {
        texts = r.texts;
        times = r.times;
        estimated = r.estimated;
        status("");
    }

    // ---------------------------------------------------------------- query
    static String status() { return status; }

    /** Message for the screen: only for a few seconds, and not while loading. */
    static String notice() {
        String s = status;
        return s.isEmpty() || s.startsWith("Loading") || System.currentTimeMillis() - statusAt > 4000 ? "" : s;
    }

    /** Number of loaded lines. */
    static int count() { return times.length; }

    /** True when the times are only calculated (no exact times for this song). */
    static boolean estimated() { return estimated; }

    private static int index(double posSec) {
        int[] t = times;
        int ms = (int) (posSec * 1000);
        int idx = -1;
        for (int i = 0; i < t.length; i++) { if (t[i] <= ms) idx = i; else break; }
        return idx;
    }

    /** Number of the line that is sung at pos (-1 = before the first line). */
    static int lineAt(double pos) { return index(pos); }

    static String text(int i) { String[] x = texts; return i >= 0 && i < x.length ? x[i] : ""; }

    /** Start of line i in ms. */
    static int start(int i) { int[] t = times; return i >= 0 && i < t.length ? t[i] : 0; }

    /** End of line i in ms (start of the next line, or 6 s later for the last one). */
    static int end(int i) { int[] t = times; return i + 1 < t.length ? t[i + 1] : start(i) + 6000; }

    static String prev(double pos) { return text(index(pos) - 1); }
    static String cur(double pos) { return text(index(pos)); }
    static String next(double pos) { return text(index(pos) + 1); }
}
