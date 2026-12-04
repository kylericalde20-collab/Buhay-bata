import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Mga bagong mapa: BUKID (Kyle at Lola Kim), SAPA (Jose), GUBAT (taguan at taya-tayaan). */
final class Maps2 {
    private Maps2() { }

    // ---- sapa
    static double creekY(double x) { return 500 + 42 * Math.sin(x / 150.0) + 14 * Math.sin(x / 47.0); }
    static final int BRIDGE_X0 = 820, BRIDGE_X1 = 980;

    // ---- gubat: mga taguan
    static final int[][] JUNGLE_HIDE = {
        {420, 330}, {560, 640}, {300, 900}, {700, 1100}, {1300, 1120}, {1620, 900}, {1700, 540},
        {1500, 340}, {1200, 200}, {850, 230}, {640, 170}, {1010, 440}, {760, 780}, {1290, 660}
    };

    // =================================================================== BUKID
    static Maps.GameMap bukid() {
        Maps.GameMap m = new Maps.GameMap();
        m.id = "bukid"; m.name = "BUKID NI LOLA KIM"; m.w = 2200; m.h = 1200; m.maxX = m.w - 16; m.maxY = m.h - 24; m.minY = 100;
        m.bg = Maps.img(m.w, m.h);
        Graphics2D g = m.bg.createGraphics();
        Maps.grassField(g, 0, 0, m.w, m.h, 17);
        int[] xs = {500, 1110, 1710, 2190}, ys = {120, 340, 650, 895, 1170};
        for (int r = 0; r < 4; r++) for (int c = 0; c < 3; c++) {
            int x0 = xs[c] + 12, x1 = xs[c + 1] - 12, y0 = ys[r] + 12, y1 = ys[r + 1] - 12;
            if (x1 - x0 < 40 || y1 - y0 < 40) continue;
            Maps.ricePaddy(g, x0, y0, x1 - x0, y1 - y0, (r + c) % 3, r * 7 + c);
        }
        int[][] segs = {
            {0, 640, 2200, 640, 34}, {480, 130, 480, 1180, 30}, {1100, 130, 1100, 1180, 28}, {1700, 130, 1700, 1180, 28},
            {480, 330, 2190, 330, 22}, {480, 885, 2190, 885, 22}, {330, 330, 330, 640, 30}, {120, 330, 330, 330, 30}
        };
        Maps.path(g, segs, Px.DIRT1, Px.DIRT2, 5);
        // bahay ni Lola Kim
        Props.bahayKubo(g, 110, 50);
        m.solids.add(new Rectangle(116, 96, 204, 86));
        Props.flowerPatch(g, 130, 214, 90, 0, 6);
        // kural ng kalabaw
        Props.kural(g, 150, 420, 190, 130);
        Px.text(g, "KURAL", 220, 430, 1, Px.WH);
        m.solids.add(new Rectangle(150, 420, 190, 8)); m.solids.add(new Rectangle(150, 542, 190, 8)); m.solids.add(new Rectangle(150, 420, 8, 130));
        m.solids.add(new Rectangle(332, 420, 8, 130));
        Props.haystack(g, 390, 480); Props.haystack(g, 60, 520); Props.haystack(g, 1980, 1100);
        // paligong-putik ng kalabaw
        for (int y = 1000; y < 1120; y += 4) for (int x = 1300; x < 1560; x += 4) {
            double dx = (x - 1430) / 130.0, dy = (y - 1060) / 60.0;
            if (dx * dx + dy * dy < 1.0 + (Px.noise(x / 16.0, y / 16.0) - 0.5) * 0.25) Px.rect(g, x, y, 4, 4, Px.lerpC(new Color(0x6a5030), new Color(0x8a6a44), Px.noise(x / 10.0, y / 10.0)));
        }
        m.waterRects.add(new Rectangle(1320, 1020, 220, 80));
        Props.sign(g, 80, 600, "<< BARANGAY");
        Props.sign(g, 1130, 610, "BUKID");
        Props.rock(g, 1900, 400, 26, 16); Props.rock(g, 700, 1100, 20, 12);
        g.dispose();
        m.exits.add(new Maps.Exit(0, 596, 18, 90, "village", 254, 1550, 1));
        // puno
        List<Rectangle> avoid = new ArrayList<>();
        avoid.add(new Rectangle(90, 40, 260, 200)); avoid.add(new Rectangle(130, 400, 240, 170)); avoid.add(new Rectangle(1300, 1000, 260, 120));
        avoid.add(new Rectangle(0, 560, 140, 160)); avoid.add(new Rectangle(480, 100, 1720, 1100));
        Maps.scatter(m, segs, avoid, 40, 91, new int[]{Maps.T_PALM, Maps.T_TREE, Maps.T_MANGO}, 80, true);
        Maps.scatter(m, segs, avoid, 40, 93, new int[]{Maps.T_BUSH}, 40, false);
        for (int[] p : new int[][]{{470, 130}, {470, 1160}, {1090, 130}, {1700, 1170}, {2180, 130}, {1090, 1170}}) m.props.add(new Maps.Prop(Maps.T_BUSH, p[0], p[1], p[0] / 9));
        m.props.add(new Maps.Prop(Maps.T_SCARE, 900, 490, 0)); m.props.add(new Maps.Prop(Maps.T_SCARE, 1500, 760, 0));
        m.props.add(new Maps.Prop(Maps.T_CARABAO, 900, 800, 1)); m.props.add(new Maps.Prop(Maps.T_CARABAO, 1400, 1060, 2)); m.props.add(new Maps.Prop(Maps.T_CARABAO, 1850, 790, 3));
        m.props.add(new Maps.Prop(Maps.T_CHICK, 250, 250, 3)); m.props.add(new Maps.Prop(Maps.T_CHICK, 280, 262, 5)); m.props.add(new Maps.Prop(Maps.T_ROOSTER, 210, 270, 7));
        m.props.add(new Maps.Prop(Maps.T_CAT, 300, 230, 4));
        m.spot.put("kural", new int[]{250, 580}); m.spot.put("kyle", new int[]{1000, 650}); m.spot.put("lola", new int[]{230, 230});
        return m;
    }

