import java.awt.*;

/** Detailed pixel-art scenery. Every function takes its anchor in world coordinates. */
final class Props {
    private Props() { }

    private static void shadow(Graphics2D g, int x, int y, int w, int h, int a) {
        g.setColor(new Color(10, 20, 40, a)); g.fillOval(x, y, w, h);
    }

    // ---------------------------------------------------------------- foliage
    /** leafy canopy built from lobes {dx,dy,r}; lit from the top-left */
    static void canopy(Graphics2D g, int cx, int cy, int[][] lobes, Color base, int seed) {
        for (int[] l : lobes) Px.oval(g, cx + l[0] - l[2] - 1, cy + l[1] - l[2] - 1, l[2] * 2 + 2, l[2] * 2 + 2, Px.dk(base, 0.62));
        for (int[] l : lobes) Px.oval(g, cx + l[0] - l[2], cy + l[1] - l[2], l[2] * 2, l[2] * 2, Px.dk(base, 0.32));
        for (int[] l : lobes) Px.oval(g, cx + l[0] - l[2] + 1, cy + l[1] - l[2] + 1, l[2] * 2 - 4, l[2] * 2 - 4, base);
        for (int[] l : lobes) Px.oval(g, cx + l[0] - l[2] + 3, cy + l[1] - l[2] + 3, Math.max(2, l[2] * 2 - 12), Math.max(2, l[2] * 2 - 12), Px.lt(base, 0.18));
        for (int i = 0; i < 70; i++) {
            int[] l = lobes[Px.hash(i, seed) % lobes.length];
            double a = Px.rnd01(i, seed + 3) * Math.PI * 2, d = Math.sqrt(Px.rnd01(i, seed + 7)) * (l[2] - 3);
            int px = cx + l[0] + (int) (Math.cos(a) * d), py = cy + l[1] + (int) (Math.sin(a) * d);
            boolean lit = (Math.cos(a) + Math.sin(a)) < 0;
            Px.rect(g, px, py, 3, 2, lit ? Px.lt(base, 0.42) : Px.dk(base, 0.5));
            if (i % 3 == 0) Px.rect(g, px + 1, py - 1, 1, 1, lit ? Px.lt(base, 0.6) : Px.dk(base, 0.62));
        }
    }

    static final int[][] LOBES_BIG = {{0, -36, 26}, {-24, -22, 22}, {24, -22, 22}, {-10, -50, 18}, {14, -48, 18}, {-34, -6, 14}, {34, -6, 14}, {0, -14, 24}};
    static final int[][] LOBES_MID = {{0, -26, 17}, {-15, -14, 14}, {15, -14, 14}, {0, -8, 15}};

    /** kind 0 = punong mangga (malaki), 1 = katamtaman */
    static void tree(Graphics2D g, int x, int y, int kind, int t, int seed) {
        int sw = (int) Math.round(Math.sin(t * 0.025 + seed) * 1.6);
        boolean big = kind == 0;
        shadow(g, x - (big ? 36 : 24), y - 8, big ? 92 : 62, big ? 22 : 15, 52);
        int tw = big ? 14 : 9, th = big ? 36 : 26;
        Color bark = new Color(0x7a4c2e);
        Px.rect(g, x - tw / 2 - 1, y - th, tw + 2, th, Px.dk(bark, 0.5));
        Px.rect(g, x - tw / 2, y - th, tw, th, bark);
        Px.rect(g, x - tw / 2, y - th, 3, th, Px.lt(bark, 0.22)); Px.rect(g, x + tw / 2 - 3, y - th, 3, th, Px.dk(bark, 0.35));
        for (int i = 0; i < 6; i++) Px.rect(g, x - tw / 2 + 2 + (i * 3) % (tw - 3), y - th + 4 + i * (th / 7), 2, 4, Px.dk(bark, 0.45));
        Px.rect(g, x - tw / 2 - 4, y - 5, tw + 8, 5, Px.dk(bark, 0.2)); Px.rect(g, x - tw / 2 - 6, y - 2, tw + 12, 2, Px.dk(bark, 0.35));
        Color leaf = big ? new Color(0x3f9e3f) : new Color(0x4cae4a);
        canopy(g, x + sw, y - th + (big ? 8 : 6), big ? LOBES_BIG : LOBES_MID, leaf, seed);
        if (big) {
            int[][] mg = {{-16, -34}, {12, -26}, {26, -42}, {-30, -26}};
            for (int[] m : mg) {
                int mx = x + m[0] + sw, my = y - th + m[1] + 8;
                Px.rect(g, mx + 2, my - 3, 1, 3, Px.DBROWN); Px.oval(g, mx - 1, my - 1, 8, 11, Px.dk(Px.ORANGE, 0.6)); Px.oval(g, mx, my, 6, 9, Px.ORANGE); Px.oval(g, mx + 1, my + 1, 3, 4, Px.YELLOW);
            }
        }
    }

