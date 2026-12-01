/*
 * ============================================================================
 *  MEDIUM 01 : RANDOM PICK INDEX                              LeetCode #398
 *  https://leetcode.com/problems/random-pick-index/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java M01_RandomPickIndex.java
 * ============================================================================
 *
 *  PROBLEM
 *    Array with duplicates; pick(target) returns a uniformly random index i with nums[i] == target (target is
 *    guaranteed present). The intended solution must not use extra memory proportional to n.
 *      [1,2,3,3,3]: pick(3) -> 2, 3 or 4 each with probability 1/3; pick(1) -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Precomputing value -> list of indices gives O(1) picks but O(n) memory. Reservoir sampling over the
 *    MATCHING indices only: count matches c as you scan; replace the pick with probability 1/c.
 *
 *  APPROACH 1 · MAP value -> INDEX LIST                  Time O(1) per pick, Space O(n)
 *  APPROACH 2 · RESERVOIR OVER MATCHES (intended)        Time O(n) per pick, Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Treat the matching indices as a stream and do reservoir sampling on it: the c-th match replaces my
 *     answer with probability 1/c, which makes every match equally likely."
 *
 *  EDGE CASES   a single match -> always that index.
 * ============================================================================
 */

import java.util.*;

public class M01_RandomPickIndex {

    static final class WithMap { final Map<Integer, List<Integer>> idx = new HashMap<>(); final Random rnd; WithMap(int[] a, Random r) { for (int i = 0; i < a.length; i++) idx.computeIfAbsent(a[i], k -> new ArrayList<>()).add(i); rnd = r; } int pick(int t) { List<Integer> l = idx.get(t); return l.get(rnd.nextInt(l.size())); } }

    static final class Solution {
        final int[] nums; final Random rnd;
        Solution(int[] nums, Random rnd) { this.nums = nums; this.rnd = rnd; }
        int pick(int target) {
            int chosen = -1, count = 0;
            for (int i = 0; i < nums.length; i++) if (nums[i] == target && rnd.nextInt(++count) == 0) chosen = i;
            return chosen;
        }
    }

    static boolean uniform(int[] counts, int[] which, double expected) { for (int i : which) if (Math.abs(counts[i] - expected) > 5 * Math.sqrt(expected)) return false; return true; }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 3, 3};
        Solution s = new Solution(a, new Random(663)); WithMap m = new WithMap(a, new Random(664));
        check("pick(1)", 0, s.pick(1));
        int T = 45000; int[] cs = new int[5], cm = new int[5];
        for (int t = 0; t < T; t++) { cs[s.pick(3)]++; cm[m.pick(3)]++; }
        check("only indices of 3", 0, cs[0] + cs[1] + cm[0] + cm[1]);
        check("reservoir uniform", true, uniform(cs, new int[]{2, 3, 4}, T / 3.0));
        check("map uniform", true, uniform(cm, new int[]{2, 3, 4}, T / 3.0));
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
