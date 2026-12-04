/** QR code (byte mode, ECC L, version 1-6) para sa Java; kapareho ng multiplayer/public/qr.js */
final class Qr {
    private static final int[] EXP = new int[512], LOG = new int[256];
    static {
        int v = 1;
        for (int i = 0; i < 255; i++) { EXP[i] = v; LOG[v] = i; v <<= 1; if ((v & 256) != 0) v ^= 0x11d; }
        for (int i = 255; i < 512; i++) EXP[i] = EXP[i - 255];
    }
    private static int mul(int a, int b) { return a != 0 && b != 0 ? EXP[LOG[a] + LOG[b]] : 0; }
    private static int[] rsGen(int n) {
        int[] g = {1};
        for (int i = 0; i < n; i++) {
            int[] ng = new int[g.length + 1];
            for (int j = 0; j < g.length; j++) { ng[j] ^= g[j]; ng[j + 1] ^= mul(g[j], EXP[i]); }
            g = ng;
        }
        return g;
    }
    private static int[] rsEnc(int[] data, int n) {
        int[] g = rsGen(n), r = new int[n];
        for (int d : data) {
            int f = d ^ r[0];
            System.arraycopy(r, 1, r, 0, n - 1); r[n - 1] = 0;
            if (f != 0) for (int i = 0; i < n; i++) r[i] ^= mul(g[i + 1], f);
        }
        return r;
    }
    private static final int[][] VER = {null, {7, 1, 19}, {10, 1, 34}, {15, 1, 55}, {20, 1, 80}, {26, 1, 108}, {18, 2, 68}};

    final int size; final boolean[][] mod;
    boolean get(int x, int y) { return mod[y][x]; }

