import java.awt.Color;
import java.io.*;
import java.util.Properties;

/**
 * PROFILE NG MANLALARO: pangalan, itsura (character creator) at progress (Kabanata 1 at 2 + checkpoint).
 * Nase-save sa  <user home>/.buhaybata/profiles.properties  (4 slot).
 */
final class Profile {
    /** gawing false sa huling bersyon kung gusto mong kailangan munang maabot ang bawat checkpoint */
    static final boolean OPEN_ALL = true;
    static final int SLOTS = 4;

    // ---- mga pagpipilian ng itsura (batang Pilipino)
    static final int[] SKIN = {0xf8d3b0, 0xf0b98a, 0xe0a878, 0xd49a66, 0xc08050, 0x9a6038};
    static final String[] HAIR_STYLE = {"SPIKY", "PONYTAIL", "PIGTAILS", "CAP", "ALON", "BUN", "MAIKLI"};
    static final int[] HAIR = {0x1b1420, 0x2b1d16, 0x6b4226, 0x8a3a20, 0xc9a24f, 0xcfcfcf, 0xe86a8a};
    static final String[] PAT = {"LISONG T-SHIRT", "GUHIT-GUHIT", "MAY KWELYO", "JERSEY"};
    static final int[] TOP = {0xd9453b, 0x41a6f6, 0x38b764, 0xf2c94c, 0xe8689a, 0xef7d57, 0x9a6ad9, 0xf0f0f0, 0x2aa8a0, 0x3a3a46};
    static final String[] BOTTOM_KIND = {"SHORTS / PANTALON", "PALDA"};
    static final int[] BOTTOM = {0x2f3d73, 0x2a2a36, 0x4a3a28, 0x8a7a50, 0x7a2f3f, 0x3a5a3a, 0x5a6a7a, 0xd98aa8};
    static final int[] SHOE = {0x4a3030, 0xf4f4f4, 0x2a2a36, 0xd9453b, 0x41a6f6};
    static final String[] HAT = {"WALA", "BUCKET HAT"};
    static final int[] ACC = {0xe8c547, 0xd9453b, 0x41a6f6, 0x38b764, 0xff77a8, 0xf4f4f4};
    static final String[] GLASSES = {"WALA", "MAY SALAMIN"};

    static final String[] CP_NAMES = {"TANGHALIAN SA BAHAY", "HAPON: CARTOONS AT SARANGGOLA", "SUNSET SA DAGAT", "GABI: GITARA SA DALAMPASIGAN", "KUWENTO NI LOLO JHOLO"};

    String name = "";
    int skin = 2, hairStyle = 0, hair = 0, pat = 0, top = 0, dress = 0, bottom = 0, shoe = 0, hat = 0, acc = 0, glasses = 0;
    // ---- progress
    boolean ch1Done; int ch1Levels, ch1Score;
    int ch2Reached = -1; boolean ch2Done;
    long lastPlayed;
    int slot = -1;

    Profile copy() {
        Profile p = new Profile();
        p.name = name; p.skin = skin; p.hairStyle = hairStyle; p.hair = hair; p.pat = pat; p.top = top; p.dress = dress; p.bottom = bottom;
        p.shoe = shoe; p.hat = hat; p.acc = acc; p.glasses = glasses; p.ch1Done = ch1Done; p.ch1Levels = ch1Levels; p.ch1Score = ch1Score;
        p.ch2Reached = ch2Reached; p.ch2Done = ch2Done; p.lastPlayed = lastPlayed; p.slot = slot;
        return p;
    }

    /** ang Look na gagamitin ng buong laro para sa manlalaro */
    Art.Look toLook() {
        Art.Look L = Art.mk(SKIN[skin], HAIR[hair], TOP[top], BOTTOM[bottom], hairStyle, ACC[acc]);
        L.shoe = new Color(SHOE[shoe]); L.hat = hat; L.glasses = glasses == 1; L.dress = dress == 1; L.pat = pat;
        return L;
    }

    void apply() { Art.LOOKS.put("player", toLook()); }

    /** maikling code ng itsura para maipakita ang custom na bata sa ibang manlalaro (Malayang Mundo) */
    String lookCode() { return skin + "," + hairStyle + "," + hair + "," + pat + "," + top + "," + dress + "," + bottom + "," + shoe + "," + hat + "," + acc + "," + glasses; }

    static Art.Look lookFromCode(String code) {
        try {
            String[] f = code.split(",");
            Profile p = new Profile();
            int[] v = new int[11]; for (int i = 0; i < 11; i++) v[i] = Integer.parseInt(f[i]);
            p.skin = Math.floorMod(v[0], SKIN.length); p.hairStyle = Math.floorMod(v[1], HAIR_STYLE.length); p.hair = Math.floorMod(v[2], HAIR.length);
            p.pat = Math.floorMod(v[3], PAT.length); p.top = Math.floorMod(v[4], TOP.length); p.dress = v[5] == 1 ? 1 : 0;
            p.bottom = Math.floorMod(v[6], BOTTOM.length); p.shoe = Math.floorMod(v[7], SHOE.length); p.hat = Math.max(0, v[8]); p.acc = Math.floorMod(v[9], ACC.length); p.glasses = v[10] == 1 ? 1 : 0;
            return p.toLook();
        } catch (Exception e) { return null; }
    }

