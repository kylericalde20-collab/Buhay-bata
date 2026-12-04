import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * "ANG HAPON NG PAMILYA" - bahagi ng Kabanata 2 pagkagising sa siesta.
 * Tinatawag ka ni Tatay Badong (at ni Nanay Kim) para sa mga gawain. Kapag hindi mo sinunod sa takdang oras:
 * sintoron (si Tatay) o hinagis na libro (si Nanay). Puwede ka ring makipaglaro sa barkada.
 * Pag-alas-singko, tatawagin ni Tatay ang buong pamilya para maligo sa dagat (tricycle -> ligo -> ligpit -> uwi).
 *
 * PAREHO NG KABANATA 1: may TAWAG na may limitadong oras (kumikislap na dashboard + bar ng oras), may palatandaang
 * palaso kung saan pupunta, at puwedeng lumapit ang mga kalaro para mag-yaya (o ikaw ang magyayaya sa kanila).
 */
final class Tatay {
    final BuhayBataVer2 gm; final Chapter2 c2; final Mini mini;
    boolean active;

    // ---- mga gawain
    static final class Chore {
        final String id, title, giver, map, hint; final double gx, gy; final int errand; final Mini.T game;
        Chore(String id, String title, String giver, String map, double gx, double gy, String hint, Mini.T game, int errand) {
            this.id = id; this.title = title; this.giver = giver; this.map = map; this.gx = gx; this.gy = gy; this.hint = hint; this.game = game; this.errand = errand;
        }
    }
    final Chore[] chores = {
        new Chore("trike", "AYUSIN ANG TRICYCLE", "badong", "garage", 130, 250, "PUMUNTA SA GARAHE", Mini.T.TOOLS, 0),
        new Chore("luto", "MAGLUTO KASAMA SI TATAY", "badong", "house", 236, 190, "PUMUNTA SA KUSINA", Mini.T.COOK, 0),
        new Chore("sibak", "SIBAK NG KAHOY", "badong", "village", 200, 238, "PUMUNTA SA LABAS NG BAHAY", Mini.T.SIBAK, 0),
        new Chore("lababo", "ILAW SA LABABO", "badong", "house", 96, 182, "PUMUNTA SA KUSINA", Mini.T.FLASH, 0),
        new Chore("linis", "LINISIN ANG BAHAY", "kim", "house", 190, 176, "KAUSAPIN SI NANAY", Mini.T.SWEEP, 0),
        new Chore("papaya", "KUMUHA NG PAPAYA", "kim", "house", 190, 176, "KAY ALING NENA", Mini.T.PAPAYA, 1),
        new Chore("bili", "BUMILI NG SUKA", "kim", "house", 190, 176, "SA TINDAHAN NI ALING REINA", null, 2),
    };
    boolean[] done = new boolean[chores.length];
    int cur = -1, stage, timer, total, nextCall, doneCount, spanks, inviteT, approachT;
    boolean[] played = new boolean[4];   // hoops, knot, mud, spider
    static final String[] FK = {"kyle", "cess", "joem", "khate", "jose"};
    boolean[] pf = new boolean[5];       // nakalaro na kay (kyle, cess, joem, khate, jose)
    boolean tripCalled;
    BuhayBataVer2.Npc dad;

    Tatay(BuhayBataVer2 gm, Chapter2 c2) { this.gm = gm; this.c2 = c2; this.mini = new Mini(gm); }

    // ------------------------------------------------------------ simula / reset
    void reset() {
        active = false; Arrays.fill(done, false); Arrays.fill(played, false); Arrays.fill(pf, false); cur = -1; stage = 0; timer = 0; total = 1; nextCall = 0; doneCount = 0; spanks = 0; inviteT = 0; approachT = 0; tripCalled = false;
        if (dad != null) gm.npcs.remove(dad); dad = null;
    }

    void begin() {
        reset(); active = true; nextCall = 60 * 8;
        dad = new BuhayBataVer2.Npc("badong", "Tatay Badong", "garage", 330, 250); dad.dir = 0; gm.npcs.add(dad);
        // mga kaibigan sa baryo
        String[] ks = {"kyle", "cess", "joem", "khate", "jose"}; double[][] ps = {{430, 478}, {330, 486}, {520, 480}, {380, 520}, {470, 520}};
        for (int i = 0; i < ks.length; i++) { BuhayBataVer2.Friend f = gm.friendByKey(ks[i]); f.mapId = "village"; f.x = ps[i][0]; f.y = ps[i][1]; f.dir = (i % 2 == 0) ? 2 : 3; f.moving = false; f.homeX = f.x; f.homeY = f.y; f.tx = f.x; f.ty = f.y; f.wait = 30 + 20 * i; }
    }

