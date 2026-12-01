/*
 * ============================================================================
 *  MIXED 08 : MAXIMUM SCORE OF A GOOD SUBARRAY                LeetCode #1793
 *  https://leetcode.com/problems/maximum-score-of-a-good-subarray/
 *  Stage 2 · Mixed Test   ->  PATTERN: Greedy Two Pointers (or Monotonic Stack, LC 84)
 *  Run:  java X08_MaxScoreGoodSubarray.java
 * ============================================================================
 *
 *  PROBLEM
 *    score(i..j) = min(nums[i..j]) × (j - i + 1). A good subarray contains index k.
 *    Return the maximum score of a good subarray.
 *      [1,4,3,7,4,5], k=3 -> 15  ([4,3,7,4,5]: min 3 × length 5)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    min × width = largest rectangle in a histogram (LC 84), restricted to
 *    rectangles covering column k. Or: start at k and grow outward greedily.
 *
 *  HOW TO THINK ABOUT IT
 *    Start with [k, k]. Expand toward the LARGER neighbour (it keeps the minimum as
 *    high as possible); update min and the score after each step.
 *
 *      [1 4 3 7 4 5]  k=3
 *      [7]              min 7  score 7
 *      neighbours 3 | 4 -> take 4:   [7 4]          min 4  score 8
 *      neighbours 3 | 5 -> take 5:   [7 4 5]        min 4  score 12
 *      only left 3      -> take 3:   [3 7 4 5]      min 3  score 12
 *      only left 4      -> take 4:   [4 3 7 4 5]    min 3  score 15  <- best
 *      only left 1      -> take 1:   whole array    min 1  score 6
 *
 *  APPROACH 1 · BRUTE FORCE — every i <= k <= j with running min   Time O(n^2)  Space O(1)
 *  APPROACH 2 · GREEDY EXPANSION FROM k (best)                    Time O(n)    Space O(1)
 *  APPROACH 3 · MONOTONIC STACK (LC 84, keep spans covering k)    Time O(n)    Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each left end <= k, extend right from k tracking the minimum: O(n^2)."
 *    Greedy:"Grow the window from k, always absorbing the larger of the two neighbours, since
 *            the smaller one would lower the minimum sooner. Every window size is reached with
 *            the best possible minimum, so the max over steps is optimal. O(n)."
 *    Stack: "Largest-rectangle with a stack; only count a bar's span if it includes k."
 *
 *  EDGE CASES   k at either end; all equal; the single element alone is best.
 * ============================================================================
 */

import java.util.*;

public class X08_MaxScoreGoodSubarray {

    static int maxScoreBrute(int[] a, int k) {
        int best = 0;
        for (int i = k; i >= 0; i--) {
            int mn = Integer.MAX_VALUE;
            for (int x = i; x < k; x++) mn = Math.min(mn, a[x]);
            for (int j = k; j < a.length; j++) { mn = Math.min(mn, a[j]); best = Math.max(best, mn * (j - i + 1)); }
        }
        return best;
    }

    static int maximumScore(int[] a, int k) {
        int L = k, R = k, mn = a[k], best = a[k], n = a.length;
        while (L > 0 || R < n - 1) {
            int left = L > 0 ? a[L - 1] : -1, right = R < n - 1 ? a[R + 1] : -1;
            if (left >= right) mn = Math.min(mn, a[--L]);   // expand toward the larger neighbour
            else mn = Math.min(mn, a[++R]);
            best = Math.max(best, mn * (R - L + 1));
        }
        return best;
    }

    static int maximumScoreStack(int[] a, int k) {
        int n = a.length, best = 0, top = 0;
        int[] st = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            int cur = i == n ? 0 : a[i];
            while (top > 0 && a[st[top - 1]] >= cur) {
                int h = a[st[--top]], left = top == 0 ? -1 : st[top - 1];
                if (left < k && k < i) best = Math.max(best, h * (i - left - 1));   // span (left, i) must contain k
            }
            st[top++] = i;
        }
        return best;
    }

    public static void main(String[] args) {
        check("[1,4,3,7,4,5] k=3", 15, maximumScore(new int[]{1, 4, 3, 7, 4, 5}, 3));
        check("[5,5,4,5,4,1,1,1] k=0", 20, maximumScore(new int[]{5, 5, 4, 5, 4, 1, 1, 1}, 0));
        Random r = new Random(8);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 9);
            int k = r.nextInt(a.length);
            int want = maxScoreBrute(a, k);
            same("greedy " + Arrays.toString(a) + " k=" + k, want, maximumScore(a, k));
            same("stack", want, maximumScoreStack(a, k));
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
