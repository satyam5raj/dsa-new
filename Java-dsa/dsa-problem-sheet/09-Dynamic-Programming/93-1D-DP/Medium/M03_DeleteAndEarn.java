/*
 * ============================================================================
 *  MEDIUM 03 : DELETE AND EARN                                LeetCode #740
 *  https://leetcode.com/problems/delete-and-earn/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java M03_DeleteAndEarn.java
 * ============================================================================
 *
 *  PROBLEM
 *    Pick any nums[i]: earn nums[i] points, then delete EVERY element equal to nums[i] − 1 and nums[i] + 1.
 *    Repeat until empty. Maximum points. (values <= 10^4)
 *      [3,4,2] -> 6 (take 4 deletes 3; take 2)        [2,2,3,3,3,4] -> 9 (take all three 3s)
 *
 *  HOW TO THINK ABOUT IT
 *    If you take one copy of v you might as well take ALL copies (taking v doesn't delete other v's).
 *    So each VALUE is a "house" worth v · count(v), and taking v forbids v−1 and v+1 — adjacent houses.
 *        earn[v] = v · count(v);   dp[v] = max(dp[v−1], dp[v−2] + earn[v])   -> House Robber over values.
 *
 *  APPROACH 1 · SIMULATE THE GAME (recursion over picks)  exponential
 *  APPROACH 2 · BUCKET BY VALUE + HOUSE ROBBER            Time O(n + maxValue)  Space O(maxValue)
 *  APPROACH 3 · SORT DISTINCT VALUES + HOUSE ROBBER       Time O(n log n) — better when values are huge/sparse
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Taking a value means taking all its copies, and it blocks its neighbours by value. Lay the values out
 *     on a number line with weight v·count — that's House Robber on that line."
 *
 *  EDGE CASES   single element; gaps between values (no conflict across a gap).
 * ============================================================================
 */

import java.util.*;

public class M03_DeleteAndEarn {

    static int simulate(List<Integer> a) {
        int best = 0;
        for (int i = 0; i < a.size(); i++) {
            int v = a.get(i); List<Integer> rest = new ArrayList<>();
            for (int j = 0; j < a.size(); j++) if (j != i && a.get(j) != v - 1 && a.get(j) != v + 1) rest.add(a.get(j));
            best = Math.max(best, v + simulate(rest));
        }
        return best;
    }

    static int deleteAndEarn(int[] nums) {
        int max = 0; for (int x : nums) max = Math.max(max, x);
        int[] earn = new int[max + 1];
        for (int x : nums) earn[x] += x;
        int p2 = 0, p1 = 0;                                       // House Robber over v = 0..max
        for (int v = 0; v <= max; v++) { int c = Math.max(p1, p2 + earn[v]); p2 = p1; p1 = c; }
        return p1;
    }

    static int sortedDistinct(int[] nums) {
        TreeMap<Integer, Integer> earn = new TreeMap<>(); for (int x : nums) earn.merge(x, x, Integer::sum);
        int p2 = 0, p1 = 0, prev = Integer.MIN_VALUE;
        for (Map.Entry<Integer, Integer> e : earn.entrySet()) {
            int v = e.getKey(), c;
            if (v == prev + 1) c = Math.max(p1, p2 + e.getValue());     // conflicts with prev
            else c = p1 + e.getValue();                                // gap: free to take
            p2 = p1; p1 = c; prev = v;
        }
        return p1;
    }

    public static void main(String[] args) {
        check("example 1", 6, deleteAndEarn(new int[]{3, 4, 2}));
        check("example 2", 9, deleteAndEarn(new int[]{2, 2, 3, 3, 3, 4}));
        Random r = new Random(440);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(7), 1, 6);
            List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x);
            int want = simulate(l);
            same("bucket", want, deleteAndEarn(a)); same("sorted", want, sortedDistinct(a));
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
