import java.util.*;

/** napakaliit na JSON reader para sa Malayang Mundo (walang library) */
final class Jx {
    private final String s; private int i;
    private Jx(String s) { this.s = s; }
    static Object parse(String s) { try { return new Jx(s).val(); } catch (RuntimeException e) { return null; } }

    private void ws() { while (i < s.length() && s.charAt(i) <= ' ') i++; }
    private Object val() {
        ws(); char c = s.charAt(i);
        if (c == '{') {
            i++; Map<String, Object> m = new HashMap<>(); ws();
            if (s.charAt(i) == '}') { i++; return m; }
            while (true) { ws(); String k = str(); ws(); i++; m.put(k, val()); ws(); if (s.charAt(i++) == '}') return m; }
        }
        if (c == '[') {
            i++; List<Object> l = new ArrayList<>(); ws();
            if (s.charAt(i) == ']') { i++; return l; }
            while (true) { l.add(val()); ws(); if (s.charAt(i++) == ']') return l; }
        }
        if (c == '"') return str();
        if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
        if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
        if (s.startsWith("null", i)) { i += 4; return null; }
        int j = i; while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        return Double.parseDouble(s.substring(j, i));
    }
    private String str() {
        i++; StringBuilder b = new StringBuilder();
        while (true) {
            char c = s.charAt(i++); if (c == '"') break;
            if (c == '\\') { char e = s.charAt(i++); if (e == 'n') b.append('\n'); else if (e == 'u') { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; } else b.append(e); }
            else b.append(c);
        }
        return b.toString();
    }

    static int I(Object o) { return o instanceof Double ? (int) Math.round((Double) o) : 0; }
    static double D(Object o) { return o instanceof Double ? (Double) o : 0; }
    static String S(Object o) { return o == null ? "" : o.toString(); }
    @SuppressWarnings("unchecked") static List<Object> L(Object o) { return o instanceof List ? (List<Object>) o : new ArrayList<>(); }
    @SuppressWarnings("unchecked") static Map<String, Object> M(Object o) { return o instanceof Map ? (Map<String, Object>) o : new HashMap<>(); }
    static String esc(String v) { return v.replace("\\", "\\\\").replace("\"", "\\\""); }
}
