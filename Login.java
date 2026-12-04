import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * SIMULA NG LARO (estilong barangay: karatula, banderitas, bahay kubo)
 *   TITLE   : pangunahing menu (Maglaro, Malayang Mundo, Itsura, Mga Manlalaro, Lumabas)
 *   CREATE  : gumawa ng character (balat, buhok, damit, baba, sapatos, gamit) at pangalan
 *   PLAY    : "Worlds" screen na may 3 tab: KABANATA (kabanata at checkpoint), MANLALARO, MUNDO
 * Ang background ay ang mismong mga mapa ng laro.
 */
final class Login {
    enum S { TITLE, CREATE, PLAY, SETTINGS, SLIDES, PROFILES }

    static final class Item {
        final Rectangle r; final Consumer<Point> act;
        boolean on = true, nav = true, inList; int cy, ch; Runnable del;
        Item(Rectangle r, Consumer<Point> act) { this.r = r; this.act = act; }
    }

    static final int IW = BuhayBataVer2.IW, IH = BuhayBataVer2.IH;
    static final Color K = Px.K, WH = Px.WH, YEL = Px.YELLOW, LIME = Px.LIME, ORANGE = Px.ORANGE, CYAN = Px.CYAN;
    static final Color BLACK = new Color(0, 0, 0, 110), PANEL = new Color(10, 16, 34, 170), P_HI = new Color(255, 255, 255, 46), P_LO = new Color(0, 0, 0, 0),
        INSET = new Color(0, 0, 0, 55), ROW = new Color(255, 255, 255, 22), ROW_HI = new Color(255, 255, 255, 52), SUB = new Color(0xb9c4dc),
        SUN = new Color(0x2fd6c0), SUN_HOT = new Color(0x5ff0dc), TAB_OFF = new Color(255, 255, 255, 14),
        STONE = new Color(255, 255, 255, 30), STONE_HOT = new Color(255, 255, 255, 235), DARKTXT = new Color(0x0b1020), INK = new Color(0x0b1020);
    static final String[] BG = {"village", "beach", "bukid", "sapa", "jungle"};
    static final int[] DIRS = {0, 3, 1, 2};

    final BuhayBataVer2 gm;
    final LanGame lan = new LanGame();
    int lsel;
    Profile[] slots = Profile.loadAll();
    Profile profile;                       // ang kasalukuyang manlalaro
    Profile edit; int editSlot; boolean editingExisting; S createFrom = S.TITLE;
    S scr = S.TITLE;
    float scrollV; int sel, t, tab, scroll, hoverIdx = -1, confirmDel = -1;
    int cTab, cGrp, rotIdx, rotHold; boolean nameFocus;
    int contentH;
    String toast = "", toast2 = ""; int toastT;
    final List<Item> items = new ArrayList<>();
    final Map<String, BufferedImage> thumbs = new HashMap<>();
    BufferedImage vig;
    final java.util.Random rnd = new java.util.Random(7);
    final double[][] fly = new double[26][4];

    // ---- sukat ng "Worlds" screen
    static final int PX = 60, PY = 28, PW = 520, PH = 300;
    static final int VX = PX + 12, VY = PY + 24 + 12, VW = 486, VH = 252;
    static final int RH = 48;

    Login(BuhayBataVer2 gm) {
        this.gm = gm;
        for (double[] f : fly) { f[0] = rnd.nextDouble() * IW; f[1] = rnd.nextDouble() * IH; f[2] = rnd.nextDouble() * 6.28; f[3] = 0.2 + rnd.nextDouble() * 0.4; }
    }

    // ------------------------------------------------------------------ pagpasok / paglabas
    Profile latest() {
        Profile best = null;
        for (Profile p : slots) if (p != null && (best == null || p.lastPlayed > best.lastPlayed)) best = p;
        return best;
    }

    void open(S s) {
        if (s != S.CREATE) {
            slots = Profile.loadAll();
            if (profile != null) profile = (profile.slot >= 0 && profile.slot < slots.length && slots[profile.slot] != null) ? slots[profile.slot] : null;
            if (profile == null && (s == S.PLAY || s == S.SLIDES)) profile = latest();
            if (profile == null && (s == S.PLAY || s == S.SLIDES)) s = S.TITLE;
        }
        scr = s; sel = 0; items.clear(); confirmDel = -1; toastT = 0; scroll = 0; scrollV = 0; tab = 0; hoverIdx = -1;
        bgFrom = -1; bgScene = s == S.PLAY ? 0 : -1;
        lan.stopScan(); lsel = 0;
    }

    void saveCurrent() {
        if (profile == null) return;
        if (profile.slot >= 0 && profile.slot < slots.length) slots[profile.slot] = profile;
        Profile.saveAll(slots);
    }

    void back() {
        gm.audio.play("back");
        switch (scr) {
            case TITLE: gm.backToTitle(); break;
            case PLAY: case SETTINGS: case PROFILES: open(S.TITLE); break;
            case SLIDES: open(S.PLAY); break;
            case CREATE:
                if (gm.creatorOnly) { gm.closeEmbedded(); break; }
                if (createFrom == S.PROFILES) open(S.PROFILES);
                else open(S.TITLE);
                break;
        }
    }

    void play() {
        if (profile == null) profile = latest();
        if (profile == null) { newProfile(S.TITLE); return; }
        gm.audio.play("start"); open(S.PLAY);
    }

    void newProfile(S from) {
        int free = -1;
        for (int i = 0; i < slots.length; i++) if (slots[i] == null) { free = i; break; }
        if (free < 0) { toast("PUNO NA ANG 4 NA SLOT.", "BURAHIN MUNA ANG ISANG MANLALARO."); gm.audio.play("back"); return; }
        editSlot = free; editingExisting = false; edit = new Profile(); edit.slot = free;
        edit.randomize(new java.util.Random()); edit.hat = 0; edit.name = "";
        createFrom = from; startCreate();
        gm.audio.play("select");
    }

    void editLook(Profile p, S from) {
        edit = p.copy(); editSlot = p.slot; editingExisting = true; createFrom = from; startCreate();
        nameFocus = false; gm.audio.play("select");
    }

    void startCreate() {
        scr = S.CREATE; sel = 0; items.clear(); cTab = 0; cGrp = 0; nameFocus = !editingExisting; rotIdx = 0; rotHold = 0; confirmDel = -1; toastT = 0; hoverIdx = -1;
    }

    void finishCreate() {
        String n = edit.name.trim();
        if (n.isEmpty()) { nameFocus = true; toast("ILAGAY MUNA ANG PANGALAN MO!", ""); gm.audio.play("back"); return; }
        edit.name = n.toUpperCase();
        edit.slot = editSlot;
        edit.lastPlayed = System.currentTimeMillis();
        slots[editSlot] = edit; profile = edit; saveCurrent();
        gm.audio.play("start");
        if (gm.creatorOnly) { gm.closeEmbedded(); return; }
        if (createFrom == S.PROFILES) open(S.PROFILES); else open(S.PLAY);
    }

    void startChapter1() { profile.lastPlayed = System.currentTimeMillis(); saveCurrent(); gm.launchChapter1(); }
    void startChapter2(int cp) { profile.lastPlayed = System.currentTimeMillis(); saveCurrent(); gm.launchChapter2(cp); }

    void toast(String a, String b) { toast = a; toast2 = b; toastT = 220; }

    /** ang malaking berdeng button: ano ang susunod na laruin */
    String[] cont() {
        Profile p = profile;
        if (!p.ch1Done && p.ch2Reached < 0) return new String[]{"ITULOY: KABANATA 1", p.name + " - ANG UMAGA", "1", "0"};
        if (p.ch2Done) return new String[]{"ULITIN: KABANATA 2", p.name + " - TAPOS NA ANG KABANATA 2", "2", "0"};
        if (p.ch2Reached < 0) return new String[]{"SIMULAN: KABANATA 2", p.name + " - ANG HAPON AT GABI", "2", "0"};
        return new String[]{"ITULOY: KABANATA 2", p.name + " - " + Profile.CP_NAMES[Math.max(0, Math.min(4, p.ch2Reached))], "2", "" + p.ch2Reached};
    }

    // ------------------------------------------------------------------ input
    void update() {
        t++; if (toastT > 0) toastT--; if (bgFade < 24) bgFade++; slT++;
        if (rotHold > 0) rotHold--; else if (t % 130 == 0) rotIdx = (rotIdx + 1) % 4;
    }

    void wheel(int n) { if ((scr == S.PROFILES || scr == S.PLAY) && confirmDel < 0) scroll += n * 42; }

    void typed(char ch) {
        if (scr != S.CREATE || !nameFocus || edit == null) return;
        if ((Character.isLetterOrDigit(ch) || ch == ' ') && edit.name.length() < 10) { edit.name += ch; gm.audio.play("blip2"); }
    }

    int navMove(int from, int dir) {
        int n = items.size();
        if (n == 0) return 0;
        int i = from;
        for (int k = 0; k < n; k++) { i = (i + dir + n) % n; if (items.get(i).nav) return i; }
        return from;
    }

