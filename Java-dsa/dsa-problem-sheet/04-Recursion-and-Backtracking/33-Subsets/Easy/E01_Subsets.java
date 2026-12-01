/*
 * ============================================================================
 *  EASY 01 : SUBSETS                                          LeetCode #78
 *  https://leetcode.com/problems/subsets/
 *  Stage 4 · Pattern 33 · Subsets
 *  Run:  java E01_Subsets.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums has distinct values. Return all 2^n subsets (any order).
 *      [1,2,3] -> [[],[1],[2],[1,2],[3],[1,3],[2,3],[1,2,3]]
 *
 *  HOW TO THINK ABOUT IT
 *    Each element: take or skip. A decision tree with depth n and 2^n leaves:
 *
 *                       []
 *              take 1 /    \ skip 1
 *                  [1]      []
 *          take 2 /  \     /  \
 *             [1,2]  [1] [2]   []          ... each leaf is a subset
 *
 *    Cascading: start with [[]]; for each element, copy every existing subset and
 *    add the element to the copy (the count doubles each time).
 *    Bitmask: for mask in 0..2^n-1, element i is in the subset iff bit i is set.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    All three are O(n · 2^n) — the output itself has that size. Pick one, mention the
 *    others, and explain the backtracking "add, recurse, remove" step.
 *
 *  APPROACH 1 · RECURSION: INCLUDE / EXCLUDE              Time O(n · 2^n)  Space O(n) stack
 *  APPROACH 2 · CASCADING (iterative)                     Time O(n · 2^n)  Space O(1) extra
 *  APPROACH 3 · BITMASK ENUMERATION                       Time O(n · 2^n)  Space O(1) extra
 *
 *  WHY NO APPROACH IS ASYMPTOTICALLY "BETTER"
 *    You must output 2^n lists averaging n/2 elements; every method is bounded by
 *    that. The differences are style: recursion generalises best (duplicates,
 *    pruning), bitmask is shortest, cascading avoids recursion.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursion: "dfs(i): either add nums[i] and recurse, then remove it (backtrack), or skip it.
 *                At i == n I record a copy of the current list."
 *    Cascade:   "Start with the empty subset; for each number, append it to a copy of every
 *                subset built so far."
 *    Bitmask:   "Numbers 0..2^n−1 encode all subsets; bit i says whether nums[i] is included."
 *
 *  EDGE CASES   n = 1 -> [[], [x]]; record a COPY of the current list (not the same object).
 * ============================================================================
 */

import java.util.*;

public class E01_Subsets {

    static List<List<Integer>> subsetsRec(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(nums, 0, new ArrayList<>(), res);
        return res;
    }
    private static void dfs(int[] nums, int i, List<Integer> cur, List<List<Integer>> res) {
        if (i == nums.length) { res.add(new ArrayList<>(cur)); return; }   // copy!
        cur.add(nums[i]);
        dfs(nums, i + 1, cur, res);                                        // take
        cur.remove(cur.size() - 1);                                        // backtrack
        dfs(nums, i + 1, cur, res);                                        // skip
    }

    static List<List<Integer>> subsetsCascade(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        res.add(new ArrayList<>());
        for (int x : nums) {
            int size = res.size();
            for (int i = 0; i < size; i++) { List<Integer> s = new ArrayList<>(res.get(i)); s.add(x); res.add(s); }
        }
        return res;
    }

    static List<List<Integer>> subsets(int[] nums) {
        int n = nums.length;
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> s = new ArrayList<>();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s.add(nums[i]);
            res.add(s);
        }
        return res;
    }

    static List<List<Integer>> canon(List<List<Integer>> x) {
        List<List<Integer>> c = new ArrayList<>();
        for (List<Integer> s : x) { List<Integer> t = new ArrayList<>(s); Collections.sort(t); c.add(t); }
        c.sort(Comparator.comparing(Object::toString));
        return c;
    }

    public static void main(String[] args) {
        check("[1,2,3]", canon(List.of(List.of(), List.of(1), List.of(2), List.of(1, 2), List.of(3), List.of(1, 3), List.of(2, 3), List.of(1, 2, 3))), canon(subsets(new int[]{1, 2, 3})));
        check("[0]", canon(List.of(List.of(), List.of(0))), canon(subsets(new int[]{0})));
        Random r = new Random(1);
        for (int t = 0; t < 200; t++) {
            int[] a = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(7), -9, 9)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            List<List<Integer>> want = canon(subsetsRec(a));
            same("count is 2^n", 1 << a.length, want.size());
            same("cascade", want, canon(subsetsCascade(a)));
            same("bitmask", want, canon(subsets(a)));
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
