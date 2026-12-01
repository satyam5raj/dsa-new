/*
 * ============================================================================
 *  EASY 02 : SUBSTRINGS OF SIZE THREE WITH DISTINCT CHARACTERS   LeetCode #1876
 *  https://leetcode.com/problems/substrings-of-size-three-with-distinct-characters/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java E02_SubstringsSizeThreeDistinct.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count substrings of length 3 whose three characters are all different.
 *      "xyzzaz" -> 1   ("xyz")        "aababcabc" -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Window of size 3 slides one step at a time:
 *
 *      x y z z a z
 *      [x y z]       distinct ✓
 *        [y z z]     ✗
 *          [z z a]   ✗
 *            [z a z] ✗          -> 1
 *
 *    General k: keep a count array and a "number of distinct letters" value,
 *    updated as letters enter and leave. For k = 3 you can just compare three chars.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each window build a HashSet and check its size == 3.
 *    2. Generic sliding window with counts + distinct counter (works for any k).
 *    3. For k = 3: a != b && b != c && a != c, O(1) per window, no memory.
 *
 *  APPROACH 1 · BRUTE FORCE — a set per window            Time O(n·k)  Space O(k)
 *  APPROACH 2 · ROLLING COUNTS + DISTINCT COUNTER         Time O(n)    Space O(26)
 *  APPROACH 3 · DIRECT 3-CHAR COMPARISON (best for k=3)   Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The rolling version never rebuilds a set; it updates two counts per step.
 *    It's the template you need for "distinct characters in windows of size k".
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each window put the characters in a set and check the size."
 *    Rolling:"Maintain letter counts and how many letters have count > 0. When a letter
 *             enters, if its count goes 0→1 distinct++; when one leaves, if 1→0 distinct--.
 *             A window is good when distinct == k."
 *    Direct: "With k = 3, three comparisons per window are enough."
 *
 *  EDGE CASES   length < 3 -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_SubstringsSizeThreeDistinct {

    static int countGoodSubstringsBrute(String s) {
        int cnt = 0;
        for (int i = 0; i + 3 <= s.length(); i++) {
            Set<Character> set = new HashSet<>();
            for (int j = i; j < i + 3; j++) set.add(s.charAt(j));
            if (set.size() == 3) cnt++;
        }
        return cnt;
    }

    static int countGoodSubstringsRolling(String s) { return countDistinctWindows(s, 3); }

    /** Generic: windows of size k whose characters are all distinct. */
    static int countDistinctWindows(String s, int k) {
        int[] cnt = new int[26];
        int distinct = 0, good = 0;
        for (int r = 0; r < s.length(); r++) {
            if (cnt[s.charAt(r) - 'a']++ == 0) distinct++;            // enters
            if (r >= k && --cnt[s.charAt(r - k) - 'a'] == 0) distinct--; // leaves
            if (r >= k - 1 && distinct == k) good++;
        }
        return good;
    }

    static int countGoodSubstrings(String s) {
        int cnt = 0;
        for (int i = 2; i < s.length(); i++) {
            char a = s.charAt(i - 2), b = s.charAt(i - 1), c = s.charAt(i);
            if (a != b && b != c && a != c) cnt++;
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("xyzzaz", 1, countGoodSubstrings("xyzzaz"));
        check("aababcabc", 4, countGoodSubstrings("aababcabc"));
        check("ab (too short)", 0, countGoodSubstrings("ab"));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, r.nextInt(12), "abcd");
            int want = countGoodSubstringsBrute(s);
            same("rolling " + s, want, countGoodSubstringsRolling(s));
            same("direct " + s, want, countGoodSubstrings(s));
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
