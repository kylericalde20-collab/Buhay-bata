import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** MGA ANIMATED NA EKSENA (paglubog ng araw, dalampasigan, gabi, palayan). Ginagamit ng Login (Swing) at ng ExportAssets (para sa Godot). */
final class Scenes {
    static final int IW = 640, IH = 360;
    int t;
    static final double[] KSP = {0.95, 0.80, 0.70, 0.88, 0.62}, KOFF = {0, 70, 135, 300, 365};
    /** false = walang mga bagay na gumagalaw/nakadikit (ulap, saranggola, ibon) -- para sa Godot na maglalagay ng sarili */
    boolean dyn = true;

    double kidX(int k) { return ((t * KSP[k] + KOFF[k]) % (IW + 140)) - 70; }
    double kidFeet(int k) { return 326 + (k % 3) * 9; }

    void scene(Graphics2D g, int k) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        switch (k) { case 0: sceneSunsetKites(g); break; case 1: sceneBeach(g); break; case 2: sceneNight(g); break; default: sceneRice(g); }
    }

    void sky(Graphics2D g, int top, int mid, int bot) {
        g.setPaint(new LinearGradientPaint(0, 0, 0, IH, new float[]{0f, 0.6f, 1f}, new Color[]{new Color(top), new Color(mid), new Color(bot)}));
        g.fillRect(0, 0, IW, IH);
    }

    void sun(Graphics2D g, int cx, int cy, int r, int rgb) {
        for (int k = 3; k >= 0; k--) { g.setColor(new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, k == 0 ? 235 : 30 + (3 - k) * 20)); int rr = r + k * 22; g.fillOval(cx - rr, cy - rr, rr * 2, rr * 2); }
    }

    void clouds(Graphics2D g, int alpha, int n) {
        if (!dyn) return;
        for (int k = 0; k < n; k++) {
            double sp = 0.12 + k * 0.05;
            int cx = (int) ((k * 140 + t * sp) % (IW + 200)) - 100, cy = 36 + (k * 53) % 150, w = 70 + (k * 29) % 50;
            g.setColor(new Color(255, 255, 255, alpha + k * 6));
            g.fillRoundRect(cx, cy, w, 14, 14, 14); g.fillRoundRect(cx + w / 5, cy - 9, w / 2, 16, 16, 16); g.fillRoundRect(cx + w / 2, cy - 4, w / 3, 12, 12, 12);
        }
    }

    void hills(Graphics2D g, int base0, int[] cols) {
        for (int L = 0; L < cols.length; L++) {
            int base = base0 + L * 26;
            java.awt.geom.Path2D.Double p = new java.awt.geom.Path2D.Double(); p.moveTo(0, IH);
            for (int x = 0; x <= IW; x += 8) p.lineTo(x, base + Math.sin(x * 0.012 + L * 2.1) * (10 + L * 4) + Math.sin(x * 0.03 + L) * 3);
            p.lineTo(IW, IH); p.closePath();
            g.setColor(new Color(cols[L])); g.fill(p);
        }
    }

    void birds(Graphics2D g, int n, int y0, Color c) {
        if (!dyn) return;
        g.setColor(c); g.setStroke(new BasicStroke(1.4f));
        for (int k = 0; k < n; k++) {
            double x = ((t * (0.5 + k * 0.08) + k * 97) % (IW + 80)) - 40, y = y0 + (k % 3) * 16 + Math.sin(t * 0.02 + k) * 6;
            int fl = (int) (Math.sin(t * 0.18 + k * 1.7) * 4);
            g.drawLine((int) x - 6, (int) y - fl, (int) x, (int) y + 2); g.drawLine((int) x, (int) y + 2, (int) x + 6, (int) y - fl);
        }
        g.setStroke(new BasicStroke(1f));
    }

    // 1) CINEMATIC: paglubog ng araw sa dalampasigan, mga batang tumatakbo, saranggola
    void sceneSunsetKites(Graphics2D g) {
        int hz = 214;
        g.setPaint(new LinearGradientPaint(0, 0, 0, hz, new float[]{0f, 0.35f, 0.7f, 0.9f, 1f},
            new Color[]{new Color(0x14123a), new Color(0x3d2a6e), new Color(0xa6486e), new Color(0xff7a4a), new Color(0xffc070)}));
        g.fillRect(0, 0, IW, hz + 1);
        // sinag at liwanag ng araw
        double sx = 470, sy = hz - 2;
        for (int r = 0; r < 9; r++) {
            double a = -Math.PI + 0.12 + r * (Math.PI - 0.24) / 8 + Math.sin(t * 0.004 + r) * 0.03;
            g.setColor(new Color(255, 190, 110, 20));
            g.fillPolygon(new int[]{(int) sx, (int) (sx + Math.cos(a - 0.05) * 700), (int) (sx + Math.cos(a + 0.05) * 700)}, new int[]{(int) sy, (int) (sy + Math.sin(a - 0.05) * 700), (int) (sy + Math.sin(a + 0.05) * 700)}, 3);
        }
        g.setPaint(new RadialGradientPaint(new Point((int) sx, (int) sy), 190, new float[]{0f, 0.25f, 1f}, new Color[]{new Color(255, 225, 150, 210), new Color(255, 150, 80, 90), new Color(255, 100, 60, 0)}));
        g.fillOval((int) sx - 190, (int) sy - 190, 380, 380);
        // mga guhit-ulap na may liwanag sa ilalim
        for (int k = 0; k < 9; k++) {
            double cx = ((k * 97 + t * (0.08 + (k % 3) * 0.05)) % (IW + 260)) - 130, cy = 40 + k * 17 + (k % 2) * 8, w = 120 + (k * 41) % 110;
            g.setColor(new Color(0x2a1c4a, false)); g.setColor(new Color(60, 36, 92, 150)); g.fillOval((int) cx, (int) cy, (int) w, 9 + k % 3 * 3);
            g.setColor(new Color(255, 150 + k * 6, 100, 110)); g.fillOval((int) cx + 6, (int) cy + 5 + k % 3, (int) w - 14, 3 + k % 2);
        }
        g.setColor(new Color(255, 120, 70, 70)); g.fillRect(0, hz - 34, IW, 3); g.setColor(new Color(255, 200, 130, 55)); g.fillRect(0, hz - 18, IW, 2);
        // araw
        g.setColor(new Color(0xfff2c8)); g.fillArc((int) sx - 26, (int) sy - 26, 52, 52, 0, 180);
        g.setColor(new Color(255, 245, 210, 120)); g.fillOval((int) sx - 34, (int) sy - 34, 68, 68);
        // malalayong isla sa hamog
        g.setColor(new Color(0x7a4a82)); g.fillPolygon(new int[]{40, 90, 130, 190, 230}, new int[]{hz, hz - 20, hz - 11, hz - 24, hz}, 5);
        g.setColor(new Color(0x8a5688)); g.fillPolygon(new int[]{330, 380, 430, 460}, new int[]{hz, hz - 13, hz - 8, hz}, 4);
        // dagat
        g.setPaint(new LinearGradientPaint(0, hz, 0, 300, new float[]{0f, 1f}, new Color[]{new Color(0xe0805a), new Color(0x4a2f6a)}));
        g.fillRect(0, hz, IW, 90);
        for (int r = 0; r < 14; r++) {   // landas ng kislap ng araw
            double f = (r + 1) / 14.0; int y = hz + 2 + r * 6, wd = (int) (24 + f * 120);
            for (int k = 0; k < 7; k++) {
                double w = Math.sin(t * 0.05 + k * 2.1 + r * 1.7);
                if (w > 0.1) { int x = (int) (sx + (Math.sin(k * 1.9 + r) * 0.5) * wd); g.setColor(new Color(255, 232, 170, (int) (70 + 150 * w * (1 - f * 0.4)))); g.fillRect(x - 6 - r / 2, y, 8 + r, 1 + (r > 7 ? 1 : 0)); }
            }
        }
        for (int r = 0; r < 8; r++) { g.setColor(new Color(40, 20, 70, 50)); int y = hz + 8 + r * 11; for (int x = -20; x < IW; x += 36) g.fillRect(x + (int) ((t * 0.3 + r * 9) % 36), y, 14 + r, 1); }
        // buhangin: basang buhangin na sumasalamin sa langit
        g.setPaint(new LinearGradientPaint(0, 296, 0, IH, new float[]{0f, 0.35f, 1f}, new Color[]{new Color(0xc87a62), new Color(0x7a4a5a), new Color(0x2c1c3a)}));
        java.awt.geom.Path2D.Double sd = new java.awt.geom.Path2D.Double(); sd.moveTo(0, IH);
        for (int x = 0; x <= IW; x += 8) sd.lineTo(x, 298 + Math.sin(x * 0.011 + 0.6) * 4);
        sd.lineTo(IW, IH); sd.closePath(); g.fill(sd);
        g.setColor(new Color(255, 210, 150, 60)); g.fillOval((int) sx - 90, 306, 180, 14);
        double tide = Math.sin(t * 0.025) * 5;
        for (int k = 0; k < 2; k++) {
            java.awt.geom.Path2D.Double f = new java.awt.geom.Path2D.Double(); f.moveTo(0, 300);
            for (int x = 0; x <= IW; x += 8) f.lineTo(x, 301 + tide + k * 3 + Math.sin(x * 0.03 + t * 0.05 + k) * 2);
            g.setColor(new Color(255, 235, 215, k == 0 ? 170 : 80)); g.setStroke(new BasicStroke(k == 0 ? 2.5f : 1.5f)); g.draw(f);
        }
        g.setStroke(new BasicStroke(1f));
        birds(g, 6, 70, new Color(30, 16, 50, 210));
        // bangka sa malayo
        double bx = 190 + Math.sin(t * 0.003) * 40;
        g.setColor(new Color(0x1c1030)); g.fillPolygon(new int[]{(int) bx - 14, (int) bx + 14, (int) bx + 9, (int) bx - 9}, new int[]{hz + 8, hz + 8, hz + 12, hz + 12}, 4);
        g.drawLine((int) bx - 24, hz + 12, (int) bx + 24, hz + 12); g.fillPolygon(new int[]{(int) bx - 1, (int) bx - 1, (int) bx + 10}, new int[]{hz - 8, hz + 8, hz + 8}, 3);
        if (!dyn) { palm(g, 18, 372, 232, 1.0, -1); palm(g, 612, 372, 250, 0.85, 1); return; }
        double leadX = kidX(0), leadY = 346 - 44;
        double kx = leadX + 85 + Math.sin(t * 0.03) * 10, ky = 150 + Math.cos(t * 0.021) * 10;
        kiteFlyAt(g, kx, ky, leadX + 8, leadY, 1.5, 0xff5c6c, 0xffcd75, t * 0.02);
        kiteFlyAt(g, 90 + Math.sin(t * 0.017) * 12, 96 + Math.cos(t * 0.013) * 8, 20, IH + 4, 0.9, 0x41a6f6, 0xffffff, t * 0.02 + 2);
        // puno ng niyog (kuwadro)
        palm(g, 18, 372, 232, 1.0, -1); palm(g, 612, 372, 250, 0.85, 1);
    }

    void palm(Graphics2D g, int x, int baseY, int topY, double sc, int lean) {
        Color c = new Color(0x120a22); g.setColor(c); g.setStroke(new BasicStroke(6f * (float) sc, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double tx = x + lean * 34 * sc;
        g.draw(new java.awt.geom.QuadCurve2D.Double(x, baseY, x + lean * 4, (baseY + topY) / 2.0, tx, topY));
        g.setStroke(new BasicStroke(3.2f * (float) sc, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int k = 0; k < 8; k++) {
            double a = -Math.PI + k * Math.PI / 7 + Math.sin(t * 0.025 + k * 0.9) * 0.06, L = (52 + (k % 2) * 10) * sc;
            g.draw(new java.awt.geom.QuadCurve2D.Double(tx, topY, tx + Math.cos(a) * L * 0.55, topY + Math.sin(a) * L * 0.5 - 14 * sc, tx + Math.cos(a) * L, topY + Math.sin(a) * L * 0.3 + 26 * sc));
        }
        g.fillOval((int) tx - 5, (int) topY - 2, 7, 7); g.fillOval((int) tx + 1, (int) topY, 7, 7);
        g.setStroke(new BasicStroke(1f));
    }

    // 2) dalampasigan: alon, bangka, puno ng niyog, gaviota
    void sceneBeach(Graphics2D g) {
        sky(g, 0x4aa3df, 0xbfe6f0, 0xffe2b0);
        sun(g, 130, 150, 22, 0xfffbe0);
        clouds(g, 110, 5);
        birds(g, 6, 70, new Color(255, 255, 255, 230));
        int hz = 190;
        g.setPaint(new GradientPaint(0, hz, new Color(0x3fb8c8), 0, 300, new Color(0x1c7fa8))); g.fillRect(0, hz, IW, 130);
        for (int r = 0; r < 9; r++) {   // kislap ng dagat
            int y = hz + 6 + r * 11;
            for (int x = 0; x < IW; x += 24) {
                double w = Math.sin(t * 0.04 + x * 0.05 + r * 1.3);
                if (w > 0.55) { g.setColor(new Color(255, 255, 255, (int) (60 + 90 * w * (r + 1) / 9))); g.fillRect((x + (r * 13) % 24), y + (int) (Math.sin(t * 0.03 + x) * 2), 8 + r, 1); }
            }
        }
        g.setColor(new Color(255, 240, 200, 90)); g.fillRect(100, hz + 2, 60, 2); g.fillRect(110, hz + 10, 40, 2); g.fillRect(118, hz + 20, 24, 2);
        // bangka
        double bx = 250 + Math.sin(t * 0.004) * 120, by = hz + 10 + Math.sin(t * 0.05) * 2;
        AffineTransform o = g.getTransform(); g.rotate(Math.sin(t * 0.05) * 0.04, bx, by);
        g.setColor(new Color(0x5a3a1a)); g.fillPolygon(new int[]{(int) bx - 24, (int) bx + 24, (int) bx + 16, (int) bx - 16}, new int[]{(int) by, (int) by, (int) by + 8, (int) by + 8}, 4);
        g.setColor(new Color(0xf5f0e0)); g.fillPolygon(new int[]{(int) bx - 2, (int) bx - 2, (int) bx + 16}, new int[]{(int) by - 26, (int) by - 1, (int) by - 1}, 3);
        g.setColor(new Color(0x5a3a1a)); g.drawLine((int) bx - 2, (int) by - 28, (int) bx - 2, (int) by); g.drawLine((int) bx - 34, (int) by + 6, (int) bx + 34, (int) by + 6);
        g.setTransform(o);
        // buhangin
        java.awt.geom.Path2D.Double sand = new java.awt.geom.Path2D.Double(); sand.moveTo(0, IH);
        for (int x = 0; x <= IW; x += 8) sand.lineTo(x, 292 + Math.sin(x * 0.01 + 1) * 8 - x * 0.02);
        sand.lineTo(IW, IH); sand.closePath();
        g.setColor(new Color(0xf0d596)); g.fill(sand);
        // bula ng alon (labas-pasok)
        double tide = Math.sin(t * 0.03) * 8;
        for (int k = 0; k < 2; k++) {
            java.awt.geom.Path2D.Double f = new java.awt.geom.Path2D.Double(); f.moveTo(0, 300 + tide - k * 5);
            for (int x = 0; x <= IW; x += 8) f.lineTo(x, 288 + tide + Math.sin(x * 0.03 + t * 0.05) * 3 + 6 - k * 5 - x * 0.02);
            g.setColor(new Color(255, 255, 255, k == 0 ? 190 : 100)); g.setStroke(new BasicStroke(k == 0 ? 3f : 2f)); g.draw(f);
        }
        g.setStroke(new BasicStroke(1f));
        // puno ng niyog
        int tx = 560;
        g.setColor(new Color(0x6a4422)); g.setStroke(new BasicStroke(5f)); g.draw(new java.awt.geom.QuadCurve2D.Double(tx, 330, tx - 14, 270, tx + 6, 205));
        g.setStroke(new BasicStroke(3f)); g.setColor(new Color(0x2f8f4a));
        for (int k = 0; k < 6; k++) { double a = -Math.PI + k * Math.PI / 5 + Math.sin(t * 0.03 + k) * 0.07; g.draw(new java.awt.geom.QuadCurve2D.Double(tx + 6, 205, tx + 6 + Math.cos(a) * 24, 205 + Math.sin(a) * 18 - 10, tx + 6 + Math.cos(a) * 46, 205 + Math.sin(a) * 10 + 18)); }
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(0x4a2f18)); g.fillOval(tx + 2, 207, 6, 6); g.fillOval(tx + 8, 208, 6, 6);
        // alimasag
        double cxx = 90 + ((t * 0.3) % 160), cyy = 322;
        g.setColor(new Color(0xe0553b)); g.fillOval((int) cxx, (int) cyy, 12, 8);
        g.drawLine((int) cxx - 3, (int) cyy + 3, (int) cxx, (int) cyy + 5); g.drawLine((int) cxx + 12, (int) cyy + 5, (int) cxx + 15, (int) cyy + 3);
        g.fillOval((int) cxx - 4, (int) cyy - 2 + (int) (Math.sin(t * 0.3) * 2), 4, 4); g.fillOval((int) cxx + 12, (int) cyy - 2 - (int) (Math.sin(t * 0.3) * 2), 4, 4);
    }

    // 3) gabi: bituin, buwan, alitaptap, parol na lumilipad
    void sceneNight(Graphics2D g) {
        sky(g, 0x0a1030, 0x1c2c5c, 0x3a4a7a);
        for (int k = 0; k < 70; k++) {
            int x = Math.abs(Px.hash(k, 3)) % IW, y = Math.abs(Px.hash(k, 9)) % 240;
            int a = (int) (110 + 120 * Math.sin(t * 0.04 + k * 1.9));
            g.setColor(new Color(255, 255, 255, Math.max(30, Math.min(255, a)))); g.fillRect(x, y, k % 5 == 0 ? 2 : 1, k % 5 == 0 ? 2 : 1);
        }
        g.setColor(new Color(255, 250, 220, 40)); g.fillOval(548, 20, 80, 80);
        g.setColor(new Color(0xfff6d8)); g.fillOval(565, 37, 46, 46);
        g.setColor(new Color(0xe6dcb8)); g.fillOval(578, 48, 9, 9); g.fillOval(594, 61, 6, 6);
        int sp = (t % 420);
        if (sp < 40) { g.setColor(new Color(255, 255, 255, 220 - sp * 5)); g.drawLine(60 + sp * 6, 30 + sp * 2, 40 + sp * 6, 22 + sp * 2); }
        hills(g, 280, new int[]{0x1c2850, 0x141c3c, 0x0c1228});
        // bahay kubo
        g.setColor(new Color(0x080c1a)); g.fillRect(70, 292, 4, 18); g.fillRect(112, 292, 4, 18); g.fillRect(64, 270, 58, 24);
        g.fillPolygon(new int[]{56, 93, 130}, new int[]{272, 240, 272}, 3);
        g.setColor(new Color(255, 200, 100, (int) (200 + 40 * Math.sin(t * 0.08)))); g.fillRect(84, 276, 14, 14);
        g.setColor(new Color(255, 200, 100, 40)); g.fillOval(60, 262, 66, 44);
        // parol / lantern
        for (int k = 0; dyn && k < 5; k++) {
            double y = IH + 20 - ((t * 0.35 + k * 90) % (IH + 60)), x = 200 + k * 85 + Math.sin(t * 0.02 + k * 2) * 18;
            g.setColor(new Color(255, 190, 90, 60)); g.fillOval((int) x - 12, (int) y - 12, 24, 24);
            g.setColor(new Color(255, 170, 70, 235)); g.fillRoundRect((int) x - 5, (int) y - 7, 10, 14, 4, 4);
            g.setColor(new Color(255, 240, 160)); g.fillRect((int) x - 2, (int) y - 3, 4, 6);
        }
        // alitaptap
        for (int k = 0; dyn && k < 26; k++) {
            double x = (Math.abs(Px.hash(k, 5)) % IW + Math.sin(t * 0.01 * (1 + k % 3) + k) * 30 + IW) % IW, y = 230 + Math.abs(Px.hash(k, 7)) % 110 + Math.cos(t * 0.013 * (1 + k % 4) + k) * 14;
            int a = (int) (130 + 120 * Math.sin(t * 0.06 + k * 2.3));
            g.setColor(new Color(220, 255, 120, Math.max(10, Math.min(90, a / 3)))); g.fillOval((int) x - 5, (int) y - 5, 11, 11);
            g.setColor(new Color(240, 255, 160, Math.max(40, Math.min(255, a)))); g.fillRect((int) x, (int) y, 2, 2);
        }
    }

    // 4) umaga sa palayan: hagdan-hagdang taniman, hangin, paru-paro
    void sceneRice(Graphics2D g) {
        sky(g, 0x7ec8ea, 0xdff2d8, 0xfff2b8);
        sun(g, 320, 140, 20, 0xfffbe6);
        for (int r = 0; r < 12; r++) {   // sinag
            double a = r * Math.PI / 6 + t * 0.002; g.setColor(new Color(255, 250, 210, 30));
            g.fillPolygon(new int[]{320, 320 + (int) (Math.cos(a - 0.05) * 500), 320 + (int) (Math.cos(a + 0.05) * 500)}, new int[]{140, 140 + (int) (Math.sin(a - 0.05) * 500), 140 + (int) (Math.sin(a + 0.05) * 500)}, 3);
        }
        clouds(g, 150, 5);
        g.setColor(new Color(0x7a9ec0)); g.fillPolygon(new int[]{0, 120, 230, 330, 0}, new int[]{220, 130, 175, 220, 220}, 5);
        g.setColor(new Color(0x6a8eb0)); g.fillPolygon(new int[]{250, 420, 520, 640, 640}, new int[]{220, 120, 170, 140, 220}, 5);
        birds(g, 7, 60, new Color(60, 70, 90, 210));
        Color[] gr = {new Color(0x9ccb4a), new Color(0x7ab83e), new Color(0x5aa43a), new Color(0x438e34)};
        for (int L = 0; L < 4; L++) {
            int base = 215 + L * 34;
            java.awt.geom.Path2D.Double p = new java.awt.geom.Path2D.Double(); p.moveTo(0, IH);
            for (int x = 0; x <= IW; x += 8) p.lineTo(x, base + Math.sin(x * 0.014 + L * 1.7) * (8 + L * 3));
            p.lineTo(IW, IH); p.closePath(); g.setColor(gr[L]); g.fill(p);
            for (int x = 0; x < IW; x += 6) {   // alon ng palay sa hangin
                double y = base + Math.sin(x * 0.014 + L * 1.7) * (8 + L * 3) + 6, w = Math.sin(t * 0.05 + x * 0.06 + L);
                g.setColor(new Color(Px.lt(gr[L], 0.18).getRGB())); g.drawLine(x, (int) y, x + (int) (w * 2), (int) y - 5 - L);
            }
        }
        for (int k = 0; dyn && k < 6; k++) {   // paru-paro
            double x = (k * 110 + t * 0.4 + Math.sin(t * 0.05 + k) * 20) % (IW + 40) - 20, y = 200 + (k * 37) % 120 + Math.sin(t * 0.07 + k * 2) * 14;
            int fl = (int) (Math.abs(Math.sin(t * 0.3 + k)) * 5) + 1;
            g.setColor(new Color(k % 2 == 0 ? 0xffcd75 : 0xe8689a));
            g.fillOval((int) x - fl, (int) y - 3, fl, 6); g.fillOval((int) x + 1, (int) y - 3, fl, 6);
        }
    }

    void kiteFlyAt(Graphics2D g, double ax, double ay, double hx, double hy, double sc, int body, int accent, double ph) {
        double ang = Math.sin(ph * 0.8) * 0.22;
        g.setStroke(new BasicStroke(1f)); g.setColor(new Color(255, 240, 220, 190));
        java.awt.geom.Path2D.Double s2 = new java.awt.geom.Path2D.Double(); s2.moveTo(ax, ay + 18 * sc);
        s2.quadTo((ax + hx) / 2 + Math.sin(ph) * 14, (ay + hy) / 2 + 24, hx, hy); g.draw(s2);
        g.setColor(new Color(255, 255, 255, 210));
        java.awt.geom.Path2D.Double tl = new java.awt.geom.Path2D.Double(); tl.moveTo(ax, ay + 20 * sc);
        for (int k = 1; k <= 9; k++) { double px = ax + Math.sin(ph * 1.6 - k * 0.7) * 10 * sc, py = ay + (20 + k * 9) * sc; tl.lineTo(px, py); if (k % 2 == 0) { g.setColor(new Color(k % 4 == 0 ? accent : body)); g.fillRect((int) px - 3, (int) py - 2, 6, 4); g.setColor(new Color(255, 255, 255, 210)); } }
        g.draw(tl);
        AffineTransform o = g.getTransform();
        g.rotate(ang, ax, ay); g.translate(ax, ay); g.scale(sc, sc);
        int[] xs = {0, 16, 0, -16}, ys = {-26, -4, 22, -4};
        g.setColor(new Color(body)); g.fillPolygon(xs, ys, 4);
        g.setColor(new Color(accent)); g.fillPolygon(new int[]{0, 16, 0}, new int[]{-26, -4, -4}, 3); g.fillPolygon(new int[]{0, -16, 0}, new int[]{22, -4, -4}, 3);
        g.setColor(new Color(255, 255, 255, 220)); g.drawLine(0, -26, 0, 22); g.drawLine(-16, -4, 16, -4); g.drawPolygon(xs, ys, 4);
        g.setTransform(o);
    }

}
