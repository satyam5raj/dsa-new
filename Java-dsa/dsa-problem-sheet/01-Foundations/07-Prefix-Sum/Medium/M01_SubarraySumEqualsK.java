/*
 * ============================================================================
 *  MEDIUM 01 : SUBARRAY SUM EQUALS K                          LeetCode #560
 *  https://leetcode.com/problems/subarray-sum-equals-k/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java M01_SubarraySumEqualsK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count contiguous subarrays whose sum equals k. nums may contain negatives.
 *      [1,1,1], k=2 -> 2       [1,2,3], k=3 -> 2  ([1,2] and [3])
 *
 *  HOW TO THINK ABOUT IT
 *    sum(l..r) = pre[r+1] - pre[l]. We want pre[r+1] - pre[l] = k, i.e.
 *        pre[l] = pre[r+1] - k
 *    So at each position, ask "how many EARLIER prefix sums equal current - k?"
 *
 *      nums      1   2   3          k = 3
 *      prefix  0   1   3   6
 *      seen    {0:1}
 *      x=1 sum=1  need -2 -> 0      seen {0:1, 1:1}
 *      x=2 sum=3  need  0 -> 1 ✓    seen {.., 3:1}      ([1,2])
 *      x=3 sum=6  need  3 -> 1 ✓    seen {.., 6:1}      ([3])        total 2
 *
 *    Why not a sliding window? With negatives, growing the window can DECREASE
 *    the sum, so "shrink when too big" is no longer valid.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all (l, r), re-sum -> O(n^3).
 *    2. Fix l, extend r with a running sum -> O(n^2).
 *    3. Prefix sums + HashMap of counts -> O(n). Seed the map with {0: 1}.
 *    4. Say explicitly why sliding window fails here (negatives).
 *
 *  APPROACH 1 · BRUTE FORCE — re-sum every subarray       Time O(n^3)  Space O(1)
 *  APPROACH 2 · RUNNING SUM FROM EACH START               Time O(n^2)  Space O(1)
 *  APPROACH 3 · PREFIX SUM + HASHMAP (best)               Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For each end r we need the number of good starts l. The map answers that in
 *    O(1) by remembering how many times each prefix sum occurred.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Every subarray, summed from scratch: O(n^3)."
 *    Running:"Fix the start and extend the end keeping a running sum: O(n^2)."
 *    Map:    "A subarray ending here sums to k iff some earlier prefix equals
 *             current − k. I keep a HashMap from prefix sum to how many times it
 *             appeared, starting with {0:1} for the empty prefix. O(n) time and space,
 *             and it works with negatives."
 *
 *  EDGE CASES   k = 0; negatives; zeros (many equal prefixes).
 * ============================================================================
 */

import java.util.*;

public class M01_SubarraySumEqualsK {

    static int subarraySumBrute(int[] a, int k) {
        int cnt = 0;
        for (int l = 0; l < a.length; l++)
            for (int r = l; r < a.length; r++) {
                int s = 0;
                for (int i = l; i <= r; i++) s += a[i];
                if (s == k) cnt++;
            }
        return cnt;
    }

    static int subarraySumRunning(int[] a, int k) {
        int cnt = 0;
        for (int l = 0; l < a.length; l++) {
            int s = 0;
            for (int r = l; r < a.length; r++) if ((s += a[r]) == k) cnt++;
        }
        return cnt;
    }

    static int subarraySum(int[] a, int k) {
        Map<Integer, Integer> seen = new HashMap<>();
        seen.put(0, 1);                                   // empty prefix
        int sum = 0, cnt = 0;
        for (int x : a) {
            sum += x;
            cnt += seen.getOrDefault(sum - k, 0);         // earlier prefixes that complete a sum-k subarray
            seen.merge(sum, 1, Integer::sum);
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("[1,1,1] k=2", 2, subarraySum(new int[]{1, 1, 1}, 2));
        check("[1,2,3] k=3", 2, subarraySum(new int[]{1, 2, 3}, 3));
        check("[1,-1,0] k=0", 3, subarraySum(new int[]{1, -1, 0}, 0));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -3, 3);
            int k = r.nextInt(7) - 3, want = subarraySumBrute(a, k);
            same("running " + Arrays.toString(a) + " k=" + k, want, subarraySumRunning(a, k));
            same("map " + Arrays.toString(a) + " k=" + k, want, subarraySum(a, k));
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
