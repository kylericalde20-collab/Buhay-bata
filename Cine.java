import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.event.KeyEvent;

/**
 * MGA MAIKLING ANIMASYON (cinematic) na magagamit sa Kabanata 1 at 2.
 *   BITE    - kinagat ng aso          FALL   - "nadala": naubos ang takbo, natisod at bumagsak
 *   SPANK   - sintoron ni Tatay/Nanay BOOK   - hinagis na libro    FLASH - hinagis na flashlight
 *   GOTRIKE - sakay-tricycle papuntang dagat    SWIM - ligo ng pamilya
 *   PACK    - ligpit ng gamit         GOHOME - pauwi na, buhat ni Tatay
 * Pindutin ang E / SPACE / ENTER / klik para laktawan pagkatapos ng ilang segundo.
 */
final class Cine {
    static final int IW = 640, IH = 360;
    static final Color K = Px.K, WH = Px.WH, YEL = Px.YELLOW;
    enum Kind { BITE, FALL, SPANK, BOOK, FLASH, GOTRIKE, SWIM, PACK, GOHOME }

    static { Art.LOOKS.put("badong", Art.mk(0xb5784c, 0x1a1414, 0x3f6a8f, 0x3a3a4a, 0, 0xc9a24f)); }

    final BuhayBataVer2 gm; final Kind kind; final String who; final Runnable done;
    int t, len; boolean finished; String name;

    Cine(BuhayBataVer2 gm, Kind kind, String who, Runnable done) {
        this.gm = gm; this.kind = kind; this.who = who == null ? "badong" : who; this.done = done;
        this.name = gm.playerName == null ? "" : gm.playerName;
        switch (kind) {
            case BITE: len = 230; break;
            case FALL: len = 210; break;
            case SPANK: len = 280; break;
            case BOOK: len = 210; break;
            case FLASH: len = 220; break;
            case GOTRIKE: len = 420; break;
            case SWIM: len = 460; break;
            case PACK: len = 300; break;
            default: len = 380; break;
        }
    }

    // ------------------------------------------------------------------ takbo
    void update() {
        t++;
        switch (kind) {
            case BITE:
                if (t == 8 || t == 30) gm.audio.play("bark");
                if (t == 66) { gm.audio.play("hit"); gm.shake = 14; gm.flash = 5; }
                if (t == 92 || t == 112) gm.audio.play("alert");
                break;
            case FALL:
                if (t % 14 == 0 && t < 70) gm.audio.play("steps");
                if (t == 84) { gm.audio.play("hit"); gm.shake = 14; }
                if (t == 120) gm.audio.play("blip2");
                break;
            case SPANK:
                if (t == 20) gm.audio.play("angry");
                if (t == 90 || t == 140 || t == 190) { gm.audio.play("pak"); gm.shake = 10; gm.flash = 3; }
                break;
            case BOOK:
                if (t == 28) gm.audio.play("throw");
                if (t == 96) { gm.audio.play("punch"); gm.shake = 12; gm.flash = 4; }
                break;
            case FLASH:
                if (t == 20) gm.audio.play("angry");
                if (t == 34) gm.audio.play("throw");
                if (t == 98) { gm.audio.play("punch"); gm.shake = 12; gm.flash = 4; }
                break;
            case GOTRIKE: if (t % 22 == 0 && t < 250) gm.audio.play("steps"); break;
            case SWIM:
                if (t % 60 == 20) gm.audio.play("splash");
                if (t == 150 || t == 300) gm.audio.play("whoosh");
                if (t == 176 || t == 326) { gm.audio.play("splash"); gm.audio.play("win"); }
                break;
            case PACK: if (t % 50 == 10) gm.audio.play("flip"); break;
            default: if (t % 30 == 5) gm.audio.play("steps"); break;
        }
        if (t >= len) finish();
    }

    void finish() {
        if (finished) return;
        finished = true; gm.cine = null; gm.flash = 0;
        if (done != null) done.run();
    }

    void key(int k) { if ((k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E || k == KeyEvent.VK_ESCAPE) && t > 50) t = Math.max(t, len - 12); }
    void click() { if (t > 50) t = Math.max(t, len - 12); }

    // ------------------------------------------------------------------ gamit sa pagguhit
    Art.Look L(String key) { return Art.look(key); }

    void person(Graphics2D g, String key, int x, int feet, int dir, int zoom, String mood, int wf) {
        Art.zoom(g, L(key), x, feet, dir, zoom, mood, null, gm.frame, wf);
    }

    void sky(Graphics2D g, Color top, Color bot, int h) {
        for (int y = 0; y < h; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(top, bot, y / (double) h));
    }

