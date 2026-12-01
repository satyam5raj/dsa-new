/*
 * ============================================================================
 *  EASY 01 : SUMMARY RANGES                                   LeetCode #228
 *  https://leetcode.com/problems/summary-ranges/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java E01_SummaryRanges.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted unique integers -> the smallest list of ranges covering them exactly.
 *      [0,1,2,4,5,7] -> ["0->2","4->5","7"]
 *
 *  HOW TO THINK ABOUT IT
 *    Each number is the interval [x, x]. Merge neighbours that TOUCH (next == prev + 1).
 *    One pass: remember where the current run started; when the next number isn't +1, close
 *    the run. Careful with overflow: compare nums[i+1] - nums[i] == 1 in long (values reach
 *    ±2^31).
 *
 *  APPROACH 1 · HASH SET, EXTEND EACH RUN START          Time O(n)  Space O(n)
 *  APPROACH 2 · ONE PASS OVER THE SORTED ARRAY (best)    Time O(n)  Space O(1) extra
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:  "A number starts a run if x − 1 isn't present; walk x + 1, x + 2, … while present."
 *    Pass: "Run i from a start; extend while the next value is exactly one more; output 'a' or
 *           'a->b'."
 *
 *  EDGE CASES   empty array; MIN/MAX int values; single element.
 * ============================================================================
 */

import java.util.*;

public class E01_SummaryRanges {

    static String fmtRange(long a, long b) { return a == b ? "" + a : a + "->" + b; }

    static List<String> viaSet(int[] nums) {
        Set<Long> s = new HashSet<>(); for (int x : nums) s.add((long) x);
        List<String> res = new ArrayList<>();
        for (int x : nums) {
            if (s.contains((long) x - 1)) continue;                    // not a run start
            long y = x; while (s.contains(y + 1)) y++;
            res.add(fmtRange(x, y));
        }
        return res;
    }

    static List<String> summaryRanges(int[] nums) {
        List<String> res = new ArrayList<>();
        for (int i = 0; i < nums.length; ) {
            int start = i;
            while (i + 1 < nums.length && (long) nums[i + 1] - nums[i] == 1) i++;
            res.add(fmtRange(nums[start], nums[i]));
            i++;
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of("0->2", "4->5", "7"), summaryRanges(new int[]{0, 1, 2, 4, 5, 7}));
        check("example 2", List.of("0", "2->4", "6", "8->9"), summaryRanges(new int[]{0, 2, 3, 4, 6, 8, 9}));
        check("extremes", List.of("-2147483648", "2147483647"), summaryRanges(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}));
        Random r = new Random(170);
        for (int t = 0; t < 300; t++) {
            int[] a = r.ints(r.nextInt(20), -15, 15).distinct().sorted().toArray();
            same("random", viaSet(a), summaryRanges(a));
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
