/*
 * ============================================================================
 *  EASY 01 : DESIGN HASHMAP                                   LeetCode #706
 *  https://leetcode.com/problems/design-hashmap/
 *  Stage 6 · Pattern 60 · LRU Cache
 *  Run:  java E01_DesignHashMap.java
 * ============================================================================
 *
 *  PROBLEM
 *    put(key, value), get(key) (-1 if absent), remove(key) without built-in hash tables.
 *    Keys and values in [0, 10^6], ≤ 10^4 calls.
 *
 *  HOW TO THINK ABOUT IT
 *    Direct addressing: an int[10^6 + 1] filled with -1 — O(1) but 4 MB regardless of use.
 *    Hashing: an array of BUCKETS; key -> bucket = key % B; each bucket is a linked list
 *    (chaining) of (key, value) nodes. Search only that bucket.
 *    Here B is a power of two (index = mixed hash & (B - 1)); the multiply by a large odd
 *    constant spreads clustered keys across buckets (a prime B with key % B works too).
 *    Real hash maps also RESIZE (double B when size / B exceeds 0.75) to keep chains short;
 *    included here.
 *
 *  APPROACH 1 · DIRECT ADDRESS ARRAY                     O(1) ops, O(range) memory
 *  APPROACH 2 · BUCKETS + CHAINING + RESIZE (best)       O(1) average, O(n) memory
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array: "Keys are bounded, so index an array by key — fast but memory-heavy."
 *    Chain: "Hash the key to a bucket; each bucket is a small linked list I search, insert into or
 *            unlink from. When the average chain gets long I double the buckets and rehash."
 *
 *  EDGE CASES   put on an existing key updates; remove a missing key is a no-op.
 * ============================================================================
 */

import java.util.*;

public class E01_DesignHashMap {

    static class ArrayMap {
        final int[] a = new int[1_000_001];
        ArrayMap() { Arrays.fill(a, -1); }
        void put(int k, int v) { a[k] = v; }
        int get(int k) { return a[k]; }
        void remove(int k) { a[k] = -1; }
    }

    static class MyHashMap {
        static class Node { int key, val; Node next; Node(int k, int v, Node n) { key = k; val = v; next = n; } }
        private Node[] buckets = new Node[16];
        private int size = 0;
        private int idx(int key, int len) { return Integer.hashCode(key) * 0x9E3779B1 >>> 1 & (len - 1); }   // spread + mask
        void put(int key, int value) {
            int i = idx(key, buckets.length);
            for (Node n = buckets[i]; n != null; n = n.next) if (n.key == key) { n.val = value; return; }
            buckets[i] = new Node(key, value, buckets[i]);
            if (++size > buckets.length * 3 / 4) resize();
        }
        int get(int key) {
            for (Node n = buckets[idx(key, buckets.length)]; n != null; n = n.next) if (n.key == key) return n.val;
            return -1;
        }
        void remove(int key) {
            int i = idx(key, buckets.length);
            Node dummy = new Node(0, 0, buckets[i]);
            for (Node p = dummy; p.next != null; p = p.next) if (p.next.key == key) { p.next = p.next.next; size--; break; }
            buckets[i] = dummy.next;
        }
        private void resize() {
            Node[] old = buckets;
            buckets = new Node[old.length * 2];
            for (Node head : old) for (Node n = head; n != null; n = n.next) { int i = idx(n.key, buckets.length); buckets[i] = new Node(n.key, n.val, buckets[i]); }
        }
    }

    public static void main(String[] args) {
        MyHashMap m = new MyHashMap();
        m.put(1, 1); m.put(2, 2);
        List<Integer> got = new ArrayList<>(List.of(m.get(1), m.get(3)));
        m.put(2, 1); got.add(m.get(2)); m.remove(2); got.add(m.get(2));
        check("example", List.of(1, -1, 1, -1), got);
        Random r = new Random(199);
        ArrayMap a = new ArrayMap(); MyHashMap b = new MyHashMap();
        for (int op = 0; op < 20000; op++) {
            int k = r.nextInt(3000);
            switch (r.nextInt(3)) {
                case 0 -> { int v = r.nextInt(1_000_001); a.put(k, v); b.put(k, v); }
                case 1 -> same("get", a.get(k), b.get(k));
                default -> { a.remove(k); b.remove(k); }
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
