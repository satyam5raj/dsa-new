/*
 * ============================================================================
 *  HARD 01 : PRODUCT OF ARRAY EXCEPT SELF                     LeetCode #238
 *  https://leetcode.com/problems/product-of-array-except-self/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java H01_ProductExceptSelf.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return out[i] = product of all nums except nums[i]. No division, O(n).
 *      [1,2,3,4] -> [24,12,8,6]
 *
 *  HOW TO THINK ABOUT IT
 *    "Everything except me" = (everything to my LEFT) × (everything to my RIGHT).
 *
 *       index        0    1    2    3
 *       nums         1    2    3    4
 *       left prod    1    1    2    6      (product of nums[0..i-1])
 *       right prod  24   12    4    1      (product of nums[i+1..n-1])
 *       answer      24   12    8    6      left × right
 *
 *    Both arrays are running products: one pass left→right, one right→left.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i multiply all other elements -> O(n^2).
 *    2. Division trick: total / nums[i] — forbidden, and breaks with zeros.
 *    3. Split into left × right; build both with running products.
 *    4. Space: store left products in the output, then sweep from the right
 *       with a single variable.
 *
 *  APPROACH 1 · BRUTE FORCE — multiply all others        Time O(n^2)  Space O(1) extra
 *  APPROACH 2 · PREFIX + SUFFIX ARRAYS                    Time O(n)    Space O(n)
 *  APPROACH 3 · OUTPUT ARRAY + RUNNING SUFFIX (best)      Time O(n)    Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute recomputes nearly the same product n times. Prefix and suffix
 *    products share work: each is the neighbour's value times one number.
 *    Folding the suffix into a variable removes the extra arrays.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "For each index multiply every other element: O(n^2)."
 *    Arrays:  "The answer is the product of everything on the left times
 *              everything on the right. I precompute prefix and suffix products
 *              in two passes, then multiply: O(n) time, O(n) space."
 *    Optimal: "I write prefix products straight into the output, then sweep from
 *              the right with a running suffix product, multiplying it in. O(n)
 *              time and O(1) extra space, and zeros need no special case."
 *
 *  EDGE CASES   one zero -> only that index is non-zero; two zeros -> all zeros.
 * ============================================================================
 */

import java.util.*;

public class H01_ProductExceptSelf {

    // APPROACH 1: brute — O(n^2)
    static int[] productBrute(int[] nums) {
        int n = nums.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            int p = 1;
            for (int j = 0; j < n; j++) if (j != i) p *= nums[j];
            out[i] = p;
        }
        return out;
    }

    // APPROACH 2: prefix and suffix arrays — O(n) space
    static int[] productArrays(int[] nums) {
        int n = nums.length;
        int[] left = new int[n], right = new int[n], out = new int[n];
        left[0] = 1;
        for (int i = 1; i < n; i++) left[i] = left[i - 1] * nums[i - 1];
        right[n - 1] = 1;
        for (int i = n - 2; i >= 0; i--) right[i] = right[i + 1] * nums[i + 1];
        for (int i = 0; i < n; i++) out[i] = left[i] * right[i];
        return out;
    }

    // APPROACH 3: prefix in the output + running suffix — O(1) extra space
    static int[] productExceptSelf(int[] nums) {
        int n = nums.length;
        int[] out = new int[n];
        out[0] = 1;
        for (int i = 1; i < n; i++) out[i] = out[i - 1] * nums[i - 1];   // left products
        int suffix = 1;
        for (int i = n - 1; i >= 0; i--) {
            out[i] *= suffix;        // left × right
            suffix *= nums[i];       // extend the right product for i-1
        }
        return out;
    }

    public static void main(String[] args) {
        check("[1,2,3,4]", new int[]{24, 12, 8, 6}, productExceptSelf(new int[]{1, 2, 3, 4}));
        check("[-1,1,0,-3,3] one zero", new int[]{0, 0, 9, 0, 0}, productExceptSelf(new int[]{-1, 1, 0, -3, 3}));
        check("[0,0,2] two zeros", new int[]{0, 0, 0}, productExceptSelf(new int[]{0, 0, 2}));
        check("[2,3] two elements", new int[]{3, 2}, productExceptSelf(new int[]{2, 3}));
        Random r = new Random(7);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 2 + r.nextInt(7), -3, 3);
            int[] want = productBrute(a);
            same("arrays " + Arrays.toString(a), want, productArrays(a));
            same("optimal " + Arrays.toString(a), want, productExceptSelf(a));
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
