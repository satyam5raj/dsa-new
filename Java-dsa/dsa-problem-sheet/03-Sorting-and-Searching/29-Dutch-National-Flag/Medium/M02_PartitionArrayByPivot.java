/*
 * ============================================================================
 *  MEDIUM 02 : PARTITION ARRAY ACCORDING TO GIVEN PIVOT  (DNF and stability)   LC #2161
 *  https://leetcode.com/problems/partition-array-according-to-given-pivot/
 *  Stage 3 · Pattern 29 · Dutch National Flag
 *  Run:  java M02_PartitionArrayByPivot.java
 *  Full write-up: 25-Quick-Sort/Medium/M02_PartitionArrayByPivot.java
 * ============================================================================
 *
 *  THE LESSON: DNF IS NOT STABLE
 *    The in-place Dutch flag puts values into the right THREE GROUPS, but swapping
 *    with `high` reverses/reorders elements, so relative order inside "<" and ">"
 *    is lost:
 *
 *      [9, 12, 5, 10, 14, 3, 10], pivot 10
 *      DNF in place  -> e.g. [9, 5, 3, 10, 10, 14, 12]   groups right, but 14 before 12 ✗
 *      required      ->      [9, 5, 3, 10, 10, 12, 14]
 *
 *    This problem requires stability, so use an output array filled from both ends
 *    (O(n) extra space). In an interview, NOTICE the stability requirement and say why
 *    the classic one-pass flag doesn't qualify.
 *
 *  APPROACH 1 · DUTCH FLAG IN PLACE (wrong for this problem: unstable)   Time O(n)  Space O(1)
 *  APPROACH 2 · STABLE FILL FROM BOTH ENDS (correct, best)               Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "A Dutch-flag pass groups the values correctly but isn't stable, and this problem asks to
 *     keep order. So I write smaller values from the front while scanning forward, larger values
 *     from the back while scanning backward, and fill the middle with the pivot."
 * ============================================================================
 */

import java.util.*;

public class M02_PartitionArrayByPivot {

    static int[] dutchFlag(int[] nums, int pivot) {
        int[] a = nums.clone();
        int low = 0, mid = 0, high = a.length - 1;
        while (mid <= high) {
            if (a[mid] < pivot) { int t = a[low]; a[low++] = a[mid]; a[mid++] = t; }
            else if (a[mid] > pivot) { int t = a[high]; a[high--] = a[mid]; a[mid] = t; }
            else mid++;
        }
        return a;
    }

    static int[] pivotArray(int[] a, int pivot) {
        int n = a.length, L = 0, R = n - 1;
        int[] out = new int[n];
        for (int i = 0, j = n - 1; i < n; i++, j--) {
            if (a[i] < pivot) out[L++] = a[i];
            if (a[j] > pivot) out[R--] = a[j];
        }
        while (L <= R) out[L++] = pivot;
        return out;
    }

    static boolean grouped(int[] a, int p) {
        int phase = 0;
        for (int x : a) { int g = x < p ? 0 : x == p ? 1 : 2; if (g < phase) return false; phase = g; }
        return true;
    }

    public static void main(String[] args) {
        int[] ex = {9, 12, 5, 10, 14, 3, 10};
        check("stable answer", new int[]{9, 5, 3, 10, 10, 12, 14}, pivotArray(ex, 10));
        check("DNF groups correctly", true, grouped(dutchFlag(ex, 10), 10));
        check("but DNF is NOT stable here", false, Arrays.equals(dutchFlag(ex, 10), pivotArray(ex, 10)));
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 6);
            int p = a[r.nextInt(a.length)];
            same("dnf groups", true, grouped(dutchFlag(a, p), p));
            same("stable groups", true, grouped(pivotArray(a, p), p));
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
