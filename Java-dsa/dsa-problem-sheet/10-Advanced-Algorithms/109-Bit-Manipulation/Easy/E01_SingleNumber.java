/*
 * ============================================================================
 *  EASY 01 : SINGLE NUMBER                                    LeetCode #136
 *  https://leetcode.com/problems/single-number/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java E01_SingleNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Every element appears twice except one. Find it in O(n) time, O(1) extra space.
 *      [2,2,1] -> 1      [4,1,2,1,2] -> 4      [1] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    x ^ x = 0 and x ^ 0 = x, and XOR is commutative/associative — so XOR-ing everything cancels each pair
 *    regardless of order and leaves the single number.
 *
 *  APPROACH 1 · HASH MAP COUNTS                          Time O(n)  Space O(n)
 *  APPROACH 2 · SORT, CHECK PAIRS                        Time O(n log n)
 *  APPROACH 3 · XOR EVERYTHING (best)                    Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "XOR is its own inverse and order doesn't matter, so every duplicate pair cancels to zero and what's
 *     left is the unique element."
 *
 *  EDGE CASES   negative numbers (XOR works on the two's-complement bits); single element.
 * ============================================================================
 */

import java.util.*;

public class E01_SingleNumber {

    static int viaMap(int[] a) { Map<Integer, Integer> c = new HashMap<>(); for (int x : a) c.merge(x, 1, Integer::sum); for (var e : c.entrySet()) if (e.getValue() == 1) return e.getKey(); return -1; }
    static int viaSort(int[] a) { int[] b = a.clone(); Arrays.sort(b); for (int i = 0; i < b.length; i += 2) if (i + 1 == b.length || b[i] != b[i + 1]) return b[i]; return -1; }

    static int singleNumber(int[] nums) { int x = 0; for (int v : nums) x ^= v; return x; }

    public static void main(String[] args) {
        check("example 1", 1, singleNumber(new int[]{2, 2, 1}));
        check("example 2", 4, singleNumber(new int[]{4, 1, 2, 1, 2}));
        check("example 3", 1, singleNumber(new int[]{1}));
        Random r = new Random(558);
        for (int t = 0; t < 300; t++) {
            int k = r.nextInt(8); List<Integer> l = new ArrayList<>(); Set<Integer> used = new HashSet<>();
            int single = r.nextInt(201) - 100; used.add(single); l.add(single);
            while (l.size() < 2 * k + 1) { int v = r.nextInt(201) - 100; if (used.add(v)) { l.add(v); l.add(v); } }
            Collections.shuffle(l, r); int[] a = l.stream().mapToInt(Integer::intValue).toArray();
            same("map", single, viaMap(a)); same("sort", single, viaSort(a)); same("xor", single, singleNumber(a));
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
