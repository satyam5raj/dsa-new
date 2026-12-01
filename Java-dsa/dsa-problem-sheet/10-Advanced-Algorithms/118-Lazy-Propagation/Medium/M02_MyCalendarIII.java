/*
 * ============================================================================
 *  MEDIUM 02 : MY CALENDAR III  (revisited as a dynamic lazy segment tree)   LeetCode #732
 *  https://leetcode.com/problems/my-calendar-iii/
 *  Stage 10 · Pattern 118 · Lazy Propagation
 *  Run:  java M02_MyCalendarIII.java
 *  Full write-up (sweep over a TreeMap of +1/−1): 06-Heaps-and-Intervals/58-Overlapping-Intervals/Hard/H01_MyCalendarIII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    book(start, end) adds 1 to every time in [start, end); return the max overlap so far. Range add +
 *    global max, coordinates up to 10^9, online -> a DYNAMIC segment tree (children created on demand)
 *    with a lazy "add" tag and a max summary. Each book creates O(log C) nodes. Since add commutes with max,
 *    the tag never needs pushing down: a node's max = its own tag + the larger child max ("permanent tag").
 *      book(10,20)->1, (50,60)->1, (10,40)->2, (5,15)->3, (5,10)->3, (25,55)->3
 *
 *  APPROACH 1 · TreeMap SWEEP PER BOOKING                Time O(n) per booking
 *  APPROACH 2 · DYNAMIC LAZY SEGMENT TREE (range add, max)   Time O(log C) per booking
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each booking adds one over a range of time; the answer is the maximum over all time. A lazy segment
 *     tree does range add and keeps the max at the root; I allocate nodes only when a range splits them."
 * ============================================================================
 */

import java.util.*;

public class M02_MyCalendarIII {

    static final class Sweep { final TreeMap<Integer, Integer> d = new TreeMap<>(); int book(int s, int e) { d.merge(s, 1, Integer::sum); d.merge(e, -1, Integer::sum); int cur = 0, best = 0; for (int v : d.values()) { cur += v; best = Math.max(best, cur); } return best; } }

    static final class MyCalendarThree {
        static final class Node { Node left, right; int max, lazy; }
        final Node root = new Node();
        int book(int start, int end) { add(root, 0, 1_000_000_000, start, end - 1); return root.max; }
        private void add(Node node, int l, int r, int ql, int qr) {
            if (qr < l || r < ql) return;
            if (ql <= l && r <= qr) { node.max++; node.lazy++; return; }
            int m = l + (r - l) / 2;
            if (node.left == null) node.left = new Node();
            if (node.right == null) node.right = new Node();
            add(node.left, l, m, ql, qr); add(node.right, m + 1, r, ql, qr);
            node.max = node.lazy + Math.max(node.left.max, node.right.max);   // tag kept at the node (no push needed for add+max)
        }
    }

    public static void main(String[] args) {
        MyCalendarThree c = new MyCalendarThree(); int[][] ex = {{10, 20}, {50, 60}, {10, 40}, {5, 15}, {5, 10}, {25, 55}}; int[] want = {1, 1, 2, 3, 3, 3};
        for (int i = 0; i < ex.length; i++) check("book " + Arrays.toString(ex[i]), want[i], c.book(ex[i][0], ex[i][1]));
        Random r = new Random(625);
        for (int t = 0; t < 200; t++) {
            Sweep s = new Sweep(); MyCalendarThree f = new MyCalendarThree();
            for (int k = 0; k < 12; k++) { int a = r.nextInt(50), b = a + 1 + r.nextInt(20); same("random", s.book(a, b), f.book(a, b)); }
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
