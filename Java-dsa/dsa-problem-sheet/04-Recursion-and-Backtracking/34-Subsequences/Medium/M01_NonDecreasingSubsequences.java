/*
 * ============================================================================
 *  MEDIUM 01 : NON-DECREASING SUBSEQUENCES                    LeetCode #491
 *  https://leetcode.com/problems/non-decreasing-subsequences/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java M01_NonDecreasingSubsequences.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all DIFFERENT non-decreasing subsequences of length >= 2. n <= 15.
 *      [4,6,7,7] -> [[4,6],[4,6,7],[4,6,7,7],[4,7],[4,7,7],[6,7],[6,7,7],[7,7]]
 *
 *  HOW TO THINK ABOUT IT
 *    Backtracking: from position `start`, try each next index j >= start whose value
 *    is >= the last chosen value. We can't SORT to remove duplicates (order matters),
 *    so dedupe per LEVEL with a set: at one recursion level, the same value must only
 *    be chosen once as "the next element".
 *
 *      [4,6,7,7]   from [4,6]: next could be 7 (index 2) or 7 (index 3)
 *                  -> the second 7 at the same level would rebuild [4,6,7] -> skip it
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^n subsequences, keep non-decreasing ones with length >= 2, dedupe
 *       with a Set<List>.
 *    2. Backtracking with a per-level "used" set -> never builds duplicates.
 *
 *  APPROACH 1 · BRUTE FORCE — all subsets + filter + Set     Time O(n · 2^n)  Space O(output) + set
 *  APPROACH 2 · BACKTRACKING + PER-LEVEL USED SET (best)     Time O(n · 2^n)  Space O(n) per level
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Invalid (decreasing) branches are cut immediately, and duplicates are never
 *    generated, so no global hashing of lists is needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Enumerate subsequences, keep the non-decreasing ones of length 2+, put them in a set."
 *    Back:  "dfs(start, path): record path if it has 2+ elements; then for each j from start,
 *            if nums[j] >= the last element and nums[j] hasn't been used at this level, add it
 *            and recurse. The per-level set prevents identical subsequences."
 *
 *  EDGE CASES   all equal values; strictly decreasing input -> [].
 * ============================================================================
 */

import java.util.*;

public class M01_NonDecreasingSubsequences {

    static List<List<Integer>> findBrute(int[] a) {
        Set<List<Integer>> set = new HashSet<>();
        for (int mask = 0; mask < (1 << a.length); mask++) {
            List<Integer> s = new ArrayList<>();
            boolean ok = true;
            for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) {
                if (!s.isEmpty() && s.get(s.size() - 1) > a[i]) { ok = false; break; }
                s.add(a[i]);
            }
            if (ok && s.size() >= 2) set.add(s);
        }
        return canon(new ArrayList<>(set));
    }

    static List<List<Integer>> findSubsequences(int[] a) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(a, 0, new ArrayList<>(), res);
        return canon(res);
    }
    private static void dfs(int[] a, int start, List<Integer> path, List<List<Integer>> res) {
        if (path.size() >= 2) res.add(new ArrayList<>(path));
        Set<Integer> used = new HashSet<>();                       // values tried at THIS level
        for (int j = start; j < a.length; j++) {
            if (!path.isEmpty() && a[j] < path.get(path.size() - 1)) continue;   // must not decrease
            if (!used.add(a[j])) continue;                         // same value at the same level
            path.add(a[j]);
            dfs(a, j + 1, path, res);
            path.remove(path.size() - 1);
        }
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("[4,6,7,7] count", 8, findSubsequences(new int[]{4, 6, 7, 7}).size());
        check("[4,4,3,2,1]", List.of(List.of(4, 4)), findSubsequences(new int[]{4, 4, 3, 2, 1}));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(9), -3, 3);
            same(Arrays.toString(a), findBrute(a), findSubsequences(a));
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
