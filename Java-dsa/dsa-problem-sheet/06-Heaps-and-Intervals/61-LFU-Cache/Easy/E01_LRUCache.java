/*
 * ============================================================================
 *  EASY 01 : LRU CACHE  (revisited as a one-bucket LFU)        LeetCode #146
 *  https://leetcode.com/problems/lru-cache/
 *  Stage 6 · Pattern 61 · LFU Cache
 *  Run:  java E01_LRUCache.java
 *  Full write-up (timestamps, HashMap + DLL, LinkedHashMap):
 *    06-Heaps-and-Intervals/60-LRU-Cache/Medium/M01_LRUCache.java
 * ============================================================================
 *
 *  WHY IT'S HERE
 *    LFU = "frequency buckets, each bucket an LRU list". If you ignore frequency (one
 *    bucket for everything), LFU degenerates to LRU. Building LRU with a LinkedHashSet of
 *    keys (insertion order = recency, re-insert to refresh) is exactly the bucket used in
 *    the LFU solution — learn it here, reuse it there.
 *
 *  APPROACH 1 · HASHMAP + HAND-BUILT DLL (full write-up)   O(1)
 *  APPROACH 2 · HASHMAP + ONE LinkedHashSet BUCKET         O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A LinkedHashSet keeps keys in insertion order with O(1) remove; refreshing a key is remove +
 *     add, and the eldest key is the first in iteration order — that's the LRU victim."
 * ============================================================================
 */

import java.util.*;

public class E01_LRUCache {

    static class Timestamps {
        final int cap; long clock = 0; final Map<Integer, long[]> m = new HashMap<>();
        Timestamps(int cap) { this.cap = cap; }
        int get(int k) { long[] e = m.get(k); if (e == null) return -1; e[1] = ++clock; return (int) e[0]; }
        void put(int k, int v) {
            if (m.containsKey(k)) { m.get(k)[0] = v; m.get(k)[1] = ++clock; return; }
            if (m.size() == cap) { int victim = -1; long t = Long.MAX_VALUE; for (var e : m.entrySet()) if (e.getValue()[1] < t) { t = e.getValue()[1]; victim = e.getKey(); } m.remove(victim); }
            m.put(k, new long[]{v, ++clock});
        }
    }

    static class LRUCache {
        private final int capacity;
        private final Map<Integer, Integer> vals = new HashMap<>();
        private final LinkedHashSet<Integer> order = new LinkedHashSet<>();   // oldest first
        LRUCache(int capacity) { this.capacity = capacity; }
        int get(int key) {
            if (!vals.containsKey(key)) return -1;
            order.remove(key); order.add(key);                         // refresh
            return vals.get(key);
        }
        void put(int key, int value) {
            if (vals.containsKey(key)) { order.remove(key); }
            else if (vals.size() == capacity) { int eldest = order.iterator().next(); order.remove(eldest); vals.remove(eldest); }
            vals.put(key, value); order.add(key);
        }
    }

    public static void main(String[] args) {
        LRUCache c = new LRUCache(2);
        List<Integer> got = new ArrayList<>();
        c.put(1, 1); c.put(2, 2); got.add(c.get(1)); c.put(3, 3); got.add(c.get(2)); c.put(4, 4);
        got.add(c.get(1)); got.add(c.get(3)); got.add(c.get(4));
        check("example", List.of(1, -1, -1, 3, 4), got);
        Random r = new Random(205);
        for (int t = 0; t < 100; t++) {
            int cap = 1 + r.nextInt(5);
            Timestamps a = new Timestamps(cap); LRUCache b = new LRUCache(cap);
            for (int op = 0; op < 60; op++) {
                int k = r.nextInt(8);
                if (r.nextBoolean()) { int v = r.nextInt(100); a.put(k, v); b.put(k, v); } else same("get", a.get(k), b.get(k));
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
