/*
 * ============================================================================
 *  HARD 02 : MAXIMUM XOR WITH AN ELEMENT FROM ARRAY  (revisited as bit manipulation)   LeetCode #1707
 *  https://leetcode.com/problems/maximum-xor-with-an-element-from-array/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java H02_MaxXorWithLimit.java
 *  Full write-up (brute, offline trie, online trie with subtree minimums): 05-Trees-and-BST/51-Trie/Hard/H03_MaxXorWithLimit.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Query [x, m]: max x ^ nums[j] over nums[j] <= m (−1 if none). The bit-level idea: XOR is maximised by
 *    deciding bits from the TOP — at each bit, prefer the child of a binary trie whose bit is the opposite
 *    of x's bit. Offline: sort queries by m, insert nums <= m into the trie as m grows.
 *      nums [0,1,2,3,4], queries [[3,1],[1,3],[5,6]] -> [3,3,7]
 *      nums [5,2,4,6,6,3], queries [[12,4],[8,1],[6,3]] -> [15,-1,5]
 *
 *  APPROACH 1 · SCAN ALL nums PER QUERY                  Time O(n · q)
 *  APPROACH 2 · OFFLINE SORT + BINARY TRIE (greedy high bit first)   Time O((n + q) · 30)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A higher bit outweighs all lower bits together, so I pick the opposite bit greedily from bit 29 down
 *     using a binary trie. Answering queries in increasing m lets me insert only the allowed numbers."
 * ============================================================================
 */

import java.util.*;

public class H02_MaxXorWithLimit {

    static int[] brute(int[] nums, int[][] q) { int[] out = new int[q.length]; for (int i = 0; i < q.length; i++) { out[i] = -1; for (int v : nums) if (v <= q[i][1]) out[i] = Math.max(out[i], v ^ q[i][0]); } return out; }

    static int[] maximizeXor(int[] nums, int[][] queries) {
        int[] a = nums.clone(); Arrays.sort(a);
        Integer[] order = new Integer[queries.length]; for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> queries[i][1]));
        int[][] child = new int[a.length * 30 + 1][2]; int nodes = 1;
        int[] out = new int[queries.length]; int p = 0;
        for (int qi : order) {
            int x = queries[qi][0], m = queries[qi][1];
            while (p < a.length && a[p] <= m) {                              // insert a[p]
                int cur = 0;
                for (int b = 29; b >= 0; b--) { int bit = a[p] >> b & 1; if (child[cur][bit] == 0) child[cur][bit] = nodes++; cur = child[cur][bit]; }
                p++;
            }
            if (p == 0) { out[qi] = -1; continue; }
            int cur = 0, best = 0;
            for (int b = 29; b >= 0; b--) {
                int want = (x >> b & 1) ^ 1;
                if (child[cur][want] != 0) { best |= 1 << b; cur = child[cur][want]; } else cur = child[cur][want ^ 1];
            }
            out[qi] = best;
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[3, 3, 7]", Arrays.toString(maximizeXor(new int[]{0, 1, 2, 3, 4}, new int[][]{{3, 1}, {1, 3}, {5, 6}})));
        check("example 2", "[15, -1, 5]", Arrays.toString(maximizeXor(new int[]{5, 2, 4, 6, 6, 3}, new int[][]{{12, 4}, {8, 1}, {6, 3}})));
        Random r = new Random(568);
        for (int t = 0; t < 300; t++) {
            int[] nums = randArray(r, 1 + r.nextInt(10), 0, 60); int[][] q = new int[1 + r.nextInt(6)][];
            for (int i = 0; i < q.length; i++) q[i] = new int[]{r.nextInt(64), r.nextInt(64)};
            same("random", Arrays.toString(brute(nums, q)), Arrays.toString(maximizeXor(nums, q)));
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
