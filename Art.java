import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/** Detailed pixel-art people and animals. */
final class Art {
    private Art() { }

    static class Look {
        Color skin, skinD, hair, hairD, hairL, top, topD, topL, bottom, bottomD, shoe, accent, apronC;
        int style, hat, pat; boolean apron, glasses, dress;
    }

    static final Map<String, Look> LOOKS = new HashMap<>();

    static Look mk(int skin, int hair, int top, int bottom, int style, int accent) {
        Look L = new Look();
        L.skin = new Color(skin);
        L.skinD = Px.lerpC(L.skin, new Color(0xa0502e), 0.32);
        L.hair = new Color(hair); L.hairD = Px.dk(L.hair, 0.4); L.hairL = Px.lt(L.hair, 0.28);
        L.top = new Color(top); L.topD = Px.dk(L.top, 0.3); L.topL = Px.lt(L.top, 0.25);
        L.bottom = new Color(bottom); L.bottomD = Px.dk(L.bottom, 0.3);
        L.shoe = new Color(0x4a3030); L.accent = new Color(accent); L.style = style;
        return L;
    }

    static {
        Look p = mk(0xf0b98a, 0x2b1d16, 0xd9453b, 0x2f3d73, 0, 0xe8c547); p.hat = 1;
        LOOKS.put("player", p);
        Look k = mk(0xf4c6a0, 0x1b1420, 0xe8689a, 0x7a3a8c, 1, 0xffd35c);
        LOOKS.put("khate", k);
        Look j = mk(0xd49a66, 0x1a1a22, 0xef7d57, 0x333c57, 3, 0xc0392b); j.hat = 2;
        LOOKS.put("joem", j);
        Look r = mk(0xf8d3b0, 0x6b4226, 0x38b764, 0x3b5dc9, 2, 0xff77a8);
        LOOKS.put("reina", r);
        Look c = mk(0xe3b184, 0x2a2230, 0xf2e6b0, 0x5a4a6a, 4, 0x8a6a4a); c.apron = true; c.apronC = new Color(0xd9534f); c.glasses = true; c.dress = true;
        LOOKS.put("cess", c);
        Look m = mk(0xe8b98a, 0x2f2020, 0xf6a7c1, 0xd98aa8, 5, 0xffffff); m.apron = true; m.apronC = new Color(0xf4f4f4); m.dress = true;
        LOOKS.put("kimberlee", m);
        LOOKS.put("kim", m);   // si Kim (nanay): may apron at bun
        Look ky = mk(0xe0a878, 0x2a1c14, 0x41a6f6, 0x4a5a3a, 0, 0x73eff7);
        LOOKS.put("kyle", ky);
        Look jo = mk(0xcf9560, 0x181414, 0xf2c94c, 0x2a3a5a, 3, 0x38b764);
        LOOKS.put("jose", jo);
        // --- mga bagong tauhan ng barangay
        Look lo = mk(0xd9a984, 0xcfcfcf, 0x9ac28a, 0x7a6a8a, 5, 0xffffff); lo.dress = true; lo.apron = true; lo.apronC = new Color(0xe8d8a8);
        LOOKS.put("lola", lo);
        Look lg = mk(0xc89060, 0xe8e8e8, 0xe8e8e0, 0x6a5a3a, 0, 0xc9a24f); lg.hat = 1;
        LOOKS.put("lolo", lg);
        Look gr = mk(0xf0c09a, 0x2a1a14, 0x3b8fd9, 0x2f3d73, 1, 0xffd35c);
        LOOKS.put("grace", gr);
        Look rg = mk(0xc88a5a, 0x1a1414, 0xf0f0f0, 0x3a3a46, 0, 0xd9453b); rg.hat = 2; rg.apron = true; rg.apronC = new Color(0xd9453b);
        LOOKS.put("reggie", rg);
        Look ne = mk(0xe3b184, 0x3a2418, 0xe86a8a, 0x5a4a6a, 5, 0xffffff); ne.dress = true; ne.apron = true; ne.apronC = new Color(0xf0f0f0);
        LOOKS.put("nena", ne);
        Look ba = mk(0xf2c8a0, 0x6b4226, 0x9a6ad9, 0x6a4a8a, 4, 0xffd35c); ba.dress = true;
        LOOKS.put("baby", ba);
        Look lr = mk(0xd9a070, 0x1a1a22, 0xf2c94c, 0x3b5dc9, 2, 0xe86a8a); lr.dress = true;
        LOOKS.put("lorna", lr);
        Look jy = mk(0xe8b890, 0x2a1c14, 0x38b764, 0x333c57, 1, 0xffffff);
        LOOKS.put("joy", jy);
        Look ru = mk(0xcf9560, 0x181414, 0x9a9a9a, 0x3a4a5a, 0, 0x73eff7);
        LOOKS.put("ruel", ru);
    }

    static Look look(String key) {
        Look l = LOOKS.get(key);
        return l != null ? l : LOOKS.get("player");
    }

    private static Color edge(Color c) { return Px.dk(c, 0.58); }

