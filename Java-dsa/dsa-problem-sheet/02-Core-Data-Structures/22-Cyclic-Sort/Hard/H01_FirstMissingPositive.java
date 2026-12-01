/*
 * ============================================================================
 *  HARD 01 : FIRST MISSING POSITIVE  (revisited as cyclic sort)   LeetCode #41
 *  https://leetcode.com/problems/first-missing-positive/
 *  Stage 2 · Pattern 22 · Cyclic Sort
 *  Run:  java H01_FirstMissingPositive.java
 *  Full write-up: 01-Foundations/01-Time-and-Space-Complexity/Hard/H02_FirstMissingPositive.java
 * ============================================================================
 *
 *  WHY IT'S A CYCLIC SORT PROBLEM
 *    The answer is in 1..n+1 (pigeonhole), so only values 1..n matter and each has a
 *    home index v - 1. Values <= 0 or > n are junk: leave them wherever they land.
 *    Duplicates: don't swap if the home already holds the value (infinite loop!).
 *
 *      [3, 4, -1, 1]  -> place -> [1, -1, 3, 4]  -> first index with a[i] != i+1 is 1 -> 2
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet                     Time O(n)  Space O(n)
 *  APPROACH 2 · CYCLIC SORT (best)                        Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "It's cyclic sort with junk values: I swap each value in 1..n to index v−1 (unless it's
 *     already there), skip everything else, then the first index whose value isn't i+1 gives
 *     the answer, or n+1 if all match. Each swap places a value for good: O(n), O(1)."
 *
 *  EDGE CASES   all junk -> 1; perfect 1..n -> n+1; duplicates.
 * ============================================================================
 */

import java.util.*;

public class H01_FirstMissingPositive {

    static int firstMissingSet(int[] a) { Set<Integer> s = new HashSet<>(); for (int x : a) s.add(x); int k = 1; while (s.contains(k)) k++; return k; }

    static int firstMissingPositive(int[] nums) {
        int[] a = nums.clone();
        int n = a.length, i = 0;
        while (i < n) {
            int v = a[i];
            if (v >= 1 && v <= n && a[v - 1] != v) { a[i] = a[v - 1]; a[v - 1] = v; }   // send v home
            else i++;                                                                   // junk, home, or duplicate
        }
        for (i = 0; i < n; i++) if (a[i] != i + 1) return i + 1;
        return n + 1;
    }

    public static void main(String[] args) {
        check("[1,2,0]", 3, firstMissingPositive(new int[]{1, 2, 0}));
        check("[3,4,-1,1]", 2, firstMissingPositive(new int[]{3, 4, -1, 1}));
        check("[7,8,9,11,12]", 1, firstMissingPositive(new int[]{7, 8, 9, 11, 12}));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -3, 10);
            same(Arrays.toString(a), firstMissingSet(a), firstMissingPositive(a));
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
