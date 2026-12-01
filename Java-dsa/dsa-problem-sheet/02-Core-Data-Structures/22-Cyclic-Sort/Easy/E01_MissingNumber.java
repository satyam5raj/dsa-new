/*
 * ============================================================================
 *  EASY 01 : MISSING NUMBER                                   LeetCode #268
 *  https://leetcode.com/problems/missing-number/
 *  Stage 2 · Pattern 22 · Cyclic Sort
 *  Run:  java E01_MissingNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    n distinct numbers taken from 0..n (one is missing). Return the missing one.
 *    Follow-up: O(1) extra space, O(n) time.
 *      [3,0,1] -> 2       [9,6,4,2,3,5,7,0,1] -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    Four classic ways, all worth knowing:
 *      - sort and look for the gap,
 *      - SUM: expected 0+1+...+n = n(n+1)/2, minus the actual sum,
 *      - XOR: x ^ x = 0, so XOR of all indexes 0..n and all values leaves the missing one,
 *      - CYCLIC SORT: put value v at index v (value n has no slot; leave it),
 *        then the first index i with nums[i] != i is the answer.
 *
 *      [3, 0, 1]  cyclic:  3 can't go anywhere (index 3 doesn't exist)
 *                 i=1: 0 -> index 0 -> [0, 3, 1];  i=2: 1 -> index 1 -> [0, 1, 3]
 *                 index 2 holds 3 != 2 -> missing 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. HashSet / sort -> O(n) space or O(n log n).
 *    2. Sum formula (mention overflow; use long or XOR).
 *    3. XOR -> no overflow at all.
 *    4. Cyclic sort -> shows the pattern (and generalises to many missing numbers).
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet                     Time O(n)        Space O(n)
 *  APPROACH 2 · SORT AND SCAN                             Time O(n log n)  Space O(1)*
 *  APPROACH 3 · SUM FORMULA                               Time O(n)        Space O(1)
 *  APPROACH 4 · XOR (best: no overflow, no mutation)      Time O(n)        Space O(1)
 *  APPROACH 5 · CYCLIC SORT                               Time O(n)        Space O(1)  (mutates)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Knowing the exact range means we know what the full set "should" contain, so we
 *    can compare aggregates (sum/XOR) or use indexes as storage instead of a set.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:    "Put everything in a set and check 0..n: O(n) space."
 *    Sum:    "The numbers should add to n(n+1)/2; the shortfall is the missing number."
 *    XOR:    "XOR every index 0..n with every value; pairs cancel, leaving the missing one."
 *    Cyclic: "Swap each value v < n to index v; then the first index not holding its own
 *             number is missing (n if all match)."
 *
 *  EDGE CASES   missing 0; missing n; n = 1.
 * ============================================================================
 */

import java.util.*;

public class E01_MissingNumber {

    static int missingSet(int[] a) { Set<Integer> s = new HashSet<>(); for (int x : a) s.add(x); for (int v = 0; ; v++) if (!s.contains(v)) return v; }

    static int missingSort(int[] a) {
        int[] s = a.clone();
        Arrays.sort(s);
        for (int i = 0; i < s.length; i++) if (s[i] != i) return i;
        return s.length;
    }

    static int missingSum(int[] a) {
        long n = a.length, sum = 0;
        for (int x : a) sum += x;
        return (int) (n * (n + 1) / 2 - sum);
    }

    static int missingNumber(int[] a) {
        int x = a.length;                                  // start with index n
        for (int i = 0; i < a.length; i++) x ^= i ^ a[i];
        return x;
    }

    static int missingCyclic(int[] nums) {
        int[] a = nums.clone();
        int n = a.length, i = 0;
        while (i < n) {
            int home = a[i];
            if (home < n && a[i] != a[home]) { int t = a[i]; a[i] = a[home]; a[home] = t; }
            else i++;
        }
        for (i = 0; i < n; i++) if (a[i] != i) return i;
        return n;
    }

    public static void main(String[] args) {
        check("[3,0,1]", 2, missingNumber(new int[]{3, 0, 1}));
        check("[0,1]", 2, missingNumber(new int[]{0, 1}));
        check("[9,6,4,2,3,5,7,0,1]", 8, missingNumber(new int[]{9, 6, 4, 2, 3, 5, 7, 0, 1}));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(12), miss = r.nextInt(n + 1);
            List<Integer> v = new ArrayList<>();
            for (int x = 0; x <= n; x++) if (x != miss) v.add(x);
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            int want = missingSet(a);
            same("sort", want, missingSort(a));
            same("sum", want, missingSum(a));
            same("xor", want, missingNumber(a));
            same("cyclic " + Arrays.toString(a), want, missingCyclic(a));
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
