/*
 * ============================================================================
 *  HARD 01 : FIND THE KTH LARGEST INTEGER IN THE ARRAY        LeetCode #1985
 *  https://leetcode.com/problems/find-the-kth-largest-integer-in-the-array/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java H01_KthLargestIntegerString.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums are strings of digits (no leading zeros, up to 100 digits). Return the
 *    k-th largest as a string (duplicates count separately).
 *      ["3","6","7","10"], k=4 -> "3"       ["2","21","12","1"], k=3 -> "2"
 *
 *  HOW TO THINK ABOUT IT
 *    The numbers don't fit in long, but comparing them is easy WITHOUT converting:
 *      - a longer string (no leading zeros) is a larger number,
 *      - same length -> lexicographic comparison = numeric comparison.
 *
 *      "21" vs "3":  length 2 > 1  -> "21" is bigger
 *      "12" vs "21": same length, '1' < '2' -> "12" is smaller
 *
 *    With that comparator it's LC 215 again: sort, heap, or quickselect.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: convert to BigInteger, sort -> works but slow and allocation-heavy.
 *    2. Sort with the (length, lexicographic) comparator -> O(n log n · L).
 *    3. Quickselect with the same comparator -> O(n · L) expected.
 *
 *  APPROACH 1 · BRUTE FORCE — BigInteger sort             Time O(n log n · L)  Space O(n · L)
 *  APPROACH 2 · CUSTOM COMPARATOR SORT                    Time O(n log n · L)  Space O(n)
 *  APPROACH 3 · QUICKSELECT WITH THE COMPARATOR (best)    Time O(n · L) expected  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No big-number objects, and selection instead of a full sort.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BigInteger: "Parse everything as BigInteger and sort: correct but heavy."
 *    Comparator: "Without leading zeros, longer means bigger, and equal lengths compare
 *                 lexicographically. Sort with that and take index n − k."
 *    Select:     "Same comparator inside quickselect to find position n − k in expected linear
 *                 time (each comparison costs O(L))."
 *
 *  EDGE CASES   very long numbers; duplicates; "0".
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class H01_KthLargestIntegerString {

    static final Comparator<String> NUM = (a, b) -> a.length() != b.length() ? Integer.compare(a.length(), b.length()) : a.compareTo(b);

    static String kthBig(String[] nums, int k) {
        BigInteger[] b = Arrays.stream(nums).map(BigInteger::new).sorted().toArray(BigInteger[]::new);
        return b[b.length - k].toString();
    }

    static String kthSort(String[] nums, int k) {
        String[] a = nums.clone();
        Arrays.sort(a, NUM);
        return a[a.length - k];
    }

    static final Random RND = new Random(12);
    static String kthLargestNumber(String[] nums, int k) {
        String[] a = nums.clone();
        int target = a.length - k, lo = 0, hi = a.length - 1;
        while (true) {
            String pivot = a[lo + RND.nextInt(hi - lo + 1)];
            int lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                int c = NUM.compare(a[i], pivot);
                if (c < 0) swap(a, lt++, i++);
                else if (c > 0) swap(a, i, gt--);
                else i++;
            }
            if (target < lt) hi = lt - 1; else if (target > gt) lo = gt + 1; else return pivot;
        }
    }
    static void swap(String[] a, int i, int j) { String t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        check("[3,6,7,10] k=4", "3", kthLargestNumber(new String[]{"3", "6", "7", "10"}, 4));
        check("[2,21,12,1] k=3", "2", kthLargestNumber(new String[]{"2", "21", "12", "1"}, 3));
        check("[0,0] k=2", "0", kthLargestNumber(new String[]{"0", "0"}, 2));
        Random r = new Random(13);
        for (int t = 0; t < 400; t++) {
            String[] a = new String[1 + r.nextInt(10)];
            for (int i = 0; i < a.length; i++) {
                int len = 1 + r.nextInt(25);
                a[i] = len == 1 ? String.valueOf(r.nextInt(10)) : (1 + r.nextInt(9)) + randString(r, len - 1, "0123456789");
            }
            int k = 1 + r.nextInt(a.length);
            String want = kthBig(a, k);
            same("comparator", want, kthSort(a, k));
            same("select", want, kthLargestNumber(a, k));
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
