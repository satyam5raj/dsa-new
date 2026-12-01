/*
 * ============================================================================
 *  MEDIUM 02 : MAXIMUM LENGTH OF A CONCATENATED STRING WITH UNIQUE CHARACTERS   LC #1239
 *  https://leetcode.com/problems/maximum-length-of-a-concatenated-string-with-unique-characters/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java M02_MaxLengthUniqueConcat.java
 * ============================================================================
 *
 *  PROBLEM
 *    Concatenate a subsequence of arr such that all characters are unique. Return the
 *    maximum possible length. arr.length <= 16, lowercase letters.
 *      ["un","iq","ue"] -> 4 ("uniq" or "ique")      ["cha","r","act","ers"] -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Choose a subset of the strings (order doesn't change the length). Represent each
 *    string as a 26-bit MASK of its letters; a string with a repeated letter itself is
 *    useless. Two masks are compatible iff (a & b) == 0; combined = a | b.
 *
 *      "un" -> {u,n}   "iq" -> {i,q}   "ue" -> {u,e}
 *      un & iq == 0 -> "uniq" mask, length 4;  then & ue != 0 (u) -> stop
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subset, concatenate, check uniqueness with a set -> O(2^n · L).
 *    2. Backtracking with bitmasks: take a string only if its mask doesn't overlap the
 *       current mask -> prunes conflicting branches, O(1) checks.
 *    3. (Iterative: keep a list of all achievable masks, extend with each string.)
 *
 *  APPROACH 1 · BRUTE FORCE — every subset, string checks       Time O(2^n · L)
 *  APPROACH 2 · BACKTRACKING WITH BITMASKS (best)               Time O(2^n) worst, pruned
 *  APPROACH 3 · ITERATIVE SET OF ACHIEVABLE MASKS               Time O(n · #masks)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Bitmasks make "do these share a letter?" a single AND, and conflicting branches
 *    are cut instead of fully built and checked.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every subset of strings, build the concatenation and check for repeats."
 *    Masks: "Turn each valid string into a 26-bit mask. dfs(i, mask): skip arr[i], or take it
 *            if mask & m[i] == 0, recursing with mask | m[i]. The answer is the largest
 *            popcount seen."
 *
 *  EDGE CASES   strings with internal duplicates ("aa") are unusable; empty strings.
 * ============================================================================
 */

import java.util.*;

public class M02_MaxLengthUniqueConcat {

    static int maxLengthBrute(List<String> arr) {
        int n = arr.size(), best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(arr.get(i));
            if (sb.chars().distinct().count() == sb.length()) best = Math.max(best, sb.length());
        }
        return best;
    }

    static int toMask(String s) {
        int m = 0;
        for (char c : s.toCharArray()) { int b = 1 << (c - 'a'); if ((m & b) != 0) return -1; m |= b; }   // -1: repeated letter
        return m;
    }

    static int maxLength(List<String> arr) {
        List<Integer> masks = new ArrayList<>();
        for (String s : arr) { int m = toMask(s); if (m >= 0) masks.add(m); }
        return dfs(masks, 0, 0);
    }
    private static int dfs(List<Integer> masks, int i, int cur) {
        if (i == masks.size()) return Integer.bitCount(cur);
        int best = dfs(masks, i + 1, cur);                                  // skip
        if ((cur & masks.get(i)) == 0) best = Math.max(best, dfs(masks, i + 1, cur | masks.get(i)));   // take
        return best;
    }

    static int maxLengthIterative(List<String> arr) {
        List<Integer> reachable = new ArrayList<>(List.of(0));
        int best = 0;
        for (String s : arr) {
            int m = toMask(s);
            if (m < 0) continue;
            int size = reachable.size();
            for (int k = 0; k < size; k++) {
                int r = reachable.get(k);
                if ((r & m) == 0) { reachable.add(r | m); best = Math.max(best, Integer.bitCount(r | m)); }
            }
        }
        return best;
    }

    public static void main(String[] args) {
        check("[un,iq,ue]", 4, maxLength(List.of("un", "iq", "ue")));
        check("[cha,r,act,ers]", 6, maxLength(List.of("cha", "r", "act", "ers")));
        check("[abcdefghijklmnopqrstuvwxyz]", 26, maxLength(List.of("abcdefghijklmnopqrstuvwxyz")));
        check("[aa,bb]", 0, maxLength(List.of("aa", "bb")));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            List<String> arr = new ArrayList<>();
            for (int i = 1 + r.nextInt(9); i > 0; i--) arr.add(randString(r, 1 + r.nextInt(3), "abcdefg"));
            int want = maxLengthBrute(arr);
            same("backtracking " + arr, want, maxLength(arr));
            same("iterative", want, maxLengthIterative(arr));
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
