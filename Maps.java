import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

/** Game maps: detailed terrain painted once into a background image. */
final class Maps {
    private Maps() { }

    static final int T_MANGO = 0, T_TREE = 1, T_PALM = 2, T_BUSH = 3, T_FLOWER = 4, T_CHICK = 5, T_ROOSTER = 6, T_CRAB = 7, T_GULL = 8,
        T_CLOTH = 9, T_CAT = 10, T_SHELL = 11, T_STAR = 12, T_PACKS = 13, T_CARABAO = 14, T_CART = 15, T_SCARE = 16;

    static class Exit {
        final Rectangle r; final String to; final int sx, sy, dir;
        Exit(int x, int y, int w, int h, String to, int sx, int sy, int dir) { r = new Rectangle(x, y, w, h); this.to = to; this.sx = sx; this.sy = sy; this.dir = dir; }
    }

    static class Prop {
        final int kind, x, y, seed;
        Prop(int kind, int x, int y, int seed) { this.kind = kind; this.x = x; this.y = y; this.seed = seed; }
    }

    static class GameMap {
        String id, name; int w, h; boolean indoor;
        BufferedImage bg;
        final List<Rectangle> solids = new ArrayList<>();
        final List<Exit> exits = new ArrayList<>();
        final List<Prop> props = new ArrayList<>();
        final Map<String, int[]> spot = new HashMap<>();
        BiPredicate<Double, Double> extraBlock;
        int minX = 16, maxX, minY = 100, maxY;
        final List<Rectangle> waterRects = new ArrayList<>();
    }

    // ================================================================= painters
    static final Color[] GR = {new Color(0x2f7a3a), new Color(0x3a8f40), new Color(0x4aa347), new Color(0x5fb852), new Color(0x76c862)};

