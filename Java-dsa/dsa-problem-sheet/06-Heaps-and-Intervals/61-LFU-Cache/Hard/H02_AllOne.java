/*
 * ============================================================================
 *  HARD 02 : ALL O`ONE DATA STRUCTURE  (revisited)            LeetCode #432
 *  https://leetcode.com/problems/all-oone-data-structure/
 *  Stage 6 · Pattern 61 · LFU Cache
 *  Run:  java H02_AllOne.java
 *  Full write-up (TreeMap vs DLL of count buckets): 06-Heaps-and-Intervals/60-LRU-Cache/Hard/H02_AllOne.java
 * ============================================================================
 *
 *  WHY IT'S AN LFU-STYLE PROBLEM
 *    Same skeleton as LFU: keys grouped by COUNT, counts change by ±1, and we need the min
 *    and max count group. LFU only needs minFreq (and only goes up between inserts); here
 *    counts also go DOWN and we need both ends, so the groups live in a linked list ordered
 *    by count (head = min, tail = max) — neighbours are always the ±1 destination.
 *    This file builds the TreeMap version (O(log n), simplest correct code) and checks it
 *    against a brute-force recount.
 *
 *  APPROACH 1 · COUNT MAP + SCAN FOR MIN/MAX             O(n) queries
 *  APPROACH 2 · TreeMap<count, keys>                     O(log n)
 *  APPROACH 3 · DLL OF COUNT BUCKETS (full write-up)     O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Like LFU, keys sit in buckets by count. A TreeMap gives min and max buckets in O(log n); for
 *     O(1), link the buckets in count order — a ±1 change only moves a key to an adjacent bucket."
 * ============================================================================
 */

import java.util.*;

public class H02_AllOne {

    static class Scan {
        final Map<String, Integer> c = new HashMap<>();
        void inc(String k) { c.merge(k, 1, Integer::sum); }
        void dec(String k) { if (c.merge(k, -1, Integer::sum) == 0) c.remove(k); }
        int maxC() { return c.isEmpty() ? 0 : Collections.max(c.values()); }
        int minC() { return c.isEmpty() ? 0 : Collections.min(c.values()); }
    }

    static class AllOne {
        private final Map<String, Integer> cnt = new HashMap<>();
        private final TreeMap<Integer, Set<String>> byCount = new TreeMap<>();
        private void move(String k, int from, int to) {
            if (from > 0) { Set<String> s = byCount.get(from); s.remove(k); if (s.isEmpty()) byCount.remove(from); }
            if (to > 0) { byCount.computeIfAbsent(to, x -> new HashSet<>()).add(k); cnt.put(k, to); } else cnt.remove(k);
        }
        void inc(String key) { int c = cnt.getOrDefault(key, 0); move(key, c, c + 1); }
        void dec(String key) { int c = cnt.get(key); move(key, c, c - 1); }
        String getMaxKey() { return byCount.isEmpty() ? "" : byCount.lastEntry().getValue().iterator().next(); }
        String getMinKey() { return byCount.isEmpty() ? "" : byCount.firstEntry().getValue().iterator().next(); }
    }

    public static void main(String[] args) {
        AllOne a = new AllOne();
        a.inc("hello"); a.inc("hello");
        List<String> got = new ArrayList<>(List.of(a.getMaxKey(), a.getMinKey()));
        a.inc("leet");
        got.addAll(List.of(a.getMaxKey(), a.getMinKey()));
        check("example", List.of("hello", "hello", "hello", "leet"), got);
        Random r = new Random(209);
        for (int t = 0; t < 100; t++) {
            Scan s = new Scan(); AllOne b = new AllOne();
            for (int op = 0; op < 80; op++) {
                String k = "k" + r.nextInt(6);
                if (r.nextBoolean() || !s.c.containsKey(k)) { s.inc(k); b.inc(k); } else { s.dec(k); b.dec(k); }
                String mx = b.getMaxKey(), mn = b.getMinKey();
                same("max", s.maxC(), mx.isEmpty() ? 0 : s.c.get(mx));
                same("min", s.minC(), mn.isEmpty() ? 0 : s.c.get(mn));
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
