/*
 * ============================================================================
 *  MEDIUM 02 : NEXT PERMUTATION                               LeetCode #31
 *  https://leetcode.com/problems/next-permutation/
 *  Stage 4 · Pattern 35 · Permutations
 *  Run:  java M02_NextPermutation.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rearrange nums into the lexicographically NEXT greater permutation, in place;
 *    if it's the largest, wrap to the smallest (sorted ascending). O(1) extra space.
 *      [1,2,3] -> [1,3,2]     [3,2,1] -> [1,2,3]     [1,1,5] -> [1,5,1]
 *
 *  HOW TO THINK ABOUT IT
 *    The longest decreasing SUFFIX is already at its maximum; it can't be bumped.
 *    So change the element just before it (the pivot):
 *      1. from the right, find the first i with a[i] < a[i+1]   (pivot)
 *      2. from the right, find the first j with a[j] > a[i]      (smallest bigger element)
 *      3. swap a[i] and a[j]
 *      4. reverse the suffix after i (it was decreasing; make it the smallest, increasing)
 *
 *      [1, 5, 8, 4, 7, 6, 5, 3, 1]
 *                ^ pivot 4 (suffix 7 6 5 3 1 is decreasing)
 *                         ^ 5 is the rightmost value > 4
 *      swap:     [1 5 8 5 7 6 4 3 1]   reverse suffix: [1 5 8 5 1 3 4 6 7]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate all permutations, sort them, find the current one, take the
 *       next (or the first) -> O(n · n!).
 *    2. The four-step pivot algorithm -> O(n), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — enumerate + sort             Time O(n · n! · log n!)
 *  APPROACH 2 · PIVOT, SWAP, REVERSE (best)                Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The next permutation differs only in the shortest possible suffix; the algorithm
 *    finds that suffix directly.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "List all permutations in order and step to the next one."
 *    Pivot: "Scan from the right for the first drop a[i] < a[i+1]. If none, reverse everything.
 *            Otherwise swap a[i] with the rightmost element bigger than it, then reverse the
 *            suffix after i so it's as small as possible. O(n), in place."
 *
 *  EDGE CASES   already the largest (wrap around); duplicates; n = 1.
 * ============================================================================
 */

import java.util.*;

public class M02_NextPermutation {

    static int[] nextBrute(int[] nums) {
        Set<List<Integer>> set = new TreeSet<>(M02_NextPermutation::cmp);   // all distinct permutations, sorted
        perms(nums.clone(), 0, set);
        List<List<Integer>> all = new ArrayList<>(set);
        List<Integer> cur = new ArrayList<>();
        for (int x : nums) cur.add(x);
        int idx = 0;
        while (cmp(all.get(idx), cur) != 0) idx++;
        List<Integer> next = all.get((idx + 1) % all.size());
        return next.stream().mapToInt(Integer::intValue).toArray();
    }
    static int cmp(List<Integer> a, List<Integer> b) { for (int i = 0; i < a.size(); i++) if (!a.get(i).equals(b.get(i))) return a.get(i) - b.get(i); return 0; }
    private static void perms(int[] a, int i, Set<List<Integer>> out) {
        if (i == a.length) { List<Integer> p = new ArrayList<>(); for (int x : a) p.add(x); out.add(p); return; }
        for (int j = i; j < a.length; j++) { swap(a, i, j); perms(a, i + 1, out); swap(a, i, j); }
    }

    static void nextPermutation(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;            // 1. pivot
        if (i >= 0) {
            int j = a.length - 1;
            while (a[j] <= a[i]) j--;                       // 2. rightmost bigger element
            swap(a, i, j);                                  // 3. swap
        }
        for (int L = i + 1, R = a.length - 1; L < R; L++, R--) swap(a, L, R);   // 4. reverse suffix
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        int[] a = {1, 2, 3}; nextPermutation(a); check("[1,2,3]", new int[]{1, 3, 2}, a);
        int[] b = {3, 2, 1}; nextPermutation(b); check("[3,2,1] wraps", new int[]{1, 2, 3}, b);
        int[] c = {1, 1, 5}; nextPermutation(c); check("[1,1,5]", new int[]{1, 5, 1}, c);
        int[] d = {1, 5, 8, 4, 7, 6, 5, 3, 1}; nextPermutation(d); check("long example", new int[]{1, 5, 8, 5, 1, 3, 4, 6, 7}, d);
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            int[] x = randArray(r, 1 + r.nextInt(6), 0, 3), y = x.clone();
            nextPermutation(y);
            same(Arrays.toString(x), nextBrute(x), y);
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