    void sun(Graphics2D g, int x, int y, int r, Color c) {
        for (int i = 4; i >= 1; i--) { g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 18)); g.fillOval(x - r - i * 12, y - r - i * 12, 2 * (r + i * 12), 2 * (r + i * 12)); }
        Px.oval(g, x - r, y - r, 2 * r, 2 * r, c);
    }

    void bars(Graphics2D g, String cap) {
        int h = (int) Math.min(30, t * 1.2);
        Px.rect(g, 0, 0, IW, h, K); Px.rect(g, 0, IH - h, IW, h, K);
        if (cap != null && !cap.isEmpty() && h >= 28) Px.textC(g, cap.replace("{name}", name), IW / 2, IH - 22, 1, WH);
        if (t > 50 && t < len - 20 && (gm.frame / 30) % 2 == 0) Px.text(g, "[E] LAKTAWAN", IW - 96, IH - 12, 1, new Color(255, 255, 255, 110));
    }

    void fade(Graphics2D g) {
        double a = 0;
        if (t < 14) a = 1 - t / 14.0;
        if (t > len - 16) a = (t - (len - 16)) / 16.0;
        if (a > 0) { g.setColor(new Color(0, 0, 0, (int) (255 * Math.min(1, a)))); g.fillRect(0, 0, IW, IH); }
        if (gm.flash > 0) { g.setColor(new Color(255, 255, 255, Math.min(200, gm.flash * 40))); g.fillRect(0, 0, IW, IH); }
    }

    void stars(Graphics2D g, int cx, int cy, int r, int n, int tt) {
        for (int i = 0; i < n; i++) {
            double a = tt * 0.09 + i * Math.PI * 2 / n;
            int sx = cx + (int) (Math.cos(a) * r), sy = cy + (int) (Math.sin(a) * r * 0.35);
            Px.rect(g, sx - 2, sy, 6, 2, YEL); Px.rect(g, sx, sy - 2, 2, 6, YEL);
        }
    }

    void bubble(Graphics2D g, String s, int cx, int y, Color c) {
        int w = Px.textW(s, 2) + 14;
        Px.panel(g, cx - w / 2, y, w, 22, WH, K);
        Px.textC(g, s, cx, y + 5, 2, c);
    }

    static void shadow(Graphics2D g, int x, int y, int w) { g.setColor(new Color(0, 0, 0, 70)); g.fillOval(x - w / 2, y - 4, w, 9); }

    // ------------------------------------------------------------------ DRAW
    void draw(Graphics2D g) {
        String cap = "";
        switch (kind) {
            case BITE: drawBite(g); cap = t < 66 ? "BAKIT BA ANG TAKBO NG MGA ASONG 'YAN..." : "KINAGAT NG ASO!"; break;
            case FALL: drawFall(g); cap = t < 80 ? "HINGAL NA HINGAL NA..." : "NADALA SA PAGTAKBO!"; break;
            case SPANK: drawSpank(g); cap = who.equals("kim") ? "NAGALIT SI NANAY. PALO!" : "NAGALIT SI TATAY BADONG. PALO NG SINTORON!"; break;
            case BOOK: drawBook(g); cap = "HINAGISAN NG LIBRO!"; break;
            case FLASH: drawFlash(g); cap = t < 98 ? "NAGALIT! HINAGIS ANG FLASHLIGHT..." : "TAMA ANG FLASHLIGHT! ARAY!"; break;
            case GOTRIKE: drawTrike(g); cap = t < 250 ? "SAKAY NG TRICYCLE NI TATAY BADONG PAPUNTANG DAGAT" : "NAKARATING NA SA DALAMPASIGAN!"; break;
            case SWIM: drawSwim(g); cap = "LIGO SA DAGAT KASAMA ANG PAMILYA"; break;
            case PACK: drawPack(g); cap = "LIGPIT NA NG MGA GAMIT..."; break;
            default: drawHome(g); cap = "PAUWI NA, PAGOD PERO MASAYA"; break;
        }
        bars(g, cap); fade(g);
    }

    // ---------- lupa sa labas (nag-i-scroll)
    void road(Graphics2D g, int scroll, boolean dusk) {
        Color a = dusk ? new Color(0xf2a35c) : new Color(0x8fd0f0), b = dusk ? new Color(0xffe0a0) : new Color(0xdff3ff);
        sky(g, a, b, 190);
        for (int i = 0; i < 4; i++) { int cx = ((i * 190 - scroll / 6) % 760 + 760) % 760 - 60; g.setColor(new Color(255, 255, 255, 150)); g.fillOval(cx, 36 + i * 14, 90, 20); g.fillOval(cx + 22, 28 + i * 14, 56, 20); }
        // malayong burol
        for (int x = 0; x < IW; x += 4) { int hy = 178 - (int) (22 + 14 * Math.sin((x + scroll / 4) * 0.012) + 8 * Math.sin((x + scroll / 4) * 0.03)); Px.rect(g, x, hy, 4, 190 - hy, dusk ? new Color(0x7a5a6a) : new Color(0x5a9a6a)); }
        Px.rect(g, 0, 186, IW, 174, new Color(0x4aa347));
        for (int i = 0; i < 40; i++) { int x = ((i * 53 - scroll) % 700 + 700) % 700 - 30; Px.rect(g, x, 196 + (i * 37) % 120, 3, 2, new Color(0x76c862)); }
        Px.rect(g, 0, 236, IW, 100, new Color(0xd9b27a)); Px.rect(g, 0, 236, IW, 3, new Color(0xe8c898)); Px.rect(g, 0, 333, IW, 3, new Color(0x9a7a4a));
        for (int i = 0; i < 12; i++) { int x = ((i * 90 - scroll * 2) % 1080 + 1080) % 1080 - 40; Px.rect(g, x, 284, 36, 3, new Color(0xc9a06a)); }
        // mga puno at poste na mabilis dumaan
        for (int i = 0; i < 3; i++) { int x = ((i * 300 - scroll * 3 / 2) % 900 + 900) % 900 - 100; Px.rect(g, x + 14, 150, 6, 70, new Color(0x6a4a2a)); Px.oval(g, x - 8, 112, 50, 50, new Color(0x2f7a3a)); Px.oval(g, x + 4, 96, 40, 40, new Color(0x3a8f40)); }
    }

    // ---------- BITE
    void drawBite(Graphics2D g) {
        int sc = t * 5;
        road(g, sc, false);
        int px = 360, feet = 300;
        double bob = Math.abs(Math.sin(t * 0.4)) * 4;
        // aso
        double dx;
        int dy = 300;
        if (t < 40) { dx = -80 + t * 8.2; }
        else if (t < 66) { double u = (t - 40) / 26.0; dx = 248 + u * 90; dy = 300 - (int) (Math.sin(u * Math.PI) * 54); }
        else dx = 340;
        Graphics2D d = (Graphics2D) g.create();
        if (t < 66) {
            d.translate((int) dx, dy); d.scale(3, 3); Art.dog(d, 0, 0, t, 3, true, new Color(0x9a6a3a), t > 30 && t % 8 < 4);
        } else if (t < 130) {
            int sh = (int) (Math.sin(t * 1.3) * 5);
            d.translate((int) dx + sh, 304); d.scale(3, 3); Art.dog(d, 0, 0, t, 3, false, new Color(0x9a6a3a), true);
        } else {
            double u = (t - 130) * 7; d.translate((int) (340 - u), 300); d.scale(3, 3); Art.dog(d, 0, 0, t, 2, true, new Color(0x9a6a3a), false);
        }
        d.dispose();
        shadow(g, px, feet + 2, 80);
        // bata
        if (t < 66) {
            person(g, "player", px, feet - (int) bob, 3, 3, "gulat", (t / 5) % 4);
        } else if (t < 160) {
            int hop = (int) (Math.abs(Math.sin((t - 66) * 0.28)) * 26) * (t < 150 ? 1 : 0);
            int jx = (int) (Math.sin((t - 66) * 0.14) * 22);
            person(g, "player", px + jx, feet - hop, 0, 3, "malungkot", 0);
            if (t % 14 < 7) bubble(g, "ARAY!!", px + jx, 130, new Color(0xd9453b));
            stars(g, px + jx, feet - 150 - hop, 38, 4, t);
            g.setColor(new Color(0xd9453b)); Px.rect(g, px + jx - 18 + 6, feet - 36 - hop, 8, 4, new Color(0xd9453b));
        } else {
            int sy = Math.min(40, (t - 160) * 2);
            AffineTransform old = g.getTransform();
            g.translate(px, feet); g.scale(1, 1);
            person(g, "player", 0, 0 - Math.max(0, 40 - sy) / 2, 0, 3, "malungkot", 0);
            g.setTransform(old);
            if (t % 16 < 8) bubble(g, "HUHU... ANG SAKIT", px, 130, new Color(0x3a5a9a));
            for (int i = 0; i < 3; i++) Px.rect(g, px - 14 + i * 14, feet - 120 + ((t * 3 + i * 17) % 40), 3, 5, new Color(0x8fd0f0));
        }
        if (t >= 66 && t < 80) for (int i = 0; i < 6; i++) { double a = i * 1.05 + t; Px.rect(g, 340 + (int) (Math.cos(a) * (t - 64) * 3), 250 + (int) (Math.sin(a) * (t - 64) * 2), 6, 6, i % 2 == 0 ? YEL : WH); }
    }

    // ---------- FALL
    void drawFall(Graphics2D g) {
        int sc = t < 70 ? (int) (t * 6 * (1 - t / 130.0)) : (int) (70 * 6 * 0.46);
        road(g, sc, true);
        int px = 320, feet = 300;
        shadow(g, px, feet + 2, 80);
        if (t < 64) {
            int wf = (int) (t * Math.max(0.05, 0.28 * (1 - t / 80.0))) % 4;
            double bob = Math.abs(Math.sin(t * 0.3 * (1 - t / 100.0))) * 4;
            person(g, "player", px, feet - (int) bob, 3, 3, t > 30 ? "malungkot" : "normal", wf);
            for (int i = 0; i < 3 && t > 16; i++) Px.rect(g, px - 26 + i * 6 + ((t * 2 + i * 11) % 14), 150 + ((t * 4 + i * 23) % 40), 3, 6, new Color(0x8fd0f0));
            if (t > 30 && t % 18 < 9) Px.text(g, "HA... HA...", px - 30, 130, 2, WH);
            if (t > 52) bubble(g, "SANDALI... PAGOD...", px, 100, new Color(0x3a5a9a));
        } else if (t < 84) {
            double u = (t - 64) / 20.0, ang = u * u * Math.PI / 2;
            AffineTransform old = g.getTransform();
            g.translate(px, feet); g.rotate(ang);
            person(g, "player", 0, 0, 3, 3, "gulat", 1);
            g.setTransform(old);
            if (t > 76) Px.textC(g, "WAAH!", px - 60, 150, 2, new Color(0xd9453b));
        } else {
            double ang = Math.PI / 2;
            double get = t > 150 ? Math.min(1, (t - 150) / 36.0) : 0;
            ang *= 1 - get * get;
            int ty = t < 100 ? (int) (Math.sin((t - 84) * 0.8) * 3) : 0;
            AffineTransform old = g.getTransform();
            g.translate(px, feet + ty); g.rotate(ang);
            person(g, "player", 0, 0, 3, 3, t > 150 ? "gulat" : "malungkot", 0);
            g.setTransform(old);
            if (t < 150) {
                stars(g, px + 70, feet - 60, 34, 4, t);
                if (t < 100) for (int i = 0; i < 8; i++) { double a = i * 0.8; Px.rect(g, px + 40 + (int) (Math.cos(a) * (t - 82) * 3), feet - 10 - (int) (Math.abs(Math.sin(a)) * (t - 82) * 2), 6, 6, new Color(0xe8c898)); }
                if (t > 110 && t % 24 < 12) bubble(g, "NAHILO AKO...", px + 40, 150, new Color(0x3a5a9a));
            } else if (t > 170) bubble(g, "KAILANGAN KO MAGPAHINGA!", px, 100, new Color(0xd9453b));
        }
    }

    // ---------- loob ng bahay
    void room(Graphics2D g) {
        for (int y = 0; y < 150; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0xd8b878), new Color(0xc49a5a), y / 150.0));
        for (int x = 0; x < IW; x += 18) Px.rect(g, x, 0, 2, 150, new Color(0xa8803e, true));
        Px.rect(g, 0, 150, IW, 210, new Color(0xa8723e));
        for (int y = 156; y < IH; y += 16) Px.rect(g, 0, y, IW, 2, new Color(0x8a5a2e));
        Px.rect(g, 0, 144, IW, 8, new Color(0x6a4a24));
        Px.box(g, 60, 30, 100, 78, new Color(0x4a3a20), K); Px.rect(g, 66, 36, 88, 66, new Color(0xcdeeff)); Px.rect(g, 106, 36, 4, 66, new Color(0x4a3a20));
        Px.box(g, 470, 40, 60, 50, new Color(0x5a3a28), K); Px.rect(g, 476, 46, 48, 38, new Color(0xf2dca8)); Px.rect(g, 494, 52, 12, 22, new Color(0xd9453b));
    }

    void belt(Graphics2D g, int x, int y, double ang, int len) {
        Graphics2D d = (Graphics2D) g.create();
        d.translate(x, y); d.rotate(ang);
        Px.rect(d, 0, -3, len, 6, new Color(0x3a2418)); Px.rect(d, 0, -3, len, 2, new Color(0x6a4428));
        for (int i = 8; i < len; i += 12) Px.rect(d, i, 0, 3, 1, new Color(0x9a7a50));
        Px.rect(d, len - 4, -6, 12, 12, new Color(0xe8c547)); Px.rect(d, len - 1, -3, 6, 6, new Color(0x7a5a18));
        d.dispose();
    }

    // ---------- SPANK
    void drawSpank(Graphics2D g) {
        room(g);
        String fk = who;
        int fx = 190, px = 450, feet = 318;
        shadow(g, fx, feet + 2, 100); shadow(g, px, feet + 2, 90);
        int[] hits = {90, 140, 190};
        int phase = 0; for (int h : hits) if (t >= h) phase++;
        double since = 999; for (int h : hits) if (t >= h) since = t - h;
        boolean swing = since < 18;
        // tatay / nanay
        int bob = t < 80 ? (int) (Math.sin(t * 0.5) * 2) : 0;
        person(g, fk, fx, feet + bob, 3, 3, "galit", 0);
        // sintoron: nakataas bago humampas
        double ang;
        if (t < hits[0] - 22) ang = -1.1 + Math.sin(t * 0.3) * 0.08;
        else if (swing) ang = -1.2 + Math.min(1, since / 8.0) * 2.1;
        else ang = -1.2;
        belt(g, fx + 40, feet - 82, ang, 96);
        // bata: nakayuko / umiiyak
        int sq = swing ? 8 : 0;
        AffineTransform old = g.getTransform();
        g.translate(px, feet); g.scale(1, 1);
        double shake = t > hits[0] ? Math.sin(t * 1.1) * (swing ? 5 : 2) : 0;
        person(g, "player", (int) shake, sq, 2, 3, t < 60 ? "gulat" : "malungkot", 0);
        g.setTransform(old);
        if (t > 40 && t < 80 && t % 16 < 8) bubble(g, who.equals("kim") ? "HINDI MO AKO SINUNOD!" : "HINDI MO AKO SINUNOD!", fx + 60, 76, new Color(0xd9453b));
        if (since < 20) { Px.textC(g, "PAK!", px - 40 - (int) since, 150 - (int) since, 3, new Color(0xd9453b)); stars(g, px, feet - 140, 34, 4, t); }
        if (t > hits[0] + 30 && t % 24 < 12 && since > 20) bubble(g, t > hits[2] ? "SORRY PO... SUSUNOD NA PO!" : "ARAY KO PO!", px, 76, new Color(0x3a5a9a));
        if (t > hits[0] + 10) for (int i = 0; i < 3; i++) Px.rect(g, px - 18 + i * 14, feet - 120 + ((t * 3 + i * 17) % 40), 3, 5, new Color(0x8fd0f0));
    }

    // ---------- BOOK
    void drawBook(Graphics2D g) {
        room(g);
        int fx = 150, px = 480, feet = 318;
        shadow(g, fx, feet + 2, 100); shadow(g, px, feet + 2, 90);
        person(g, who, fx, feet, 3, 3, "galit", 0);
        if (t < 28) bubble(g, "ANAK! ANONG ORAS NA?!", fx + 70, 70, new Color(0xd9453b));
        boolean hit = t >= 96;
        person(g, "player", px + (hit ? (int) (Math.sin(t * 0.9) * 3) : 0), feet, 2, 3, t < 96 ? "gulat" : "malungkot", 0);
        if (t >= 28 && t < 96) {
            double u = (t - 28) / 68.0;
            int bx = 210 + (int) (u * 240), by = 200 - (int) (Math.sin(u * Math.PI) * 60) + (int) (u * 30);
            AffineTransform old = g.getTransform();
            g.translate(bx, by); g.rotate(t * 0.5);
            Px.box(g, -14, -10, 28, 20, new Color(0x2a5a9a), K); Px.rect(g, -12, -8, 24, 3, new Color(0xe8e0c0)); Px.rect(g, -10, -2, 16, 2, YEL);
            g.setTransform(old);
        }
        if (hit) {
            if (t < 120) { Px.textC(g, "BOG!", px - 50, 120, 3, new Color(0xd9453b)); stars(g, px, feet - 150, 36, 5, t); }
            if (t > 112 && t % 20 < 10) bubble(g, "ARAY! SORRY PO!", px - 20, 76, new Color(0x3a5a9a));
            Px.box(g, px + 30, feet - 14, 28, 20, new Color(0x2a5a9a), K);
        }
    }

    // ---------- FLASHLIGHT
    void drawFlash(Graphics2D g) {
        room(g);
        int fx = 150, px = 480, feet = 318;
        shadow(g, fx, feet + 2, 100); shadow(g, px, feet + 2, 90);
        int bob = t < 34 ? (int) (Math.sin(t * 0.5) * 2) : 0;
        person(g, who, fx, feet + bob, 3, 3, "galit", 0);
        if (t < 34) bubble(g, "HINDI MO AKO SINUNOD!", fx + 70, 70, new Color(0xd9453b));
        boolean hit = t >= 98;
        person(g, "player", px + (hit ? (int) (Math.sin(t * 0.9) * 3) : 0), feet, 2, 3, hit ? "malungkot" : "gulat", 0);
        if (t >= 34 && t < 98) {
            double u = (t - 34) / 64.0;
            int bx = 215 + (int) (u * 235), by = 205 - (int) (Math.sin(u * Math.PI) * 55) + (int) (u * 30);
            AffineTransform old = g.getTransform();
            g.translate(bx, by); g.rotate(t * 0.6);
            flashlight(g);
            g.setTransform(old);
        }
        if (hit) {
            if (t < 124) { Px.textC(g, "TOK!", px - 50, 120, 3, new Color(0xd9453b)); stars(g, px, feet - 150, 36, 5, t); }
            if (t > 116 && t % 20 < 10) bubble(g, "ARAY! SORRY PO!", px - 20, 76, new Color(0x3a5a9a));
            AffineTransform old = g.getTransform();
            g.translate(px + 44, feet - 4); g.rotate(0.25);
            g.setColor(new Color(255, 240, 150, 70)); g.fillPolygon(new int[]{14, 90, 90}, new int[]{0, -26, 26}, 3);
            flashlight(g);
            g.setTransform(old);
        }
    }

    static void flashlight(Graphics2D g) {
        Px.box(g, -14, -5, 22, 10, new Color(0x4a4a55), K); Px.rect(g, -12, -3, 18, 2, new Color(0x8a8a98));
        Px.box(g, 8, -8, 10, 16, new Color(0x2f2f38), K); Px.rect(g, 17, -5, 3, 10, new Color(0xfff2a0));
        Px.rect(g, -6, -6, 4, 12, new Color(0xd9453b));
    }

    // ---------- tricycle
    static void trike(Graphics2D g, int x, int y, int t2, boolean riders, boolean drive) {
        Color body = new Color(0x2f6ab0), body2 = new Color(0xe8c547);
        int bob = drive ? (int) (Math.sin(t2 * 0.9) * 1.2) : 0;
        y += bob;
        shadow(g, x + 20, y + 3, 190);
        // sidecar
        Px.box(g, x - 62, y - 52, 92, 42, body, K); Px.rect(g, x - 60, y - 22, 88, 8, body2);
        Px.rect(g, x - 60, y - 54, 88, 3, Px.lt(body, 0.4));
        if (riders) { /* mga sakay ay iginuhit bago ito */ }
        // motor
        Px.box(g, x + 28, y - 36, 46, 26, body, K); Px.rect(g, x + 30, y - 16, 42, 5, body2);
        Px.rect(g, x + 58, y - 52, 5, 18, new Color(0x3a3a4a)); Px.rect(g, x + 52, y - 54, 18, 4, new Color(0x3a3a4a));
        Px.rect(g, x + 28, y - 60, 24, 3, new Color(0x2a2a30)); // bubong
        Px.rect(g, x + 26, y - 60, 4, 26, new Color(0x2a2a30));
        // gulong
        for (int[] w : new int[][]{{x - 40, y}, {x + 20, y}, {x + 62, y}}) {
            Px.oval(g, w[0] - 14, w[1] - 20, 28, 28, new Color(0x1a1a22)); Px.oval(g, w[0] - 8, w[1] - 14, 16, 16, new Color(0x8a8a98));
            double a = t2 * 0.5; g.setColor(new Color(0x2a2a30)); g.drawLine(w[0], w[1] - 6, w[0] + (int) (Math.cos(a) * 7), w[1] - 6 + (int) (Math.sin(a) * 7));
        }
        if (drive && t2 % 12 < 6) { for (int i = 0; i < 3; i++) Px.oval(g, x - 78 - i * 10, y - 10 - i * 4, 8, 8, new Color(160, 160, 160, 120 - i * 30)); }
    }

    void drawTrike(Graphics2D g) {
        boolean ride = t < 250;
        int scroll = ride ? t * 7 : 250 * 7;
        if (ride) road(g, scroll, true);
        else {
            beachBg(g, true);
        }
        if (ride) {
            int base = 300;
            // mga sakay (nasa likod ng sidecar panel)
            Shape oc = g.getClip(); g.setClip(0, 0, IW, base - 28);
            person(g, "kim", 290, base - 22 + (int) (Math.sin(t * 0.9) * 1), 3, 2, "masaya", 0);
            person(g, "player", 250, base - 18 + (int) (Math.sin(t * 0.9 + 1) * 1), 3, 2, "masaya", 0);
            person(g, "badong", 366, base - 26 + (int) (Math.sin(t * 0.9) * 1), 3, 2, "masaya", 0);
            g.setClip(oc);
            trike(g, 320, base, t, true, true);
            if (t > 20 && t < 120) bubble(g, "TARA, LIGO TAYO SA DAGAT!", 320, 60, new Color(0x2f6ab0));
            if (t > 150 && t < 240) bubble(g, "YEHEY! DAGAT!", 250, 60, new Color(0xd9453b));
        } else {
            double u = (t - 250) / 170.0;
            int base = 318;
            int x0 = 90 + (int) (u * 120);
            String[] ks = {"badong", "kim", "player"};
            int[] off = {0, 66, 128};
            for (int i = 0; i < 3; i++) person(g, ks[i], x0 + off[i] + (i == 2 ? (int) (Math.sin(t * 0.3) * 4) : 0), base - (int) (Math.abs(Math.sin(t * 0.18 + i)) * (i == 2 ? 10 : 3)), 3, 3, "masaya", (t / 8 + i) % 4);
            // dala: bag at salbabida
            Px.box(g, x0 + 20, base - 54, 28, 20, new Color(0xe86a6a), K);
            Px.oval(g, x0 + off[2] + 14, base - 62, 20, 20, new Color(0xff77a8)); Px.oval(g, x0 + off[2] + 19, base - 57, 10, 10, new Color(0xdff3ff));
            if (t > 300 && t < 400) bubble(g, "HALINA! SA TUBIG NA TAYO!", 330, 52, new Color(0x2f6ab0));
        }
    }

    // ---------- dalampasigan
    void beachBg(Graphics2D g, boolean dusk) {
        Color top = dusk ? new Color(0xf2a35c) : new Color(0x7ec8f0), bot = dusk ? new Color(0xffe6a8) : new Color(0xdff3ff);
        sky(g, top, bot, 150);
        sun(g, 470, 118, 26, dusk ? new Color(0xffd35c) : new Color(0xfff4b0));
        for (int i = 0; i < 3; i++) { int cx = (i * 230 + t / 3) % 800 - 80; g.setColor(new Color(255, 255, 255, 140)); g.fillOval(cx, 40 + i * 16, 100, 20); }
        // dagat
        for (int y = 150; y < 232; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x3a8fd0), new Color(0x7fd0e8), (y - 150) / 82.0));
        for (int i = 0; i < 18; i++) { int x = ((i * 47 + t) % 700) - 30, y = 156 + (i * 13) % 70; Px.rect(g, x, y, 16, 2, new Color(255, 255, 255, 110)); }
        if (dusk) for (int i = 0; i < 14; i++) Px.rect(g, 440 + (int) (Math.sin(t * 0.07 + i) * 8) - i * 2, 152 + i * 5, 28 + i * 4, 2, new Color(255, 240, 180, 140));
        // buhangin
        Px.rect(g, 0, 232, IW, 128, new Color(0xe8d8a0)); Px.rect(g, 0, 226, IW, 8, new Color(255, 255, 255, 160));
        int fo = (int) (Math.sin(t * 0.05) * 6);
        Px.rect(g, 0, 232 + fo, IW, 4, new Color(255, 255, 255, 190));
        for (int i = 0; i < 30; i++) Px.rect(g, (i * 71) % IW, 250 + (i * 37) % 100, 3, 2, new Color(0xc9b078));
        // niyog
        for (int x : new int[]{40, 590}) {
            Px.rect(g, x, 120, 8, 120, new Color(0x6a4a2a));
            for (int i = 0; i < 6; i++) { double a = -Math.PI * 0.9 + i * 0.35; g.setColor(new Color(0x2f7a3a)); g.setStroke(new BasicStroke(5f)); g.drawLine(x + 4, 120, x + 4 + (int) (Math.cos(a) * 50), 120 + (int) (Math.sin(a) * 30 + 14)); }
            g.setStroke(new BasicStroke(1f));
        }
    }

    // ---------- SWIM
    void drawSwim(Graphics2D g) {
        beachBg(g, true);
        int wl = 252; // linya ng tubig para sa mga ulo
        double wob = Math.sin(t * 0.07);
        // dagat sa harap (mas malalim)
        for (int y = 232; y < IH; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x4aa8d8), new Color(0x2a78b8), (y - 232) / 128.0));
        for (int i = 0; i < 30; i++) { int x = ((i * 59 + t * 2) % 720) - 40, y = 240 + (i * 29) % 110; Px.rect(g, x, y, 20, 2, new Color(255, 255, 255, 80)); }
        // mga tauhan: nakalubog ang katawan
        double jump = 0, jx = 0;
        boolean thrown1 = t >= 150 && t < 176, thrown2 = t >= 300 && t < 326;
        String[] ks = {"kim", "badong", "player"};
        int[] xs = {170, 330, 470};
        for (int i = 0; i < 3; i++) {
            int bx = xs[i], by = wl + 48 + (int) (Math.sin(t * 0.06 + i * 2) * 5);
            if (i == 2) {
                if (thrown1 || thrown2) { double u = ((thrown1 ? t - 150 : t - 300)) / 26.0; by = wl + 48 - (int) (Math.sin(u * Math.PI) * 110); bx = 400 + (int) (u * 90); }
                else if (t > 150 && t < 300) { bx = 490; }
            }
            Shape oc = g.getClip(); boolean cut = !(i == 2 && (thrown1 || thrown2));
            if (cut) g.setClip(0, 0, IW, wl + 22 + (int) (wob * 3));
            person(g, ks[i], bx, by, i == 1 ? 3 : 0, 3, t % 120 < 60 ? "masaya" : "gulat", 0);
            g.setClip(oc);
            if (cut) { Px.rect(g, bx - 60, wl + 20 + (int) (wob * 3), 120, 3, new Color(255, 255, 255, 170)); }
            if (i == 2 && !cut) shadow(g, 470, wl + 60, 40);
        }
        // tubig sa harap ng mga katawan
        g.setColor(new Color(60, 150, 210, 110)); g.fillRect(0, wl + 22, IW, 40);
        for (int x = 0; x < IW; x += 4) Px.rect(g, x, wl + 22 + (int) (Math.sin((x + t * 3) * 0.06) * 2), 4, 2, new Color(255, 255, 255, 150));
        // talsik
        if (t == 176 || t == 326 || (t > 176 && t < 200) || (t > 326 && t < 350)) {
            int st = t > 300 ? t - 326 : t - 176;
            for (int i = 0; i < 12; i++) { double a = -0.4 - i * 0.22; Px.rect(g, 492 + (int) (Math.cos(a) * st * 3) , wl + 28 + (int) (Math.sin(a) * st * 3) + st, 6, 6, new Color(220, 245, 255)); }
        }
        // bola ng tubig-dagat
        int ballX = 120 + (t * 2) % 420, ballY = 215 - (int) (Math.abs(Math.sin(t * 0.07)) * 50);
        Px.oval(g, ballX, ballY, 22, 22, new Color(0xffd35c)); Px.rect(g, ballX + 9, ballY, 4, 22, new Color(0xd9453b)); Px.rect(g, ballX, ballY + 9, 22, 4, new Color(0x41a6f6));
        // dayalogo
        if (t > 40 && t < 130) bubble(g, "ANG LAMIG NG TUBIG!", 170, 112, new Color(0xd9453b));
        if (t > 100 && t < 150) bubble(g, "MAG-INGAT KAYO, ANAK!", 400, 112, new Color(0x2f6ab0));
        if (t > 176 && t < 250) bubble(g, "HAHAHA! ULIT PO, TATAY!", 440, 90, new Color(0x3a8f40));
        if (t > 330 && t < 420) bubble(g, "ANG SAYA NATIN!", 300, 112, new Color(0xd9453b));
        if (t > 20 && t % 75 < 8) Px.text(g, "HAHAHA", 140 + (t % 160), 130, 2, WH);
    }

    // ---------- PACK
    void drawPack(Graphics2D g) {
        beachBg(g, true);
        g.setColor(new Color(40, 10, 60, 70)); g.fillRect(0, 0, IW, IH);
        int base = 316;
        double fold = Math.min(1, t / 140.0);
        // banig
        int mw = (int) (170 - 120 * fold), mh = 40;
        Px.box(g, 270, base - 28, mw, mh, new Color(0xe86a6a), K);
        for (int i = 0; i < mw; i += 8) Px.rect(g, 271 + i, base - 27, 3, mh - 2, new Color(0xff9a8a));
        // tuwalya
        Px.box(g, 160, base - 26, 50, 22, new Color(0x41a6f6), K); Px.rect(g, 162, base - 20, 46, 3, WH);
        // bag
        double bagFill = Math.min(1, Math.max(0, (t - 80) / 120.0));
        Px.box(g, 200, base - 48, 60, 38, new Color(0xe8c547), K); Px.rect(g, 206, base - 54, 48, 8, new Color(0xc9a24f));
        // mga item na lumilipad papasok sa bag
        for (int i = 0; i < 3; i++) {
            double u = ((t - 90 - i * 40) / 40.0);
            if (u > 0 && u < 1) { Px.oval(g, 290 - (int) (u * 70), base - 20 - (int) (Math.sin(u * Math.PI) * 50), 14, 14, new Color[]{new Color(0xff77a8), new Color(0x9ad6ff), new Color(0xe8e8f0)}[i]); }
        }
        int bw = (int) (Math.sin(t * 0.2) * 2);
        person(g, "kim", 130, base + bw, 3, 3, t < 200 ? "masaya" : "normal", 0);
        person(g, "badong", 400, base - bw, 2, 3, "masaya", 0);
        person(g, "player", 320, base - (t % 40 < 20 ? 3 : 0), 0, 3, "masaya", 0);
        if (t > 30 && t < 120) bubble(g, "{NAME}, TULUNGAN MO NAKO!".replace("{NAME}", name.isEmpty() ? "ANAK" : name), 140, 76, new Color(0xd9453b));
        if (t > 130 && t < 210) bubble(g, "OPO, NAY! HETO NA PO ANG SLIPPERS!", 330, 100, new Color(0x3a8f40));
        if (t > 215) bubble(g, "SIGE, UWI NA TAYO!", 410, 76, new Color(0x2f6ab0));
        // papalubog na araw: lumalamlam
        g.setColor(new Color(10, 0, 40, (int) (60 * Math.min(1, t / 300.0)))); g.fillRect(0, 0, IW, IH);
    }

    // ---------- GOHOME
    void drawHome(Graphics2D g) {
        double night = Math.min(1, t / 160.0);
        sky(g, Px.lerpC(new Color(0xd96a3a), new Color(0x0e1230), night), Px.lerpC(new Color(0xffc080), new Color(0x2a2a5a), night), 190);
        if (night > 0.4) for (int i = 0; i < 40; i++) Px.rect(g, (i * 97) % IW, (i * 31) % 120, 2, 2, new Color(255, 255, 230, (int) (200 * (night - 0.4) * (0.6 + 0.4 * Math.sin(t * 0.1 + i)))));
        Px.oval(g, 500, 40, 40, 40, new Color(255, 250, 220, (int) (240 * night)));
        int scroll = t * 3;
        for (int x = 0; x < IW; x += 4) { int hy = 190 - (int) (24 + 12 * Math.sin((x + scroll / 4) * 0.012)); Px.rect(g, x, hy, 4, 190 - hy, Px.lerpC(new Color(0x6a4a5a), new Color(0x10142a), night)); }
        Px.rect(g, 0, 190, IW, 170, Px.lerpC(new Color(0x4aa347), new Color(0x1a3a2a), night));
        Px.rect(g, 0, 244, IW, 90, Px.lerpC(new Color(0xd9b27a), new Color(0x3a3a4a), night));
        for (int i = 0; i < 9; i++) { int x = ((i * 120 - scroll * 2) % 1080 + 1080) % 1080 - 50; Px.rect(g, x, 290, 40, 3, Px.lerpC(new Color(0xc9a06a), new Color(0x4a4a5a), night)); }
        // bahay na may ilaw sa dulo
        int hx = 520 - Math.min(160, t / 3);
        Px.box(g, hx, 130, 120, 70, Px.lerpC(new Color(0xc9a24f), new Color(0x2a2430), night), K); Px.rect(g, hx - 10, 112, 140, 20, Px.lerpC(new Color(0xc9a24f), new Color(0x3a2a20), night));
        Px.rect(g, hx + 20, 152, 24, 22, new Color(0xffe08a)); Px.rect(g, hx + 76, 152, 24, 22, new Color(0xffe08a));
        // mga alitaptap
        for (int i = 0; i < 14; i++) { double a = t * 0.03 + i; if (night > 0.5) { int fx = (i * 83 + (int) (Math.sin(a) * 30)) % IW, fy = 220 + (i * 41) % 90 + (int) (Math.cos(a) * 14); g.setColor(new Color(220, 255, 120, (int) (200 * Math.abs(Math.sin(a * 2))))); g.fillRect(fx, fy, 3, 3); } }
        int base = 320, x0 = 200;
        // si Tatay may buhat na bata
        int step = (int) (Math.sin(t * 0.18) * 2);
        shadow(g, x0 + 60, base + 2, 130);
        person(g, "kim", x0 - 30, base + step, 3, 3, "normal", (t / 9) % 4);
        person(g, "badong", x0 + 70, base - step, 3, 3, "masaya", (t / 9) % 4);
        // ang bata, nakasakay sa likod ni tatay (nakapikit)
        Shape oc = g.getClip();
        person(g, "player", x0 + 52, base - 54 - step, 3, 2, "malungkot", 0);
        if (t % 70 < 35) Px.text(g, "ZZZ", x0 + 40 + (t % 35), base - 150 - (t % 35) / 2, 2, WH);
        if (t > 40 && t < 140) bubble(g, "PAGOD NA SI {NAME}...".replace("{NAME}", name.isEmpty() ? "ANAK" : name), 220, 70, new Color(0x2f6ab0));
        if (t > 190 && t < 300) bubble(g, "TULOG NA, ANAK. UWI NA TAYO.", 330, 70, new Color(0x3a8f40));
    }
}
