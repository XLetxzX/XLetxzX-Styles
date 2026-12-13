package de.xletxzx.visuals;

/** Makes a picture smaller in the best quality (Lanczos): sharp edges without stairs. Same code as in tools/EmojiSheet.java. */
final class EmojiPixels {
    private EmojiPixels() {}

    private static double lz(double x) {
        x = Math.abs(x);
        if (x < 1e-6) return 1;
        if (x >= 3) return 0;
        double q = Math.PI * x;
        return 3 * Math.sin(q) * Math.sin(q / 3) / (q * q);
    }

    private static int b(float v) { return Math.max(0, Math.min(255, Math.round(v))); }

    /** s = a x a pixels (ARGB), result n x n pixels. */
    static int[] scale(int[] s, int a, int n) {
        if (n == a) return s;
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
            float aa = 0, rr = 0, gg = 0, bb = 0;
            for (int k = 0; k < w[i].length; k++) {
                int c = s[y * a + from[i] + k];
                float al = (c >>> 24) / 255f * w[i][k];
                aa += al; rr += al * ((c >> 16) & 255); gg += al * ((c >> 8) & 255); bb += al * (c & 255);
            }
            int q = (y * n + i) * 4;
            mid[q] = aa; mid[q + 1] = rr; mid[q + 2] = gg; mid[q + 3] = bb;
        }
        int[] out = new int[n * n];
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            float aa = 0, rr = 0, gg = 0, bb = 0;
            for (int k = 0; k < w[y].length; k++) {
                int q = ((from[y] + k) * n + x) * 4;
                aa += mid[q] * w[y][k]; rr += mid[q + 1] * w[y][k]; gg += mid[q + 2] * w[y][k]; bb += mid[q + 3] * w[y][k];
            }
            if (aa < 0.004f) continue;
            out[y * n + x] = (b(aa * 255) << 24) | (b(rr / aa) << 16) | (b(gg / aa) << 8) | b(bb / aa);
        }
        return out;
    }
}