    static void palm(Graphics2D g, int x, int y, int t, double sc, int seed) {
        int sw = (int) Math.round(Math.sin(t * 0.03 + seed) * 2.2);
        int segs = 10, seg = Math.max(3, (int) (6 * sc)), lean = (int) (10 * sc) * (seed % 2 == 0 ? 1 : -1);
        shadow(g, (int) (x - 16 * sc), y - 5, (int) (44 * sc), (int) (11 * sc), 46);
        int tx = x, ty = y;
        for (int i = 0; i < segs; i++) {
            double f = i / (double) (segs - 1);
            int px = x + (int) (lean * f * f) + (int) (sw * f), py = y - i * seg;
            int w = Math.max(3, (int) ((8 - i * 0.4) * sc));
            Color c = (i % 2 == 0) ? new Color(0x9a6a44) : new Color(0x865a38);
            Px.rect(g, px - w / 2 - 1, py - seg, w + 2, seg + 1, Px.dk(c, 0.55));
            Px.rect(g, px - w / 2, py - seg, w, seg, c);
            Px.rect(g, px - w / 2, py - seg, 2, seg, Px.lt(c, 0.25)); Px.rect(g, px + w / 2 - 2, py - seg, 2, seg, Px.dk(c, 0.3));
            tx = px; ty = py - seg;
        }
        int n = 9; double len = 30 * sc;
        for (int i = 0; i < n; i++) {
            double a = -Math.PI + 0.15 + i * (Math.PI - 0.3) / (n - 1);
            double droop = 0.5 + 0.35 * Math.abs(Math.cos(a));
            double wob = Math.sin(t * 0.05 + i + seed) * 1.2;
            for (int k = 1; k <= 7; k++) {
                double f = k / 7.0;
                int nx = tx + (int) (Math.cos(a) * len * f), ny = ty + (int) (Math.sin(a) * len * f + droop * len * f * f * 0.9 + wob * f);
                boolean up = Math.sin(a) < -0.3;
                Color lc = up ? new Color(0x4fb04a) : new Color(0x2f8a3c);
                int th = Math.max(1, (int) ((4.5 - f * 3) * sc));
                Px.rect(g, nx - 1, ny - 1, 3, th + 1, Px.dk(lc, 0.5));
                Px.rect(g, nx - 1, ny - 1, 3, th, lc);
                Px.rect(g, nx, ny - 1, 1, 1, Px.lt(lc, 0.35));
                if (k >= 2) { Px.rect(g, nx - 2, ny + th, 1, 2, Px.dk(lc, 0.2)); Px.rect(g, nx + 2, ny + th, 1, 2, Px.dk(lc, 0.2)); }
            }
        }
        Px.oval(g, tx - 4, ty + 1, 5, 5, new Color(0x6a4a2a)); Px.oval(g, tx + 1, ty + 2, 5, 5, new Color(0x5a3a22)); Px.rect(g, tx - 3, ty + 2, 1, 1, Px.lt(Px.BROWN, 0.5));
    }

    static void bush(Graphics2D g, int x, int y, int t, int seed, boolean flowers) {
        int sw = (int) Math.round(Math.sin(t * 0.04 + seed));
        shadow(g, x - 13, y - 3, 30, 8, 44);
        canopy(g, x + sw, y, new int[][]{{0, -8, 8}, {-8, -4, 7}, {8, -4, 7}}, new Color(0x3c9a48), seed);
        if (flowers) {
            Color[] fc = {Px.PINKC, Px.YELLOW, Px.WH, new Color(0xff5a5a)};
            for (int i = 0; i < 6; i++) {
                int fx = x - 10 + (Px.hash(i, seed) % 20) + sw, fy = y - 14 + (Px.hash(i, seed + 5) % 12);
                Px.rect(g, fx, fy, 2, 2, fc[(i + seed) % 4]); Px.rect(g, fx, fy, 1, 1, Px.lt(fc[(i + seed) % 4], 0.5));
            }
        }
    }

    static void flowerPatch(Graphics2D g, int x, int y, int w, int t, int seed) {
        Color[] fc = {Px.PINKC, Px.YELLOW, Px.WH, new Color(0xff5a5a), new Color(0xb78cff)};
        for (int i = 0; i < w / 5; i++) {
            int fx = x + (Px.hash(i, seed) % w), fy = y + (Px.hash(i, seed + 3) % 8);
            int sw = (Math.sin(t * 0.06 + i) > 0.4) ? 1 : 0;
            Px.rect(g, fx, fy + 2, 1, 4, Px.GREEN); Px.rect(g, fx - 1, fy + 3, 1, 1, Px.GREEN);
            Color c = fc[(i + seed) % fc.length];
            Px.rect(g, fx - 1 + sw, fy, 3, 3, c); Px.rect(g, fx + sw, fy - 1, 1, 5, c); Px.rect(g, fx + sw, fy + 1, 1, 1, Px.YELLOW);
        }
    }

    static void fence(Graphics2D g, int x, int y, int n) {
        for (int i = 0; i < n; i++) {
            int px = x + i * 8, h = 13 + (Px.hash(i, x) % 2);
            Px.rect(g, px, y - h, 5, h, Px.dk(Px.WH, 0.4)); Px.rect(g, px, y - h, 2, h, Px.WH); Px.rect(g, px + 3, y - h, 2, h, Px.LGRAY);
            Px.rect(g, px, y - h - 1, 5, 1, Px.LGRAY);
        }
        Px.rect(g, x - 1, y - 9, n * 8 + 1, 2, Px.LGRAY); Px.rect(g, x - 1, y - 4, n * 8 + 1, 2, Px.LGRAY);
        Px.rect(g, x - 1, y - 9, n * 8 + 1, 1, Px.WH);
    }

    static void rock(Graphics2D g, int x, int y, int w, int h) {
        shadow(g, x - 2, y + h - 4, w + 6, 7, 50);
        Px.ball(g, x, y, w, h, new Color(0x8c97a6));
    }

