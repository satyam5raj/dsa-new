/*
 * ============================================================================
 *  EASY 03 : SORT ARRAY BY PARITY II                          LeetCode #922
 *  https://leetcode.com/problems/sort-array-by-parity-ii/
 *  Stage 3 · Pattern 25 · Quick Sort (Partitioning)
 *  Run:  java E03_SortArrayByParityII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Half the numbers are even, half odd. Rearrange so even numbers sit at even
 *    indexes and odd numbers at odd indexes (any valid answer).
 *      [4,2,5,7] -> e.g. [4,5,2,7]
 *
 *  HOW TO THINK ABOUT IT
 *    Misplaced elements come in PAIRS: an odd value at an even index implies an even
 *    value at some odd index. Walk an even pointer i and an odd pointer j; when both
 *    point at misplaced values, swap them:
 *
 *      [4 2 5 7]
 *       i=0: 4 ok -> i=2: 5 is odd at even index (misplaced)
 *       j=1: 2 is even at odd index (misplaced) -> swap -> [4 5 2 7]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: split into evens and odds, interleave into a new array -> O(n) space.
 *    2. Two pointers stepping by 2, swapping mismatched pairs -> O(n), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — split + interleave          Time O(n)  Space O(n)
 *  APPROACH 2 · EVEN/ODD POINTERS SWAPPING (best)         Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every swap fixes two positions, and the counts guarantee a partner always
 *    exists, so a single pass in place is enough.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Split: "Put evens and odds in two lists and write them back alternately."
 *    Swap:  "i visits even indexes, j odd ones. For each even index holding an odd value, I
 *            advance j to an odd index holding an even value and swap them. O(n), O(1)."
 *
 *  EDGE CASES   already arranged; n = 2.
 * ============================================================================
 */

import java.util.*;

public class E03_SortArrayByParityII {

    static boolean valid(int[] orig, int[] out) {
        int[] a = orig.clone(), b = out.clone();
        Arrays.sort(a); Arrays.sort(b);
        if (!Arrays.equals(a, b)) return false;
        for (int i = 0; i < out.length; i++) if (out[i] % 2 != i % 2) return false;
        return true;
    }

    static int[] paritySplit(int[] a) {
        int[] out = new int[a.length];
        int e = 0, o = 1;
        for (int x : a) { if (x % 2 == 0) { out[e] = x; e += 2; } else { out[o] = x; o += 2; } }
        return out;
    }

    static int[] sortArrayByParityII(int[] nums) {
        int[] a = nums.clone();
        for (int i = 0, j = 1; i < a.length; i += 2) {
            if (a[i] % 2 == 0) continue;                     // even index already fine
            while (a[j] % 2 == 1) j += 2;                     // find an even value at an odd index
            int t = a[i]; a[i] = a[j]; a[j] = t;
        }
        return a;
    }

    public static void main(String[] args) {
        int[] ex = {4, 2, 5, 7};
        check("[4,2,5,7] valid", true, valid(ex, sortArrayByParityII(ex)));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int half = 1 + r.nextInt(5);
            List<Integer> v = new ArrayList<>();
            for (int k = 0; k < half; k++) { v.add(2 * r.nextInt(10)); v.add(2 * r.nextInt(10) + 1); }
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            same("split", true, valid(a, paritySplit(a)));
            same("swap " + Arrays.toString(a), true, valid(a, sortArrayByParityII(a)));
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
