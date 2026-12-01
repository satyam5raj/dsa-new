/*
 * ============================================================================
 *  MIXED 10 : COUNT BEAUTIFUL SUBSTRINGS II                   LeetCode #2949
 *  https://leetcode.com/problems/count-beautiful-substrings-ii/
 *  Stage 10 · Mixed Test   ->  PATTERN: number theory + prefix hashing
 *  Run:  java X10_BeautifulSubstringsII.java
 * ============================================================================
 *
 *  PROBLEM
 *    A substring is beautiful if #vowels == #consonants and (#vowels · #consonants) % k == 0. Count beautiful
 *    non-empty substrings. |s| <= 5·10^4, k <= 1000.
 *      "baeyh", k 2 -> 2        "abba", k 1 -> 3        "bcdf", k 1 -> 0
 *
 *  SIGNAL YOU SHOULD SPOT
 *    With v == c the second condition is v^2 % k == 0. Let m = smallest positive integer with m^2 % k == 0;
 *    then v^2 % k == 0 <=> v % m == 0 (m is built from k's prime powers p^ceil(e/2)). Since the substring
 *    length is 2v, "v % m == 0" <=> length % (2m) == 0.
 *    So count pairs of prefix positions (i < j) with equal BALANCE (vowels − consonants) and i ≡ j (mod 2m):
 *    hash key = (balance, index mod 2m).
 *
 *  APPROACH 1 · ALL SUBSTRINGS WITH RUNNING COUNTS       Time O(n^2)
 *  APPROACH 2 · PREFIX (balance, index mod 2m) COUNTING (pattern)   Time O(n + sqrt k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Equal vowels and consonants is a zero balance between two prefixes. The product condition becomes v² ≡ 0
 *     (mod k), which holds exactly when v is a multiple of the smallest m with m² divisible by k, i.e. the
 *     length is a multiple of 2m. So I hash prefixes by (balance, position mod 2m) and count equal pairs."
 *
 *  EDGE CASES   k = 1 -> m = 1; long answer (up to ~n^2/2).
 * ============================================================================
 */

import java.util.*;

public class X10_BeautifulSubstringsII {

    static boolean vowel(char ch) { return "aeiou".indexOf(ch) >= 0; }

    static long brute(String s, int k) {
        long c = 0;
        for (int i = 0; i < s.length(); i++) { int v = 0, co = 0; for (int j = i; j < s.length(); j++) { if (vowel(s.charAt(j))) v++; else co++; if (v == co && (long) v * co % k == 0) c++; } }
        return c;
    }

    static long beautifulSubstrings(String s, int k) {
        int m = 1; while ((long) m * m % k != 0) m++;                    // smallest m with m^2 ≡ 0 (mod k); m <= k
        int mod = 2 * m;
        Map<Long, Integer> seen = new HashMap<>();
        long count = 0; int bal = 0;
        seen.put(key(0, 0), 1);                                            // empty prefix at index 0
        for (int j = 1; j <= s.length(); j++) {
            bal += vowel(s.charAt(j - 1)) ? 1 : -1;
            long kk = key(bal, j % mod);
            count += seen.getOrDefault(kk, 0);
            seen.merge(kk, 1, Integer::sum);
        }
        return count;
    }
    private static long key(int bal, int r) { return ((long) bal << 20) ^ r; }

    public static void main(String[] args) {
        check("example 1", 2L, beautifulSubstrings("baeyh", 2));
        check("example 2", 3L, beautifulSubstrings("abba", 1));
        check("example 3", 0L, beautifulSubstrings("bcdf", 1));
        Random r = new Random(684);
        for (int t = 0; t < 400; t++) { String s = randString(r, 1 + r.nextInt(25), "aebcd"); int k = 1 + r.nextInt(30); same("random", brute(s, k), beautifulSubstrings(s, k)); }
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
