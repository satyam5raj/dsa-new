/*
 * ============================================================================
 *  MEDIUM 01 : PERMUTATIONS II                                LeetCode #47
 *  https://leetcode.com/problems/permutations-ii/
 *  Stage 4 · Pattern 35 · Permutations
 *  Run:  java M01_PermutationsII.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums may contain duplicates. Return all UNIQUE permutations.
 *      [1,1,2] -> [[1,1,2],[1,2,1],[2,1,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Two equal values are interchangeable: [1a,1b,2] and [1b,1a,2] are the same.
 *    Rule (after sorting): use a copy only if the previous equal copy is ALREADY USED.
 *    That forces equal values to appear in one fixed order, so each unique
 *    permutation is built once.
 *
 *      sorted [1a, 1b, 2]
 *      position 0: try 1a ✓; try 1b -> 1a not used -> skip; try 2 ✓
 *
 *    Counts-map alternative: for each position choose a DISTINCT value with count > 0.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all n! permutations into a Set<List>.
 *    2. Sort + skip rule (i > 0 && a[i] == a[i-1] && !used[i-1]).
 *    3. Count map of distinct values (no sorting needed).
 *
 *  APPROACH 1 · BRUTE FORCE — permute everything + Set    Time O(n · n!)  Space O(n · n!)
 *  APPROACH 2 · SORT + SKIP DUPLICATES (best)             Time O(n · unique perms)
 *  APPROACH 3 · DISTINCT-VALUE COUNTS                     Time O(n · unique perms)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    With many duplicates, unique permutations are far fewer than n! (e.g. [1,1,1,1,2]
 *    has 5, not 120), and the skip rule never generates the rest.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate all orderings and keep a set of lists."
 *    Skip:  "Sort, then while choosing the next element, skip a value equal to its left
 *            neighbour unless that neighbour is already placed. Equal values are thus always
 *            placed left to right, so duplicates never appear."
 *    Count: "Count each value and, at each position, try each distinct value that's still
 *            available."
 *
 *  EDGE CASES   all equal -> one permutation; no duplicates (same as LC 46).
 * ============================================================================
 */

import java.util.*;

public class M01_PermutationsII {

    static List<List<Integer>> permuteUniqueBrute(int[] nums) {
        Set<List<Integer>> set = new HashSet<>();
        all(nums, new ArrayList<>(), new boolean[nums.length], set);
        return canon(new ArrayList<>(set));
    }
    private static void all(int[] a, List<Integer> p, boolean[] used, Collection<List<Integer>> out) {
        if (p.size() == a.length) { out.add(new ArrayList<>(p)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            used[i] = true; p.add(a[i]); all(a, p, used, out); p.remove(p.size() - 1); used[i] = false;
        }
    }

    static List<List<Integer>> permuteUnique(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        dfs(a, new ArrayList<>(), new boolean[a.length], res);
        return canon(res);
    }
    private static void dfs(int[] a, List<Integer> p, boolean[] used, List<List<Integer>> res) {
        if (p.size() == a.length) { res.add(new ArrayList<>(p)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;   // equal copies go in order
            used[i] = true; p.add(a[i]);
            dfs(a, p, used, res);
            p.remove(p.size() - 1); used[i] = false;
        }
    }

    static List<List<Integer>> permuteUniqueCounts(int[] nums) {
        TreeMap<Integer, Integer> cnt = new TreeMap<>();
        for (int x : nums) cnt.merge(x, 1, Integer::sum);
        List<List<Integer>> res = new ArrayList<>();
        countDfs(cnt, nums.length, new ArrayList<>(), res);
        return canon(res);
    }
    private static void countDfs(TreeMap<Integer, Integer> cnt, int n, List<Integer> p, List<List<Integer>> res) {
        if (p.size() == n) { res.add(new ArrayList<>(p)); return; }
        for (int v : cnt.keySet()) {
            if (cnt.get(v) == 0) continue;
            cnt.put(v, cnt.get(v) - 1); p.add(v);
            countDfs(cnt, n, p, res);
            p.remove(p.size() - 1); cnt.put(v, cnt.get(v) + 1);
        }
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("[1,1,2]", canon(List.of(List.of(1, 1, 2), List.of(1, 2, 1), List.of(2, 1, 1))), permuteUnique(new int[]{1, 1, 2}));
        check("[1,1,1,1,2] has 5", 5, permuteUnique(new int[]{1, 1, 1, 1, 2}).size());
        Random r = new Random(3);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), 0, 2);
            List<List<Integer>> want = permuteUniqueBrute(a);
            same("skip " + Arrays.toString(a), want, permuteUnique(a));
            same("counts", want, permuteUniqueCounts(a));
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
