/*
 * ============================================================================
 *  MIXED 03 : QUERY KTH SMALLEST TRIMMED NUMBER               LeetCode #2343
 *  https://leetcode.com/problems/query-kth-smallest-trimmed-number/
 *  Stage 3 · Mixed Test   ->  PATTERN: Radix sort (LSD)
 *  Run:  java X03_QueryKthSmallestTrimmed.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums: strings of digits, all the same length L. Query [k, trim]: keep only the
 *    last `trim` digits of every number; return the INDEX of the k-th smallest
 *    trimmed number (ties: smaller index is smaller).
 *      nums ["102","473","251","814"], queries [[1,1],[2,3],[4,2],[1,2]] -> [2,2,1,0]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Sort by the last t digits" is exactly what the first t passes of an LSD radix
 *    sort produce. LSD radix sort is STABLE, so ties keep index order automatically.
 *
 *  HOW TO THINK ABOUT IT
 *    order_0 = [0, 1, ..., n-1]
 *    order_t = stable counting sort of order_{t-1} by the digit at position L - t
 *    Then query (k, trim) = order_trim[k - 1]. All L orders take O(n · L) to build.
 *
 *      trim 1 (last digit): 102→2, 473→3, 251→1, 814→4  -> order [2,0,1,3]
 *      trim 2 (last 2):     02, 73, 51, 14              -> order [0,3,2,1]
 *
 *  APPROACH 1 · BRUTE FORCE — sort per query                Time O(q · n log n · L)
 *  APPROACH 2 · LSD RADIX, ALL TRIMS PRECOMPUTED (best)     Time O(n · L + q)   Space O(n · L)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each query, trim, sort indexes by (trimmed string, index), take k−1."
 *    Radix: "LSD radix sort processes digits from the right with a stable counting sort; after t
 *            passes the order is exactly 'sorted by the last t digits, ties by index'. I store
 *            the order after every pass and answer each query by lookup."
 *
 *  EDGE CASES   trim = L (full number); leading zeros inside the strings; equal trimmed values.
 * ============================================================================
 */

import java.util.*;

public class X03_QueryKthSmallestTrimmed {

    static int[] smallestTrimmedBrute(String[] nums, int[][] queries) {
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int k = queries[q][0], trim = queries[q][1], L = nums[0].length();
            Integer[] idx = new Integer[nums.length];
            for (int i = 0; i < nums.length; i++) idx[i] = i;
            Arrays.sort(idx, (a, b) -> { int c = nums[a].substring(L - trim).compareTo(nums[b].substring(L - trim)); return c != 0 ? c : a - b; });
            out[q] = idx[k - 1];
        }
        return out;
    }

    static int[] smallestTrimmedNumbers(String[] nums, int[][] queries) {
        int n = nums.length, L = nums[0].length();
        int[][] order = new int[L + 1][];
        order[0] = new int[n];
        for (int i = 0; i < n; i++) order[0][i] = i;
        for (int t = 1; t <= L; t++) {                              // stable counting sort on digit L - t
            int[] cnt = new int[11];
            int pos = L - t;
            for (String s : nums) cnt[s.charAt(pos) - '0' + 1]++;
            for (int d = 1; d <= 10; d++) cnt[d] += cnt[d - 1];
            order[t] = new int[n];
            for (int i : order[t - 1]) order[t][cnt[nums[i].charAt(pos) - '0']++] = i;
        }
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) out[q] = order[queries[q][1]][queries[q][0] - 1];
        return out;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 2, 1, 0}, smallestTrimmedNumbers(new String[]{"102", "473", "251", "814"}, new int[][]{{1, 1}, {2, 3}, {4, 2}, {1, 2}}));
        check("example 2", new int[]{3, 0}, smallestTrimmedNumbers(new String[]{"24", "37", "96", "04"}, new int[][]{{2, 1}, {2, 2}}));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6), L = 1 + r.nextInt(4);
            String[] nums = new String[n];
            for (int i = 0; i < n; i++) nums[i] = randString(r, L, "0129");
            int[][] q = new int[1 + r.nextInt(5)][];
            for (int i = 0; i < q.length; i++) q[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(L)};
            same("random #" + t, smallestTrimmedBrute(nums, q), smallestTrimmedNumbers(nums, q));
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
