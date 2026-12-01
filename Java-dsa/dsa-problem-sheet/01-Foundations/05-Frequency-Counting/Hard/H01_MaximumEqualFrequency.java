/*
 * ============================================================================
 *  HARD 01 : MAXIMUM EQUAL FREQUENCY                          LeetCode #1224
 *  https://leetcode.com/problems/maximum-equal-frequency/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java H01_MaximumEqualFrequency.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the longest prefix of nums from which you can remove EXACTLY ONE
 *    element so that every remaining value has the same count. (Removing the
 *    only element and leaving nothing counts as valid.)
 *      [2,2,1,1,5,3,3,5] -> 7   prefix [2,2,1,1,5,3,3], remove 5 -> all twice
 *
 *  HOW TO THINK ABOUT IT
 *    Keep two tables while extending the prefix:
 *      cnt[v]   = how many times value v appears
 *      freq[k]  = how many values appear exactly k times   (frequency of frequencies)
 *      maxF     = the largest count so far
 *    A prefix of length len is fixable in exactly these cases:
 *      (a) maxF == 1                 every value appears once -> remove any one
 *      (b) freq[maxF] * maxF + 1 == len  -> every value has maxF copies plus ONE
 *                                            extra value seen once: remove that single
 *      (c) freq[maxF-1] * (maxF-1) + maxF == len and freq[maxF] == 1
 *                                            -> one value is one too high: remove one copy
 *      (d) only one distinct value (freq[maxF] == 1 and maxF == len)
 *
 *      prefix 2 2 1 1 5 3 3       cnt 2:2 1:2 5:1 3:2   freq[2]=3 freq[1]=1  maxF=2
 *      len 7:  freq[2]*2 + 1 = 7 ✓  (case b: remove the lone 5)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for every prefix, try removing each element, recount, check equal.
 *       O(n^3), or O(n^2) with smarter checking.
 *    2. Incremental: maintain cnt and freq as the prefix grows; the four cases
 *       are O(1) checks. Explain each case with a tiny example.
 *
 *  APPROACH 1 · BRUTE FORCE — check every prefix from scratch   Time O(n^2)   Space O(n)
 *       (for each prefix, count, then test each distinct value as the one to remove)
 *  APPROACH 2 · COUNT + FREQUENCY-OF-COUNTS (best)              Time O(n)     Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Adding one element changes one count by +1, which changes freq in two
 *    slots. So the "shape" of all counts is updated in O(1) instead of rebuilt.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each prefix I count values, then try removing one copy of each
 *            distinct value and check whether all counts are equal: O(n^2)."
 *    Best:  "I maintain cnt[value] and freq[count]. A prefix works if all counts are 1;
 *            or all values have the max count except one value with count 1; or all
 *            have maxF−1 except one value with maxF; or there's a single value. Each
 *            check is O(1), so the whole scan is O(n)."
 *
 *  EDGE CASES   all distinct [1,2,3] -> 3; single value repeated [1,1,1] -> 3;
 *               length 2 -> 2 always.
 * ============================================================================
 */

import java.util.*;

public class H01_MaximumEqualFrequency {

    // APPROACH 1: rebuild counts for every prefix, try removing one copy of each value
    static int maxEqualFreqBrute(int[] nums) {
        int best = 0;
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int len = 1; len <= nums.length; len++) {
            cnt.merge(nums[len - 1], 1, Integer::sum);
            for (int v : new ArrayList<>(cnt.keySet())) {
                Map<Integer, Integer> c = new HashMap<>(cnt);
                if (c.merge(v, -1, Integer::sum) == 0) c.remove(v);
                if (new HashSet<>(c.values()).size() <= 1) { best = len; break; }   // 0 or 1 distinct counts
            }
        }
        return best;
    }

    // APPROACH 2: cnt + frequency of counts
    static int maxEqualFreq(int[] nums) {
        int[] cnt = new int[100_001], freq = new int[100_002];
        int maxF = 0, best = 0;
        for (int i = 0; i < nums.length; i++) {
            int v = nums[i], len = i + 1;
            freq[cnt[v]]--;                 // v leaves its old count bucket
            cnt[v]++;
            freq[cnt[v]]++;                 // and joins the new one
            maxF = Math.max(maxF, cnt[v]);
            boolean ok =
                    maxF == 1                                                    // all distinct
                 || freq[maxF] * maxF + 1 == len                                 // one extra single
                 || (freq[maxF] == 1 && freq[maxF - 1] * (maxF - 1) + maxF == len) // one value one too high
                 || freq[maxF] * maxF == len && freq[maxF] == 1;                 // a single distinct value
            if (ok) best = len;
        }
        return best;
    }

    public static void main(String[] args) {
        check("[2,2,1,1,5,3,3,5]", 7, maxEqualFreq(new int[]{2, 2, 1, 1, 5, 3, 3, 5}));
        check("[1,1,1,2,2,2,3,3,3,4,4,4,5]", 13, maxEqualFreq(new int[]{1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 4, 5}));
        check("[1,2,3] all distinct", 3, maxEqualFreq(new int[]{1, 2, 3}));
        check("[1,1,1] one value", 3, maxEqualFreq(new int[]{1, 1, 1}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 2 + r.nextInt(12), 1, 4);
            same(Arrays.toString(a), maxEqualFreqBrute(a), maxEqualFreq(a));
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
