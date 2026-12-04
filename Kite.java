import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * SARANGGOLA (opsyonal na aktibidad ng Kabanata 2)
 *   1) GAWIN:  4 hakbang, pindutin ang E / SPACE / KLIK kapag nasa berdeng bahagi ang marka.
 *   2) LIPAD:  pataas nang pataas ang saranggola. A/D (o kaliwa/kanan) = iwasan ang mga ibon,
 *              W = bilisan, S = bagalan. Kapag naabot ang dulo ng sinulid, panalo!
 */
final class Kite {
    static final int IW = 640, IH = 360;
    static final Color K = Px.K, WH = Px.WH, YELLOW = Px.YELLOW, LIME = Px.LIME, RED = Px.RED, LGRAY = Px.LGRAY, DGRAY = Px.DGRAY, NAVY = Px.NAVY;
    final BuhayBataVer2 gm;
    final Chapter2 ch;

    Kite(BuhayBataVer2 gm, Chapter2 ch) { this.gm = gm; this.ch = ch; }

    Color paper() { return new Color(0xd9453b); }

    // =====================================================================
    //  PAGGAWA
    // =====================================================================
    static final String[] STEP = {"IKRUSAN ANG DALAWANG TINGTING", "I-DIKIT ANG PAPEL GAMIT ANG KANIN", "TALIAN ANG SINULID SA GITNA", "LAGYAN NG BUNTOT NA RETASO"};
    static final String[] STEP_OK = {"MATIBAY ANG BALANGKAS!", "WALANG BUTAS ANG PAPEL!", "MAHIGPIT ANG TALI!", "ANG GANDA NG BUNTOT!"};
    int bStep, bT, msgT, finT, shakeT;
    double meter, zoneC, zoneW;
    int meterDir = 1;
    String msg = "";
    boolean built;

    void startBuild() {
        bStep = 0; bT = 0; msgT = 0; finT = 0; built = false; meter = 0; meterDir = 1; msg = "";
        newZone();
    }

    void newZone() {
        zoneW = Math.max(0.12, 0.26 - bStep * 0.035);
        zoneC = 0.25 + (Px.hash(bStep * 7 + bT, 3) % 500) / 1000.0;
        meter = 0; meterDir = 1;
    }

    void updateBuild() {
        bT++;
        if (msgT > 0) msgT--;
        if (shakeT > 0) shakeT--;
        if (built) { finT++; if (finT == 80) ch.kiteBuilt(); return; }
        double sp = 0.014 + bStep * 0.0035;
        meter += meterDir * sp;
        if (meter >= 1) { meter = 1; meterDir = -1; } else if (meter <= 0) { meter = 0; meterDir = 1; }
    }

    void buildPress() {
        if (built || ch.gm.transDir != 0) return;
        if (Math.abs(meter - zoneC) <= zoneW / 2) {
            msg = STEP_OK[bStep]; msgT = 70; gm.audio.play("tusok");
            gm.burst(IW / 2.0, 150, 8, YELLOW, WH, LIME);
            bStep++; bT += 17;
            if (bStep >= 4) { built = true; finT = 0; gm.audio.play("win"); }
            else newZone();
        } else {
            msg = "SABLAY! SUBUKAN ULIT"; msgT = 50; shakeT = 8; gm.audio.play("back");
        }
    }

