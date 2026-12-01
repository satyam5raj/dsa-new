/*
 * ============================================================================
 *  MEDIUM 01 : SUBSETS II                                     LeetCode #90
 *  https://leetcode.com/problems/subsets-ii/
 *  Stage 4 · Pattern 33 · Subsets
 *  Run:  java M01_SubsetsII.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums MAY contain duplicates. Return all subsets without duplicate subsets.
 *      [1,2,2] -> [[],[1],[1,2],[1,2,2],[2],[2,2]]
 *
 *  HOW TO THINK ABOUT IT
 *    Sort first so equal values are adjacent. Use the "choose the next element"
 *    recursion: at each level, loop j from i to n-1 choosing nums[j] as the next
 *    element of the subset. If nums[j] == nums[j-1] and j > i, choosing it would
 *    recreate a subset already built from nums[j-1] at this level -> skip.
 *
 *      sorted [1,2,2]
 *      level 0 picks: 1 | 2 | (2 again at the same level -> skip)
 *      under [2]: next 2 (j = i, the first at its level) -> [2,2]   ✓ allowed
 *
 *    "Same level" is the key: [2,2] uses two different 2s at DIFFERENT levels, which
 *    is fine; picking "the second 2" instead of "the first 2" at the SAME level is the
 *    duplicate.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate all 2^n subsets of the sorted array, dedupe with a Set of lists.
 *    2. Sort + skip duplicates at the same level -> never generates a duplicate.
 *    3. (Alternative: count each distinct value; for value v with count c, append it
 *       0..c times.)
 *
 *  APPROACH 1 · BRUTE FORCE — all subsets + Set           Time O(n · 2^n)  Space O(n · 2^n) set
 *  APPROACH 2 · SORT + SKIP AT THE SAME LEVEL (best)      Time O(n · 2^n)  Space O(n) stack
 *  APPROACH 3 · DISTINCT VALUES WITH MULTIPLICITY         Time O(n · output)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    It produces each distinct subset exactly once, so no hashing of lists and no
 *    wasted generation (with many duplicates, far fewer than 2^n subsets exist).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate all subsets of the sorted array and drop duplicates with a HashSet."
 *    Skip:  "Sort; dfs(start) records the current subset, then tries each j >= start as the
 *            next element, skipping j when nums[j] equals nums[j−1] and j > start — that
 *            choice was already explored at this level."
 *    Count: "Group equal values and, for each group, branch on how many copies to take."
 *
 *  EDGE CASES   all duplicates [2,2,2] -> 4 subsets; no duplicates (same as LC 78).
 * ============================================================================
 */

import java.util.*;

public class M01_SubsetsII {

    static List<List<Integer>> subsetsWithDupBrute(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        Set<List<Integer>> set = new HashSet<>();
        for (int mask = 0; mask < (1 << a.length); mask++) {
            List<Integer> s = new ArrayList<>();
            for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) s.add(a[i]);
            set.add(s);
        }
        return canon(new ArrayList<>(set));
    }

    static List<List<Integer>> subsetsWithDup(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        dfs(a, 0, new ArrayList<>(), res);
        return canon(res);
    }
    private static void dfs(int[] a, int start, List<Integer> cur, List<List<Integer>> res) {
        res.add(new ArrayList<>(cur));
        for (int j = start; j < a.length; j++) {
            if (j > start && a[j] == a[j - 1]) continue;     // same value at the same level: skip
            cur.add(a[j]);
            dfs(a, j + 1, cur, res);
            cur.remove(cur.size() - 1);
        }
    }

    static List<List<Integer>> subsetsWithDupCount(int[] nums) {
        TreeMap<Integer, Integer> cnt = new TreeMap<>();
        for (int x : nums) cnt.merge(x, 1, Integer::sum);
        List<List<Integer>> res = new ArrayList<>();
        res.add(new ArrayList<>());
        for (var e : cnt.entrySet()) {
            int size = res.size();
            for (int i = 0; i < size; i++) {
                List<Integer> base = res.get(i);
                for (int c = 1; c <= e.getValue(); c++) {      // take 1..count copies
                    List<Integer> s = new ArrayList<>(base);
                    for (int k = 0; k < c; k++) s.add(e.getKey());
                    res.add(s);
                }
            }
        }
        return canon(res);
    }

    static List<List<Integer>> canon(List<List<Integer>> x) {
        List<List<Integer>> c = new ArrayList<>();
        for (List<Integer> s : x) { List<Integer> t = new ArrayList<>(s); Collections.sort(t); c.add(t); }
        c.sort(Comparator.comparing(Object::toString));
        return c;
    }

    public static void main(String[] args) {
        check("[1,2,2]", canon(List.of(List.of(), List.of(1), List.of(1, 2), List.of(1, 2, 2), List.of(2), List.of(2, 2))), subsetsWithDup(new int[]{1, 2, 2}));
        check("[2,2,2] has 4 subsets", 4, subsetsWithDup(new int[]{2, 2, 2}).size());
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), 0, 3);
            List<List<Integer>> want = subsetsWithDupBrute(a);
            same("skip " + Arrays.toString(a), want, subsetsWithDup(a));
            same("count", want, subsetsWithDupCount(a));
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
