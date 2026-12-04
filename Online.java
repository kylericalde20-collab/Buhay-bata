import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CompletionStage;

/**
 * MALAYANG MUNDO (online) sa loob mismo ng laro: kubo sa puno (waiting room) -> 4 na kuta, agawan ng watawat, depensa.
 * Kumokonekta sa multiplayer/server.js (WebSocket) ng host sa parehong Wi-Fi / hotspot.
 */
final class Online {
    static final int T = 32, IW = 640, IH = 360, MAPW = 44, MAPH = 32;
    static final Color INK = new Color(0x2b160c), WH = new Color(0xfff4dc), YEL = new Color(0xf9b934), CYAN = new Color(0x2fd6c4);

    final BuhayBataVer2 gm;
    final String host; final int port;
    boolean finished;

    // ---- network
    private WebSocket ws; private CompletableFuture<Object> lastSend = CompletableFuture.completedFuture(null);
    private final ConcurrentLinkedQueue<String> inbox = new ConcurrentLinkedQueue<>();
    private final StringBuilder part = new StringBuilder();
    volatile boolean closed; volatile String err = "";
    int connT;

    // ---- world
    String phase = "conn";
    String[] rows; int[][] lands = new int[4][6];
    Color[] tc = {new Color(0xd93a2b), new Color(0x2d7be0), new Color(0x2f8f4e), new Color(0xf9b934)};
    String[] tn = {"KAMATIS", "DAGAT", "PALAY", "MANGGA"}, landN = {"KUTA KAMATIS", "KUTA DAGAT", "KUTA PALAY", "KUTA MANGGA"};
    int[] cost = {10, 15, 30};
    int myId = -1, myTeam, tm = -1, hn, win = 250;
    int[] sc = new int[4]; int[][] ln = new int[4][3];
    int winner = -1; List<Object> results = new ArrayList<>();
    final Map<Integer, P> ps = new HashMap<>();
    final Map<Integer, String[]> roster = new HashMap<>(); // id -> {name, ch, look}
    List<int[]> coins = new ArrayList<>(); List<int[]> structs = new ArrayList<>();
    int myCoins; double myTrap; boolean meOut; int meOutT;
    double mx, my; int mdir; boolean moved; int mwf;
    int ix, iy, sentIx = 9, sentIy = 9, sendT;
    int t, tagAnim, msgT; String msg = "";
    final List<Object[]> log = new ArrayList<>();   // {text, ticks, color}
    BufferedImage ground, tree, lobbyArt; boolean qr; Qr qrCode; String qrUrl = "";
    Rectangle bStart = new Rectangle(210, 322, 220, 28), bBack = new Rectangle(10, 326, 70, 24), bQr = new Rectangle(560, 326, 70, 24);

    static final class P { int id, team, flags, dir, out; double x, y, tx, ty; int wf; boolean mv; }

    Online(BuhayBataVer2 gm, String host, int port) {
        this.gm = gm; this.host = host; this.port = port;
        connect();
    }

    // =========================================================== network
    private void connect() {
        try {
            HttpClient.newHttpClient().newWebSocketBuilder().buildAsync(URI.create("ws://" + host + ":" + port + "/ws"), new WebSocket.Listener() {
                @Override public void onOpen(WebSocket w) {
                    ws = w; w.request(1);
                    Profile p = gm.login().profile;
                    String name = p != null && p.name != null ? p.name : "BATA", lk = p != null ? p.lookCode() : "";
                    send("{\"t\":\"join\",\"name\":\"" + Jx.esc(name) + "\",\"ch\":\"player\",\"team\":-1,\"lk\":\"" + lk + "\"}");
                }
                @Override public CompletionStage<?> onText(WebSocket w, CharSequence data, boolean last) {
                    part.append(data);
                    if (last) { inbox.add(part.toString()); part.setLength(0); }
                    w.request(1); return null;
                }
                @Override public CompletionStage<?> onClose(WebSocket w, int code, String reason) { closed = true; return null; }
                @Override public void onError(WebSocket w, Throwable e) { closed = true; if (err.isEmpty()) err = "NAWALA ANG KONEKSYON"; }
            }).exceptionally(e -> { closed = true; err = "HINDI MAKAKONEKTA SA HOST"; return null; });
        } catch (Exception e) { closed = true; err = "HINDI MAKAKONEKTA SA HOST"; }
    }

    private synchronized void send(String m) {
        lastSend = lastSend.handle((a, b) -> null).thenCompose(x -> ws == null ? CompletableFuture.completedFuture(null) : ws.sendText(m, true).thenApply(w -> (Object) null));
    }

    void close() {
        finished = true; closed = true;
        try { if (ws != null) ws.sendClose(WebSocket.NORMAL_CLOSURE, "bye"); } catch (Exception ignored) { }
    }

    // =========================================================== messages
    private void handle(String s) {
        Map<String, Object> m = Jx.M(Jx.parse(s)); String ty = Jx.S(m.get("t"));
        switch (ty) {
            case "full": err = "PUNO NA ANG LARO (12 MANLALARO)"; closed = true; break;
            case "w": {
                myId = Jx.I(m.get("id")); myTeam = Jx.I(m.get("team")); win = Jx.I(m.get("win"));
                rows = new String[MAPH]; List<Object> r = Jx.L(m.get("rows")); for (int i = 0; i < MAPH && i < r.size(); i++) rows[i] = Jx.S(r.get(i));
                List<Object> l = Jx.L(m.get("lands")); for (int i = 0; i < 4 && i < l.size(); i++) { Map<String, Object> o = Jx.M(l.get(i)); lands[i] = new int[]{Jx.I(o.get("x0")), Jx.I(o.get("y0")), Jx.I(o.get("x1")), Jx.I(o.get("y1")), Jx.I(o.get("fx")), Jx.I(o.get("fy"))}; }
                List<Object> tl = Jx.L(m.get("teams")); for (int i = 0; i < 4 && i < tl.size(); i++) { Map<String, Object> o = Jx.M(tl.get(i)); tn[i] = Jx.S(o.get("n")); landN[i] = Jx.S(o.get("land")).toUpperCase(); try { tc[i] = Color.decode(Jx.S(o.get("c"))); } catch (Exception ignored) { } }
                Map<String, Object> c = Jx.M(m.get("cost")); cost = new int[]{Jx.I(c.get("b")), Jx.I(c.get("t")), Jx.I(c.get("d"))};
                buildArt(); phase = Jx.S(m.get("ph")).isEmpty() ? "lobby" : Jx.S(m.get("ph"));
                break;
            }
            case "s": snap(m); break;
            case "ev": {
                String text = Jx.S(m.get("m")), snd = Jx.S(m.get("snd")); int c = Jx.I(m.get("c"));
                if (!text.isEmpty()) { log.add(new Object[]{text.toUpperCase(), 420, c >= 0 && c < 4 ? tc[c] : WH}); while (log.size() > 4) log.remove(0); }
                sfx(snd); break;
            }
            default: break;
        }
    }

