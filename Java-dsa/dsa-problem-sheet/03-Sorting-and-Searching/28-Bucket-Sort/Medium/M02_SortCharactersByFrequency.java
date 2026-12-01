/*
 * ============================================================================
 *  MEDIUM 02 : SORT CHARACTERS BY FREQUENCY  (bucket view)    LeetCode #451
 *  https://leetcode.com/problems/sort-characters-by-frequency/
 *  Stage 3 · Pattern 28 · Bucket Sort
 *  Run:  java M02_SortCharactersByFrequency.java
 *  Full write-up: 27-Counting-Sort/Medium/M03_SortCharactersByFrequency.java
 * ============================================================================
 *
 *  WHY BUCKETS
 *    Character counts are in 1..n: bucket[count] holds the characters with that count;
 *    reading buckets from n down emits the most frequent characters first.
 *
 *  APPROACH 1 · BRUTE FORCE — sort all chars by count     Time O(n log n)
 *  APPROACH 2 · COUNT + FREQUENCY BUCKETS (best)          Time O(n + 128)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Count characters, drop each character into bucket[count], then build the string from
 *     the highest bucket down, repeating each character count times."
 * ============================================================================
 */

import java.util.*;

public class M02_SortCharactersByFrequency {

    static String frequencySortBrute(String s) {
        int[] cnt = new int[128];
        for (char c : s.toCharArray()) cnt[c]++;
        Character[] a = s.chars().mapToObj(c -> (char) c).toArray(Character[]::new);
        Arrays.sort(a, (x, y) -> cnt[y] != cnt[x] ? cnt[y] - cnt[x] : x - y);
        StringBuilder sb = new StringBuilder();
        for (char c : a) sb.append(c);
        return sb.toString();
    }

    static String frequencySort(String s) {
        int[] cnt = new int[128];
        for (char c : s.toCharArray()) cnt[c]++;
        List<List<Character>> bucket = new ArrayList<>();
        for (int f = 0; f <= s.length(); f++) bucket.add(new ArrayList<>());
        for (int c = 0; c < 128; c++) if (cnt[c] > 0) bucket.get(cnt[c]).add((char) c);
        StringBuilder sb = new StringBuilder();
        for (int f = s.length(); f >= 1; f--) for (char c : bucket.get(f)) sb.append(String.valueOf(c).repeat(f));
        return sb.toString();
    }

    public static void main(String[] args) {
        check("tree", "eert", frequencySort("tree"));        // ties broken by character code here
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(12), "abcA");
            same(s, frequencySortBrute(s), frequencySort(s));   // both break ties by character code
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
