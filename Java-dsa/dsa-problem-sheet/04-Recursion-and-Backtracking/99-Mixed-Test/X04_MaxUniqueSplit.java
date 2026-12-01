/*
 * ============================================================================
 *  MIXED 04 : SPLIT A STRING INTO THE MAX NUMBER OF UNIQUE SUBSTRINGS   LC #1593
 *  https://leetcode.com/problems/split-a-string-into-the-max-number-of-unique-substrings/
 *  Stage 4 · Mixed Test   ->  PATTERN: Backtracking with constraints (+ bound pruning)
 *  Run:  java X04_MaxUniqueSplit.java
 * ============================================================================
 *
 *  PROBLEM
 *    Split s (length ≤ 16) into non-empty pieces that are all DIFFERENT; maximise the
 *    number of pieces.   "ababccc" -> 5 (a, b, ab, c, cc)    "aba" -> 2    "aa" -> 1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Split a string" + tiny length = choose cut points (like Palindrome Partitioning).
 *    The constraint "pieces distinct" is checked with a HashSet while cutting.
 *    Greedy (always the shortest new piece) fails, so it's search.
 *
 *  HOW TO THINK ABOUT IT
 *      start=0: try "a" (new) -> start=1: "b" (new) -> start=2: "a" used ✗, "ab" new ✓ -> ...
 *    Bound: pieces so far + characters left is the most this branch can reach. If that
 *    is <= best, stop.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^(n-1) cut masks, keep those with distinct pieces.
 *    2. Backtracking with a seen-set (constraint during the search).
 *    3. + bound pruning (count + remaining <= best).
 *
 *  APPROACH 1 · ALL CUT MASKS                             Time O(n · 2^n)
 *  APPROACH 2 · BACKTRACKING WITH A SET                   Time O(n · 2^n) worst, pruned
 *  APPROACH 3 · + COUNT BOUND (best)                      much faster on long strings
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Each gap is cut or not; check the pieces are distinct; keep the max count."
 *    Back:  "From start, try every next piece; if it's not in the set, add it, recurse, remove."
 *    Bound: "Even if every remaining character became its own piece I'd get count + remaining;
 *            if that can't beat the best, return."
 *
 *  EDGE CASES   all same letters: "aaaa" -> 2 ("a" + "aaa"); length 1 -> 1.
 * ============================================================================
 */

import java.util.*;

public class X04_MaxUniqueSplit {

    static int brute(String s) {
        int n = s.length(), best = 0;
        for (int mask = 0; mask < (1 << (n - 1)); mask++) {
            Set<String> seen = new HashSet<>();
            int start = 0; boolean ok = true;
            for (int g = 0; g < n && ok; g++)
                if (g == n - 1 || (mask >> g & 1) == 1) { ok = seen.add(s.substring(start, g + 1)); start = g + 1; }
            if (ok) best = Math.max(best, seen.size());
        }
        return best;
    }

    static int best;
    static int maxUniqueSplitNoBound(String s) { best = 0; dfs(s, 0, new HashSet<>(), false); return best; }
    static int maxUniqueSplit(String s) { best = 0; dfs(s, 0, new HashSet<>(), true); return best; }
    private static void dfs(String s, int start, Set<String> seen, boolean bound) {
        if (start == s.length()) { best = Math.max(best, seen.size()); return; }
        if (bound && seen.size() + (s.length() - start) <= best) return;     // ✂ can't beat best
        for (int end = start + 1; end <= s.length(); end++) {
            String piece = s.substring(start, end);
            if (!seen.add(piece)) continue;                                   // constraint: distinct
            dfs(s, end, seen, bound);
            seen.remove(piece);
        }
    }

    public static void main(String[] args) {
        check("ababccc", 5, maxUniqueSplit("ababccc"));
        check("aba", 2, maxUniqueSplit("aba"));
        check("aa", 1, maxUniqueSplit("aa"));
        check("aaaa", 2, maxUniqueSplit("aaaa"));                            // "a" + "aaa"
        check("length 16", brute("abcabcabcabcabca"), maxUniqueSplit("abcabcabcabcabca"));
        Random r = new Random(19);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(11), "abc");
            int want = brute(s);
            same("set " + s, want, maxUniqueSplitNoBound(s));
            same("bound " + s, want, maxUniqueSplit(s));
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