    void randomize(java.util.Random r) {
        skin = r.nextInt(SKIN.length); hairStyle = r.nextInt(HAIR_STYLE.length); hair = r.nextInt(5); pat = r.nextInt(PAT.length);
        top = r.nextInt(TOP.length); dress = r.nextInt(3) == 0 ? 1 : 0; bottom = r.nextInt(BOTTOM.length); shoe = r.nextInt(SHOE.length);
        hat = r.nextInt(4) == 0 ? 1 : 0; acc = r.nextInt(ACC.length); glasses = r.nextInt(5) == 0 ? 1 : 0;
    }

    String progressLine1() { return ch1Done ? "KAB 1: TAPOS `" : "KAB 1: HINDI PA TAPOS"; }
    String progressLine2() {
        if (ch2Done) return "KAB 2: TAPOS `";
        if (ch2Reached >= 0) return "KAB 2: " + shortCp(ch2Reached);
        return "KAB 2: WALA PA";
    }
    static String shortCp(int i) { String[] s = {"TANGHALIAN", "HAPON", "SUNSET", "GITARA", "KWENTO NI LOLO"}; return s[Math.max(0, Math.min(4, i))]; }

    // ---------------------------------------------------------------- save / load
    static File file() { return new File(new File(System.getProperty("user.home", "."), ".buhaybata"), "profiles.properties"); }

    private static final String[] KEYS = {"name", "skin", "hairStyle", "hair", "pat", "top", "dress", "bottom", "shoe", "hat", "acc", "glasses", "ch1Done", "ch1Levels", "ch1Score", "ch2Reached", "ch2Done", "lastPlayed"};

    private void put(Properties pr, String pre) {
        String[] v = {name, "" + skin, "" + hairStyle, "" + hair, "" + pat, "" + top, "" + dress, "" + bottom, "" + shoe, "" + hat, "" + acc, "" + glasses,
            "" + ch1Done, "" + ch1Levels, "" + ch1Score, "" + ch2Reached, "" + ch2Done, "" + lastPlayed};
        for (int i = 0; i < KEYS.length; i++) pr.setProperty(pre + KEYS[i], v[i]);
    }

    private static int num(Properties p, String k, int def, int max) {
        try { int v = Integer.parseInt(p.getProperty(k, "" + def)); return Math.max(-1, Math.min(max, v)); } catch (Exception e) { return def; }
    }

    private static Profile get(Properties p, String pre) {
        if (p.getProperty(pre + "name") == null) return null;
        Profile r = new Profile();
        r.name = p.getProperty(pre + "name", "JUAN");
        r.skin = num(p, pre + "skin", 2, SKIN.length - 1); r.hairStyle = num(p, pre + "hairStyle", 0, HAIR_STYLE.length - 1); r.hair = num(p, pre + "hair", 0, HAIR.length - 1);
        r.pat = num(p, pre + "pat", 0, PAT.length - 1); r.top = num(p, pre + "top", 0, TOP.length - 1); r.dress = num(p, pre + "dress", 0, 1);
        r.bottom = num(p, pre + "bottom", 0, BOTTOM.length - 1); r.shoe = num(p, pre + "shoe", 0, SHOE.length - 1); r.hat = num(p, pre + "hat", 0, 1);
        r.acc = num(p, pre + "acc", 0, ACC.length - 1); r.glasses = num(p, pre + "glasses", 0, 1);
        for (String f : new String[]{"skin", "hairStyle", "hair", "pat", "top", "dress", "bottom", "shoe", "hat", "acc", "glasses"}) { /* walang negatibo */ }
        r.skin = Math.max(0, r.skin); r.hairStyle = Math.max(0, r.hairStyle); r.hair = Math.max(0, r.hair); r.pat = Math.max(0, r.pat); r.top = Math.max(0, r.top);
        r.dress = Math.max(0, r.dress); r.bottom = Math.max(0, r.bottom); r.shoe = Math.max(0, r.shoe); r.hat = Math.max(0, r.hat); r.acc = Math.max(0, r.acc); r.glasses = Math.max(0, r.glasses);
        r.ch1Done = Boolean.parseBoolean(p.getProperty(pre + "ch1Done", "false")); r.ch1Levels = Math.max(0, num(p, pre + "ch1Levels", 0, 3)); r.ch1Score = Math.max(0, num(p, pre + "ch1Score", 0, 99999));
        r.ch2Reached = num(p, pre + "ch2Reached", -1, 4); r.ch2Done = Boolean.parseBoolean(p.getProperty(pre + "ch2Done", "false"));
        try { r.lastPlayed = Long.parseLong(p.getProperty(pre + "lastPlayed", "0")); } catch (Exception e) { r.lastPlayed = 0; }
        return r;
    }

    static Profile[] loadAll() {
        Profile[] a = new Profile[SLOTS];
        Properties p = new Properties();
        File f = file();
        if (f.isFile()) try (Reader r = new InputStreamReader(new FileInputStream(f), "UTF-8")) { p.load(r); } catch (Exception e) { /* walang save pa */ }
        for (int i = 0; i < SLOTS; i++) { a[i] = get(p, "s" + i + "."); if (a[i] != null) a[i].slot = i; }
        return a;
    }

    static void saveAll(Profile[] a) {
        Properties p = new Properties();
        for (int i = 0; i < a.length; i++) if (a[i] != null) a[i].put(p, "s" + i + ".");
        File f = file();
        try {
            f.getParentFile().mkdirs();
            try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) { p.store(w, "Buhay Bata profiles"); }
        } catch (Exception e) { /* hindi makapag-save: tuloy pa rin ang laro */ }
    }
}
