import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/** Pixel-art helper: palette, math, shading, primitives, bitmap font, dithering. */
final class Px {
    private Px() { }

    // ------------------------------------------------------------ palette
    static final Color K = new Color(0x1a1c2c), PURPLE = new Color(0x5d275d), RED = new Color(0xb13e53),
        ORANGE = new Color(0xef7d57), YELLOW = new Color(0xffcd75), LIME = new Color(0xa7f070),
        GREEN = new Color(0x38b764), TEAL = new Color(0x257179), NAVY = new Color(0x29366f),
        BLUE = new Color(0x3b5dc9), SKYB = new Color(0x41a6f6), CYAN = new Color(0x73eff7),
        WH = new Color(0xf4f4f4), LGRAY = new Color(0x94b0c2), GRAY = new Color(0x566c86),
        DGRAY = new Color(0x333c57), SKIN = new Color(0xf5c9a0), SKIN_D = new Color(0xd9a066),
        BROWN = new Color(0x8a5a3c), DBROWN = new Color(0x5a3a28), TAN = new Color(0xe2c28a),
        THATCH = new Color(0xc9a24f), PINKC = new Color(0xff77a8), DIRT1 = new Color(0xd9b27a),
        DIRT2 = new Color(0xc99d63), SAND1 = new Color(0xf2dcaa), SAND2 = new Color(0xe5c88e),
        SAND3 = new Color(0xd3b078);

