/*
 * ============================================================================
 *  HARD 02 : SUBARRAYS WITH K DIFFERENT INTEGERS              LeetCode #992
 *  https://leetcode.com/problems/subarrays-with-k-different-integers/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java H02_SubarraysKDifferent.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count subarrays with EXACTLY k distinct integers.
 *      [1,2,1,2,3], k=2 -> 7      [1,2,1,3,4], k=3 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    "Exactly k" is not monotone (shrinking can go from k to k-1 OR stay at k),
 *    but "AT MOST k" is. And
 *        exactly(k) = atMost(k) - atMost(k - 1)
 *    atMost(k) is a standard window: for each R, the valid starts are L..R, so it
 *    adds R - L + 1 subarrays ending at R.
 *
 *      [1,2,1,2,3]  atMost(2): R=0 +1, R=1 +2, R=2 +3, R=3 +4, R=4 (3 types → L=3) +2 = 12
 *                   atMost(1): +1 +1 +1 +1 +1 = 5
 *      exactly(2) = 12 - 5 = 7
 *
 *    One-pass alternative: keep TWO left pointers — L1 = smallest start with
 *    <= k distinct, L2 = smallest start with <= k-1 distinct. Subarrays ending at
 *    R with exactly k distinct = L2 - L1.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every start, extend with a distinct counter -> O(n^2).
 *    2. Say why the plain window fails for "exactly".
 *    3. atMost(k) - atMost(k-1) -> two O(n) passes.
 *    4. Optionally: single pass with two left pointers.
 *
 *  APPROACH 1 · BRUTE FORCE — extend from every start      Time O(n^2)  Space O(n)
 *  APPROACH 2 · atMost(k) - atMost(k-1) (best to explain)  Time O(n)    Space O(n)
 *  APPROACH 3 · ONE PASS, TWO LEFT POINTERS                Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    "At most" counts are monotone, so each can be computed by a window in O(n);
 *    the subtraction removes the subarrays with fewer than k distinct values.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Fix the start, extend and count distinct values; count when it equals k: O(n^2)."
 *    AtMost: "Exactly k isn't monotone, but at most k is: for each right end, every start
 *             from L to R works, adding R−L+1. Exactly k = atMost(k) − atMost(k−1). Two
 *             linear passes."
 *    Two L:  "Or keep two left pointers at once, one for <= k and one for <= k−1 distinct;
 *             their gap is the number of exactly-k subarrays ending at R."
 *
 *  EDGE CASES   k larger than the number of distinct values -> 0; k = 1.
 * ============================================================================
 */

import java.util.*;

public class H02_SubarraysKDifferent {

    static int subarraysWithKDistinctBrute(int[] a, int k) {
        int cnt = 0;
        for (int L = 0; L < a.length; L++) {
            Set<Integer> s = new HashSet<>();
            for (int R = L; R < a.length; R++) {
                s.add(a[R]);
                if (s.size() == k) cnt++;
                else if (s.size() > k) break;
            }
        }
        return cnt;
    }

    static int subarraysWithKDistinct(int[] a, int k) { return atMost(a, k) - atMost(a, k - 1); }

    static int atMost(int[] a, int k) {
        int[] cnt = new int[Arrays.stream(a).max().orElse(0) + 1];   // values are small (LC: 1..n)
        int distinct = 0, res = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            if (cnt[a[R]]++ == 0) distinct++;
            while (distinct > k) if (--cnt[a[L++]] == 0) distinct--;
            res += R - L + 1;                       // every start in [L, R] is valid
        }
        return res;
    }

    static int subarraysWithKDistinctOnePass(int[] a, int k) {
        int n = a.length, res = 0;
        int m = Arrays.stream(a).max().orElse(0) + 1;
        int[] c1 = new int[m], c2 = new int[m];
        int d1 = 0, d2 = 0, L1 = 0, L2 = 0;          // window1: <= k distinct; window2: <= k-1 distinct
        for (int R = 0; R < n; R++) {
            if (c1[a[R]]++ == 0) d1++;
            if (c2[a[R]]++ == 0) d2++;
            while (d1 > k) if (--c1[a[L1++]] == 0) d1--;
            while (d2 > k - 1) if (--c2[a[L2++]] == 0) d2--;
            res += L2 - L1;                          // starts in [L1, L2) have exactly k
        }
        return res;
    }

    public static void main(String[] args) {
        check("[1,2,1,2,3] k=2", 7, subarraysWithKDistinct(new int[]{1, 2, 1, 2, 3}, 2));
        check("[1,2,1,3,4] k=3", 3, subarraysWithKDistinct(new int[]{1, 2, 1, 3, 4}, 3));
        check("k too big", 0, subarraysWithKDistinct(new int[]{1, 1}, 2));
        Random r = new Random(9);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 4);
            int k = 1 + r.nextInt(4);
            int want = subarraysWithKDistinctBrute(a, k);
            same("atMost", want, subarraysWithKDistinct(a, k));
            same("one pass " + Arrays.toString(a) + " k=" + k, want, subarraysWithKDistinctOnePass(a, k));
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
