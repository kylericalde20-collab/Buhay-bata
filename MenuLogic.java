import java.util.*;

/**
 * ANG UTAK NG HOME SCREEN (nasa Java). Ang Godot ay nagpapakita lang at nagpapadala ng mga aksyon.
 *
 *   Godot -> Java : {"t":"hello"} {"t":"create_profile","name":"MARIA"} {"t":"pick_profile","slot":0} {"t":"delete_profile","slot":0}
 *                   {"t":"continue"} {"t":"start","chapter":2,"cp":3} {"t":"free_world"} {"t":"chapter3"}
 *                   (para sa gameplay mamaya)  {"t":"checkpoint","cp":3} {"t":"chapter_done","chapter":1,"score":120}
 *   Java -> Godot : {"t":"menu",...}  {"t":"start","chapter":..,"cp":..,"label":..}  {"t":"toast","text":..,"text2":..}
 */
final class MenuLogic {
    /** palitan ito para ikonekta ang totoong gameplay (Swing, o Godot scene mamaya) */
    interface GameLauncher { boolean launch(Profile p, int chapter, int cp); }
    /** binubuksan ang character creator (slot -1 = bago) */
    interface CreatorLauncher { boolean open(int slot); }
    CreatorLauncher creator = slot -> { System.out.println("[CREATOR] slot " + slot); return true; };

    /** binabago ng MenuServer: binubuksan ang Swing game window. Ibalik ang false kung hindi mabuksan. */
    GameLauncher launcher = (p, ch, cp) -> { System.out.println("[LAUNCH] " + p.name + " -> kabanata " + ch + " checkpoint " + cp); return true; };
    final Profile[] slots = new Profile[Profile.SLOTS];
    int activeSlot = -1;

    MenuLogic() { reload(); }

    void focusLatest() { long best = -1; for (int i = 0; i < slots.length; i++) if (slots[i] != null && slots[i].lastPlayed > best) { best = slots[i].lastPlayed; activeSlot = i; } }

    Profile active() { return activeSlot >= 0 ? slots[activeSlot] : null; }

    /** laging binabasa ulit ang save file (ang Swing game ang nagse-save ng checkpoint) */
    void reload() {
        Profile[] f = Profile.loadAll();
        System.arraycopy(f, 0, slots, 0, slots.length);
        if (activeSlot >= 0 && slots[activeSlot] == null) activeSlot = -1;
        if (activeSlot < 0) { long best = -1; for (int i = 0; i < slots.length; i++) if (slots[i] != null && slots[i].lastPlayed > best) { best = slots[i].lastPlayed; activeSlot = i; } }
    }

    // ------------------------------------------------------------------ data ng mga "lugar" sa carousel
    static Map<String, Object> ch(String key, double x, double sc) { return Json.obj("key", key, "x", x, "scale", sc); }

    static List<Object> places() {
        List<Object> l = new ArrayList<>();
        l.add(Json.obj("id", "village", "title", "BARANGAY MAY BITAW", "quote", "\"DITO NAGSISIMULA ANG LAHAT.\"", "image", "village", "tint", "#ffffff",
            "chars", List.of(ch("kim", 0.30, 1.0), ch("player", 0.50, 1.15), ch("khate", 0.70, 1.0))));
        l.add(Json.obj("id", "beach", "title", "ANG TABING-DAGAT", "quote", "\"ANG MALAMIG NA HANGIN AT AMOY-ASIN.\"", "image", "beach", "tint", "#ffffff",
            "chars", List.of(ch("cess", 0.32, 1.0), ch("kyle", 0.50, 1.1), ch("player", 0.68, 1.0))));
        l.add(Json.obj("id", "sunset", "title", "PAGLUBOG NG ARAW", "quote", "\"TAHIMIK LANG... MAGSISIMULA NA ANG PAGLUBOG.\"", "image", "sunset", "tint", "#ffd9b0",
            "chars", List.of(ch("joem", 0.30, 1.0), ch("player", 0.50, 1.15), ch("khate", 0.70, 1.0))));
        l.add(Json.obj("id", "bukid", "title", "BUKID NI LOLA KIM", "quote", "\"SARIWANG HANGIN, BERDENG PALAY.\"", "image", "bukid", "tint", "#ffffff",
            "chars", List.of(ch("lola", 0.36, 1.1), ch("kyle", 0.64, 1.0))));
        l.add(Json.obj("id", "sapa", "title", "SAPA NI JOSE", "quote", "\"TARA, LIGO TAYO SA ILOG!\"", "image", "sapa", "tint", "#ffffff",
            "chars", List.of(ch("jose", 0.36, 1.1), ch("joem", 0.64, 1.0))));
        l.add(Json.obj("id", "jungle", "title", "ANG GUBAT", "quote", "\"SINO ANG NAGTATAGO SA MGA PUNO?\"", "image", "jungle", "tint", "#e0f0d0",
            "chars", List.of(ch("jose", 0.30, 1.0), ch("player", 0.50, 1.15), ch("khate", 0.70, 1.0))));
        l.add(Json.obj("id", "night", "title", "GABI SA DALAMPASIGAN", "quote", "\"TABI-TABI PO... MAY KUWENTO SI LOLO JHOLO.\"", "image", "night", "tint", "#c8d4ff",
            "chars", List.of(ch("kyle", 0.30, 1.0), ch("lolo", 0.50, 1.15), ch("player", 0.70, 1.0))));
        return l;
    }