    void shutdown() { reset(); }

    Chore chore() { return cur >= 0 ? chores[cur] : null; }

    // ------------------------------------------------------------ takbo bawat tick (habang naglalakad lang)
    boolean calling() { return cur >= 0 && stage == 0; }   // tumatawag pa si Tatay/Nanay - hindi mo pa siya nalalapitan

    void tick() {
        if (!active || gm.state != BuhayBataVer2.State.WORLD || gm.transDir != 0 || tripCalled) return;
        if (c2.clock >= 17 * 60 || doneCount >= chores.length) { startTrip(); return; }
        if (cur < 0) {
            if (--nextCall <= 0) { assign(); return; }
            inviteTick();
        } else {
            if (--timer <= 0) { disobey(); return; }
            if (calling()) remindTick();
        }
        if (dad != null && dad.bubbleT > 0) dad.bubbleT--;
    }

    // ------------------------------------------------------------ HAPON (laro): tumatawag din si Tatay Badong
    void ensureDad() {
        if (dad == null) { dad = new BuhayBataVer2.Npc("badong", "Tatay Badong", "garage", 330, 250); dad.dir = 0; gm.npcs.add(dad); }
        dad.mapId = "garage"; dad.x = 330; dad.y = 250;
    }

    /** tatawagan ka ni Tatay (utos niya lang, hindi kay Nanay) kahit anong ginagawa mo */
    void callNow() {
        int n = -1; for (int i = 0; i < 4; i++) if (!done[i]) { n = i; break; }
        if (n < 0) { nextCall = 60 * 600; return; }
        cur = n; stage = 0; total = timer = 60 * 40;
        gm.audio.play("call");
        dad.bubble = "ANAK!"; dad.bubbleT = 240;
        place(chores[n]);
        gm.banner("TUMAWAG SI TATAY BADONG! " + chores[n].hint);
    }

    void tickAfternoon() {
        if (gm.state != BuhayBataVer2.State.WORLD || gm.transDir != 0 || gm.cine != null || dad == null) return;
        if (c2.momCalling || c2.napCalled) { cur = -1; return; }   // si Nanay na ang tumatawag
        if (cur < 0) {
            if (c2.clock < 15 * 60 + 15 && --nextCall <= 0) callNow();
        } else {
            if (--timer <= 0) { disobey(); return; }
            if (calling()) remindTick();
        }
        if (dad.bubbleT > 0) dad.bubbleT--;
    }

    void assign() {
        int n = -1; for (int i = 0; i < chores.length; i++) if (!done[i]) { n = i; break; }
        if (n < 0) { startTrip(); return; }
        cur = n; stage = 0; total = timer = 60 * 40;    // 40 segundo para sumagot sa tawag (parang Kabanata 1)
        Chore c = chores[n];
        gm.audio.play("call");
        BuhayBataVer2.Actor g = giverActor(c);
        if (g instanceof BuhayBataVer2.Npc) { ((BuhayBataVer2.Npc) g).bubble = "ANAK!"; ((BuhayBataVer2.Npc) g).bubbleT = 240; }
        place(c);
        gm.banner((c.giver.equals("kim") ? "TUMAWAG SI NANAY! " : "TUMAWAG SI TATAY BADONG! ") + callWhere(c));
    }

    String callWhere(Chore c) { return c.giver.equals("kim") ? "PUMUNTA SA BAHAY NI NANAY KIM" : c.hint; }

    /** paalala habang hindi ka pa pumupunta: kalahati at isang-kapat ng oras na lang */
    void remindTick() {
        if (timer != total / 2 && timer != total / 4) return;
        Chore c = chores[cur];
        gm.audio.play("call");
        BuhayBataVer2.Actor g = giverActor(c);
        boolean half = timer == total / 2;
        if (g instanceof BuhayBataVer2.Npc) { ((BuhayBataVer2.Npc) g).bubble = half ? "ANAK! NASAAN KA NA?" : "ANAK! DALI NA!"; ((BuhayBataVer2.Npc) g).bubbleT = 240; }
        gm.banner((c.giver.equals("kim") ? "TINATAWAG KA PA NI NANAY! " : "TINATAWAG KA PA NI TATAY! ") + (timer / 60) + " SEGUNDO NA LANG");
    }

    void place(Chore c) {
        if (c.giver.equals("badong")) { dad.mapId = c.map; dad.x = c.gx; dad.y = c.gy; dad.homeX = c.gx; dad.homeY = c.gy; dad.dir = 0; }
        else { gm.kim.mapId = "house"; gm.kim.x = c.gx; gm.kim.y = c.gy; gm.kim.dir = 0; if (dad.mapId.equals("house") && Math.hypot(dad.x - c.gx, dad.y - c.gy) < 60) { dad.mapId = "garage"; dad.x = 330; dad.y = 250; } }
    }