    // =================================================================== SAPA
    static Maps.GameMap sapa() {
        Maps.GameMap m = new Maps.GameMap();
        m.id = "sapa"; m.name = "SAPA NI JOSE"; m.w = 1800; m.h = 1000; m.maxX = m.w - 16; m.maxY = m.h - 24; m.minY = 100;
        m.bg = Maps.img(m.w, m.h);
        Graphics2D g = m.bg.createGraphics();
        Maps.grassField(g, 0, 0, m.w, m.h, 23);
        // pampang at tubig
        for (int y = 0; y < m.h; y += 4) for (int x = 0; x < m.w; x += 4) {
            double cy = creekY(x), d = Math.abs(y - cy);
            if (d < 92) {
                if (d > 66) Px.rect(g, x, y, 4, 4, Px.lerpC(new Color(0xc2a36a), new Color(0x8a7a4a), Px.noise(x / 12.0, y / 12.0)));
                else {
                    double t = d / 66.0, w = Px.noise(x / 36.0, y / 11.0);
                    Color c = Px.lerpC(new Color(0x3a9fd8), new Color(0x1f6fb0), 1 - t);
                    Px.rect(g, x, y, 4, 4, Px.lerpC(c, new Color(0x7fd0f0), w * 0.35));
                }
            }
        }
        // tulay na kawayan
        for (int x = BRIDGE_X0; x < BRIDGE_X1; x += 16) {
            double cy = creekY(x);
            for (int y = (int) cy - 84; y < cy + 84; y += 4) {
                Px.rect(g, x, y, 16, 4, ((x / 16 + y / 4) % 2 == 0) ? new Color(0xc9a24f) : new Color(0xb8923f));
            }
            Px.rect(g, x, (int) cy - 84, 16, 2, new Color(0x7a5a20)); Px.rect(g, x, (int) cy + 82, 16, 2, new Color(0x7a5a20));
        }
        double bcy = creekY((BRIDGE_X0 + BRIDGE_X1) / 2.0);
        for (int sx : new int[]{BRIDGE_X0 - 4, BRIDGE_X1 - 4}) { Px.rect(g, sx, (int) bcy - 90, 8, 180, new Color(0x6a4a20)); Px.rect(g, sx + 1, (int) bcy - 90, 2, 180, new Color(0x9a7a3a)); }
        // mga bato sa tubig
        for (int i = 0; i < 9; i++) { int sx = 200 + i * 60 + (Px.hash(i, 3) % 20); if (sx > BRIDGE_X0 - 40 && sx < BRIDGE_X1 + 40) continue; int sy = (int) creekY(sx) + (Px.hash(i, 5) % 30) - 15; Px.ball(g, sx, sy, 22, 12, new Color(0x7a8494)); }
        for (int i = 0; i < 6; i++) { int sx = 1100 + i * 90, sy = (int) creekY(sx) + (Px.hash(i, 9) % 36) - 18; Px.ball(g, sx, sy, 26, 14, new Color(0x8a94a4)); }
        // balsa
        int rx = 440, ry = (int) creekY(rx);
        Px.box(g, rx, ry - 8, 90, 16, new Color(0xc9a24f), Px.DBROWN); for (int i = 0; i < 9; i++) Px.rect(g, rx + 2 + i * 10, ry - 7, 2, 14, new Color(0x7a5a20));
        Px.rect(g, rx + 40, ry - 40, 3, 34, Px.DBROWN);
        // pangingisda sa pampang
        Px.rect(g, 700, 372, 3, 40, Px.DBROWN); Px.rect(g, 700, 372, 36, 2, Px.DBROWN); Px.rect(g, 736, 372, 1, 36, new Color(0xd8d8e0));
        Props.sign(g, 900, 112, "<< BARANGAY");
        Props.sign(g, 1560, 360, "SAPA NI JOSE");
        Props.rock(g, 300, 720, 26, 16); Props.rock(g, 1500, 760, 22, 14); Props.rock(g, 1300, 280, 20, 12);
        Props.flowerPatch(g, 200, 300, 100, 0, 5); Props.flowerPatch(g, 1200, 780, 120, 0, 7);
        g.dispose();
        // solid na tubig (maliban sa tulay)
        for (int x = 0; x < m.w; x += 20) {
            if (x + 20 > BRIDGE_X0 && x < BRIDGE_X1) continue;
            double cy = creekY(x + 10);
            m.solids.add(new Rectangle(x, (int) cy - 58, 20, 116));
        }
        m.waterRects.add(new Rectangle(0, 440, m.w, 120));
        m.exits.add(new Maps.Exit(800, 96, 200, 16, "village", 700, 1540, 1));
        int[][] segs = {{900, 100, 900, 420, 40}, {900, 560, 900, 900, 40}};
        Maps.path(g = m.bg.createGraphics(), segs, Px.DIRT1, Px.DIRT2, 7); g.dispose();
        List<Rectangle> avoid = new ArrayList<>();
        avoid.add(new Rectangle(0, 380, m.w, 240)); avoid.add(new Rectangle(780, 90, 240, 120)); avoid.add(new Rectangle(1520, 320, 200, 80));
        Maps.scatter(m, segs, avoid, 36, 63, new int[]{Maps.T_TREE, Maps.T_PALM, Maps.T_MANGO}, 90, true);
        Maps.scatter(m, segs, avoid, 40, 65, new int[]{Maps.T_BUSH}, 40, false);
        m.spot.put("jose", new int[]{870, 410});
        return m;
    }

