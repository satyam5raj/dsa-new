/*
 * ============================================================================
 *  EASY 02 : SORT ARRAY BY PARITY  (2-way flag)               LeetCode #905
 *  https://leetcode.com/problems/sort-array-by-parity/
 *  Stage 3 · Pattern 29 · Dutch National Flag
 *  Run:  java E02_SortArrayByParity.java
 *  Full write-up: 25-Quick-Sort/Easy/E02_SortArrayByParity.java
 * ============================================================================
 *
 *  THE FLAG VIEW
 *    Two colours: even | odd. Using the DNF pointer names with no middle colour:
 *        [ even | ? ? ? | odd ]
 *               mid      high
 *    even at mid -> mid++;  odd at mid -> swap(mid, high), high-- (recheck mid).
 *
 *  APPROACH 1 · BRUTE FORCE — two lists                   Time O(n)  Space O(n)
 *  APPROACH 2 · 2-WAY FLAG (best)                         Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Evens grow from the left, odds from the right. Scanning with mid, an odd value is swapped
 *     to the end of the unknown region; I don't advance mid because the swapped-in value hasn't
 *     been checked yet."
 * ============================================================================
 */

import java.util.*;

public class E02_SortArrayByParity {

    static boolean valid(int[] orig, int[] out) {
        int[] a = orig.clone(), b = out.clone();
        Arrays.sort(a); Arrays.sort(b);
        if (!Arrays.equals(a, b)) return false;
        boolean odd = false;
        for (int x : out) { if (x % 2 != 0) odd = true; else if (odd) return false; }
        return true;
    }

    static int[] sortArrayByParity(int[] nums) {
        int[] a = nums.clone();
        int mid = 0, high = a.length - 1;
        while (mid <= high) {
            if (a[mid] % 2 == 0) mid++;
            else { int t = a[mid]; a[mid] = a[high]; a[high--] = t; }   // recheck a[mid]
        }
        return a;
    }

    public static void main(String[] args) {
        check("[3,1,2,4] valid", true, valid(new int[]{3, 1, 2, 4}, sortArrayByParity(new int[]{3, 1, 2, 4})));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 9);
            same(Arrays.toString(a), true, valid(a, sortArrayByParity(a)));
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
