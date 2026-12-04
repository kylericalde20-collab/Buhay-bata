import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LOCAL GAME (Malayang Mundo): walang domain, walang IP na tatayp-in.
 * - HOST  : pinapatakbo ang multiplayer/server.js (Node.js) at nagba-broadcast ito ng UDP "beacon" sa Wi-Fi/hotspot.
 * - JOIN  : nakikinig ang larong ito sa UDP port 47777 at lumalabas sa listahan ang lahat ng host sa parehong network.
 *           Ang JOIN ay bubukas ng browser sa http://IP-ng-host:port/ (phone, tablet o computer).
 */
final class LanGame {
    static final int BEACON = 47777;

    static final class Game {
        String name, ip; int port, players, max; long seen;
        String url() { return "http://" + ip + ":" + port + "/"; }
    }

    private final Map<String, Game> games = new ConcurrentHashMap<>();
    private volatile boolean scanning;
    private DatagramSocket sock;
    volatile String scanErr = "";

    Process host;
    volatile String hostErr = "";
    volatile boolean hostReady;
    int hostPort = 3000;
    String hostName = "BUHAY BATA";

    // ------------------------------------------------------------------ hanapin ang mga laro
    synchronized void startScan() {
        if (scanning) return;
        scanning = true; scanErr = "";
        Thread th = new Thread(() -> {
            try {
                sock = new DatagramSocket(null);
                sock.setReuseAddress(true);
                sock.bind(new InetSocketAddress(BEACON));
                sock.setSoTimeout(400);
                byte[] buf = new byte[300];
                while (scanning) {
                    try {
                        DatagramPacket p = new DatagramPacket(buf, buf.length);
                        sock.receive(p);
                        parse(new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8), p.getAddress());
                    } catch (SocketTimeoutException ignored) { }
                }
            } catch (Exception e) {
                scanErr = e.getMessage() == null ? e.toString() : e.getMessage();
            } finally {
                if (sock != null) sock.close();
                scanning = false;
            }
        }, "lan-scan");
        th.setDaemon(true); th.start();
    }

    void stopScan() { scanning = false; }

    private void parse(String s, InetAddress from) {
        String[] f = s.split("\\|");
        if (f.length < 5 || !f[0].equals("BBMM")) return;
        try {
            String ip = from.getHostAddress();
            if (from.isLoopbackAddress()) { List<String> l = localIps(); ip = l.isEmpty() ? "127.0.0.1" : l.get(0); }
            Game g = new Game();
            g.name = f[1]; g.ip = ip; g.port = Integer.parseInt(f[2]); g.players = Integer.parseInt(f[3]); g.max = Integer.parseInt(f[4]); g.seen = System.currentTimeMillis();
            games.put(ip + ":" + g.port, g);
        } catch (NumberFormatException ignored) { }
    }

    /** mga laro na nakita sa nakalipas na 4 na segundo */
    List<Game> list() {
        long now = System.currentTimeMillis();
        List<Game> out = new ArrayList<>();
        for (Iterator<Game> it = games.values().iterator(); it.hasNext(); ) {
            Game g = it.next();
            if (now - g.seen > 4000) it.remove(); else out.add(g);
        }
        out.sort(Comparator.comparing((Game g) -> g.name).thenComparing(g -> g.ip));
        return out;
    }

    boolean scanning() { return scanning; }

    // ------------------------------------------------------------------ mag-host
    static List<String> localIps() {
        List<String> out = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses()))
                    if (a instanceof Inet4Address && !a.isLoopbackAddress()) out.add(a.getHostAddress());
            }
        } catch (SocketException ignored) { }
        return out;
    }

    static File findDir() {
        List<File> c = new ArrayList<>();
        File ud = new File(System.getProperty("user.dir", "."));
        c.add(new File(ud, "multiplayer")); c.add(new File(ud.getParentFile() == null ? ud : ud.getParentFile(), "multiplayer"));
        try { c.add(new File(new File(LanGame.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile(), "multiplayer")); } catch (Exception ignored) { }
        for (File d : c) if (new File(d, "server.js").exists()) return d;
        return null;
    }

    static String findNode() {
        String[] tries = {"node", "C:\\Program Files\\nodejs\\node.exe", "/usr/local/bin/node", "/opt/homebrew/bin/node", "/usr/bin/node"};
        for (String t : tries) {
            try {
                Process p = new ProcessBuilder(t, "-v").redirectErrorStream(true).start();
                p.getInputStream().readAllBytes();
                if (p.waitFor() == 0) return t;
            } catch (Exception ignored) { }
        }
        return null;
    }

    boolean hosting() { return host != null && host.isAlive(); }

    /** sinisimulan ang server sa likod; bumabalik agad. Tingnan ang hostReady / hostErr. */
    synchronized void startHost() {
        if (hosting()) return;
        hostErr = ""; hostReady = false;
        File dir = findDir();
        if (dir == null) { hostErr = "WALANG MULTIPLAYER FOLDER (server.js)"; return; }
        String node = findNode();
        if (node == null) { hostErr = "KAILANGAN NG NODE.JS - NODEJS.ORG"; return; }
        try {
            ProcessBuilder pb = new ProcessBuilder(node, "server.js");
            pb.directory(dir);
            pb.environment().put("PORT", "" + hostPort);
            pb.environment().put("HOST_NAME", hostName);
            pb.redirectErrorStream(true);
            pb.redirectOutput(new File(dir, "server.log"));
            host = pb.start();
            final Process mine = host;
            Runtime.getRuntime().addShutdownHook(new Thread(mine::destroy));
            Thread chk = new Thread(() -> {
                for (int i = 0; i < 40 && mine.isAlive(); i++) {
                    try {
                        HttpURLConnection c = (HttpURLConnection) new URL("http://127.0.0.1:" + hostPort + "/info").openConnection();
                        c.setConnectTimeout(300); c.setReadTimeout(300);
                        if (c.getResponseCode() == 200) { hostReady = true; return; }
                    } catch (IOException ignored) { }
                    try { Thread.sleep(250); } catch (InterruptedException e) { return; }
                }
                if (!mine.isAlive()) hostErr = "HUMINTO ANG SERVER (BAKA GAMIT NA ANG PORT " + hostPort + ")";
            }, "lan-host-check");
            chk.setDaemon(true); chk.start();
        } catch (IOException e) { hostErr = "HINDI MASIMULAN: " + e.getMessage(); }
    }

    synchronized void stopHost() {
        if (host != null) host.destroy();
        host = null; hostReady = false;
    }

    // ------------------------------------------------------------------ buksan ang laro sa browser
    static void open(String url) {
        try {
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(new URI(url)); return;
            }
        } catch (Exception ignored) { }
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) new ProcessBuilder("cmd", "/c", "start", url).start();
            else if (os.contains("mac")) new ProcessBuilder("open", url).start();
            else new ProcessBuilder("xdg-open", url).start();
        } catch (IOException ignored) { }
    }
}
