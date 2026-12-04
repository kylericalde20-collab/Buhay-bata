import java.util.*;

/** Maliit na JSON reader/writer (walang external library). Map / List / String / Double / Boolean / null. */
final class Json {
    private final String s; private int i;
    private Json(String s) { this.s = s; }

    static Object parse(String text) { Json j = new Json(text); j.ws(); Object v = j.val(); return v; }

    private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

    private Object val() {
        ws();
        char c = s.charAt(i);
        if (c == '{') {
            Map<String, Object> m = new LinkedHashMap<>(); i++; ws();
            if (s.charAt(i) == '}') { i++; return m; }
            while (true) { ws(); String k = str(); ws(); i++; /* : */ m.put(k, val()); ws(); char d = s.charAt(i++); if (d == '}') return m; }
        }
        if (c == '[') {
            List<Object> l = new ArrayList<>(); i++; ws();
            if (s.charAt(i) == ']') { i++; return l; }
            while (true) { l.add(val()); ws(); char d = s.charAt(i++); if (d == ']') return l; }
        }
        if (c == '"') return str();
        if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
        if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
        if (s.startsWith("null", i)) { i += 4; return null; }
        int st = i; while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        return Double.parseDouble(s.substring(st, i));
    }

    private String str() {
        StringBuilder b = new StringBuilder(); i++;
        while (true) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c == '\\') {
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': b.append('\n'); break; case 't': b.append('\t'); break; case 'r': b.append('\r'); break;
                    case 'u': b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; break;
                    default: b.append(e);
                }
            } else b.append(c);
        }
    }

    static String write(Object o) { StringBuilder b = new StringBuilder(); w(b, o); return b.toString(); }

    @SuppressWarnings("unchecked")
    private static void w(StringBuilder b, Object o) {
        if (o == null) b.append("null");
        else if (o instanceof String) { b.append('"'); for (char c : ((String) o).toCharArray()) { if (c == '"' || c == '\\') b.append('\\').append(c); else if (c == '\n') b.append("\\n"); else if (c < 32) b.append(' '); else b.append(c); } b.append('"'); }
        else if (o instanceof Boolean) b.append(o);
        else if (o instanceof Number) { double d = ((Number) o).doubleValue(); if (d == Math.rint(d) && Math.abs(d) < 1e15) b.append((long) d); else b.append(d); }
        else if (o instanceof Map) { b.append('{'); boolean f = true; for (Map.Entry<String, Object> e : ((Map<String, Object>) o).entrySet()) { if (!f) b.append(','); f = false; w(b, e.getKey()); b.append(':'); w(b, e.getValue()); } b.append('}'); }
        else if (o instanceof Iterable) { b.append('['); boolean f = true; for (Object x : (Iterable<Object>) o) { if (!f) b.append(','); f = false; w(b, x); } b.append(']'); }
        else w(b, o.toString());
    }

    /** ayudang gumawa ng Map: Json.obj("a", 1, "b", "x") */
    static Map<String, Object> obj(Object... kv) { Map<String, Object> m = new LinkedHashMap<>(); for (int k = 0; k + 1 < kv.length; k += 2) m.put((String) kv[k], kv[k + 1]); return m; }
}