    /** guhit ng saranggola. (cx,cy)=gitna, s=laki, stage: 0 wala, 1 tingting, 2 papel, 3 sinulid, 4 buntot */
    void kiteShape(Graphics2D g, int cx, int cy, int w, int h, int stage, int t) {
        int top = cy - h / 2, bot = cy + h / 2, lf = cx - w / 2, rt = cx + w / 2;
        Color pc = paper();
        if (stage >= 4) {   // buntot
            for (int i = 0; i < 9; i++) {
                int tx = cx + (int) (Math.sin(t * 0.08 + i * 0.7) * (3 + i)), ty = bot + 6 + i * 9;
                Color c = (i % 2 == 0) ? YELLOW : RED;
                Px.rect(g, tx - 4, ty, 9, 5, c); Px.rect(g, tx - 4, ty, 9, 1, Px.lt(c, 0.35));
                if (i > 0) { int px2 = cx + (int) (Math.sin(t * 0.08 + (i - 1) * 0.7) * (2 + i)); Px.rect(g, Math.min(tx, px2), ty - 4, 1, 4, DGRAY); }
            }
        }
        if (stage >= 2) {   // papel
            int[] xs = {cx, rt, cx, lf}, ys = {top, cy - h / 8, bot, cy - h / 8};
            g.setColor(Px.dk(pc, 0.5)); g.fillPolygon(new int[]{cx, rt + 2, cx, lf - 2}, new int[]{top - 2, cy - h / 8, bot + 2, cy - h / 8}, 4);
            g.setColor(pc); g.fillPolygon(xs, ys, 4);
            g.setColor(Px.lt(pc, 0.3)); g.fillPolygon(new int[]{cx, cx - 1, lf + 3}, new int[]{top + 3, cy - h / 8, cy - h / 8}, 3);
            g.setColor(YELLOW); g.fillPolygon(new int[]{cx, cx + w / 6, cx, cx - w / 6}, new int[]{cy - h / 8 - h / 6, cy - h / 8, cy - h / 8 + h / 6, cy - h / 8}, 4);
        }
        if (stage >= 1) {   // tingting
            g.setColor(new Color(0x6a4a24)); g.setStroke(new BasicStroke(Math.max(2, w / 30f)));
            g.drawLine(cx, top, cx, bot); g.drawLine(lf, cy - h / 8, rt, cy - h / 8);
            g.setStroke(new BasicStroke(1f));
            Px.rect(g, cx - 2, cy - h / 8 - 2, 5, 5, new Color(0xd9b27a));
        }
        if (stage >= 3) {   // sinulid
            g.setColor(WH); g.drawLine(cx, cy - h / 8, cx, bot); g.drawLine(lf, cy - h / 8, cx, bot); g.drawLine(rt, cy - h / 8, cx, bot);
            Px.rect(g, cx - 2, bot - 1, 4, 4, WH);
        }
    }

