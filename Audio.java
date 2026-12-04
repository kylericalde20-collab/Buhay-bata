import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Chiptune music + sound effects generated in code (no audio files needed). */
final class Audio {
    static final float SR = 22050f;
    final AudioFormat fmt = new AudioFormat(SR, 16, 1, true, false);
    final Map<String, byte[]> tracks = new HashMap<>();
    final Map<String, Clip> sfx = new HashMap<>();
    Clip music, amb; String current = "", wanted = "", ambNow = "", ambWanted = "";
    volatile boolean ready = false, muted = false, duckOn = false;

    Audio() {
        Thread t = new Thread(this::build, "audio-build");
        t.setDaemon(true);
        t.start();
    }

    static String rep(String s, int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(s).append(' ');
        return b.toString();
    }

    void build() {
        try {
            // ---- lullaby (intro)
            String lead = "E5:1.5 D5:0.5 C5:1 D5:1 E5:1 G5:1 E5:1 D5:1 C5:1.5 D5:0.5 E5:1 G5:1 A5:2 G5:2 "
                        + "A5:1.5 G5:0.5 E5:1 D5:1 E5:1 D5:1 C5:2 D5:1 E5:1 D5:1 B4:1 C5:4";
            String bass = "C3:2 G3:2 C3:2 G3:2 A2:2 E3:2 F2:2 C3:2 F2:2 C3:2 C3:2 G3:2 G2:2 D3:2 C3:2 G2:2";
            tracks.put("lullaby", mix(lead, bass, null, 72, 0.20, 0.5));

            // ---- day (barangay)
            lead = "G5:0.5 A5:0.5 B5:1 D6:1 B5:1 A5:0.5 B5:0.5 A5:1 G5:1 E5:1 "
                 + "G5:0.5 A5:0.5 B5:1 D6:1 E6:1 D6:2 B5:1 R:1 "
                 + "E6:0.5 D6:0.5 B5:1 A5:1 G5:1 A5:0.5 B5:0.5 A5:1 E5:1 G5:1 "
                 + "E5:1 G5:1 A5:1 B5:1 G5:3 R:1";
            bass = "G2:1 D3:1 G2:1 D3:1 E2:1 B2:1 E2:1 B2:1 G2:1 D3:1 G2:1 D3:1 D2:1 A2:1 D2:1 A2:1 "
                 + "C3:1 G2:1 C3:1 G2:1 A2:1 E3:1 A2:1 E3:1 D2:1 A2:1 D2:1 A2:1 G2:1 D3:1 G2:1 D3:1";
            tracks.put("day", mix(lead, bass, rep("K:1 H:0.5 H:0.5 S:1 H:0.5 H:0.5", 8), 128, 0.17, 0.25));

            // ---- menu (cinematic, kalmado): gitara + pad + alon + tawanan ng mga bata
            tracks.put("menu", lullabyWithLaughter(tracks.get("lullaby")));

            // ---- game (mabilis)
            lead = "A5:0.5 C6:0.5 E6:1 C6:0.5 A5:0.5 E5:1 G5:0.5 B5:0.5 D6:1 B5:0.5 G5:0.5 D5:1 "
                 + "F5:0.5 A5:0.5 C6:1 A5:0.5 F5:0.5 C5:1 E5:1 G#5:1 B5:1 E6:1 "
                 + "A5:0.5 C6:0.5 E6:1 C6:0.5 A5:0.5 E5:1 G5:0.5 B5:0.5 D6:1 B5:0.5 G5:0.5 D5:1 "
                 + "F5:0.5 A5:0.5 C6:1 E6:1 D6:1 E6:3 R:1";
            String[] roots = {"A2", "G2", "F2", "E2", "A2", "G2", "F2", "E2"};
            String[] octs = {"A3", "G3", "F3", "E3", "A3", "G3", "F3", "E3"};
            StringBuilder gb = new StringBuilder();
            for (int i = 0; i < 8; i++) for (int k = 0; k < 4; k++) gb.append(roots[i]).append(":0.5 ").append(octs[i]).append(":0.5 ");
            tracks.put("game", mix(lead, gb.toString(), rep("K:1 H:0.5 H:0.5 S:1 K:0.5 H:0.5", 8), 150, 0.16, 0.125));

            // ---- home (ending)
            lead = "C5:1 E5:1 G5:2 A5:1 G5:1 E5:2 F5:1 E5:1 D5:2 C5:4";
            bass = "C3:4 A2:4 F2:2 G2:2 C3:4";
            tracks.put("home", mix(lead, bass, null, 84, 0.20, 0.5));

            // ---- beach (banayad, parang hangin sa dagat)
        lead = "E5:1 G5:0.5 A5:0.5 G5:1 E5:1 D5:1 E5:0.5 G5:0.5 E5:1 C5:1 "
             + "E5:1 G5:0.5 A5:0.5 C6:1 A5:1 G5:2 R:0.5 E5:0.5 G5:1 "
             + "A5:1 G5:0.5 E5:0.5 D5:1 E5:1 C5:1 D5:0.5 E5:0.5 G5:1 E5:1 "
             + "D5:1 E5:1 G5:1 A5:1 G5:3 R:1";
        bass = "C3:1 G3:1 E3:1 G3:1 C3:1 G3:1 E3:1 G3:1 A2:1 E3:1 C3:1 E3:1 G2:1 D3:1 B2:1 D3:1 "
             + "F2:1 C3:1 A2:1 C3:1 C3:1 G3:1 E3:1 G3:1 G2:1 D3:1 B2:1 D3:1 C3:2 G2:2";
        tracks.put("beach", mix(lead, bass, rep("K:1 H:0.5 H:0.5 S:1 H:1", 8), 100, 0.15, 0.25));

        // ---- indoor (maaliwalas)
        lead = "A5:1 C6:1 A5:1 F5:1 G5:1 A5:1 G5:2 F5:1 A5:1 C6:2 Bb5:1 A5:1 G5:2";
        bass = "F2:2 C3:2 D3:2 A2:2 Bb2:2 F2:2 C3:2 C3:2";
        tracks.put("indoor", mix(lead, bass, null, 92, 0.17, 0.5));

            // ---- bukid (payapa)
            lead = "C5:1 E5:1 G5:2 E5:1 D5:1 C5:2 D5:1 F5:1 A5:2 G5:1 E5:1 C5:2 E5:1 G5:1 C6:2 A5:1 G5:1 E5:2 D5:1 E5:1 C5:2";
            bass = "C3:2 G3:2 F3:2 G3:2 C3:2 G3:2 F3:2 C3:2 A2:2 E3:2 F3:2 G3:2";
            tracks.put("bukid", mix(lead, bass, rep("K:1 H:0.5 H:0.5 S:1 H:1", 7), 90, 0.16, 0.25));
            // ---- gubat (misteryoso pero masaya)
            lead = "A4:1 C5:1 E5:2 D5:1 C5:1 A4:2 B4:1 D5:1 F5:2 E5:1 D5:1 B4:2 A4:1 C5:1 E5:2 G5:1 F5:1 E5:2 D5:1 C5:1 A4:2";
            bass = "A2:2 E3:2 D3:2 E3:2 A2:2 E3:2 F3:2 E3:2 A2:2 E3:2 D3:2 E3:2";
            tracks.put("jungle", mix(lead, bass, rep("K:1 H:0.5 H:0.5 S:1 H:0.5 H:0.5", 7), 100, 0.15, 0.5));
            // ---- ambient: sapa at ibon
            { float[] st = new float[(int) (SR * 8)]; Random sr2 = new Random(21); float y1 = 0, y2 = 0;
              for (int i = 0; i < st.length; i++) { double t = i / (double) SR; float n = sr2.nextFloat() * 2 - 1; y1 += (n - y1) * .25f; y2 += (y1 - y2) * .3f; st[i] = (float) (y2 * (0.9 + 0.5 * Math.sin(2 * Math.PI * t / 4.0)) * 1.1); }
              tracks.put("stream", pcm(st)); }
            { float[] bd = new float[(int) (SR * 8)]; Random bb = new Random(22);
              for (int k = 0; k < 14; k++) { int s0 = (int) (bb.nextDouble() * (bd.length - SR)); double f0 = 2400 + bb.nextInt(1800), dur = .12 + bb.nextDouble() * .15; int n = (int) (dur * SR);
                for (int i = 0; i < n; i++) { double t = i / (double) n; bd[s0 + i] += (float) (Math.sin(2 * Math.PI * (f0 + 800 * Math.sin(t * 20)) * i / SR) * Math.sin(Math.PI * t) * .25); } }
              tracks.put("birds", pcm(bd)); }
        // ---- ocean ambience (alon)
        float[] oc = new float[(int) (SR * 12)];
        Random orr = new Random(5);
        double lp = 0, lp2 = 0;
        for (int i = 0; i < oc.length; i++) {
            double t = i / (double) SR;
            double swell = 0.5 + 0.5 * Math.sin(2 * Math.PI * t / 6.0) ;
            double env = Math.pow(swell, 2.2) * 0.8 + 0.12;
            double n = orr.nextDouble() * 2 - 1;
            lp += (n - lp) * 0.12;
            lp2 += (lp - lp2) * 0.25;
            oc[i] = (float) (lp2 * env * 1.8);
        }
        tracks.put("ocean", pcm(oc));

        // ---- KABANATA 2: gitara (Karplus-Strong), kuliglig, gabi
        tracks.put("gitara1", guitarSong(
            new String[]{"G", "Em", "C", "D", "G", "Em", "C", "D"}, 92,
            "B4:1 D5:0.5 E5:0.5 D5:1 B4:1  B4:1 G4:1 E4:1 G4:1  E5:1.5 D5:0.5 C5:1 E5:1  D5:2 A4:1 F#4:1 "
          + "D5:1 B4:0.5 D5:0.5 G5:1 D5:1  E5:1 G5:0.5 B4:0.5 E4:2  C5:1 D5:1 E5:1 G5:1  F#5:1 D5:1 A4:2"));
        tracks.put("gitara2", guitarSong(
            new String[]{"C", "Am", "F", "G", "C", "Am", "F", "G"}, 72,
            "E5:2 D5:1 C5:1 D5:1 E5:1 G5:2  A4:2 C5:1 E5:1 A5:2 G5:1 E5:1  C5:2 A4:1 C5:1 F5:2 E5:1 D5:1  "
          + "D5:2 B4:1 D5:1 G5:2 R:2  C5:1 E5:1 G5:2 E5:1 D5:1 C5:2  C5:1 E5:1 A5:2 G5:1 F5:1 E5:2  "
          + "A4:1 C5:1 F5:1 A5:1 G5:2 E5:1 C5:1  D5:1 G5:1 B5:1 G5:1 C6:4"));
        { float[] kc = new float[(int) (SR * 8)]; Random kr = new Random(31);
          for (int k = 0; k < 7; k++) { int s0 = (int) (kr.nextDouble() * (kc.length - SR * 0.9)); double f0 = 4100 + kr.nextInt(500);
            for (int pulse = 0; pulse < 3; pulse++) for (int i = 0; i < (int) (SR * 0.05); i++) { int ix = s0 + pulse * (int) (SR * 0.085) + i; if (ix >= kc.length) break; double t = i / (SR * 0.05); kc[ix] += (float) (Math.sin(2 * Math.PI * f0 * i / SR) * Math.sin(Math.PI * t) * 0.16); } }
          Random wr = new Random(4); float y = 0; for (int i = 0; i < kc.length; i++) { y += ((wr.nextFloat() * 2 - 1) - y) * 0.03f; kc[i] += y * 0.18f; }
          tracks.put("crickets", pcm(kc)); }
        tracks.put("night", mix("C5:2 G4:2 E5:2 D5:2 C5:2 A4:2 G4:4", "C3:4 A2:4 F2:4 G2:4", null, 66, 0.12, 0.5));
        // ---- sound effects
            add("blip", tone(760, 760, 22, 0, 0.22));
            add("blip2", tone(980, 980, 22, 0, 0.22));
            add("blip3", tone(560, 560, 22, 0, 0.22));
            add("select", tone(500, 900, 70, 0, 0.28));
            add("back", tone(600, 280, 90, 0, 0.28));
            add("alert", tone(700, 1200, 130, 0, 0.28));
            add("jump", tone(300, 760, 130, 0, 0.26));
            add("kick", tone(520, 140, 100, 1, 0.45));
            add("hit", tone(220, 50, 180, 2, 0.5));
            add("throw", tone(300, 1000, 160, 0, 0.2));
            add("angry", tone(190, 90, 220, 0, 0.3));
            add("win", jingle("C5:0.5 E5:0.5 G5:0.5 C6:1.5", 200, 0.28));
            add("lose", jingle("G4:0.5 E4:0.5 C4:1.5", 160, 0.28));
            add("call", jingle("E5:0.25 C5:0.25 E5:0.25 C5:0.25 E5:0.25 C5:0.25 G5:0.5", 240, 0.28));
            add("coin", jingle("B5:0.25 E6:0.75", 240, 0.25));
            add("chime", jingle("C6:0.25 E6:0.25 G6:0.5", 300, 0.22));
            add("start", jingle("C5:0.25 G5:0.25 C6:0.25 E6:0.75", 260, 0.28));
            add("chirp", jingle("E6:0.125 G6:0.125 E6:0.125 A6:0.25", 400, 0.16));
            add("door", tone(180, 90, 160, 1, 0.4));
            add("steps", tone(120, 80, 40, 2, 0.12));
            // --- bagong tunog
            { float[] o = new float[(int) (SR * .16)]; double ph = 0; Random br = new Random(3);
              for (int i = 0; i < o.length; i++) { double t = i / (double) o.length; ph += (520 - 330 * t) / SR; double sv = ((ph % 1) < .5 ? 1 : -1) * .6 + (br.nextDouble() * 2 - 1) * .5; o[i] = (float) (sv * Math.pow(1 - t, 1.5) * .55); }
              add("bark", pcm(o)); }
            { float[] o = new float[(int) (SR * .8)]; double ph = 0;
              for (int i = 0; i < o.length; i++) { double t = i / (double) o.length; ph += (105 + 22 * Math.sin(t * 9) - 28 * t) / SR; double sv = (ph % 1 < .5 ? 4 * (ph % 1) - 1 : 3 - 4 * (ph % 1)); o[i] = (float) (sv * Math.sin(Math.PI * t) * .5); }
              add("moo", pcm(o)); }
            { float[] o = new float[(int) (SR * .2)]; Random wr = new Random(8); float y = 0;
              for (int i = 0; i < o.length; i++) { double t = i / (double) o.length; y += ((wr.nextFloat() * 2 - 1) - y) * (float) (.08 + .5 * t); o[i] = (float) (y * Math.sin(Math.PI * t) * .7); }
              add("whoosh", pcm(o)); }
            { float[] o = new float[(int) (SR * .35)]; Random wr = new Random(9); float y = 0;
              for (int i = 0; i < o.length; i++) { double t = i / (double) o.length; y += ((wr.nextFloat() * 2 - 1) - y) * .35f; o[i] = (float) (y * Math.pow(1 - t, 2) * .6); }
              add("splash", pcm(o)); }
            add("ding", jingle("E6:1.5", 140, 0.3));
            add("pak", tone(900, 160, 55, 2, 0.8));
            add("punch", tone(320, 90, 70, 2, 0.55));
            add("scrub", tone(1800, 1400, 50, 2, 0.14));
            add("tusok", jingle("C6:0.25 G5:0.25 E6:0.5", 300, 0.2));
            add("static", tone(1000, 1000, 110, 2, 0.35));
            add("flip", tone(420, 640, 45, 0, 0.2));
            add("scare", tone(110, 40, 420, 2, 0.8));
            add("heart", tone(80, 45, 140, 1, 0.7));
            add("ghost", tone(620, 110, 520, 0, 0.28));
            add("tabi", jingle("G5:0.25 C6:0.25 E6:0.5", 280, 0.2));
            add("pop", tone(400, 900, 55, 0, 0.22));
            add("snore", tone(130, 80, 330, 1, 0.22));
        } catch (Throwable ex) {
            // walang audio - tuloy pa rin ang laro
        }
        finishBuild();
    }

