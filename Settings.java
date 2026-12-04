import java.io.*;
import java.util.Properties;

/** MGA SETTING: musika, tunog (sfx), liwanag. Nase-save sa  <user home>/.buhaybata/settings.properties */
final class Settings {
    static int music = 7, sfx = 8, light = 10;   // 0..10
    static { load(); }

    static File file() { return new File(new File(System.getProperty("user.home", "."), ".buhaybata"), "settings.properties"); }

    static void load() {
        try (Reader r = new InputStreamReader(new FileInputStream(file()), "UTF-8")) {
            Properties p = new Properties(); p.load(r);
            music = clamp(Integer.parseInt(p.getProperty("music", "7"))); sfx = clamp(Integer.parseInt(p.getProperty("sfx", "8"))); light = Math.max(3, clamp(Integer.parseInt(p.getProperty("light", "10"))));
        } catch (Exception e) { /* default */ }
    }

    static void save() {
        try {
            File f = file(); f.getParentFile().mkdirs();
            Properties p = new Properties(); p.setProperty("music", "" + music); p.setProperty("sfx", "" + sfx); p.setProperty("light", "" + light);
            try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) { p.store(w, "Buhay Bata settings"); }
        } catch (Exception e) { /* ignore */ }
    }

    static int clamp(int v) { return Math.max(0, Math.min(10, v)); }

    /** 0..10 -> dB (0 = tahimik) */
    static float db(int v) { return v <= 0 ? -80f : (float) (20 * Math.log10(v / 7.0)); }

    /** madilim na patong kapag mababa ang liwanag */
    static int darkAlpha() { return (10 - light) * 20; }
}