    // ---------------------------------------------------------------- face parts
    static void eyes(Graphics2D g, Look L, int x, int ey, String mood, boolean frontOnly, int s) {
        int[] ex = frontOnly ? new int[]{x - 4, x + 2} : new int[]{x + (s > 0 ? 1 : -3)};
        for (int e : ex) {
            switch (mood) {
                case "masaya":
                    Px.rect(g, e, ey + 1, 1, 1, Px.K); Px.rect(g, e + 1, ey, 1, 1, Px.K); Px.rect(g, e + 2, ey + 1, 1, 1, Px.K);
                    break;
                case "tulog":
                    Px.rect(g, e, ey + 1, 3, 1, Px.K); Px.rect(g, e, ey + 2, 1, 1, Px.K);
                    break;
                case "inis":
                    Px.rect(g, e, ey + 1, 3, 2, Px.K); Px.rect(g, e, ey, 3, 1, L.skinD);
                    break;
                case "gulat":
                    Px.rect(g, e - 1, ey - 1, 4, 5, Px.WH); Px.rect(g, e, ey + 1, 2, 2, Px.K); Px.rect(g, e - 1, ey - 1, 4, 1, Px.K);
                    break;
                default:
                    Px.rect(g, e, ey, 2, 3, Px.K); Px.rect(g, e, ey, 1, 1, Px.WH);
                    break;
            }
        }
        if (mood.equals("galit")) {
            for (int i = 0; i < ex.length; i++) {
                int e = ex[i], dir = (frontOnly && i == 1) ? -1 : 1;
                Px.rect(g, e - 1, ey - 3 + (dir > 0 ? 0 : 1), 2, 1, L.hairD); Px.rect(g, e + 1, ey - 2 + (dir > 0 ? 0 : -1), 2, 1, L.hairD);
            }
        } else if (mood.equals("malungkot")) {
            for (int i = 0; i < ex.length; i++) {
                int e = ex[i], dir = (frontOnly && i == 1) ? -1 : 1;
                Px.rect(g, e - 1, ey - 2 + (dir > 0 ? 1 : 0), 2, 1, L.hairD); Px.rect(g, e + 1, ey - 3 + (dir > 0 ? 0 : 1), 2, 1, L.hairD);
            }
            Px.rect(g, ex[0] + 1, ey + 4, 1, 2, Px.SKYB);
        } else if (!mood.equals("gulat")) {
            for (int e : ex) Px.rect(g, e - 1, ey - 3, 4, 1, L.hairD);
        } else {
            for (int e : ex) Px.rect(g, e - 1, ey - 4, 4, 1, L.hairD);
        }
        if (L.glasses) {
            for (int e : ex) { g.setColor(new Color(0x6a4a30)); g.drawRect(e - 2, ey - 1, 5, 4); }
            if (frontOnly) Px.rect(g, x - 1, ey, 3, 1, new Color(0x6a4a30));
        }
    }

    static void mouth(Graphics2D g, Look L, int mx, int my, String mood) {
        Color m = new Color(0x8a3a3a);
        switch (mood) {
            case "masaya": Px.rect(g, mx - 2, my - 1, 1, 1, m); Px.rect(g, mx + 2, my - 1, 1, 1, m); Px.rect(g, mx - 1, my, 3, 1, m); Px.rect(g, mx - 1, my + 1, 3, 1, new Color(0xd9605f)); break;
            case "galit": case "malungkot": Px.rect(g, mx - 1, my - 1, 3, 1, m); Px.rect(g, mx - 2, my, 1, 1, m); Px.rect(g, mx + 2, my, 1, 1, m); break;
            case "gulat": Px.rect(g, mx - 1, my - 1, 3, 3, m); Px.rect(g, mx, my, 1, 1, new Color(0xd9605f)); break;
            case "tulog": Px.rect(g, mx - 1, my, 2, 1, m); break;
            case "inis": Px.rect(g, mx - 1, my, 3, 1, m); Px.rect(g, mx + 2, my - 1, 1, 1, m); break;
            default: Px.rect(g, mx - 1, my, 3, 1, m); break;
        }
    }

    // ---------------------------------------------------------------- hair
    static void hairBack(Graphics2D g, Look L, int x, int hy, int dir, int t, int wf) {
        int sway = (int) Math.round(Math.sin(t * 0.12 + wf) * 1);
        switch (L.style) {
            case 1: // ponytail
                if (dir == 1 || dir >= 2) {
                    int px = dir == 2 ? x + 5 : (dir == 3 ? x - 9 : x - 2);
                    Px.rect(g, px + sway, hy + 8, 5, 9, L.hair); Px.rect(g, px + sway, hy + 8, 2, 8, L.hairL); Px.rect(g, px + 3 + sway, hy + 10, 2, 7, L.hairD);
                    Px.rect(g, px + sway, hy + 7, 5, 2, L.accent);
                }
                break;
            case 4: Px.rect(g, x - 8, hy + 6, 16, 9, L.hair); Px.rect(g, x + 4, hy + 8, 4, 7, L.hairD); break;
            case 5: Px.rect(g, x - 8, hy + 6, 16, 10, L.hair); Px.rect(g, x + 4, hy + 8, 4, 8, L.hairD); break;
            default: break;
        }
    }