    synchronized void finishBuild() { ready = true; apply(); setAmbient(ambWanted); }

    void add(String name, byte[] data) {
        try {
            Clip c = AudioSystem.getClip();
            c.open(fmt, data, 0, data.length);
            gain(c, -7f);
            sfx.put(name, c);
        } catch (Throwable ex) { /* ignore */ }
    }

    static void gain(Clip c, float db) {
        try {
            FloatControl fc = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
            fc.setValue(Math.max(fc.getMinimum(), Math.min(fc.getMaximum(), db)));
        } catch (Throwable ex) { /* ignore */ }
    }

    synchronized void setTrack(String n) {
        wanted = n;
        if (ready) apply();
    }

    synchronized void apply() {
        if (!ready || muted) return;
        if (wanted.equals(current)) return;
        stopMusic();
        current = wanted;
        if (wanted.isEmpty()) return;
        try {
            Clip c = AudioSystem.getClip();
            File f = Px.asset("music/" + wanted + ".wav");
            if (f.isFile()) {
                AudioInputStream ais = AudioSystem.getAudioInputStream(f);
                c.open(ais);
            } else {
                byte[] d = tracks.get(wanted);
                if (d == null) { c.close(); return; }
                c.open(fmt, d, 0, d.length);
            }
            gain(c, musicDb());
            c.loop(Clip.LOOP_CONTINUOUSLY);
            music = c;
        } catch (Throwable ex) { music = null; }
    }

