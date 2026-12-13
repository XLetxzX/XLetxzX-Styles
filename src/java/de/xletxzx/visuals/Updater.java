package de.xletxzx.visuals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Updates: looks for a newer build on GitHub (releases of the mod), downloads it on request and swaps
 * the jar in the mods folder when Minecraft is closed (the running jar can not be replaced while it is used).
 * At every start it only looks if there is a newer build; nothing is downloaded until the player presses the button.
 */
public final class Updater {
    private static final String API = "https://api.github.com/repos/" + OldName.REPO + "/releases/latest";
    /** Downloads are only allowed from the release files of the own repository (its address now, and the one after it is renamed). */
    private static final List<String> ALLOWED = List.of("https://github.com/" + OldName.REPO + "/releases/download/",
        "https://github.com/XLetxzX/XLetxzX-Visuals/releases/download/");
    private static final HttpClient CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NORMAL).build();

    public static final int IDLE = 0, CHECKING = 1, UP_TO_DATE = 2, AVAILABLE = 3, DOWNLOADING = 4, READY = 5, ERROR = 6;

    static volatile int state = IDLE;
    static volatile String error = "";
    static volatile long remoteBuild;
    static volatile String remoteName = "", notes = "", url = "", sha256 = "", assetName = "";
    static volatile int progress;   // percent while downloading
    static volatile long lastCheck, size, done;   // time of the last check, size of the new file, bytes downloaded
    static volatile String published = "";        // date of the newest release (yyyy-mm-dd)
    private static boolean hookAdded, autoDone;

    private Updater() {}

    // ---------- build numbers ----------

    private static long localBuild = -1;

    /** Build number of this jar (yyyyMMddHHmm, written by the build script), 0 if unknown. */
    public static long localBuild() {
        if (localBuild < 0) {
            localBuild = 0;
            try (InputStream in = Updater.class.getResourceAsStream("/xletxzx_build.txt")) {
                if (in != null) localBuild = Long.parseLong(new String(in.readAllBytes(), StandardCharsets.UTF_8).trim());
            } catch (Exception ignored) {}
        }
        return localBuild;
    }

    /** "5.12.2026 18:30" from a build number. */
    public static String nice(long b) {
        if (b <= 0) return "?";
        String s = Long.toString(b);
        if (s.length() != 12) return s;
        return Integer.parseInt(s.substring(6, 8)) + "." + Integer.parseInt(s.substring(4, 6)) + "." + s.substring(0, 4)
            + " " + s.substring(8, 10) + ":" + s.substring(10, 12);
    }

    private static long buildOf(String tag) {
        if (tag == null) return 0;
        int i = tag.lastIndexOf('b');
        try { return i < 0 ? 0 : Long.parseLong(tag.substring(i + 1).replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; }
    }

    public static String mcVersion() {
        // the Minecraft version this jar was built for (written by the build) -> the matching jar of the release
        try (var in = Updater.class.getResourceAsStream("/xletxzx_target.txt")) {
            if (in != null) { String s = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim(); if (!s.isEmpty()) return s; }
        } catch (Throwable ignored) {}
        try { return FabricLoader.getInstance().getModContainer("minecraft").get().getMetadata().getVersion().getFriendlyString(); }
        catch (Throwable t) { return "1.21.11"; }
    }

    private static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("xletxzx_update"); }

    // ---------- check ----------

    public static void check() {
        if (state == CHECKING || state == DOWNLOADING || state == READY) return;
        state = CHECKING; error = "";
        Thread t = new Thread(() -> {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(API)).timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "XLetxzX-Visuals-Updater").GET().build();
                HttpResponse<String> r = CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (r.statusCode() == 404) { remoteBuild = 0; state = UP_TO_DATE; return; }
                if (r.statusCode() != 200) throw new Exception("GitHub answered " + r.statusCode());
                JsonObject o = JsonParser.parseString(r.body()).getAsJsonObject();
                String tag = str(o, "tag_name");
                long b = buildOf(tag);
                String want = "-" + mcVersion() + ".jar";
                String found = null, foundUrl = null, digest = "";
                JsonArray assets = o.has("assets") ? o.getAsJsonArray("assets") : new JsonArray();
                for (JsonElement e : assets) {
                    JsonObject a = e.getAsJsonObject();
                    String n = str(a, "name");
                    if (n.startsWith("XLetxzX-Visuals-") && n.endsWith(want) && !n.contains("Owner")) {
                        found = n; foundUrl = str(a, "browser_download_url"); digest = str(a, "digest");
                        try { size = a.get("size").getAsLong(); } catch (Exception ignored) {}
                        break;
                    }
                }
                lastCheck = System.currentTimeMillis();
                String pub = str(o, "published_at");
                published = pub.length() >= 10 ? pub.substring(0, 10) : "";
                remoteBuild = b;
                remoteName = str(o, "name").isEmpty() ? tag : str(o, "name");
                notes = str(o, "body");
                if (found == null || b <= localBuild()) { state = UP_TO_DATE; return; }
                if (ALLOWED.stream().noneMatch(foundUrl::startsWith)) throw new Exception("unknown download address");
                assetName = found; url = foundUrl;
                sha256 = digest.startsWith("sha256:") ? digest.substring(7).toLowerCase(java.util.Locale.ROOT) : "";
                state = AVAILABLE;
            } catch (Exception e) {
                error = String.valueOf(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
                state = ERROR;
            }
        }, "XLetxzX update check");
        t.setDaemon(true);
        t.start();
    }

    private static String str(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e == null || e.isJsonNull() ? "" : e.getAsString();
    }

    private static boolean startChecked, bigShown, toastShown, chatShown;

    /**
     * Every game start: looks for an update once (as soon as the title screen is there) and shows the big update
     * message over the title screen. Already in a world: a small message at the top right and in the chat instead,
     * the big one comes when the player is back on the title screen.
     */
    static void tick(net.minecraft.client.Minecraft mc) {
        if (!startChecked) {
            if (de.xletxzx.visuals.V.overlay(mc) != null || de.xletxzx.visuals.V.screen(mc) == null && mc.level == null) return;   // still loading
            startChecked = true;
            autoDone = true;
            if (state == IDLE) check();
            return;
        }
        if (state != AVAILABLE || bigShown) return;
        if (de.xletxzx.visuals.V.screen(mc) instanceof net.minecraft.client.gui.screens.TitleScreen t) {
            bigShown = true;
            de.xletxzx.visuals.V.setScreen(mc, new UpdateScreen(t));
            return;
        }
        if (mc.player == null) return;   // e.g. in the server list: wait for the title screen
        net.minecraft.network.chat.Component title = net.minecraft.network.chat.Component.literal("XLetxzX Visual´s: new update!");
        if (!toastShown) {
            toastShown = true;
            try {
                net.minecraft.client.gui.components.toasts.SystemToast.add(de.xletxzx.visuals.V.toasts(mc),
                    new net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId(8000L), title,
                    net.minecraft.network.chat.Component.literal("Build " + nice(remoteBuild) + " - open the menu > Updates to download it."));
            } catch (Throwable t) { System.err.println("[XLetxzX] update toast: " + t); }
        }
        if (!chatShown && mc.player != null) {
            chatShown = true;
            de.xletxzx.visuals.V.msg(mc.player, net.minecraft.network.chat.Component.literal(
                "§d[XLetxzX Visual´s] §fA new update is available (build " + nice(remoteBuild)
                    + "). Open the menu §7>§f Updates §7(round arrow at the top right)§f to download it."), false);
        }
    }

    /** "Check at start" switch: looks once per game start when the menu is opened. */
    public static void autoCheck() {
        if (autoDone) return;
        autoDone = true;
        if (Config.get().updAutoCheck && state == IDLE) check();
    }

    /** The page with all downloads. */
    public static String page() { return "https://github.com/" + OldName.REPO + "/releases"; }

    /** Opens the folder the mod jar is in (the mods folder). */
    public static void openModsFolder() {
        try {
            Path own = ownJar();
            Path dir = own != null ? own.getParent() : FabricLoader.getInstance().getGameDir().resolve("mods");
            OpenUtil.open(dir);
        } catch (Throwable t) { System.err.println("[XLetxzX] open mods folder: " + t); }
    }

    // ---------- download ----------

    public static void download() {
        if (state != AVAILABLE) return;
        state = DOWNLOADING; progress = 0; error = "";
        Thread t = new Thread(() -> {
            try {
                Files.createDirectories(dir());
                Path part = dir().resolve("download.part");
                HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(3))
                    .header("User-Agent", "XLetxzX-Visuals-Updater").GET().build();
                HttpResponse<InputStream> r = CLIENT.send(req, HttpResponse.BodyHandlers.ofInputStream());
                if (r.statusCode() != 200) throw new Exception("download answered " + r.statusCode());
                long total = r.headers().firstValueAsLong("Content-Length").orElse(-1);
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                try (InputStream in = r.body(); OutputStream out = Files.newOutputStream(part)) {
                    byte[] buf = new byte[65536];
                    long done = 0; int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n); md.update(buf, 0, n); done += n;
                        Updater.done = done;
                        if (total > 0) { progress = (int) (done * 100 / total); size = total; }
                        if (done > 100L * 1024 * 1024) throw new Exception("file too big");
                    }
                }
                StringBuilder hex = new StringBuilder();
                for (byte x : md.digest()) hex.append(String.format("%02x", x));
                if (!sha256.isEmpty() && !sha256.equals(hex.toString())) throw new Exception("file is damaged (checksum)");
                // must really be XLetxzX Visual´s
                try (ZipFile z = new ZipFile(part.toFile())) {
                    ZipEntry fm = z.getEntry("fabric.mod.json");
                    if (fm == null) throw new Exception("not a mod");
                    String json = new String(z.getInputStream(fm).readAllBytes(), StandardCharsets.UTF_8);
                    if (!json.contains("\"xletxzx_visuals\"")) throw new Exception("not XLetxzX Visual´s");
                }
                Path ready = dir().resolve("new.jar");
                if (OnlineCounter.ownerBuild()) addOwnerMarker(part, ready); else Files.move(part, ready, StandardCopyOption.REPLACE_EXISTING);
                Files.deleteIfExists(part);
                Files.writeString(dir().resolve("pending.txt"), remoteBuild + "\n" + targetName(), StandardCharsets.UTF_8);
                progress = 100;
                armHook();
                state = READY;
            } catch (Exception e) {
                error = String.valueOf(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
                state = ERROR;
            }
        }, "XLetxzX update download");
        t.setDaemon(true);
        t.start();
    }

    /** Owner build: the new jar gets the owner marker again, so it stays an owner jar. */
    private static void addOwnerMarker(Path src, Path dst) throws Exception {
        try (ZipInputStream in = new ZipInputStream(Files.newInputStream(src));
             ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(dst))) {
            ZipEntry e;
            while ((e = in.getNextEntry()) != null) {
                if (e.getName().equals("xletxzx_owner_build.txt")) continue;
                out.putNextEntry(new ZipEntry(e.getName()));
                in.transferTo(out);
                out.closeEntry();
            }
            out.putNextEntry(new ZipEntry("xletxzx_owner_build.txt"));
            out.write("XLetxzX Visual´s - owner build".getBytes(StandardCharsets.UTF_8));
            out.closeEntry();
        }
    }

    private static String targetName() {
        String n = assetName;
        if (OnlineCounter.ownerBuild()) n = n.substring(0, n.length() - 4) + "-Owner.jar";
        return n;
    }

    // ---------- swap when the game closes ----------

    /** The jar this mod runs from (null in the development environment). */
    private static Path ownJar() {
        try {
            for (Path p : FabricLoader.getInstance().getModContainer("xletxzx_visuals").get().getOrigin().getPaths()) {
                if (Files.isRegularFile(p) && p.getFileName().toString().endsWith(".jar")) return p.toAbsolutePath();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /** On start: forget a finished update, keep a downloaded one waiting for the next close of the game. */
    static void init() {
        Thread tidy = new Thread(Updater::tidy, "XLetxzX old files");
        tidy.setDaemon(true);
        tidy.start();
        try {
            Path d = dir();
            Files.deleteIfExists(d.resolve("helper.jar"));
            Path pend = d.resolve("pending.txt");
            if (!Files.exists(pend)) return;
            List<String> l = Files.readAllLines(pend, StandardCharsets.UTF_8);
            long b = l.isEmpty() ? 0 : Long.parseLong(l.get(0).trim());
            if (b <= localBuild() || !Files.exists(d.resolve("new.jar"))) {
                Files.deleteIfExists(pend);
                Files.deleteIfExists(d.resolve("new.jar"));
                return;
            }
            remoteBuild = b;
            state = READY; progress = 100;
            armHook();
        } catch (Exception ignored) {}
    }

    private static volatile boolean tidyLater;

    /**
     * Only ONE file of this mod may be in the mods folder. Older ones that nobody uses are deleted right away; a locked
     * one, a newer one beside this jar or an old file name is sorted out when Minecraft is closed.
     */
    private static void tidy() {
        try {
            Path own = ownJar();
            if (own == null || !UpdateSwap.modsFolder(own.getParent())) return;
            UpdateSwap.Jar me = UpdateSwap.read(own);
            if (me == null) return;
            boolean later = !UpdateSwap.niceName(own.getFileName().toString()).equals(own.getFileName().toString());
            for (UpdateSwap.Jar j : UpdateSwap.others(me)) {
                if (j.build() > me.build()) { later = true; continue; }
                try { Files.deleteIfExists(j.file()); } catch (Exception e) { later = true; }
            }
            if (later) { tidyLater = true; armHook(); }
        } catch (Throwable t) { System.err.println("[XLetxzX] old files: " + t); }
    }

    private static synchronized void armHook() {
        if (hookAdded) return;
        hookAdded = true;
        Runtime.getRuntime().addShutdownHook(new Thread(Updater::apply, "XLetxzX update install"));
    }

    private static void apply() {
        try {
            Path d = dir(), neu = d.resolve("new.jar"), pend = d.resolve("pending.txt");
            Path own = ownJar();
            if (own == null) return;
            boolean update = Files.exists(neu) && Files.exists(pend);
            if (!update && !tidyLater) return;
            Path target = own;
            if (update) {
                List<String> l = Files.readAllLines(pend, StandardCharsets.UTF_8);
                String name = l.size() > 1 && !l.get(1).isBlank() ? l.get(1).trim() : own.getFileName().toString();
                target = own.resolveSibling(UpdateSwap.niceName(name));
            }
            // a small helper (no window) waits until Minecraft is closed, then it puts the new file in and deletes the old ones
            Files.createDirectories(d);
            Path helper = d.resolve("helper.jar");
            Files.copy(update ? neu : own, helper, StandardCopyOption.REPLACE_EXISTING);
            String java = ProcessHandle.current().info().command().orElse("java");
            Path jw = Path.of(java).resolveSibling("javaw.exe");
            if (Files.exists(jw)) java = jw.toString();
            List<String> cmd = new ArrayList<>(List.of(java, "-cp", helper.toString(), "de.xletxzx.visuals.UpdateSwap",
                Long.toString(ProcessHandle.current().pid())));
            if (update) cmd.addAll(List.of(own.toString(), neu.toString(), target.toString(), pend.toString()));
            else cmd.addAll(List.of("clean", own.toString()));
            new ProcessBuilder(cmd).redirectErrorStream(true)
                .redirectOutput(d.resolve("swap.log").toFile()).start();
        } catch (Throwable t) {
            System.err.println("[XLetxzX] update install failed: " + t);
        }
    }
}
