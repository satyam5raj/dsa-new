/*
 * ============================================================================
 *  MEDIUM 03 : SORT CHARACTERS BY FREQUENCY                   LeetCode #451
 *  https://leetcode.com/problems/sort-characters-by-frequency/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java M03_SortCharactersByFrequency.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort characters by decreasing frequency (ties in any order; equal characters
 *    must be grouped).   "tree" -> "eert" or "eetr"      "Aabb" -> "bbAa" or "bbaA"
 *
 *  HOW TO THINK ABOUT IT
 *    Two counting steps:
 *      1. count each character (128 ASCII slots),
 *      2. order characters by count — counts are at most n, so bucket them:
 *         bucket[f] = characters that appear f times; read f from n down.
 *
 *      "tree"  counts: t1 r1 e2   buckets: 2→[e], 1→[t,r]   -> "ee" + "t" + "r"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: sort the characters with a comparator on (count desc, char) -> O(n log n).
 *    2. Count + sort the ≤ 128 distinct characters by count -> O(n + 128 log 128).
 *    3. Count + bucket by frequency -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — sort all characters         Time O(n log n)            Space O(n)
 *  APPROACH 2 · COUNT, SORT DISTINCT CHARS                Time O(n + σ log σ)        Space O(n)
 *  APPROACH 3 · COUNT, BUCKET BY FREQUENCY (best)         Time O(n + σ)              Space O(n)
 *       (σ = alphabet size = 128)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We never sort n characters, only at most 128 distinct ones, and with buckets
 *    not even that.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Sort the char array by (frequency desc, char) — n log n comparisons."
 *    Sort σ: "Count first, then sort just the distinct characters by count and build."
 *    Bucket: "Frequencies range from 1 to n, so bucket characters by frequency and emit from
 *             the highest bucket down, repeating each char its frequency. O(n)."
 *
 *  EDGE CASES   upper vs lower case are different; digits; one character.
 * ============================================================================
 */

import java.util.*;

public class M03_SortCharactersByFrequency {

    static String frequencySortBrute(String s) {
        int[] cnt = new int[128];
        for (char c : s.toCharArray()) cnt[c]++;
        Character[] a = s.chars().mapToObj(c -> (char) c).toArray(Character[]::new);
        Arrays.sort(a, (x, y) -> cnt[y] != cnt[x] ? cnt[y] - cnt[x] : x - y);
        StringBuilder sb = new StringBuilder();
        for (char c : a) sb.append(c);
        return sb.toString();
    }

    static String frequencySortDistinct(String s) {
        int[] cnt = new int[128];
        for (char c : s.toCharArray()) cnt[c]++;
        List<Character> chars = new ArrayList<>();
        for (int c = 0; c < 128; c++) if (cnt[c] > 0) chars.add((char) c);
        chars.sort((x, y) -> cnt[y] != cnt[x] ? cnt[y] - cnt[x] : x - y);
        StringBuilder sb = new StringBuilder();
        for (char c : chars) sb.append(String.valueOf(c).repeat(cnt[c]));
        return sb.toString();
    }

    static String frequencySort(String s) {
        int[] cnt = new int[128];
        for (char c : s.toCharArray()) cnt[c]++;
        List<List<Character>> bucket = new ArrayList<>();
        for (int f = 0; f <= s.length(); f++) bucket.add(new ArrayList<>());
        for (int c = 0; c < 128; c++) if (cnt[c] > 0) bucket.get(cnt[c]).add((char) c);
        StringBuilder sb = new StringBuilder();
        for (int f = s.length(); f >= 1; f--)
            for (char c : bucket.get(f)) sb.append(String.valueOf(c).repeat(f));
        return sb.toString();
    }

    /** Valid = same multiset, equal chars grouped, group sizes non-increasing. */
    static boolean valid(String in, String out) {
        char[] a = in.toCharArray(), b = out.toCharArray();
        Arrays.sort(a); Arrays.sort(b);
        if (!Arrays.equals(a, b)) return false;
        Set<Character> done = new HashSet<>();
        int prev = Integer.MAX_VALUE;
        for (int i = 0; i < out.length(); ) {
            char c = out.charAt(i);
            int j = i;
            while (j < out.length() && out.charAt(j) == c) j++;
            if (!done.add(c) || j - i > prev) return false;
            prev = j - i;
            i = j;
        }
        return true;
    }

    public static void main(String[] args) {
        check("tree valid", true, valid("tree", frequencySort("tree")));
        check("cccaaa valid", true, valid("cccaaa", frequencySort("cccaaa")));
        check("Aabb valid", true, valid("Aabb", frequencySort("Aabb")));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, 1 + r.nextInt(12), "aAb1 ");
            same("brute " + s, true, valid(s, frequencySortBrute(s)));
            same("distinct " + s, true, valid(s, frequencySortDistinct(s)));
            same("bucket " + s, true, valid(s, frequencySort(s)));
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