    synchronized void setAmbient(String n) {
        ambWanted = n;
        if (!ready) return;
        if (muted) { stopAmb(); ambNow = ""; return; }
        if (ambWanted.equals(ambNow)) return;
        stopAmb();
        ambNow = ambWanted;
        if (ambWanted.isEmpty()) return;
        try {
            byte[] d = tracks.get(ambWanted);
            if (d == null) return;
            Clip c = AudioSystem.getClip();
            c.open(fmt, d, 0, d.length);
            gain(c, ambDb());
            c.loop(Clip.LOOP_CONTINUOUSLY);
            amb = c;
        } catch (Throwable ex) { amb = null; }
    }

    /** hinihinaan ang musika kapag may boses ng karakter */
    synchronized void duck(boolean on) {
        duckOn = on;
        refreshVolumes();
    }

    synchronized void stopAmb() {
        if (amb != null) {
            try { amb.stop(); amb.close(); } catch (Throwable ex) { /* ignore */ }
            amb = null;
        }
    }

    synchronized void stopMusic() {
        if (music != null) {
            try { music.stop(); music.close(); } catch (Throwable ex) { /* ignore */ }
            music = null;
        }
    }

    synchronized void toggle() {
        muted = !muted;
        if (muted) { stopMusic(); stopAmb(); current = ""; ambNow = ""; }
        else { apply(); setAmbient(ambWanted); }
    }

