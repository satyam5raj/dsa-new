/*
 * ============================================================================
 *  MEDIUM 02 : SINGLE NUMBER III                              LeetCode #260
 *  https://leetcode.com/problems/single-number-iii/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java M02_SingleNumberIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Exactly two elements appear once, all others twice. Return the two (any order). O(n), O(1) space.
 *      [1,2,1,3,2,5] -> [3,5]      [-1,0] -> [-1,0]      [0,1] -> [1,0]
 *
 *  HOW TO THINK ABOUT IT
 *    XOR of everything = a ^ b (pairs cancel), which is non-zero since a != b. Any set bit of a ^ b is a bit
 *    where a and b differ — take the lowest: low = x & −x. Split all numbers by that bit; each group
 *    contains exactly one of a, b plus whole pairs -> XOR each group.
 *
 *  APPROACH 1 · HASH MAP COUNTS                          Time O(n)  Space O(n)
 *  APPROACH 2 · XOR + LOWEST-SET-BIT SPLIT (best)        Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "XOR-ing everything gives a ^ b. A set bit there separates a from b, and pairs always fall into the
 *     same side, so XOR-ing each side recovers one single number each."
 *
 *  EDGE CASES   x & −x with Integer.MIN_VALUE works (it is its own lowest bit).
 * ============================================================================
 */

import java.util.*;

public class M02_SingleNumberIII {

    static int[] viaMap(int[] a) { Map<Integer, Integer> c = new HashMap<>(); for (int x : a) c.merge(x, 1, Integer::sum); return c.entrySet().stream().filter(e -> e.getValue() == 1).mapToInt(Map.Entry::getKey).sorted().toArray(); }

    static int[] singleNumber(int[] nums) {
        int x = 0; for (int v : nums) x ^= v;
        int low = x & -x, a = 0;
        for (int v : nums) if ((v & low) != 0) a ^= v;
        return new int[]{a, x ^ a};
    }

    public static void main(String[] args) {
        check("example 1", "[3, 5]", sorted(singleNumber(new int[]{1, 2, 1, 3, 2, 5})));
        check("example 2", "[-1, 0]", sorted(singleNumber(new int[]{-1, 0})));
        check("example 3", "[0, 1]", sorted(singleNumber(new int[]{0, 1})));
        Random r = new Random(563);
        for (int t = 0; t < 300; t++) {
            List<Integer> l = new ArrayList<>(); Set<Integer> used = new HashSet<>();
            while (l.size() < 2) { int v = r.nextInt(); if (used.add(v)) l.add(v); }
            for (int k = r.nextInt(6); k > 0; k--) { int v = r.nextInt(); if (used.add(v)) { l.add(v); l.add(v); } }
            Collections.shuffle(l, r); int[] a = l.stream().mapToInt(Integer::intValue).toArray();
            same("random", Arrays.toString(viaMap(a)), sorted(singleNumber(a)));
        }
        summary();
    }
    static String sorted(int[] a) { int[] b = a.clone(); Arrays.sort(b); return Arrays.toString(b); }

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