    // ------------------------------------------------------------------ pagbuo ng estado
    Map<String, Object> look(Profile p) {
        return Json.obj("skin", p.skin, "hairStyle", p.hairStyle, "hair", p.hair, "pat", p.pat, "top", p.top, "dress", p.dress, "bottom", p.bottom, "shoe", p.shoe, "hat", p.hat, "acc", p.acc, "glasses", p.glasses);
    }

    /** PNG (base64) ng mismong itsura ng karakter, para ipakita ng Godot */
    static String avatar(Profile p) {
        try {
            int z = 1, w = 40, h = 56;
            java.awt.image.BufferedImage im = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = im.createGraphics();
            synchronized (Art.class) { Art.zoom(g, p.toLook(), w / 2, h - 5, 0, z, "masaya", null, 0, 0); }
            g.dispose();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(im, "png", bo);
            return java.util.Base64.getEncoder().encodeToString(bo.toByteArray());
        } catch (Exception e) { return ""; }
    }

    static List<Object> slide(String title, String quote, String image, String tint, int cp, boolean locked, String sub, List<Object> chars) {
        return List.of(Json.obj("title", title, "quote", quote, "image", image, "tint", tint, "cp", cp, "locked", locked, "sub", sub, "chars", chars));
    }

    List<Object> slidesFor(int chapter) {
        List<Object> l = new ArrayList<>();
        Profile p = active();
        if (chapter == 1) {
            l.addAll(slide("ANG UMAGA SA BARANGAY", "\"SABADO NG UMAGA... MAY MGA GAWAIN SI NANAY KIM.\"", "morning", "#ffffff", 0, false, p != null && p.ch1Done ? "TAPOS NA ITO. PWEDE MONG ULITIN." : "ANG SIMULA NG BUHAY BATA", List.of(ch("kim", 0.30, 1.0), ch("player", 0.50, 1.15), ch("khate", 0.70, 1.0))));
        } else if (chapter == 2) {
            String[] img = {"morning", "beach", "sunset", "night", "night"};
            String[] tint = {"#ffe9b8", "#ffffff", "#ffffff", "#ffffff", "#b8a4d8"};
            String[] q = {"\"TARA, KAIN NA TAYO!\"", "\"CARTOONS MUNA, O MAGPALIPAD NG SARANGGOLA?\"", "\"TAHIMIK LANG... MAGSISIMULA NA ANG PAGLUBOG.\"", "\"KANTA TAYO HABANG TUMUTUGTOG ANG GITARA.\"", "\"TABI-TABI PO... MAY KUWENTO SI LOLO JHOLO.\""};
            List<List<Object>> chs = List.of(
                List.of(ch("kim", 0.30, 1.0), ch("player", 0.50, 1.15), ch("lola", 0.70, 1.0)),
                List.of(ch("kyle", 0.30, 1.0), ch("player", 0.50, 1.15), ch("khate", 0.70, 1.0)),
                List.of(ch("joem", 0.30, 1.0), ch("player", 0.50, 1.15), ch("khate", 0.70, 1.0)),
                List.of(ch("kyle", 0.30, 1.0), ch("player", 0.50, 1.15), ch("cess", 0.70, 1.0)),
                List.of(ch("kyle", 0.30, 1.0), ch("lolo", 0.50, 1.15), ch("player", 0.70, 1.0)));
            for (int i = 0; i < Profile.CP_NAMES.length; i++) {
                boolean unlocked = Profile.OPEN_ALL || (p != null && i <= Math.max(0, p.ch2Reached));
                String sub = p != null && (i <= p.ch2Reached || p.ch2Done) ? "NAABOT MO NA ITO" : (unlocked ? "" : "KUMPLETUHIN MUNA ANG NAKARAAN");
                l.addAll(slide(Profile.CP_NAMES[i], q[i], img[i], tint[i], i, !unlocked, sub, chs.get(i)));
            }
        } else {
            l.addAll(slide("MALAPIT NA!", "\"ABANGAN ANG SUSUNOD NA BAHAGI NG BUHAY BATA.\"", "night", "#9aa4d8", 0, true, "UNDER DEVELOPMENT", List.of(ch("player", 0.50, 1.15))));
        }
        return l;
    }

