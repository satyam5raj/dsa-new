/*
 * ============================================================================
 *  MEDIUM 01 : RANGE UPDATES AND SUMS                         CSES 1735
 *  https://cses.fi/problemset/task/1735
 *  Stage 10 · Pattern 118 · Lazy Propagation
 *  Run:  java M01_RangeUpdatesAndSums.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Array (n <= 2·10^5) and q operations (1-indexed):
 *      "1 a b x": add x to every element in [a, b];  "2 a b x": SET every element in [a, b] to x;
 *      "3 a b":   report the sum of [a, b].
 *      x [2,3,1,1,5,3]; 3 3 5 / 1 2 4 2 / 3 3 5 / 2 2 4 5 / 3 3 5  ->  7, 11, 15
 *
 *  HOW TO THINK ABOUT IT
 *    Two kinds of tags; define how they COMPOSE on a node:
 *      assign v  -> clears any pending add; sum = v · len; tag = (assign v, add 0)
 *      add x     -> if there's a pending assign, it becomes assign (v + x); otherwise add += x; sum += x · len
 *    Push: apply the parent's assign first (if any), then its add, to both children.
 *
 *  APPROACH 1 · LOOP OVER THE RANGE FOR EVERY OPERATION  Time O(n) per op
 *  APPROACH 2 · LAZY SEGMENT TREE WITH (assign, add) TAGS (best)   Time O(log n) per op
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each node stores its sum and a pending (assign, add) pair. Assigning wipes earlier adds; adding on top
 *     of an assign just changes the assigned value. With that composition rule, push-down is mechanical."
 *
 *  EDGE CASES   sums up to 2·10^5 · 10^9 · ... -> long; assign then add then assign.
 * ============================================================================
 */

import java.util.*;

public class M01_RangeUpdatesAndSums {

    static List<Long> brute(int[] x, int[][] ops) {
        long[] a = new long[x.length]; for (int i = 0; i < x.length; i++) a[i] = x[i]; List<Long> out = new ArrayList<>();
        for (int[] o : ops) { if (o[0] == 1) for (int i = o[1] - 1; i < o[2]; i++) a[i] += o[3]; else if (o[0] == 2) for (int i = o[1] - 1; i < o[2]; i++) a[i] = o[3]; else { long s = 0; for (int i = o[1] - 1; i < o[2]; i++) s += a[i]; out.add(s); } }
        return out;
    }

    static long[] sum, addTag, setTag; static boolean[] hasSet;

    static void applySet(int node, int l, int r, long v) { sum[node] = v * (r - l + 1); hasSet[node] = true; setTag[node] = v; addTag[node] = 0; }
    static void applyAdd(int node, int l, int r, long x) { sum[node] += x * (r - l + 1); if (hasSet[node]) setTag[node] += x; else addTag[node] += x; }
    static void push(int node, int l, int r) {
        int m = (l + r) / 2;
        if (hasSet[node]) { applySet(2 * node, l, m, setTag[node]); applySet(2 * node + 1, m + 1, r, setTag[node]); hasSet[node] = false; }
        if (addTag[node] != 0) { applyAdd(2 * node, l, m, addTag[node]); applyAdd(2 * node + 1, m + 1, r, addTag[node]); addTag[node] = 0; }
    }
    static void build(int node, int l, int r, int[] a) { if (l == r) { sum[node] = a[l]; return; } int m = (l + r) / 2; build(2 * node, l, m, a); build(2 * node + 1, m + 1, r, a); sum[node] = sum[2 * node] + sum[2 * node + 1]; }
    static void update(int node, int l, int r, int ql, int qr, boolean isSet, long v) {
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) { if (isSet) applySet(node, l, r, v); else applyAdd(node, l, r, v); return; }
        push(node, l, r); int m = (l + r) / 2;
        update(2 * node, l, m, ql, qr, isSet, v); update(2 * node + 1, m + 1, r, ql, qr, isSet, v);
        sum[node] = sum[2 * node] + sum[2 * node + 1];
    }
    static long query(int node, int l, int r, int ql, int qr) { if (qr < l || r < ql) return 0; if (ql <= l && r <= qr) return sum[node]; push(node, l, r); int m = (l + r) / 2; return query(2 * node, l, m, ql, qr) + query(2 * node + 1, m + 1, r, ql, qr); }

    static List<Long> process(int[] x, int[][] ops) {
        int n = x.length; sum = new long[4 * n]; addTag = new long[4 * n]; setTag = new long[4 * n]; hasSet = new boolean[4 * n];
        build(1, 0, n - 1, x); List<Long> out = new ArrayList<>();
        for (int[] o : ops) { if (o[0] == 3) out.add(query(1, 0, n - 1, o[1] - 1, o[2] - 1)); else update(1, 0, n - 1, o[1] - 1, o[2] - 1, o[0] == 2, o[3]); }
        return out;
    }

    public static void main(String[] args) {
        check("CSES sample", List.of(7L, 11L, 15L), process(new int[]{2, 3, 1, 1, 5, 3}, new int[][]{{3, 3, 5}, {1, 2, 4, 2}, {3, 3, 5}, {2, 2, 4, 5}, {3, 3, 5}}));
        Random r = new Random(624);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12); int[] x = randArray(r, n, 1, 20); int[][] ops = new int[15][];
            for (int i = 0; i < 15; i++) { int a = 1 + r.nextInt(n), b = a + r.nextInt(n - a + 1), type = 1 + r.nextInt(3); ops[i] = type == 3 ? new int[]{3, a, b} : new int[]{type, a, b, 1 + r.nextInt(20)}; }
            same("random", brute(x, ops), process(x, ops));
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
