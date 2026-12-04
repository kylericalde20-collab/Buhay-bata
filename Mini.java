import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * MGA MALIIT NA LARO NG KABANATA 2
 *   Gawain ni Tatay/Nanay:  TOOLS (ayusin ang tricycle), SWEEP (linis), COOK (magluto), FLASH (ilaw sa lababo),
 *                           SIBAK (sibak ng kahoy), PAPAYA (kumuha ng papaya)
 *   Laro kasama ang barkada: HOOPS (basketbol kay Kyle), KNOT (Doktor Kwak Kwak), MUDPIE (luto-lutoan sa sapa),
 *                           SPIDER (hanap at sabong ng gagamba sa gubat)
 */
final class Mini {
    static final int IW = 640, IH = 360;
    static final Color K = Px.K, WH = Px.WH, YEL = Px.YELLOW, LIME = Px.LIME, RED = new Color(0xd9453b), NAVY = Px.NAVY, DG = Px.DGRAY, LG = Px.LGRAY;
    enum T { TOOLS, SWEEP, COOK, FLASH, SIBAK, PAPAYA, HOOPS, KNOT, MUDPIE, SPIDER }

    final BuhayBataVer2 gm;
    T type; int t, endT; boolean over, win, active;
    Consumer<Boolean> cb; String title = "", msg = ""; int msgT;
    final Random r = new Random();

    Mini(BuhayBataVer2 gm) { this.gm = gm; }

    void start(T type, Consumer<Boolean> cb) {
        this.type = type; this.cb = cb; t = 0; over = false; win = false; endT = 0; msg = ""; msgT = 0; active = true;
        switch (type) {
            case TOOLS: initTools(); break; case SWEEP: initSweep(); break; case COOK: initCook(); break; case FLASH: initFlash(); break;
            case SIBAK: initSibak(); break; case PAPAYA: initPapaya(); break; case HOOPS: initHoops(); break; case KNOT: initKnot(); break;
            case MUDPIE: initMud(); break; default: initSpider(); break;
        }
    }

    void say(String s) { msg = s; msgT = 90; }
    void finish(boolean w) { if (over) return; over = true; win = w; endT = 0; gm.audio.play(w ? "win" : "lose"); }
    void close() { if (!active) return; active = false; Consumer<Boolean> c = cb; cb = null; if (c != null) c.accept(win); }

    // ====================================================================== pangunahing loop
    void update() {
        t++; if (msgT > 0) msgT--;
        if (over) { endT++; if (endT > 150) close(); return; }
        switch (type) {
            case TOOLS: updTools(); break; case SWEEP: updSweep(); break; case COOK: updCook(); break; case FLASH: updFlash(); break;
            case SIBAK: updSibak(); break; case PAPAYA: updPapaya(); break; case HOOPS: updHoops(); break; case KNOT: break;
            case MUDPIE: updMud(); break; default: updSpider(); break;
        }
    }

    void key(int k) {
        if (over) { if (endT > 40 && isAct(k)) close(); return; }
        switch (type) {
            case TOOLS: keyTools(k); break; case COOK: keyCook(k); break; case SIBAK: keySibak(k); break; case PAPAYA: keyPapaya(k); break;
            case HOOPS: keyHoops(k); break; case KNOT: keyKnot(k); break; case MUDPIE: keyMud(k); break; case SPIDER: keySpider(k); break;
            default: break;
        }
    }

    void click(Point p) {
        if (over) { if (endT > 40) close(); return; }
        switch (type) {
            case TOOLS: clickTools(p); break; case KNOT: clickKnot(p); break; case MUDPIE: clickMud(p); break;
            case SPIDER: clickSpider(p); break; default: key(KeyEvent.VK_ENTER); break;
        }
    }

    boolean isAct(int k) { return k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E; }
    boolean lf(int k) { return k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A; }
    boolean rt(int k) { return k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D; }
    boolean up(int k) { return k == KeyEvent.VK_UP || k == KeyEvent.VK_W; }
    boolean dn(int k) { return k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S; }

    void draw(Graphics2D g) {
        switch (type) {
            case TOOLS: drawTools(g); break; case SWEEP: drawSweep(g); break; case COOK: drawCook(g); break; case FLASH: drawFlash(g); break;
            case SIBAK: drawSibak(g); break; case PAPAYA: drawPapaya(g); break; case HOOPS: drawHoops(g); break; case KNOT: drawKnot(g); break;
            case MUDPIE: drawMud(g); break; default: drawSpider(g); break;
        }
        // pamagat at mensahe
        Px.panel(g, 6, 6, Px.textW(title, 2) + 20, 22, K, WH); Px.panel(g, 7, 7, Px.textW(title, 2) + 18, 20, NAVY, K); Px.text(g, title, 16, 12, 2, YEL);
        if (msgT > 0 && !over) { int w = Px.textW(msg, 1) + 24; Px.panel(g, (IW - w) / 2, 40, w, 20, WH, K); Px.textC(g, msg, IW / 2, 46, 1, K); }
        if (over) {
            int a = Math.min(160, endT * 8); g.setColor(new Color(0, 0, 0, a)); g.fillRect(0, 0, IW, IH);
            Px.textC(g, win ? "TAGUMPAY!" : "SUBUKAN ULIT", IW / 2, 140, 4, win ? LIME : new Color(0xff9a8a));
            if (!result.isEmpty()) Px.textC(g, result, IW / 2, 190, 1, WH);
            if (endT > 40 && (gm.frame / 25) % 2 == 0) Px.textC(g, "[E] ITULOY", IW / 2, 230, 1, LG);
        }
    }
    String result = "";

