/*
 * ============================================================================
 *  MEDIUM 04 : PARTITION LABELS                               LeetCode #763
 *  https://leetcode.com/problems/partition-labels/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java M04_PartitionLabels.java
 * ============================================================================
 *
 *  PROBLEM
 *    Split s into as many parts as possible so each letter appears in at most one part.
 *    Return the part sizes.
 *      "ababcbacadefegdehijhklij" -> [9,7,8]
 *
 *  HOW TO THINK ABOUT IT
 *    Each letter occupies the interval [first occurrence, last occurrence]. A part must
 *    contain a letter's whole interval -> the parts are the MERGED intervals.
 *    Without building intervals: sweep i, keep end = max(last[s[i]]); when i == end, the
 *    current part closes.
 *        a: [0,8], b: [1,5], c: [4,7] ... merged -> [0,8] size 9
 *
 *  APPROACH 1 · BUILD LETTER INTERVALS + MERGE           Time O(n + 26 log 26)
 *  APPROACH 2 · LAST-OCCURRENCE GREEDY SWEEP (best)      Time O(n)  Space O(26)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Merge: "Each letter's first-to-last span is an interval; merge overlaps; the sizes are the
 *            answer."
 *    Sweep: "Record each letter's last index. Walk the string extending the current part's end to
 *            the farthest last index seen; when I reach that end, cut."
 *
 *  EDGE CASES   all same letter -> [n]; all distinct -> all 1s.
 * ============================================================================
 */

import java.util.*;

public class M04_PartitionLabels {

    static List<Integer> viaMerge(String s) {
        int[] first = new int[26], last = new int[26];
        Arrays.fill(first, -1);
        for (int i = 0; i < s.length(); i++) { int c = s.charAt(i) - 'a'; if (first[c] < 0) first[c] = i; last[c] = i; }
        List<int[]> iv = new ArrayList<>();
        for (int c = 0; c < 26; c++) if (first[c] >= 0) iv.add(new int[]{first[c], last[c]});
        iv.sort((a, b) -> a[0] - b[0]);
        List<int[]> merged = new ArrayList<>();
        for (int[] x : iv) {
            if (merged.isEmpty() || merged.get(merged.size() - 1)[1] < x[0]) merged.add(x.clone());
            else merged.get(merged.size() - 1)[1] = Math.max(merged.get(merged.size() - 1)[1], x[1]);
        }
        List<Integer> res = new ArrayList<>();
        for (int[] m : merged) res.add(m[1] - m[0] + 1);
        return res;
    }

    static List<Integer> partitionLabels(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;
        List<Integer> res = new ArrayList<>();
        for (int i = 0, start = 0, end = 0; i < s.length(); i++) {
            end = Math.max(end, last[s.charAt(i) - 'a']);
            if (i == end) { res.add(end - start + 1); start = i + 1; }
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(9, 7, 8), partitionLabels("ababcbacadefegdehijhklij"));
        check("example 2", List.of(10), partitionLabels("eccbbbbdec"));
        Random r = new Random(175);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(20), "abcdefg"); same("random", viaMerge(s), partitionLabels(s)); }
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