    void ensureVisible() {
        if (sel < 0 || sel >= items.size()) return;
        Item it = items.get(sel);
        if (!it.inList) return;
        if (it.cy < scroll) scroll = Math.max(0, it.cy - 22);
        else if (it.cy + it.ch > scroll + VH) scroll = it.cy + it.ch - VH + 4;
        int mx = Math.max(0, contentH - VH); if (scroll > mx) scroll = mx;
    }

    void key(int k, boolean repeat) {
        if (confirmDel >= 0) {
            if (repeat) return;
            if (k == KeyEvent.VK_Y || k == KeyEvent.VK_ENTER) doDelete();
            else if (k == KeyEvent.VK_N || k == KeyEvent.VK_ESCAPE) { confirmDel = -1; gm.audio.play("blip"); }
            return;
        }
        boolean up = k == KeyEvent.VK_UP || k == KeyEvent.VK_W, dn = k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S;
        boolean lf = k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A, rt = k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D;
        boolean act = k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E;

        if (scr == S.SETTINGS) { settingsKey(k, repeat); return; }
        if (scr == S.CREATE) {
            if (nameFocus) {
                if (k == KeyEvent.VK_ESCAPE) { if (!repeat) back(); return; }
                if (k == KeyEvent.VK_BACK_SPACE) { if (edit.name.length() > 0) { edit.name = edit.name.substring(0, edit.name.length() - 1); gm.audio.play("back"); } return; }
                if (!repeat && (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_DOWN || k == KeyEvent.VK_TAB)) { nameFocus = false; cGrp = 0; gm.audio.play("blip"); }
                return;
            }
            if (k == KeyEvent.VK_ESCAPE) { if (!repeat) back(); return; }
            int ng = TAB_ROWS[cTab].length;
            if (up) { if (cGrp == 0) nameFocus = true; else cGrp--; gm.audio.play("blip"); }
            else if (dn) { cGrp = Math.min(ng, cGrp + 1); gm.audio.play("blip"); }
            else if ((lf || rt) && cGrp < ng) adjust(TAB_ROWS[cTab][cGrp], lf ? -1 : 1);
            else if (k == KeyEvent.VK_TAB || k == KeyEvent.VK_PAGE_DOWN) { if (!repeat) { cTab = (cTab + 1) % TAB_ROWS.length; cGrp = 0; gm.audio.play("blip"); } }
            else if (k == KeyEvent.VK_PAGE_UP) { if (!repeat) { cTab = (cTab + TAB_ROWS.length - 1) % TAB_ROWS.length; cGrp = 0; gm.audio.play("blip"); } }
            else if (!repeat && k == KeyEvent.VK_ENTER) finishCreate();
            else if (!repeat && act && cGrp < ng) adjust(TAB_ROWS[cTab][cGrp], 1);
            return;
        }

        if (k == KeyEvent.VK_ESCAPE) { if (!repeat) back(); return; }
        if (items.isEmpty()) return;
        if (scr == S.SLIDES) {
            if (lf && !repeat) { slideStep(-1); return; }
            if (rt && !repeat) { slideStep(1); return; }
        }
        if (scr == S.PLAY) {
            if (k == KeyEvent.VK_TAB && !repeat) { setTab((tab + 1) % 3); return; }
            if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_3 && !repeat) { setTab(k - KeyEvent.VK_1); return; }
            if (tab == 0 && lf && !repeat) { sel = navMove(sel, -1); gm.audio.play("blip"); return; }
            if (tab == 0 && rt && !repeat) { sel = navMove(sel, 1); gm.audio.play("blip"); return; }
            if (lf && !repeat) { setTab((tab + 2) % 3); return; }
            if (rt && !repeat) { setTab((tab + 1) % 3); return; }
        }
        if (scr == S.PROFILES) {
            if (k == KeyEvent.VK_DELETE && !repeat) {
                Item it = items.get(Math.min(sel, items.size() - 1));
                if (it.del != null) { it.del.run(); return; }
            }
            if (k == KeyEvent.VK_PAGE_DOWN) { scroll += 120; return; }
            if (k == KeyEvent.VK_PAGE_UP) { scroll -= 120; return; }
        }
        if (up || ((scr == S.TITLE) && lf)) { sel = navMove(sel, -1); gm.audio.play("blip"); ensureVisible(); }
        else if (dn || (scr == S.TITLE && rt)) { sel = navMove(sel, 1); gm.audio.play("blip"); ensureVisible(); }
        else if (act && !repeat) { Item it = items.get(Math.min(sel, items.size() - 1)); if (it.on) it.act.accept(null); else gm.audio.play("back"); }
    }

    void setTab(int i) { tab = i; if (i == 1) lan.startScan(); else lan.stopScan(); sel = 0; scroll = 0; scrollV = 0; hoverIdx = -1; gm.audio.play("blip"); }

    void click(Point p) {
        if (confirmDel >= 0) {
            if (YES.contains(p)) key(KeyEvent.VK_Y, false);
            else if (NO.contains(p)) key(KeyEvent.VK_N, false);
            return;
        }
        for (int i = items.size() - 1; i >= 0; i--) {
            Item it = items.get(i);
            if (!it.r.contains(p)) continue;
            if (it.inList && !LIST.contains(p)) continue;
            if (it.nav) sel = i;
            if (it.on) it.act.accept(p); else gm.audio.play("back");
            return;
        }
    }

    void hover(Point p) {
        if (confirmDel >= 0) return;
        hoverIdx = -1;
        for (int i = items.size() - 1; i >= 0; i--) {
            Item it = items.get(i);
            if (!it.r.contains(p)) continue;
            if (it.inList && !LIST.contains(p)) continue;
            hoverIdx = i;
            if (it.nav && sel != i && scr != S.CREATE) { sel = i; gm.audio.play("blip"); }
            return;
        }
    }

    static final Rectangle LIST = new Rectangle(VX, VY, VW, VH);
    static final Rectangle YES = new Rectangle(214, 190, 100, 24), NO = new Rectangle(326, 190, 100, 24);

    void doDelete() {
        if (confirmDel >= 0 && slots[confirmDel] != null) {
            boolean wasActive = profile == slots[confirmDel];
            slots[confirmDel] = null; Profile.saveAll(slots);
            if (wasActive) profile = latest();
            gm.audio.play("back");
        }
        confirmDel = -1; sel = 0; scroll = 0;
    }

    // ------------------------------------------------------------------ character creator logic
    static final int[][] TAB_ROWS = {{1}, {2, 3}, {4, 5}, {6, 7}, {8}, {9, 10, 11}};
    static final String[] TAB_NAMES = {"BALAT", "BUHOK", "DAMIT", "BABA", "SAPATOS", "GAMIT"};
    static final String[] ROW_LABEL = {"", "KULAY NG BALAT", "ESTILO NG BUHOK", "KULAY NG BUHOK", "DISENYO NG DAMIT", "KULAY NG DAMIT", "URI NG PANG-ILALIM", "KULAY NG PANG-ILALIM", "KULAY NG SAPATOS", "SOMBRERO", "SALAMIN", "KULAY NG LASO AT SOMBRERO"};

    int count(int row) {
        switch (row) {
            case 1: return Profile.SKIN.length; case 2: return Profile.HAIR_STYLE.length; case 3: return Profile.HAIR.length;
            case 4: return Profile.PAT.length; case 5: return Profile.TOP.length; case 6: return 2; case 7: return Profile.BOTTOM.length;
            case 8: return Profile.SHOE.length; case 9: return 2; case 10: return 2; case 11: return Profile.ACC.length;
            default: return 1;
        }
    }

    int get(int row) {
        Profile e = edit;
        switch (row) {
            case 1: return e.skin; case 2: return e.hairStyle; case 3: return e.hair; case 4: return e.pat; case 5: return e.top; case 6: return e.dress;
            case 7: return e.bottom; case 8: return e.shoe; case 9: return e.hat; case 10: return e.glasses; case 11: return e.acc; default: return 0;
        }
    }

    void set(int row, int v) {
        Profile e = edit;
        switch (row) {
            case 1: e.skin = v; break; case 2: e.hairStyle = v; break; case 3: e.hair = v; break; case 4: e.pat = v; break; case 5: e.top = v; break; case 6: e.dress = v; break;
            case 7: e.bottom = v; break; case 8: e.shoe = v; break; case 9: e.hat = v; break; case 10: e.glasses = v; break; case 11: e.acc = v; break; default: break;
        }
    }

    void adjust(int row, int d) { int c = count(row); set(row, ((get(row) + d) % c + c) % c); gm.audio.play("blip"); }

    boolean isSwatch(int row) { return row == 1 || row == 3 || row == 5 || row == 7 || row == 8 || row == 11; }

    int swatchColor(int row, int i) {
        switch (row) {
            case 1: return Profile.SKIN[i]; case 3: return Profile.HAIR[i]; case 5: return Profile.TOP[i]; case 7: return Profile.BOTTOM[i];
            case 8: return Profile.SHOE[i]; case 11: return Profile.ACC[i]; default: return 0;
        }
    }

    String optText(int row, int i) {
        switch (row) {
            case 2: return Profile.HAIR_STYLE[i]; case 4: return Profile.PAT[i]; case 6: return Profile.BOTTOM_KIND[i];
            case 9: return Profile.HAT[i]; case 10: return Profile.GLASSES[i]; default: return "";
        }
    }

    // ------------------------------------------------------------------ DRAW HELPERS
    void notch(Graphics2D g, int x, int y, int w, int h, Color c) {
        g.setColor(c); g.fillRoundRect(x, y, w, h, 10, 10);
    }

    /** malinis na glass panel: bilugang sulok, manipis na hangganan */
    void bevel(Graphics2D g, int x, int y, int w, int h, Color fill, Color hi, Color lo) {
        notch(g, x, y, w, h, fill);
        g.setColor(hi.getAlpha() > 120 ? hi : new Color(255, 255, 255, 38)); g.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
    }

    void grain(Graphics2D g, int x, int y, int w, int h) { }

    void outline(Graphics2D g, int x, int y, int w, int h, int th, Color c) {
        Px.rect(g, x, y, w, th, c); Px.rect(g, x, y + h - th, w, th, c);
        Px.rect(g, x, y, th, h, c); Px.rect(g, x + w - th, y, th, h, c);
    }

    void stoneBtn(Graphics2D g, Rectangle r, String label, int sc, boolean hot, boolean on, Color tc) {
        notch(g, r.x, r.y, r.width, r.height, hot && on ? new Color(255, 255, 255, 235) : new Color(10, 14, 28, 150));
        g.setColor(hot && on ? new Color(255, 255, 255, 235) : new Color(255, 255, 255, 60)); g.drawRoundRect(r.x, r.y, r.width - 1, r.height - 1, 10, 10);
        Color c = !on ? new Color(255, 255, 255, 80) : hot ? INK : WH;
        Px.text(g, label, r.x + (r.width - Px.textW(label, sc)) / 2, r.y + (r.height - 7 * sc) / 2, sc, c);
    }

    void greenBtn(Graphics2D g, Rectangle r, String label, String sub, boolean hot, boolean on) {
        Color f = !on ? new Color(255, 255, 255, 40) : hot ? SUN_HOT : SUN;
        notch(g, r.x, r.y, r.width, r.height, f);
        boolean big = sub != null && !sub.isEmpty();
        Color tc = on ? INK : new Color(255, 255, 255, 110);
        if (!big) Px.text(g, label, r.x + (r.width - Px.textW(label, 2)) / 2, r.y + (r.height - 14) / 2, 2, tc);
        else {
            Px.text(g, label, r.x + (r.width - Px.textW(label, 2)) / 2, r.y + 6, 2, tc);
            Px.text(g, sub, r.x + (r.width - Px.textW(sub, 1)) / 2, r.y + 24, 1, on ? new Color(0x0b3a36) : new Color(255, 255, 255, 90));
        }
    }

    void plus(Graphics2D g, int cx, int cy, Color c) { Px.rect(g, cx - 6, cy - 1, 13, 3, c); Px.rect(g, cx - 1, cy - 6, 3, 13, c); }

    void icon(Graphics2D g, int kind, int x, int y, boolean active) {
        if (kind == 0) {   // aklat
            Px.rect(g, x, y + 1, 12, 10, new Color(0x6b4a2a)); Px.rect(g, x + 1, y + 2, 5, 8, new Color(0xf2e6b0)); Px.rect(g, x + 6, y + 2, 5, 8, new Color(0xe6d8a0)); Px.rect(g, x + 5, y + 1, 2, 10, new Color(0x3a2814));
        } else if (kind == 1) {   // ulo ng bata
            Px.rect(g, x + 2, y, 8, 4, new Color(0x2b1d16)); Px.rect(g, x + 2, y + 3, 8, 7, new Color(0xe0a878)); Px.rect(g, x + 4, y + 5, 1, 2, K); Px.rect(g, x + 7, y + 5, 1, 2, K); Px.rect(g, x + 1, y + 10, 10, 2, new Color(0xd9453b));
        } else {   // mundo
            Px.oval(g, x, y, 12, 12, new Color(0x41a6f6)); Px.rect(g, x + 3, y + 3, 4, 4, new Color(0x38b764)); Px.rect(g, x + 7, y + 6, 3, 3, new Color(0x38b764)); Px.rect(g, x + 2, y + 7, 2, 2, new Color(0x38b764));
        }
    }

    void pencil(Graphics2D g, int x, int y, boolean hot) {
        Color c = hot ? YEL : WH;
        for (int i = 0; i < 8; i++) Px.rect(g, x + i, y + 8 - i, 3, 3, c);
        Px.rect(g, x - 1, y + 10, 3, 3, SUB); Px.rect(g, x + 7, y - 1, 4, 4, new Color(0xd9453b));
    }

    // ---- larawan (thumbnail) ng mga mapa
    void cropTo(Graphics2D g, String id, int cx, int cy, int cw, int ch, int dw, int dh) {
        Maps.GameMap m = gm.maps.get(id);
        if (m == null || m.bg == null) { g.setColor(new Color(0x2a2a3a)); g.fillRect(0, 0, dw, dh); return; }
        int w = m.bg.getWidth(), h = m.bg.getHeight();
        cw = Math.min(cw, w); ch = Math.min(ch, h);
        int sx = Math.max(0, Math.min(w - cw, cx - cw / 2)), sy = Math.max(0, Math.min(h - ch, cy - ch / 2));
        g.drawImage(m.bg, 0, 0, dw, dh, sx, sy, sx + cw, sy + ch, null);
    }

    BufferedImage thumb(String key) {
        BufferedImage im = thumbs.get(key);
        if (im != null) return im;
        BufferedImage mid = new BufferedImage(160, 100, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = mid.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        boolean dark = false; Color tint = null;
        switch (key) {
            case "ch1": cropTo(g, "village", 480, 270, 480, 300, 160, 100); break;
            case "ch2": cropTo(g, "beach", 640, 400, 480, 300, 160, 100); break;
            case "ch3": cropTo(g, "bukid", 620, 560, 480, 300, 160, 100); tint = new Color(10, 10, 20, 170); break;
            case "cp0": cropTo(g, "house", 320, 180, 640, 360, 160, 100); break;
            case "cp1": cropTo(g, "village", 900, 520, 480, 300, 160, 100); break;
            case "cp2": { BufferedImage s = new BufferedImage(160, 90, BufferedImage.TYPE_INT_RGB); Graphics2D sg = s.createGraphics(); C2Art.sunsetFrame(sg, 3, 0); sg.dispose(); g.drawImage(s, 0, 0, 160, 100, null); break; }
            case "cp3": cropTo(g, "beach", 640, 400, 480, 300, 160, 100); tint = new Color(8, 12, 56, 160); break;
            case "cp4": cropTo(g, "jungle", 1000, 930, 480, 300, 160, 100); tint = new Color(0, 0, 24, 150); break;
            default: cropTo(g, "village", 1400, 600, 480, 300, 160, 100); break;
        }
        if (tint != null) { g.setColor(tint); g.fillRect(0, 0, 160, 100); }
        g.dispose();
        im = new BufferedImage(64, 40, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = im.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(mid, 0, 0, 64, 40, null); g2.dispose();
        thumbs.put(key, im);
        return im;
    }

    void drawThumb(Graphics2D g, String key, int x, int y, boolean locked) {
        Px.rect(g, x - 1, y - 1, 66, 42, BLACK);
        g.drawImage(thumb(key), x, y, null);
        if (locked) {   // kandado
            Px.rect(g, x + 25, y + 18, 14, 11, new Color(0xcfcfcf)); Px.rect(g, x + 27, y + 11, 10, 9, new Color(0xcfcfcf)); Px.rect(g, x + 29, y + 13, 6, 7, new Color(0x303030)); Px.rect(g, x + 31, y + 22, 2, 4, new Color(0x303030));
        }
    }

    // ------------------------------------------------------------------ DRAW
    void draw(Graphics2D g) {
        drawBg(g, scr == S.TITLE || scr == S.SLIDES ? 0 : 25);
        items.clear();
        switch (scr) {
            case TITLE: drawTitle(g); break;
            case CREATE: drawCreate(g); break;
            case PLAY: drawPlay(g); break;
            case SETTINGS: drawSettings(g); break;
            case SLIDES: drawSlides(g); break;
            case PROFILES: drawProfiles(g); break;
        }
        if (sel >= items.size()) sel = Math.max(0, items.size() - 1);
        if (toastT > 0) drawToast(g);
        if (confirmDel >= 0 && slots[confirmDel] != null) drawConfirm(g);
    }

    // ---------------------------------------------------------------- animated na background (4 eksena)
    BufferedImage layer;

    BufferedImage low;

    int bgScene = -1, bgFrom = -1, bgFade = 24;

    void drawBg(Graphics2D g, int dim) {
        int base, over; float a;
        if (bgScene >= 0) {
            if (bgFrom >= 0 && bgFade < 24) { base = bgFrom; over = bgScene; a = bgFade / 24f; } else { base = bgScene; over = bgScene; a = 0; }
        } else {
            int per = 900, fade = 80, ph = t % per; base = (t / per) % 4; over = (base + 1) % 4; a = ph > per - fade ? (ph - (per - fade)) / (float) fade : 0;
        }
        if (low == null) low = new BufferedImage(IW / 2, IH / 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D lg = low.createGraphics(); lg.scale(0.5, 0.5); scene(lg, base);
        if (a > 0 && over != base) {
            if (layer == null) layer = new BufferedImage(IW / 2, IH / 2, BufferedImage.TYPE_INT_RGB);
            Graphics2D l2 = layer.createGraphics(); l2.scale(0.5, 0.5); scene(l2, over); l2.dispose();
            lg.setTransform(new AffineTransform()); lg.setComposite(AlphaComposite.SrcOver.derive(a)); lg.drawImage(layer, 0, 0, null);
        }
        lg.dispose();
        Object oh = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(low, 0, 0, IW, IH, null);
        if (oh != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oh);
        boolean kidsScene = base == 0 && (over == 0 || a == 0) || over == 0 && a > 0;
        float ka = (base == 0 ? 1 - a : 0) + (over == 0 && over != base ? a : 0);
        if (bgScene >= 0 && scr == S.SLIDES) ka = 0;   // sa slide, ang mga tauhan ng kuwento ang nasa harap
        if (kidsScene && ka > 0.01f) { Composite o = g.getComposite(); g.setComposite(AlphaComposite.SrcOver.derive(Math.min(1f, ka))); drawKids(g); g.setComposite(o); }
        g.setPaint(new GradientPaint(0, 0, new Color(0, 0, 10, 70), 0, 60, new Color(0, 0, 10, 0))); g.fillRect(0, 0, IW, 60);
        g.setPaint(new GradientPaint(0, IH - 50, new Color(0, 0, 10, 0), 0, IH, new Color(0, 0, 10, 110))); g.fillRect(0, IH - 50, IW, 50);
        if (dim > 0) { g.setColor(new Color(6, 10, 24, dim)); g.fillRect(0, 0, IW, IH); }
    }

    static final String[] KIDS = {"khate", "joem", "cess", "kyle", "jose"};
    

    void drawKids(Graphics2D g) {
        int[] order = {1, 3, 0, 2, 4};
        for (int k : order) {
            int wf = new int[]{1, 0, 3, 0}[((t / 5) + k) % 4];
            int hop = Math.abs((int) Math.round(Math.sin(t * 0.3 + k * 1.7) * 2));
            int z = k % 2 == 0 ? 2 : 1;
            double fy = z == 2 ? 346 : 322 + (k % 3) * 6;
            g.setColor(new Color(0, 0, 0, 60)); g.fillOval((int) kidX(k) - 9 * z, (int) fy - 3, 18 * z, 6 * z);
            Art.zoom(g, Art.look(KIDS[k]), (int) kidX(k), (int) fy - hop * z, 3, z, "masaya", null, t, wf);
        }
    }

    final Scenes sc = new Scenes();
    void scene(Graphics2D g, int k) { sc.t = t; sc.scene(g, k); }
    double kidX(int k) { sc.t = t; return sc.kidX(k); }
    double kidFeet(int k) { return sc.kidFeet(k); }

    void crop(Graphics2D g, String id, float a) {
        Maps.GameMap m = gm.maps.get(id);
        if (m == null || m.bg == null) return;
        int w = m.bg.getWidth(), h = m.bg.getHeight(), cw = Math.min(IW, w), ch = Math.min(IH, h), seed = Math.abs(id.hashCode());
        int sx = (int) ((w - cw) * (0.5 + 0.5 * Math.sin(t * 0.0022 + seed % 7)));
        int sy = (int) ((h - ch) * (0.5 + 0.5 * Math.cos(t * 0.0015 + seed % 5)));
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, a))));
        g.drawImage(m.bg, 0, 0, IW, IH, sx, sy, sx + cw, sy + ch, null);
        g.setComposite(old);
    }

    void drawChar(Graphics2D g, Profile p, int cx, int feet, int zoom, int dir, int wf) {
        Art.zoom(g, p.toLook(), cx, feet, dir, zoom, "normal", null, t, wf);
    }

    Item add(Rectangle r, Consumer<Point> a) { Item it = new Item(r, a); items.add(it); return it; }

    void hint(Graphics2D g, String s) { Px.textC(g, s, IW / 2, IH - 14, 1, new Color(0xdde8f0)); }

    // ---- TITLE: karatula at banderitas
    void bunting(Graphics2D g) { }

    void drawTitle(Graphics2D g) {
        String logo = "BUHAY BATA";
        int lx = (IW - Px.textW(logo, 7)) / 2;
        Px.text(g, logo, lx + 2, 26 + 2, 7, new Color(0, 0, 0, 120));
        Px.text(g, logo, lx, 26, 7, WH);
        Px.rect(g, lx, 84, Px.textW(logo, 7), 2, SUN);

        String[] lab = {"MAGLARO", "PLAY ONLINE", "SETTINGS", "LUMABAS"};
        for (int i = 0; i < lab.length; i++) {
            final int ii = i;
            Rectangle r = new Rectangle(70, 140 + i * 36, 230, 30);
            stoneBtn(g, r, lab[i], 2, sel == items.size(), true, WH);
            add(r, pt -> {
                switch (ii) {
                    case 0: play(); break;
                    case 1: gm.audio.play("select"); play(); if (scr == S.PLAY) setTab(1); break;
                    case 2: gm.audio.play("select"); open(S.SETTINGS); break;
                    default: gm.audio.play("back"); gm.quitGame(); break;
                }
            });
        }
        Profile cp = profile != null ? profile : latest();
        bevel(g, 392, 112, 190, 226, PANEL, P_HI, P_LO);
        if (cp != null) {
            Px.textC(g, cp.name, 487, 124, 2, YEL);
            g.setColor(new Color(0, 0, 0, 70)); g.fillOval(452, 266, 70, 10);
            int bob = (int) Math.round(Math.sin(t * 0.07) * 1);
            drawChar(g, cp, 487, 272 + bob, 3, 0, 0);
        } else {
            Px.textC(g, "WALA PA", 487, 124, 2, WH);
            Px.textC(g, "NA KARAKTER", 487, 148, 1, SUB);
            g.setColor(new Color(255, 255, 255, 70)); g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{6f, 6f}, 0f));
            g.drawOval(447, 180, 80, 80); g.setStroke(new BasicStroke(1f));
            Px.textC(g, "+", 487, 204, 4, new Color(255, 255, 255, 110));
        }
        Rectangle cr = new Rectangle(402, 288, 170, 40);
        boolean hotc = sel == items.size();
        stoneBtn(g, cr, cp == null ? "GUMAWA" : "PALITAN", 2, hotc, true, WH);
        Px.textC(g, cp == null ? "NG KARAKTER" : "ANG KARAKTER", 487, 318, 1, hotc ? INK : SUB);
        add(cr, pt -> {
            gm.audio.play("select");
            if (profile == null) profile = latest();
            if (profile == null) newProfile(S.TITLE); else open(S.PROFILES);
        });
        hint(g, "ARROW KEYS + ENTER = PUMILI");
    }

    int setRow = 0;

    void settingsKey(int k, boolean repeat) {
        if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_ENTER) { if (!repeat) { Settings.save(); back(); } return; }
        if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) { setRow = (setRow + 2) % 3; gm.audio.play("blip"); }
        else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) { setRow = (setRow + 1) % 3; gm.audio.play("blip"); }
        else if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) adjustSetting(setRow, -1);
        else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) adjustSetting(setRow, 1);
    }

    void adjustSetting(int row, int d) {
        if (row == 0) Settings.music = Settings.clamp(Settings.music + d);
        else if (row == 1) Settings.sfx = Settings.clamp(Settings.sfx + d);
        else Settings.light = Math.max(3, Settings.clamp(Settings.light + d));
        gm.audio.refreshVolumes();
        gm.audio.play("blip");
    }

    void drawSettings(Graphics2D g) {
        Px.textC(g, "SETTINGS", IW / 2, 14, 3, WH);
        bevel(g, 90, 52, 460, 262, PANEL, P_HI, P_LO);
        String[] names = {"MUSIKA", "TUNOG", "LIWANAG"};
        int[] val = {Settings.music, Settings.sfx, Settings.light};
        for (int i = 0; i < 3; i++) {
            final int ii = i;
            int y = 72 + i * 42;
            boolean hot = setRow == i;
            if (hot) { g.setColor(ROW_HI); g.fillRoundRect(100, y - 6, 440, 34, 8, 8); }
            Px.text(g, names[i], 116, y + 6, 2, hot ? WH : SUB);
            Rectangle mn = new Rectangle(250, y, 26, 22), pl = new Rectangle(500, y, 26, 22);
            stoneBtn(g, mn, "-", 2, false, true, WH); stoneBtn(g, pl, "+", 2, false, true, WH);
            add(mn, p -> { setRow = ii; adjustSetting(ii, -1); }).nav = false;
            add(pl, p -> { setRow = ii; adjustSetting(ii, 1); }).nav = false;
            for (int k = 0; k < 10; k++) {
                Rectangle seg = new Rectangle(284 + k * 21, y + 2, 17, 18);
                g.setColor(k < val[i] ? (hot ? SUN_HOT : SUN) : new Color(255, 255, 255, 30)); g.fillRoundRect(seg.x, seg.y, seg.width, seg.height, 4, 4);
                final int kk = k;
                add(seg, p -> { setRow = ii; if (ii == 0) Settings.music = kk + 1; else if (ii == 1) Settings.sfx = kk + 1; else Settings.light = Math.max(3, kk + 1); gm.audio.refreshVolumes(); gm.audio.play("blip"); }).nav = false;
            }
        }
        Px.text(g, "KONTROL", 116, 204, 2, SUB);
        String[] ctl = {"WASD / ARROW = LAKAD    E / SPACE = KAUSAPIN, GAWIN", "SHIFT = TAKBO    F1 = BUMALIK SA MENU", "ESC = BUMALIK    MOUSE = I-CLICK ANG MGA BUTTON"};
        for (int i = 0; i < ctl.length; i++) Px.text(g, ctl[i], 116, 226 + i * 14, 1, new Color(0xdfe8f8));
        Rectangle ok = new Rectangle(240, 276, 160, 28);
        stoneBtn(g, ok, "TAPOS", 2, false, true, WH);
        add(ok, p -> { Settings.save(); gm.audio.play("back"); back(); });
        hint(g, "UP / DOWN = PUMILI    LEFT / RIGHT = ILIPAT");
    }

    // ---- CREATE (parang character screen ng Minecraft)
    void drawCreate(Graphics2D g) {
        Px.textC(g, editingExisting ? "BAGUHIN ANG ITSURA" : "GUMAWA NG MANLALARO", IW / 2, 10, 2, WH);
        Rectangle bk = new Rectangle(8, 6, 62, 18);
        stoneBtn(g, bk, "< BALIK", 1, hoverIdx == items.size(), true, WH);
        add(bk, pt -> back()).nav = false;

        // --- kaliwa: preview (paglubog ng araw, bahay kubo at puno ng niyog)
        bevel(g, 20, 30, 194, 296, PANEL, P_HI, P_LO);
        grain(g, 20, 30, 194, 296);
        g.setPaint(new GradientPaint(0, 38, new Color(255, 255, 255, 0), 0, 226, new Color(255, 255, 255, 34)));
        g.fillRoundRect(28, 38, 178, 188, 8, 8);
        
        g.setColor(new Color(0, 0, 0, 80)); g.fillOval(79, 214, 80, 12);        g.setColor(new Color(0, 0, 0, 80)); g.fillOval(79, 214, 80, 12);
        int d = DIRS[rotIdx % 4];
        drawChar(g, edit, 118, 222, 4, d, d == 0 ? 0 : (t / 7) % 4);
        Rectangle rl = new Rectangle(34, 200, 22, 18), rr = new Rectangle(178, 200, 22, 18);
        stoneBtn(g, rl, "<", 1, hoverIdx == items.size(), true, WH);
        add(rl, pt -> { rotIdx = (rotIdx + 3) % 4; rotHold = 300; gm.audio.play("blip"); }).nav = false;
        stoneBtn(g, rr, ">", 1, hoverIdx == items.size(), true, WH);
        add(rr, pt -> { rotIdx = (rotIdx + 1) % 4; rotHold = 300; gm.audio.play("blip"); }).nav = false;
        // pangalan
        Px.text(g, "PANGALAN", 28, 231, 1, SUB);
        Rectangle nf = new Rectangle(28, 243, 178, 20);
        Px.rect(g, nf.x, nf.y, nf.width, nf.height, BLACK); Px.rect(g, nf.x + 1, nf.y + 1, nf.width - 2, nf.height - 2, INSET);
        if (nameFocus) outline(g, nf.x, nf.y, nf.width, nf.height, 1, WH);
        String nm = edit.name.toUpperCase();
        if (nm.isEmpty() && !nameFocus) Px.text(g, "I-TYPE ANG PANGALAN", nf.x + 6, nf.y + 7, 1, new Color(0x777777));
        else Px.text(g, nm, nf.x + 6, nf.y + 7, 1, WH);
        if (nameFocus && (t / 20) % 2 == 0) Px.rect(g, nf.x + 6 + Px.textW(nm, 1) + 2, nf.y + 5, 5, 10, YEL);
        add(nf, pt -> { nameFocus = true; gm.audio.play("blip"); }).nav = false;
        Rectangle rb = new Rectangle(28, 269, 178, 20);
        stoneBtn(g, rb, "RANDOM", 1, hoverIdx == items.size(), true, WH);
        add(rb, pt -> { String keep = edit.name; edit.randomize(new java.util.Random()); edit.name = keep; gm.audio.play("select"); }).nav = false;
        Rectangle tb = new Rectangle(28, 294, 178, 26);
        boolean tFocus = !nameFocus && cGrp == TAB_ROWS[cTab].length;
        greenBtn(g, tb, "TAPOS", "", tFocus || hoverIdx == items.size(), true);
        add(tb, pt -> finishCreate()).nav = false;

        // --- kanan: mga kategorya
        bevel(g, 222, 30, 398, 296, PANEL, P_HI, P_LO);
        grain(g, 222, 30, 398, 296);
        for (int i = 0; i < TAB_NAMES.length; i++) {
            final int ii = i;
            Rectangle r = new Rectangle(230 + i * 62, 36, 60, 22);
            boolean on = cTab == i;
            bevel(g, r.x, r.y, r.width, r.height, on ? new Color(255, 255, 255, 60) : TAB_OFF, new Color(255, 255, 255, on ? 200 : 38), P_LO);
            if (on) Px.rect(g, r.x + 2, r.y + r.height - 4, r.width - 4, 2, YEL);
            Px.textS(g, TAB_NAMES[i], r.x + (r.width - Px.textW(TAB_NAMES[i], 1)) / 2, r.y + 7, 1, on ? WH : SUB);
            add(r, pt -> { cTab = ii; cGrp = 0; nameFocus = false; gm.audio.play("blip"); }).nav = false;
        }
        Px.rect(g, 230, 62, 382, 256, BLACK); Px.rect(g, 231, 63, 380, 254, INSET);
        int gy = 70;
        int[] rows = TAB_ROWS[cTab];
        for (int gi = 0; gi < rows.length; gi++) {
            final int row = rows[gi], gidx = gi;
            boolean foc = !nameFocus && cGrp == gi;
            if (foc) { Px.rect(g, 234, gy, 3, 9, YEL); }
            Px.text(g, ROW_LABEL[row], 242, gy + 1, 1, foc ? YEL : new Color(0xd0d0d0));
            int cx = 240, cy = gy + 14, lineH = 28;
            for (int i = 0; i < count(row); i++) {
                final int ii = i;
                int w = isSwatch(row) ? 32 : Px.textW(optText(row, i), 1) + 16, h = 22;
                if (cx + w > 604) { cx = 240; cy += lineH; }
                Rectangle r = new Rectangle(cx, cy, w, h);
                boolean sl = get(row) == i, hv = hoverIdx == items.size();
                if (isSwatch(row)) {
                    int ox = r.x + (w - 22) / 2;
                    Px.oval(g, ox, r.y, 22, 22, BLACK); Px.oval(g, ox + 1, r.y + 1, 20, 20, new Color(swatchColor(row, i)));
                    Px.oval(g, ox + 5, r.y + 4, 6, 4, new Color(255, 255, 255, 90));
                    if (sl || hv) { g.setColor(sl ? YEL : WH); g.setStroke(new BasicStroke(sl ? 2f : 1f)); g.drawOval(ox - 3, r.y - 3, 27, 27); g.setStroke(new BasicStroke(1f)); }
                } else {
                    bevel(g, r.x, r.y, w, h, sl ? SUN : (hv ? ROW_HI : ROW), sl ? SUN_HOT : new Color(255, 255, 255, 38), P_LO);
                    Px.textS(g, optText(row, i), r.x + 8, r.y + 8, 1, sl ? WH : new Color(0xd4d4d4));
                }
                add(r, pt -> { set(row, ii); cGrp = gidx; nameFocus = false; gm.audio.play("blip"); }).nav = false;
                cx += w + 4;
            }
            gy = cy + lineH + 12;
        }
        hint(g, nameFocus ? "I-TYPE ANG PANGALAN   ENTER = SUSUNOD   ESC = BUMALIK" : "ARROWS = PUMILI   TAB = SUSUNOD NA BAHAGI   ENTER = TAPOS   ESC = BUMALIK");
    }

    // ---- PLAY ("Worlds" screen ng Minecraft)
    int cy;   // kasalukuyang y sa loob ng listahan
    int sv() { return Math.round(scrollV); }
    /** malambot na scroll: ang `scroll` ang target, ang scrollV ang ipinapakita */
    void smoothScroll() {
        int maxS = Math.max(0, contentH - VH);
        if (scroll > maxS) scroll = maxS;
        if (scroll < 0) scroll = 0;
        scrollV += (scroll - scrollV) * 0.2f;
        if (Math.abs(scroll - scrollV) < 0.4f) scrollV = scroll;
    }
    void scrollBar(Graphics2D g) {
        int maxS = Math.max(0, contentH - VH), sbx = VX + VW + 5;
        g.setColor(new Color(255, 255, 255, 22)); g.fillRoundRect(sbx, VY, 5, VH, 5, 5);
        if (maxS > 0) { int th = Math.max(24, VH * VH / contentH), ty = VY + Math.round((VH - th) * (scrollV / maxS)); g.setColor(new Color(255, 255, 255, 120)); g.fillRoundRect(sbx, ty, 5, th, 5, 5); }
    }

    Item listItem(int h, Consumer<Point> a) {
        Item it = add(new Rectangle(VX, VY + cy - sv(), VW, h), a);
        it.inList = true; it.cy = cy; it.ch = h;
        return it;
    }

    void section(Graphics2D g, String s) {
        cy += 2;
        int y = VY + cy - sv() + 4;
        g.setColor(YEL); g.fillPolygon(new int[]{VX + 4, VX + 8, VX + 12, VX + 8}, new int[]{y + 3, y - 1, y + 3, y + 7}, 4);
        Px.text(g, s, VX + 18, y, 1, SUB);
        int ex = VX + 18 + Px.textW(s, 1) + 8;
        for (int x = ex; x < VX + VW - 4; x += 4) Px.rect(g, x, y + 3, 2, 1, new Color(255, 255, 255, 40));
        cy += 16;
    }

    /** hugis tiket ng peryahan: may butas at tuldok-tuldok */
    void rowBase(Graphics2D g, Rectangle r, boolean hot) {
        if (hot) {
            notch(g, r.x, r.y, r.width, r.height, BLACK); notch(g, r.x + 1, r.y + 1, r.width - 2, r.height - 2, YEL); notch(g, r.x + 3, r.y + 3, r.width - 6, r.height - 6, ROW_HI);
        } else bevel(g, r.x, r.y, r.width, r.height, ROW, new Color(255, 255, 255, 38), P_LO);
        Px.oval(g, r.x + 71, r.y - 4, 9, 9, INSET); Px.oval(g, r.x + 71, r.y + r.height - 5, 9, 9, INSET);
        for (int y = r.y + 7; y < r.y + r.height - 6; y += 4) Px.rect(g, r.x + 75, y, 1, 2, INSET);
    }

    void chapterRow(Graphics2D g, String thumbKey, boolean locked, String title, String sub, String status, Color stC, Consumer<Point> act) {
        boolean hot = sel == items.size();
        Item it = listItem(RH, act);
        Rectangle r = it.r;
        rowBase(g, r, hot);
        drawThumb(g, thumbKey, r.x + 6, r.y + 4, locked);
        Px.textS(g, title, r.x + 78, r.y + 8, 2, locked ? new Color(0x8a8a8a) : WH);
        Px.text(g, sub, r.x + 78, r.y + 30, 1, SUB);
        if (status != null) Px.text(g, status, r.x + r.width - 10 - Px.textW(status, 1), r.y + 10, 1, stC);
        cy += RH + 4;
    }

    void cpRow(Graphics2D g, int i) {
        final int ii = i;
        boolean unlocked = Profile.OPEN_ALL || i <= Math.max(0, profile.ch2Reached);
        boolean reached = i <= profile.ch2Reached || profile.ch2Done;
        String[] sub = {"KAINAN KASAMA SI NANAY", "CARTOONS O SARANGGOLA", "PAGLUBOG NG ARAW SA DAGAT", "GITARA AT ALITAPTAP", "KUWENTO AT HORROR MINI GAME"};
        boolean hot = sel == items.size();
        Item it = listItem(RH, pt -> { gm.audio.play("select"); startChapter2(ii); });
        it.on = unlocked;
        Rectangle r = it.r;
        rowBase(g, r, hot);
        drawThumb(g, "cp" + i, r.x + 6, r.y + 4, !unlocked);
        Px.text(g, (i + 1) + ".", r.x + 78, r.y + 11, 1, YEL);
        Px.textS(g, Profile.CP_NAMES[i], r.x + 94, r.y + 11, 1, unlocked ? WH : new Color(0x8a8a8a));
        Px.text(g, sub[i], r.x + 78, r.y + 30, 1, SUB);
        String st = !unlocked ? "NAKA-LOCK" : reached ? "NAABOT `" : (i == 0 ? "UMPISA" : "");
        if (!st.isEmpty()) Px.text(g, st, r.x + r.width - 10 - Px.textW(st, 1), r.y + 30, 1, reached ? LIME : CYAN);
        cy += RH + 4;
    }

    void profileRow(Graphics2D g, int slot) {
        final int ii = slot;
        Profile p = slots[slot];
        boolean hot = sel == items.size();
        Item it = listItem(RH, pt -> { profile = slots[ii]; saveCurrent(); gm.audio.play("start"); open(S.TITLE); });
        Rectangle r = it.r;
        rowBase(g, r, hot);
        Px.rect(g, r.x + 6, r.y + 4, 64, 40, new Color(0xffb27a));
        Px.rect(g, r.x + 6, r.y + 32, 64, 12, new Color(0x3d6b3a));
        drawChar(g, p, r.x + 38, r.y + 44, 1, 0, 0);
        Px.textS(g, p.name, r.x + 78, r.y + 6, 2, YEL);
        Px.text(g, p.progressLine1() + "    " + p.progressLine2(), r.x + 78, r.y + 28, 1, SUB);
        if (p == profile) Px.text(g, "NAGLALARO NGAYON", r.x + 78, r.y + 38, 1, LIME);
        else Px.text(g, "#" + (slot + 1), r.x + 78, r.y + 38, 1, new Color(0x777777));
        // pencil (baguhin ang itsura) at X (burahin)
        Rectangle pr = new Rectangle(r.x + r.width - 82, r.y + 6, 36, 36), dr = new Rectangle(r.x + r.width - 42, r.y + 6, 36, 36);
        boolean hp = hoverIdx == items.size();
        bevel(g, pr.x, pr.y, pr.width, pr.height, hp ? SUN : ROW, new Color(255, 255, 255, 38), P_LO);
        pencil(g, pr.x + 12, pr.y + 12, hp);
        add(pr, pt -> { profile = slots[ii]; editLook(slots[ii], S.PROFILES); }).nav = false;
        boolean hd = hoverIdx == items.size();
        bevel(g, dr.x, dr.y, dr.width, dr.height, hd ? new Color(0xe0455e) : ROW, new Color(255, 255, 255, 38), P_LO);
        Px.textS(g, "X", dr.x + 14, dr.y + 12, 2, hd ? WH : new Color(0xd05060));
        Item di = add(dr, pt -> { confirmDel = ii; gm.audio.play("blip"); });
        di.nav = false;
        it.del = () -> { confirmDel = ii; gm.audio.play("blip"); };
        cy += RH + 4;
    }

    // ---------------------------------------------------------------- PLAY: mga tab + mga card ng kabanata
    final BufferedImage[] sthumb = new BufferedImage[4];

    BufferedImage sceneThumb(int k) {
        if (sthumb[k] == null) {
            BufferedImage lo = new BufferedImage(320, 180, BufferedImage.TYPE_INT_RGB);
            Graphics2D lg = lo.createGraphics(); lg.scale(0.5, 0.5);
            Scenes sc2 = new Scenes(); sc2.dyn = false; sc2.t = 0; lg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF); sc2.scene(lg, k); lg.dispose();
            BufferedImage th = new BufferedImage(170, 96, BufferedImage.TYPE_INT_RGB);
            Graphics2D tg = th.createGraphics(); tg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            tg.drawImage(lo, 0, 0, 170, 96, null); tg.dispose();
            sthumb[k] = th;
        }
        return sthumb[k];
    }

    List<String> wrap(String s, int maxChars) {
        List<String> out = new ArrayList<>(); StringBuilder cur = new StringBuilder();
        for (String w : s.split(" ")) { if (cur.length() + w.length() + 1 > maxChars && cur.length() > 0) { out.add(cur.toString()); cur.setLength(0); } if (cur.length() > 0) cur.append(' '); cur.append(w); }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    void drawPlay(Graphics2D g) {
        if (profile == null) { open(S.TITLE); return; }
        smoothScroll();
        String[] tn = {"KABANATA", "MALAYANG MUNDO", "ANG LARO KO"};
        int tw = 190, tgap = 8, tx0 = (IW - (3 * tw + 2 * tgap)) / 2;
        final List<Rectangle> tabR = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Rectangle r = new Rectangle(tx0 + i * (tw + tgap), 12, tw, 28);
            tabR.add(r);
            boolean on = tab == i;
            notch(g, r.x, r.y, r.width, r.height, on ? SUN : new Color(10, 14, 28, 150));
            if (!on) { g.setColor(new Color(255, 255, 255, 50)); g.drawRoundRect(r.x, r.y, r.width - 1, r.height - 1, 10, 10); }
            Px.text(g, tn[i], r.x + (r.width - Px.textW(tn[i], 2)) / 2, r.y + 7, 2, on ? INK : WH);
        }
        String who = "MANLALARO: " + profile.name;
        Px.textS(g, who, IW - 12 - Px.textW(who, 1), 46, 1, new Color(0xe6eef6));
        Shape oldClip = g.getClip();
        if (tab != 0) { bevel(g, PX, PY + 24, PW, PH - 24, PANEL, P_HI, P_LO); g.setClip(VX - 1, VY, VW + 2, VH); }
        cy = 0;
        if (tab == 0) {
            String[] sub = {"ANG UMAGA SA BARANGAY MAY BITAW", "ANG HAPON AT GABI", "MALAPIT NA! ABANGAN ANG SUSUNOD"};
            String[] st = {profile.ch1Done ? "TAPOS `" : "SIMULAN", profile.ch2Done ? "TAPOS `" : (profile.ch2Reached >= 0 ? Profile.shortCp(profile.ch2Reached) : "SIMULAN"), "MALAPIT NA"};
            Color[] stc = {profile.ch1Done ? LIME : SUN, profile.ch2Done ? LIME : SUN, ORANGE};
            int[] scn = {3, 0, 2};
            int cw = 190, ch = 244, gap = 14, x0 = (IW - (3 * cw + 2 * gap)) / 2;
            for (int i = 0; i < 3; i++) {
                final int ii = i;
                boolean locked = i == 2, hot = sel == items.size();
                int x = x0 + i * (cw + gap), y = 56 - (hot ? 4 : 0);
                Rectangle r = new Rectangle(x, y, cw, ch);
                bevel(g, x, y, cw, ch, hot ? new Color(24, 36, 70, 215) : PANEL, hot ? SUN : P_HI, P_LO);
                if (hot) { g.setColor(SUN); g.setStroke(new BasicStroke(2f)); g.drawRoundRect(x, y, cw - 1, ch - 1, 10, 10); g.setStroke(new BasicStroke(1f)); }
                g.drawImage(sceneThumb(scn[i]), x + 10, y + 10, null);
                if (locked) {
                    g.setColor(new Color(6, 10, 24, 150)); g.fillRect(x + 10, y + 10, 170, 96);
                    Px.rect(g, x + 88, y + 52, 14, 12, WH); g.setColor(WH); g.setStroke(new BasicStroke(2f)); g.drawArc(x + 90, y + 40, 10, 16, 0, 180); g.setStroke(new BasicStroke(1f));
                }
                Px.textC(g, "KABANATA " + (i + 1), x + cw / 2, y + 116, 2, locked ? SUB : YEL);
                List<String> ln = wrap(sub[i], 28);
                for (int k = 0; k < ln.size() && k < 2; k++) Px.textC(g, ln.get(k), x + cw / 2, y + 144 + k * 12, 1, SUB);
                Px.textC(g, st[i], x + cw / 2, y + 190, 1, stc[i]);
                Rectangle bt = new Rectangle(x + 20, y + ch - 36, cw - 40, 24);
                stoneBtn(g, bt, locked ? "MALAPIT NA" : "PUMILI", 1, hot, !locked, WH);
                add(r, pt -> {
                    gm.audio.play("select");
                    if (ii == 2) toast("MALAPIT NA ANG KABANATA 3!", "ABANGAN ANG SUSUNOD NA BAHAGI NG BUHAY BATA.");
                    else openSlides(ii + 1);
                });
            }
        } else if (tab == 1) {
            lan.startScan();
            boolean hosting = lan.hosting();
            boolean hot = sel == items.size();
            Item hi = listItem(34, pt -> toggleHost());
            greenBtn(g, hi.r, hosting ? "ITIGIL ANG PAG-HOST" : "MAG-HOST NG BAGONG MUNDO", "", hot, true);
            cy += 38;
            if (hosting) {
                if (lan.hostReady) {
                    java.util.List<String> ips = LanGame.localIps();
                    String ip = ips.isEmpty() ? "127.0.0.1" : ips.get(0);
                    chapterRow(g, "ch2", false, "PUMASOK SA SARILING MUNDO", "HOSTING KA!  HANGGANG 12 BATA  -  " + ip + ":" + lan.hostPort, "PUMASOK", LIME, pt -> joinGame("127.0.0.1", lan.hostPort));
                    section(g, "QR PARA SA PHONE (PAREHONG WI-FI / HOTSPOT)");
                    String url = "http://" + ip + ":" + lan.hostPort + "/";
                    if (!url.equals(qrUrl)) { qrUrl = url; try { qrObj = new Qr(url); } catch (Exception e) { qrObj = null; } }
                    int qz = 3, qh = qrObj == null ? 0 : (qrObj.size + 6) * qz;
                    if (qrObj != null) {
                        int qy = VY + cy - sv() + 2, qx = VX + 14;
                        bevel(g, VX, qy - 2, VW, qh + 4, PANEL, P_HI, P_LO);
                        Px.rect(g, qx, qy, qh, qh, Color.WHITE);
                        for (int yy = 0; yy < qrObj.size; yy++) for (int xx = 0; xx < qrObj.size; xx++) if (qrObj.get(xx, yy)) Px.rect(g, qx + (xx + 3) * qz, qy + (yy + 3) * qz, qz, qz, Color.BLACK);
                        Px.text(g, "I-SCAN GAMIT ANG CAMERA NG PHONE", qx + qh + 14, qy + 12, 1, WH);
                        Px.text(g, url.toUpperCase(), qx + qh + 14, qy + 30, 1, YEL);
                        Px.text(g, "BUBUKAS ANG LARO SA BROWSER NG PHONE.", qx + qh + 14, qy + 48, 1, SUB);
                        cy += qh + 10;
                    }
                } else chapterRow(g, "ch2", true, "SINISIMULAN ANG SERVER" + ".".repeat(1 + (t / 15) % 3), "SANDALI LANG...", "", SUB, pt -> { });
                if (!lan.hostErr.isEmpty()) { Px.text(g, lan.hostErr, VX + 8, VY + cy - sv() + 2, 1, new Color(0xff8a7a)); cy += 14; }
            }
            java.util.List<LanGame.Game> found = lan.list();
            section(g, "MGA LARO SA WI-FI / HOTSPOT  (FOUND " + found.size() + ")");
            for (LanGame.Game gm0 : found) {
                final LanGame.Game fg = gm0;
                chapterRow(g, "ch2", false, gm0.name.toUpperCase(), gm0.ip + " : " + gm0.port + "   " + gm0.players + "/" + gm0.max + " BATA", "JOIN", LIME, pt -> joinGame(fg.ip, fg.port));
            }
            if (found.isEmpty()) {
                Px.text(g, lan.scanErr.isEmpty() ? "NAGHAHANAP NG MGA LARO" + ".".repeat(1 + (t / 20) % 3) : "HINDI MABUKSAN ANG PORT 47777", VX + 10, VY + cy - sv() + 4, 1, SUB);
                cy += 16;
                Px.text(g, "KAILANGAN NASA PAREHONG WI-FI O HOTSPOT. WALANG DOMAIN, WALANG INTERNET.", VX + 10, VY + cy - sv() + 2, 1, SUB);
                cy += 14;
            }
        } else {
            section(g, "MGA LARO MULA SA NA-UNLOCK MONG KABANATA");
            boolean c1 = profile.ch1Done || profile.ch1Levels > 0 || true;   // laging bukas ang Kabanata 1
            int r2 = profile.ch2Done ? 4 : profile.ch2Reached;
            Object[][] games = {
                {"ch1", "MGA ANTAS NG KABANATA 1", "KABANATA 1 - ANG UMAGA SA BARANGAY", c1},
                {"cp1", "SARANGGOLA", "KABANATA 2 - HAPON", r2 >= 1},
                {"cp1", "CARTOONS", "KABANATA 2 - HAPON", r2 >= 1},
                {"cp4", "KUWENTO NI LOLO JHOLO", "KABANATA 2 - HORROR MINI GAME", r2 >= 4}};
            for (Object[] gmx : games) {
                boolean ok = (Boolean) gmx[3];
                chapterRow(g, (String) gmx[0], !ok, (String) gmx[1], (String) gmx[2], ok ? "UNDER DEV" : "NAKA-LOCK", ok ? ORANGE : SUB,
                    pt -> { gm.audio.play("back"); toast("UNDER DEVELOPMENT PA ANG ANG LARO KO!", ok2(gmx) ? "MGA LARO LANG ITO MULA SA MGA NA-UNLOCK MONG KABANATA." : "I-UNLOCK MUNA ANG KABANATANG ITO."); });
            }
        }
        contentH = cy + 4;
        g.setClip(oldClip);
        for (int i = 0; i < 3; i++) { final int ii = i; add(tabR.get(i), pt -> { if (tab != ii) setTab(ii); }).nav = false; }
        if (tab != 0) scrollBar(g);
        else { Rectangle bk = new Rectangle(12, IH - 34, 100, 24); stoneBtn(g, bk, "< BUMALIK", 1, false, true, WH); add(bk, pt -> back()).nav = false; }
        hint(g, "ARROWS = PUMILI   TAB / 1 2 3 = TAB   ENTER = LARUIN   ESC = BUMALIK");
    }
    boolean ok2(Object[] g) { return (Boolean) g[3]; }

    // ---------------------------------------------------------------- SLIDES: checkpoint carousel (may EXIT slide sa dulo)
    int slCh = 1, slI = 0, slT = 0;
    static final int[] CH2_SCENE = {3, 1, 0, 2, 2};
    static final String[] CH2_QUOTE = {"\"TARA, KAIN NA TAYO!\"", "\"CARTOONS MUNA, O MAGPALIPAD NG SARANGGOLA?\"", "\"TAHIMIK LANG... MAGSISIMULA NA ANG PAGLUBOG.\"", "\"KANTA TAYO HABANG TUMUTUGTOG ANG GITARA.\"", "\"TABI-TABI PO... MAY KUWENTO SI LOLO JHOLO.\""};
    static final String[][] CH2_CHARS = {{"kim", "P", "lola"}, {"kyle", "P", "khate"}, {"joem", "P", "khate"}, {"kyle", "P", "cess"}, {"kyle", "lolo", "P"}};

    int slideCount() { return (slCh == 2 ? 5 : 1) + 1; }
    boolean exitSlide() { return slI >= slideCount() - 1; }
    int slideScene() { return exitSlide() ? 2 : (slCh == 2 ? CH2_SCENE[slI] : 3); }

    void openSlides(int ch) {
        slCh = ch; slI = ch == 2 && !profile.ch2Done ? Math.max(0, Math.min(4, profile.ch2Reached)) : 0;
        open(S.SLIDES);
        bgFrom = 0; bgScene = slideScene(); bgFade = 0; slT = 0;
    }

    void slideStep(int d) {
        int n = slideCount(); slI = ((slI + d) % n + n) % n;
        bgFrom = bgScene >= 0 ? bgScene : 0; bgScene = slideScene(); bgFade = 0; slT = 0; sel = 0; items.clear();
        gm.audio.play("blip");
    }

    void drawSlides(Graphics2D g) {
        if (profile == null) { open(S.TITLE); return; }
        int n = slideCount();
        Rectangle bk = new Rectangle(10, 8, 150, 22);
        stoneBtn(g, bk, "< MGA KABANATA", 1, false, true, WH);
        Px.textC(g, "KABANATA " + slCh, IW / 2, 12, 2, WH);
        if (exitSlide()) {
            bevel(g, 150, 54, 340, 250, PANEL, P_HI, P_LO);
            Px.textC(g, "SAAN NAMAN TAYO?", IW / 2, 68, 2, YEL);
            String[] sub = {"ANG UMAGA SA BARANGAY", "ANG HAPON AT GABI", "MALAPIT NA!"};
            for (int i = 0; i < 3; i++) {
                final int ii = i;
                Rectangle r = new Rectangle(170, 94 + i * 44, 300, 38);
                boolean hot = sel == items.size();
                stoneBtn(g, r, "", 2, hot, true, WH);
                Px.textC(g, "KABANATA " + (i + 1), r.x + r.width / 2, r.y + 6, 2, hot ? INK : WH);
                Px.textC(g, sub[i], r.x + r.width / 2, r.y + 26, 1, hot ? INK : SUB);
                add(r, pt -> { gm.audio.play("select"); if (ii == 2) toast("MALAPIT NA ANG KABANATA 3!", "ABANGAN ANG SUSUNOD NA BAHAGI NG BUHAY BATA."); else openSlides(ii + 1); });
            }
            Rectangle hm = new Rectangle(170, 232, 300, 28);
            stoneBtn(g, hm, "BUMALIK SA MENU", 2, sel == items.size(), true, WH);
            add(hm, pt -> { gm.audio.play("back"); open(S.TITLE); });
        } else {
            String title = slCh == 2 ? Profile.CP_NAMES[slI] : "ANG UMAGA SA BARANGAY";
            String quote = slCh == 2 ? CH2_QUOTE[slI] : "\"SABADO NG UMAGA... MAY MGA GAWAIN SI NANAY KIM.\"";
            String[] cs = slCh == 2 ? CH2_CHARS[slI] : new String[]{"kim", "P", "khate"};
            int rise = Math.max(0, 26 - slT * 2);
            for (int i = 0; i < 3; i++) {
                int cx = 190 + i * 130, feet = 246 + rise + (int) Math.round(Math.sin(t * 0.06 + i) * 2);
                g.setColor(new Color(0, 0, 0, 70)); g.fillOval(cx - 34, 242 + rise, 68, 10);
                if (cs[i].equals("P")) drawChar(g, profile, cx, feet, 3, 0, 0);
                else Art.zoom(g, Art.look(cs[i]), cx, feet, 0, 3, "masaya", null, t, 0);
            }
            boolean reached = slCh == 2 && (profile.ch2Done || slI <= profile.ch2Reached);
            Px.textC(g, title, IW / 2, 262, 2, YEL);
            Px.textC(g, quote, IW / 2, 283, 1, WH);
            if (reached) Px.textC(g, "NAABOT MO NA ITO", IW / 2, 298, 1, LIME);
            Rectangle go = new Rectangle(190, 314, 260, 26);
            greenBtn(g, go, slCh == 2 ? "ITULOY DITO" : "SIMULAN", "", sel == items.size(), true);
            final int cpv = slI, chv = slCh;
            add(go, pt -> { gm.audio.play("select"); if (chv == 1) startChapter1(); else startChapter2(cpv); });
        }
        // arrows + dots
        Rectangle lr = new Rectangle(8, 140, 28, 56), rr = new Rectangle(IW - 36, 140, 28, 56);
        stoneBtn(g, lr, "<", 3, false, true, WH); stoneBtn(g, rr, ">", 3, false, true, WH);
        add(lr, pt -> slideStep(-1)).nav = false; add(rr, pt -> slideStep(1)).nav = false;
        int dx0 = (IW - n * 14) / 2;
        for (int i = 0; i < n; i++) { g.setColor(i == slI ? YEL : new Color(255, 255, 255, 90)); g.fillRect(dx0 + i * 14, 350, i == slI ? 10 : 8, i == slI ? 6 : 4); }
        add(bk, pt -> back()).nav = false;
    }

    // ---------------------------------------------------------------- PROFILES: pumili / baguhin / burahin ang karakter
    void drawProfiles(Graphics2D g) {
        smoothScroll();
        Px.textC(g, "MGA KARAKTER", IW / 2, 8, 2, WH);
        bevel(g, PX, PY + 24, PW, PH - 24, PANEL, P_HI, P_LO);
        Shape oldClip = g.getClip();
        g.setClip(VX - 1, VY, VW + 2, VH);
        cy = 0;
        boolean hot = sel == items.size();
        boolean full = true;
        for (Profile p : slots) if (p == null) full = false;
        Item gi = listItem(34, pt -> newProfile(S.PROFILES));
        greenBtn(g, gi.r, "BAGONG KARAKTER", "", hot, !full);
        gi.on = !full;
        plus(g, gi.r.x + 30, gi.r.y + 17, INK);
        cy += 38;
        section(g, "MGA KARAKTER");
        for (int i = 0; i < slots.length; i++) if (slots[i] != null) profileRow(g, i);
        contentH = cy + 4;
        g.setClip(oldClip);
        scrollBar(g);
        Rectangle bk = new Rectangle(12, IH - 34, 100, 24);
        stoneBtn(g, bk, "< BUMALIK", 1, false, true, WH);
        add(bk, pt -> back()).nav = false;
        hint(g, "ENTER = PILIIN   DEL = BURAHIN   ESC = BUMALIK");
    }

    // ------------------------------------------------------------------ LOCAL GAME (Malayang Mundo, walang domain)
    static final Color BLUE = new Color(0x4a63b8), BLUE_HOT = new Color(0x7a93e6), BLUE_OFF = new Color(0x2a3566);

    void blueBtn(Graphics2D g, Rectangle r, String label, int sc, boolean hot, boolean on) {
        notch(g, r.x, r.y + 3, r.width, r.height, new Color(0x1a2358));
        notch(g, r.x, r.y, r.width, r.height, !on ? BLUE_OFF : hot ? BLUE_HOT : BLUE);
        if (label != null) Px.text(g, label, r.x + (r.width - Px.textW(label, sc)) / 2, r.y + (r.height - 7 * sc) / 2, sc, on ? WH : new Color(255, 255, 255, 110));
    }


    void toggleHost() {
        if (lan.hosting()) { lan.stopHost(); gm.audio.play("back"); return; }
        gm.audio.play("start");
        lan.hostName = (profile != null && profile.name != null && !profile.name.isEmpty() ? profile.name : "BUHAY BATA");
        lan.startHost();
    }

    String qrUrl = ""; Qr qrObj;

    void joinGame(String ip, int port) {
        gm.audio.play("start"); lan.stopScan(); gm.startOnline(ip, port);
    }

    void drawToast(Graphics2D g) {
        int w = 470, x = (IW - w) / 2, y = 150, h = toast2.isEmpty() ? 34 : 52;
        bevel(g, x, y, w, h, new Color(0x2a1a10), new Color(0x6a4a2a), new Color(0x140a04));
        outline(g, x, y, w, h, 2, ORANGE);
        Px.textC(g, toast, IW / 2, y + 10, 1, YEL);
        if (!toast2.isEmpty()) Px.textC(g, toast2, IW / 2, y + 30, 1, WH);
    }

    void drawConfirm(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160)); g.fillRect(0, 0, IW, IH);
        bevel(g, 190, 130, 260, 110, PANEL, P_HI, P_LO);
        Px.textC(g, "BURAHIN SI " + slots[confirmDel].name + "?", IW / 2, 146, 1, DARKTXT);
        Px.textC(g, "MAWAWALA ANG PROFILE AT PROGRESS.", IW / 2, 166, 1, DARKTXT);
        stoneBtn(g, YES, "OO (Y)", 1, false, true, new Color(0xffb0b0));
        stoneBtn(g, NO, "HINDI (N)", 1, true, true, WH);
    }
}
