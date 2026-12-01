/*
 * ============================================================================
 *  HARD 02 : ALL O`ONE DATA STRUCTURE                         LeetCode #432
 *  https://leetcode.com/problems/all-oone-data-structure/
 *  Stage 6 · Pattern 60 · LRU Cache
 *  Run:  java H02_AllOne.java
 * ============================================================================
 *
 *  PROBLEM
 *    inc(key), dec(key) (remove at 0; dec only called on existing keys), getMaxKey(),
 *    getMinKey() ("" if empty, any key on ties). ALL in O(1) average.
 *
 *  HOW TO THINK ABOUT IT
 *    A doubly linked list of BUCKETS sorted by count; each bucket holds the set of keys with
 *    that count. head.next = min bucket, tail.prev = max bucket.
 *        head ⇄ [1: {a, c}] ⇄ [3: {b}] ⇄ tail
 *    key -> its bucket node in a HashMap.
 *    inc(key) from bucket c: the target bucket is c+1 — it's either the NEXT node or must be
 *      inserted right after the current one (counts only change by 1, so no search). Move the
 *      key; delete the old bucket if it became empty.
 *    dec: symmetric with the previous node (count 0 -> just remove the key).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. HashMap counts + scan for min/max -> O(n) queries.
 *    2. HashMap + TreeMap<count, Set<key>> -> O(log n).
 *    3. HashMap + DLL of count buckets -> O(1) (LRU-cache style).
 *
 *  APPROACH 1 · COUNTS + SCAN                            queries O(n)
 *  APPROACH 2 · TREEMAP OF COUNT BUCKETS                 O(log n)
 *  APPROACH 3 · DLL OF COUNT BUCKETS (best)              O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Tree:   "Counts map to key sets in a TreeMap; min and max are firstKey/lastKey."
 *    Bucket: "Because a count moves by exactly 1, the destination bucket is always adjacent in a
 *             linked list sorted by count. Each key points to its bucket; empty buckets are unlinked.
 *             The ends of the list are the min and max."
 *
 *  EDGE CASES   dec to zero removes the key; empty structure returns "".
 * ============================================================================
 */

import java.util.*;

public class H02_AllOne {

    static class TreeVersion {
        final Map<String, Integer> cnt = new HashMap<>();
        final TreeMap<Integer, Set<String>> byCount = new TreeMap<>();
        void move(String k, int from, int to) {
            if (from > 0) { Set<String> s = byCount.get(from); s.remove(k); if (s.isEmpty()) byCount.remove(from); }
            if (to > 0) byCount.computeIfAbsent(to, x -> new HashSet<>()).add(k);
            if (to > 0) cnt.put(k, to); else cnt.remove(k);
        }
        void inc(String k) { int c = cnt.getOrDefault(k, 0); move(k, c, c + 1); }
        void dec(String k) { int c = cnt.get(k); move(k, c, c - 1); }
        int maxCount() { return byCount.isEmpty() ? 0 : byCount.lastKey(); }
        int minCount() { return byCount.isEmpty() ? 0 : byCount.firstKey(); }
    }

    static class AllOne {
        static class Bucket { int count; Set<String> keys = new HashSet<>(); Bucket prev, next; Bucket(int c) { count = c; } }
        private final Bucket head = new Bucket(0), tail = new Bucket(0);
        private final Map<String, Bucket> where = new HashMap<>();
        AllOne() { head.next = tail; tail.prev = head; }
        private Bucket insertAfter(Bucket b, int count) { Bucket n = new Bucket(count); n.prev = b; n.next = b.next; b.next.prev = n; b.next = n; return n; }
        private void unlinkIfEmpty(Bucket b) { if (b != head && b.keys.isEmpty()) { b.prev.next = b.next; b.next.prev = b.prev; } }
        void inc(String key) {
            Bucket cur = where.getOrDefault(key, head);
            Bucket nxt = cur.next.count == cur.count + 1 ? cur.next : insertAfter(cur, cur.count + 1);
            nxt.keys.add(key); where.put(key, nxt);
            if (cur != head) { cur.keys.remove(key); unlinkIfEmpty(cur); }
        }
        void dec(String key) {
            Bucket cur = where.get(key);
            if (cur.count == 1) where.remove(key);
            else {
                Bucket prv = cur.prev.count == cur.count - 1 ? cur.prev : insertAfter(cur.prev, cur.count - 1);
                prv.keys.add(key); where.put(key, prv);
            }
            cur.keys.remove(key); unlinkIfEmpty(cur);
        }
        String getMaxKey() { return tail.prev == head ? "" : tail.prev.keys.iterator().next(); }
        String getMinKey() { return head.next == tail ? "" : head.next.keys.iterator().next(); }
    }

    public static void main(String[] args) {
        AllOne a = new AllOne();
        a.inc("hello"); a.inc("hello");
        List<String> got = new ArrayList<>(List.of(a.getMaxKey(), a.getMinKey()));
        a.inc("leet");
        got.addAll(List.of(a.getMaxKey(), a.getMinKey()));
        check("example", List.of("hello", "hello", "hello", "leet"), got);
        Random r = new Random(204);
        for (int t = 0; t < 100; t++) {
            TreeVersion ref = new TreeVersion(); AllOne b = new AllOne();
            for (int op = 0; op < 80; op++) {
                String k = "k" + r.nextInt(6);
                if (r.nextBoolean() || !ref.cnt.containsKey(k)) { ref.inc(k); b.inc(k); } else { ref.dec(k); b.dec(k); }
                String mx = b.getMaxKey(), mn = b.getMinKey();
                same("max count", ref.maxCount(), mx.isEmpty() ? 0 : ref.cnt.get(mx));
                same("min count", ref.minCount(), mn.isEmpty() ? 0 : ref.cnt.get(mn));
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
