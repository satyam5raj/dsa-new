/*
 * ============================================================================
 *  EASY 02 : LETTER TILE POSSIBILITIES                        LeetCode #1079
 *  https://leetcode.com/problems/letter-tile-possibilities/
 *  Stage 4 · Pattern 35 · Permutations
 *  Run:  java E02_LetterTilePossibilities.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each tile has a letter. Count non-empty sequences you can make (any length,
 *    each tile used at most once). tiles.length <= 7.
 *      "AAB" -> 8  (A, B, AA, AB, BA, AAB, ABA, BAA)      "V" -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Duplicate letters make "use tile i" create duplicate sequences. Instead, work with
 *    letter COUNTS: at each step, pick ANY letter with count > 0 (each distinct letter
 *    once per step), count that sequence, decrement, recurse, restore.
 *
 *      counts A:2 B:1
 *      pick A -> "A" (+1), counts A:1 B:1 -> pick A "AA" (+1) -> pick B "AAB" (+1)
 *                                          pick B "AB" (+1) -> pick A "ABA" (+1)
 *      pick B -> "B" (+1) -> pick A "BA" (+1) -> pick A "BAA" (+1)          total 8
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate every arrangement of every subset of tiles into a HashSet.
 *    2. Backtracking over letter counts: each distinct sequence generated exactly once.
 *
 *  APPROACH 1 · BRUTE FORCE — sequences into a HashSet     Time O(n · Σ n!/(n−k)!)  Space large
 *  APPROACH 2 · BACKTRACKING ON COUNTS (best)              Time O(answer · 26)      Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Choosing by distinct LETTER instead of by TILE means duplicates are never created,
 *    so no set is needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Build every sequence from tile indexes and dedupe with a set."
 *    Counts:"Count each letter. dfs(): for every letter with a positive count, that choice is a
 *            new sequence (+1); decrement, recurse to extend it, then restore."
 *
 *  EDGE CASES   one tile; all identical tiles ("AAA" -> 3).
 * ============================================================================
 */

import java.util.*;

public class E02_LetterTilePossibilities {

    static int numTilesBrute(String tiles) {
        Set<String> seen = new HashSet<>();
        gen(tiles.toCharArray(), new boolean[tiles.length()], new StringBuilder(), seen);
        return seen.size();
    }
    private static void gen(char[] t, boolean[] used, StringBuilder cur, Set<String> seen) {
        if (cur.length() > 0) seen.add(cur.toString());
        for (int i = 0; i < t.length; i++) {
            if (used[i]) continue;
            used[i] = true; cur.append(t[i]);
            gen(t, used, cur, seen);
            cur.deleteCharAt(cur.length() - 1); used[i] = false;
        }
    }

    static int numTilePossibilities(String tiles) {
        int[] cnt = new int[26];
        for (char c : tiles.toCharArray()) cnt[c - 'A']++;
        return dfs(cnt);
    }
    private static int dfs(int[] cnt) {
        int total = 0;
        for (int c = 0; c < 26; c++) {
            if (cnt[c] == 0) continue;
            total++;                          // the sequence ending with this letter
            cnt[c]--;
            total += dfs(cnt);                // all its extensions
            cnt[c]++;
        }
        return total;
    }

    public static void main(String[] args) {
        check("AAB", 8, numTilePossibilities("AAB"));
        check("AAABBC", 188, numTilePossibilities("AAABBC"));
        check("V", 1, numTilePossibilities("V"));
        Random r = new Random(2);
        for (int t = 0; t < 200; t++) {
            String s = randString(r, 1 + r.nextInt(6), "ABC");
            same(s, numTilesBrute(s), numTilePossibilities(s));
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
