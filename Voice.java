import javax.sound.sampled.*;
import java.io.*;
import java.text.Normalizer;
import java.util.*;
import java.util.zip.CRC32;

/**
 * VOICE-OVER: ginagamit ang BOSES NINYO. Ilagay ang .wav sa folder  voice/<tauhan>/<pangalan>.wav
 * Kapag walang file, tahimik lang at lalabas pa rin ang text. Ang mga linyang walang recording
 * ay isinusulat sa  voice/_KULANG_NA_LINYA.txt  (para alam ninyo kung ano pa ang ire-record).
 */
final class Voice {
    final Audio audio;
    volatile boolean enabled = true;
    Clip clip;
    double seconds = 0;
    boolean playing = false;
    int found = 0, missingCount = 0;
    final Map<String, String[]> seen = new TreeMap<>();      // id -> {tauhan, text}
    final Set<String> logged = new HashSet<>();
    final Map<String, String> moods = new HashMap<>();
    final Map<String, File> index = new HashMap<>();
    boolean indexed = false;
    File root;
    boolean logMissing = true;

    Voice(Audio a) { audio = a; }

    // ------------------------------------------------------------ pangalan ng file
    static String speaker(String who) { return (who == null || who.isEmpty()) ? "narrator" : who; }

    /** pare-pareho ang ID sa laro at sa script: unang 6 na salita + 4 na titik/numero (checksum) */
    static String idOf(String raw) {
        String t = Normalizer.normalize(raw, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String low = t.toLowerCase().replace("{name}", " name ").replaceAll("[0-9]+", " n ").replaceAll("[^a-z0-9 ]", " ").trim().replaceAll("\\s+", " ");
        String[] w = low.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(6, w.length); i++) { if (i > 0) sb.append('_'); sb.append(w[i]); }
        if (sb.length() > 44) sb.setLength(44);
        CRC32 c = new CRC32(); c.update(low.getBytes());
        return sb + "_" + String.format("%04x", c.getValue() & 0xffff);
    }

    void buildIndex() {
        indexed = true;
        root = Px.asset("voice");
        if (!root.isDirectory()) return;
        File[] dirs = root.listFiles();
        if (dirs == null) return;
        for (File d : dirs) {
            if (d.isDirectory()) {
                File[] fs = d.listFiles();
                if (fs == null) continue;
                for (File f : fs) if (f.isFile() && f.getName().toLowerCase().endsWith(".wav")) index.put(d.getName().toLowerCase() + "/" + f.getName().toLowerCase(), f);
            }
        }
        found = index.size();
    }

    File find(String who, String id) {
        if (!indexed) buildIndex();
        return index.get(speaker(who).toLowerCase() + "/" + id.toLowerCase() + ".wav");
    }

    /** tawagin kapag lumabas ang isang linya ng dialogue. Ibabalik ang haba (segundo) ng boses, o 0 kung wala. */
    double speak(String who, String raw) { return speak(who, raw, ""); }

    double speak(String who, String raw, String mood) {
        stop();
        if (raw == null || raw.trim().isEmpty()) return 0;
        String id = idOf(raw), sp = speaker(who);
        seen.put(sp + "/" + id, new String[]{sp, raw});
        if (mood != null && !mood.isEmpty()) moods.put(sp + "/" + id, mood);
        if (!enabled) return 0;
        File f = find(who, id);
        if (f == null) {
            missingCount++;
            if (logMissing && logged.add(sp + "/" + id)) logLine(sp, id, raw);
            return 0;
        }
        try {
            AudioInputStream in = AudioSystem.getAudioInputStream(f);
            AudioFormat base = in.getFormat();
            AudioFormat target = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, base.getSampleRate(), 16, base.getChannels(), base.getChannels() * 2, base.getSampleRate(), false);
            if (!base.matches(target)) in = AudioSystem.getAudioInputStream(target, in);
            Clip c = AudioSystem.getClip();
            c.open(in);
            Audio.gain(c, 3f);
            seconds = c.getMicrosecondLength() / 1e6;
            c.addLineListener(ev -> { if (ev.getType() == LineEvent.Type.STOP) { playing = false; audio.duck(false); } });
            clip = c; playing = true;
            audio.duck(true);
            c.start();
            return seconds;
        } catch (Throwable t) {
            playing = false; audio.duck(false);
            return 0;
        }
    }

    void stop() {
        if (clip != null) { try { clip.stop(); clip.close(); } catch (Throwable t) { /* ok */ } clip = null; }
        if (playing) { playing = false; audio.duck(false); }
    }

    void toggle() { enabled = !enabled; if (!enabled) stop(); }

    void logLine(String sp, String id, String raw) {
        try {
            File dir = Px.asset("voice");
            if (!dir.isDirectory()) dir.mkdirs();
            try (FileWriter w = new FileWriter(new File(dir, "_KULANG_NA_LINYA.txt"), true)) {
                w.write(sp + "\t" + id + ".wav\t" + raw.replace("{name}", "(PANGALAN NG MANLALARO)") + "\n");
            }
        } catch (Throwable t) { /* ok */ }
    }

    /** isulat ang buong listahan ng mga linyang nakita ng laro (para sa script) */
    void dump(File out) {
        try (PrintWriter w = new PrintWriter(out, "UTF-8")) {
            w.println("TAUHAN\tFILE NA ILALAGAY SA voice/<tauhan>/\tDAMDAM\tLINYA");
            for (Map.Entry<String, String[]> e : seen.entrySet()) w.println(e.getValue()[0] + "\t" + e.getKey().substring(e.getKey().indexOf('/') + 1) + ".wav\t" + moods.getOrDefault(e.getKey(), "") + "\t" + e.getValue()[1].replace("{name}", "{PANGALAN}"));
        } catch (Throwable t) { /* ok */ }
    }
}
