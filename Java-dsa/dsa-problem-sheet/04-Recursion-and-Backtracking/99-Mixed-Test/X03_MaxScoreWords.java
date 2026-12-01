/*
 * ============================================================================
 *  MIXED 03 : MAXIMUM SCORE WORDS FORMED BY LETTERS           LeetCode #1255
 *  https://leetcode.com/problems/maximum-score-words-formed-by-letters/
 *  Stage 4 · Mixed Test   ->  PATTERN: Subsets + pruning
 *  Run:  java X03_MaxScoreWords.java
 * ============================================================================
 *
 *  PROBLEM
 *    Pick a set of words (each at most once) that can all be spelled from the given
 *    letters (each letter used once). Score = sum of letter scores. Maximise. ≤ 14 words.
 *      words [dog,cat,dad,good], letters [a,a,c,d,d,d,g,o,o], a=1 c=9 d=5 g=3 o=2 -> 23
 *      ("dad" 11 + "good" 12)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    ≤ 14 items, each in or out -> subsets (2^14 = 16384). Shared budget (letter counts)
 *    -> include a word only if it still fits = pruning.
 *
 *  HOW TO THINK ABOUT IT
 *      include/exclude tree over words; carry the remaining letter counts
 *      "dog"? fits -> letters left a,a,c,d,d,o ... "good" then needs g -> doesn't fit ✂
 *    Upper-bound prune: current + (score of all remaining words) <= best -> stop.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: each of the 2^n masks, count the letters needed, check, score.
 *    2. Include/exclude backtracking with incremental counts; skip words that don't fit.
 *    3. Add the optimistic bound on top.
 *
 *  APPROACH 1 · ALL 2^n MASKS, CHECK EACH                Time O(2^n · L)
 *  APPROACH 2 · BACKTRACKING WITH LETTER BUDGET          Time O(2^n · L) worst, pruned
 *  APPROACH 3 · + OPTIMISTIC BOUND (best)                prunes branches that can't win
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every subset of words: total the letters it needs, compare with what I have."
 *    Back:  "Decide word by word. To include a word I subtract its letters; if any count goes
 *            negative I undo and skip. The best over both choices is the answer."
 *    Bound: "Precompute suffix sums of word scores; if what I have plus everything still
 *            available can't beat the best, return."
 *
 *  EDGE CASES   no word fits -> 0; a word using a letter twice.
 * ============================================================================
 */

import java.util.*;

public class X03_MaxScoreWords {

    static int brute(String[] words, char[] letters, int[] score) {
        int[] have = new int[26];
        for (char c : letters) have[c - 'a']++;
        int best = 0;
        for (int mask = 0; mask < (1 << words.length); mask++) {
            int[] need = new int[26];
            for (int i = 0; i < words.length; i++) if ((mask >> i & 1) == 1) for (char c : words[i].toCharArray()) need[c - 'a']++;
            int s = 0; boolean ok = true;
            for (int c = 0; c < 26; c++) { if (need[c] > have[c]) { ok = false; break; } s += need[c] * score[c]; }
            if (ok) best = Math.max(best, s);
        }
        return best;
    }

    static int[] ws;          // word scores
    static int[] suffix;      // suffix[i] = sum of ws[i..]
    static int best;

    static int maxScoreNoBound(String[] words, char[] letters, int[] score) { return solve(words, letters, score, false); }
    static int maxScoreWords(String[] words, char[] letters, int[] score) { return solve(words, letters, score, true); }

    static int solve(String[] words, char[] letters, int[] score, boolean bound) {
        int n = words.length;
        int[] have = new int[26];
        for (char c : letters) have[c - 'a']++;
        ws = new int[n];
        suffix = new int[n + 1];
        for (int i = 0; i < n; i++) for (char c : words[i].toCharArray()) ws[i] += score[c - 'a'];
        for (int i = n - 1; i >= 0; i--) suffix[i] = suffix[i + 1] + ws[i];
        best = 0;
        dfs(words, 0, have, 0, bound);
        return best;
    }
    private static void dfs(String[] words, int i, int[] have, int cur, boolean bound) {
        best = Math.max(best, cur);
        if (i == words.length) return;
        if (bound && cur + suffix[i] <= best) return;                 // ✂ can't beat best
        boolean fits = true;
        for (char c : words[i].toCharArray()) if (--have[c - 'a'] < 0) fits = false;
        if (fits) dfs(words, i + 1, have, cur + ws[i], bound);         // take it
        for (char c : words[i].toCharArray()) have[c - 'a']++;          // undo
        dfs(words, i + 1, have, cur, bound);                           // skip it
    }

    public static void main(String[] args) {
        int[] s1 = new int[26]; s1[0] = 1; s1[2] = 9; s1[3] = 5; s1[6] = 3; s1[14] = 2;
        check("example 1", 23, maxScoreWords(new String[]{"dog", "cat", "dad", "good"}, "aacdddgoo".toCharArray(), s1));
        int[] s2 = new int[26]; s2[0] = 4; s2[1] = 4; s2[2] = 4; s2[23] = 5; s2[25] = 10;
        check("example 2", 27, maxScoreWords(new String[]{"xxxz", "ax", "bx", "cx"}, "zabcxxx".toCharArray(), s2));
        int[] s3 = new int[26]; s3[2] = s3[3] = s3[4] = s3[11] = s3[14] = s3[19] = 1;
        check("example 3", 0, maxScoreWords(new String[]{"leetcode"}, "letcod".toCharArray(), s3));
        Random r = new Random(18);
        for (int t = 0; t < 300; t++) {
            String[] w = new String[1 + r.nextInt(8)];
            for (int i = 0; i < w.length; i++) w[i] = randString(r, 1 + r.nextInt(4), "abcde");
            char[] letters = randString(r, r.nextInt(12), "abcde").toCharArray();
            int[] sc = new int[26];
            for (int c = 0; c < 5; c++) sc[c] = r.nextInt(6);
            int want = brute(w, letters, sc);
            same("no bound #" + t, want, maxScoreNoBound(w, letters, sc));
            same("bound #" + t, want, maxScoreWords(w, letters, sc));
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