    static void pole(Graphics2D g, int x, int y) {
        shadow(g, x - 6, y - 3, 18, 6, 44);
        Px.rect(g, x - 3, y - 74, 6, 74, Px.dk(Px.BROWN, 0.45)); Px.rect(g, x - 3, y - 74, 2, 74, Px.BROWN); Px.rect(g, x + 1, y - 74, 2, 74, Px.dk(Px.BROWN, 0.6));
        Px.rect(g, x - 14, y - 70, 28, 4, Px.dk(Px.BROWN, 0.35)); Px.rect(g, x - 11, y - 60, 22, 3, Px.dk(Px.BROWN, 0.35));
        for (int dx : new int[]{-12, -4, 4, 12}) { Px.rect(g, dx + x - 1, y - 74, 3, 4, Px.LGRAY); }
        for (int dx : new int[]{-9, 9}) { Px.rect(g, dx + x - 1, y - 64, 3, 4, Px.LGRAY); }
    }

    static void wire(Graphics2D g, int x1, int y1, int x2, int y2, int sag, Color c) {
        int px = x1, py = y1;
        for (int i = 1; i <= 24; i++) {
            double f = i / 24.0;
            int nx = (int) (x1 + (x2 - x1) * f), ny = (int) (y1 + (y2 - y1) * f + Math.sin(f * Math.PI) * sag);
            g.setColor(c); g.drawLine(px, py, nx, ny);
            px = nx; py = ny;
        }
    }

    static void lamp(Graphics2D g, int x, int y, boolean lit, int t) {
        shadow(g, x - 6, y - 3, 16, 6, 44);
        Px.rect(g, x - 2, y - 36, 4, 36, new Color(0x3a3a46)); Px.rect(g, x - 2, y - 36, 1, 36, new Color(0x5a5a6a));
        Px.rect(g, x - 5, y - 44, 10, 9, new Color(0x3a3a46));
        Px.rect(g, x - 4, y - 43, 8, 7, lit ? Px.YELLOW : new Color(0xb9c6d6));
        if (lit) { g.setColor(new Color(255, 220, 120, 40 + (int) (Math.sin(t * 0.1) * 6))); g.fillOval(x - 22, y - 60, 44, 44); }
        Px.rect(g, x - 6, y - 46, 12, 3, new Color(0x2c2c38));
    }

    static void sign(Graphics2D g, int x, int y, String text) {
        shadow(g, x - 4, y - 2, Px.textW(text, 1) + 14, 6, 40);
        Px.rect(g, x + 2, y - 14, 3, 14, Px.DBROWN);
        int w = Px.textW(text, 1) + 10;
        Px.box(g, x - 2, y - 28, w, 16, Px.BROWN, Px.dk(Px.BROWN, 0.6));
        Px.rect(g, x - 1, y - 27, w - 2, 1, Px.lt(Px.BROWN, 0.3));
        Px.text(g, text, x + 3, y - 24, 1, Px.YELLOW);
    }

