/*
 * ============================================================================
 *  EASY 02 : DESIGN HASHSET                                   LeetCode #705
 *  https://leetcode.com/problems/design-hashset/
 *  Stage 6 · Pattern 60 · LRU Cache
 *  Run:  java E02_DesignHashSet.java
 * ============================================================================
 *
 *  PROBLEM
 *    add(key), remove(key), contains(key) without built-in hash tables. Keys in [0, 10^6].
 *
 *  HOW TO THINK ABOUT IT
 *    1. A plain list: contains scans everything -> O(n).
 *    2. Buckets with chaining (like Design HashMap, without values) -> O(1) average.
 *    3. Bounded small keys -> a BITSET: 10^6 bits = 125 KB; key k is bit (k & 63) of word
 *       k >> 6. O(1) with tiny memory per possible key.
 *
 *  APPROACH 1 · ARRAY LIST, LINEAR SCAN                  O(n) per op
 *  APPROACH 2 · BUCKETS + CHAINING                       O(1) average
 *  APPROACH 3 · BITSET (best for bounded keys)           O(1), 125 KB
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List:   "Store keys; check by scanning."
 *    Chain:  "Hash to a bucket, search/insert/delete within the bucket's linked list."
 *    Bitset: "Keys are small integers, so one bit per possible key: set, clear, test."
 *
 *  EDGE CASES   adding a key twice; removing a missing key.
 * ============================================================================
 */

import java.util.*;

public class E02_DesignHashSet {

    interface S { void add(int k); void remove(int k); boolean contains(int k); }

    static class ListSet implements S {
        final List<Integer> l = new ArrayList<>();
        public void add(int k) { if (!l.contains(k)) l.add(k); }
        public void remove(int k) { l.remove(Integer.valueOf(k)); }
        public boolean contains(int k) { return l.contains(k); }
    }

    static class ChainSet implements S {
        static final int B = 1009;
        @SuppressWarnings("unchecked") final LinkedList<Integer>[] b = new LinkedList[B];
        LinkedList<Integer> bucket(int k) { int i = k % B; if (b[i] == null) b[i] = new LinkedList<>(); return b[i]; }
        public void add(int k) { LinkedList<Integer> l = bucket(k); if (!l.contains(k)) l.add(k); }
        public void remove(int k) { bucket(k).remove(Integer.valueOf(k)); }
        public boolean contains(int k) { return bucket(k).contains(k); }
    }

    static class MyHashSet implements S {
        private final long[] bits = new long[(1_000_000 >> 6) + 1];
        public void add(int key) { bits[key >> 6] |= 1L << (key & 63); }
        public void remove(int key) { bits[key >> 6] &= ~(1L << (key & 63)); }
        public boolean contains(int key) { return (bits[key >> 6] >> (key & 63) & 1) == 1; }
    }

    public static void main(String[] args) {
        MyHashSet s = new MyHashSet();
        s.add(1); s.add(2);
        List<Boolean> got = new ArrayList<>(List.of(s.contains(1), s.contains(3)));
        s.add(2); got.add(s.contains(2)); s.remove(2); got.add(s.contains(2));
        check("example", List.of(true, false, true, false), got);
        s.add(1_000_000);
        check("max key", true, s.contains(1_000_000));
        Random r = new Random(200);
        S a = new ListSet(), b = new ChainSet(), c = new MyHashSet();
        for (int op = 0; op < 8000; op++) {
            int k = r.nextInt(2000);
            switch (r.nextInt(3)) {
                case 0 -> { a.add(k); b.add(k); c.add(k); }
                case 1 -> { a.remove(k); b.remove(k); c.remove(k); }
                default -> { boolean w = a.contains(k); same("chain", w, b.contains(k)); same("bits", w, c.contains(k)); }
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
