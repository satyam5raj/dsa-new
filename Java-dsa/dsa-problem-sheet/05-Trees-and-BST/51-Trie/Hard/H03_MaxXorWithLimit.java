/*
 * ============================================================================
 *  HARD 03 : MAXIMUM XOR WITH AN ELEMENT FROM ARRAY           LeetCode #1707
 *  https://leetcode.com/problems/maximum-xor-with-an-element-from-array/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java H03_MaxXorWithLimit.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums (≤ 10^5), queries (x, m) (≤ 10^5): max(x XOR nums[j]) over nums[j] <= m, or -1
 *    if no such element.
 *      nums [0,1,2,3,4], queries [[3,1],[1,3],[5,6]] -> [3,3,7]
 *
 *  HOW TO THINK ABOUT IT
 *    Without the limit it's LC 421: binary trie + greedy opposite bit.
 *    The limit m changes per query. OFFLINE trick:
 *      - sort nums ascending,
 *      - sort queries by m ascending (remember original indices),
 *      - before answering a query, insert every num <= m into the trie,
 *      - answer with the greedy walk (trie empty -> -1).
 *    Each number is inserted once, each query walks 30 levels.
 *
 *        queries by m: (3,1) -> insert 0,1 -> best 3^0 = 3
 *                      (1,3) -> insert 2,3 -> best 1^2 = 3
 *                      (5,6) -> insert 4   -> best 5^2 = 7
 *
 *    (Online alternative: store the MIN value in each trie node's subtree and only step
 *     into a child whose min <= m.)
 *
 *  APPROACH 1 · SCAN nums PER QUERY                      Time O(n · q)
 *  APPROACH 2 · OFFLINE SORT + INCREMENTAL TRIE (best)   Time O((n + q) · 30 + sorting)
 *  APPROACH 3 · ONLINE TRIE WITH SUBTREE MINIMUMS        Time O((n + q) · 30)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sorting turns the per-query filter "≤ m" into "everything inserted so far", so one
 *    trie serves all queries.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:    "For each query, XOR x with each allowed number."
 *    Offline: "Process queries in increasing m, inserting numbers into a binary trie as they become
 *              allowed; then the LC 421 greedy walk answers the query."
 *    Online:  "Each trie node keeps the smallest number below it; when walking, only enter children
 *              whose minimum is ≤ m."
 *
 *  EDGE CASES   all nums > m -> -1; x = 0.
 * ============================================================================
 */

import java.util.*;

public class H03_MaxXorWithLimit {

    static int[] brute(int[] nums, int[][] queries) {
        int[] res = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int best = -1;
            for (int v : nums) if (v <= queries[i][1]) best = Math.max(best, v ^ queries[i][0]);
            res[i] = best;
        }
        return res;
    }

    static int[] maximizeXor(int[] nums, int[][] queries) {
        int[] a = nums.clone(); Arrays.sort(a);
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> queries[i][1]));
        int[][] child = new int[a.length * 30 + 2][2];
        int size = 1, p = 0;
        int[] res = new int[queries.length];
        for (int qi : order) {
            int x = queries[qi][0], m = queries[qi][1];
            while (p < a.length && a[p] <= m) {                       // insert newly allowed numbers
                int n = 0;
                for (int b = 29; b >= 0; b--) { int bit = a[p] >> b & 1; if (child[n][bit] == 0) child[n][bit] = size++; n = child[n][bit]; }
                p++;
            }
            if (p == 0) { res[qi] = -1; continue; }
            int n = 0, xor = 0;
            for (int b = 29; b >= 0; b--) {
                int want = (x >> b & 1) ^ 1;
                if (child[n][want] != 0) { xor |= 1 << b; n = child[n][want]; } else n = child[n][want ^ 1];
            }
            res[qi] = xor;
        }
        return res;
    }

    static int[] online(int[] nums, int[][] queries) {
        int[][] child = new int[nums.length * 30 + 2][2];
        int[] min = new int[nums.length * 30 + 2];
        Arrays.fill(min, Integer.MAX_VALUE);
        int size = 1;
        for (int v : nums) {
            int n = 0; min[0] = Math.min(min[0], v);
            for (int b = 29; b >= 0; b--) { int bit = v >> b & 1; if (child[n][bit] == 0) child[n][bit] = size++; n = child[n][bit]; min[n] = Math.min(min[n], v); }
        }
        int[] res = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int x = queries[i][0], m = queries[i][1];
            if (min[0] > m) { res[i] = -1; continue; }
            int n = 0, xor = 0;
            for (int b = 29; b >= 0; b--) {
                int want = (x >> b & 1) ^ 1;
                if (child[n][want] != 0 && min[child[n][want]] <= m) { xor |= 1 << b; n = child[n][want]; }
                else n = child[n][want ^ 1];                           // the other child must contain a value <= m
            }
            res[i] = xor;
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{3, 3, 7}, maximizeXor(new int[]{0, 1, 2, 3, 4}, new int[][]{{3, 1}, {1, 3}, {5, 6}}));
        check("example 2", new int[]{15, -1, 5}, maximizeXor(new int[]{5, 2, 4, 6, 6, 3}, new int[][]{{12, 4}, {8, 1}, {6, 3}}));
        check("online example 2", new int[]{15, -1, 5}, online(new int[]{5, 2, 4, 6, 6, 3}, new int[][]{{12, 4}, {8, 1}, {6, 3}}));
        Random r = new Random(129);
        for (int t = 0; t < 300; t++) {
            int[] nums = randArray(r, 1 + r.nextInt(20), 0, r.nextBoolean() ? 40 : 1_000_000_000);
            int[][] qs = new int[10][];
            int hi = Arrays.stream(nums).max().getAsInt();
            for (int i = 0; i < qs.length; i++) qs[i] = new int[]{r.nextInt(hi + 1), r.nextInt(hi + 2)};
            int[] want = brute(nums, qs);
            same("offline", want, maximizeXor(nums, qs));
            same("online", want, online(nums, qs));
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
