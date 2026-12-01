/*
 * ============================================================================
 *  MEDIUM 03 : LARGEST DIVISIBLE SUBSET                       LeetCode #368
 *  https://leetcode.com/problems/largest-divisible-subset/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java M03_LargestDivisibleSubset.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct positive integers (n <= 1000). Return the largest subset where every pair (a, b) has
 *    a % b == 0 or b % a == 0. Any valid largest subset is accepted.
 *      [1,2,3] -> [1,2] (or [1,3])        [1,2,4,8] -> [1,2,4,8]
 *
 *  HOW TO THINK ABOUT IT
 *    After SORTING, a valid subset is a CHAIN where each element divides the next (divisibility is
 *    transitive: if a | b and b | c then a | c, so checking neighbours suffices).
 *    -> LIS with the link "nums[j] divides nums[i]". Keep parent[i] to rebuild the chain.
 *
 *  APPROACH 1 · ALL SUBSETS, CHECK EVERY PAIR            Time O(2^n · n^2)
 *  APPROACH 2 · SORT + LIS-STYLE dp + PARENT LINKS       Time O(n^2)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sorted, a divisible set is a chain where each element divides the next — transitivity covers all
 *     pairs. So it's longest chain = LIS with divisibility instead of '<'. I store the predecessor of each
 *     element to output the subset."
 *
 *  EDGE CASES   single element; 1 divides everything.
 * ============================================================================
 */

import java.util.*;

public class M03_LargestDivisibleSubset {

    static int bruteSize(int[] a) {
        int best = 0;
        for (int m = 1; m < 1 << a.length; m++) { List<Integer> s = new ArrayList<>(); for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s.add(a[i]); if (valid(s)) best = Math.max(best, s.size()); }
        return best;
    }
    static boolean valid(List<Integer> s) { for (int x : s) for (int y : s) if (x % y != 0 && y % x != 0) return false; return true; }

    static List<Integer> largestDivisibleSubset(int[] nums) {
        int[] a = nums.clone(); Arrays.sort(a);
        int n = a.length; int[] len = new int[n], parent = new int[n]; int bestEnd = 0;
        for (int i = 0; i < n; i++) {
            len[i] = 1; parent[i] = -1;
            for (int j = 0; j < i; j++) if (a[i] % a[j] == 0 && len[j] + 1 > len[i]) { len[i] = len[j] + 1; parent[i] = j; }
            if (len[i] > len[bestEnd]) bestEnd = i;
        }
        LinkedList<Integer> out = new LinkedList<>();
        for (int i = bestEnd; i >= 0; i = parent[i]) out.addFirst(a[i]);
        return out;
    }

    public static void main(String[] args) {
        check("example 1 size", 2, largestDivisibleSubset(new int[]{1, 2, 3}).size());
        check("example 2", List.of(1, 2, 4, 8), largestDivisibleSubset(new int[]{1, 2, 4, 8}));
        Random r = new Random(473);
        for (int t = 0; t < 300; t++) {
            int[] a = r.ints(1 + r.nextInt(10), 1, 40).distinct().toArray();
            List<Integer> got = largestDivisibleSubset(a);
            same("valid", true, valid(got)); same("largest", bruteSize(a), got.size());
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
