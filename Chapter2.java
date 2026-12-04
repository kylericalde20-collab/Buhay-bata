import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * KABANATA 2  -  "ANG HAPON AT GABI SA BARANGAY MAY BITAW"
 *
 * Daloy:  (wakas ng Kabanata 1) -> tanghalian -> "ituloy mo ba?" -> HAPON (malayang paglalaro:
 *         OPSYONAL ang cartoons at saranggola) -> tawag ni Nanay, siesta -> 4PM, yaya sa dagat
 *         -> PAGLUBOG NG ARAW -> GABI: gitara + kuwento ni Lolo Jholo (playable horror) -> uwian, tulog.
 * Pangunahing kuwento: paglubog ng araw, gitara, kuwento ni Lolo Jholo.
 * Hindi nakabukod ang laro: ginagamit nito ang mga mapa, tauhan, dialogue at menu ng BuhayBataVer2.
 */
final class Chapter2 {
    static final int IW = BuhayBataVer2.IW, IH = BuhayBataVer2.IH;
    static final Color K = Px.K, WH = Px.WH, YELLOW = Px.YELLOW, LIME = Px.LIME, RED = Px.RED, LGRAY = Px.LGRAY, GRAY = Px.GRAY, DGRAY = Px.DGRAY, NAVY = Px.NAVY, GREEN = Px.GREEN;

    enum P { BLACK, EAT, ASK, TITLE, CARD, WALK, TV, KBUILD, KFLY, NAP, SUNSET, HORROR, SLEEP, END, MINI }

    final BuhayBataVer2 gm;
    final Kite kite;
    final Horror horror;
    final Tatay tatay;
    boolean active;
    P ph = P.BLACK;
    int t, pt;

    // ---- daloy ng kuwento
    double clock = 14 * 60 + 30;
    int zone;                                   // 0 = hapon, 1 = dagat (paglubog), 2 = gabi, 3 = hapon ng pamilya (gawain ni Tatay)
    boolean doneToon, doneKite, kiteQuest, seenFriendHouse, heardGuitar, storyDone, napCalled, songStarted, momCalling;
    int momTimer, momTotal = 1;
    boolean[] mat = new boolean[4];
    int callAt = -1, eatStage, napStage, horrorFails, kiteTries, songT;
    String songTrack = "", songName = "";
    static final String[] MAT_NAMES = {"TINGTING", "PAPEL", "SINULID", "KANIN"};

    // ---- card (time skip)
    String cardBig = "", cardSmall = ""; Runnable cardThen; boolean cardGo; int cardBg;

    // ---- slideshow (cartoon at paglubog ng araw)
    int slideKind, slideIdx, slideN, slideT, slideAuto, staticT; String[][] caps; Runnable slideDone;
    BufferedImage slideImg;

    // ---- hotspots
    static class Hot {
        final double x, y, r; final String prompt; final Runnable act;
        Hot(double x, double y, double r, String prompt, Runnable act) { this.x = x; this.y = y; this.r = r; this.prompt = prompt; this.act = act; }
    }
    Hot cur;

    // ---- mapa
    Maps.Exit friendDoor, garageDoor;
    final List<BuhayBataVer2.Npc> nightNpcs = new ArrayList<>();
    BuhayBataVer2.Npc lolo, kyleG;
    final double[][] fly = new double[46][4];
    final List<double[]> notes = new ArrayList<>();

    static {   // mga batang pantulong (hugis lang, walang pangalang bida)
        Art.LOOKS.put("bata1", Art.mk(0xd9a070, 0x1a1414, 0xe8c547, 0x3a4a6a, 0, 0xffffff));
        Art.LOOKS.put("bata2", Art.mk(0xf0c09a, 0x2a1a14, 0xe86a8a, 0x5a4a6a, 2, 0xffd35c));
        Art.LOOKS.put("bata3", Art.mk(0xc88a5a, 0x1a1414, 0x41a6f6, 0x4a5a3a, 0, 0xffffff));
        Art.LOOKS.put("bata4", Art.mk(0xe3b184, 0x3a2418, 0x9a6ad9, 0x6a4a8a, 1, 0xff77a8));
        Art.Look yj = Art.mk(0xc89060, 0x1a1414, 0xe8e8e0, 0x6a5a3a, 0, 0xc9a24f); yj.hat = 1;
        Art.LOOKS.put("jholo", yj);
        Art.LOOKS.put("badong", Art.mk(0xb5784c, 0x1a1414, 0x3f6a8f, 0x3a3a4a, 0, 0xc9a24f));
    }

    Chapter2(BuhayBataVer2 gm) {
        this.gm = gm;
        kite = new Kite(gm, this);
        horror = new Horror(gm, this);
        tatay = new Tatay(gm, this);
        gm.maps.put("garage", Garage.map());
        gm.maps.put("friendhouse", C2Art.friendHouse());
        for (int i = 0; i < fly.length; i++) {
            fly[i][0] = 60 + (Px.hash(i, 5) % 1180); fly[i][1] = 180 + (Px.hash(i, 9) % 540);
            fly[i][2] = i * 1.7; fly[i][3] = 0.6 + (Px.hash(i, 13) % 10) / 10.0;
        }
    }

    // =====================================================================
    //  SIMULA / BALIK
    // =====================================================================
    /** tawagin mula sa wakas ng Kabanata 1 (CONTINUE) */
    void begin() {
        gm.audio.play("select");
        gm.transition(() -> {
            active = true;
            gm.state = BuhayBataVer2.State.WORLD; gm.lines = new ArrayList<>(); gm.parts.clear(); gm.voice.stop();
            gm.sceneNpc = ""; gm.bannerT = 0; gm.bigMap = false; gm.talkOverGame = false; gm.nearKind = 0; gm.flash = 0;
            resetState();
            startEat();
        });
    }

    /** simula sa checkpoint: 0 tanghalian, 1 hapon, 2 sunset, 3 gabi/gitara, 4 kuwento ni Lolo */
    void beginAt(int cp) {
        gm.audio.play("select");
        gm.transition(() -> {
            active = true;
            gm.state = BuhayBataVer2.State.WORLD; gm.lines = new ArrayList<>(); gm.parts.clear(); gm.voice.stop();
            gm.sceneNpc = ""; gm.bannerT = 0; gm.bigMap = false; gm.talkOverGame = false; gm.nearKind = 0; gm.flash = 0;
            resetState();
            switch (cp) {
                case 1: startAfternoon(); break;
                case 2: arriveBeach(); break;
                case 3: startNight(); break;
                case 4: startNight(); heardGuitar = true; break;
                default: startEat(); break;
            }
        });
    }

    void resetState() {
        zone = 0; clock = 14 * 60 + 30; doneToon = doneKite = kiteQuest = seenFriendHouse = heardGuitar = storyDone = napCalled = songStarted = momCalling = false; momTimer = 0; momTotal = 1;
        mat = new boolean[4]; callAt = -1; horrorFails = 0; kiteTries = 0; songTrack = ""; songName = ""; cur = null; cardGo = false;
        gm.level = 4; gm.levelDone = new boolean[]{true, true, true};
        gm.dogChase = false; gm.dogs.clear(); gm.carabao = null; gm.atkKim = null;
        for (BuhayBataVer2.Friend f : gm.friends) { f.mapId = "none"; f.moving = false; }
        gm.npcs.removeAll(nightNpcs); nightNpcs.clear();
        for (BuhayBataVer2.Npc n : gm.npcs) { n.bubbleT = 0; n.bubble = ""; n.gossip = new String[0]; n.route = null; if (n.key.equals("grace")) { n.mapId = "none"; } }
        if (friendDoor == null) friendDoor = new Maps.Exit(1486, 366, 30, 14, "friendhouse", 320, 312, 1);
        Maps.GameMap v = gm.maps.get("village");
        if (!v.exits.contains(friendDoor)) v.exits.add(friendDoor);
        Garage.paintOutside(v);
        if (garageDoor == null) garageDoor = new Maps.Exit(60, 190, 60, 14, "garage", 320, 318, 1);
        if (!v.exits.contains(garageDoor)) v.exits.add(garageDoor);
        tatay.reset();
        gm.minutes = 800; gm.dogEvents = 0; gm.stamina = 100; gm.wasRunning = false;
    }