    // ------------------------------------------------------------ math
    static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
    static int clampI(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }
    static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    static double easeOut(double t) { t = clamp(t, 0, 1); return 1 - (1 - t) * (1 - t) * (1 - t); }
    static double easeInOut(double t) { t = clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    static double easeOutBack(double t) {
        t = clamp(t, 0, 1);
        double c1 = 1.70158, c3 = c1 + 1;
        return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
    }
    static double bounceOut(double t) {
        t = clamp(t, 0, 1);
        double n1 = 7.5625, d1 = 2.75;
        if (t < 1 / d1) return n1 * t * t;
        if (t < 2 / d1) { t -= 1.5 / d1; return n1 * t * t + 0.75; }
        if (t < 2.5 / d1) { t -= 2.25 / d1; return n1 * t * t + 0.9375; }
        t -= 2.625 / d1;
        return n1 * t * t + 0.984375;
    }
    static int hash(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }
    static double rnd01(int x, int y) { return (hash(x, y) % 10000) / 10000.0; }

    /** smooth value noise 0..1 */
    static double noise(double x, double y) {
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
        double fx = x - x0, fy = y - y0;
        fx = fx * fx * (3 - 2 * fx); fy = fy * fy * (3 - 2 * fy);
        double a = rnd01(x0, y0), b = rnd01(x0 + 1, y0), c = rnd01(x0, y0 + 1), d = rnd01(x0 + 1, y0 + 1);
        return lerp(lerp(a, b, fx), lerp(c, d, fx), fy);
    }

    // ------------------------------------------------------------ colour helpers
    static Color lerpC(Color a, Color b, double t) {
        t = clamp(t, 0, 1);
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                         (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                         (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
    static Color ac(Color c, double a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) clamp(a * 255, 0, 255));
    }
    /** darker (cool shadow) */
    static Color dk(Color c, double t) { return lerpC(c, new Color(0x1d1f3d), t); }
    /** lighter (warm light) */
    static Color lt(Color c, double t) { return lerpC(c, new Color(0xfff4d6), t); }
    static Color rgb(int v) { return new Color(v); }


    // ------------------------------------------------------------ blur (para sa malabong backdrop)
    /** Box blur (magkahiwalay ang pahalang at patayo = mabilis). radius = laki ng labo, passes = ilang ulit. */
    static BufferedImage blur(BufferedImage src, int radius, int passes) {
        int w = src.getWidth(), h = src.getHeight();
        int type = src.getType() == 0 ? BufferedImage.TYPE_INT_ARGB : src.getType();
        BufferedImage out = new BufferedImage(w, h, type);
        int[] a = src.getRGB(0, 0, w, h, null, 0, w);
        if (radius > 0) {
            int[] b = new int[a.length];
            for (int p = 0; p < Math.max(1, passes); p++) {
                boxPass(a, b, w, h, radius, true);
                boxPass(b, a, w, h, radius, false);
            }
        }
        out.setRGB(0, 0, w, h, a, 0, w);
        return out;
    }

    private static void boxPass(int[] in, int[] out, int w, int h, int r, boolean horiz) {
        int len = horiz ? w : h, lines = horiz ? h : w;
        int step = horiz ? 1 : w, lineStep = horiz ? w : 1, win = 2 * r + 1;
        for (int l = 0; l < lines; l++) {
            int base = l * lineStep;
            int sa = 0, sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int c = in[base + clampI(i, 0, len - 1) * step];
                sa += c >>> 24; sr += (c >> 16) & 255; sg += (c >> 8) & 255; sb += c & 255;
            }
            for (int i = 0; i < len; i++) {
                out[base + i * step] = ((sa / win) << 24) | ((sr / win) << 16) | ((sg / win) << 8) | (sb / win);
                int add = in[base + clampI(i + r + 1, 0, len - 1) * step];
                int rem = in[base + clampI(i - r, 0, len - 1) * step];
                sa += (add >>> 24) - (rem >>> 24);
                sr += ((add >> 16) & 255) - ((rem >> 16) & 255);
                sg += ((add >> 8) & 255) - ((rem >> 8) & 255);
                sb += (add & 255) - (rem & 255);
            }
        }
    }

    // ------------------------------------------------------------ paghahanap ng images/ at music/
    private static List<File> roots;

    private static void addRoot(File f) {
        if (f != null && f.isDirectory() && !roots.contains(f)) roots.add(f);
    }

    /**
     * Hinahanap ang asset (hal. "images/ana.png", "music/day.wav") sa kasalukuyang folder, sa
     * scr/ at src/ sa ilalim nito, at sa tabi ng mismong program. Kaya gumagana kahit saan mo
     * ilagay ang folder o paano mo patakbuhin sa VS Code.
     */
    static synchronized File asset(String rel) {
        if (roots == null) {
            roots = new ArrayList<>();
            File cwd = new File(System.getProperty("user.dir", "."));
            addRoot(cwd);
            for (String sub : new String[]{"scr", "src", "BuhayBata", "game"}) addRoot(new File(cwd, sub));
            try {
                File loc = new File(Px.class.getProtectionDomain().getCodeSource().getLocation().toURI());
                File d = loc.isFile() ? loc.getParentFile() : loc;
                for (int i = 0; i < 3 && d != null; i++, d = d.getParentFile()) addRoot(d);
            } catch (Exception ex) { /* walang problema */ }
        }
        for (File base : roots) {
            File f = new File(base, rel);
            if (f.exists()) return f;
        }
        return new File(rel);
    }

    // ------------------------------------------------------------ primitives
    static void rect(Graphics2D g, int x, int y, int w, int h, Color c) { g.setColor(c); g.fillRect(x, y, w, h); }
    static void oval(Graphics2D g, int x, int y, int w, int h, Color c) { g.setColor(c); g.fillOval(x, y, w, h); }

    static void box(Graphics2D g, int x, int y, int w, int h, Color fill, Color edge) {
        g.setColor(edge); g.fillRect(x, y, w, h);
        g.setColor(fill); g.fillRect(x + 1, y + 1, w - 2, h - 2);
    }

    static void panel(Graphics2D g, int x, int y, int w, int h, Color fill, Color edge) {
        g.setColor(edge);
        g.fillRect(x + 1, y, w - 2, h);
        g.fillRect(x, y + 1, w, h - 2);
        g.setColor(fill);
        g.fillRect(x + 2, y + 1, w - 4, h - 2);
        g.fillRect(x + 1, y + 2, w - 2, h - 4);
    }

    /** fancy dialogue frame: dark inside, gold double border, notched corners */
    static void frame(Graphics2D g, int x, int y, int w, int h, Color fill, Color border) {
        panel(g, x, y, w, h, K, K);
        panel(g, x + 1, y + 1, w - 2, h - 2, border, border);
        panel(g, x + 2, y + 2, w - 4, h - 4, K, K);
        panel(g, x + 3, y + 3, w - 6, h - 6, fill, fill);
    }

    /** 3-tone shaded oval (light from top-left) */
    static void ball(Graphics2D g, int x, int y, int w, int h, Color base) {
        oval(g, x - 1, y - 1, w + 2, h + 2, dk(base, 0.55));
        oval(g, x, y, w, h, dk(base, 0.25));
        oval(g, x, y, w - Math.max(1, w / 6), h - Math.max(1, h / 6), base);
        oval(g, x + w / 5, y + h / 7, Math.max(1, w / 2), Math.max(1, h / 3), lt(base, 0.28));
    }

    static final int[][] BAYER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};