    void play(String n) {
        if (muted || !ready) return;
        Clip c = sfx.get(n);
        if (c == null) return;
        try { gain(c, -7f + Settings.db(Settings.sfx)); c.stop(); c.setFramePosition(0); c.start(); } catch (Throwable ex) { /* ignore */ }
    }

    float musicDb() { return (current.equals("menu") ? -3f : -9f) - (duckOn ? 9f : 0f) + Settings.db(Settings.music); }
    float ambDb() { return -16f - (duckOn ? 9f : 0f) + Settings.db(Settings.music); }
    synchronized void refreshVolumes() { if (music != null) gain(music, musicDb()); if (amb != null) gain(amb, ambDb()); }

    // ---------- synth
    static int midi(String n) {
        int base;
        switch (n.charAt(0)) {
            case 'C': base = 0; break;
            case 'D': base = 2; break;
            case 'E': base = 4; break;
            case 'F': base = 5; break;
            case 'G': base = 7; break;
            case 'A': base = 9; break;
            default: base = 11; break;
        }
        int i = 1;
        if (i < n.length() && n.charAt(i) == '#') { base++; i++; }
        else if (i < n.length() && n.charAt(i) == 'b') { base--; i++; }
        int oct = Integer.parseInt(n.substring(i));
        return (oct + 1) * 12 + base;
    }

