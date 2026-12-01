/*
 * ============================================================================
 *  EASY 03 : SET MISMATCH                                     LeetCode #645
 *  https://leetcode.com/problems/set-mismatch/
 *  Stage 2 · Pattern 22 · Cyclic Sort
 *  Run:  java E03_SetMismatch.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums should be 1..n, but one number got duplicated, replacing another.
 *    Return [duplicate, missing].
 *      [1,2,2,4] -> [2,3]       [1,1] -> [1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Cyclic sort, then the one mismatched index i tells both answers:
 *    nums[i] is the duplicate, i + 1 is the missing number.
 *
 *      [1 2 2 4]   placing leaves it as is (the second 2 can't go home)
 *       index 2 holds 2 (≠ 3) -> [2, 3]
 *
 *    Math alternative: let d = dup, m = missing.
 *      sum(nums) - n(n+1)/2           = d - m
 *      sumSquares(nums) - Σ i²        = d² - m² = (d - m)(d + m)  -> d + m
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Counting array -> O(n) space.
 *    2. Cyclic sort -> O(1) extra space.
 *    3. Sum and sum of squares -> O(1) space without mutating (use long).
 *
 *  APPROACH 1 · BRUTE FORCE — count array                 Time O(n)  Space O(n)
 *  APPROACH 2 · CYCLIC SORT                               Time O(n)  Space O(1), mutates
 *  APPROACH 3 · MATH: SUM + SUM OF SQUARES (best)         Time O(n)  Space O(1), read-only
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Two unknowns need two equations; sums give them without any table.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Count:  "Count occurrences: the value seen twice and the value never seen."
 *    Cyclic: "Put each value in slot v−1; the slot left with the wrong value holds the
 *             duplicate, and its index + 1 is the missing number."
 *    Math:   "The sum difference gives dup − missing, the squares difference gives
 *             dup² − missing², dividing gives dup + missing; solve the two equations."
 *
 *  EDGE CASES   n = 2; missing is n; duplicate is 1.
 * ============================================================================
 */

import java.util.*;

public class E03_SetMismatch {

    static int[] mismatchCount(int[] a) {
        int[] c = new int[a.length + 1];
        for (int x : a) c[x]++;
        int dup = 0, miss = 0;
        for (int v = 1; v <= a.length; v++) { if (c[v] == 2) dup = v; if (c[v] == 0) miss = v; }
        return new int[]{dup, miss};
    }

    static int[] mismatchCyclic(int[] nums) {
        int[] a = nums.clone();
        int i = 0;
        while (i < a.length) {
            int home = a[i] - 1;
            if (a[i] != a[home]) { int t = a[i]; a[i] = a[home]; a[home] = t; } else i++;
        }
        for (i = 0; i < a.length; i++) if (a[i] != i + 1) return new int[]{a[i], i + 1};
        return new int[0];
    }

    static int[] findErrorNums(int[] a) {
        long n = a.length, sum = 0, sq = 0;
        for (int x : a) { sum += x; sq += (long) x * x; }
        long diff = sum - n * (n + 1) / 2;                  // dup - miss
        long sqDiff = sq - n * (n + 1) * (2 * n + 1) / 6;   // dup^2 - miss^2
        long plus = sqDiff / diff;                          // dup + miss
        return new int[]{(int) ((diff + plus) / 2), (int) ((plus - diff) / 2)};
    }

    public static void main(String[] args) {
        check("[1,2,2,4]", new int[]{2, 3}, findErrorNums(new int[]{1, 2, 2, 4}));
        check("[1,1]", new int[]{1, 2}, findErrorNums(new int[]{1, 1}));
        check("[3,2,2]", new int[]{2, 1}, findErrorNums(new int[]{3, 2, 2}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int n = 2 + r.nextInt(10), miss = 1 + r.nextInt(n), dup;
            do dup = 1 + r.nextInt(n); while (dup == miss);
            List<Integer> v = new ArrayList<>();
            for (int x = 1; x <= n; x++) v.add(x == miss ? dup : x);
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            int[] want = mismatchCount(a);
            same("cyclic", want, mismatchCyclic(a));
            same("math " + Arrays.toString(a), want, findErrorNums(a));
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
