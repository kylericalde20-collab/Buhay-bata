import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Local na server ng Godot home screen (127.0.0.1:7777). Isang JSON na mensahe bawat linya (UTF-8).
 * Kapag pinindot ang ITULOY sa Godot, binubuksan nito ang Swing game window (BuhayBataVer2.openFromMenu).
 * Kapag isinara ang game window / F1, ibinabalik ang Godot sa menu at ina-update ang checkpoint.
 */
public final class MenuServer {
    final MenuLogic logic = new MenuLogic();
    final List<PrintWriter> clients = new ArrayList<>();
    final int port;
    volatile boolean gameOpen;
    ServerSocket ss;

    MenuServer(int port) { this.port = port; installLauncher(); }

    void installLauncher() {
        logic.creator = slot -> {
            synchronized (this) { if (gameOpen) return false; gameOpen = true; }
            try {
                BuhayBataVer2.openCreator(slot, () -> {
                    gameOpen = false;
                    broadcast(Json.obj("t", "game_closed"));
                    synchronized (logic) { logic.reload(); logic.focusLatest(); broadcast(logic.menu()); }
                });
            } catch (Throwable e) { gameOpen = false; System.out.println("Hindi mabuksan ang creator: " + e); return false; }
            return true;
        };
        logic.launcher = (p, ch, cp) -> {
            synchronized (this) { if (gameOpen) return false; gameOpen = true; }
            try {
                BuhayBataVer2.openFromMenu(p.slot, ch, cp, () -> {
                    gameOpen = false;
                    broadcast(Json.obj("t", "game_closed"));
                    synchronized (logic) { logic.reload(); broadcast(logic.menu()); }
                });
            } catch (Throwable e) { gameOpen = false; System.out.println("Hindi mabuksan ang game window: " + e); return false; }
            return true;
        };
    }

    void broadcast(Map<String, Object> m) {
        String line = Json.write(m);
        synchronized (clients) { for (PrintWriter w : clients) w.println(line); }
    }

    /** nagsisimula sa background thread */
    void start() throws IOException {
        ss = new ServerSocket(port, 4, InetAddress.getByName("127.0.0.1"));
        System.out.println("Buhay Bata menu server nakikinig sa 127.0.0.1:" + port + "  (save: " + Profile.file() + ")");
        Thread t = new Thread(() -> {
            try { while (true) { Socket s = ss.accept(); new Thread(() -> serve(s), "client").start(); } } catch (IOException e) { /* nagsara */ }
        }, "accept");
        t.setDaemon(true);
        t.start();
    }

    void stop() { try { if (ss != null) ss.close(); } catch (IOException e) { } }

    @SuppressWarnings("unchecked")
    void serve(Socket s) {
        System.out.println("Godot konektado: " + s.getRemoteSocketAddress());
        PrintWriter out = null;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8))) {
            out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
            synchronized (clients) { clients.add(out); }
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                Map<String, Object> reply;
                try {
                    Object o = Json.parse(line);
                    synchronized (logic) { reply = logic.handle((Map<String, Object>) o); }
                } catch (Exception e) { reply = Json.obj("t", "error", "msg", String.valueOf(e)); }
                synchronized (clients) { out.println(Json.write(reply)); }
            }
        } catch (IOException e) { /* nagsara ang Godot */ }
        if (out != null) synchronized (clients) { clients.remove(out); }
        System.out.println("Godot nagdiskonekta.");
    }

    /** java MenuServer [port]  -> server lang (kung mano-mano mong bubuksan ang Godot) */
    public static void main(String[] args) throws Exception {
        MenuServer m = new MenuServer(args.length > 0 ? Integer.parseInt(args[0]) : 7777);
        m.start();
        Thread.currentThread().join();
    }
}
