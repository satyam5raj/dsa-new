/*
 * ============================================================================
 *  MEDIUM 02 : NUMBER OF LONGEST INCREASING SUBSEQUENCE       LeetCode #673
 *  https://leetcode.com/problems/number-of-longest-increasing-subsequence/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java M02_NumberOfLIS.java
 * ============================================================================
 *
 *  PROBLEM
 *    How many strictly increasing subsequences have the maximum length? (n <= 2000; by index positions)
 *      [1,3,5,4,7] -> 2 ([1,3,4,7], [1,3,5,7])        [2,2,2,2,2] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Carry a COUNT next to the length: len[i] = LIS ending at i, cnt[i] = how many of that length end at i.
 *      for j < i with a[j] < a[i]:
 *        len[j] + 1 >  len[i]  -> len[i] = len[j] + 1, cnt[i] = cnt[j]      (new best: replace)
 *        len[j] + 1 == len[i]  -> cnt[i] += cnt[j]                          (tie: add)
 *    Answer = Σ cnt[i] over i with len[i] == max len.
 *
 *  APPROACH 1 · ALL SUBSEQUENCES                         Time O(2^n · n)
 *  APPROACH 2 · O(n^2) LENGTH + COUNT (best for n <= 2000)   Time O(n^2)  Space O(n)
 *  (O(n log n) exists with a Fenwick/segment tree over values storing (len, count) pairs.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Standard LIS dp plus a second array: how many ways to achieve that best length ending here.
 *     A strictly better predecessor resets the count; an equally good one adds its count."
 *
 *  EDGE CASES   all equal -> n; strictly decreasing -> n.
 * ============================================================================
 */

import java.util.*;

public class M02_NumberOfLIS {

    static int brute(int[] a) {
        int best = 0, cnt = 0;
        for (int m = 1; m < 1 << a.length; m++) {
            int prev = Integer.MIN_VALUE, len = 0; boolean ok = true;
            for (int i = 0; i < a.length && ok; i++) if ((m >> i & 1) == 1) { if (a[i] <= prev) ok = false; prev = a[i]; len++; }
            if (!ok) continue;
            if (len > best) { best = len; cnt = 1; } else if (len == best) cnt++;
        }
        return cnt;
    }

    static int findNumberOfLIS(int[] nums) {
        int n = nums.length; int[] len = new int[n], cnt = new int[n]; int best = 0, total = 0;
        for (int i = 0; i < n; i++) {
            len[i] = 1; cnt[i] = 1;
            for (int j = 0; j < i; j++) {
                if (nums[j] >= nums[i]) continue;
                if (len[j] + 1 > len[i]) { len[i] = len[j] + 1; cnt[i] = cnt[j]; }
                else if (len[j] + 1 == len[i]) cnt[i] += cnt[j];
            }
            if (len[i] > best) { best = len[i]; total = cnt[i]; } else if (len[i] == best) total += cnt[i];
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 2, findNumberOfLIS(new int[]{1, 3, 5, 4, 7}));
        check("example 2", 5, findNumberOfLIS(new int[]{2, 2, 2, 2, 2}));
        Random r = new Random(472);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 6); same("random", brute(a), findNumberOfLIS(a)); }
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