    static void hairFront(Graphics2D g, Look L, int x, int hy, int dir, int t, int wf) {
        // hy = top y of the head block (hair starts here)
        int sway = (int) Math.round(Math.sin(t * 0.12 + wf) * 1);
        boolean back = dir == 1;
        if (L.hat == 1) { // bucket hat
            Px.rect(g, x - 10, hy + 4, 20, 3, edge(L.accent));
            Px.rect(g, x - 9, hy + 3, 18, 3, L.accent); Px.rect(g, x - 9, hy + 5, 18, 1, Px.dk(L.accent, 0.25));
            Px.rect(g, x - 6, hy - 2, 12, 6, L.accent); Px.rect(g, x - 6, hy - 2, 12, 1, Px.lt(L.accent, 0.3)); Px.rect(g, x + 3, hy, 3, 4, Px.dk(L.accent, 0.2));
            Px.rect(g, x - 6, hy + 3, 12, 1, Px.dk(L.accent, 0.4));
            if (!back) { Px.rect(g, x - 7, hy + 6, 3, 4, L.hair); Px.rect(g, x + 4, hy + 6, 3, 4, L.hair); }
            else { Px.rect(g, x - 7, hy + 6, 14, 6, L.hair); Px.rect(g, x + 2, hy + 7, 5, 5, L.hairD); }
            return;
        }
        // base cap
        Px.rect(g, x - 7, hy + 1, 14, 6, L.hair);
        Px.rect(g, x - 6, hy, 12, 1, L.hair);
        Px.rect(g, x - 5, hy + 1, 5, 1, L.hairL); Px.rect(g, x - 6, hy + 2, 2, 2, L.hairL);
        Px.rect(g, x + 3, hy + 3, 4, 4, L.hairD);
        if (back) { Px.rect(g, x - 7, hy + 5, 14, 7, L.hair); Px.rect(g, x + 2, hy + 6, 5, 6, L.hairD); Px.rect(g, x - 5, hy + 6, 3, 3, L.hairL); }
        else if (dir == 0) {
            Px.rect(g, x - 7, hy + 6, 2, 5, L.hair); Px.rect(g, x + 5, hy + 6, 2, 5, L.hair);
            Px.rect(g, x - 5, hy + 6, 4, 2, L.hair); Px.rect(g, x - 1, hy + 6, 2, 1, L.hair); Px.rect(g, x + 2, hy + 6, 3, 1, L.hair);
        } else {
            int s = dir == 3 ? 1 : -1;
            Px.rect(g, x - s * 7 - (s > 0 ? 0 : 0), hy + 5, 4, 7, L.hair);
            Px.rect(g, x + s * 2 - (s > 0 ? 0 : 2), hy + 5, 5, 2, L.hair);
        }
        switch (L.style) {
            case 0: // spiky
                Px.rect(g, x - 5, hy - 3, 2, 3, L.hair); Px.rect(g, x - 1, hy - 4, 3, 4, L.hair); Px.rect(g, x + 3, hy - 3, 2, 3, L.hair);
                Px.rect(g, x - 1, hy - 4, 1, 3, L.hairL);
                break;
            case 1:
                Px.rect(g, x - 7, hy + 6, 3, 6 + (dir == 0 ? 3 : 0), L.hair);
                if (dir == 0) { Px.rect(g, x + 5, hy + 6, 3, 9, L.hair); Px.rect(g, x + 6, hy + 8 + sway, 3, 8, L.hairD); Px.rect(g, x + 5, hy + 5, 4, 2, L.accent); }
                break;
            case 2: // pigtails with ribbons
                if (dir == 0) {
                    Px.rect(g, x - 10, hy + 6, 4, 10, L.hair); Px.rect(g, x + 6, hy + 6, 4, 10, L.hair);
                    Px.rect(g, x - 10, hy + 5, 4, 2, L.accent); Px.rect(g, x + 6, hy + 5, 4, 2, L.accent);
                    Px.rect(g, x - 10, hy + 8, 1, 7, L.hairL); Px.rect(g, x + 9, hy + 9 + sway, 1, 6, L.hairD);
                } else if (dir == 1) {
                    Px.rect(g, x - 10, hy + 6, 4, 10, L.hair); Px.rect(g, x + 6, hy + 6, 4, 10, L.hair);
                    Px.rect(g, x - 10, hy + 5, 4, 2, L.accent); Px.rect(g, x + 6, hy + 5, 4, 2, L.accent);
                } else {
                    int s = dir == 3 ? 1 : -1;
                    Px.rect(g, x - s * 8 - (s > 0 ? 3 : 0), hy + 6, 4, 10 + sway, L.hair); Px.rect(g, x - s * 8 - (s > 0 ? 3 : 0), hy + 5, 4, 2, L.accent);
                }
                break;
            case 3: // cap
                int s3 = dir == 3 ? 1 : (dir == 2 ? -1 : 0);
                Px.rect(g, x - 7, hy - 1, 14, 5, L.accent); Px.rect(g, x - 6, hy - 2, 12, 1, L.accent); Px.rect(g, x - 6, hy - 1, 5, 1, Px.lt(L.accent, 0.35));
                Px.rect(g, x - 7, hy + 3, 14, 1, edge(L.accent));
                if (dir == 0) { Px.rect(g, x - 6, hy + 4, 12, 2, Px.dk(L.accent, 0.35)); }
                else if (s3 != 0) { Px.rect(g, x + s3 * 6 - (s3 > 0 ? 0 : 5), hy + 2, 6, 2, Px.dk(L.accent, 0.3)); }
                break;
            case 4: // wavy medium
                Px.rect(g, x - 8, hy + 5, 3, 10, L.hair); Px.rect(g, x + 5, hy + 5, 3, 10, L.hair);
                Px.rect(g, x - 8, hy + 8, 1, 6, L.hairL);
                break;
            case 5: // bun
                Px.oval(g, x - 4, hy - 5, 9, 7, L.hairD); Px.oval(g, x - 4, hy - 5, 8, 6, L.hair); Px.rect(g, x - 2, hy - 4, 3, 1, L.hairL);
                Px.rect(g, x - 8, hy + 5, 3, 11, L.hair); Px.rect(g, x + 5, hy + 5, 3, 11, L.hair);
                if (dir == 0) { Px.rect(g, x - 8, hy + 7, 1, 7, L.hairL); }
                Px.rect(g, x + 3, hy - 1, 2, 2, new Color(0xff9ec4));
                break;
            default: break;
        }
    }