    BuhayBataVer2.Actor giverActor(Chore c) { return c.giver.equals("kim") ? gm.kim : dad; }

    // ------------------------------------------------------------ hindi sumunod
    void disobey() {
        Chore c = chores[cur]; spanks++; total = timer = 60 * 30;   // isa pang pagkakataon
        gm.me.moving = false;
        boolean dadG = c.giver.equals("badong");
        c2.say("", "", dadG ? "Tatlong beses nang tinawag ni Tatay Badong si {name}... pero hindi siya sumunod." : "Ilang beses nang tinawag ni Nanay si {name}... pero hindi siya sumunod.");
        c2.talk(() -> punish(dadG ? "badong" : "kim", () -> c2.talk(() -> gm.banner("SUMUNOD AGAD KAPAG TINATAWAG! " + c.title))));
    }

    /** parusa kapag hindi sumunod sa tawag: sintoron, hinagis na libro o hinagis na flashlight */
    void punish(String who, Runnable after) {
        boolean dad = who.equals("badong");
        Cine.Kind[] opts = dad ? new Cine.Kind[]{Cine.Kind.SPANK, Cine.Kind.FLASH} : new Cine.Kind[]{Cine.Kind.BOOK, Cine.Kind.FLASH};
        Cine.Kind k = opts[gm.rnd.nextInt(opts.length)];
        gm.playCine(k, who, () -> {
            if (dad) c2.say("badong", "galit", "KANINA PA KITA TINATAWAG! KAPAG TINAWAG KITA, SUMUSUNOD KA AGAD, NAIINTINDIHAN MO?!");
            else c2.say("kim", "galit", "KANINA PA KITA TINATAWAG, {name}! HUWAG MO NA ULITIN 'YAN, HA?!");
            c2.say("player", "malungkot", "OPO... SORRY PO. SUSUNOD NA PO AKO.");
            after.run();
        });
    }

    // ------------------------------------------------------------ hotspots
    void hots(List<Chapter2.Hot> L, String m) {
        Chore c = chore();
        if (c != null) {
            if (stage == 0 && c.errand == 0 && m.equals(c.map)) { BuhayBataVer2.Actor g = giverActor(c); L.add(new Chapter2.Hot(g.x, g.y + 6, 56, "[E] TULUNGAN SI " + (c.giver.equals("kim") ? "NANAY" : "TATAY") + ": " + c.title, this::startChore)); }
            else if (c.errand != 0 && stage == 0 && m.equals("house")) { BuhayBataVer2.Actor g = giverActor(c); L.add(new Chapter2.Hot(g.x, g.y + 6, 56, "[E] KAUSAPIN SI NANAY: " + c.title, this::startChore)); }
            else if (c.errand == 1 && stage == 1 && m.equals("village")) { BuhayBataVer2.Npc ne = c2.npcByKey("nena"); if (ne != null) L.add(new Chapter2.Hot(ne.x, ne.y, 46, "[E] KAUSAPIN SI ALING NENA (PAPAYA)", this::nenaPapaya)); }
            else if (c.errand == 2 && stage == 1 && m.equals("village")) { int[] buy = gm.map.spot.get("buy"); L.add(new Chapter2.Hot(buy[0], buy[1], 44, "[E] BUMILI NG SUKA KAY ALING REINA", this::reinaSuka)); }
            else if (c.errand != 0 && stage == 2 && m.equals("house")) { L.add(new Chapter2.Hot(gm.kim.x + 8, gm.kim.y + 10, 56, "[E] IBIGAY KAY NANAY", this::deliver)); }
        } else if (m.equals("house")) {
            L.add(new Chapter2.Hot(gm.kim.x + 8, gm.kim.y + 10, 52, "[E] KAUSAPIN SI NANAY KIM", this::kimIdle));
        }
        if (m.equals("village") && c2.zone == 3) {
            for (int i = 0; i < FK.length; i++) {
                final BuhayBataVer2.Friend f = gm.friendByKey(FK[i]);
                L.add(new Chapter2.Hot(f.x, f.y - 4, 46, "[E] MAKIPAGLARO KAY " + f.name.toUpperCase(), () -> friendTalk(f, false)));
            }
        }
        if (m.equals("garage") && c == null) L.add(new Chapter2.Hot(dad.x, dad.y + 6, 56, "[E] KAUSAPIN SI TATAY", this::dadIdle));
    }

