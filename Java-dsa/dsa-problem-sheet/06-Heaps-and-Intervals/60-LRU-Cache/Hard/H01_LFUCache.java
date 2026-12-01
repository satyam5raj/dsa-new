/*
 * ============================================================================
 *  HARD 01 : LFU CACHE                                        LeetCode #460
 *  https://leetcode.com/problems/lfu-cache/
 *  Stage 6 · Pattern 60 · LRU Cache
 *  Run:  java H01_LFUCache.java
 * ============================================================================
 *
 *  PROBLEM
 *    get / put in O(1). When full, evict the key with the LOWEST use count; among ties, the
 *    least recently used. A new key starts with count 1; get and put both increment.
 *      cap 2: put(1,1) put(2,2) get(1)=1 put(3,3)[evicts 2] get(2)=-1 get(3)=3
 *      put(4,4)[1 and 3 both count 2; 1 is older -> evict 1] get(1)=-1 get(3)=3 get(4)=4
 *
 *  HOW TO THINK ABOUT IT
 *    LRU inside each frequency:
 *      vals:    key -> value
 *      counts:  key -> frequency
 *      buckets: frequency -> LinkedHashSet of keys (insertion order = recency within that freq)
 *      minFreq: the smallest frequency that has keys
 *    touch(key): move it from bucket f to bucket f+1 (append = most recent); if bucket f
 *                emptied and f == minFreq, minFreq++.
 *    evict:      the FIRST key of buckets[minFreq].
 *    new key:    goes into bucket 1 and minFreq = 1.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Store (count, lastUsed) per key; scan for the victim -> O(n) eviction.
 *    2. TreeSet ordered by (count, lastUsed) -> O(log n).
 *    3. Frequency buckets of LRU lists + minFreq -> O(1).
 *
 *  APPROACH 1 · SCAN FOR (min count, oldest)             evict O(n)
 *  APPROACH 2 · TREESET OF (count, time, key)            O(log n)
 *  APPROACH 3 · FREQ BUCKETS + minFreq (best)            O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Counts only ever increase by 1, so minFreq can be maintained without searching: it only
 *    changes when its bucket empties (+1) or a new key arrives (reset to 1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:  "Keep count and last-use time; on eviction find the smallest (count, time)."
 *    Tree:  "A sorted set by (count, time) gives the victim at first(); updates remove and reinsert."
 *    Bucket:"Group keys by frequency, each group an insertion-ordered set (an LRU list). Track the
 *            minimum frequency. A use moves the key up one bucket; eviction takes the oldest key in
 *            the minimum bucket."
 *
 *  EDGE CASES   capacity 0 (put does nothing); put on an existing key (update + count++).
 * ============================================================================
 */

import java.util.*;

public class H01_LFUCache {

    interface Cache { int get(int k); void put(int k, int v); }

    static class Scan implements Cache {
        final int cap; long clock = 0;
        final Map<Integer, long[]> m = new HashMap<>();               // key -> {value, count, time}
        Scan(int cap) { this.cap = cap; }
        public int get(int k) { long[] e = m.get(k); if (e == null) return -1; e[1]++; e[2] = ++clock; return (int) e[0]; }
        public void put(int k, int v) {
            if (cap == 0) return;
            long[] e = m.get(k);
            if (e != null) { e[0] = v; e[1]++; e[2] = ++clock; return; }
            if (m.size() == cap) {
                int victim = -1; long[] best = null;
                for (var x : m.entrySet()) { long[] y = x.getValue(); if (best == null || y[1] < best[1] || (y[1] == best[1] && y[2] < best[2])) { best = y; victim = x.getKey(); } }
                m.remove(victim);
            }
            m.put(k, new long[]{v, 1, ++clock});
        }
    }

    static class LFUCache implements Cache {
        private final int capacity;
        private final Map<Integer, Integer> vals = new HashMap<>(), counts = new HashMap<>();
        private final Map<Integer, LinkedHashSet<Integer>> buckets = new HashMap<>();
        private int minFreq = 0;
        LFUCache(int capacity) { this.capacity = capacity; }
        private void touch(int key) {
            int f = counts.get(key);
            counts.put(key, f + 1);
            LinkedHashSet<Integer> b = buckets.get(f);
            b.remove(key);
            if (b.isEmpty()) { buckets.remove(f); if (minFreq == f) minFreq++; }
            buckets.computeIfAbsent(f + 1, x -> new LinkedHashSet<>()).add(key);
        }
        public int get(int key) {
            if (!vals.containsKey(key)) return -1;
            touch(key);
            return vals.get(key);
        }
        public void put(int key, int value) {
            if (capacity == 0) return;
            if (vals.containsKey(key)) { vals.put(key, value); touch(key); return; }
            if (vals.size() == capacity) {
                LinkedHashSet<Integer> b = buckets.get(minFreq);
                int victim = b.iterator().next();                       // oldest in the lowest bucket
                b.remove(victim);
                if (b.isEmpty()) buckets.remove(minFreq);
                vals.remove(victim); counts.remove(victim);
            }
            vals.put(key, value); counts.put(key, 1);
            buckets.computeIfAbsent(1, x -> new LinkedHashSet<>()).add(key);
            minFreq = 1;
        }
    }

    public static void main(String[] args) {
        LFUCache c = new LFUCache(2);
        List<Integer> got = new ArrayList<>();
        c.put(1, 1); c.put(2, 2); got.add(c.get(1)); c.put(3, 3); got.add(c.get(2)); got.add(c.get(3));
        c.put(4, 4); got.add(c.get(1)); got.add(c.get(3)); got.add(c.get(4));
        check("example", List.of(1, -1, 3, -1, 3, 4), got);
        Random r = new Random(203);
        for (int t = 0; t < 150; t++) {
            int cap = r.nextInt(5);
            Cache a = new Scan(cap), b = new LFUCache(cap);
            for (int op = 0; op < 60; op++) {
                int k = r.nextInt(8);
                if (r.nextBoolean()) { int v = r.nextInt(100); a.put(k, v); b.put(k, v); }
                else same("get", a.get(k), b.get(k));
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