    static double beats(String seq) {
        double b = 0;
        for (String tok : seq.trim().split("\\s+")) {
            int c = tok.indexOf(':');
            if (c > 0) b += Double.parseDouble(tok.substring(c + 1));
        }
        return b;
    }

    static void voice(float[] out, String seq, double bpm, int wave, double vol, double duty) {
        double spb = 60.0 / bpm * SR, pos = 0;
        for (String tok : seq.trim().split("\\s+")) {
            int colon = tok.indexOf(':');
            if (colon <= 0) continue;
            String nm = tok.substring(0, colon);
            double bt = Double.parseDouble(tok.substring(colon + 1));
            int n = (int) (bt * spb), start = (int) pos;
            if (!nm.equals("R")) {
                double f = 440.0 * Math.pow(2, (midi(nm) - 69) / 12.0), ph = 0;
                int gate = (int) (n * 0.92);
                for (int i = 0; i < gate && start + i < out.length; i++) {
                    double env = Math.min(1.0, i / 120.0) * Math.min(1.0, (gate - i) / 300.0) * (1.0 - 0.35 * i / (double) n);
                    ph += f / SR;
                    if (ph >= 1) ph -= 1;
                    double s = (wave == 0) ? (ph < duty ? 1 : -1) : (ph < 0.5 ? 4 * ph - 1 : 3 - 4 * ph);
                    out[start + i] += (float) (s * env * vol);
                }
            }
            pos += n;
        }
    }

    static void drums(float[] out, String seq, double bpm, double vol) {
        double spb = 60.0 / bpm * SR, pos = 0;
        Random r = new Random(1);
        for (String tok : seq.trim().split("\\s+")) {
            int colon = tok.indexOf(':');
            if (colon <= 0) continue;
            char t = tok.charAt(0);
            double bt = Double.parseDouble(tok.substring(colon + 1));
            int start = (int) pos;
            if (t == 'K') {
                int n = (int) (0.18 * SR); double ph = 0;
                for (int i = 0; i < n && start + i < out.length; i++) {
                    double fr = 120 - 90.0 * i / n;
                    ph += fr / SR;
                    out[start + i] += (float) (Math.sin(2 * Math.PI * ph) * (1 - i / (double) n) * vol * 1.4);
                }
            } else if (t == 'S') {
                int n = (int) (0.12 * SR);
                for (int i = 0; i < n && start + i < out.length; i++) {
                    double e = 1 - i / (double) n;
                    out[start + i] += (float) ((r.nextDouble() * 2 - 1) * e * e * vol);
                }
            } else if (t == 'H') {
                int n = (int) (0.04 * SR);
                for (int i = 0; i < n && start + i < out.length; i++) {
                    out[start + i] += (float) ((r.nextDouble() * 2 - 1) * (1 - i / (double) n) * vol * 0.5);
                }
            }
            pos += bt * spb;
        }
    }

    byte[] mix(String lead, String bass, String drum, double bpm, double leadVol, double duty) {
        double b = Math.max(beats(lead), Math.max(beats(bass), drum == null ? 0 : beats(drum)));
        float[] o = new float[(int) (b * 60.0 / bpm * SR)];
        voice(o, lead, bpm, 0, leadVol, duty);
        voice(o, bass, bpm, 1, 0.30, 0.5);
        if (drum != null) drums(o, drum, bpm, 0.22);
        return pcm(o);
    }