    /** tawagin kapag nag-restart ang buong laro */
    void shutdown() {
        active = false; ph = P.BLACK;
        Maps.GameMap v = gm.maps.get("village");
        if (friendDoor != null) v.exits.remove(friendDoor);
        if (garageDoor != null) v.exits.remove(garageDoor);
        tatay.shutdown();
        gm.npcs.removeAll(nightNpcs); nightNpcs.clear();
        songTrack = "";
    }

    void go(P p) { ph = p; pt = 0; }
    void say(String who, String mood, String text) { gm.say(who, mood, text); }
    void talk(Runnable after) { gm.startTalk(after); }
    String formatClock() { return gm.formatTime((int) clock); }

    // =====================================================================
    //  TANGHALIAN  +  "GUSTO MO BANG ITULOY?"
    // =====================================================================
    void startEat() {
        gm.checkpoint(0);
        go(P.EAT); eatStage = 0; gm.audio.setTrack("home");
        gm.map = gm.maps.get("house");
    }

    void eatDialog1() {
        eatStage = 10;
        say("", "", "Pagkatapos ng isang buong umaga ng laro at utos, kumakalam na ang sikmura ni {name}.");
        say("kim", "masaya", "{name}! KAIN NA! MAINIT PA ANG SINIGANG, BAGO PA LANG LUTO!");
        say("player", "masaya", "OPO, NAY! GUTOM NA GUTOM NA PO AKO!");
        say("kim", "normal", "HUGASAN MO MUNA ANG KAMAY MO, TAPOS UMUPO KA NA. SINIGANG NA BABOY ITO, MAY KANGKONG PA!");
        say("player", "masaya", "SALAMAT PO, NAY! AMOY PA LANG, ANG SARAP NA!");
        talk(() -> { eatStage = 1; pt = 0; });
    }

    void eatDialog2() {
        eatStage = 20;
        say("kim", "normal", "BUSOG KA NA BA, ANAK? DAHAN-DAHAN SA PAGKAIN, BAKA MABULUNAN KA!");
        say("player", "masaya", "OPO, NAY! BUSOG NA BUSOG NA PO AKO!");
        if (gm.palo >= 3) say("kim", "normal", "KAHIT MARAMING PALO KANINA, MAHAL NA MAHAL PA RIN KITA, ANAK. SA SUSUNOD, SUMUNOD AGAD HA?");
        else if (gm.tasksDone >= 3) say("kim", "masaya", "SALAMAT SA LAHAT NG TULONG MO KANINA, ANAK. PROUD SI NANAY SA'YO!");
        else say("kim", "masaya", "ANG DAMI MONG NILARO KANINA, HA! SIGE, BASTA'T KUMAKAIN KA NANG MAAYOS.");
        talk(this::askContinue);
    }

    void askContinue() {
        go(P.ASK);
        List<String> o = new ArrayList<>(java.util.Arrays.asList("Oo, ituloy ang kuwento! (KABANATA 2)", "Hindi muna"));
        gm.openMenu("TAPOS NA ANG UNANG KABANATA. GUSTO MO BANG ITULOY ANG KUWENTO?", o,
            new String[]{"Ang hapon at gabi sa Barangay May Bitaw: cartoons, saranggola, sunset, gitara at isang kuwentong nakakatakot.", "Babalik sa wakas ng Kabanata 1."},
            i -> {
                if (i == 0) gm.transition(() -> { cardBig = "KABANATA 2"; cardSmall = "ANG HAPON AT GABI SA BARANGAY MAY BITAW"; cardBg = 0; cardThen = this::startAfternoon; cardGo = false; go(P.TITLE); });
                else gm.transition(() -> { active = false; ph = P.BLACK; gm.beginEndingScene(); gm.endT = BuhayBataVer2.END_BTN_AT + 40; gm.audio.setTrack("home"); });
            });
    }

    // =====================================================================
    //  HAPON  (malayang paglalaro)
    // =====================================================================
    void startAfternoon() {
        gm.checkpoint(1);
        zone = 0; clock = 14 * 60 + 30; gm.minutes = 800;
        gm.map = gm.maps.get("house");
        gm.me.mapId = "house"; gm.me.x = 320; gm.me.y = 292; gm.me.dir = 1; gm.me.moving = false;
        gm.kim.mapId = "house"; gm.kim.x = 190; gm.kim.y = 172; gm.kim.dir = 0;
        BuhayBataVer2.Friend kf = gm.friendByKey("kyle"); kf.mapId = "village"; kf.x = 430; kf.y = 478; kf.dir = 2; kf.moving = false;
        tatay.ensureDad(); tatay.nextCall = 60 * 30;   // tatawag si Tatay Badong pagkaraan ng ilang sandali
        gm.snapCamera(); gm.showLocation(); go(P.WALK);
        gm.audio.setTrack("indoor");
        say("", "", "Tapos nang kumain. Tanghaling-tapat na, mainit sa labas at tahimik ang buong Barangay May Bitaw.");
        say("kim", "normal", "{name}, MAMAYA PA TAYO MAG-SIESTA. HABANG WALA PA, MAGLARO KA MUNA SA LABAS. PERO HUWAG KANG LALAYO, HA?");
        say("kim", "masaya", "KANINA PA NAGYAYAYA SINA KHATE NA MANOOD NG CARTOONS SA KANILA. SI KYLE NAMAN, NASA KANTO, GUSTONG MAGPALIPAD NG SARANGGOLA.");
        say("player", "masaya", "OPO, NAY! TATAWAGIN NIYO PO AKO PAG SIESTA NA?");
        say("kim", "masaya", "OO, ANAK. TATAWAGIN KITA. SIGE NA, LARO KA NA!");
        talk(() -> gm.banner("MAGLARO! CARTOONS O SARANGGOLA, IKAW ANG PUMILI"));
    }

    boolean exitAllowed(Maps.Exit e) {
        if (zone == 0) return e.to.equals("village") || e.to.equals("house") || e.to.equals("friendhouse") || e.to.equals("garage");
        if (zone == 3) return e.to.equals("village") || e.to.equals("house") || e.to.equals("garage");
        return false;
    }

    // ---------------------------------------------------------------- hotspots
    BuhayBataVer2.Npc npcByKey(String k) { for (BuhayBataVer2.Npc n : gm.npcs) if (n.key.equals(k)) return n; return null; }

    List<Hot> hots() {
        List<Hot> L = new ArrayList<>();
        String m = gm.map.id;
        if (zone == 0) {
            if (tatay.cur >= 0) tatay.hots(L, m);   // utos ni Tatay Badong
            else if (m.equals("garage") && tatay.dad != null) L.add(new Hot(tatay.dad.x, tatay.dad.y + 6, 56, "[E] KAUSAPIN SI TATAY BADONG", () -> { say("badong", "masaya", "MAGLARO KA MUNA, ANAK. TATAWAGIN KITA KAPAG KAILANGAN KITA, HA?"); talk(null); }));
            if (m.equals("village")) {
                BuhayBataVer2.Friend ky = gm.friendByKey("kyle");
                L.add(new Hot(ky.x, ky.y - 4, 46, "[E] KAUSAPIN SI KYLE", this::kyleTalk));
                int[] buy = gm.map.spot.get("buy");
                L.add(new Hot(buy[0], buy[1], 44, "[E] KAUSAPIN SI ALING REINA", this::reinaTalk));
                BuhayBataVer2.Npc lo = npcByKey("lolo"), ne = npcByKey("nena");
                if (lo != null) L.add(new Hot(lo.x, lo.y, 40, "[E] KAUSAPIN SI LOLO JHOLO", this::loloAfternoon));
                if (ne != null) L.add(new Hot(ne.x, ne.y, 40, "[E] KAUSAPIN SI ALING NENA", this::nenaTalk));
                if (kiteQuest && !mat[0]) L.add(new Hot(1250, 786, 46, "[E] PUMULOT NG TINGTING", this::getTingting));
            } else if (m.equals("house")) {
                L.add(new Hot(gm.kim.x + 8, gm.kim.y + 10, 52, "[E] KAUSAPIN SI NANAY KIM", this::kimAfternoon));
            } else if (m.equals("friendhouse")) {
                L.add(new Hot(320, 284, 56, doneToon ? "[E] MAKIPAGKWENTUHAN" : "[E] MANOOD NG CARTOONS", this::sofaTalk));
            }
        } else if (zone == 3) {
            tatay.hots(L, m);
        } else if (zone == 1 && m.equals("beach")) {
            L.add(new Hot(640, 436, 60, "[E] UMUPO AT PANOORIN ANG SUNSET", this::sunsetStart));
        } else if (zone == 2 && m.equals("beach")) {
            if (kyleG != null) L.add(new Hot(kyleG.x, kyleG.y + 4, 52, songStarted ? "[E] ISA PANG KANTA" : "[E] MAKINIG SA GITARA", this::guitarTalk));
            if (lolo != null) L.add(new Hot(lolo.x, lolo.y + 4, 52, "[E] KAUSAPIN SI LOLO JHOLO", this::loloStory));
        }
        return L;
    }

