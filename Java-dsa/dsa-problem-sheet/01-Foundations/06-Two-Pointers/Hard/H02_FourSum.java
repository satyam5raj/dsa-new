/*
 * ============================================================================
 *  HARD 02 : 4SUM                                             LeetCode #18
 *  https://leetcode.com/problems/4sum/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java H02_FourSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all unique quadruplets [a,b,c,d] with a + b + c + d == target.
 *    Values up to ±10^9 -> the sum overflows int!
 *      [1,0,-1,0,-2,2], 0 -> [[-2,-1,1,2],[-2,0,0,2],[-1,0,0,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    3Sum with one more loop: sort, fix i, fix j, two pointers for the last two.
 *    Generalise: kSum(k) fixes one number and calls kSum(k-1); the base case
 *    k = 2 is the two-pointer sweep.
 *
 *       kSum(nums, start, k, target)
 *         k == 2  -> two pointers
 *         else    -> for each distinct nums[i]: kSum(i+1, k-1, target - nums[i])
 *
 *    Pruning: if target/k is below the smallest or above the largest remaining
 *    value, no k numbers can reach it.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: four loops + dedup set -> O(n^4).
 *    2. Sort, two loops + two pointers -> O(n^3). Use long for sums.
 *    3. Offer the generic k-Sum recursion if they ask "what about 5Sum?".
 *
 *  APPROACH 1 · BRUTE FORCE — four loops + set            Time O(n^4)       Space O(answers)
 *  APPROACH 2 · SORT + 2 LOOPS + TWO POINTERS             Time O(n^3)       Space O(1) extra
 *  APPROACH 3 · GENERIC k-SUM WITH PRUNING (best design)  Time O(n^(k-1))   Space O(k) recursion
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each outer loop removes one free variable; the last two variables cost O(n)
 *    together instead of O(n^2) because the array is sorted.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "Four loops with a set of sorted quadruplets: O(n^4)."
 *    Two ptr: "Sort, fix two numbers with loops, find the other two with two pointers;
 *              skip duplicates at every level; long arithmetic for overflow. O(n^3)."
 *    k-Sum:   "Recursively fix one number and solve (k−1)-Sum, with two pointers as the
 *              base case, plus pruning by target/k against min and max. O(n^(k−1))."
 *
 *  EDGE CASES   overflow [1e9,1e9,1e9,1e9], target -294967296 -> []; fewer than 4 numbers.
 * ============================================================================
 */

import java.util.*;

public class H02_FourSum {

    // APPROACH 1: four loops
    static List<List<Integer>> fourSumBrute(int[] nums, int target) {
        Set<List<Integer>> res = new HashSet<>();
        int n = nums.length;
        for (int a = 0; a < n; a++)
            for (int b = a + 1; b < n; b++)
                for (int c = b + 1; c < n; c++)
                    for (int d = c + 1; d < n; d++)
                        if ((long) nums[a] + nums[b] + nums[c] + nums[d] == target) {
                            Integer[] q = {nums[a], nums[b], nums[c], nums[d]};
                            Arrays.sort(q);
                            res.add(Arrays.asList(q));
                        }
        return canon(new ArrayList<>(res));
    }

    // APPROACH 2: two loops + two pointers
    static List<List<Integer>> fourSum(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int n = a.length;
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < n - 3; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            for (int j = i + 1; j < n - 2; j++) {
                if (j > i + 1 && a[j] == a[j - 1]) continue;
                int L = j + 1, R = n - 1;
                while (L < R) {
                    long s = (long) a[i] + a[j] + a[L] + a[R];        // long: avoid overflow
                    if (s < target) L++;
                    else if (s > target) R--;
                    else {
                        res.add(List.of(a[i], a[j], a[L], a[R]));
                        while (L < R && a[L] == a[L + 1]) L++;
                        while (L < R && a[R] == a[R - 1]) R--;
                        L++; R--;
                    }
                }
            }
        }
        return canon(res);
    }

    // APPROACH 3: generic k-Sum
    static List<List<Integer>> fourSumK(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        return canon(kSum(a, 0, 4, target));
    }
    static List<List<Integer>> kSum(int[] a, int start, int k, long target) {
        List<List<Integer>> res = new ArrayList<>();
        if (start == a.length) return res;
        long avg = target / k;
        if (a[start] > avg || avg > a[a.length - 1]) return res;    // pruning (approximate, safe)
        if (k == 2) {
            int L = start, R = a.length - 1;
            while (L < R) {
                long s = (long) a[L] + a[R];
                if (s < target || (L > start && a[L] == a[L - 1])) L++;
                else if (s > target || (R < a.length - 1 && a[R] == a[R + 1])) R--;
                else res.add(new ArrayList<>(List.of(a[L++], a[R--])));
            }
            return res;
        }
        for (int i = start; i < a.length; i++) {
            if (i > start && a[i] == a[i - 1]) continue;
            for (List<Integer> sub : kSum(a, i + 1, k - 1, target - a[i])) {
                List<Integer> t = new ArrayList<>();
                t.add(a[i]); t.addAll(sub);
                res.add(t);
            }
        }
        return res;
    }

    static List<List<Integer>> canon(List<List<Integer>> x) {
        List<List<Integer>> c = new ArrayList<>(x);
        c.sort(Comparator.comparing(Object::toString));
        return c;
    }

    public static void main(String[] args) {
        check("[1,0,-1,0,-2,2] t=0", canon(List.of(List.of(-2, -1, 1, 2), List.of(-2, 0, 0, 2), List.of(-1, 0, 0, 1))),
                fourSum(new int[]{1, 0, -1, 0, -2, 2}, 0));
        check("[2,2,2,2,2] t=8", List.of(List.of(2, 2, 2, 2)), fourSum(new int[]{2, 2, 2, 2, 2}, 8));
        check("overflow trap", List.of(), fourSum(new int[]{1000000000, 1000000000, 1000000000, 1000000000}, -294967296));
        check("k-sum overflow trap", List.of(), fourSumK(new int[]{1000000000, 1000000000, 1000000000, 1000000000}, -294967296));
        Random r = new Random(8);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(9), -4, 4);
            int target = r.nextInt(9) - 4;
            List<List<Integer>> want = fourSumBrute(a, target);
            same("two pointers " + Arrays.toString(a) + " t=" + target, want, fourSum(a, target));
            same("k-sum " + Arrays.toString(a) + " t=" + target, want, fourSumK(a, target));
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