    // ---------------------------------------------------------------- bahay kubo (nanay's house)
    static void bahayKubo(Graphics2D g, int x, int y) {
        shadow(g, x + 6, y + 126, 200, 18, 58);
        // stilts + under-floor storage
        Px.rect(g, x + 14, y + 100, 180, 30, new Color(0x2a2230));
        for (int i = 0; i < 7; i++) { int px = x + 14 + i * 29; Px.rect(g, px, y + 96, 6, 36, new Color(0xb89a52)); Px.rect(g, px, y + 96, 2, 36, new Color(0xd8bc6a)); Px.rect(g, px + 4, y + 96, 2, 36, new Color(0x8a6a34)); for (int k = 0; k < 3; k++) Px.rect(g, px, y + 106 + k * 9, 6, 1, new Color(0x6a4a24)); }
        Px.ball(g, x + 40, y + 114, 14, 16, new Color(0xb8643c));      // tapayan
        Px.ball(g, x + 58, y + 118, 11, 12, new Color(0xa8553a));
        for (int i = 0; i < 4; i++) Px.box(g, x + 128, y + 122 - i * 5, 30, 5, Px.BROWN, Px.DBROWN);   // panggatong
        // floor beam
        Px.box(g, x + 6, y + 86, 196, 11, Px.BROWN, Px.DBROWN);
        for (int i = 0; i < 12; i++) Px.rect(g, x + 8 + i * 16, y + 88, 1, 8, Px.DBROWN);
        Px.rect(g, x + 7, y + 87, 194, 1, Px.lt(Px.BROWN, 0.35));
        // walls (sawali)
        Px.box(g, x + 14, y + 44, 180, 43, new Color(0xe8cf94), new Color(0x6a4a24));
        for (int j = 0; j < 40; j += 4) for (int i = 0; i < 178; i += 4) {
            int c = ((i + j) / 4) % 2;
            Px.rect(g, x + 15 + i, y + 45 + j, 4, 4, c == 0 ? new Color(0xdcc084) : new Color(0xefd9a4));
            Px.rect(g, x + 15 + i, y + 45 + j, 4, 1, new Color(0xc6a56c));
        }
        for (int i = 0; i < 4; i++) { int px = x + 14 + i * 59; Px.rect(g, px, y + 44, 4, 43, new Color(0xb89a52)); Px.rect(g, px, y + 44, 1, 43, new Color(0xd8bc6a)); }
        g.setColor(new Color(0, 0, 0, 40)); g.fillRect(x + 15, y + 80, 178, 6);
        // windows
        for (int wx : new int[]{x + 34, x + 140}) {
            Px.box(g, wx, y + 52, 34, 24, new Color(0x2a2230), new Color(0x6a4a24));
            Px.rect(g, wx + 2, y + 54, 30, 20, new Color(0xffd98a)); Px.rect(g, wx + 2, y + 54, 30, 4, new Color(0xffeeb0));
            Px.rect(g, wx + 16, y + 54, 2, 20, new Color(0x6a4a24)); Px.rect(g, wx + 2, y + 63, 30, 2, new Color(0x6a4a24));
            Px.box(g, wx - 2, y + 36, 38, 14, new Color(0xb89a52), new Color(0x6a4a24));       // nakataas na bintana
            for (int i = 0; i < 5; i++) Px.rect(g, wx + i * 7, y + 37, 1, 12, new Color(0x8a6a34));
            Px.rect(g, wx - 2, y + 49, 2, 5, new Color(0x6a4a24)); Px.rect(g, wx + 34, y + 49, 2, 5, new Color(0x6a4a24));
        }
        // pinto
        Px.box(g, x + 90, y + 50, 30, 36, new Color(0x5a3a28), new Color(0x2a1a14));
        for (int i = 0; i < 4; i++) Px.rect(g, x + 92 + i * 7, y + 52, 1, 33, new Color(0x4a2c20));
        Px.rect(g, x + 112, y + 68, 3, 3, Px.YELLOW);
        // hagdan
        for (int rail : new int[]{x + 92, x + 116}) Px.rect(g, rail, y + 96, 3, 36, new Color(0xb89a52));
        for (int i = 0; i < 6; i++) Px.rect(g, x + 92, y + 100 + i * 6, 27, 3, new Color(0x8a6a34));
        // bubong (nipa)
        Polygon roofO = new Polygon(new int[]{x - 8, x + 104, x + 216}, new int[]{y + 50, y - 12, y + 50}, 3);
        g.setColor(new Color(0x4a3a18)); g.fillPolygon(roofO);
        Polygon roof = new Polygon(new int[]{x - 5, x + 104, x + 213}, new int[]{y + 48, y - 8, y + 48}, 3);
        g.setColor(new Color(0xc9a24f)); g.fillPolygon(roof);
        for (int r = 0; r < 9; r++) {
            int yy = y - 4 + r * 6;
            double half = (yy - (y - 8)) * 109.0 / 56.0;
            g.setColor(r % 2 == 0 ? new Color(0xb08a3a) : new Color(0xd8b862));
            g.drawLine((int) (x + 104 - half), yy, (int) (x + 104 + half), yy);
            for (int k = 0; k < 18; k++) { int px = (int) (x + 104 - half) + 3 + (Px.hash(k, r + x) % (int) Math.max(4, half * 2 - 6)); Px.rect(g, px, yy + 1, 1, 4, new Color(0xa88335)); }
        }
        for (int i = 0; i < 28; i++) Px.rect(g, x - 5 + i * 8, y + 46 + (Px.hash(i, 1) % 4), 4, 4, new Color(0x9a7a30));    // palawit na dayami
        g.setColor(new Color(0xe0c46a)); g.drawLine(x + 104, y - 8, x - 2, y + 46);
        g.setColor(new Color(0x7a5a20)); g.drawLine(x + 104, y - 8, x + 210, y + 46);
        Px.rect(g, x + 99, y - 16, 3, 10, Px.DBROWN); Px.rect(g, x + 107, y - 16, 3, 10, Px.DBROWN);   // krus ng bubungan
        g.setColor(new Color(0, 0, 0, 55)); g.fillRect(x + 20, y + 46, 168, 4);
    }