    byte[] jingle(String seq, double bpm, double vol) {
        float[] o = new float[(int) (beats(seq) * 60.0 / bpm * SR) + 1500];
        voice(o, seq, bpm, 0, vol, 0.5);
        return pcm(o);
    }

    byte[] tone(double f0, double f1, int ms, int wave, double vol) {
        int n = (int) (SR * ms / 1000.0);
        float[] o = new float[n];
        double ph = 0;
        Random r = new Random(7);
        for (int i = 0; i < n; i++) {
            double t = i / (double) n, f = f0 + (f1 - f0) * t;
            ph += f / SR;
            if (ph >= 1) ph -= 1;
            double s = (wave == 0) ? (ph < 0.5 ? 1 : -1) : (wave == 1 ? (ph < 0.5 ? 4 * ph - 1 : 3 - 4 * ph) : (r.nextDouble() * 2 - 1));
            o[i] = (float) (s * vol * (1 - t));
        }
        return pcm(o);
    }

    // ---------- gitara (Karplus-Strong plucked string)
    static void pluck(float[] out, int start, double freq, double dur, double vol) {
        int n = (int) (dur * SR), p = Math.max(2, (int) (SR / freq));
        float[] buf = new float[p];
        Random r = new Random((long) (freq * 100) + start);
        for (int i = 0; i < p; i++) buf[i] = r.nextFloat() * 2 - 1;
        for (int i = 0; i < p; i++) { float a = buf[i], b = buf[(i + 1) % p]; buf[i] = (a + b) * 0.5f; }   // palambutin ang simula
        for (int i = 0; i < n && start + i < out.length; i++) {
            int ix = i % p; float v = buf[ix], nx = buf[(ix + 1) % p];
            buf[ix] = (v + nx) * 0.5f * 0.9965f;
            double env = Math.min(1.0, i / 40.0) * Math.min(1.0, (n - i) / 900.0);
            out[start + i] += (float) (v * vol * env);
        }
    }

    static double freqOf(String nm) { return 440.0 * Math.pow(2, (midi(nm) - 69) / 12.0); }

    static String[] chordNotes(String c) {
        switch (c) {
            case "G":  return new String[]{"G2", "D3", "G3", "B3", "D4"};
            case "Em": return new String[]{"E2", "B2", "E3", "G3", "B3"};
            case "C":  return new String[]{"C3", "G3", "C4", "E4", "G4"};
            case "D":  return new String[]{"D3", "A3", "D4", "F#4", "A4"};
            case "Am": return new String[]{"A2", "E3", "A3", "C4", "E4"};
            case "F":  return new String[]{"F2", "C3", "F3", "A3", "C4"};
            default:   return new String[]{"G2", "D3", "G3", "B3", "D4"};   // "G" (para sa G major)
        }
    }

    /** gitarang finger-picking: bawat sukat ay 4 na beat, 8 walong-beat na tira + melodiya sa ibabaw */
    byte[] guitarSong(String[] bars, double bpm, String melody) {
        double spb = 60.0 / bpm * SR;
        float[] o = new float[(int) (bars.length * 4 * spb) + (int) (SR * 1.2)];
        int[] pat = {0, 2, 3, 2, 1, 2, 4, 2};
        for (int b = 0; b < bars.length; b++) {
            String[] ch = chordNotes(bars[b]);
            for (int i = 0; i < 8; i++) {
                int st = (int) ((b * 4 + i * 0.5) * spb);
                pluck(o, st, freqOf(ch[pat[i]]), i == 0 ? 1.6 : 0.7, i == 0 ? 0.30 : 0.17);
            }
        }
        double pos = 0;
        for (String tok : melody.trim().split("\\s+")) {
            int c = tok.indexOf(':'); if (c <= 0) continue;
            String nm = tok.substring(0, c); double bt = Double.parseDouble(tok.substring(c + 1));
            if (!nm.equals("R")) pluck(o, (int) (pos * spb), freqOf(nm), bt * 60.0 / bpm + 0.5, 0.26);
            pos += bt;
        }
        return pcm(o);
    }

    // ---------------------------------------------------------------- CINEMATIC NA MUSIKA NG MENU
    /** kinukuha ang tunay na recording (music/kids_laugh.wav) kung mayroon; mono 22050 Hz */
    float[] loadMono(File f) {
        try (AudioInputStream in = AudioSystem.getAudioInputStream(f)) {
            AudioInputStream cv = AudioSystem.getAudioInputStream(fmt, in);
            byte[] b = cv.readAllBytes(); float[] o = new float[b.length / 2];
            for (int i = 0; i < o.length; i++) o[i] = (short) ((b[2 * i] & 0xff) | (b[2 * i + 1] << 8)) / 32768f;
            return o;
        } catch (Throwable ex) { return null; }
    }

