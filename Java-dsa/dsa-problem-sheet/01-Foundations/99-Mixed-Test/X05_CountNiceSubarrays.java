/*
 * ============================================================================
 *  MIXED 05 : COUNT NUMBER OF NICE SUBARRAYS                  LeetCode #1248
 *  https://leetcode.com/problems/count-number-of-nice-subarrays/
 *  Stage 1 · Mixed Test   ->  PATTERN: Prefix Count + HashMap  (or atMost window)
 *  Run:  java X05_CountNiceSubarrays.java
 * ============================================================================
 *
 *  PROBLEM
 *    A subarray is nice if it contains exactly k odd numbers. Count them.
 *      [1,1,2,1,1], k=3 -> 2       [2,2,2,1,2,2,1,2,2,2], k=2 -> 16
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Replace each number by (x % 2): "exactly k odds" = "subarray sum == k" on a
 *    0/1 array -> LC 560 (prefix + HashMap). Or exactly(k) = atMost(k) - atMost(k-1).
 *
 *  HOW TO THINK ABOUT IT
 *      nums   2 2 2 1 2 2 1 2 2 2      k = 2
 *      odd?   0 0 0 1 0 0 1 0 0 0
 *      prefix odd counts: 0 0 0 0 1 1 1 2 2 2 2
 *      for each prefix p, add how many earlier prefixes equal p - 2
 *      -> four prefixes with 0 × four prefixes with 2 = 16
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subarray with a running odd count -> O(n^2).
 *    2. Prefix counts in an int[] (counts are <= n) -> O(n).
 *    3. Alternative: atMost(k) - atMost(k-1) with windows.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREFIX ODD COUNTS (best)                  Time O(n)    Space O(n)
 *  APPROACH 3 · atMost(k) - atMost(k-1)                   Time O(n)    Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Every start, extend counting odd numbers: O(n^2)."
 *    Prefix: "Map each number to 1 if odd. Then it's 'subarrays with sum k': for each
 *             prefix count p I add how many earlier prefixes had p − k. O(n)."
 *    AtMost: "Exactly k = at most k minus at most k−1, each a standard window."
 *
 *  EDGE CASES   no odd numbers; k larger than the odd count -> 0.
 * ============================================================================
 */

import java.util.*;

public class X05_CountNiceSubarrays {

    static int numberOfSubarraysBrute(int[] a, int k) {
        int cnt = 0;
        for (int l = 0; l < a.length; l++) {
            int odd = 0;
            for (int r = l; r < a.length; r++) {
                odd += a[r] & 1;
                if (odd == k) cnt++;
                else if (odd > k) break;
            }
        }
        return cnt;
    }

    static int numberOfSubarrays(int[] a, int k) {
        int[] seen = new int[a.length + 1];      // seen[p] = prefixes with p odd numbers
        seen[0] = 1;
        int odd = 0, cnt = 0;
        for (int x : a) {
            odd += x & 1;
            if (odd >= k) cnt += seen[odd - k];
            seen[odd]++;
        }
        return cnt;
    }

    static int numberOfSubarraysWindow(int[] a, int k) { return atMost(a, k) - atMost(a, k - 1); }
    private static int atMost(int[] a, int k) {
        if (k < 0) return 0;
        int res = 0, odd = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            odd += a[R] & 1;
            while (odd > k) odd -= a[L++] & 1;
            res += R - L + 1;
        }
        return res;
    }

    public static void main(String[] args) {
        check("[1,1,2,1,1] k=3", 2, numberOfSubarrays(new int[]{1, 1, 2, 1, 1}, 3));
        check("[2,4,6] k=1", 0, numberOfSubarrays(new int[]{2, 4, 6}, 1));
        check("[2,2,2,1,2,2,1,2,2,2] k=2", 16, numberOfSubarrays(new int[]{2, 2, 2, 1, 2, 2, 1, 2, 2, 2}, 2));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            int k = 1 + r.nextInt(4);
            int want = numberOfSubarraysBrute(a, k);
            same("prefix", want, numberOfSubarrays(a, k));
            same("window " + Arrays.toString(a) + " k=" + k, want, numberOfSubarraysWindow(a, k));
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
