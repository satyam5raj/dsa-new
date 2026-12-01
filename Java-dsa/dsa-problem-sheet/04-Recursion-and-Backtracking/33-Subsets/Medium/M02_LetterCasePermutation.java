/*
 * ============================================================================
 *  MEDIUM 02 : LETTER CASE PERMUTATION                        LeetCode #784
 *  https://leetcode.com/problems/letter-case-permutation/
 *  Stage 4 · Pattern 33 · Subsets
 *  Run:  java M02_LetterCasePermutation.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each letter may be lower or upper case; digits stay. Return all strings.
 *      "a1b2" -> ["a1b2","a1B2","A1b2","A1B2"]       "3z4" -> ["3z4","3Z4"]
 *
 *  HOW TO THINK ABOUT IT
 *    It's a subset problem over the LETTERS: for each letter, "uppercase it or not".
 *    With L letters there are 2^L strings.
 *
 *      "a1b2"   letters at 0 and 2
 *      mask 00 -> a1b2   01 -> A1b2   10 -> a1B2   11 -> A1B2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion over positions: digits pass through; letters branch into 2.
 *    2. Bitmask over the letter positions.
 *    3. Cascading/BFS: start with [s]; for each letter position, double the list by
 *       toggling that position in copies.
 *    All are O(n · 2^L) — the output size.
 *
 *  APPROACH 1 · RECURSION (branch on letters)             Time O(n · 2^L)  Space O(n) stack
 *  APPROACH 2 · BITMASK OVER LETTERS                      Time O(n · 2^L)
 *  APPROACH 3 · CASCADING                                 Time O(n · 2^L)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursion: "Walk the char array; at a letter, recurse once with lowercase and once with
 *                uppercase; at a digit, just continue. Record at the end."
 *    Bitmask:   "Collect the letter positions; each mask 0..2^L−1 says which ones to uppercase."
 *    Cascade:   "For each letter position, for every string so far, add a copy with that letter's
 *                case flipped."
 *
 *  EDGE CASES   no letters (one result); input with uppercase letters; digits only.
 * ============================================================================
 */

import java.util.*;

public class M02_LetterCasePermutation {

    static List<String> letterCaseRec(String s) {
        List<String> res = new ArrayList<>();
        dfs(s.toLowerCase().toCharArray(), 0, res);
        return sorted(res);
    }
    private static void dfs(char[] c, int i, List<String> res) {
        if (i == c.length) { res.add(new String(c)); return; }
        dfs(c, i + 1, res);                                   // keep as is (lowercase / digit)
        if (Character.isLetter(c[i])) {
            c[i] = Character.toUpperCase(c[i]);
            dfs(c, i + 1, res);                               // branch: uppercase
            c[i] = Character.toLowerCase(c[i]);               // backtrack
        }
    }

    static List<String> letterCasePermutation(String s) {
        List<Integer> letters = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) if (Character.isLetter(s.charAt(i))) letters.add(i);
        List<String> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << letters.size()); mask++) {
            char[] c = s.toLowerCase().toCharArray();
            for (int b = 0; b < letters.size(); b++) if ((mask >> b & 1) == 1) c[letters.get(b)] = Character.toUpperCase(c[letters.get(b)]);
            res.add(new String(c));
        }
        return sorted(res);
    }

    static List<String> letterCaseCascade(String s) {
        List<String> res = new ArrayList<>(List.of(s));
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isLetter(s.charAt(i))) continue;
            int size = res.size();
            for (int k = 0; k < size; k++) {
                char[] c = res.get(k).toCharArray();
                c[i] = Character.isUpperCase(c[i]) ? Character.toLowerCase(c[i]) : Character.toUpperCase(c[i]);
                res.add(new String(c));
            }
        }
        return sorted(res);
    }

    static List<String> sorted(List<String> l) { List<String> c = new ArrayList<>(l); Collections.sort(c); return c; }

    public static void main(String[] args) {
        check("a1b2", sorted(List.of("a1b2", "a1B2", "A1b2", "A1B2")), letterCasePermutation("a1b2"));
        check("3z4", sorted(List.of("3z4", "3Z4")), letterCasePermutation("3z4"));
        check("12 (no letters)", List.of("12"), letterCasePermutation("12"));
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(7), "aB1c2");
            List<String> want = letterCaseRec(s);
            same("bitmask " + s, want, letterCasePermutation(s));
            same("cascade " + s, want, letterCaseCascade(s));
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