    private void sfx(String s) {
        String n = null;
        switch (s) {
            case "tag": n = "punch"; break; case "hit": n = "hit"; break; case "coin": n = "coin"; break; case "build": n = "pop"; break; case "no": n = "back"; break;
            case "cap": n = "chime"; break; case "break": n = "hit"; break; case "trap": n = "alert"; break; case "bite": n = "bark"; break;
            case "join": n = "blip"; break; case "start": n = "start"; break; case "win": n = "win"; break; default: break;
        }
        if (n != null) gm.audio.play(n);
    }

    private void snap(Map<String, Object> m) {
        String oldPh = phase; phase = Jx.S(m.get("ph")); tm = Jx.I(m.get("tm")); hn = Jx.I(m.get("hn")); winner = Jx.I(m.get("w"));
        List<Object> sl = Jx.L(m.get("sc")); for (int i = 0; i < 4 && i < sl.size(); i++) sc[i] = Jx.I(sl.get(i));
        List<Object> ll = Jx.L(m.get("ln")); for (int i = 0; i < 4 && i < ll.size(); i++) { List<Object> a = Jx.L(ll.get(i)); ln[i] = new int[]{Jx.I(a.get(0)), Jx.I(a.get(1)), Jx.I(a.get(2))}; }
        coins = new ArrayList<>(); for (Object o : Jx.L(m.get("c"))) { List<Object> a = Jx.L(o); coins.add(new int[]{Jx.I(a.get(0)), Jx.I(a.get(1))}); }
        structs = new ArrayList<>(); for (Object o : Jx.L(m.get("st"))) { List<Object> a = Jx.L(o); structs.add(new int[]{Jx.I(a.get(0)), Jx.S(a.get(1)).charAt(0), Jx.I(a.get(2)), Jx.I(a.get(3)), Jx.I(a.get(4)), Jx.I(a.get(5))}); }
        Map<String, Object> me = Jx.M(m.get("me")); myCoins = Jx.I(me.get("co")); myTrap = Jx.D(me.get("tr"));
        if (m.containsKey("r")) { roster.clear(); for (Object o : Jx.L(m.get("r"))) { Map<String, Object> r = Jx.M(o); roster.put(Jx.I(r.get("id")), new String[]{Jx.S(r.get("n")), Jx.S(r.get("c")), Jx.S(r.get("k")), Jx.S(r.get("t")), Jx.S(r.get("tg")), Jx.S(r.get("cp"))}); } }
        if (m.containsKey("res")) results = Jx.L(m.get("res"));
        Set<Integer> seen = new HashSet<>();
        for (Object o : Jx.L(m.get("p"))) {
            List<Object> a = Jx.L(o); int id = Jx.I(a.get(0)); seen.add(id);
            P p = ps.computeIfAbsent(id, k -> { P q = new P(); q.id = k; q.x = Jx.I(a.get(1)); q.y = Jx.I(a.get(2)); return q; });
            p.tx = Jx.I(a.get(1)); p.ty = Jx.I(a.get(2)); p.dir = Jx.I(a.get(3)); p.team = Jx.I(a.get(4)); p.flags = Jx.I(a.get(5)); p.out = Jx.I(a.get(6));
            if (id == myId) {
                boolean out = (p.flags & 1) != 0;
                if (out || meOut || Math.hypot(p.tx - mx, p.ty - my) > 44 || !moved && Math.hypot(p.tx - mx, p.ty - my) > 2) { mx = p.tx; my = p.ty; }
                else { mx += (p.tx - mx) * .2; my += (p.ty - my) * .2; }
                meOut = out; meOutT = p.out; if (!"play".equals(phase)) meOut = false;
            }
        }
        ps.keySet().retainAll(seen);
        if (!oldPh.equals(phase) && "end".equals(phase)) { winner = Jx.I(m.get("w")); sfx("win"); }
    }

    // =========================================================== update
    void update() {
        t++;
        String s; while ((s = inbox.poll()) != null) handle(s);
        if (closed && inbox.isEmpty() && phase.equals("conn")) { connT++; if (connT > 240) close(); }
        if (closed && !phase.equals("conn")) { err = err.isEmpty() ? "NAWALA ANG KONEKSYON" : err; if (++connT > 200) close(); }
        if (!closed && phase.equals("conn") && ++connT > 900) { err = "WALANG SAGOT ANG HOST"; closed = true; }
        for (Iterator<Object[]> it = log.iterator(); it.hasNext(); ) { Object[] l = it.next(); l[1] = (Integer) l[1] - 1; if ((Integer) l[1] <= 0) it.remove(); }
        if (tagAnim > 0) tagAnim--;
        for (P p : ps.values()) {
            if (p.id == myId) continue;
            double dx = p.tx - p.x, dy = p.ty - p.y; p.mv = Math.abs(dx) + Math.abs(dy) > 0.6;
            p.x += dx * .3; p.y += dy * .3; if (p.mv && t % 7 == 0) p.wf = (p.wf + 1) % 4;
        }
        if (rows == null) return;
        boolean lobby = phase.equals("lobby"), play = phase.equals("play");
        if (!lobby && !play) return;
        // input
        int kx = (gm.down.contains(KeyEvent.VK_D) || gm.down.contains(KeyEvent.VK_RIGHT) ? 1 : 0) - (gm.down.contains(KeyEvent.VK_A) || gm.down.contains(KeyEvent.VK_LEFT) ? 1 : 0);
        int ky = (gm.down.contains(KeyEvent.VK_S) || gm.down.contains(KeyEvent.VK_DOWN) ? 1 : 0) - (gm.down.contains(KeyEvent.VK_W) || gm.down.contains(KeyEvent.VK_UP) ? 1 : 0);
        ix = kx; iy = ky;
        if (++sendT >= 15 || ix != sentIx || iy != sentIy) { sendT = 0; sentIx = ix; sentIy = iy; send("{\"t\":\"in\",\"x\":" + ix + ",\"y\":" + iy + "}"); }
        moved = false;
        if (meOut || myTrap > 0 || (ix == 0 && iy == 0)) { if (!(ix == 0 && iy == 0) && !meOut) { } return; }
        double l = Math.hypot(ix, iy), sp = 112.0 / 60.0, nx = mx + ix / l * sp, ny = my + iy / l * sp;
        if (!blocked(nx, my)) { mx = nx; moved = true; } if (!blocked(mx, ny)) { my = ny; moved = true; }
        mdir = Math.abs(ix) > Math.abs(iy) ? (ix > 0 ? 3 : 2) : (iy > 0 ? 0 : 1);
        if (moved && t % 7 == 0) mwf = (mwf + 1) % 4;
    }

