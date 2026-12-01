/*
 * ============================================================================
 *  MEDIUM 03 : ROTATE ARRAY                                   LeetCode #189
 *  https://leetcode.com/problems/rotate-array/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java M03_RotateArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rotate nums to the right by k steps, in place.
 *      [1,2,3,4,5,6,7], k = 3  ->  [5,6,7,1,2,3,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Element i moves to (i + k) % n. The last k elements come to the front.
 *    Three reversals achieve that with no extra array:
 *
 *      [1 2 3 4 | 5 6 7]      reverse all          [7 6 5 | 4 3 2 1]
 *                             reverse first k      [5 6 7 | 4 3 2 1]
 *                             reverse the rest     [5 6 7 | 1 2 3 4]  ✓
 *
 *    Reverse(all) puts the blocks in the right ORDER but each block is backwards;
 *    reversing each block fixes it.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Clarify: k can exceed n -> use k %= n.
 *    2. Brute: rotate by 1, k times -> O(n*k).
 *    3. Extra array: out[(i+k)%n] = nums[i] -> O(n) space.
 *    4. In place: three reversals (or cyclic replacements).
 *
 *  APPROACH 1 · BRUTE FORCE — k single-step rotations     Time O(n*k)  Space O(1)
 *  APPROACH 2 · EXTRA ARRAY                               Time O(n)    Space O(n)
 *  APPROACH 3 · THREE REVERSALS (best)                    Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute moves every element k times; reversal moves each element twice,
 *    whatever k is. The extra array is O(n) memory; reversal needs none.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Shift right by one, k times: O(n·k), too slow for big k."
 *    Array:  "Each element i goes to (i+k) % n; write into a new array and copy
 *             back: O(n) time and space."
 *    Reverse:"Rotation moves the last k elements in front. Reversing the whole
 *             array does that but flips each block, so I reverse the first k and
 *             the remaining n-k back. O(n) time, O(1) space. I take k mod n first."
 *
 *  EDGE CASES   k = 0; k = n; k > n; n = 1.
 * ============================================================================
 */

import java.util.*;

public class M03_RotateArray {

    // APPROACH 1: rotate by one, k times — O(n*k)
    static void rotateBrute(int[] nums, int k) {
        int n = nums.length;
        k %= n;
        for (int step = 0; step < k; step++) {
            int last = nums[n - 1];
            for (int i = n - 1; i > 0; i--) nums[i] = nums[i - 1];
            nums[0] = last;
        }
    }

    // APPROACH 2: extra array — O(n) space
    static void rotateExtra(int[] nums, int k) {
        int n = nums.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[(i + k) % n] = nums[i];
        System.arraycopy(out, 0, nums, 0, n);
    }

    // APPROACH 3: three reversals — O(1) space
    static void rotate(int[] nums, int k) {
        int n = nums.length;
        k %= n;
        reverse(nums, 0, n - 1);
        reverse(nums, 0, k - 1);
        reverse(nums, k, n - 1);
    }
    private static void reverse(int[] a, int L, int R) {
        while (L < R) { int t = a[L]; a[L++] = a[R]; a[R--] = t; }
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4, 5, 6, 7};
        rotate(a, 3);
        check("[1..7] k=3", new int[]{5, 6, 7, 1, 2, 3, 4}, a);
        int[] b = {-1, -100, 3, 99};
        rotate(b, 2);
        check("[-1,-100,3,99] k=2", new int[]{3, 99, -1, -100}, b);
        int[] c = {1, 2};
        rotate(c, 5);
        check("k > n", new int[]{2, 1}, c);
        Random r = new Random(6);
        for (int t = 0; t < 300; t++) {
            int[] x = randArray(r, 1 + r.nextInt(8), 0, 9);
            int k = r.nextInt(20);
            int[] x1 = x.clone(), x2 = x.clone(), x3 = x.clone();
            rotateBrute(x1, k); rotateExtra(x2, k); rotate(x3, k);
            same("extra " + Arrays.toString(x) + " k=" + k, x1, x2);
            same("reverse " + Arrays.toString(x) + " k=" + k, x1, x3);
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

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