    // ---------------------------------------------------------------- person
    /** feet at (x,y). dir 0=down 1=up 2=left 3=right. wf = walk frame 0..3 */
    /** itinatago ang kaliwang braso (sa screen) - ginagamit kapag may hiwalay na iginuguhit na braso (hal. kumakain) */
    static boolean hideArmL = false;

    static void person(Graphics2D g, Look L, int x, int y, int dir, int wf, int bob, String mood, BufferedImage headImg, int t, boolean shadow) {
        if (shadow) { g.setColor(new Color(0, 0, 0, 72)); g.fillOval(x - 9, y - 3, 18, 6); }
        boolean side = dir >= 2;
        int s = dir == 3 ? 1 : -1;
        int lfL = wf == 1 ? 2 : 0, lfR = wf == 3 ? 2 : 0;
        Color oc = edge(L.top);
        // hair behind the head (ponytail etc.)
        int hy = y - 40 + bob;
        if (L.style == 1 && dir == 0) { /* ponytail drawn in front pass */ }
        else hairBack(g, L, x, hy, dir, t, wf);

        // ---- legs
        if (!side) {
            leg(g, L, x - 6, y - 10, lfL); leg(g, L, x + 1, y - 10, lfR);
        } else {
            int sw = wf == 1 ? 3 : (wf == 3 ? -3 : 0);
            leg(g, L, x - 3 - sw, y - 10, wf == 3 ? 1 : 0); leg(g, L, x - 3 + sw, y - 10, wf == 1 ? 1 : 0);
        }
        // ---- arms (behind torso for side view)
        int aL = wf == 1 ? -1 : (wf == 3 ? 1 : 0);
        if (side) {
            int ax = x - 2 + s * (wf == 1 ? 3 : (wf == 3 ? -3 : 0));
            Px.rect(g, ax, y - 21 + bob, 4, 3, L.top); Px.rect(g, ax, y - 18 + bob, 3, 7, L.skin); Px.rect(g, ax + 2, y - 18 + bob, 1, 7, L.skinD);
        }
        // ---- torso
        if (!side) {
            Px.box(g, x - 7, y - 22 + bob, 14, 13, L.top, oc);
            Px.rect(g, x - 6, y - 21 + bob, 2, 10, L.topL); Px.rect(g, x + 4, y - 21 + bob, 2, 10, L.topD);
            Px.rect(g, x - 6, y - 10 + bob, 12, 1, L.topD);
            if (dir == 0) { Px.rect(g, x - 2, y - 22 + bob, 4, 2, L.skin); Px.rect(g, x - 1, y - 21 + bob, 2, 1, L.skinD); }
            // arms
            if (!hideArmL) { Px.rect(g, x - 10, y - 21 + bob + aL, 3, 3, L.top); Px.rect(g, x - 10, y - 18 + bob + aL, 3, 7, L.skin); Px.rect(g, x - 8, y - 18 + bob + aL, 1, 7, L.skinD); }
            Px.rect(g, x + 7, y - 21 + bob - aL, 3, 3, L.top); Px.rect(g, x + 7, y - 18 + bob - aL, 3, 7, L.skin); Px.rect(g, x + 9, y - 18 + bob - aL, 1, 7, L.skinD);
        } else {
            Px.box(g, x - 5, y - 22 + bob, 10, 13, L.top, oc);
            Px.rect(g, x - 4, y - 21 + bob, 2, 10, L.topL); Px.rect(g, x + 2, y - 21 + bob, 2, 10, L.topD);
            Px.rect(g, x - 4, y - 10 + bob, 8, 1, L.topD);
        }
        if (L.pat > 0) {   // disenyo ng damit
            int tx = side ? x - 5 : x - 7, tw = side ? 10 : 14;
            Color pc = Px.lt(L.top, 0.55), pd = Px.dk(L.top, 0.35);
            if (L.pat == 1) { for (int yy = y - 19; yy < y - 10; yy += 3) Px.rect(g, tx + 1, yy + bob, tw - 2, 1, pc); }
            else if (L.pat == 2) { if (dir == 0) { Px.rect(g, x - 4, y - 22 + bob, 3, 2, Color.WHITE); Px.rect(g, x + 1, y - 22 + bob, 3, 2, Color.WHITE); Px.rect(g, x, y - 20 + bob, 1, 5, pd); Px.rect(g, x - 1, y - 17 + bob, 1, 1, Color.WHITE); Px.rect(g, x - 1, y - 14 + bob, 1, 1, Color.WHITE); } }
            else if (L.pat == 3) { Px.rect(g, tx + 1, y - 21 + bob, 1, 11, Color.WHITE); Px.rect(g, tx + tw - 2, y - 21 + bob, 1, 11, Color.WHITE);
                if (dir == 0) { Px.rect(g, x - 2, y - 19 + bob, 4, 1, Color.WHITE); Px.rect(g, x - 1, y - 18 + bob, 2, 4, Color.WHITE); } }
        }
        // ---- bottoms
        if (L.dress) {
            int w2 = (wf % 2 == 1) ? 1 : 0;
            Polygon p = new Polygon(new int[]{x - 7, x + 7, x + 9 + w2, x - 9 - w2}, new int[]{y - 13 + bob, y - 13 + bob, y - 4, y - 4}, 4);
            g.setColor(edge(L.bottom)); g.fillPolygon(p);
            p = new Polygon(new int[]{x - 6, x + 6, x + 8 + w2, x - 8 - w2}, new int[]{y - 13 + bob, y - 13 + bob, y - 5, y - 5}, 4);
            g.setColor(L.bottom); g.fillPolygon(p);
            Px.rect(g, x - 5, y - 12 + bob, 2, 7, Px.lt(L.bottom, 0.2)); Px.rect(g, x + 3, y - 12 + bob, 3, 7, L.bottomD);
        } else {
            int bw = side ? 10 : 14, bx = side ? x - 5 : x - 7;
            Px.box(g, bx, y - 13 + bob, bw, 6, L.bottom, edge(L.bottom));
            Px.rect(g, bx + 1, y - 12 + bob, bw - 2, 1, Px.lt(L.bottom, 0.18)); Px.rect(g, bx + bw - 4, y - 11 + bob, 3, 4, L.bottomD);
        }
        if (L.apron && dir == 0) {
            Px.box(g, x - 5, y - 19 + bob, 10, 13, L.apronC, edge(L.apronC));
            Px.rect(g, x - 3, y - 12 + bob, 6, 4, Px.dk(L.apronC, 0.12)); Px.rect(g, x - 4, y - 18 + bob, 1, 3, Px.lt(L.apronC, 0.3));
            Px.rect(g, x - 4, y - 21 + bob, 1, 3, L.apronC); Px.rect(g, x + 3, y - 21 + bob, 1, 3, L.apronC);
        }
        // ---- head
        if (headImg != null) {
            g.drawImage(headImg, x - 8, hy + 2, 16, 16, null);
            return;
        }
        int fy = y - 36 + bob;   // top of face
        if (dir == 0) {
            Px.box(g, x - 6, fy, 12, 12, L.skin, edge(L.skinD));
            Px.rect(g, x - 5, fy + 12, 10, 1, edge(L.skinD)); Px.rect(g, x - 4, fy + 11, 8, 1, L.skin);
            Px.rect(g, x - 7, fy + 5, 1, 4, L.skin); Px.rect(g, x + 6, fy + 5, 1, 4, L.skin);
            Px.rect(g, x + 3, fy + 2, 3, 9, L.skinD);
            Px.rect(g, x, fy + 7, 1, 1, L.skinD);
            Px.rect(g, x - 5, fy + 8, 2, 1, new Color(255, 140, 140, 110)); Px.rect(g, x + 3, fy + 8, 2, 1, new Color(255, 140, 140, 110));
            eyes(g, L, x, fy + 5, mood, true, 0);
            mouth(g, L, x, fy + 10, mood);
            if (mood.equals("galit")) { g.setColor(new Color(255, 60, 60, 60)); g.fillRect(x - 6, fy, 12, 12); }
            // (inalis ang pangalawang hairBack dito: tinatakpan nito ang mukha nina Kim at Cess)
            if (L.style == 1) hairBack(g, L, x, hy, dir, t, wf);   // ponytail ay sa harap lang
            hairFront(g, L, x, hy, dir, t, wf);
        } else if (dir == 1) {
            Px.rect(g, x - 6, fy + 1, 12, 12, L.skin); Px.rect(g, x - 2, fy + 11, 4, 3, L.skinD);
            hairFront(g, L, x, hy, dir, t, wf);
        } else {
            Px.box(g, x - 6, fy, 12, 12, L.skin, edge(L.skinD));
            Px.rect(g, x - s * 7 - (s > 0 ? 0 : 0) + (s > 0 ? 0 : 0), fy + 5, 1, 1, L.skin);
            Px.rect(g, x + s * 6 - (s > 0 ? 0 : 0), fy + 7, 1, 2, L.skin);   // nose
            Px.rect(g, x - s * 2 - (s > 0 ? 1 : 0), fy + 5, 3, 4, L.skinD);    // ear
            eyes(g, L, x, fy + 5, mood, false, s);
            mouth(g, L, x + s * 3, fy + 10, mood.equals("masaya") ? "masaya" : mood);
            hairFront(g, L, x, hy, dir, t, wf);
        }
    }