    // ---------------------------------------------------------------- tindahan ni Cess
    static void store(Graphics2D g, int x, int y) {
        shadow(g, x + 2, y + 104, 190, 16, 56);
        // katawan
        Color wall = new Color(0x7ec8b0);
        Px.box(g, x + 6, y + 28, 176, 82, wall, new Color(0x2a5a50));
        for (int i = 0; i < 17; i++) Px.rect(g, x + 8 + i * 10, y + 30, 1, 78, Px.dk(wall, 0.12));
        Px.rect(g, x + 7, y + 29, 174, 2, Px.lt(wall, 0.4)); Px.rect(g, x + 7, y + 100, 174, 9, Px.dk(wall, 0.25));
        // bintanang pangbenta
        Px.box(g, x + 18, y + 48, 104, 44, new Color(0x2a2230), new Color(0x2a5a50));
        Color[] gc = {Px.RED, Px.SKYB, Px.YELLOW, Px.GREEN, Px.ORANGE, Px.WH, Px.PINKC};
        for (int r = 0; r < 3; r++) {
            Px.rect(g, x + 20, y + 62 + r * 11, 100, 2, Px.BROWN);
            for (int i = 0; i < 12; i++) { int c = (i + r * 3) % 7; Px.rect(g, x + 22 + i * 8, y + 52 + r * 11, 6, 9, gc[c]); Px.rect(g, x + 22 + i * 8, y + 52 + r * 11, 2, 9, Px.lt(gc[c], 0.4)); Px.rect(g, x + 22 + i * 8, y + 52 + r * 11, 6, 1, Px.dk(gc[c], 0.3)); }
        }
        for (int i = 0; i <= 13; i++) Px.rect(g, x + 18 + i * 8, y + 48, 1, 44, new Color(0x1a1c2c));   // rehas
        Px.rect(g, x + 18, y + 70, 104, 1, new Color(0x1a1c2c));
        // mostrador
        Px.box(g, x + 12, y + 92, 116, 12, Px.BROWN, Px.DBROWN); Px.rect(g, x + 13, y + 93, 114, 2, Px.lt(Px.BROWN, 0.35));
        for (int i = 0; i < 3; i++) { Px.ball(g, x + 20 + i * 18, y + 82, 10, 11, new Color(0xcfe8f0)); Px.rect(g, x + 22 + i * 18, y + 80, 6, 3, Px.RED); }   // garapon
        // pinto
        Px.box(g, x + 134, y + 50, 38, 58, new Color(0xe8c547), new Color(0x6a4a24));
        Px.box(g, x + 138, y + 54, 30, 50, new Color(0x2a2230), new Color(0x6a4a24));
        Px.rect(g, x + 140, y + 56, 26, 46, new Color(0x6a4a30)); Px.rect(g, x + 160, y + 80, 3, 3, Px.YELLOW);
        // yero (bubong)
        Polygon pr = new Polygon(new int[]{x - 4, x + 192, x + 176, x + 12}, new int[]{y + 32, y + 32, y + 4, y + 4}, 4);
        g.setColor(new Color(0x4a2a24)); g.fillPolygon(pr);
        pr = new Polygon(new int[]{x - 2, x + 190, x + 175, x + 13}, new int[]{y + 30, y + 30, y + 6, y + 6}, 4);
        g.setColor(new Color(0xb4533a)); g.fillPolygon(pr);
        for (int i = 0; i < 24; i++) { int px = x + 4 + i * 8; Px.rect(g, px, y + 7, 2, 23, new Color(0xcf6a48)); Px.rect(g, px + 3, y + 7, 1, 23, new Color(0x8f3f2c)); }
        for (int i = 0; i < 10; i++) Px.rect(g, x + 18 + (Px.hash(i, 9) % 150), y + 8 + (Px.hash(i, 11) % 20), 5, 3, new Color(0x7a3a2a));   // kalawang
        Px.rect(g, x - 2, y + 28, 192, 3, new Color(0x7a3a2a));
        // awning
        for (int i = 0; i < 12; i++) {
            Color c = (i % 2 == 0) ? Px.RED : Px.WH;
            Px.rect(g, x + 14 + i * 9, y + 34, 9, 12, c); Px.rect(g, x + 14 + i * 9, y + 34, 9, 1, Px.lt(c, 0.3));
            Px.oval(g, x + 14 + i * 9, y + 41, 9, 8, c);
        }
        Px.rect(g, x + 14, y + 33, 108, 1, Px.K);
        // karatula
        Px.box(g, x + 28, y + 8, 128, 18, new Color(0x29366f), Px.K);
        Px.rect(g, x + 29, y + 9, 126, 1, Px.lt(new Color(0x29366f), 0.4));
        Px.text(g, "TINDAHAN NI REINA", x + 30, y + 13, 1, Px.YELLOW);
        // mga crate ng softdrinks
        for (int i = 0; i < 3; i++) { Px.box(g, x + 128 - 6 + (i % 2) * 2, y + 100 - i * 8, 24, 8, new Color(0xe8c547), new Color(0x6a4a24)); for (int k = 0; k < 4; k++) Px.rect(g, x + 124 + k * 5 + (i % 2) * 2, y + 98 - i * 8, 3, 3, new Color(0x6a3a1a)); }
    }

    /** nakasabit na chichirya (animated) */
    static void packs(Graphics2D g, int x, int y, int t) {
        Px.rect(g, x, y, 90, 1, Px.K);
        Color[] c = {Px.RED, Px.YELLOW, Px.SKYB, Px.ORANGE, Px.LIME, Px.PINKC};
        for (int i = 0; i < 9; i++) {
            int px = x + 4 + i * 10;
            int sw = (int) Math.round(Math.sin(t * 0.07 + i * 0.7) * 2);
            Px.rect(g, px + sw / 2, y + 1, 1, 4, Px.GRAY);
            Px.box(g, px - 3 + sw, y + 5, 8, 11, c[i % 6], Px.dk(c[i % 6], 0.6));
            Px.rect(g, px - 2 + sw, y + 6, 2, 9, Px.lt(c[i % 6], 0.4)); Px.rect(g, px + sw, y + 9, 3, 3, Px.WH);
        }
    }

    // ---------------------------------------------------------------- beach
    static void bangka(Graphics2D g, int x, int y) {
        shadow(g, x - 6, y + 30, 150, 14, 60);
        // katig (outriggers)
        for (int s : new int[]{-1, 1}) {
            int ty = y + 6 + s * 22;
            Px.rect(g, x + 22, ty, 80, 4, new Color(0xc9a24f)); Px.rect(g, x + 22, ty, 80, 1, new Color(0xe8cf94)); Px.rect(g, x + 22, ty + 3, 80, 1, new Color(0x8a6a34));
            Px.rect(g, x + 44, Math.min(y + 12, ty), 3, Math.abs(ty - (y + 12)) + 4, new Color(0x8a6a34));
            Px.rect(g, x + 78, Math.min(y + 12, ty), 3, Math.abs(ty - (y + 12)) + 4, new Color(0x8a6a34));
        }
        // katawan
        Polygon hull = new Polygon(new int[]{x - 6, x + 30, x + 120, x + 146, x + 120, x + 30}, new int[]{y + 12, y + 2, y + 2, y + 12, y + 24, y + 24}, 6);
        g.setColor(new Color(0x2a3a5a)); g.fillPolygon(hull);
        Polygon hull2 = new Polygon(new int[]{x - 2, x + 31, x + 119, x + 141, x + 119, x + 31}, new int[]{y + 12, y + 4, y + 4, y + 12, y + 22, y + 22}, 6);
        g.setColor(new Color(0xf4f4f4)); g.fillPolygon(hull2);
        Px.rect(g, x + 8, y + 12, 124, 4, new Color(0x3b5dc9)); Px.rect(g, x + 8, y + 16, 124, 5, new Color(0xb13e53));
        Px.rect(g, x + 30, y + 4, 90, 2, Px.LGRAY); Px.rect(g, x + 30, y + 5, 90, 1, Px.WH);
        Px.rect(g, x + 60, y + 6, 24, 5, new Color(0x6a4a24));
        Px.rect(g, x + 100, y - 14, 3, 18, new Color(0xc9a24f));     // palo
        Px.rect(g, x + 103, y - 12, 14, 9, new Color(0xe8d8b0)); Px.rect(g, x + 103, y - 12, 14, 1, Px.WH);
    }

