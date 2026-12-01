/*
 * ============================================================================
 *  EASY 03 : HOW MANY NUMBERS ARE SMALLER THAN THE CURRENT NUMBER  (counting)  LC #1365
 *  https://leetcode.com/problems/how-many-numbers-are-smaller-than-the-current-number/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java E03_HowManySmaller.java
 *  Full write-up: 01-Foundations/12-Sorting-Fundamentals/Easy/E03_HowManySmaller.java
 * ============================================================================
 *
 *  WHY IT'S A COUNTING SORT PROBLEM
 *    "How many values are smaller than v" is the PREFIX SUM of the count array:
 *        smaller[v] = cnt[0] + cnt[1] + ... + cnt[v-1]
 *    That prefix sum is exactly what counting sort computes to find each value's
 *    starting position in the sorted output.
 *
 *      nums [8,1,2,2,3]   cnt: 1→1, 2→2, 3→1, 8→1
 *      prefix (values < v):  1→0, 2→1, 3→3, 8→4   -> [4,0,1,1,3]
 *
 *  APPROACH 1 · BRUTE FORCE — compare all pairs           Time O(n^2)
 *  APPROACH 2 · COUNTS + PREFIX SUMS (best)               Time O(n + 101)  Space O(101)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Count each value (0..100), take prefix sums so position v holds how many values are
 *     below v, then answer each element by lookup. That's counting sort's position step."
 * ============================================================================
 */

import java.util.*;

public class E03_HowManySmaller {

    static int[] smallerBrute(int[] a) {
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) for (int x : a) if (x < a[i]) out[i]++;
        return out;
    }

    static int[] smallerNumbersThanCurrent(int[] a) {
        int[] cnt = new int[102];
        for (int x : a) cnt[x + 1]++;
        for (int v = 1; v < 102; v++) cnt[v] += cnt[v - 1];
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) out[i] = cnt[a[i]];
        return out;
    }

    public static void main(String[] args) {
        check("[8,1,2,2,3]", new int[]{4, 0, 1, 1, 3}, smallerNumbersThanCurrent(new int[]{8, 1, 2, 2, 3}));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 100);
            same(Arrays.toString(a), smallerBrute(a), smallerNumbersThanCurrent(a));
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
