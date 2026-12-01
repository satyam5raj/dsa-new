/*
 * ============================================================================
 *  HARD 02 : PATCHING ARRAY                                   LeetCode #330
 *  https://leetcode.com/problems/patching-array/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java H02_PatchingArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted positive nums and n (≤ 2^31 - 1). Minimum number of patches (numbers to add) so every
 *    integer in [1, n] is the sum of some subset.
 *      [1,3], n 6 -> 1 (add 2)        [1,5,10], n 20 -> 2 (add 2 and 4)        [1,2,2], n 5 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Invariant: all sums in [1, miss) are buildable (miss = smallest sum we can't make yet).
 *      - next number x <= miss: adding x extends the range to [1, miss + x).
 *      - otherwise (x > miss, or numbers exhausted): miss itself can never be built from larger numbers,
 *        so we MUST patch; the best patch is miss itself (largest value that still connects), giving
 *        [1, 2·miss).
 *    Stop when miss > n. Use long (miss can exceed int).
 *
 *  APPROACH 1 · TRY SMALL PATCH SETS + SUBSET-SUM CHECK (tiny n)   exponential
 *  APPROACH 2 · GREEDY "SMALLEST MISSING SUM" (best)              Time O(len + log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Keep the smallest sum I can't make. A number no larger than it extends my range; if the next number
 *     is too big, nothing will ever produce that sum, so I patch with exactly that value, doubling the
 *     range. Each patch at least doubles coverage, so there are O(log n) patches."
 *
 *  EDGE CASES   empty nums; n huge (long arithmetic).
 * ============================================================================
 */

import java.util.*;

public class H02_PatchingArray {

    static boolean coversAll(List<Integer> nums, int n) {
        boolean[] can = new boolean[n + 1]; can[0] = true;
        for (int x : nums) for (int s = n; s >= x; s--) if (can[s - x]) can[s] = true;
        for (int s = 1; s <= n; s++) if (!can[s]) return false;
        return true;
    }
    static int brute(int[] nums, int n) {                              // BFS on number of patches, patch values 1..n
        for (int k = 0; ; k++) if (tryPatches(nums, n, k, 1, new ArrayList<>())) return k;
    }
    private static boolean tryPatches(int[] nums, int n, int k, int minVal, List<Integer> patches) {
        if (k == 0) { List<Integer> all = new ArrayList<>(patches); for (int x : nums) all.add(x); return coversAll(all, n); }
        for (int v = minVal; v <= n; v++) { patches.add(v); if (tryPatches(nums, n, k - 1, v, patches)) return true; patches.remove(patches.size() - 1); }
        return false;
    }

    static int minPatches(int[] nums, int n) {
        long miss = 1;
        int patches = 0, i = 0;
        while (miss <= n) {
            if (i < nums.length && nums[i] <= miss) miss += nums[i++];
            else { miss += miss; patches++; }                          // patch with `miss`
        }
        return patches;
    }

    public static void main(String[] args) {
        check("example 1", 1, minPatches(new int[]{1, 3}, 6));
        check("example 2", 2, minPatches(new int[]{1, 5, 10}, 20));
        check("example 3", 0, minPatches(new int[]{1, 2, 2}, 5));
        check("huge n", 31, minPatches(new int[]{}, Integer.MAX_VALUE));
        Random r = new Random(368);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, r.nextInt(4), 1, 12); Arrays.sort(a);
            int n = 1 + r.nextInt(14);
            same("random", brute(a, n), minPatches(a, n));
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