    /** isang "ha!" ng batang tumatawa: pulso ng boses -> dalawang formant (patinig A) + hangin */
    static void ha(float[] out, int start, double f0, double vol, long seed) {
        int n = (int) (0.13 * SR); Random r = new Random(seed);
        double y1a = 0, y2a = 0, y1b = 0, y2b = 0, ph = 0;
        double[] ra = res(830, 90), rb = res(1350, 140);
        for (int i = 0; i < n && start + i < out.length; i++) {
            double t = i / SR, f = f0 * (1.0 + 0.06 * Math.sin(t * 38) - 0.25 * t);
            ph += f / SR; if (ph >= 1) ph -= 1;
            double src = (ph < 0.12 ? (1 - ph / 0.12) : 0) * 2 - 0.25 + (r.nextDouble() - 0.5) * 0.35 * Math.exp(-t * 40);   // pulso + hingal
            double a = ra[0] * src - ra[1] * y1a - ra[2] * y2a; y2a = y1a; y1a = a;
            double b = rb[0] * src - rb[1] * y1b - rb[2] * y2b; y2b = y1b; y1b = b;
            double env = Math.min(1, t / 0.012) * Math.exp(-t * 17);
            out[start + i] += (float) ((a + 0.7 * b) * env * vol);
        }
    }
    static double[] res(double fc, double bw) {
        double rr = Math.exp(-Math.PI * bw / SR), th = 2 * Math.PI * fc / SR;
        return new double[]{1 - rr, -2 * rr * Math.cos(th), rr * rr};
    }

    /** ilang bata na magkakasunod na "ha-ha-ha-ha" (magkakaibang tono at oras) */
    static void giggle(float[] out, int start, long seed, double vol) {
        Random r = new Random(seed);
        int kids = 3 + r.nextInt(2);
        for (int k = 0; k < kids; k++) {
            double f0 = 430 + r.nextInt(240), gap = 0.15 + r.nextDouble() * 0.05; int hs = 4 + r.nextInt(3);
            int st = start + (int) (r.nextDouble() * 0.25 * SR);
            for (int h = 0; h < hs; h++) ha(out, st + (int) (h * gap * SR), f0 * (1 - h * 0.025), vol * (1 - h * 0.1), seed * 31 + k * 7 + h);
        }
    }

    /** ang LUMANG tema (lullaby) + tawanan ng mga batang naglalaro pagkatapos nito */
    byte[] lullabyWithLaughter(byte[] base) {
        int n = base.length / 2, tailLen = (int) (SR * 7.0), len = n + tailLen;
        float[] o = new float[len];
        for (int i = 0; i < n; i++) o[i] = ((short) ((base[2 * i] & 0xff) | (base[2 * i + 1] << 8))) / 32768f * 1.25f;
        File real = Px.asset("music/kids_laugh.wav"); float[] rl = real.isFile() ? loadMono(real) : null;
        double[] when = {n / (double) SR - 1.5, n / (double) SR + 1.2, n / (double) SR + 3.6};
        for (int k = 0; k < when.length; k++) {
            int st = (int) (when[k] * SR);
            if (rl != null) { for (int i = 0; i < rl.length && st + i < len; i++) o[st + i] += rl[i] * 0.55f; }
            else giggle(o, st, 100 + k, 0.17);
        }
        for (int i = 0; i < len; i++) o[i] = (float) Math.tanh(o[i] * 1.2) / 0.95f;
        return pcm(o);
    }

