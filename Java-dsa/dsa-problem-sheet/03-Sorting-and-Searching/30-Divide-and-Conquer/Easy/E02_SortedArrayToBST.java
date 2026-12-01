/*
 * ============================================================================
 *  EASY 02 : CONVERT SORTED ARRAY TO BINARY SEARCH TREE       LeetCode #108
 *  https://leetcode.com/problems/convert-sorted-array-to-binary-search-tree/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java E02_SortedArrayToBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted (ascending) array -> HEIGHT-BALANCED BST (subtree heights differ by <= 1).
 *      [-10,-3,0,5,9] -> e.g. 0 with left [-10,-3] subtree and right [5,9] subtree
 *
 *  HOW TO THINK ABOUT IT
 *    The middle element splits the array into two halves of (almost) equal size.
 *    Make it the root, then do the SAME for each half:
 *
 *        [-10 -3 0 5 9]            build(0..4): root = a[2] = 0
 *              0                   build(0..1): root = a[0] = -10, right = -3
 *            /   \                 build(3..4): root = a[3] = 5,   right = 9
 *         -10     5
 *            \     \
 *            -3     9
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: insert the elements one by one into a BST -> sorted input makes a
 *       LINKED-LIST-shaped tree (height n), which violates "balanced".
 *    2. D&C: middle = root, recurse on [lo, mid-1] and [mid+1, hi] -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — insert in order (degenerate tree)   Time O(n^2)  NOT balanced
 *  APPROACH 2 · MIDDLE AS ROOT, RECURSE (best)                    Time O(n)    Space O(log n) stack
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Choosing the median as the root guarantees both subtrees differ by at most one
 *    element, at every level, which is exactly the balance condition.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Insert: "Inserting sorted values one by one creates a chain: height n, not balanced."
 *    D&C:    "The middle element becomes the root; the left half builds the left subtree and the
 *             right half the right subtree, recursively. Each element is visited once: O(n), and
 *             sizes differ by at most one at every node, so it's balanced."
 *
 *  EDGE CASES   one element; two elements (either middle works).
 * ============================================================================
 */

import java.util.*;

public class E02_SortedArrayToBST {

    static class TreeNode { int val; TreeNode left, right; TreeNode(int v) { val = v; } }

    static TreeNode insertAll(int[] a) {
        TreeNode root = null;
        for (int x : a) root = insert(root, x);
        return root;
    }
    private static TreeNode insert(TreeNode n, int x) {
        if (n == null) return new TreeNode(x);
        if (x < n.val) n.left = insert(n.left, x); else n.right = insert(n.right, x);
        return n;
    }

    static TreeNode sortedArrayToBST(int[] a) { return build(a, 0, a.length - 1); }
    private static TreeNode build(int[] a, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) >>> 1;
        TreeNode root = new TreeNode(a[mid]);
        root.left = build(a, lo, mid - 1);
        root.right = build(a, mid + 1, hi);
        return root;
    }

    static int height(TreeNode n) { return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right)); }
    static boolean balanced(TreeNode n) { return n == null || (Math.abs(height(n.left) - height(n.right)) <= 1 && balanced(n.left) && balanced(n.right)); }
    static void inorder(TreeNode n, List<Integer> out) { if (n == null) return; inorder(n.left, out); out.add(n.val); inorder(n.right, out); }
    static List<Integer> inorder(TreeNode n) { List<Integer> l = new ArrayList<>(); inorder(n, l); return l; }

    public static void main(String[] args) {
        int[] ex = {-10, -3, 0, 5, 9};
        TreeNode t = sortedArrayToBST(ex);
        check("inorder equals input", List.of(-10, -3, 0, 5, 9), inorder(t));
        check("balanced", true, balanced(t));
        check("inserting in order is NOT balanced", false, balanced(insertAll(ex)));
        Random r = new Random(2);
        for (int k = 0; k < 300; k++) {
            int[] a = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(30), -50, 50)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            TreeNode root = sortedArrayToBST(a);
            same("bst order", Arrays.stream(a).boxed().toList(), inorder(root));
            same("balanced", true, balanced(root));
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
