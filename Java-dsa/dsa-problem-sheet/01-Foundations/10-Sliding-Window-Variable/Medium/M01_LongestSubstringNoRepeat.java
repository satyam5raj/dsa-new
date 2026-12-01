/*
 * ============================================================================
 *  MEDIUM 01 : LONGEST SUBSTRING WITHOUT REPEATING CHARACTERS   LeetCode #3
 *  https://leetcode.com/problems/longest-substring-without-repeating-characters/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java M01_LongestSubstringNoRepeat.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the longest substring with all distinct characters.
 *      "abcabcbb" -> 3 ("abc")     "bbbbb" -> 1     "pwwkew" -> 3 ("wke")
 *
 *  HOW TO THINK ABOUT IT
 *    Expand R. If s[R] is already in the window, the window is invalid, and so
 *    is any longer window with the same L -> move L past the previous copy.
 *
 *      p w w k e w
 *      L R           {p,w}
 *      R=2 'w' dup -> L jumps to 2      {w}
 *          L     R   {w,k,e} len 3
 *      R=5 'w' dup (at 2) -> L = 3      {k,e,w} len 3
 *
 *    Store last index of each char: L = max(L, last[c] + 1) — one jump, no loop.
 *    (max() because the old copy may already be left of L.)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every substring, check uniqueness with a set -> O(n^3).
 *    2. Fix L, extend R until a repeat -> O(n^2).
 *    3. Set window: on a repeat, remove from the left until it's gone -> O(n).
 *    4. Last-index array: jump L directly -> O(n) with one step per char.
 *
 *  APPROACH 1 · BRUTE FORCE — check every substring       Time O(n^3)  Space O(k)
 *  APPROACH 2 · EXTEND FROM EACH START                    Time O(n^2)  Space O(k)
 *  APPROACH 3 · SLIDING WINDOW WITH A SET                 Time O(2n)   Space O(k)
 *  APPROACH 4 · LAST-INDEX JUMP (best)                    Time O(n)    Space O(128)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Once [L, R] contains a duplicate, every window [L, R'] with R' > R does too,
 *    so L can move forward permanently. L and R each move at most n times.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every substring for repeats: O(n^3)."
 *    Extend:"From each start, extend until a repeat: O(n^2)."
 *    Set:   "Expand right; when the new char is already in the set, remove chars from the
 *            left until it isn't. Each char enters and leaves once: O(n)."
 *    Jump:  "Remember each char's last index. On a repeat, L jumps to last[c]+1 if that's
 *            further right. The window length R−L+1 is a candidate every step. O(n)."
 *
 *  EDGE CASES   empty string -> 0; all same; spaces and symbols (use 128 slots).
 * ============================================================================
 */

import java.util.*;

public class M01_LongestSubstringNoRepeat {

    static int lengthBrute(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++)
            for (int j = i; j < s.length(); j++) {
                Set<Character> set = new HashSet<>();
                boolean ok = true;
                for (int k = i; k <= j && ok; k++) ok = set.add(s.charAt(k));
                if (ok) best = Math.max(best, j - i + 1);
            }
        return best;
    }

    static int lengthExtend(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            boolean[] seen = new boolean[128];
            for (int j = i; j < s.length() && !seen[s.charAt(j)]; j++) {
                seen[s.charAt(j)] = true;
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    static int lengthSet(String s) {
        Set<Character> win = new HashSet<>();
        int best = 0;
        for (int L = 0, R = 0; R < s.length(); R++) {
            while (win.contains(s.charAt(R))) win.remove(s.charAt(L++));   // shrink until valid
            win.add(s.charAt(R));
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    static int lengthOfLongestSubstring(String s) {
        int[] last = new int[128];
        Arrays.fill(last, -1);
        int best = 0;
        for (int L = 0, R = 0; R < s.length(); R++) {
            char c = s.charAt(R);
            L = Math.max(L, last[c] + 1);        // jump past the previous copy (if it's inside the window)
            last[c] = R;
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        check("abcabcbb", 3, lengthOfLongestSubstring("abcabcbb"));
        check("bbbbb", 1, lengthOfLongestSubstring("bbbbb"));
        check("pwwkew", 3, lengthOfLongestSubstring("pwwkew"));
        check("empty", 0, lengthOfLongestSubstring(""));
        check("abba (old copy left of L)", 2, lengthOfLongestSubstring("abba"));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, r.nextInt(10), "abc d");
            int want = lengthBrute(s);
            same("extend", want, lengthExtend(s));
            same("set", want, lengthSet(s));
            same("jump '" + s + "'", want, lengthOfLongestSubstring(s));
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
