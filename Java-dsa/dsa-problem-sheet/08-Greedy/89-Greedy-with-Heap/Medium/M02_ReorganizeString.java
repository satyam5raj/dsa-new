/*
 * ============================================================================
 *  MEDIUM 02 : REORGANIZE STRING                              LeetCode #767
 *  https://leetcode.com/problems/reorganize-string/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java M02_ReorganizeString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rearrange s so no two adjacent characters are equal; return any valid result or "".
 *      "aab" -> "aba"        "aaab" -> ""
 *
 *  HOW TO THINK ABOUT IT
 *    Possible iff maxFreq <= (n + 1) / 2 (the most common char needs a different char between each copy).
 *    Heap: repeatedly take the TWO most frequent remaining chars and append both (they differ), push back
 *    their decremented counts. Using the two biggest prevents the top count from getting stranded.
 *    O(n) alternative: place the most frequent char at indices 0, 2, 4, ... first, then continue filling
 *    even indices and wrap to odd indices with the remaining chars (grouped by letter).
 *
 *  APPROACH 1 · TRY ALL PERMUTATIONS                     Time O(n! · n)
 *  APPROACH 2 · MAX-HEAP, TWO AT A TIME                  Time O(n log 26)
 *  APPROACH 3 · EVEN/ODD INDEX FILL (best)               Time O(n)  Space O(26)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Heap: "Always place the two most frequent different letters next; that spends the dangerous letters
 *           first. If at the end one letter has 2+ left, it's impossible — which the frequency check
 *           catches up front."
 *    Fill: "Put the most frequent letter on every other slot starting at 0, then fill the rest of the even
 *           slots and then the odd slots. Same-letter copies end up two apart, never adjacent."
 *
 *  EDGE CASES   single char; maxFreq exactly (n+1)/2 (odd n).
 * ============================================================================
 */

import java.util.*;

public class M02_ReorganizeString {

    static boolean valid(String s) { for (int i = 1; i < s.length(); i++) if (s.charAt(i) == s.charAt(i - 1)) return false; return true; }
    static boolean bruteFeasible(char[] a, int i) {
        if (i == a.length) return valid(new String(a));
        for (int j = i; j < a.length; j++) {
            char t = a[i]; a[i] = a[j]; a[j] = t;
            boolean ok = (i == 0 || a[i] != a[i - 1]) && bruteFeasible(a, i + 1);
            t = a[i]; a[i] = a[j]; a[j] = t;
            if (ok) return true;
        }
        return false;
    }

    static String viaHeap(String s) {
        int[] cnt = new int[26]; for (char c : s.toCharArray()) cnt[c - 'a']++;
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[1] - x[1]);
        for (int i = 0; i < 26; i++) if (cnt[i] > 0) pq.offer(new int[]{i, cnt[i]});
        StringBuilder sb = new StringBuilder();
        while (pq.size() >= 2) {
            int[] a = pq.poll(), b = pq.poll();
            sb.append((char) ('a' + a[0])).append((char) ('a' + b[0]));
            if (--a[1] > 0) pq.offer(a);
            if (--b[1] > 0) pq.offer(b);
        }
        if (!pq.isEmpty()) { int[] a = pq.poll(); if (a[1] > 1) return ""; sb.append((char) ('a' + a[0])); }
        return sb.toString();
    }

    static String reorganizeString(String s) {
        int n = s.length(); int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        int top = 0; for (int i = 1; i < 26; i++) if (cnt[i] > cnt[top]) top = i;
        if (cnt[top] > (n + 1) / 2) return "";
        char[] out = new char[n]; int idx = 0;
        while (cnt[top]-- > 0) { out[idx] = (char) ('a' + top); idx += 2; }
        for (int c = 0; c < 26; c++)
            while (cnt[c] > 0) {
                if (idx >= n) idx = 1;                                       // even slots used up -> odd slots
                out[idx] = (char) ('a' + c); idx += 2; cnt[c]--;
            }
        return new String(out);
    }

    public static void main(String[] args) {
        check("example 1 valid", true, valid(reorganizeString("aab")) && reorganizeString("aab").length() == 3);
        check("example 2", "", reorganizeString("aaab"));
        check("example 1 heap", "aba", viaHeap("aab"));
        Random r = new Random(407);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(7), "aaabbc");
            boolean feasible = bruteFeasible(s.toCharArray(), 0);
            for (String got : new String[]{viaHeap(s), reorganizeString(s)}) {
                same("feasibility", feasible, !got.isEmpty());
                if (!got.isEmpty()) { same("valid", true, valid(got)); same("anagram", sorted(s), sorted(got)); }
            }
        }
        summary();
    }
    static String sorted(String s) { char[] c = s.toCharArray(); Arrays.sort(c); return new String(c); }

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