    void dadIdle() {
        c2.say("badong", "masaya", "O, ANAK! WALA PA AKONG IPAPAGAWA SA IYO NGAYON. MAGLARO KA MUNA, TAWAGIN KITA PAG MAY KAILANGAN!");
        c2.say("badong", "normal", "BASTA PAG TINAWAG KITA, SUMUSUNOD KA AGAD. ANG HINDI SUMUSUNOD, SINTORON ANG KATAPAT!");
        c2.talk(null);
    }
    void kimIdle() {
        c2.say("kim", "masaya", "HINDI PA AKO MAY IPAPAGAWA. MAGLARO KA MUNA, PERO PAG TINAWAG KITA, AGAD KA, HA?");
        c2.talk(null);
    }

    void ask(String title, String[] opts, String[] hints, java.util.function.IntConsumer cb) {
        c2.talk(() -> gm.openMenu(title, new ArrayList<>(Arrays.asList(opts)), hints, cb));
    }

    // ------------------------------------------------------------ gawain
    void startChore() {
        Chore c = chore(); if (c == null) return;
        switch (c.id) {
            case "trike":
                c2.say("badong", "masaya", "ANAK, BUTI NANDITO KA! SIRA ANG TRICYCLE KO, KAILANGAN KO NG TULONG MO.");
                c2.say("badong", "normal", "IHAHANDA MO ANG MGA GAMIT AT IBIBIGAY MO SA AKIN ANG HIHINGIIN KO, OK?");
                c2.say("player", "masaya", "OPO, TATAY! AKO PO ANG BAHALA!"); break;
            case "luto":
                c2.say("badong", "masaya", "ANAK, SINIGANG ANG ULAM NATIN NGAYON. LUTUIN NATIN NANG MAGKASAMA!");
                c2.say("player", "masaya", "SIGE PO, TATAY! TUTULUNGAN KO PO KAYO!"); break;
            case "sibak":
                c2.say("badong", "normal", "ANAK, MAUBOS NA ANG PANGGATONG. SIBAKIN NATIN ANG MGA KAHOY, ITO ANG PALAKA.");
                c2.say("badong", "masaya", "BASTA AAYUSIN MO ANG TIMING MO. TIYAK NA TAMA, IHAMPAS MO!");
                c2.say("player", "masaya", "OPO, TATAY!"); break;
            case "lababo":
                c2.say("badong", "inis", "ANAK, TUMUTULO ANG TUBO SA ILALIM NG LABABO! HAWAKAN MO ANG FLASHLIGHT.");
                c2.say("badong", "normal", "ITUTOK MO SA TUMUTULO, HA? HINDI KO MAKITA SA DILIM!");
                c2.say("player", "masaya", "OPO, TATAY! TUTUTOK KO PO!"); break;
            case "linis":
                c2.say("kim", "normal", "{name}, ANG DUMI NG SAHIG. PAKIWALISAN MO NGA ANG BUONG BAHAY!");
                c2.say("player", "masaya", "OPO, NAY! LILINISIN KO PO!"); break;
            case "papaya":
                if (stage == 0) { c2.say("kim", "masaya", "{name}, PUMUNTA KA KAY ALING NENA. KUMUHA KA NG HINOG NA PAPAYA, PINAPAKUHA NIYA."); c2.say("kim", "normal", "TAPOS BALIKAN MO AKO DITO SA BAHAY, HA?"); c2.say("player", "masaya", "OPO, NAY!"); c2.talk(() -> { stage = 1; total = timer = 60 * 75; gm.banner("KUMUHA NG PAPAYA KAY ALING NENA"); }); return; }
                break;
            default:
                if (stage == 0) { c2.say("kim", "masaya", "{name}, BUMILI KA NGA NG SUKA KAY ALING REINA. HETO ANG PERA, HUWAG MONG MAWAWALA!"); c2.say("player", "masaya", "OPO, NAY! BILIS LANG PO!"); c2.talk(() -> { stage = 1; total = timer = 60 * 75; gm.banner("BUMILI NG SUKA KAY ALING REINA"); }); return; }
                break;
        }
        c2.talk(() -> runMini(c));
    }

    void runMini(Chore c) {
        gm.me.moving = false; mini.start(c.game, w -> { c2.go(Chapter2.P.WALK); finishChore(c); });
        c2.go(Chapter2.P.MINI);
    }