    static void nipaHut(Graphics2D g, int x, int y, int t) {
        shadow(g, x - 6, y + 52, 124, 14, 58);
        for (int px : new int[]{x + 4, x + 98}) for (int py : new int[]{y + 38, y + 56}) {
            Px.rect(g, px, py - 38, 6, 40, new Color(0xb89a52)); Px.rect(g, px, py - 38, 2, 40, new Color(0xd8bc6a));
        }
        Px.box(g, x + 2, y + 34, 106, 8, new Color(0xa07a40), Px.DBROWN);
        for (int i = 0; i < 12; i++) Px.rect(g, x + 4 + i * 9, y + 36, 1, 6, Px.DBROWN);
        // duyan
        int sw = (int) Math.round(Math.sin(t * 0.05) * 2);
        g.setColor(new Color(0xd9534f)); g.fillPolygon(new int[]{x + 14, x + 96, x + 80, x + 30}, new int[]{y + 26, y + 26, y + 34 + sw, y + 34 + sw}, 4);
        Px.rect(g, x + 20, y + 28, 70, 2, new Color(0xff8a8a)); Px.rect(g, x + 14, y + 22, 3, 6, Px.WH); Px.rect(g, x + 94, y + 22, 3, 6, Px.WH);
        // bubong
        Polygon rp = new Polygon(new int[]{x - 14, x + 56, x + 126}, new int[]{y + 16, y - 24, y + 16}, 3);
        g.setColor(new Color(0x4a3a18)); g.fillPolygon(rp);
        rp = new Polygon(new int[]{x - 11, x + 56, x + 123}, new int[]{y + 14, y - 20, y + 14}, 3);
        g.setColor(new Color(0xc9a24f)); g.fillPolygon(rp);
        for (int r = 0; r < 6; r++) {
            int yy = y - 14 + r * 6;
            double half = (yy - (y - 20)) * 67.0 / 34.0;
            g.setColor(r % 2 == 0 ? new Color(0xb08a3a) : new Color(0xd8b862));
            g.drawLine((int) (x + 56 - half), yy, (int) (x + 56 + half), yy);
        }
        for (int i = 0; i < 16; i++) Px.rect(g, x - 11 + i * 8, y + 12 + (Px.hash(i, 4) % 3), 4, 4, new Color(0x9a7a30));
    }

    static void umbrella(Graphics2D g, int x, int y, Color c, int t) {
        shadow(g, x - 16, y - 2, 40, 10, 44);
        Px.rect(g, x - 1, y - 28, 3, 28, new Color(0xe0e0e8));
        for (int i = 0; i < 7; i++) {
            int w = 28 - Math.abs(i - 3) * 2 - (i == 0 || i == 6 ? 0 : 0);
            Color cc = (i % 2 == 0) ? c : Px.WH;
            Px.rect(g, x - 14 + i * 4, y - 36 + Math.abs(i - 3) * 2, 4, 10 - Math.abs(i - 3), cc);
            Px.rect(g, x - 14 + i * 4, y - 36 + Math.abs(i - 3) * 2, 4, 1, Px.lt(cc, 0.35));
        }
        Px.rect(g, x - 14, y - 27, 28, 2, Px.dk(c, 0.3));
        Px.rect(g, x - 1, y - 40, 3, 4, new Color(0xe0e0e8));
        // banig
        Px.box(g, x - 22, y + 4, 44, 20, new Color(0xe86a6a), Px.dk(new Color(0xe86a6a), 0.5));
        for (int i = 0; i < 7; i++) Px.rect(g, x - 21 + i * 6, y + 5, 3, 18, Px.lt(new Color(0xe86a6a), 0.25));
    }

    static void boulderTide(Graphics2D g, int x, int y) {
        rock(g, x, y, 26, 18); rock(g, x + 20, y + 6, 18, 13); rock(g, x - 10, y + 8, 14, 10);
    }

    static void shell(Graphics2D g, int x, int y, int kind, int t) {
        if (kind == 0) { // starfish
            Px.rect(g, x - 1, y - 4, 3, 9, Px.ORANGE); Px.rect(g, x - 4, y - 1, 9, 3, Px.ORANGE); Px.rect(g, x - 2, y - 2, 5, 5, Px.lt(Px.ORANGE, 0.2)); Px.rect(g, x, y, 1, 1, Px.YELLOW);
        } else {
            Px.oval(g, x - 3, y - 3, 7, 6, Px.PINKC); Px.rect(g, x - 1, y - 3, 1, 5, Px.lt(Px.PINKC, 0.5)); Px.rect(g, x + 1, y - 2, 1, 4, Px.dk(Px.PINKC, 0.2));
        }
        if ((t / 20 + x) % 7 == 0) { Px.rect(g, x + 3, y - 5, 1, 3, Px.WH); Px.rect(g, x + 2, y - 4, 3, 1, Px.WH); }
    }