    byte[] menuTrack() {
        // ---- RONDALLA WALTZ (3/4): gitara (bass + strum), banduria na tremolo, malambot na pad
        String[] bars = {"G", "G", "Em", "Em", "C", "C", "D", "D", "G", "G", "Em", "Em", "C", "Am", "D", "G"};
        String mel = "B4:1 D5:1 G5:1  F#5:1.5 E5:0.5 D5:1  E5:1 G5:1 B5:1  A5:2 G5:1  "
                   + "G5:1 E5:1 C5:1  D5:1.5 E5:0.5 G5:1  A5:1 F#5:1 D5:1  D5:3  "
                   + "B4:1 D5:1 G5:1  B5:1.5 A5:0.5 G5:1  G5:1 E5:1 B4:1  E5:2 R:1  "
                   + "C5:1 E5:1 G5:1  A5:1.5 G5:0.5 E5:1  F#5:1 A5:1 D6:1  G5:3";
        double bpm = 88, spb = 60.0 / bpm * SR, barS = 3 * spb;
        int body = (int) (bars.length * barS), len = body + (int) (SR * 2.5);
        float[] o = new float[len];
        for (int b = 0; b < bars.length; b++) {
            String[] ch = chordNotes(bars[b]);
            pluck(o, (int) (b * barS), freqOf(ch[0]), 1.4, 0.34);   // bass sa unang beat
            for (int beat = 1; beat <= 2; beat++) {                  // strum sa beat 2 at 3
                int st = (int) ((b * 3 + beat) * spb);
                for (int k = 1; k < ch.length; k++) pluck(o, st + (int) (k * 0.012 * SR), freqOf(ch[k]), 0.55, 0.12);
            }
            for (int k = 1; k < ch.length; k++) {   // malambot na pad
                double fr = freqOf(ch[k]);
                int st = (int) (b * barS), n = (int) (barS + SR * 0.8);
                for (int i = 0; i < n && st + i < len; i++) {
                    double t = i / SR, tot = n / SR, env = Math.min(1, t / 1.0) * Math.min(1, (tot - t) / 0.8);
                    o[st + i] += (float) ((Math.sin(2 * Math.PI * fr * t) + 0.5 * Math.sin(2 * Math.PI * fr * 1.003 * t + 1)) * 0.016 * env);
                }
            }
        }
        double pos = 0;
        for (String tok : mel.trim().split("\\s+")) {   // banduria: mabilis na paulit-ulit na tira (tremolo)
            int c = tok.indexOf(':'); if (c <= 0) continue;
            String nm = tok.substring(0, c); double bt = Double.parseDouble(tok.substring(c + 1));
            if (!nm.equals("R")) {
                double f = freqOf(nm); int reps = Math.max(1, (int) Math.round(bt * 5));
                for (int r2 = 0; r2 < reps; r2++) pluck(o, (int) ((pos + r2 * bt / reps) * spb), f, 0.28 + 0.1 * (reps - r2 > 1 ? 0 : 1), 0.15 * (r2 == 0 ? 1.4 : 1.0) * (1 - 0.35 * r2 / reps));
            }
            pos += bt;
        }
        // mga kuliglig sa gabi (mahinang huni)
        for (int k = 0; k < 40; k++) {
            int st = (int) ((k * 1.13) % 40.0 * SR) % Math.max(1, body);
            for (int p3 = 0; p3 < 3; p3++) for (int i = 0; i < (int) (0.045 * SR) && st + (int) (p3 * 0.07 * SR) + i < len; i++) {
                double t = i / SR; o[st + (int) (p3 * 0.07 * SR) + i] += (float) (Math.sin(2 * Math.PI * (4300 + (k % 4) * 90) * t) * Math.sin(Math.PI * i / (0.045 * SR)) * 0.006);
            }
        }
        // alon ng dagat (humihinga ang ingay)
        Random r = new Random(5); double lp = 0, lp2 = 0;
        for (int i = 0; i < len; i++) {
            double t = i / SR, sw = 0.5 + 0.5 * Math.sin(2 * Math.PI * t / 8.5 - 1.2);
            lp += (r.nextDouble() * 2 - 1 - lp) * (0.015 + 0.03 * sw); lp2 += (lp - lp2) * 0.12;
            o[i] += (float) (lp2 * (0.15 + 0.5 * sw * sw) * 0.45);
        }
        // tawanan ng mga bata sa ilang bahagi
        File real = Px.asset("music/kids_laugh.wav"); float[] rl = real.isFile() ? loadMono(real) : null;
        double[] when = {4.0, 12.5, 21.0, 27.0};
        for (int k = 0; k < when.length; k++) {
            int st = (int) (when[k] * SR);
            if (rl != null) { for (int i = 0; i < rl.length && st + i < len; i++) o[st + i] += rl[i] * 0.6f; }
            else giggle(o, st, 100 + k, 0.17);
        }
        // alingawngaw
        float[] w = o.clone();
        int[] tap = {(int) (0.23 * SR), (int) (0.41 * SR), (int) (0.67 * SR), (int) (0.97 * SR)}; double[] g = {0.28, 0.2, 0.14, 0.09};
        for (int k = 0; k < tap.length; k++) for (int i = tap[k]; i < len; i++) o[i] += w[i - tap[k]] * (float) g[k];
        // seamless loop: ihalo ang buntot sa simula
        int tail = len - body;
        for (int i = 0; i < tail; i++) { double f = i / (double) tail; o[i] += o[body + i] * (float) (1 - f); }
        float[] out = java.util.Arrays.copyOf(o, body);
        for (int i = 0; i < out.length; i++) out[i] = (float) Math.tanh(out[i] * 1.5);
        float mx = 0; for (float v : out) mx = Math.max(mx, Math.abs(v));
        if (mx > 0) for (int i = 0; i < out.length; i++) out[i] *= 0.95f / mx;
        return pcm(out);
    }

    static byte[] pcm(float[] o) {
        byte[] d = new byte[o.length * 2];
        for (int i = 0; i < o.length; i++) {
            float v = Math.max(-1f, Math.min(1f, o[i] * 0.8f));
            short s = (short) (v * 32767);
            d[2 * i] = (byte) (s & 0xff);
            d[2 * i + 1] = (byte) ((s >> 8) & 0xff);
        }
        return d;
    }
}
