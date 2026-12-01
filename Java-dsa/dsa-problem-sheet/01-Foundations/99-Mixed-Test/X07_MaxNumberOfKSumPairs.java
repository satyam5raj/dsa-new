/*
 * ============================================================================
 *  MIXED 07 : MAX NUMBER OF K-SUM PAIRS                       LeetCode #1679
 *  https://leetcode.com/problems/max-number-of-k-sum-pairs/
 *  Stage 1 · Mixed Test   ->  PATTERN: HashMap counting  (or sort + two pointers)
 *  Run:  java X07_MaxNumberOfKSumPairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    One operation removes two numbers that sum to k. Return the max operations.
 *      [1,2,3,4], k=5 -> 2      [3,1,3,4,3], k=6 -> 1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Pairs with a target sum, each element used once -> Two Sum with counts
 *    ("unmatched" values waiting for a partner), or sort + two pointers.
 *
 *  HOW TO THINK ABOUT IT
 *      [3,1,3,4,3]  k=6     waiting = {}
 *      3: need 3, none waiting -> waiting {3:1}
 *      1: need 5 -> waiting {3:1, 1:1}
 *      3: need 3, one waiting -> pair! ops 1, waiting {1:1}
 *      4: need 2 -> waiting {1:1, 4:1}
 *      3: need 3 -> waiting {.., 3:1}            -> 1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: repeatedly find any pair and remove it -> O(n^2).
 *    2. Sort + two pointers: equal sum -> count and move both -> O(n log n), O(1).
 *    3. HashMap of unmatched counts -> O(n), O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — greedy pair removal         Time O(n^2)      Space O(n)
 *  APPROACH 2 · SORT + TWO POINTERS                       Time O(n log n)  Space O(1)*
 *  APPROACH 3 · HASHMAP OF UNMATCHED VALUES (best time)   Time O(n)        Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each unused element, search for an unused partner: O(n^2)."
 *    Sort:  "Sort; pointers at both ends; equal to k -> one operation and move both; too
 *            small -> L++, too big -> R--. O(n log n), no extra memory."
 *    Map:   "Keep counts of numbers still waiting for a partner. If k − x is waiting, pair
 *            them; otherwise x starts waiting. O(n)."
 *
 *  EDGE CASES   x == k - x (needs two copies); no pairs.
 * ============================================================================
 */

import java.util.*;

public class X07_MaxNumberOfKSumPairs {

    static int maxOperationsBrute(int[] a, int k) {
        boolean[] used = new boolean[a.length];
        int ops = 0;
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            for (int j = i + 1; j < a.length; j++)
                if (!used[j] && a[i] + a[j] == k) { used[i] = used[j] = true; ops++; break; }
        }
        return ops;
    }

    static int maxOperationsSort(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int L = 0, R = a.length - 1, ops = 0;
        while (L < R) {
            int s = a[L] + a[R];
            if (s == k) { ops++; L++; R--; }
            else if (s < k) L++;
            else R--;
        }
        return ops;
    }

    static int maxOperations(int[] a, int k) {
        Map<Integer, Integer> waiting = new HashMap<>();
        int ops = 0;
        for (int x : a) {
            int c = waiting.getOrDefault(k - x, 0);
            if (c > 0) { waiting.put(k - x, c - 1); ops++; }
            else waiting.merge(x, 1, Integer::sum);
        }
        return ops;
    }

    public static void main(String[] args) {
        check("[1,2,3,4] k=5", 2, maxOperations(new int[]{1, 2, 3, 4}, 5));
        check("[3,1,3,4,3] k=6", 1, maxOperations(new int[]{3, 1, 3, 4, 3}, 6));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            int k = 2 + r.nextInt(10);
            int want = maxOperationsBrute(a, k);
            same("sort", want, maxOperationsSort(a, k));
            same("map " + Arrays.toString(a) + " k=" + k, want, maxOperations(a, k));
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