    void drawBuild(Graphics2D g) {
        int f = gm.frame;
        int sx = shakeT > 0 ? gm.rnd.nextInt(5) - 2 : 0;
        // bukid sa hapon
        for (int y = 0; y < 150; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x7fc8f0), new Color(0xd8f0ff), y / 150.0));
        for (int x = 0; x < IW; x++) { int hy = 128 - (int) (10 * Math.sin(x / 40.0) + 6 * Math.sin(x / 13.0)); Px.rect(g, x, hy, 1, 30, new Color(0x6ab85a)); }
        for (int y = 150; y < IH; y += 2) for (int x = 0; x < IW; x += 4) { int n = Px.hash(x, y) % 9; Px.rect(g, x, y, 4, 2, n == 0 ? new Color(0x3a8f40) : (n == 1 ? new Color(0x5fb852) : new Color(0x4aa347))); }
        for (int i = 0; i < 4; i++) { int cx = (int) ((i * 190 + f * 0.2) % (IW + 80)) - 40; C2Art.cloud(g, cx, 20 + (i % 2) * 24); }
        // mesang kahoy
        Px.rect(g, 90, 250, 460, 8, new Color(0, 0, 0, 50));
        Px.box(g, 80, 176, 480, 70, new Color(0xa07a40), Px.DBROWN); Px.rect(g, 82, 178, 476, 3, new Color(0xc9a24f));
        for (int i = 0; i < 8; i++) Px.rect(g, 84 + i * 60, 184, 1, 58, new Color(0x7a5a28));
        Px.rect(g, 100, 246, 10, 40, Px.DBROWN); Px.rect(g, 530, 246, 10, 40, Px.DBROWN);
        // mga kasama
        Art.zoom(g, Art.look("kyle"), 50, 300, 0, 2, "masaya", null, f, 0);
        Art.zoom(g, Art.look("player"), 590, 300, 0, 2, "masaya", null, f, 0);
        // ang gamit sa mesa (maliit) + ang saranggola (malaki sa itaas)
        Px.text(g, "TINGTING", 108, 196, 1, new Color(0x3a2a14)); Px.text(g, "PAPEL", 228, 196, 1, new Color(0x3a2a14));
        Px.text(g, "SINULID", 340, 196, 1, new Color(0x3a2a14)); Px.text(g, "KANIN", 460, 196, 1, new Color(0x3a2a14));
        for (int i = 0; i < 3; i++) Px.rect(g, 108 + i * 3, 208 + i * 2, 36, 3, new Color(0x6a4a24));
        Px.rect(g, 228, 208, 40, 26, paper()); Px.rect(g, 232, 212, 14, 8, YELLOW);
        Px.ball(g, 345, 212, 24, 20, WH); Px.rect(g, 351, 218, 12, 2, LGRAY);
        Px.box(g, 462, 210, 34, 22, new Color(0xe8d8b0), Px.DBROWN); Px.oval(g, 466, 207, 26, 8, WH);
        kiteShape(g, IW / 2 + sx, 100, 120, 130, bStep, f);
        // pamagat ng hakbang
        Px.panel(g, 40, 8, IW - 80, 22, K, WH); Px.panel(g, 41, 9, IW - 82, 20, NAVY, K);
        Px.textC(g, built ? "TAPOS NA ANG SARANGGOLA!" : "HAKBANG " + (bStep + 1) + "/4:  " + STEP[bStep], IW / 2, 15, 1, built ? LIME : WH);
        // sukatan
        if (!built) {
            int bx = 120, by = 308, bw = 400, bh = 22;
            Px.panel(g, bx - 3, by - 3, bw + 6, bh + 6, K, WH);
            Px.rect(g, bx, by, bw, bh, DGRAY);
            int zx = bx + (int) ((zoneC - zoneW / 2) * bw), zw = (int) (zoneW * bw);
            Px.rect(g, zx, by, zw, bh, new Color(0x38b764)); Px.rect(g, zx, by, zw, 3, Px.lt(new Color(0x38b764), 0.5));
            int mx = bx + (int) (meter * bw);
            Px.rect(g, mx - 3, by - 6, 7, bh + 12, K); Px.rect(g, mx - 2, by - 5, 5, bh + 10, YELLOW);
            if ((f / 25) % 2 == 0) Px.textC(g, "E / SPACE / KLIK = IDIKIT SA BERDENG BAHAGI", IW / 2, by + bh + 8, 1, WH);
        }
        if (msgT > 0) Px.textC(g, msg, IW / 2, 266, 2, msg.startsWith("SABLAY") ? new Color(0xff8a8a) : LIME);
        if (built && finT > 20) Px.textC(g, "TARA, SUBUKAN NATIN SA BUKID!", IW / 2, 266, 2, YELLOW);
    }

    // =====================================================================
    //  LIPAD
    // =====================================================================
    static class Bird { double x, wy, vx, vy; int type, anim, seed; }

    final List<Bird> birds = new ArrayList<>();
    final double[][] clouds = new double[14][4];
    double alt, kx, kvx, speed, tilt;
    int lives, maxLives, invuln, flightT, spawnCd, endT, hintT, hitFlash;
    boolean ended, won;
    static final double GOAL = 2700, KY = 140, START_ALT = 60;

    void startFlight(int lv) {
        maxLives = lives = Math.min(6, lv); alt = START_ALT; kx = IW / 2.0; kvx = 0; speed = 1; tilt = 0; invuln = 60;
        flightT = 0; spawnCd = 90; endT = 0; ended = false; won = false; birds.clear(); hintT = 0; hitFlash = 0;
        for (int i = 0; i < clouds.length; i++) { clouds[i][0] = Px.hash(i, 3) % 700 - 30; clouds[i][1] = 100 + i * 210 + Px.hash(i, 7) % 120; clouds[i][2] = 0.4 + (Px.hash(i, 9) % 10) / 12.0; clouds[i][3] = i % 3; }
    }

    void key(int k) { /* gumagamit ng held() sa update */ }

    void update() {
        flightT++; if (invuln > 0) invuln--; if (hitFlash > 0) hitFlash--;
        if (ended) {
            endT++;
            if (endT == 100) { ch.kiteFinished(won); }
            return;
        }
        double dx = 0;
        if (gm.held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) dx -= 1;
        if (gm.held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) dx += 1;
        kvx += (dx * 3.1 - kvx) * 0.16;
        kx = Px.clamp(kx + kvx, 34, IW - 34);
        tilt += (kvx * 0.09 - tilt) * 0.15;
        double want = 1.0;
        if (gm.held(KeyEvent.VK_UP, KeyEvent.VK_W)) want = 1.75;
        if (gm.held(KeyEvent.VK_DOWN, KeyEvent.VK_S)) want = 0.45;
        speed += (want - speed) * 0.08;
        alt += speed * 0.95;
        // mga ibon
        spawnCd--;
        if (spawnCd <= 0 && alt < GOAL - 140) {
            Bird b = new Bird(); b.seed = gm.rnd.nextInt(100); b.type = (alt > 500 && gm.rnd.nextInt(3) == 0) ? 1 : 0;
            b.wy = alt + 330 + gm.rnd.nextInt(80);
            if (b.type == 0) { boolean fromLeft = gm.rnd.nextBoolean(); b.x = fromLeft ? -30 : IW + 30; b.vx = (fromLeft ? 1 : -1) * (1.2 + gm.rnd.nextDouble() * 1.2 + alt / 1800.0); b.vy = -0.2; }
            else { b.x = 60 + gm.rnd.nextInt(IW - 120); b.vx = 0; b.vy = -0.5; }
            birds.add(b);
            spawnCd = (int) Math.max(26, 78 - alt / 55.0 + gm.rnd.nextInt(30));
            if (gm.rnd.nextInt(4) == 0) gm.audio.play("chirp");
        }
        for (Iterator<Bird> it = birds.iterator(); it.hasNext();) {
            Bird b = it.next(); b.anim++;
            b.x += b.vx; b.wy += b.vy - speed * 0.0;
            if (b.type == 1) { b.x += Math.signum(kx - b.x) * 0.55; b.wy -= 0.35; }   // sumisid papunta sa saranggola
            else b.wy += Math.sin(b.anim * 0.1 + b.seed) * 0.35;
            if (b.wy < alt - 260 || b.x < -80 || b.x > IW + 80) { it.remove(); continue; }
            double sy = KY + (alt - b.wy);
            if (invuln == 0 && Math.abs(b.x - kx) < 24 && Math.abs(sy - KY) < 20) {
                lives--; invuln = 100; hitFlash = 10; gm.shake = 8; gm.audio.play("hit");
                gm.burst(kx, KY, 10, WH, paper(), YELLOW);
                it.remove();
                if (lives <= 0) { ended = true; won = false; endT = 0; gm.audio.play("lose"); }
            }
        }
        for (double[] c : clouds) { c[0] += c[2] * 0.15 - kvx * 0.05; if (c[0] > IW + 50) c[0] = -60; if (c[0] < -70) c[0] = IW + 40; }
        if (!ended && alt >= GOAL) { ended = true; won = true; endT = 0; gm.audio.play("win"); gm.burst(kx, KY, 20, YELLOW, WH, LIME, paper()); }
    }

    // ---------------------------------------------------------------- drawing
    void drawBird(Graphics2D g, int x, int y, int anim, int dir, int type) {
        Color b = type == 1 ? new Color(0x3a1a2a) : new Color(0x2a2a3a);
        int w = (anim / 5) % 4, dy = new int[]{-5, -1, 3, -1}[w];
        Px.oval(g, x - 8, y - 4, 16, 9, b); Px.oval(g, dir > 0 ? x + 4 : x - 12, y - 6, 8, 7, b);
        Px.rect(g, dir > 0 ? x + 11 : x - 15, y - 3, 4, 2, YELLOW); Px.rect(g, dir > 0 ? x + 8 : x - 9, y - 5, 2, 2, WH);
        g.setColor(b);
        g.fillPolygon(new int[]{x - 3, x + 5, x}, new int[]{y - 2, y - 2, y + dy - 12}, 3);
        g.fillPolygon(new int[]{x - 3, x + 5, x + 1}, new int[]{y + 2, y + 2, y + (dy > 0 ? 9 : 8) + dy / 2}, 3);
        Px.rect(g, dir > 0 ? x - 13 : x + 8, y - 1, 5, 3, b);
        if (type == 1) Px.rect(g, dir > 0 ? x + 8 : x - 9, y - 5, 2, 2, RED);
    }

    void draw(Graphics2D g) {
        // langit: mas matingkad habang tumataas
        double hp = Px.clamp(alt / GOAL, 0, 1);
        Color top = Px.lerpC(new Color(0x5fb8f0), new Color(0x2a58c8), hp), bot = Px.lerpC(new Color(0xcdeeff), new Color(0x8fc8f8), hp);
        for (int y = 0; y < IH; y += 3) { double t = y / (double) IH; Px.rect(g, 0, y, IW, 3, Px.lerpC(top, bot, t)); }
        for (double[] c : clouds) {
            double sy = KY + (alt - c[1]);
            if (sy < -30 || sy > IH + 30) continue;
            int cx = (int) c[0], cy = (int) sy;
            if (c[3] == 0) C2Art.cloud(g, cx, cy); else { C2Art.cloud(g, cx, cy); C2Art.cloud(g, cx + 20, cy + 6); }
        }
        // lupa
        double gy = KY + alt;
        if (gy < IH + 20) {
            int g0 = (int) gy;
            for (int x = 0; x < IW; x++) { int hy = g0 - 10 - (int) (9 * Math.sin(x / 41.0) + 5 * Math.sin(x / 13.0 + 2)); Px.rect(g, x, hy, 1, IH - hy, new Color(0x6ab85a)); }
            for (int y = g0; y < IH; y += 2) for (int x = 0; x < IW; x += 4) { int n = Px.hash(x, y + (int) alt / 4) % 8; Px.rect(g, x, y, 4, 2, n == 0 ? new Color(0x3a8f40) : (n == 1 ? new Color(0x5fb852) : new Color(0x4aa347))); }
            Art.person(g, Art.look("kyle"), 280, g0 + 22, 1, 0, 0, "masaya", null, gm.frame, true);
            Art.person(g, Art.look("player"), 360, g0 + 28, 1, 0, 0, "masaya", null, gm.frame, true);
        }
        // sinulid
        int ky = (int) (KY + Math.sin(flightT * 0.07) * 3), kxi = (int) kx;
        double ax = IW / 2.0, ay = Math.max(KY + 40, gy - 24);
        if (gy > IH + 20) ay = IH + 40;
        g.setColor(new Color(255, 255, 255, 220));
        int px = kxi, py = ky + 36;
        for (int i = 1; i <= 24; i++) {
            double f = i / 24.0;
            int nx = (int) (kxi + (ax - kxi) * f + Math.sin(f * Math.PI) * (kvx * -10)), nyy = (int) (py + (ay - py) * f + Math.sin(f * Math.PI) * 6);
            g.drawLine(px, py, nx, nyy); px = nx; py = nyy;
        }
        // mga ibon
        for (Bird b : birds) { double sy = KY + (alt - b.wy); if (sy > -20 && sy < IH + 20) drawBird(g, (int) b.x, (int) sy, b.anim, b.vx >= 0 ? 1 : -1, b.type); }
        // saranggola
        if (invuln == 0 || (flightT / 4) % 2 == 0 || ended) {
            java.awt.geom.AffineTransform old = g.getTransform();
            g.rotate(tilt + (hitFlash > 0 ? Math.sin(flightT * 1.2) * 0.3 : 0), kxi, ky);
            kiteShape(g, kxi, ky, 52, 60, 4, flightT);
            g.setTransform(old);
        }
        // hangin
        for (int i = 0; i < 6; i++) { int wx = (int) ((i * 131 + flightT * (3 + speed * 2)) % IW), wy2 = (int) ((i * 79 + flightT * 6) % IH); g.setColor(new Color(255, 255, 255, 60)); g.drawLine(wx, IH - wy2, wx + 1, IH - wy2 - 8 - (int) (speed * 6)); }
        // HUD
        Px.panel(g, 6, 6, 124, 22, K, WH); Px.panel(g, 7, 7, 122, 20, NAVY, K);
        Px.text(g, "BUHAY", 13, 13, 1, WH);
        for (int i = 0; i < maxLives; i++) {
            int hx = 54 + i * 12, hy = 12; Color hc = i < lives ? new Color(0xe8445a) : new Color(0x4a4a5a);
            Px.rect(g, hx, hy, 4, 4, hc); Px.rect(g, hx + 5, hy, 4, 4, hc); Px.rect(g, hx - 1, hy + 2, 11, 3, hc); Px.rect(g, hx + 1, hy + 5, 7, 2, hc); Px.rect(g, hx + 3, hy + 7, 3, 1, hc);
        }
        int bx = IW - 36, by = 40, bh = 240;
        Px.panel(g, bx - 4, by - 4, 18, bh + 8, K, WH); Px.rect(g, bx, by, 10, bh, DGRAY);
        int fillH = (int) (bh * hp); Px.rect(g, bx, by + bh - fillH, 10, fillH, YELLOW);
        Px.rect(g, bx - 3, by + bh - fillH - 3, 16, 6, paper());
        Px.text(g, "DULO", bx - 6, by - 14, 1, WH);
        Px.textC(g, (int) (hp * 100) + "%", bx + 5, by + bh + 12, 1, WH);
        Px.textC(g, "SINULID", bx + 5, by + bh + 24, 1, LGRAY);
        if (flightT < 260 && (flightT / 20) % 2 == 0) {
            Px.panel(g, IW / 2 - 190, IH - 40, 380, 24, K, WH); Px.panel(g, IW / 2 - 189, IH - 39, 378, 22, NAVY, K);
            Px.textC(g, "A/D = LIKUAN ANG MGA IBON    W = BILIS    S = BAGAL", IW / 2, IH - 31, 1, WH);
        }
        if (hitFlash > 0) { g.setColor(new Color(255, 80, 80, hitFlash * 12)); g.fillRect(0, 0, IW, IH); }
        if (ended) {
            double a = Px.clamp(endT / 30.0, 0, 1);
            g.setColor(new Color(0, 0, 0, (int) (100 * a))); g.fillRect(0, 0, IW, IH);
            if (won) { Px.textC(g, "NAABOT ANG DULO NG SINULID!", IW / 2, 120, 2, YELLOW); Px.textC(g, "ANG TAAS NG LIPAD NG SARANGGOLA!", IW / 2, 150, 1, WH); }
            else { Px.textC(g, "NAPUNIT ANG SARANGGOLA!", IW / 2, 120, 2, new Color(0xff8a8a)); Px.textC(g, "PINAGTULUNGAN KASI NG MGA IBON...", IW / 2, 150, 1, WH); }
        }
    }
}
