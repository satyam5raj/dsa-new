/*
 * ============================================================================
 *  MEDIUM 01 : REPEATED DNA SEQUENCES                         LeetCode #187
 *  https://leetcode.com/problems/repeated-dna-sequences/
 *  Stage 10 · Pattern 114 · Rabin-Karp
 *  Run:  java M01_RepeatedDNA.java
 * ============================================================================
 *
 *  PROBLEM
 *    All 10-letter substrings (over A, C, G, T) that occur more than once. |s| <= 10^5.
 *      "AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT" -> ["AAAAACCCCC","CCCCCAAAAA"]      "AAAAAAAAAAAAA" -> ["AAAAAAAAAA"]
 *
 *  HOW TO THINK ABOUT IT
 *    A set of substrings works but stores 10 chars per window. With 4 letters, a window is exactly 20 bits:
 *    encode A,C,G,T as 0..3 and roll  code = ((code << 2) | c) & ((1 << 20) − 1)  — a PERFECT hash (no
 *    collisions), O(1) per step.
 *
 *  APPROACH 1 · HASH SET OF SUBSTRINGS                   Time O(n · 10)  Space O(n · 10)
 *  APPROACH 2 · 2-BIT ROLLING CODE IN AN int (best)      Time O(n)  Space O(n) ints (or a 2^20 bitset)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Four letters need two bits each, so a 10-letter window fits in 20 bits. Sliding the window is a shift,
 *     an OR and a mask, and the code identifies the window exactly — Rabin–Karp with a collision-free hash."
 *
 *  EDGE CASES   |s| < 10 -> []; report each repeated sequence once.
 * ============================================================================
 */

import java.util.*;

public class M01_RepeatedDNA {

    static List<String> viaSet(String s) { Set<String> seen = new HashSet<>(), rep = new TreeSet<>(); for (int i = 0; i + 10 <= s.length(); i++) { String w = s.substring(i, i + 10); if (!seen.add(w)) rep.add(w); } return new ArrayList<>(rep); }

    static List<String> findRepeatedDnaSequences(String s) {
        int[] code = new int[128]; code['C'] = 1; code['G'] = 2; code['T'] = 3;
        int mask = (1 << 20) - 1, cur = 0;
        byte[] seen = new byte[1 << 20];                                 // 0 = never, 1 = once, 2 = reported
        List<String> out = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) {
            cur = ((cur << 2) | code[s.charAt(i)]) & mask;
            if (i < 9) continue;
            if (seen[cur] == 1) out.add(s.substring(i - 9, i + 1));
            if (seen[cur] < 2) seen[cur]++;
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of("AAAAACCCCC", "CCCCCAAAAA"), sorted(findRepeatedDnaSequences("AAAAACCCCCAAAAACCCCCCAAAAAGGGTTT")));
        check("example 2", List.of("AAAAAAAAAA"), findRepeatedDnaSequences("AAAAAAAAAAAAA"));
        Random r = new Random(598);
        for (int t = 0; t < 300; t++) { String s = randString(r, r.nextInt(60), "AACGT"); same("random", viaSet(s), sorted(findRepeatedDnaSequences(s))); }
        summary();
    }
    static List<String> sorted(List<String> l) { List<String> c = new ArrayList<>(l); Collections.sort(c); return c; }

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