    void finishChore(Chore c) {
        if (c.errand == 1) { stage = 2; c2.say("nena", "masaya", "SALAMAT SA PAGKUHA, IHO! IBIGAY MO KAY NANAY KIM ANG PAPAYA."); c2.talk(() -> gm.banner("IBIGAY ANG PAPAYA KAY NANAY")); return; }
        done[cur] = true; doneCount++; int i = cur; cur = -1; stage = 0; nextCall = c2.zone == 0 ? 60 * 45 : 60 * 14;
        gm.audio.play("win");
        switch (c.id) {
            case "trike": c2.say("badong", "masaya", "SALAMAT, ANAK! TUMUNOG NA ANG MAKINA. ANG GALING MONG KATULONG!"); break;
            case "luto": c2.say("badong", "masaya", "ANG SARAP NG SINIGANG NATIN, ANAK! MAGALING KANG KATUWANG SA KUSINA."); break;
            case "sibak": c2.say("badong", "masaya", "SIGE, ANAK! SAPAT NA 'YAN PANG-ISANG LINGGO. MALAKAS KA NA TALAGA!"); break;
            case "lababo": c2.say("badong", "masaya", "AYOS NA ANG TUBO! BUTI NA LANG MAY KATULONG AKONG MAAASAHAN."); break;
            default: c2.say("kim", "masaya", "SALAMAT, ANAK! ANG LINIS NA NG BAHAY NATIN!"); break;
        }
        c2.talk(() -> gm.banner("TAPOS: " + c.title + " (" + doneCount + "/" + chores.length + ")"));
    }

    void nenaPapaya() {
        c2.say("nena", "masaya", "O, {name}! PAPAYA BA? SIGE, KUMUHA KA SA PUNO. PILIIN MO LANG ANG HINOG, HA?");
        c2.talk(() -> { Chore c = chore(); if (c != null) runMini(c); });
    }

    void reinaSuka() {
        c2.say("reina", "masaya", "SUKA KAY NANAY KIM MO? ETO, ANAK. LIMANG PISO LANG 'YAN.");
        c2.say("player", "masaya", "SALAMAT PO, ALING REINA!");
        c2.talk(() -> { gm.audio.play("coin"); Chore c = chore(); stage = 2; if (c != null) gm.banner("IBIGAY ANG SUKA KAY NANAY"); });
    }

    void deliver() {
        Chore c = chore(); if (c == null) return;
        done[cur] = true; doneCount++; cur = -1; stage = 0; nextCall = c2.zone == 0 ? 60 * 45 : 60 * 14; gm.audio.play("win");
        c2.say("kim", "masaya", c.errand == 1 ? "MARAMING SALAMAT, ANAK! SARAP NITONG PAPAYA PANG-DESSERT MAMAYA." : "SALAMAT, ANAK! IPAGLULUTO KO 'TO NG ADOBO MAMAYA.");
        c2.talk(() -> gm.banner("TAPOS: " + c.title + " (" + doneCount + "/" + chores.length + ")"));
    }

    // ------------------------------------------------------------ mga laro kasama ang barkada
    int fidx(String key) { for (int i = 0; i < FK.length; i++) if (FK[i].equals(key)) return i; return 0; }
    int pfCount() { int n = 0; for (boolean b : pf) if (b) n++; return n; }

    void startGame(Mini.T t, int idx, String win, int fi) {
        gm.me.moving = false;
        mini.start(t, w -> {
            c2.go(Chapter2.P.WALK);
            if (w) {
                played[idx] = true; if (fi >= 0) pf[fi] = true; else Arrays.fill(pf, true);
                c2.say("", "", win); c2.talk(() -> gm.banner("ANG SAYA NG LARO! NALARO NA: " + pfCount() + "/5"));
            } else gm.banner("SUBUKAN ULIT MAMAYA!");
        });
        c2.go(Chapter2.P.MINI);
    }

    static final String[] GREET = {
        "PARE! TARA, MAGSHOOT TAYO NG BOLA SA RING!",
        "{name}! MAGLARO TAYO! GUSTO MO NG DOKTOR KWAK KWAK?",
        "{name}! SAMA KA SA GUBAT! MAGHAHANAP KAMI NG GAGAMBA PANG-SABONG!",
        "HELLO {name}! GUSTO MO BANG MAGLARO NG DOKTOR KWAK KWAK?",
        "UY {name}! TARA, SHOOTING TAYO NG BOLA!" };
    static final String[] ASK = {
        "UY PARE, {name}! LARO TAYO! HANDA NA ANG BOLA KO!",
        "{name}! DALI, SUMALI KA! MAGLALARO KAMI NG DOKTOR KWAK KWAK!",
        "PARE! {name}! SAMA KA, MAGHAHANAP KAMI NG GAGAMBA SA GUBAT!",
        "{name}! TARA NA, MAGLARO TAYO! AKO ANG PASYENTE!",
        "UY {name}! KAYA MO BANG TALUNIN AKO SA SHOOTING?" };

