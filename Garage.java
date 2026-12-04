import java.awt.*;

/** Ang garahe ni Tatay Badong (loob) at ang garahe sa labas ng bahay (idinidikit sa mapa ng baryo). */
final class Garage {
    static Maps.GameMap map() {
        Maps.GameMap m = new Maps.GameMap();
        m.id = "garage"; m.name = "GARAHE NI TATAY BADONG"; m.w = 640; m.h = 360; m.indoor = true; m.minX = 40; m.maxX = 600; m.minY = 150; m.maxY = 340;
        m.bg = Maps.img(640, 360);
        Graphics2D g = m.bg.createGraphics();
        for (int y = 0; y < 150; y += 2) Px.rect(g, 0, y, 640, 2, Px.lerpC(new Color(0x9a8a72), new Color(0x7a6a58), y / 150.0));
        for (int x = 0; x < 640; x += 28) Px.rect(g, x, 0, 2, 150, new Color(0x6a5a48));
        Px.rect(g, 0, 150, 640, 210, new Color(0x7a7a84));
        for (int y = 156; y < 360; y += 20) Px.rect(g, 0, y, 640, 2, new Color(0x666670));
        Px.rect(g, 0, 144, 640, 8, new Color(0x4a4a56));
        // bintana
        Px.box(g, 40, 26, 90, 68, new Color(0x4a3a28), Px.K); Px.rect(g, 48, 34, 74, 52, new Color(0x9ad0f0)); Px.rect(g, 84, 34, 4, 52, new Color(0x4a3a28));
        // istante ng gamit
        Px.box(g, 450, 24, 150, 86, new Color(0x5a4028), Px.K);
        for (int i = 0; i < 4; i++) Px.rect(g, 458 + i * 34, 32, 8, 70, new Color(0x8a6a40));
        for (int i = 0; i < 3; i++) { Px.rect(g, 458, 50 + i * 20, 134, 3, new Color(0x3a2a18)); }
        for (int i = 0; i < 5; i++) { Px.rect(g, 464 + i * 26, 38 + (i % 3) * 20, 10, 10, new Color(i % 2 == 0 ? 0xd9453b : 0xe8c547)); }
        // mesa ng gamit
        Px.box(g, 160, 112, 180, 34, new Color(0x7a5a38), Px.DBROWN); Px.rect(g, 160, 112, 180, 5, new Color(0xc9a24f));
        for (int i = 0; i < 4; i++) Px.rect(g, 176 + i * 38, 100, 4, 14, new Color(0xb8b8c8));
        // gulong na nakasalansan
        for (int i = 0; i < 3; i++) { Px.oval(g, 20, 220 - i * 14, 56, 28, new Color(0x1a1a22)); Px.oval(g, 36, 227 - i * 14, 24, 14, new Color(0x4a4a58)); }
        // balde ng langis
        Px.box(g, 560, 250, 34, 40, new Color(0xd9453b), Px.K); Px.rect(g, 560, 262, 34, 6, new Color(0xe8e8f0));
        // tricycle sa gitna
        Cine.trike(g, 330, 262, 0, false, false);
        // sign
        Px.box(g, 238, 58, 164, 26, new Color(0xe8c547), Px.K); Px.textC(g, "GARAHE NI BADONG", 320, 66, 1, Px.K);
        // pinto palabas
        Px.box(g, 286, 328, 68, 32, new Color(0x2a2230), Px.K); Px.rect(g, 292, 334, 56, 26, new Color(0x6fbf4f)); Px.rect(g, 292, 334, 56, 8, new Color(0x9ad6ff));
        g.dispose();
        m.solids.add(new Rectangle(0, 0, 640, 150)); m.solids.add(new Rectangle(236, 206, 200, 52)); m.solids.add(new Rectangle(10, 196, 76, 70)); m.solids.add(new Rectangle(556, 246, 44, 48));
        m.exits.add(new Maps.Exit(286, 338, 68, 22, "village", 86, 214, 0));
        return m;
    }

    /** iguhit ang bubungan at pinto ng garahe sa labas, sa ibabaw ng munting kubo sa kaliwa ng bahay */
    static boolean painted;
    static void paintOutside(Maps.GameMap v) {
        if (painted) return; painted = true;
        Graphics2D g = v.bg.createGraphics();
        Px.box(g, 28, 124, 118, 74, new Color(0xb89860), Px.K);
        for (int i = 0; i < 10; i++) Px.rect(g, 32 + i * 11, 128, 2, 66, new Color(0x8a6a3a));
        Px.rect(g, 22, 112, 130, 16, new Color(0x9a5a3a)); Px.rect(g, 22, 112, 130, 3, new Color(0xc98a5a));
        for (int i = 0; i < 12; i++) Px.rect(g, 26 + i * 10, 118, 6, 2, new Color(0x7a4a2a));
        Px.box(g, 50, 146, 72, 52, new Color(0x4a4a56), Px.K); Px.rect(g, 54, 150, 64, 44, new Color(0x2a2a34));
        for (int i = 0; i < 6; i++) Px.rect(g, 54, 152 + i * 7, 64, 2, new Color(0x3a3a46));
        Px.box(g, 36, 98, 100, 14, new Color(0xe8c547), Px.K); Px.textC(g, "GARAHE NI BADONG", 86, 102, 1, Px.K);
        g.dispose();
        v.solids.add(new Rectangle(22, 112, 130, 74));
    }
}
