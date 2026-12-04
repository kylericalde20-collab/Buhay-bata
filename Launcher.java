import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * ISANG UTOS PARA SA LAHAT:  java Launcher  [buong path ng Godot, opsyonal]
 *   1) pinapatakbo ang Java menu server (profile, checkpoint),
 *   2) binubuksan ang Godot home screen (godot-view/),
 *   3) kapag pinindot ang ITULOY sa Godot, bubukas ang totoong Swing game sa tamang kabanata/checkpoint.
 * Hahanapin ang Godot sa: argument, godot_path.txt, GODOT_PATH, PATH, at sa folder na ito.
 */
public final class Launcher {
    public static void main(String[] args) throws Exception {
        MenuServer server = new MenuServer(7777);
        server.start();
        String godot = args.length > 0 ? args[0] : findGodot();
        File proj = new File("godot-view");
        if (!new File(proj, "project.godot").isFile()) { System.out.println("Walang godot-view/project.godot sa folder na ito. Patakbuhin sa mismong folder ng game."); }
        if (godot == null) {
            System.out.println();
            System.out.println("HINDI KO MAHANAP ANG GODOT.");
            System.out.println("  - Ilagay ang buong path ng Godot.exe sa file na godot_path.txt (isang linya), O");
            System.out.println("  - buksan nang mano-mano ang godot-view/project.godot sa Godot at pindutin ang F5.");
            System.out.println("Tuloy pa rin ang server; hintayin ang koneksyon ng Godot. (Ctrl+C para itigil)");
            Thread.currentThread().join();
            return;
        }
        System.out.println("Binubuksan ang Godot: " + godot);
        try {
            Process p = new ProcessBuilder(godot, "--path", proj.getAbsolutePath()).inheritIO().start();
            p.waitFor();
        } catch (IOException e) {
            System.out.println("Hindi mabuksan ang Godot (" + e.getMessage() + "). Tingnan ang path sa godot_path.txt.");
            Thread.currentThread().join();
        }
        System.exit(0);
    }

    static String findGodot() {
        try {
            File f = new File("godot_path.txt");
            if (f.isFile()) for (String l : Files.readAllLines(f.toPath())) { l = l.trim(); if (!l.isEmpty() && !l.startsWith("#")) { l = l.replace("\"", ""); if (new File(l).isFile()) return l; } }
        } catch (IOException e) { }
        String env = System.getenv("GODOT_PATH");
        if (env != null && new File(env).isFile()) return env;
        for (String n : new String[]{"godot", "godot4", "Godot", "godot.exe", "godot4.exe"}) if (onPath(n)) return n;
        for (File dir : new File[]{new File("."), new File(".."), new File("godot"), new File("Godot")}) {
            File[] fs = dir.listFiles();
            if (fs == null) continue;
            for (File x : fs) {
                String n = x.getName().toLowerCase();
                if (x.isFile() && n.startsWith("godot") && (n.endsWith(".exe") || n.endsWith(".x86_64") || n.endsWith(".app")) && !n.contains("console")) return x.getAbsolutePath();
            }
        }
        return null;
    }

    static boolean onPath(String exe) {
        String path = System.getenv("PATH");
        if (path == null) return false;
        for (String d : path.split(File.pathSeparator)) if (new File(d, exe).isFile()) return true;
        return false;
    }
}
