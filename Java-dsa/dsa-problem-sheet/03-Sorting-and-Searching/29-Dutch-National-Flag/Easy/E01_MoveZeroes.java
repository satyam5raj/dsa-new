/*
 * ============================================================================
 *  EASY 01 : MOVE ZEROES  (2-way flag)                        LeetCode #283
 *  https://leetcode.com/problems/move-zeroes/
 *  Stage 3 · Pattern 29 · Dutch National Flag
 *  Run:  java E01_MoveZeroes.java
 *  Full write-up: 25-Quick-Sort/Easy/E01_MoveZeroes.java
 * ============================================================================
 *
 *  THE FLAG VIEW
 *    Two "colours": non-zero and zero. One boundary pointer `low` = end of the
 *    non-zero region; `mid` scans:
 *        [ non-zero | zero | ? ? ? ]
 *                   low    mid
 *    Non-zero at mid -> swap(low, mid), low++. Order of non-zeros is preserved
 *    because low never passes mid (that's why this 2-colour version is stable; the
 *    3-colour version is not).
 *
 *  APPROACH 1 · BRUTE FORCE — new array                   Time O(n)  Space O(n)
 *  APPROACH 2 · 2-WAY FLAG PARTITION (best)               Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "It's a two-region flag: everything before low is non-zero. Each non-zero I scan is
 *     swapped to low, which advances; zeros accumulate between low and the scanner."
 * ============================================================================
 */

import java.util.*;

public class E01_MoveZeroes {

    static int[] moveZeroesCopy(int[] a) {
        int[] out = new int[a.length];
        int w = 0;
        for (int x : a) if (x != 0) out[w++] = x;
        return out;
    }

    static void moveZeroes(int[] a) {
        for (int mid = 0, low = 0; mid < a.length; mid++)
            if (a[mid] != 0) { int t = a[low]; a[low++] = a[mid]; a[mid] = t; }
    }

    public static void main(String[] args) {
        int[] a = {0, 1, 0, 3, 12};
        moveZeroes(a);
        check("[0,1,0,3,12]", new int[]{1, 3, 12, 0, 0}, a);
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int[] x = randArray(r, 1 + r.nextInt(10), 0, 3), y = x.clone();
            moveZeroes(y);
            same(Arrays.toString(x), moveZeroesCopy(x), y);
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
