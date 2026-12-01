/*
 * ============================================================================
 *  MEDIUM 01 : TIME BASED KEY-VALUE STORE                     LeetCode #981
 *  https://leetcode.com/problems/time-based-key-value-store/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java M01_TimeMap.java
 * ============================================================================
 *
 *  PROBLEM
 *    set(key, value, timestamp); get(key, timestamp) = the value with the LARGEST timestamp
 *    <= the given one, or "". Timestamps of set calls are strictly increasing.
 *      set(foo,bar,1); get(foo,1) bar; get(foo,3) bar; set(foo,bar2,4); get(foo,4) bar2; get(foo,5) bar2
 *
 *  HOW TO THINK ABOUT IT
 *    Per key, a list of (timestamp, value). Because sets come in increasing time order,
 *    appending keeps each list SORTED -> get = binary search for the last timestamp <= t
 *    ("upper bound - 1").
 *        foo: [(1,bar), (4,bar2)]   get 3 -> last <= 3 is index 0 -> bar
 *
 *  APPROACH 1 · SCAN THE KEY'S VERSIONS                  get O(v)
 *  APPROACH 2 · APPEND + BINARY SEARCH (best)            set O(1), get O(log v)
 *  APPROACH 3 · TreeMap<timestamp, value> PER KEY        set/get O(log v) (no ordering assumption)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:  "Walk the key's versions keeping the newest one not after t."
 *    BS:    "Each key's list is sorted by time because timestamps increase; binary search the last
 *            entry ≤ t."
 *    Tree:  "If timestamps could arrive out of order, a TreeMap per key with floorEntry does it."
 *
 *  EDGE CASES   query before the first set -> ""; unknown key -> "".
 * ============================================================================
 */

import java.util.*;

public class M01_TimeMap {

    interface TM { void set(String k, String v, int t); String get(String k, int t); }

    static class Scan implements TM {
        final Map<String, List<Object[]>> m = new HashMap<>();
        public void set(String k, String v, int t) { m.computeIfAbsent(k, x -> new ArrayList<>()).add(new Object[]{t, v}); }
        public String get(String k, int t) { String best = ""; int bt = -1; for (Object[] e : m.getOrDefault(k, List.of())) if ((int) e[0] <= t && (int) e[0] > bt) { bt = (int) e[0]; best = (String) e[1]; } return best; }
    }

    static class TimeMap implements TM {
        private final Map<String, List<Integer>> times = new HashMap<>();
        private final Map<String, List<String>> vals = new HashMap<>();
        public void set(String key, String value, int timestamp) {
            times.computeIfAbsent(key, x -> new ArrayList<>()).add(timestamp);
            vals.computeIfAbsent(key, x -> new ArrayList<>()).add(value);
        }
        public String get(String key, int timestamp) {
            List<Integer> ts = times.get(key);
            if (ts == null) return "";
            int lo = 0, hi = ts.size() - 1, ans = -1;
            while (lo <= hi) { int mid = (lo + hi) >>> 1; if (ts.get(mid) <= timestamp) { ans = mid; lo = mid + 1; } else hi = mid - 1; }
            return ans < 0 ? "" : vals.get(key).get(ans);
        }
    }

    static class TreeTM implements TM {
        final Map<String, TreeMap<Integer, String>> m = new HashMap<>();
        public void set(String k, String v, int t) { m.computeIfAbsent(k, x -> new TreeMap<>()).put(t, v); }
        public String get(String k, int t) { TreeMap<Integer, String> tm = m.get(k); if (tm == null) return ""; Map.Entry<Integer, String> e = tm.floorEntry(t); return e == null ? "" : e.getValue(); }
    }

    public static void main(String[] args) {
        TimeMap tm = new TimeMap();
        tm.set("foo", "bar", 1);
        List<String> got = new ArrayList<>(List.of(tm.get("foo", 1), tm.get("foo", 3)));
        tm.set("foo", "bar2", 4);
        got.addAll(List.of(tm.get("foo", 4), tm.get("foo", 5)));
        check("example", List.of("bar", "bar", "bar2", "bar2"), got);
        Random r = new Random(218);
        for (int t = 0; t < 100; t++) {
            TM a = new Scan(), b = new TimeMap(), c = new TreeTM();
            int time = 0;
            for (int op = 0; op < 60; op++) {
                String k = "k" + r.nextInt(3);
                if (r.nextBoolean()) { time += 1 + r.nextInt(3); String v = "v" + r.nextInt(100); a.set(k, v, time); b.set(k, v, time); c.set(k, v, time); }
                else { int q = r.nextInt(time + 3); String w = a.get(k, q); same("bs", w, b.get(k, q)); same("tree", w, c.get(k, q)); }
            }
        }
        summary();
    }

    // ─────────────────────────── tiny test helper ───────────────────────────
    static int passed = 0, total = 0;

    static void check(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        System.out.printf("   %s  %-44s -> %s%s%n", e.equals(a) ? "PASS" : "FAIL", label, a,
                e.equals(a) ? "" : "   (expected " + e + ")");
    }

    /** Silent check used by random tests: prints only when something is wrong. */
    static void same(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        else System.out.printf("   FAIL  %s -> %s   (expected %s)%n", label, a, e);
    }

    static String fmt(Object o) {
        if (o instanceof int[] x) return Arrays.toString(x);
        if (o instanceof long[] x) return Arrays.toString(x);
        if (o instanceof double[] x) return Arrays.toString(x);
        if (o instanceof boolean[] x) return Arrays.toString(x);
        if (o instanceof char[] x) return new String(x);
        if (o instanceof Object[] x) return Arrays.deepToString(x);
        if (o instanceof Double d) return String.format("%.5f", d);
        if (o instanceof Collection<?> c) { StringJoiner j = new StringJoiner(", ", "[", "]"); for (Object x : c) j.add(fmt(x)); return j.toString(); }
        return String.valueOf(o);
    }

    static int[] randArray(Random r, int n, int lo, int hi) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = lo + r.nextInt(hi - lo + 1);
        return a;
    }

    static String randString(Random r, int n, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(alphabet.charAt(r.nextInt(alphabet.length())));
        return sb.toString();
    }

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