    static final int[][] BENCH = {{90, 150, 215, 182}, {425, 150, 550, 182}};
    boolean blocked(double x, double y) {
        if (phase.equals("lobby")) {
            if (x - 7 < 70 || x + 7 > 570 || y - 4 < 160 || y + 8 > 380) return true;
            for (int[] b : BENCH) if (x + 7 > b[0] && x - 7 < b[2] && y + 8 > b[1] && y - 4 < b[3]) return true;
            return false;
        }
        int x0 = (int) Math.floor((x - 7) / T), x1 = (int) Math.floor((x + 7) / T), y0 = (int) Math.floor((y - 5) / T), y1 = (int) Math.floor((y + 9) / T);
        for (int ty = y0; ty <= y1; ty++) for (int tx = x0; tx <= x1; tx++) {
            if (tx < 0 || ty < 0 || tx >= MAPW || ty >= MAPH) return true;
            char c = rows[ty].charAt(tx); if (c == '#' || c == 'T' || c == '~') return true;
            for (int[] st : structs) if (st[1] == 'b' && st[5] != myTeam && st[2] == tx && st[3] == ty) return true;
        }
        return false;
    }

    // =========================================================== input
    void key(int k) {
        if (k == KeyEvent.VK_ESCAPE) { if (qr) qr = false; else { gm.audio.play("back"); close(); } return; }
        if (k == KeyEvent.VK_Q || k == KeyEvent.VK_F2) { toggleQr(); return; }
        if (phase.equals("lobby")) { if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER) start(); return; }
        if (!phase.equals("play")) return;
        if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_Z || k == KeyEvent.VK_J) { send("{\"t\":\"tag\"}"); tagAnim = 12; }
        else if (k == KeyEvent.VK_1) send("{\"t\":\"build\",\"k\":\"b\"}");
        else if (k == KeyEvent.VK_2) send("{\"t\":\"build\",\"k\":\"t\"}");
        else if (k == KeyEvent.VK_3) send("{\"t\":\"build\",\"k\":\"d\"}");
    }

    void click(Point p) {
        if (qr) { qr = false; return; }
        if (bBack.contains(p)) { gm.audio.play("back"); close(); return; }
        if (bQr.contains(p)) { toggleQr(); return; }
        if (phase.equals("lobby") && bStart.contains(p)) start();
    }

    void start() { if (tm < 0) send("{\"t\":\"start\"}"); }

    void toggleQr() {
        String h = host.equals("localhost") || host.equals("127.0.0.1") ? (LanGame.localIps().isEmpty() ? host : LanGame.localIps().get(0)) : host;
        qrUrl = "http://" + h + ":" + port + "/";
        try { qrCode = new Qr(qrUrl); qr = !qr; } catch (Exception e) { qr = false; }
    }

    // =========================================================== art
    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }

    private void buildArt() {
        ground = new BufferedImage(MAPW * T, MAPH * T, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = ground.createGraphics();
        Color[] gr = {new Color(0x5fae48), new Color(0x58a542)}, dirt = {new Color(0xd9b878), new Color(0xcfae6c)};
        for (int y = 0; y < MAPH; y++) for (int x = 0; x < MAPW; x++) {
            char c = rows[y].charAt(x); int px = x * T, py = y * T; double r = Px.rnd01(x, y);
            if (c == 'p') {
                Px.rect(g, px, py, T, T, dirt[(x + y) & 1]);
                for (int i = 0; i < 4; i++) Px.rect(g, px + (int) (Px.rnd01(x * 7 + i, y * 3) * 28), py + (int) (Px.rnd01(x * 5, y * 11 + i) * 28), 3, 2, new Color(0xbd9a58));
            } else if (c == 'f') {
                int li = landAt(x, y);
                Px.rect(g, px, py, T, T, ((x + y) & 1) == 0 ? new Color(0xc9b28a) : new Color(0xbfa77c));
                Px.rect(g, px, py, T, T, new Color(tc[Math.max(0, li)].getRed(), tc[Math.max(0, li)].getGreen(), tc[Math.max(0, li)].getBlue(), 50));
                Px.rect(g, px, py + T - 2, T, 2, new Color(0, 0, 0, 20)); Px.rect(g, px + T - 2, py, 2, T, new Color(0, 0, 0, 20));
            } else if (c == '#') {
                int li = Math.max(0, landAt(x, y));
                Px.rect(g, px, py, T, T, new Color(0x6c6f7c)); Px.rect(g, px, py, T, 12, new Color(0x8b8fa0)); Px.rect(g, px, py + 24, T, 8, new Color(0x51535f));
                Px.rect(g, px, py + 12, T, 2, new Color(0x51535f)); Px.rect(g, px + 16, py + 14, 2, 10, new Color(0x51535f)); Px.rect(g, px, py, T, 3, tc[li]);
            } else {
                Px.rect(g, px, py, T, T, gr[(x + y) & 1]);
                if (r < .35) { Px.rect(g, px + (int) (r * 80) % 26 + 2, py + (int) (r * 300) % 24 + 4, 2, 5, new Color(0x4b9438)); }
                if (r > .93) { Px.rect(g, px + 10, py + 12, 3, 3, WH); Px.rect(g, px + 11, py + 13, 1, 1, YEL); }
            }
        }
        for (int i = 0; i < 4; i++) for (int[] c : new int[][]{{lands[i][0], lands[i][1]}, {lands[i][2], lands[i][1]}, {lands[i][0], lands[i][3]}, {lands[i][2], lands[i][3]}}) {
            Px.rect(g, c[0] * T, c[1] * T, T, T, new Color(0x4a4c58)); Px.rect(g, c[0] * T + 4, c[1] * T + 4, T - 8, 8, tc[i]); Px.rect(g, c[0] * T + 12, c[1] * T + 18, 8, 10, INK);
        }
        g.dispose();
        tree = new BufferedImage(44, 56, BufferedImage.TYPE_INT_ARGB); Graphics2D tg = tree.createGraphics();
        tg.setColor(new Color(0, 0, 0, 56)); tg.fillOval(8, 45, 28, 10);
        Px.rect(tg, 18, 30, 8, 20, new Color(0x6b3f1d)); Px.rect(tg, 18, 30, 3, 20, new Color(0x8a5428));
        Px.oval(tg, 5, 5, 34, 34, new Color(0x2f7d3a)); Px.oval(tg, 7, 6, 22, 22, new Color(0x3f9a49)); Px.oval(tg, 10, 8, 10, 10, new Color(0x58b85d));
        for (int[] b : new int[][]{{28, 20}, {14, 26}, {24, 12}}) Px.rect(tg, b[0], b[1], 3, 3, new Color(0xe8473a));
        tg.dispose();
        lobbyArt = lobbyImage();
    }

    private int landAt(int x, int y) { for (int i = 0; i < 4; i++) if (x >= lands[i][0] && x <= lands[i][2] && y >= lands[i][1] && y <= lands[i][3]) return i; return -1; }

    /** KUBO SA PUNO - waiting room */
    private BufferedImage lobbyImage() {
        BufferedImage im = new BufferedImage(640, 430, BufferedImage.TYPE_INT_RGB); Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        Px.rect(g, 0, 0, 640, 430, new Color(0x05070d));
        for (int i = 0; i < 60; i++) Px.rect(g, (int) (Px.rnd01(i, 7) * 640), (int) (Px.rnd01(i, 13) * 120), 2, 2, new Color(0xcfd8ff));
        for (int i = 0; i < 26; i++) Px.oval(g, 10 + i * 25 - 34, 18 + (int) (Math.sin(i) * 14) - 34, 68 + (i % 3) * 16, 68 + (i % 3) * 16, i % 2 == 1 ? new Color(0x11301a) : new Color(0x0d2615));
        Px.rect(g, 255, 380, 130, 50, new Color(0x2a1a0e)); Px.rect(g, 255, 380, 20, 50, new Color(0x3b2514));
        g.setColor(new Color(0x2a1a0e)); g.fillPolygon(new int[]{0, 70, 70, 0}, new int[]{330, 300, 345, 380}, 4); g.fillPolygon(new int[]{640, 570, 570, 640}, new int[]{330, 300, 345, 380}, 4);
        for (int[] b : new int[][]{{20, 300}, {45, 330}, {12, 350}, {610, 300}, {590, 335}, {628, 355}}) Px.oval(g, b[0] - 24, b[1] - 24, 48, 48, new Color(0x17401f));
        g.setColor(new Color(0x6e4f22)); g.fillPolygon(new int[]{24, 320, 616, 580, 60}, new int[]{112, 6, 112, 118, 118}, 5);
        g.setColor(new Color(0x4f3715)); for (int i = 0; i < 22; i++) g.drawLine(30 + i * 27, 114, 320 + (i - 11) * 8, 14 + Math.abs(i - 11) * 3 / 2);
        for (int i = 0; i < 34; i++) Px.rect(g, 40 + i * 17, 112 + (i % 2) * 3, 12, 8, new Color(0x8a6430));
        Px.rect(g, 60, 118, 520, 6, new Color(0x3d2a12));
        for (int i = 0; i < 340; i += 17) Px.rect(g, 150 + i, 124, 17, 38, (i / 17) % 2 == 0 ? new Color(0xd9c27a) : new Color(0xcdb56b));
        Px.rect(g, 150, 124, 340, 5, new Color(0x8a6430));
        g.setColor(new Color(0xb79c55)); g.fillPolygon(new int[]{60, 150, 150, 60}, new int[]{126, 124, 162, 162}, 4); g.fillPolygon(new int[]{580, 490, 490, 580}, new int[]{126, 124, 162, 162}, 4);
        for (int x : new int[]{90, 520}) { Px.rect(g, x - 3, 130, 40, 28, INK); Px.rect(g, x, 133, 34, 22, new Color(0x0d1b4a)); Px.oval(g, x + 19, 136, 10, 10, WH); Px.rect(g, x + 15, 133, 3, 22, INK); }
        for (int x : new int[]{58, 148, 488, 578}) Px.rect(g, x, 118, 8, 262, new Color(0x5b3b1a));
        Px.rect(g, 288, 110, 64, 52, new Color(0x3b2514)); Px.rect(g, 292, 114, 56, 48, new Color(0x5b3b1a)); Px.rect(g, 295, 117, 24, 45, new Color(0x9b6a35)); Px.rect(g, 321, 117, 24, 45, new Color(0x9b6a35)); Px.rect(g, 319, 117, 2, 45, new Color(0x6e4620));
        for (int x : new int[]{299, 325}) for (int y = 124; y < 162; y += 10) Px.rect(g, x, y, 16, 2, new Color(0x7d5328));
        Px.rect(g, 300, 100, 40, 12, new Color(0x3d2a12)); Px.text(g, "HAGDAN", 304, 103, 1, WH);
        for (int x : new int[]{272, 368}) { Px.rect(g, x + 7, 124, 2, 10, new Color(0x5b3b1a)); Px.oval(g, x, 134, 16, 16, new Color(0xf2a32b)); Px.oval(g, x + 3, 137, 10, 10, new Color(0xffd86a)); Px.rect(g, x + 3, 134, 10, 3, new Color(0xc0392b)); }
        Px.rect(g, 240, 136, 30, 22, new Color(0x3b2514)); Px.rect(g, 243, 139, 24, 16, new Color(0x0f5d6e)); Px.rect(g, 247, 143, 16, 2, new Color(0x37d6c6)); Px.rect(g, 247, 148, 10, 2, new Color(0x37d6c6));
        for (int y = 162; y < 392; y += 18) { Px.rect(g, 62, y, 516, 18, ((y / 18) & 1) == 1 ? new Color(0xa97d46) : new Color(0x9e7340)); Px.rect(g, 62, y + 17, 516, 1, new Color(0x6e4a22)); }
        for (int y = 162; y < 392; y += 12) for (int x = 292; x < 348; x += 12) Px.rect(g, x, y, 12, 12, (((x - 292) / 12 + y / 12) & 1) == 1 ? new Color(0xd93a2b) : YEL);
        Px.rect(g, 290, 162, 2, 230, new Color(0x5b1d14)); Px.rect(g, 348, 162, 2, 230, new Color(0x5b1d14));
        for (int b0 : new int[]{90, 425}) {
            Px.rect(g, b0, 160, 125, 22, new Color(0x6b4a22)); Px.rect(g, b0, 160, 125, 5, new Color(0x8a6430));
            for (int i = 0; i < 5; i++) { int x = b0 + 6 + i * 24; Px.rect(g, x, 148, 18, 22, new Color(0x2f7d8a)); Px.rect(g, x + 2, 148, 14, 6, new Color(0x4aa5b3)); Px.rect(g, x, 164, 18, 6, new Color(0x245e68)); }
        }
        Px.rect(g, 62, 388, 516, 8, new Color(0x3b2514)); Px.rect(g, 62, 372, 516, 3, new Color(0xffd24a)); Px.rect(g, 62, 382, 516, 3, new Color(0xffd24a));
        for (int x = 62; x < 578; x += 86) Px.rect(g, x, 360, 6, 36, new Color(0x5b3b1a));
        for (int i = 0; i < 9; i++) { Px.oval(g, 60 + i * 62, 112, 20, 20, new Color(0x1d5a2b)); Px.oval(g, 73 + i * 62, 121, 14, 14, new Color(0x2f8f4e)); }
        g.dispose(); return im;
    }

    // =========================================================== draw
    private Art.Look lookOf(int id) {
        if (id == myId && gm.login().profile != null) return gm.login().profile.toLook();
        String[] r = roster.get(id);
        if (r != null) {
            if (!r[2].isEmpty()) { Art.Look l = Profile.lookFromCode(r[2]); if (l != null) return l; }
            Art.Look l = Art.LOOKS.get(r[1]); if (l != null && !r[1].equals("player")) return l;
        }
        return Art.look("kim");
    }

    private void person(Graphics2D g, int id, double x, double y, int dir, int wf, int team, boolean me, boolean ghost, boolean blink, boolean tagging, int sx, int sy) {
        Composite old = g.getComposite();
        g.setColor(new Color(0, 0, 0, 70)); g.fillOval(sx - 11, sy + 2, 22, 8);
        g.setColor(tc[team]); g.setStroke(new BasicStroke(2)); g.drawOval(sx - 12, sy + 1, 24, 9);
        if (ghost) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, .35f)); else if (blink && (t / 6) % 2 == 0) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, .5f));
        int lunge = tagging ? 4 : 0, lx = dir == 2 ? -lunge : dir == 3 ? lunge : 0, ly = dir == 0 ? lunge : dir == 1 ? -lunge : 0;
        Art.zoom(g, lookOf(id), sx + lx, sy + 6 + ly, dir, 1, "normal", null, t, wf);
        g.setComposite(old);
        String[] r = roster.get(id); String nm = (me ? "> " : "") + (r != null ? r[0].toUpperCase() : "?");
        if (nm.length() > 12) nm = nm.substring(0, 12);
        Px.textC(g, nm, sx + 1, sy - 38, 1, Color.BLACK); Px.textC(g, nm, sx, sy - 39, 1, me ? WH : Px.lt(tc[team], .35));
    }

    void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (rows == null || phase.equals("conn")) { drawConn(g); return; }
        if (phase.equals("lobby")) drawLobby(g); else drawWorld(g);
        if (!err.isEmpty() && closed) { Px.rect(g, 0, 150, IW, 56, new Color(0, 0, 0, 200)); Px.textC(g, err, IW / 2, 164, 1, new Color(0xff8a7a)); Px.textC(g, "BABALIK SA MENU...", IW / 2, 182, 1, WH); }
        if (qr) drawQr(g);
    }

    private void drawConn(Graphics2D g) {
        Px.rect(g, 0, 0, IW, IH, new Color(0x05070d));
        Px.textC(g, "MALAYANG MUNDO", IW / 2, 110, 3, WH);
        Px.textC(g, err.isEmpty() ? "KUMOKONEKTA" + ".".repeat(1 + (t / 20) % 3) : err, IW / 2, 170, 1, err.isEmpty() ? YEL : new Color(0xff8a7a));
        Px.textC(g, host.toUpperCase() + " : " + port, IW / 2, 190, 1, new Color(0x9fb0e8));
        if (!err.isEmpty()) Px.textC(g, "BABALIK SA MENU...", IW / 2, 214, 1, WH);
        btn(g, bBack, "BACK", false);
    }

    private void btn(Graphics2D g, Rectangle r, String label, boolean hot) {
        Login lg = gm.login();
        lg.blueBtn(g, r, label, r.height > 26 ? 2 : 1, hot, true);
    }

    private void drawLobby(Graphics2D g) {
        Px.rect(g, 0, 0, IW, IH, Color.BLACK);
        double s = .82; int ox = (int) ((IW - 640 * s) / 2), oy = 6;
        g.drawImage(lobbyArt, ox, oy, (int) (640 * s), (int) (430 * s), null);
        for (int[] c : new int[][]{{280, 142}, {376, 142}}) { g.setPaint(new RadialGradientPaint(ox + (float) (c[0] * s), oy + (float) (c[1] * s), 48, new float[]{0, 1}, new Color[]{new Color(255, 200, 90, 80), new Color(255, 200, 90, 0)})); g.fillRect(ox + (int) (c[0] * s) - 50, oy + (int) (c[1] * s) - 50, 100, 100); }
        for (int i = 0; i < 16; i++) { double a = (Math.sin(t / 30.0 + i) + 1) / 2; g.setColor(new Color(255, 240, 130, (int) (50 + a * 200))); g.fillRect(ox + (int) ((Px.rnd01(i, 3) * 640 + Math.sin(t / 70.0 + i) * 14) * s), oy + (int) ((40 + Px.rnd01(i, 9) * 340 + Math.cos(t / 90.0 + i) * 10) * s), 3, 3); }
        List<int[]> order = new ArrayList<>();
        for (P p : ps.values()) { boolean me = p.id == myId; order.add(new int[]{p.id, (int) (me ? my : p.y)}); }
        order.sort(Comparator.comparingInt(a -> a[1]));
        for (int[] o : order) {
            P p = ps.get(o[0]); boolean me = p.id == myId;
            double x = me ? mx : p.x, y = me ? my : p.y;
            person(g, p.id, x, y, me ? mdir == 0 && !moved ? p.dir : mdir : p.dir, me ? (moved ? mwf : 0) : (p.mv ? p.wf : 0), p.team, me, false, false, false, ox + (int) (x * s), oy + (int) (y * s));
        }
        Px.textC(g, "KUBO SA PUNO", IW / 2, 4, 2, Color.BLACK); Px.textC(g, "KUBO SA PUNO", IW / 2, 2, 2, YEL);
        Px.textC(g, "NAGHIHINTAY: " + hn + "/12 BATA     WASD = LAKAD", IW / 2, 22, 1, WH);
        if (tm > 0) { Px.textC(g, "" + tm, IW / 2, 130, 8, Color.BLACK); Px.textC(g, "" + tm, IW / 2, 126, 8, YEL); }
        btn(g, bStart, tm > 0 ? "SIMULA SA " + tm : "SIMULAN (SPACE)", false); btn(g, bBack, "BACK", false); btn(g, bQr, "QR", false);
    }

    private void drawWorld(Graphics2D g) {
        int camX = (int) Math.max(0, Math.min(MAPW * T - IW, mx - IW / 2.0)), camY = (int) Math.max(0, Math.min(MAPH * T - IH, my - IH / 2.0 - 6));
        AffineTransform base = g.getTransform(); g.translate(-camX, -camY);
        g.drawImage(ground, 0, 0, null);
        // pond
        Px.rect(g, 20 * T, 14 * T, 4 * T, 4 * T, new Color(0x2d7bd0));
        for (int i = 0; i < 10; i++) Px.rect(g, 20 * T + (int) ((i * 37 + t * .4) % (4 * T - 16)), 14 * T + 8 + (i * 29) % (4 * T - 12), 14, 2, new Color(0x5aa5ee));
        g.setColor(new Color(0x8fc4f5)); g.setStroke(new BasicStroke(3)); g.drawRect(20 * T + 1, 14 * T + 1, 4 * T - 3, 4 * T - 3);
        for (int i = 0; i < 4; i++) drawFlag(g, i);
        for (int[] c : coins) { int b = (int) (Math.sin(t / 12.0 + c[0]) * 2); g.setColor(new Color(0, 0, 0, 60)); g.fillOval(c[0] - 6, c[1] + 2, 12, 5); Px.oval(g, c[0] - 7, c[1] - 11 + b, 14, 14, new Color(0xa8741a)); Px.oval(g, c[0] - 5, c[1] - 9 + b, 11, 11, YEL); Px.rect(g, c[0] - 3, c[1] - 7 + b, 2, 2, WH); }
        // build preview
        if (ln[myTeam][0] == myTeam) {
            int[][] fv = {{0, 1}, {0, -1}, {-1, 0}, {1, 0}}; int bx = (int) Math.floor((mx + fv[mdir][0] * 26) / T), by = (int) Math.floor((my + fv[mdir][1] * 26) / T); int[] L = lands[myTeam];
            boolean taken = false; for (int[] st : structs) if (st[2] == bx && st[3] == by) taken = true;
            if (bx > L[0] && bx < L[2] && by > L[1] && by < L[3] && !taken) { g.setColor(new Color(255, 255, 255, 200)); g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{4, 4}, 0)); g.drawRect(bx * T + 2, by * T + 2, T - 4, T - 4); g.setStroke(new BasicStroke(1)); }
        }
        // entities sorted by y
        List<Object[]> ents = new ArrayList<>();
        for (P p : ps.values()) { boolean me = p.id == myId; ents.add(new Object[]{me ? my : p.y, p}); }
        for (int[] st : structs) ents.add(new Object[]{(double) (st[3] * T + 24), st});
        int vx0 = camX / T - 2, vx1 = (camX + IW) / T + 2, vy0 = camY / T - 2, vy1 = (camY + IH) / T + 3;
        for (int y = Math.max(0, vy0); y < Math.min(MAPH, vy1); y++) for (int x = Math.max(0, vx0); x < Math.min(MAPW, vx1); x++) if (rows[y].charAt(x) == 'T') ents.add(new Object[]{(double) (y * T + 28), new int[]{-1, 'T', x, y}});
        ents.sort(Comparator.comparingDouble(a -> (Double) a[0]));
        for (Object[] e : ents) {
            if (e[1] instanceof P) {
                P p = (P) e[1]; boolean me = p.id == myId; double x = me ? mx : p.x, y = me ? my : p.y;
                int dir = me ? mdir : p.dir; if (me && !moved) dir = p.dir;
                person(g, p.id, x, y, dir, me ? (moved ? mwf : 0) : (p.mv ? p.wf : 0), p.team, me, (p.flags & 1) != 0, (p.flags & 2) != 0, (p.flags & 8) != 0 || (me && tagAnim > 0), (int) x, (int) y);
                if ((p.flags & 4) != 0) { g.setColor(new Color(0x6b3f1d)); g.setStroke(new BasicStroke(2)); for (int i = -1; i <= 1; i++) { g.drawLine((int) x - 13, (int) y + i * 4 + 4, (int) x + 13, (int) y + i * 4 + 4); g.drawLine((int) x + i * 5, (int) y - 4, (int) x + i * 5, (int) y + 12); } g.setStroke(new BasicStroke(1)); }
            } else {
                int[] st = (int[]) e[1];
                if (st[1] == 'T') g.drawImage(tree, st[2] * T - 6, st[3] * T - 24, null); else drawStruct(g, st);
            }
        }
        g.setTransform(base);
        drawHud(g);
    }

    private void drawStruct(Graphics2D g, int[] st) {
        int x = st[2] * T, y = st[3] * T, hp = st[4]; Color col = tc[st[5]];
        if (st[1] == 'b') {
            Px.rect(g, x + 2, y + 26, 30, 6, new Color(0, 0, 0, 60));
            for (int i = 0; i < 3; i++) { Px.rect(g, x + 1, y + 5 + i * 8, 30, 7, (i & 1) == 1 ? new Color(0xa4692f) : new Color(0xbb7b3a)); Px.rect(g, x + 1, y + 11 + i * 8, 30, 1, new Color(0x6b3f1d)); }
            Px.rect(g, x + 3, y + 2, 4, 28, new Color(0x6b3f1d)); Px.rect(g, x + 25, y + 2, 4, 28, new Color(0x6b3f1d)); Px.rect(g, x + 1, y + 1, 30, 3, col);
            if (hp < 6) { Px.rect(g, x + 4, y - 4, 24, 4, Color.BLACK); Px.rect(g, x + 5, y - 3, 22 * hp / 6, 2, new Color(0xe8473a)); }
        } else if (st[1] == 't') {
            g.setColor(new Color(0x6b3f1d)); g.setStroke(new BasicStroke(2)); g.drawOval(x + 5, y + 5, 22, 22); g.drawLine(x + 5, y + 16, x + 27, y + 16); g.drawLine(x + 16, y + 5, x + 16, y + 27); g.setStroke(new BasicStroke(1)); Px.rect(g, x + 14, y + 14, 4, 4, col);
        } else {
            Art.dog(g, x + 16, y + 28, t, 3, false, Px.lerpC(col, new Color(0x8a5428), .6), (t / 40) % 6 == 0);
            g.setColor(new Color(col.getRed(), col.getGreen(), col.getBlue(), 90)); g.drawOval(x + 16 - 56, y + 20 - 56, 112, 112);
            if (hp < 4) { Px.rect(g, x + 4, y - 4, 24, 4, Color.BLACK); Px.rect(g, x + 5, y - 3, 22 * hp / 4, 2, new Color(0xe8473a)); }
        }
    }

    private void drawFlag(Graphics2D g, int i) {
        int x = lands[i][4], y = lands[i][5], owner = ln[i][0], prog = ln[i][1], cap = ln[i][2]; Color oc = tc[owner];
        g.setColor(new Color(oc.getRed(), oc.getGreen(), oc.getBlue(), 55)); g.fillOval(x - 64, y - 64, 128, 128);
        g.setColor(new Color(oc.getRed(), oc.getGreen(), oc.getBlue(), 200)); g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 6}, 0)); g.drawOval(x - 64, y - 64, 128, 128);
        if (prog > 0) { Color c = tc[cap >= 0 ? cap : owner]; g.setColor(c); g.setStroke(new BasicStroke(6)); g.drawArc(x - 64, y - 64, 128, 128, 90, -(int) (prog * 3.6)); }
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(0, 0, 0, 60)); g.fillOval(x - 11, y, 22, 8);
        Px.rect(g, x - 7, y - 4, 14, 8, new Color(0x4a4c58)); Px.rect(g, x - 2, y - 52, 4, 54, new Color(0xd9d9e4)); Px.oval(g, x - 4, y - 58, 8, 8, new Color(0xffd24a));
        int w = (int) (Math.sin(t / 18.0) * 2);
        g.setColor(oc); g.fillPolygon(new int[]{x + 2, x + 30, x + 26, x + 30, x + 2}, new int[]{y - 50, y - 46 + w, y - 40 + w, y - 33 + w, y - 31}, 5);
        g.setColor(new Color(0x1a1030)); g.drawPolygon(new int[]{x + 2, x + 30, x + 26, x + 30, x + 2}, new int[]{y - 50, y - 46 + w, y - 40 + w, y - 33 + w, y - 31}, 5);
        if (prog > 0 && cap >= 0) { int hh = prog * 18 / 100; Px.rect(g, x + 2, y - 31 - hh, 8, hh, tc[cap]); }
        Px.textC(g, landN[i], x + 1, y + 13, 1, Color.BLACK); Px.textC(g, landN[i], x, y + 12, 1, WH);
    }

    private void panel(Graphics2D g, int x, int y, int w, int h, Color c) {
        Login lg = gm.login(); lg.notch(g, x, y, w, h, c);
    }

    private void drawHud(Graphics2D g) {
        // score chips
        int cx = 8;
        for (int i = 0; i < 4; i++) {
            int own = 0; for (int[] l : ln) if (l[0] == i) own++;
            Color c = tc[i]; panel(g, cx, 4, 66, 26, new Color(c.getRed(), c.getGreen(), c.getBlue(), 210));
            if (i == myTeam) { g.setColor(WH); g.setStroke(new BasicStroke(2)); g.drawRoundRect(cx, 4, 65, 25, 8, 8); g.setStroke(new BasicStroke(1)); }
            Color tx = i == 3 ? INK : WH; Px.text(g, tn[i], cx + 5, 8, 1, tx); Px.text(g, sc[i] + "  " + "#".repeat(own), cx + 5, 19, 1, tx);
            cx += 70;
        }
        panel(g, cx, 4, 58, 26, new Color(0xfff4dc)); Px.text(g, "ORAS", cx + 5, 8, 1, INK); Px.text(g, (tm / 60) + ":" + String.format("%02d", tm % 60), cx + 5, 19, 1, INK);
        // coins
        panel(g, 8, 36, 74, 22, new Color(10, 14, 28, 190)); Px.oval(g, 13, 40, 14, 14, new Color(0xa8741a)); Px.oval(g, 15, 42, 10, 10, YEL); Px.text(g, "" + myCoins, 32, 43, 1, YEL);
        // minimap
        int mx0 = IW - 128, my0 = 36, mw = 120, mh = 88; double sx = mw / (double) (MAPW * T), sy = mh / (double) (MAPH * T);
        Px.rect(g, mx0 - 2, my0 - 2, mw + 4, mh + 4, new Color(10, 14, 28, 220)); Px.rect(g, mx0, my0, mw, mh, new Color(0x2d5a33));
        for (int i = 0; i < 4; i++) { Color c = tc[ln[i][0]]; Px.rect(g, mx0 + (int) (lands[i][0] * T * sx), my0 + (int) (lands[i][1] * T * sy), (int) ((lands[i][2] - lands[i][0] + 1) * T * sx), (int) ((lands[i][3] - lands[i][1] + 1) * T * sy), new Color(c.getRed(), c.getGreen(), c.getBlue(), 170)); Px.rect(g, mx0 + (int) (lands[i][4] * sx) - 1, my0 + (int) (lands[i][5] * sy) - 1, 3, 3, WH); }
        Px.rect(g, mx0 + (int) (20 * T * sx), my0 + (int) (14 * T * sy), (int) (4 * T * sx), (int) (4 * T * sy), new Color(0x2d7bd0));
        for (P p : ps.values()) { if ((p.flags & 1) != 0) continue; boolean me = p.id == myId; int px = mx0 + (int) ((me ? mx : p.x) * sx), py = my0 + (int) ((me ? my : p.y) * sy); Px.rect(g, px - 2, py - 2, 4, 4, tc[p.team]); if (me) { g.setColor(WH); g.drawRect(px - 3, py - 3, 6, 6); } }
        // capture bar
        for (int i = 0; i < 4; i++) if (ln[i][1] > 0 && Math.hypot(mx - lands[i][4], my - lands[i][5]) < 70) {
            int cap = ln[i][2] >= 0 ? ln[i][2] : ln[i][0]; String txt = ln[i][0] == myTeam ? "ATAKE SA KUTA MO!" : "KINUKUHA ANG " + landN[i];
            Px.textC(g, txt, IW / 2, 40, 1, WH); Px.rect(g, IW / 2 - 70, 52, 140, 9, new Color(0, 0, 0, 170)); Px.rect(g, IW / 2 - 68, 54, 136 * ln[i][1] / 100, 5, tc[cap]);
        }
        // messages
        String mtxt = "";
        if (meOut) mtxt = "TAYA KA!  " + meOutT; else if (myTrap > 0) mtxt = "NABITAG! " + (int) Math.ceil(myTrap);
        if (!mtxt.isEmpty()) { Px.textC(g, mtxt, IW / 2 + 1, 121, 3, Color.BLACK); Px.textC(g, mtxt, IW / 2, 119, 3, WH); }
        // log
        int ly = IH - 14 - log.size() * 12;
        for (Object[] l : log) { String tt = (String) l[0]; Px.rect(g, 6, ly - 1, Px.textW(tt, 1) + 8, 11, new Color(10, 14, 28, 190)); Px.rect(g, 6, ly - 1, 3, 11, (Color) l[2]); Px.text(g, tt, 12, ly + 1, 1, WH); ly += 12; }
        Px.text(g, "SPACE TAMPAL  1 BARIKADA " + cost[0] + "  2 BITAG " + cost[1] + "  3 ASO " + cost[2] + "   Q = QR   ESC = LUMABAS", 8, IH - 11, 1, new Color(255, 255, 255, 190));
        if (phase.equals("end")) drawEnd(g);
    }

    private void drawEnd(Graphics2D g) {
        Px.rect(g, 0, 0, IW, IH, new Color(0, 0, 0, 160)); panel(g, 130, 40, 380, 270, new Color(0xfff4dc));
        String t1 = winner < 0 ? "TABLA!" : winner == myTeam ? "PANALO KAYO!" : "PANALO ANG " + tn[winner];
        Px.textC(g, t1, IW / 2, 56, 3, winner >= 0 ? tc[winner].darker() : INK);
        StringBuilder sb = new StringBuilder(); for (int i = 0; i < 4; i++) sb.append(tn[i]).append(' ').append(sc[i]).append("   ");
        Px.textC(g, sb.toString().trim(), IW / 2, 90, 1, INK);
        Px.text(g, "PANGALAN", 160, 112, 1, INK); Px.text(g, "TAMPAL", 330, 112, 1, INK); Px.text(g, "KUTA", 420, 112, 1, INK);
        int y = 128; for (Object o : results) { if (y > 270) break; Map<String, Object> r = Jx.M(o); Px.text(g, Jx.S(r.get("n")).toUpperCase(), 160, y, 1, tc[Math.max(0, Math.min(3, Jx.I(r.get("t"))))].darker()); Px.text(g, "" + Jx.I(r.get("tags")), 340, y, 1, INK); Px.text(g, "" + Jx.I(r.get("caps")), 430, y, 1, INK); y += 14; }
        Px.textC(g, "BALIK SA KUBO SA " + tm + " SEGUNDO", IW / 2, 292, 1, INK);
    }

    private void drawQr(Graphics2D g) {
        Px.rect(g, 0, 0, IW, IH, new Color(0, 0, 0, 190));
        int z = 4, n = qrCode.size, w = (n + 6) * z, x0 = (IW - w) / 2, y0 = 40;
        Px.rect(g, x0 - 8, y0 - 8, w + 16, w + 16, WH); Px.rect(g, x0, y0, w, w, Color.WHITE);
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (qrCode.get(x, y)) Px.rect(g, x0 + (x + 3) * z, y0 + (y + 3) * z, z, z, Color.BLACK);
        Px.textC(g, "I-SCAN GAMIT ANG CAMERA NG PHONE", IW / 2, y0 + w + 16, 1, WH);
        Px.textC(g, qrUrl.toUpperCase(), IW / 2, y0 + w + 32, 1, YEL);
        Px.textC(g, "DAPAT NASA PAREHONG WI-FI O HOTSPOT.  I-CLICK PARA ISARA.", IW / 2, y0 + w + 48, 1, new Color(0x9fb0e8));
    }
}