    // ====================================================================== gamit
    void caption(Graphics2D g, String s) { Px.panel(g, 4, IH - 24, IW - 8, 20, K, WH); Px.panel(g, 5, IH - 23, IW - 10, 18, DG, K); Px.textC(g, s, IW / 2, IH - 18, 1, WH); }
    void bubble(Graphics2D g, String s, int cx, int y, Color c) { int w = Px.textW(s, 1) + 16; Px.panel(g, cx - w / 2, y, w, 16, WH, K); Px.textC(g, s, cx, y + 4, 1, c); }
    void person(Graphics2D g, String key, int x, int feet, int dir, int zoom, String mood) { Art.zoom(g, Art.look(key), x, feet, dir, zoom, mood, null, gm.frame, 0); }
    void bar(Graphics2D g, int x, int y, int w, int h, double p, Color c) { Px.rect(g, x - 1, y - 1, w + 2, h + 2, K); Px.rect(g, x, y, w, h, DG); Px.rect(g, x, y, (int) (w * Px.clamp(p, 0, 1)), h, c); }
    void garageBg(Graphics2D g) {
        for (int y = 0; y < 170; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x9a8a72), new Color(0x7a6a58), y / 170.0));
        for (int x = 0; x < IW; x += 28) Px.rect(g, x, 0, 2, 170, new Color(0x6a5a48));
        Px.rect(g, 0, 170, IW, 190, new Color(0x7a7a84)); for (int y = 176; y < IH; y += 20) Px.rect(g, 0, y, IW, 2, new Color(0x666670));
        Px.box(g, 470, 40, 140, 84, new Color(0x5a4028), K); for (int i = 0; i < 4; i++) { Px.rect(g, 476 + i * 32, 48, 8, 68, new Color(0x8a6a40)); }
        Px.box(g, 30, 30, 90, 70, new Color(0x4a3a28), K); Px.rect(g, 38, 38, 74, 54, new Color(0x9ad0f0));
    }
    void toolIcon(Graphics2D g, int k, int cx, int cy, int s) {
        Color m = new Color(0xb8b8c8), d = new Color(0x6a6a7a), w = new Color(0x9a6a3a);
        switch (k) {
            case 0: Px.rect(g, cx - s, cy - 2, 2 * s, 5, m); Px.oval(g, cx - s - 7, cy - 9, 18, 18, m); Px.oval(g, cx - s - 3, cy - 5, 10, 10, new Color(0x3a3a46)); Px.rect(g, cx + s - 2, cy - 3, 6, 7, d); break;
            case 1: Px.rect(g, cx - s, cy - 3, s, 7, new Color(0xd9453b)); Px.rect(g, cx, cy - 1, s, 3, m); Px.rect(g, cx + s - 3, cy - 3, 4, 7, d); break;
            case 2: Px.rect(g, cx - s, cy - 5, s + 4, 4, new Color(0xe8c547)); Px.rect(g, cx - s, cy + 2, s + 4, 4, new Color(0xe8c547)); Px.rect(g, cx + 4, cy - 6, 8, 12, m); Px.rect(g, cx + 12, cy - 4, s, 3, m); Px.rect(g, cx + 12, cy + 2, s, 3, m); break;
            default: Px.rect(g, cx - s, cy - 2, 2 * s - 6, 5, w); Px.rect(g, cx + s - 12, cy - 8, 16, 16, m); Px.rect(g, cx + s - 12, cy - 8, 16, 3, d); break;
        }
    }

    // ====================================================================== 1. TOOLS (ayusin ang tricycle)
    static final String[] TN = {"LIYABE", "DESTORNILYADOR", "PLIYERS", "MARTILYO"};
    int tRound, tAsk, tSel, tMiss, tFx; static final int TOOL_ROUNDS = 5;
    void initTools() { title = "AYUSIN ANG TRICYCLE"; tRound = 0; tAsk = r.nextInt(4); tSel = 0; tMiss = 0; tFx = 0; say("ANAK, GRAB MO NGA YUNG IBIBIGAY KO"); result = ""; }
    void updTools() { if (tFx > 0) tFx--; }
    Rectangle toolRect(int i) { return new Rectangle(70 + i * 128, 252, 112, 62); }
    void pickTool(int i) {
        tSel = i;
        if (i == tAsk) {
            tRound++; tFx = 40; gm.audio.play("coin"); gm.audio.play("kick");
            if (tRound >= TOOL_ROUNDS) { result = "TUMUNOG NA ANG MAKINA NI TATAY!"; finish(true); return; }
            int n; do { n = r.nextInt(4); } while (n == tAsk); tAsk = n; say("MAGALING, ANAK! 'YUNG SUSUNOD NAMAN!");
        } else { tMiss++; gm.audio.play("back"); say("HINDI 'YAN, ANAK! " + TN[tAsk] + " ANG HINIHINGI KO!"); }
    }
    void keyTools(int k) { if (lf(k)) tSel = (tSel + 3) % 4; else if (rt(k)) tSel = (tSel + 1) % 4; else if (isAct(k)) pickTool(tSel); else if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_4) pickTool(k - KeyEvent.VK_1); }
    void clickTools(Point p) { for (int i = 0; i < 4; i++) if (toolRect(i).contains(p)) { pickTool(i); return; } }
    void drawTools(Graphics2D g) {
        garageBg(g);
        Cine.trike(g, 320, 230, 0, false, false);
        // si Tatay
        person(g, "badong", 120, 250, 3, 3, tMiss > 0 && msgT > 0 && tFx == 0 ? "inis" : "masaya");
        String ask = "ANAK, GRAB MO NGA YUNG " + TN[tAsk] + "!";
        bubble(g, ask, 250, 76, new Color(0x2f6ab0));
        if (tFx > 0) for (int i = 0; i < 6; i++) { Px.rect(g, 300 + (int) (Math.cos(i + t) * 20), 190 + (int) (Math.sin(i * 2 + t) * 16), 4, 4, i % 2 == 0 ? YEL : WH); }
        // mga kagamitan
        for (int i = 0; i < 4; i++) {
            Rectangle rc = toolRect(i); boolean sel = tSel == i;
            Px.panel(g, rc.x, rc.y, rc.width, rc.height, sel ? YEL : WH, K); Px.rect(g, rc.x + 3, rc.y + 3, rc.width - 6, rc.height - 6, sel ? new Color(0x4a3a20) : new Color(0x3a3a46));
            toolIcon(g, i, rc.x + rc.width / 2, rc.y + 26, 24);
            Px.textC(g, (i + 1) + " " + TN[i], rc.x + rc.width / 2, rc.y + 48, 1, sel ? YEL : WH);
        }
        bar(g, 220, 328, 200, 8, tRound / (double) TOOL_ROUNDS, LIME);
        caption(g, "KALIWA/KANAN + ENTER, O KLIKIN ANG TAMANG GAMIT   (" + tRound + "/" + TOOL_ROUNDS + ")");
    }

    // ====================================================================== 2. SWEEP (linis)
    double bx, by; double[][] dust; int sweepLeft;
    void initSweep() {
        title = "LINISIN ANG BAHAY"; bx = 320; by = 270; sweepLeft = 9; result = "";
        dust = new double[9][3];
        for (int i = 0; i < 9; i++) { dust[i][0] = 70 + r.nextInt(500); dust[i][1] = 190 + r.nextInt(130); dust[i][2] = 70; }
        say("ARROWS = IGALAW ANG WALIS. WALISIN LAHAT NG ALIKABOK");
    }
    void updSweep() {
        double dx = 0, dy = 0;
        if (gm.held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) dx--; if (gm.held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) dx++;
        if (gm.held(KeyEvent.VK_UP, KeyEvent.VK_W)) dy--; if (gm.held(KeyEvent.VK_DOWN, KeyEvent.VK_S)) dy++;
        boolean mv = dx != 0 || dy != 0;
        if (mv) { double l = Math.hypot(dx, dy); bx = Px.clamp(bx + dx / l * 3.2, 30, 610); by = Px.clamp(by + dy / l * 3.2, 175, 335); if (t % 10 == 0) gm.audio.play("scrub"); }
        int left = 0;
        for (double[] d : dust) {
            if (d[2] > 0) { if (mv && Math.hypot(bx - d[0], (by - d[1]) * 1.4) < 30) { d[2] -= 1.4; if (d[2] <= 0) { d[2] = 0; gm.audio.play("pop"); } } else left++; if (d[2] > 0 && !(mv && Math.hypot(bx - d[0], (by - d[1]) * 1.4) < 30)) { } }
            if (d[2] > 0) left += 0;
        }
        left = 0; for (double[] d : dust) if (d[2] > 0) left++;
        sweepLeft = left;
        if (left == 0) { result = "KUMINANG ANG SAHIG! SALAMAT, ANAK!"; finish(true); }
    }
    void drawSweep(Graphics2D g) {
        for (int y = 0; y < 150; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0xd8b878), new Color(0xc49a5a), y / 150.0));
        Px.rect(g, 0, 150, IW, 210, new Color(0xa8723e)); for (int y = 156; y < IH; y += 16) Px.rect(g, 0, y, IW, 2, new Color(0x8a5a2e));
        Px.rect(g, 0, 144, IW, 8, new Color(0x6a4a24));
        Px.box(g, 60, 30, 100, 78, new Color(0x4a3a20), K); Px.rect(g, 66, 36, 88, 66, new Color(0xcdeeff));
        person(g, "kim", 540, 200, 2, 2, "normal");
        for (double[] d : dust) if (d[2] > 0) { int s = 6 + (int) (d[2] / 5); for (int i = 0; i < 7; i++) Px.oval(g, (int) d[0] + (int) (Math.cos(i * 1.3) * s), (int) d[1] + (int) (Math.sin(i * 1.3) * s * 0.5), 8, 6, new Color(0x6a5a4a, false)); Px.oval(g, (int) d[0] - s / 2, (int) d[1] - 3, s * 2, 8, new Color(0x7a6a58)); }
        double sw = Math.sin(t * 0.5) * 6;
        Px.rect(g, (int) bx + 6, (int) by - 60, 5, 60, new Color(0x6a4a2a));
        for (int i = 0; i < 9; i++) Px.rect(g, (int) bx - 14 + i * 4 + (int) sw / 3, (int) by - 6, 3, 12, new Color(0xe8c547));
        Px.rect(g, (int) bx - 14, (int) by - 8, 36, 4, new Color(0xc0392b));
        bar(g, 220, 328, 200, 8, 1 - sweepLeft / 9.0, LIME);
        caption(g, "WALISIN ANG ALIKABOK!  NATITIRA: " + sweepLeft);
    }

    // ====================================================================== 3. COOK (magluto kasama si Tatay)
    static final String[] CSTEP = {"HIWAIN ANG SIBUYAS", "GISAHIN ANG BAWANG (PINDUTIN NANG PINDUTIN ANG E!)", "ILAGAY ANG TUBIG SA TAMANG LEBEL", "HALUIN ANG SINIGANG: PINDUTIN ANG ARROW NA LUMILITAW"};
    int cStep; double cMeter, cZoneC, cZoneW, cMash; int cDir = 1, cSeq, cSeqIdx, cT; int[] cArr = new int[6];
    void initCook() { title = "MAGLUTO KASAMA SI TATAY"; cStep = 0; result = ""; cooknew(); say("SINIGANG TAYO NGAYON, ANAK!"); }
    void cooknew() {
        cMeter = 0; cDir = 1; cMash = 0; cT = 0; cZoneW = Math.max(0.14, 0.26 - cStep * 0.05); cZoneC = 0.3 + r.nextInt(400) / 1000.0;
        if (cStep == 3) { for (int i = 0; i < 6; i++) cArr[i] = r.nextInt(4); cSeqIdx = 0; }
    }
    void updCook() {
        cT++;
        if (cStep == 0 || cStep == 2) { cMeter += cDir * (0.016 + cStep * 0.004); if (cMeter >= 1) { cMeter = 1; cDir = -1; } else if (cMeter <= 0) { cMeter = 0; cDir = 1; } }
        else if (cStep == 1) { cMash = Math.max(0, cMash - 0.004); }
        if (cStep == 1 && cT % 8 == 0 && cMash > 0.05) gm.audio.play("scrub");
    }
    void nextCook() { cStep++; gm.audio.play("coin"); if (cStep >= 4) { result = "MASARAP ANG SINIGANG NI TATAY AT {NAME}!".replace("{NAME}", gm.playerName); finish(true); } else { cooknew(); say("MAGALING! " + CSTEP[cStep].split(" \\(")[0]); } }
    void keyCook(int k) {
        if (cStep == 0 || cStep == 2) { if (isAct(k)) { if (Math.abs(cMeter - cZoneC) <= cZoneW / 2) nextCook(); else { say("HINDI PA! ULIT!"); gm.audio.play("back"); } } }
        else if (cStep == 1) { if (isAct(k)) { cMash += 0.085; gm.audio.play("blip"); if (cMash >= 1) nextCook(); } }
        else {
            int want = cArr[cSeqIdx], got = lf(k) ? 0 : rt(k) ? 1 : up(k) ? 2 : dn(k) ? 3 : -1;
            if (got < 0) return;
            if (got == want) { cSeqIdx++; gm.audio.play("blip2"); if (cSeqIdx >= 6) nextCook(); } else { cSeqIdx = Math.max(0, cSeqIdx - 1); gm.audio.play("back"); say("KABALIGTARAN! ULIT!"); }
        }
    }
    void drawCook(Graphics2D g) {
        for (int y = 0; y < 120; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0xd8b878), new Color(0xc49a5a), y / 120.0));
        Px.rect(g, 0, 120, IW, 240, new Color(0xa8723e)); for (int y = 126; y < IH; y += 16) Px.rect(g, 0, y, IW, 2, new Color(0x8a5a2e));
        Px.box(g, 330, 80, 230, 66, new Color(0x7a5a38), Px.DBROWN); Px.rect(g, 330, 80, 230, 5, new Color(0xc9a24f));
        Px.box(g, 380, 66, 90, 20, new Color(0x4a4a58), K);
        int potY = 60 + (cStep == 3 ? (int) (Math.sin(t * 0.3) * 3) : 0);
        Px.oval(g, 392, potY, 66, 28, new Color(0x3a3a46)); Px.oval(g, 398, potY + 4, 54, 16, cStep >= 2 ? new Color(0xe8c070) : new Color(0x2a2a30));
        for (int i = 0; i < 3; i++) { double a = t * 0.06 + i * 2; g.setColor(new Color(255, 255, 255, 90)); g.fillOval(404 + i * 18 + (int) (Math.sin(a) * 4), potY - 14 - (int) ((t * 0.5 + i * 12) % 30), 8, 8); }
        person(g, "badong", 200, 250, 3, 3, "masaya"); person(g, "player", 300, 256, 3, 3, "masaya");
        bubble(g, "ANAK, " + CSTEP[cStep].split(" \\(")[0] + "!", 260, 56, new Color(0x2f6ab0));
        if (cStep == 0 || cStep == 2) {
            Px.panel(g, 140, 282, 360, 30, K, WH); Px.rect(g, 146, 290, 348, 14, DG);
            Px.rect(g, 146 + (int) (348 * (cZoneC - cZoneW / 2)), 290, (int) (348 * cZoneW), 14, LIME);
            Px.rect(g, 144 + (int) (348 * cMeter), 286, 6, 22, YEL);
        } else if (cStep == 1) { bar(g, 140, 292, 360, 14, cMash, new Color(0xe8c547)); }
        else {
            String[] ar = {"<", ">", "^", "v"};
            for (int i = 0; i < 6; i++) { boolean cur = i == cSeqIdx; Px.panel(g, 150 + i * 56, 282, 44, 34, cur ? YEL : (i < cSeqIdx ? LIME : WH), K); Px.textC(g, ar[cArr[i]], 172 + i * 56, 292, 3, K); }
        }
        caption(g, CSTEP[cStep] + "   (" + cStep + "/4)");
    }

    // ====================================================================== 4. FLASH (ilaw sa ilalim ng lababo)
    double fx, fy; int fSpot, fProg; double[][] FS = {{200, 220}, {330, 260}, {460, 215}};
    void initFlash() { title = "ILAW SA ILALIM NG LABABO"; fx = 320; fy = 180; fSpot = 0; fProg = 0; result = ""; say("ITUTOK MO ANG ILAW SA TUMUTULO, ANAK! (ARROWS)"); }
    void updFlash() {
        if (gm.held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) fx -= 3; if (gm.held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) fx += 3;
        if (gm.held(KeyEvent.VK_UP, KeyEvent.VK_W)) fy -= 3; if (gm.held(KeyEvent.VK_DOWN, KeyEvent.VK_S)) fy += 3;
        fx = Px.clamp(fx, 40, 600); fy = Px.clamp(fy, 110, 330);
        double[] s = FS[fSpot];
        if (Math.hypot(fx - s[0], fy - s[1]) < 34) {
            fProg++; if (fProg % 20 == 0) gm.audio.play("kick");
            if (fProg >= 150) { fProg = 0; fSpot++; gm.audio.play("coin"); if (fSpot >= FS.length) { result = "NAAYOS NA ANG TUMUTULO!"; finish(true); } else say("MAGALING! MAY ISA PANG TUMUTULO!"); }
        } else fProg = Math.max(0, fProg - 1);
        if (t % 90 == 40 && !over) say("TUTOK MO DITO, ANAK! HINDI KO MAKITA!");
    }
    void drawFlash(Graphics2D g) {
        Px.rect(g, 0, 0, IW, IH, new Color(0x5a4028)); for (int x = 0; x < IW; x += 40) Px.rect(g, x, 0, 3, IH, new Color(0x4a3320));
        Px.rect(g, 0, 150, IW, 22, new Color(0x6a6a78)); Px.rect(g, 0, 150, IW, 4, new Color(0x9a9aa8));
        for (int i = 0; i < 3; i++) { double[] s = FS[i]; Px.rect(g, (int) s[0] - 40, (int) s[1] - 30, 80, 12, new Color(0x8a8a98)); Px.rect(g, (int) s[0] - 14, (int) s[1] - 34, 28, 22, new Color(0x6a6a78));
            if (i >= fSpot) for (int d = 0; d < 3; d++) { int dy = (int) ((t * 3 + d * 14 + i * 9) % 44); Px.rect(g, (int) s[0] - 2 + (d - 1) * 4, (int) s[1] - 14 + dy, 4, 6, new Color(0x8fd0f0)); } }
        Px.rect(g, 520, 190, 120, 130, new Color(0x3a2a1c));
        person(g, "badong", 590, 330, 2, 2, "normal");
        // dilim
        Area a = new Area(new Rectangle(0, 0, IW, IH)); a.subtract(new Area(new Ellipse2D.Double(fx - 62, fy - 62, 124, 124)));
        g.setColor(new Color(0, 0, 10, 236)); g.fill(a);
        for (int i = 1; i <= 3; i++) { g.setColor(new Color(255, 240, 150, 24)); g.fillOval((int) fx - 62 - i * 6, (int) fy - 62 - i * 6, 124 + i * 12, 124 + i * 12); }
        g.setColor(new Color(255, 245, 190)); g.drawOval((int) fx - 62, (int) fy - 62, 124, 124);
        bar(g, 220, 328, 200, 8, (fSpot * 150 + fProg) / (double) (FS.length * 150), LIME);
        Px.textC(g, "TUMUTULO " + Math.min(fSpot + 1, FS.length) + "/" + FS.length, IW / 2, 316, 1, WH);
    }

    // ====================================================================== 5. SIBAK (sibak ng kahoy) at 6. PAPAYA
    int sHits, sSwing, sBlock; double sMeter, sZoneC, sZoneW; int sDir = 1; List<double[]> chips = new ArrayList<>(); static final int HITS = 5;
    void initSibak() { title = "SIBAK NG KAHOY"; sHits = 0; sSwing = 0; sMeter = 0; sDir = 1; sZoneW = 0.24; sZoneC = 0.5; chips.clear(); result = ""; say("PINDUTIN ANG E KAPAG NASA BERDE ANG MARKA!"); }
    void updSibak() {
        if (sSwing > 0) sSwing--;
        sMeter += sDir * 0.02; if (sMeter >= 1) { sMeter = 1; sDir = -1; } else if (sMeter <= 0) { sMeter = 0; sDir = 1; }
        for (java.util.Iterator<double[]> it = chips.iterator(); it.hasNext();) { double[] c = it.next(); c[0] += c[2]; c[1] += c[3]; c[3] += 0.25; c[4]--; if (c[4] <= 0) it.remove(); }
    }
    void keySibak(int k) {
        if (!isAct(k) || sSwing > 0) return; sSwing = 16;
        if (Math.abs(sMeter - sZoneC) <= sZoneW / 2) {
            sHits++; gm.audio.play("punch"); gm.shake = 6; sZoneW = Math.max(0.12, sZoneW - 0.02); sZoneC = 0.25 + r.nextInt(500) / 1000.0;
            for (int i = 0; i < 8; i++) chips.add(new double[]{320, 270, (r.nextDouble() - 0.5) * 6, -r.nextDouble() * 5, 40});
            if (sHits >= HITS) { result = "ANG DAMING PANGGATONG NA!"; finish(true); } else say("TAMA, ANAK! " + (HITS - sHits) + " PA!");
        } else { gm.audio.play("back"); say("NAKALIGWA! SUBUKAN ULIT"); }
    }
    void drawSibak(Graphics2D g) {
        for (int y = 0; y < 200; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x7ec8f0), new Color(0xdff3ff), y / 200.0));
        Px.rect(g, 0, 200, IW, 160, new Color(0x4aa347)); Px.rect(g, 0, 270, IW, 90, new Color(0xd9b27a));
        person(g, "badong", 130, 300, 3, 3, "masaya");
        int split = (int) (sHits * 5);
        Px.box(g, 290, 240, 60, 40, new Color(0x9a6a3a), K); Px.rect(g, 296, 244, 48, 6, new Color(0xc9a06a)); Px.rect(g, 318 - split, 240, 4 + split * 2, 40, new Color(0x3a2a1c));
        for (int i = 0; i < sHits; i++) Px.box(g, 410 + (i % 3) * 26, 270 - (i / 3) * 14, 24, 14, new Color(0xb8834a), K);
        double sw = sSwing > 0 ? (16 - sSwing) / 16.0 : 0;
        person(g, "player", 230 - (int) (sw * 10), 300, 3, 3, "masaya");
        Graphics2D d = (Graphics2D) g.create(); d.translate(262, 250); d.rotate(-1.6 + sw * 1.9);
        Px.rect(d, 0, -2, 56, 4, new Color(0x6a4a2a)); Px.rect(d, 48, -12, 14, 22, new Color(0xb8b8c8)); d.dispose();
        for (double[] c : chips) Px.rect(g, (int) c[0], (int) c[1], 6, 4, new Color(0xe8c070));
        Px.panel(g, 140, 322, 360, 24, K, WH); Px.rect(g, 146, 328, 348, 12, DG);
        Px.rect(g, 146 + (int) (348 * (sZoneC - sZoneW / 2)), 328, (int) (348 * sZoneW), 12, LIME); Px.rect(g, 144 + (int) (348 * sMeter), 324, 6, 20, YEL);
        bubble(g, "SIBAKIN MO 'YAN, ANAK! (" + sHits + "/" + HITS + ")", 160, 90, new Color(0x2f6ab0));
    }

    double pc = 320; boolean[] pDone = new boolean[8]; int pGot, pMiss; double[][] PP; boolean[] pRipe;
    void initPapaya() {
        title = "KUMUHA NG PAPAYA"; pc = 320; pGot = 0; pMiss = 0; pDone = new boolean[8]; result = "";
        PP = new double[8][2]; pRipe = new boolean[8];
        for (int i = 0; i < 8; i++) { PP[i][0] = 150 + i * 50 + (i % 2) * 6; PP[i][1] = 130 + (i % 3) * 22; pRipe[i] = i % 2 == 0; }
        say("PUMILI NG HINOG (DILAW-ORANGE) NA PAPAYA! ARROWS + E");
    }
    void updPapaya() { if (gm.held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) pc -= 3.4; if (gm.held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) pc += 3.4; pc = Px.clamp(pc, 120, 560); }
    void keyPapaya(int k) {
        if (!isAct(k)) return;
        for (int i = 0; i < 8; i++) if (!pDone[i] && Math.abs(PP[i][0] - pc) < 24) {
            pDone[i] = true;
            if (pRipe[i]) { pGot++; gm.audio.play("coin"); say("HINOG! " + pGot + "/4"); if (pGot >= 4) { result = "SALAMAT SA PAPAYA, IHO!"; finish(true); } }
            else { pMiss++; gm.audio.play("back"); say("HILAW PA 'YAN, IHO! SAYANG!"); }
            return;
        }
        say("WALANG PAPAYA DITO...");
    }
    void drawPapaya(Graphics2D g) {
        for (int y = 0; y < 220; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x7ec8f0), new Color(0xdff3ff), y / 220.0));
        Px.rect(g, 0, 250, IW, 110, new Color(0x4aa347));
        Px.rect(g, 80, 200, 8, 60, new Color(0x9a8a60)); for (int x = 60; x < 560; x += 34) Px.rect(g, x, 230, 28, 3, new Color(0x9a8a60)); // bakod
        Px.rect(g, 310, 100, 22, 160, new Color(0x8a7a50));
        for (int i = 0; i < 8; i++) { double a = -2.6 + i * 0.5; g.setColor(new Color(0x2f7a3a)); g.setStroke(new BasicStroke(6f)); g.drawLine(321, 100, 321 + (int) (Math.cos(a) * 130), 100 + (int) (Math.sin(a) * 50 + 20)); }
        g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < 8; i++) if (!pDone[i]) { Color c = pRipe[i] ? new Color(0xf0a23a) : new Color(0x7ab048); Px.oval(g, (int) PP[i][0] - 10, (int) PP[i][1], 20, 30, c); Px.rect(g, (int) PP[i][0] - 2, (int) PP[i][1] - 4, 4, 6, new Color(0x4a7a30)); Px.rect(g, (int) PP[i][0] - 4, (int) PP[i][1] + 6, 3, 8, Px.lt(c, 0.3)); }
        person(g, "nena", 570, 300, 2, 2, "masaya"); bubble(g, "KUMUHA KA, IHO! BASTA HINOG", 480, 240, new Color(0x3a8f40));
        person(g, "player", (int) pc, 330, 0, 3, "masaya");
        Px.rect(g, (int) pc + 28, 130, 4, 190, new Color(0x6a4a2a)); Px.rect(g, (int) pc + 22, 124, 16, 8, new Color(0x9a9aa8));
        bar(g, 220, 338, 200, 8, pGot / 4.0, LIME);
    }

    // ====================================================================== 7. HOOPS (basketbol kay Kyle)
    int hShot, hMake, hAnim, hPrev; double hMeter, hPow; int hDir = 1; boolean hHold; boolean hScored;
    void initHoops() { title = "BASKETBOL KAY KYLE"; hShot = 0; hMake = 0; hAnim = 0; hMeter = 0; hDir = 1; result = ""; say("PINDUTIN ANG E KAPAG NASA BERDE ANG LAKAS! 3 PASOK PARA MANALO"); }
    void updHoops() {
        if (hAnim > 0) { hAnim--; if (hAnim == 0) { hShot++; if (hMake >= 3) { result = "ANG GALING MO, PARE! SINABI NI KYLE"; finish(true); } else if (hShot >= 6) { result = hMake + " LANG ANG PASOK. SUBUKAN ULIT!"; finish(false); } } return; }
        hMeter += hDir * 0.017; if (hMeter >= 1) { hMeter = 1; hDir = -1; } else if (hMeter <= 0) { hMeter = 0; hDir = 1; }
    }
    void keyHoops(int k) {
        if (!isAct(k) || hAnim > 0) return;
        hPow = hMeter; hScored = Math.abs(hMeter - 0.62) < 0.08; hAnim = 70; gm.audio.play("throw");
        if (hScored) { hMake++; say("PASOK!!"); } else say(hMeter < 0.54 ? "KULANG ANG LAKAS!" : "SOBRA ANG LAKAS!");
    }
    void drawHoops(Graphics2D g) {
        for (int y = 0; y < 170; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x7ec8f0), new Color(0xdff3ff), y / 170.0));
        Px.rect(g, 0, 170, IW, 190, new Color(0xa8a8b4)); for (int x = 0; x < IW; x += 80) Px.rect(g, x, 170, 2, 190, new Color(0x8a8a98));
        Px.rect(g, 520, 60, 8, 200, new Color(0x4a4a58)); Px.box(g, 470, 56, 66, 46, WH, K); Px.rect(g, 490, 74, 28, 18, RED); Px.rect(g, 452, 100, 26, 4, new Color(0xe8803a));
        for (int i = 0; i < 5; i++) Px.rect(g, 454 + i * 5, 104, 2, 16, new Color(255, 255, 255, 200));
        person(g, "kyle", 430, 250, 2, 3, hAnim > 0 && hScored ? "masaya" : "normal");
        person(g, "player", 170, 300, 3, 3, "masaya");
        double bxx, byy;
        if (hAnim > 0) {
            double u = 1 - hAnim / 70.0;
            double tx = hScored ? 465 : 465 + (hPow < 0.54 ? -60 : 40), ty = hScored ? 112 : (hPow < 0.54 ? 160 : 60);
            bxx = 200 + (tx - 200) * u; byy = 230 + (ty - 230) * u - Math.sin(u * Math.PI) * 110; if (u > 0.9 && hScored) byy += (u - 0.9) * 600;
        } else { bxx = 198; byy = 230 + (int) (Math.abs(Math.sin(t * 0.2)) * -8); }
        Px.oval(g, (int) bxx - 8, (int) byy - 8, 16, 16, new Color(0xe8803a)); Px.rect(g, (int) bxx - 8, (int) byy - 1, 16, 2, K); Px.rect(g, (int) bxx - 1, (int) byy - 8, 2, 16, K);
        Px.panel(g, 140, 322, 360, 24, K, WH); Px.rect(g, 146, 328, 348, 12, DG);
        Px.rect(g, 146 + (int) (348 * 0.54), 328, (int) (348 * 0.16), 12, LIME); Px.rect(g, 144 + (int) (348 * hMeter), 324, 6, 20, YEL);
        Px.text(g, "PASOK " + hMake + "/3    TIRA " + Math.min(hShot + (hAnim > 0 ? 1 : 0), 6) + "/6", 460, 20, 1, WH);
    }

    // ====================================================================== 8. KNOT (Doktor Kwak Kwak)
    int[] slotNode = new int[5]; int kSel = 0, kPick = -1, kMoves;
    static final String[] KN = {"kyle", "khate", "cess", "joem", "jose"};
    double[] kxy(int slot) { double a = -Math.PI / 2 + slot * Math.PI * 2 / 5; return new double[]{320 + Math.cos(a) * 140, 210 + Math.sin(a) * 90}; }
    void initKnot() {
        title = "DOKTOR KWAK KWAK"; kSel = 0; kPick = -1; kMoves = 0; result = "";
        do { for (int i = 0; i < 5; i++) slotNode[i] = i; for (int i = 4; i > 0; i--) { int j = r.nextInt(i + 1); int tmp = slotNode[i]; slotNode[i] = slotNode[j]; slotNode[j] = tmp; } } while (crossings() < 2);
        say("DOKTOR! AYUSIN MO ANG KUMPOL: PALITAN NG PWESTO HANGGANG WALANG NAGKAKRUSAN");
    }
    int slotOf(int node) { for (int i = 0; i < 5; i++) if (slotNode[i] == node) return i; return 0; }
    boolean seg(double[] a, double[] b, double[] c, double[] d) {
        double d1 = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]), d2 = (b[0] - a[0]) * (d[1] - a[1]) - (b[1] - a[1]) * (d[0] - a[0]);
        double d3 = (d[0] - c[0]) * (a[1] - c[1]) - (d[1] - c[1]) * (a[0] - c[0]), d4 = (d[0] - c[0]) * (b[1] - c[1]) - (d[1] - c[1]) * (b[0] - c[0]);
        return d1 * d2 < 0 && d3 * d4 < 0;
    }
    int crossings() {
        int n = 0;
        for (int i = 0; i < 5; i++) for (int j = i + 1; j < 5; j++) {
            if (j == i + 1 || (i == 0 && j == 4)) continue;
            if (seg(kxy(slotOf(i)), kxy(slotOf((i + 1) % 5)), kxy(slotOf(j)), kxy(slotOf((j + 1) % 5)))) n++;
        }
        return n;
    }
    void pickSlot(int s) {
        if (kPick < 0) { kPick = s; gm.audio.play("blip"); return; }
        if (kPick != s) { int tmp = slotNode[kPick]; slotNode[kPick] = slotNode[s]; slotNode[s] = tmp; kMoves++; gm.audio.play("flip"); }
        kPick = -1;
        if (crossings() == 0) { result = "AYOS NA ANG KUMPOL SA " + kMoves + " GALAW!"; finish(true); }
    }
    void keyKnot(int k) { if (lf(k)) kSel = (kSel + 4) % 5; else if (rt(k)) kSel = (kSel + 1) % 5; else if (isAct(k)) pickSlot(kSel); }
    void clickKnot(Point p) { for (int i = 0; i < 5; i++) { double[] q = kxy(i); if (Math.abs(p.x - q[0]) < 30 && p.y > q[1] - 70 && p.y < q[1] + 14) { kSel = i; pickSlot(i); return; } } }
    void drawKnot(Graphics2D g) {
        for (int y = 0; y < 160; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x7ec8f0), new Color(0xdff3ff), y / 160.0));
        Px.rect(g, 0, 160, IW, 200, new Color(0x5fb852)); for (int i = 0; i < 40; i++) Px.rect(g, (i * 77) % IW, 170 + (i * 41) % 180, 3, 2, new Color(0x76c862));
        Color[] cs = {new Color(0xe86a6a), new Color(0x41a6f6), new Color(0xe8c547), new Color(0x9a6ad9), new Color(0xff77a8)};
        int cr = crossings();
        for (int i = 0; i < 5; i++) { double[] a = kxy(slotOf(i)), b = kxy(slotOf((i + 1) % 5)); g.setColor(cs[i]); g.setStroke(new BasicStroke(4f)); g.drawLine((int) a[0], (int) a[1] - 40, (int) b[0], (int) b[1] - 40); }
        g.setStroke(new BasicStroke(1f));
        for (int s = 0; s < 5; s++) {
            double[] q = kxy(s); int node = slotNode[s];
            Cine.shadow(g, (int) q[0], (int) q[1] + 4, 50);
            Art.zoom(g, Art.look(KN[node]), (int) q[0], (int) q[1], 0, 2, cr == 0 ? "masaya" : "gulat", null, gm.frame, 0);
            if (s == kSel) { Px.rect(g, (int) q[0] - 22, (int) q[1] + 8, 44, 4, YEL); }
            if (s == kPick) { Px.rect(g, (int) q[0] - 26, (int) q[1] - 92, 52, 3, LIME); Px.rect(g, (int) q[0] - 26, (int) q[1] - 92, 3, 100, LIME); Px.rect(g, (int) q[0] + 24, (int) q[1] - 92, 3, 100, LIME); }
        }
        Px.text(g, "NAGKAKRUSAN: " + cr, 470, 20, 1, cr == 0 ? LIME : WH);
        caption(g, "KALIWA/KANAN = PUMILI   ENTER = KUNIN, ULIT = PALITAN NG PWESTO   (GALAW: " + kMoves + ")");
    }

    // ====================================================================== 9. MUDPIE (luto-lutoan sa sapa)
    static final String[] ING = {"DAHON", "BATO", "BUHANGIN", "TUBIG", "BULAKLAK"};
    static final Color[] INGC = {new Color(0x3aa347), new Color(0x8a8a98), new Color(0xe8d8a0), new Color(0x41a6f6), new Color(0xff77a8)};
    int mServed, mOrder, mIdx, mTime, mFail; int[] mWant = new int[3]; String[] mWho = {"khate", "cess", "joem", "jose", "kyle"};
    void initMud() { title = "LUTO-LUTOAN SA SAPA"; mServed = 0; mFail = 0; newOrder(); result = ""; say("SUNDIN ANG HINIHINGI NG MGA KAIBIGAN! (1-5 O KLIK)"); }
    void newOrder() { mOrder = mServed + mFail; for (int i = 0; i < 3; i++) mWant[i] = r.nextInt(5); mIdx = 0; mTime = 60 * 14; }
    void updMud() { if (--mTime <= 0) { mFail++; gm.audio.play("back"); if (mFail >= 3) { result = "NAUBUSAN KA NG ORAS... ULIT!"; finish(false); } else { say("HINDI NAABOT! KUMAIN NA SILA NG BUHANGIN"); newOrder(); } } }
    void addIng(int i) {
        if (mWant[mIdx] == i) { mIdx++; gm.audio.play("blip2"); if (mIdx >= 3) { mServed++; gm.audio.play("coin"); if (mServed >= 4) { result = "MASARAP ANG LUTO MO! ANG SAYA NG BARKADA!"; finish(true); } else { say("SARAP! SUSUNOD NAMAN!"); newOrder(); } } }
        else { gm.audio.play("back"); mIdx = 0; say("HINDI 'YAN! ULIT!"); }
    }
    void keyMud(int k) { if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_5) addIng(k - KeyEvent.VK_1); }
    Rectangle ingRect(int i) { return new Rectangle(60 + i * 104, 262, 92, 52); }
    void clickMud(Point p) { for (int i = 0; i < 5; i++) if (ingRect(i).contains(p)) addIng(i); }
    void drawMud(Graphics2D g) {
        for (int y = 0; y < 120; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x7ec8f0), new Color(0xdff3ff), y / 120.0));
        Px.rect(g, 0, 120, IW, 240, new Color(0x4aa347));
        for (int y = 150; y < 230; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x5ab8e8), new Color(0x3a8fd0), (y - 150) / 80.0));
        for (int i = 0; i < 16; i++) Px.rect(g, ((i * 61 + t) % 660) - 20, 156 + (i * 17) % 70, 18, 2, new Color(255, 255, 255, 120));
        Px.rect(g, 0, 230, IW, 130, new Color(0xc9b078));
        Px.box(g, 230, 232, 180, 30, new Color(0x8a8a98), K); Px.rect(g, 234, 236, 172, 6, new Color(0xb8b8c8));
        // mga customer
        String who = mWho[mOrder % 5]; person(g, who, 150, 270, 3, 3, "masaya"); person(g, mWho[(mOrder + 2) % 5], 500, 268, 2, 3, "masaya"); person(g, "player", 320, 300, 0, 3, "masaya");
        bubble(g, "ORDER KO: " + ING[mWant[0]] + " > " + ING[mWant[1]] + " > " + ING[mWant[2]], 220, 70, new Color(0x2f6ab0));
        for (int i = 0; i < 3; i++) { Px.panel(g, 280 + i * 30, 238, 26, 20, i < mIdx ? LIME : WH, K); Px.rect(g, 286 + i * 30, 243, 14, 10, INGC[mWant[i]]); }
        for (int i = 0; i < 5; i++) { Rectangle rc = ingRect(i); Px.panel(g, rc.x, rc.y, rc.width, rc.height, WH, K); Px.rect(g, rc.x + 6, rc.y + 6, rc.width - 12, 22, INGC[i]); Px.textC(g, (i + 1) + " " + ING[i], rc.x + rc.width / 2, rc.y + 36, 1, K); }
        bar(g, 60, 330, 520, 6, mTime / (60.0 * 14), mTime < 240 ? RED : YEL);
        Px.text(g, "NAISERBISYO " + mServed + "/4   NAKALIMUTAN " + mFail + "/3", 380, 20, 1, WH);
    }

    // ====================================================================== 10. SPIDER (gubat: hanap at sabong ng gagamba)
    int sPhase, sCur, sFound, sTries; boolean[] sSpider = new boolean[12], sChecked = new boolean[12];
    int myHp, enHp, sRound, sAnim, myMove, enMove; String sMsg = ""; static final String[] MV = {"KAGAT", "BITAG", "TALON"};
    void initSpider() {
        title = "GAGAMBA SA GUBAT"; sPhase = 0; sCur = 0; sFound = -1; sTries = 0; result = "";
        sSpider = new boolean[12]; sChecked = new boolean[12]; for (int i = 0; i < 3;) { int p = r.nextInt(12); if (!sSpider[p]) { sSpider[p] = true; i++; } }
        say("HANAPIN ANG GAGAMBA SA MGA DAHON! ARROWS + E (8 BESES LANG)");
    }
    Rectangle bush(int i) { return new Rectangle(70 + (i % 4) * 130, 90 + (i / 4) * 76, 100, 62); }
    void searchBush(int i) {
        if (sChecked[i] || sTries >= 8) return; sChecked[i] = true; sTries++;
        if (sSpider[i]) { sFound = i; sPhase = 1; myHp = 3; enHp = 3; sRound = 0; sAnim = 0; sMsg = "KINAKAIN KA NA NG KALABAN NA GAGAMBA!"; gm.audio.play("win"); say("NAKAKITA KA NG GAGAMBA! SABONG NA!"); }
        else { gm.audio.play("back"); say(sTries >= 8 ? "WALA NANG TSANSA..." : "DAHON LANG. WALA DITO"); if (sTries >= 8) { result = "WALANG NAHANAP NA GAGAMBA"; finish(false); } }
    }
    void updSpider() {
        if (sPhase == 0) {
            int c = sCur; if (t % 6 == 0) { /* kontrol ay sa key() */ }
        } else if (sPhase == 1 && sAnim > 0) {
            sAnim--;
            if (sAnim == 25) {
                int res = (myMove - enMove + 3) % 3;   // 0 tabla, 1 panalo, 2 talo (KAGAT>TALON? depende sa pagkakaayos)
                if (res == 0) sMsg = "PAREHO! TABLA";
                else if (res == 1) { enHp--; sMsg = MV[myMove] + " MO ANG TUMAMA!"; gm.audio.play("punch"); gm.shake = 6; }
                else { myHp--; sMsg = "TINAMAAN KA NG " + MV[enMove] + "!"; gm.audio.play("hit"); gm.shake = 6; }
            }
            if (sAnim == 0) {
                if (enHp <= 0) { result = "NANALO ANG GAGAMBA MO! CHAMPION!"; finish(true); }
                else if (myHp <= 0) { result = "NATALO ANG GAGAMBA MO... SUBUKAN ULIT!"; finish(false); }
            }
        }
    }
    void keySpider(int k) {
        if (sPhase == 0) {
            if (lf(k)) sCur = (sCur + 11) % 12; else if (rt(k)) sCur = (sCur + 1) % 12; else if (up(k)) sCur = (sCur + 8) % 12; else if (dn(k)) sCur = (sCur + 4) % 12; else if (isAct(k)) searchBush(sCur);
        } else if (sAnim == 0) {
            int m = k == KeyEvent.VK_1 ? 0 : k == KeyEvent.VK_2 ? 1 : k == KeyEvent.VK_3 ? 2 : -1;
            if (m >= 0) play(m);
        }
    }
    void play(int m) { myMove = m; enMove = r.nextInt(3); if (r.nextInt(5) == 0) enMove = (m + 2) % 3; sAnim = 60; sRound++; gm.audio.play("whoosh"); }
    void clickSpider(Point p) {
        if (sPhase == 0) { for (int i = 0; i < 12; i++) if (bush(i).contains(p)) { sCur = i; searchBush(i); return; } }
        else if (sAnim == 0) for (int m = 0; m < 3; m++) if (new Rectangle(110 + m * 150, 286, 130, 40).contains(p)) play(m);
    }
    void spiderSprite(Graphics2D g, int cx, int cy, int sc, Color body, int ph, boolean flip) {
        Graphics2D d = (Graphics2D) g.create(); d.translate(cx, cy); if (flip) d.scale(-1, 1);
        d.setStroke(new BasicStroke(2f)); d.setColor(Px.dk(body, 0.4));
        for (int i = 0; i < 4; i++) { int dy = (int) (Math.sin(ph * 0.3 + i) * 3); d.drawLine(0, 0, 14 * sc / 2 + 6, -10 - i * 5 + dy); d.drawLine(14 * sc / 2 + 6, -10 - i * 5 + dy, 20 * sc / 2 + 8, 4 - i * 3 + dy); d.drawLine(0, 0, -(14 * sc / 2 + 6), -10 - i * 5 + dy); d.drawLine(-(14 * sc / 2 + 6), -10 - i * 5 + dy, -(20 * sc / 2 + 8), 4 - i * 3 + dy); }
        d.setStroke(new BasicStroke(1f));
        Px.oval(d, -9 * sc / 2, -8 * sc / 2, 18 * sc / 2, 16 * sc / 2, body); Px.oval(d, 4, -6, 8 * sc / 2, 8 * sc / 2, Px.dk(body, 0.2)); Px.rect(d, 7, -4, 2, 2, new Color(0xff4a4a)); Px.rect(d, 11, -4, 2, 2, new Color(0xff4a4a));
        d.dispose();
    }
    void forest(Graphics2D g) {
        for (int y = 0; y < IH; y += 2) Px.rect(g, 0, y, IW, 2, Px.lerpC(new Color(0x2a5a3a), new Color(0x153a24), y / (double) IH));
        for (int i = 0; i < 9; i++) { int x = i * 80 - 10; Px.rect(g, x + 28, 0, 22, 240, new Color(0x4a3a24)); Px.rect(g, x + 28, 0, 6, 240, new Color(0x6a5a34)); }
        for (int i = 0; i < 24; i++) { g.setColor(new Color(0x3a8f40)); g.fillOval((i * 53) % 640, (i * 37) % 120, 70, 34); }
    }
    void drawSpider(Graphics2D g) {
        forest(g);
        if (sPhase == 0) {
            for (int i = 0; i < 12; i++) {
                Rectangle b = bush(i); boolean cur = i == sCur;
                Px.oval(g, b.x, b.y + 16, b.width, b.height - 10, sChecked[i] ? new Color(0x5a7a3a) : new Color(0x2f7a3a)); Px.oval(g, b.x + 10, b.y, b.width - 20, b.height - 14, sChecked[i] ? new Color(0x6a8a4a) : new Color(0x3aa347));
                if (sChecked[i]) Px.textC(g, sSpider[i] ? "!" : "x", b.x + b.width / 2, b.y + 24, 2, sSpider[i] ? YEL : new Color(0xcdd8c0));
                if (cur) { g.setColor(YEL); g.setStroke(new BasicStroke(2f)); g.drawRect(b.x - 3, b.y - 3, b.width + 6, b.height + 6); g.setStroke(new BasicStroke(1f)); }
            }
            person(g, "joem", 80, 336, 3, 2, "masaya"); person(g, "khate", 160, 340, 3, 2, "masaya"); person(g, "kyle", 560, 338, 2, 2, "masaya");
            bubble(g, "HANAP TAYO NG GAGAMBA, " + gm.playerName + "!", 150, 308, new Color(0x2f6ab0));
            Px.text(g, "TSANSA: " + (8 - sTries), 520, 20, 1, WH);
        } else {
            // sabungan: dahon-patpat
            Px.box(g, 120, 190, 400, 40, new Color(0x6a4a2a), K); Px.rect(g, 124, 194, 392, 8, new Color(0x9a7a44));
            Px.oval(g, 140, 150, 360, 60, new Color(0x4a7a30));
            int ph = t; double lunge = sAnim > 0 && sAnim < 40 ? Math.sin((40 - sAnim) / 40.0 * Math.PI) * 44 : 0;
            spiderSprite(g, 230 + (int) (lunge * (sAnim > 25 ? (myMove >= 0 ? 1 : 0) : 0)), 180, 3, new Color(0x2a2a3a), ph, false);
            spiderSprite(g, 410 - (int) (lunge * (sAnim > 25 ? 1 : 0)), 180, 3, new Color(0x9a3a2a), ph + 5, true);
            person(g, "player", 160, 330, 3, 3, "masaya"); person(g, "joem", 480, 332, 2, 3, "masaya"); person(g, "kyle", 560, 336, 2, 2, "masaya"); person(g, "cess", 90, 338, 3, 2, "masaya");
            Px.text(g, "GAGAMBA MO", 130, 108, 1, WH); bar(g, 130, 120, 120, 8, myHp / 3.0, LIME);
            Px.text(g, "KALABAN", 440, 108, 1, WH); bar(g, 400, 120, 120, 8, enHp / 3.0, RED);
            Px.textC(g, sMsg, IW / 2, 64, 2, YEL);
            for (int m = 0; m < 3; m++) { Rectangle rc = new Rectangle(110 + m * 150, 286, 130, 40); Px.panel(g, rc.x, rc.y, rc.width, rc.height, sAnim == 0 ? WH : LG, K); Px.textC(g, (m + 1) + " " + MV[m], rc.x + rc.width / 2, rc.y + 14, 1, K); }
            Px.textC(g, "KAGAT > TALON > BITAG > KAGAT", IW / 2, 332, 1, LG);
        }
    }
}