    Qr(String text) {
        byte[] bytes = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        int ver = 0;
        for (int i = 1; i <= 6; i++) if (bytes.length <= VER[i][1] * VER[i][2] - 2) { ver = i; break; }
        if (ver == 0) throw new IllegalArgumentException("masyadong mahaba");
        int ecn = VER[ver][0], nb = VER[ver][1], dpb = VER[ver][2], dcw = nb * dpb;
        size = 17 + 4 * ver;
        java.util.ArrayList<Integer> bits = new java.util.ArrayList<>();
        put(bits, 4, 4); put(bits, bytes.length, 8); for (byte b : bytes) put(bits, b & 255, 8);
        for (int i = 0; i < 4 && bits.size() < dcw * 8; i++) bits.add(0);
        while (bits.size() % 8 != 0) bits.add(0);
        int[] data = new int[dcw]; int n = 0;
        for (int i = 0; i < bits.size(); i += 8) { int b = 0; for (int j = 0; j < 8; j++) b = b << 1 | bits.get(i + j); data[n++] = b; }
        for (int p = 0xEC; n < dcw; p ^= 0xEC ^ 0x11) data[n++] = p;
        int[][] blocks = new int[nb][], ecs = new int[nb][];
        for (int i = 0; i < nb; i++) { blocks[i] = java.util.Arrays.copyOfRange(data, i * dpb, (i + 1) * dpb); ecs[i] = rsEnc(blocks[i], ecn); }
        int[] out = new int[dcw + nb * ecn]; int o = 0;
        for (int i = 0; i < dpb; i++) for (int[] b : blocks) out[o++] = b[i];
        for (int i = 0; i < ecn; i++) for (int[] e : ecs) out[o++] = e[i];
        mod = new boolean[size][size]; boolean[][] fn = new boolean[size][size];
        for (int i = 0; i < size; i++) { setF(fn, 6, i, i % 2 == 0); setF(fn, i, 6, i % 2 == 0); }
        int[][] fc = {{3, 3}, {size - 4, 3}, {3, size - 4}};
        for (int[] c : fc) for (int dy = -4; dy <= 4; dy++) for (int dx = -4; dx <= 4; dx++) {
            int x = c[0] + dx, y = c[1] + dy; if (x < 0 || y < 0 || x >= size || y >= size) continue;
            int d = Math.max(Math.abs(dx), Math.abs(dy)); setF(fn, x, y, d != 2 && d != 4);
        }
        if (ver >= 2) { int c = size - 7; for (int dy = -2; dy <= 2; dy++) for (int dx = -2; dx <= 2; dx++) setF(fn, c + dx, c + dy, Math.max(Math.abs(dx), Math.abs(dy)) != 1); }
        fmt(fn, 0);
        int k = 0;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int vert = 0; vert < size; vert++) for (int j = 0; j < 2; j++) {
                int x = right - j; boolean up = ((right + 1) & 2) == 0; int y = up ? size - 1 - vert : vert;
                if (!fn[y][x] && k < out.length * 8) { mod[y][x] = ((out[k >>> 3] >>> (7 - (k & 7))) & 1) != 0; k++; }
            }
        }
        int best = 0, bp = Integer.MAX_VALUE;
        for (int m = 0; m < 8; m++) { apply(fn, m); fmt(fn, m); int p = penalty(); if (p < bp) { bp = p; best = m; } apply(fn, m); }
        apply(fn, best); fmt(fn, best);
    }
    private static void put(java.util.List<Integer> b, int v, int n) { for (int i = n - 1; i >= 0; i--) b.add((v >>> i) & 1); }
    private void setF(boolean[][] fn, int x, int y, boolean d) { mod[y][x] = d; fn[y][x] = true; }
    private void fmt(boolean[][] fn, int mask) {
        int d = 1 << 3 | mask, r = d;
        for (int i = 0; i < 10; i++) r = (r << 1) ^ ((r >>> 9) * 0x537);
        int b = (d << 10 | r) ^ 0x5412;
        for (int i = 0; i <= 5; i++) setF(fn, 8, i, bit(b, i));
        setF(fn, 8, 7, bit(b, 6)); setF(fn, 8, 8, bit(b, 7)); setF(fn, 7, 8, bit(b, 8));
        for (int i = 9; i < 15; i++) setF(fn, 14 - i, 8, bit(b, i));
        for (int i = 0; i < 8; i++) setF(fn, size - 1 - i, 8, bit(b, i));
        for (int i = 8; i < 15; i++) setF(fn, 8, size - 15 + i, bit(b, i));
        setF(fn, 8, size - 8, true);
    }
    private static boolean bit(int b, int i) { return ((b >>> i) & 1) != 0; }
    private static boolean mask(int m, int x, int y) {
        switch (m) {
            case 0: return (x + y) % 2 == 0; case 1: return y % 2 == 0; case 2: return x % 3 == 0; case 3: return (x + y) % 3 == 0;
            case 4: return (x / 3 + y / 2) % 2 == 0; case 5: return x * y % 2 + x * y % 3 == 0;
            case 6: return (x * y % 2 + x * y % 3) % 2 == 0; default: return ((x + y) % 2 + x * y % 3) % 2 == 0;
        }
    }
    private void apply(boolean[][] fn, int m) { for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) if (!fn[y][x] && mask(m, x, y)) mod[y][x] = !mod[y][x]; }
    private int penalty() {
        int p = 0, dark = 0;
        for (int y = 0; y < size; y++) { int run = 1; for (int x = 1; x <= size; x++) { if (x < size && mod[y][x] == mod[y][x - 1]) run++; else { if (run >= 5) p += run - 2; run = 1; } } }
        for (int x = 0; x < size; x++) { int run = 1; for (int y = 1; y <= size; y++) { if (y < size && mod[y][x] == mod[y - 1][x]) run++; else { if (run >= 5) p += run - 2; run = 1; } } }
        for (int y = 0; y < size - 1; y++) for (int x = 0; x < size - 1; x++) if (mod[y][x] == mod[y][x + 1] && mod[y][x] == mod[y + 1][x] && mod[y][x] == mod[y + 1][x + 1]) p += 3;
        for (boolean[] r : mod) for (boolean c : r) if (c) dark++;
        return p + Math.abs(dark * 20 - size * size * 10) / (size * size) * 10;
    }
}