    /** dither fill: level 0..16 */
    static void dither(Graphics2D g, int x, int y, int w, int h, Color c, int level) {
        g.setColor(c);
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) if (BAYER[(y + j) & 3][(x + i) & 3] < level) g.fillRect(x + i, y + j, 1, 1);
    }

    /** vertical banded gradient with Bayer dithering between bands */
    static void skyDither(BufferedImage img, Color top, Color bot, int bands, int yOff, int hh) {
        int w = img.getWidth();
        int[] data = ((DataBufferInt) img.getRaster().getDataBuffer()).getData();
        Color[] col = new Color[bands];
        for (int i = 0; i < bands; i++) col[i] = lerpC(top, bot, bands == 1 ? 0 : i / (double) (bands - 1));
        for (int y = 0; y < hh && y + yOff < img.getHeight(); y++) {
            double f = (bands - 1) * y / (double) Math.max(1, hh - 1);
            int i0 = (int) Math.floor(f), i1 = Math.min(bands - 1, i0 + 1);
            double fr = f - i0;
            int c0 = col[i0].getRGB(), c1 = col[i1].getRGB();
            int row = (y + yOff) * w;
            for (int x = 0; x < w; x++) {
                boolean up = fr * 16 > BAYER[y & 3][x & 3];
                data[row + x] = up ? c1 : c0;
            }
        }
    }

    // ------------------------------------------------------------ bitmap font (5x7, malalaking titik)
    static final Map<Character, int[]> FONT = new HashMap<>();

    static void gl(char c, String rows) {
        String[] r = rows.split("\\|");
        int[] v = new int[7];
        for (int i = 0; i < 7 && i < r.length; i++) {
            int b = 0;
            for (int j = 0; j < 5 && j < r[i].length(); j++) if (r[i].charAt(j) == '#') b |= 1 << (4 - j);
            v[i] = b;
        }
        FONT.put(c, v);
    }

    static {
        gl('A', ".###.|#...#|#...#|#####|#...#|#...#|#...#");
        gl('B', "####.|#...#|#...#|####.|#...#|#...#|####.");
        gl('C', ".###.|#...#|#....|#....|#....|#...#|.###.");
        gl('D', "####.|#...#|#...#|#...#|#...#|#...#|####.");
        gl('E', "#####|#....|#....|####.|#....|#....|#####");
        gl('F', "#####|#....|#....|####.|#....|#....|#....");
        gl('G', ".###.|#...#|#....|#.###|#...#|#...#|.###.");
        gl('H', "#...#|#...#|#...#|#####|#...#|#...#|#...#");
        gl('I', ".###.|..#..|..#..|..#..|..#..|..#..|.###.");
        gl('J', "..###|...#.|...#.|...#.|...#.|#..#.|.##..");
        gl('K', "#...#|#..#.|#.#..|##...|#.#..|#..#.|#...#");
        gl('L', "#....|#....|#....|#....|#....|#....|#####");
        gl('M', "#...#|##.##|#.#.#|#.#.#|#...#|#...#|#...#");
        gl('N', "#...#|##..#|#.#.#|#..##|#...#|#...#|#...#");
        gl('O', ".###.|#...#|#...#|#...#|#...#|#...#|.###.");
        gl('P', "####.|#...#|#...#|####.|#....|#....|#....");
        gl('Q', ".###.|#...#|#...#|#...#|#.#.#|#..#.|.##.#");
        gl('R', "####.|#...#|#...#|####.|#.#..|#..#.|#...#");
        gl('S', ".####|#....|#....|.###.|....#|....#|####.");
        gl('T', "#####|..#..|..#..|..#..|..#..|..#..|..#..");
        gl('U', "#...#|#...#|#...#|#...#|#...#|#...#|.###.");
        gl('V', "#...#|#...#|#...#|#...#|#...#|.#.#.|..#..");
        gl('W', "#...#|#...#|#...#|#.#.#|#.#.#|##.##|#...#");
        gl('X', "#...#|#...#|.#.#.|..#..|.#.#.|#...#|#...#");
        gl('Y', "#...#|#...#|.#.#.|..#..|..#..|..#..|..#..");
        gl('Z', "#####|....#|...#.|..#..|.#...|#....|#####");
        gl('0', ".###.|#...#|#..##|#.#.#|##..#|#...#|.###.");
        gl('1', "..#..|.##..|..#..|..#..|..#..|..#..|.###.");
        gl('2', ".###.|#...#|....#|...#.|..#..|.#...|#####");
        gl('3', ".###.|#...#|....#|..##.|....#|#...#|.###.");
        gl('4', "...#.|..##.|.#.#.|#..#.|#####|...#.|...#.");
        gl('5', "#####|#....|####.|....#|....#|#...#|.###.");
        gl('6', "..##.|.#...|#....|####.|#...#|#...#|.###.");
        gl('7', "#####|....#|...#.|..#..|.#...|.#...|.#...");
        gl('8', ".###.|#...#|#...#|.###.|#...#|#...#|.###.");
        gl('9', ".###.|#...#|#...#|.####|....#|...#.|.##..");
        gl('.', ".....|.....|.....|.....|.....|.##..|.##..");
        gl(',', ".....|.....|.....|.....|.##..|..#..|.#...");
        gl('!', "..#..|..#..|..#..|..#..|..#..|.....|..#..");
        gl('?', ".###.|#...#|....#|...#.|..#..|.....|..#..");
        gl('\'', "..#..|..#..|.#...|.....|.....|.....|.....");
        gl('-', ".....|.....|.....|#####|.....|.....|.....");
        gl(':', ".....|.##..|.##..|.....|.##..|.##..|.....");
        gl(';', ".....|.##..|.##..|.....|.##..|..#..|.#...");
        gl('/', "....#|....#|...#.|..#..|.#...|#....|#....");
        gl('(', "...#.|..#..|.#...|.#...|.#...|..#..|...#.");
        gl(')', ".#...|..#..|...#.|...#.|...#.|..#..|.#...");
        gl('+', ".....|..#..|..#..|#####|..#..|..#..|.....");
        gl('=', ".....|.....|#####|.....|#####|.....|.....");
        gl('%', "#...#|#..#.|...#.|..#..|.#...|#..#.|#...#");
        gl('"', ".#.#.|.#.#.|.....|.....|.....|.....|.....");
        gl('#', ".#.#.|#####|.#.#.|.#.#.|#####|.#.#.|.#.#.");
        gl('*', ".....|#.#.#|.###.|#####|.###.|#.#.#|.....");
        gl('_', ".....|.....|.....|.....|.....|.....|#####");
        gl('>', "#....|.#...|..#..|...#.|..#..|.#...|#....");
        gl('<', "....#|...#.|..#..|.#...|..#..|...#.|....#");
        gl('^', ".#.#.|#####|#####|#####|.###.|..#..|.....");   // puso
        gl('`', ".....|....#|...#.|#.#..|.#...|.....|.....");   // tsek
        gl('~', "..#..|..#..|#####|.###.|.#.#.|#...#|.....");   // bituin
        gl('&', "#...#|.#.#.|..#..|.#.#.|#...#|.....|.....");   // ekis
        gl('[', "###..|#....|#....|#....|#....|#....|###..");
        gl(']', "..###|....#|....#|....#|....#|....#|..###");
    }

    static char norm(char c) {
        c = Character.toUpperCase(c);
        if (c == '\u00D1') return 'N';
        if (c == '\u2019' || c == '\u2018') return '\'';
        if (c == '\u201C' || c == '\u201D') return '"';
        return c;
    }

    static void text(Graphics2D g, String s, int x, int y, int sc, Color c) {
        g.setColor(c);
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            int[] gl = FONT.get(norm(s.charAt(i)));
            if (gl != null) {
                for (int r = 0; r < 7; r++) {
                    int bits = gl[r];
                    if (bits == 0) continue;
                    for (int col = 0; col < 5; col++) {
                        if ((bits & (1 << (4 - col))) != 0) g.fillRect(cx + col * sc, y + r * sc, sc, sc);
                    }
                }
            }
            cx += 6 * sc;
        }
    }

    static int textW(String s, int sc) { return Math.max(0, s.length() * 6 * sc - sc); }

    static void textS(Graphics2D g, String s, int x, int y, int sc, Color c) {
        text(g, s, x + sc, y + sc, sc, K);
        text(g, s, x, y, sc, c);
    }

    static void textC(Graphics2D g, String s, int cx, int y, int sc, Color c) { textS(g, s, cx - textW(s, sc) / 2, y, sc, c); }

    static void textOut(Graphics2D g, String s, int x, int y, int sc, Color c) {
        int o = Math.max(1, sc / 2);
        text(g, s, x - o, y, sc, K); text(g, s, x + o, y, sc, K);
        text(g, s, x, y - o, sc, K); text(g, s, x, y + o, sc, K);
        text(g, s, x + o, y + o, sc, K);
        text(g, s, x, y, sc, c);
    }

    static List<String> wrapChars(String text, int maxChars) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String w : text.split(" ")) {
            if (cur.length() == 0) cur.append(w);
            else if (cur.length() + 1 + w.length() <= maxChars) cur.append(' ').append(w);
            else { out.add(cur.toString()); cur = new StringBuilder(w); }
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }
}
