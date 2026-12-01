/*
 * ============================================================================
 *  EASY 02 : SORT THE PEOPLE                                  LeetCode #2418
 *  https://leetcode.com/problems/sort-the-people/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java E02_SortThePeople.java
 * ============================================================================
 *
 *  PROBLEM
 *    names[i] has height heights[i] (all heights distinct). Return names sorted
 *    by height, tallest first.
 *      ["Mary","John","Emma"], [180,165,170] -> ["Mary","Emma","John"]
 *
 *  HOW TO THINK ABOUT IT
 *    Two parallel arrays must move together. Don't sort heights alone (you'd lose
 *    who is who). Sort INDICES by height, then read names in that order:
 *
 *      idx      0     1     2
 *      height  180   165   170
 *      sorted idx by height desc: 0 (180), 2 (170), 1 (165)  -> Mary, Emma, John
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: selection sort, swapping in both arrays -> O(n^2).
 *    2. Sort Integer[] indices with a comparator -> O(n log n).
 *    3. Heights are distinct and <= 10^5: TreeMap height -> name, or a counting
 *       array indexed by height -> O(n + maxHeight).
 *
 *  APPROACH 1 · BRUTE FORCE — selection sort both arrays  Time O(n^2)          Space O(1)
 *  APPROACH 2 · SORT INDICES BY HEIGHT                    Time O(n log n)      Space O(n)
 *  APPROACH 3 · COUNTING BY HEIGHT (best for small range) Time O(n + H)        Space O(H)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    O(n log n) comparison sort beats O(n^2); a bounded key range lets us skip
 *    comparisons altogether.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Selection sort on heights, swapping names alongside: O(n^2)."
 *    Indices:"Sort an index array by heights descending, then map indices to names:
 *             O(n log n), keeps the arrays in sync."
 *    Count:  "Heights are distinct and bounded, so I store name by height in an array and
 *             read it from tallest to shortest: O(n + maxHeight)."
 *
 *  EDGE CASES   one person; heights not in input order.
 * ============================================================================
 */

import java.util.*;

public class E02_SortThePeople {

    static String[] sortPeopleBrute(String[] names, int[] heights) {
        String[] n = names.clone();
        int[] h = heights.clone();
        for (int i = 0; i < h.length; i++) {
            int mx = i;
            for (int j = i + 1; j < h.length; j++) if (h[j] > h[mx]) mx = j;
            int th = h[i]; h[i] = h[mx]; h[mx] = th;
            String tn = n[i]; n[i] = n[mx]; n[mx] = tn;
        }
        return n;
    }

    static String[] sortPeople(String[] names, int[] heights) {
        Integer[] idx = new Integer[names.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Integer.compare(heights[b], heights[a]));   // tallest first
        String[] out = new String[names.length];
        for (int i = 0; i < idx.length; i++) out[i] = names[idx[i]];
        return out;
    }

    static String[] sortPeopleCounting(String[] names, int[] heights) {
        int max = Arrays.stream(heights).max().getAsInt();
        String[] byHeight = new String[max + 1];
        for (int i = 0; i < names.length; i++) byHeight[heights[i]] = names[i];
        String[] out = new String[names.length];
        int w = 0;
        for (int h = max; h >= 0; h--) if (byHeight[h] != null) out[w++] = byHeight[h];
        return out;
    }

    public static void main(String[] args) {
        check("example 1", new String[]{"Mary", "Emma", "John"}, sortPeople(new String[]{"Mary", "John", "Emma"}, new int[]{180, 165, 170}));
        check("example 2", new String[]{"Bob", "Alice", "Bob"}, sortPeople(new String[]{"Alice", "Bob", "Bob"}, new int[]{155, 185, 150}));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8);
            List<Integer> hs = new ArrayList<>();
            for (int h = 1; h <= 30; h++) hs.add(h);
            Collections.shuffle(hs, r);
            int[] heights = new int[n];
            String[] names = new String[n];
            for (int i = 0; i < n; i++) { heights[i] = hs.get(i); names[i] = randString(r, 3, "abc"); }
            String[] want = sortPeopleBrute(names, heights);
            same("indices", want, sortPeople(names, heights));
            same("counting", want, sortPeopleCounting(names, heights));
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
