import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * ANG KUWENTO NI LOLO JHOLO  (nilalaro ang horror story)
 * Ikaw si batang Jholo na tumatawid sa bukid nang gabi, may gasera lang na dala.
 *   WASD / arrows = lakad    SHIFT = takbo (mas mabilis maubos ang langis)
 *   SPACE (hawak) = itaas ang gasera: tinataboy ang multo pero malakas kumain ng langis
 *   E = "TABI-TABI PO" sa mga punso at lumang puno (para hindi magalit ang nakatira)
 * Pulutin ang bote ng langis. Makarating sa bahay sa dulo ng bukid.
 */
final class Horror {
    static final int IW = 640, IH = 360;
    static final int WW = 2680;
    static final Color K = Px.K, WH = Px.WH, YELLOW = Px.YELLOW, LIME = Px.LIME, RED = Px.RED, LGRAY = Px.LGRAY, DGRAY = Px.DGRAY, NAVY = Px.NAVY;
    final BuhayBataVer2 gm;
    final Chapter2 ch;

    Horror(BuhayBataVer2 gm, Chapter2 ch) { this.gm = gm; this.ch = ch; }

    // ---- mundo
    BufferedImage bg, dark;
    final List<Rectangle> solids = new ArrayList<>();
    static final int[][] TREES = {{90, 150, 1}, {230, 330, 0}, {360, 140, 1}, {470, 335, 1}, {640, 145, 0}, {820, 336, 1}, {930, 150, 1}, {1090, 338, 0}, {1250, 142, 1}, {1380, 334, 1},
        {1540, 148, 0}, {1700, 338, 1}, {1840, 146, 1}, {1990, 336, 0}, {2150, 144, 1}, {2290, 338, 1}, {2420, 142, 0}, {2600, 150, 1}};
    static final int[][] ROCKS = {{520, 232}, {1010, 208}, {1590, 262}, {2160, 226}};
    /** punso at lumang puno: x, y, uri (0 punso, 1 lumang balete) */
    static final int[][] SPOTS = {{720, 262, 0}, {1440, 196, 1}, {2050, 270, 0}};
    static final int[][] OIL = {{420, 270}, {900, 204}, {1220, 286}, {1760, 240}, {2230, 190}, {2380, 285}};
    static final int HOUSE_X = 2440, HOUSE_Y = 168;
    static final int[] CHECK = {40, 1330};
    static final String[][] STORY = {
        {"60", "LOLO: MADILIM ANG BUKID... ANG GASERA LANG ANG KAIBIGAN MO."},
        {"560", "LOLO: HUWAG KANG LILINGON. MAY NAKASUNOD DAW SA MGA NAGLALAKAD NANG GABI."},
        {"1000", "LOLO: NARINIG KO NOON ANG HUMAGULGOL SA TUBIGAN... PARANG BABAE."},
        {"1340", "LOLO: ILAWAN MO, APO! KAPAG MALAKAS ANG LIWANAG, UMAATRAS ANG MGA 'YAN!"},
        {"1800", "LOLO: KONTI NA LANG. NAKITA KO NA ANG ILAW NG BAHAY NAMIN SA DULO."},
        {"2250", "LOLO: PATAY NA ANG HANGIN... NGUNIT MAY HUMIHINGA SA LIKOD KO."}
    };

    // ---- manlalaro
    double px, py, walk, oil, cx;
    int dir, fails, hintT, caught, invuln, storyIdx, storyT, flickT, winT, introT, cp;
    boolean lantern, done;
    String story = "";
    int toastT; String toast = "";

    static class Ghost { double x, y; int spawn, stun, seed; boolean fleeing; }
    final List<Ghost> ghosts = new ArrayList<>();
    boolean[] greeted = new boolean[SPOTS.length], warned = new boolean[SPOTS.length];
    int[] warnT = new int[SPOTS.length];
    boolean[] oilTaken = new boolean[OIL.length];
    int heartT, lightRFlick;

    void start(int prevFails) {
        fails = prevFails; done = false; winT = 0; caught = 0; storyIdx = 0; storyT = 0; story = ""; hintT = 0; introT = 0; cp = 0; toastT = 0;
        px = 60; py = 250; dir = 3; oil = 100; walk = 0; lantern = false; invuln = 90; flickT = 0;
        ghosts.clear(); java.util.Arrays.fill(greeted, false); java.util.Arrays.fill(warned, false); java.util.Arrays.fill(warnT, 0); java.util.Arrays.fill(oilTaken, false);
        buildWorld();
        dark = new BufferedImage(IW, IH, BufferedImage.TYPE_INT_ARGB);
        gm.audio.setTrack("");
    }

