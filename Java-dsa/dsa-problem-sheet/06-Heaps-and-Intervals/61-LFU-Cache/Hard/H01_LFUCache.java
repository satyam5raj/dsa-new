/*
 * ============================================================================
 *  HARD 01 : LFU CACHE  (revisited with hand-built buckets)   LeetCode #460
 *  https://leetcode.com/problems/lfu-cache/
 *  Stage 6 · Pattern 61 · LFU Cache
 *  Run:  java H01_LFUCache.java
 *  Full write-up (scan, TreeSet, LinkedHashSet buckets):
 *    06-Heaps-and-Intervals/60-LRU-Cache/Hard/H01_LFUCache.java
 * ============================================================================
 *
 *  WHY IT'S THE CANONICAL PROBLEM OF THIS PATTERN
 *    Frequency buckets + minFreq. The full write-up uses LinkedHashSet for each bucket; an
 *    interviewer may ask you to build the bucket yourself — here each frequency owns a
 *    doubly linked list with sentinels (the LRU-cache list), and nodes carry key, value and
 *    frequency.
 *        touch(node): unlink from list[f]; if empty and f == minFreq -> minFreq++;
 *                     f++; add to the front of list[f]
 *        evict:       list[minFreq].tail.prev
 *
 *  APPROACH 1 · LinkedHashSet BUCKETS (full write-up)     O(1)
 *  APPROACH 2 · HAND-BUILT DLL PER FREQUENCY              O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Every frequency has its own LRU list. A key's node moves from list f to list f + 1 on use.
 *     minFreq only increases when its list empties during a touch, and resets to 1 on insert, so
 *     the victim is always the tail of list[minFreq]."
 * ============================================================================
 */

import java.util.*;

public class H01_LFUCache {

    static class Reference {                                       // LinkedHashSet-bucket version
        final int cap; int minFreq = 0;
        final Map<Integer, Integer> vals = new HashMap<>(), cnt = new HashMap<>();
        final Map<Integer, LinkedHashSet<Integer>> b = new HashMap<>();
        Reference(int cap) { this.cap = cap; }
        void touch(int k) { int f = cnt.get(k); cnt.put(k, f + 1); b.get(f).remove(k); if (b.get(f).isEmpty()) { b.remove(f); if (minFreq == f) minFreq++; } b.computeIfAbsent(f + 1, x -> new LinkedHashSet<>()).add(k); }
        int get(int k) { if (!vals.containsKey(k)) return -1; touch(k); return vals.get(k); }
        void put(int k, int v) {
            if (cap == 0) return;
            if (vals.containsKey(k)) { vals.put(k, v); touch(k); return; }
            if (vals.size() == cap) { int x = b.get(minFreq).iterator().next(); b.get(minFreq).remove(x); if (b.get(minFreq).isEmpty()) b.remove(minFreq); vals.remove(x); cnt.remove(x); }
            vals.put(k, v); cnt.put(k, 1); b.computeIfAbsent(1, x -> new LinkedHashSet<>()).add(k); minFreq = 1;
        }
    }

    static class LFUCache {
        static class Node { int key, val, freq = 1; Node prev, next; Node(int k, int v) { key = k; val = v; } }
        static class DList {
            final Node head = new Node(0, 0), tail = new Node(0, 0); int size = 0;
            DList() { head.next = tail; tail.prev = head; }
            void addFront(Node n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; size++; }
            void remove(Node n) { n.prev.next = n.next; n.next.prev = n.prev; size--; }
        }
        private final int capacity;
        private final Map<Integer, Node> nodes = new HashMap<>();
        private final Map<Integer, DList> lists = new HashMap<>();
        private int minFreq = 0;
        LFUCache(int capacity) { this.capacity = capacity; }
        private void touch(Node n) {
            DList l = lists.get(n.freq);
            l.remove(n);
            if (l.size == 0 && minFreq == n.freq) minFreq++;
            n.freq++;
            lists.computeIfAbsent(n.freq, x -> new DList()).addFront(n);
        }
        int get(int key) { Node n = nodes.get(key); if (n == null) return -1; touch(n); return n.val; }
        void put(int key, int value) {
            if (capacity == 0) return;
            Node n = nodes.get(key);
            if (n != null) { n.val = value; touch(n); return; }
            if (nodes.size() == capacity) {
                DList l = lists.get(minFreq);
                Node victim = l.tail.prev;                              // least recent in the lowest frequency
                l.remove(victim);
                nodes.remove(victim.key);
            }
            n = new Node(key, value);
            nodes.put(key, n);
            lists.computeIfAbsent(1, x -> new DList()).addFront(n);
            minFreq = 1;
        }
    }

    public static void main(String[] args) {
        LFUCache c = new LFUCache(2);
        List<Integer> got = new ArrayList<>();
        c.put(1, 1); c.put(2, 2); got.add(c.get(1)); c.put(3, 3); got.add(c.get(2)); got.add(c.get(3));
        c.put(4, 4); got.add(c.get(1)); got.add(c.get(3)); got.add(c.get(4));
        check("example", List.of(1, -1, 3, -1, 3, 4), got);
        Random r = new Random(208);
        for (int t = 0; t < 150; t++) {
            int cap = r.nextInt(5);
            Reference a = new Reference(cap); LFUCache b = new LFUCache(cap);
            for (int op = 0; op < 80; op++) {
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
