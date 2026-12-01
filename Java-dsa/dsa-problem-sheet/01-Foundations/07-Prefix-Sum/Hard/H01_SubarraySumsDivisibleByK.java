/*
 * ============================================================================
 *  HARD 01 : SUBARRAY SUMS DIVISIBLE BY K                     LeetCode #974
 *  https://leetcode.com/problems/subarray-sums-divisible-by-k/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java H01_SubarraySumsDivisibleByK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count non-empty subarrays whose sum is divisible by k.
 *      [4,5,0,-2,-3,1], k=5 -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    sum(l..r) divisible by k  <=>  pre[r+1] ≡ pre[l]  (mod k).
 *    So count PAIRS of prefixes with the same remainder. Keep cnt[remainder]:
 *    each new prefix pairs with every earlier prefix of the same remainder.
 *
 *      nums     4   5   0  -2  -3   1          k = 5
 *      prefix 0   4   9   9   7   4   5
 *      mod 5  0   4   4   4   2   4   0
 *      pairs:     +0  +1  +2  +0  +3  +1   = 7
 *
 *    Java trap: (-2) % 5 == -2. Normalise: ((x % k) + k) % k.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subarray with a running sum -> O(n^2).
 *    2. Rewrite divisibility as equal remainders of prefix sums.
 *    3. Count remainders in an int[k] (k is small) with cnt[0] = 1 for the empty prefix.
 *    4. Mention the negative-modulo trap before you're asked.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREFIX REMAINDER COUNTS (best)            Time O(n)    Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A subarray is identified by two prefix positions. Grouping prefixes by
 *    remainder lets us count all valid pairs incrementally in one pass.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Fix the start, extend the end with a running sum, test % k: O(n^2)."
 *    Best:  "Two prefix sums with the same remainder mod k bound a divisible subarray.
 *            I keep how many prefixes had each remainder (starting with cnt[0] = 1),
 *            and add cnt[r] before incrementing it. I normalise negative remainders.
 *            O(n) time, O(k) space."
 *
 *  EDGE CASES   negatives (normalise mod); k = 1 (every subarray); zeros.
 * ============================================================================
 */

import java.util.*;

public class H01_SubarraySumsDivisibleByK {

    static int subarraysDivByKBrute(int[] a, int k) {
        int cnt = 0;
        for (int l = 0; l < a.length; l++) {
            int s = 0;
            for (int r = l; r < a.length; r++) if ((s += a[r]) % k == 0) cnt++;   // 0 % k is 0 even for negatives
        }
        return cnt;
    }

    static int subarraysDivByK(int[] a, int k) {
        int[] cnt = new int[k];
        cnt[0] = 1;                                     // empty prefix has remainder 0
        int sum = 0, res = 0;
        for (int x : a) {
            sum += x;
            int mod = ((sum % k) + k) % k;              // Java % can be negative
            res += cnt[mod];
            cnt[mod]++;
        }
        return res;
    }

    public static void main(String[] args) {
        check("[4,5,0,-2,-3,1] k=5", 7, subarraysDivByK(new int[]{4, 5, 0, -2, -3, 1}, 5));
        check("[5] k=9", 0, subarraysDivByK(new int[]{5}, 9));
        check("[-1,2,9] k=2 (negative mod)", 2, subarraysDivByK(new int[]{-1, 2, 9}, 2));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -6, 6);
            int k = 1 + r.nextInt(5);
            same(Arrays.toString(a) + " k=" + k, subarraysDivByKBrute(a, k), subarraysDivByK(a, k));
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
