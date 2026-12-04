import java.awt.*;
import java.awt.image.BufferedImage;

/** Mga guhit at eksena ng Kabanata 2 (pixel-art, lahat ay gawa sa code). */
final class C2Art {
    private C2Art() { }

    static final int IW = BuhayBataVer2.IW, IH = BuhayBataVer2.IH;
    static final Color K = Px.K, WH = Px.WH, YELLOW = Px.YELLOW, LGRAY = Px.LGRAY;

    static Color lerp(Color a, Color b, double t) { return Px.lerpC(a, b, t); }
    static void rect(Graphics2D g, int x, int y, int w, int h, Color c) { Px.rect(g, x, y, w, h, c); }
    static Color a(Color c, int al) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, al))); }

    static final String[][] TOON_CAPS = {
        {"", "ANG PAGONG AT ANG MATSING. ISANG LUMANG KUWENTO TUNGKOL SA DALAWANG MAGKAIBIGAN."},
        {"cess", "AY! MAY LUMULUTANG NA PUNO NG SAGING SA ILOG! KUKUNIN NILA!"},
        {"joem", "HOY, ANG DAYA NI MATSING! SIYA ANG KUMUHA NG MAYABONG NA ITAAS!"},
        {"jose", "ITINANIM NI PAGONG ANG UGAT AT DINILIGAN. SIPAG NIYA, 'NO?"},
        {"khate", "ILANG LINGGO ANG LUMIPAS... TINGNAN MO, NAMUNGA NA ANG PUNO NI PAGONG!"},
        {"kyle", "HAHAHA! UMAKYAT SI MATSING AT KINAIN LAHAT NG SAGING! WALANG TIRA!"},
        {"cess", "SHHH... ANG TALINO NI PAGONG, NAGLAGAY SIYA NG MGA TINIK SA PALIGID NG PUNO!"},
        {"joem", "ARAY! NAHULOG SI MATSING SA TINIK! BUTI NGA SA'YO! HAHAHA! WAKAS."}
    };
    static final String[][] SUN_CAPS = {
        {"", "Mataas pa ang araw. Kulay-ginto ang buong langit at ang dagat."},
        {"cess", "WOW... ANG GANDA NG KULAY NG LANGIT!"},
        {"khate", "TINGNAN MO, PARANG TUMUTUNAW ANG ARAW SA TUBIG!"},
        {"kyle", "IISANG ARAW LANG 'TO PERO ANG GANDA NIYA PALAGI, 'NO?"},
        {"joem", "SHHH... TAHIMIK MUNA TAYO. HALOS LUMUBOG NA!"},
        {"jose", "NASA KABILANG DAGAT NA SIYA... BUKAS ULIT, ARAW!"},
        {"", "Lumubog ang araw. Lumitaw ang unang bituin, at tahimik na ngumiti ang magkakaibigan."}
    };

    // =====================================================================
    //  BAHAY NI KHATE (mapa)
    // =====================================================================
    static Maps.GameMap friendHouse() {
        Maps.GameMap m = new Maps.GameMap();
        m.id = "friendhouse"; m.name = "BAHAY NI KHATE"; m.w = 640; m.h = 360; m.indoor = true; m.minX = 40; m.maxX = 600; m.minY = 150; m.maxY = 340;
        m.bg = Maps.img(640, 360);
        Graphics2D g = m.bg.createGraphics();
        Maps.planks(g, 0, 118, 640, 242, new Color(0xb98a56));
        for (int y = 0; y < 120; y += 2) rect(g, 0, y, 640, 2, lerp(new Color(0xe9c6d2), new Color(0xd9a8b8), y / 120.0));
        for (int x = 0; x < 640; x += 40) rect(g, x, 0, 2, 112, new Color(255, 255, 255, 40));
        rect(g, 0, 98, 640, 20, new Color(0x9a5a6a)); rect(g, 0, 98, 640, 2, new Color(0xc98a9a)); rect(g, 0, 116, 640, 4, new Color(0x5a2a3a));
        // bintana na may kurtina
        Px.box(g, 48, 22, 96, 66, new Color(0x4a3a20), K); rect(g, 54, 28, 84, 54, new Color(0xcdeeff)); rect(g, 54, 28, 84, 10, new Color(0x9ad6ff));
        rect(g, 94, 28, 4, 54, new Color(0x4a3a20)); rect(g, 54, 52, 84, 4, new Color(0x4a3a20));
        rect(g, 40, 18, 22, 72, new Color(0xe86a8a)); rect(g, 130, 18, 22, 72, new Color(0xe86a8a));
        for (int y = 20; y < 88; y += 6) { rect(g, 44, y, 2, 4, new Color(0xb84a6a)); rect(g, 140, y, 2, 4, new Color(0xb84a6a)); }
        // TV at kabinet
        Px.box(g, 244, 96, 152, 26, new Color(0x6a4228), K); rect(g, 246, 98, 148, 2, new Color(0x9a6a40));
        Px.box(g, 258, 28, 124, 72, new Color(0x2a2a30), K); rect(g, 264, 34, 112, 56, new Color(0x14152b)); rect(g, 264, 34, 112, 6, new Color(0x2a3a6a));
        rect(g, 268, 38, 24, 4, new Color(255, 255, 255, 40)); rect(g, 310, 100, 20, 3, new Color(0x4a4a58));
        // litrato at plantsa ng pader
        Px.box(g, 420, 28, 52, 40, new Color(0x7a4e2e), K); rect(g, 425, 33, 42, 30, new Color(0xf2dca8)); rect(g, 440, 38, 12, 20, new Color(0xd9453b)); rect(g, 442, 40, 8, 6, Px.SKIN);
        Px.box(g, 490, 36, 38, 30, new Color(0x7a4e2e), K); rect(g, 494, 40, 30, 22, new Color(0x8fd0f0)); rect(g, 494, 54, 30, 8, new Color(0x5bb04a));
        Px.box(g, 546, 70, 64, 6, new Color(0x7a5a38), K);
        for (int i = 0; i < 3; i++) { rect(g, 552 + i * 18, 54, 10, 16, new Color(0xe8c547)); rect(g, 549 + i * 18, 68, 16, 2, new Color(0xc9a24f)); rect(g, 554 + i * 18, 50, 6, 4, new Color(0xe8c547)); }
        // halaman sa sulok
        Px.ball(g, 560, 154, 30, 24, new Color(0xb8643c)); Props.bush(g, 575, 160, 0, 3, true);
        // alpombra
        Px.oval(g, 150, 268, 340, 64, new Color(0x7a2f3f)); Px.oval(g, 158, 272, 324, 56, new Color(0xa84a56)); Px.oval(g, 172, 278, 296, 44, new Color(0x7a2f3f));
        for (int x = 180; x < 460; x += 16) rect(g, x, 298, 8, 2, new Color(0xe8c547));
        // mga kaibigan, nakatalikod sa sofa (si Khate, Joem, [bakante para sa iyo], Cess, Kyle, Jose)
        String[] ks = {"khate", "joem", "", "cess", "kyle", "jose"};
        for (int i = 0; i < ks.length; i++) if (!ks[i].isEmpty()) Art.person(g, Art.look(ks[i]), 214 + i * 44, 262, 1, 0, 0, "masaya", null, 0, false);
        // sofa
        Color sf = new Color(0x3a7a8a), sd = Px.dk(sf, 0.35), sl = Px.lt(sf, 0.22);
        rect(g, 150, 286, 340, 8, new Color(0, 0, 0, 70));
        Px.box(g, 176, 244, 288, 36, sf, sd); rect(g, 178, 246, 284, 3, sl);
        for (int i = 1; i < 6; i++) { rect(g, 176 + i * 48 - 1, 250, 2, 28, sd); rect(g, 176 + i * 48 + 1, 250, 1, 28, sl); }
        Px.box(g, 164, 236, 22, 50, sf, sd); rect(g, 166, 238, 18, 3, sl);
        Px.box(g, 454, 236, 22, 50, sf, sd); rect(g, 456, 238, 18, 3, sl);
        rect(g, 172, 286, 6, 6, K); rect(g, 462, 286, 6, 6, K);
        // pinto
        Px.box(g, 286, 328, 68, 32, new Color(0x2a2230), K); rect(g, 292, 334, 56, 26, new Color(0x6fbf4f)); rect(g, 292, 334, 56, 8, new Color(0x9ad6ff));
        g.dispose();
        m.solids.add(new Rectangle(0, 0, 640, 140)); m.solids.add(new Rectangle(160, 242, 320, 48)); m.solids.add(new Rectangle(540, 160, 60, 40));
        m.exits.add(new Maps.Exit(286, 338, 68, 22, "village", 1500, 388, 0));
        m.spot.put("sofa", new int[]{320, 284});
        return m;
    }

    // =====================================================================
    //  TANGHALIAN
    // =====================================================================
    static void eat(Graphics2D g, Chapter2 c) {
        BuhayBataVer2 gm = c.gm;
        int f = gm.frame, pt = c.pt;
        Maps.sawali(g, 0, 0, IW, 178);
        rect(g, 0, 168, IW, 10, new Color(0x6a4a24)); rect(g, 0, 168, IW, 2, new Color(0x9a7a44));
        Maps.planks(g, 0, 178, IW, IH - 178, new Color(0xa8723e));
        // bintana na tanghaling-tapat
        Px.box(g, 40, 30, 130, 96, new Color(0x4a3a20), K); rect(g, 47, 37, 116, 82, new Color(0xe8f6ff)); rect(g, 47, 37, 116, 12, new Color(0xbfe6ff));
        rect(g, 102, 37, 5, 82, new Color(0x4a3a20)); rect(g, 47, 76, 116, 5, new Color(0x4a3a20));
        rect(g, 58, 90, 12, 29, new Color(0x3a8f40)); rect(g, 130, 96, 14, 23, new Color(0x4aa347));
        g.setColor(new Color(255, 245, 190, 38)); g.fillPolygon(new int[]{47, 163, 330, 150}, new int[]{119, 119, 360, 360}, 4);
        // kalendaryo at krus
        Px.box(g, 480, 40, 60, 52, new Color(0xf4f4f4), K); rect(g, 480, 40, 60, 12, new Color(0xd9453b)); Px.text(g, "SABADO", 490, 44, 1, WH);
        Px.text(g, "NOV", 500, 62, 1, K); Px.text(g, "TANGHALI", 487, 76, 1, new Color(0x7a5a28));
        Px.box(g, 330, 44, 66, 40, new Color(0x5a3a28), K); rect(g, 336, 50, 54, 28, new Color(0xf2dca8)); rect(g, 352, 54, 22, 20, new Color(0xe8602c));
        // --- mga tauhan (nakaharap sa camera, nakatago ang mababang katawan sa likod ng mesa)
        double slide = Px.easeOut(Math.min(1, pt / 70.0));
        if (c.eatStage > 0) slide = 1;
        int kx = (int) (-70 + slide * 230), px = 492;
        String km = c.eatStage >= 1 ? "masaya" : "normal", pm = c.eatStage >= 1 ? "masaya" : "normal";
        Art.zoom(g, Art.look("kim"), kx, 336, 0, 3, km, gm.pixelFace("kim", km, 96), f, 0);
        Art.hideArmL = true;   // ang braso na may kutsara ang gagamitin (iisa lang, hindi tatlo)
        try { Art.zoom(g, Art.look("player"), px, 336, 0, 3, pm, gm.pixelFace("player", pm, 96), f, 0); } finally { Art.hideArmL = false; }
        // --- mesa
        Px.ball(g, 182, 268, 296, 70, new Color(0x7a4e2e));
        rect(g, 200, 318, 262, 42, new Color(0x5a3a28)); rect(g, 200, 318, 262, 3, new Color(0x9a7040));
        rect(g, 218, 322, 6, 38, new Color(0x4a2a1a)); rect(g, 438, 322, 6, 38, new Color(0x4a2a1a));
        rect(g, 212, 292, 242, 3, new Color(255, 255, 255, 40));
        // --- pagkain
        Px.box(g, 292, 270, 70, 24, new Color(0x2a2a30), K); Px.oval(g, 296, 266, 62, 14, new Color(0xe86a3c)); Px.oval(g, 304, 268, 46, 9, new Color(0xf2b05a));
        for (int i = 0; i < 4; i++) rect(g, 310 + i * 10, 268 + (i % 2), 4, 3, new Color(0x4aa347));
        rect(g, 286, 276, 8, 3, K); rect(g, 360, 276, 8, 3, K);
        Px.oval(g, 232, 282, 44, 14, new Color(0xe8e8f0)); Px.oval(g, 238, 283, 32, 9, new Color(0xd9a05a));        // pritong isda
        Px.oval(g, 378, 280, 40, 16, WH); Px.oval(g, 384, 282, 28, 9, new Color(0xf4f4f4)); Px.oval(g, 388, 280, 20, 6, new Color(0xe9eef2));   // kanin
        Px.oval(g, 428, 284, 34, 14, WH); Px.oval(g, 433, 286, 24, 8, new Color(0xe8a050));                                                // mangkok
        // --- usok
        for (int i = 0; i < 7; i++) {
            double ph = ((f * 0.9 + i * 14) % 70) / 70.0;
            int sx = 322 + (int) (Math.sin(f * 0.06 + i * 1.7) * 6) + (i - 3) * 4, sy = 262 - (int) (ph * 54);
            rect(g, sx, sy, 3, 3, new Color(255, 255, 255, (int) (150 * (1 - ph))));
        }
        // --- kutsara at kamay
        double cyc = (pt % 110) / 110.0, hx, hy;
        boolean open = false;
        if (c.eatStage != 1) { hx = 440; hy = 290; }
        else if (cyc < 0.3) { hx = 446; hy = 292; }
        else if (cyc < 0.55) { double u = Px.easeInOut((cyc - 0.3) / 0.25); hx = 446 + (px - 446 + 2) * u; hy = 292 + (264 - 292) * u; }
        else if (cyc < 0.72) { hx = px + 2; hy = 264; open = true; }
        else { double u = Px.easeInOut((cyc - 0.72) / 0.28); hx = px + 2 + (446 - px - 2) * u; hy = 264 + (292 - 264) * u; }
        Art.Look pl = Art.look("player");
        if (open) { rect(g, px - 4, 262, 9, 4, new Color(0x4a1a1a)); rect(g, px - 3, 263, 7, 2, new Color(0xd9605f)); }
        int sx0 = px - 26, sy0 = 278;   // balikat ng kaliwang braso (pinakamalapit sa pagkain)
        rect(g, sx0 - 5, sy0 - 5, 10, 9, pl.top);
        g.setColor(pl.skinD); g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.drawLine(sx0, sy0, (int) hx + 10, (int) hy + 6);
        g.setColor(pl.skin); g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.drawLine(sx0, sy0, (int) hx + 10, (int) hy + 6);
        g.setStroke(new BasicStroke(1f));
        rect(g, (int) hx - 4, (int) hy, 12, 3, new Color(0xcfd6e0)); Px.oval(g, (int) hx - 8, (int) hy - 2, 8, 6, new Color(0xe9eef2));
        if (c.eatStage >= 1 && open) rect(g, (int) hx - 8, (int) hy - 1, 5, 3, new Color(0xe8a050));
        // --- Kim, may sandok
        // --- label
        Px.frame(g, 10, 10, 176, 22, new Color(0x151a38), YELLOW);
        Px.text(g, "TANGHALIAN  2:00 NH", 20, 17, 1, WH);
        g.setColor(new Color(255, 190, 110, 22)); g.fillRect(0, 0, IW, IH);
        for (int i = 0; i < 4; i++) { g.setColor(new Color(0, 0, 0, 60 - i * 14)); int t = 5; g.fillRect(i * t, i * t, IW - 2 * i * t, t); g.fillRect(i * t, IH - (i + 1) * t, IW - 2 * i * t, t); g.fillRect(i * t, i * t + t, t, IH - 2 * i * t - 2 * t); g.fillRect(IW - (i + 1) * t, i * t + t, t, IH - 2 * i * t - 2 * t); }
    }

    // =====================================================================
    //  CARD  (pamagat / time skip)
    // =====================================================================
    static void card(Graphics2D g, Chapter2 c) {
        BuhayBataVer2 gm = c.gm; int pt = c.pt, f = gm.frame;
        if (c.cardBg == 1) {
            for (int y = 0; y < IH; y += 4) rect(g, 0, y, IW, 4, lerp(new Color(0x070a22), new Color(0x1d2b5e), y / (double) IH));
            for (int i = 0; i < 70; i++) { int sx = Px.hash(i, 3) % IW, sy = Px.hash(i, 5) % 240; if ((f / 14 + i) % 5 != 0) rect(g, sx, sy, 2, 2, new Color(255, 255, 255, 150)); }
            Px.oval(g, 520, 40, 34, 34, new Color(0xf6efc0)); Px.oval(g, 530, 36, 32, 32, new Color(0x0c1030));
        } else {
            rect(g, 0, 0, IW, IH, new Color(0x0e0f1e));
            for (int i = 0; i < 40; i++) { int sx = Px.hash(i, 7) % IW, sy = Px.hash(i, 9) % IH; if ((f / 20 + i) % 4 == 0) rect(g, sx, sy, 2, 2, new Color(255, 255, 255, 90)); }
        }
        double a = Px.clamp(pt / 24.0, 0, 1);
        int ty = (int) Px.lerp(60, 118, Px.bounceOut(Px.clamp(pt / 50.0, 0, 1)));
        String big = c.cardBig; int sc = Px.textW(big, 4) <= 600 ? 4 : 3;
        Px.textC(g, big, IW / 2 + 3, ty + 4, sc, a(K, 200));
        Px.textC(g, big, IW / 2, ty, sc, YELLOW);
        if (pt > 50) { double a2 = Px.clamp((pt - 50) / 30.0, 0, 1); Px.textC(g, c.cardSmall, IW / 2 + 1, 197, 1, a(K, (int) (255 * a2))); Px.textC(g, c.cardSmall, IW / 2, 196, 2 > 1 ? 1 : 1, a(WH, (int) (255 * a2))); }
        if (pt > 110 && (f / 30) % 2 == 0) Px.textC(g, "PINDUTIN ANG ENTER / KLIK", IW / 2, 300, 1, a(LGRAY, 200));
    }

    // =====================================================================
    //  SLIDESHOW  (cartoons at sunset)
    // =====================================================================
    static void staticNoise(Graphics2D g, int x, int y, int w, int h, int frame) {
        for (int yy = 0; yy < h; yy += 4) for (int xx = 0; xx < w; xx += 4) { int v = 40 + Math.abs(Px.hash(xx + frame * 7, yy + frame * 13)) % 170; rect(g, x + xx, y + yy, 4, 4, new Color(v, v, v)); }
    }

    static void caption(Graphics2D g, Chapter2 c, int y) {
        BuhayBataVer2 gm = c.gm;
        String[] cp = c.caps[c.slideIdx];
        int h = 44;
        Px.frame(g, 10, y, IW - 20, h, new Color(0x151a38), YELLOW);
        if (!cp[0].isEmpty()) {
            String nm = gm.nameOf(cp[0]).toUpperCase(); int nw = Px.textW(nm, 1) + 18;
            Px.panel(g, 22, y - 8, nw, 16, YELLOW, K); Px.text(g, nm, 31, y - 4, 1, K);
        }
        int ty = y + 12; boolean narr = cp[0].isEmpty();
        String txt = cp[1].replace("{name}", gm.playerName);
        for (String s : Px.wrapChars(txt, 88)) { Px.text(g, s, 27, ty + 1, 1, K); Px.text(g, s, 26, ty, 1, narr ? new Color(0xcdeeff) : WH); ty += 11; }
        String n = (c.slideIdx + 1) + "/" + c.slideN;
        Px.text(g, n, IW - 24 - Px.textW(n, 1), y + h - 12, 1, LGRAY);
        if ((gm.frame / 25) % 2 == 0 && c.staticT == 0) Px.text(g, "[KLIK] SUSUNOD", IW - 24 - Px.textW("[KLIK] SUSUNOD", 1), y + 6, 1, YELLOW);
    }

    static void tvRoom(Graphics2D g, Chapter2 c) {
        BuhayBataVer2 gm = c.gm; int f = gm.frame;
        // madilim na kuwarto (nakasara ang kurtina), ang TV lang ang ilaw
        for (int y = 0; y < 230; y += 2) rect(g, 0, y, IW, 2, lerp(new Color(0x3a2a4a), new Color(0x2a2038), y / 230.0));
        for (int x = 0; x < IW; x += 32) rect(g, x, 0, 2, 230, new Color(255, 255, 255, 10));
        for (int y = 230; y < IH; y += 14) rect(g, 0, y, IW, 14, ((y / 14) % 2 == 0) ? new Color(0x7a5230) : new Color(0x70482c));
        rect(g, 0, 228, IW, 4, new Color(0x2a1a22));
        rect(g, 4, 20, 36, 205, new Color(0xc9455b)); rect(g, IW - 40, 20, 36, 205, new Color(0xc9455b));
        for (int y = 22; y < 222; y += 6) { rect(g, 10, y, 2, 4, new Color(0x8a2a3c)); rect(g, IW - 34, y, 2, 4, new Color(0x8a2a3c)); }
        // TV
        Px.box(g, 148, 8, 344, 218, new Color(0x2a2a30), K); rect(g, 150, 10, 340, 2, new Color(0x5a5a68));
        rect(g, 158, 16, 324, 204, K);
        Shape oc = g.getClip(); g.setClip(160, 18, 320, 200);
        if (c.staticT > 0) staticNoise(g, 160, 18, 320, 200, f);
        else {
            slideRender(c);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(c.slideImg, 160, 18, 320, 200, null);
        }
        for (int y = 0; y < 200; y += 2) rect(g, 160, 18 + y, 320, 1, new Color(0, 0, 0, 40));
        g.setColor(new Color(255, 255, 255, 22)); g.fillPolygon(new int[]{160, 230, 190, 160}, new int[]{18, 18, 90, 110}, 4);
        g.setClip(oc);
        rect(g, 486, 16, 4, 204, new Color(0x3a3a44)); Px.oval(g, 462, 224, 10, 5, new Color(0xd9453b));
        // ilaw ng TV sa buong kuwarto
        Maps.glowDisc(g, 320, 118, 300, new Color(130, 170, 255), 46 + (f % 70 < 3 ? 12 : 0));
        // mga kaibigan: nakatalikod
        String[] ks = {"khate", "joem", "player", "cess", "kyle", "jose"};
        for (int i = 0; i < 6; i++) {
            int x = 80 + i * 96, sway = (int) Math.round(Math.sin(f * 0.04 + i) * 1);
            int hop = (c.staticT > 0 && i % 2 == 0) ? 3 : 0;
            Art.zoom(g, Art.look(ks[i]), x + sway, 340 - hop, 1, 2, "masaya", null, f, 0);
        }
        Color sf = new Color(0x8a3a3a), sfD = Px.dk(sf, 0.32), sfL = Px.lt(sf, 0.22);
        rect(g, 24, 330, 592, 6, new Color(0, 0, 0, 70));
        Px.box(g, 36, 296, 568, 42, sf, sfD); rect(g, 38, 298, 564, 3, sfL);
        for (int i = 0; i < 5; i++) { int sx = 128 + i * 96; rect(g, sx - 1, 302, 2, 34, sfD); rect(g, sx + 1, 302, 1, 34, sfL); }
        Px.box(g, 18, 284, 30, 58, sf, sfD); Px.box(g, 592, 284, 30, 58, sf, sfD);
        g.setColor(new Color(100, 140, 255, 26)); g.fillRect(0, 0, IW, IH);
        caption(g, c, 296 + 14 > IH - 46 ? IH - 50 : IH - 50);
    }

    static void slideRender(Chapter2 c) {
        Graphics2D ig = c.slideImg.createGraphics();
        ig.setComposite(AlphaComposite.Src);
        if (c.slideKind == 0) toonFrame(ig, c.slideIdx, c.slideT); else sunsetFrame(ig, c.slideIdx, c.slideT);
        ig.dispose();
    }

    static void sunsetView(Graphics2D g, Chapter2 c) {
        BuhayBataVer2 gm = c.gm;
        if (c.staticT > 0) {
            // pagpapalit ng larawan: mabilis na pagdilim
            slideRender(c);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(c.slideImg, 0, 0, 640, 360, null);
            g.setColor(new Color(0, 0, 0, 40 + c.staticT * 12)); g.fillRect(0, 0, IW, IH);
        } else {
            slideRender(c);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(c.slideImg, 0, 0, 640, 360, null);
        }
        for (int i = 0; i < 4; i++) { g.setColor(new Color(0, 0, 0, 50 - i * 11)); int t = 5; g.fillRect(i * t, i * t, IW - 2 * i * t, t); g.fillRect(i * t, IH - (i + 1) * t, IW - 2 * i * t, t); }
        Px.text(g, "PAGLUBOG NG ARAW", 14, 12, 1, new Color(255, 255, 255, 190));
        caption(g, c, 12 > 0 ? IH - 58 : 0);
    }

    // =====================================================================
    //  CARTOON: ANG PAGONG AT ANG MATSING (160 x 100)
    // =====================================================================
    static void toonBg(Graphics2D g, Color top, Color bot, int ground) {
        for (int y = 0; y < ground; y++) {
            double t = y / (double) ground, q = Math.floor(t * 6) / 6.0;
            rect(g, 0, y, 160, 1, lerp(top, bot, ((y & 1) == 0 && (t - q) * 6 > 0.5) ? q + 1 / 6.0 : q));
        }
        // mga burol
        for (int x = 0; x < 160; x++) { int hy = ground - 8 - (int) (7 * Math.sin(x / 19.0) + 4 * Math.sin(x / 7.0 + 2)); rect(g, x, hy, 1, ground - hy, new Color(0x7ac26a)); }
        for (int x = 0; x < 160; x++) { int hy = ground - 3 - (int) (3 * Math.sin(x / 11.0 + 1)); rect(g, x, hy, 1, ground - hy, new Color(0x5bb04a)); }
        for (int y = ground; y < 100; y++) for (int x = 0; x < 160; x++) { int n = Px.hash(x / 2, y / 2) % 7; rect(g, x, y, 1, 1, n == 0 ? new Color(0x3a8f40) : (n == 1 ? new Color(0x5fb852) : new Color(0x4aa347))); }
    }

    static void sun(Graphics2D g, int x, int y, int r) { Px.oval(g, x - r - 2, y - r - 2, r * 2 + 4, r * 2 + 4, new Color(255, 240, 150, 120)); Px.oval(g, x - r, y - r, r * 2, r * 2, new Color(0xffe066)); }
    static void cloud(Graphics2D g, int x, int y) { Px.oval(g, x, y + 3, 22, 8, WH); Px.oval(g, x + 5, y, 12, 8, WH); Px.oval(g, x + 11, y + 2, 14, 8, new Color(0xf0f8ff)); }

    /** pagong. (x,y) = paa sa gitna; dir = +1 nakaharap sa kanan */
    static void pagong(Graphics2D g, int x, int y, int dir, int mood) {
        Color sh = new Color(0x4a9a4a), shD = new Color(0x2a6a34), sk = new Color(0x9ad070);
        Px.rect(g, x - 11, y - 3, 5, 3, sk); Px.rect(g, x + 5, y - 3, 5, 3, sk);
        Px.oval(g, x - 14, y - 16, 28, 17, shD); Px.oval(g, x - 13, y - 16, 26, 15, sh);
        for (int i = -1; i <= 1; i++) { rect(g, x + i * 8 - 2, y - 13, 4, 2, new Color(0x7ac26a)); rect(g, x + i * 8 - 3, y - 9, 6, 2, shD); }
        int hx = x + dir * 13;
        Px.oval(g, dir > 0 ? hx - 2 : hx - 8, y - 14, 10, 9, sk);
        rect(g, hx + dir * 3 - 1, y - 11, 2, 2, K);
        if (mood == 1) { rect(g, hx + dir * 2, y - 8, 4, 1, K); }                         // masaya
        else if (mood == 2) { rect(g, hx + dir * 2, y - 7, 4, 1, K); rect(g, hx - dir * 3, y - 17, 1, 3, new Color(0x41a6f6)); }   // pawis
        else rect(g, hx + dir * 2, y - 8, 3, 1, K);
    }

    /** matsing. pose 0 = tayo, 1 = nakangiti, 2 = malungkot, 3 = umaakyat/nakabitin */
    static void matsing(Graphics2D g, int x, int y, int dir, int pose) {
        Color b = new Color(0x8a5a3c), bd = new Color(0x5a3a28), f = new Color(0xe8c090);
        for (int i = 0; i < 7; i++) rect(g, x - dir * (6 + i), y - 10 - (int) (Math.sin(i * 0.7) * 3) - i / 2, 3, 3, bd);        // buntot
        Px.rect(g, x - 5, y - 4, 4, 4, bd); Px.rect(g, x + 1, y - 4, 4, 4, bd);
        Px.oval(g, x - 6, y - 17, 12, 15, bd); Px.oval(g, x - 5, y - 17, 10, 14, b); Px.oval(g, x - 3, y - 12, 6, 8, f);
        int ay = pose == 3 ? -22 : -13;
        rect(g, x - 9, y + ay, 3, 9, b); rect(g, x + 6, y + ay, 3, 9, b);
        Px.oval(g, x - 6, y - 28, 12, 11, bd); Px.oval(g, x - 5, y - 28, 10, 10, b);
        Px.oval(g, x - 9, y - 25, 4, 5, f); Px.oval(g, x + 5, y - 25, 4, 5, f);
        Px.oval(g, x - 4, y - 25, 8, 7, f);
        rect(g, x - 3, y - 24, 1, 2, K); rect(g, x + 2, y - 24, 1, 2, K);
        if (pose == 1 || pose == 3) { rect(g, x - 2, y - 20, 5, 1, K); rect(g, x - 3, y - 21, 1, 1, K); rect(g, x + 3, y - 21, 1, 1, K); }
        else if (pose == 2) { rect(g, x - 2, y - 20, 5, 1, K); rect(g, x + 2, y - 17, 1, 2, new Color(0x41a6f6)); }
        else rect(g, x - 1, y - 20, 3, 1, K);
    }

    static void leaf(Graphics2D g, int x, int y, int len, int dir, Color c) {
        for (int i = 0; i < len; i++) { int yy = y + (int) (i * i * 0.04) - i / 3; rect(g, x + dir * i, yy, 2, 3, i % 3 == 0 ? Px.dk(c, 0.2) : c); }
    }

    static void banana(Graphics2D g, int x, int y, int h, boolean fruit, boolean dead) {
        Color tr = dead ? new Color(0x8a7a4a) : new Color(0x9ad070), lf = dead ? new Color(0x8a6a34) : new Color(0x3a9a44);
        rect(g, x - 3, y - h, 6, h, Px.dk(tr, 0.2)); rect(g, x - 2, y - h, 4, h, tr); rect(g, x - 2, y - h, 1, h, Px.lt(tr, 0.3));
        for (int i = 0; i < h; i += 6) rect(g, x - 3, y - i, 6, 1, Px.dk(tr, 0.35));
        int dr = dead ? 5 : 0;
        for (int d = -1; d <= 1; d += 2) { leaf(g, x, y - h + dr, 22, d, lf); leaf(g, x, y - h - 4 + dr, 16, d, Px.lt(lf, 0.15)); }
        if (fruit) for (int i = 0; i < 5; i++) { Px.oval(g, x + 3 + i * 2, y - h + 6 + i * 2, 5, 9, new Color(0xe8b81a)); Px.oval(g, x + 4 + i * 2, y - h + 7 + i * 2, 3, 6, new Color(0xffe066)); }
    }

    static void toonFrame(Graphics2D g, int i, int t) {
        Color sky1 = new Color(0x6fc3f0), sky2 = new Color(0xd8f4ff);
        switch (i) {
            case 0: {
                toonBg(g, sky1, sky2, 70); sun(g, 134, 20, 8); cloud(g, 14, 14); cloud(g, 80, 24);
                pagong(g, 48, 90, 1, 1); matsing(g, 110, 92, -1, 1);
                Px.textC(g, "ANG PAGONG AT", 81, 7, 1, K); Px.textC(g, "ANG PAGONG AT", 80, 6, 1, WH);
                Px.textC(g, "ANG MATSING", 81, 17, 1, K); Px.textC(g, "ANG MATSING", 80, 16, 1, YELLOW);
                break;
            }
            case 1: {
                toonBg(g, sky1, sky2, 52);
                for (int y = 52; y < 78; y++) for (int x = 0; x < 160; x++) { double w = Math.sin(x / 6.0 + y / 3.0 + t * 0.05); rect(g, x, y, 1, 1, w > 0.7 ? new Color(0x9ad6ff) : lerp(new Color(0x2f86c8), new Color(0x4fb4e0), (y - 52) / 26.0)); }
                // lumulutang na saging
                rect(g, 62, 62, 40, 4, new Color(0x9ad070)); rect(g, 62, 62, 40, 1, new Color(0xc8f0a0)); leaf(g, 96, 62, 22, 1, new Color(0x3a9a44)); leaf(g, 96, 58, 16, 1, new Color(0x5ab060)); for (int k = 0; k < 4; k++) rect(g, 66 + k * 9, 66, 5, 1, new Color(255, 255, 255, 160));
                for (int y = 78; y < 100; y++) for (int x = 0; x < 160; x++) rect(g, x, y, 1, 1, Px.hash(x / 2, y / 2) % 5 == 0 ? new Color(0x3a8f40) : new Color(0x4aa347));
                pagong(g, 22, 94, 1, 0); matsing(g, 138, 96, -1, 0);
                Px.text(g, "!", 22, 62, 2, new Color(0xff5a5a)); Px.text(g, "!", 136, 62, 2, new Color(0xff5a5a));
                break;
            }
            case 2: {
                toonBg(g, sky1, sky2, 66); sun(g, 20, 20, 7); cloud(g, 60, 12);
                // pinutol na saging: ugat sa kaliwa, itaas sa kanan
                rect(g, 20, 80, 22, 6, new Color(0x9ad070)); rect(g, 20, 86, 22, 2, new Color(0x6a4a2a)); for (int k = 0; k < 5; k++) rect(g, 18 + k * 5, 88, 2, 5, new Color(0x6a4a2a));
                rect(g, 108, 80, 20, 5, new Color(0x9ad070)); leaf(g, 128, 80, 18, 1, new Color(0x3a9a44)); leaf(g, 108, 78, 14, -1, new Color(0x5ab060));
                pagong(g, 46, 94, 1, 2); matsing(g, 100, 96, -1, 1);
                Px.box(g, 70, 46, 74, 16, WH, K); Px.text(g, "AKIN ANG ITAAS!", 74, 51, 1, new Color(0xb13e53)); rect(g, 100, 62, 4, 4, WH);
                break;
            }
            case 3: {
                toonBg(g, sky1, sky2, 66); sun(g, 80, 14, 8); cloud(g, 10, 14); cloud(g, 120, 22);
                for (int x = 0; x < 160; x += 80) { Px.oval(g, x + 12, 80, 40, 14, new Color(0x6a4a2a)); Px.oval(g, x + 16, 80, 32, 10, new Color(0x8a6a44)); }
                rect(g, 30, 70, 5, 12, new Color(0x9ad070)); for (int k = 0; k < 4; k++) rect(g, 28 + k * 2, 82, 1, 3, new Color(0x6a4a2a));         // ugat
                rect(g, 110, 66, 3, 14, new Color(0xa8a050)); leaf(g, 112, 68, 10, 1, new Color(0x6a8a34));
                pagong(g, 52, 94, -1, 1); matsing(g, 134, 94, -1, 1);
                for (int k = 0; k < 5; k++) rect(g, 34 + k * 2 + (t / 4 + k) % 3, 58 + (t / 3 + k * 5) % 16, 1, 3, new Color(0x41a6f6));             // dilig
                Px.text(g, "TOK TOK", 112, 36, 1, K);
                break;
            }
            case 4: {
                toonBg(g, new Color(0xf0c068), new Color(0xfff0c0), 68); sun(g, 140, 14, 7); Px.text(g, "ILANG LINGGO", 40, 4, 1, K); Px.text(g, "ILANG LINGGO", 39, 3, 1, WH);
                banana(g, 46, 86, 46, true, false);
                rect(g, 118, 72, 3, 18, new Color(0x6a5a30)); leaf(g, 120, 74, 10, 1, new Color(0x8a6a34)); leaf(g, 118, 76, 8, -1, new Color(0x7a5a30));
                pagong(g, 78, 94, -1, 1); matsing(g, 132, 96, -1, 2);
                break;
            }
            case 5: {
                toonBg(g, sky1, sky2, 70); cloud(g, 16, 10); cloud(g, 112, 18);
                banana(g, 80, 92, 58, true, false);
                matsing(g, 100, 40, -1, 3);
                for (int k = 0; k < 4; k++) { int py = 50 + (t / 2 + k * 14) % 40; Px.oval(g, 106 + k * 5, py, 7, 3, new Color(0xe8c02a)); }
                pagong(g, 40, 94, 1, 2); Px.text(g, "!", 38, 66, 2, new Color(0xff5a5a));
                for (int k = 0; k < 6; k++) Px.oval(g, 70 + k * 4, 92 + (k % 2), 6, 3, new Color(0xd8b020));
                break;
            }
            case 6: {
                toonBg(g, sky1, sky2, 70); cloud(g, 10, 8);
                banana(g, 80, 92, 58, false, false);
                matsing(g, 96, 38, -1, 3);
                pagong(g, 44, 94, 1, 1);
                for (int k = -2; k <= 2; k++) { int tx = 80 + k * 9; g.setColor(new Color(0x8a8a9a)); g.fillPolygon(new int[]{tx - 3, tx + 3, tx}, new int[]{93, 93, 83 - (k % 2 == 0 ? 0 : 2)}, 3); g.setColor(new Color(0xd0d0e0)); g.fillPolygon(new int[]{tx - 1, tx + 1, tx}, new int[]{92, 92, 85}, 3); }
                Px.text(g, "TINIK!", 56, 70, 1, K);
                break;
            }
            default: {
                toonBg(g, sky1, sky2, 70); cloud(g, 120, 8);
                banana(g, 80, 92, 58, false, false);
                for (int k = -2; k <= 2; k++) { int tx = 80 + k * 9; g.setColor(new Color(0x8a8a9a)); g.fillPolygon(new int[]{tx - 3, tx + 3, tx}, new int[]{93, 93, 83}, 3); }
                int jy = Math.min(60, 20 + t / 2);
                matsing(g, 98, 96, -1, 2);
                Px.text(g, "ARAY!", 104, 60, 2, new Color(0xd9453b));
                for (int k = 0; k < 8; k++) { double an = k * Math.PI / 4; rect(g, 98 + (int) (Math.cos(an) * 16), 76 + (int) (Math.sin(an) * 12), 3, 3, YELLOW); }
                pagong(g, 40, 94, 1, 1); Px.text(g, "HA HA", 22, 62, 1, K);
                Px.textC(g, "WAKAS", 81, 5, 2, K); Px.textC(g, "WAKAS", 80, 4, 2, YELLOW);
                break;
            }
        }
    }

    // =====================================================================
    //  PAGLUBOG NG ARAW (160 x 90, 7 larawan)
    // =====================================================================
    static void sunsetFrame(Graphics2D g, int f, int t) {
        Color[] top = {new Color(0x5fb0e8), new Color(0x6aa0e0), new Color(0x7a8ad8), new Color(0x8a6ac8), new Color(0x6a4ab0), new Color(0x3a2a80), new Color(0x121648)};
        Color[] hor = {new Color(0xffe08a), new Color(0xffc060), new Color(0xff9a50), new Color(0xff7a4a), new Color(0xff5a5a), new Color(0xc0407a), new Color(0x5a2a7a)};
        int[] sunY = {22, 34, 45, 54, 60, 66, 99};
        int H = 60;
        for (int y = 0; y < H; y++) {
            double u = Math.pow(y / (double) H, 1.4), q = Math.floor(u * 7) / 7.0, fr = (u - q) * 7;
            boolean up = fr > 0.5 + (((y & 1) == 0) ? 0.18 : -0.18);
            rect(g, 0, y, 160, 1, lerp(top[f], hor[f], up ? q + 1 / 7.0 : q));
        }
        // mga ulap
        int[][] cl = {{10, 14, 40}, {90, 8, 50}, {50, 30, 36}, {120, 36, 30}};
        for (int[] c : cl) {
            int cx = c[0] + (int) (Math.sin(t * 0.01 + c[1]) * 2);
            Color lit = lerp(new Color(0xffffff), hor[f], 0.5 + f * 0.07), dark = lerp(top[f], new Color(0x2a1a50), 0.25 + f * 0.05);
            rect(g, cx, c[1], c[2], 3, dark); rect(g, cx + 4, c[1] - 2, c[2] - 12, 2, dark);
            rect(g, cx + 2, c[1] + 3, c[2] - 4, 1, lit);
        }
        // araw (naka-clip sa itaas ng abot-tanaw)
        Shape oc = g.getClip(); g.setClip(0, 0, 160, H);
        if (f < 6) {
            int sy = sunY[f];
            for (int r = 18; r > 8; r -= 3) { g.setColor(new Color(255, 230, 150, 18)); g.fillOval(80 - r - 8, sy - r, (r + 8) * 2, r * 2); }
            Px.oval(g, 80 - 9, sy - 9, 18, 18, new Color(0xfff2b0)); Px.oval(g, 80 - 8, sy - 8, 16, 16, new Color(0xffd35c)); Px.oval(g, 80 - 6, sy - 6, 9, 9, new Color(0xfff6c8));
        }
        g.setClip(oc);
        // abot-tanaw: isla
        for (int x = 108; x < 150; x++) { int hh = (int) (9 * Math.sin((x - 108) / 42.0 * Math.PI) + 2 * Math.sin(x / 3.0)); if (hh > 0) rect(g, x, H - hh, 1, hh, lerp(new Color(0x2a1a50), new Color(0x120a30), 0.4 + f * 0.08)); }
        // dagat
        for (int y = H; y < 90; y++) {
            double u = (y - H) / 30.0;
            for (int x = 0; x < 160; x++) {
                double w = Math.sin(x / 4.0 + y * 0.9 + t * 0.04) * 0.5 + 0.5;
                Color base = lerp(hor[f], new Color(0x14204a), Math.min(1, 0.35 + u * 0.8));
                rect(g, x, y, 1, 1, w > 0.82 ? lerp(base, new Color(0xfff2b0), f < 6 ? 0.45 : 0.15) : base);
            }
        }
        // sinag ng araw sa tubig
        if (f < 6) for (int y = H; y < 84; y++) { int ww = 5 + (y - H) / 2, off = (int) (Math.sin(y * 1.3 + t * 0.06) * 2); for (int x = 80 - ww + off; x < 80 + ww + off; x += 3) if (((x + y) & 1) == 0) rect(g, x, y, 2, 1, new Color(255, 240, 170, 170 - (y - H) * 4)); }
        // bangka sa malayo
        rect(g, 20, H + 3, 14, 2, new Color(0x1a1030)); rect(g, 26, H - 6, 1, 9, new Color(0x1a1030)); g.setColor(new Color(0x1a1030)); g.fillPolygon(new int[]{27, 27, 34}, new int[]{H - 6, H + 1, H + 1}, 3);
        // buhangin sa harap at mga silweta
        Color sil = new Color(0x120a24);
        for (int x = 0; x < 160; x++) { int sy = 80 + (int) (2 * Math.sin(x / 9.0)); rect(g, x, sy, 1, 90 - sy, lerp(new Color(0x3a2a40), sil, 0.5)); }
        int[] fx = {26, 48, 70, 92, 114, 136};
        for (int k = 0; k < 6; k++) {
            int x = fx[k];
            Px.oval(g, x - 8, 79, 16, 14, sil); Px.oval(g, x - 4, 71, 9, 9, sil);
            if (k == 0 || k == 3) { rect(g, x + 3, 74, 2, 9, sil); }                          // mahabang buhok (Khate, Cess)
            if (k == 2) { rect(g, x - 5, 69, 11, 3, sil); }                                    // sumbrero ng manlalaro
            if (k == 4) { rect(g, x - 5, 69, 10, 2, sil); }
        }
        // bituin
        if (f >= 5) for (int i = 0; i < 26; i++) { int sx = Px.hash(i, 3) % 160, sy = Px.hash(i, 9) % 36; if (f == 5 && sy > 22) continue; if ((t / 12 + i) % 6 != 0) rect(g, sx, sy, 1, 1, new Color(255, 255, 255, f == 5 ? 110 : 220)); }
        if (f == 6) { Px.oval(g, 126, 10, 12, 12, new Color(0xf6efc0)); Px.oval(g, 130, 8, 12, 12, new Color(0x121648)); }
    }

    // =====================================================================
    //  SIESTA  at  TULOG
    // =====================================================================
    static void nap(Graphics2D g, Chapter2 c) {
        BuhayBataVer2 gm = c.gm; int f = gm.frame;
        g.drawImage(gm.maps.get("house").bg, 0, 0, null);
        int breath = (f / 40) % 2;
        Art.lying(g, Art.look("player"), 96, 292, breath, "tulog", null, f);
        // bentilador
        int fan = (f / 3) % 4; rect(g, 600, 100, 28, 2, Px.DGRAY); rect(g, 612 - fan * 3, 94, 6 + fan * 6, 3, LGRAY); rect(g, 612, 96, 2, 14, Px.GRAY);
        double p = Px.clamp((c.clock - (15 * 60 + 30)) / 30.0, 0, 1);
        g.setColor(new Color(255, (int) (210 - 70 * p), (int) (120 - 50 * p), (int) (30 + 36 * p))); g.fillRect(0, 0, IW, IH);
        g.setColor(new Color(255, 230, 160, (int) (30 * (1 - p)))); g.fillPolygon(new int[]{420, 530, 590, 440}, new int[]{90, 90, 340, 340}, 4);
        gm.drawParts(g);
        Px.frame(g, IW / 2 - 70, 10, 140, 34, new Color(0x151a38), YELLOW);
        Px.textC(g, "SIESTA", IW / 2, 15, 1, YELLOW); Px.textC(g, c.formatClock(), IW / 2, 27, 2, WH);
        if (c.napStage == 2) { g.setColor(new Color(255, 255, 255, (int) (110 * Math.max(0, 1 - c.pt / 50.0)))); g.fillRect(0, 0, IW, IH); }
        for (int i = 0; i < 4; i++) { g.setColor(new Color(0, 0, 0, 60 - i * 14)); int t = 5; g.fillRect(i * t, i * t, IW - 2 * i * t, t); g.fillRect(i * t, IH - (i + 1) * t, IW - 2 * i * t, t); }
    }

    static void sleep(Graphics2D g, Chapter2 c) {
        BuhayBataVer2 gm = c.gm; int f = gm.frame;
        g.drawImage(gm.maps.get("house").bg, 0, 0, null);
        g.setColor(new Color(6, 10, 44, 175)); g.fillRect(0, 0, IW, IH);
        // sinag ng buwan sa bintana
        g.setColor(new Color(190, 210, 255, 34)); g.fillPolygon(new int[]{426, 524, 500, 280}, new int[]{26, 26, 340, 340}, 4);
        Art.lying(g, Art.look("player"), 96, 292, (f / 45) % 2, "tulog", null, f);
        Maps.glowDisc(g, 96, 292, 70, new Color(200, 220, 255), 26);
        for (int i = 0; i < 14; i++) {
            double fx = 430 + Px.hash(i, 3) % 100 + Math.sin(f * 0.02 + i) * 18, fy = 40 + Px.hash(i, 7) % 60 + Math.cos(f * 0.023 + i * 2) * 14;
            if ((f / 14 + i) % 4 != 0) { Maps.glowDisc(g, (int) fx, (int) fy, 8, new Color(0xe8ff70), 90); rect(g, (int) fx, (int) fy, 2, 2, new Color(0xffffc0)); }
        }
        if (f % 80 == 20) gm.spawnText("Z", 120 + gm.rnd.nextInt(10), 262, 0.2, -0.4, 90, 2, WH);
        gm.drawParts(g);
        for (int i = 0; i < 4; i++) { g.setColor(new Color(0, 0, 0, 70 - i * 16)); int t = 5; g.fillRect(i * t, i * t, IW - 2 * i * t, t); g.fillRect(i * t, IH - (i + 1) * t, IW - 2 * i * t, t); }
    }

    // =====================================================================
    //  KATAPUSAN NG KABANATA 2
    // =====================================================================
    static void endCard(Graphics2D g, Chapter2 c) {
        BuhayBataVer2 gm = c.gm; int pt = c.pt, f = gm.frame;
        for (int y = 0; y < IH; y += 4) rect(g, 0, y, IW, 4, lerp(new Color(0x070a22), new Color(0x2a1a50), y / (double) IH));
        for (int i = 0; i < 80; i++) { int sx = Px.hash(i, 3) % IW, sy = Px.hash(i, 5) % 220; if ((f / 14 + i) % 5 != 0) rect(g, sx, sy, 2, 2, new Color(255, 255, 255, 150)); }
        for (int i = 0; i < 22; i++) {
            double fx = (Px.hash(i, 11) % IW + Math.sin(f * 0.01 + i) * 30), fy = 100 + Px.hash(i, 13) % 230 + Math.cos(f * 0.013 + i) * 20;
            if ((f / 12 + i) % 4 != 0) { Maps.glowDisc(g, (int) fx, (int) fy, 9, new Color(0xe8ff70), 90); rect(g, (int) fx, (int) fy, 2, 2, new Color(0xffffc0)); }
        }
        int ty = (int) Px.lerp(-30, 26, Px.bounceOut(Px.clamp(pt / 55.0, 0, 1)));
        Px.textC(g, "KATAPUSAN NG", IW / 2 + 2, ty + 2, 2, K); Px.textC(g, "KATAPUSAN NG", IW / 2, ty, 2, WH);
        Px.textC(g, "KABANATA 2", IW / 2 + 3, ty + 22, 4, K); Px.textC(g, "KABANATA 2", IW / 2, ty + 20, 4, YELLOW);
        if (pt > 60) {
            Px.frame(g, 140, 96, 360, 140, new Color(0x151a38), YELLOW);
            Px.textC(g, "BUOD NG HAPON AT GABI", IW / 2, 106, 1, YELLOW);
            String[] ln = {
                (c.doneToon ? "` " : "- ") + "CARTOONS SA BAHAY NI KHATE",
                (c.doneKite ? "` " : "- ") + "SARANGGOLA SA HANGIN",
                "` PAGLUBOG NG ARAW SA DAGAT",
                (c.heardGuitar ? "` " : "- ") + "GITARA SA TABING-DAGAT",
                "` KUWENTO NI LOLO JHOLO" + (c.horrorFails > 0 ? "  (" + c.horrorFails + " BESES NAHULI)" : "  (WALANG NAHULI!)")
            };
            for (int i = 0; i < ln.length; i++) Px.text(g, ln[i], 160, 126 + i * 15, 1, ln[i].startsWith("`") ? Px.LIME : LGRAY);
        }
        if (pt > 110) {
            Px.textC(g, "ABANGAN ANG SUSUNOD NA KABANATA!", IW / 2, 262, 1, new Color(0xcdeeff));
            Px.textC(g, "SALAMAT SA PAGSUBAYBAY, " + gm.playerName + "!", IW / 2, 278, 1, YELLOW);
            if ((f / 30) % 2 == 0) Px.textC(g, "PINDUTIN ANG ENTER", IW / 2, 310, 1, WH);
        }
    }

    // =====================================================================
    //  GABI SA DAGAT: ilaw, alitaptap, apoy
    // =====================================================================
    static void nightOverlay(Graphics2D g, Chapter2 c, int cx, int cy) {
        BuhayBataVer2 gm = c.gm; int f = gm.frame;
        g.setColor(new Color(8, 12, 52, 140)); g.fillRect(0, 0, IW, IH);
        // buwan: malamig na ilaw sa itaas
        g.setColor(new Color(150, 180, 255, 18)); g.fillRect(0, 0, IW, IH);
        // apoy ng gitara (kaliwa) at gasera ni Lolo Jholo (kanan)
        double[][] lights = {{332, 468, 120, 0}, {912, 470, 100, 1}};
        for (double[] L : lights) {
            int sx = (int) L[0] - cx, sy = (int) L[1] - cy;
            if (sx < -160 || sx > IW + 160 || sy < -160 || sy > IH + 160) continue;
            double fl = 0.8 + 0.2 * Math.sin(f * 0.3 + L[0]) + (f % 53 < 2 ? -0.2 : 0);
            Maps.glowDisc(g, sx, sy, (int) L[2], new Color(255, 170, 70), (int) (92 * fl));
            if (L[3] == 0) {
                rect(g, sx - 9, sy + 2, 18, 4, new Color(0x5a3a28)); rect(g, sx - 7, sy, 14, 3, new Color(0x7a5230));
                int h = 8 + (int) (Math.sin(f * 0.4) * 2) + (f / 3 % 3);
                g.setColor(new Color(0xe8602c)); g.fillPolygon(new int[]{sx - 6, sx, sx + 6}, new int[]{sy + 1, sy - h - 4, sy + 1}, 3);
                g.setColor(new Color(0xffcd75)); g.fillPolygon(new int[]{sx - 3, sx, sx + 3}, new int[]{sy + 1, sy - h, sy + 1}, 3);
                if (f % 5 == 0) gm.spawn(cx + sx + gm.rnd.nextInt(7) - 3, cy + sy - h - 4, (gm.rnd.nextDouble() - 0.5) * 0.4, -0.7, 0, 22, 2, new Color(0xffcd75));
            } else {
                Px.box(g, sx - 5, sy - 3, 10, 10, new Color(0x3a3a46), K); rect(g, sx - 3, sy - 14, 6, 11, new Color(255, 230, 150, 210)); rect(g, sx - 1, sy - 11, 2, 6, WH); rect(g, sx - 4, sy - 16, 8, 2, K);
            }
        }
        // alitaptap
        for (int i = 0; i < c.fly.length; i++) {
            double[] d = c.fly[i];
            double fx = d[0] + Math.sin(f * 0.011 * d[3] + d[2]) * 46 - cx, fy = d[1] + Math.cos(f * 0.014 * d[3] + d[2] * 1.3) * 34 - cy;
            if (fx < -20 || fx > IW + 20 || fy < -20 || fy > IH + 20) continue;
            double bl = Math.sin(f * 0.05 * d[3] + d[2] * 3);
            if (bl > -0.2) { int al = (int) (60 + 90 * Math.min(1, bl + 0.4)); Maps.glowDisc(g, (int) fx, (int) fy, 9, new Color(0xe8ff70), al); rect(g, (int) fx, (int) fy, 2, 2, new Color(0xffffc8)); }
        }
        // nota ng gitara
        for (double[] n : c.notes) {
            double al = Math.min(1, (n[3] - n[2]) / 40.0);
            int x = (int) n[0] - cx, y = (int) n[1] - cy; Color col = new Color(255, 240, 170, (int) (230 * al));
            rect(g, x, y, 3, 2, col); rect(g, x + 2, y - 7, 1, 8, col); if (n[4] > 0) { rect(g, x + 3, y - 7, 3, 1, col); rect(g, x + 5, y - 6, 1, 2, col); }
        }
        gm.drawParts(g);
        // vignette
        for (int i = 0; i < 4; i++) { g.setColor(new Color(0, 0, 0, 60 - i * 14)); int t = 5; g.fillRect(i * t, i * t, IW - 2 * i * t, t); g.fillRect(i * t, IH - (i + 1) * t, IW - 2 * i * t, t); g.fillRect(i * t, i * t + t, t, IH - 2 * i * t - 2 * t); g.fillRect(IW - (i + 1) * t, i * t + t, t, IH - 2 * i * t - 2 * t); }
        if (c.songStarted && !c.songTrack.isEmpty()) { Px.frame(g, IW / 2 - 110, 40, 220, 16, new Color(0x151a38), YELLOW); Px.textC(g, "NGAYON: " + c.songName, IW / 2, 45, 1, WH); }
    }
}
