/*
 * ============================================================================
 *  EASY 02 : LEMONADE CHANGE                                  LeetCode #860
 *  https://leetcode.com/problems/lemonade-change/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java E02_LemonadeChange.java
 * ============================================================================
 *
 *  PROBLEM
 *    Lemonade costs $5. Customers pay with 5, 10 or 20, in order. You start with no change. Can you give
 *    everyone correct change?
 *      [5,5,5,10,20] -> true      [5,5,10,10,20] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Only $5 and $10 bills matter as change. For a $20 you owe $15: either 10 + 5 or 5 + 5 + 5. Prefer
 *    10 + 5: $10 bills are only useful for $20 customers, while $5 bills are needed by everybody.
 *    Brute: try both options whenever there's a choice (DFS over states).
 *
 *  APPROACH 1 · DFS OVER CHANGE CHOICES                  Time O(2^n) worst
 *  APPROACH 2 · GREEDY: USE A $10 FIRST (best)           Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Track counts of fives and tens. A ten needs one five; a twenty takes a ten and a five if possible,
 *     otherwise three fives. Fives are the more flexible bill, so I keep them."
 *
 *  EDGE CASES   first customer pays 10 -> false.
 * ============================================================================
 */

import java.util.*;

public class E02_LemonadeChange {

    static boolean brute(int[] bills) { return dfs(bills, 0, 0, 0); }
    private static boolean dfs(int[] b, int i, int fives, int tens) {
        if (i == b.length) return true;
        if (b[i] == 5) return dfs(b, i + 1, fives + 1, tens);
        if (b[i] == 10) return fives > 0 && dfs(b, i + 1, fives - 1, tens + 1);
        boolean ok = false;
        if (tens > 0 && fives > 0) ok = dfs(b, i + 1, fives - 1, tens - 1);
        if (!ok && fives >= 3) ok = dfs(b, i + 1, fives - 3, tens);
        return ok;
    }

    static boolean lemonadeChange(int[] bills) {
        int fives = 0, tens = 0;
        for (int b : bills) {
            if (b == 5) fives++;
            else if (b == 10) { if (fives == 0) return false; fives--; tens++; }
            else if (tens > 0 && fives > 0) { tens--; fives--; }
            else if (fives >= 3) fives -= 3;
            else return false;
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, lemonadeChange(new int[]{5, 5, 5, 10, 20}));
        check("example 2", false, lemonadeChange(new int[]{5, 5, 10, 10, 20}));
        Random r = new Random(362);
        int[] bills = {5, 5, 5, 10, 20};
        for (int t = 0; t < 400; t++) {
            int[] b = new int[1 + r.nextInt(14)]; for (int i = 0; i < b.length; i++) b[i] = bills[r.nextInt(5)];
            same("random", brute(b), lemonadeChange(b));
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
