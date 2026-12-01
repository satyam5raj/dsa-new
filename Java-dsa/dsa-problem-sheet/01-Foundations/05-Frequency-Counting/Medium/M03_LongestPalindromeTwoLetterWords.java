/*
 * ============================================================================
 *  MEDIUM 03 : LONGEST PALINDROME BY CONCATENATING TWO LETTER WORDS   LC #2131
 *  https://leetcode.com/problems/longest-palindrome-by-concatenating-two-letter-words/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java M03_LongestPalindromeTwoLetterWords.java
 * ============================================================================
 *
 *  PROBLEM
 *    Every word has 2 letters. Pick some words (each at most once) and order them
 *    to form the longest palindrome. Return its length.
 *      ["lc","cl","gg"] -> 6  ("lcggcl")      ["ab","ty","yt","lc","cl","ab"] -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    A palindrome made of 2-letter blocks is mirrored block by block:
 *
 *        lc  gg  cl         "lc" on the left needs "cl" on the right
 *        └─ mirror ─┘       "gg" is its own mirror -> can sit in the CENTRE
 *
 *    - "ab" pairs with "ba": each pair adds 4 letters.
 *    - "aa" pairs with another "aa": adds 4. One leftover "aa" may go in the
 *      middle for +2 (only ONE centre).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each word, search the remaining list for its reverse and
 *       remove both -> O(n^2).
 *    2. Count map: pairs = min(count[ab], count[ba]); for doubles, count/2 pairs
 *       and remember if any odd count exists (centre).
 *    3. 26x26 int array instead of a map.
 *
 *  APPROACH 1 · BRUTE FORCE — search & remove reverse in a list   Time O(n^2)  Space O(n)
 *  APPROACH 2 · HASHMAP COUNTS                                     Time O(n)    Space O(n)
 *  APPROACH 3 · 26x26 COUNT ARRAY (best)                           Time O(n + 26^2) Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute searches for each partner. Counting groups identical words, so
 *    the number of pairs is a min() of two counts.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each word I look for its reverse among unused words; a match adds 4.
 *            Then one unused double word can be the centre. O(n^2)."
 *    Map:   "Count words. Each non-double word xy pairs min(cnt[xy], cnt[yx]) times.
 *            A double word xx pairs cnt/2 times; if any double has an odd count, +2
 *            for the centre."
 *    Array: "Same with a 26×26 int array indexed by the two letters: no hashing."
 *
 *  EDGE CASES   only doubles ["aa","aa","aa"] -> 6; no pairs -> maybe 2 or 0.
 * ============================================================================
 */

import java.util.*;

public class M03_LongestPalindromeTwoLetterWords {

    // APPROACH 1: search & remove the reverse in a list
    static int longestPalindromeBrute(String[] words) {
        List<String> left = new ArrayList<>(Arrays.asList(words));
        int len = 0;
        for (int i = 0; i < left.size(); i++) {
            String w = left.get(i), rev = new StringBuilder(w).reverse().toString();
            for (int j = i + 1; j < left.size(); j++)
                if (left.get(j).equals(rev)) { left.remove(j); left.remove(i); i--; len += 4; break; }
        }
        for (String w : left) if (w.charAt(0) == w.charAt(1)) { len += 2; break; }   // one centre
        return len;
    }

    // APPROACH 2: HashMap counts
    static int longestPalindromeMap(String[] words) {
        Map<String, Integer> cnt = new HashMap<>();
        for (String w : words) cnt.merge(w, 1, Integer::sum);
        int len = 0;
        boolean centre = false;
        for (var e : cnt.entrySet()) {
            String w = e.getKey();
            int c = e.getValue();
            if (w.charAt(0) == w.charAt(1)) {
                len += c / 2 * 4;
                if (c % 2 == 1) centre = true;
            } else if (w.charAt(0) < w.charAt(1)) {          // count each pair once
                String rev = "" + w.charAt(1) + w.charAt(0);
                len += Math.min(c, cnt.getOrDefault(rev, 0)) * 4;
            }
        }
        return len + (centre ? 2 : 0);
    }

    // APPROACH 3: 26x26 array
    static int longestPalindrome(String[] words) {
        int[][] cnt = new int[26][26];
        for (String w : words) cnt[w.charAt(0) - 'a'][w.charAt(1) - 'a']++;
        int len = 0;
        boolean centre = false;
        for (int a = 0; a < 26; a++) {
            len += cnt[a][a] / 2 * 4;
            if (cnt[a][a] % 2 == 1) centre = true;
            for (int b = a + 1; b < 26; b++) len += Math.min(cnt[a][b], cnt[b][a]) * 4;
        }
        return len + (centre ? 2 : 0);
    }

    public static void main(String[] args) {
        check("[lc,cl,gg]", 6, longestPalindrome(new String[]{"lc", "cl", "gg"}));
        check("[ab,ty,yt,lc,cl,ab]", 8, longestPalindrome(new String[]{"ab", "ty", "yt", "lc", "cl", "ab"}));
        check("[cc,ll,xx]", 2, longestPalindrome(new String[]{"cc", "ll", "xx"}));
        check("[aa,aa,aa]", 6, longestPalindrome(new String[]{"aa", "aa", "aa"}));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            String[] w = new String[1 + r.nextInt(8)];
            for (int i = 0; i < w.length; i++) w[i] = randString(r, 2, "abc");
            int want = longestPalindromeBrute(w);
            same("map " + Arrays.toString(w), want, longestPalindromeMap(w));
            same("array " + Arrays.toString(w), want, longestPalindrome(w));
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
