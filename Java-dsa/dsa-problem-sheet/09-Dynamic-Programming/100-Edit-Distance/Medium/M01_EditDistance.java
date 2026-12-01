/*
 * ============================================================================
 *  MEDIUM 01 : EDIT DISTANCE  (revisited: list the operations)   LeetCode #72
 *  https://leetcode.com/problems/edit-distance/
 *  Stage 9 · Pattern 100 · Edit Distance
 *  Run:  java M01_EditDistance.java
 *  Full write-up (recursion, table, one row): 09-Dynamic-Programming/92-Space-Optimisation/Hard/H01_EditDistance.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The namesake of the pattern. Here: keep the full table and walk back from (n, m) to produce the
 *    actual sequence of operations (a common follow-up), and verify by APPLYING them to word1.
 *      "horse","ros" -> 3      "intention","execution" -> 5
 *    Walk back: match → diagonal (no op); otherwise whichever neighbour + 1 equals d[i][j]:
 *      diagonal = replace a[i−1] with b[j−1];  up = delete a[i−1];  left = insert b[j−1].
 *
 *  APPROACH 1 · RECURSION                                Time O(3^(n+m))
 *  APPROACH 2 · TABLE + BACKTRACK THE OPERATIONS         Time O(n·m)  Space O(n·m)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The table tells me the cost; to get the edits I retrace which neighbour each cell came from.
 *     Applying the edits from the END of the string backwards keeps earlier indices valid."
 * ============================================================================
 */

import java.util.*;

public class M01_EditDistance {

    static int plain(String a, String b, int i, int j) {
        if (i == 0) return j; if (j == 0) return i;
        if (a.charAt(i - 1) == b.charAt(j - 1)) return plain(a, b, i - 1, j - 1);
        return 1 + Math.min(plain(a, b, i - 1, j - 1), Math.min(plain(a, b, i - 1, j), plain(a, b, i, j - 1)));
    }

    /** Returns the edited string after applying the recovered operations, plus the op count in ops[0]. */
    static String applyOps(String a, String b, int[] opsOut) {
        int n = a.length(), m = b.length(); int[][] d = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) d[i][0] = i; for (int j = 0; j <= m; j++) d[0][j] = j;
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++)
            d[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? d[i - 1][j - 1] : 1 + Math.min(d[i - 1][j - 1], Math.min(d[i - 1][j], d[i][j - 1]));
        StringBuilder w = new StringBuilder(a); int ops = 0;
        for (int i = n, j = m; i > 0 || j > 0; ) {                 // edits happen at position i−1 of the ORIGINAL a; going right-to-left keeps it valid
            if (i > 0 && j > 0 && a.charAt(i - 1) == b.charAt(j - 1)) { i--; j--; }
            else if (i > 0 && j > 0 && d[i][j] == d[i - 1][j - 1] + 1) { w.setCharAt(i - 1, b.charAt(j - 1)); i--; j--; ops++; }   // replace
            else if (i > 0 && d[i][j] == d[i - 1][j] + 1) { w.deleteCharAt(i - 1); i--; ops++; }                                   // delete
            else { w.insert(i, b.charAt(j - 1)); j--; ops++; }                                                                        // insert
        }
        opsOut[0] = ops;
        return w.toString();
    }
    static int minDistance(String a, String b) { int[] ops = new int[1]; applyOps(a, b, ops); return ops[0]; }

    public static void main(String[] args) {
        check("example 1", 3, minDistance("horse", "ros"));
        check("example 2", 5, minDistance("intention", "execution"));
        Random r = new Random(487);
        for (int t = 0; t < 300; t++) {
            String a = randString(r, r.nextInt(7), "abc"), b = randString(r, r.nextInt(7), "abc");
            int[] ops = new int[1]; String got = applyOps(a, b, ops);
            same("count", plain(a, b, a.length(), b.length()), ops[0]);
            same("ops turn a into b", b, got);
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
