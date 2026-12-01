/*
 * ============================================================================
 *  MEDIUM 02 : RANDOM PICK WITH WEIGHT                        LeetCode #528
 *  https://leetcode.com/problems/random-pick-with-weight/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java M02_RandomPickWeight.java
 * ============================================================================
 *
 *  PROBLEM
 *    w[i] > 0 (n <= 10^4, w[i] <= 10^5). pickIndex() returns i with probability w[i] / Σw. Up to 10^4 calls.
 *      w [1,3]: index 0 with 1/4, index 1 with 3/4
 *
 *  HOW TO THINK ABOUT IT
 *    Lay the weights end to end on [0, total): index i owns [P[i], P[i+1]). Draw r uniform in [0, total) and
 *    binary-search the first prefix > r. Expanding every weight into copies works but costs O(Σw) memory
 *    (up to 10^9).
 *
 *  APPROACH 1 · EXPAND INTO AN ARRAY OF Σw INDICES        Time O(1) per pick, Space O(Σw)
 *  APPROACH 2 · PREFIX SUMS + BINARY SEARCH (best)       Time O(log n) per pick, Space O(n)
 *  (Alias method: O(1) per pick after O(n) setup — worth naming.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each index gets a segment of length w[i] on a line of length Σw. A uniform point on the line lands in
 *     index i's segment with probability w[i]/Σw, and binary search over prefix sums finds the segment."
 *
 *  EDGE CASES   single weight; very unequal weights.
 * ============================================================================
 */

import java.util.*;

public class M02_RandomPickWeight {

    static final class Expanded { final int[] slots; final Random rnd; Expanded(int[] w, Random r) { int t = 0; for (int x : w) t += x; slots = new int[t]; int k = 0; for (int i = 0; i < w.length; i++) for (int j = 0; j < w[i]; j++) slots[k++] = i; rnd = r; } int pickIndex() { return slots[rnd.nextInt(slots.length)]; } }

    static final class Solution {
        final long[] prefix; final Random rnd;
        Solution(int[] w, Random rnd) { prefix = new long[w.length]; long s = 0; for (int i = 0; i < w.length; i++) { s += w[i]; prefix[i] = s; } this.rnd = rnd; }
        int pickIndex() {
            long r = (long) (rnd.nextDouble() * prefix[prefix.length - 1]);        // [0, total)
            int lo = 0, hi = prefix.length - 1;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (prefix[mid] > r) hi = mid; else lo = mid + 1; }
            return lo;
        }
    }

    static boolean matches(int[] counts, int[] w, int T) { long total = 0; for (int x : w) total += x; for (int i = 0; i < w.length; i++) { double e = (double) T * w[i] / total; if (Math.abs(counts[i] - e) > 5 * Math.sqrt(e) + 1) return false; } return true; }

    public static void main(String[] args) {
        int[] w = {1, 3, 6};
        Solution s = new Solution(w, new Random(665)); Expanded x = new Expanded(w, new Random(666));
        int T = 60000; int[] cs = new int[3], cx = new int[3];
        for (int t = 0; t < T; t++) { cs[s.pickIndex()]++; cx[x.pickIndex()]++; }
        check("prefix + binary search matches weights", true, matches(cs, w, T));
        check("expanded matches weights", true, matches(cx, w, T));
        check("[1,3] never out of range", true, new Solution(new int[]{1, 3}, new Random(2)).pickIndex() <= 1);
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
