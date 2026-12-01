/*
 * ============================================================================
 *  MEDIUM 03 : NUMBER OF MATCHING SUBSEQUENCES                LeetCode #792
 *  https://leetcode.com/problems/number-of-matching-subsequences/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java M03_MatchingSubsequences.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count how many words are subsequences of s. |s| <= 5·10^4, up to 5000 words.
 *      s = "abcde", words ["a","bb","acd","ace"] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Checking each word with two pointers costs O(|s|) per word -> 2.5·10^8.
 *    Better ideas:
 *      - INDEX LISTS + BINARY SEARCH: positions of each letter in s; each word costs
 *        O(|w| log |s|).
 *      - WAITING BUCKETS (one pass over s): every word "waits" for its next needed
 *        letter in bucket[letter]. Scanning s, take the bucket of s[i]; each waiting
 *        word advances and moves to the bucket of its next letter (or is complete).
 *
 *      s = a b c d e     buckets: a: [a, acd, ace]   b: [bb]
 *      read a: "a" done ✓; "acd" -> waits for c; "ace" -> waits for c
 *      read b: "bb" -> waits for b
 *      read c: "acd" -> d; "ace" -> e
 *      read d: "acd" done ✓      read e: "ace" done ✓       -> 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: two pointers per word -> O(W · |s|).
 *    2. Index lists + binary search -> O(|s| + Σ|w| log |s|).
 *    3. Waiting buckets -> O(|s| + Σ|w|) — each word character is processed once.
 *
 *  APPROACH 1 · BRUTE FORCE — two pointers per word       Time O(W · |s|)
 *  APPROACH 2 · INDEX LISTS + BINARY SEARCH               Time O(|s| + Σ|w| log |s|)
 *  APPROACH 3 · WAITING BUCKETS (best)                    Time O(|s| + Σ|w|)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    s is read once for ALL words together; every word only does work proportional to
 *    its own length.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "Test every word with the two-pointer subsequence check."
 *    Binary:  "Precompute positions of each letter in s and binary search the next position for
 *              every character of a word."
 *    Buckets: "Each word waits in the bucket of the letter it needs next. Reading s once, I move
 *              the words waiting on s[i] to the bucket of their following letter; words that
 *              run out of letters are matches."
 *
 *  EDGE CASES   duplicate words (count each); words longer than s.
 * ============================================================================
 */

import java.util.*;

public class M03_MatchingSubsequences {

    static boolean isSub(String w, String s) { int i = 0; for (int j = 0; j < s.length() && i < w.length(); j++) if (w.charAt(i) == s.charAt(j)) i++; return i == w.length(); }

    static int numMatchingBrute(String s, String[] words) { int c = 0; for (String w : words) if (isSub(w, s)) c++; return c; }

    static int numMatchingBinary(String s, String[] words) {
        List<List<Integer>> pos = new ArrayList<>();
        for (int c = 0; c < 26; c++) pos.add(new ArrayList<>());
        for (int j = 0; j < s.length(); j++) pos.get(s.charAt(j) - 'a').add(j);
        int count = 0;
        outer:
        for (String w : words) {
            int prev = -1;
            for (char ch : w.toCharArray()) {
                List<Integer> p = pos.get(ch - 'a');
                int lo = 0, hi = p.size();
                while (lo < hi) { int mid = (lo + hi) >>> 1; if (p.get(mid) > prev) hi = mid; else lo = mid + 1; }
                if (lo == p.size()) continue outer;
                prev = p.get(lo);
            }
            count++;
        }
        return count;
    }

    static int numMatchingSubseq(String s, String[] words) {
        List<List<int[]>> waiting = new ArrayList<>();             // {word index, next char position}
        for (int c = 0; c < 26; c++) waiting.add(new ArrayList<>());
        for (int i = 0; i < words.length; i++) waiting.get(words[i].charAt(0) - 'a').add(new int[]{i, 0});
        int count = 0;
        for (char ch : s.toCharArray()) {
            List<int[]> bucket = waiting.get(ch - 'a');
            waiting.set(ch - 'a', new ArrayList<>());               // these words all advance now
            for (int[] w : bucket) {
                w[1]++;
                if (w[1] == words[w[0]].length()) count++;          // fully matched
                else waiting.get(words[w[0]].charAt(w[1]) - 'a').add(w);
            }
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, numMatchingSubseq("abcde", new String[]{"a", "bb", "acd", "ace"}));
        check("example 2", 2, numMatchingSubseq("dsahjpjauf", new String[]{"ahjpjau", "ja", "ahbwzgqnuk", "tnmlanowax"}));
        Random r = new Random(5);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(12), "abc");
            String[] words = new String[1 + r.nextInt(6)];
            for (int i = 0; i < words.length; i++) words[i] = randString(r, 1 + r.nextInt(4), "abc");
            int want = numMatchingBrute(s, words);
            same("binary", want, numMatchingBinary(s, words));
            same("buckets " + s, want, numMatchingSubseq(s, words));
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