    /** kausap ang kaibigan: ang laro niya, o yayain ang buong barkada. theyAsked = siya ang lumapit para mag-yaya */
    void friendTalk(BuhayBataVer2.Friend f, boolean theyAsked) {
        final int fi = fidx(f.key); final String nm = f.name.toUpperCase();
        c2.say(f.key, "masaya", theyAsked ? ASK[fi] : GREET[fi]);
        final List<String> o = new ArrayList<>(), h = new ArrayList<>(); final List<Runnable> act = new ArrayList<>();
        String pre = theyAsked ? "Sumali: " : "Maglaro: ";
        switch (f.key) {
            case "kyle": case "jose":
                o.add(pre + "Basketbol (shooting)"); h.add("3 pasok sa 6 na tira.");
                act.add(() -> startGame(Mini.T.HOOPS, 0, "Nanalo ka kay " + f.name + " sa shooting!", fi)); break;
            case "joem":
                o.add(pre + "Gagamba sa gubat"); h.add("Maghanap sa mga dahon, tapos sabong ng gagamba.");
                act.add(() -> { c2.say("joem", "masaya", "TARA NA! MAG-INGAT SA MGA DAHON, HA?"); c2.talk(() -> gm.transition(() -> startGame(Mini.T.SPIDER, 3, "Nanalo ang gagamba mo! Ikaw ang champion ng gubat!", fi))); }); break;
            default:   // cess, khate
                o.add(pre + "Doktor Kwak Kwak"); h.add("Ikaw ang doktor: ayusin ang kumpol ng mga kaibigan.");
                act.add(() -> startGame(Mini.T.KNOT, 1, "Naayos mo ang kumpol! Ang galing ng doktor!", fi)); break;
        }
        o.add("Yayain ang buong barkada: luto-lutoan sa sapa"); h.add("Anyayahan sina Khate, Joem, Kyle, Cess at Jose na magluto-lutuan.");
        act.add(this::invite);
        o.add(theyAsked ? "Mamaya na, salamat!" : "Mamaya na"); h.add("");
        act.add(() -> { c2.say(f.key, "normal", "SIGE, SA SUSUNOD NA LANG! TAWAGIN MO LANG AKO!"); c2.talk(null); });
        ask(theyAsked ? nm + " ANG NAG-YAYA. SUMALI KA BA?" : "MAGLARO KAY " + nm + "?", o.toArray(new String[0]), h.toArray(new String[0]), i -> act.get(i).run());
    }

    void invite() {
        c2.say("player", "masaya", "SINA KHATE, JOEM, KYLE AT JOSE, SAMA KAYO! SA SAPA TAYO MAGLULUTO-LUTUAN!");
        c2.say("khate", "masaya", "SIGE! DALA KO ANG MGA DAHON!"); c2.say("joem", "masaya", "AKO ANG MAMIMILI NG BATO!"); c2.say("kyle", "masaya", "AKO ANG CUSTOMER!"); c2.say("jose", "masaya", "AKO RIN, GUTOM NA AKO!");
        c2.talk(() -> gm.transition(() -> startGame(Mini.T.MUDPIE, 2, "Nabusog ang buong barkada sa luto-lutoan sa sapa!", -1)));
    }

    // ------------------------------------------------------------ lumalapit ang kalaro para mag-yaya (parang Kabanata 1)
    void inviteTick() {
        if (!gm.map.id.equals("village") || c2.cur != null || gm.dogChase || gm.approacher != null) return;
        if (++inviteT < 60 * 22) return;
        inviteT = 0;
        List<BuhayBataVer2.Friend> pl = new ArrayList<>(), all = new ArrayList<>();
        for (int i = 0; i < FK.length; i++) { BuhayBataVer2.Friend f = gm.friendByKey(FK[i]); if (!f.mapId.equals("village")) continue; all.add(f); if (!pf[i]) pl.add(f); }
        if (pl.isEmpty()) pl = all;
        if (pl.isEmpty()) return;
        final BuhayBataVer2.Friend f = pl.get(gm.rnd.nextInt(pl.size()));
        approachT = 0;
        gm.startApproach(f, () -> friendTalk(f, true));
    }