    // =================================================================== GUBAT
    static Maps.GameMap jungle() {
        Maps.GameMap m = new Maps.GameMap();
        m.id = "jungle"; m.name = "GUBAT"; m.w = 2000; m.h = 1300; m.maxX = m.w - 16; m.maxY = m.h - 24; m.minY = 100;
        m.bg = Maps.img(m.w, m.h);
        Graphics2D g = m.bg.createGraphics();
        Maps.grassField(g, 0, 0, m.w, m.h, 29);
        g.setColor(new Color(10, 40, 20, 90)); g.fillRect(0, 0, m.w, m.h);
        int[][] segs = {
            {1000, 1290, 1000, 900, 40}, {1000, 900, 500, 700, 30}, {1000, 900, 1500, 700, 30}, {500, 700, 400, 300, 26}, {1500, 700, 1650, 260, 26},
            {1000, 900, 1000, 500, 28}, {1000, 500, 1000, 160, 26}, {500, 700, 300, 900, 24}, {1500, 700, 1700, 900, 24}
        };
        Maps.path(g, segs, new Color(0x7a5a38), new Color(0x5a4228), 9);
        // paglilinis (lugar ng laro)
        for (int y = 740; y < 1060; y += 4) for (int x = 800; x < 1200; x += 4) {
            double dx = (x - 1000) / 200.0, dy = (y - 900) / 160.0;
            if (dx * dx + dy * dy < 1.0 + (Px.noise(x / 14.0, y / 14.0) - 0.5) * 0.3) Px.rect(g, x, y, 4, 4, Px.lerpC(new Color(0x7a5a38), new Color(0x9a7a50), Px.noise(x / 9.0, y / 9.0)));
        }
        // sunog-kampo at mga troso
        Px.ball(g, 1000, 910, 40, 16, new Color(0x4a4a58));
        Px.rect(g, 990, 896, 20, 6, new Color(0x3a2a1a)); Px.rect(g, 996, 890, 8, 6, new Color(0x2a1a10));
        for (int[] l : new int[][]{{920, 960}, {1040, 960}, {960, 850}}) { Px.box(g, l[0], l[1], 50, 14, new Color(0x7a5230), Px.DBROWN); Px.rect(g, l[0] + 2, l[1] + 2, 46, 3, new Color(0x9a7040)); }
        // mga bato at troso sa gubat
        for (int[] r : new int[][]{{300, 500}, {1700, 700}, {1100, 1100}, {620, 980}, {1380, 420}}) Props.rock(g, r[0], r[1], 26, 16);
        Props.sign(g, 940, 1240, "<< LABAS NG GUBAT");
        // mga taguan: tambak na dahon at troso
        for (int i = 0; i < JUNGLE_HIDE.length; i++) {
            int x = JUNGLE_HIDE[i][0], y = JUNGLE_HIDE[i][1];
            if (i % 3 == 1) { Px.box(g, x - 28, y - 8, 56, 16, new Color(0x6a4a2a), Px.DBROWN); Px.rect(g, x - 26, y - 6, 52, 3, new Color(0x8a6a3a)); Px.oval(g, x - 30, y - 8, 8, 16, new Color(0x9a7a4a)); }
        }
        g.dispose();
        for (int i = 0; i < JUNGLE_HIDE.length; i++) {
            int x = JUNGLE_HIDE[i][0], y = JUNGLE_HIDE[i][1];
            if (i % 3 != 1) m.props.add(new Maps.Prop(Maps.T_BUSH, x, y + 8, 40 + i)); else m.solids.add(new Rectangle(x - 28, y - 6, 56, 12));
            m.spot.put("h" + i, new int[]{x, y + 22});
        }
        List<Rectangle> avoid = new ArrayList<>();
        avoid.add(new Rectangle(780, 720, 440, 360)); avoid.add(new Rectangle(930, 1210, 140, 90));
        for (int[] h : JUNGLE_HIDE) avoid.add(new Rectangle(h[0] - 40, h[1] - 30, 80, 70));
        Maps.scatter(m, segs, avoid, 150, 55, new int[]{Maps.T_TREE, Maps.T_PALM, Maps.T_MANGO, Maps.T_TREE}, 62, true);
        Maps.scatter(m, segs, avoid, 100, 57, new int[]{Maps.T_BUSH}, 34, false);
        m.exits.add(new Maps.Exit(940, 1268, 120, 16, "village", 2500, 140, 0));
        m.spot.put("campfire", new int[]{1000, 930});
        return m;
    }
}