    // ---------------------------------------------------------------- mundo
    void buildWorld() {
        solids.clear();
        bg = new BufferedImage(WW, IH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bg.createGraphics();
        Maps.grassField(g, 0, 0, WW, IH, 41);
        // palayan sa itaas (malayo)
        for (int y = 0; y < 96; y += 4) for (int x = 0; x < WW; x += 4) {
            double n = Px.noise(x / 28.0, y / 22.0);
            Px.rect(g, x, y, 4, 4, Px.lerpC(new Color(0x3a5a38), new Color(0x6a7a48), n * 0.8));
            if ((x / 4 + y / 4) % 5 == 0 && n > 0.4) Px.rect(g, x + 1, y, 1, 3, new Color(0x8aa05a));
        }
        Px.rect(g, 0, 94, WW, 3, new Color(0x4a3a20)); Px.rect(g, 0, 97, WW, 2, new Color(0x2a2010));
        // landas na lupa
        Maps.path(g, new int[][]{{0, 245, 700, 255, 96}, {700, 255, 1400, 205, 96}, {1400, 205, 2100, 265, 96}, {2100, 265, WW, 240, 96}}, new Color(0x6a5a40), new Color(0x54462e), 5);
        // dayami at maliit na halaman
        for (int i = 0; i < 90; i++) { int x = Px.hash(i, 77) % WW, y = 110 + Px.hash(i, 78) % 230; Px.rect(g, x, y, 2, 4, new Color(0x2a5a30)); Px.rect(g, x + 3, y + 1, 2, 3, new Color(0x3a7a3a)); }
        // bakod na kawayan (malayo)
        Props.fence(g, 300, 104, 22); Props.fence(g, 1500, 104, 20);
        // bahay sa dulo
        Props.house2(g, HOUSE_X, HOUSE_Y, 0);
        solids.add(new Rectangle(HOUSE_X, 100, 170, 182));   // buong bahay (pati ang itaas nito)
        Props.lamp(g, HOUSE_X - 20, 292, false, 0);
        // punso at lumang balete (pinipinta sa bg, ngunit may sariling solid)
        for (int[] s : SPOTS) {
            if (s[2] == 0) {   // punso
                Px.ball(g, s[0] - 22, s[1] - 22, 44, 26, new Color(0x6a4a30)); Px.ball(g, s[0] - 8, s[1] - 28, 22, 16, new Color(0x7a5a3a));
                for (int k = 0; k < 7; k++) Px.rect(g, s[0] - 18 + k * 5, s[1] - 12 + (k % 2) * 3, 2, 3, new Color(0x3a8f40));
                Px.rect(g, s[0] + 14, s[1] - 6, 2, 8, WH); Px.rect(g, s[0] + 14, s[1] - 9, 2, 3, new Color(0xff9a3a));   // kandila
                solids.add(new Rectangle(s[0] - 20, s[1] - 12, 40, 18));
            } else {           // lumang balete
                Px.rect(g, s[0] - 10, s[1] - 80, 20, 82, new Color(0x4a3a2a));
                for (int k = 0; k < 6; k++) { Px.rect(g, s[0] - 14 + k * 5, s[1] - 70, 2, 72, new Color(0x2a1a14)); }
                Px.rect(g, s[0] - 16, s[1] - 2, 32, 4, new Color(0x3a2a1a));
                Props.canopy(g, s[0], s[1] - 84, new int[][]{{0, -10, 26}, {-24, 2, 20}, {24, 2, 20}, {0, 8, 18}}, new Color(0x2a6a38), 9);
                solids.add(new Rectangle(s[0] - 14, s[1] - 8, 28, 12));
            }
        }
        for (int[] r : ROCKS) { Props.rock(g, r[0], r[1], 24, 15); solids.add(new Rectangle(r[0] - 2, r[1] + 2, 28, 14)); }
        g.dispose();
        for (int[] t : TREES) solids.add(new Rectangle(t[0] - 7, t[1] - 5, 14, 9));
    }

    boolean blocked(double x, double y) {
        if (y < 112 || y > 344 || x < 16 || x > WW - 16) return true;
        for (Rectangle r : solids) if (r.contains(x, y)) return true;
        return false;
    }

    double lightR() {
        double base = 34 + 92 * Math.sqrt(Math.max(0, oil) / 100.0);
        if (lantern && oil > 0) base += 46;
        if (oil <= 0) base = 14;
        return base;
    }

    // ---------------------------------------------------------------- update
    void toast(String s) { toast = s; toastT = 150; }

    void key(int k) {
        if (done || caught > 0) return;
        if (k == KeyEvent.VK_E || k == KeyEvent.VK_ENTER) greet();
    }

    void greet() {
        for (int i = 0; i < SPOTS.length; i++) {
            if (greeted[i]) continue;
            if (Math.hypot(SPOTS[i][0] - px, (SPOTS[i][1] - py) * 1.2) < 84) {
                greeted[i] = true; warned[i] = true;
                oil = Math.min(100, oil + 12);
                gm.audio.play("tabi"); gm.burst(SPOTS[i][0], SPOTS[i][1] - 20, 12, YELLOW, WH, LIME);
                gm.spawnText("TABI-TABI PO!", SPOTS[i][0] - 38, SPOTS[i][1] - 56, 0, -0.35, 90, 1, YELLOW);
                toast(SPOTS[i][2] == 0 ? "NAGPAALAM KA SA PUNSO. TUMAHIMIK ANG PALIGID." : "NAGPAALAM KA SA LUMANG PUNO. TUMAHIMIK ANG PALIGID.");
                return;
            }
        }
    }

    void spawnGhost(double x, double y) {
        if (ghosts.size() >= 3) return;
        Ghost g = new Ghost(); g.x = x; g.y = y; g.seed = gm.rnd.nextInt(100); g.spawn = 0;
        ghosts.add(g); gm.audio.play("ghost");
    }

    void update() {
        introT++; hintT++; flickT++;
        if (toastT > 0) toastT--;
        if (storyT > 0) storyT--;
        if (done) { winT++; if (winT == 70) ch.horrorFinished(fails); return; }
        if (caught > 0) {
            caught--;
            if (caught == 0) respawn();
            return;
        }
        if (invuln > 0) invuln--;
        // ---- paggalaw
        double dx = 0, dy = 0;
        if (gm.held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) dx -= 1;
        if (gm.held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) dx += 1;
        if (gm.held(KeyEvent.VK_UP, KeyEvent.VK_W)) dy -= 1;
        if (gm.held(KeyEvent.VK_DOWN, KeyEvent.VK_S)) dy += 1;
        boolean run = gm.held(KeyEvent.VK_SHIFT, KeyEvent.VK_SHIFT);
        lantern = gm.held(KeyEvent.VK_SPACE, KeyEvent.VK_SPACE) && oil > 0;
        boolean moving = dx != 0 || dy != 0;
        if (moving) {
            double len = Math.hypot(dx, dy), sp = run ? 2.5 : 1.55;
            double nx = px + dx / len * sp, ny = py + dy / len * sp;
            if (!blocked(nx, py)) px = nx;
            if (!blocked(px, ny)) py = ny;
            walk += run ? 0.26 : 0.17;
            dir = Math.abs(dx) >= Math.abs(dy) && dx != 0 ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1);
        }
        // ---- langis
        double drain = 0.010 + (moving && run ? 0.016 : 0) + (lantern ? 0.115 : 0) - Math.min(0.004, fails * 0.0015);
        oil = Math.max(0, oil - drain);
        if (oil < 18 && gm.frame % 120 == 0 && oil > 0) toast("MAHINA NA ANG GASERA! HANAPIN ANG BOTE NG LANGIS");
        cx = Px.clamp(px - IW / 2.0, 0, WW - IW);
        // ---- bote ng langis
        for (int i = 0; i < OIL.length; i++) if (!oilTaken[i] && Math.hypot(OIL[i][0] - px, OIL[i][1] - py) < 16) {
            oilTaken[i] = true; oil = Math.min(100, oil + 30); gm.audio.play("coin"); gm.spawnText("+LANGIS", OIL[i][0] - 18, OIL[i][1] - 20, 0, -0.4, 70, 1, LIME);
        }
        // ---- kuwento ni Lolo
        if (storyIdx < STORY.length && px >= Integer.parseInt(STORY[storyIdx][0])) { story = STORY[storyIdx][1]; storyT = 280; storyIdx++; gm.audio.play("blip3"); }
        // ---- tabi-tabi
        for (int i = 0; i < SPOTS.length; i++) {
            if (greeted[i]) continue;
            double d = Math.hypot(SPOTS[i][0] - px, (SPOTS[i][1] - py) * 1.2);
            if (d < 84 && !warned[i]) { warned[i] = true; warnT[i] = 180; gm.audio.play("heart"); toast("PARANG MAY NAKATINGIN... PINDUTIN ANG [E] PARA MAGPAALAM!"); }
            if (warned[i] && warnT[i] > 0) {
                warnT[i]--;
                if (warnT[i] == 0) { spawnGhost(SPOTS[i][0] + 10, SPOTS[i][1] - 30); gm.shake = 10; gm.flash = 3; toast("NAGALIT ANG NAKATIRA! MAY SUMUSUNOD NA SA'YO!"); }
            }
        }
        // ---- mga ambient na multo sa ilang bahagi
        if (px > 1100 && ghosts.isEmpty() && !ambient1 && fails < 3) { ambient1 = true; spawnGhost(px + 280, py - 40); }
        if (px > 1960 && ghosts.isEmpty() && !ambient2) { ambient2 = true; spawnGhost(px + 240, py + 30); }
        // ---- checkpoint
        if (cp == 0 && px > CHECK[1]) { cp = 1; ghosts.clear(); toast("NAKARATING SA TULAY. UMAATRAS ANG MGA MULTO! (CHECKPOINT)"); gm.audio.play("chime"); oil = Math.min(100, oil + 15); }
        // ---- mga multo
        double base = Math.max(0.42, 0.74 - Math.min(0.28, fails * 0.09));
        double R = lightR(), lx = px, ly = py - 18;
        double nearest = 1e9;
        for (Iterator<Ghost> it = ghosts.iterator(); it.hasNext();) {
            Ghost gh = it.next(); gh.spawn++;
            double d = Math.hypot(gh.x - lx, gh.y - 14 - ly);
            nearest = Math.min(nearest, d);
            boolean lit = d < R * 0.9;
            if (lantern && d < R && gh.stun <= 0) { gh.stun = 70; gm.audio.play("hit"); }
            double ang = Math.atan2(py - gh.y, px - gh.x), sp;
            if (gh.stun > 0) { gh.stun--; sp = -1.9; }
            else sp = lit ? base * 0.35 : base;
            if (gh.spawn > 40 || gh.stun > 0) { gh.x += Math.cos(ang) * sp; gh.y += Math.sin(ang) * sp * 0.8; }
            gh.y = Px.clamp(gh.y, 118, 344);
            if (gh.stun <= 0 && invuln == 0 && gh.spawn > 40 && Math.hypot(gh.x - px, gh.y - py) < 14) { gotCaught(); break; }
            if (gh.x < px - 700 || gh.x > px + 900) it.remove();
        }
        if (nearest < 150) { heartT--; if (heartT <= 0) { gm.audio.play("heart"); heartT = (int) Px.clamp(nearest / 3.0, 14, 50); } }
        // ---- pagtatagumpay
        if (px > HOUSE_X + 40 && px < HOUSE_X + 110 && py > 282) {
            done = true; winT = 0; ghosts.clear(); gm.audio.play("win"); gm.burst(px, py - 20, 18, YELLOW, WH, LIME);
        }
    }