    static void clothesline(Graphics2D g, int x, int y, int t) {
        Px.rect(g, x, y - 36, 3, 38, Px.DBROWN); Px.rect(g, x + 86, y - 36, 3, 38, Px.DBROWN);
        wire(g, x + 2, y - 33, x + 87, y - 33, 4, new Color(0x8a8a9a));
        Color[] c = {new Color(0xf4f4f4), new Color(0x41a6f6), new Color(0xffcd75), new Color(0xff77a8)};
        int[] w = {10, 14, 9, 12};
        int px = x + 8;
        for (int i = 0; i < 4; i++) {
            int sw = (int) Math.round(Math.sin(t * 0.08 + i) * 2);
            int h = 14 + (i % 2) * 4;
            Px.rect(g, px, y - 33, 2, 3, Px.DBROWN);
            Px.rect(g, px - 2 + sw / 2, y - 31, w[i], h, c[i]); Px.rect(g, px - 2 + sw / 2, y - 31, 2, h, Px.lt(c[i], 0.35)); Px.rect(g, px - 2 + sw / 2 + w[i] - 3, y - 31, 3, h, Px.dk(c[i], 0.25));
            Px.rect(g, px - 2 + sw, y - 31 + h, w[i], 1, Px.dk(c[i], 0.4));
            px += w[i] + 6;
        }
    }

    // ================================================================= MGA BAGONG PROPS
    /** bahay ng kapitbahay (150 x 120). variant 0..3 = ibang kulay */
    static void house2(Graphics2D g, int x, int y, int variant) {
        Color[] wall = {new Color(0xe8d8b0), new Color(0xa8d0e8), new Color(0xe8a8a8), new Color(0xb8e0b0)};
        Color[] roof = {new Color(0x8a4a3a), new Color(0x5a6a8a), new Color(0x6a5a4a), new Color(0x7a3a3a)};
        Color w = wall[variant & 3], r = roof[variant & 3];
        shadow(g, x + 4, y + 108, 150, 14, 55);
        Px.box(g, x + 6, y + 40, 138, 72, w, Px.dk(w, 0.55));
        for (int j = 0; j < 72; j += 12) Px.rect(g, x + 7, y + 41 + j, 136, 1, Px.dk(w, 0.14));
        Px.rect(g, x + 7, y + 41, 136, 3, Px.lt(w, 0.3));
        g.setColor(Px.dk(r, 0.5)); g.fillPolygon(new int[]{x - 4, x + 154, x + 128, x + 22}, new int[]{y + 46, y + 46, y + 4, y + 4}, 4);
        g.setColor(r); g.fillPolygon(new int[]{x - 2, x + 152, x + 127, x + 24}, new int[]{y + 44, y + 44, y + 6, y + 6}, 4);
        for (int i = 0; i < 7; i++) { int rx = x + 6 + i * 20; Px.rect(g, rx, y + 8 + (i % 2), 2, 36 - (i % 2), Px.dk(r, 0.25)); }
        Px.rect(g, x - 2, y + 42, 154, 4, Px.dk(r, 0.4)); Px.rect(g, x + 24, y + 4, 104, 3, Px.lt(r, 0.35));
        Px.box(g, x + 62, y + 66, 26, 46, new Color(0x6a4a2a), Px.K); Px.rect(g, x + 66, y + 70, 18, 18, new Color(0x8a6a3a)); Px.rect(g, x + 80, y + 90, 3, 3, Px.YELLOW);
        for (int sx : new int[]{x + 16, x + 104}) {
            Px.box(g, sx, y + 58, 30, 26, new Color(0x2a3a5a), Px.K); Px.rect(g, sx + 3, y + 61, 11, 20, new Color(0xcdeeff)); Px.rect(g, sx + 16, y + 61, 11, 20, new Color(0x9ad6ff));
            Px.rect(g, sx - 3, y + 58, 4, 26, Px.dk(w, 0.4)); Px.rect(g, sx + 29, y + 58, 4, 26, Px.dk(w, 0.4));
            Px.rect(g, sx - 2, y + 84, 34, 5, new Color(0x7a5a38)); Px.rect(g, sx, y + 80, 6, 5, new Color(0x3a8f40)); Px.rect(g, sx + 10, y + 81, 5, 4, Px.PINKC); Px.rect(g, sx + 20, y + 80, 6, 5, new Color(0x4aa347));
        }
        Px.rect(g, x + 56, y + 112, 38, 4, new Color(0x9a9aa4)); Px.rect(g, x + 50, y + 116, 50, 3, new Color(0x7a7a84));
    }