    Map<String, Object> profileJson(Profile p) {
        if (p == null) return null;
        return Json.obj("name", p.name, "slot", p.slot, "ch1Done", p.ch1Done, "ch2Reached", p.ch2Reached, "ch2Done", p.ch2Done, "look", look(p), "avatar", avatar(p));
    }

    /** ano ang gagawin ng malaking button sa baba (tulad ng "Continue Episode 1") */
    Map<String, Object> continueInfo() {
        if (active() == null) return Json.obj("label", "SIMULAN ANG LARO", "action", "new", "chapter", 0, "cp", 0, "sub", "GUMAWA NG BAGONG MANLALARO");
        Profile p = active();
        if (!p.ch1Done && p.ch2Reached < 0) return Json.obj("label", "ITULOY: KABANATA 1", "action", "start", "chapter", 1, "cp", 0, "sub", p.name + " - ANG UMAGA");
        if (p.ch2Done) return Json.obj("label", "ULITIN: KABANATA 2", "action", "start", "chapter", 2, "cp", 0, "sub", p.name + " - TAPOS NA ANG KABANATA 2");
        if (p.ch2Reached < 0) return Json.obj("label", "SIMULAN: KABANATA 2", "action", "start", "chapter", 2, "cp", 0, "sub", p.name + " - ANG HAPON AT GABI");
        return Json.obj("label", "ITULOY: KABANATA 2", "action", "start", "chapter", 2, "cp", p.ch2Reached, "sub", p.name + " - " + Profile.CP_NAMES[Math.max(0, Math.min(4, p.ch2Reached))]);
    }

    List<Object> chapters() {
        List<Object> l = new ArrayList<>();
        Profile p = active();
        l.add(Json.obj("id", 1, "title", "KABANATA 1", "subtitle", "ANG UMAGA SA BARANGAY MAY BITAW", "done", p != null && p.ch1Done, "locked", false, "cps", List.of(), "slides", slidesFor(1), "image", "morning", "status", p != null && p.ch1Done ? "TAPOS" : "SIMULAN"));
        List<Object> cps = new ArrayList<>();
        for (int i = 0; i < Profile.CP_NAMES.length; i++) {
            boolean unlocked = Profile.OPEN_ALL || (p != null && i <= Math.max(0, p.ch2Reached));
            cps.add(Json.obj("i", i, "name", Profile.CP_NAMES[i], "unlocked", unlocked, "reached", p != null && (i <= p.ch2Reached || p.ch2Done)));
        }
        l.add(Json.obj("id", 2, "title", "KABANATA 2", "subtitle", "ANG HAPON AT GABI", "done", p != null && p.ch2Done, "locked", false, "cps", cps, "slides", slidesFor(2), "image", "sunset", "status", p == null || p.ch2Reached < 0 ? (p != null && p.ch2Done ? "TAPOS" : "SIMULAN") : (p.ch2Done ? "TAPOS" : "NAKA-SAVE: " + Profile.shortCp(p.ch2Reached))));
        l.add(Json.obj("id", 3, "title", "KABANATA 3", "subtitle", "MALAPIT NA!", "done", false, "locked", true, "cps", List.of(), "slides", slidesFor(3), "image", "night", "status", "MALAPIT NA"));
        return l;
    }

    Map<String, Object> menu() {
        List<Object> sl = new ArrayList<>();
        for (Profile p : slots) sl.add(p == null ? null : Json.obj("name", p.name, "slot", p.slot));
        return Json.obj("t", "menu", "profile", profileJson(active()), "slots", sl, "continue", continueInfo(), "chapters", chapters(), "places", places(), "settings", Json.obj("music", Settings.music, "sfx", Settings.sfx, "light", Settings.light));
    }

    Map<String, Object> toast(String a, String b) { return Json.obj("t", "toast", "text", a, "text2", b); }

    private int geti(Map<String, Object> m, String k, int d) { Object o = m.get(k); return o instanceof Number ? ((Number) o).intValue() : d; }

