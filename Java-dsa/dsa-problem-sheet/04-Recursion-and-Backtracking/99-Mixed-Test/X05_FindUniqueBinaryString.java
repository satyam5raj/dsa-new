/*
 * ============================================================================
 *  MIXED 05 : FIND UNIQUE BINARY STRING                       LeetCode #1980
 *  https://leetcode.com/problems/find-unique-binary-string/
 *  Stage 4 · Mixed Test   ->  PATTERN: Backtracking (or Cantor's diagonal trick)
 *  Run:  java X05_FindUniqueBinaryString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Given n distinct binary strings of length n, return ANY binary string of length n
 *    not in the list.   ["01","10"] -> "11" (or "00")    ["111","011","001"] -> "000" etc.
 *
 *  SIGNAL YOU SHOULD SPOT
 *    2^n possible strings but only n are taken -> a free one always exists, and
 *    building strings bit by bit is backtracking. The special shape "n strings of
 *    length n" is the hint for the diagonal trick.
 *
 *  HOW TO THINK ABOUT IT
 *    Backtracking: build bits; at full length, return if not in the set. Among the first
 *    n + 1 leaves at least one is free, so it stops fast.
 *
 *    Cantor's diagonal: make answer[i] differ from nums[i][i]. Then the answer differs
 *    from string i at position i, for every i -> it equals none of them.
 *        nums: 0 1          diagonal 0,0 -> flipped 1,1 -> "11"
 *              1 0
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: enumerate 0..2^n-1 as strings, return the first missing one (set lookup).
 *    2. Backtracking with early exit (same idea, stops after ≤ n+1 leaves).
 *    3. Diagonal: O(n), no set.
 *
 *  APPROACH 1 · ENUMERATE ALL 2^n                         Time O(2^n · n) worst
 *  APPROACH 2 · BACKTRACKING, FIRST FREE LEAF              Time O(n^2)   (≤ n+1 leaves)
 *  APPROACH 3 · CANTOR'S DIAGONAL (best)                  Time O(n)     Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Enum:  "Put the strings in a set, try candidates in order, return the first not present."
 *    Back:  "Build the string bit by bit and return at the first complete string not in the set;
 *            only n are blocked, so I visit at most n + 1 leaves."
 *    Diag:  "Flip the i-th bit of the i-th string. The result differs from every string in at
 *            least one position."
 *
 *  EDGE CASES   n = 1 (["0"] -> "1").
 * ============================================================================
 */

import java.util.*;

public class X05_FindUniqueBinaryString {

    static String enumerate(String[] nums) {
        int n = nums.length;
        Set<String> set = new HashSet<>(Arrays.asList(nums));
        for (int v = 0; v < (1 << n); v++) {
            String s = String.format("%" + n + "s", Integer.toBinaryString(v)).replace(' ', '0');
            if (!set.contains(s)) return s;
        }
        return null;
    }

    static String backtrack(String[] nums) { return build(new StringBuilder(), nums.length, new HashSet<>(Arrays.asList(nums))); }
    private static String build(StringBuilder sb, int n, Set<String> set) {
        if (sb.length() == n) return set.contains(sb.toString()) ? null : sb.toString();
        for (char b : new char[]{'0', '1'}) {
            sb.append(b);
            String r = build(sb, n, set);
            sb.setLength(sb.length() - 1);
            if (r != null) return r;
        }
        return null;
    }

    static String findDifferentBinaryString(String[] nums) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nums.length; i++) sb.append(nums[i].charAt(i) == '0' ? '1' : '0');
        return sb.toString();
    }

    static boolean ok(String[] nums, String s) { return s != null && s.length() == nums.length && s.matches("[01]+") && !Arrays.asList(nums).contains(s); }

    public static void main(String[] args) {
        check("[01,10]", "11", findDifferentBinaryString(new String[]{"01", "10"}));
        check("[00,01] valid", true, ok(new String[]{"00", "01"}, findDifferentBinaryString(new String[]{"00", "01"})));
        check("[111,011,001] valid", true, ok(new String[]{"111", "011", "001"}, findDifferentBinaryString(new String[]{"111", "011", "001"})));
        Random r = new Random(20);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            Set<String> set = new LinkedHashSet<>();
            while (set.size() < n) set.add(randString(r, n, "01"));
            String[] nums = set.toArray(new String[0]);
            same("enumerate valid", true, ok(nums, enumerate(nums)));
            same("backtrack valid", true, ok(nums, backtrack(nums)));
            same("diagonal valid", true, ok(nums, findDifferentBinaryString(nums)));
            same("enumerate == backtrack (both give the smallest)", enumerate(nums), backtrack(nums));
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
