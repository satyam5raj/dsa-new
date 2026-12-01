/*
 * ============================================================================
 *  MEDIUM 03 : SMALLEST NUMBER IN INFINITE SET                LeetCode #2336
 *  https://leetcode.com/problems/smallest-number-in-infinite-set/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java M03_SmallestInfiniteSet.java
 * ============================================================================
 *
 *  PROBLEM
 *    The set starts as {1, 2, 3, ...}. popSmallest() removes and returns the smallest;
 *    addBack(num) puts num back if it isn't already present.
 *      popSmallest -> 1, 2, 3; addBack(1); popSmallest -> 1, 4, 5
 *
 *  HOW TO THINK ABOUT IT
 *    Same idea as Seat Reservation, plus "if not present": everything >= `next` is still
 *    present (never popped). Numbers below `next` that were added back live in a min heap
 *    + a HashSet (to reject duplicates). A TreeSet does both jobs at once.
 *        addBack(x): if x >= next -> already present, ignore
 *                    else if not in set -> add
 *        pop: set non-empty ? set.pollFirst() : next++
 *
 *  APPROACH 1 · SET OF REMOVED NUMBERS, SCAN UP FROM 1    pop O(removed)
 *  APPROACH 2 · POINTER + MIN HEAP + HASHSET              pop/addBack O(log m)
 *  APPROACH 3 · POINTER + TREESET (best, simplest)        pop/addBack O(log m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Track removed numbers; pop walks from 1 to the first one not removed."
 *    Heap: "Never-popped numbers are a suffix starting at next. Re-added numbers sit in a min heap
 *           with a set to avoid duplicates; pop prefers the heap."
 *    Tree: "A TreeSet is a sorted set: pollFirst for the smallest, add ignores duplicates."
 *
 *  EDGE CASES   addBack of a number never popped (ignore); repeated addBack of the same number.
 * ============================================================================
 */

import java.util.*;

public class M03_SmallestInfiniteSet {

    interface S { int popSmallest(); void addBack(int x); }

    static class Scan implements S {
        final Set<Integer> removed = new HashSet<>();
        public int popSmallest() { int x = 1; while (removed.contains(x)) x++; removed.add(x); return x; }
        public void addBack(int x) { removed.remove(x); }
    }

    static class HeapSet implements S {
        int next = 1; final PriorityQueue<Integer> pq = new PriorityQueue<>(); final Set<Integer> in = new HashSet<>();
        public int popSmallest() { if (pq.isEmpty()) return next++; int x = pq.poll(); in.remove(x); return x; }
        public void addBack(int x) { if (x < next && in.add(x)) pq.offer(x); }
    }

    static class SmallestInfiniteSet implements S {
        private int next = 1;
        private final TreeSet<Integer> added = new TreeSet<>();
        public int popSmallest() { return added.isEmpty() ? next++ : added.pollFirst(); }
        public void addBack(int num) { if (num < next) added.add(num); }
    }

    public static void main(String[] args) {
        SmallestInfiniteSet s = new SmallestInfiniteSet();
        s.addBack(2);
        List<Integer> got = new ArrayList<>(List.of(s.popSmallest(), s.popSmallest(), s.popSmallest()));
        s.addBack(1);
        got.addAll(List.of(s.popSmallest(), s.popSmallest(), s.popSmallest()));
        check("example", List.of(1, 2, 3, 1, 4, 5), got);
        Random r = new Random(145);
        for (int t = 0; t < 100; t++) {
            S a = new Scan(), b = new HeapSet(), c = new SmallestInfiniteSet();
            for (int op = 0; op < 80; op++) {
                if (r.nextBoolean()) { int x = a.popSmallest(); same("heap", x, b.popSmallest()); same("tree", x, c.popSmallest()); }
                else { int x = 1 + r.nextInt(15); a.addBack(x); b.addBack(x); c.addBack(x); }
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