    private void save() { Profile.saveAll(slots); }

    // ------------------------------------------------------------------ pag-handle ng mensahe
    Map<String, Object> handle(Map<String, Object> msg) {
        String t = String.valueOf(msg.get("t"));
        reload();
        switch (t) {
            case "hello": return menu();
            case "create_profile": {
                String name = String.valueOf(msg.getOrDefault("name", "")).trim().toUpperCase();
                if (name.length() > 10) name = name.substring(0, 10);
                if (name.isEmpty()) return toast("ILAGAY MUNA ANG PANGALAN!", "");
                int free = -1; for (int i = 0; i < slots.length; i++) if (slots[i] == null) { free = i; break; }
                if (free < 0) return toast("PUNO NA ANG 4 NA SLOT.", "BURAHIN MUNA ANG ISA.");
                Profile p = new Profile(); p.name = name; p.slot = free; p.randomize(new Random()); p.lastPlayed = System.currentTimeMillis();
                slots[free] = p; activeSlot = free; save();
                return menu();
            }
            case "pick_profile": {
                int s = geti(msg, "slot", -1);
                if (s >= 0 && s < slots.length && slots[s] != null) { activeSlot = s; slots[s].lastPlayed = System.currentTimeMillis(); save(); }
                return menu();
            }
            case "delete_profile": {
                int s = geti(msg, "slot", -1);
                if (s >= 0 && s < slots.length && slots[s] != null) { if (activeSlot == s) activeSlot = -1; slots[s] = null; save(); reload(); }
                return menu();
            }
            case "continue": {
                Map<String, Object> c = continueInfo();
                if ("new".equals(c.get("action"))) return Json.obj("t", "need_profile");
                return startReply(geti(c, "chapter", 1), geti(c, "cp", 0));
            }
            case "start": return startReply(geti(msg, "chapter", 1), geti(msg, "cp", 0));
            case "edit_look": {
                int s = geti(msg, "slot", -1);
                if (!creator.open(s)) return toast("NAKABUKAS NA ANG GAME WINDOW.", "ISARA MUNA ITO BAGO MAGBAGO NG ITSURA.");
                return Json.obj("t", "editing");
            }
            case "settings": {
                Settings.music = Settings.clamp(geti(msg, "music", Settings.music)); Settings.sfx = Settings.clamp(geti(msg, "sfx", Settings.sfx)); Settings.light = Math.max(3, Settings.clamp(geti(msg, "light", Settings.light)));
                Settings.save();
                return menu();
            }
            case "free_world": return toast("UNDER DEVELOPMENT PA ANG MALAYANG MUNDO!", "PARATING NA: MAGTAYO NG BAHAY AT MAKIPAGLARO SA IBANG BATA.");
            case "chapter3": return toast("MALAPIT NA ANG KABANATA 3!", "ABANGAN ANG SUSUNOD NA BAHAGI NG BUHAY BATA.");
            case "checkpoint": {   // tatawagin ng gameplay
                Profile a = active(); if (a != null) { a.ch2Reached = Math.max(a.ch2Reached, geti(msg, "cp", 0)); save(); }
                return menu();
            }
            case "chapter_done": {
                Profile a = active();
                if (a != null) {
                    int ch = geti(msg, "chapter", 1);
                    if (ch == 1) { a.ch1Done = true; a.ch1Score = Math.max(a.ch1Score, geti(msg, "score", 0)); }
                    if (ch == 2) { a.ch2Done = true; a.ch2Reached = 4; }
                    save();
                }
                return menu();
            }
            default: return Json.obj("t", "error", "msg", "hindi kilalang mensahe: " + t);
        }
    }

    private Map<String, Object> startReply(int chapter, int cp) {
        Profile act = active();
        if (act == null) return Json.obj("t", "need_profile");
        if (chapter == 3) return toast("MALAPIT NA ANG KABANATA 3!", "ABANGAN ANG SUSUNOD NA BAHAGI NG BUHAY BATA.");
        act.lastPlayed = System.currentTimeMillis(); save();
        String label = chapter == 1 ? "KABANATA 1" : "KABANATA 2: " + Profile.CP_NAMES[Math.max(0, Math.min(4, cp))];
        if (!launcher.launch(act, chapter, cp)) return toast("NAKABUKAS NA ANG GAME WINDOW.", "ISARA ITO O PINDUTIN ANG F1 DOON PARA BUMALIK DITO.");
        return Json.obj("t", "start", "chapter", chapter, "cp", cp, "label", label, "name", act.name);
    }
}
