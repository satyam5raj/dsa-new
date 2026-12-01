/*
 * ============================================================================
 *  HARD 03 : POLYNOMIAL QUERIES                               CSES 1736
 *  https://cses.fi/problemset/task/1736
 *  Stage 10 · Pattern 118 · Lazy Propagation
 *  Run:  java H03_PolynomialQueries.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Array (n <= 2·10^5), q operations (1-indexed):
 *      "1 a b": add 1 to x[a], 2 to x[a+1], ..., (b − a + 1) to x[b]   (an arithmetic progression)
 *      "2 a b": report Σ x[a..b]
 *      my example: x [4,2,3,1,7]; 2 1 5 -> 17; 1 1 3 (adds 1,2,3); 2 1 5 -> 23; 1 2 5 (adds 1,2,3,4); 2 2 4 -> 17   ([5,5,8,4,11])
 *
 *  HOW TO THINK ABOUT IT
 *    Lazy tag = an arithmetic progression (first, step) to add to the node's segment, starting at its left
 *    end. Two progressions add component-wise. Applying (f, d) to a segment of length L adds
 *        f·L + d·L(L−1)/2   to its sum.
 *    Push-down: left child gets (f, d); right child starts (m + 1 − l) positions later: (f + d·(m+1−l), d).
 *    Update [a, b] with "1 at a": a fully covered node [l, r] gets first term (l − a + 1), step 1.
 *
 *  APPROACH 1 · LOOP OVER THE RANGE FOR EVERY OPERATION  Time O(n) per op
 *  APPROACH 2 · LAZY TREE WITH ARITHMETIC-PROGRESSION TAGS (best)   Time O(log n) per op
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A pending update is a linear function of position, so I store it as (first value, step). Sums of
 *     progressions are closed-form, two pending progressions just add, and a child's progression is the
 *     parent's shifted to the child's left end."
 *
 *  EDGE CASES   sums reach ~10^5 · (2·10^5)^2 -> long.
 * ============================================================================
 */

import java.util.*;

public class H03_PolynomialQueries {

    static List<Long> brute(int[] x, int[][] ops) {
        long[] a = new long[x.length]; for (int i = 0; i < x.length; i++) a[i] = x[i]; List<Long> out = new ArrayList<>();
        for (int[] o : ops) { if (o[0] == 1) for (int i = o[1] - 1; i < o[2]; i++) a[i] += i - (o[1] - 1) + 1; else { long s = 0; for (int i = o[1] - 1; i < o[2]; i++) s += a[i]; out.add(s); } }
        return out;
    }

    static long[] sum, first, step;
    static void apply(int node, int l, int r, long f, long d) { long L = r - l + 1; sum[node] += f * L + d * L * (L - 1) / 2; first[node] += f; step[node] += d; }
    static void push(int node, int l, int r) {
        if (first[node] == 0 && step[node] == 0) return;
        int m = (l + r) / 2;
        apply(2 * node, l, m, first[node], step[node]);
        apply(2 * node + 1, m + 1, r, first[node] + step[node] * (m + 1 - l), step[node]);
        first[node] = step[node] = 0;
    }
    static void build(int node, int l, int r, int[] a) { if (l == r) { sum[node] = a[l]; return; } int m = (l + r) / 2; build(2 * node, l, m, a); build(2 * node + 1, m + 1, r, a); sum[node] = sum[2 * node] + sum[2 * node + 1]; }
    static void update(int node, int l, int r, int a, int b) {                   // add 1,2,3,... starting at a
        if (b < l || r < a) return;
        if (a <= l && r <= b) { apply(node, l, r, l - a + 1, 1); return; }
        push(node, l, r); int m = (l + r) / 2;
        update(2 * node, l, m, a, b); update(2 * node + 1, m + 1, r, a, b);
        sum[node] = sum[2 * node] + sum[2 * node + 1];
    }
    static long query(int node, int l, int r, int a, int b) { if (b < l || r < a) return 0; if (a <= l && r <= b) return sum[node]; push(node, l, r); int m = (l + r) / 2; return query(2 * node, l, m, a, b) + query(2 * node + 1, m + 1, r, a, b); }

    static List<Long> process(int[] x, int[][] ops) {
        int n = x.length; sum = new long[4 * n]; first = new long[4 * n]; step = new long[4 * n]; build(1, 0, n - 1, x);
        List<Long> out = new ArrayList<>();
        for (int[] o : ops) { if (o[0] == 1) update(1, 0, n - 1, o[1] - 1, o[2] - 1); else out.add(query(1, 0, n - 1, o[1] - 1, o[2] - 1)); }
        return out;
    }

    public static void main(String[] args) {
        check("my example", List.of(17L, 23L, 17L), process(new int[]{4, 2, 3, 1, 7}, new int[][]{{2, 1, 5}, {1, 1, 3}, {2, 1, 5}, {1, 2, 5}, {2, 2, 4}}));
        Random r = new Random(628);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12); int[] x = randArray(r, n, 1, 20); int[][] ops = new int[15][];
            for (int i = 0; i < 15; i++) { int a = 1 + r.nextInt(n), b = a + r.nextInt(n - a + 1); ops[i] = new int[]{1 + r.nextInt(2), a, b}; }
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
