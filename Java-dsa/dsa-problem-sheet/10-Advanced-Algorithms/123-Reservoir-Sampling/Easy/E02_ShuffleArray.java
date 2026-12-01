/*
 * ============================================================================
 *  EASY 02 : SHUFFLE AN ARRAY                                 LeetCode #384
 *  https://leetcode.com/problems/shuffle-an-array/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java E02_ShuffleArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Solution(nums): reset() returns the original array; shuffle() returns a uniformly random permutation.
 *      [1,2,3]: each of the 6 orders with probability 1/6
 *
 *  HOW TO THINK ABOUT IT
 *    Fisher–Yates: for i from n−1 down to 1, swap a[i] with a[j], j uniform in [0, i]. Position n−1 gets each
 *    element with prob 1/n, then the rest is a uniform shuffle of the remaining n−1 -> n! equally likely
 *    outcomes. (The common bug — j uniform in [0, n−1] every time — gives n^n outcomes, not divisible by n!,
 *    so it can't be uniform.)
 *
 *  APPROACH 1 · SORT BY RANDOM KEYS                      Time O(n log n)
 *  APPROACH 2 · FISHER–YATES (best)                      Time O(n)  in place
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Pick a uniformly random element for the last slot, then shuffle the remaining prefix the same way.
 *     Every permutation is produced by exactly one sequence of choices, so they're all equally likely."
 *
 *  EDGE CASES   reset must return the ORIGINAL (keep a copy).
 * ============================================================================
 */

import java.util.*;

public class E02_ShuffleArray {

    static final class SortByKeys { final int[] orig; final Random rnd; SortByKeys(int[] a, Random r) { orig = a.clone(); rnd = r; } int[] shuffle() { Integer[] idx = new Integer[orig.length]; double[] key = new double[orig.length]; for (int i = 0; i < idx.length; i++) { idx[i] = i; key[i] = rnd.nextDouble(); } Arrays.sort(idx, Comparator.comparingDouble(i -> key[i])); int[] out = new int[orig.length]; for (int i = 0; i < out.length; i++) out[i] = orig[idx[i]]; return out; } }

    static final class Solution {
        final int[] original; final Random rnd;
        Solution(int[] nums, Random rnd) { original = nums.clone(); this.rnd = rnd; }
        int[] reset() { return original.clone(); }
        int[] shuffle() {
            int[] a = original.clone();
            for (int i = a.length - 1; i > 0; i--) { int j = rnd.nextInt(i + 1); int t = a[i]; a[i] = a[j]; a[j] = t; }
            return a;
        }
    }

    static boolean uniform(Map<String, Integer> counts, int outcomes, double expected) { if (counts.size() != outcomes) return false; for (int c : counts.values()) if (Math.abs(c - expected) > 5 * Math.sqrt(expected)) return false; return true; }

    public static void main(String[] args) {
        Solution s = new Solution(new int[]{1, 2, 3}, new Random(661)); SortByKeys k = new SortByKeys(new int[]{1, 2, 3}, new Random(662));
        int T = 60000; Map<String, Integer> cs = new HashMap<>(), ck = new HashMap<>();
        for (int t = 0; t < T; t++) { cs.merge(Arrays.toString(s.shuffle()), 1, Integer::sum); ck.merge(Arrays.toString(k.shuffle()), 1, Integer::sum); }
        check("Fisher-Yates uniform over 6 orders", true, uniform(cs, 6, T / 6.0));
        check("sort-by-keys uniform over 6 orders", true, uniform(ck, 6, T / 6.0));
        check("reset", "[1, 2, 3]", Arrays.toString(s.reset()));
        int[] sh = s.shuffle(); Arrays.sort(sh); check("shuffle is a permutation", "[1, 2, 3]", Arrays.toString(sh));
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
