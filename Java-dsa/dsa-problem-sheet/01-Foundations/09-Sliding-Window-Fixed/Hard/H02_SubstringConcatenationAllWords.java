/*
 * ============================================================================
 *  HARD 02 : SUBSTRING WITH CONCATENATION OF ALL WORDS        LeetCode #30
 *  https://leetcode.com/problems/substring-with-concatenation-of-all-words/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java H02_SubstringConcatenationAllWords.java
 * ============================================================================
 *
 *  PROBLEM
 *    words all have the same length w. Return every start index in s of a
 *    substring that is a concatenation of ALL words in any order (each used once,
 *    duplicates in words count).
 *      s = "barfoothefoobarman", words = ["foo","bar"] -> [0, 9]
 *
 *  HOW TO THINK ABOUT IT
 *    The window has a fixed length m·w (m words). Inside it, cut into m chunks
 *    of length w and compare the chunk counts with the word counts.
 *
 *    Key trick: a valid start index i has a "phase" i % w. For each of the w
 *    phases, slide a window that moves ONE WORD at a time (w characters), adding
 *    the entering word and removing the leaving word — a fixed-size sliding window
 *    over words instead of characters.
 *
 *      s = bar foo the foo bar man      phase 0, words {foo:1, bar:1}, m = 2
 *          [bar foo] ✓ start 0
 *              [foo the] ✗  ("the" not a word -> reset window after it)
 *                      [foo bar] ✓ start 9
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for every start i, cut the next m·w chars into words and compare
 *       counts with a fresh map -> O(n · m) substring operations.
 *    2. Sliding window per phase: each phase scans s once, moving by w, so every
 *       word-chunk is added and removed at most once -> O(n) chunk operations
 *       (each costs O(w) for the substring/hash) = O(n · w).
 *    3. Handle: a chunk that isn't a word resets the window; a word seen too many
 *       times shrinks from the left until its count is legal.
 *
 *  APPROACH 1 · BRUTE FORCE — check every start index       Time O(n · m · w)  Space O(m)
 *  APPROACH 2 · WORD-SIZED SLIDING WINDOW PER PHASE (best)  Time O(n · w)      Space O(m)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Two neighbouring valid candidates in the same phase share m-1 words. The
 *    window reuses those counts instead of re-cutting m words for each start.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each start index, split the next m·w characters into m words and
 *            compare their counts with the target counts: O(n·m·w)."
 *    Best:  "Valid starts in the same residue mod w share words, so for each of the w
 *            offsets I slide a window one word at a time. I add the entering word; if
 *            it's not in the dictionary I clear the window; if it's over-used I drop
 *            words from the left. When the window holds exactly m words, its left edge
 *            is an answer. O(n·w) total."
 *
 *  EDGE CASES   duplicate words ["foo","foo"]; total length > |s|; overlapping answers.
 * ============================================================================
 */

import java.util.*;

public class H02_SubstringConcatenationAllWords {

    static List<Integer> findSubstringBrute(String s, String[] words) {
        List<Integer> res = new ArrayList<>();
        int m = words.length, w = words[0].length(), total = m * w;
        Map<String, Integer> need = new HashMap<>();
        for (String x : words) need.merge(x, 1, Integer::sum);
        for (int i = 0; i + total <= s.length(); i++) {
            Map<String, Integer> seen = new HashMap<>();
            for (int j = 0; j < m; j++) seen.merge(s.substring(i + j * w, i + (j + 1) * w), 1, Integer::sum);
            if (seen.equals(need)) res.add(i);
        }
        return res;
    }

    static List<Integer> findSubstring(String s, String[] words) {
        List<Integer> res = new ArrayList<>();
        int m = words.length, w = words[0].length(), n = s.length();
        Map<String, Integer> need = new HashMap<>();
        for (String x : words) need.merge(x, 1, Integer::sum);
        for (int phase = 0; phase < w; phase++) {
            Map<String, Integer> win = new HashMap<>();
            int left = phase, used = 0;                         // used = words in the window
            for (int right = phase; right + w <= n; right += w) {
                String word = s.substring(right, right + w);
                if (!need.containsKey(word)) {                  // breaks every window through here
                    win.clear(); used = 0; left = right + w;
                    continue;
                }
                win.merge(word, 1, Integer::sum);
                used++;
                while (win.get(word) > need.get(word)) {        // too many copies: shrink from the left
                    String out = s.substring(left, left + w);
                    win.merge(out, -1, Integer::sum);
                    used--; left += w;
                }
                if (used == m) {                                // exact match
                    res.add(left);
                    String out = s.substring(left, left + w);   // slide one word forward
                    win.merge(out, -1, Integer::sum);
                    used--; left += w;
                }
            }
        }
        Collections.sort(res);
        return res;
    }

    public static void main(String[] args) {
        check("barfoothefoobarman", List.of(0, 9), findSubstring("barfoothefoobarman", new String[]{"foo", "bar"}));
        check("wordgoodgoodgoodbestword", List.of(), findSubstring("wordgoodgoodgoodbestword", new String[]{"word", "good", "best", "word"}));
        check("barfoofoobarthefoobarman", List.of(6, 9, 12), findSubstring("barfoofoobarthefoobarman", new String[]{"bar", "foo", "the"}));
        check("duplicates aaaa / [aa,aa]", List.of(0), findSubstring("aaaa", new String[]{"aa", "aa"}));
        Random r = new Random(8);
        for (int t = 0; t < 500; t++) {
            int w = 1 + r.nextInt(2), m = 1 + r.nextInt(3);
            String[] words = new String[m];
            for (int i = 0; i < m; i++) words[i] = randString(r, w, "ab");
            String s = randString(r, r.nextInt(12), "ab");
            same(s + " " + Arrays.toString(words), findSubstringBrute(s, words), findSubstring(s, words));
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
