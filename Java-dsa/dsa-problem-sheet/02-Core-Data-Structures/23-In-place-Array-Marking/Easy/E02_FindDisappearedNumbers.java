/*
 * ============================================================================
 *  EASY 02 : FIND ALL NUMBERS DISAPPEARED  (sign marking)     LeetCode #448
 *  https://leetcode.com/problems/find-all-numbers-disappeared-in-an-array/
 *  Stage 2 · Pattern 23 · In-place Array Marking
 *  Run:  java E02_FindDisappearedNumbers.java
 *  Cyclic-sort version: 22-Cyclic-Sort/Easy/E02_FindDisappearedNumbers.java
 * ============================================================================
 *
 *  PROBLEM
 *    Values in 1..n; return the values that never appear. O(1) extra space.
 *      [4,3,2,7,8,2,3,1] -> [5,6]
 *
 *  HOW TO THINK ABOUT IT
 *    For each value v (read with Math.abs because earlier marks may have flipped it),
 *    make nums[v-1] negative = "v exists". Indexes still positive at the end were
 *    never marked.
 *
 *      v=4 -> idx3 neg   v=3 -> idx2   v=2 -> idx1   v=7 -> idx6   v=8 -> idx7
 *      v=2 -> idx1 already neg   v=3 -> idx2 already   v=1 -> idx0
 *      [-4 -3 -2 -7  8  2 -3 -1]     positive at 4 and 5 -> missing 5, 6
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: boolean seen[] -> O(n) space.
 *    2. Sign marking -> O(1) extra, values stay readable via abs; optionally restore.
 *
 *  APPROACH 1 · BRUTE FORCE — seen array                  Time O(n)  Space O(n)
 *  APPROACH 2 · SIGN MARKING (best)                       Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every value is positive, so the sign bit is unused storage: n free flags.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Seen:  "Boolean array of size n+1, then collect unmarked values."
 *    Signs: "For each |v|, negate nums[|v|−1] if it's positive. Afterwards any index i with a
 *            positive value means i+1 never appeared. Then I flip signs back to restore input."
 *
 *  EDGE CASES   duplicates (don't double-negate!); no missing values.
 * ============================================================================
 */

import java.util.*;

public class E02_FindDisappearedNumbers {

    static List<Integer> disappearedSeen(int[] a) {
        boolean[] seen = new boolean[a.length + 1];
        for (int x : a) seen[x] = true;
        List<Integer> out = new ArrayList<>();
        for (int v = 1; v <= a.length; v++) if (!seen[v]) out.add(v);
        return out;
    }

    static List<Integer> findDisappearedNumbers(int[] a) {
        for (int x : a) {
            int i = Math.abs(x) - 1;
            if (a[i] > 0) a[i] = -a[i];                    // mark "i+1 seen" (only once)
        }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < a.length; i++) {
            if (a[i] > 0) out.add(i + 1);
            else a[i] = -a[i];                             // restore the input
        }
        return out;
    }

    public static void main(String[] args) {
        check("[4,3,2,7,8,2,3,1]", List.of(5, 6), findDisappearedNumbers(new int[]{4, 3, 2, 7, 8, 2, 3, 1}));
        check("[1,1]", List.of(2), findDisappearedNumbers(new int[]{1, 1}));
        int[] in = {2, 2, 1};
        findDisappearedNumbers(in);
        check("input restored", new int[]{2, 2, 1}, in);
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10);
            int[] a = randArray(r, n, 1, n);
            same(Arrays.toString(a), disappearedSeen(a), findDisappearedNumbers(a.clone()));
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
