/*
 * ============================================================================
 *  HARD 02 : CONTAINS DUPLICATE III                           LeetCode #220
 *  https://leetcode.com/problems/contains-duplicate-iii/
 *  Stage 3 · Pattern 28 · Bucket Sort
 *  Run:  java H02_ContainsDuplicateIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is there i != j with |i - j| <= indexDiff and |nums[i] - nums[j]| <= valueDiff?
 *      [1,2,3,1], indexDiff 3, valueDiff 0 -> true
 *      [1,5,9,1,5,9], indexDiff 2, valueDiff 3 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Sliding window of the last indexDiff values (pattern 10) + a fast "is there a
 *    value within valueDiff of x in the window?" query.
 *      - TreeSet: ceiling(x - valueDiff) <= x + valueDiff ?   O(log k)
 *      - BUCKETS of width w = valueDiff + 1: bucket(x) = floor(x / w).
 *          same bucket      -> difference <= valueDiff, guaranteed  -> true
 *          adjacent buckets -> might be close, check the one value stored there
 *          farther buckets  -> difference > valueDiff, impossible
 *        Each bucket holds at most ONE value of the window (two would already have
 *        returned true), so a HashMap bucket -> value is enough.
 *
 *      valueDiff 3 -> width 4: buckets [0..3] [4..7] [8..11]
 *      x = 5 is in bucket 1: check bucket 1, and the values in buckets 0 and 2.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: compare each element with the previous indexDiff -> O(n·k).
 *    2. TreeSet window -> O(n log k).
 *    3. Bucket window -> O(n). Careful with negatives: use Math.floorDiv, and long.
 *
 *  APPROACH 1 · BRUTE FORCE — compare within the window   Time O(n·k)       Space O(1)
 *  APPROACH 2 · TREESET SLIDING WINDOW                    Time O(n log k)   Space O(k)
 *  APPROACH 3 · BUCKETS OF WIDTH valueDiff + 1 (best)     Time O(n)         Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Buckets answer "anything within valueDiff?" by looking at 3 buckets, each with at
 *    most one value: constant work per element.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Compare each element with the previous indexDiff elements."
 *    TreeSet:"Keep the last indexDiff values in a TreeSet; the smallest value >= x − valueDiff
 *             tells me if something is close enough. O(n log k)."
 *    Bucket: "Buckets of width valueDiff+1: two values in the same bucket are close enough, so
 *             any bucket holds at most one window value. For each x I check its bucket and the
 *             two neighbours, then add x and evict the value that left the window. O(n)."
 *
 *  EDGE CASES   negatives (floorDiv); valueDiff = 0; overflow near Integer limits (long).
 * ============================================================================
 */

import java.util.*;

public class H02_ContainsDuplicateIII {

    static boolean brute(int[] a, int k, int t) {
        for (int i = 0; i < a.length; i++)
            for (int j = Math.max(0, i - k); j < i; j++) if (Math.abs((long) a[i] - a[j]) <= t) return true;
        return false;
    }

    static boolean treeSet(int[] a, int k, int t) {
        TreeSet<Long> win = new TreeSet<>();
        for (int i = 0; i < a.length; i++) {
            Long c = win.ceiling((long) a[i] - t);
            if (c != null && c <= (long) a[i] + t) return true;
            win.add((long) a[i]);
            if (i >= k) win.remove((long) a[i - k]);
        }
        return false;
    }

    static boolean containsNearbyAlmostDuplicate(int[] a, int k, int t) {
        long w = (long) t + 1;
        Map<Long, Long> bucket = new HashMap<>();
        for (int i = 0; i < a.length; i++) {
            long x = a[i], b = Math.floorDiv(x, w);
            if (bucket.containsKey(b)) return true;                                   // same bucket
            if (bucket.containsKey(b - 1) && x - bucket.get(b - 1) <= t) return true;
            if (bucket.containsKey(b + 1) && bucket.get(b + 1) - x <= t) return true;
            bucket.put(b, x);
            if (i >= k) bucket.remove(Math.floorDiv((long) a[i - k], w));            // leaves the window
        }
        return false;
    }

    public static void main(String[] args) {
        check("[1,2,3,1] k=3 t=0", true, containsNearbyAlmostDuplicate(new int[]{1, 2, 3, 1}, 3, 0));
        check("[1,5,9,1,5,9] k=2 t=3", false, containsNearbyAlmostDuplicate(new int[]{1, 5, 9, 1, 5, 9}, 2, 3));
        check("extremes", false, containsNearbyAlmostDuplicate(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}, 1, 1));
        Random r = new Random(7);
        for (int t = 0; t < 800; t++) {
            int[] a = randArray(r, 2 + r.nextInt(10), -15, 15);
            int k = 1 + r.nextInt(4), d = r.nextInt(5);
            boolean want = brute(a, k, d);
            same("treeset", want, treeSet(a, k, d));
            same("bucket " + Arrays.toString(a) + " k=" + k + " t=" + d, want, containsNearbyAlmostDuplicate(a, k, d));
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
