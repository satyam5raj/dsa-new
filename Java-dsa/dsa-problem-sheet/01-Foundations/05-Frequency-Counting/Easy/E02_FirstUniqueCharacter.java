/*
 * ============================================================================
 *  EASY 02 : FIRST UNIQUE CHARACTER IN A STRING               LeetCode #387
 *  https://leetcode.com/problems/first-unique-character-in-a-string/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java E02_FirstUniqueCharacter.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the index of the first character that appears exactly once, else -1.
 *      "leetcode" -> 0      "loveleetcode" -> 2      "aabb" -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Two passes: count everything, then walk in ORIGINAL order and return the
 *    first index whose count is 1.
 *
 *      "loveleetcode"   counts: l2 o2 v1 e4 t1 c1 d1
 *       0123...         i=0 'l'(2) i=1 'o'(2) i=2 'v'(1) -> 2
 *
 *    "Better": store each letter's first index (or -2 if repeated); the answer
 *    is the min over 26 slots — the second pass is over 26, not n.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i, scan the whole string for another s[i].
 *    2. Count + second scan of the string.
 *    3. First-index array: second loop is only 26 steps (good for huge strings
 *       or streams).
 *
 *  APPROACH 1 · BRUTE FORCE — rescan per index            Time O(n^2)  Space O(1)
 *  APPROACH 2 · COUNT, THEN SCAN THE STRING               Time O(n)    Space O(26)
 *  APPROACH 3 · FIRST-INDEX ARRAY, SCAN 26 SLOTS          Time O(n)    Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Counting once replaces n rescans. Approach 3 reads the long string only
 *    once, which matters when the input is a stream.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each character check if it occurs elsewhere: O(n^2)."
 *    Count: "Count letters in an int[26], then return the first index with count 1:
 *            two passes, O(n)."
 *    Index: "Record each letter's first index, marking repeats; the answer is the
 *            smallest recorded index. One pass over the string plus 26 steps."
 *
 *  EDGE CASES   all repeated -> -1; single char -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_FirstUniqueCharacter {

    // APPROACH 1: rescan for every index
    static int firstUniqBrute(String s) {
        for (int i = 0; i < s.length(); i++) {
            boolean unique = true;
            for (int j = 0; j < s.length() && unique; j++) if (i != j && s.charAt(i) == s.charAt(j)) unique = false;
            if (unique) return i;
        }
        return -1;
    }

    // APPROACH 2: count, then scan the string again
    static int firstUniqChar(String s) {
        int[] cnt = new int[26];
        for (int i = 0; i < s.length(); i++) cnt[s.charAt(i) - 'a']++;
        for (int i = 0; i < s.length(); i++) if (cnt[s.charAt(i) - 'a'] == 1) return i;
        return -1;
    }

    // APPROACH 3: first index per letter (-1 unseen, -2 repeated), then min over 26
    static int firstUniqIndex(String s) {
        int[] first = new int[26];
        Arrays.fill(first, -1);
        for (int i = 0; i < s.length(); i++) {
            int c = s.charAt(i) - 'a';
            first[c] = first[c] == -1 ? i : -2;
        }
        int best = Integer.MAX_VALUE;
        for (int f : first) if (f >= 0) best = Math.min(best, f);
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    public static void main(String[] args) {
        check("leetcode", 0, firstUniqChar("leetcode"));
        check("loveleetcode", 2, firstUniqChar("loveleetcode"));
        check("aabb", -1, firstUniqChar("aabb"));
        check("index version loveleetcode", 2, firstUniqIndex("loveleetcode"));
        Random r = new Random(2);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, 1 + r.nextInt(8), "abcd");
            int want = firstUniqBrute(s);
            same("count " + s, want, firstUniqChar(s));
            same("index " + s, want, firstUniqIndex(s));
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
