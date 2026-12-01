/*
 * ============================================================================
 *  MEDIUM 03 : ITERATOR FOR COMBINATION                       LeetCode #1286
 *  https://leetcode.com/problems/iterator-for-combination/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java M03_CombinationIterator.java
 * ============================================================================
 *
 *  PROBLEM
 *    CombinationIterator(characters, combinationLength): characters are sorted and
 *    distinct. next() returns the next combination in lexicographic order; hasNext().
 *      ("abc", 2): next "ab", hasNext true, next "ac", next "bc", hasNext false
 *
 *  HOW TO THINK ABOUT IT
 *    A combination = an increasing list of k indexes. The NEXT one in lexicographic
 *    order: find the rightmost index that can still move right (idx[i] < n - k + i),
 *    increment it, and reset everything after it to consecutive values.
 *
 *      n=5, k=3, indexes [0,3,4] ("ade")
 *      idx[2]=4 is at its max (4), idx[1]=3 at its max (3), idx[0]=0 can move -> 1
 *      reset: [1,2,3] ("bcd")
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate ALL combinations up front (backtracking) into a list -> O(C(n,k)·k)
 *       memory even if the caller only asks for a few.
 *    2. Lazy: keep the current index array and compute the next combination on demand
 *       -> O(k) per call, O(k) memory.
 *
 *  APPROACH 1 · BRUTE FORCE — precompute all combinations   Time O(C(n,k)·k) upfront  Space O(C(n,k)·k)
 *  APPROACH 2 · LAZY NEXT-COMBINATION INDEXES (best)        Time O(k) per next        Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    C(15, 7) = 6435 strings stored vs 7 integers; the caller pays only for what it uses.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate every combination in order once and hand them out from a queue."
 *    Lazy:  "Store the current combination as k increasing indexes. To advance, find the last
 *            index that isn't at its maximum n − k + i, increment it and set the following ones
 *            to consecutive values. hasNext is false once the first index can't move."
 *
 *  EDGE CASES   k == n (one combination); k == 1.
 * ============================================================================
 */

import java.util.*;

public class M03_CombinationIterator {

    static class CombinationIteratorBrute {
        final Deque<String> all = new ArrayDeque<>();
        CombinationIteratorBrute(String chars, int k) { gen(chars, k, 0, new StringBuilder()); }
        private void gen(String s, int k, int start, StringBuilder sb) {
            if (sb.length() == k) { all.add(sb.toString()); return; }
            for (int i = start; i < s.length(); i++) { sb.append(s.charAt(i)); gen(s, k, i + 1, sb); sb.deleteCharAt(sb.length() - 1); }
        }
        String next() { return all.poll(); }
        boolean hasNext() { return !all.isEmpty(); }
    }

    static class CombinationIterator {
        final String s; final int n, k; int[] idx; boolean has = true;
        CombinationIterator(String characters, int combinationLength) {
            s = characters; n = s.length(); k = combinationLength;
            idx = new int[k];
            for (int i = 0; i < k; i++) idx[i] = i;           // first combination
        }
        String next() {
            StringBuilder sb = new StringBuilder();
            for (int i : idx) sb.append(s.charAt(i));
            int i = k - 1;
            while (i >= 0 && idx[i] == n - k + i) i--;        // rightmost index that can move
            if (i < 0) has = false;
            else { idx[i]++; for (int j = i + 1; j < k; j++) idx[j] = idx[j - 1] + 1; }
            return sb.toString();
        }
        boolean hasNext() { return has; }
    }

    public static void main(String[] args) {
        CombinationIterator it = new CombinationIterator("abc", 2);
        List<Object> got = new ArrayList<>(List.of(it.next(), it.hasNext(), it.next(), it.hasNext(), it.next(), it.hasNext()));
        check("LeetCode example", List.of("ab", true, "ac", true, "bc", false), got);
        for (int n = 1; n <= 8; n++)
            for (int k = 1; k <= n; k++) {
                String s = "abcdefgh".substring(0, n);
                CombinationIteratorBrute b = new CombinationIteratorBrute(s, k);
                CombinationIterator f = new CombinationIterator(s, k);
                while (b.hasNext()) { same("hasNext", true, f.hasNext()); same("next " + s + " " + k, b.next(), f.next()); }
                same("exhausted", false, f.hasNext());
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
