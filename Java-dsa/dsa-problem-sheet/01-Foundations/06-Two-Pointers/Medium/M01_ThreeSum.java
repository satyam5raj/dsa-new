/*
 * ============================================================================
 *  MEDIUM 01 : 3SUM                                           LeetCode #15
 *  https://leetcode.com/problems/3sum/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java M01_ThreeSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all UNIQUE triplets [a, b, c] with a + b + c == 0.
 *      [-1,0,1,2,-1,-4] -> [[-1,-1,2],[-1,0,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Sort. Fix the smallest element nums[i]; now find pairs in the rest summing
 *    to -nums[i]: that's Two Sum II (two pointers).
 *
 *      sorted: [-4 -1 -1  0  1  2]
 *       i=0 (-4): need 4 from [-1 -1 0 1 2] -> none
 *       i=1 (-1): need 1:  L=-1 R=2 -> 1 ✓ [-1,-1,2]; L=0 R=1 -> 1 ✓ [-1,0,1]
 *       i=2 (-1): same value as i=1 -> SKIP (avoids duplicate triplets)
 *
 *    Duplicates: skip equal nums[i]; after a hit, skip equal values for L and R.
 *    Pruning: if nums[i] > 0, no triplet can sum to 0 -> stop.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: three loops + a set of sorted triplets for uniqueness. O(n^3).
 *    2. Hash: for each i, Two Sum with a HashSet over the rest. O(n^2), O(n) space,
 *       dedup is messy.
 *    3. Sort + two pointers: O(n^2), O(1) extra, dedup by skipping equal values.
 *
 *  APPROACH 1 · BRUTE FORCE — all triples + set           Time O(n^3)  Space O(answers)
 *  APPROACH 2 · FIX i, HASHSET TWO-SUM                    Time O(n^2)  Space O(n)
 *  APPROACH 3 · SORT + TWO POINTERS (best)                Time O(n^2)  Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The inner "find a pair" goes from O(n^2) to O(n) because the suffix is
 *    sorted. Sorting also makes duplicates adjacent, so skipping them is trivial.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Three nested loops, store sorted triplets in a set: O(n^3)."
 *    Hash:  "Fix one number and solve two-sum on the rest with a set: O(n^2) time,
 *            O(n) space, but deduplicating needs care."
 *    Best:  "Sort, fix nums[i], two pointers on the rest for −nums[i]. Skip repeated
 *            nums[i] and, after a match, repeated L and R values. Stop when
 *            nums[i] > 0. O(n^2) time, O(1) extra space besides the output."
 *
 *  EDGE CASES   [0,0,0] -> [[0,0,0]]; no answer; many duplicates.
 * ============================================================================
 */

import java.util.*;

public class M01_ThreeSum {

    // APPROACH 1: all triples + set
    static List<List<Integer>> threeSumBrute(int[] nums) {
        Set<List<Integer>> res = new TreeSet<>(Comparator.comparing(Object::toString));
        int n = nums.length;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++)
                    if (nums[i] + nums[j] + nums[k] == 0) {
                        Integer[] t = {nums[i], nums[j], nums[k]};
                        Arrays.sort(t);
                        res.add(Arrays.asList(t));
                    }
        return canon(new ArrayList<>(res));
    }

    // APPROACH 2: fix i, hash-set two-sum
    static List<List<Integer>> threeSumHash(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        Set<List<Integer>> res = new HashSet<>();
        for (int i = 0; i < a.length; i++) {
            Set<Integer> seen = new HashSet<>();
            for (int j = i + 1; j < a.length; j++) {
                int need = -a[i] - a[j];
                if (seen.contains(need)) res.add(List.of(a[i], need, a[j]));   // a[i] <= need <= a[j]
                seen.add(a[j]);
            }
        }
        return canon(new ArrayList<>(res));
    }

    // APPROACH 3: sort + two pointers
    static List<List<Integer>> threeSum(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < a.length - 2; i++) {
            if (a[i] > 0) break;                              // smallest is positive: no more answers
            if (i > 0 && a[i] == a[i - 1]) continue;          // same first number: skip
            int L = i + 1, R = a.length - 1;
            while (L < R) {
                int sum = a[i] + a[L] + a[R];
                if (sum < 0) L++;
                else if (sum > 0) R--;
                else {
                    res.add(List.of(a[i], a[L], a[R]));
                    while (L < R && a[L] == a[L + 1]) L++;    // skip duplicates
                    while (L < R && a[R] == a[R - 1]) R--;
                    L++; R--;
                }
            }
        }
        return canon(res);
    }

    static List<List<Integer>> canon(List<List<Integer>> x) {
        List<List<Integer>> c = new ArrayList<>(x);
        c.sort(Comparator.comparing(Object::toString));
        return c;
    }

    public static void main(String[] args) {
        check("[-1,0,1,2,-1,-4]", canon(List.of(List.of(-1, -1, 2), List.of(-1, 0, 1))), threeSum(new int[]{-1, 0, 1, 2, -1, -4}));
        check("[0,1,1]", List.of(), threeSum(new int[]{0, 1, 1}));
        check("[0,0,0,0]", List.of(List.of(0, 0, 0)), threeSum(new int[]{0, 0, 0, 0}));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(10), -5, 5);
            List<List<Integer>> want = threeSumBrute(a);
            same("hash " + Arrays.toString(a), want, threeSumHash(a));
            same("two pointers " + Arrays.toString(a), want, threeSum(a));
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
