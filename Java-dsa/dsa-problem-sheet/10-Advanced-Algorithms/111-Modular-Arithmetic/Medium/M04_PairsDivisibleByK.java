/*
 * ============================================================================
 *  MEDIUM 04 : CHECK IF ARRAY PAIRS ARE DIVISIBLE BY K        LeetCode #1497
 *  https://leetcode.com/problems/check-if-array-pairs-are-divisible-by-k/
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java M04_PairsDivisibleByK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Even-length array (values may be negative). Can it be split into n/2 pairs whose sums are each
 *    divisible by k?
 *      [1,2,3,4,5,10,6,7,8,9], k 5 -> true      [1,2,3,4,5,6], k 7 -> true      [1,2,3,4,5,6], k 10 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Only remainders matter: r(x) = ((x mod k) + k) mod k (Java's % can be negative!). A pair works iff
 *    r(x) + r(y) ≡ 0: remainder r pairs with k − r; remainder 0 pairs with 0 (and r = k/2 with itself).
 *    So: count[0] even, and count[r] == count[k − r] for every r (for r = k/2 that means even).
 *
 *  APPROACH 1 · TRY ALL PAIRINGS (backtracking)          Time O((n−1)!!)
 *  APPROACH 2 · REMAINDER COUNTS (best)                  Time O(n + k)  Space O(k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Two numbers sum to a multiple of k exactly when their remainders add to 0 or k. So remainder r must
 *     be matched one-for-one with remainder k − r, and the self-complementary remainders 0 and k/2 must
 *     come in even numbers."
 *
 *  EDGE CASES   negative values (normalise the remainder); k = 1 -> always true.
 * ============================================================================
 */

import java.util.*;

public class M04_PairsDivisibleByK {

    static boolean backtrack(List<Integer> a, int k) {
        if (a.isEmpty()) return true;
        int x = a.get(0);
        for (int i = 1; i < a.size(); i++) if (Math.floorMod(x + a.get(i), k) == 0) { List<Integer> rest = new ArrayList<>(a); rest.remove(i); rest.remove(0); if (backtrack(rest, k)) return true; }
        return false;
    }

    static boolean canArrange(int[] arr, int k) {
        int[] cnt = new int[k];
        for (int x : arr) cnt[((x % k) + k) % k]++;
        if (cnt[0] % 2 != 0) return false;
        for (int r = 1; r < k; r++) if (cnt[r] != cnt[k - r]) return false;     // r = k/2 is compared with itself here, so it is checked for evenness separately below
        if (k % 2 == 0 && cnt[k / 2] % 2 != 0) return false;
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, canArrange(new int[]{1, 2, 3, 4, 5, 10, 6, 7, 8, 9}, 5));
        check("example 2", true, canArrange(new int[]{1, 2, 3, 4, 5, 6}, 7));
        check("example 3", false, canArrange(new int[]{1, 2, 3, 4, 5, 6}, 10));
        Random r = new Random(580);
        for (int t = 0; t < 400; t++) {
            int n = 2 * (1 + r.nextInt(4)); int[] a = randArray(r, n, -20, 20); int k = 1 + r.nextInt(8);
            List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x);
            same("random", backtrack(l, k), canArrange(a, k));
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
