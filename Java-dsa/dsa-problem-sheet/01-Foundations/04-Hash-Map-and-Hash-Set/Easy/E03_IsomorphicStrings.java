/*
 * ============================================================================
 *  EASY 03 : ISOMORPHIC STRINGS                               LeetCode #205
 *  https://leetcode.com/problems/isomorphic-strings/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java E03_IsomorphicStrings.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can s be turned into t by consistently replacing characters, where two
 *    different characters may NOT map to the same character?
 *      "egg","add" -> true      "foo","bar" -> false      "badc","baba" -> false
 *
 *  HOW TO THINK ABOUT IT
 *    The mapping must be ONE-TO-ONE (a bijection), so check both directions:
 *
 *      s:  b  a  d  c        b→b  a→a  d→b ✗  'b' already comes from 'b'
 *      t:  b  a  b  a        one map alone would accept d→b — need t→s too
 *
 *    Neat equivalent: s[i] and t[i] must have the same "last seen position".
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for every pair (i, j): s[i]==s[j] must equal t[i]==t[j]. O(n^2).
 *    2. Two maps s->t and t->s; a conflict in either is false.
 *    3. Arrays of size 256 storing last-seen index + 1, compare per position.
 *
 *  APPROACH 1 · BRUTE FORCE — compare all pairs            Time O(n^2)  Space O(1)
 *  APPROACH 2 · TWO HASHMAPS                               Time O(n)    Space O(k)
 *  APPROACH 3 · LAST-SEEN INDEX ARRAYS (best)              Time O(n)    Space O(256)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The pairwise check re-compares everything. Maps remember each decision once.
 *    Fixed-size arrays avoid boxing and hashing for a small alphabet.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Two positions must be equal in s exactly when they're equal in t;
 *             checking all pairs is O(n^2)."
 *    Maps:   "I keep s→t and t→s maps. If a character already maps somewhere else,
 *             in either direction, it's false: O(n)."
 *    Arrays: "Equivalently, s[i] and t[i] must have been last seen at the same
 *             index. I store last index + 1 in two int[256] arrays: O(n), no boxing."
 *
 *  EDGE CASES   single char; all same characters; lengths equal by constraint.
 * ============================================================================
 */

import java.util.*;

public class E03_IsomorphicStrings {

    // APPROACH 1: equality pattern must match for every pair
    static boolean isIsomorphicBrute(String s, String t) {
        for (int i = 0; i < s.length(); i++)
            for (int j = i + 1; j < s.length(); j++)
                if ((s.charAt(i) == s.charAt(j)) != (t.charAt(i) == t.charAt(j))) return false;
        return true;
    }

    // APPROACH 2: two maps (forward and backward)
    static boolean isIsomorphicMaps(String s, String t) {
        Map<Character, Character> st = new HashMap<>(), ts = new HashMap<>();
        for (int i = 0; i < s.length(); i++) {
            char a = s.charAt(i), b = t.charAt(i);
            if (st.containsKey(a) && st.get(a) != b) return false;
            if (ts.containsKey(b) && ts.get(b) != a) return false;
            st.put(a, b); ts.put(b, a);
        }
        return true;
    }

    // APPROACH 3: last-seen index arrays
    static boolean isIsomorphic(String s, String t) {
        int[] lastS = new int[256], lastT = new int[256];    // 0 = never seen
        for (int i = 0; i < s.length(); i++) {
            char a = s.charAt(i), b = t.charAt(i);
            if (lastS[a] != lastT[b]) return false;
            lastS[a] = lastT[b] = i + 1;
        }
        return true;
    }

    public static void main(String[] args) {
        check("egg add", true, isIsomorphic("egg", "add"));
        check("foo bar", false, isIsomorphic("foo", "bar"));
        check("paper title", true, isIsomorphic("paper", "title"));
        check("badc baba (needs both directions)", false, isIsomorphic("badc", "baba"));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(7);
            String s = randString(r, n, "abc"), u = randString(r, n, "xyz");
            boolean want = isIsomorphicBrute(s, u);
            same("maps " + s + " " + u, want, isIsomorphicMaps(s, u));
            same("arrays " + s + " " + u, want, isIsomorphic(s, u));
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
