/*
 * ============================================================================
 *  HARD 02 : NUMBER OF WAYS TO REORDER ARRAY TO GET SAME BST  LeetCode #1569
 *  https://leetcode.com/problems/number-of-ways-to-reorder-array-to-get-same-bst/
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java H02_ReorderSameBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums is a permutation of 1..n (n <= 1000), inserted in order into an empty BST. Count OTHER orderings
 *    that produce the same BST, mod 1e9+7.
 *      [2,1,3] -> 1 ([2,3,1])      [3,4,5,1,2] -> 5      [1,2,3] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    The root must come first. The left-subtree elements (smaller) and right-subtree elements (larger) must
 *    each keep their own valid relative order, but they can be INTERLEAVED arbitrarily:
 *        ways(seq) = C(|L| + |R|, |L|) · ways(L) · ways(R),   ways(empty or single) = 1
 *    Answer = ways(nums) − 1 (exclude the original). Binomials mod p from Pascal's triangle (n <= 1000).
 *
 *  APPROACH 1 · ALL PERMUTATIONS, COMPARE BSTs           Time O(n! · n)
 *  APPROACH 2 · RECURSIVE INTERLEAVING COUNT MOD p (best)   Time O(n^2)  Space O(n^2) for Pascal
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Only the relative order within each subtree matters, so the count multiplies: choose which positions
 *     go to the left subtree (a binomial), times the ways for each subtree recursively. All mod p, with a
 *     precomputed Pascal triangle."
 *
 *  EDGE CASES   sorted input (a path) -> 0; subtract 1 mod p (add p before %).
 * ============================================================================
 */

import java.util.*;

public class H02_ReorderSameBST {

    static final int MOD = 1_000_000_007;

    static String shape(int[] order) {
        TreeMap<Integer, int[]> kids = new TreeMap<>(); int root = order[0]; kids.put(root, new int[]{0, 0});
        for (int i = 1; i < order.length; i++) { int cur = root; while (true) { int[] k = kids.get(cur); int side = order[i] < cur ? 0 : 1; if (k[side] == 0) { k[side] = order[i]; kids.put(order[i], new int[]{0, 0}); break; } cur = k[side]; } }
        StringBuilder sb = new StringBuilder(); for (var e : kids.entrySet()) sb.append(e.getKey()).append(':').append(Arrays.toString(e.getValue())); return sb.toString();
    }
    static int brute(int[] nums) {
        String want = shape(nums); int[] p = nums.clone(); Arrays.sort(p); int cnt = 0;
        do { if (shape(p).equals(want)) cnt++; } while (nextPerm(p));
        return cnt - 1;
    }
    static boolean nextPerm(int[] a) { int i = a.length - 2; while (i >= 0 && a[i] >= a[i + 1]) i--; if (i < 0) return false; int j = a.length - 1; while (a[j] <= a[i]) j--; int t = a[i]; a[i] = a[j]; a[j] = t; for (int l = i + 1, r = a.length - 1; l < r; l++, r--) { t = a[l]; a[l] = a[r]; a[r] = t; } return true; }

    static long[][] C;
    static int numOfWays(int[] nums) {
        int n = nums.length; C = new long[n + 1][n + 1];
        for (int i = 0; i <= n; i++) { C[i][0] = 1; for (int j = 1; j <= i; j++) C[i][j] = (C[i - 1][j - 1] + C[i - 1][j]) % MOD; }
        List<Integer> l = new ArrayList<>(); for (int x : nums) l.add(x);
        return (int) ((ways(l) - 1 + MOD) % MOD);
    }
    private static long ways(List<Integer> seq) {
        if (seq.size() <= 2) return 1;
        int root = seq.get(0); List<Integer> left = new ArrayList<>(), right = new ArrayList<>();
        for (int i = 1; i < seq.size(); i++) (seq.get(i) < root ? left : right).add(seq.get(i));
        return C[left.size() + right.size()][left.size()] * ways(left) % MOD * ways(right) % MOD;
    }

    public static void main(String[] args) {
        check("example 1", 1, numOfWays(new int[]{2, 1, 3}));
        check("example 2", 5, numOfWays(new int[]{3, 4, 5, 1, 2}));
        check("example 3", 0, numOfWays(new int[]{1, 2, 3}));
        Random r = new Random(582);
        for (int t = 0; t < 150; t++) {
            int n = 1 + r.nextInt(7); List<Integer> l = new ArrayList<>(); for (int i = 1; i <= n; i++) l.add(i); Collections.shuffle(l, r);
            int[] a = l.stream().mapToInt(Integer::intValue).toArray();
            same("random", brute(a), numOfWays(a));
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
