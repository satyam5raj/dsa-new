/*
 * ============================================================================
 *  MEDIUM 01 : SINGLE NUMBER II                               LeetCode #137
 *  https://leetcode.com/problems/single-number-ii/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java M01_SingleNumberII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Every element appears THREE times except one (appears once). Find it, O(n) time, O(1) space.
 *      [2,2,3,2] -> 3      [0,1,0,1,0,1,99] -> 99
 *
 *  HOW TO THINK ABOUT IT
 *    XOR no longer cancels triples. Per bit position, count the 1s: triples contribute multiples of 3, so
 *    count % 3 is the single number's bit.
 *    State machine version: per bit, track the count mod 3 in two bit-vectors (ones, twos):
 *        ones = (ones ^ x) & ~twos;   twos = (twos ^ x) & ~ones
 *    After all numbers, `ones` holds the bits seen 1 (mod 3) times = the answer.
 *
 *  APPROACH 1 · HASH MAP COUNTS                          Time O(n)  Space O(n)
 *  APPROACH 2 · COUNT EACH BIT MOD 3                     Time O(32n)  Space O(1)
 *  APPROACH 3 · ones/twos STATE MACHINE (best)           Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Look at one bit: the tripled numbers add a multiple of three ones there, so the remainder mod 3 is the
 *     answer's bit. The ones/twos trick is that same mod-3 counter for all 32 bits in parallel."
 *
 *  EDGE CASES   negative single number (bit 31 handled by the per-bit loop too).
 * ============================================================================
 */

import java.util.*;

public class M01_SingleNumberII {

    static int viaMap(int[] a) { Map<Integer, Integer> c = new HashMap<>(); for (int x : a) c.merge(x, 1, Integer::sum); for (var e : c.entrySet()) if (e.getValue() == 1) return e.getKey(); return 0; }

    static int bitCount(int[] a) { int res = 0; for (int b = 0; b < 32; b++) { int cnt = 0; for (int x : a) cnt += x >>> b & 1; if (cnt % 3 == 1) res |= 1 << b; } return res; }

    static int singleNumber(int[] nums) {
        int ones = 0, twos = 0;
        for (int x : nums) { ones = (ones ^ x) & ~twos; twos = (twos ^ x) & ~ones; }
        return ones;
    }

    public static void main(String[] args) {
        check("example 1", 3, singleNumber(new int[]{2, 2, 3, 2}));
        check("example 2", 99, singleNumber(new int[]{0, 1, 0, 1, 0, 1, 99}));
        Random r = new Random(562);
        for (int t = 0; t < 300; t++) {
            List<Integer> l = new ArrayList<>(); Set<Integer> used = new HashSet<>(); int single = r.nextInt() ; used.add(single); l.add(single);
            for (int k = r.nextInt(6); k > 0; k--) { int v = r.nextInt(); if (used.add(v)) { l.add(v); l.add(v); l.add(v); } }
            Collections.shuffle(l, r); int[] a = l.stream().mapToInt(Integer::intValue).toArray();
            same("map", single, viaMap(a)); same("bits", single, bitCount(a)); same("ones/twos", single, singleNumber(a));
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
