/*
 * ============================================================================
 *  HARD 01 : FIRST MISSING POSITIVE  (sign marking)           LeetCode #41
 *  https://leetcode.com/problems/first-missing-positive/
 *  Stage 2 · Pattern 23 · In-place Array Marking
 *  Run:  java H01_FirstMissingPositive.java
 *  Other versions: 01-Foundations/.../H02_FirstMissingPositive.java (cyclic sort, full write-up)
 *                  22-Cyclic-Sort/Hard/H01_FirstMissingPositive.java
 * ============================================================================
 *
 *  PROBLEM
 *    Smallest positive integer missing from nums. O(n) time, O(1) extra space.
 *      [3,4,-1,1] -> 2      [7,8,9,11,12] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Sign marking needs all values positive, but the input has junk (<= 0, > n).
 *    Three passes:
 *      1. replace every junk value with n + 1 (a harmless positive number),
 *      2. for each |v| in 1..n, make nums[v-1] negative ("v is present"),
 *      3. the first index still positive is the answer (i + 1); if none, n + 1.
 *
 *      [3, 4, -1, 1]   n = 4
 *      1. junk -> [3, 4, 5, 1]
 *      2. mark 3 -> idx2, 4 -> idx3, 5 skip, 1 -> idx0   -> [-3, 4, -5, -1]
 *      3. idx1 is positive -> answer 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. HashSet -> O(n) space.
 *    2. Pigeonhole: the answer is in 1..n+1, so only 1..n need flags.
 *    3. Clean junk, then sign marking -> O(n), O(1). (Cyclic sort is the other O(1) way.)
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet                     Time O(n)  Space O(n)
 *  APPROACH 2 · CLEAN + SIGN MARKING (best)               Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    After cleaning, every cell is positive, so every sign bit is a free flag for
 *    "index + 1 is present".
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "Store everything and count up from 1: O(n) memory."
 *    Signs: "The answer is at most n+1, so values outside 1..n are irrelevant: I overwrite
 *            them with n+1. Then each value v in range marks nums[v−1] negative. The first
 *            positive index i means i+1 is missing. Three O(n) passes, O(1) extra."
 *
 *  EDGE CASES   all junk -> 1; 1..n present -> n+1; duplicates (abs + check before negating).
 * ============================================================================
 */

import java.util.*;

public class H01_FirstMissingPositive {

    static int firstMissingSet(int[] a) { Set<Integer> s = new HashSet<>(); for (int x : a) s.add(x); int k = 1; while (s.contains(k)) k++; return k; }

    static int firstMissingPositive(int[] a) {
        int n = a.length;
        for (int i = 0; i < n; i++) if (a[i] <= 0 || a[i] > n) a[i] = n + 1;   // 1. clean junk
        for (int i = 0; i < n; i++) {                                          // 2. mark
            int v = Math.abs(a[i]);
            if (v <= n && a[v - 1] > 0) a[v - 1] = -a[v - 1];
        }
        for (int i = 0; i < n; i++) if (a[i] > 0) return i + 1;                // 3. first unmarked
        return n + 1;
    }

    public static void main(String[] args) {
        check("[1,2,0]", 3, firstMissingPositive(new int[]{1, 2, 0}));
        check("[3,4,-1,1]", 2, firstMissingPositive(new int[]{3, 4, -1, 1}));
        check("[7,8,9,11,12]", 1, firstMissingPositive(new int[]{7, 8, 9, 11, 12}));
        check("[1,1]", 2, firstMissingPositive(new int[]{1, 1}));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -3, 10);
            same(Arrays.toString(a), firstMissingSet(a), firstMissingPositive(a.clone()));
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
