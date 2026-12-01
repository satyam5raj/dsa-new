/*
 * ============================================================================
 *  MEDIUM 04 : BEAUTIFUL ARRAY                                LeetCode #932
 *  https://leetcode.com/problems/beautiful-array/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java M04_BeautifulArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return a permutation of 1..n such that for every i < k < j:
 *        2 · nums[k] != nums[i] + nums[j]     (no element is the average of two
 *                                              elements on either side of it)
 *      n = 4 -> e.g. [2,1,4,3]       n = 5 -> e.g. [3,1,2,5,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Key facts:
 *      1. odd + even is ODD, but 2·x is EVEN -> if all odds come before all evens, no
 *         triple that spans both groups can break the rule.
 *      2. If A is beautiful, so is 2A - 1 (all odd) and 2A (all even): affine maps
 *         keep "x is the average of y and z" relations unchanged.
 *    So: beautiful(n) = [2x - 1 for x in beautiful(ceil(n/2))] + [2x for x in beautiful(floor(n/2))]
 *
 *      beautiful(1) = [1]
 *      beautiful(2) = [1] odds + [2] evens = [1, 2]
 *      beautiful(4) = odds from [1,2] -> [1,3]; evens from [1,2] -> [2,4]  -> [1,3,2,4]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: search permutations with backtracking, pruning on violations -> exponential.
 *    2. D&C construction via odd/even split -> O(n log n) (or O(n) with memo/iteration).
 *
 *  APPROACH 1 · BRUTE FORCE — backtracking search          Time exponential
 *  APPROACH 2 · ODD/EVEN DIVIDE AND CONQUER (best)         Time O(n log n)  Space O(n log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The parity argument removes every "cross-group" triple at once, and the affine
 *    trick reuses the smaller solutions for both groups.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Place numbers one by one, rejecting any placement that creates an average triple."
 *    D&C:   "Odds first then evens: an odd plus an even is odd and can't be twice anything. Inside
 *            each group I need a beautiful arrangement, and scaling a beautiful array by 2x−1 or
 *            2x keeps it beautiful, so I recurse on ceil(n/2) and floor(n/2)."
 *
 *  EDGE CASES   n = 1; n = 2; odd n.
 * ============================================================================
 */

import java.util.*;

public class M04_BeautifulArray {

    static boolean beautiful(int[] a) {
        int n = a.length;
        int[] pos = new int[n + 1];
        for (int i = 0; i < n; i++) pos[a[i]] = i;
        for (int i = 0; i < n; i++)
            for (int j = i + 2; j < n; j++) {
                int sum = a[i] + a[j];
                if (sum % 2 == 0) { int mid = sum / 2; if (pos[mid] > i && pos[mid] < j) return false; }
            }
        return true;
    }

    static int[] beautifulBrute(int n) {
        int[] a = new int[n];
        boolean[] used = new boolean[n + 1];
        return search(a, 0, used) ? a : null;
    }
    private static boolean search(int[] a, int i, boolean[] used) {
        if (i == a.length) return true;
        for (int v = 1; v <= a.length; v++) {
            if (used[v]) continue;
            a[i] = v;
            boolean ok = true;                              // v must not be the right end of a bad triple
            for (int x = 0; x < i && ok; x++) for (int y = x + 1; y < i && ok; y++) if (2 * a[y] == a[x] + v) ok = false;
            if (!ok) continue;
            used[v] = true;
            if (search(a, i + 1, used)) return true;
            used[v] = false;
        }
        return false;
    }

    static int[] beautifulArray(int n) {
        if (n == 1) return new int[]{1};
        int[] odd = beautifulArray((n + 1) / 2), even = beautifulArray(n / 2);
        int[] out = new int[n];
        int w = 0;
        for (int x : odd) out[w++] = 2 * x - 1;            // odds first
        for (int x : even) out[w++] = 2 * x;               // then evens
        return out;
    }

    static boolean isPermutation(int[] a) { int[] s = a.clone(); Arrays.sort(s); for (int i = 0; i < s.length; i++) if (s[i] != i + 1) return false; return true; }

    public static void main(String[] args) {
        check("n=4 beautiful", true, beautiful(beautifulArray(4)));
        check("n=5 beautiful", true, beautiful(beautifulArray(5)));
        for (int n = 1; n <= 8; n++) same("brute finds one n=" + n, true, beautifulBrute(n) != null && beautiful(beautifulBrute(n)));
        for (int n = 1; n <= 200; n++) {
            int[] a = beautifulArray(n);
            same("permutation n=" + n, true, isPermutation(a));
            same("beautiful n=" + n, true, beautiful(a));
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