    void findNear() {
        cur = null;
        if (gm.state != BuhayBataVer2.State.WORLD || gm.transDir != 0 || gm.approacher != null || gm.bigMap) return;
        double best = 1e9;
        for (Hot h : hots()) {
            double d = Math.hypot(h.x - gm.me.x, (h.y - gm.me.y) * 1.2);
            if (d < h.r && d < best) { best = d; cur = h; }
        }
    }

    // ---------------------------------------------------------------- mga tauhan sa hapon
    void kyleTalk() {
        BuhayBataVer2.Friend ky = gm.friendByKey("kyle");
        int have = 0; for (boolean b : mat) if (b) have++;
        if (!kiteQuest) {
            say("kyle", "masaya", "PARE! {name}! GUSTO MO BANG MAGPALIPAD NG SARANGGOLA? KASO WALA PA AKONG GAMIT!");
            say("kyle", "normal", "KAILANGAN NATIN NG TINGTING, PAPEL, SINULID AT KANIN PANG-DIKIT. TAYO MISMO ANG GAGAWA!");
            say("kyle", "masaya", "TINGTING: SA MGA NIYOG SA SILANGAN. PAPEL: KAY ALING REINA. SINULID: KAY ALING NENA, MALAPIT SA BAHAY NI KHATE. KANIN: KAY NANAY KIM!");
            say("player", "masaya", "SIGE! HAHANAPIN KO LAHAT 'YAN!");
            say("kyle", "masaya", "ABANGAN KITA DITO! OPSYONAL LANG 'TO HA. KUNG GUSTO MO LANG, PARE!");
            talk(() -> { kiteQuest = true; gm.banner("SARANGGOLA: HANAPIN ANG 4 NA GAMIT"); });
        } else if (have < 4) {
            say("kyle", "normal", "KULANG PA ANG GAMIT NATIN! (" + have + "/4) TINGTING SA NIYOG, PAPEL KAY ALING REINA, SINULID KAY ALING NENA, KANIN KAY NANAY KIM.");
            talk(null);
        } else if (!doneKite) {
            say("kyle", "gulat", "WOW! KUMPLETO NA ANG GAMIT! SIGE, GAWIN NA NATIN ANG SARANGGOLA!");
            say("player", "masaya", "TARA NA, PARE!");
            talk(() -> gm.transition(this::startKiteBuild));
        } else {
            say("kyle", "masaya", "ANG GANDA NG LIPAD NG SARANGGOLA NATIN KANINA, DI BA? MAMAYA, MAY KANTAHAN SA DAGAT, DALA KO ANG GITARA KO!");
            talk(null);
        }
    }

    void getTingting() {
        mat[0] = true;
        say("", "", "Maraming tuyong tingting sa ilalim ng mga niyog. Pumili ka ng mga tuwid at matibay.");
        talk(() -> { gm.audio.play("coin"); gm.banner("NAKUHA: TINGTING  (" + matCount() + "/4)"); checkMatsDone(); });
    }

    void reinaTalk() {
        if (kiteQuest && !mat[1]) {
            say("reina", "masaya", "OY {name}! PAPEL DE HAPON? PARA SA SARANGGOLA, 'NO? MERON AKONG SOBRANG PULA AT DILAW DITO!");
            say("reina", "normal", "LIBRE NA 'YAN, BASTA'T HUWAG MONG ILALAGLAG SA PUTIK! ETO.");
            say("player", "masaya", "SALAMAT PO, ALING REINA!");
            mat[1] = true;
            talk(() -> { gm.audio.play("coin"); gm.banner("NAKUHA: PAPEL  (" + matCount() + "/4)"); checkMatsDone(); });
        } else {
            say("reina", "masaya", gm.pick("{name}! BUKAS ANG TINDAHAN HANGGANG GABI!", "MAINIT NGAYON, 'NO? MAG-IINGAT SA LABAS!", "KUNG MAY KAILANGAN KANG GAMIT SA LARO, SABIHIN MO LANG!"));
            talk(null);
        }
    }

    void nenaTalk() {
        if (kiteQuest && !mat[2]) {
            say("nena", "masaya", "SARANGGOLA? AY NAKU, ETO ANG SINULID KO, 'YONG MATIBAY PARA HINDI MAPUTOL!");
            say("nena", "normal", "ALAM MO BA, MAGKUKUWENTO DAW SI LOLO JHOLO SA DAGAT MAMAYA. 'YONG TAKOT-TAKOT NA KUWENTO PA RAW!");
            say("player", "gulat", "TALAGA PO? PUPUNTA PO KAMI!");
            mat[2] = true;
            talk(() -> { gm.audio.play("coin"); gm.banner("NAKUHA: SINULID  (" + matCount() + "/4)"); checkMatsDone(); });
        } else {
            say("nena", "masaya", "HELLO, {name}! MAGANDA ANG HANGIN NGAYON, PERFECT SA SARANGGOLA!");
            talk(null);
        }
    }

    void kimAfternoon() {
        if (kiteQuest && !mat[3]) {
            say("kim", "masaya", "KANIN, ANAK? PANG-DIKIT NG SARANGGOLA? AY SIGE, MAY SOBRANG KANIN PA DITO.");
            say("kim", "normal", "ETO. SUMUNOD SA SARANGGOLA, PERO HUWAG MONG KALIMUTANG BUMALIK PAG TINAWAG KITA, HA?");
            say("player", "masaya", "OPO, NAY! SALAMAT PO!");
            mat[3] = true;
            talk(() -> { gm.audio.play("coin"); gm.banner("NAKUHA: KANIN  (" + matCount() + "/4)"); checkMatsDone(); });
        } else {
            say("kim", "masaya", gm.pick("MAG-ENJOY KA, ANAK. SIESTA NA PAG ALAS-TRES Y MEDYA, HA!", "UMINOM KA NG TUBIG KUNG MAINIT, ANAK!", "HUWAG KANG MAGPAPAHULI SA ARAW, MASUSUNOG ANG BALAT MO!"));
            talk(null);
        }
    }

    void loloAfternoon() {
        say("lolo", "masaya", "AY, {name}! MAMAYA, PAGKATAPOS NG PAGLUBOG NG ARAW, MAGKUKUWENTO AKO SA TABING-DAGAT.");
        say("lolo", "normal", "'YONG TAKOT-TAKOT NA KUWENTO! SAMA KA, HA? MAGDALA KA NG JACKET, HA HA HA!");
        say("player", "gulat", "OPO, LOLO! PUPUNTA PO KAMI!");
        talk(null);
    }

    int matCount() { int n = 0; for (boolean b : mat) if (b) n++; return n; }

    void checkMatsDone() {
        if (matCount() == 4) gm.banner("KUMPLETO NA ANG GAMIT! BALIKAN SI KYLE");
    }

