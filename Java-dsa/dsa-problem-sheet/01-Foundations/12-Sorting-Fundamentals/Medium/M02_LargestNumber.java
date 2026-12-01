/*
 * ============================================================================
 *  MEDIUM 02 : LARGEST NUMBER                                 LeetCode #179
 *  https://leetcode.com/problems/largest-number/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java M02_LargestNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Arrange non-negative integers to form the largest number; return it as a string.
 *      [10,2] -> "210"        [3,30,34,5,9] -> "9534330"
 *
 *  HOW TO THINK ABOUT IT
 *    Sorting by numeric value fails (10 > 2 but "2" must come first). Sorting
 *    lexicographically fails too ("3" vs "30": "330" > "303", so 3 first, but
 *    "30" > "3" lexicographically). The right test for "should a go before b?":
 *
 *        compare a+b with b+a as strings
 *        "3"+"30" = "330"  vs  "30"+"3" = "303"   -> "330" bigger -> 3 first
 *
 *    This comparison is transitive (provable), so it's a valid sort order.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try all permutations, keep the largest concatenation -> O(n! · n).
 *    2. Show why numeric and lexicographic orders fail with [3, 30].
 *    3. Comparator (a, b) -> (b+a).compareTo(a+b) -> O(n log n · L).
 *    4. Edge: if the biggest is "0", the answer is "0" (not "000").
 *
 *  APPROACH 1 · BRUTE FORCE — all permutations             Time O(n! · n·L)     Space O(n)
 *  APPROACH 2 · CONCATENATION COMPARATOR SORT (best)       Time O(n log n · L)  Space O(n·L)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The pairwise rule "a+b > b+a means a goes first" decides the whole order
 *    locally, so a sort replaces trying every arrangement.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every order and keep the biggest string: factorial."
 *    Sort:  "Put a before b when a+b is larger than b+a as strings. That's a consistent
 *            ordering, so I sort with it and join. If the first string is '0', every
 *            number is zero and I return '0'. O(n log n) comparisons of length-L strings."
 *
 *  EDGE CASES   all zeros -> "0"; single number; equal prefixes like [121, 12].
 * ============================================================================
 */

import java.util.*;

public class M02_LargestNumber {

    static String largestNumberBrute(int[] nums) {
        String[] best = {null};
        permute(Arrays.stream(nums).mapToObj(String::valueOf).toArray(String[]::new), 0, best);
        return best[0].charAt(0) == '0' ? "0" : best[0];
    }
    private static void permute(String[] a, int i, String[] best) {
        if (i == a.length) {
            String s = String.join("", a);
            if (best[0] == null || s.compareTo(best[0]) > 0) best[0] = s;   // same length: lexicographic = numeric
            return;
        }
        for (int j = i; j < a.length; j++) {
            String t = a[i]; a[i] = a[j]; a[j] = t;
            permute(a, i + 1, best);
            t = a[i]; a[i] = a[j]; a[j] = t;
        }
    }

    static String largestNumber(int[] nums) {
        String[] s = Arrays.stream(nums).mapToObj(String::valueOf).toArray(String[]::new);
        Arrays.sort(s, (a, b) -> (b + a).compareTo(a + b));   // a first if a+b > b+a
        if (s[0].equals("0")) return "0";
        return String.join("", s);
    }

    public static void main(String[] args) {
        check("[10,2]", "210", largestNumber(new int[]{10, 2}));
        check("[3,30,34,5,9]", "9534330", largestNumber(new int[]{3, 30, 34, 5, 9}));
        check("[0,0]", "0", largestNumber(new int[]{0, 0}));
        check("[121,12]", "12121", largestNumber(new int[]{121, 12}));
        Random r = new Random(5);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), 0, 130);
            if (t % 10 == 0) a = new int[]{0, 0, r.nextInt(2)};
            same(Arrays.toString(a), largestNumberBrute(a), largestNumber(a));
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