    /** True habang lumalapit ang kalaro (hindi makakalakad ang manlalaro) */
    boolean approachTick() {
        BuhayBataVer2.Friend f = gm.approacher;
        if (f == null) return false;
        if (gm.approachEmote > 0) { gm.approachEmote--; f.moving = false; return true; }
        BuhayBataVer2.Actor me = gm.me;
        double tx = me.x + (f.x > me.x ? 22 : -22), ty = me.y + 1;
        double ddx = tx - f.x, ddy = ty - f.y, d = Math.hypot(ddx, ddy);
        if (d < 2 || ++approachT > 60 * 8) {
            if (d >= 2) { f.x = tx; f.y = ty; }
            gm.approacher = null; f.moving = false; f.homeX = f.x; f.homeY = f.y; f.tx = f.x; f.ty = f.y; f.wait = 60;
            Runnable cb = gm.approachCb; gm.approachCb = null;
            if (cb != null) cb.run();
        } else {
            f.x += ddx / d * 1.7; f.y += ddy / d * 1.7; f.moving = true; f.walk += 0.3;
            f.dir = Math.abs(ddx) > Math.abs(ddy) ? (ddx > 0 ? 3 : 2) : (ddy > 0 ? 0 : 1);
            if (gm.frame % 6 == 0) gm.spawn(f.x, f.y - 1, (gm.rnd.nextDouble() - 0.5) * 0.3, -0.12, 0, 14, 2, Px.DIRT1);
        }
        return true;
    }

    /** gumagala ang mga kaibigan sa baryo */
    void wander() {
        for (String k : FK) {
            BuhayBataVer2.Friend f = gm.friendByKey(k);
            if (!f.mapId.equals(gm.map.id) || f == gm.approacher) continue;
            f.moving = false;
            if (f.wait > 0) { f.wait--; continue; }
            double ddx = f.tx - f.x, ddy = f.ty - f.y, d = Math.hypot(ddx, ddy);
            if (d < 0.6) { f.wait = 60 + gm.rnd.nextInt(180); f.tx = f.homeX + (gm.rnd.nextDouble() - 0.5) * 50; f.ty = f.homeY + (gm.rnd.nextDouble() - 0.5) * 20; f.dir = gm.rnd.nextInt(4); continue; }
            double nx = f.x + ddx / d * 0.4, ny = f.y + ddy / d * 0.4;
            if (!gm.blocked(nx, ny) && Math.hypot(nx - gm.me.x, (ny - gm.me.y) * 1.3) > 18) {
                f.x = nx; f.y = ny; f.moving = true; f.walk += 0.1;
                f.dir = Math.abs(ddx) > Math.abs(ddy) ? (ddx > 0 ? 3 : 2) : (ddy > 0 ? 0 : 1);
            } else { f.wait = 30; f.tx = f.x; f.ty = f.y; }
        }
    }

    // ------------------------------------------------------------ ligo sa dagat kasama ang pamilya
    void startTrip() {
        if (tripCalled) return; tripCalled = true; cur = -1; gm.me.moving = false;
        gm.audio.play("call");
        c2.say("", "", "Mag-aalas-singko na ng hapon. Mula sa labas, tumawag si Tatay Badong...");
        c2.say("badong", "masaya", "MGA ANAK! ALAS-SINGKO NA! TARA, MAGLIGO TAYO SA DAGAT, LAHAT TAYO!");
        c2.say("kim", "masaya", "SIGE, MAGDADALA AKO NG TUWALYA AT BANIG. {name}, TULUNGAN MO AKONG MAGDALA!");
        c2.say("player", "masaya", "YEHEY! OPO, NAY! LIGO SA DAGAT!");
        c2.talk(() -> gm.playCine(Cine.Kind.GOTRIKE, null, () -> gm.playCine(Cine.Kind.SWIM, null, () -> gm.playCine(Cine.Kind.PACK, null, () -> gm.playCine(Cine.Kind.GOHOME, null, this::afterHome)))));
    }

    void afterHome() {
        gm.map = gm.maps.get("house"); gm.me.mapId = "house"; gm.me.x = 320; gm.me.y = 300; gm.me.dir = 1; gm.kim.mapId = "house"; gm.kim.x = 190; gm.kim.y = 172; gm.snapCamera();
        c2.clock = 17 * 60 + 15; gm.minutes = 830;
        c2.say("", "", "Pagkauwi nila, pagod pero masaya. Nagpalit ng tuyong damit si {name}. Maya-maya, may kumatok sa pinto.");
        c2.say("cess", "masaya", "{name}! TOK TOK! TARA SA DAGAT, KAHIT SANDALI LANG! SUNSET NA!");
        c2.say("joem", "masaya", "DALI NA! BAKA MAHULI TAYO SA PAGLUBOG NG ARAW!");
        c2.say("kyle", "masaya", "DALA KO ANG GITARA KO PARA MAMAYA, PARE!");
        c2.say("player", "masaya", "SANDALI LANG, NANDIYAN NA AKO! NAY, PWEDE PO BA?");
        c2.say("kim", "masaya", "SIGE, ANAK. BASTA KASAMA MO SILA AT UUWI KA PAG TINAWAG KITA. MAG-INGAT!");
        c2.talk(() -> { active = false; if (dad != null) { gm.npcs.remove(dad); dad = null; } gm.transition(c2::arriveBeach); });
    }