    // ---------------------------------------------------------------- bahay ni Khate (cartoons)
    void sofaTalk() {
        if (doneToon) {
            say("khate", "masaya", "TAPOS NA ANG CARTOONS, PERO ANG SAYA! MAMAYA NAMAN, SA DAGAT TAYO!");
            talk(null);
            return;
        }
        gm.openMenu("MANOOD NG CARTOONS KASAMA ANG MGA KAIBIGAN?", new ArrayList<>(java.util.Arrays.asList("Oo, manood na!", "Mamaya na")),
            new String[]{"Isang eksena kada KLIK. Parang stop-motion, mabagal at masaya.", "Mag-iikot ka muna."},
            i -> { if (i == 0) toonStart(); });
    }

    void firstFriendHouse() {
        seenFriendHouse = true;
        say("", "", "Bukas ang pinto ng bahay nina Khate. Nasa sofa na ang halos lahat ng kaibigan mo, nakaharap sa TV.");
        say("joem", "inis", "ANG TAGAL MO, {name}! KANINA PA KAMI NAGHIHINTAY!");
        say("cess", "masaya", "SAKTO, MAGSISIMULA NA ANG CARTOONS! DALI, UMUPO KA NA RITO!");
        say("khate", "masaya", "SI PAGONG AT SI MATSING NGAYON! ANG PABORITO KO!");
        say("jose", "masaya", "HEHE, NAUBOS KO NA ANG POPCORN, SORRY!");
        say("player", "masaya", "HAHAHA! SIGE, MANONOOD NA RIN AKO!");
        talk(() -> sofaTalk());
    }

    void toonStart() {
        say("khate", "masaya", "I-ON KO NA ANG TV! TAHIMIK MUNA, MGA TROPA!");
        talk(() -> gm.transition(() -> {
            slideStart(0, 8, C2Art.TOON_CAPS, 0, this::toonEnd);
            gm.audio.setTrack("");
            go(P.TV);
        }));
    }

    void toonEnd() {
        gm.transition(() -> {
            doneToon = true; clock += 25; go(P.WALK);
            gm.map = gm.maps.get("friendhouse");
            gm.me.x = 320; gm.me.y = 300; gm.me.dir = 1; gm.snapCamera();
            say("cess", "masaya", "ANG GANDA! SI MATSING, SOBRANG GAHAMAN KASI!");
            say("kyle", "masaya", "PARE, KAYA PAG MAY BIBIGAY SA'YO, MAGBAHAGI KA RIN. HAHAHA!");
            say("joem", "masaya", "OO NGA, NATUTO AKO. PERO REMATCH SA TUMBANG LATA MAMAYA, HA, {name}!");
            say("khate", "masaya", "SIGE, ENJOY KAYO! BALIK KAYO MAMAYA!");
            talk(this::afterActivity);
        });
    }

    // ---------------------------------------------------------------- saranggola
    void startKiteBuild() {
        go(P.KBUILD); kite.startBuild(); gm.audio.setTrack("bukid");
    }

    void kiteBuilt() {
        say("kyle", "masaya", "TAPOS NA! ANG GANDA NG SARANGGOLA NATIN! SUBUKAN NATIN SA BUKID NG HANGIN!");
        say("player", "masaya", "TARA, PARE! SANA MAKARATING TAYO SA DULO NG SINULID!");
        talk(() -> gm.transition(() -> { go(P.KFLY); kite.startFlight(3 + kiteTries); }));
    }

    void kiteFinished(boolean win) {
        if (win) {
            gm.transition(() -> {
                doneKite = true; clock += 25; go(P.WALK); backToVillageCorner();
                say("kyle", "masaya", "NAKARATING TAYO SA DULO NG SINULID! ANG TAAS NG LIPAD!");
                say("player", "masaya", "ANG GALING! PARANG NAKIKIPAGKAMAY NA SA ULAP!");
                talk(this::afterActivity);
            });
        } else {
            kiteTries++;
            gm.openMenu("NAPUNIT ANG SARANGGOLA NANG MAHAMPAS NG IBON!", new ArrayList<>(java.util.Arrays.asList("Ayusin at subukan ulit", "Tama na muna")),
                new String[]{"May dagdag na buhay sa susunod na subok.", "Uuwi na lang kayo."},
                i -> {
                    if (i == 0) gm.transition(() -> { go(P.KFLY); kite.startFlight(3 + kiteTries); });
                    else gm.transition(() -> {
                        doneKite = true; clock += 15; go(P.WALK); backToVillageCorner();
                        say("kyle", "normal", "OKAY LANG 'YAN, PARE. SA SUSUNOD ULIT!");
                        talk(this::afterActivity);
                    });
                });
        }
    }

    void backToVillageCorner() {
        gm.map = gm.maps.get("village"); gm.me.mapId = "village"; gm.me.x = 360; gm.me.y = 476; gm.me.dir = 0; gm.snapCamera();
        gm.audio.setTrack("day");
    }

    // ---------------------------------------------------------------- tawag ni Nanay
    void afterActivity() {
        if (doneToon && doneKite) callAt = t + 150;
    }

    void momCall() {
        tatay.cur = -1; napCalled = true; callAt = -1; momCalling = true; momTotal = momTimer = 60 * 40;   // 40 segundo para umuwi
        gm.audio.play("call");
        say("", "", "Mula sa malayo, may malakas na tumawag...");
        say("kim", "masaya", "{name}! ANAK! UMUWI KA NA! SIESTA NA, MAINIT PA SA LABAS!");
        say("player", "gulat", "OPO, NAY! PAPUNTA NA PO AKO!");
        talk(() -> gm.banner("TUMAWAG SI NANAY KIM! UMUWI AGAD SA BAHAY"));
    }

    /** nakauwi sa oras */
    void arriveHome() {
        momCalling = false; gm.me.moving = false;
        say("kim", "masaya", "MABUTI AT SUMUNOD KA AGAD, ANAK! HALIKA, HIGA NA TAYO SA BANIG.");
        say("player", "masaya", "OPO, NAY!");
        talk(() -> gm.transition(this::startNap));
    }

    /** naubos ang oras: parusa, tapos pauuwiin pa rin */
    void momLate() {
        momCalling = false; gm.me.moving = false;
        say("", "", "Ilang beses nang tinawag ni Nanay si {name}... pero hindi siya sumunod.");
        talk(() -> tatay.punish(gm.rnd.nextBoolean() ? "badong" : "kim", () -> { say("", "", "Pinauwi si {name} para matulog ng siesta."); talk(() -> gm.transition(this::startNap)); }));
    }

    void momTick() {
        if (!momCalling || gm.state != BuhayBataVer2.State.WORLD || gm.transDir != 0 || gm.cine != null) return;
        if (gm.map.id.equals("house")) { arriveHome(); return; }
        if (--momTimer <= 0) { momLate(); return; }
        if (momTimer == momTotal / 2 || momTimer == momTotal / 4) {
            gm.audio.play("call");
            gm.banner("TINATAWAG KA PA NI NANAY! " + (momTimer / 60) + " SEGUNDO NA LANG");
        }
    }

    // =====================================================================
    //  SIESTA  (time skip)
    // =====================================================================
    void startNap() {
        gm.map = gm.maps.get("house"); gm.me.mapId = "house"; gm.me.x = 320; gm.me.y = 300; gm.snapCamera();
        clock = 15 * 60 + 30; napStage = 0; go(P.NAP); gm.audio.setTrack("night");
        say("", "", "Humiga si {name} sa banig. Mahinang umiikot ang bentilador, at unti-unting bumigat ang mga mata niya...");
        talk(() -> { napStage = 1; pt = 0; });
    }

    void wakeUp() {
        napStage = 3; zone = 3; clock = 16 * 60;
        gm.audio.play("chirp");
        tatay.begin();
        say("", "", "Pagkagising ni {name}, alas-kuwatro na ng hapon. Ang init ng araw ay naging kulay-ginto na.");
        say("kim", "masaya", "GISING NA, ANAK! NASA GARAHE SI TATAY MO, MAY GINAGAWA SIYA. TULUNGAN MO SIYA, HA?");
        say("kim", "normal", "PAG TINAWAG KA NI TATAY O AKO, SUMUNOD KA AGAD. KUNG HINDI, ALAM MO NA ANG MANGYAYARI!");
        say("player", "gulat", "OPO, NAY! SUSUNOD PO AKO!");
        say("", "", "Maaari ring makipaglaro sa mga kaibigan sa labas habang wala pang ipinapagawa.");
        talk(() -> { gm.banner("HAPON NG PAMILYA: SUMUNOD SA TATAWAG, O MAKIPAGLARO"); });
    }

