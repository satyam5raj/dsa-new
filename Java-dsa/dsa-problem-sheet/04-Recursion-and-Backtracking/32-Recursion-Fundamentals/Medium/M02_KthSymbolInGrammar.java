/*
 * ============================================================================
 *  MEDIUM 02 : K-TH SYMBOL IN GRAMMAR                         LeetCode #779
 *  https://leetcode.com/problems/k-th-symbol-in-grammar/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java M02_KthSymbolInGrammar.java
 * ============================================================================
 *
 *  PROBLEM
 *    Row 1 is "0". Each next row replaces 0 -> "01" and 1 -> "10". Return the k-th
 *    (1-indexed) symbol of row n.  n up to 30 (row 30 has 2^29 ≈ 5·10^8 symbols).
 *      n=1,k=1 -> 0     n=2,k=1 -> 0     n=2,k=2 -> 1     n=3,k=3 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Row n is a binary tree level: symbol k in row n is a CHILD of symbol
 *    ceil(k/2) in row n-1. A left child (k odd) copies its parent; a right child
 *    (k even) flips it:
 *
 *      row 1:            0
 *      row 2:        0       1
 *      row 3:      0   1   1   0
 *      row 4:     0 1 1 0 1 0 0 1
 *
 *      kth(n, k) = kth(n-1, (k+1)/2)            if k is odd
 *                = 1 - kth(n-1, (k+1)/2)        if k is even
 *      base: kth(1, 1) = 0
 *
 *    Even shorter: the answer is the parity of the number of right turns from the
 *    root = popcount(k - 1) % 2.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: build all rows as strings -> O(2^n) memory: impossible for n = 30.
 *    2. Recurse on the parent -> O(n) time, O(n) stack.
 *    3. Bit trick: Integer.bitCount(k - 1) & 1 -> O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — build every row             Time O(2^n)   Space O(2^n)
 *  APPROACH 2 · RECURSE ON THE PARENT (best to explain)   Time O(n)     Space O(n)
 *  APPROACH 3 · POPCOUNT OF k - 1                         Time O(1)     Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We only need ONE path from the root to position k, not the whole tree.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate row by row — 2^29 characters for row 30, too big."
 *    Rec:   "Each symbol comes from its parent ceil(k/2) in the previous row: same value if
 *            it's a left child (k odd), flipped if right (k even). Recurse to row 1: O(n)."
 *    Bits:  "Walking from the root, every right step flips the bit; the right steps are the 1
 *            bits of k−1, so the answer is the parity of popcount(k−1)."
 *
 *  EDGE CASES   n = 1; k = 1 (always 0); k = 2^(n-1) (last symbol).
 * ============================================================================
 */

import java.util.*;

public class M02_KthSymbolInGrammar {

    static int kthBrute(int n, int k) {
        StringBuilder row = new StringBuilder("0");
        for (int i = 1; i < n; i++) {
            StringBuilder next = new StringBuilder();
            for (int j = 0; j < row.length(); j++) next.append(row.charAt(j) == '0' ? "01" : "10");
            row = next;
        }
        return row.charAt(k - 1) - '0';
    }

    static int kthGrammar(int n, int k) {
        if (n == 1) return 0;                               // base case: row 1 is "0"
        int parent = kthGrammar(n - 1, (k + 1) / 2);
        return (k % 2 == 1) ? parent : 1 - parent;          // left child copies, right child flips
    }

    static int kthBits(int n, int k) { return Integer.bitCount(k - 1) & 1; }

    public static void main(String[] args) {
        check("n=1 k=1", 0, kthGrammar(1, 1));
        check("n=2 k=1", 0, kthGrammar(2, 1));
        check("n=2 k=2", 1, kthGrammar(2, 2));
        check("n=30 k=2^29", kthBits(30, 1 << 29), kthGrammar(30, 1 << 29));
        for (int n = 1; n <= 12; n++)
            for (int k = 1; k <= (1 << (n - 1)); k++) {
                int want = kthBrute(n, k);
                same("rec n=" + n + " k=" + k, want, kthGrammar(n, k));
                same("bits", want, kthBits(n, k));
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