    /** kariton ng tusok-tusok ni Manong Reggie (gumagalaw ang usok) */
    static void cart(Graphics2D g, int x, int y, int t) {
        shadow(g, x - 38, y - 2, 80, 10, 60);
        Px.rect(g, x - 34, y - 6, 4, 8, Px.DBROWN); Px.rect(g, x + 28, y - 6, 4, 8, Px.DBROWN);
        Px.box(g, x - 36, y - 34, 74, 30, new Color(0xc9a24f), Px.DBROWN); Px.rect(g, x - 34, y - 32, 70, 3, new Color(0xe8c870));
        Px.box(g, x - 32, y - 52, 40, 20, new Color(0xcdeeff), Px.GRAY); Px.rect(g, x - 30, y - 50, 36, 4, new Color(0xf0fbff));
        for (int i = 0; i < 6; i++) { Px.ball(g, x - 28 + i * 6, y - 42, 5, 5, i % 2 == 0 ? new Color(0xd9a05a) : new Color(0xe8c070)); }
        Px.box(g, x + 12, y - 44, 22, 14, new Color(0x2a2a30), Px.K); Px.oval(g, x + 14, y - 46, 18, 6, new Color(0x7a3a1a));
        for (int i = 0; i < 4; i++) Px.rect(g, x + 15 + i * 4, y - 49, 1, 5, Px.LGRAY);
        for (int i = 0; i < 3; i++) { int sy = y - 56 - ((t / 3 + i * 9) % 22); Px.rect(g, x + 18 + i * 5 + (int) (Math.sin(t * 0.1 + i) * 2), sy, 2, 3, new Color(255, 255, 255, Math.max(0, 150 - ((t / 3 + i * 9) % 22) * 7))); }
        Px.rect(g, x - 2, y - 82, 2, 32, Px.DBROWN);
        g.setColor(new Color(0xd9453b)); g.fillPolygon(new int[]{x - 44, x + 40, x + 22, x - 26}, new int[]{y - 74, y - 74, y - 90, y - 90}, 4);
        for (int i = 0; i < 4; i++) { g.setColor(i % 2 == 0 ? new Color(0xf4f4f4) : new Color(0xd9453b)); g.fillPolygon(new int[]{x - 44 + i * 21, x - 44 + (i + 1) * 21, x - 26 + (i + 1) * 11, x - 26 + i * 11}, new int[]{y - 74, y - 74, y - 90, y - 90}, 4); }
        Px.text(g, "TUSOK-TUSOK", x - 30, y - 28, 1, Px.WH);
        Px.rect(g, x - 36, y - 6, 74, 4, Px.DBROWN);
    }

    static void bench(Graphics2D g, int x, int y) {
        shadow(g, x - 2, y + 10, 52, 8, 50);
        Px.box(g, x, y - 4, 48, 8, new Color(0x9a7040), Px.DBROWN); Px.rect(g, x, y - 12, 48, 6, new Color(0x8a6030)); Px.rect(g, x + 4, y + 4, 4, 9, Px.DBROWN); Px.rect(g, x + 40, y + 4, 4, 9, Px.DBROWN);
    }

    static void haystack(Graphics2D g, int x, int y) {
        shadow(g, x - 20, y + 2, 44, 8, 55);
        g.setColor(new Color(0xc9a24f)); g.fillOval(x - 20, y - 26, 40, 32);
        g.setColor(new Color(0xe8c870)); g.fillOval(x - 16, y - 24, 22, 14);
        for (int i = 0; i < 7; i++) Px.rect(g, x - 14 + i * 5, y - 20 + (i % 3) * 5, 1, 12, new Color(0x9a7a30));
    }

    static void scarecrow(Graphics2D g, int x, int y, int t) {
        Px.rect(g, x - 1, y - 40, 3, 42, Px.DBROWN); Px.rect(g, x - 18, y - 32 + (int) (Math.sin(t * 0.05) * 1), 36, 3, Px.DBROWN);
        Px.box(g, x - 8, y - 56, 16, 16, new Color(0xe8d8a8), Px.DBROWN); Px.rect(g, x - 4, y - 51, 2, 2, Px.K); Px.rect(g, x + 2, y - 51, 2, 2, Px.K); Px.rect(g, x - 3, y - 46, 6, 1, Px.K);
        Px.rect(g, x - 12, y - 60, 24, 5, new Color(0xc9a24f)); Px.rect(g, x - 7, y - 66, 14, 7, new Color(0xc9a24f));
        Px.box(g, x - 8, y - 38, 16, 18, new Color(0xb13e53), Px.DBROWN);
    }

    /** arko ng barangay */
    static void arch(Graphics2D g, int x, int y, String text) {
        Px.box(g, x - 120, y - 70, 10, 74, new Color(0xe8e8f0), Px.GRAY); Px.box(g, x + 110, y - 70, 10, 74, new Color(0xe8e8f0), Px.GRAY);
        Px.box(g, x - 126, y - 98, 252, 34, new Color(0x2a6a3a), Px.K);
        Px.rect(g, x - 124, y - 96, 248, 3, new Color(0x6fbf4f)); Px.rect(g, x - 124, y - 68, 248, 3, new Color(0x1a4a2a));
        Px.textC(g, "MALIGAYANG PAGDATING SA", x, y - 92, 1, Px.YELLOW);
        Px.textC(g, text, x, y - 80, 2, Px.WH);
    }

    static void hoopHint(Graphics2D g, int x, int y) { Px.rect(g, x, y, 2, 2, Px.WH); }

    static void kural(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0x6a5030)); g.fillRect(x + 4, y + 4, w - 8, h - 8);
        for (int j = y + 6; j < y + h - 6; j += 4) for (int i = x + 6; i < x + w - 6; i += 4) if (Px.hash(i, j) % 5 == 0) Px.rect(g, i, j, 3, 2, new Color(0x4a3a20));
        for (int i = x; i <= x + w; i += 16) { Px.box(g, i, y, 5, 22, new Color(0x9a7040), Px.DBROWN); Px.box(g, i, y + h - 18, 5, 22, new Color(0x9a7040), Px.DBROWN); }
        for (int j = y; j <= y + h; j += 16) { Px.box(g, x, j, 5, 22, new Color(0x9a7040), Px.DBROWN); Px.box(g, x + w - 5, j, 5, 22, new Color(0x9a7040), Px.DBROWN); }
        Px.rect(g, x, y + 8, w, 3, Px.DBROWN); Px.rect(g, x, y + h - 10, w, 3, Px.DBROWN);
    }
}