    // =====================================================================
    //  DAGAT  -  PAGLUBOG NG ARAW
    // =====================================================================
    void arriveBeach() {
        gm.checkpoint(2);
        zone = 1; clock = 17 * 60 + 20; gm.minutes = 840;
        gm.map = gm.maps.get("beach"); gm.me.mapId = "beach"; gm.me.x = 80; gm.me.y = 424; gm.me.dir = 3; gm.snapCamera(); gm.showLocation();
        double[][] pos = {{700, 412}, {600, 448}, {560, 420}, {660, 462}, {740, 446}};
        String[] keys = {"khate", "joem", "cess", "kyle", "jose"};
        for (int i = 0; i < 5; i++) { BuhayBataVer2.Friend f = gm.friendByKey(keys[i]); f.mapId = "beach"; f.x = pos[i][0]; f.y = pos[i][1]; f.dir = 2; f.moving = false; }
        go(P.WALK); gm.audio.setTrack("beach");
        say("", "", "Naglakad kayo ng mga kaibigan mo hanggang sa dalampasigan. Mabango ang hangin, amoy-asin at malamig ang hampas ng alon.");
        say("cess", "masaya", "DITO TAYO SA BUHANGIN UMUPO! ANG GANDA NG LANGIT!");
        talk(() -> gm.banner("PUMUNTA SA BUHANGIN AT UMUPO PARA SA SUNSET"));
    }

    void sunsetStart() {
        say("player", "masaya", "UMUPO NA TAYO DITO, MAGSISIMULA NA ANG PAGLUBOG!");
        say("kyle", "masaya", "SHHH... TAHIMIK NA, MGA TROPA.");
        talk(() -> gm.transition(() -> {
            slideStart(1, 7, C2Art.SUN_CAPS, 330, this::sunsetEnd);
            clock = 17 * 60 + 40; go(P.SUNSET); gm.audio.setTrack("beach");
        }));
    }

    void sunsetEnd() {
        cardBig = "LUMIPAS ANG ORAS..."; cardSmall = "ALAS-SIYETE Y MEDYA NG GABI"; cardBg = 1; cardThen = this::startNight; cardGo = false;
        gm.transition(() -> go(P.CARD));
    }

    // =====================================================================
    //  GABI  -  GITARA  +  KUWENTO NI LOLO JHOLO
    // =====================================================================
    void startNight() {
        gm.checkpoint(3);
        zone = 2; clock = 19 * 60 + 30; gm.minutes = 840;
        gm.map = gm.maps.get("beach"); gm.me.mapId = "beach"; gm.me.x = 470; gm.me.y = 392; gm.me.dir = 3; gm.snapCamera(); gm.showLocation();
        for (BuhayBataVer2.Friend f : gm.friends) f.mapId = "none";
        gm.npcs.removeAll(nightNpcs); nightNpcs.clear();
        // --- paligid ng gitara (kaliwa) at ni Lolo Jholo (kanan)
        kyleG = seat("kyle", "Kyle", 330, 452);
        seat("joem", "Joem", 292, 474); seat("cess", "Cess", 368, 476); seat("bata1", "Totoy", 318, 492); seat("bata2", "Inday", 352, 428);
        lolo = seat("lolo", "Lolo Jholo", 920, 452);
        seat("khate", "Khate", 880, 478); seat("jose", "Jose", 962, 476); seat("bata3", "Dodong", 916, 496); seat("bata4", "Mimi", 884, 432);
        go(P.WALK); songTrack = ""; songStarted = false; heardGuitar = false; songT = 0; storyDone = false; gm.audio.setTrack("night");
        say("", "", "Gabi na. Ang dalampasigan ay naliliwanagan ng buwan, ng apoy, at ng daan-daang alitaptap.");
        say("joem", "masaya", "TINGNAN MO, {name}! ANG DAMING ALITAPTAP SA PALIGID!");
        say("kyle", "masaya", "TARA, KANTAHAN TAYO! DALA KO ANG GITARA KO!");
        say("", "", "Sa kabilang dulo ng dalampasigan, nagtipon ang mga bata sa paligid ni Lolo Jholo at ng kanyang gasera.");
        talk(() -> gm.banner("MAKINIG SA GITARA, TAPOS KAUSAPIN SI LOLO JHOLO"));
    }

    BuhayBataVer2.Npc seat(String key, String name, double x, double y) {
        BuhayBataVer2.Npc n = new BuhayBataVer2.Npc(key, name, "beach", x, y);
        n.seated = true; n.dir = 0; gm.npcs.add(n); nightNpcs.add(n); return n;
    }

    void guitarTalk() {
        say("kyle", "masaya", songStarted ? "ISA PA, PARE? ANONG KANTA NAMAN?" : "O, {name}! UMUPO KA NA DITO. ANONG KANTA ANG GUSTO MO?");
        talk(() -> gm.openMenu("KYLE: ANONG KANTA ANG TUTUGTUGIN KO?",
            new ArrayList<>(java.util.Arrays.asList("Awit sa Dalampasigan", "Duyan ng Gabi", "Tama na muna")),
            new String[]{"Masiglang tugtugin para sa tabing-dagat.", "Mahinang awit na parang lullaby.", "Patigilin muna ang gitara."},
            i -> {
                if (i == 2) { songTrack = ""; gm.audio.setTrack("night"); return; }
                songTrack = i == 0 ? "gitara1" : "gitara2"; songName = i == 0 ? "AWIT SA DALAMPASIGAN" : "DUYAN NG GABI"; songStarted = true; songT = 0;
                gm.audio.setTrack(songTrack); gm.banner("TUMUTUGTOG: " + songName);
            }));
    }

    void loloStory() {
        if (!heardGuitar) {
            say("lolo", "normal", "MAMAYA NA, APO! NAGKAKANTAHAN PA ANG MGA BATA. KAPAG TAPOS NA ANG GITARA, BALIKAN MO AKO, HA?");
            talk(null);
            return;
        }
        songTrack = ""; gm.audio.setTrack("night");
        say("lolo", "masaya", "AY, APO! UMUPO KA DITO SA TABI KO. GUSTO MO BANG MARINIG ANG ISANG KUWENTONG TAKOT?");
        say("bata3", "masaya", "OPO, LOLO! OPO!");
        say("lolo", "normal", "SIGE... PERO BABALA: BAWAL TUMAKBO, BAWAL SUMIGAW, AT HUWAG MONG PAPAUBUSIN ANG LANGIS NG GASERA.");
        say("", "", "Pinatay ni Lolo Jholo ang ibang ilaw. Tumahimik ang dagat, at ang gasera na lang ang tanging liwanag.");
        say("lolo", "normal", "NOONG BINATA PA AKO, 1962 YATA 'YON. GALING AKO SA PISTA SA KABILANG BARYO. GABI NA... WALANG BUWAN... AT ISANG GASERA LANG ANG DALA KO PAUWI.");
        say("lolo", "inis", "KAILANGAN KONG TAWIRIN ANG BUKID NG BARANGAY MAY BITAW. SIGE, APO... IKAW NA ANG MAGLAKAD. IKAW NA SI JHOLO.");
        talk(() -> gm.transition(() -> { go(P.HORROR); horror.start(horrorFails); }));
    }

