import java.io.*;
import java.util.*;
import java.util.regex.*;

/**
 * Pangalan-ng-file helper para sa voice-over.
 * I-record ang mga linya NANG PAUNLAD (001, 002, 003...) at pangalanan ang file ng  001.wav, 002.wav ...
 * Ilagay sa  voice/<tauhan>/  at patakbuhin:      java VoiceRename            (lahat ng tauhan)
 *                                                  java VoiceRename kim kyle   (piling tauhan lang)
 * Ipapalit nito ang 001.wav -> tamang pangalan na kailangan ng laro (ayon sa _MGA_LINYA_<TAUHAN>.txt).
 */
public class VoiceRename {
    public static void main(String[] args) throws Exception {
        File root = new File("voice");
        if (!root.isDirectory()) root = new File("../voice");
        if (!root.isDirectory()) { System.out.println("Hindi makita ang folder 'voice'. Patakbuhin ito sa folder na may voice/."); return; }
        List<File> dirs = new ArrayList<>();
        if (args.length > 0) for (String s : args) dirs.add(new File(root, s));
        else { File[] all = root.listFiles(File::isDirectory); if (all != null) dirs.addAll(Arrays.asList(all)); }
        Pattern map = Pattern.compile("^(\\d{3})\\.\\s+(\\S+\\.wav)\\s*$"), num = Pattern.compile("^(\\d{1,3})\\.wav$", Pattern.CASE_INSENSITIVE);
        int renamed = 0, skipped = 0;
        for (File d : dirs) {
            if (!d.isDirectory()) { System.out.println("Walang folder: " + d); continue; }
            File[] sc = d.listFiles((dd, n) -> n.startsWith("_MGA_LINYA_") && n.endsWith(".txt"));
            if (sc == null || sc.length == 0) { System.out.println(d.getName() + ": walang _MGA_LINYA_ file"); continue; }
            Map<Integer, String> names = new HashMap<>();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(sc[0]), "UTF-8"))) {
                String ln; while ((ln = br.readLine()) != null) { Matcher m = map.matcher(ln); if (m.matches()) names.put(Integer.parseInt(m.group(1)), m.group(2)); }
            }
            File[] fs = d.listFiles();
            if (fs == null) continue;
            for (File f : fs) {
                Matcher m = num.matcher(f.getName());
                if (!m.matches()) continue;
                String to = names.get(Integer.parseInt(m.group(1)));
                if (to == null) { System.out.println("  " + d.getName() + "/" + f.getName() + ": walang linyang may ganitong numero"); skipped++; continue; }
                File target = new File(d, to);
                if (target.exists()) { System.out.println("  " + d.getName() + "/" + to + " ay nandiyan na, nilaktawan ang " + f.getName()); skipped++; continue; }
                if (f.renameTo(target)) { renamed++; System.out.println("  " + d.getName() + ": " + f.getName() + " -> " + to); } else skipped++;
            }
        }
        System.out.println("Tapos: " + renamed + " ang napalitan ng pangalan, " + skipped + " ang nilaktawan.");
    }
}
