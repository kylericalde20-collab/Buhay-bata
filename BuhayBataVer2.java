import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * BUHAY BATA  -  isang kuwento ng pang-araw-araw na buhay ng batang Pilipino.
 * Pixel-art, 2D na lakad (third person) at first-person kapag nakikipag-usap o naglalaro.
 * Kailangan ng: Px, Art, Props, Maps, Audio (lahat sa iisang folder).
 */
@SuppressWarnings("serial")
public class BuhayBataVer2 extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    // =====================================================================
    //  CONSTANTS
    // =====================================================================
    static final int IW = 640, IH = 360;
    static final int TR = 22;
    static final boolean POSTERIZE = true;
    static final int DAY_START = 480, DAY_END = 840;      // 8:00 AM - 2:00 PM

    static final Color K = Px.K, WH = Px.WH, RED = Px.RED, YELLOW = Px.YELLOW, GREEN = Px.GREEN, LIME = Px.LIME,
        BLUE = Px.BLUE, SKYB = Px.SKYB, NAVY = Px.NAVY, PURPLE = Px.PURPLE, GRAY = Px.GRAY, DGRAY = Px.DGRAY,
        LGRAY = Px.LGRAY, ORANGE = Px.ORANGE, PINKC = Px.PINKC, SKIN = Px.SKIN, CYAN = Px.CYAN, BROWN = Px.BROWN,
        DBROWN = Px.DBROWN, TAN = Px.TAN, DIRT1 = Px.DIRT1;
    static final Color SKIN_EDGE = new Color(0xa0502e);

    static final String[] GAME_NAMES = {"Tumbang Lata", "Patintero", "Jack en Poy", "Sipa", "Luksong Tinik", "Video Game: Boxing"};
    static final String[] GAME_HINTS = {
        "Pabagsakin ang lata! SPACE para ibato. Lumalayo at bumibilis bawat round.",
        "Tumawid sa mga linya nang hindi nahuhuli ng taya. Arrow keys o WASD.",
        "Bato-bato-pik! 1=Bato 2=Papel 3=Gunting. Natututo ang kalaro mo!",
        "A/D ilipat ang paa, SPACE sumipa. Taasan ang bilang bawat round.",
        "SPACE kapag nasa berde ang sukatan. Tumataas ang tinik bawat round.",
        "Boxing sa computer! A/D lakad, SPACE suntok, S/DOWN harang. Talunin si Khate!"
    };
    /** bawat kalaro ay may SARILING laro: khate, joem, cess, kyle, jose */
    static final int[][] GAMES_OF = {{5}, {4, 0}, {1}, {3}, {2}};
    static final String[] ITEMS_R = {"FISHBALL", "KWEK-KWEK", "ISAW", "KIKIAM", "BANANA CUE", "TEMPURA"};
    static final int[] PRICES_R = {5, 10, 12, 8, 10, 6};
    static final String[] TINIK = {"Sakong", "Tuhod", "Baywang", "Dibdib"};
    static final String[] ITEMS = {"SUKA", "TOYO", "ASIN", "MANTIKA", "ITLOG", "ASUKAL"};
    static final int[] PRICES = {15, 12, 8, 25, 10, 20};
    static final String[] TASK_NAMES = {"BUMILI", "MAGWALIS", "MAG-IGIB", "PAKAININ ANG MANOK", "ISAMPAY ANG LABADA", "HUGASAN ANG PINGGAN", "BUMILI NG TUSOK-TUSOK"};
    static final int T_BUY = 0, T_SWEEP = 1, T_WATER = 2, T_FEED = 3, T_LAUNDRY = 4, T_DISHES = 5, T_TUSOK = 6;
    static final int CAN_X = 320;

    // ---- LEVEL / PUNTOS (baguhin dito ang dami ng puntos)
    static final int PTS_TASK = 10, PTS_ONTIME = 5, PTS_WIN = 15, PTS_LEVEL = 20;
    static final int PEN_PALO = 5, PEN_LATE = 3, PEN_WRONG = 3, PEN_LOSS = 5, PEN_UNFINISHED = 5;
    // court (plasa ni Joem) sa village
    static final Rectangle COURT = new Rectangle(556, 516, 448, 258);

    enum State { INTRO, NAME, LOGIN, WORLD, TALK, MENU, GAME, WORK, BUY, ATTACK, ENDING }

    // =====================================================================
    //  DATA CLASSES
    // =====================================================================
    static class Dlg {
        final String who, mood, text, raw;
        Dlg(String who, String mood, String text) { this(who, mood, text, text); }
        Dlg(String who, String mood, String text, String raw) { this.who = who; this.mood = mood; this.text = text; this.raw = raw; }
    }

    static class Actor {
        String key, name, mapId; double x, y, walk; int dir; boolean moving;
        Actor(String key, String name, String mapId, double x, double y) { this.key = key; this.name = name; this.mapId = mapId; this.x = x; this.y = y; }
    }

    static class Friend extends Actor {
        int anger = 0, skill, iWon = 0, iLost = 0, wait = 0; String trait, place; double homeX, homeY, tx, ty;
        Friend(String key, String name, String mapId, double x, double y, int skill, String trait, String place) {
            super(key, name, mapId, x, y);
            this.skill = skill; this.trait = trait; this.place = place; homeX = x; homeY = y; tx = x; ty = y;
        }
    }

    static class Npc extends Actor {
        String role = ""; boolean seated; double[][] route; int ri, wait, bubbleT, gi, paperT; double homeX, homeY; String bubble = ""; String[] gossip = new String[0]; boolean paired;
        Npc(String key, String name, String mapId, double x, double y) { super(key, name, mapId, x, y); homeX = x; homeY = y; }
    }

    static class Item {
        final double y; final Runnable r;
        Item(double y, Runnable r) { this.y = y; this.r = r; }
    }

    static class Part {
        double x, y, vx, vy, grav; int life, max, sz; Color c; String s;
    }

    static class Task {
        int type, stage, deadline, need; String item = ""; boolean wrong; boolean[] dust = new boolean[5];
    }

    // =====================================================================
    //  FIELDS
    // =====================================================================
    final Random rnd = new Random();
    final Timer timer = new Timer(10, this);
    final Set<Integer> down = new HashSet<>();
    final Map<String, BufferedImage> imgCache = new HashMap<>();
    final Map<String, BufferedImage> pixCache = new HashMap<>();
    final Map<String, BufferedImage> bdCache = new HashMap<>();
    final List<Part> parts = new ArrayList<>();
    final Audio audio = new Audio();
    final Voice voice = new Voice(audio);
    final boolean hasImgDir;

    final BufferedImage canvas = new BufferedImage(IW, IH, BufferedImage.TYPE_INT_RGB);
    final Graphics2D cg = canvas.createGraphics();
    int viewX, viewY; double viewS = 2;
    long lastNs = System.nanoTime(); double acc = 0;
    static final double STEP = 1_000_000_000.0 / 60.0;

    State state = State.INTRO;
    String playerName = "JUAN", nameBuf = "";
    int frame = 0, shake = 0, flash = 0;

    // intro
    int introT, introPhase, wakeT; boolean wakeDone, startHover;
    final Rectangle START_BTN = new Rectangle(255, 296, 130, 30);
    BufferedImage introSky = new BufferedImage(IW, 200, BufferedImage.TYPE_INT_RGB); int introSkyStage = -1;

    // transition
    int transDir = 0, transT = 0; Runnable transMid;

    // world
    final Map<String, Maps.GameMap> maps = new HashMap<>();
    Maps.GameMap map;
    double camX, camY;
    Actor me, kim; Friend[] friends; Friend nearFriend, curFriend, approacher;
    int nearKind; String nearSpot = ""; Runnable approachCb; int approachEmote, inviteTimer, doorCool;
    double minutes; boolean[] beaten = new boolean[5];
    int sipag, totalWins, totalLosses, palo, tasksDone, taskCount; boolean endingMode;
    // level system: level 1 = utos ni Nanay, 2 = court, 3 = piso net, 4 = lahat tapos (bonus)
    int level = 1, score = 0, pendingClear = 0, scoreMsgT = 0, lockCool = 0; boolean[] levelDone = new boolean[3];
    String scoreMsg = ""; boolean scoreMsgGood = true;
    String meMood = "normal", bannerText = ""; int bannerT, locT; String locName = "";
    Task task; boolean callPending; int callDeadline, nextCall; boolean firstCallDone;
    final List<Integer> pool = new ArrayList<>();
    double stepPhase;

    // work (mash E)
    String workLabel = ""; double workProg; int workNeed, workIdle, workKind; Runnable workDone; boolean workHold;

    // attack (jumpscare)
    int atkT; String atkWhy = ""; Actor atkKim; Runnable atkAfter;

    // dialogue
    List<Dlg> lines = new ArrayList<>();
    int lineIdx, chars, talkT; double charAcc; Runnable afterTalk; boolean talkOverGame; String sceneNpc = "", sceneBg = "";

    // menu
    String menuTitle = ""; List<String> menuOpts = new ArrayList<>(); String[] menuHints;
    int menuSel, menuT; IntConsumer menuCb; final List<Rectangle> menuRects = new ArrayList<>();

    // buying (first person)
    int buySel, buyT; boolean buyDone; int buyChosen = -1; String buyMsg = "";

    // games (shared)
    int curGame, gLives, gRound, gRounds, gPause, gNext, gBanner; String gFriendMood = "normal", gMsg = ""; int gMsgT;
    // jack en poy
    int jpMine = -1, jpTheirs = -1, jpLast = -1, jpPhase, jpTimer; String jpResult = "";
    static final Rectangle[] JP_BTN = {new Rectangle(20, 120, 120, 34), new Rectangle(20, 162, 120, 34), new Rectangle(20, 204, 120, 34)};
    // tumbang lata
    int tpPhase, tpPause; double tpT, tpRx = CAN_X, tpRy = 190, tpFly, tpTx, tpTy, tpFall; boolean tpHit;
    // patintero
    double ptRow, ptX = 0.5; int ptN; double[] ptG = new double[8], ptV = new double[8]; int ptCool;
    // sipa
    int spCount, spTarget, spPhase, spKick, spCool; double spX, spY, spVx, spVy, spG = 0.15, spFootX = IW / 2.0;
    // luksong tinik
    int ltPhase; double ltT, ltG, ltCam, ltJumpT, ltJumpG; boolean ltOk;

    // ---- BAGONG SISTEMA
    boolean[] invited = new boolean[5]; boolean jungleReady, jungleDone, jungleActive; int jgPhase, jgT, jgFound, jgTagged, jgTime;
    boolean[] jgHidden = new boolean[5], jgFoundF = new boolean[5], jgTag = new boolean[5]; int[] jgSpot = new int[5]; String jgHint = "";
    final List<Npc> npcs = new ArrayList<>(); Npc nearNpc; final List<Actor> dogs = new ArrayList<>(); boolean dogChase; int dogT, dogEvents;
    Online online;
    void startOnline(String ip, int port) { online = new Online(this, ip, port); }
    void endOnline() { online = null; down.clear(); toLogin(Login.S.PLAY); login().setTab(1); }
    Cine cine; int fallCool; boolean wasRunning;
    double stamina = 100; boolean running; boolean bigMap;
    final Map<String, BufferedImage> miniCache = new HashMap<>();
    int atkKind, carabaoQuest, buyShop, voiceLine = -1; double voiceSec; Actor carabao; boolean carabaoPenned;
    // work scenes
    double workAnim; double[] chX = new double[8], chY = new double[8]; int[] chT = new int[8]; double wsPail;
    // boxing
    double bxPX, bxCX; int bxPHp, bxCHp, bxT, bxPCool, bxCCool, bxPAct, bxCAct, bxCWind, bxCBlockT, bxHitP, bxHitC; boolean bxBlock;

    // =====================================================================
    //  SETUP
    // =====================================================================
    public BuhayBataVer2() {
        setPreferredSize(new Dimension(IW * 2, IH * 2));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        addMouseWheelListener(e -> { if (state == State.LOGIN) login().wheel(e.getWheelRotation()); });
        hasImgDir = Px.asset("images").isDirectory();
        maps.put("village", Maps.village());
        maps.put("beach", Maps.beach());
        maps.put("house", Maps.house());
        maps.put("pisonet", Maps.pisonet());
        maps.put("bukid", Maps2.bukid());
        maps.put("sapa", Maps2.sapa());
        maps.put("jungle", Maps2.jungle());
        resetGame();
        timer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame f = new JFrame("BUHAY BATA - BARANGAY MAY BITAW");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JLabel l = new JLabel("NAGLO-LOAD ANG BARANGAY MAY BITAW...", SwingConstants.CENTER);
            l.setForeground(new Color(0xffcd75)); l.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
            JPanel sp = new JPanel(new BorderLayout()); sp.setBackground(new Color(0x1a1c2c)); sp.add(l);
            sp.setPreferredSize(new Dimension(IW * 2, IH * 2));
            f.setContentPane(sp); f.pack(); f.setMinimumSize(new Dimension(640, 360)); f.setLocationRelativeTo(null); f.setVisible(true);
            new Thread(() -> {
                final BuhayBataVer2 p = new BuhayBataVer2();
                SwingUtilities.invokeLater(() -> { f.setContentPane(p); f.revalidate(); f.repaint(); p.requestFocusInWindow(); p.login().open(Login.S.TITLE); p.state = State.LOGIN; });
            }, "loader").start();
        });
    }

    void resetGame() {
        map = maps.get("village");
        me = new Actor("player", playerName, "village", 190, 440); me.dir = 0;
        kim = new Actor("kim", "Nanay Kim", "house", 190, 172); kim.dir = 0;
        friends = new Friend[] {
            new Friend("khate", "Khate", "pisonet", 428, 196, 2, "sporty", "PISO NET"),
            new Friend("joem", "Joem", "village", 800, 600, 3, "mainit", "COURT"),
            new Friend("cess", "Cess", "beach", 640, 410, 1, "pikon", "BEACH"),
            new Friend("kyle", "Kyle", "bukid", 1000, 650, 2, "kalog", "BUKID"),
            new Friend("jose", "Jose", "sapa", 860, 410, 1, "mabait", "SAPA")
        };
        minutes = DAY_START; beaten = new boolean[5]; sipag = 0; totalWins = 0; totalLosses = 0; palo = 0; tasksDone = 0; taskCount = 0;
        task = null; callPending = false; nextCall = DAY_START; firstCallDone = false; pool.clear();
        meMood = "normal"; nearFriend = null; approacher = null; approachCb = null; nearKind = 0; nearSpot = ""; inviteTimer = 0;
        curFriend = friends[0]; talkOverGame = false; bannerT = 0; endingMode = false; doorCool = 0;
        lines = new ArrayList<>(); menuOpts = new ArrayList<>(); parts.clear(); sceneNpc = ""; sceneBg = "";
        camX = 0; camY = 300;
        invited = new boolean[5]; jungleReady = jungleDone = jungleActive = false; jgPhase = 0; jgFound = jgTagged = 0;
        stamina = 100; running = false; bigMap = false; atkKind = 0; buyShop = 0; voice.stop(); voiceLine = -1;
        level = 1; score = 0; pendingClear = 0; scoreMsgT = 0; scoreMsg = ""; lockCool = 0; levelDone = new boolean[3];
        resetEnding();
        initNpcs();
    }

    // =====================================================================
    //  HELPERS
    // =====================================================================
    static double clamp(double v, double lo, double hi) { return Px.clamp(v, lo, hi); }
    static double lerp(double a, double b, double t) { return Px.lerp(a, b, t); }
    static double easeOut(double t) { return Px.easeOut(t); }
    static int hash(int x, int y) { return Px.hash(x, y); }
    static Color lerpC(Color a, Color b, double t) { return Px.lerpC(a, b, t); }
    static Color ac(Color c, double a) { return Px.ac(c, a); }

    void rect(Graphics2D g, int x, int y, int w, int h, Color c) { Px.rect(g, x, y, w, h, c); }
    void box(Graphics2D g, int x, int y, int w, int h, Color f, Color e) { Px.box(g, x, y, w, h, f, e); }
    void panel(Graphics2D g, int x, int y, int w, int h, Color f, Color e) { Px.panel(g, x, y, w, h, f, e); }
    void text(Graphics2D g, String s, int x, int y, int sc, Color c) { Px.text(g, s, x, y, sc, c); }
    void textS(Graphics2D g, String s, int x, int y, int sc, Color c) { Px.textS(g, s, x, y, sc, c); }
    void textC(Graphics2D g, String s, int cx, int y, int sc, Color c) { Px.textC(g, s, cx, y, sc, c); }
    int textW(String s, int sc) { return Px.textW(s, sc); }
    List<String> wrapChars(String t, int n) { return Px.wrapChars(t, n); }

    String pick(String... a) { return a[rnd.nextInt(a.length)]; }
    boolean held(int a, int b) { return down.contains(a) || down.contains(b); }
    void setMsg(String s, int frames) { gMsg = s; gMsgT = frames; }
    int beatenCount() { int n = 0; for (boolean b : beaten) if (b) n++; return n; }
    int friendIdx(Friend f) { for (int i = 0; i < friends.length; i++) if (friends[i] == f) return i; return 0; }
    boolean locked() { return approacher != null || transDir != 0 || talkOverGame || bigMap || jgPhase == 1; }
    Friend friendByKey(String k) { for (Friend f : friends) if (f.key.equals(k)) return f; return null; }

    String formatTime(int mins) {
        int h = mins / 60, m = mins % 60;
        int hh = (h % 12 == 0) ? 12 : h % 12;
        return String.format("%d:%02d %s", hh, m, h >= 13 ? "PM" : (h == 12 ? "NN" : "AM"));
    }

    String nameOf(String key) {
        if (key.equals("player")) return playerName;
        switch (key) {
            case "badong": return "Tatay Badong"; case "kim": return "Nanay Kim"; case "lola": return "Lola Nanay Kim"; case "lolo": return "Lolo Jholo"; case "grace": return "Grace";
            case "reggie": return "Manong Reggie"; case "nena": return "Aling Nena"; case "baby": return "Aling Baby"; case "lorna": return "Tita Lorna";
            case "joy": return "Ate Joy"; case "ruel": return "Mang Ruel"; default: break;
        }
        if (key.equals("reina")) return "Aling Reina";
        if (key.isEmpty()) return "";
        return Character.toUpperCase(key.charAt(0)) + key.substring(1);
    }

    String friendMood(Friend f) { return f.anger >= 3 ? "galit" : (f.anger >= 1 ? "inis" : "normal"); }
    String moodOf(Actor a) { return a == me ? meMood : (a instanceof Friend ? friendMood((Friend) a) : "normal"); }
    String blipFor(String who) {
        if (who.isEmpty()) return "";
        if (who.equals("player")) return "blip2";
        if (who.equals("kim") || who.equals("reina")) return "blip3";
        return "blip";
    }
    void banner(String s) { bannerText = s; bannerT = 190; audio.play("chime"); }
    int minsLeft() { return task == null ? 0 : task.deadline - (int) minutes; }

    // ---------- particles
    void spawn(double x, double y, double vx, double vy, double grav, int life, int sz, Color c) {
        Part p = new Part();
        p.x = x; p.y = y; p.vx = vx; p.vy = vy; p.grav = grav; p.life = life; p.max = life; p.sz = sz; p.c = c;
        parts.add(p);
    }
    void spawnText(String s, double x, double y, double vx, double vy, int life, int sc, Color c) {
        Part p = new Part();
        p.x = x; p.y = y; p.vx = vx; p.vy = vy; p.life = life; p.max = life; p.sz = sc; p.c = c; p.s = s;
        parts.add(p);
    }
    void burst(double x, double y, int n, Color... cols) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, s = 0.5 + rnd.nextDouble() * 1.8;
            spawn(x, y, Math.cos(a) * s, Math.sin(a) * s - 0.7, 0.07, 28 + rnd.nextInt(20), 2, cols[rnd.nextInt(cols.length)]);
        }
    }
    void updateParts() {
        for (Iterator<Part> it = parts.iterator(); it.hasNext();) {
            Part p = it.next();
            p.x += p.vx; p.y += p.vy; p.vy += p.grav;
            if (p.s != null) p.x += Math.sin((p.max - p.life) * 0.12) * 0.25;
            if (--p.life <= 0) it.remove();
        }
    }
    void drawParts(Graphics2D g) {
        for (Part p : parts) {
            Color c = ac(p.c, p.life / (p.max * 0.4));
            if (p.s != null) text(g, p.s, (int) p.x, (int) p.y, p.sz, c);
            else rect(g, (int) p.x, (int) p.y, p.sz, p.sz, c);
        }
    }

    // ---------- transitions
    void transition(Runnable mid) {
        if (transDir != 0) { if (mid != null) mid.run(); return; }
        transDir = 1; transT = 0; transMid = mid;
    }
    void updateTransition() {
        if (transDir == 0) return;
        transT++;
        if (transT >= TR) {
            if (transDir == 1) {
                transDir = -1; transT = 0;
                Runnable m = transMid; transMid = null;
                if (m != null) m.run();
            } else { transDir = 0; transT = 0; }
        }
    }
    void drawTransition(Graphics2D g) {
        if (transDir == 0) return;
        double f = (transDir == 1) ? transT / (double) TR : 1 - transT / (double) TR;
        g.setColor(K);
        for (int by = 0; by < IH; by += 16) for (int bx = 0; bx < IW; bx += 16) {
            double th = (hash(bx / 16, by / 16) % 100) / 100.0 * 0.7 + ((bx / 16 + by / 16) / 60.0) * 0.3;
            if (th < f) g.fillRect(bx, by, 16, 16);
        }
    }


    // =====================================================================
    //  DIALOGUE + MENU
    // =====================================================================
    void say(String who, String mood, String text) {
        lines.add(new Dlg(who, mood, text.replace("{name}", playerName), text));
    }

    void startTalk(Runnable after) {
        voice.stop(); voiceLine = -1;
        afterTalk = after; lineIdx = 0; chars = 0; charAcc = 0; talkT = 0; inviteTimer = 0;
        sceneNpc = ""; sceneBg = map.id;
        for (Dlg d : lines) if (!d.who.isEmpty() && !d.who.equals("player")) { sceneNpc = d.who; break; }
        if (lines.isEmpty()) {
            state = State.WORLD;
            if (after != null) after.run();
            return;
        }
        state = State.TALK;
    }

    void advanceTalk() {
        if (lines.isEmpty() || lineIdx >= lines.size()) return;
        Dlg l = lines.get(lineIdx);
        if (chars < l.text.length()) { chars = l.text.length(); charAcc = chars; return; }
        audio.play("select"); voice.stop();
        lineIdx++; chars = 0; charAcc = 0;
        if (lineIdx >= lines.size()) {
            lines = new ArrayList<>();
            Runnable r = afterTalk; afterTalk = null;
            state = State.WORLD;
            if (r != null) r.run();
        }
    }

    void openMenu(String title, List<String> opts, String[] hints, IntConsumer cb) {
        menuTitle = title; menuOpts = opts; menuHints = hints; menuSel = 0; menuCb = cb; menuT = 0;
        if (sceneNpc.isEmpty() && curFriend != null && !talkOverGame) sceneNpc = "";
        state = State.MENU;
        audio.play("select");
    }

    void pickMenu(int i) {
        if (i < 0 || i >= menuOpts.size()) return;
        audio.play("select");
        IntConsumer cb = menuCb; menuCb = null;
        state = State.WORLD;
        if (cb != null) cb.accept(i);
    }

    void menuKey(int k) {
        int n = menuOpts.size();
        if (n == 0) return;
        if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) { menuSel = (menuSel + n - 1) % n; audio.play("blip"); }
        else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) { menuSel = (menuSel + 1) % n; audio.play("blip"); }
        else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E) pickMenu(menuSel);
        else if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_9) pickMenu(k - KeyEvent.VK_1);
    }

    // =====================================================================
    //  INTRO -> WORLD
    // =====================================================================
    void startPressed() {
        if (state != State.INTRO || introPhase != 0 || introT < 230 || transDir != 0) return;
        audio.play("start");
        nameBuf = "";
        login().open(Login.S.TITLE);
        state = State.LOGIN;
    }

    // ---------- LOGIN / PROFILE / CHECKPOINT
    Login login;
    Login login() { if (login == null) login = new Login(this); return login; }
    boolean hasProfile() { return login != null && login.profile != null; }

    /** LUMABAS SA LARO (Minecraft-style na menu) */
    void quitGame() { if (embedded) { closeEmbedded(); return; } System.exit(0); }

    void backToTitle() { transition(() -> { introT = 230; introPhase = 0; wakeT = 0; wakeDone = false; login().open(Login.S.TITLE); state = State.LOGIN; }); }

    // ---------- NAKAKABIT SA GODOT MENU (MenuServer/Launcher)
    boolean embedded, closed, creatorOnly;
    Runnable onExit;
    JFrame win;

    /** Binubuksan ng Godot home screen: diretsong laro sa kabanata/checkpoint ng profile sa slot. */
    static void openFromMenu(final int slot, final int chapter, final int cp, final Runnable onClose) {
        SwingUtilities.invokeLater(() -> {
            final JFrame f = new JFrame("BUHAY BATA - BARANGAY MAY BITAW");
            f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            JLabel l = new JLabel("NAGLO-LOAD ANG BARANGAY MAY BITAW...", SwingConstants.CENTER);
            l.setForeground(new Color(0xffcd75)); l.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
            JPanel sp = new JPanel(new BorderLayout()); sp.setBackground(new Color(0x1a1c2c)); sp.add(l);
            sp.setPreferredSize(new Dimension(IW * 2, IH * 2));
            f.setContentPane(sp); f.pack(); f.setMinimumSize(new Dimension(640, 360)); f.setLocationRelativeTo(null);
            f.setAlwaysOnTop(true); f.setVisible(true); f.toFront(); f.setAlwaysOnTop(false);
            final BuhayBataVer2[] ref = new BuhayBataVer2[1];
            f.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosing(java.awt.event.WindowEvent e) {
                    if (ref[0] != null) ref[0].closeEmbedded(); else { f.dispose(); if (onClose != null) onClose.run(); }
                }
            });
            new Thread(() -> {
                final BuhayBataVer2 p = new BuhayBataVer2();
                p.embedded = true; p.win = f; p.onExit = onClose; ref[0] = p;
                SwingUtilities.invokeLater(() -> { f.setContentPane(p); f.revalidate(); f.repaint(); p.requestFocusInWindow(); p.startFromMenu(slot, chapter, cp); });
            }, "loader").start();
        });
    }

    /** Binubuksan ng Godot: ang character creator lang (slot -1 = bagong karakter). Pagkatapos mag-TAPOS, isasara at babalik sa Godot. */
    static void openCreator(final int slot, final Runnable onClose) {
        SwingUtilities.invokeLater(() -> {
            final JFrame f = new JFrame("BUHAY BATA - KARAKTER");
            f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            JPanel sp = new JPanel(new BorderLayout()); sp.setBackground(new Color(0x1a1c2c));
            sp.setPreferredSize(new Dimension(IW * 2, IH * 2));
            f.setContentPane(sp); f.pack(); f.setMinimumSize(new Dimension(640, 360)); f.setLocationRelativeTo(null);
            f.setAlwaysOnTop(true); f.setVisible(true); f.toFront(); f.setAlwaysOnTop(false);
            final BuhayBataVer2[] ref = new BuhayBataVer2[1];
            f.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosing(java.awt.event.WindowEvent e) {
                    if (ref[0] != null) ref[0].closeEmbedded(); else { f.dispose(); if (onClose != null) onClose.run(); }
                }
            });
            new Thread(() -> {
                final BuhayBataVer2 p = new BuhayBataVer2();
                p.embedded = true; p.creatorOnly = true; p.win = f; p.onExit = onClose; ref[0] = p;
                SwingUtilities.invokeLater(() -> {
                    f.setContentPane(p); f.revalidate(); f.repaint(); p.requestFocusInWindow();
                    Login lg = p.login(); lg.open(Login.S.TITLE); p.state = State.LOGIN;
                    if (slot >= 0 && slot < lg.slots.length && lg.slots[slot] != null) lg.editLook(lg.slots[slot], Login.S.TITLE); else lg.newProfile(Login.S.TITLE);
                    if (lg.scr != Login.S.CREATE) p.closeEmbedded();   // puno na ang slot
                });
            }, "loader").start();
        });
    }

    void startFromMenu(int slot, int chapter, int cp) {
        Login lg = login();
        if (slot >= 0 && slot < lg.slots.length && lg.slots[slot] != null) lg.profile = lg.slots[slot];
        if (!hasProfile()) { closeEmbedded(); return; }
        if (chapter == 2) launchChapter2(cp); else launchChapter1();
    }

    void closeEmbedded() {
        if (closed) return;
        closed = true;
        timer.stop(); audio.muted = true; audio.stopMusic(); audio.stopAmb(); voice.stop();
        if (ch2 != null) ch2.shutdown();
        if (win != null) win.dispose();
        if (onExit != null) onExit.run();
    }

    void toLogin(Login.S s) {
        if (embedded) { closeEmbedded(); return; }
        transition(() -> {
            if (ch2 != null) ch2.shutdown();
            voice.stop(); talkOverGame = false; sceneNpc = ""; bannerT = 0; bigMap = false; endingMode = false;
            login().open(s); state = State.LOGIN;
        });
    }

    void prepareProfile() {
        Profile p = login.profile;
        playerName = p.name; p.apply(); pixCache.clear();
        if (ch2 != null) ch2.shutdown();
    }

    void launchChapter1() {
        transition(() -> {
            prepareProfile();
            resetGame(); introT = 230; introPhase = 1; wakeT = 0; wakeDone = false; state = State.INTRO;
            banner(embedded ? "F1 = BUMALIK SA GODOT MENU" : "F1 = BUMALIK SA MENU");
        });
    }

    void launchChapter2(int cp) {
        transition(() -> {
            prepareProfile();
            resetGame();
            chapter2().beginAt(cp);
            banner("F1 = BUMALIK SA MENU");
        });
    }

    void checkpoint(int cp) {
        if (!hasProfile()) return;
        Profile p = login.profile;
        if (cp > p.ch2Reached) p.ch2Reached = cp;
        login.saveCurrent();
    }

    void ch2Finished() { if (!hasProfile()) return; login.profile.ch2Done = true; login.profile.ch2Reached = 4; login.saveCurrent(); }

    void ch1Finished() {
        if (!hasProfile()) return;
        Profile p = login.profile; p.ch1Done = true; p.ch1Score = Math.max(p.ch1Score, score); p.ch1Levels = 3; login.saveCurrent();
    }

    void confirmName() {
        String n = nameBuf.trim();
        playerName = n.isEmpty() ? "JUAN" : n.toUpperCase();
        resetGame();
        audio.play("start");
        introPhase = 1; wakeT = 0; wakeDone = false;
        state = State.INTRO;
    }

    void enterWorld() {
        state = State.WORLD; lines = new ArrayList<>();
        map = maps.get("village");
        me.mapId = "village"; me.x = 190; me.y = 446; me.dir = 3; meMood = "normal";
        snapCamera();
        showLocation();
        say("", "", "Sabado ng umaga sa Barangay May Bitaw. Gising ka na sa lilim ng puno ng mangga.");
        say("", "", "WASD / Arrow keys = lakad. E = kausapin o gumawa. Bantayan ang TASK BAR sa ibaba at ang oras!");
        say("", "", "LEVEL 1: sundin ang utos ni Nanay Kim. Kapag tapos, mabubuksan ang LEVEL 2 (COURT), tapos LEVEL 3 (PISO NET).");
        say("", "", "Kapag nagkamali, nahuli o natalo ka, BABAWASAN ang PUNTOS mo!");
        startTalk(() -> startCall());
    }

    Chapter2 ch2;
    Chapter2 chapter2() { if (ch2 == null) ch2 = new Chapter2(this); return ch2; }
    boolean inCh2() { return ch2 != null && ch2.active; }

    /** magpatugtog ng maikling animasyon; tatawagin ang `done` pagkatapos */
    void playCine(Cine.Kind k, String who, Runnable done) {
        me.moving = false; running = false; bigMap = false;
        cine = new Cine(this, k, who, done);
    }

    /** "nadala": naubos ang takbo habang tumatakbo -> natisod at bumagsak (Kabanata 1 at 2) */
    void checkExhausted(boolean ranNow) {
        if (ranNow && stamina <= 0.5 && fallCool <= 0 && cine == null && transDir == 0 && state == State.WORLD) {
            fallCool = 600; stamina = 28;
            final boolean chased = dogChase && !dogs.isEmpty();
            playCine(Cine.Kind.FALL, null, () -> { meMood = "normal"; if (chased) dogBite(); else banner("NADALA KA SA TAKBO! MAGPAHINGA MUNA"); });
        }
    }

    void restartAll() {
        if (embedded) { closeEmbedded(); return; }
        transition(() -> {
            if (ch2 != null) ch2.shutdown();
            introT = 0; introPhase = 0; wakeT = 0; wakeDone = false; nameBuf = "";
            if (hasProfile()) { resetGame(); login().open(Login.S.PLAY); state = State.LOGIN; return; }
            resetGame(); login().open(Login.S.TITLE); state = State.LOGIN;
        });
    }

    void showLocation() { locName = map.name; locT = 150; }

    void snapCamera() {
        camX = clamp(me.x - IW / 2.0, 0, Math.max(0, map.w - IW));
        camY = clamp(me.y - IH / 2.0 - 20, 0, Math.max(0, map.h - IH));
        if (map.indoor) { camX = 0; camY = 0; }
    }

    void changeMap(String id, int sx, int sy, int dir) {
        transition(() -> {
            audio.play("door");
            map = maps.get(id);
            me.mapId = id; me.x = sx; me.y = sy; me.dir = dir; me.moving = false;
            doorCool = 40; snapCamera(); showLocation(); approacher = null; approachCb = null;
            parts.clear(); inviteTimer = 0; onMapEnter(id);
        });
    }

    // =====================================================================
    //  MOM (KIM): CALLS, TASKS, ATTACK
    // =====================================================================
    void startCall() {
        audio.play("call");
        say("", "", "May sumisigaw mula sa bahay...");
        say("kim", "normal", pick("{name}! ANAK! PUMASOK KA NA DITO SA BAHAY, MAY IUUTOS AKO!", "{name}! TUMAYO KA NA DIYAN AT PUMASOK DITO SA BAHAY!", "ANAK! HALIKA NGA RITO, MAY GAGAWIN KA!"));
        say("player", "gulat", "OPO, NAY! PAPUNTA NA PO AKO!");
        startTalk(() -> { callPending = true; callDeadline = (int) minutes + 15; banner("PUMUNTA SA BAHAY NI NANAY KIM!"); });
    }

    int pickTaskType() {
        if (pool.isEmpty()) { for (int i = 0; i < 7; i++) pool.add(i); Collections.shuffle(pool, rnd); }
        return pool.remove(0);
    }

    void assignTask() {
        Task t = new Task(); t.type = pickTaskType(); taskCount++;
        int d = Math.max(16, 32 - 3 * tasksDone);
        t.deadline = (int) minutes + d;
        int boost = Math.min(8, tasksDone * 2);
        say("kim", "normal", "{name}, ANAK. MAY GAGAWIN KA NGAYON.");
        switch (t.type) {
            case T_BUY: {
                int k = rnd.nextInt(ITEMS.length);
                t.item = ITEMS[k];
                say("kim", "normal", "PAKIBILI NGA NG " + t.item + " KAY REINA SA TINDAHAN NI REINA. " + PRICES[k] + " PISO LANG 'YAN.");
                say("kim", "inis", "ISIPIN MO NA TAMA ANG BIBILHIN HA! PAG MALI, MAKAKATIKIM KA!");
                break;
            }
            case T_TUSOK: {
                int k = rnd.nextInt(ITEMS_R.length);
                t.item = ITEMS_R[k];
                say("kim", "normal", "PAKIBILI NGA NG " + t.item + " KAY MANONG REGGIE. " + PRICES_R[k] + " PISO LANG 'YAN. NASA TABI NG KALSADA SIYA, SA KAPITBAHAY.");
                say("kim", "inis", "TAMA DAPAT ANG BIBILHIN HA! PAG MALI, PALO ANG KAKAIN MO!");
                break;
            }
            case T_SWEEP: t.need = 4 + boost / 2; say("kim", "normal", "WALISIN MO ANG BAKURAN. MARAMING TUYONG DAHON! LIMANG LUGAR ANG DAPAT MALINIS."); break;
            case T_WATER: t.need = 12 + boost; say("kim", "normal", "MAG-IGIB KA NG TUBIG SA POSO. WALA NANG TUBIG SA DRUM!"); break;
            case T_FEED: t.need = 10 + boost; say("kim", "normal", "PAKAININ MO ANG MGA MANOK SA MANUKAN. GUTOM NA SILA!"); break;
            case T_LAUNDRY: t.need = 12 + boost; say("kim", "normal", "ISAMPAY MO ANG LABADA SA SAMPAYAN BAGO UMULAN!"); break;
            default: t.need = 14 + boost; say("kim", "normal", "HUGASAN MO ANG MGA PINGGAN SA LABABO. DALIAN MO!"); break;
        }
        say("kim", "inis", "TAPUSIN MO SA LOOB NG " + d + " MINUTO O MAKAKATIKIM KA SA'KIN!");
        say("player", "gulat", "O-OPO, NAY! GAGAWIN KO NA PO!");
        task = t;
        startTalk(() -> banner("UTOS: " + taskTitle()));
    }

    String taskTitle() {
        if (task == null) return "";
        switch (task.type) {
            case T_BUY: case T_TUSOK: return "BUMILI NG " + task.item;
            case T_SWEEP: return "WALISIN ANG BAKURAN";
            case T_WATER: return "MAG-IGIB NG TUBIG";
            case T_FEED: return "PAKAININ ANG MANOK";
            case T_LAUNDRY: return "ISAMPAY ANG LABADA";
            default: return "HUGASAN ANG PINGGAN";
        }
    }

    String taskStepText() {
        if (callPending) return "PUMUNTA SA BAHAY NI NANAY KIM";
        if (task == null) return "";
        if (task.stage >= 1) return "IULAT KAY NANAY KIM SA BAHAY";
        switch (task.type) {
            case T_BUY: return "TINDAHAN NI REINA (VILLAGE)";
            case T_TUSOK: return "TUSOK-TUSOK NI MANONG REGGIE";
            case T_SWEEP: { int n = 0; for (boolean b : task.dust) if (b) n++; return "WALISIN ANG BAKURAN " + n + "/5"; }
            case T_WATER: return "POSO SA VILLAGE";
            case T_FEED: return "MANUKAN SA TABI NG BAHAY";
            case T_LAUNDRY: return "SAMPAYAN SA VILLAGE";
            default: return "LABABO SA LOOB NG BAHAY";
        }
    }

    /** {mapId, spotId} ng kasalukuyang layunin */
    String[] taskTarget() {
        if (callPending && task == null) return new String[]{"house", "kim"};
        if (task == null) return null;
        if (task.stage >= 1) return new String[]{"house", "kim"};
        switch (task.type) {
            case T_BUY: return new String[]{"village", "buy"};
            case T_TUSOK: return new String[]{"village", "tusok"};
            case T_SWEEP: for (int i = 0; i < 5; i++) if (!task.dust[i]) return new String[]{"village", "dust" + i}; return new String[]{"house", "kim"};
            case T_WATER: return new String[]{"village", "pump"};
            case T_FEED: return new String[]{"village", "coop"};
            case T_LAUNDRY: return new String[]{"village", "line"};
            default: return new String[]{"house", "sink"};
        }
    }

    int[] markerPos() {
        if (inCh2()) return ch2.marker();
        int[] xm = extraMarker();
        if (xm != null) return xm;
        String[] t = taskTarget();
        if (t == null) return null;
        if (t[0].equals(map.id)) {
            if (t[1].equals("kim")) return new int[]{(int) kim.x, (int) kim.y - 56};
            int[] s = map.spot.get(t[1]);
            return s == null ? null : new int[]{s[0], s[1] - 52};
        }
        if (map.id.equals("village")) { int[] d = map.spot.get("door"); return new int[]{d[0], d[1] - 40}; }
        if (!map.exits.isEmpty()) { Maps.Exit e = map.exits.get(0); return new int[]{e.r.x + e.r.width / 2, e.r.y - 30}; }
        return null;
    }

    boolean spotRelevant(String id) {
        if (id.equals("buy") || id.equals("tusok")) return true;
        if (task == null || task.stage >= 1) return false;
        switch (task.type) {
            case T_SWEEP: return id.startsWith("dust") && !task.dust[id.charAt(4) - '0'];
            case T_WATER: return id.equals("pump");
            case T_FEED: return id.equals("coop");
            case T_LAUNDRY: return id.equals("line");
            case T_DISHES: return id.equals("sink");
            default: return false;
        }
    }

    String spotPrompt(String id) {
        if (id.equals("buy")) return "[E] PUMUNTA KAY ALING REINA";
        if (id.equals("tusok")) return "[E] BUMILI KAY MANONG REGGIE";
        if (id.startsWith("dust")) return "[E] WALISIN";
        switch (id) {
            case "pump": return "[E] MAG-IGIB";
            case "coop": return "[E] MAGPAKAIN";
            case "line": return "[E] ISAMPAY";
            case "sink": return "[E] HUGASAN";
            default: return "[E]";
        }
    }

    void spotAction(String id) {
        if (id.equals("buy")) { openBuy(0); return; }
        if (id.equals("tusok")) { openBuy(1); return; }
        if (task == null) return;
        if (id.startsWith("dust")) {
            final int idx = id.charAt(4) - '0';
            startWork("WINAWALIS...", task.need, 0, () -> {
                task.dust[idx] = true;
                int n = 0; for (boolean b : task.dust) if (b) n++;
                if (n >= 5) { task.stage = 1; banner("MALINIS NA ANG BAKURAN! IULAT KAY NANAY KIM"); }
                else banner("MALINIS! " + n + "/5");
            });
        } else {
            String lab = id.equals("pump") ? "NAG-IIGIB..." : (id.equals("coop") ? "NAGPAPAKAIN..." : (id.equals("line") ? "NAGSASAMPAY..." : "NAGHUHUGAS..."));
            int kind = id.equals("pump") ? 1 : (id.equals("coop") ? 2 : (id.equals("line") ? 3 : 4));
            startWork(lab, task.need, kind, () -> { task.stage = 1; banner("TAPOS! IULAT KAY NANAY KIM SA BAHAY"); });
        }
    }

    // ---------- work (mash E)
    void startWork(String label, int need, int kind, Runnable done) {
        workLabel = label; workNeed = Math.max(3, need); workProg = 0; workIdle = 0; workKind = kind; workDone = done;
        state = State.WORK;
    }

    void workPress() {
        workProg += 1; workIdle = 0;
        audio.play(workKind == 1 ? "blip" : "blip2");
        double px = me.x, py = me.y - 8;
        workFx();
        if (workProg >= workNeed) {
            Runnable r = workDone; workDone = null;
            state = State.WORLD; audio.play("coin");
            burst(px, py - 20, 14, YELLOW, WH, LIME);
            if (r != null) r.run();
        }
    }

    // ---------- talk to Kim
    void talkKim() {
        if (callPending && task == null) { callPending = false; firstCallDone = true; assignTask(); return; }
        if (task != null && task.stage >= 1) { reportTask(); return; }
        if (task != null) {
            say("kim", "inis", "ANO NA, {name}? " + taskTitle() + " PA! " + Math.max(0, minsLeft()) + " MINUTO NA LANG!");
            startTalk(null);
            return;
        }
        say("kim", "masaya", pick("SIGE, ANAK, LARO KA MUNA. TATAWAGIN KITA PAG MAY IUUTOS.", "NAKAKAIN KA NA BA? MAGHINTAY KA LANG AT MAY ILULUTO AKO.", "LARO KA MUNA SA LABAS PERO HUWAG KANG MALALAYO!"));
        startTalk(null);
    }

    void reportTask() {
        final Task t = task;
        if ((t.type == T_BUY || t.type == T_TUSOK) && t.wrong) {
            say("kim", "gulat", "ANO 'TO?! HINDI ITO ANG INUTOS KO!");
            addScore(-PEN_WRONG, "MALING BINILI!");
            startTalk(() -> momAttack("MALI ANG BINILI MO!"));
            return;
        }
        tasksDone++; sipag += 2; meMood = "masaya";
        if (minutes > t.deadline) addScore(PTS_TASK - PEN_LATE, "TAPOS PERO HULI"); else addScore(PTS_TASK + PTS_ONTIME, "TAMA AT MAAGA!");
        say("kim", "masaya", pick("SALAMAT, ANAK! MABUTI KANG BATA!", "AYAN, MAGALING! TAPOS NA PALA!", "NAKU, MAAASAHAN TALAGA ANG ANAK KO!"));
        if (minutes > t.deadline) say("kim", "inis", "PERO ANTAGAL MO HA. SA SUSUNOD, MAS MAAGA!");
        say("player", "masaya", "OPO, NAY! LARO PO MUNA AKO SANDALI!");
        startTalk(() -> {
            meMood = "normal"; task = null; nextCall = (int) minutes + 12 + rnd.nextInt(10);
            banner("TAPOS ANG UTOS NI NANAY KIM! (" + tasksDone + ")"); burst(me.x, me.y - 20, 24, YELLOW, WH, LIME, PINKC);
            evalLevels(); playLevelClear(null);
        });
    }

    // ---------- jumpscare / palo
    void momAttack(String why) {
        state = State.ATTACK; atkT = 0; atkWhy = why; flash = 0;
        double bx = me.x, by = me.y;
        switch (me.dir) { case 0: by -= 150; break; case 1: by += 150; break; case 2: bx += 170; break; default: bx -= 170; break; }
        atkKim = new Actor("kim", "Kim", map.id, bx, by);
        atkKim.dir = (me.dir == 0) ? 0 : (me.dir == 1 ? 1 : (me.dir == 2 ? 2 : 3));
        meMood = "gulat"; me.moving = false;
        atkKind = rnd.nextInt(2);
        if (atkKind == 1) atkKim = null;
        audio.play("alert");
    }

    void updateAttack() {
        if (atkKind == 1) { updateHanger(); return; }
        atkT++;
        if (atkT < 90 && atkKim != null) {
            double dx = me.x - atkKim.x, dy = me.y - atkKim.y, d = Math.hypot(dx, dy);
            if (atkT == 4) spawnText("HOY!!!", me.x - 24, me.y - 70, 0, -0.2, 70, 2, new Color(0xff6b6b));
            if (d > 14) {
                atkKim.x += dx / d * 4.2; atkKim.y += dy / d * 4.2; atkKim.moving = true; atkKim.walk += 0.4;
                atkKim.dir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1);
                if (atkT % 6 == 0) { shake = 4; spawn(atkKim.x, atkKim.y - 1, 0, -0.1, 0, 14, 2, DIRT1); }
            } else atkT = 90;
        }
        if (atkT == 90) { flash = 14; shake = 30; audio.play("hit"); burst(me.x, me.y - 30, 26, YELLOW, WH, new Color(0xff6b6b)); }
        if (atkT == 130) audio.play("angry");
        if (atkT == 190) { flash = 8; audio.play("hit"); shake = 20; }
        if (atkT >= 250) finishAttack();
    }

    void finishAttack() {
        final String why = atkWhy;
        atkKim = null; meMood = "malungkot"; palo++; sipag -= 1; minutes += 6; addScore(-PEN_PALO, "PALO!");
        if (task != null) {
            if (task.stage >= 1 && (task.type == T_BUY || task.type == T_TUSOK) && task.wrong) { task.stage = 0; task.wrong = false; }
            task.deadline = (int) minutes + 14;
        }
        if (callPending) callDeadline = (int) minutes + 14;
        lines = new ArrayList<>();
        say("kim", "galit", why + (atkKind == 1 ? " PALO HANGER ANG KAKAIN MO!" : " ANAK, ANO BA?!"));
        say("kim", "galit", "SA SUSUNOD, SUMUNOD KA NANG MAAGA AT TAMA! NAIINTINDIHAN MO?!");
        say("player", "malungkot", "OPO, NAY... SORRY PO... ARAY KO PO...");
        sceneNpc = "kim";
        startTalk(() -> { meMood = "normal"; banner("PALO #" + palo + "!  +6 MINUTO"); });
    }

    // =====================================================================
    //  EVENTS
    // =====================================================================
    boolean checkEvents() {
        if (minutes >= DAY_END) { startEnding(); return true; }
        if (callPending && minutes >= callDeadline) { momAttack("HINDI KA PUMUNTA AGAD NANG TAWAGIN KITA!"); return true; }
        if (task != null && minutes >= task.deadline) { momAttack("HINDI MO PA TAPOS ANG UTOS KO!"); return true; }
        if (task == null && !callPending && minutes >= nextCall) { startCall(); return true; }
        return false;
    }

    // =====================================================================
    //  PLAYMATES + GAMES
    // =====================================================================
    void startApproach(Friend f, Runnable cb) {
        approacher = f; approachCb = cb; approachEmote = 40;
        audio.play("alert");
    }

    String[] greet(Friend f) {
        switch (f.trait) {
            case "sporty": return new String[]{"UY, {name}! LARO TAYO? HANDA NA AKO!", "masaya"};
            case "mainit": return new String[]{"OY {name}! HINAHAMON KITA! SINO'NG MAS MAGALING SA ATIN?", "masaya"};
            case "pikon": return new String[]{"HI {name}! LARO TAYO PERO HUWAG MO AKONG TATALUNIN HA!", "normal"};
            case "kalog": return new String[]{"PARE! {name}! LARO TAYO! LIBRE ANG TAWA DITO!", "masaya"};
            default: return new String[]{"HELLO {name}! GUSTO MO BANG MAGLARO TAYO?", "masaya"};
        }
    }

    void friendTalk(final Friend f) {
        curFriend = f;
        if (!friendOpen(f)) { lockedFriendScene(f); return; }
        minutes += 1;
        if (f.anger >= 3) { angryScene(f); return; }
        String[] gr = greet(f);
        say(f.key, f.anger >= 1 ? "inis" : gr[1], gr[0]);
        startTalk(() -> chooseGameMenu(f));
    }

    void chooseGameMenu(final Friend f) {
        curFriend = f;
        if (f.anger >= 3) { angryScene(f); return; }
        final int fi = friendIdx(f);
        final int[] gs = GAMES_OF[fi];
        List<String> o = new ArrayList<>(), h = new ArrayList<>();
        for (int gm : gs) { o.add("Maglaro: " + GAME_NAMES[gm]); h.add(GAME_HINTS[gm]); }
        final boolean canInv = !invited[fi] && !jungleDone;
        if (canInv) { o.add("Yayain sa taguan at taya-tayaan sa GUBAT"); h.add("Anyayahan ang lahat ng 5 kalaro para maglaro ng taguan at taya-tayaan sa gubat!"); }
        o.add("Sa susunod na lang"); h.add("");
        sceneNpc = f.key; sceneBg = map.id;
        openMenu("Ano'ng gagawin n'yo ni " + f.name + "?", o, h.toArray(new String[0]), i -> {
            if (i < gs.length) beginGame(f, gs[i]);
            else if (canInv && i == gs.length) inviteFriend(f);
            else state = State.WORLD;
        });
    }

    void angryScene(final Friend f) {
        say(f.key, "galit", "AYOKO MUNANG MAGLARO! GALIT PA AKO SA'YO, {name}!");
        startTalk(() -> openMenu("Ano'ng gagawin mo?",
            new ArrayList<>(Arrays.asList("Mag-sorry kay " + f.name, "Iwan muna siya")), null, i -> {
                if (i == 0) {
                    say("player", "malungkot", "SORRY NA, " + f.name.toUpperCase() + ". HINDI KO NAMAN SINASADYANG MAPAHIYA KA...");
                    say(f.key, "inis", pick("HMP... SIGE NA NGA. PERO HUWAG MO NA AKONG TATAWANAN HA!", "SIGE, OKAY NA. PERO REMATCH AKO HA!"));
                    f.anger = 1; minutes += 3;
                    startTalk(() -> chooseGameMenu(f));
                } else state = State.WORLD;
            }));
    }

    void beginGame(final Friend f, int g) {
        curFriend = f; curGame = g; talkOverGame = false;
        switch (g) {
            case 0: say(f.key, "masaya", "TUMBANG LATA! IBABATO MO ANG TSINELAS PARA MATUMBA ANG LATA. TATLONG BUHAY LANG, AT LUMALAYO PA BAWAT ROUND!"); break;
            case 1: say(f.key, "masaya", "PATINTERO! TATAWID KA SA MGA LINYA NANG HINDI NAHUHULI NG TAYA. TATLONG BUHAY LANG!"); break;
            case 2: say(f.key, "masaya", "JACK EN POY! TATLONG BUHAY, TATLONG ROUND. HUWAG KANG TUTULAD NANG TUTULAD, BINABASA KITA!"); break;
            case 3: say(f.key, "masaya", "SIPA! TATAAS ANG KAILANGANG BILANG BAWAT ROUND. HUWAG MONG PABAYAANG BUMAGSAK ANG SIPA!"); break;
            case 5: say(f.key, "masaya", "VIDEO GAME! LABAN TAYO SA BOXING DITO SA PISO NET! TATLONG ROUND AT TATLONG BUHAY. HUWAG KANG UMIYAK PAG TALO KA, HA!"); break;
            default: say(f.key, "masaya", "LUKSONG TINIK! TATALON KA SA KAMAY NAMIN. TUMATAAS ANG TINIK BAWAT ROUND. TATLONG BUHAY LANG!"); break;
        }
        say("player", "masaya", "SIGE, GAME! SIMULAN NA NATIN!");
        startTalk(() -> transition(() -> { initGame(); state = State.GAME; }));
    }

    void finishGame(boolean won) {
        final Friend f = curFriend;
        int fi = friendIdx(f);
        minutes += 8;
        talkOverGame = true;
        lines = new ArrayList<>();
        String gn = GAME_NAMES[curGame].toUpperCase();
        audio.play(won ? "win" : "lose");
        if (won) {
            totalWins++; f.iWon++; meMood = "masaya"; addScore(PTS_WIN, "PANALO KAY " + f.name.toUpperCase() + "!");
            burst(IW / 2.0, 140, 36, YELLOW, WH, LIME, ORANGE);
            say("player", "masaya", pick("YEHEY! PANALO AKO SA " + gn + "!", "HINDI AKO NAGPATALO! PANALO AKO!", "ANG SAYA! AKO ANG NANALO!"));
            switch (f.trait) {
                case "sporty": f.anger = Math.max(0, f.anger - 1); say(f.key, "masaya", pick("ANG GALING MO, {name}! SIGE, REMATCH TAYO MAMAYA!", "WOW! PANALO KA! MAGALING KA TALAGA!")); break;
                case "mainit": f.anger += 2; if (f.anger >= 3) say(f.key, "galit", pick("DAYA! HINDI COUNTED 'YAN! AYOKO NA!", "HMP! ANG YABANG MO! NAKAKAINIS KA NA!")); else say(f.key, "inis", pick("SUWERTE KA LANG! HINDI PA AKO SERYOSO KANINA!", "HMP! NADULAS LANG AKO KANINA!")); break;
                case "pikon": f.anger += 1; if (f.anger >= 3) say(f.key, "galit", "HMP! LAGI MO NA LANG AKONG TINATALO! AYOKO NANG MAGLARO!"); else say(f.key, "malungkot", pick("HMUHU... LAGI NA LANG AKONG TALO...", "HAY... KAUNTI NA LANG SANA, PANALO NA AKO.")); break;
                case "kalog": say(f.key, "masaya", pick("HAHAHA! ANG GALING MO PARE! BAWI AKO MAMAYA!", "AYOS! TALO AKO PERO OKAY LANG, LIBRE MO NA LANG AKO NG YELO!")); break;
                default: f.anger = Math.max(0, f.anger - 1); say(f.key, "masaya", pick("CONGRATULATIONS, {name}! GALING MO TALAGA!", "NAKU, MAGALING KA! MASAYA AKO PARA SA'YO!")); break;
            }
            if (!beaten[fi]) {
                beaten[fi] = true;
                final int n = beatenCount();
                lines.add(new Dlg("", "", "TASK: natalo mo si " + f.name + "! (" + n + "/5)"));
                afterWinBanner = () -> { banner(n >= 5 ? "LAHAT NG KALARO NATALO MO!" : "NATALO MO SI " + f.name.toUpperCase() + "!  " + n + "/5"); if (n >= 5) burst(IW / 2.0, 120, 50, YELLOW, WH, PINKC, LIME); };
            }
        } else {
            totalLosses++; f.iLost++; meMood = "malungkot"; shake = 14; addScore(-PEN_LOSS, "TALO KAY " + f.name.toUpperCase());
            say("player", "malungkot", pick("AWW, TALO AKO SA " + gn + "...", "HAY, KAUNTI NA LANG SANA!", "NAKAKAINIS! MUNTIK NA!"));
            switch (f.trait) {
                case "sporty": f.anger = Math.max(0, f.anger - 1); say(f.key, "masaya", pick("YEHEY, PANALO AKO! AYOS LANG 'YAN, {name}, SA SUSUNOD IKAW NAMAN!", "HEHE! PRACTICE KA LANG, KAYA MO 'YAN!")); break;
                case "mainit": say(f.key, "masaya", pick("HAHAHA! TALO KA! MAHINA KA PALA EH!", "AKO ANG PINAKAMAGALING! HAHAHA!")); say("player", "inis", "HOY, " + f.name.toUpperCase() + "! REMATCH! HINDI PA AKO TAPOS!"); break;
                case "pikon": f.anger = Math.max(0, f.anger - 1); say(f.key, "masaya", pick("YEHEY! PANALO AKO! AKO ANG PINAKAMAGALING!", "HIHI! PANALO AKO NGAYON!")); break;
                case "kalog": say(f.key, "masaya", pick("HAHAHA! SAYANG, PARE! PERO ANG KALOG MO TUMALO!", "ULIT! ULIT! MAS NAKAKATAWA KA PAG TALO!")); break;
                default: f.anger = Math.max(0, f.anger - 1); say(f.key, "masaya", pick("SALAMAT SA LARO! SA SUSUNOD ULIT, ANG GALING MO PA RIN!", "OKAY LANG 'YAN, {name}! LAGI KANG MAY PAGKAKATAON!")); break;
            }
        }
        if (f.anger >= 3) audio.play("angry");
        sceneNpc = f.key;
        startTalk(() -> afterGame());
    }

    Runnable afterWinBanner;

    void afterGame() {
        transition(() -> {
            talkOverGame = false; meMood = "normal"; state = State.WORLD; sceneNpc = "";
            if (afterWinBanner != null) { Runnable r = afterWinBanner; afterWinBanner = null; r.run(); }
            evalLevels();
            if (checkEvents()) return;
            if (pendingClear != 0) { playLevelClear(null); return; }
            chooseGameMenu(curFriend);
        });
    }

    // =====================================================================
    //  BUYING AT ALING REINA'S (first person)
    // =====================================================================
    void openBuy() { openBuy(0); }

    void openBuy(int shop) {
        buyShop = shop;
        String seller = shop == 0 ? "reina" : "reggie";
        int need = shop == 0 ? T_BUY : T_TUSOK;
        if (task != null && task.type == need && task.stage == 0) {
            if (shop == 0) say("reina", "masaya", "MAGANDANG UMAGA, {name}! ANO'NG BIBILHIN MO NGAYON?");
            else say("reggie", "masaya", "OY {name}! TUSOK-TUSOK! MAINIT PA! ANO'NG KUKUNIN MO?");
            startTalk(() -> { state = State.BUY; buySel = 0; buyT = 0; buyDone = false; buyChosen = -1; buyMsg = ""; });
        } else if (shop == 1) {
            say("reggie", "masaya", pick("TUSOK-TUSOK! FISHBALL, KWEK-KWEK, ISAW! MASARAP 'TO!", "{name}! KUNG MAY UTOS SI NANAY KIM NA PABILI, DITO KA LANG!", "TUSOK DITO, TUSOK DOON! MURA LANG!"));
            startTalk(null);
        } else {
            say("reina", "masaya", pick("{name}! WALA KANG BIBILHIN NGAYON? KUNG MAY UTOS SI NANAY KIM, BALIK KA DITO!", "MAGANDANG ARAW! BUKAS ANG TINDAHAN HANGGANG HAPON!", "PABILI PO! HA HA! JOKE LANG. LARO KA MUNA!"));
            startTalk(null);
        }
    }

    void buyConfirm() {
        if (buyDone) return;
        buyChosen = buySel; buyDone = true; buyT = 0;
        boolean ok = (buyShop == 0 ? ITEMS : ITEMS_R)[buySel].equals(task.item);
        task.wrong = !ok;
        audio.play("coin");
        buyMsg = "ETO ANG " + (buyShop == 0 ? ITEMS : ITEMS_R)[buySel] + "! " + (buyShop == 0 ? PRICES : PRICES_R)[buySel] + " PISO LANG!";
    }

    void finishBuy() {
        state = State.WORLD;
        task.stage = 1; minutes += 3;
        banner("NAKABILI KA! IUWI KAY NANAY KIM");
    }

    // =====================================================================
    //  ENDING
    // =====================================================================
    void startEnding() {
        if (!endingMode) unfinishedPenalty();
        talkOverGame = false; endingMode = true; lines = new ArrayList<>();
        audio.play("call");
        say("", "", "Alas-dos na ng hapon. May malakas na boses na tumawag mula sa bahay...");
        if (palo >= 3) say("kim", "galit", "{name}! KAIN NA! MARAMING PALO ANG NAKUHA MO NGAYON, HA!");
        else if (tasksDone >= 3) say("kim", "masaya", "{name}! KAIN NA, ANAK! SALAMAT SA LAHAT NG TULONG MO NGAYON!");
        else say("kim", "normal", "{name}! ANAK! KAIN NA! UWIAN NA!");
        say("player", "gulat", "OPO, NAY! PAUWI NA PO AKO!");
        for (Friend f : friends) {
            if (f.anger >= 3) say(f.key, "galit", "HMP! UUWI NA RIN AKO. HUWAG MO NA AKONG YAYAIN BUKAS!");
            else if (f.anger >= 1) say(f.key, "inis", "SIGE, {name}. BUKAS, BABAWI AKO HA!");
            else say(f.key, "masaya", "BYE, {name}! ANG SAYA NG LARO NATIN! BUKAS ULIT!");
        }
        if (jungleDone) say("kyle", "masaya", "ANG SAYA NG TAGUAN-TAYA SA GUBAT KANINA! ULIT BUKAS!");
        say("player", "masaya", "SALAMAT SA PAGLALARO, MGA KAIBIGAN! BUKAS ULIT!");
        say("", "", "Kabuuang PUNTOS mo ngayong araw: " + score + ".");
        say("", "", "At masayang umuwi ang bata para kumain ng mainit na sinigang.");
        startTalk(() -> transition(this::beginEndingScene));
    }


    // =====================================================================
    //  UPDATE LOOP
    // =====================================================================
    /** (non-Javadoc)
	 * @see BuhayBataVer2#actionPerformed(java.awt.event.ActionEvent)
	 */
    @Override public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        acc += now - lastNs;
        lastNs = now;
        if (acc > STEP * 5) acc = STEP * 5;
        while (acc >= STEP) { update(); acc -= STEP; }
        repaint();
    }

    String desiredTrack() {
        if (state == State.LOGIN) return "menu";
        if (state == State.INTRO || state == State.NAME) return "lullaby";
        if (state == State.ENDING || endingMode) return "home";
        if (state == State.GAME || talkOverGame) return "game";
        if (state == State.ATTACK) return "";
        if (map.id.equals("bukid") || map.id.equals("sapa")) return "bukid";
        if (map.id.equals("jungle")) return "jungle";
        if (map.id.equals("beach")) return "beach";
        if (map.indoor) return "indoor";
        return "day";
    }

    void update() {
        frame++;
        if (bannerT > 0) bannerT--;
        if (locT > 0) locT--;
        if (shake > 0) shake--;
        if (flash > 0) flash--;
        if (lockCool > 0) lockCool--;
        if (scoreMsgT > 0) scoreMsgT--;
        updateTransition();
        updateParts();
        if (fallCool > 0) fallCool--;
        if (online != null) { audio.setTrack("menu"); audio.setAmbient(""); online.update(); if (online != null && online.finished) endOnline(); return; }
        if (cine != null) { cine.update(); return; }
        if (inCh2()) { audio.setTrack(ch2.track()); audio.setAmbient(ch2.ambient()); ch2.update(); return; }
        if (state == State.LOGIN) { audio.setTrack("menu"); audio.setAmbient(""); login().update(); return; }
        audio.setTrack(desiredTrack());
        audio.setAmbient(ambientFor());
        switch (state) {
            case INTRO: case NAME: updateIntro(); break;
            case WORLD: updateWorld(); break;
            case TALK: updateTalk(); updateAmbientActors(); break;
            case WORK: updateWork(); updateAmbientActors(); break;
            case ATTACK: updateAttack(); break;
            case BUY: buyT++; break;
            case MENU: if (menuT < 20) menuT++; break;
            case GAME: updateGame(); break;
            case ENDING: updateEnding(); break;
            default: break;
        }
        if (state == State.WORLD || state == State.TALK || state == State.MENU || state == State.WORK || state == State.ATTACK || state == State.BUY) updateCamera();
    }

    void updateCamera() {
        if (map.indoor) { camX = 0; camY = 0; return; }
        double tx = clamp(me.x - IW / 2.0, 0, Math.max(0, map.w - IW)), ty = clamp(me.y - IH / 2.0 - 20, 0, Math.max(0, map.h - IH));
        camX += (tx - camX) * 0.12; camY += (ty - camY) * 0.12;
    }

    void updateIntro() {
        introT++;
        if (introPhase == 0 && introT % 60 == 0) spawnText("Z", 214, 292, 0.15, -0.3, 100, 2, WH);
        if (introT % 50 == 0) spawn(230 + rnd.nextInt(180), 120 + rnd.nextInt(40), (rnd.nextDouble() - 0.3) * 0.5, 0.35, 0, 300, 2, rnd.nextBoolean() ? GREEN : LIME);
        if (introT % 90 == 0) audio.play("chirp");
        if (introPhase == 1) {
            wakeT++;
            if (wakeT == 1) audio.play("alert");
            if (wakeT == 60) audio.play("jump");
            if (wakeT >= 170 && !wakeDone) { wakeDone = true; transition(this::enterWorld); }
        }
    }

    void updateTalk() {
        talkT++;
        if (lines.isEmpty() || lineIdx >= lines.size()) return;
        Dlg l = lines.get(lineIdx);
        int len = l.text.length();
        if (voiceLine != lineIdx) { voiceLine = lineIdx; voiceSec = voice.speak(l.who, l.raw, l.mood); }
        if (chars < len) {
            double sp = 1.4;
            if (voiceSec > 0) sp = Math.max(0.5, Math.min(1.4, len / (voiceSec * 60.0 + 1)));
            charAcc += sp;
            int nc = Math.min(len, (int) charAcc);
            if (nc > chars) {
                String b = blipFor(l.who);
                if (!b.isEmpty() && nc % 3 == 0 && l.text.charAt(nc - 1) != ' ') audio.play(b);
                chars = nc;
            }
        }
    }

    void updateAmbientActors() {
        if (map.id.equals("house") && frame % 14 == 0) spawn(kim.x + 22 + rnd.nextInt(10), 128, (rnd.nextDouble() - 0.5) * 0.2, -0.45, 0, 40, 3, ac(WH, 0.8));
    }

    void updateWork() {
        workIdle++;
        if (workIdle > 24) workProg = Math.max(0, workProg - 0.03);
        updateAmbientActors();
    }

    // ---------- collision
    boolean blocked(double nx, double ny) {
        Rectangle feet = new Rectangle((int) nx - 6, (int) ny - 3, 12, 6);
        for (Rectangle r : map.solids) if (r.intersects(feet)) return true;
        return map.extraBlock != null && map.extraBlock.test(nx, ny);
    }

    void moveMe(double dx, double dy) {
        double nx = clamp(me.x + dx, map.minX, map.maxX), ny = clamp(me.y + dy, map.minY, map.maxY);
        if (lockedZone(nx, ny)) { lockHint("SARADO PA ANG COURT! TAPUSIN MUNA ANG LEVEL 1"); return; }
        if (blocked(nx, ny)) return;
        for (Friend f : friends) if (f.mapId.equals(map.id) && !(jungleActive && jgHidden[friendIdx(f)]) && Math.abs(nx - f.x) < 12 && Math.abs(ny - f.y) < 6) return;
        for (Npc n : npcs) if (n.mapId.equals(map.id) && Math.abs(nx - n.x) < 12 && Math.abs(ny - n.y) < 6) return;
        if (map.id.equals("house") && Math.abs(nx - kim.x) < 12 && Math.abs(ny - kim.y) < 6) return;
        me.x = nx; me.y = ny;
    }

    void updateWorld() {
        boolean lk = locked();
        if (doorCool > 0) doorCool--;
        double dx = 0, dy = 0;
        if (!lk) {
            if (held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) dx -= 1;
            if (held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) dx += 1;
            if (held(KeyEvent.VK_UP, KeyEvent.VK_W)) dy -= 1;
            if (held(KeyEvent.VK_DOWN, KeyEvent.VK_S)) dy += 1;
        }
        me.moving = (dx != 0 || dy != 0);
        running = me.moving && !lk && held(KeyEvent.VK_SHIFT, KeyEvent.VK_SHIFT) && stamina > 2;
        boolean ranNow = running || (wasRunning && me.moving && held(KeyEvent.VK_SHIFT, KeyEvent.VK_SHIFT) && stamina <= 2);
        wasRunning = running;
        if (running) stamina = Math.max(0, stamina - 0.45); else stamina = Math.min(100, stamina + (me.moving ? 0.1 : 0.3));
        if (ranNow && stamina <= 2) { stamina = 0; checkExhausted(true); }
        if (me.moving) {
            double len = Math.hypot(dx, dy), sp = (map.id.equals("beach") && me.y > 480) ? 1.2 : (running ? 2.8 : 1.8);
            moveMe(dx / len * sp, 0); moveMe(0, dy / len * sp);
            me.walk += running ? 0.26 : 0.16;
            me.dir = Math.abs(dx) >= Math.abs(dy) && dx != 0 ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1);
            if (frame % 9 == 0 && !map.indoor) spawn(me.x + rnd.nextInt(5) - 2, me.y - 1, (rnd.nextDouble() - 0.5) * 0.3, -0.12, 0, 16, 2, map.id.equals("beach") ? Px.SAND2 : DIRT1);
        }
        if (doorCool == 0 && !lk) {
            for (Maps.Exit e : map.exits) if (e.r.contains((int) me.x, (int) me.y)) {
                String why = exitLock(e);
                if (why != null) bounceFromExit(why); else changeMap(e.to, e.sx, e.sy, e.dir);
                break;
            }
        }
        // sumusugod na kaibigan
        if (approacher != null) {
            Friend f = approacher;
            if (approachEmote > 0) { approachEmote--; f.moving = false; }
            else {
                double tx = me.x + (f.x > me.x ? 22 : -22), ty = me.y + 1;
                double ddx = tx - f.x, ddy = ty - f.y, d = Math.hypot(ddx, ddy);
                if (d < 2) {
                    approacher = null; f.moving = false;
                    f.homeX = f.x; f.homeY = f.y; f.tx = f.x; f.ty = f.y; f.wait = 60;
                    Runnable cb = approachCb; approachCb = null;
                    if (cb != null) cb.run();
                } else {
                    f.x += ddx / d * 1.7; f.y += ddy / d * 1.7; f.moving = true; f.walk += 0.3;
                    f.dir = Math.abs(ddx) > Math.abs(ddy) ? (ddx > 0 ? 3 : 2) : (ddy > 0 ? 0 : 1);
                    if (frame % 6 == 0) spawn(f.x, f.y - 1, (rnd.nextDouble() - 0.5) * 0.3, -0.12, 0, 14, 2, DIRT1);
                }
            }
        }
        // gumagala ang mga kaibigan
        for (Friend f : friends) {
            if (!f.mapId.equals(map.id) || f == approacher || jungleActive) continue;
            f.moving = false;
            if (f.wait > 0) { f.wait--; continue; }
            double ddx = f.tx - f.x, ddy = f.ty - f.y, d = Math.hypot(ddx, ddy);
            if (d < 0.6) { f.wait = 60 + rnd.nextInt(180); f.tx = f.homeX + (rnd.nextDouble() - 0.5) * 50; f.ty = f.homeY + (rnd.nextDouble() - 0.5) * 20; f.dir = rnd.nextInt(4); continue; }
            double nx = f.x + ddx / d * 0.4, ny = f.y + ddy / d * 0.4;
            if (!blocked(nx, ny) && Math.hypot(nx - me.x, (ny - me.y) * 1.3) > 18) {
                f.x = nx; f.y = ny; f.moving = true; f.walk += 0.1;
                f.dir = Math.abs(ddx) > Math.abs(ddy) ? (ddx > 0 ? 3 : 2) : (ddy > 0 ? 0 : 1);
            } else { f.wait = 30; f.tx = f.x; f.ty = f.y; }
        }
        updateAmbientActors();
        updateNpcs(); updateCarabao(); updateJungle(); updateDogs();
        if (frame % 420 == 0 && !map.indoor) audio.play("chirp");

        // malapit na interaksyon
        nearFriend = null; nearKind = 0; nearSpot = "";
        if (!lk) {
            double best = 44;
            for (Friend f : friends) {
                if (!f.mapId.equals(map.id) || jungleActive) continue;
                double d = Math.hypot(f.x - me.x, (f.y - me.y) * 1.3);
                if (d < best) { best = d; nearFriend = f; nearKind = 1; }
            }
            if (nearKind == 0 && map.id.equals("house") && Math.hypot(me.x - kim.x, (me.y - kim.y) * 1.3) < 48) nearKind = 2;
            nearNpc = null;
            if (nearKind == 0) { double nb = 40; for (Npc n : npcs) { if (!n.mapId.equals(map.id)) continue; double d = Math.hypot(n.x - me.x, (n.y - me.y) * 1.3); if (d < nb) { nb = d; nearNpc = n; nearKind = 4; } } }
            if (nearKind == 0 && jungleActive && jgPhase == 2) { double hb = 46; for (int i = 0; i < Maps2.JUNGLE_HIDE.length; i++) { int[] sp2 = map.spot.get("h" + i); if (sp2 == null) continue; double d = Math.hypot(sp2[0] - me.x, (sp2[1] - me.y) * 1.2); if (d < hb) { hb = d; nearSpot = "h" + i; nearKind = 5; } } }
            if (nearKind == 0 && carabaoQuest == 1 && carabao != null && carabao.mapId.equals(map.id) && Math.hypot(carabao.x - me.x, (carabao.y - me.y) * 1.2) < 52) nearKind = 6;
            if (nearKind == 0) {
                double bd = 36;
                for (Map.Entry<String, int[]> e : map.spot.entrySet()) {
                    if (!spotRelevant(e.getKey())) continue;
                    double d = Math.hypot(e.getValue()[0] - me.x, (e.getValue()[1] - me.y) * 1.2);
                    if (d < bd) { bd = d; nearKind = 3; nearSpot = e.getKey(); }
                }
            }
        }
        if (lk) return;
        minutes += 1.0 / 160.0;
        if (checkEvents()) return;
        checkDogZone();
        // minsan ay lumalapit ang kalaro para mag-imbita
        inviteTimer++;
        if (inviteTimer > 60 * 28 && nearKind == 0 && task == null && !jungleActive && !dogChase) {
            inviteTimer = 0;
            List<Friend> pl = new ArrayList<>();
            for (int i = 0; i < friends.length; i++) if (friends[i].anger < 3 && !beaten[i] && friendOpen(friends[i]) && friends[i].mapId.equals(map.id)) pl.add(friends[i]);
            if (!pl.isEmpty()) {
                final Friend f = pl.get(rnd.nextInt(pl.size()));
                startApproach(f, () -> { String[] gr = greet(f); say(f.key, gr[1], gr[0]); startTalk(() -> chooseGameMenu(f)); });
            }
        }
    }

    void interact() {
        if (locked()) return;
        if (nearKind == 1 && nearFriend != null) friendTalk(nearFriend);
        else if (nearKind == 2) talkKim();
        else if (nearKind == 3) spotAction(nearSpot);
        else if (nearKind == 4 && nearNpc != null) npcTalk(nearNpc);
        else if (nearKind == 5) searchSpot(nearSpot);
        else if (nearKind == 6) ropeCarabao();
    }

    // =====================================================================
    //  MINI-GAMES (3 buhay, tumitindi bawat round)
    // =====================================================================
    void initGame() {
        gLives = 3; gRound = 1; gRounds = (curGame == 4) ? 4 : 3; gPause = 0; gNext = 0; gBanner = 70;
        gFriendMood = "normal"; gMsg = ""; gMsgT = 0; parts.clear(); jpLast = -1;
        startRound();
    }

    void startRound() {
        gFriendMood = "normal";
        switch (curGame) {
            case 0: tpPhase = 0; tpT = rnd.nextDouble() * 6; tpFall = 0; tpHit = false; tpFly = 0; break;
            case 1:
                ptN = 2 + gRound; ptRow = 0; ptX = 0.5; ptCool = 0;
                for (int i = 1; i <= ptN; i++) { ptG[i] = 0.15 + rnd.nextDouble() * 0.7; ptV[i] = (0.006 + 0.0028 * gRound + 0.0012 * curFriend.skill) * (i % 2 == 0 ? 1 : -1); }
                break;
            case 2: jpPhase = 0; jpMine = -1; jpTheirs = -1; jpResult = ""; jpTimer = 0; break;
            case 3:
                spCount = 0; spTarget = new int[]{4, 7, 10}[Math.min(2, gRound - 1)];
                spX = IW / 2.0 + (rnd.nextDouble() - 0.5) * 120; spY = 60; spVx = 0; spVy = 0; spG = 0.14 + 0.02 * (gRound - 1); spFootX = IW / 2.0; spCool = 0; spPhase = 1; spKick = 0;
                break;
            case 5: bxStart(); break;
            default: ltPhase = 0; ltT = 0; ltCam = 0; ltOk = false; ltG = 0; break;
        }
    }

    void roundClear() {
        gNext = 1; gPause = 85; gFriendMood = "gulat"; audio.play("coin");
        gBanner = 0; setMsg("ROUND " + gRound + " CLEAR!", 85);
        burst(IW / 2.0, 150, 22, YELLOW, WH, LIME);
    }

    void loseLife() {
        gLives--; gNext = gLives <= 0 ? 4 : 2; gPause = 85; shake = 14; gFriendMood = "masaya"; audio.play("hit");
    }

    void handleNext() {
        int n = gNext; gNext = 0;
        if (n == 1) {
            if (gRound >= gRounds) { finishGame(true); return; }
            gRound++; startRound(); gBanner = 80;
        } else if (n == 2) startRound();
        else if (n == 4) finishGame(false);
    }

    void updateGame() {
        if (gMsgT > 0) gMsgT--;
        if (gBanner > 0) gBanner--;
        if (curGame == 0 && tpHit && tpFall < 1) tpFall = Math.min(1, tpFall + 0.08);
        if (gPause > 0) { gPause--; if (gPause == 0) handleNext(); return; }
        switch (curGame) {
            case 0: updTumbang(); break;
            case 1: updPatintero(); break;
            case 2: updJep(); break;
            case 3: updSipa(); break;
            case 5: updBoxing(); break;
            default: updLuksong(); break;
        }
    }

    // ---- Tumbang lata
    double canScale() { return new double[]{1.0, 0.8, 0.64}[Math.min(2, gRound - 1)]; }
    int canY() { return 238 - (gRound - 1) * 16; }

    void tumbangThrow() {
        if (tpPhase != 0 || gPause > 0) return;
        tpTx = tpRx; tpTy = tpRy; tpPhase = 1; tpFly = 0;
        audio.play("throw");
    }

    void updTumbang() {
        double sp = 1.0 + 0.32 * (gRound - 1) + 0.1 * curFriend.skill;
        if (tpPhase == 0) {
            tpT += 0.04 * sp;
            tpRx = CAN_X + 150 * Math.sin(tpT * 1.3);
            tpRy = canY() - 40 + 74 * Math.sin(tpT * 1.9 + 1.0);
        } else if (tpPhase == 1) {
            tpFly += 0.04;
            if (tpFly >= 1) {
                double cs = canScale();
                boolean hit = Math.abs(tpTx - CAN_X) < 26 * cs + 20 && tpTy > canY() - 72 * cs - 18 && tpTy < canY() + 16;
                tpPhase = 2;
                if (hit) { tpHit = true; shake = 10; audio.play("hit"); burst(CAN_X, canY() - 30, 20, LGRAY, WH, YELLOW); setMsg("TUMBA ANG LATA!", 80); roundClear(); }
                else { setMsg(pick("SABLAY!", "MALAYO!", "MUNTIK NA!"), 80); burst(tpTx, tpTy, 8, DIRT1, Px.DIRT2); loseLife(); }
            }
        }
    }

    // ---- Patintero
    void updPatintero() {
        if (held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) ptX -= 0.012;
        if (held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) ptX += 0.012;
        if (held(KeyEvent.VK_UP, KeyEvent.VK_W) || down.contains(KeyEvent.VK_SPACE)) ptRow += 0.0105;
        ptX = clamp(ptX, 0.04, 0.96);
        for (int i = 1; i <= ptN; i++) {
            ptG[i] += ptV[i];
            if (ptG[i] < 0.06) { ptG[i] = 0.06; ptV[i] = Math.abs(ptV[i]); }
            if (ptG[i] > 0.94) { ptG[i] = 0.94; ptV[i] = -Math.abs(ptV[i]); }
        }
        if (ptCool > 0) { ptCool--; return; }
        for (int i = 1; i <= ptN; i++) {
            if (Math.abs(ptRow - i) < 0.2 && Math.abs(ptX - ptG[i]) < 0.095) {
                setMsg("NAHULI KA NG TAYA!", 80); ptCool = 80; loseLife(); return;
            }
        }
        if (ptRow >= ptN + 1) { setMsg("NAKATAWID KA!", 80); roundClear(); }
    }

    // ---- Jack en Poy
    int jpCompare(int a, int b) { if (a == b) return 0; return ((a + 1) % 3 == b) ? -1 : 1; }

    void jpChoose(int c) {
        if (jpPhase != 0 || gPause > 0) return;
        jpMine = c; jpPhase = 1; jpTimer = 0; gFriendMood = "normal";
        audio.play("select");
    }

    void updJep() {
        if (jpPhase == 1) {
            jpTimer++;
            if (jpTimer == 1 || jpTimer == 37 || jpTimer == 75) audio.play("blip2");
            if (jpTimer > 100) {
                double pc = (gRound == 1 ? 0.0 : (gRound == 2 ? 0.45 : 0.72)) + 0.04 * curFriend.skill;
                jpTheirs = (jpLast >= 0 && rnd.nextDouble() < pc) ? (jpLast + 1) % 3 : rnd.nextInt(3);
                jpLast = jpMine;
                int r = jpCompare(jpMine, jpTheirs);
                jpPhase = 2; jpTimer = 0;
                if (r == 0) { jpResult = "PAREHO! ULIT!"; gFriendMood = "gulat"; audio.play("back"); }
                else if (r > 0) { jpResult = "PANALO KA!"; roundClear(); }
                else { jpResult = curFriend.name.toUpperCase() + " ANG PANALO!"; loseLife(); }
            }
        } else if (jpPhase == 2) {
            jpTimer++;
            if (jpTimer > 55 && gPause == 0) { jpPhase = 0; jpMine = -1; jpTheirs = -1; gFriendMood = "normal"; }
        }
    }

    // ---- Sipa
    static final int FOOT_Y = 290;

    void sipaKick() {
        if (spPhase != 1 || spCool > 0 || gPause > 0) return;
        boolean inZone = spVy > 0 && spY > FOOT_Y - 64 && spY < FOOT_Y + 24;
        if (!inZone) { setMsg("MAAGA PA!", 40); spCool = 18; audio.play("back"); return; }
        if (Math.abs(spX - spFootX) > 42 - 4 * (gRound - 1)) { setMsg("SABLAY ANG PAA!", 40); spCool = 18; audio.play("back"); return; }
        spCount++; spKick = 10; audio.play("kick");
        spG = Math.min(0.3, 0.14 + 0.02 * (gRound - 1) + 0.006 * spCount);
        spVy = -Math.sqrt(2 * spG * 140);
        spVx = (rnd.nextDouble() - 0.5) * 3.4;
        setMsg("SIPA! " + spCount, 35);
        burst(spX, spY, 6, WH, YELLOW);
        if (spCount >= spTarget) { spPhase = 2; roundClear(); }
    }

    void updSipa() {
        if (spKick > 0) spKick--;
        if (spCool > 0) spCool--;
        if (spPhase != 1) return;
        if (held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) spFootX -= 4.2;
        if (held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) spFootX += 4.2;
        spFootX = clamp(spFootX, 70, IW - 70);
        spVy += spG; spY += spVy; spX += spVx;
        if (spX < 90) { spX = 90; spVx = Math.abs(spVx); }
        if (spX > IW - 90) { spX = IW - 90; spVx = -Math.abs(spVx); }
        if (spY > FOOT_Y + 44) { spPhase = 2; setMsg("NAHULOG ANG SIPA!", 80); loseLife(); }
    }

    // ---- Luksong tinik
    void luksongJump() {
        if (ltPhase != 0 || gPause > 0) return;
        int lv = Math.min(gRound - 1, 3);
        double lo = 0.25 + 0.15 * lv, w = 0.30 - 0.04 * lv;
        ltJumpG = ltG; ltOk = ltG >= lo && ltG <= lo + w;
        ltPhase = 1; ltJumpT = 0; audio.play("jump");
    }

    void updLuksong() {
        int lv = Math.min(gRound - 1, 3);
        double lo = 0.25 + 0.15 * lv;
        if (ltPhase == 0) {
            ltT += 0.05 + 0.009 * lv + 0.005 * curFriend.skill;
            ltG = 0.5 - 0.5 * Math.cos(ltT);
        } else if (ltPhase == 1) {
            ltJumpT += 0.02;
            ltCam = Math.sin(Math.PI * Math.min(1, ltJumpT)) * (30 + 130 * ltJumpG);
            if (ltJumpT >= 1) {
                ltCam = 0; ltPhase = 2;
                if (ltOk) { setMsg("NAKATAWID KA!", 80); roundClear(); }
                else { setMsg(ltJumpG < lo ? "NATISOD KA SA TINIK!" : "SOBRANG TAAS! NATUMBA KA!", 80); loseLife(); }
            }
        }
    }


    // =====================================================================
    //  INPUT
    // =====================================================================
    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        boolean repeat = down.contains(k);
        down.add(k);
        if (k == KeyEvent.VK_M && !repeat) { audio.toggle(); return; }
        if (k == KeyEvent.VK_V && !repeat) { voice.toggle(); banner("BOSES: " + (voice.enabled ? "ON" : "OFF")); return; }
        if (k == KeyEvent.VK_N && !repeat && state == State.WORLD && !talkOverGame && transDir == 0) { bigMap = !bigMap; audio.play("select"); return; }
        if (k == KeyEvent.VK_ESCAPE && bigMap) { bigMap = false; return; }
        if (k == KeyEvent.VK_F9 && !repeat) { java.io.File vd = Px.asset("voice"); vd.mkdirs(); voice.dump(new java.io.File(vd, "_LAHAT_NG_NAKITANG_LINYA.txt")); banner("NA-SAVE ANG LISTAHAN NG LINYA SA voice/"); return; }
        if (transDir != 0) return;
        if (online != null) { if (!repeat) online.key(k); return; }
        if (cine != null) { if (!repeat) cine.key(k); return; }
        if (state == State.LOGIN) { login().key(k, repeat); return; }
        if (k == KeyEvent.VK_F1 && !repeat && hasProfile() && state != State.INTRO && state != State.NAME) { toLogin(Login.S.PLAY); return; }
        if (state == State.WORK && (k == KeyEvent.VK_E || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER)) { workPress(); return; }
        if (inCh2()) { if (!repeat || ch2.ph == Chapter2.P.KFLY) ch2.key(k); return; }
        if (repeat) return;
        if (k == KeyEvent.VK_ESCAPE) {
            if (state == State.ENDING && endContinue) { if (endContT > 20) { endContinue = false; audio.play("back"); } return; }
            if (state == State.INTRO || state == State.ENDING) { if (embedded) { closeEmbedded(); return; } System.exit(0); }
            if (state == State.WORK) { state = State.WORLD; return; }
        }
        boolean act = k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E;
        switch (state) {
            case INTRO: if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) startPressed(); break;
            case NAME:
                if (k == KeyEvent.VK_ENTER) confirmName();
                else if (k == KeyEvent.VK_BACK_SPACE && nameBuf.length() > 0) { nameBuf = nameBuf.substring(0, nameBuf.length() - 1); audio.play("back"); }
                break;
            case WORLD: if (act) interact(); break;
            case TALK: if (act) advanceTalk(); break;
            case MENU: menuKey(k); break;
            case GAME: gameKey(k); break;
            case BUY:
                if (!buyDone) {
                    if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W) { buySel = (buySel + ITEMS.length - 1) % ITEMS.length; audio.play("blip"); }
                    else if (k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) { buySel = (buySel + 1) % ITEMS.length; audio.play("blip"); }
                    else if (act) buyConfirm();
                } else if (act && buyT > 25) finishBuy();
                break;
            case ENDING: endingKey(k); break;
            default: break;
        }
    }

    void gameKey(int k) {
        boolean act = k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER;
        switch (curGame) {
            case 0: if (act) tumbangThrow(); break;
            case 2:
                if (k == KeyEvent.VK_1 || k == KeyEvent.VK_Z) jpChoose(0);
                else if (k == KeyEvent.VK_2 || k == KeyEvent.VK_X) jpChoose(1);
                else if (k == KeyEvent.VK_3 || k == KeyEvent.VK_C) jpChoose(2);
                break;
            case 3: if (act) sipaKick(); break;
            case 4: if (act) luksongJump(); break;
            case 5: if (act) bxPunch(); break;
            default: break;
        }
    }

    @Override public void keyReleased(KeyEvent e) { down.remove(e.getKeyCode()); }

    @Override public void keyTyped(KeyEvent e) {
        if (state == State.LOGIN) { login().typed(e.getKeyChar()); return; }
        if (state != State.NAME) return;
        char ch = e.getKeyChar();
        if ((Character.isLetterOrDigit(ch) || ch == ' ') && nameBuf.length() < 10) {
            nameBuf += ch;
            audio.play("blip2");
        }
    }

    Point toInternal(MouseEvent e) {
        return new Point((int) ((e.getX() - viewX) / viewS), (int) ((e.getY() - viewY) / viewS));
    }

    @Override public void mousePressed(MouseEvent e) {
        if (transDir != 0) return;
        Point p = toInternal(e);
        if (online != null) { online.click(p); return; }
        if (cine != null) { cine.click(); return; }
        if (state == State.LOGIN) { login().click(p); return; }
        if (inCh2()) { ch2.click(p); return; }
        switch (state) {
            case INTRO: if (START_BTN.contains(p)) startPressed(); break;
            case TALK: advanceTalk(); break;
            case MENU:
                for (int i = 0; i < menuRects.size(); i++) {
                    if (menuRects.get(i).contains(p)) { pickMenu(i); break; }
                }
                break;
            case WORK: workPress(); break;
            case GAME:
                if (curGame == 2) { for (int i = 0; i < JP_BTN.length; i++) if (JP_BTN[i].contains(p)) jpChoose(i); }
                else gameKey(KeyEvent.VK_SPACE);
                break;
            case BUY: if (buyDone && buyT > 25) finishBuy(); else if (!buyDone) buyConfirm(); break;
            case ENDING: endingClick(p); break;
            default: break;
        }
    }

    @Override public void mouseMoved(MouseEvent e) {
        Point p = toInternal(e);
        if (state == State.LOGIN) { login().hover(p); return; }
        startHover = START_BTN.contains(p);
        endingHover(p);
        if (state == State.MENU) {
            for (int i = 0; i < menuRects.size(); i++) {
                if (menuRects.get(i).contains(p) && menuSel != i) { menuSel = i; audio.play("blip"); }
            }
        }
    }

    @Override public void mouseClicked(MouseEvent e) { }
    @Override public void mouseReleased(MouseEvent e) { }
    @Override public void mouseEntered(MouseEvent e) { }
    @Override public void mouseExited(MouseEvent e) { }
    @Override public void mouseDragged(MouseEvent e) { }


    // =====================================================================
    //  FACES
    // =====================================================================
    BufferedImage loadImg(String name) {
        if (imgCache.containsKey(name)) return imgCache.get(name);
        BufferedImage img = null;
        String[] dirs = {"images/", "./images/", "src/images/", "res/"};
        String[] exts = {".png", ".jpg", ".jpeg"};
        outer:
        for (String d : dirs) {
            for (String x : exts) {
                File f = Px.asset(d + name + x);
                if (f.isFile()) {
                    try { img = ImageIO.read(f); } catch (Exception ex) { img = null; }
                    if (img != null) break outer;
                }
            }
        }
        imgCache.put(name, img);
        return img;
    }

    BufferedImage faceImage(String key, String mood) {
        if (key.equals("player") && hasProfile()) return null;   // sariling character ng manlalaro
        BufferedImage m = loadImg(key + "_" + mood);
        return m != null ? m : loadImg(key);
    }

    static int post(int v) {
        if (!POSTERIZE) return v;
        return Math.min(255, ((v + 16) / 32) * 32);
    }

    static boolean insideRound(int x, int y, int res, int rc) {
        int dx = Math.min(x, res - 1 - x), dy = Math.min(y, res - 1 - y);
        if (dx >= rc || dy >= rc) return true;
        double ex = rc - dx - 0.5, ey = rc - dy - 0.5;
        return ex * ex + ey * ey <= rc * rc;
    }

    BufferedImage makePixel(BufferedImage src, int res) {
        int sw = src.getWidth(), sh = src.getHeight(), side = Math.min(sw, sh);
        int ox = (sw - side) / 2, oy = (sh - side) / 2;
        int rc = Math.max(2, res / 6);
        boolean[][] in = new boolean[res][res];
        for (int y = 0; y < res; y++) for (int x = 0; x < res; x++) in[y][x] = insideRound(x, y, res, rc);
        BufferedImage out = new BufferedImage(res, res, BufferedImage.TYPE_INT_ARGB);
        int bg = LGRAY.getRGB(), edge = K.getRGB();
        for (int y = 0; y < res; y++) {
            int y0 = oy + (int) ((long) y * side / res);
            int y1 = Math.max(y0 + 1, oy + (int) ((long) (y + 1) * side / res));
            for (int x = 0; x < res; x++) {
                if (!in[y][x]) continue;
                int x0 = ox + (int) ((long) x * side / res);
                int x1 = Math.max(x0 + 1, ox + (int) ((long) (x + 1) * side / res));
                long a = 0, r = 0, gg = 0, b = 0; int cnt = 0;
                for (int yy = y0; yy < y1 && yy < sh; yy++) {
                    for (int xx = x0; xx < x1 && xx < sw; xx++) {
                        int p = src.getRGB(xx, yy), al = p >>> 24;
                        a += al; r += ((p >> 16) & 255) * al; gg += ((p >> 8) & 255) * al; b += (p & 255) * al; cnt++;
                    }
                }
                int argb = bg;
                if (cnt > 0 && a / cnt >= 100 && a > 0) {
                    argb = (255 << 24) | (post((int) (r / a)) << 16) | (post((int) (gg / a)) << 8) | post((int) (b / a));
                } else {
                    argb = (255 << 24) | (bg & 0xffffff);
                }
                out.setRGB(x, y, argb);
            }
        }
        for (int y = 0; y < res; y++) {
            for (int x = 0; x < res; x++) {
                if (!in[y][x]) continue;
                boolean border = x == 0 || y == 0 || x == res - 1 || y == res - 1
                    || !in[y][x - 1] || !in[y][x + 1] || !in[y - 1][x] || !in[y + 1][x];
                if (border) out.setRGB(x, y, (255 << 24) | (edge & 0xffffff));
            }
        }
        return out;
    }

    BufferedImage pixelFace(String key, String mood, int size) {
        int res = size >= 32 ? size / 2 : size;
        String ck = key + "|" + mood + "|" + res;
        if (pixCache.containsKey(ck)) return pixCache.get(ck);
        BufferedImage src = faceImage(key, mood), out = null;
        if (src != null) out = makePixel(src, res);
        pixCache.put(ck, out);
        return out;
    }

    void drawFace(Graphics2D g, String key, String mood, int x, int y, int size) {
        BufferedImage pf = pixelFace(key, mood, size);
        if (pf != null) {
            g.drawImage(pf, x, y, size, size, null);
            if (size >= 48 && loadImg(key + "_" + mood) == null) drawEmote(g, mood, x + size - 8, y - 1);
        } else {
            placeholder(g, key, mood, x, y, size);
        }
    }

    void drawEmote(Graphics2D g, String mood, int x, int y) {
        String t; Color c;
        switch (mood) {
            case "galit": t = "#!"; c = RED; break;
            case "inis": t = ".."; c = GRAY; break;
            case "masaya": t = "~"; c = ORANGE; break;
            case "malungkot": t = "T_T"; c = BLUE; break;
            case "gulat": t = "!?"; c = ORANGE; break;
            default: return;
        }
        int w = t.length() * 6 + 3;
        panel(g, x - w / 2, y - 11, w, 11, WH, K);
        text(g, t, x - w / 2 + 2, y - 9, 1, c);
    }

    void pr(Graphics2D g, int x, int y, int u, int gx, int gy, int gw, int gh, Color c) {
        g.setColor(c);
        g.fillRect(x + gx * u, y + gy * u, gw * u, gh * u);
    }

    void placeholder(Graphics2D g, String key, String mood, int x, int y, int size) {
        int u = Math.max(1, size / 16);
        Color skin = SKIN, hair = new Color(0x2a1f1f);
        boolean girl = false;
        switch (key) {
            case "khate": skin = new Color(0xf7d3b0); hair = new Color(0x1a1420); girl = true; break;
            case "joem": skin = new Color(0xd9a066); hair = K; break;
            case "kyle": skin = new Color(0xe0a878); hair = new Color(0x3a2418); break;
            case "jose": skin = new Color(0xc98d5a); hair = K; break;
            case "cess": skin = new Color(0xf9dcc0); hair = new Color(0x7a4a2a); girl = true; break;
            case "kim": skin = new Color(0xe8b98a); hair = new Color(0x3a2a2f); girl = true; break;
            case "reina": skin = new Color(0xe8b98a); hair = new Color(0x9a9aaa); girl = true; break;
            case "player": { Art.Look pl = Art.LOOKS.get("player"); skin = pl.skin; hair = pl.hair; girl = pl.style == 1 || pl.style == 2 || pl.style == 5 || pl.dress; break; }
            default: break;
        }
        if (mood.equals("galit")) skin = lerpC(skin, new Color(0xff5555), 0.35);
        // likod ng buhok / palamuti
        if (key.equals("khate")) { pr(g, x, y, u, 13, 2, 2, 5, hair); pr(g, x, y, u, 13, 2, 2, 1, PINKC); }
        if (key.equals("cess")) { pr(g, x, y, u, 0, 5, 2, 5, hair); pr(g, x, y, u, 14, 5, 2, 5, hair); }
        if (key.equals("kim") || key.equals("reina")) pr(g, x, y, u, 6, 0, 4, 2, hair);
        // mukha
        pr(g, x, y, u, 1, 2, 14, 12, K);
        pr(g, x, y, u, 2, 1, 12, 14, K);
        pr(g, x, y, u, 2, 3, 12, 10, skin);
        pr(g, x, y, u, 3, 2, 10, 12, skin);
        // buhok
        pr(g, x, y, u, 3, 2, 10, 1, hair);
        pr(g, x, y, u, 2, 3, 12, 3, hair);
        if (girl) { pr(g, x, y, u, 2, 6, 2, 6, hair); pr(g, x, y, u, 12, 6, 2, 6, hair); }
        else { pr(g, x, y, u, 2, 6, 1, 2, hair); pr(g, x, y, u, 13, 6, 1, 2, hair); }
        // kilay
        switch (mood) {
            case "galit": pr(g, x, y, u, 4, 6, 2, 1, K); pr(g, x, y, u, 6, 7, 1, 1, K); pr(g, x, y, u, 10, 6, 2, 1, K); pr(g, x, y, u, 9, 7, 1, 1, K); break;
            case "malungkot": pr(g, x, y, u, 4, 7, 1, 1, K); pr(g, x, y, u, 5, 6, 2, 1, K); pr(g, x, y, u, 11, 7, 1, 1, K); pr(g, x, y, u, 9, 6, 2, 1, K); break;
            case "inis": pr(g, x, y, u, 4, 7, 3, 1, K); pr(g, x, y, u, 9, 7, 3, 1, K); break;
            default: break;
        }
        // mata
        switch (mood) {
            case "masaya":
                pr(g, x, y, u, 5, 8, 1, 1, K); pr(g, x, y, u, 4, 9, 1, 1, K); pr(g, x, y, u, 6, 9, 1, 1, K);
                pr(g, x, y, u, 10, 8, 1, 1, K); pr(g, x, y, u, 9, 9, 1, 1, K); pr(g, x, y, u, 11, 9, 1, 1, K);
                break;
            case "tulog": case "inis":
                pr(g, x, y, u, 4, 9, 3, 1, K); pr(g, x, y, u, 9, 9, 3, 1, K);
                break;
            case "gulat":
                pr(g, x, y, u, 4, 7, 3, 3, WH); pr(g, x, y, u, 5, 8, 1, 1, K);
                pr(g, x, y, u, 9, 7, 3, 3, WH); pr(g, x, y, u, 10, 8, 1, 1, K);
                break;
            default:
                pr(g, x, y, u, 5, 8, 1, 2, K); pr(g, x, y, u, 10, 8, 1, 2, K);
                break;
        }
        // bibig
        switch (mood) {
            case "masaya": pr(g, x, y, u, 5, 11, 1, 1, K); pr(g, x, y, u, 10, 11, 1, 1, K); pr(g, x, y, u, 6, 12, 4, 1, K); break;
            case "galit": case "malungkot":
                pr(g, x, y, u, 6, 11, 4, 1, K); pr(g, x, y, u, 5, 12, 1, 1, K); pr(g, x, y, u, 10, 12, 1, 1, K); break;
            case "gulat": pr(g, x, y, u, 7, 11, 2, 2, K); break;
            case "tulog": pr(g, x, y, u, 7, 12, 2, 1, K); break;
            default: pr(g, x, y, u, 6, 12, 4, 1, K); break;
        }
        if (mood.equals("masaya")) { pr(g, x, y, u, 3, 10, 2, 1, PINKC); pr(g, x, y, u, 11, 10, 2, 1, PINKC); }
        if (mood.equals("malungkot")) pr(g, x, y, u, 5, 10, 1, 2, SKYB);
    }


    // =====================================================================
    //  RENDER
    // =====================================================================
    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        render(cg);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int w = getWidth(), h = getHeight();
        viewS = Math.min(w / (double) IW, h / (double) IH);
        int dw = (int) (IW * viewS), dh = (int) (IH * viewS);
        viewX = (w - dw) / 2; viewY = (h - dh) / 2;
        g.drawImage(canvas, viewX, viewY, dw, dh, null);
    }

    String npcMoodLast = "normal";

    void render(Graphics2D g) {
        AffineTransform base = g.getTransform();
        int ox = 0, oy = 0;
        if (shake > 0) { int a = shake > 16 ? 4 : 2; ox = rnd.nextInt(a * 2 + 1) - a; oy = rnd.nextInt(a * 2 + 1) - a; }
        g.translate(ox, oy);
        boolean cinema = !sceneNpc.isEmpty() && (state == State.TALK || state == State.MENU);
        if (online != null) online.draw(g);
        else if (cine != null) cine.draw(g);
        else switch (state) {
            case INTRO: drawIntro(g); break;
            case NAME: drawIntro(g); drawNamePanel(g); break;
            case LOGIN: login().draw(g); break;
            case WORLD: case TALK: case MENU: case WORK:
                if (inCh2()) { ch2.draw(g); break; }
                if (state == State.WORK) { drawWorkScene(g); break; }
                if (talkOverGame) drawGameScene(g); else if (cinema) drawCinema(g); else drawWorldFull(g);
                break;
            case GAME: drawGameScene(g); break;
            case BUY: drawBuy(g); break;
            case ATTACK: drawAttack(g); break;
            case ENDING: drawEnding(g); break;
            default: break;
        }
        g.setTransform(base);
        if (cine == null && !inCh2() && (state == State.WORLD || state == State.TALK || state == State.MENU)) drawHud(g, !talkOverGame && !cinema);
        if (cine == null && state == State.GAME) drawHud(g, false);
        if (cine == null && state == State.TALK) drawTalk(g);
        if (cine == null && state == State.MENU) drawMenu(g, cinema);
        if (cine == null) drawBanner(g);
        if (flash > 0) { g.setColor(new Color(255, 255, 255, Math.min(255, flash * 26))); g.fillRect(0, 0, IW, IH); }
        drawTransition(g);
        if (Settings.light < 10) { g.setColor(new Color(0, 0, 10, Settings.darkAlpha())); g.fillRect(0, 0, IW, IH); }
    }

    // ---------------------------------------------------------------- banner + hud
    void drawBanner(Graphics2D g) {
        if (bannerT <= 0) return;
        int age = 190 - bannerT;
        double slide = age < 14 ? easeOut(age / 14.0) : (bannerT < 14 ? bannerT / 14.0 : 1);
        int w = textW(bannerText, 1) + 30;
        int x = (IW - w) / 2, y = (int) lerp(-26, 46, slide);
        Px.frame(g, x, y, w, 20, new Color(0x3a1a40), YELLOW);
        textC(g, bannerText, IW / 2, y + 7, 1, WH);
    }

    void drawHud(Graphics2D g, boolean full) {
        panel(g, 6, 6, 152, 34, K, WH);
        panel(g, 7, 7, 150, 32, NAVY, K);
        text(g, formatTime((int) minutes), 14, 11, 2, minutes >= DAY_END - 30 ? new Color(0xff6b6b) : WH);
        double p = clamp((minutes - DAY_START) / (double) (DAY_END - DAY_START), 0, 1);
        rect(g, 14, 30, 136, 3, DGRAY); rect(g, 14, 30, (int) (136 * p), 3, YELLOW); rect(g, 14 + (int) (132 * p), 28, 4, 7, ORANGE);
        panel(g, 6, 42, 152, 11, K, WH); rect(g, 9, 45, 146, 5, DGRAY); rect(g, 9, 45, (int) (146 * stamina / 100.0), 5, stamina < 25 ? new Color(0xff6b6b) : LIME);
        panel(g, IW - 204, 6, 198, 42, K, WH);
        panel(g, IW - 203, 7, 196, 40, NAVY, K);
        text(g, "LV " + (level > 3 ? "CLEAR!" : level + "/3") + "  PUNTOS: " + score + "  PALO: " + palo, IW - 196, 10, 1, palo > 0 ? new Color(0xff9a8a) : YELLOW);
        text(g, "[M] MUSIKA: " + (audio.muted ? "OFF" : "ON") + "  [V] BOSES: " + (voice.enabled ? "ON" : "OFF"), IW - 196, 21, 1, (audio.muted && !voice.enabled) ? GRAY : LIME);
        text(g, "[N] MAPA   [SHIFT] TAKBO", IW - 196, 32, 1, LGRAY);
        if (locT > 0 && full) {
            double a = clamp(Math.min(locT / 20.0, (150 - locT) / 20.0 + 0.2), 0, 1);
            String s = locName;
            int w = textW(s, 2) + 28;
            panel(g, (IW - w) / 2, 52, w, 24, ac(K, a * 0.8), ac(YELLOW, a));
            Px.text(g, s, (IW - textW(s, 2)) / 2, 58, 2, ac(WH, a));
        }
        drawScorePopup(g);
        if (full) { drawTaskBar(g); drawMiniMap(g); drawJungleHud(g); if (bigMap) drawBigMap(g); }
    }

    void drawTaskBar(Graphics2D g) {
        int y0 = IH - 38;
        panel(g, 4, y0, IW - 8, 34, K, WH);
        panel(g, 5, y0 + 1, IW - 10, 32, DGRAY, K);
        for (int i = 0; i < friends.length; i++) {
            Friend f = friends[i];
            int x = 10 + i * 67;
            drawFace(g, f.key, beaten[i] ? "masaya" : friendMood(f), x, y0 + 8, 20);
            text(g, f.name.toUpperCase(), x + 24, y0 + 8, 1, WH);
            String st; Color sc;
            if (beaten[i]) { st = "` NATALO"; sc = LIME; }
            else if (!friendOpen(f)) { st = "LOCKED"; sc = GRAY; }
            else if (f.anger >= 3) { st = "& GALIT"; sc = new Color(0xff6b6b); }
            else { st = f.place; sc = YELLOW; }
            text(g, st, x + 24, y0 + 19, 1, sc);
        }
        rect(g, 346, y0 + 4, 1, 26, GRAY);
        String l1, l2; Color c1 = YELLOW, c2 = WH;
        if (callPending && task == null) { l1 = "TUMAWAG SI NANAY KIM!"; l2 = "PUMUNTA SA BAHAY NI NANAY KIM"; c1 = ((frame / 12) % 2 == 0) ? new Color(0xff6b6b) : YELLOW; }
        else if (task != null) { l1 = "UTOS: " + taskTitle(); l2 = taskStepText(); }
        else if (level == 1) { l1 = "LEVEL 1: UTOS NI NANAY KIM"; l2 = "KAUSAPIN SI NANAY KIM SA BAHAY"; c1 = LIME; }
        else if (level == 2) { l1 = "LEVEL 2: ANG COURT"; l2 = "TALUNIN SI JOEM SA LARO"; c1 = LIME; }
        else if (level == 3) { l1 = "LEVEL 3: PISO NET"; l2 = "TALUNIN SI KHATE SA BOXING"; c1 = LIME; }
        else if (jungleReady && !jungleDone) { l1 = "PUMUNTA SA GUBAT!"; l2 = "TAGUAN-TAYA! (HILAGANG-SILANGAN)"; c1 = ((frame / 14) % 2 == 0) ? LIME : YELLOW; }
        else { l1 = "WALANG UTOS NGAYON"; l2 = "YAYAIN: " + inviteCount() + "/5  NATALO: " + beatenCount() + "/5"; c1 = LIME; }
        text(g, l1, 354, y0 + 7, 1, c1);
        text(g, l2, 354, y0 + 18, 1, c2);
        if (task != null || callPending) {
            int left = task != null ? minsLeft() : callDeadline - (int) minutes;
            int total = task != null ? Math.max(16, 32 - 3 * tasksDone) : 15;
            double fr = clamp(left / (double) total, 0, 1);
            Color bc = fr > 0.5 ? GREEN : (fr > 0.25 ? ORANGE : (((frame / 8) % 2 == 0) ? RED : new Color(0xff9a8a)));
            rect(g, 354, y0 + 27, 150, 3, K); rect(g, 354, y0 + 27, (int) (150 * fr), 3, bc);
            text(g, Math.max(0, left) + " MIN", 510, y0 + 25, 1, bc);
        }
    }

    // ---------------------------------------------------------------- talk + menu
    void drawTalk(Graphics2D g) {
        if (lines.isEmpty() || lineIdx >= lines.size()) return;
        Dlg l = lines.get(lineIdx);
        double slide = easeOut(talkT / 8.0);
        int by = IH - 98 + (int) ((1 - slide) * 110);
        Px.frame(g, 14, by, IW - 28, 86, new Color(0x151a38), YELLOW);
        boolean narr = l.who.isEmpty();
        if (!narr) {
            String nm = nameOf(l.who).toUpperCase();
            int nw = textW(nm, 1) + 18;
            panel(g, 26, by - 8, nw, 16, YELLOW, K);
            text(g, nm, 35, by - 4, 1, K);
            npcMoodLast = l.who.equals(sceneNpc) ? l.mood : npcMoodLast;
        }
        List<String> wr = wrapChars(l.text, 90);
        int remaining = chars, y = by + 16;
        for (String s : wr) {
            if (remaining <= 0) break;
            String part = s.substring(0, Math.min(s.length(), remaining));
            text(g, part, 31, y + 1, 1, K);
            text(g, part, 30, y, 1, narr ? new Color(0xcdeeff) : WH);
            remaining -= s.length() + 1;
            y += 12;
        }
        if (chars >= l.text.length() && (frame / 20) % 2 == 0) {
            int px = IW - 40, py = by + 70;
            rect(g, px, py, 10, 1, YELLOW); rect(g, px + 1, py + 1, 8, 1, YELLOW); rect(g, px + 2, py + 2, 6, 1, YELLOW); rect(g, px + 3, py + 3, 4, 1, YELLOW); rect(g, px + 4, py + 4, 2, 1, YELLOW);
        }
    }

    void drawMenu(Graphics2D g, boolean cinema) {
        if (!cinema) rect(g, 0, 0, IW, IH, new Color(0, 0, 0, 120));
        int n = menuOpts.size(), pw = cinema ? 280 : 380, rowH = 22;
        int ph = 40 + n * rowH + 40;
        int px = cinema ? IW - pw - 18 : (IW - pw) / 2, py = (cinema ? 40 : (IH - ph) / 2 - 6) + (int) ((1 - easeOut(menuT / 10.0)) * 30);
        Px.frame(g, px, py, pw, ph, new Color(0x151a38), YELLOW);
        List<String> tl = wrapChars(menuTitle, pw / 6 - 4);
        int ty = py + 10;
        for (String s : tl) { textC(g, s, px + pw / 2, ty, 1, YELLOW); ty += 10; }
        menuRects.clear();
        for (int i = 0; i < n; i++) {
            Rectangle r = new Rectangle(px + 12, py + 26 + i * rowH, pw - 24, rowH - 4);
            menuRects.add(new Rectangle(r.x, r.y, r.width, r.height));
            boolean sel = (i == menuSel);
            if (sel) {
                panel(g, r.x, r.y, r.width, r.height, YELLOW, K);
                int bx = r.x + 4 + (int) (Math.sin(frame * 0.2) * 1.5);
                rect(g, bx, r.y + 5, 1, 9, K); rect(g, bx + 1, r.y + 6, 1, 7, K); rect(g, bx + 2, r.y + 7, 1, 5, K); rect(g, bx + 3, r.y + 8, 1, 3, K);
            } else panel(g, r.x, r.y, r.width, r.height, DGRAY, GRAY);
            String s = (i + 1) + ". " + menuOpts.get(i).toUpperCase();
            text(g, s, r.x + 14, r.y + 6, 1, sel ? K : WH);
            if (sel) text(g, s, r.x + 15, r.y + 6, 1, K);
        }
        if (menuHints != null && menuSel < menuHints.length && menuHints[menuSel] != null) {
            int y = py + 26 + n * rowH + 2;
            for (String s : wrapChars(menuHints[menuSel], pw / 6 - 4)) { text(g, s, px + 12, y, 1, new Color(0xcdeeff)); y += 9; }
        }
    }

    void drawNamePanel(Graphics2D g) {
        rect(g, 0, 0, IW, IH, new Color(0, 0, 0, 150));
        int pw = 330, ph = 108, px = (IW - pw) / 2, py = (IH - ph) / 2;
        Px.frame(g, px, py, pw, ph, new Color(0x151a38), YELLOW);
        textC(g, "ANO ANG PANGALAN MO?", IW / 2, py + 14, 2, YELLOW);
        box(g, px + 34, py + 46, pw - 68, 24, K, WH);
        String shown = nameBuf.toUpperCase();
        text(g, shown, px + 42, py + 51, 2, WH);
        if ((frame / 20) % 2 == 0) rect(g, px + 42 + textW(shown, 2) + 4, py + 51, 8, 14, YELLOW);
        textC(g, "I-TYPE ANG PANGALAN, TAPOS ENTER", IW / 2, py + 84, 1, new Color(0xcdeeff));
    }

    void drawWorkOverlay(Graphics2D g) {
        int pw = 260, px = (IW - pw) / 2, py = 70;
        Px.frame(g, px, py, pw, 50, new Color(0x151a38), YELLOW);
        textC(g, workLabel, IW / 2, py + 8, 1, YELLOW);
        box(g, px + 16, py + 22, pw - 32, 12, K, WH);
        double f = clamp(workProg / workNeed, 0, 1);
        rect(g, px + 18, py + 24, (int) ((pw - 36) * f), 8, f > 0.8 ? LIME : GREEN);
        textC(g, "PINDUTIN NANG PINDUTIN ANG E / SPACE!", IW / 2, py + 38, 1, (frame / 10) % 2 == 0 ? WH : LGRAY);
    }


    // =====================================================================
    //  ACTORS
    // =====================================================================
    BufferedImage headFor(String key, String mood) { return pixelFace(key, mood, 16); }

    void drawActor(Graphics2D g, Actor a, boolean label) {
        int wf = a.moving ? ((int) a.walk) % 4 : 0;
        int bob = a.moving ? ((wf == 1 || wf == 3) ? -1 : 0) : (((frame + (int) a.x) / 30) % 2 == 0 ? 0 : -1);
        String mood = (a == atkKim) ? "galit" : moodOf(a);
        int x = (int) Math.round(a.x), y = (int) Math.round(a.y);
        Art.person(g, Art.look(a.key), x, y, a.dir, wf, bob, mood, headFor(a.key, mood), frame, true);
        if (label) {
            String nm = a.name.toUpperCase();
            int tx = x - textW(nm, 1) / 2, ty = y - 66 + bob;
            for (int ox = -1; ox <= 1; ox++) for (int oy = -1; oy <= 1; oy++) if (ox != 0 || oy != 0) text(g, nm, tx + ox, ty + oy, 1, K);
            text(g, nm, tx, ty, 1, a == me ? YELLOW : WH);
        }
        if (a instanceof Friend && ((Friend) a).anger >= 3) drawEmote(g, "galit", x + 12, y - 62);
    }

    // =====================================================================
    //  WORLD
    // =====================================================================
    void drawWorldFull(Graphics2D g) {
        int cx = (int) Math.round(camX), cy = (int) Math.round(camY);
        g.setColor(K); g.fillRect(0, 0, IW, IH);
        AffineTransform base = g.getTransform();
        g.translate(-cx, -cy);
        g.drawImage(map.bg, 0, 0, null);
        drawMapAnim(g, cx, cy);
        drawAmbient(g, cx, cy);
        drawCourtLock(g);
        List<Item> items = new ArrayList<>();
        for (Maps.Prop p : map.props) {
            if (p.x < cx - 140 || p.x > cx + IW + 140 || p.y < cy - 40 || p.y > cy + IH + 150) continue;
            final Maps.Prop pp = p;
            items.add(new Item(p.y + (p.kind == Maps.T_GULL ? 400 : 0), () -> Maps.drawProp(g, pp, frame)));
        }
        for (Friend f : friends) if (f.mapId.equals(map.id) && !(jungleActive && jgHidden[friendIdx(f)])) { final Friend ff = f; items.add(new Item(f.y, () -> drawActor(g, ff, true))); }
        for (final Npc n : npcs) if (n.mapId.equals(map.id)) items.add(new Item(n.y, () -> drawNpc(g, n)));
        for (int di = 0; di < dogs.size(); di++) { final Actor dd = dogs.get(di); final int dii = di; if (dogChase && dd.mapId.equals(map.id)) items.add(new Item(dd.y, () -> drawDog(g, dd, dii))); }
        if (carabao != null && carabao.mapId.equals(map.id)) items.add(new Item(carabao.y, () -> Art.carabao(g, (int) carabao.x, (int) carabao.y, frame, carabao.dir, carabao.moving, carabaoQuest == 2)));
        if (map.id.equals("house")) items.add(new Item(kim.y, () -> drawActor(g, kim, true)));
        if (atkKim != null) items.add(new Item(atkKim.y, () -> drawActor(g, atkKim, false)));
        items.add(new Item(me.y, () -> drawActor(g, me, true)));
        items.sort((u, v) -> Double.compare(u.y, v.y));
        for (Item it : items) it.r.run();
        drawLockSigns(g);
        drawParts(g);
        // palatandaan ng layunin
        if (state == State.WORLD || state == State.TALK) {
            int[] mk = markerPos();
            if (mk != null && !talkOverGame) {
                int b = (int) (Math.sin(frame * 0.15) * 3);
                for (int i = 0; i < 6; i++) rect(g, mk[0] - 5 + i, mk[1] + b + i, 11 - i * 2, 1, YELLOW);
                rect(g, mk[0] - 2, mk[1] + b - 6, 5, 6, YELLOW);
                rect(g, mk[0] - 3, mk[1] + b - 7, 7, 1, K);
            }
        }
        if (approacher != null && approachEmote > 0) drawEmote(g, "gulat", (int) approacher.x + 10, (int) approacher.y - 62);
        if (state == State.WORLD && !locked()) {
            String pt = null; int px = 0, py = 0;
            if (nearKind == 1 && nearFriend != null) { pt = "[E] KAUSAPIN SI " + nearFriend.name.toUpperCase(); px = (int) nearFriend.x; py = (int) nearFriend.y - 82; }
            else if (nearKind == 2) { pt = "[E] KAUSAPIN SI NANAY KIM"; px = (int) kim.x; py = (int) kim.y - 82; }
            else if (nearKind == 3) { pt = spotPrompt(nearSpot); int[] s = map.spot.get(nearSpot); px = s[0]; py = s[1] - 40; }
            else if (nearKind == 4 && nearNpc != null) { pt = "[E] KAUSAPIN SI " + nearNpc.name.toUpperCase(); px = (int) nearNpc.x; py = (int) nearNpc.y - 84; }
            else if (nearKind == 5) { pt = "[E] HANAPIN DITO!"; int[] s = map.spot.get(nearSpot); px = s[0]; py = s[1] - 40; }
            else if (nearKind == 6 && carabao != null) { pt = "[E] TALIAN ANG KALABAW"; px = (int) carabao.x; py = (int) carabao.y - 60; }
            if (pt != null) {
                int w = textW(pt, 1) + 14;
                int bx = px - w / 2, by = py + (int) (Math.sin(frame * 0.15) * 2);
                panel(g, bx, by, w, 15, WH, K);
                text(g, pt, bx + 7, by + 4, 1, K);
            }
        }
        g.setTransform(base);
        drawLighting(g);
    }

    void drawMapAnim(Graphics2D g, int cx, int cy) {
        switch (map.id) {
            case "village": {
                for (int i = 0; i < 60; i++) {   // kislap sa sapa
                    int sx = (hash(i, 3) % 2800 + frame / 3) % 2800, sy = 1640 + hash(i, 5) % 56;
                    if ((frame / 10 + i) % 6 == 0) { rect(g, sx, sy, 3, 1, WH); rect(g, sx + 1, sy - 1, 1, 3, WH); }
                }
                double fl = 0.7 + 0.3 * Math.sin(frame * 0.2) + (frame % 97 < 3 ? -0.5 : 0);   // neon
                Maps.glowDisc(g, 1100, 132, 90, new Color(0xff5fc8), (int) (50 * clamp(fl, 0.2, 1)));
                for (int i = 0; i < 14; i++) {  // alikabok at insekto sa liwanag
                    double px = 300 + hash(i, 8) % 900 + Math.sin(frame * 0.01 + i) * 40, py = 160 + hash(i, 9) % 500 + Math.cos(frame * 0.013 + i * 2) * 30;
                    if ((frame / 8 + i) % 3 != 0) rect(g, (int) px, (int) py, 1, 1, new Color(255, 250, 200, 140));
                }
                break;
            }
            case "beach": {
                for (int x = (cx / 4) * 4 - 8; x < cx + IW + 8; x += 4) {
                    double s = Maps.shore(x);
                    double w1 = 12 * Math.sin(frame * 0.03 + x * 0.012) + 5 * Math.sin(frame * 0.05 + x * 0.031);
                    double w2 = 16 * Math.sin(frame * 0.027 + x * 0.011 + 2);
                    rect(g, x, (int) (s + 10 + w1), 4, 2, new Color(255, 255, 255, 215));
                    rect(g, x, (int) (s + 13 + w1), 4, 1, new Color(255, 255, 255, 120));
                    rect(g, x, (int) (s + 46 + w2), 4, 1, new Color(255, 255, 255, 110));
                    rect(g, x, (int) (s - 3 + w1 * 0.5), 4, 6, new Color(80, 60, 30, 36));
                }
                for (int i = 0; i < 70; i++) {
                    int sx = (hash(i, 31) % 1300 + frame / 5) % 1300, sy = 590 + hash(i, 33) % 180;
                    if ((frame / 9 + i) % 5 == 0) { rect(g, sx, sy, 3, 1, WH); rect(g, sx + 1, sy - 1, 1, 3, WH); }
                }
                break;
            }
            case "house": {
                g.setColor(new Color(255, 240, 180, 26 + (int) (Math.sin(frame * 0.03) * 8)));
                g.fillPolygon(new int[]{420, 530, 590, 440}, new int[]{90, 90, 340, 340}, 4);
                for (int i = 0; i < 18; i++) {
                    double px = 440 + hash(i, 2) % 140 + Math.sin(frame * 0.012 + i) * 10, py = 100 + (hash(i, 4) % 230 + frame * 0.2 * (1 + i % 3 * 0.3)) % 230;
                    rect(g, (int) px, (int) py, 1, 1, new Color(255, 250, 200, 170));
                }
                int fan = (frame / 3) % 4;   // bentilador
                rect(g, 600, 100, 28, 2, DGRAY); rect(g, 612 - fan * 3, 94, 6 + fan * 6, 3, LGRAY); rect(g, 612, 96, 2, 14, GRAY);
                break;
            }
            case "pisonet": {
                Color[] sc = {new Color(0x41a6f6), new Color(0x73eff7), new Color(0xa7f070), new Color(0xff77a8), new Color(0xffcd75)};
                for (int row = 0; row < 2; row++) for (int i = 0; i < 4; i++) {
                    int x = (row == 0 ? 36 : 372) + i * 56, y = 76;
                    int st = (frame / 24 + i * 3 + row * 5) % 5;
                    rect(g, x + 8, y + 3, 34, 24, sc[st]);
                    for (int k = 0; k < 4; k++) rect(g, x + 10, y + 5 + k * 6, 8 + (hash(i + k, frame / 24 + row) % 20), 3, new Color(255, 255, 255, 120));
                    Maps.glowDisc(g, x + 25, y + 16, 30, sc[st], 38);
                }
                double fl = 0.75 + 0.25 * Math.sin(frame * 0.15) + (frame % 83 < 3 ? -0.5 : 0);
                Maps.glowDisc(g, 320, 30, 90, new Color(0xff5fc8), (int) (60 * clamp(fl, 0.1, 1)));
                break;
            }
            case "sapa": {
                for (int i = 0; i < 90; i++) { int sx = (hash(i, 3) % 1800 + frame / 4) % 1800; int sy = (int) Maps2.creekY(sx) + hash(i, 5) % 100 - 50; if ((frame / 9 + i) % 5 == 0) { rect(g, sx, sy, 3, 1, WH); rect(g, sx + 1, sy - 1, 1, 3, WH); } }
                rect(g, 736, 374 + (int) (Math.sin(frame * 0.05) * 2), 3, 3, new Color(0xd24a3a));
                break;
            }
            case "bukid": {
                for (int i = 0; i < 70; i++) { int sx = hash(i, 13) % 1600 + 500, sy = 140 + hash(i, 17) % 1000; if ((frame / 7 + i) % 6 == 0) rect(g, sx, sy, 3, 1, new Color(255, 255, 255, 120)); }
                break;
            }
            case "jungle": {
                g.setColor(new Color(255, 250, 190, 18 + (int) (Math.sin(frame * 0.02) * 6)));
                for (int i = 0; i < 6; i++) { int rx = cx + (int) (i * 140 - 30 + Math.sin(frame * 0.008 + i) * 20); g.fillPolygon(new int[]{rx, rx + 30, rx + 130, rx + 100}, new int[]{cy, cy, cy + IH, cy + IH}, 4); }
                for (int i = 0; i < 26; i++) { double fx = 200 + hash(i, 21) % 1600 + Math.sin(frame * 0.012 + i) * 30, fy = 160 + hash(i, 22) % 1000 + Math.cos(frame * 0.015 + i * 2) * 24; if ((frame / 12 + i) % 4 != 0) Maps.glowDisc(g, (int) fx, (int) fy, 10, new Color(0xe8ff70), 90); }
                break;
            }
            default: break;
        }
    }

    void drawLighting(Graphics2D g) {
        double p = clamp((minutes - DAY_START) / (double) (DAY_END - DAY_START), 0, 1);
        if (map.indoor) {
            if (map.id.equals("pisonet")) { g.setColor(new Color(20, 10, 60, 70)); g.fillRect(0, 0, IW, IH); }
            else { g.setColor(new Color(255, 190, 110, 26)); g.fillRect(0, 0, IW, IH); }
        } else {
            g.setColor(new Color(255, 168, 90, (int) (50 * Math.max(0, 1 - 2 * p)))); g.fillRect(0, 0, IW, IH);
            g.setColor(new Color(255, 120, 50, (int) (74 * Math.pow(Math.max(0, 2 * p - 1), 1.4)))); g.fillRect(0, 0, IW, IH);
            if (map.id.equals("jungle")) { g.setColor(new Color(10, 50, 30, 58)); g.fillRect(0, 0, IW, IH); }
            g.setColor(new Color(255, 245, 190, (int) (14 + 8 * Math.sin(frame * 0.02))));
            for (int i = 0; i < 5; i++) {   // sinag ng araw
                int rx = (int) (i * 150 - 40 + Math.sin(frame * 0.01 + i) * 14);
                g.fillPolygon(new int[]{rx, rx + 34, rx + 150, rx + 116}, new int[]{0, 0, IH, IH}, 4);
            }
        }
        for (int i = 0; i < 4; i++) {   // vignette
            g.setColor(new Color(0, 0, 0, 50 - i * 11));
            int t = 5;
            g.fillRect(i * t, i * t, IW - 2 * i * t, t); g.fillRect(i * t, IH - (i + 1) * t, IW - 2 * i * t, t);
            g.fillRect(i * t, i * t + t, t, IH - 2 * i * t - 2 * t); g.fillRect(IW - (i + 1) * t, i * t + t, t, IH - 2 * i * t - 2 * t);
        }
    }

    // =====================================================================
    //  INTRO  (natutulog sa ilalim ng puno)
    // =====================================================================
    BufferedImage introGround;

    void pixelCloud(Graphics2D g, int x, int y, Color c, int s) {
        Color sh = Px.dk(c, 0.18);
        rect(g, x + 8 * s, y, 22 * s, 4 * s, c); rect(g, x + 2 * s, y + 4 * s, 40 * s, 4 * s, c); rect(g, x, y + 8 * s, 46 * s, 4 * s, c);
        rect(g, x + 14 * s, y - 4 * s, 14 * s, 4 * s, c);
        rect(g, x + 2 * s, y + 10 * s, 44 * s, 2 * s, sh); rect(g, x + 20 * s, y + 6 * s, 22 * s, 2 * s, sh);
    }

    void drawIntro(Graphics2D g) {
        double sunP = clamp(introT / 900.0, 0, 1), e = easeOut(sunP);
        int stage = (int) (sunP * 40);
        if (stage != introSkyStage) {
            introSkyStage = stage;
            Px.skyDither(introSky, lerpC(new Color(0x1d2b5e), new Color(0x3b9cf0), e), lerpC(new Color(0xff8a5c), new Color(0xcdeeff), e), 14, 0, 200);
        }
        g.drawImage(introSky, 0, 0, null);
        double starA = clamp(1 - sunP * 2.5, 0, 1);
        if (starA > 0.02) for (int i = 0; i < 40; i++) if (((frame / 20 + i) % 3) != 0) rect(g, hash(i, 1) % IW, hash(i, 2) % 110, 1, 1, ac(WH, starA));
        // araw at sinag
        int sunX = 500, sunY = (int) lerp(240, 100, e);
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI / 7 + frame * 0.004;
            g.setColor(new Color(255, 225, 140, 22));
            g.fillPolygon(new int[]{sunX, sunX + (int) (Math.cos(a - 0.08) * 220), sunX + (int) (Math.cos(a + 0.08) * 220)}, new int[]{sunY, sunY + (int) (Math.sin(a - 0.08) * 220), sunY + (int) (Math.sin(a + 0.08) * 220)}, 3);
        }
        Maps.glowDisc(g, sunX, sunY, 54, new Color(255, 205, 117), 90);
        g.setColor(K); g.fillOval(sunX - 22, sunY - 22, 44, 44);
        g.setColor(YELLOW); g.fillOval(sunX - 20, sunY - 20, 40, 40); g.setColor(new Color(0xfff2b0)); g.fillOval(sunX - 12, sunY - 15, 16, 13);
        Color cc = lerpC(new Color(0xffb39a), WH, e);
        pixelCloud(g, (int) ((frame * 0.1) % (IW + 160)) - 80, 40, cc, 2);
        pixelCloud(g, (int) ((frame * 0.06 + 330) % (IW + 160)) - 80, 92, lerpC(cc, Px.LGRAY, 0.25), 2);
        pixelCloud(g, (int) ((frame * 0.04 + 150) % (IW + 160)) - 80, 140, lerpC(cc, Px.LGRAY, 0.4), 1);
        // mga bundok
        g.setColor(lerpC(new Color(0x3a3c7a), new Color(0x5a9ab8), e));
        g.fillPolygon(new int[]{0, 80, 170, 270, 380, 470, 560, 640, 640, 0}, new int[]{214, 158, 184, 126, 178, 146, 176, 150, 214, 214}, 10);
        g.setColor(lerpC(new Color(0x2d2a5c), new Color(0x3a8a78), e));
        g.fillPolygon(new int[]{0, 120, 240, 350, 450, 560, 640, 640, 0}, new int[]{230, 192, 212, 184, 208, 190, 206, 230, 230}, 9);
        // nayon at usok
        rect(g, 70, 206, 30, 14, K); g.setColor(K); g.fillPolygon(new int[]{64, 85, 106}, new int[]{208, 190, 208}, 3); rect(g, 80, 210, 5, 6, YELLOW);
        for (int i = 0; i < 5; i++) { int sx = 96 + (int) (Math.sin(frame * 0.03 + i) * 3) + i * 2; rect(g, sx, 188 - i * 8, 4 - i / 3, 4, ac(WH, 0.55 - i * 0.09)); }
        // palayan
        for (int i = 0; i < 8; i++) {
            Color rc = (i % 2 == 0) ? lerpC(new Color(0x2d6a3a), new Color(0x7fcf4a), e) : lerpC(new Color(0x26593a), new Color(0x62b83c), e);
            rect(g, 0, 222 + i * 5, IW, 5, rc);
            for (int x = (i * 7) % 12; x < IW; x += 12) { int sw = ((frame / 25 + x / 12 + i) % 2); rect(g, x + sw, 222 + i * 5, 1, 3, lerpC(rc, WH, 0.22)); }
        }
        // kable ng kuryente, poste at ibon
        Props.pole(g, 40, 262); Props.pole(g, 600, 280);
        for (int w = 0; w < 3; w++) Props.wire(g, 28 + w * 12, 196 + w * 5, 588 + w * 12, 214 + w * 5, 22, new Color(0x1a1c2c));
        for (int i = 0; i < 4; i++) {
            double f = 0.28 + i * 0.12;
            int bx = (int) (28 + (588 - 28) * f), by = (int) (196 + (214 - 196) * f + Math.sin(f * Math.PI) * 22) - 4;
            int off = 600 + i * 180;
            if (introT > off) { double t = introT - off; bx += (int) (t * 1.6); by -= (int) (t * 0.8 + Math.sin(t * 0.2) * 3); }
            boolean flap = introT > off && (frame / 5) % 2 == 0;
            rect(g, bx, by + (flap ? -1 : 0), 6, 3, K); rect(g, bx + 5, by - 2, 3, 3, K); rect(g, bx - 4, by + 1, 4, 1, K); rect(g, bx + 8, by - 1, 2, 1, YELLOW);
            if (!flap) rect(g, bx + 1, by + 3, 1, 3, K);
        }
        // lupa
        if (introGround == null) { introGround = new BufferedImage(IW, 170, BufferedImage.TYPE_INT_ARGB); Graphics2D gg = introGround.createGraphics(); Maps.grassField(gg, 0, 0, IW, 170, 8); gg.dispose(); }
        g.drawImage(introGround, 0, 190, null);
        for (int x = 0; x < IW; x += 4) for (int k = 0; k < 6; k++) if (Px.BAYER[(k + (x >> 2)) & 3][(x >> 2) & 3] < 16 - k * 3) rect(g, x, 190 + k * 2, 4, 2, Maps.GR[1 + k % 3]);
        // malaking puno ng mangga at ang batang natutulog (zoom 2)
        AffineTransform old = g.getTransform();
        g.translate(430, 322); g.scale(2, 2);
        Props.tree(g, 0, 0, 0, frame, 3);
        g.setTransform(old);
        drawSleeper(g);
        // mga damo sa harap
        for (int i = 0; i < 46; i++) {
            int gx = (i * 29 + hash(i, 4) % 20) % IW, sw = (int) Math.round(Math.sin(frame * 0.04 + i) * 2), h = 12 + hash(i, 6) % 12;
            rect(g, gx + sw / 2, 346 - h, 2, h, Px.dk(Maps.GR[1], 0.15)); rect(g, gx + sw, 346 - h - 3, 2, 3, Maps.GR[3]);
        }
        drawParts(g);
        // gumaan na ang kulay habang sumisikat ang araw
        g.setColor(new Color(255, 170, 90, (int) (46 * (1 - e)))); g.fillRect(0, 0, IW, IH);
        if (state == State.INTRO) drawTitleUi(g);
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(0, 0, 0, 60 - i * 14));
            g.fillRect(i * 5, i * 5, IW - 2 * i * 5, 5); g.fillRect(i * 5, IH - (i + 1) * 5, IW - 2 * i * 5, 5);
            g.fillRect(i * 5, i * 5 + 5, 5, IH - 2 * i * 5 - 10); g.fillRect(IW - (i + 1) * 5, i * 5 + 5, 5, IH - 2 * i * 5 - 10);
        }
        if (introPhase == 1 && wakeT >= 50 && wakeT < 165) {   // tinig ni Kim mula sa bahay
            double s = wakeT < 64 ? easeOut((wakeT - 50) / 14.0) : (wakeT > 150 ? 1 - (wakeT - 150) / 15.0 : 1);
            int bx = (int) lerp(IW, IW - 252, clamp(s, 0, 1));
            Px.frame(g, bx, 190, 240, 54, new Color(0x151a38), YELLOW);
            drawFace(g, "kim", "normal", bx + 8, 202, 32);
            text(g, "NANAY KIM (MULA SA BAHAY):", bx + 48, 200, 1, YELLOW);
            text(g, playerName + "! PUMASOK KA NA", bx + 48, 214, 1, WH);
            text(g, "DITO SA BAHAY!", bx + 48, 226, 1, WH);
        }
    }

    void drawSleeper(Graphics2D g) {
        int br = ((frame / 45) % 2 == 0) ? 0 : 1;
        Art.Look L = Art.look("player");
        AffineTransform old = g.getTransform();
        if (introPhase == 0 || wakeT < 34) {
            int shk = (introPhase == 1) ? ((wakeT / 2) % 2 == 0 ? 1 : -1) : 0;
            g.translate(232 + shk, 322); g.scale(2, 2);
            Art.lying(g, L, 0, 0, br, "tulog", pixelFace("player", "tulog", 16), frame);
            g.setTransform(old);
            if (introPhase == 1) drawEmote(g, "gulat", 214, 296);
        } else if (wakeT < 62) {
            g.translate(262, 322); g.scale(2, 2);
            Art.sitting(g, L, 0, 0, "gulat", pixelFace("player", "gulat", 16), frame);
            g.setTransform(old);
            drawEmote(g, "gulat", 262, 262);
        } else {
            double hop = (wakeT < 84) ? Math.sin((wakeT - 62) / 22.0 * Math.PI) * 22 : 0;
            Art.zoom(g, L, 292, 322 - (int) hop, 0, 2, "masaya", pixelFace("player", "masaya", 64), frame, 0);
            if (wakeT >= 84 && wakeT < 120) {
                rect(g, 292 - 20, 322 - 70, 6, 28, L.skin); rect(g, 292 + 14, 322 - 70, 6, 28, L.skin);   // nakaunat na braso, nakadikit sa balikat
            }
        }
    }

    void drawTitleUi(Graphics2D g) {
        double slideOut = introPhase == 1 ? easeOut(wakeT / 40.0) : 0;
        if (introT > 60) {
            int ty = (int) (lerp(-70, 38, Px.bounceOut((introT - 60) / 60.0)) - slideOut * 150);
            String t = "BUHAY BATA";
            int x0 = (IW - (t.length() * 42 - 7)) / 2;
            for (int i = 0; i < t.length(); i++) {
                if (t.charAt(i) == ' ') continue;
                int yy = ty + (int) Math.round(Math.sin(frame * 0.08 + i * 0.6) * 3);
                String ch = t.substring(i, i + 1);
                int x = x0 + i * 42;
                text(g, ch, x + 5, yy + 6, 7, new Color(0, 0, 0, 110));
                for (int[] o : new int[][]{{-4, 0}, {4, 0}, {0, -4}, {0, 4}, {-4, -4}, {4, 4}, {-4, 4}, {4, -4}}) text(g, ch, x + o[0], yy + o[1], 7, K);
                text(g, ch, x, yy, 7, new Color(0xe8602c));
                Shape old = g.getClip();
                g.setClip(x - 1, yy - 1, 40, 30);
                text(g, ch, x, yy, 7, YELLOW);
                g.setClip(x - 1, yy - 1, 40, 12);
                text(g, ch, x, yy, 7, new Color(0xfff2b0));
                g.setClip(old);
                int glint = (frame / 2) % 140 - 20;
                if (glint > x - 6 && glint < x + 36) { g.setClip(x, yy, 36, 49); rect(g, glint, yy - 4, 6, 60, new Color(255, 255, 255, 90)); g.setClip(old); }
            }
            if (introT > 140) {
                double a = clamp((introT - 140) / 40.0, 0, 1) * (1 - slideOut);
                String sub = "SA BARANGAY MAY BITAW - ANG KUWENTO NG BATANG PILIPINO";
                text(g, sub, (IW - textW(sub, 1)) / 2 + 1, ty + 61, 1, ac(K, a));
                text(g, sub, (IW - textW(sub, 1)) / 2, ty + 60, 1, ac(WH, a));
            }
        }
        if (introT > 230 && introPhase == 0) {
            int by = START_BTN.y + (int) ((1 - Px.easeOutBack((introT - 230) / 30.0)) * 70);
            Color face = startHover ? LIME : GREEN;
            rect(g, START_BTN.x + 3, by + 3, 130, 30, K);
            panel(g, START_BTN.x, by, 130, 30, face, K);
            rect(g, START_BTN.x + 4, by + 3, 122, 2, lerpC(face, WH, 0.5));
            rect(g, START_BTN.x + 4, by + 25, 122, 2, lerpC(face, K, 0.4));
            textC(g, "START", IW / 2, by + 8, 2, WH);
            if ((frame / 18) % 2 == 0) {
                int ax = START_BTN.x - 16 + (int) (Math.sin(frame * 0.2) * 2);
                for (int i = 0; i < 5; i++) rect(g, ax + i, by + 8 + i, 1, 14 - i * 2, YELLOW);
                int bx = START_BTN.x + 130 + 12 - (int) (Math.sin(frame * 0.2) * 2);
                for (int i = 0; i < 5; i++) rect(g, bx + 4 - i, by + 8 + i, 1, 14 - i * 2, YELLOW);
            }
            if ((frame / 30) % 2 == 0) textC(g, "PINDUTIN ANG ENTER O I-CLICK", IW / 2, Math.min(by + 36, 345), 1, WH);
        }
        text(g, "[M] MUSIKA   [ESC] LUMABAS", 8, IH - 14, 1, ac(WH, 0.7));
    }


    // =====================================================================
    //  CINEMATIC FIRST-PERSON SCENES
    // =====================================================================
    BufferedImage backdrop(String id) {
        BufferedImage c = bdCache.get(id);
        if (c != null) return c;
        BufferedImage im = new BufferedImage(IW, IH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        switch (id) {
            case "house": {
                Maps.sawali(g, 0, 0, IW, 200); Maps.planks(g, 0, 200, IW, 160, new Color(0xa8723e));
                rect(g, 0, 196, IW, 8, new Color(0x6a4a24));
                box(g, 400, 30, 150, 100, new Color(0x4a3a20), K); rect(g, 408, 38, 134, 84, new Color(0xcdeeff)); rect(g, 408, 38, 134, 14, new Color(0x9ad6ff));
                rect(g, 472, 38, 5, 84, new Color(0x4a3a20)); rect(g, 408, 76, 134, 5, new Color(0x4a3a20));
                g.setColor(new Color(255, 240, 180, 60)); g.fillPolygon(new int[]{400, 560, 640, 440}, new int[]{130, 130, 360, 360}, 4);
                box(g, 40, 60, 200, 14, new Color(0x7a5a38), Px.DBROWN); box(g, 40, 100, 200, 12, new Color(0x7a5a38), Px.DBROWN);
                for (int i = 0; i < 9; i++) { Px.ball(g, 48 + i * 21, 40, 16, 20, new Color(i % 2 == 0 ? 0xe8e8f0 : 0xd9453b)); rect(g, 50 + i * 21, 80, 14, 20, new Color(i % 2 == 0 ? 0xe8c547 : 0x41a6f6)); }
                break;
            }
            case "pisonet": {
                for (int y = 0; y < IH; y += 4) rect(g, 0, y, IW, 4, lerpC(new Color(0x2a2850), new Color(0x14152b), y / (double) IH));
                Color[] sc = {new Color(0x41a6f6), new Color(0x73eff7), new Color(0xa7f070), new Color(0xff77a8), new Color(0xffcd75)};
                for (int r = 0; r < 2; r++) for (int i = 0; i < 6; i++) {
                    int x = 20 + i * 100, y = 40 + r * 110;
                    box(g, x, y, 70, 50, new Color(0x14152b), new Color(0x333c57)); rect(g, x + 4, y + 4, 62, 40, sc[(i + r * 2) % 5]);
                    Maps.glowDisc(g, x + 35, y + 25, 60, sc[(i + r * 2) % 5], 70);
                    rect(g, x + 30, y + 50, 10, 6, new Color(0x333c57)); box(g, x - 4, y + 56, 78, 12, new Color(0x5a4a6a), K);
                }
                box(g, 240, 6, 160, 26, new Color(0x14152b), new Color(0xff5fc8)); text(g, "PISO NET", 270, 11, 2, new Color(0xff5fc8));
                Maps.glowDisc(g, 320, 20, 120, new Color(0xff5fc8), 80);
                break;
            }
            case "beach": {
                Px.skyDither(im, new Color(0x41a6f6), new Color(0xcdeeff), 10, 0, 150);
                for (int y = 150; y < 240; y += 4) rect(g, 0, y, IW, 4, lerpC(new Color(0x1d6fb8), new Color(0x6fe0d8), (y - 150) / 90.0));
                Maps.sandField(g, 0, 240, IW, 120, 4);
                for (int x = 0; x < IW; x += 4) rect(g, x, 238 + (int) (Math.sin(x * 0.05) * 3), 4, 3, WH);
                Props.palm(g, 80, 330, 0, 1.6, 1); Props.palm(g, 540, 340, 0, 1.4, 2);
                break;
            }
            case "store": {
                for (int y = 0; y < 260; y += 4) rect(g, 0, y, IW, 4, lerpC(new Color(0x7a2330), new Color(0x4a1424), y / 260.0));
                for (int i = 0; i < 20; i++) { rect(g, i * 32, 0, 32, 36, i % 2 == 0 ? RED : WH); rect(g, i * 32, 36, 32, 4, i % 2 == 0 ? Px.dk(RED, 0.3) : LGRAY); }
                for (int r = 0; r < 4; r++) for (int i = 0; i < 20; i++) {
                    int x = 10 + i * 31, y = 56 + r * 46;
                    Color pc = new Color[]{RED, YELLOW, SKYB, GREEN, ORANGE, PINKC, WH}[(i * 3 + r * 2) % 7];
                    box(g, x, y, 22, 32, pc, Px.dk(pc, 0.6)); rect(g, x + 3, y + 4, 4, 24, Px.lt(pc, 0.4)); rect(g, x + 10, y + 12, 9, 10, WH);
                }
                g.setColor(new Color(255, 255, 255, 60));
                for (int x = 0; x < IW; x += 12) g.drawLine(x, 44, x, 240);
                for (int y = 44; y < 240; y += 12) g.drawLine(0, y, IW, y);
                for (int i = 0; i < 14; i++) { int x = 20 + i * 46; rect(g, x, 42, 1, 6, K); Maps.glowDisc(g, x, 52, 20, YELLOW, 150); rect(g, x - 2, 48, 5, 6, new Color(0xfff2b0)); }
                break;
            }
            default: {
                Px.skyDither(im, new Color(0x41a6f6), new Color(0xcdeeff), 10, 0, 190);
                g.setColor(new Color(0x4f8fb0)); g.fillPolygon(new int[]{0, 100, 220, 340, 460, 560, 640, 640, 0}, new int[]{200, 150, 176, 132, 172, 146, 170, 200, 200}, 9);
                Maps.grassField(g, 0, 190, IW, 170, 2);
                Maps.path(g, new int[][]{{0, 300, 640, 300, 70}}, Px.DIRT1, Px.DIRT2, 1);
                Props.bahayKubo(g, 330, 80);
                Props.tree(g, 100, 250, 0, 0, 4); Props.tree(g, 590, 240, 1, 0, 6); Props.palm(g, 520, 330, 0, 1.4, 3);
                break;
            }
        }
        g.dispose();
        BufferedImage bl = Px.blur(im, id.equals("store") ? 1 : 3, 2);
        bdCache.put(id, bl);
        return bl;
    }

    void drawStoreCounter(Graphics2D g) {
        rect(g, 0, 256, IW, 104, new Color(0x2a1a1c));
        for (int x = 0; x < IW; x += 22) rect(g, x, 262, 1, 98, new Color(0x1a1010));
        rect(g, 0, 248, IW, 12, new Color(0x6a2a2e)); rect(g, 0, 248, IW, 2, new Color(0xc25a50)); rect(g, 0, 258, IW, 2, new Color(0x1a1010));
        String t = "TINDAHAN NI REINA";
        int tx = (IW - textW(t, 3)) / 2;
        text(g, t, tx + 3, 291, 3, new Color(0x40101a)); text(g, t, tx, 288, 3, RED); text(g, t, tx + 1, 288, 3, new Color(0xff8a8a));
        rect(g, 0, 330, IW, 30, new Color(0x1a1010));
        // mga paninda sa counter
        for (int i = 0; i < 4; i++) { Px.ball(g, 30 + i * 22, 232, 16, 18, new Color(0xcfe8f0)); rect(g, 34 + i * 22, 228, 8, 4, RED); }
        for (int i = 0; i < 5; i++) { box(g, 520 + i * 16, 226, 12, 24, new Color[]{ORANGE, YELLOW, SKYB, GREEN, PINKC}[i], K); }
    }

    void drawCinema(Graphics2D g) {
        String bg = sceneNpc.equals("reina") ? "store" : (sceneBg.isEmpty() ? map.id : sceneBg);
        g.drawImage(backdrop(bg), 0, 0, null);
        for (int i = 0; i < 16; i++) {   // bokeh
            double bx = (hash(i, 7) % IW + frame * 0.2 * (1 + i % 3)) % IW, by = 30 + hash(i, 9) % 200;
            g.setColor(new Color(255, 240, 190, 20 + (i * 7) % 24)); int r = 6 + hash(i, 3) % 12; g.fillOval((int) bx - r, (int) by - r, r * 2, r * 2);
        }
        String key = sceneNpc, mood = npcMoodLast;
        int breathe = ((frame / 40) % 2 == 0) ? 0 : 2;
        Art.zoom(g, Art.look(key), 410, 352 + breathe, 0, 4, mood, pixelFace(key, mood, 128), frame, 0);
        if (bg.equals("store")) drawStoreCounter(g);
        Art.zoom(g, Art.look("player"), 112, 450, 1, 5, "normal", null, frame, 0);
        g.setColor(new Color(10, 12, 30, 105)); g.fillRect(0, 150, 220, 210);
        boolean playerSpeaks = state == State.TALK && !lines.isEmpty() && lineIdx < lines.size() && lines.get(lineIdx).who.equals("player");
        if (playerSpeaks) { g.setColor(new Color(10, 12, 30, 90)); g.fillRect(270, 100, 330, 160); }
        g.setColor(new Color(255, 200, 120, 24)); g.fillRect(0, 0, IW, IH);
        rect(g, 0, 0, IW, 16, K);
        textC(g, "UNANG TANAW: " + playerName, IW / 2, 5, 1, YELLOW);
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(0, 0, 0, 70 - i * 16));
            g.fillRect(i * 5, 16 + i * 5, IW - 2 * i * 5, 5); g.fillRect(i * 5, 16 + i * 5, 5, IH);
            g.fillRect(IW - (i + 1) * 5, 16 + i * 5, 5, IH);
        }
    }

    // =====================================================================
    //  BUY (first person)
    // =====================================================================
    void drawBuy(Graphics2D g) {
        final String[] ITEMS = buyShop == 0 ? BuhayBataVer2.ITEMS : ITEMS_R;
        final int[] PRICES = buyShop == 0 ? BuhayBataVer2.PRICES : PRICES_R;
        g.drawImage(backdrop(buyShop == 0 ? "store" : "village"), 0, 0, null);
        String mood = buyDone ? "masaya" : "normal";
        String seller = buyShop == 0 ? "reina" : "reggie";
        Art.zoom(g, Art.look(seller), 250, 330 + ((frame / 40) % 2), 0, 4, mood, pixelFace(seller, mood, 128), frame, 0);
        if (buyShop == 0) drawStoreCounter(g); else drawCartCounter(g);
        // aking mga kamay
        int hb = buyDone ? (int) (Math.sin(buyT * 0.2) * 3) : 0;
        box(g, 96, 300 + hb, 40, 70, SKIN, SKIN_EDGE); box(g, 150, 312 + hb, 40, 58, SKIN, SKIN_EDGE);
        rect(g, 130, 296 + hb, 12, 12, YELLOW); rect(g, 132, 298 + hb, 8, 8, new Color(0xfff2b0));
        // listahan
        Px.frame(g, 372, 26, 252, 22 + ITEMS.length * 26 + 44, new Color(0x151a38), YELLOW);
        textC(g, "ANO ANG BIBILHIN MO?", 498, 36, 1, YELLOW);
        Color[] ic = {new Color(0xe8e0a0), new Color(0x6a3a1a), WH, YELLOW, new Color(0xf4e4c0), new Color(0xe8d8b0)};
        for (int i = 0; i < ITEMS.length; i++) {
            int y = 50 + i * 26; boolean sel = (i == buySel);
            panel(g, 384, y, 228, 22, sel ? YELLOW : DGRAY, sel ? K : GRAY);
            box(g, 390, y + 3, 14, 16, ic[i], K);
            text(g, ITEMS[i], 412, y + 8, 1, sel ? K : WH);
            text(g, PRICES[i] + " PISO", 548, y + 8, 1, sel ? K : YELLOW);
            if (sel && !buyDone) { rect(g, 376, y + 6, 1, 9, YELLOW); rect(g, 377, y + 7, 1, 7, YELLOW); rect(g, 378, y + 8, 1, 5, YELLOW); }
        }
        if (task != null) text(g, "UTOS NI NANAY KIM: " + task.item, 384, 50 + ITEMS.length * 26 + 4, 1, new Color(0xff9a8a));
        text(g, buyDone ? "ENTER = UMUWI NA" : "UP/DOWN = PUMILI   ENTER = BILHIN", 384, 50 + ITEMS.length * 26 + 18, 1, LGRAY);
        if (buyDone) {
            int w = textW(buyMsg, 1) + 20;
            Px.frame(g, 40, 200, w, 24, new Color(0x151a38), YELLOW);
            text(g, buyMsg, 50, 209, 1, WH);
        }
        rect(g, 0, 0, IW, 16, K);
        textC(g, "UNANG TANAW: " + playerName + (buyShop == 0 ? "   (SA TINDAHAN NI REINA)" : "   (KAY MANONG REGGIE)"), IW / 2, 5, 1, YELLOW);
        drawParts(g);
    }

    // =====================================================================
    //  ATTACK (jumpscare)
    // =====================================================================
    void drawAttack(Graphics2D g) {
        if (atkKind == 1) { drawHanger(g); return; }
        if (atkT < 130) {
            drawWorldFull(g);
            if (atkT >= 90) {
                int jx = (int) (Math.sin(atkT * 1.7) * 6);
                AffineTransform old = g.getTransform();
                g.translate(IW / 2 + jx, 110); g.rotate(-0.5 + Math.sin(atkT * 0.5) * 0.15);
                box(g, -48, -14, 96, 30, BLUE, K); rect(g, -44, -10, 88, 4, SKYB); rect(g, -8, -16, 22, 34, WH); rect(g, -6, -14, 18, 30, new Color(0xe8e8f0));
                g.setTransform(old);
                String s = "PAK!";
                int tw = textW(s, 9);
                text(g, s, (IW - tw) / 2 + jx + 5, 170, 9, K); text(g, s, (IW - tw) / 2 + jx, 165, 9, new Color(0xff6b6b));
            }
        } else {
            rect(g, 0, 0, IW, IH, new Color(0x2a0508));
            int pulse = (int) (Math.sin(atkT * 0.6) * 40 + 60);
            g.setColor(new Color(255, 0, 0, pulse)); g.fillRect(0, 0, IW, IH);
            int jx = rnd.nextInt(9) - 4, jy = rnd.nextInt(9) - 4;
            Art.zoom(g, Art.look("kim"), 320 + jx, 520 + jy, 0, 9, "galit", pixelFace("kim", "galit", 288), frame, 0);
            String s = atkWhy;
            Px.frame(g, 20, 300, IW - 40, 40, new Color(0x2a0508), new Color(0xff6b6b));
            textC(g, s, IW / 2, 315, 2, WH);
            for (int i = 0; i < 4; i++) { g.setColor(new Color(0, 0, 0, 90 - i * 20)); g.fillRect(i * 6, i * 6, IW - 2 * i * 6, 6); g.fillRect(i * 6, IH - (i + 1) * 6, IW - 2 * i * 6, 6); }
        }
    }

    // =====================================================================
    //  MINI-GAME SCENES (first person)
    // =====================================================================
    BufferedImage gameSky;

    void povBackdrop(Graphics2D g, int horizon, Color gA, Color gB) {
        if (gameSky == null) { gameSky = new BufferedImage(IW, 260, BufferedImage.TYPE_INT_RGB); Px.skyDither(gameSky, new Color(0x41a6f6), new Color(0xcdeeff), 12, 0, 260); }
        g.drawImage(gameSky, 0, horizon - 260, null);
        g.setColor(new Color(0x4f8fb0));
        g.fillPolygon(new int[]{0, 70, 160, 250, 340, 440, 540, 640, 640, 0}, new int[]{horizon, horizon - 50, horizon - 18, horizon - 62, horizon - 22, horizon - 54, horizon - 20, horizon - 44, horizon, horizon}, 10);
        g.setColor(new Color(0x2f7a6a));
        g.fillPolygon(new int[]{0, 110, 230, 380, 510, 640, 640, 0}, new int[]{horizon, horizon - 16, horizon - 6, horizon - 18, horizon - 6, horizon - 14, horizon, horizon}, 8);
        int y = horizon, h = 2, k = 0;
        while (y < IH) { rect(g, 0, y, IW, h, (k % 2 == 0) ? gA : gB); y += h; k++; h = 2 + (y - horizon) / 16; }
        Props.palm(g, 40, horizon + 10, frame, 1.1, 1); Props.palm(g, 600, horizon + 12, frame, 1.2, 2);
    }

    void vignette(Graphics2D g) {
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(0, 0, 0, 60 - i * 14));
            int t = 5;
            g.fillRect(i * t, i * t, IW - 2 * i * t, t); g.fillRect(i * t, IH - (i + 1) * t, IW - 2 * i * t, t);
            g.fillRect(i * t, i * t + t, t, IH - 2 * i * t - 2 * t); g.fillRect(IW - (i + 1) * t, i * t + t, t, IH - 2 * i * t - 2 * t);
        }
    }

    void gameHud(Graphics2D g) {
        vignette(g);
        String s = "UNANG TANAW: " + playerName;
        int w = textW(s, 1) + 16;
        panel(g, (IW - w) / 2, 46, w, 14, K, YELLOW); text(g, s, (IW - w) / 2 + 8, 50, 1, YELLOW);
        panel(g, 6, 46, 130, 22, K, WH); panel(g, 7, 47, 128, 20, NAVY, K);
        text(g, GAME_NAMES[curGame].toUpperCase(), 13, 50, 1, WH); text(g, "ROUND " + gRound + " / " + gRounds, 13, 59, 1, YELLOW);
        panel(g, IW - 126, 46, 120, 22, K, WH); panel(g, IW - 125, 47, 118, 20, NAVY, K);
        text(g, "BUHAY", IW - 118, 53, 1, WH);
        for (int i = 0; i < 3; i++) text(g, "^", IW - 74 + i * 18, 51, 2, i < gLives ? RED : GRAY);
        if (gBanner > 0) { String b = "ROUND " + gRound; double a = clamp(gBanner / 20.0, 0, 1); text(g, b, (IW - textW(b, 5)) / 2 + 3, 128 + 3, 5, ac(K, a)); text(g, b, (IW - textW(b, 5)) / 2, 128, 5, ac(YELLOW, a)); }
        if (gMsgT > 0) textC(g, gMsg, IW / 2, 90, 3, gMsg.startsWith("ROUND") || gMsg.startsWith("NAKA") || gMsg.startsWith("TUMBA") ? YELLOW : new Color(0xff9a8a));
    }

    void drawGameScene(Graphics2D g) {
        if (curFriend == null) return;
        switch (curGame) {
            case 0: drawTumbang(g); break;
            case 1: drawPatintero(g); break;
            case 2: drawJep(g); break;
            case 3: drawSipaScene(g); break;
            case 5: drawBoxing(g); break;
            default: drawLuksong(g); break;
        }
        drawParts(g);
        gameHud(g);
    }

    void friendBig(Graphics2D g, Friend f, int x, int feet, int zoom, String mood, int dir) {
        Art.zoom(g, Art.look(f.key), x, feet, dir, zoom, mood, pixelFace(f.key, mood, 32 * zoom), frame, 0);
    }

    // ---- Tumbang lata
    void drawTumbang(Graphics2D g) {
        Friend f = curFriend;
        povBackdrop(g, 150, DIRT1, Px.DIRT2);
        int cy = canY(); double cs = canScale();
        friendBig(g, f, CAN_X + 170, cy - 2, 2, gFriendMood, 0);
        text(g, f.name.toUpperCase() + " (TAYA)", CAN_X + 170 - textW(f.name + " (TAYA)", 1) / 2, cy - 112, 1, K);
        g.setColor(WH); g.drawOval(CAN_X - 50, cy - 7, 100, 26);
        g.setColor(new Color(0, 0, 0, 60)); g.fillOval(CAN_X - 18, cy - 4, 36, 10);
        AffineTransform old = g.getTransform();
        int cw = (int) (30 * cs), ch = (int) (72 * cs);
        g.rotate(-Math.toRadians(85 * tpFall), CAN_X - cw / 2.0, cy);
        box(g, CAN_X - cw / 2, cy - ch, cw, ch, LGRAY, K); rect(g, CAN_X - cw / 2 + 2, cy - ch + 2, 4, ch - 4, WH);
        box(g, CAN_X - cw / 2, cy - ch * 3 / 4, cw, ch / 3, RED, K); rect(g, CAN_X - cw / 2 + 3, cy - ch / 2 - 3, cw - 6, 3, WH);
        box(g, CAN_X - cw / 2, cy - ch - 5, cw, 6, WH, K);
        g.setTransform(old);
        box(g, CAN_X - 22, IH - 80, 44, 100, SKIN, SKIN_EDGE); rect(g, CAN_X - 20, IH - 78, 6, 96, Px.lt(SKIN, 0.3));
        if (tpPhase == 0) slipper(g, CAN_X, IH - 74, 1.0);
        if (tpPhase >= 1 && tpFly < 1) {
            double t = tpFly;
            slipper(g, (int) lerp(CAN_X, tpTx, t), (int) (lerp(IH - 74, tpTy, t) - Math.sin(Math.PI * t) * 80), 1.3 - 0.8 * t);
        }
        if (tpPhase == 0 && gPause == 0) {
            int rx = (int) tpRx, ry = (int) tpRy;
            g.setColor(RED); g.drawOval(rx - 20, ry - 20, 40, 40); g.drawOval(rx - 19, ry - 19, 38, 38);
            rect(g, rx - 28, ry, 16, 1, RED); rect(g, rx + 12, ry, 16, 1, RED); rect(g, rx, ry - 28, 1, 16, RED); rect(g, rx, ry + 12, 1, 16, RED);
            textC(g, "SPACE / CLICK = IBATO ANG TSINELAS!", IW / 2, 76, 1, WH);
        }
    }

    void slipper(Graphics2D g, int x, int y, double sc) {
        int w = (int) (34 * sc), h = (int) (13 * sc);
        box(g, x - w / 2, y - h / 2, w, h, BLUE, K); rect(g, x - w / 2 + 2, y - h / 2 + 1, w - 4, 2, SKYB); rect(g, x - 2, y - h / 2 - 2, Math.max(3, (int) (9 * sc)), h + 3, WH);
    }

    // ---- Patintero
    void drawPatintero(Graphics2D g) {
        int hz = 118;
        povBackdrop(g, hz, new Color(0xa9aab0), new Color(0x9c9da3));
        double base = IH + 14 - hz;
        for (int i = ptN + 1; i >= 0; i--) {
            double z = i - ptRow;
            if (z < -0.35) continue;
            double s = 1.0 / (1.0 + 0.85 * Math.max(z, -0.3));
            int y = (int) (hz + base * s * 0.92);
            int th = Math.max(1, (int) (4 * s));
            if (i == ptN + 1) {
                rect(g, 0, y, IW, th + 1, YELLOW);
                int hs = Math.max(1, (int) (3 * s));
                textC(g, "TAHANAN!", IW / 2, y - (int) (30 * s) - 8, Math.max(1, (int) (3 * s)), YELLOW);
                continue;
            }
            rect(g, 0, y, IW, th, new Color(255, 255, 255, 230));
            if (i >= 1) {
                Friend gf = friends[(friendIdx(curFriend) + i - 1) % friends.length];
                int zm = Px.clampI((int) Math.round(3 * s), 1, 3);
                int gx = (int) (IW / 2 + (ptG[i] - ptX) * 640 * s * 1.1);
                if (gx > -60 && gx < IW + 60) Art.zoom(g, Art.look(gf.key), gx, y + 6, 0, zm, ((frame / 14 + i) % 2 == 0) ? "normal" : "masaya", pixelFace(gf.key, "normal", 32 * zm), frame, (frame / 7 + i) % 4);
            }
        }
        // aking mga tsinelas
        int bob = (int) (Math.sin(frame * 0.3) * (held(KeyEvent.VK_UP, KeyEvent.VK_W) ? 3 : 0));
        for (int s = -1; s <= 1; s += 2) { box(g, IW / 2 + s * 46 - 10, IH - 22 + (s > 0 ? bob : -bob), 22, 12, BLUE, K); rect(g, IW / 2 + s * 46 - 3, IH - 25 + (s > 0 ? bob : -bob), 8, 4, WH); }
        if (ptCool > 40) { g.setColor(new Color(255, 80, 80, 70)); g.fillRect(0, 0, IW, IH); }
        textC(g, "ARROW KEYS / WASD  (PABALIK-ABANTE: UP / SPACE)", IW / 2, 74, 1, WH);
        rect(g, 12, 80, 8, 150, DGRAY);
        rect(g, 13, 230 - (int) (148 * clamp(ptRow / (ptN + 1.0), 0, 1)), 6, 4, YELLOW);
        text(g, "T", 13, 232, 1, WH);
    }

    // ---- Jack en Poy
    void drawHandPx(Graphics2D g, int type, int cx, int cy, boolean flip, int sc) {
        AffineTransform old = g.getTransform();
        g.translate(cx, cy); g.scale(1, flip ? -1 : 1); g.scale(sc, sc);
        if (type == 0) {
            box(g, -20, -12, 40, 30, SKIN, SKIN_EDGE);
            for (int i = 0; i < 4; i++) box(g, -20 + i * 10, -18, 10, 12, SKIN, SKIN_EDGE);
            box(g, -30, 4, 14, 11, SKIN, SKIN_EDGE);
        } else if (type == 1) {
            box(g, -18, 0, 36, 28, SKIN, SKIN_EDGE);
            for (int i = 0; i < 4; i++) { int h = (i == 1 || i == 2) ? 36 : 31; box(g, -18 + i * 9, -h, 9, h + 2, SKIN, SKIN_EDGE); }
            box(g, -30, 8, 14, 10, SKIN, SKIN_EDGE);
        } else {
            box(g, -18, 6, 36, 24, SKIN, SKIN_EDGE);
            g.setColor(SKIN_EDGE); g.fillPolygon(new int[]{-14, -1, -6, -19}, new int[]{8, 8, -34, -32}, 4);
            g.setColor(SKIN); g.fillPolygon(new int[]{-13, -2, -7, -17}, new int[]{8, 8, -31, -30}, 4);
            g.setColor(SKIN_EDGE); g.fillPolygon(new int[]{1, 14, 20, 7}, new int[]{8, 8, -32, -34}, 4);
            g.setColor(SKIN); g.fillPolygon(new int[]{2, 13, 18, 8}, new int[]{8, 8, -30, -31}, 4);
            box(g, 8, 8, 10, 8, SKIN, SKIN_EDGE); box(g, -30, 12, 13, 10, SKIN, SKIN_EDGE);
        }
        g.setTransform(old);
    }

    void drawJep(Graphics2D g) {
        Friend f = curFriend;
        povBackdrop(g, 150, new Color(0x5fbf4f), new Color(0x52ac45));
        friendBig(g, f, 320, 220, 3, gFriendMood, 0);
        boolean reveal = (jpPhase == 2);
        int sh = (jpPhase == 1) ? (int) Math.round(Math.sin(frame * 0.45) * 9) : 0;
        drawHandPx(g, (reveal && jpTheirs >= 0) ? jpTheirs : 0, 320, 232 + sh, true, 2);
        drawHandPx(g, (reveal && jpMine >= 0) ? jpMine : 0, 320, 340 - sh, false, 2);
        String chant = jpPhase == 0 ? "HANDA KA NA BA?" : (jpPhase == 1 ? (jpTimer < 36 ? "JACK..." : (jpTimer < 74 ? "EN..." : "POY!")) : jpResult);
        textC(g, chant, IW / 2, 92 + 0, 3, jpPhase == 2 ? YELLOW : WH);
        String[] lab = {"BATO", "PAPEL", "GUNTING"};
        for (int i = 0; i < 3; i++) {
            Rectangle r = JP_BTN[i];
            boolean can = jpPhase == 0 && gPause == 0, chosen = jpMine == i && jpPhase > 0;
            panel(g, r.x, r.y, r.width, r.height, chosen ? YELLOW : (can ? NAVY : DGRAY), K);
            text(g, "" + (i + 1), r.x + 8, r.y + 13, 1, chosen ? K : LGRAY);
            text(g, lab[i], r.x + 24, r.y + 10, 2, chosen ? K : (can ? WH : GRAY));
        }
    }

    // ---- Sipa
    void drawSipaObj(Graphics2D g, int x, int y) {
        Color[] c = {RED, YELLOW, SKYB, GREEN, ORANGE};
        int sw = (int) Math.round(Math.sin(frame * 0.12) * 2);
        for (int i = 0; i < 5; i++) {
            int dx = (i - 2) * 6 + sw * (i - 2) / 2, top = y - 36 + Math.abs(i - 2) * 4;
            rect(g, x + dx - 2, top, 5, y - 8 - top, c[i]); rect(g, x + dx - 2, top, 5, 1, K); rect(g, x + dx - 2, top, 1, y - 8 - top, Px.lt(c[i], 0.4));
        }
        box(g, x - 10, y - 7, 20, 14, LGRAY, K); rect(g, x - 3, y - 3, 6, 6, DGRAY);
    }

    void drawSipaScene(Graphics2D g) {
        Friend f = curFriend;
        povBackdrop(g, 160, new Color(0x6fbf4f), new Color(0x52ac45));
        friendBig(g, f, 100, 270, 2, gFriendMood, 0);
        String bub = f.name.toUpperCase() + ": " + spTarget + " SIPA KAYA MO?";
        Px.frame(g, 160, 90, textW(bub, 1) + 20, 22, new Color(0x151a38), YELLOW); text(g, bub, 170, 98, 1, WH);
        textC(g, "SIPA: " + spCount + " / " + spTarget, IW / 2, 120, 3, WH);
        double tol = 42 - 4 * (gRound - 1);
        boolean aligned = Math.abs(spX - spFootX) <= tol;
        boolean inZone = spPhase == 1 && spVy > 0 && spY > FOOT_Y - 64 && spY < FOOT_Y + 24;
        int zx = (int) (spFootX - tol), zy = FOOT_Y - 64, zw = (int) (tol * 2);
        g.setColor((inZone && aligned) ? new Color(80, 220, 100, 130) : new Color(255, 255, 255, 50)); g.fillRect(zx, zy, zw, 90);
        for (int i = 0; i < zw; i += 6) { rect(g, zx + i, zy, 3, 1, WH); rect(g, zx + i, zy + 89, 3, 1, WH); }
        for (int i = 0; i < 90; i += 6) { rect(g, zx, zy + i, 1, 3, WH); rect(g, zx + zw - 1, zy + i, 1, 3, WH); }
        int lift = spKick > 0 ? (int) (Math.sin(spKick / 10.0 * Math.PI) * 26) : 0, fx = (int) spFootX;
        box(g, fx - 17, FOOT_Y + 28 - lift, 34, IH - FOOT_Y - 14 + lift, SKIN, SKIN_EDGE);
        box(g, fx - 27, FOOT_Y + 6 - lift, 54, 30, RED, K); rect(g, fx - 19, FOOT_Y + 18 - lift, 38, 3, WH);
        g.setColor(new Color(0, 0, 0, 55)); g.fillOval((int) spX - 13, FOOT_Y + 48, 26, 7);
        drawSipaObj(g, (int) spX, (int) spY);
        text(g, "A / D = ILIPAT ANG PAA     SPACE = SUMIPA SA LOOB NG KAHON", 150, IH - 14, 1, WH);
    }

    // ---- Luksong tinik
    void drawLuksong(Graphics2D g) {
        rect(g, 0, 0, IW, IH, new Color(0x41a6f6));
        AffineTransform old = g.getTransform();
        int shx = 0, shy = 0;
        if (gPause > 0 && !ltOk && gNext != 1) { shx = rnd.nextInt(7) - 3; shy = rnd.nextInt(7) - 3; }
        g.translate(shx, (int) ltCam + shy);
        povBackdrop(g, 170, new Color(0x6fbf4f), new Color(0x52ac45));
        int lv = Math.min(gRound - 1, 3), n = lv + 2, baseY = 300;
        Friend a = curFriend, b = friends[(friendIdx(a) + 1) % friends.length];
        friendBig(g, a, 150, baseY, 3, gFriendMood, 3);
        friendBig(g, b, 490, baseY, 3, gFriendMood, 2);
        for (int k = 0; k < n; k++) box(g, 320 - 22 + ((k % 2 == 0) ? -6 : 6), baseY - 13 * (k + 1), 44, 12, SKIN, SKIN_EDGE);
        String tag = "TINIK: " + TINIK[lv].toUpperCase();
        int tw = textW(tag, 1) + 12;
        panel(g, 320 - tw / 2, baseY - 13 * n - 24, tw, 14, K, YELLOW); text(g, tag, 320 - tw / 2 + 6, baseY - 13 * n - 20, 1, YELLOW);
        g.setTransform(old);
        int armUp = (int) (ltCam * 0.25);
        box(g, IW / 2 - 90, IH - 52 - armUp, 34, 80, SKIN, SKIN_EDGE); box(g, IW / 2 + 56, IH - 52 - armUp, 34, 80, SKIN, SKIN_EDGE);
        double lo = 0.25 + 0.15 * lv, w = 0.30 - 0.04 * lv;
        int bx = IW / 2 - 130, by = IH - 36, bw = 260;
        panel(g, bx - 8, by - 8, bw + 16, 36, K, WH);
        rect(g, bx, by, bw, 14, GRAY); rect(g, bx + (int) (lo * bw), by, (int) (w * bw), 14, GREEN); rect(g, bx + (int) (lo * bw), by, (int) (w * bw), 2, LIME);
        rect(g, bx + (int) (ltG * bw) - 2, by - 5, 4, 24, WH);
        text(g, "MAHINA", bx, by + 17, 1, LGRAY); text(g, "MALAKAS", bx + bw - textW("MALAKAS", 1), by + 17, 1, LGRAY);
        if (ltPhase == 0 && gPause == 0) textC(g, "SPACE / CLICK = TALON!", IW / 2, 76, 1, WH);
    }

    // =====================================================================
    //  ENDING  (nanonood ng TV ang bata kasama ang lahat ng kaibigan)
    // =====================================================================
    int endT, endSel, endContT, endNextLaugh; boolean endContinue;
    final int[] endHop = new int[6];
    static final String[] END_KEYS = {"khate", "joem", "player", "cess", "kyle", "jose"};
    static final int[] END_X = {80, 176, 272, 368, 464, 560};
    static final int END_BTN_AT = 330;
    final Rectangle END_TRY = new Rectangle(112, 312, 190, 28), END_CONT = new Rectangle(338, 312, 190, 28);

    void resetEnding() {
        endT = 0; endSel = 0; endContT = 0; endNextLaugh = 140; endContinue = false;
        Arrays.fill(endHop, 0);
    }

    /** tawagin kapag magsisimula na ang ending scene (ligtas kahit ilang beses) */
    void beginEndingScene() {
        resetEnding();
        talkOverGame = false; sceneNpc = ""; sceneBg = ""; bannerT = 0; bigMap = false;
        parts.clear(); voice.stop();
        ch1Finished();
        state = State.ENDING;
    }

    Friend endFriend(String key) {
        if (friends != null) for (Friend f : friends) if (f != null && f.key.equals(key)) return f;
        return null;
    }

    String endMood(String key) {
        if (key.equals("player")) return palo == 0 ? "masaya" : "malungkot";
        Friend f = endFriend(key);
        if (f == null) return "masaya";
        return f.anger >= 3 ? "galit" : (f.anger >= 1 ? "inis" : "masaya");
    }

    String[] endRank() {
        boolean anyAngry = false;
        if (friends != null) for (Friend f : friends) if (f != null && f.anger >= 3) anyAngry = true;
        String rank, desc;
        if (levelDone[2] && score >= 80) { rank = "KAMPEON NG BARANGAY!"; desc = "Natapos mo ang LAHAT ng level at napakataas ng puntos mo: " + score + "! Walang tatalo sa'yo!"; }
        else if (levelDone[2]) { rank = "NATAPOS ANG LAHAT NG LEVEL"; desc = "Nalampasan mo ang utos, court at piso net. Puntos: " + score + ". Mas konting palo bukas!"; }
        else if (!levelDone[0]) { rank = "HINDI NATAPOS ANG LEVEL 1"; desc = "Hindi mo natapos ang utos ni Nanay Kim kaya hindi ka nakalaro. Puntos: " + score + "."; }
        else if (palo == 0 && tasksDone >= 3 && !anyAngry) { rank = "BIDA SA TAHANAN AT SA LARO!"; desc = "Walang palo, sumunod ka kay Nanay Kim, at masaya ang lahat ng kalaro mo. Bukas ulit!"; }
        else if (tasksDone >= 3) { rank = "MASUNURING ANAK"; desc = "Natapos mo ang mga utos ni Nanay Kim" + (palo > 0 ? ", pero nakatikim ka rin ng palo" : "") + (anyAngry ? " at may kalarong nagtatampo pa." : ".") + " Mas maaga bukas!"; }
        else if (palo >= 3) { rank = "PASAWAY NA BATA"; desc = "Maraming palo ang nakuha mo ngayon! Sundin mo agad ang utos ni Nanay Kim bukas."; }
        else if (!anyAngry && beatenCount() >= 3) { rank = "BIDA SA LARO"; desc = "Maraming laro ang napanalunan mo, pero mas mabuti kung mas marami kang natulungan kay Nanay Kim."; }
        else { rank = "ISANG ORDINARYONG ARAW"; desc = "Nagbigay saya ang laro, may kaunting utos, may kaunting palo. Ganyan ang buhay bata!"; }
        return new String[]{rank, desc};
    }

    // ---------------------------------------------------------------- update + input
    void updateEnding() {
        endT++;
        if (endContinue) { endContT++; return; }
        for (int i = 0; i < endHop.length; i++) if (endHop[i] > 0) endHop[i]--;
        if (endT == 44) { audio.play("start"); flash = 4; }                       // bumukas ang TV
        if (endT == 300) {                                                        // lumingon ang lahat sa camera
            audio.play("chime");
            for (int i = 0; i < END_X.length; i++) burst(END_X[i], 214, 8, YELLOW, PINKC, CYAN, LIME);
        }
        if (endT == END_BTN_AT) audio.play("blip2");
        if (endT > 140 && endT >= endNextLaugh) {
            endNextLaugh = endT + 45 + rnd.nextInt(55);
            int i = rnd.nextInt(END_KEYS.length);
            String mood = endMood(END_KEYS[i]), s; Color c = WH;
            if (mood.equals("galit")) { s = "HMP!"; c = RED; }
            else if (mood.equals("inis")) { s = "HAY..."; c = LGRAY; }
            else if (mood.equals("malungkot")) { s = "HUHU..."; c = SKYB; }
            else { String[] ha = {"HAHA!", "HEHE!", "WOW!", "ANG SAYA!", "SIGE PA!"}; s = ha[rnd.nextInt(ha.length)]; c = (i == 2) ? YELLOW : WH; endHop[i] = 22; }
            spawnText(s, END_X[i] + (i == 2 ? 34 : 0) - textW(s, 1) / 2.0, 206, 0.0, -0.35, 80, 1, c);
        }
    }

    void endingChoose(int which) {
        if (state != State.ENDING || transDir != 0 || endContinue || endT < END_BTN_AT + 30) return;
        if (which == 0) { audio.play("select"); restartAll(); }              // TRY AGAIN
        else { chapter2().begin(); }                                          // CONTINUE -> KABANATA 2
    }

    void endingKey(int k) {
        if (endContinue) {
            if (endContT > 20 && (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E)) { endContinue = false; audio.play("back"); }
            return;
        }
        if (endT < END_BTN_AT) { endT = END_BTN_AT; return; }                // laktawan ang animation
        if (endT < END_BTN_AT + 30) return;
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A || k == KeyEvent.VK_UP || k == KeyEvent.VK_W) { if (endSel != 0) { endSel = 0; audio.play("blip"); } }
        else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D || k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) { if (endSel != 1) { endSel = 1; audio.play("blip"); } }
        else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E) endingChoose(endSel);
    }

    void endingClick(Point p) {
        if (endContinue) { if (endContT > 20) { endContinue = false; audio.play("back"); } return; }
        if (endT < END_BTN_AT) { endT = END_BTN_AT; return; }
        if (END_TRY.contains(p)) { endSel = 0; endingChoose(0); }
        else if (END_CONT.contains(p)) { endSel = 1; endingChoose(1); }
    }

    void endingHover(Point p) {
        if (state != State.ENDING || endContinue || endT < END_BTN_AT + 30) return;
        if (END_TRY.contains(p)) { if (endSel != 0) { endSel = 0; audio.play("blip"); } }
        else if (END_CONT.contains(p)) { if (endSel != 1) { endSel = 1; audio.play("blip"); } }
    }

    // ---------------------------------------------------------------- draw
    void drawEnding(Graphics2D g) {
        try { drawEndScene(g); }
        catch (Throwable t) {                      // kahit may mali sa drawing, hindi mag-cra-crash ang laro
            rect(g, 0, 0, IW, IH, new Color(0x1d2b5e));
            textC(g, "UWI NA! SALAMAT SA PAGLALARO!", IW / 2, 140, 2, YELLOW);
        }
        try { drawEndUi(g); } catch (Throwable t) { /* ok */ }
    }

    void drawEndScene(Graphics2D g) {
        final int WALL = 178;
        boolean tvOn = endT >= 44;
        // ---- pader
        for (int y = 0; y < WALL; y += 2) rect(g, 0, y, IW, 2, lerpC(new Color(0x6a3f66), new Color(0xd08c6c), y / (double) WALL));
        for (int x = 0; x < IW; x += 32) rect(g, x, 0, 2, WALL, new Color(255, 255, 255, 16));
        for (int x = 16; x < IW; x += 32) for (int y = 6; y < WALL; y += 24) rect(g, x - 1, y, 3, 3, new Color(255, 255, 255, 22));
        // ---- bintana (papalubog na araw)
        Shape oc = g.getClip();
        g.setClip(42, 60, 88, 76);
        for (int y = 0; y < 76; y += 2) rect(g, 42, 60 + y, 88, 2, lerpC(new Color(0x2d3a7a), new Color(0xff9a5c), y / 75.0));
        Maps.glowDisc(g, 86, 118, 34, new Color(255, 205, 117), 90);
        Px.oval(g, 74, 106, 24, 24, YELLOW);
        g.setColor(new Color(0x3a2a5c)); g.fillPolygon(new int[]{42, 70, 92, 112, 130, 130, 42}, new int[]{128, 112, 124, 108, 122, 136, 136}, 7);
        g.setClip(oc);
        Color wood = new Color(0x4a3020);
        rect(g, 38, 56, 96, 4, wood); rect(g, 38, 136, 96, 6, wood); rect(g, 38, 56, 4, 86, wood); rect(g, 130, 56, 4, 86, wood);
        rect(g, 84, 60, 4, 76, wood); rect(g, 42, 96, 88, 3, wood);
        rect(g, 26, 50, 20, 98, new Color(0xc9455b)); rect(g, 126, 50, 20, 98, new Color(0xc9455b));
        for (int y = 52; y < 146; y += 6) { rect(g, 30, y, 2, 4, new Color(0x8a2a3c)); rect(g, 136, y, 2, 4, new Color(0x8a2a3c)); }
        // ---- litrato sa pader
        Px.box(g, 446, 66, 64, 48, new Color(0x7a4e2e), K);
        rect(g, 452, 72, 52, 36, new Color(0x8fd0f0)); rect(g, 452, 96, 52, 12, new Color(0x5bb04a)); Px.oval(g, 486, 76, 9, 9, YELLOW);
        rect(g, 462, 88, 14, 10, new Color(0x7a5230)); g.setColor(new Color(0xc9a24f)); g.fillPolygon(new int[]{459, 469, 479}, new int[]{89, 80, 89}, 3);
        // ---- orasan sa pader: 2:00 PM na
        Px.oval(g, 546, 36, 40, 40, K); Px.oval(g, 548, 38, 36, 36, new Color(0xf4f4f4));
        for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6; rect(g, 566 + (int) (Math.cos(a) * 14), 56 + (int) (Math.sin(a) * 14), 2, 2, K); }
        double ha = (2 / 12.0) * Math.PI * 2 - Math.PI / 2;
        g.setColor(K); g.setStroke(new BasicStroke(2f));
        g.drawLine(567, 57, 567 + (int) (Math.cos(ha) * 8), 57 + (int) (Math.sin(ha) * 8)); g.drawLine(567, 57, 567, 44);
        g.setStroke(new BasicStroke(1f));
        // ---- baseboard at sahig
        rect(g, 0, WALL, IW, 6, new Color(0x4a2a30)); rect(g, 0, WALL, IW, 1, new Color(0x8a5a50));
        int row = 0;
        for (int y = WALL + 6; y < IH; y += 14, row++) {
            Color fc = lerpC(new Color(0xa8723e), new Color(0x6a4228), (y - WALL) / (double) (IH - WALL));
            rect(g, 0, y, IW, 14, (row % 2 == 0) ? fc : Px.dk(fc, 0.06));
            rect(g, 0, y, IW, 1, Px.dk(fc, 0.3));
            for (int x = (row * 53) % 97; x < IW; x += 97) rect(g, x, y, 1, 14, Px.dk(fc, 0.3));
        }
        // ---- dilim ng gabi sa kuwarto, ang TV ang ilaw
        rect(g, 0, 0, IW, IH, new Color(16, 8, 48, 90));
        if (tvOn) {
            int gl = 60 + (int) (Math.sin(frame * 0.3) * 8) + ((frame % 90) < 3 ? 14 : 0);
            Maps.glowDisc(g, 320, 104, 170, new Color(110, 160, 255), gl);
        }
        // ---- alpombra at meryenda
        Px.oval(g, 130, 204, 380, 54, new Color(0x7a2f3f)); Px.oval(g, 138, 208, 364, 46, new Color(0xa84a56)); Px.oval(g, 152, 214, 336, 34, new Color(0x7a2f3f));
        for (int x = 160; x < 480; x += 16) rect(g, x, 229, 8, 2, new Color(0xe8c547));
        Px.box(g, 296, 224, 22, 8, new Color(0xe8e0c8), K); Px.rect(g, 298, 220, 18, 5, new Color(0xe8602c)); Px.rect(g, 301, 218, 6, 3, new Color(0xffcd75));
        Px.box(g, 330, 226, 20, 7, new Color(0xe8e0c8), K); Px.rect(g, 332, 222, 16, 5, new Color(0xf2c94c));
        // ---- aparador at TV
        Px.box(g, 224, 150, 192, 36, new Color(0x6a4228), K);
        rect(g, 226, 152, 188, 2, new Color(0x9a6a40));
        Px.box(g, 232, 158, 84, 24, new Color(0x7a4e2e), K); Px.box(g, 324, 158, 84, 24, new Color(0x7a4e2e), K);
        rect(g, 308, 168, 3, 6, new Color(0xe8c547)); rect(g, 329, 168, 3, 6, new Color(0xe8c547));
        Px.box(g, 236, 54, 168, 96, new Color(0x5a3a28), K);
        rect(g, 238, 56, 164, 2, new Color(0x9a6a40));
        rect(g, 244, 60, 136, 86, K);
        rect(g, 384, 60, 16, 86, new Color(0x3a2a20));
        Px.oval(g, 387, 66, 10, 10, LGRAY); rect(g, 391, 67, 2, 4, K); Px.oval(g, 387, 84, 10, 10, LGRAY); rect(g, 391, 85, 2, 4, K);
        for (int y = 104; y < 136; y += 4) rect(g, 388, y, 8, 2, K);
        rect(g, 390, 140, 3, 3, tvOn ? RED : DGRAY);
        drawTvScreen(g, 246, 62, 132, 82);
        // ---- mga kaibigan
        for (int i = 0; i < END_KEYS.length; i++) drawEndPerson(g, i);
        // ---- sopa (nakatakip sa mga paa nila)
        Color sf = new Color(0x8a3a3a), sfD = Px.dk(sf, 0.32), sfL = Px.lt(sf, 0.22);
        rect(g, 24, 304, 592, 8, new Color(0, 0, 0, 70));
        Px.box(g, 36, 262, 568, 42, sf, sfD);
        rect(g, 38, 264, 564, 3, sfL);
        for (int i = 0; i < END_X.length - 1; i++) { int sx = (END_X[i] + END_X[i + 1]) / 2; rect(g, sx - 1, 268, 2, 34, sfD); rect(g, sx + 1, 268, 1, 34, sfL); }
        Px.box(g, 18, 250, 30, 58, sf, sfD); rect(g, 20, 252, 26, 3, sfL);
        Px.box(g, 592, 250, 30, 58, sf, sfD); rect(g, 594, 252, 26, 3, sfL);
        double la = clamp((endT - 110) / 30.0, 0, 1);
        if (la > 0) for (int i = 0; i < END_KEYS.length; i++) {
            Friend f = endFriend(END_KEYS[i]);
            String nm = END_KEYS[i].equals("player") ? playerName : (f == null ? "" : f.name.toUpperCase());
            textC(g, nm, END_X[i], 276, 1, ac(WH, 0.85 * la));
        }
        // ---- "IKAW" na palatandaan
        if (endT > 150) {
            int by = 292 - 100 - endHop[2] / 3 + (int) Math.round(Math.sin(frame * 0.12) * 2);
            textC(g, "IKAW", END_X[2], by, 1, YELLOW);
            for (int i = 0; i < 4; i++) rect(g, END_X[2] - 3 + i, by + 9 + i, 7 - i * 2, 1, YELLOW);
        }
        drawParts(g);
        drawEndTitle(g);
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(0, 0, 0, 60 - i * 14));
            g.fillRect(i * 5, i * 5, IW - 2 * i * 5, 5); g.fillRect(i * 5, IH - (i + 1) * 5, IW - 2 * i * 5, 5);
            g.fillRect(i * 5, i * 5 + 5, 5, IH - 2 * i * 5 - 10); g.fillRect(IW - (i + 1) * 5, i * 5 + 5, 5, IH - 2 * i * 5 - 10);
        }
    }

    void drawEndPerson(Graphics2D g, int i) {
        int start = 40 + i * 12;
        if (endT < start) return;
        String key = END_KEYS[i], mood = endMood(key);
        int x = END_X[i];
        Art.Look L = Art.look(key);
        double rise = Px.easeOutBack(clamp((endT - start) / 26.0, 0, 1));
        int hop = endHop[i] > 0 ? (int) Math.round(Math.abs(Math.sin(endHop[i] * 0.29)) * 9) : 0;
        int y = 292 + (int) ((1 - rise) * 90) - hop;
        if (endT < 300 + i * 6) {                         // nakatalikod, nanonood ng TV
            int sway = (int) Math.round(Math.sin(frame * 0.05 + i));
            Art.zoom(g, L, x + sway, y, 1, 2, mood, null, frame, 0);
        } else {                                          // lumingon sa camera
            Art.zoom(g, L, x, y, 0, 2, mood, pixelFace(key, mood, 64), frame, 0);
            if (mood.equals("masaya")) {
                int w = ((frame / 10 + i) % 2 == 0) ? 0 : 4;
                rect(g, x - 20, y - 70 - w, 6, 28, L.skin); rect(g, x + 14, y - 70 - (4 - w), 6, 28, L.skin);
            } else if (mood.equals("galit")) drawEmote(g, mood, x + 18, y - 84);
        }
    }

    void drawTvScreen(Graphics2D g, int sx, int sy, int sw, int sh) {
        Shape oc = g.getClip();
        g.setClip(sx, sy, sw, sh);
        rect(g, sx, sy, sw, sh, K);
        int t = endT;
        if (t >= 44) {
            if (t < 58) {                                  // bumubukas ang CRT: puting linya
                double p = (t - 44) / 14.0;
                int hh = Math.max(2, (int) (sh * p * p));
                rect(g, sx, sy + (sh - hh) / 2, sw, hh, p < 0.7 ? WH : new Color(0xcdeeff));
            } else if (t < 84) {                           // static
                for (int y = 0; y < sh; y += 4) for (int x = 0; x < sw; x += 4) { int v = 40 + Math.abs(hash(x + frame * 7, y + frame * 13)) % 150; rect(g, sx + x, sy + y, 4, 4, new Color(v, v, v)); }
            } else drawTvSlide(g, sx, sy, sw, sh, t - 84);
            g.setColor(new Color(255, 255, 255, 22));
            g.fillPolygon(new int[]{sx, sx + 46, sx + 24, sx}, new int[]{sy, sy, sy + 40, sy + 50}, 4);
        }
        for (int y = 0; y < sh; y += 2) rect(g, sx, sy + y, sw, 1, new Color(0, 0, 0, 38));
        rect(g, sx, sy, sw, 3, new Color(0, 0, 0, 70)); rect(g, sx, sy + sh - 3, sw, 3, new Color(0, 0, 0, 70));
        g.setClip(oc);
    }

    void drawTvSlide(Graphics2D g, int sx, int sy, int sw, int sh, int t) {
        final int[] dur = {90, 210, 110, 90, 90, 90, 90, 90};      // pamagat, ranggo, buod, 5 kaibigan
        int total = 0; for (int d : dur) total += d;
        t %= total;
        int idx = 0;
        while (idx < dur.length - 1 && t >= dur[idx]) { t -= dur[idx]; idx++; }
        int slide = (int) Math.round((1 - easeOut(clamp(t / 10.0, 0, 1))) * sw);
        AffineTransform old = g.getTransform();
        g.translate(slide, 0);
        int cx = sx + sw / 2;
        if (idx == 0) {
            for (int y = 0; y < sh; y += 2) rect(g, sx, sy + y, sw, 2, lerpC(new Color(0x1d2b5e), new Color(0x5d275d), y / (double) sh));
            int bob = (int) Math.round(Math.sin(frame * 0.1) * 2);
            textC(g, "BUHAY BATA", cx + 1, sy + 13 + bob, 2, K); textC(g, "BUHAY BATA", cx, sy + 12 + bob, 2, WH);
            textC(g, "WAKAS", cx + 1, sy + 33, 3, K); textC(g, "WAKAS", cx, sy + 32, 3, YELLOW);
            textC(g, "SALAMAT, " + playerName, cx, sy + 64, 1, new Color(0xcdeeff));
        } else if (idx == 1) {
            rect(g, sx, sy, sw, sh, new Color(0x1d2b5e));
            String[] rd = endRank();
            int y = sy + 5;
            for (String s : wrapChars(rd[0], 21)) { text(g, s, sx + 6, y, 1, YELLOW); y += 9; }
            y += 3;
            for (String s : wrapChars(rd[1], 21)) { text(g, s, sx + 6, y, 1, WH); y += 9; }
        } else if (idx == 2) {
            rect(g, sx, sy, sw, sh, new Color(0x29366f));
            textC(g, "BUOD NG ARAW", cx, sy + 6, 1, YELLOW);
            String[] ln = {"UTOS: " + tasksDone + "   PALO: " + palo, "LEVEL: " + (levelDone[0] ? 1 : 0) + (levelDone[1] ? 1 : 0) + (levelDone[2] ? 1 : 0) + "/3  PUNTOS: " + score, "NATALO MO: " + beatenCount() + "/5", "PANALO: " + totalWins + "  TALO: " + totalLosses};
            for (int i = 0; i < ln.length; i++) text(g, ln[i], sx + 8, sy + 22 + i * 13, 1, WH);
        } else {
            int fi = idx - 3;
            Friend fr = (friends != null && fi >= 0 && fi < friends.length) ? friends[fi] : null;
            if (fr != null) {
                String mood = endMood(fr.key);
                Color bgc = mood.equals("galit") ? new Color(0x5a1a2a) : (mood.equals("inis") ? new Color(0x3a3a4a) : new Color(0x1f5a4a));
                rect(g, sx, sy, sw, sh, bgc);
                panel(g, sx + 4, sy + 8, 46, 46, WH, K);
                drawFace(g, fr.key, mood, sx + 6, sy + 10, 42);
                text(g, fr.name.toUpperCase(), sx + 56, sy + 10, 2, YELLOW);
                String st = mood.equals("galit") ? "GALIT" : (mood.equals("inis") ? "TAMPO" : "MASAYA");
                text(g, st, sx + 56, sy + 30, 1, mood.equals("galit") ? RED : (mood.equals("inis") ? LGRAY : LIME));
                text(g, "PANALO MO: " + fr.iWon, sx + 56, sy + 44, 1, WH);
                text(g, "TALO MO: " + fr.iLost, sx + 56, sy + 54, 1, WH);
                if (beaten != null && fi < beaten.length && beaten[fi]) textC(g, "NATALO MO SIYA!", cx, sy + 68, 1, YELLOW);
            } else rect(g, sx, sy, sw, sh, new Color(0x1d2b5e));
        }
        g.setTransform(old);
    }

    void drawEndTitle(Graphics2D g) {
        if (endT < 20) return;
        String t = "WAKAS";
        int sc = 4, step = 26;
        int ty = (int) lerp(-40, 8, Px.bounceOut(clamp((endT - 20) / 55.0, 0, 1)));
        int x0 = (IW - (t.length() * step - 2)) / 2;
        for (int i = 0; i < t.length(); i++) {
            int yy = ty + (int) Math.round(Math.sin(frame * 0.08 + i * 0.6) * 2);
            String ch = t.substring(i, i + 1);
            int x = x0 + i * step;
            text(g, ch, x + 3, yy + 4, sc, new Color(0, 0, 0, 110));
            for (int[] o : new int[][]{{-2, 0}, {2, 0}, {0, -2}, {0, 2}, {-2, -2}, {2, 2}, {-2, 2}, {2, -2}}) text(g, ch, x + o[0], yy + o[1], sc, K);
            text(g, ch, x, yy, sc, new Color(0xe8602c));
            Shape old = g.getClip();
            g.setClip(x - 1, yy - 1, 26, 17); text(g, ch, x, yy, sc, YELLOW);
            g.setClip(x - 1, yy - 1, 26, 7); text(g, ch, x, yy, sc, new Color(0xfff2b0));
            g.setClip(old);
        }
        if (endT > 90) {
            double a = clamp((endT - 90) / 40.0, 0, 1);
            String sub = "SALAMAT SA PAGLALARO, " + playerName + "!";
            textC(g, sub, IW / 2 + 1, 43, 1, ac(K, a)); textC(g, sub, IW / 2, 42, 1, ac(WH, a));
        }
    }

    void drawEndUi(Graphics2D g) {
        if (endT >= END_BTN_AT) {
            double p = clamp((endT - END_BTN_AT) / 30.0, 0, 1);
            int off = (int) Math.round((1 - Px.easeOutBack(p)) * 80);
            if (!endContinue) {
                drawEndBtn(g, END_TRY, "TRY AGAIN", new Color(0xe8602c), endSel == 0, off);
                drawEndBtn(g, END_CONT, "CONTINUE", GREEN, endSel == 1, off);
                if (p >= 1 && (frame / 30) % 2 == 0) textC(g, "A/D = PUMILI    ENTER = OK    ESC = LUMABAS", IW / 2, 347, 1, WH);
            }
        } else if (endT > 120 && (frame / 30) % 2 == 0) textC(g, "PINDUTIN ANG ENTER PARA LAKTAWAN", IW / 2, 347, 1, ac(WH, 0.7));
        if (endContinue) drawEndContinue(g);
    }

    void drawEndBtn(Graphics2D g, Rectangle r, String label, Color base, boolean sel, int off) {
        int y = r.y + off;
        Color face = sel ? lerpC(base, WH, 0.28) : base;
        rect(g, r.x + 3, y + 3, r.width, r.height, K);
        panel(g, r.x, y, r.width, r.height, face, K);
        rect(g, r.x + 4, y + 3, r.width - 8, 2, lerpC(face, WH, 0.5));
        rect(g, r.x + 4, y + r.height - 5, r.width - 8, 2, lerpC(face, K, 0.4));
        textC(g, label, r.x + r.width / 2, y + 7, 2, WH);
        if (sel && (frame / 18) % 2 == 0) {
            int ax = r.x - 16 + (int) (Math.sin(frame * 0.2) * 2);
            for (int i = 0; i < 5; i++) rect(g, ax + i, y + 7 + i, 1, 14 - i * 2, YELLOW);
            int bx = r.x + r.width + 12 - (int) (Math.sin(frame * 0.2) * 2);
            for (int i = 0; i < 5; i++) rect(g, bx + 4 - i, y + 7 + i, 1, 14 - i * 2, YELLOW);
        }
    }

    void drawEndContinue(Graphics2D g) {
        double a = clamp(endContT / 18.0, 0, 1);
        g.setColor(new Color(0, 0, 0, (int) (205 * a))); g.fillRect(0, 0, IW, IH);
        if (endContT < 10) return;
        double p = clamp((endContT - 10) / 24.0, 0, 1);
        int pw = 440, ph = 150, px = (IW - pw) / 2, py = 84 + (int) Math.round((1 - Px.easeOutBack(p)) * 120);
        Px.frame(g, px, py, pw, ph, new Color(0x151a38), YELLOW);
        textC(g, "TO BE CONTINUED...", IW / 2 + 2, py + 16, 3, K);
        textC(g, "TO BE CONTINUED...", IW / 2, py + 14, 3, YELLOW);
        textC(g, "ABANGAN ANG SUSUNOD NA KABANATA!", IW / 2, py + 54, 1, WH);
        textC(g, "HINDI PA TAPOS ANG LARO. MAY MGA BAGONG MAPA,", IW / 2, py + 70, 1, new Color(0xcdeeff));
        textC(g, "TAUHAN AT LARO NA PAPASOK PA!", IW / 2, py + 82, 1, new Color(0xcdeeff));
        textC(g, "SALAMAT SA PAGSUBAYBAY, " + playerName + "!", IW / 2, py + 98, 1, YELLOW);
        drawEndBtn(g, new Rectangle(IW / 2 - 60, py + ph - 38, 120, 28), "BALIK", BLUE, true, 0);
        if (endContT > 34 && (frame / 30) % 2 == 0) textC(g, "ENTER / I-CLICK = BALIK", IW / 2, py + ph + 10, 1, WH);
    }


    // =====================================================================
    //  LEVEL SYSTEM  (lock, puntos, parusa)
    //   LEVEL 1 = utos ni Nanay Kim   -> bubukas ang COURT
    //   LEVEL 2 = court (talunin si Joem) -> bubukas ang PISO NET
    //   LEVEL 3 = piso net (talunin si Khate sa boxing) -> bubukas ang BONUS (beach, bukid, sapa, gubat)
    // =====================================================================
    /** dagdag/bawas puntos (hindi bababa sa 0) at may lalabas na popup */
    void addScore(int d, String why) {
        score = Math.max(0, score + d);
        scoreMsg = (d >= 0 ? "+" : "-") + Math.abs(d) + "  " + why; scoreMsgT = 150; scoreMsgGood = d >= 0;
        audio.play(d >= 0 ? "coin" : "back");
    }

    void drawScorePopup(Graphics2D g) {
        if (scoreMsgT <= 0 || (scoreMsgT < 24 && (scoreMsgT / 3) % 2 == 1)) return;
        int w = textW(scoreMsg, 1) + 16, x = (IW - w) / 2, y = 8;
        Px.frame(g, x, y, w, 16, new Color(0x151a38), scoreMsgGood ? LIME : RED);
        text(g, scoreMsg, x + 8, y + 5, 1, scoreMsgGood ? LIME : new Color(0xff9a8a));
    }

    /** bukas na ba ang kalaro? (Joem = level 2, Khate = level 3, ang iba = bonus pagkatapos ng lahat) */
    boolean friendOpen(Friend f) {
        int fi = friendIdx(f);
        if (fi == 1) return level >= 2;
        if (fi == 0) return level >= 3;
        return levelDone[2];
    }

    void lockedFriendScene(Friend f) {
        curFriend = f; lines = new ArrayList<>();
        int fi = friendIdx(f);
        if (fi == 1) say(f.key, "inis", "OY {name}! SARADO PA ANG PLASA! TAPUSIN MO MUNA ANG UTOS NI NANAY KIM, SAKA TAYO MAGLARO!");
        else if (fi == 0) say(f.key, "normal", "UY {name}! HINDI PA PWEDE! TAPUSIN MO MUNA ANG UNANG DALAWANG LEVEL BAGO TAYO MAG-BOXING!");
        else say(f.key, "normal", "{name}, MAMAYA NA TAYO MAGLARO! TAPUSIN MO MUNA ANG LAHAT NG LEVEL!");
        startTalk(null);
    }

    /** ang court ay may harang hanggang matapos ang level 1 */
    boolean lockedZone(double nx, double ny) {
        return level < 2 && map.id.equals("village") && COURT.contains(nx, ny);
    }

    /** dahilan kung bakit naka-lock ang pintuan (null = bukas) */
    String exitLock(Maps.Exit e) {
        switch (e.to) {
            case "pisonet": return level >= 3 ? null : (level == 1 ? "TAPUSIN MUNA ANG LEVEL 1 AT 2" : "TAPUSIN MUNA ANG LEVEL 2 (COURT)");
            case "beach": case "bukid": case "sapa": case "jungle": return levelDone[2] ? null : "BONUS AREA: TAPUSIN MUNA ANG 3 LEVEL";
            default: return null;
        }
    }

    void lockHint(String s) {
        if (lockCool > 0) return;
        lockCool = 90; bannerText = s; bannerT = 190; audio.play("back");
    }

    void bounceFromExit(String why) {
        double bx = me.x, by = me.y;
        switch (me.dir) { case 0: by -= 30; break; case 1: by += 30; break; case 2: bx += 30; break; default: bx -= 30; break; }
        bx = clamp(bx, map.minX, map.maxX); by = clamp(by, map.minY, map.maxY);
        if (!blocked(bx, by)) { me.x = bx; me.y = by; }
        me.moving = false;
        if (lockCool == 0) shake = 6;
        lockHint("NAKA-LOCK! " + why);
    }

    /** tingnan kung may natapos na level (tawagin pagkatapos ng utos o laro) */
    void evalLevels() {
        if (!levelDone[0] && tasksDone >= 1) markLevel(1);
        if (levelDone[0] && !levelDone[1] && beaten[1]) markLevel(2);
        if (levelDone[1] && !levelDone[2] && beaten[0]) markLevel(3);
    }

    void markLevel(int n) {
        levelDone[n - 1] = true; level = n + 1; pendingClear = n;
        addScore(PTS_LEVEL, "LEVEL " + n + " CLEAR!");
    }

    /** ipakita ang "level complete / unlocked" na eksena (kung mayroon) at saka tumuloy sa 'after' */
    void playLevelClear(Runnable after) {
        int n = pendingClear; pendingClear = 0;
        if (n == 0) { if (after != null) after.run(); return; }
        lines = new ArrayList<>();
        audio.play("win"); burst(me.x, me.y - 20, 30, YELLOW, WH, LIME, PINKC);
        switch (n) {
            case 1:
                say("", "", "LEVEL 1 COMPLETE! Natapos mo ang utos ni Nanay Kim.");
                say("", "", "LEVEL 2 NAKA-UNLOCK: ang COURT! Hamunin si Joem sa Tumbang Lata o Luksong Tinik at talunin siya.");
                say("", "", "Kapag natalo ka, BABAWASAN ang PUNTOS mo. Galingan mo!");
                break;
            case 2:
                say("", "", "LEVEL 2 COMPLETE! Natalo mo si Joem sa court.");
                say("", "", "LEVEL 3 NAKA-UNLOCK: ang PISO NET! Labanan si Khate sa Boxing. Ito ang huling hamon!");
                break;
            default:
                say("", "", "LEVEL 3 COMPLETE! Natalo mo si Khate sa Boxing!");
                say("", "", "LAHAT NG LEVEL TAPOS NA! Bukas na ang BEACH, BUKID, SAPA at GUBAT bilang BONUS.");
                say("", "", "Kabuuang PUNTOS mo ngayon: " + score + ".");
                break;
        }
        startTalk(after);
    }

    /** pagdating ng 2:00 PM, bawas puntos sa bawat level na hindi natapos */
    void unfinishedPenalty() {
        int n = 0; for (boolean b : levelDone) if (!b) n++;
        if (n > 0) addScore(-PEN_UNFINISHED * n, n + " LEVEL HINDI NATAPOS");
    }

    void drawCourtLock(Graphics2D g) {
        if (level >= 2 || !map.id.equals("village")) return;
        Rectangle c = COURT;
        g.setColor(new Color(0, 0, 0, 90)); g.fillRect(c.x, c.y, c.width, c.height);
        for (int x = c.x; x < c.x + c.width; x += 12) { Color col = (x / 12) % 2 == 0 ? YELLOW : K; rect(g, x, c.y, 12, 4, col); rect(g, x, c.y + c.height - 4, 12, 4, col); }
        for (int y = c.y; y < c.y + c.height; y += 12) { Color col = (y / 12) % 2 == 0 ? YELLOW : K; rect(g, c.x, y, 4, 12, col); rect(g, c.x + c.width - 4, y, 4, 12, col); }
        for (int px : new int[]{c.x, c.x + c.width / 2 - 2, c.x + c.width - 4}) { rect(g, px, c.y - 10, 4, 16, DBROWN); rect(g, px, c.y + c.height - 6, 4, 16, DBROWN); }
        int cx = c.x + c.width / 2, cy = c.y + c.height / 2;
        Px.frame(g, cx - 96, cy - 26, 192, 52, new Color(0x5a1a1a), RED);
        textC(g, "SARADO PA!", cx, cy - 18, 2, WH);
        textC(g, "TAPUSIN ANG LEVEL 1", cx, cy + 6, 1, YELLOW);
        textC(g, "(UTOS NI NANAY KIM)", cx, cy + 16, 1, LGRAY);
    }

    void drawLockSigns(Graphics2D g) {
        int cx = (int) camX, cy = (int) camY;
        for (Maps.Exit e : map.exits) {
            if (exitLock(e) == null) continue;
            int mx = e.r.x + e.r.width / 2, my = e.r.y;
            if (mx < cx - 80 || mx > cx + IW + 80 || my < cy - 40 || my > cy + IH + 60) continue;
            String s = "LOCKED"; int w = textW(s, 1) + 12;
            int bx = mx - w / 2, by = my - 28 + (int) Math.round(Math.sin(frame * 0.1) * 1.5);
            Px.frame(g, bx, by, w, 14, new Color(0x5a1a1a), RED);
            text(g, s, bx + 6, by + 4, 1, WH);
        }
    }

    // =====================================================================
    //  MGA BAGONG SISTEMA  (NPC, aso, kalabaw, gubat, boxing, mapa, atbp.)
    // =====================================================================
    static final String[][] HOME = {{"pisonet", "428", "196"}, {"village", "800", "600"}, {"beach", "640", "410"}, {"bukid", "1000", "650"}, {"sapa", "860", "410"}};
    static final String[] DOG_NAMES = {"Jhay", "Aeron", "Zion", "Jayred"};
    static final int[] DOG_COLS = {0xb8864a, 0x3a3a3a, 0xe8e0c8, 0x8a5a3a};

    Npc mkNpc(String key, String mapId, double x, double y, String role) {
        Npc n = new Npc(key, nameOf(key), mapId, x, y); n.role = role; n.dir = 0; return n;
    }

    void initNpcs() {
        npcs.clear(); dogs.clear(); dogChase = false; dogEvents = 0; carabaoQuest = 0; carabao = null; carabaoPenned = false;
        npcs.add(mkNpc("lola", "bukid", 232, 240, "lola"));
        Npc lolo = mkNpc("lolo", "village", 640, 286, "lolo"); lolo.seated = true; npcs.add(lolo);
        Npc gr = mkNpc("grace", "village", 300, 462, "grace");
        gr.route = new double[][]{{300, 462}, {900, 462}, {1500, 462}, {2200, 462}, {2680, 462}, {2200, 462}, {1500, 462}, {900, 462}};
        npcs.add(gr);
        npcs.add(mkNpc("reggie", "village", 1862, 566, "reggie"));
        Npc a = mkNpc("nena", "village", 1514, 402, "chismis"); a.dir = 3; a.bubbleT = 0; a.wait = 0;
        a.gossip = new String[]{"SIS, NARINIG MO BA? SI NANAY KIM DAW, MAHILIG MAGPALO NG HANGER!", "ANG KULIT NI KYLE, BUONG ARAW NASA BUKID NAGSISIPA!", "SABI NI REINA, MAY BAGONG SUKA SA TINDAHAN NIYA, SIS!"};
        Npc b = mkNpc("baby", "village", 1566, 404, "chismis"); b.dir = 2; b.wait = 150;
        b.gossip = new String[]{"HALA, TOTOO BA 'YAN, SIS? KAWAWANG BATA!", "OO NGA EH! PERO MAGALING NAMAN DAW SI JOSE SA JACK EN POY!", "NARINIG KO RIN, MAY MGA ASO RAW SA BAKURAN SA TIMOG. MAG-INGAT KAYO!"};
        Npc c = mkNpc("lorna", "village", 1716, 400, "chismis"); c.dir = 3;
        c.gossip = new String[]{"RUEL, NABALITAAN MO BA? NAGHAHANAP SI LOLA KIM NG KALABAW NIYA!", "SI GRACE LAGI NA LANG NAGDADALA NG DYARYO, SIPAG NG BATANG 'YAN!", "SI KHATE DAW, WALANG TALO SA BOXING SA PISO NET!"};
        Npc d = mkNpc("ruel", "village", 1768, 402, "chismis"); d.dir = 2; d.wait = 150;
        d.gossip = new String[]{"HAHAHA! ANG BILIS NG BALITA DITO SA BARANGAY MAY BITAW!", "NAKU, ANG MGA BATA, LARO NANG LARO. TAMA NA 'YAN, MAGLINIS KAYO!", "TUMBANG LATA SA PLASA NI JOEM, MASAYA RAW!"};
        Npc e = mkNpc("joy", "village", 2218, 402, "chismis"); e.dir = 0; e.wait = 60;
        e.gossip = new String[]{"HELLO? OO, NANDITO AKO SA LABAS. MAY CHISMIS AKO SA'YO, BES!", "BES, MAY KANTA RAW SA BEACH SI CESS, PATINTERO ANG HILIG!"};
        npcs.add(a); npcs.add(b); npcs.add(c); npcs.add(d); npcs.add(e);
    }

    void throwPaper(Npc n) {
        spawn(n.x + 6, n.y - 26, 0.4, -1.3, 0.09, 44, 3, WH);
        spawn(n.x + 8, n.y - 24, 0.5, -1.2, 0.09, 44, 2, LGRAY);
        if (Math.hypot(n.x - me.x, n.y - me.y) < 320) audio.play("whoosh");
    }

    void updateNpcs() {
        for (Npc n : npcs) {
            if (!n.mapId.equals(map.id)) continue;
            double d = Math.hypot(n.x - me.x, n.y - me.y);
            n.moving = false;
            if (n.route != null) {
                double[] w = n.route[n.ri]; double dx = w[0] - n.x, dy = w[1] - n.y, dd = Math.hypot(dx, dy);
                if (dd < 2) n.ri = (n.ri + 1) % n.route.length;
                else if (!(d < 34 && nearNpc == n)) {
                    n.x += dx / dd * 0.75; n.y += dy / dd * 0.75; n.moving = true; n.walk += 0.12;
                    n.dir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1);
                    if (++n.paperT % 280 == 0) throwPaper(n);
                }
            }
            if (n.gossip.length > 0) {
                if (n.bubbleT > 0) n.bubbleT--;
                else if (n.wait > 0) n.wait--;
                else if (d < 200 && state == State.WORLD && !voice.playing) {
                    n.bubble = n.gossip[n.gi++ % n.gossip.length]; n.bubbleT = 300; n.wait = 40;
                    voice.speak(n.key, n.bubble);
                }
            }
        }
    }

    void drawNpc(Graphics2D g, Npc n) {
        if (n.seated) {
            Px.oval(g, (int) n.x - 12, (int) n.y - 4, 26, 6, new Color(0, 0, 0, 55));
            Art.sitting(g, Art.look(n.key), (int) n.x, (int) n.y, "masaya", null, frame);
            Px.textS(g, n.name.toUpperCase(), (int) n.x - textW(n.name.toUpperCase(), 1) / 2, (int) n.y - 62, 1, WH);
        } else drawActor(g, n, true);
        if (n.bubbleT > 0 && !n.bubble.isEmpty()) {
            List<String> ls = wrapChars(n.bubble, 22);
            int w = 0; for (String s : ls) w = Math.max(w, textW(s, 1));
            int bw = w + 12, bh = ls.size() * 9 + 8, bx = (int) n.x - bw / 2, by = (int) n.y - 80 - bh;
            panel(g, bx, by, bw, bh, WH, K);
            for (int i = 0; i < ls.size(); i++) text(g, ls.get(i), bx + 6, by + 5 + i * 9, 1, K);
            rect(g, (int) n.x - 2, by + bh, 5, 3, WH);
        }
    }

    void drawDog(Graphics2D g, Actor d, int i) {
        Art.dog(g, (int) d.x, (int) d.y, frame + i * 5, d.dir, d.moving, new Color(DOG_COLS[i]), dogChase && (frame / 9 + i) % 3 == 0);
        String nm = d.name.toUpperCase();
        Px.textS(g, nm, (int) d.x - textW(nm, 1) / 2, (int) d.y - 32 - (i % 2) * 9, 1, new Color(0xffd0d0));
    }

    // ---------- tanong sa NPC
    void npcTalk(final Npc n) {
        lines = new ArrayList<>();
        switch (n.role) {
            case "lola": lolaTalk(); return;
            case "reggie": openBuy(1); return;
            case "lolo": {
                int r = rnd.nextInt(3);
                say("lolo", "masaya", "AY, {name}! UMUPO KA MUNA DITO SA TABI KO, ANAK!");
                if (r == 0) { say("lolo", "normal", "NOONG PANAHON KO, TUMBANG PRESO AT PATINTERO LANG ANG LARO NAMIN. WALA PANG COMPUTER!"); say("player", "gulat", "TALAGA PO, LOLO?"); }
                else if (r == 1) { say("lolo", "normal", "NAKITA MO NA BA SI KHATE SA PISO NET? NAKU, ANG BATANG 'YON, WALANG UWI!"); say("lolo", "masaya", "PERO MAGALING SIYA SA BOXING. SUBUKAN MO!"); }
                else { say("lolo", "inis", "HUWAG KANG MALILATE SA UTOS NG NANAY MO, ANAK. GALIT NA GALIT 'YON PAG NAPAPATAGAL!"); say("player", "malungkot", "OPO, LOLO..."); }
                say("lolo", "masaya", "SIGE, MAGLARO KA NA. ENJOY, HA HA HA!");
                startTalk(null); return;
            }
            case "grace":
                say("grace", "masaya", "HELLO, {name}! DYARYO PO! BALITA SA BARANGAY MAY BITAW!");
                say("grace", "normal", "NAGLALAKO AKO NG DYARYO PARA MAY BAON SA ESKWELA. MAGANDA ANG BALITA NGAYON!");
                say("grace", "gulat", "MAG-INGAT KA SA MGA ASO SA TIMOG HA! HINDI SILA MAHILIG SA BATA!");
                startTalk(null); return;
            default: {
                String k = n.key;
                if (k.equals("nena")) { say("nena", "masaya", "OY {name}! ANAK NI NANAY KIM, DI BA?"); say("nena", "normal", "SI KHATE NASA PISO NET. SI JOEM SA PLASA. SI CESS SA BEACH, SI KYLE SA BUKID, AT SI JOSE SA SAPA!"); }
                else if (k.equals("baby")) { say("baby", "masaya", "ANG GANDA NG ARAW, ANAK! LARO KA LANG, PERO SUMUNOD KAY NANAY KIM HA!"); }
                else if (k.equals("lorna")) { say("lorna", "masaya", "{name}! TUMULONG KA KAY LOLA KIM SA BUKID, NAWAWALA ANG KALABAW NIYA!"); }
                else if (k.equals("ruel")) { say("ruel", "masaya", "NAKU, ANG BILIS MONG TUMAKBO, ANAK! MAG-INGAT SA MGA ASO, HA!"); }
                else { say("joy", "masaya", "SHHH! MAY KAUSAP AKO SA PHONE! PERO HELLO, {name}!"); }
                startTalk(null);
            }
        }
    }

    void lolaTalk() {
        if (carabaoQuest == 0) {
            say("lola", "masaya", "APO, {name}! BUTI NAIPUNTA KA DITO SA BUKID!");
            say("lola", "inis", "NAKAWALA ANG KALABAW KONG SI BRUNO! NASA KABILANG DULO NG PALAYAN YATA SIYA.");
            say("lola", "masaya", "PAKIHANAP AT PAKIDALA NAMAN SIYA SA KURAL, ANAK. MAY KAKANIN KA SA'KIN PAGBALIK MO!");
            say("player", "masaya", "OPO, LOLA! HAHANAPIN KO PO SI BRUNO!");
            startTalk(() -> { carabaoQuest = 1; carabao = new Actor("carabao", "Bruno", "bukid", 1960, 990); carabao.dir = 2; banner("MINI-TASK: HANAPIN ANG KALABAW"); });
        } else if (carabaoQuest == 1) {
            say("lola", "normal", "NAKITA MO NA BA SI BRUNO, ANAK? NASA SILANGANG DULO NG BUKID SIYA, MALAPIT SA PUTIKAN!");
            startTalk(null);
        } else if (carabaoQuest == 2) {
            say("lola", "normal", "ISAMA MO SIYA SA KURAL, ANAK! SA TABI LANG NG BAHAY KO!");
            startTalk(null);
        } else {
            say("lola", "masaya", "SALAMAT ULIT, {name}! HETO, KUMAIN KA NG KAKANIN!");
            startTalk(null);
        }
    }

    void ropeCarabao() {
        carabaoQuest = 2; audio.play("moo");
        spawnText("MOO!", carabao.x - 10, carabao.y - 50, 0, -0.4, 50, 2, WH);
        banner("NAKATALI NA SI BRUNO! DALHIN SA KURAL");
    }

    void finishCarabao() {
        carabaoQuest = 3; carabaoPenned = true; carabao.x = 250; carabao.y = 492; carabao.dir = 3;
        audio.play("moo"); audio.play("win");
        lines = new ArrayList<>();
        say("lola", "masaya", "NAKUHA MO NA SIYA! SALAMAT, APO! MABAIT KANG BATA!");
        say("player", "masaya", "WALANG ANUMAN PO, LOLA!");
        startTalk(() -> { sipag += 2; banner("TAPOS ANG MINI-TASK! +2 SIPAG"); burst(me.x, me.y - 20, 24, YELLOW, WH, LIME); });
    }

    void updateCarabao() {
        if (carabao == null || !carabao.mapId.equals(map.id)) return;
        if (carabaoQuest == 2) {
            double dx = me.x - carabao.x, dy = me.y - carabao.y, d = Math.hypot(dx, dy);
            carabao.moving = false;
            if (d > 56) {
                double nx = carabao.x + dx / d * 1.25, ny = carabao.y + dy / d * 1.25;
                if (!blocked(nx, carabao.y)) carabao.x = nx;
                if (!blocked(carabao.x, ny)) carabao.y = ny;
                carabao.moving = true; carabao.walk += 0.1; carabao.dir = dx > 0 ? 3 : 2;
            }
            int[] kr = map.spot.get("kural");
            if (kr != null && Math.hypot(carabao.x - kr[0], carabao.y - kr[1]) < 70) finishCarabao();
        }
    }

    // ---------- mga aso
    void checkDogZone() {
        if (!map.id.equals("village") || dogChase || dogEvents >= 2 || state != State.WORLD) return;
        if (me.x > 560 && me.x < 840 && me.y > 1090 && me.y < 1290 && minutes > DAY_START + 20) startDogs();
    }

    void startDogs() {
        dogChase = true; dogT = 0; dogEvents++; dogs.clear();
        for (int i = 0; i < 4; i++) { Actor d = new Actor("dog" + i, DOG_NAMES[i], "village", 650 + (i % 2) * 40, 1150 + i * 22); d.dir = 3; dogs.add(d); }
        audio.play("bark"); shake = 12;
        banner("MGA ASO! TAKBO! (SHIFT)");
        spawnText("BOW WOW!", me.x - 20, me.y - 60, 0, -0.4, 60, 2, new Color(0xff6b6b));
    }

    void updateDogs() {
        if (!dogChase) return;
        dogT++;
        double[] spd = {2.0, 1.9, 2.1, 1.95};
        boolean bit = false;
        for (int i = 0; i < dogs.size(); i++) {
            Actor d = dogs.get(i);
            double dx = me.x - d.x, dy = me.y - d.y, dist = Math.hypot(dx, dy);
            if (dist < 12) { bit = true; break; }
            double s = spd[i] * (dogT < 45 ? 0.35 : 1.0), vx = dx / dist * s, vy = dy / dist * s;
            if (!blocked(d.x + vx, d.y)) d.x += vx;
            if (!blocked(d.x, d.y + vy)) d.y += vy;
            for (int j = 0; j < dogs.size(); j++) { if (j == i) continue; Actor o2 = dogs.get(j); double ox = d.x - o2.x, oy = d.y - o2.y, od = Math.hypot(ox, oy) + 1e-6; if (od < 24) { double nx2 = d.x + ox / od * 0.8, ny2 = d.y + oy / od * 0.8; if (!blocked(nx2, d.y)) d.x = nx2; if (!blocked(d.x, ny2)) d.y = ny2; } }
            d.moving = true; d.walk += 0.3; d.dir = vx > 0 ? 3 : 2;
            if ((frame + i * 11) % 38 == 0 && dist < 260) audio.play("bark");
        }
        if (bit) { dogBite(); return; }
        if (me.y < 960 && dogT > 150) {
            dogChase = false; dogs.clear();
            banner("NAKATAKAS KA SA MGA ASO!"); audio.play("win");
        } else if (dogT > 1900) { dogChase = false; dogs.clear(); }
    }

    void dogBite() {
        Actor first = dogs.get(0); String nm = first.name;
        for (Actor d : dogs) if (Math.hypot(me.x - d.x, me.y - d.y) < 14) { nm = d.name; break; }
        dogChase = false; dogs.clear();
        final String dn = nm;
        playCine(Cine.Kind.BITE, null, () -> {
            minutes += 8; if (!inCh2()) sipag -= 1; meMood = "malungkot";
            lines = new ArrayList<>();
            say("player", "gulat", "ARAY! KINAGAT AKO NI " + dn.toUpperCase() + "!");
            say("player", "malungkot", "HUHU... MASAKIT! BAWAL PALA ANG BATA SA BAKURAN NG ASO!");
            startTalk(() -> { meMood = "normal"; me.y = 980; me.x = 700; banner("NAKAGAT KA! +8 MINUTO"); });
        });
    }

    // ---------- gubat (taguan at taya-tayaan)
    void onMapEnter(String id) {
        if (!id.equals("village") && dogChase) { dogChase = false; dogs.clear(); }
        if (!id.equals("jungle") && jungleActive) { jungleActive = false; jgPhase = 0; returnFriends(); }
        if (id.equals("jungle") && jungleReady && !jungleDone && jgPhase == 0) startJungleEvent();
    }

    void returnFriends() {
        for (int i = 0; i < friends.length; i++) {
            Friend f = friends[i]; f.mapId = HOME[i][0]; f.x = Double.parseDouble(HOME[i][1]); f.y = Double.parseDouble(HOME[i][2]);
            f.homeX = f.x; f.homeY = f.y; f.tx = f.x; f.ty = f.y; f.moving = false; f.wait = 30;
        }
    }

    int inviteCount() { int n = 0; for (boolean b : invited) if (b) n++; return n; }

    void inviteFriend(final Friend f) {
        int fi = friendIdx(f);
        lines = new ArrayList<>();
        say("player", "masaya", "UY, " + f.name.toUpperCase() + "! TARA, TAGUAN AT TAYA-TAYAAN TAYO SA GUBAT KASAMA ANG LAHAT!");
        switch (f.trait) {
            case "sporty": say(f.key, "masaya", "SIGE! SIGE! ANG SAYA NIYAN! SASAMA AKO!"); break;
            case "mainit": say(f.key, "masaya", "HMP, SIGE! PERO AKO ANG MAGTATAGO NANG PINAKAMAHUSAY!"); break;
            case "pikon": say(f.key, "masaya", "TALAGA? SASAMA AKO! HUWAG LANG AKONG TATAYA AGAD HA!"); break;
            case "kalog": say(f.key, "masaya", "PARE, SAMA AKO! BASTA LIBRE ANG TAWANAN SA GUBAT!"); break;
            default: say(f.key, "masaya", "OO NAMAN, {name}! SASAMA AKO, MASAYA 'YAN!"); break;
        }
        invited[fi] = true;
        final int cnt = inviteCount();
        if (cnt >= 5) { say("", "", "Pumayag ang lahat ng kalaro! Magkita-kita kayo sa GUBAT, sa hilagang-silangan ng Barangay May Bitaw."); }
        startTalk(() -> {
            banner("NAYAYAHANG SI " + f.name.toUpperCase() + "! " + cnt + "/5");
            if (cnt >= 5) { jungleReady = true; audio.play("win"); burst(me.x, me.y - 20, 30, YELLOW, WH, LIME, PINKC); }
        });
    }

    void startJungleEvent() {
        jgPhase = 1; jgT = 0; jungleActive = true; jgFound = 0; jgTagged = 0;
        List<Integer> sp = new ArrayList<>();
        for (int i = 0; i < Maps2.JUNGLE_HIDE.length; i++) sp.add(i);
        Collections.shuffle(sp, rnd);
        for (int i = 0; i < 5; i++) {
            jgHidden[i] = false; jgFoundF[i] = false; jgTag[i] = false; jgSpot[i] = sp.get(i);
            Friend f = friends[i]; f.mapId = "jungle"; f.x = 940 + i * 34; f.y = 880 + (i % 2) * 28; f.dir = 0; f.moving = false; f.anger = 0;
        }
        lines = new ArrayList<>();
        say("kyle", "masaya", "WOW, NANDITO NA LAHAT! TARA, MAGTAGUAN AT TAYA-TAYAAN TAYO DITO SA GUBAT!");
        say("khate", "masaya", "AKO ANG PINAKAMAHUSAY MAGTAGO! HINDI MO AKO MAHAHANAP!");
        say("joem", "masaya", "HINDI KO ALAM KUNG SAAN AKO TATAGO, PERO SIGURADONG HINDI MO AKO MAKIKITA!");
        say("cess", "masaya", "HUWAG KANG SISILIP HA, {name}!");
        say("jose", "masaya", "BILANGIN MO MUNA HANGGANG DALAWAMPU, PARE!");
        say("player", "masaya", "SIGE! PIPIKIT NA AKO! ISA... DALAWA... TATLO...");
        startTalk(() -> { jgT = 0; banner("TAGUAN! BILANGIN HANGGANG 20!"); });
    }

    void updateJungle() {
        if (!jungleActive) return;
        if (jgPhase == 1 && state == State.WORLD) {
            jgT++;
            int cnt = jgT / 22;
            if (jgT % 22 == 1 && cnt < 20) { spawnText(String.valueOf(cnt + 1), me.x - 4, me.y - 82, 0, -0.4, 40, 3, YELLOW); audio.play("blip"); }
            for (int i = 0; i < 5; i++) {
                Friend f = friends[i]; int[] sp = Maps2.JUNGLE_HIDE[jgSpot[i]];
                double tx = sp[0], ty = sp[1] + 16, dx = tx - f.x, dy = ty - f.y, d = Math.hypot(dx, dy);
                if (d > 3) { f.x += dx / d * 2.3; f.y += dy / d * 2.3; f.moving = true; f.walk += 0.3; f.dir = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 3 : 2) : (dy > 0 ? 0 : 1); }
                else f.moving = false;
            }
            if (jgT >= 20 * 22) {
                for (int i = 0; i < 5; i++) { int[] sp = Maps2.JUNGLE_HIDE[jgSpot[i]]; friends[i].x = sp[0]; friends[i].y = sp[1] + 16; friends[i].moving = false; jgHidden[i] = true; }
                jgPhase = 2; jgTime = 60 * 150; audio.play("ding"); banner("HANAPIN SILA! 5 ANG NAGTATAGO");
            }
        } else if (jgPhase == 2 && state == State.WORLD) {
            jgTime--;
            double best = 1e9;
            for (int i = 0; i < 5; i++) {
                if (!jgHidden[i]) continue;
                int[] sp = Maps2.JUNGLE_HIDE[jgSpot[i]];
                double d = Math.hypot(sp[0] - me.x, sp[1] - me.y); best = Math.min(best, d);
                if (d < 170 && frame % 28 == i * 5) spawn(sp[0] + rnd.nextInt(14) - 7, sp[1] - 8, (rnd.nextDouble() - 0.5) * 0.6, -0.5, 0.03, 30, 2, new Color(0x4aa347));
            }
            jgHint = best < 80 ? "MAINIT NA MAINIT!" : (best < 190 ? "MAINIT!" : (best < 380 ? "MALAMIG" : "MALAMIG NA MALAMIG"));
            if (jgTime <= 0) {
                for (int i = 0; i < 5; i++) jgHidden[i] = false;
                lines = new ArrayList<>();
                say("kyle", "masaya", "HAHAHA! HINDI MO KAMI NAHANAP LAHAT! LABAS NA KAMI!");
                startTalk(() -> startTag());
            }
        } else if (jgPhase == 3 && state == State.WORLD) {
            jgTime--;
            for (int i = 0; i < 5; i++) {
                if (jgTag[i]) continue;
                Friend f = friends[i];
                double dx = f.x - me.x, dy = f.y - me.y, d = Math.hypot(dx, dy) + 1e-6;
                if (d < 16) { tagFriend(i); continue; }
                double s = 1.3 + 0.12 * f.skill + (d < 90 ? 0.35 : 0);
                double ax = dx / d, ay = dy / d;
                if (d > 240) { ax = Math.sin(frame * 0.02 + i); ay = Math.cos(frame * 0.017 + i * 2); s = 0.7; }
                else { ax += Math.sin(frame * 0.05 + i * 3) * 0.5; ay += Math.cos(frame * 0.045 + i) * 0.5; }
                double l = Math.hypot(ax, ay) + 1e-6; ax /= l; ay /= l;
                double nx = f.x + ax * s, ny = f.y + ay * s;
                if (!blocked(nx, f.y)) f.x = nx;
                if (!blocked(f.x, ny)) f.y = ny;
                f.moving = true; f.walk += 0.28; f.dir = Math.abs(ax) > Math.abs(ay) ? (ax > 0 ? 3 : 2) : (ay > 0 ? 0 : 1);
            }
            if (jgTagged >= 5 || jgTime <= 0) endJungle();
        }
    }

    void searchSpot(String id) {
        int idx = Integer.parseInt(id.substring(1));
        for (int i = 0; i < 5; i++) if (jgHidden[i] && jgSpot[i] == idx) { foundFriend(i); return; }
        spawnText("WALA DITO!", me.x - 22, me.y - 56, 0, -0.4, 40, 1, LGRAY); audio.play("back");
    }

    void foundFriend(final int i) {
        final Friend f = friends[i];
        jgHidden[i] = false; jgFoundF[i] = true; jgFound++; audio.play("coin");
        lines = new ArrayList<>();
        say(f.key, "masaya", pick("NAHANAP MO AKO! ANG GALING MO, {name}!", "AY! NAKITA MO AKO! HINDI KO INAASAHAN 'YAN!"));
        startTalk(() -> { banner("NAHANAP SI " + f.name.toUpperCase() + "! " + jgFound + "/5"); if (jgFound >= 5) startTag(); });
    }

    void startTag() {
        jgPhase = 3; jgTime = 60 * 80;
        for (int i = 0; i < 5; i++) jgHidden[i] = false;
        lines = new ArrayList<>();
        say("kyle", "masaya", "TAYA-TAYAAN NAMAN! IKAW ANG TAYA, {name}! TAKBO, MGA KALARO!");
        say("player", "masaya", "HABULIN KO KAYO! HINDI KAYO MAKAKAWALA!");
        startTalk(() -> banner("TAYA-TAYAAN! HAWAKAN SILA! (SHIFT = TAKBO)"));
    }

    void tagFriend(int i) {
        Friend f = friends[i]; jgTag[i] = true; jgTagged++; f.moving = false; audio.play("coin");
        spawnText("TAYA!", f.x - 12, f.y - 62, 0, -0.5, 50, 2, YELLOW); burst(f.x, f.y - 20, 10, YELLOW, WH);
        voice.speak(f.key, "NATAYA MO AKO!");
        banner("NATAYA SI " + f.name.toUpperCase() + "! " + jgTagged + "/5");
    }

    void endJungle() {
        boolean all = jgTagged >= 5;
        jgPhase = 4; lines = new ArrayList<>();
        if (all) {
            say("kyle", "masaya", "NATAYA MO KAMING LAHAT! IKAW ANG PINAKAMAGALING NA TAYA!");
            say("khate", "masaya", "ANG BILIS MO NAMAN TUMAKBO!");
            say("cess", "masaya", "ANG SAYA NG LARO NATIN NGAYON!");
            say("joem", "masaya", "REMATCH BUKAS, HA!");
            say("jose", "masaya", "SALAMAT SA PAGYAYA, PARE!");
        } else {
            say("kyle", "masaya", "HAHAHA! HINDI MO NATAYA LAHAT! PERO MASAYA PA RIN!");
            say("jose", "masaya", "SA SUSUNOD NA LANG ULIT, PARE!");
        }
        say("player", "masaya", "SALAMAT, MGA KAIBIGAN! ANG SAYA NG TAGUAN AT TAYA-TAYAAN SA GUBAT!");
        startTalk(() -> {
            jungleDone = true; jungleActive = false; jgPhase = 0; sipag += 3; returnFriends();
            banner("NATAPOS ANG TAGUAN-TAYA! +3 SIPAG"); audio.play("win"); burst(me.x, me.y - 20, 36, YELLOW, WH, LIME, PINKC);
        });
    }

    void drawJungleHud(Graphics2D g) {
        if (!map.id.equals("jungle") || !jungleActive) return;
        if (jgPhase == 1) {
            int cnt = Math.min(20, jgT / 22 + 1);
            textC(g, "BILANG: " + cnt + " / 20", IW / 2, 90, 2, YELLOW);
        } else if (jgPhase == 2) {
            panel(g, IW / 2 - 110, 84, 220, 30, K, WH); panel(g, IW / 2 - 109, 85, 218, 28, NAVY, K);
            textC(g, "TAGUAN: NAHANAP " + jgFound + "/5   ORAS: " + (jgTime / 60), IW / 2, 90, 1, WH);
            Color hc = jgHint.startsWith("MAINIT NA") ? new Color(0xff5a4a) : (jgHint.startsWith("MAINIT") ? ORANGE : (jgHint.contains("NA MALAMIG") ? SKYB : CYAN));
            textC(g, jgHint, IW / 2, 102, 1, hc);
        } else if (jgPhase == 3) {
            panel(g, IW / 2 - 110, 84, 220, 22, K, WH); panel(g, IW / 2 - 109, 85, 218, 20, NAVY, K);
            textC(g, "TAYA-TAYAAN: " + jgTagged + "/5   ORAS: " + (jgTime / 60), IW / 2, 91, 1, WH);
        }
    }

    // ---------- boxing (Khate sa piso net)
    void bxStart() {
        bxPHp = 100; bxCHp = 100; bxPX = 190; bxCX = 450; bxT = 60 * 40; bxPCool = 0; bxCCool = 40; bxPAct = 0; bxCAct = 0; bxCWind = 0; bxCBlockT = 0; bxHitP = 0; bxHitC = 0; bxBlock = false;
    }

    void bxPunch() {
        if (curGame != 5 || gPause > 0 || gBanner > 0 || bxPCool > 0 || bxBlock) return;
        bxPAct = 12; bxPCool = 22; audio.play("whoosh");
    }

    void updBoxing() {
        if (gBanner > 0) return;
        int skill = curFriend.skill;
        bxBlock = held(KeyEvent.VK_DOWN, KeyEvent.VK_S);
        if (held(KeyEvent.VK_LEFT, KeyEvent.VK_A)) bxPX -= 1.9;
        if (held(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) bxPX += 1.9;
        bxPX = clamp(bxPX, 110, bxCX - 34);
        if (bxPCool > 0) bxPCool--;
        if (bxHitC > 0) bxHitC--;
        if (bxHitP > 0) bxHitP--;
        if (bxCBlockT > 0) bxCBlockT--;
        if (bxPAct > 0) {
            bxPAct--;
            if (bxPAct == 6 && bxCX - bxPX < 76) {
                int dmg = bxCBlockT > 0 ? 2 : 8; bxCHp -= dmg; bxHitC = 10; bxCX += bxCBlockT > 0 ? 3 : 10; shake = 5; audio.play("punch");
                burst(bxCX - 12, 250, 7, YELLOW, WH); spawnText(dmg > 3 ? "POW!" : "BLOK", bxCX - 14, 200, 0, -0.5, 30, 2, dmg > 3 ? ORANGE : LGRAY);
            }
        }
        if (bxCAct > 0) {
            bxCAct--;
            if (bxCAct == 7 && bxCX - bxPX < 80) {
                int dmg = bxBlock ? 2 : 8 + gRound; bxPHp -= dmg; bxHitP = 10; bxPX -= bxBlock ? 3 : 10; shake = 6; audio.play("punch");
                burst(bxPX + 12, 250, 7, new Color(0xff6b6b), WH); spawnText(dmg > 3 ? "AW!" : "BLOK", bxPX + 6, 200, 0, -0.5, 30, 2, dmg > 3 ? new Color(0xff6b6b) : LGRAY);
            }
        } else if (bxCWind > 0) {
            bxCWind--;
            if (bxCWind == 0) { bxCAct = 14; audio.play("whoosh"); }
        } else {
            double dist = bxCX - bxPX, aggr = 0.018 + 0.006 * gRound + 0.004 * skill;
            if (dist > 66) bxCX -= 1.5 + 0.12 * gRound; else if (dist < 44) bxCX += 1.3;
            if (bxCCool > 0) bxCCool--;
            else if (dist < 82 && rnd.nextDouble() < aggr * 3) { bxCWind = Math.max(8, 24 - gRound * 3 - skill); bxCCool = 34 + rnd.nextInt(30); }
            else if (rnd.nextDouble() < 0.006 + 0.002 * skill) bxCBlockT = 36;
        }
        bxCX = clamp(bxCX, bxPX + 34, 540);
        bxT--;
        if (gPause == 0) {
            if (bxCHp <= 0) { bxCHp = 0; setMsg("K.O.!", 85); roundClear(); }
            else if (bxPHp <= 0) { bxPHp = 0; setMsg("K.O.!", 85); loseLife(); }
            else if (bxT <= 0) { if (bxPHp >= bxCHp) { setMsg("TIME! PANALO KA!", 85); roundClear(); } else { setMsg("TIME! TALO KA!", 85); loseLife(); } }
        }
    }

    void boxer(Graphics2D g, int x, int gy, boolean faceRight, String key, Color trunks, Color glove, int act, int maxAct, boolean block, int hurt, String mood) {
        int sg = faceRight ? 1 : -1;
        rect(g, x - 9, gy - 6, 7, 6, K); rect(g, x + 2, gy - 6, 7, 6, K);
        rect(g, x - 8, gy - 22, 6, 17, SKIN); rect(g, x + 2, gy - 22, 6, 17, SKIN);
        rect(g, x - 10, gy - 30, 20, 10, trunks); rect(g, x - 10, gy - 30, 20, 2, Px.lt(trunks, 0.3));
        rect(g, x - 9, gy - 47, 18, 18, new Color(0xe9c9a4)); rect(g, x - 9, gy - 47, 18, 3, Px.lt(SKIN, 0.3)); rect(g, x - 9, gy - 29, 18, 1, SKIN_EDGE);
        int hy = gy - 66 + (hurt > 0 ? 2 : 0), hx = x - 8 - (hurt > 0 ? sg * 3 : 0);
        drawFace(g, key, hurt > 0 ? "gulat" : mood, hx, hy, 16);
        if (block) { Px.ball(g, x + sg * 8 - 5, gy - 62, 11, 11, glove); Px.ball(g, x + sg * 10 - 5, gy - 50, 11, 11, glove); }
        else {
            int ext = act > 0 ? (int) (30 * Math.sin(Math.PI * (1.0 - act / (double) maxAct))) : 0;
            rect(g, x + sg * 6, gy - 42, Math.max(3, 6 + ext) * sg < 0 ? 0 : 0, 0, glove);
            int armX = x + sg * (10 + ext);
            rect(g, Math.min(x + sg * 6, armX), gy - 43, Math.abs(armX - (x + sg * 6)) + 2, 5, new Color(0xe9c9a4));
            Px.ball(g, armX - 5 + (faceRight ? 4 : 0), gy - 46, 11, 11, glove);
            Px.ball(g, x - sg * 8 - 5, gy - 42, 10, 10, Px.dk(glove, 0.2));
        }
    }

    void drawBoxing(Graphics2D g) {
        g.drawImage(backdrop("pisonet"), 0, 0, null);
        g.setColor(new Color(6, 6, 20, 190)); g.fillRect(0, 0, IW, IH);
        box(g, 52, 70, 536, 274, new Color(0x2a2c3a), K); rect(g, 56, 74, 528, 4, new Color(0x4a4c5e));
        int sx = 70, sy = 82, sw = 500, sh = 240;
        Shape oc = g.getClip(); g.setClip(sx, sy, sw, sh);
        for (int i = 0; i < sh; i += 6) rect(g, sx, sy + i, sw, 6, lerpC(new Color(0x2b1b4e), new Color(0x5a2a6a), i / (double) sh));
        for (int i = 0; i < 42; i++) {
            int cx = sx + 6 + i * 12 + (i % 2) * 3, cy = sy + 46 + (hash(i, 4) % 10) + (((frame / 8 + i) % 7 == 0) ? -3 : 0);
            Px.ball(g, cx, cy, 9, 9, new Color(0x3a2a4a)); rect(g, cx - 1, cy + 8, 11, 16, new Color(0x2a1a3a));
        }
        rect(g, sx, sy + 156, sw, 84, new Color(0x6b4a2a));
        for (int i = 0; i < 84; i += 10) rect(g, sx, sy + 156 + i, sw, 1, new Color(0x4a3320));
        rect(g, sx, sy + 150, sw, 8, new Color(0x9a2a3a));
        for (int i = 0; i < 3; i++) { rect(g, sx, sy + 84 + i * 22, sw, 3, new Color(0xe8e8f0)); rect(g, sx, sy + 87 + i * 22, sw, 1, new Color(0x9a9aa8)); }
        rect(g, sx + 12, sy + 68, 8, 92, new Color(0x9a2a3a)); rect(g, sx + sw - 20, sy + 68, 8, 92, new Color(0x9a2a3a));
        int gy = sy + 214;
        Px.oval(g, (int) bxPX - 14, gy - 4, 30, 6, new Color(0, 0, 0, 80)); Px.oval(g, (int) bxCX - 14, gy - 4, 30, 6, new Color(0, 0, 0, 80));
        boxer(g, (int) bxPX, gy, true, "player", new Color(0x2b6fd1), new Color(0x3b8bff), bxPAct, 12, bxBlock, bxHitP, meMood.equals("normal") ? "masaya" : meMood);
        boxer(g, (int) bxCX, gy, false, curFriend.key, new Color(0xc9302c), new Color(0xff4a3a), bxCAct, 14, bxCBlockT > 0, bxHitC, "inis");
        if (bxCWind > 0 && (frame / 3) % 2 == 0) textC(g, "!", (int) bxCX, gy - 92, 2, new Color(0xff6b6b));
        rect(g, sx + 8, sy + 8, 196, 16, K); rect(g, sx + 10, sy + 10, 192, 12, DGRAY); rect(g, sx + 10, sy + 10, (int) (192 * Math.max(0, bxPHp) / 100.0), 12, new Color(0x3b8bff));
        rect(g, sx + sw - 204, sy + 8, 196, 16, K); rect(g, sx + sw - 202, sy + 10, 192, 12, DGRAY);
        int cw = (int) (192 * Math.max(0, bxCHp) / 100.0); rect(g, sx + sw - 10 - cw, sy + 10, cw, 12, new Color(0xff4a3a));
        text(g, playerName, sx + 12, sy + 27, 1, WH); String cn = curFriend.name.toUpperCase(); text(g, cn, sx + sw - 12 - textW(cn, 1), sy + 27, 1, WH);
        textC(g, "ROUND " + gRound + "/" + gRounds, sx + sw / 2, sy + 8, 1, YELLOW); textC(g, String.valueOf(Math.max(0, bxT / 60)), sx + sw / 2, sy + 20, 2, WH);
        if (gBanner > 0) textC(g, gBanner > 40 ? "ROUND " + gRound : "FIGHT!", sx + sw / 2, sy + 80, 3, new Color(0xffd35c));
        for (int y = sy; y < sy + sh; y += 2) { g.setColor(new Color(0, 0, 0, 55)); g.fillRect(sx, y, sw, 1); }
        g.setColor(new Color(255, 255, 255, 16)); g.fillPolygon(new int[]{sx, sx + 160, sx, sx}, new int[]{sy, sy, sy + 120, sy}, 4);
        for (int i = 0; i < 4; i++) { g.setColor(new Color(0, 0, 0, 46 - i * 10)); g.drawRect(sx + i, sy + i, sw - 2 * i, sh - 2 * i); }
        g.setClip(oc);
        box(g, 150, 326, 340, 22, new Color(0x3a3c4e), K);
        for (int i = 0; i < 22; i++) rect(g, 160 + i * 14, 331, 10, 6, i % 5 == 0 ? new Color(0x73eff7) : new Color(0xcfd2de));
        textC(g, "A/D LAKAD   SPACE SUNTOK   S/DOWN HARANG", IW / 2, 340, 1, new Color(0x6a6c7e));
    }

    // ---------- mga eksena ng gawain (animated)
    BufferedImage workBg(int kind) {
        String key = "w" + kind;
        BufferedImage im = bdCache.get(key);
        if (im != null) return im;
        im = new BufferedImage(IW, IH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        if (kind == 4) {
            for (int y = 0; y < IH; y++) rect(g, 0, y, IW, 1, lerpC(new Color(0xbfe4dc), new Color(0x8fc4bc), y / (double) IH));
            for (int x = 0; x < IW; x += 40) rect(g, x, 0, 1, 230, new Color(0x7fb4ac));
            for (int y = 0; y < 230; y += 40) rect(g, 0, y, IW, 1, new Color(0x7fb4ac));
            box(g, 230, 40, 180, 120, new Color(0xe8f6ff), DBROWN); rect(g, 232, 42, 176, 116, new Color(0xa8dcff)); rect(g, 318, 42, 4, 116, DBROWN); rect(g, 232, 98, 176, 4, DBROWN);
            rect(g, 220, 30, 200, 12, new Color(0xd9453b)); rect(g, 40, 120, 120, 6, new Color(0x9a7040)); for (int i = 0; i < 4; i++) Px.ball(g, 50 + i * 28, 100, 22, 20, new Color(0xf4f4f4));
            rect(g, 0, 250, IW, 110, new Color(0x7a5a38)); for (int i = 0; i < IW; i += 24) rect(g, i, 250, 2, 110, new Color(0x5a4228)); rect(g, 0, 244, IW, 8, new Color(0xb08a58));
        } else {
            for (int y = 0; y < 170; y++) rect(g, 0, y, IW, 1, lerpC(new Color(0x7fc8ff), new Color(0xdff4ff), y / 170.0));
            Px.ball(g, 520, 30, 40, 40, new Color(0xfff2a0));
            for (int i = 0; i < 8; i++) { Px.ball(g, 20 + i * 90 + (i % 2) * 30, 110 + (i % 3) * 8, 70, 60, new Color(0x3f9a4a)); rect(g, 52 + i * 90 + (i % 2) * 30, 150, 8, 26, new Color(0x6a4a2a)); }
            for (int y = 160; y < IH; y += 4) for (int x = 0; x < IW; x += 4) {
                double n = Px.noise(x / 22.0 + kind, y / 22.0);
                boolean dirt = y > 215 && kind != 3;
                rect(g, x, y, 4, 4, dirt ? lerpC(new Color(0xb48a54), new Color(0xd2aa72), n) : lerpC(new Color(0x3f9a4a), new Color(0x6fc04f), n));
            }
            if (kind != 3) { for (int x = 0; x < IW; x += 18) { Px.box(g, x, 168, 12, 36, new Color(0xc9a24f), DBROWN); } rect(g, 0, 180, IW, 4, DBROWN); rect(g, 0, 196, IW, 4, DBROWN); }
        }
        if (kind == 1) {   // poso at bomba
            Px.box(g, 380, 250, 90, 90, new Color(0x7a8494), K); for (int i = 0; i < 90; i += 18) rect(g, 380, 250 + i, 90, 1, new Color(0x5a6474));
            rect(g, 418, 120, 14, 130, new Color(0x4a4a58)); rect(g, 418, 120, 4, 130, LGRAY); rect(g, 410, 116, 30, 10, new Color(0x4a4a58)); rect(g, 440, 134, 40, 10, new Color(0x4a4a58)); rect(g, 478, 134, 8, 18, new Color(0x4a4a58));
        }
        if (kind == 2) {   // kulungan ng manok
            Px.box(g, 470, 90, 150, 110, new Color(0xb89a52), DBROWN); for (int i = 0; i < 12; i++) rect(g, 474 + i * 12, 94, 2, 102, new Color(0x8a6a34));
            rect(g, 462, 76, 166, 18, new Color(0xc9a24f)); rect(g, 462, 90, 166, 4, new Color(0x7a5a20)); rect(g, 520, 140, 50, 56, new Color(0x2a2230));
        }
        if (kind == 3) {   // mga poste ng sampayan
            rect(g, 30, 60, 10, 270, DBROWN); rect(g, 600, 60, 10, 270, DBROWN);
            rect(g, 40, 118, 560, 2, new Color(0xe8e8f0)); rect(g, 40, 178, 560, 2, new Color(0xe8e8f0));
        }
        g.dispose(); bdCache.put(key, im); return im;
    }

    void workUi(Graphics2D g, String title) {
        rect(g, 0, 0, IW, 18, K); textC(g, title, IW / 2, 5, 1, YELLOW);
        double pr = clamp(workProg / (double) workNeed, 0, 1);
        Px.frame(g, 110, 330, 420, 24, new Color(0x151a38), YELLOW);
        rect(g, 122, 340, 396, 6, DGRAY); rect(g, 122, 340, (int) (396 * pr), 6, pr > 0.8 ? LIME : YELLOW);
        textC(g, (frame / 14) % 2 == 0 ? "PINDUTIN ANG  E  /  SPACE!" : "DALI! DALI!", IW / 2, 320, 1, WH);
    }

    void drawWorkScene(Graphics2D g) {
        switch (workKind) {
            case 0: wsSweep(g); break;
            case 1: wsWater(g); break;
            case 2: wsFeed(g); break;
            case 3: wsLaundry(g); break;
            default: wsDishes(g); break;
        }
        drawParts(g);
        workUi(g, workLabel);
    }

    void wsSweep(Graphics2D g) {
        g.drawImage(workBg(0), 0, 0, null);
        double pr = clamp(workProg / (double) workNeed, 0, 1);
        int[][] piles = {{330, 290}, {400, 312}, {470, 286}, {540, 306}, {600, 290}};
        for (int i = 0; i < piles.length; i++) {
            int n = (int) (30 * clamp(1 - pr * 1.2 + i * 0.04, 0, 1));
            for (int k = 0; k < n; k++) {
                int lx = piles[i][0] + (hash(k, i) % 40) - 20, ly = piles[i][1] + (hash(k, i + 9) % 12) - 6;
                rect(g, lx, ly, 5, 3, k % 3 == 0 ? new Color(0xb8862a) : (k % 3 == 1 ? new Color(0x8a6a20) : new Color(0xc9a24f)));
            }
        }
        double sw = Math.sin(workAnim * 1.9);
        int px = 190, py = 346;
        Px.oval(g, px - 40, py - 8, 80, 14, new Color(0, 0, 0, 60));
        Art.zoom(g, Art.look("player"), px, py, 3, 4, "masaya", null, frame, (int) (workAnim * 2) & 3);
        AffineTransform o = g.getTransform();
        g.translate(px + 44, py - 74); g.rotate(sw * 0.5 + 0.55);
        rect(g, -2, -90, 4, 130, DBROWN); rect(g, -2, -90, 1, 130, new Color(0x9a7a50));
        g.setColor(new Color(0xd9b84a)); g.fillPolygon(new int[]{-16, 16, 9, -9}, new int[]{40, 40, 82, 82}, 4);
        for (int i = -12; i <= 12; i += 4) rect(g, i, 44, 1, 36, new Color(0xa88a30));
        g.setTransform(o);
    }

    void wsWater(Graphics2D g) {
        g.drawImage(workBg(1), 0, 0, null);
        double pr = clamp(workProg / (double) workNeed, 0, 1);
        double hs = Math.sin(workAnim * 2.4);
        AffineTransform o = g.getTransform();
        g.translate(426, 126); g.rotate(-0.5 + hs * 0.35);
        rect(g, -70, -4, 76, 8, new Color(0x6a6a7a)); rect(g, -70, -4, 76, 2, LGRAY);
        g.setTransform(o);
        boolean flow = workIdle < 20;
        if (flow) { for (int i = 0; i < 5; i++) { int yy = 152 + i * 28 + (frame * 5) % 28; if (yy < 292) rect(g, 479, yy, 3, 14, new Color(0x6fc4ff)); } }
        Px.box(g, 452, 288, 66, 54, new Color(0x9a7040), DBROWN);
        rect(g, 456, 292 + (int) (46 * (1 - pr)), 58, (int) (46 * pr), new Color(0x3fa6f0));
        rect(g, 450, 284, 70, 6, new Color(0x7a5028));
        int px = 270, py = 350;
        Px.oval(g, px - 40, py - 8, 80, 14, new Color(0, 0, 0, 60));
        Art.zoom(g, Art.look("player"), px, py, 3, 4, "masaya", null, frame, (int) (workAnim * 1.5) & 3);
        if (flow && frame % 3 == 0) spawn(480 + rnd.nextInt(8), 296, (rnd.nextDouble() - 0.5), -0.8, 0.07, 18, 2, new Color(0x9fdcff));
    }

    void wsFeed(Graphics2D g) {
        g.drawImage(workBg(2), 0, 0, null);
        for (int i = 0; i < 8; i++) {
            if (chT[i] == 0 && chX[i] == 0) { chX[i] = 300 + hash(i, 5) % 220; chY[i] = 270 + hash(i, 6) % 46; chT[i] = 1; }
            double tx = wsTargetX() + (i - 4) * 14, ty = 296 + (i % 3) * 12;
            double dx = tx - chX[i], dy = ty - chY[i], d = Math.hypot(dx, dy);
            boolean mv = d > 6;
            if (mv) { chX[i] += dx / d * 1.6; chY[i] += dy / d * 0.8; }
        }
        Integer[] ord = {0, 1, 2, 3, 4, 5, 6, 7};
        Arrays.sort(ord, (a, b) -> Double.compare(chY[a], chY[b]));
        for (int i : ord) {
            AffineTransform o = g.getTransform();
            g.translate(chX[i], chY[i]); g.scale(2.6, 2.6);
            Art.chicken(g, 0, 0, frame + i * 13, true, i == 7);
            g.setTransform(o);
        }
        int px = 150, py = 350;
        Px.oval(g, px - 40, py - 8, 80, 14, new Color(0, 0, 0, 60));
        Art.zoom(g, Art.look("player"), px, py, 3, 4, "masaya", null, frame, 0);
        rect(g, px + 40, py - 96, 30, 22, new Color(0xc9a24f)); rect(g, px + 42, py - 100, 26, 6, new Color(0xe8c870)); rect(g, px + 44, py - 98, 22, 2, new Color(0xf2dc7a));
    }

    double wsTx = 380;
    double wsTargetX() { return wsTx; }

    void wsLaundry(Graphics2D g) {
        g.drawImage(workBg(3), 0, 0, null);
        int hung = (int) workProg;
        Color[] cols = {new Color(0xd24a3a), new Color(0x3b8bff), new Color(0xf2c94c), new Color(0x4aa347), new Color(0xff77a8), new Color(0xf4f4f4)};
        for (int i = 0; i < hung && i < 24; i++) {
            int line = i % 2, slot = i / 2, x = 60 + slot * 44, y = line == 0 ? 120 : 180;
            double sway = Math.sin(frame * 0.05 + i) * 2;
            Color c = cols[i % cols.length];
            if (i % 3 == 0) { rect(g, x, y, 24, 32, c); rect(g, x - 8, y, 10, 14, c); rect(g, x + 22, y, 10, 14, c); rect(g, x, y, 24, 3, Px.lt(c, 0.4)); }
            else if (i % 3 == 1) { rect(g, x + (int) sway, y, 12, 30, new Color(0x3a4a8a)); rect(g, x + 14 + (int) sway, y, 12, 30, new Color(0x3a4a8a)); rect(g, x, y, 26, 4, new Color(0x2a3a7a)); }
            else { rect(g, x - 2 + (int) sway, y, 30, 22, c); rect(g, x - 2, y + 18, 30, 3, Px.dk(c, 0.2)); }
            rect(g, x + 10, y - 3, 3, 5, new Color(0xc9a24f));
        }
        box(g, 70, 300, 96, 46, new Color(0xb89a52), DBROWN);
        for (int k = 0; k < Math.max(0, 6 - hung / 4); k++) rect(g, 76 + k * 14, 294 - k % 2 * 4, 20, 10, cols[k % cols.length]);
        int px = 330, py = 356;
        Px.oval(g, px - 40, py - 8, 80, 14, new Color(0, 0, 0, 60));
        Art.zoom(g, Art.look("player"), px, py, 1, 4, "masaya", null, frame, 0);
        if (workIdle < 12) { double u = (workIdle / 12.0); rect(g, 300 + (int) (u * 40), 250 - (int) (u * 80), 22, 14, cols[hung % cols.length]); }
    }

    void wsDishes(Graphics2D g) {
        g.drawImage(workBg(4), 0, 0, null);
        double pr = clamp(workProg / (double) workNeed, 0, 1);
        Px.box(g, 190, 214, 260, 60, new Color(0xdfe6ee), GRAY);
        rect(g, 200, 222, 240, 44, new Color(0x9fd8f8)); rect(g, 200, 222, 240, 5, new Color(0xc8ecff));
        for (int i = 0; i < 9; i++) { int bx = 210 + (hash(i, 3) % 220), by = 224 + (hash(i, 7) % 34) + (int) (Math.sin(frame * 0.07 + i) * 2); Px.ball(g, bx, by, 9, 9, new Color(255, 255, 255, 200)); }
        int stack = Math.max(0, workNeed - (int) workProg);
        for (int i = 0; i < Math.min(8, stack); i++) { rect(g, 52, 232 - i * 5, 96, 6, new Color(0xf4f4f4)); rect(g, 52, 235 - i * 5, 96, 2, new Color(0x9ab0c8)); }
        int dry = Math.min(8, (int) workProg);
        for (int i = 0; i < dry; i++) { rect(g, 478 + (i % 4) * 26, 194 + (i / 4) * 20, 6, 38, new Color(0xf4f4f4)); }
        rect(g, 470, 232, 118, 6, new Color(0x9a7040));
        int px = 320, py = 360;
        Art.zoom(g, Art.look("player"), px, py, 0, 4, "masaya", pixelFace("player", "masaya", 128), frame, 0);
        box(g, 0, 270, IW, 90, new Color(0x8a6a44), DBROWN); rect(g, 0, 270, IW, 8, new Color(0xc9a878));
        Px.box(g, 190, 252, 260, 30, new Color(0xdfe6ee), GRAY); rect(g, 200, 258, 240, 12, new Color(0x9fd8f8));
        double sc = Math.sin(workAnim * 2.6) * 18;
        rect(g, 300 + (int) sc, 244, 34, 12, new Color(0xf2c94c)); rect(g, 300 + (int) sc, 244, 34, 3, new Color(0x4aa347));
        rect(g, 280 + (int) (sc * 0.4), 232, 56, 8, new Color(0xf4f4f4));
    }

    void workFx() {
        workAnim += 1;
        switch (workKind) {
            case 0: for (int i = 0; i < 5; i++) spawn(330 + rnd.nextInt(260), 296 + rnd.nextInt(10), 1.0 + rnd.nextDouble() * 1.4, -1.2 - rnd.nextDouble(), 0.07, 26, 3, rnd.nextBoolean() ? new Color(0xb8862a) : new Color(0xc9a24f)); audio.play("whoosh"); break;
            case 1: audio.play("splash"); for (int i = 0; i < 3; i++) spawn(482, 150, (rnd.nextDouble() - 0.5), 0.8, 0.09, 22, 2, new Color(0x6fc4ff)); break;
            case 2: wsTx = 280 + rnd.nextInt(220); audio.play("tusok"); for (int i = 0; i < 9; i++) spawn(230, 250, 1.4 + rnd.nextDouble() * 2.2, -2.4 - rnd.nextDouble() * 0.8, 0.13, 40, 2, new Color(0xf2dc7a)); break;
            case 3: audio.play("whoosh"); for (int i = 0; i < 3; i++) spawn(300 + rnd.nextInt(60), 240, (rnd.nextDouble() - 0.5), -0.6, 0.02, 24, 2, WH); break;
            default: audio.play("scrub"); for (int i = 0; i < 5; i++) spawn(220 + rnd.nextInt(200), 240, (rnd.nextDouble() - 0.5) * 0.6, -0.8, -0.01, 34, 3, new Color(255, 255, 255, 220)); break;
        }
    }

    // ---------- palo hanger
    void updateHanger() {
        atkT++;
        if (atkT == 1) audio.play("alert");
        if (atkT == 40) spawnText("HOY!!!", 330, 150, 0, -0.2, 70, 3, new Color(0xff6b6b));
        int[] hits = {110, 165, 220};
        for (int h : hits) if (atkT == h) {
            audio.play("pak"); audio.play("hit"); shake = 18; flash = 5;
            spawnText("PAK!", 180 + rnd.nextInt(40), 250, (rnd.nextDouble() - 0.5), -0.6, 40, 3, new Color(0xffd35c));
            burst(200, 280, 14, YELLOW, WH, new Color(0xff6b6b));
        }
        if (atkT == 125 || atkT == 180) spawnText("ARAY!", 120 + rnd.nextInt(30), 230, 0, -0.5, 50, 2, new Color(0xff9a8a));
        if (atkT == 232) audio.play("angry");
        if (atkT >= 290) finishAttack();
    }

    void drawHangerProp(Graphics2D g, int x, int y, double ang) {
        AffineTransform o = g.getTransform();
        g.translate(x, y); g.rotate(ang);
        Color p = new Color(0xff77a8), d = new Color(0xc9487a);
        rect(g, -26, 10, 52, 5, p); rect(g, -26, 13, 52, 2, d);
        g.setColor(p); g.fillPolygon(new int[]{-26, 0, 26, 0}, new int[]{12, -10, 12, -2}, 4);
        g.setColor(d); g.drawLine(-26, 12, 0, -10); g.drawLine(26, 12, 0, -10);
        rect(g, -2, -22, 4, 14, p); rect(g, -2, -24, 8, 3, p); rect(g, 4, -24, 3, 7, p);
        g.setTransform(o);
    }

    void drawHanger(Graphics2D g) {
        g.drawImage(backdrop("house"), 0, 0, null);
        g.setColor(new Color(10, 12, 30, 70)); g.fillRect(0, 0, IW, IH);
        int t = atkT;
        double slide = easeOut(clamp(t / 40.0, 0, 1));
        int kx = (int) lerp(780, 470, slide);
        Art.zoom(g, Art.look("kim"), kx, 354, 2, 4, "galit", pixelFace("kim", "galit", 128), frame, 0);
        // dalawang sampal: itinataas, hinahampas
        int[] hits = {110, 165, 220};
        double u = 0;
        for (int h : hits) { if (t >= h - 20 && t < h) u = (t - (h - 20)) / 20.0; else if (t >= h && t < h + 14) u = 1 - (t - h) / 14.0; }
        double e = u * u;
        int hx = (int) lerp(kx - 60, 255, e), hy = (int) lerp(196, 318, e);
        double ang = lerp(-0.6, 1.2, e);
        if (t > 40) {
            drawHangerProp(g, hx, hy, ang);
            if (u > 0.35 && u < 0.97) for (int i = 1; i <= 4; i++) { g.setColor(new Color(255, 255, 255, 70 - i * 14)); g.drawLine(hx + i * 14, hy - i * 12, hx + i * 14 + 18, hy - i * 12 - 10); }
        }
        int hitShake = 0;
        for (int h : hits) if (t >= h && t < h + 10) hitShake = (int) ((10 - (t - h)) * 1.4 * Math.sin(t * 2.4));
        AffineTransform o = g.getTransform();
        g.translate(200 + hitShake, 440); g.rotate(-0.28);
        Art.zoom(g, Art.look("player"), 0, 0, 1, 5, "malungkot", null, frame, 0);
        g.setTransform(o);
        for (int h : hits) if (t >= h && t < h + 16) {
            double k = (t - h) / 16.0;
            for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; int r = (int) (10 + k * 30); rect(g, 214 + (int) (Math.cos(a) * r), 300 + (int) (Math.sin(a) * r), 4, 4, new Color(255, 230, 120, (int) (255 * (1 - k)))); }
        }
        if (t > 50 && t < 105 && (t / 6) % 2 == 0) textC(g, "PALO HANGER!", IW / 2, 40, 3, new Color(0xff5a4a));
        if (t >= 232) textC(g, "SA SUSUNOD, SUMUNOD KA AGAD!", IW / 2, 40, 2, WH);
        drawParts(g);
    }

    // ---------- mapa (minimap at malaking mapa)
    BufferedImage miniOf(Maps.GameMap m, int bw, int bh) {
        String key = m.id + bw + "x" + bh;
        BufferedImage im = miniCache.get(key);
        if (im != null) return im;
        double f = Math.min(bw / (double) m.w, bh / (double) m.h);
        int w = Math.max(1, (int) (m.w * f)), h = Math.max(1, (int) (m.h * f));
        Image sc = m.bg.getScaledInstance(w, h, Image.SCALE_AREA_AVERAGING);
        im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics(); g.drawImage(sc, 0, 0, null);
        g.setColor(new Color(0, 0, 0, 40)); g.fillRect(0, 0, w, h);
        g.dispose();
        miniCache.put(key, im);
        return im;
    }

    void mapMarkers(Graphics2D g, int ox, int oy, double f, int dot) {
        for (Maps.Exit e : map.exits) { rect(g, ox + (int) ((e.r.x + e.r.width / 2.0) * f) - 1, oy + (int) ((e.r.y + e.r.height / 2.0) * f) - 1, dot, dot, CYAN); }
        for (Npc n : npcs) if (n.mapId.equals(map.id)) rect(g, ox + (int) (n.x * f), oy + (int) (n.y * f), dot - 1, dot - 1, new Color(0xe8e8f0));
        for (Friend fr : friends) if (fr.mapId.equals(map.id) && !(jungleActive && jgHidden[friendIdx(fr)])) rect(g, ox + (int) (fr.x * f) - 1, oy + (int) (fr.y * f) - 1, dot, dot, beaten[friendIdx(fr)] ? LIME : PINKC);
        if (carabao != null && carabao.mapId.equals(map.id)) rect(g, ox + (int) (carabao.x * f) - 1, oy + (int) (carabao.y * f) - 1, dot, dot, ORANGE);
        for (Actor d : dogs) if (dogChase && d.mapId.equals(map.id)) rect(g, ox + (int) (d.x * f), oy + (int) (d.y * f), dot - 1, dot - 1, new Color(0xff4a3a));
        int[] mk = markerPos();
        if (mk != null && (frame / 10) % 2 == 0) { int mx = ox + (int) (mk[0] * f), my = oy + (int) ((mk[1] + 50) * f); rect(g, mx - 2, my - 2, dot + 2, dot + 2, YELLOW); rect(g, mx - 1, my - 1, dot, dot, RED); }
        if ((frame / 8) % 2 == 0) { rect(g, ox + (int) (me.x * f) - 2, oy + (int) (me.y * f) - 2, dot + 2, dot + 2, K); rect(g, ox + (int) (me.x * f) - 1, oy + (int) (me.y * f) - 1, dot, dot, WH); }
        else rect(g, ox + (int) (me.x * f) - 1, oy + (int) (me.y * f) - 1, dot, dot, YELLOW);
    }

    void drawMiniMap(Graphics2D g) {
        if (map.indoor && map.w <= IW) { }
        int bw = 138, bh = 80, x = IW - 144, y = 52;
        BufferedImage im = miniOf(map, bw, bh);
        double f = im.getWidth() / (double) map.w;
        int ix = x + 2 + (bw - im.getWidth()) / 2, iy = y + 11 + (bh - im.getHeight()) / 2;
        panel(g, x - 2, y - 2, bw + 8, bh + 16, K, WH); panel(g, x - 1, y - 1, bw + 6, bh + 14, NAVY, K);
        text(g, "MAPA", x + 3, y + 2, 1, YELLOW);
        text(g, "[N] BUO", x + bw - 38, y + 2, 1, LGRAY);
        g.drawImage(im, ix, iy, null);
        mapMarkers(g, ix, iy, f, 3);
        // lugar ng kamera
        g.setColor(new Color(255, 255, 255, 120)); g.drawRect(ix + (int) (camX * f), iy + (int) (camY * f), (int) (IW * f), (int) (IH * f));
    }

    String[][] mapLabels() {
        switch (map.id) {
            case "village": return new String[][]{{"BAHAY NI NANAY KIM", "254", "190"}, {"TINDAHAN NI REINA", "690", "240"}, {"PISO NET (KHATE)", "1088", "240"}, {"PLASA (JOEM)", "780", "600"},
                {"TUSOK-TUSOK", "1900", "500"}, {"KAPITBAHAY", "1800", "340"}, {"BAKURAN NG ASO", "540", "1060"}, {"BEACH (CESS)", "2640", "400"}, {"BUKID (KYLE)", "254", "1540"}, {"SAPA (JOSE)", "700", "1540"}, {"GUBAT", "2500", "100"}};
            case "bukid": return new String[][]{{"BAHAY NI LOLA KIM", "220", "40"}, {"KURAL", "250", "400"}, {"PUTIKAN", "1430", "1000"}, {"KYLE", "1000", "620"}};
            case "sapa": return new String[][]{{"TULAY", "900", "380"}, {"JOSE", "870", "380"}};
            case "jungle": return new String[][]{{"TAGUAN", "1000", "880"}, {"LABAS", "1000", "1240"}};
            default: return new String[0][];
        }
    }

    void drawBigMap(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 205)); g.fillRect(0, 0, IW, IH);
        int bw = IW - 60, bh = IH - 70;
        BufferedImage im = miniOf(map, bw, bh);
        double f = im.getWidth() / (double) map.w;
        int ix = (IW - im.getWidth()) / 2, iy = 40 + (bh - im.getHeight()) / 2;
        Px.frame(g, ix - 4, iy - 4, im.getWidth() + 8, im.getHeight() + 8, NAVY, YELLOW);
        g.drawImage(im, ix, iy, null);
        mapMarkers(g, ix, iy, f, 5);
        for (String[] l : mapLabels()) {
            int lx = ix + (int) (Integer.parseInt(l[1]) * f), ly = iy + (int) (Integer.parseInt(l[2]) * f);
            int w = textW(l[0], 1) + 6; lx = (int) clamp(lx - w / 2, ix, ix + im.getWidth() - w);
            rect(g, lx, ly - 2, w, 11, new Color(0, 0, 0, 170)); text(g, l[0], lx + 3, ly + 1, 1, WH);
        }
        textC(g, map.name + "  -  MAPA", IW / 2, 12, 2, YELLOW);
        textC(g, "PUTI = IKAW   PINK = KALARO   DILAW/PULA = LAYUNIN   CYAN = DAAN PALABAS   [N] / [ESC] ISARA", IW / 2, IH - 16, 1, LGRAY);
    }

    int[] extraMarker() {
        if (task != null || callPending) return null;
        if (carabaoQuest == 1 && carabao != null && carabao.mapId.equals(map.id)) return new int[]{(int) carabao.x, (int) carabao.y - 52};
        if (carabaoQuest == 2 && map.id.equals("bukid")) { int[] s = map.spot.get("kural"); return new int[]{s[0], s[1] - 52}; }
        if (level == 1) {
            if (map.id.equals("village")) { int[] d = map.spot.get("door"); return new int[]{d[0], d[1] - 40}; }
            if (map.id.equals("house")) return new int[]{(int) kim.x, (int) kim.y - 56};
        } else if (level == 2) {
            if (map.id.equals("village")) return new int[]{(int) friends[1].x, (int) friends[1].y - 56};
            if (!map.exits.isEmpty()) { Maps.Exit e = map.exits.get(0); return new int[]{e.r.x + e.r.width / 2, e.r.y - 30}; }
        } else if (level == 3) {
            if (map.id.equals("village")) return new int[]{1102, 210};
            if (map.id.equals("pisonet")) return new int[]{(int) friends[0].x, (int) friends[0].y - 56};
            if (!map.exits.isEmpty()) { Maps.Exit e = map.exits.get(0); return new int[]{e.r.x + e.r.width / 2, e.r.y - 30}; }
        }
        if (jungleReady && !jungleDone && jgPhase == 0) {
            if (map.id.equals("village")) return new int[]{2496, 50};
            if (!map.exits.isEmpty()) { Maps.Exit e = map.exits.get(0); return new int[]{e.r.x + e.r.width / 2, e.r.y - 30}; }
        }
        return null;
    }

    String ambientFor() {
        if (state == State.INTRO || state == State.NAME || state == State.ENDING || talkOverGame || state == State.GAME) return "";
        switch (map.id) { case "beach": return "ocean"; case "sapa": return "stream"; case "jungle": case "bukid": return "birds"; default: return ""; }
    }

    void drawAmbient(Graphics2D g, int cx, int cy) {
        if (map.indoor || map.id.equals("beach")) return;
        for (int i = 0; i < 7; i++) {
            double bx = cx + (hash(i, 31) % (IW + 80)) - 40 + Math.sin(frame * 0.017 + i * 2.3) * 60, by = cy + (hash(i, 33) % IH) + Math.cos(frame * 0.021 + i) * 40;
            int w = ((frame / 4 + i) % 2 == 0) ? 3 : 1;
            Color c = new Color[]{PINKC, YELLOW, SKYB, ORANGE, LIME}[i % 5];
            rect(g, (int) bx - w, (int) by, w, 2, c); rect(g, (int) bx + 1, (int) by, w, 2, c); rect(g, (int) bx, (int) by, 1, 2, K);
        }
        if (map.id.equals("jungle")) for (int i = 0; i < 10; i++) {
            double lx = cx + (hash(i, 41) % IW) + Math.sin(frame * 0.02 + i) * 14, ly = cy + ((hash(i, 43) % IH) + frame * (0.3 + (i % 3) * 0.12)) % IH;
            rect(g, (int) lx, (int) ly, 3, 2, i % 2 == 0 ? new Color(0x8aa83a) : new Color(0xc9a24f));
        }
    }

    void drawCartCounter(Graphics2D g) {
        Px.box(g, 14, 272, 440, 88, new Color(0xc9a24f), DBROWN); rect(g, 14, 272, 440, 6, new Color(0xe8c870));
        rect(g, 26, 248, 416, 26, new Color(0xcdeeff)); rect(g, 26, 248, 416, 4, WH);
        for (int i = 0; i < 14; i++) Px.ball(g, 36 + i * 29, 254, 16, 14, i % 2 == 0 ? new Color(0xd9a05a) : new Color(0xe8c070));
        text(g, "TUSOK-TUSOK", 130, 304, 3, new Color(0xd9453b));
        g.setColor(new Color(0xd9453b)); g.fillPolygon(new int[]{0, 470, 400, 60}, new int[]{70, 70, 14, 14}, 4);
        for (int i = 0; i < 6; i++) { g.setColor(i % 2 == 0 ? WH : new Color(0xd9453b)); g.fillPolygon(new int[]{i * 78, (i + 1) * 78, 60 + (i + 1) * 57, 60 + i * 57}, new int[]{70, 70, 14, 14}, 4); }
    }
}