    static BufferedImage img(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); }

    static void grassField(Graphics2D g, int x0, int y0, int w, int h, int seed) {
        for (int y = y0; y < y0 + h; y += 4) for (int x = x0; x < x0 + w; x += 4) {
            double n = 0.55 * Px.noise(x / 70.0 + seed, y / 70.0) + 0.45 * Px.noise(x / 19.0, y / 19.0 + seed);
            double f = n * 4.4; int i0 = (int) Math.floor(f); double fr = f - i0;
            int i = Math.min(4, i0 + (fr * 16 > Px.BAYER[(y >> 2) & 3][(x >> 2) & 3] ? 1 : 0));
            Px.rect(g, x, y, 4, 4, GR[Px.clampI(i, 0, 4)]);
        }
        for (int y = y0; y < y0 + h; y += 8) for (int x = x0; x < x0 + w; x += 8) {
            int hh = Px.hash(x + seed, y);
            if (hh % 7 == 0) { Color d = Px.dk(GR[1], 0.3), l = Px.lt(GR[4], 0.2); int bx = x + hh % 5, by = y + (hh / 7) % 5;
                Px.rect(g, bx, by + 2, 1, 3, d); Px.rect(g, bx + 2, by + 1, 1, 4, l); Px.rect(g, bx + 4, by + 2, 1, 3, d); }
            if (hh % 53 == 5) { Color[] fc = {Px.YELLOW, Px.PINKC, Px.WH, new Color(0xb78cff)}; Color c = fc[(hh / 53) % 4]; Px.rect(g, x + 3, y + 3, 2, 2, c); Px.rect(g, x + 3, y + 5, 1, 2, GR[1]); }
        }
    }

    static double segDist(double px, double py, int[] s) {
        double dx = s[2] - s[0], dy = s[3] - s[1], l2 = dx * dx + dy * dy;
        double t = l2 == 0 ? 0 : Px.clamp(((px - s[0]) * dx + (py - s[1]) * dy) / l2, 0, 1);
        return Math.hypot(px - (s[0] + t * dx), py - (s[1] + t * dy));
    }

    /** dirt path made of segments {x1,y1,x2,y2,width} */
    static void path(Graphics2D g, int[][] segs, Color a, Color b, int seed) {
        for (int[] s : segs) {
            int pad = s[4] / 2 + 14;
            int x0 = Math.min(s[0], s[2]) - pad, x1 = Math.max(s[0], s[2]) + pad, y0 = Math.min(s[1], s[3]) - pad, y1 = Math.max(s[1], s[3]) + pad;
            x0 &= ~3; y0 &= ~3;
            for (int y = Math.max(0, y0); y < y1; y += 2) for (int x = Math.max(0, x0); x < x1; x += 2) {
                double d = segDist(x + 1, y + 1, s), e = (Px.noise(x / 9.0 + seed, y / 9.0) - 0.5) * 7, half = s[4] / 2.0 + e;
                if (d < half) {
                    double n = Px.noise(x / 6.0, y / 6.0 + seed);
                    Color c = n > 0.62 ? b : (n < 0.3 ? Px.dk(a, 0.1) : a);
                    Px.rect(g, x, y, 2, 2, c);
                    int hh = Px.hash(x, y + seed);
                    if (hh % 41 == 0) Px.rect(g, x, y, 2, 1, Px.lt(a, 0.5));
                    if (hh % 57 == 3) Px.rect(g, x, y, 1, 1, Px.dk(b, 0.4));
                } else if (d < half + 5 && (Px.BAYER[(y >> 1) & 3][(x >> 1) & 3] < (1 - (d - half) / 5.0) * 16)) {
                    Px.rect(g, x, y, 2, 2, Px.dk(a, 0.25));
                }
            }
        }
    }

    static void sandField(Graphics2D g, int x0, int y0, int w, int h, int seed) {
        Color[] sc = {Px.SAND3, Px.SAND2, Px.SAND1, Px.lt(Px.SAND1, 0.35)};
        for (int y = y0; y < y0 + h; y += 4) for (int x = x0; x < x0 + w; x += 4) {
            double n = 0.6 * Px.noise(x / 80.0 + seed, y / 50.0) + 0.4 * Px.noise(x / 17.0, y / 17.0);
            double f = n * 3.4; int i0 = (int) Math.floor(f); double fr = f - i0;
            int i = Math.min(3, i0 + (fr * 16 > Px.BAYER[(y >> 2) & 3][(x >> 2) & 3] ? 1 : 0));
            Px.rect(g, x, y, 4, 4, sc[Px.clampI(i, 0, 3)]);
            if (Math.sin((y + Px.noise(x / 40.0, y / 40.0) * 30) / 5.0) > 0.82) Px.rect(g, x, y, 4, 1, Px.dk(sc[1], 0.1));
        }
        for (int y = y0; y < y0 + h; y += 6) for (int x = x0; x < x0 + w; x += 6) {
            int hh = Px.hash(x + seed, y);
            if (hh % 9 == 0) Px.rect(g, x + hh % 5, y + (hh / 9) % 5, 1, 1, Px.dk(Px.SAND3, 0.25));
            if (hh % 23 == 4) Px.rect(g, x + hh % 5, y + (hh / 9) % 5, 2, 1, Px.WH);
        }
    }

    static void planks(Graphics2D g, int x, int y, int w, int h, Color base) {
        int row = 0;
        for (int yy = y; yy < y + h; yy += 12, row++) {
            for (int xx = x; xx < x + w + 64; xx += 64) {
                int off = (row % 2) * 32;
                int px = xx - off, pw = 64;
                Color c = Px.lerpC(base, Px.dk(base, 0.25), Px.rnd01(xx + row, yy) * 0.7);
                int cl = Math.max(px, x), cr = Math.min(px + pw, x + w);
                if (cr <= cl) continue;
                Px.rect(g, cl, yy, cr - cl, 12, c);
                Px.rect(g, cl, yy, cr - cl, 1, Px.lt(c, 0.25)); Px.rect(g, cl, yy + 11, cr - cl, 1, Px.dk(c, 0.5));
                if (px >= x) Px.rect(g, px, yy, 1, 12, Px.dk(c, 0.55));
                for (int k = 0; k < 3; k++) Px.rect(g, cl + 6 + (Px.hash(xx + k, yy) % Math.max(1, cr - cl - 14)), yy + 3 + k * 3, 8 + k * 3, 1, Px.dk(c, 0.18));
            }
        }
    }

    static void sawali(Graphics2D g, int x, int y, int w, int h) {
        for (int j = 0; j < h; j += 4) for (int i = 0; i < w; i += 4) {
            int c = ((i + j) / 4) % 2;
            Px.rect(g, x + i, y + j, 4, 4, c == 0 ? new Color(0xd6b878) : new Color(0xe8d095));
            Px.rect(g, x + i, y + j, 4, 1, new Color(0xbf9a58));
        }
        for (int i = 0; i < w; i += 80) { Px.rect(g, x + i, y, 5, h, new Color(0xa8863f)); Px.rect(g, x + i, y, 2, h, new Color(0xc9a85a)); }
        Px.rect(g, x, y, w, 3, new Color(0x7a5a28)); Px.rect(g, x, y + h - 4, w, 4, new Color(0x7a5a28));
    }

    static void glowDisc(Graphics2D g, int cx, int cy, int r, Color c, int a) {
        for (int i = 5; i >= 1; i--) { g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), a / 5)); int rr = r * i / 5; g.fillOval(cx - rr, cy - rr, rr * 2, rr * 2); }
    }

    static void tree(GameMap m, int kind, int x, int y, int seed) {
        m.props.add(new Prop(kind, x, y, seed));
        m.solids.add(new Rectangle(x - 6, y - 5, 12, 8));
    }


    /** kalat-kalat na puno/halaman na umiiwas sa daan at gusali */
    static void scatter(GameMap m, int[][] segs, java.util.List<Rectangle> avoid, int count, int seed, int[] kinds, int minDist, boolean solid) {
        int placed = 0;
        for (int i = 0; i < count * 25 && placed < count; i++) {
            int h = Px.hash(i * 31 + seed, seed * 7 + 3), h2 = Px.hash(i * 17 + seed * 3, i + seed);
            int x = 24 + (h & 0xffff) % (m.w - 48), y = m.minY + 20 + (h2 & 0xffff) % (m.h - m.minY - 60);
            boolean ok = true;
            for (int[] s : segs) if (segDist(x, y, s) < s[4] / 2.0 + 24) { ok = false; break; }
            if (ok) for (Rectangle r : avoid) if (r.contains(x, y)) { ok = false; break; }
            if (ok) for (Prop p : m.props) if (Math.hypot(p.x - x, p.y - y) < minDist) { ok = false; break; }
            if (!ok) continue;
            int kind = kinds[(h >>> 4) % kinds.length];
            if (solid) tree(m, kind, x, y, h & 255); else m.props.add(new Prop(kind, x, y, h & 255));
            placed++;
        }
    }

    static void ricePaddy(Graphics2D g, int x, int y, int w, int h, int stage, int seed) {
        Color water = new Color(0x6a8a6a), mud = new Color(0x5a4a30);
        for (int yy = y; yy < y + h; yy += 4) for (int xx = x; xx < x + w; xx += 4) {
            double n = Px.noise(xx / 25.0 + seed, yy / 25.0);
            Px.rect(g, xx, yy, 4, 4, Px.lerpC(mud, water, n * 0.8));
        }
        Color[] cols = stage == 0 ? new Color[]{new Color(0x8fd45a), new Color(0xa7f070)} : (stage == 1 ? new Color[]{new Color(0x4aa347), new Color(0x5fb852)} : new Color[]{new Color(0xd9b84a), new Color(0xe8cc6a)});
        for (int yy = y + 6; yy < y + h - 4; yy += 8) for (int xx = x + 4; xx < x + w - 4; xx += 7) {
            int hh = Px.hash(xx + seed, yy);
            int px = xx + hh % 3, py = yy + (hh / 3) % 3;
            Color c = cols[hh % 2];
            Px.rect(g, px, py, 1, 5, Px.dk(c, 0.3)); Px.rect(g, px + 1, py - 1, 1, 6, c); Px.rect(g, px + 2, py, 1, 5, Px.lt(c, 0.2));
            if (stage == 2 && hh % 3 == 0) Px.rect(g, px + 1, py - 2, 2, 2, new Color(0xf2dc7a));
        }
        Px.rect(g, x, y, w, 2, new Color(0x4a3a20)); Px.rect(g, x, y + h - 2, w, 2, new Color(0x4a3a20)); Px.rect(g, x, y, 2, h, new Color(0x4a3a20)); Px.rect(g, x + w - 2, y, 2, h, new Color(0x4a3a20));
    }

    // ================================================================= VILLAGE
    static GameMap village() {
        GameMap m = new GameMap();
        m.id = "village"; m.name = "BARANGAY MAY BITAW"; m.w = 2800; m.h = 1700; m.maxX = m.w - 16; m.maxY = m.h - 24;
        m.bg = img(m.w, m.h);
        Graphics2D g = m.bg.createGraphics();
        grassField(g, 0, 0, m.w, m.h, 3);
        // daan
        int[][] segs = {
            {254, 196, 254, 440, 44}, {254, 440, 2780, 440, 46}, {700, 440, 700, 262, 40}, {1086, 440, 1086, 270, 40},
            {760, 440, 760, 560, 40}, {120, 440, 254, 440, 40}, {400, 440, 400, 330, 30}, {254, 262, 520, 262, 30},
            {254, 440, 254, 1560, 44}, {254, 1000, 2000, 1000, 40}, {700, 1000, 700, 1560, 40}, {1400, 440, 1400, 1000, 40},
            {2000, 440, 2000, 1000, 40}, {2000, 440, 2000, 170, 40}, {2500, 440, 2500, 120, 38}, {1150, 1000, 1150, 1300, 34},
            {1650, 1000, 1650, 1250, 34}, {1880, 440, 1880, 520, 30}
        };
        path(g, segs, Px.DIRT1, Px.DIRT2, 1);
        // plasa (basketball / patintero court)
        int cx = 560, cy = 520, cw = 440, ch = 250;
        for (int y = cy; y < cy + ch; y += 4) for (int x = cx; x < cx + cw; x += 4) {
            double n = Px.noise(x / 30.0, y / 30.0);
            Px.rect(g, x, y, 4, 4, n > 0.6 ? new Color(0xa9aab0) : (n < 0.3 ? new Color(0x8f9096) : new Color(0x9c9da3)));
            if (Px.hash(x, y) % 97 == 0) Px.rect(g, x, y, 4, 1, new Color(0x6e6f76));
        }
        Px.rect(g, cx - 3, cy - 3, cw + 6, 3, new Color(0x6a6a72)); Px.rect(g, cx - 3, cy + ch, cw + 6, 3, new Color(0x6a6a72));
        Px.rect(g, cx - 3, cy, 3, ch, new Color(0x6a6a72)); Px.rect(g, cx + cw, cy, 3, ch, new Color(0x6a6a72));
        g.setColor(new Color(255, 255, 255, 215));
        g.setStroke(new BasicStroke(2f));
        g.drawRect(cx + 20, cy + 20, cw - 40, ch - 40);
        for (int i = 1; i < 4; i++) g.drawLine(cx + 20, cy + 20 + i * (ch - 40) / 4, cx + cw - 20, cy + 20 + i * (ch - 40) / 4);
        g.drawLine(cx + cw / 2, cy + 20, cx + cw / 2, cy + ch - 20);
        g.drawOval(cx + 40, cy + ch - 70, 46, 24);
        g.setStroke(new BasicStroke(1f));
        Px.rect(g, cx + 50, cy + ch - 66, 12, 16, Px.LGRAY); Px.rect(g, cx + 50, cy + ch - 62, 12, 6, Px.RED);
        Px.rect(g, cx + cw - 32, cy + 30, 4, 40, new Color(0x3a3a46)); Px.rect(g, cx + cw - 44, cy + 10, 28, 22, Px.WH); Px.rect(g, cx + cw - 44, cy + 10, 28, 2, Px.LGRAY);
        Px.rect(g, cx + cw - 38, cy + 20, 16, 10, new Color(0xd24a3a)); Px.rect(g, cx + cw - 36, cy + 30, 12, 6, new Color(0xe8e8f0));
        m.solids.add(new Rectangle(cx + cw - 36, cy + 56, 12, 10));
        Px.text(g, "PLASA NI JOEM", cx + 160, cy + 6, 1, new Color(255, 255, 255, 140));
        // gusali
        Props.bahayKubo(g, 150, 50);
        Props.store(g, 600, 108);
        piso(g, 1000, 110);
        m.solids.add(new Rectangle(156, 96, 204, 86));
        m.solids.add(new Rectangle(606, 150, 184, 80));
        m.solids.add(new Rectangle(1008, 158, 184, 86));
        m.exits.add(new Maps.Exit(240, 190, 30, 14, "house", 320, 316, 1));
        m.exits.add(new Maps.Exit(1088, 244, 28, 14, "pisonet", 320, 316, 1));
        // bakod ng bakuran
        Props.fence(g, 116, 292, 15); Props.fence(g, 286, 292, 14);
        m.solids.add(new Rectangle(116, 284, 120, 10)); m.solids.add(new Rectangle(286, 284, 112, 10));
        // manukan
        Px.box(g, 44, 150, 78, 44, new Color(0xb89a52), Px.DBROWN);
        for (int i = 0; i < 8; i++) Px.rect(g, 46 + i * 9, 152, 2, 40, new Color(0x8a6a34));
        Px.rect(g, 40, 140, 86, 12, new Color(0xc9a24f)); Px.rect(g, 40, 150, 86, 3, new Color(0x7a5a20)); Px.rect(g, 66, 168, 24, 24, new Color(0x2a2230));
        m.solids.add(new Rectangle(44, 170, 78, 24));
        // poso
        Px.ball(g, 470, 350, 40, 22, new Color(0x7a8494)); Px.rect(g, 480, 300, 5, 54, new Color(0x4a4a58)); Px.rect(g, 470, 298, 28, 6, new Color(0x4a4a58)); Px.rect(g, 496, 300, 10, 4, new Color(0x4a4a58));
        Px.rect(g, 481, 300, 1, 54, Px.LGRAY); Px.oval(g, 478, 338, 12, 7, new Color(0x2b7fd0));
        m.solids.add(new Rectangle(466, 340, 44, 18));
        // ---- SAPA sa timog (maliit na ilog) at tulay
        for (int y = 1634; y < 1700; y += 4) for (int x = 0; x < m.w; x += 4) {
            double w = Px.noise(x / 40.0, y / 14.0);
            Px.rect(g, x, y, 4, 4, Px.lerpC(new Color(0x2f86c8), new Color(0x4fb4e0), w));
            if (y < 1640) Px.rect(g, x, y, 4, 4, Px.lerpC(new Color(0x7a6a44), new Color(0x4aa347), 0.5));
        }
        m.waterRects.add(new Rectangle(0, 1640, m.w, 60)); m.solids.add(new Rectangle(0, 1644, m.w, 56));
        // mga poste at kable
        int[][] poles = {{380, 424}, {860, 424}, {1230, 424}, {1700, 424}, {2150, 424}, {2600, 424}};
        for (int i = 0; i < poles.length - 1; i++) {
            Props.wire(g, poles[i][0] - 12, poles[i][1] - 70, poles[i + 1][0] - 12, poles[i + 1][1] - 70, 8, new Color(0x1a1c2c));
            Props.wire(g, poles[i][0] + 12, poles[i][1] - 70, poles[i + 1][0] + 12, poles[i + 1][1] - 70, 8, new Color(0x1a1c2c));
            Props.wire(g, poles[i][0], poles[i][1] - 60, poles[i + 1][0], poles[i + 1][1] - 60, 10, new Color(0x1a1c2c));
        }
        for (int[] p : poles) { Props.pole(g, p[0], p[1]); m.solids.add(new Rectangle(p[0] - 4, p[1] - 4, 8, 6)); }
        for (int[] l : new int[][]{{296, 392}, {670, 464}, {1180, 464}, {1560, 464}, {1960, 392}, {2300, 464}, {260, 1060}, {740, 1060}}) Props.lamp(g, l[0], l[1], false, 0);
        // bangko, karatula
        Px.box(g, 910, 506, 44, 12, new Color(0x9a7040), Px.DBROWN); Px.rect(g, 914, 518, 4, 8, Px.DBROWN); Px.rect(g, 946, 518, 4, 8, Px.DBROWN);
        Props.sign(g, 2700, 400, "BEACH >>");
        Props.sign(g, 290, 478, "BAHAY");
        Props.sign(g, 300, 1520, "<< BUKID");
        Props.sign(g, 740, 1520, "SAPA >>");
        Props.sign(g, 2440, 160, "GUBAT ^");
        Props.sign(g, 1110, 470, "PISO NET");
        Props.rock(g, 1260, 560, 22, 14); Props.rock(g, 90, 620, 18, 12);
        Props.flowerPatch(g, 166, 262, 60, 0, 4); Props.flowerPatch(g, 306, 262, 70, 0, 9);
        // ---- LOLO JHOLO sa tindahan: bangko
        Props.bench(g, 612, 270);
        // ---- mga bahay ng kapitbahay (chismisan)
        int[][] hs = {{1450, 250, 0}, {1650, 250, 1}, {2150, 250, 2}, {2330, 250, 3}, {330, 850, 1}, {1050, 850, 3}, {1450, 850, 0}, {1650, 850, 2}};
        for (int[] h : hs) { Props.house2(g, h[0], h[1], h[2]); m.solids.add(new Rectangle(h[0] + 4, h[1] + 16, 142, 98)); }
        for (int[] bch : new int[][]{{1480, 398}, {1680, 398}, {2180, 398}, {2360, 398}}) Props.bench(g, bch[0], bch[1]);
        Props.arch(g, 1260, 420, "BARANGAY MAY BITAW");
        m.solids.add(new Rectangle(1136, 372, 10, 40)); m.solids.add(new Rectangle(1376, 372, 10, 40));
        // ---- bakuran ng mga aso (Jhay, Aeron, Zion, Jayred)
        Props.kural(g, 440, 1090, 190, 170);
        Px.text(g, "BAKURAN NG ASO", 470, 1100, 1, Px.WH);
        m.solids.add(new Rectangle(440, 1090, 190, 8)); m.solids.add(new Rectangle(440, 1252, 190, 8)); m.solids.add(new Rectangle(440, 1090, 8, 170));
        m.solids.add(new Rectangle(626, 1090, 8, 62)); m.solids.add(new Rectangle(626, 1196, 8, 64));
        Props.sign(g, 664, 1090, "BAWAL ANG BATA");
        // tawiran sa tabi ng sapa
        Px.box(g, 1400, 1580, 70, 34, new Color(0x9a7040), Px.DBROWN);
        for (int i = 0; i < 6; i++) Px.rect(g, 1402 + i * 12, 1582, 1, 30, Px.DBROWN);
        g.dispose();
        // ---- mga exit
        m.exits.add(new Maps.Exit(2776, 396, 24, 96, "beach", 40, 420, 3));
        m.exits.add(new Maps.Exit(222, 1590, 64, 14, "bukid", 60, 640, 3));
        m.exits.add(new Maps.Exit(668, 1590, 64, 14, "sapa", 900, 140, 0));
        m.exits.add(new Maps.Exit(2470, 96, 52, 16, "jungle", 1000, 1220, 1));
        // ---- mga puno (dinamiko)
        tree(m, T_MANGO, 118, 420, 1);
        tree(m, T_TREE, 30, 120, 2); tree(m, T_TREE, 70, 96, 3); tree(m, T_TREE, 440, 118, 4); tree(m, T_TREE, 520, 100, 5); tree(m, T_TREE, 880, 112, 6);
        tree(m, T_TREE, 940, 130, 7); tree(m, T_TREE, 1260, 120, 8); tree(m, T_TREE, 1340, 150, 9); tree(m, T_TREE, 60, 560, 10); tree(m, T_TREE, 40, 700, 11);
        tree(m, T_TREE, 200, 640, 12); tree(m, T_TREE, 300, 560, 13); tree(m, T_MANGO, 480, 640, 14); tree(m, T_TREE, 1180, 700, 15);
        tree(m, T_TREE, 120, 330, 17); tree(m, T_TREE, 1020, 330, 18); tree(m, T_TREE, 560, 330, 19); tree(m, T_TREE, 880, 340, 20);
        for (int[] p : new int[][]{{1200, 520}, {1300, 560}, {1250, 760}}) tree(m, T_PALM, p[0], p[1], p[0] / 7);
        java.util.List<Rectangle> avoid = new ArrayList<>();
        avoid.add(new Rectangle(550, 505, 470, 280)); avoid.add(new Rectangle(100, 40, 300, 180)); avoid.add(new Rectangle(580, 100, 230, 190));
        avoid.add(new Rectangle(990, 100, 220, 190)); avoid.add(new Rectangle(1130, 300, 260, 120));
        for (int[] h : hs) avoid.add(new Rectangle(h[0] - 20, h[1] - 10, 190, 190));
        avoid.add(new Rectangle(420, 1070, 320, 210)); avoid.add(new Rectangle(1790, 440, 200, 120));
        avoid.add(new Rectangle(0, 1600, m.w, 100)); avoid.add(new Rectangle(2440, 80, 120, 60)); avoid.add(new Rectangle(2690, 380, 110, 130));
        avoid.add(new Rectangle(190, 1500, 150, 100)); avoid.add(new Rectangle(640, 1500, 150, 100)); avoid.add(new Rectangle(380, 300, 140, 120));
        scatter(m, segs, avoid, 120, 41, new int[]{T_TREE, T_MANGO, T_PALM, T_TREE}, 70, true);
        scatter(m, segs, avoid, 110, 77, new int[]{T_BUSH}, 40, false);
        for (int[] p : new int[][]{{180, 300}, {400, 300}, {800, 460}, {1000, 440}, {330, 500}, {580, 470}, {1150, 480}, {90, 460}}) { m.props.add(new Prop(T_BUSH, p[0], p[1], p[0] / 5)); }
        m.props.add(new Prop(T_CLOTH, 410, 340, 0));
        m.solids.add(new Rectangle(408, 330, 90, 8));
        m.props.add(new Prop(T_CHICK, 78, 214, 3)); m.props.add(new Prop(T_CHICK, 104, 224, 5)); m.props.add(new Prop(T_ROOSTER, 140, 236, 7)); m.props.add(new Prop(T_CHICK, 340, 330, 9));
        m.props.add(new Prop(T_PACKS, 612, 152, 0));
        m.props.add(new Prop(T_CART, 1900, 540, 0));
        m.solids.add(new Rectangle(1864, 508, 74, 34));
        m.props.add(new Prop(T_CAT, 1560, 620, 2));
        // ---- mga hotspot
        m.spot.put("door", new int[]{254, 206}); m.spot.put("buy", new int[]{690, 252}); m.spot.put("pump", new int[]{490, 372});
        m.spot.put("coop", new int[]{84, 206}); m.spot.put("line", new int[]{440, 352});
        m.spot.put("dust0", new int[]{190, 240}); m.spot.put("dust1", new int[]{236, 252}); m.spot.put("dust2", new int[]{312, 238}); m.spot.put("dust3", new int[]{350, 256}); m.spot.put("dust4", new int[]{272, 226});
        m.spot.put("court", new int[]{780, 640}); m.spot.put("patintero", new int[]{780, 640});
        m.spot.put("tusok", new int[]{1900, 566});
        return m;
    }

    static void piso(Graphics2D g, int x, int y) {
        g.setColor(new Color(0, 0, 0, 55)); g.fillOval(x - 4, y + 120, 200, 18);
        Px.box(g, x + 6, y + 32, 186, 98, new Color(0x6a5a8a), new Color(0x1a1c2c));
        for (int j = 0; j < 98; j += 14) Px.rect(g, x + 7, y + 33 + j, 184, 1, Px.dk(new Color(0x6a5a8a), 0.2));
        Px.rect(g, x + 7, y + 33, 184, 3, Px.lt(new Color(0x6a5a8a), 0.3));
        Px.box(g, x - 2, y + 8, 202, 28, new Color(0x333c57), new Color(0x1a1c2c));            // parapet / roof
        Px.rect(g, x - 2, y + 30, 202, 6, new Color(0x1a1c2c));
        // bintana
        Px.box(g, x + 18, y + 56, 54, 36, new Color(0x2a3a6a), Px.K); Px.box(g, x + 126, y + 56, 54, 36, new Color(0x2a3a6a), Px.K);
        for (int i = 0; i < 3; i++) { Px.rect(g, x + 22 + i * 16, y + 62, 12, 10, new Color(0x41a6f6)); Px.rect(g, x + 130 + i * 16, y + 62, 12, 10, new Color(0x73eff7)); Px.rect(g, x + 22 + i * 16, y + 78, 12, 8, new Color(0xb13e53)); Px.rect(g, x + 130 + i * 16, y + 78, 12, 8, new Color(0x5d275d)); }
        // pinto
        Px.box(g, x + 84, y + 60, 32, 70, new Color(0x2a3a6a), Px.K); Px.rect(g, x + 88, y + 64, 24, 66, new Color(0x1d1f3d)); Px.rect(g, x + 106, y + 98, 3, 3, Px.YELLOW);
        // neon
        Px.box(g, x + 36, y + 10, 128, 22, new Color(0x1d1f3d), Px.K);
        Px.text(g, "PISO NET", x + 52, y + 14, 2, new Color(0xff5fc8));
        Px.rect(g, x + 36, y + 10, 128, 1, new Color(0x73eff7)); Px.rect(g, x + 36, y + 31, 128, 1, new Color(0x73eff7));
        glowDisc(g, x + 100, y + 22, 70, new Color(0xff5fc8), 60);
        Px.text(g, "P1/ORAS", x + 128, y + 96, 1, Px.YELLOW);
        Px.rect(g, x + 172, y + 40, 18, 12, new Color(0xe8e8f0)); Px.rect(g, x + 174, y + 42, 14, 2, Px.LGRAY);          // AC
    }

    // ================================================================= BEACH
    static double shore(double x) { return 560 + 16 * Math.sin(x / 90.0) + 7 * Math.sin(x / 23.0); }

    static GameMap beach() {
        GameMap m = new GameMap();
        m.id = "beach"; m.name = "BEACH"; m.w = 1300; m.h = 780; m.maxX = m.w - 16; m.maxY = m.h - 20; m.minY = 90;
        m.bg = img(m.w, m.h);
        Graphics2D g = m.bg.createGraphics();
        sandField(g, 0, 0, m.w, m.h, 11);
        grassField(g, 0, 0, m.w, 170, 5);
        for (int x = 0; x < m.w; x += 4) {   // dithered grass->sand transition
            for (int k = 0; k < 6; k++) if (Px.BAYER[(k + (x >> 2)) & 3][(x >> 2) & 3] < 16 - k * 3) Px.rect(g, x, 166 + k * 3, 4, 3, GR[1 + (k % 3)]);
        }
        // landas patungong village
        path(g, new int[][]{{0, 420, 300, 410, 44}, {300, 410, 560, 400, 30}}, Px.SAND3, Px.SAND2, 3);
        // dagat
        for (int y = 480; y < m.h; y += 4) for (int x = 0; x < m.w; x += 4) {
            double wl = shore(x);
            if (y < wl - 70) continue;
            if (y < wl) { double t = (wl - y) / 70.0; Px.rect(g, x, y, 4, 4, Px.lerpC(Px.SAND2, new Color(0x9a845a), 1 - t)); continue; }
            double d = Px.clamp((y - wl) / 200.0, 0, 1);
            Color sh = new Color(0x6fe0d8), dp = new Color(0x1d6fb8), c = Px.lerpC(sh, dp, d);
            double f = d * 5, fr = f - Math.floor(f);
            if (fr * 16 > Px.BAYER[(y >> 2) & 3][(x >> 2) & 3]) c = Px.lerpC(sh, dp, Math.min(1, (Math.floor(f) + 1) / 5.0)); else c = Px.lerpC(sh, dp, Math.floor(f) / 5.0);
            Px.rect(g, x, y, 4, 4, c);
        }
        Props.nipaHut(g, 150, 240, 0);
        Props.bangka(g, 470, 330);
        Props.umbrella(g, 900, 330, new Color(0xd9453b), 0); Props.umbrella(g, 990, 400, new Color(0x3b8fd9), 0); Props.umbrella(g, 820, 430, new Color(0xe8c547), 0);
        Props.boulderTide(g, 1090, 500);
        Props.sign(g, 70, 384, "<< MAY BITAW");
        // sandcastle
        Px.box(g, 700, 470, 40, 16, Px.SAND2, Px.SAND3); Px.box(g, 706, 458, 28, 14, Px.SAND2, Px.SAND3); Px.box(g, 714, 446, 12, 14, Px.SAND2, Px.SAND3); Px.rect(g, 719, 436, 1, 11, Px.DBROWN); Px.rect(g, 720, 436, 7, 4, Px.RED);
        g.dispose();
        m.solids.add(new Rectangle(156, 280, 108, 22));
        m.solids.add(new Rectangle(474, 340, 144, 30));
        m.solids.add(new Rectangle(1086, 506, 54, 24));
        m.exits.add(new Maps.Exit(0, 380, 18, 90, "village", 2740, 440, 2));
        m.extraBlock = (x, y) -> y > shore(x) + 26;
        for (int[] p : new int[][]{{60, 120}, {210, 100}, {430, 96}, {700, 104}, {980, 110}, {1220, 120}, {330, 220}, {1000, 240}, {1180, 330}, {620, 250}}) tree(m, T_PALM, p[0], p[1], p[0] / 9);
        for (int[] p : new int[][]{{800, 150}, {540, 150}, {1100, 180}, {30, 250}}) { m.props.add(new Prop(T_BUSH, p[0], p[1], p[0] / 5)); }
        for (int i = 0; i < 5; i++) m.props.add(new Prop(T_CRAB, 300 + i * 150, 500 + (i % 2) * 20, i));
        for (int i = 0; i < 4; i++) m.props.add(new Prop(T_GULL, 200 + i * 300, 450, i));
        for (int i = 0; i < 6; i++) m.props.add(new Prop(i % 3 == 0 ? T_STAR : T_SHELL, 250 + (Px.hash(i, 3) % 800), 480 + (Px.hash(i, 5) % 60), i));
        m.spot.put("cess", new int[]{640, 410});
        return m;
    }

    // ================================================================= HOUSE (interior)
    static GameMap house() {
        GameMap m = new GameMap();
        m.id = "house"; m.name = "BAHAY NI KIM"; m.w = 640; m.h = 360; m.indoor = true; m.minX = 40; m.maxX = 600; m.minY = 150; m.maxY = 340;
        m.bg = img(m.w, m.h);
        Graphics2D g = m.bg.createGraphics();
        planks(g, 0, 118, 640, 242, new Color(0xa8723e));
        sawali(g, 0, 0, 640, 120);
        Px.rect(g, 0, 112, 640, 8, new Color(0x6a4a24)); Px.rect(g, 0, 112, 640, 2, new Color(0x9a7a44));
        // bintana na may sinag
        Px.box(g, 420, 20, 110, 70, new Color(0x4a3a20), Px.K); Px.rect(g, 426, 26, 98, 58, new Color(0xcdeeff)); Px.rect(g, 426, 26, 98, 10, new Color(0x9ad6ff));
        Px.rect(g, 474, 26, 4, 58, new Color(0x4a3a20)); Px.rect(g, 426, 54, 98, 4, new Color(0x4a3a20));
        Px.rect(g, 440, 60, 8, 24, new Color(0x3a8f40)); Px.rect(g, 500, 66, 10, 18, new Color(0x4aa347));
        // kusina
        Px.box(g, 30, 74, 180, 52, new Color(0x7a5a38), Px.DBROWN); Px.rect(g, 30, 74, 180, 5, new Color(0xc9a24f));
        Px.box(g, 60, 70, 56, 14, new Color(0xaab4c4), Px.GRAY); Px.rect(g, 84, 56, 4, 16, Px.LGRAY); Px.rect(g, 84, 56, 14, 3, Px.LGRAY);   // lababo
        for (int i = 0; i < 4; i++) { Px.ball(g, 130 + i * 18, 62, 14, 14, new Color(0xb8643c)); }
        Px.box(g, 30, 14, 170, 8, new Color(0x7a5a38), Px.DBROWN); Px.box(g, 30, 36, 170, 6, new Color(0x7a5a38), Px.DBROWN);       // istante
        for (int i = 0; i < 8; i++) { Px.rect(g, 36 + i * 20, 22, 10, 12, new Color(i % 2 == 0 ? 0xe8e8f0 : 0xd9453b)); Px.rect(g, 36 + i * 20, 44, 12, 12, new Color(i % 2 == 0 ? 0xe8c547 : 0x41a6f6)); }
        // kalan (kalan na kahoy)
        Px.box(g, 230, 84, 50, 36, new Color(0x4a4a58), Px.K); Px.rect(g, 236, 90, 38, 22, new Color(0x1a1c2c)); Px.rect(g, 232, 82, 46, 4, new Color(0x6a6a7a));
        Px.ball(g, 238, 66, 30, 22, new Color(0x3a3a46));
        // altar at larawan
        Px.box(g, 340, 40, 52, 40, new Color(0x5a3a28), Px.K); Px.rect(g, 346, 46, 40, 28, new Color(0xf2dca8)); Px.rect(g, 360, 50, 12, 18, new Color(0xd9453b)); Px.rect(g, 362, 52, 8, 6, Px.SKIN);
        Px.rect(g, 340, 80, 52, 6, new Color(0x7a5a38)); Px.rect(g, 347, 70, 3, 10, Px.WH); Px.rect(g, 380, 70, 3, 10, Px.WH);
        for (int i = 0; i < 3; i++) { Px.box(g, 560 + (i % 2) * 24, 30 + i * 22, 26, 20, new Color(0x5a3a28), Px.K); Px.rect(g, 563 + (i % 2) * 24, 33 + i * 22, 20, 14, new Color(0xe8d8b0 - i * 0x101010)); Px.rect(g, 570 + (i % 2) * 24, 36 + i * 22, 6, 8, new Color(0x5a3a28)); }
        // hapag kainan
        Px.ball(g, 270, 230, 150, 54, new Color(0x6a4a2a));
        Px.rect(g, 280, 250, 130, 4, new Color(0x9a7040));
        Px.box(g, 300, 226, 20, 10, Px.WH, Px.LGRAY); Px.rect(g, 303, 228, 14, 5, new Color(0xf5e0a0));
        Px.box(g, 338, 224, 28, 12, new Color(0xc0392b), Px.K); Px.rect(g, 341, 226, 22, 5, new Color(0xe8b04a));
        Px.rect(g, 380, 226, 14, 8, new Color(0xe8e8f0)); Px.rect(g, 382, 224, 10, 3, new Color(0xe8c547));
        for (int sx : new int[]{250, 420}) Px.ball(g, sx, 250, 22, 22, new Color(0x8a5a3c));
        // banig na nakahilera
        Px.box(g, 70, 250, 100, 70, new Color(0xe86a6a), Px.dk(new Color(0xe86a6a), 0.5));
        for (int i = 0; i < 12; i++) { Px.rect(g, 72 + i * 8, 252, 4, 66, Px.lt(new Color(0xe86a6a), 0.22)); }
        for (int j = 0; j < 8; j++) Px.rect(g, 72, 254 + j * 8, 96, 2, new Color(0xc0392b));
        Px.box(g, 80, 256, 36, 14, Px.WH, Px.LGRAY); Px.box(g, 126, 256, 36, 14, Px.WH, Px.LGRAY);   // unan
        // upuan
        Px.box(g, 480, 220, 90, 40, new Color(0x8a5a3c), Px.DBROWN); Px.rect(g, 484, 224, 82, 8, new Color(0xc9a24f));
        for (int i = 0; i < 6; i++) Px.rect(g, 490 + i * 13, 236, 3, 22, Px.DBROWN);
        // basahan, halaman
        Px.ball(g, 560, 160, 30, 26, new Color(0xb8643c)); Props.bush(g, 574, 178, 0, 3, true);
        // liwanag sa sahig
        g.setColor(new Color(255, 240, 180, 34));
        g.fillPolygon(new int[]{420, 530, 590, 440}, new int[]{90, 90, 340, 340}, 4);
        g.setColor(new Color(0, 0, 0, 55)); g.fillRect(0, 120, 640, 10);
        // pinto
        Px.box(g, 286, 328, 68, 32, new Color(0x2a2230), Px.K); Px.rect(g, 292, 334, 56, 26, new Color(0x6fbf4f)); Px.rect(g, 292, 334, 56, 8, new Color(0x9ad6ff));
        g.dispose();
        m.solids.add(new Rectangle(30, 110, 180, 24)); m.solids.add(new Rectangle(230, 110, 50, 20));
        m.solids.add(new Rectangle(262, 214, 160, 56)); m.solids.add(new Rectangle(476, 244, 98, 24));
        m.solids.add(new Rectangle(540, 160, 60, 40)); m.solids.add(new Rectangle(0, 0, 640, 140));
        m.exits.add(new Maps.Exit(286, 338, 68, 22, "village", 254, 214, 0));
        m.props.add(new Prop(T_CAT, 520, 292, 1));
        m.spot.put("sink", new int[]{90, 150}); m.spot.put("kim", new int[]{190, 172}); m.spot.put("stove", new int[]{255, 140});
        return m;
    }

    // ================================================================= PISO NET (interior)
    static GameMap pisonet() {
        GameMap m = new GameMap();
        m.id = "pisonet"; m.name = "PISO NET"; m.w = 640; m.h = 360; m.indoor = true; m.minX = 40; m.maxX = 600; m.minY = 150; m.maxY = 340;
        m.bg = img(m.w, m.h);
        Graphics2D g = m.bg.createGraphics();
        for (int y = 0; y < 360; y += 4) for (int x = 0; x < 640; x += 4) Px.rect(g, x, y, 4, 4, y < 120 ? Px.lerpC(new Color(0x2a2850), new Color(0x1d1f3d), Px.rnd01(x >> 3, y >> 3) * 0.6) : Px.lerpC(new Color(0x3a3558), new Color(0x2a2a48), Px.rnd01(x >> 2, y >> 2) * 0.7));
        for (int x = 0; x < 640; x += 32) Px.rect(g, x, 120, 1, 240, new Color(0x241f40)); for (int y = 120; y < 360; y += 32) Px.rect(g, 0, y, 640, 1, new Color(0x241f40));
        Px.rect(g, 0, 112, 640, 10, new Color(0x14152b));
        // mga mesa at PC
        for (int row = 0; row < 2; row++) for (int i = 0; i < 4; i++) {
            int x = (row == 0 ? 36 : 372) + i * 56, y = 76;
            Px.box(g, x - 2, y + 30, 54, 16, new Color(0x5a4a6a), Px.K); Px.rect(g, x - 2, y + 30, 54, 3, new Color(0x7a6a8a));
            Px.box(g, x + 6, y, 38, 30, new Color(0x14152b), new Color(0x333c57));
            Px.rect(g, x + 22, y + 30, 6, 4, new Color(0x333c57));
            Px.box(g, x + 8, y + 36, 34, 6, new Color(0x2a2a40), Px.K);
            Px.box(g, x + 14, y + 52, 22, 12, new Color(0x3b3b58), Px.K);   // upuan
        }
        Px.box(g, 16, 140, 120, 30, new Color(0x5a3a28), Px.K); Px.rect(g, 16, 140, 120, 3, new Color(0x8a5a3c));        // counter
        Px.box(g, 560, 20, 56, 90, new Color(0xe8e8f0), Px.LGRAY); Px.rect(g, 564, 26, 48, 38, new Color(0x41a6f6)); Px.rect(g, 564, 70, 48, 34, new Color(0x73eff7));  // ref
        Px.box(g, 270, 14, 100, 30, new Color(0x14152b), new Color(0xff5fc8)); Px.text(g, "PISO NET", 288, 22, 2, new Color(0xff5fc8));
        Px.text(g, "P1 = 5 MINS", 440, 40, 1, Px.YELLOW);
        // pinto
        Px.box(g, 286, 328, 68, 32, new Color(0x14152b), Px.K); Px.rect(g, 292, 334, 56, 26, new Color(0x6fbf4f)); Px.rect(g, 292, 334, 56, 8, new Color(0x9ad6ff));
        g.dispose();
        m.solids.add(new Rectangle(0, 0, 640, 150));
        m.solids.add(new Rectangle(16, 140, 120, 30));
        m.exits.add(new Maps.Exit(286, 338, 68, 22, "village", 1102, 262, 0));
        m.spot.put("khate", new int[]{428, 190});
        return m;
    }

    // ================================================================= prop dispatcher
    static void drawProp(Graphics2D g, Prop p, int t) {
        switch (p.kind) {
            case T_MANGO: Props.tree(g, p.x, p.y, 0, t, p.seed); break;
            case T_TREE: Props.tree(g, p.x, p.y, 1, t, p.seed); break;
            case T_PALM: Props.palm(g, p.x, p.y, t, 1.0, p.seed); break;
            case T_BUSH: Props.bush(g, p.x, p.y, t, p.seed, p.seed % 2 == 0); break;
            case T_CHICK: Art.chicken(g, p.x + (int) (Math.sin(t * 0.01 + p.seed) * 14), p.y, t + p.seed * 7, true, false); break;
            case T_ROOSTER: Art.chicken(g, p.x + (int) (Math.sin(t * 0.012 + p.seed) * 10), p.y, t + p.seed * 5, true, true); break;
            case T_CRAB: Art.crab(g, p.x + (int) (Math.sin(t * 0.02 + p.seed * 2) * 60), p.y + (int) (Math.cos(t * 0.017 + p.seed) * 8), t); break;
            case T_GULL: Art.gull(g, (int) ((p.x + t * (0.5 + p.seed * 0.15)) % 1400) - 40, p.y + (int) (Math.sin(t * 0.03 + p.seed) * 40), t + p.seed * 3); break;
            case T_CLOTH: Props.clothesline(g, p.x, p.y, t); break;
            case T_CAT: Art.cat(g, p.x, p.y, t, true); break;
            case T_SHELL: Props.shell(g, p.x, p.y, 1, t); break;
            case T_STAR: Props.shell(g, p.x, p.y, 0, t); break;
            case T_PACKS: Props.packs(g, p.x, p.y, t); break;
            case T_CARABAO: { double ph = Math.sin(t * 0.004 + p.seed * 2.1); int cx = p.x + (int) (ph * 46); Art.carabao(g, cx, p.y, t + p.seed * 11, Math.cos(t * 0.004 + p.seed * 2.1) > 0 ? 3 : 2, Math.abs(Math.cos(t * 0.004 + p.seed * 2.1)) > 0.25, false); break; }
            case T_CART: Props.cart(g, p.x, p.y, t); break;
            case T_SCARE: Props.scarecrow(g, p.x, p.y, t); break;
            default: break;
        }
    }
}