    boolean ambient1, ambient2;

    void gotCaught() {
        fails++; caught = 130; gm.audio.play("scare"); gm.shake = 16; gm.flash = 5;
    }

    void respawn() {
        ghosts.clear();
        px = cp == 1 ? CHECK[1] : 60; py = cp == 1 ? 232 : 250; oil = Math.max(oil, 70); invuln = 150;
        ambient1 = cp == 1; ambient2 = false;
        for (int i = 0; i < SPOTS.length; i++) if (!greeted[i]) { warned[i] = false; warnT[i] = 0; }
        toast(fails >= 2 ? "LOLO: SIGE, APO. KALMA LANG, ILAWAN MO SILA!" : "LOLO: TEKA, ULITIN NATIN, APO!");
    }

    // ---------------------------------------------------------------- drawing
    void drawGhost(Graphics2D g, Ghost gh, boolean lit, int sx) {
        int x = (int) gh.x - (int) cx, y = (int) gh.y;
        double fade = Px.clamp(gh.spawn / 40.0, 0, 1);
        int fl = (int) (Math.sin((gm.frame + gh.seed) * 0.12) * 3);
        if (lit) {
            int a = (int) (215 * fade) - (gh.stun > 0 ? 70 : 0);
            Color body = new Color(236, 240, 255, Math.max(30, a)), hair = new Color(12, 10, 20, Math.max(40, a + 20));
            g.setColor(new Color(150, 190, 255, Math.max(0, a / 4))); g.fillOval(x - 22, y - 56 + fl, 44, 64);
            int[] xs = new int[9], ys = new int[9];
            g.setColor(body);
            g.fillPolygon(new int[]{x - 12, x + 12, x + 16 + fl / 2, x + 9, x + 4, x, x - 5, x - 10, x - 16 - fl / 2}, new int[]{y - 36 + fl, y - 36 + fl, y - 2 + fl, y + 3 + fl, y - 3 + fl, y + 4 + fl, y - 2 + fl, y + 4 + fl, y - 3 + fl}, 9);
            Px.oval(g, x - 8, y - 52 + fl, 16, 17, body);
            g.setColor(hair); g.fillRect(x - 10, y - 55 + fl, 20, 8); g.fillRect(x - 11, y - 50 + fl, 4, 34); g.fillRect(x + 8, y - 50 + fl, 4, 34);
            g.fillRect(x - 7, y - 46 + fl, 14, 8);                       // buhok na tumatakip sa mukha
            Px.rect(g, x - 4, y - 41 + fl, 2, 3, new Color(255, 70, 70, Math.max(0, a))); Px.rect(g, x + 2, y - 41 + fl, 2, 3, new Color(255, 70, 70, Math.max(0, a)));
            Px.rect(g, x - 17, y - 30 + fl, 4, 18, body); Px.rect(g, x + 13, y - 30 + fl, 4, 18, body);   // mga braso
        } else {
            double v = fade;
            Px.rect(g, x - 5, y - 42 + fl, 3, 3, new Color(255, 230, 230, (int) (230 * v))); Px.rect(g, x + 2, y - 42 + fl, 3, 3, new Color(255, 230, 230, (int) (230 * v)));
            g.setColor(new Color(255, 120, 120, (int) (60 * v))); g.fillOval(x - 10, y - 46 + fl, 20, 10);
        }
    }

