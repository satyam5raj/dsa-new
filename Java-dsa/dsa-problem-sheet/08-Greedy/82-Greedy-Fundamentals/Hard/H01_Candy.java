/*
 * ============================================================================
 *  HARD 01 : CANDY                                            LeetCode #135
 *  https://leetcode.com/problems/candy/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java H01_Candy.java
 * ============================================================================
 *
 *  PROBLEM
 *    Children in a line with ratings. Each child gets >= 1 candy; a child with a higher rating than an
 *    adjacent child gets MORE candies than that neighbour. Minimum total.
 *      [1,0,2] -> 5   (2,1,2)        [1,2,2] -> 4   (1,2,1)
 *
 *  HOW TO THINK ABOUT IT
 *    Two independent constraints: compared with the LEFT neighbour and with the RIGHT neighbour.
 *      left pass:  L[i] = ratings[i] > ratings[i-1] ? L[i-1] + 1 : 1
 *      right pass: R[i] = ratings[i] > ratings[i+1] ? R[i+1] + 1 : 1
 *      candy[i] = max(L[i], R[i])  — the minimum satisfying both.
 *    One-pass O(1) space: count increasing run length `up` and decreasing run length `down`; a peak
 *    belongs to whichever slope is longer.
 *    Brute: start with all 1s and repeatedly fix any violated neighbour pair until stable -> O(n^2).
 *
 *  APPROACH 1 · REPEAT FIXING PASSES UNTIL STABLE        Time O(n^2)
 *  APPROACH 2 · TWO PASSES (best for clarity)            Time O(n)  Space O(n)
 *  APPROACH 3 · ONE PASS WITH SLOPE COUNTERS             Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Two:  "One left-to-right pass handles the left rule, a right-to-left pass the right rule; each child
 *           takes the larger requirement."
 *    Slope:"Increasing runs add 1, 2, 3…; decreasing runs too; when a descent becomes longer than the
 *           preceding ascent, the peak must grow by one more."
 *
 *  EDGE CASES   equal neighbours impose nothing; single child -> 1.
 * ============================================================================
 */

import java.util.*;

public class H01_Candy {

    static int fixing(int[] r) {
        int n = r.length; int[] c = new int[n]; Arrays.fill(c, 1);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < n; i++) {
                if (i > 0 && r[i] > r[i - 1] && c[i] <= c[i - 1]) { c[i] = c[i - 1] + 1; changed = true; }
                if (i + 1 < n && r[i] > r[i + 1] && c[i] <= c[i + 1]) { c[i] = c[i + 1] + 1; changed = true; }
            }
        }
        int s = 0; for (int x : c) s += x; return s;
    }

    static int candy(int[] ratings) {
        int n = ratings.length;
        int[] L = new int[n], R = new int[n];
        for (int i = 0; i < n; i++) L[i] = i > 0 && ratings[i] > ratings[i - 1] ? L[i - 1] + 1 : 1;
        for (int i = n - 1; i >= 0; i--) R[i] = i + 1 < n && ratings[i] > ratings[i + 1] ? R[i + 1] + 1 : 1;
        int total = 0;
        for (int i = 0; i < n; i++) total += Math.max(L[i], R[i]);
        return total;
    }

    static int onePass(int[] r) {
        int n = r.length; if (n == 0) return 0;
        int total = 1, up = 0, down = 0, peak = 0;
        for (int i = 1; i < n; i++) {
            if (r[i] > r[i - 1]) { up++; down = 0; peak = up; total += 1 + up; }
            else if (r[i] == r[i - 1]) { up = down = peak = 0; total += 1; }
            else { up = 0; down++; total += 1 + down - (peak >= down ? 1 : 0); }
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 5, candy(new int[]{1, 0, 2}));
        check("example 2", 4, candy(new int[]{1, 2, 2}));
        Random r = new Random(367);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 5);
            int want = fixing(a);
            same("two passes", want, candy(a));
            same("one pass", want, onePass(a));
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
