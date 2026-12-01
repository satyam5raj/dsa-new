/*
 * ============================================================================
 *  MEDIUM 04 : THE K-TH LEXICOGRAPHICAL STRING OF ALL HAPPY STRINGS OF LENGTH N   LC #1415
 *  https://leetcode.com/problems/the-k-th-lexicographical-string-of-all-happy-strings-of-length-n/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java M04_KthHappyString.java
 * ============================================================================
 *
 *  PROBLEM
 *    A happy string uses only 'a','b','c' and no two adjacent letters are equal.
 *    Return the k-th happy string of length n in lexicographic order, or "" if fewer exist.
 *      n=1,k=3 -> "c"     n=1,k=4 -> ""     n=3,k=9 -> "cab"
 *
 *  HOW TO THINK ABOUT IT
 *    Count: 3 choices for the first letter, then 2 for each next -> 3 · 2^(n-1) strings.
 *    Lexicographic order splits into BLOCKS: each first letter owns 2^(n-1) strings,
 *    each later choice owns 2^(remaining) strings. Like the k-th permutation, pick
 *    each letter by dividing (k-1) by the block size.
 *
 *      n=3, k=9 -> k-1 = 8, blocks of 4 for the first letter: 8/4 = 2 -> 'c', rest 0
 *      next letters must differ from the previous: candidates after 'c' are [a, b],
 *      block 2: 0/2 = 0 -> 'a', rest 0;  after 'a': [b, c], block 1: 0 -> 'b'   -> "cab"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate happy strings in lexicographic order with backtracking, stop at k
 *       -> O(k · n) (up to 3·2^9 = 1536 strings for n = 10).
 *    2. Block counting -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — generate in order until k   Time O(min(k, 3·2^(n−1)) · n)
 *  APPROACH 2 · BLOCK COUNTING (best)                     Time O(n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Whole blocks of 2^m strings are skipped with one division instead of being generated.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Backtrack in a, b, c order skipping equal neighbours; the k-th leaf is the answer."
 *    Count: "There are 3·2^(n−1) happy strings. Each choice at position i covers 2^(n−1−i)
 *            strings, so I pick the candidate letter (excluding the previous one) by
 *            (k−1) / blockSize and continue with the remainder."
 *
 *  EDGE CASES   k > 3·2^(n−1) -> ""; n = 1.
 * ============================================================================
 */

import java.util.*;

public class M04_KthHappyString {

    static String getHappyBrute(int n, int k) {
        List<String> all = new ArrayList<>();
        gen(n, new StringBuilder(), all, k);
        return all.size() >= k ? all.get(k - 1) : "";
    }
    private static void gen(int n, StringBuilder sb, List<String> all, int k) {
        if (all.size() >= k) return;                          // stop early once k found
        if (sb.length() == n) { all.add(sb.toString()); return; }
        for (char c = 'a'; c <= 'c'; c++) {
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) == c) continue;
            sb.append(c); gen(n, sb, all, k); sb.deleteCharAt(sb.length() - 1);
        }
    }

    static String getHappyString(int n, int k) {
        int total = 3 << (n - 1);
        if (k > total) return "";
        k--;
        StringBuilder sb = new StringBuilder();
        char prev = 0;
        for (int i = 0; i < n; i++) {
            int block = 1 << (n - 1 - i);                     // strings per choice at this position
            List<Character> cand = new ArrayList<>();
            for (char c = 'a'; c <= 'c'; c++) if (c != prev) cand.add(c);
            prev = cand.get(k / block);
            sb.append(prev);
            k %= block;
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("n=1 k=3", "c", getHappyString(1, 3));
        check("n=1 k=4", "", getHappyString(1, 4));
        check("n=3 k=9", "cab", getHappyString(3, 9));
        check("n=2 k=7", "", getHappyString(2, 7));
        check("n=10 k=100", "abacbabacb", getHappyString(10, 100));
        for (int n = 1; n <= 8; n++) for (int k = 1; k <= 3 * (1 << (n - 1)) + 2; k++) same("n=" + n + " k=" + k, getHappyBrute(n, k), getHappyString(n, k));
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