    // ------------------------------------------------------------ palatandaan (palaso) kung saan pupunta
    int[] marker() {
        if (tripCalled) return null;
        Chore c = chore(); if (c == null || dad == null) return null;
        String tm; double tx, ty; int up = 56;
        if (c.errand != 0 && stage == 1) {
            tm = "village";
            if (c.errand == 1) { BuhayBataVer2.Npc ne = c2.npcByKey("nena"); if (ne == null) return null; tx = ne.x; ty = ne.y; }
            else { int[] b = gm.maps.get("village").spot.get("buy"); if (b == null) return null; tx = b[0]; ty = b[1]; up = 52; }
        } else {
            BuhayBataVer2.Actor g = giverActor(c);
            tm = c.giver.equals("kim") ? "house" : dad.mapId; tx = g.x; ty = g.y;
        }
        if (tm.equals(gm.map.id)) return new int[]{(int) tx, (int) ty - up};
        return route(tm);
    }

    /** nasa ibang mapa ang layunin: ituro ang pinto/daan palabas o papasok */
    int[] route(String tm) {  // (ginagamit din ng Chapter2 sa hapon)
        Maps.GameMap m = gm.map;
        for (Maps.Exit e : m.exits) if (e.to.equals(tm)) return new int[]{e.r.x + e.r.width / 2, e.r.y - 30};
        if (!m.id.equals("village")) for (Maps.Exit e : m.exits) if (e.to.equals("village")) return new int[]{e.r.x + e.r.width / 2, e.r.y - 30};
        if (m.id.equals("village")) { int[] d = m.spot.get("door"); if (d != null) return new int[]{d[0], d[1] - 40}; }
        return null;
    }

    // ------------------------------------------------------------ DASHBOARD (parang sa Kabanata 1)
    String step(Chore c) {
        if (c.errand == 0) return c.hint;
        return stage == 0 ? "KAUSAPIN SI NANAY" : stage == 1 ? c.hint : "IBIGAY KAY NANAY";
    }

    void drawBar(Graphics2D g) {
        int y0 = IH() - 38, f = gm.frame;
        Px.panel(g, 4, y0, BuhayBataVer2.IW - 8, 34, Px.K, Px.WH); Px.panel(g, 5, y0 + 1, BuhayBataVer2.IW - 10, 32, Px.DGRAY, Px.K);
        for (int i = 0; i < FK.length; i++) {
            BuhayBataVer2.Friend fr = gm.friendByKey(FK[i]);
            int x = 10 + i * 67;
            gm.drawFace(g, fr.key, pf[i] ? "masaya" : "normal", x, y0 + 8, 20);
            Px.text(g, fr.name.toUpperCase(), x + 24, y0 + 8, 1, Px.WH);
            Px.text(g, pf[i] ? "` NALARO" : "YAYAIN", x + 24, y0 + 19, 1, pf[i] ? Px.LIME : Px.YELLOW);
        }
        Px.rect(g, 346, y0 + 4, 1, 26, Px.GRAY);
        Chore c = chore(); String l1, l2; Color c1 = Px.YELLOW;
        if (c != null && calling()) {
            l1 = c.giver.equals("kim") ? "TUMAWAG SI NANAY KIM!" : "TUMAWAG SI TATAY BADONG!"; l2 = callWhere(c);
            c1 = ((f / 12) % 2 == 0) ? new Color(0xff6b6b) : Px.YELLOW;
        } else if (c != null) { l1 = "UTOS: " + c.title; l2 = step(c); }
        else { l1 = "WALANG UTOS NGAYON"; l2 = "YAYAIN: " + pfCount() + "/5 NALARO   GAWAIN: " + doneCount + "/" + chores.length; c1 = Px.LIME; }
        Px.text(g, l1, 354, y0 + 7, 1, c1);
        Px.text(g, l2, 354, y0 + 18, 1, Px.WH);
        if (c != null) {
            double fr = Px.clamp(timer / (double) Math.max(1, total), 0, 1);
            Color bc = fr > 0.5 ? Px.GREEN : (fr > 0.25 ? Px.ORANGE : (((f / 8) % 2 == 0) ? Px.RED : new Color(0xff9a8a)));
            Px.rect(g, 354, y0 + 27, 150, 3, Px.K); Px.rect(g, 354, y0 + 27, (int) (150 * fr), 3, bc);
            Px.text(g, Math.max(0, timer / 60) + " SEG", 510, y0 + 25, 1, bc);
        }
    }
    static int IH() { return BuhayBataVer2.IH; }
}