    void horrorFinished(int fails) {
        horrorFails = fails; storyDone = true; clock = 20 * 60 - 20;
        gm.transition(() -> {
            go(P.WALK);
            gm.map = gm.maps.get("beach"); gm.me.x = 905; gm.me.y = 470; gm.me.dir = 2; gm.snapCamera(); gm.audio.setTrack("night");
            say("lolo", "normal", "AT NAKARATING AKO SA BAHAY, APO... SA WAKAS. PERO NANG BUMALING AKO SA LIKOD...");
            say("", "", "Biglang humangin nang malakas.  Namatay ang gasera ni Lolo Jholo!");
            talk(() -> { gm.flash = 6; gm.shake = 18; gm.audio.play("scare");
                say("bata4", "gulat", "AAAAAAAH!");
                say("khate", "gulat", "NAKU PO!!");
                say("lolo", "masaya", "HAHAHAHA! BIRO LANG, MGA APO! PERO TOTOO ANG 'TABI-TABI PO'. LAGING MAGPAALAM SA MGA NAKATIRA SA PUNSO AT SA PUNO!");
                say("player", "gulat", "HUHU, TABI-TABI PO, TABI-TABI PO...");
                say("kim", "normal", "MGA BATA! ALAS-OTSO NA! UWI NA, MAGPAHINGA NA KAYO!");
                say("kyle", "masaya", "PARE, SALAMAT SA ARAW NA 'TO! BUKAS ULIT!");
                say("cess", "masaya", "BYE, {name}! KUWENTO ULIT BUKAS KAY LOLO, HA?");
                say("lolo", "masaya", "SIGE, MGA APO. TULOG NA, AT HUWAG MAGPAPAHULI SA MGA TIKBALANG!");
                talk(() -> gm.transition(this::startSleep)); });
        });
    }

    // =====================================================================
    //  TULOG  +  KATAPUSAN
    // =====================================================================
    void startSleep() {
        gm.ch2Finished();
        gm.map = gm.maps.get("house"); clock = 21 * 60; go(P.SLEEP); gm.audio.setTrack("night");
        say("", "", "Pagdating sa bahay, naghugas ng paa si {name} at humiga sa banig.");
        say("", "", "Rinig pa rin niya ang malayong hampas ng alon at ang mga kuliglig sa labas. May kumikislap na alitaptap sa bintana.");
        say("kim", "masaya", "TULOG NA, ANAK. BUKAS ULIT NG LARO.");
        say("player", "tulog", "OPO, NAY... TABI-TABI PO...");
        say("", "", "At nakatulog din si {name}, may ngiti sa labi, habang hinihintay ng bukas ang susunod na kabanata.");
        talk(() -> gm.transition(() -> { go(P.END); gm.audio.setTrack("home"); }));
    }

    // =====================================================================
    //  SLIDESHOW  (isang eksena bawat KLIK)
    // =====================================================================
    void slideStart(int kind, int n, String[][] cp, int auto, Runnable done) {
        slideKind = kind; slideN = n; slideIdx = 0; slideT = 0; slideAuto = auto; staticT = 0; caps = cp; slideDone = done;
        slideImg = kind == 0 ? new BufferedImage(160, 100, BufferedImage.TYPE_INT_ARGB) : new BufferedImage(160, 90, BufferedImage.TYPE_INT_ARGB);
    }

    void slideNext() {
        if (staticT > 0) return;
        if (slideIdx >= slideN - 1) { Runnable d = slideDone; slideDone = null; if (d != null) d.run(); return; }
        slideIdx++; slideT = 0; staticT = 9; gm.audio.play(slideKind == 0 ? "static" : "flip");
    }

    void updateSlides() {
        slideT++;
        if (staticT > 0) staticT--;
        if (slideAuto > 0 && staticT == 0 && slideT > slideAuto) slideNext();
    }

    // =====================================================================
    //  UPDATE
    // =====================================================================
    String track() {
        switch (ph) {
            case EAT: case ASK: case END: return "home";
            case TITLE: return "lullaby";
            case CARD: return cardBg == 1 ? "night" : "lullaby";
            case TV: return "";
            case KBUILD: case KFLY: return "bukid";
            case SUNSET: return "beach";
            case NAP: case SLEEP: return "night";
            case HORROR: return "";
            case MINI: return tatay.mini.type == Mini.T.SPIDER ? "night" : (tatay.mini.type.ordinal() >= Mini.T.HOOPS.ordinal() ? "day" : "indoor");
            case WALK:
                if (zone == 2) return songTrack.isEmpty() ? "night" : songTrack;
                if (zone == 1) return "beach";
                return gm.map.id.equals("village") ? "day" : "indoor";
            default: return "";
        }
    }

    String ambient() {
        if (ph == P.HORROR) return "crickets";
        if (zone == 2 && (ph == P.WALK || ph == P.SLEEP || ph == P.CARD)) return ph == P.WALK ? "ocean" : "crickets";
        if (ph == P.SLEEP) return "crickets";
        if ((zone == 1 && (ph == P.WALK || ph == P.SUNSET)) || (ph == P.WALK && gm.map.id.equals("beach"))) return "ocean";
        return "";
    }

    void update() {
        t++; pt++;
        BuhayBataVer2.State st = gm.state;
        if (st == BuhayBataVer2.State.TALK) gm.updateTalk();
        else if (st == BuhayBataVer2.State.MENU) { if (gm.menuT < 20) gm.menuT++; }
        if (ph == P.WALK) { gm.updateCamera(); if (gm.transDir == 0 && st == BuhayBataVer2.State.WORLD) walk(); }
        if (st != BuhayBataVer2.State.WORLD || gm.transDir != 0) { if (ph == P.NAP && napStage == 0) { /* hintayin ang dialogue */ } return; }
        switch (ph) {
            case EAT:
                if (eatStage == 0 && pt == 80) eatDialog1();
                else if (eatStage == 1 && pt >= 480) eatDialog2();
                break;
            case TITLE: case CARD:
                if (pt > 360 && !cardGo) cardAdvance();
                break;
            case TV: case SUNSET: updateSlides(); break;
            case KBUILD: kite.updateBuild(); break;
            case KFLY: kite.update(); break;
            case HORROR: horror.update(); break;
            case MINI: tatay.mini.update(); break;
            case NAP: updateNap(); break;
            default: break;
        }
    }

    void updateNap() {
        if (napStage == 1) {
            clock = 15 * 60 + 30 + 30 * Px.clamp(pt / 460.0, 0, 1);
            if (pt % 70 == 20) gm.audio.play("snore");
            if (pt % 40 == 0) gm.spawnText("Z", 120 + gm.rnd.nextInt(10), 250, 0.2, -0.4, 90, 2, WH);
            if (pt >= 470) { napStage = 2; pt = 0; }
        } else if (napStage == 2) {
            if (pt >= 70) wakeUp();
        }
    }

    void cardAdvance() {
        if (cardGo) return;
        cardGo = true; Runnable r = cardThen; cardThen = null;
        gm.transition(() -> { if (r != null) r.run(); });
    }

