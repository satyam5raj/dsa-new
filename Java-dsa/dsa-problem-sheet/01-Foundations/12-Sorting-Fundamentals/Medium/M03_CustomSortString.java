/*
 * ============================================================================
 *  MEDIUM 03 : CUSTOM SORT STRING                             LeetCode #791
 *  https://leetcode.com/problems/custom-sort-string/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java M03_CustomSortString.java
 * ============================================================================
 *
 *  PROBLEM
 *    `order` has unique letters. Permute s so letters appear in order's sequence;
 *    letters not in order may go anywhere. (Any valid answer is accepted.)
 *      order = "cba", s = "abcd" -> "cbad"
 *
 *  HOW TO THINK ABOUT IT
 *    Same as LC 1122 with letters: count s, emit letters in `order` by count,
 *    then append the rest.
 *
 *      counts of "abcd": a1 b1 c1 d1
 *      order c, b, a -> "cba"   then leftovers "d"   -> "cbad"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: sort chars with a comparator using order.indexOf -> O(n log n · 26).
 *    2. Rank array rank[c] -> O(n log n).
 *    3. Counting -> O(n + |order|). No sort needed at all.
 *
 *  APPROACH 1 · BRUTE FORCE — comparator with indexOf     Time O(n log n · 26)  Space O(n)
 *  APPROACH 2 · RANK ARRAY COMPARATOR                     Time O(n log n)       Space O(n)
 *  APPROACH 3 · COUNTING (best)                           Time O(n + 26)        Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Only 26 possible keys exist, so counting places every character directly.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Sort characters by their index in order (letters not in order last)."
 *    Rank:  "Precompute rank[c] once so each comparison is O(1)."
 *    Count: "Count characters of s, write each letter of order as many times as it
 *            appears, then the remaining letters. O(n)."
 *
 *  EDGE CASES   s has no letters from order; order covers all of s.
 * ============================================================================
 */

import java.util.*;

public class M03_CustomSortString {

    static String customSortBrute(String order, String s) {
        Character[] c = s.chars().mapToObj(x -> (char) x).toArray(Character[]::new);
        Arrays.sort(c, Comparator.comparingInt(ch -> { int i = order.indexOf(ch); return i < 0 ? 26 : i; }));
        StringBuilder sb = new StringBuilder();
        for (char ch : c) sb.append(ch);
        return sb.toString();
    }

    static String customSortRank(String order, String s) {
        int[] rank = new int[26];
        Arrays.fill(rank, 26);
        for (int i = 0; i < order.length(); i++) rank[order.charAt(i) - 'a'] = i;
        Character[] c = s.chars().mapToObj(x -> (char) x).toArray(Character[]::new);
        Arrays.sort(c, Comparator.comparingInt(ch -> rank[ch - 'a']));
        StringBuilder sb = new StringBuilder();
        for (char ch : c) sb.append(ch);
        return sb.toString();
    }

    static String customSortString(String order, String s) {
        int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        StringBuilder sb = new StringBuilder();
        for (char c : order.toCharArray()) while (cnt[c - 'a']-- > 0) sb.append(c);
        for (int i = 0; i < 26; i++) while (cnt[i]-- > 0) sb.append((char) ('a' + i));
        return sb.toString();
    }

    /** Any valid answer: same multiset, and letters from `order` appear in order's sequence. */
    static boolean valid(String order, String s, String out) {
        char[] a = s.toCharArray(), b = out.toCharArray();
        Arrays.sort(a); Arrays.sort(b);
        if (!Arrays.equals(a, b)) return false;
        int last = -1;
        for (char c : out.toCharArray()) {
            int i = order.indexOf(c);
            if (i < 0) continue;
            if (i < last) return false;
            last = i;
        }
        return true;
    }

    public static void main(String[] args) {
        check("cba / abcd", "cbad", customSortString("cba", "abcd"));
        check("bcafg / abcd", "bcad", customSortString("bcafg", "abcd"));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            List<Character> letters = new ArrayList<>(List.of('a', 'b', 'c', 'd', 'e'));
            Collections.shuffle(letters, r);
            StringBuilder ob = new StringBuilder();
            for (int i = 0; i < 1 + r.nextInt(4); i++) ob.append(letters.get(i));
            String order = ob.toString(), s = randString(r, r.nextInt(10), "abcdef");
            same("brute valid", true, valid(order, s, customSortBrute(order, s)));
            same("rank valid", true, valid(order, s, customSortRank(order, s)));
            same("count valid " + order + "/" + s, true, valid(order, s, customSortString(order, s)));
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
