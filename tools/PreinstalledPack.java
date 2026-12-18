import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Builds src/res/xletxzx_pre/preinstalled.bin from a folder of item folders (one zip per texture set).
 * Only assets/minecraft/textures/** (.png, .png.mcmeta) is taken. PNGs are made smaller WITHOUT changing a pixel
 * (palette PNG when there are at most 256 colours, else re-encoded; the smallest exact one wins), and every
 * identical file is stored only once.
 * Run: java tools/PreinstalledPack.java <source folder> <out file>
 * Format (DataOutputStream): "XPRE1", names.txt (UTF), blob count, blobs (int length + bytes),
 * file count, files (UTF "pNNN/textures/..." , int blob).
 */
public class PreinstalledPack {
    public static void main(String[] a) throws Exception {
        Path src = Paths.get(a[0]), out = Paths.get(a[1]);
        List<byte[]> blobs = new ArrayList<>();
        Map<String, Integer> byHash = new HashMap<>();
        Map<String, byte[]> optCache = new HashMap<>();
        List<String> paths = new ArrayList<>();
        List<Integer> refs = new ArrayList<>();
        StringBuilder names = new StringBuilder();
        long before = 0;
        int i = 0;
        List<Path> items = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(src)) { for (Path p : ds) if (Files.isDirectory(p)) items.add(p); }
        items.sort(Comparator.comparing(p -> p.getFileName().toString()));
        for (Path item : items) {
            List<Path> zips = new ArrayList<>();
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(item, "*.zip")) { for (Path p : ds) zips.add(p); }
            zips.sort(Comparator.comparing(p -> p.getFileName().toString()));
            for (Path zp : zips) {
                String id = String.format("p%03d", i);
                int n = 0;
                try (ZipFile z = new ZipFile(zp.toFile(), StandardCharsets.UTF_8)) {
                    for (ZipEntry e : Collections.list(z.entries())) {
                        String p = e.getName().replace('\\', '/');
                        int k = p.indexOf("assets/minecraft/textures/");
                        if (k < 0 || e.isDirectory() || !(p.endsWith(".png") || p.endsWith(".png.mcmeta"))) continue;
                        byte[] b;
                        try (InputStream in = z.getInputStream(e)) { b = in.readAllBytes(); }
                        if (b.length == 0) continue;
                        before += b.length;
                        String raw = hash(b);
                        byte[] o = optCache.get(raw);
                        if (o == null) { o = p.endsWith(".png") ? smallest(b) : b; optCache.put(raw, o); }
                        String h = hash(o);
                        Integer bi = byHash.get(h);
                        if (bi == null) { bi = blobs.size(); blobs.add(o); byHash.put(h, bi); }
                        paths.add(id + "/" + p.substring(k + "assets/minecraft/".length()));
                        refs.add(bi);
                        n++;
                    }
                }
                if (n == 0) continue;
                String name = zp.getFileName().toString().replaceFirst("\\.zip$", "");
                name = name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
                names.append(id).append('\t').append(item.getFileName()).append('\t').append(name).append('\n');
                i++;
            }
        }
        Files.createDirectories(out.getParent());
        long after = 0;
        try (DataOutputStream d = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(out)))) {
            d.writeBytes("XPRE1");
            byte[] nm = names.toString().getBytes(StandardCharsets.UTF_8);
            d.writeInt(nm.length); d.write(nm);
            d.writeInt(blobs.size());
            for (byte[] b : blobs) { d.writeInt(b.length); d.write(b); after += b.length; }
            d.writeInt(paths.size());
            for (int j = 0; j < paths.size(); j++) { d.writeUTF(paths.get(j)); d.writeInt(refs.get(j)); }
        }
        System.out.println(i + " sets, " + paths.size() + " files, " + blobs.size() + " unique; textures " + before / 1024 + " KB -> " + after / 1024
            + " KB; file " + Files.size(out) / 1024 + " KB");
    }

    static String hash(byte[] b) throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(b)); }

    /** The smallest PNG with exactly the same pixels (ARGB, also of see-through pixels). */
    static byte[] smallest(byte[] png) {
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(png));
            if (img == null) return png;
            int w = img.getWidth(), h = img.getHeight();
            int[] px = img.getRGB(0, 0, w, h, null, 0, w);
            byte[] best = png;
            BufferedImage argb = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            argb.setRGB(0, 0, w, h, px, 0, w);
            best = pick(best, write(argb), px, w, h);
            LinkedHashMap<Integer, Integer> pal = new LinkedHashMap<>();
            for (int c : px) { if (!pal.containsKey(c)) { if (pal.size() == 256) { pal = null; break; } pal.put(c, pal.size()); } }
            if (pal != null) {
                int s = pal.size(), bits = s <= 2 ? 1 : s <= 4 ? 2 : s <= 16 ? 4 : 8;
                int[] cols = new int[s];
                for (Map.Entry<Integer, Integer> en : pal.entrySet()) cols[en.getValue()] = en.getKey();
                byte[] r = new byte[s], g = new byte[s], bl = new byte[s], al = new byte[s];
                for (int j = 0; j < s; j++) { r[j] = (byte) (cols[j] >> 16); g[j] = (byte) (cols[j] >> 8); bl[j] = (byte) cols[j]; al[j] = (byte) (cols[j] >>> 24); }
                IndexColorModel cm = new IndexColorModel(bits, s, r, g, bl, al);
                BufferedImage ind = new BufferedImage(w, h, bits == 8 ? BufferedImage.TYPE_BYTE_INDEXED : BufferedImage.TYPE_BYTE_BINARY, cm);
                java.awt.image.WritableRaster wr = ind.getRaster();
                for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) wr.setSample(x, y, 0, pal.get(px[y * w + x]));
                best = pick(best, write(ind), px, w, h);
            }
            return best;
        } catch (Exception e) {
            return png;
        }
    }

    static byte[] pick(byte[] best, byte[] cand, int[] px, int w, int h) throws IOException {
        if (cand == null || cand.length >= best.length) return best;
        BufferedImage back = ImageIO.read(new ByteArrayInputStream(cand));
        if (back == null || back.getWidth() != w || back.getHeight() != h) return best;
        int[] q = back.getRGB(0, 0, w, h, null, 0, w);
        return Arrays.equals(px, q) ? cand : best;
    }

    static byte[] write(BufferedImage img) throws IOException {
        ImageWriter wr = ImageIO.getImageWritersByFormatName("png").next();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        try (MemoryCacheImageOutputStream os = new MemoryCacheImageOutputStream(bo)) {
            wr.setOutput(os);
            ImageWriteParam p = wr.getDefaultWriteParam();
            if (p.canWriteCompressed()) { p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT); p.setCompressionQuality(0f); }
            wr.write(null, new IIOImage(img, null, null), p);
        } finally { wr.dispose(); }
        return bo.toByteArray();
    }
}
