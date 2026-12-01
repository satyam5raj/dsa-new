/*
 * ============================================================================
 *  EASY 01 : IS SUBSEQUENCE                                   LeetCode #392
 *  https://leetcode.com/problems/is-subsequence/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java E01_IsSubsequence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is s a subsequence of t?   "abc", "ahbgdc" -> true     "axc", "ahbgdc" -> false
 *    Follow-up: billions of s queries against the same t.
 *
 *  HOW TO THINK ABOUT IT
 *    Greedy: match each character of s at the EARLIEST possible position in t.
 *    Matching later can only leave fewer options for the rest.
 *
 *      t = a h b g d c         s = a b c
 *          ^                   a ✓ (i=1)
 *              ^               b ✓ (i=2)
 *                    ^         c ✓ (i=3 = |s|) -> true
 *
 *    Follow-up: store, for each letter, the sorted list of its positions in t. For
 *    each char of s, binary search the first position > the previous match:
 *    O(|s| log |t|) per query, no rescanning t.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: recursion "match or skip t[j]" -> exponential without memo.
 *    2. Two pointers -> O(|t|).
 *    3. Many queries: preprocess index lists, binary search -> O(|s| log |t|) each.
 *
 *  APPROACH 1 · BRUTE FORCE — recursion (match/skip)      Time O(2^|t|) worst
 *  APPROACH 2 · TWO POINTERS (best for one query)         Time O(|t|)          Space O(1)
 *  APPROACH 3 · INDEX LISTS + BINARY SEARCH               Time O(|s| log |t|)  Space O(|t|)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Greedy earliest matching makes every decision final, so no branching is needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "At each step either use t[j] for s[i] (if equal) or skip it."
 *    Two:    "Walk t; whenever t[j] equals s[i], advance i. If i reaches |s|, it's a
 *             subsequence. Greedy earliest matching is always safe."
 *    Index:  "For many s, precompute each letter's positions in t and binary search the next
 *             position after the last match."
 *
 *  EDGE CASES   s empty -> true; t empty and s not -> false; repeated letters.
 * ============================================================================
 */

import java.util.*;

public class E01_IsSubsequence {

    static boolean isSubRec(String s, String t, int i, int j) {
        if (i == s.length()) return true;
        if (j == t.length()) return false;
        if (s.charAt(i) == t.charAt(j) && isSubRec(s, t, i + 1, j + 1)) return true;   // use t[j]
        return isSubRec(s, t, i, j + 1);                                               // skip t[j]
    }

    static boolean isSubsequence(String s, String t) {
        int i = 0;
        for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++;
        return i == s.length();
    }

    static class Matcher {                                  // follow-up: many queries
        final List<List<Integer>> pos = new ArrayList<>();
        Matcher(String t) {
            for (int c = 0; c < 26; c++) pos.add(new ArrayList<>());
            for (int j = 0; j < t.length(); j++) pos.get(t.charAt(j) - 'a').add(j);
        }
        boolean isSub(String s) {
            int prev = -1;
            for (char ch : s.toCharArray()) {
                List<Integer> p = pos.get(ch - 'a');
                int lo = 0, hi = p.size();                  // first index with p[idx] > prev
                while (lo < hi) { int mid = (lo + hi) >>> 1; if (p.get(mid) > prev) hi = mid; else lo = mid + 1; }
                if (lo == p.size()) return false;
                prev = p.get(lo);
            }
            return true;
        }
    }

    public static void main(String[] args) {
        check("abc / ahbgdc", true, isSubsequence("abc", "ahbgdc"));
        check("axc / ahbgdc", false, isSubsequence("axc", "ahbgdc"));
        check("empty s", true, isSubsequence("", "abc"));
        Random r = new Random(1);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(5), "abc"), tt = randString(r, r.nextInt(10), "abc");
            boolean want = isSubRec(s, tt, 0, 0);
            same("two pointers " + s + "/" + tt, want, isSubsequence(s, tt));
            same("index lists", want, new Matcher(tt).isSub(s));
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