    void drawPlayer(Graphics2D g) {
        int x = (int) px - (int) cx, y = (int) py;
        if (invuln > 0 && (gm.frame / 4) % 2 == 0 && caught == 0 && introT > 20) return;
        int wf = ((int) walk) % 4;
        Art.person(g, Art.look("jholo"), x, y, dir, wf, 0, ghosts.isEmpty() ? "normal" : "gulat", null, gm.frame, true);
        // gasera sa kamay
        int gx = x + (dir == 2 ? -12 : 11), gy = y - 16 - (lantern ? 8 : 0);
        Px.rect(g, gx - 1, gy - 5, 3, 2, K); Px.box(g, gx - 3, gy - 3, 7, 8, new Color(0x3a3a46), K); Px.rect(g, gx - 2, gy - 2, 5, 6, new Color(255, 230, 150));
    }

    void draw(Graphics2D g) {
        int icx = (int) cx;
        g.drawImage(bg, -icx, 0, null);
        // mga bagay na pinagsusunod ayon sa y
        List<double[]> items = new ArrayList<>();       // {y, kind, idx}
        for (int i = 0; i < TREES.length; i++) if (TREES[i][0] > icx - 70 && TREES[i][0] < icx + IW + 70) items.add(new double[]{TREES[i][1], 0, i});
        items.add(new double[]{py, 1, 0});
        for (int i = 0; i < ghosts.size(); i++) items.add(new double[]{ghosts.get(i).y, 2, i});
        items.sort((a, b) -> Double.compare(a[0], b[0]));
        double R = lightR(), lx = px - cx, ly = py - 18;
        for (double[] it : items) {
            if (it[1] == 0) Props.tree(g, TREES[(int) it[2]][0] - icx, TREES[(int) it[2]][1], TREES[(int) it[2]][2], gm.frame, (int) it[2]);
            else if (it[1] == 1) drawPlayer(g);
        }
        // bote ng langis
        for (int i = 0; i < OIL.length; i++) if (!oilTaken[i]) {
            int ox = OIL[i][0] - icx, oy = OIL[i][1];
            if (ox < -20 || ox > IW + 20) continue;
            Px.rect(g, ox - 4, oy - 12, 8, 12, new Color(0x7ec8b0)); Px.rect(g, ox - 2, oy - 15, 4, 4, new Color(0x5a3a28)); Px.rect(g, ox - 3, oy - 9, 6, 5, new Color(0xe8c547));
            Maps.glowDisc(g, ox, oy - 6, 12, new Color(255, 220, 120), 70 + (int) (Math.sin(gm.frame * 0.1 + i) * 20));
        }
        // ---- dilim
        Graphics2D dg = dark.createGraphics();
        dg.setComposite(AlphaComposite.Src);
        dg.setColor(new Color(4, 6, 20, 238)); dg.fillRect(0, 0, IW, IH);
        dg.setComposite(AlphaComposite.DstOut);
        double flick = oil < 20 ? (flickT % 17 < 4 ? 0.5 : 1) : 0.93 + 0.07 * Math.sin(flickT * 0.3) + (flickT % 71 < 2 ? -0.1 : 0);
        double rr = Math.max(8, R * flick);
        dg.setPaint(new RadialGradientPaint(new Point2D.Double(lx, ly), (float) rr, new float[]{0f, 0.55f, 1f}, new Color[]{new Color(0, 0, 0, 255), new Color(0, 0, 0, 215), new Color(0, 0, 0, 0)}));
        dg.fillOval((int) (lx - rr), (int) (ly - rr), (int) (rr * 2), (int) (rr * 2));
        // ilaw ng bahay at bote
        double hx = HOUSE_X - cx + 75, hy = HOUSE_Y + 72;
        if (hx > -140 && hx < IW + 140) {
            dg.setPaint(new RadialGradientPaint(new Point2D.Double(hx, hy), 90f, new float[]{0f, 1f}, new Color[]{new Color(0, 0, 0, 200), new Color(0, 0, 0, 0)}));
            dg.fillOval((int) hx - 90, (int) hy - 90, 180, 180);
        }
        for (int i = 0; i < OIL.length; i++) if (!oilTaken[i]) {
            double bx = OIL[i][0] - cx, by = OIL[i][1] - 6;
            dg.setPaint(new RadialGradientPaint(new Point2D.Double(bx, by), 18f, new float[]{0f, 1f}, new Color[]{new Color(0, 0, 0, 170), new Color(0, 0, 0, 0)}));
            dg.fillOval((int) bx - 18, (int) by - 18, 36, 36);
        }
        for (int[] s : SPOTS) if (s[2] == 0) {
            double bx = s[0] + 15 - cx, by = s[1] - 8;
            dg.setPaint(new RadialGradientPaint(new Point2D.Double(bx, by), 26f, new float[]{0f, 1f}, new Color[]{new Color(0, 0, 0, 150), new Color(0, 0, 0, 0)}));
            dg.fillOval((int) bx - 26, (int) by - 26, 52, 52);
        }
        dg.dispose();
        g.drawImage(dark, 0, 0, null);
        Maps.glowDisc(g, (int) lx, (int) ly, (int) rr, new Color(255, 180, 80), 46);
        // mga multo: nakikita sa ilalim ng ilaw, mata lang sa dilim
        for (Ghost gh : ghosts) { double d = Math.hypot(gh.x - cx - lx, gh.y - 14 - ly); drawGhost(g, gh, d < rr * 0.9, 0); }
        gm.drawParts(g);
        // ---- panginginig ng takot
        double fear = 0; for (Ghost gh : ghosts) fear = Math.max(fear, 1 - Math.hypot(gh.x - px, gh.y - py) / 170.0);
        if (fear > 0) { g.setColor(new Color(120, 0, 0, (int) (80 * Px.clamp(fear, 0, 1)))); g.fillRect(0, 0, IW, 18); g.fillRect(0, IH - 18, IW, 18); g.fillRect(0, 18, 18, IH - 36); g.fillRect(IW - 18, 18, 18, IH - 36); }
        // ---- HUD
        Px.panel(g, 6, 6, 176, 34, K, WH); Px.panel(g, 7, 7, 174, 32, NAVY, K);
        Px.text(g, "LANGIS NG GASERA", 14, 11, 1, WH);
        Px.rect(g, 14, 24, 158, 8, DGRAY); Color oc = oil > 35 ? new Color(0xffcd75) : (oil > 15 ? new Color(0xef7d57) : RED);
        Px.rect(g, 14, 24, (int) (158 * oil / 100.0), 8, oc); Px.rect(g, 14, 24, (int) (158 * oil / 100.0), 2, Px.lt(oc, 0.4));
        Px.panel(g, IW - 176, 6, 170, 22, K, WH); Px.panel(g, IW - 175, 7, 168, 20, NAVY, K);
        Px.text(g, "BAHAY", IW - 168, 13, 1, YELLOW);
        double prog = Px.clamp(px / (HOUSE_X + 70.0), 0, 1);
        Px.rect(g, IW - 130, 14, 116, 5, DGRAY); Px.rect(g, IW - 130, 14, (int) (116 * prog), 5, LIME); Px.rect(g, IW - 130 + (int) (116 * prog) - 2, 11, 4, 11, WH);
        for (int i = 0; i < SPOTS.length; i++) { int mx = IW - 130 + (int) (116 * SPOTS[i][0] / (HOUSE_X + 70.0)); Px.rect(g, mx, 20, 2, 3, greeted[i] ? LIME : new Color(0xff9a3a)); }
        for (int i = 0; i < SPOTS.length; i++) {
            if (greeted[i]) continue;
            if (Math.hypot(SPOTS[i][0] - px, (SPOTS[i][1] - py) * 1.2) < 84) {
                String s = warnT[i] > 0 ? "[E] TABI-TABI PO!  " + (warnT[i] / 60 + 1) : "[E] TABI-TABI PO";
                int w = Px.textW(s, 1) + 14, bx = (int) (SPOTS[i][0] - cx) - w / 2, by = SPOTS[i][1] - (SPOTS[i][2] == 1 ? 96 : 52);
                Px.panel(g, bx, by, w, 15, warnT[i] > 0 && (gm.frame / 6) % 2 == 0 ? new Color(0xffb0b0) : WH, K); Px.text(g, s, bx + 7, by + 4, 1, K);
            }
        }
        if (hintT < 420 && (hintT / 24) % 2 == 0 && caught == 0) {
            Px.panel(g, IW / 2 - 230, 48, 460, 26, K, WH); Px.panel(g, IW / 2 - 229, 49, 458, 24, NAVY, K);
            Px.textC(g, "WASD = LAKAD  SHIFT = TAKBO  SPACE (HAWAK) = ITAAS ANG GASERA", IW / 2, 52, 1, WH);
            Px.textC(g, "E = TABI-TABI PO SA PUNSO AT LUMANG PUNO", IW / 2, 63, 1, LGRAY);
        }
        // kuwento ni Lolo (hindi humaharang sa laro)
        if (storyT > 0 && caught == 0) {
            int al = (int) Px.clamp(storyT * 8, 0, 255);
            Px.panel(g, 20, IH - 52, IW - 40, 36, new Color(10, 10, 30, Math.min(220, al)), new Color(255, 205, 117, al));
            java.util.List<String> ls = Px.wrapChars(story, 96);
            for (int i = 0; i < Math.min(2, ls.size()); i++) Px.text(g, ls.get(i), 30, IH - 46 + i * 12, 1, new Color(255, 255, 255, al));
        } else if (toastT > 0 && caught == 0) {
            int w = Px.textW(toast, 1) + 20;
            Px.panel(g, (IW - w) / 2, IH - 34, w, 18, new Color(30, 10, 10), new Color(0xff9a3a)); Px.textC(g, toast, IW / 2, IH - 29, 1, WH);
        }
        // ---- nahuli
        if (caught > 0) {
            double a = Px.clamp((130 - caught) / 18.0, 0, 1);
            g.setColor(new Color(0, 0, 0, (int) (200 * a))); g.fillRect(0, 0, IW, IH);
            if (caught < 118) { Px.textC(g, "NAHULI KA NG MULTO!", IW / 2, 130, 3, RED); Px.textC(g, "LOLO: 'KALMA, APO... ULITIN NATIN ANG KUWENTO.'", IW / 2, 176, 1, WH); }
        }
        if (done) {
            double a = Px.clamp(winT / 50.0, 0, 1);
            g.setColor(new Color(255, 240, 200, (int) (190 * a))); g.fillRect(0, 0, IW, IH);
            if (winT > 15) Px.textC(g, "NAKARATING KA SA BAHAY!", IW / 2, 150, 2, new Color(0x29366f));
        }
        if (introT < 40) { g.setColor(new Color(0, 0, 0, 255 - introT * 6)); g.fillRect(0, 0, IW, IH); }
    }
}
