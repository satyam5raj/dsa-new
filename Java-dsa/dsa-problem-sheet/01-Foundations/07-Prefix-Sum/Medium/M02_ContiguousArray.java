/*
 * ============================================================================
 *  MEDIUM 02 : CONTIGUOUS ARRAY                               LeetCode #525
 *  https://leetcode.com/problems/contiguous-array/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java M02_ContiguousArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary array. Return the length of the longest subarray with equal numbers
 *    of 0s and 1s.   [0,1] -> 2    [0,1,0] -> 2    [0,0,1,0,0,0,1,1] -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Turn 0 into -1. "Equal 0s and 1s" becomes "sum == 0". A subarray (l, r] has
 *    sum 0 when pre[r] == pre[l]. For the LONGEST, remember the FIRST index where
 *    each prefix value appeared:
 *
 *      nums     0   0   1   0   0   0   1   1
 *      ±1      -1  -1  +1  -1  -1  -1  +1  +1
 *      prefix 0  -1  -2  -1  -2  -3  -4  -3  -2
 *      index -1   0   1   2   3   4   5   6   7
 *      first: 0→-1, -1→0, -2→1, -3→4, -4→5
 *      i=7 prefix -2, first seen at 1 -> length 6 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all subarrays with running zero/one counts -> O(n^2).
 *    2. Re-encode 0 -> -1 so the condition is "sum 0".
 *    3. Prefix + HashMap of FIRST occurrence (not count, since we want longest).
 *       Seed {0: -1}.
 *    4. Better constant: prefix ranges over [-n, n] -> use an int[2n+1] instead of a map.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · ±1 PREFIX + FIRST-INDEX HASHMAP           Time O(n)    Space O(n)
 *  APPROACH 3 · SAME WITH AN ARRAY OFFSET BY n            Time O(n)    Space O(n), no hashing
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Equal prefix values mark balanced subarrays; storing the earliest occurrence
 *    gives the longest one ending at each index in O(1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every subarray, counting zeros and ones as I extend: O(n^2)."
 *    Map:   "Replace 0 with −1; a balanced subarray has sum 0, which means two equal
 *            prefix sums. I store the first index of each prefix value (prefix 0 at
 *            index −1) and the answer is the largest i − first[prefix]. O(n)."
 *    Array: "The prefix is always between −n and n, so an int array offset by n works
 *            as the map."
 *
 *  EDGE CASES   all zeros -> 0; whole array balanced; length 1.
 * ============================================================================
 */

import java.util.*;

public class M02_ContiguousArray {

    static int findMaxLengthBrute(int[] a) {
        int best = 0;
        for (int l = 0; l < a.length; l++) {
            int zeros = 0, ones = 0;
            for (int r = l; r < a.length; r++) {
                if (a[r] == 0) zeros++; else ones++;
                if (zeros == ones) best = Math.max(best, r - l + 1);
            }
        }
        return best;
    }

    static int findMaxLengthMap(int[] a) {
        Map<Integer, Integer> first = new HashMap<>();
        first.put(0, -1);                                // empty prefix "at index -1"
        int sum = 0, best = 0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] == 1 ? 1 : -1;
            Integer f = first.putIfAbsent(sum, i);       // keep the FIRST index only
            if (f != null) best = Math.max(best, i - f);
        }
        return best;
    }

    static int findMaxLength(int[] a) {
        int n = a.length;
        int[] first = new int[2 * n + 1];
        Arrays.fill(first, -2);                          // -2 = not seen yet
        first[n] = -1;                                   // prefix 0 lives at offset n
        int sum = 0, best = 0;
        for (int i = 0; i < n; i++) {
            sum += a[i] == 1 ? 1 : -1;
            if (first[sum + n] == -2) first[sum + n] = i;
            else best = Math.max(best, i - first[sum + n]);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[0,1]", 2, findMaxLength(new int[]{0, 1}));
        check("[0,1,0]", 2, findMaxLength(new int[]{0, 1, 0}));
        check("[0,0,1,0,0,0,1,1]", 6, findMaxLength(new int[]{0, 0, 1, 0, 0, 0, 1, 1}));
        check("[0,0,0]", 0, findMaxLength(new int[]{0, 0, 0}));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 1);
            int want = findMaxLengthBrute(a);
            same("map " + Arrays.toString(a), want, findMaxLengthMap(a));
            same("array " + Arrays.toString(a), want, findMaxLength(a));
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