    void walk() {
        BuhayBataVer2.Actor me = gm.me;
        if (gm.bigMap) { me.moving = false; findNear(); return; }
        if (zone == 3 && tatay.active) {
            if (tatay.approachTick()) { me.moving = false; findNear(); return; }   // lumalapit ang kalaro para mag-yaya
            tatay.wander();
        }
        if (gm.doorCool > 0) gm.doorCool--;
        double dx = 0, dy = 0;
        if (gm.held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) dx -= 1;
        if (gm.held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) dx += 1;
        if (gm.held(KeyEvent.VK_UP, KeyEvent.VK_W)) dy -= 1;
        if (gm.held(KeyEvent.VK_DOWN, KeyEvent.VK_S)) dy += 1;
        me.moving = dx != 0 || dy != 0;
        if (me.moving) {
            boolean run = gm.held(KeyEvent.VK_SHIFT, KeyEvent.VK_SHIFT) && gm.stamina > 2;
            boolean ranPrev = gm.wasRunning; gm.wasRunning = run;
            double len = Math.hypot(dx, dy), sp = (gm.map.id.equals("beach") && me.y > 480) ? 1.2 : (run ? 2.8 : 1.8);
            gm.moveMe(dx / len * sp, 0); gm.moveMe(0, dy / len * sp);
            if (run) { gm.stamina = Math.max(0, gm.stamina - 0.45); if (gm.stamina <= 2) { gm.stamina = 0; gm.checkExhausted(true); return; } } else gm.stamina = Math.min(100, gm.stamina + 0.1);
            me.walk += run ? 0.26 : 0.16;
            me.dir = Math.abs(dx) >= Math.abs(dy) && dx != 0 ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1);
            if (gm.frame % 9 == 0 && !gm.map.indoor) gm.spawn(me.x + gm.rnd.nextInt(5) - 2, me.y - 1, (gm.rnd.nextDouble() - 0.5) * 0.3, -0.12, 0, 16, 2, gm.map.id.equals("beach") ? Px.SAND2 : Px.DIRT1);
        }
        if (gm.doorCool == 0) {
            for (Maps.Exit e : gm.map.exits) if (e.r.contains((int) me.x, (int) me.y)) {
                if (exitAllowed(e)) gm.changeMap(e.to, e.sx, e.sy, e.dir);
                else gm.bounceFromExit(zone == 0 ? "MALAYO PA 'YON! BAKA MAHULI KA SA SIESTA" : "SAMA-SAMA TAYO DITO SA DAGAT");
                break;
            }
        }
        if (!me.moving) { gm.stamina = Math.min(100, gm.stamina + 0.3); gm.wasRunning = false; }
        if (zone == 0 || zone == 3) { gm.checkDogZone(); gm.updateDogs(); if (ph != P.WALK || gm.cine != null) return; }
        // ---- orasan
        if (zone == 0) clock += 1.0 / 200.0;
        else if (zone == 1) clock += 1.0 / 300.0;
        else if (zone == 3) { clock += 1.0 / 450.0; tatay.tick(); if (ph != P.WALK) return; }
        else if (zone == 2) { clock = Math.min(19 * 60 + 58, clock + 1.0 / 500.0); }
        // ---- unang pasok sa bahay ni Khate
        if (zone == 0 && gm.map.id.equals("friendhouse") && !seenFriendHouse && gm.transDir == 0) { gm.me.moving = false; firstFriendHouse(); return; }
        // ---- tawag ni Nanay
        if (zone == 0 && !napCalled && ((callAt > 0 && t >= callAt) || clock >= 15 * 60 + 30) && gm.state == BuhayBataVer2.State.WORLD) { momCall(); return; }
        if (zone == 0) { tatay.tickAfternoon(); if (ph != P.WALK || gm.cine != null) return; momTick(); if (ph != P.WALK || gm.cine != null || gm.state != BuhayBataVer2.State.WORLD) return; }
        // ---- gitara
        if (zone == 2 && songStarted && !songTrack.isEmpty()) {
            songT++;
            if (songT == 420 && !heardGuitar) { heardGuitar = true; gm.checkpoint(4); gm.banner("NARINIG MO ANG GITARA! KAUSAPIN NA SI LOLO JHOLO"); gm.audio.play("chime"); }
            if (songT % 34 == 0 && kyleG != null) notes.add(new double[]{kyleG.x + 6, kyleG.y - 30, 0, 140 + gm.rnd.nextInt(3) * 0.0, gm.rnd.nextInt(2)});
        }
        for (java.util.Iterator<double[]> it = notes.iterator(); it.hasNext();) { double[] n = it.next(); n[1] -= 0.45; n[0] += Math.sin(n[2] * 0.08) * 0.3; n[2]++; if (n[2] > n[3]) it.remove(); }
        findNear();
    }

    // =====================================================================
    //  INPUT
    // =====================================================================
    boolean isAct(int k) { return k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E; }

    void key(int k) {
        BuhayBataVer2.State st = gm.state;
        if (st == BuhayBataVer2.State.TALK) { if (isAct(k)) gm.advanceTalk(); return; }
        if (st == BuhayBataVer2.State.MENU) { gm.menuKey(k); return; }
        if (gm.transDir != 0) return;
        switch (ph) {
            case TITLE: case CARD: if (isAct(k) && pt > 30) cardAdvance(); break;
            case WALK: if (isAct(k) && cur != null) { Hot h = cur; cur = null; h.act.run(); } break;
            case TV: case SUNSET: if (isAct(k)) slideNext(); break;
            case KBUILD: if (isAct(k)) kite.buildPress(); break;
            case KFLY: kite.key(k); break;
            case HORROR: horror.key(k); break;
            case MINI: tatay.mini.key(k); break;
            case END: if (isAct(k) && pt > 60) endMenu(); break;
            default: break;
        }
    }

    void click(Point p) {
        BuhayBataVer2.State st = gm.state;
        if (st == BuhayBataVer2.State.TALK) { gm.advanceTalk(); return; }
        if (st == BuhayBataVer2.State.MENU) { for (int i = 0; i < gm.menuRects.size(); i++) if (gm.menuRects.get(i).contains(p)) { gm.pickMenu(i); break; } return; }
        if (gm.transDir != 0) return;
        switch (ph) {
            case TITLE: case CARD: if (pt > 30) cardAdvance(); break;
            case TV: case SUNSET: slideNext(); break;
            case KBUILD: kite.buildPress(); break;
            case WALK: if (cur != null) { Hot h = cur; cur = null; h.act.run(); } break;
            case MINI: tatay.mini.click(p); break;
            case END: if (pt > 60) endMenu(); break;
            default: break;
        }
    }

    void endMenu() {
        if (gm.state != BuhayBataVer2.State.WORLD) return;
        gm.openMenu("KATAPUSAN NG KABANATA 2", new ArrayList<>(java.util.Arrays.asList("Bumalik sa menu ng kabanata", "Hintayin ang susunod na kabanata")),
            new String[]{"Pumili ng ibang kabanata o checkpoint.", "Salamat sa paglalaro!"},
            i -> { if (i == 0) { shutdown(); gm.restartAll(); } else pt = 0; });
    }

    // =====================================================================
    //  DRAW
    // =====================================================================
    void draw(Graphics2D g) {
        switch (ph) {
            case EAT: case ASK: C2Art.eat(g, this); break;
            case TITLE: case CARD: C2Art.card(g, this); break;
            case WALK: drawWalk(g); break;
            case TV: C2Art.tvRoom(g, this); break;
            case KBUILD: kite.drawBuild(g); break;
            case KFLY: kite.draw(g); break;
            case NAP: C2Art.nap(g, this); break;
            case SUNSET: C2Art.sunsetView(g, this); break;
            case HORROR: horror.draw(g); break;
            case MINI: tatay.mini.draw(g); break;
            case SLEEP: C2Art.sleep(g, this); break;
            case END: C2Art.endCard(g, this); break;
            default: g.setColor(K); g.fillRect(0, 0, IW, IH); break;
        }
    }

    void drawWalk(Graphics2D g) {
        gm.drawWorldFull(g);
        int cx = (int) Math.round(gm.camX), cy = (int) Math.round(gm.camY);
        if (zone == 2 && gm.map.id.equals("beach")) C2Art.nightOverlay(g, this, cx, cy);
        // palatandaan ng hotspot
        if (cur != null && gm.state == BuhayBataVer2.State.WORLD) {
            String s = cur.prompt;
            int w = Px.textW(s, 1) + 14, bx = (int) (cur.x - cx) - w / 2, by = (int) (cur.y - cy) - 60 + (int) (Math.sin(gm.frame * 0.15) * 2);
            bx = (int) Px.clamp(bx, 4, IW - w - 4); by = (int) Px.clamp(by, 56, IH - 60);
            Px.panel(g, bx, by, w, 15, WH, K); Px.text(g, s, bx + 7, by + 4, 1, K);
        }
        drawHud(g);
        if (zone == 0 || zone == 3) { gm.drawMiniMap(g); if (gm.bigMap) gm.drawBigMap(g); }
    }

    /** palaso ng layunin (para sa mapa at sa mundo) */
    int[] marker() {
        if (ph != P.WALK) return null;
        if (zone == 3) return tatay.marker();
        return zone == 0 ? marker0() : null;
    }

    int[] at(String map, double x, double y, int up) {
        if (gm.map.id.equals(map)) return new int[]{(int) x, (int) y - up};
        return tatay.route(map);
    }

    /** ano ang hahanapin sa hapon? */
    int[] marker0() {
        if (momCalling) return at("house", 0, 0, 0);
        if (tatay.cur >= 0) return tatay.marker();
        BuhayBataVer2.Friend ky = gm.friendByKey("kyle");
        if (kiteQuest && !doneKite) {
            if (matCount() == 4) return at("village", ky.x, ky.y, 56);
            if (!mat[0]) return at("village", 1250, 786, 40);
            if (!mat[1]) { int[] b = gm.maps.get("village").spot.get("buy"); return at("village", b[0], b[1], 52); }
            if (!mat[2]) { BuhayBataVer2.Npc ne = npcByKey("nena"); return ne == null ? null : at("village", ne.x, ne.y, 56); }
            return at("house", gm.kim.x, gm.kim.y, 56);
        }
        if (!doneToon) return at("friendhouse", 320, 284, 50);
        if (!kiteQuest) return at("village", ky.x, ky.y, 56);
        return null;
    }

    void drawBar0(Graphics2D g) {
        int y0 = IH - 38, f = gm.frame;
        Px.panel(g, 4, y0, IW - 8, 34, K, WH); Px.panel(g, 5, y0 + 1, IW - 10, 32, DGRAY, K);
        gm.drawFace(g, "khate", doneToon ? "masaya" : "normal", 10, y0 + 8, 20);
        Px.text(g, "KHATE", 34, y0 + 8, 1, WH); Px.text(g, doneToon ? "` CARTOONS" : "CARTOONS", 34, y0 + 19, 1, doneToon ? LIME : YELLOW);
        gm.drawFace(g, "kyle", doneKite ? "masaya" : "normal", 130, y0 + 8, 20);
        Px.text(g, "KYLE", 154, y0 + 8, 1, WH);
        Px.text(g, doneKite ? "` SARANGGOLA" : (kiteQuest ? "GAMIT " + matCount() + "/4" : "SARANGGOLA"), 154, y0 + 19, 1, doneKite ? LIME : YELLOW);
        Px.rect(g, 346, y0 + 4, 1, 26, GRAY);
        String l1, l2; Color c1 = YELLOW;
        int tm = momCalling ? momTimer : tatay.timer, tt = momCalling ? momTotal : tatay.total; boolean bar = momCalling || tatay.cur >= 0;
        if (momCalling) { l1 = "TUMAWAG SI NANAY KIM!"; l2 = "PUMUNTA SA BAHAY NI NANAY KIM"; c1 = ((f / 12) % 2 == 0) ? new Color(0xff6b6b) : YELLOW; }
        else if (tatay.cur >= 0) {
            Tatay.Chore ch = tatay.chore();
            if (tatay.calling()) { l1 = "TUMAWAG SI TATAY BADONG!"; l2 = tatay.callWhere(ch); c1 = ((f / 12) % 2 == 0) ? new Color(0xff6b6b) : YELLOW; }
            else { l1 = "UTOS: " + ch.title; l2 = tatay.step(ch); }
        } else {
            l1 = "HAPON: MAGLARO KA MUNA!"; c1 = LIME;
            if (kiteQuest && !doneKite) l2 = matCount() == 4 ? "BALIKAN SI KYLE SA KANTO!" : "HANAPIN: " + matList();
            else if (!doneToon) l2 = "MANOOD NG CARTOONS SA BAHAY NI KHATE";
            else if (!kiteQuest) l2 = "KAUSAPIN SI KYLE PARA SA SARANGGOLA";
            else l2 = "MAGPAHINGA MUNA. TATAWAGIN KA NI NANAY";
        }
        Px.text(g, l1, 354, y0 + 7, 1, c1); Px.text(g, l2, 354, y0 + 18, 1, WH);
        if (bar) {
            double fr = Px.clamp(tm / (double) Math.max(1, tt), 0, 1);
            Color bc = fr > 0.5 ? GREEN : (fr > 0.25 ? Px.ORANGE : (((f / 8) % 2 == 0) ? RED : new Color(0xff9a8a)));
            Px.rect(g, 354, y0 + 27, 150, 3, K); Px.rect(g, 354, y0 + 27, (int) (150 * fr), 3, bc);
            Px.text(g, Math.max(0, tm / 60) + " SEG", 510, y0 + 25, 1, bc);
        }
    }

    void drawHud(Graphics2D g) {
        Px.panel(g, 6, 6, 170, 30, K, WH); Px.panel(g, 7, 7, 168, 28, NAVY, K);
        Px.text(g, formatClock(), 14, 10, 2, zone == 0 && clock > 15 * 60 + 15 ? new Color(0xff6b6b) : WH);
        String per = zone == 0 ? "HAPON" : zone == 3 ? "HAPON" : (zone == 1 ? "PAGLUBOG" : "GABI");
        Px.text(g, per, 126, 14, 1, YELLOW);
        double p = zone == 3 ? Px.clamp((clock - 16 * 60) / 60.0, 0, 1) : zone == 0 ? Px.clamp((clock - (14 * 60 + 30)) / 60.0, 0, 1) : (zone == 1 ? Px.clamp((clock - (17 * 60 + 15)) / 50.0, 0, 1) : Px.clamp((clock - (19 * 60 + 30)) / 30.0, 0, 1));
        Px.rect(g, 14, 29, 152, 3, DGRAY); Px.rect(g, 14, 29, (int) (152 * p), 3, YELLOW);
        Px.panel(g, IW - 176, 6, 170, 22, K, WH); Px.panel(g, IW - 175, 7, 168, 20, NAVY, K);
        Px.text(g, "[M] MUSIKA  [SHIFT] TAKBO", IW - 169, 13, 1, LGRAY);
        Px.panel(g, 6, 38, 170, 9, K, WH); Px.rect(g, 9, 41, 164, 3, DGRAY); Px.rect(g, 9, 41, (int) (164 * gm.stamina / 100.0), 3, gm.stamina < 25 ? new Color(0xff6b6b) : LIME);
        if (zone == 3) { tatay.drawBar(g); return; }   // dashboard na kapareho ng Kabanata 1
        if (zone == 0) { drawBar0(g); return; }
        // ---- task bar sa ibaba
        int y0 = IH - 38;
        Px.panel(g, 4, y0, IW - 8, 34, K, WH); Px.panel(g, 5, y0 + 1, IW - 10, 32, DGRAY, K);
        String l1, l2; Color c1 = YELLOW;
        if (zone == 0) {
            l1 = "HAPON: MAGLARO KA MUNA! (OPSYONAL ANG DALAWA)";
            String c = doneToon ? "` CARTOONS" : "[ ] CARTOONS (BAHAY NI KHATE)";
            String s = doneKite ? "` SARANGGOLA" : (kiteQuest ? "[ ] SARANGGOLA: GAMIT " + matCount() + "/4" : "[ ] SARANGGOLA (KAUSAPIN SI KYLE)");
            l2 = c + "    " + s;
            if (kiteQuest && matCount() == 4 && !doneKite) { l2 = "BALIKAN SI KYLE SA KANTO PARA GAWIN ANG SARANGGOLA!"; c1 = LIME; }
            else if (kiteQuest && !doneKite) l2 += "   " + matList();
        } else if (zone == 3) { l1 = ""; l2 = "";
        } else if (zone == 1) { l1 = "PAGLUBOG NG ARAW"; l2 = "PUMUNTA SA BUHANGIN AT UMUPO KASAMA ANG MGA KAIBIGAN"; c1 = LIME; }
        else {
            l1 = "GABI SA DALAMPASIGAN"; c1 = LIME;
            l2 = (heardGuitar ? "` GITARA" : "[ ] MAKINIG SA GITARA (KYLE)") + "    " + (storyDone ? "` KUWENTO" : "[ ] KUWENTO NI LOLO JHOLO");
        }
        Px.text(g, l1, 12, y0 + 7, 1, c1); Px.text(g, l2, 12, y0 + 19, 1, WH);
    }

    String matList() {
        StringBuilder b = new StringBuilder("(");
        for (int i = 0; i < 4; i++) { if (i > 0) b.append(' '); b.append(MAT_NAMES[i]).append(mat[i] ? "`" : "?"); }
        return b.append(")").toString();
    }
}
