/*
 * ============================================================================
 *  HARD 02 : RANGE MODULE  (revisited as a dynamic lazy segment tree)   LeetCode #715
 *  https://leetcode.com/problems/range-module/
 *  Stage 10 · Pattern 118 · Lazy Propagation
 *  Run:  java H02_RangeModule.java
 *  Full write-up (sorted disjoint intervals in a TreeMap): 06-Heaps-and-Intervals/57-Insert-Intervals/Hard/H01_RangeModule.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    addRange / removeRange = range ASSIGN (tracked = true / false) on [left, right); queryRange = "is the
 *    whole range tracked?" = range AND (min). Coordinates up to 10^9, online -> dynamic segment tree with
 *    an assign tag. The interval TreeMap is shorter and faster in practice; this shows the general tool.
 *      add(10,20); remove(14,16); query(10,14) true; query(13,15) false; query(16,17) true
 *
 *  APPROACH 1 · SORTED DISJOINT INTERVALS (TreeMap)      Time O(k log k) per op, k = intervals touched
 *  APPROACH 2 · DYNAMIC SEGMENT TREE, ASSIGN TAG + "all tracked" SUMMARY   Time O(log C) per op
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Add and remove assign a boolean over a range; query asks whether everything in a range is true. A
 *     segment tree with an assign tag and an AND summary answers that; nodes are created only when an
 *     assignment splits them, so it handles 10^9 coordinates."
 * ============================================================================
 */

import java.util.*;

public class H02_RangeModule {

    static final class Brute {
        final TreeSet<Integer> tracked = new TreeSet<>();
        void add(int l, int r) { for (int i = l; i < r; i++) tracked.add(i); }
        void remove(int l, int r) { for (int i = l; i < r; i++) tracked.remove(i); }
        boolean query(int l, int r) { for (int i = l; i < r; i++) if (!tracked.contains(i)) return false; return true; }
    }

    static final class RangeModule {
        static final class Node { Node left, right; boolean all; int tag; }          // tag: 0 none, 1 set true, 2 set false
        final Node root = new Node(); static final int MAX = 1_000_000_000;
        void addRange(int left, int right) { assign(root, 1, MAX, left, right - 1, true); }
        void removeRange(int left, int right) { assign(root, 1, MAX, left, right - 1, false); }
        boolean queryRange(int left, int right) { return query(root, 1, MAX, left, right - 1); }

        private void apply(Node n, boolean v) { n.all = v; n.tag = v ? 1 : 2; }
        private void push(Node n) {
            if (n.left == null) n.left = new Node();
            if (n.right == null) n.right = new Node();
            if (n.tag != 0) { apply(n.left, n.tag == 1); apply(n.right, n.tag == 1); n.tag = 0; }
        }
        private void assign(Node n, int l, int r, int ql, int qr, boolean v) {
            if (qr < l || r < ql) return;
            if (ql <= l && r <= qr) { apply(n, v); return; }
            push(n); int m = l + (r - l) / 2;
            assign(n.left, l, m, ql, qr, v); assign(n.right, m + 1, r, ql, qr, v);
            n.all = n.left.all && n.right.all;
        }
        private boolean query(Node n, int l, int r, int ql, int qr) {
            if (qr < l || r < ql) return true;
            if (ql <= l && r <= qr) return n.all;
            if (n.tag != 0) return n.tag == 1;                                    // uniform below
            if (n.left == null) return n.all;
            int m = l + (r - l) / 2;
            return query(n.left, l, m, ql, qr) && query(n.right, m + 1, r, ql, qr);
        }
    }

    public static void main(String[] args) {
        RangeModule rm = new RangeModule(); rm.addRange(10, 20); rm.removeRange(14, 16);
        check("query(10,14)", true, rm.queryRange(10, 14));
        check("query(13,15)", false, rm.queryRange(13, 15));
        check("query(16,17)", true, rm.queryRange(16, 17));
        Random r = new Random(627);
        for (int t = 0; t < 200; t++) {
            Brute b = new Brute(); RangeModule f = new RangeModule();
            for (int k = 0; k < 20; k++) {
                int l = 1 + r.nextInt(40), rr = l + 1 + r.nextInt(10), op = r.nextInt(3);
                if (op == 0) { b.add(l, rr); f.addRange(l, rr); } else if (op == 1) { b.remove(l, rr); f.removeRange(l, rr); } else same("query", b.query(l, rr), f.queryRange(l, rr));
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