    // ---------------------------------------------------------------- zoom (first-person / close-up)
    private static final int ZW = 80, ZH = 64, ZCX = 40, ZFY = 58;
    private static final BufferedImage ZBUF = new BufferedImage(ZW, ZH, BufferedImage.TYPE_INT_ARGB);
    private static final BufferedImage BLANK_HEAD = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);

    /**
     * Gumuguhit ng tao nang PINALAKI (zoom = 1,2,3...). Ang paa ay nasa (x, y).
     * dir 0=baba 1=taas(likod) 2=kaliwa 3=kanan, wf = walk frame 0..3.
     * headImg ay mukhang may sukat na 16*zoom (galing sa pixelFace) -- iguguhit nang malinaw sa ibabaw.
     */
    static void zoom(Graphics2D g, Look L, int x, int y, int dir, int zoom, String mood, BufferedImage headImg, int t, int wf) {
        if (zoom <= 1) { person(g, L, x, y, dir, wf, 0, mood, headImg, t, false); return; }
        Graphics2D bg = ZBUF.createGraphics();
        bg.setComposite(AlphaComposite.Clear);
        bg.fillRect(0, 0, ZW, ZH);
        bg.setComposite(AlphaComposite.SrcOver);
        person(bg, L, ZCX, ZFY, dir, wf, 0, mood, headImg != null ? BLANK_HEAD : null, t, false);
        bg.dispose();
        Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(ZBUF, x - ZCX * zoom, y - ZFY * zoom, ZW * zoom, ZH * zoom, null);
        if (headImg != null) g.drawImage(headImg, x - 8 * zoom, y - 38 * zoom, 16 * zoom, 16 * zoom, null);
        if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
    }

    private static void leg(Graphics2D g, Look L, int lx, int ly, int lift) {
        Px.rect(g, lx + 1, ly, 4, 7 - lift, L.skin); Px.rect(g, lx + 4, ly, 1, 7 - lift, L.skinD);
        int sy = ly + 7 - lift;
        Px.box(g, lx, sy, 6, 3, L.shoe, Px.dk(L.shoe, 0.5)); Px.rect(g, lx + 1, sy, 4, 1, Px.lt(L.shoe, 0.3));
    }

    // ---------------------------------------------------------------- sleeping / sitting
    static void lying(Graphics2D g, Look L, int x, int y, int breath, String mood, BufferedImage headImg, int t) {
        g.setColor(new Color(0, 0, 0, 60)); g.fillOval(x - 16, y + 3, 76, 10);
        // pillow bundle
        Px.box(g, x - 16, y - 2, 16, 11, Px.TAN, edge(Px.TAN)); Px.rect(g, x - 15, y - 1, 14, 2, Px.lt(Px.TAN, 0.4));
        // legs
        Px.box(g, x + 28, y - 1 + breath, 22, 9, L.bottom, edge(L.bottom)); Px.rect(g, x + 29, y + breath, 20, 2, Px.lt(L.bottom, 0.2));
        Px.rect(g, x + 50, y + 2, 5, 5, L.skin); Px.box(g, x + 52, y + 1, 6, 7, L.shoe, Px.dk(L.shoe, 0.5));
        // torso
        Px.box(g, x + 2, y - 3 + breath, 28, 12, L.top, edge(L.top)); Px.rect(g, x + 3, y - 2 + breath, 26, 2, L.topL); Px.rect(g, x + 3, y + 6 + breath, 26, 2, L.topD);
        // arm resting on belly
        Px.rect(g, x + 12, y + 1 + breath, 12, 4, L.skin); Px.rect(g, x + 12, y + 4 + breath, 12, 1, L.skinD); Px.rect(g, x + 22, y + breath, 3, 6, L.skin);
        // head
        if (headImg != null) g.drawImage(headImg, x - 10, y - 12 + breath, 16, 16, null);
        else {
            Px.box(g, x - 8, y - 12 + breath, 12, 14, L.skin, edge(L.skinD));
            Px.rect(g, x - 7, y - 13 + breath, 12, 5, L.hair); Px.rect(g, x - 9, y - 13 + breath, 3, 9, L.hair); Px.rect(g, x - 5, y - 13 + breath, 6, 1, L.hairL);
            Px.rect(g, x - 5, y - 6 + breath, 3, 1, Px.K); Px.rect(g, x - 5, y - 5 + breath, 1, 1, Px.K);
            Px.rect(g, x - 2, y - 6 + breath, 3, 1, Px.K); Px.rect(g, x - 2, y - 5 + breath, 1, 1, Px.K);
            Px.rect(g, x - 4, y - 1 + breath, 2, 1, new Color(0x8a3a3a));
            Px.rect(g, x - 7, y - 3 + breath, 2, 1, new Color(255, 140, 140, 110));
            if (L.hat == 1) {
                Px.rect(g, x - 9, y - 16 + breath, 14, 5, L.accent); Px.rect(g, x - 11, y - 12 + breath, 18, 2, Px.dk(L.accent, 0.3));
                Px.rect(g, x - 9, y - 16 + breath, 14, 1, Px.lt(L.accent, 0.3));
            }
        }
    }

    static void sitting(Graphics2D g, Look L, int x, int y, String mood, BufferedImage headImg, int t) {
        g.setColor(new Color(0, 0, 0, 60)); g.fillOval(x - 14, y - 2, 40, 8);
        Px.box(g, x - 5, y - 14, 10, 10, L.top, edge(L.top)); Px.rect(g, x - 4, y - 13, 2, 8, L.topL);
        Px.box(g, x - 5, y - 6, 24, 7, L.bottom, edge(L.bottom)); Px.rect(g, x + 19, y - 4, 4, 5, L.skin); Px.box(g, x + 21, y - 5, 5, 7, L.shoe, Px.dk(L.shoe, 0.5));
        Px.rect(g, x + 4, y - 12, 7, 3, L.skin); Px.rect(g, x + 8, y - 10, 3, 5, L.skin);
        if (headImg != null) g.drawImage(headImg, x - 8, y - 30, 16, 16, null);
        else {
            int fy = y - 28;
            Px.box(g, x - 6, fy, 12, 12, L.skin, edge(L.skinD));
            Px.rect(g, x - 6, fy + 3, 1, 1, L.skin);
            eyes(g, L, x, fy + 5, mood, true, 0);
            mouth(g, L, x, fy + 10, mood);
            hairFront(g, L, x, fy - 4, 0, t, 0);
        }
    }

    // ---------------------------------------------------------------- animals
    static void chicken(Graphics2D g, int x, int y, int t, boolean peck, boolean rooster) {
        g.setColor(new Color(0, 0, 0, 55)); g.fillOval(x - 6, y - 2, 12, 5);
        int hb = (peck && (t / 8) % 2 == 0) ? 3 : 0;
        Color body = rooster ? new Color(0xc2552b) : new Color(0xf4f4f4);
        Px.rect(g, x - 1, y - 3, 1, 3, Px.ORANGE); Px.rect(g, x + 2, y - 3, 1, 3, Px.ORANGE);
        Px.oval(g, x - 6, y - 11, 12, 9, Px.dk(body, 0.45)); Px.oval(g, x - 5, y - 11, 11, 8, body); Px.rect(g, x - 3, y - 9, 5, 3, Px.dk(body, 0.2));
        Px.rect(g, x - 7, y - 12, 3, 4, rooster ? Px.GREEN : body);
        Px.rect(g, x + 3, y - 14 + hb, 4, 5, body); Px.rect(g, x + 6, y - 12 + hb, 2, 1, Px.YELLOW); Px.rect(g, x + 5, y - 13 + hb, 1, 1, Px.K);
        Px.rect(g, x + 4, y - 16 + hb, 2, 2, Px.RED);
    }

    static void crab(Graphics2D g, int x, int y, int t) {
        g.setColor(new Color(0, 0, 0, 50)); g.fillOval(x - 6, y - 1, 12, 4);
        int w = (t / 5) % 2;
        Color c = new Color(0xd9534f);
        Px.rect(g, x - 5, y - 4, 10, 4, Px.dk(c, 0.4)); Px.rect(g, x - 4, y - 5, 8, 4, c); Px.rect(g, x - 3, y - 5, 3, 1, Px.lt(c, 0.35));
        Px.rect(g, x - 7, y - 7 + w, 3, 3, c); Px.rect(g, x + 4, y - 7 + (1 - w), 3, 3, c);
        Px.rect(g, x - 3, y - 7, 1, 2, Px.K); Px.rect(g, x + 2, y - 7, 1, 2, Px.K);
        for (int i = 0; i < 3; i++) { Px.rect(g, x - 7 - (i % 2), y - 2 + (w == i % 2 ? 1 : 0), 2, 1, Px.dk(c, 0.3)); Px.rect(g, x + 5 + (i % 2), y - 2 + (w == i % 2 ? 0 : 1), 2, 1, Px.dk(c, 0.3)); }
    }

    static void gull(Graphics2D g, int x, int y, int t) {
        int w = (t / 7) % 4;
        int[] dy = {-3, 0, 3, 0};
        g.setColor(new Color(0, 0, 0, 40)); g.fillOval(x - 5, y + 24, 10, 3);
        Px.rect(g, x - 1, y, 3, 2, Px.WH);
        Px.rect(g, x - 6, y + dy[w] / 3 + (w == 0 ? -2 : (w == 2 ? 1 : 0)), 5, 1, Px.WH); Px.rect(g, x + 2, y + dy[w] / 3 + (w == 0 ? -2 : (w == 2 ? 1 : 0)), 5, 1, Px.WH);
        Px.rect(g, x - 9, y + dy[w] + (w == 0 ? -1 : 0), 3, 1, Px.LGRAY); Px.rect(g, x + 7, y + dy[w] + (w == 0 ? -1 : 0), 3, 1, Px.LGRAY);
        Px.rect(g, x + 2, y - 1, 2, 1, Px.YELLOW);
    }

    static void cat(Graphics2D g, int x, int y, int t, boolean sleeping) {
        Color c = new Color(0xe0a050), d = Px.dk(c, 0.35);
        g.setColor(new Color(0, 0, 0, 50)); g.fillOval(x - 10, y - 2, 22, 6);
        if (sleeping) {
            int b = (t / 40) % 2;
            Px.oval(g, x - 10, y - 9 + b, 20, 10 - b, d); Px.oval(g, x - 9, y - 9 + b, 18, 9 - b, c);
            Px.rect(g, x - 6, y - 8 + b, 12, 1, Px.lt(c, 0.3)); Px.rect(g, x - 2, y - 5 + b, 1, 4, d); Px.rect(g, x + 2, y - 5 + b, 1, 4, d);
            Px.rect(g, x + 6, y - 10 + b, 5, 5, c); Px.rect(g, x + 6, y - 12 + b, 2, 2, c); Px.rect(g, x + 9, y - 12 + b, 2, 2, c); Px.rect(g, x + 8, y - 8 + b, 2, 1, Px.K);
        } else {
            Px.oval(g, x - 8, y - 10, 16, 10, d); Px.oval(g, x - 7, y - 10, 14, 9, c);
            Px.rect(g, x + 4, y - 15, 7, 7, c); Px.rect(g, x + 4, y - 17, 2, 3, c); Px.rect(g, x + 9, y - 17, 2, 3, c);
            Px.rect(g, x + 6, y - 12, 1, 1, Px.K); Px.rect(g, x + 9, y - 12, 1, 1, Px.K);
            int tw = (int) Math.round(Math.sin(t * 0.1) * 2);
            Px.rect(g, x - 11, y - 12 + tw, 4, 2, c); Px.rect(g, x - 12, y - 14 + tw, 2, 3, c);
        }
    }

    // ---------------------------------------------------------------- aso (Jhay, Aeron, Zion, Jayred)
    /** dir 2 = nakaharap sa kaliwa, 3 = kanan */
    static void dog(Graphics2D g, int x, int y, int t, int dir, boolean moving, Color c, boolean bark) {
        Color d = Px.dk(c, 0.38), l = Px.lt(c, 0.28), e = Px.K;
        java.awt.geom.AffineTransform old = g.getTransform();
        g.translate(x, y);
        if (dir == 2) g.scale(-1, 1);
        Px.rect(g, -11, -2, 24, 3, new Color(0, 0, 0, 55));
        int wf = moving ? (t / 3) % 4 : 0, bob = (moving && (wf == 1 || wf == 3)) ? -1 : 0;
        int[] lx = {-9, -6, 3, 6};
        for (int i = 0; i < 4; i++) {
            int lift = moving ? (((wf + i) % 4 < 2) ? 2 : 0) : 0;
            Px.rect(g, lx[i], -6 - lift / 2, 3, 6 - lift + (lift > 0 ? 0 : 0), i < 2 ? d : c);
            Px.rect(g, lx[i], -1 - lift / 2, 3, 1, Px.K);
        }
        Px.rect(g, -11, -13 + bob, 21, 8, c); Px.rect(g, -11, -13 + bob, 21, 2, l); Px.rect(g, -11, -6 + bob, 21, 2, d);
        Px.rect(g, 6, -17 + bob, 9, 8, c); Px.rect(g, 6, -17 + bob, 9, 2, l);                       // ulo
        Px.rect(g, 13, -14 + bob, 5, 4, l); Px.rect(g, 17, -14 + bob, 2, 2, e);                       // nguso
        Px.rect(g, 8, -20 + bob, 3, 5, d); Px.rect(g, 12, -19 + bob, 2, 4, d);                         // tenga
        Px.rect(g, 11, -15 + bob, 2, 2, Px.WH); Px.rect(g, 12, -15 + bob, 1, 2, e);                    // mata
        if (bark || moving) { Px.rect(g, 14, -11 + bob, 4, 2, new Color(0xe8607a)); if (bark) { Px.rect(g, 15, -12 + bob, 3, 1, Px.WH); } }
        int tw = (t / 4) % 2;
        Px.rect(g, -14, -17 + bob + tw, 4, 3, c); Px.rect(g, -16, -19 + bob + tw * 2, 3, 3, l);      // buntot
        g.setTransform(old);
    }

    // ---------------------------------------------------------------- kalabaw
    static void carabao(Graphics2D g, int x, int y, int t, int dir, boolean moving, boolean rope) {
        Color c = new Color(0x56606e), d = Px.dk(c, 0.35), l = Px.lt(c, 0.25), h = new Color(0xd8d0b8);
        java.awt.geom.AffineTransform old = g.getTransform();
        g.translate(x, y);
        if (dir == 2) g.scale(-1, 1);
        g.setColor(new Color(0, 0, 0, 60)); g.fillOval(-26, -5, 54, 9);
        int wf = moving ? (t / 6) % 4 : 0, bob = (moving && (wf == 1 || wf == 3)) ? -1 : 0;
        int[] lx = {-20, -13, 8, 15};
        for (int i = 0; i < 4; i++) {
            int lift = moving ? (((wf + i) % 4 < 2) ? 3 : 0) : 0;
            Px.rect(g, lx[i], -12 - lift / 2, 6, 12 - lift, i % 2 == 0 ? d : c);
            Px.rect(g, lx[i], -3 - lift / 2, 6, 3, Px.K);
        }
        Px.rect(g, -24, -30 + bob, 46, 20, c); Px.rect(g, -24, -30 + bob, 46, 4, l); Px.rect(g, -24, -14 + bob, 46, 4, d);
        Px.rect(g, 18, -34 + bob, 14, 16, c); Px.rect(g, 18, -34 + bob, 14, 3, l);                     // ulo
        Px.rect(g, 28, -26 + bob, 8, 8, d); Px.rect(g, 33, -23 + bob, 2, 2, Px.K);                     // nguso
        Px.rect(g, 21, -29 + bob, 3, 3, Px.WH); Px.rect(g, 22, -29 + bob, 2, 3, Px.K);                  // mata
        Px.rect(g, 14, -38 + bob, 10, 3, h); Px.rect(g, 10, -41 + bob, 5, 4, h); Px.rect(g, 24, -39 + bob, 8, 2, h); Px.rect(g, 31, -42 + bob, 3, 4, h);   // sungay
        Px.rect(g, 17, -32 + bob, 3, 5, d);
        int sw = (int) Math.round(Math.sin(t * 0.08) * 2);
        Px.rect(g, -27, -28 + bob + sw, 4, 12, d); Px.rect(g, -28, -17 + bob + sw, 4, 4, Px.K);       // buntot
        if (rope) { Px.rect(g, 26, -22 + bob, 10, 1, new Color(0xd9b27a)); Px.rect(g, 36, -22 + bob, 1, 12, new Color(0xd9b27a)); }
        g.setTransform(old);
    }
}
