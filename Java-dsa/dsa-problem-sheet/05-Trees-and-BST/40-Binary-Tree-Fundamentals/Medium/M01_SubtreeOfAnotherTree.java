/*
 * ============================================================================
 *  MEDIUM 01 : SUBTREE OF ANOTHER TREE                        LeetCode #572
 *  https://leetcode.com/problems/subtree-of-another-tree/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java M01_SubtreeOfAnotherTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is subRoot identical to the subtree rooted at some node of root (that node and
 *    ALL its descendants)?
 *      root [3,4,5,1,2], sub [4,1,2] -> true
 *      root [3,4,5,1,2,null,null,null,null,0], sub [4,1,2] -> false (extra 0 below 2)
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: at every node of root, run Same Tree against subRoot -> O(n · m).
 *
 *    Serialize + string search: preorder with null markers AND a separator before each
 *    value (",12" vs ",2" — without it "2" would match inside "12"). sub is a subtree
 *    iff its serialization is a substring of root's. KMP makes the search O(n + m).
 *
 *    Merkle hashing: hash(node) = H(val, hash(left), hash(right)); compute in post-order;
 *    subtree iff some node's hash equals sub's hash (then verify to rule out collisions).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    Start with Same-Tree-at-every-node (most interviewers accept it), then offer the
 *    linear serialization + KMP or hashing improvement.
 *
 *  APPROACH 1 · SAME TREE AT EVERY NODE                  Time O(n · m)   Space O(h)
 *  APPROACH 2 · SERIALIZE + KMP (best, exact)            Time O(n + m)   Space O(n + m)
 *  APPROACH 3 · MERKLE HASH + VERIFY                     Time O(n + m) expected
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A subtree comparison turns into a pattern match on two strings, which KMP solves
 *    without re-scanning.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each node in root, check whether the tree starting there is the same as subRoot."
 *    KMP:   "Preorder with '#' for null and ',' before each token uniquely encodes a tree, and a
 *            subtree is a contiguous block of that encoding. So it's substring search — KMP."
 *    Hash:  "Hash every subtree bottom-up from its value and children's hashes; compare with
 *            subRoot's hash and confirm with Same Tree on a hit."
 *
 *  EDGE CASES   values that are prefixes of others (2 vs 12); negative values; sub = whole tree.
 * ============================================================================
 */

import java.util.*;

public class M01_SubtreeOfAnotherTree {
    // ---------- binary tree helpers (LeetCode level-order format) ----------
    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
        TreeNode(int v, TreeNode l, TreeNode r) { val = v; left = l; right = r; }
    }
    static TreeNode tree(Integer... v) {                         // [1,2,3,null,5] -> tree
        if (v.length == 0 || v[0] == null) return null;
        TreeNode root = new TreeNode(v[0]);
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        for (int i = 1; i < v.length && !q.isEmpty(); ) {
            TreeNode cur = q.poll();
            if (i < v.length && v[i] != null) q.add(cur.left = new TreeNode(v[i])); i++;
            if (i < v.length && v[i] != null) q.add(cur.right = new TreeNode(v[i])); i++;
        }
        return root;
    }
    static List<Integer> level(TreeNode root) {                  // tree -> [1,2,3,null,5]
        List<Integer> out = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>();
        List<TreeNode> order = new ArrayList<>();
        if (root != null) { q.add(root); }
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            order.add(n);
            if (n != NIL) { q.add(n.left == null ? NIL : n.left); q.add(n.right == null ? NIL : n.right); }
        }
        for (TreeNode n : order) out.add(n == NIL ? null : n.val);
        while (!out.isEmpty() && out.get(out.size() - 1) == null) out.remove(out.size() - 1);
        return out;
    }
    static final TreeNode NIL = new TreeNode(0);              // placeholder for a missing child
    static TreeNode randTree(Random r, int n, int lo, int hi) {  // random shape, random values
        if (n == 0) return null;
        TreeNode t = new TreeNode(lo + r.nextInt(hi - lo + 1));
        int left = r.nextInt(n);
        t.left = randTree(r, left, lo, hi);
        t.right = randTree(r, n - 1 - left, lo, hi);
        return t;
    }
    static TreeNode randBST(Random r, int n, int lo, int hi) {   // n distinct values in [lo, hi]
        List<Integer> vals = new ArrayList<>();
        for (int x = lo; x <= hi; x++) vals.add(x);
        Collections.shuffle(vals, r);
        TreeNode root = null;
        for (int i = 0; i < Math.min(n, vals.size()); i++) root = bstInsert(root, vals.get(i));
        return root;
    }
    static TreeNode bstInsert(TreeNode t, int v) {
        if (t == null) return new TreeNode(v);
        if (v < t.val) t.left = bstInsert(t.left, v); else t.right = bstInsert(t.right, v);
        return t;
    }
    static TreeNode copyTree(TreeNode t) { if (t == null) return null; TreeNode c = new TreeNode(t.val); c.left = copyTree(t.left); c.right = copyTree(t.right); return c; }
    static int size(TreeNode t) { return t == null ? 0 : 1 + size(t.left) + size(t.right); }

    static boolean same(TreeNode a, TreeNode b) { if (a == null || b == null) return a == b; return a.val == b.val && same(a.left, b.left) && same(a.right, b.right); }
    static boolean isSubtreeBrute(TreeNode root, TreeNode sub) {
        if (root == null) return sub == null;
        return same(root, sub) || isSubtreeBrute(root.left, sub) || isSubtreeBrute(root.right, sub);
    }

    static void ser(TreeNode t, StringBuilder sb) {
        if (t == null) { sb.append(",#"); return; }
        sb.append(',').append(t.val);
        ser(t.left, sb); ser(t.right, sb);
    }
    static boolean isSubtree(TreeNode root, TreeNode subRoot) {
        StringBuilder a = new StringBuilder(), b = new StringBuilder();
        ser(root, a); ser(subRoot, b);
        return kmp(a.toString(), b.toString());
    }
    static boolean kmp(String text, String pat) {
        int[] lps = new int[pat.length()];
        for (int i = 1, len = 0; i < pat.length(); ) {
            if (pat.charAt(i) == pat.charAt(len)) lps[i++] = ++len;
            else if (len > 0) len = lps[len - 1];
            else lps[i++] = 0;
        }
        for (int i = 0, j = 0; i < text.length(); ) {
            if (text.charAt(i) == pat.charAt(j)) { i++; j++; if (j == pat.length()) return true; }
            else if (j > 0) j = lps[j - 1];
            else i++;
        }
        return false;
    }

    static boolean isSubtreeHash(TreeNode root, TreeNode sub) {
        Map<TreeNode, Long> h = new HashMap<>();
        long target = hash(sub, h);
        hash(root, h);                                            // one post-order pass fills every hash
        List<TreeNode> all = new ArrayList<>();
        collect(root, all);
        for (TreeNode t : all) if (h.get(t) == target && same(t, sub)) return true;   // verify on a hit
        return false;
    }
    static long hash(TreeNode t, Map<TreeNode, Long> h) {
        if (t == null) return 7;
        long v = (t.val * 1_000_003L) ^ (hash(t.left, h) * 31 + 17) * 1_000_000_007L ^ (hash(t.right, h) * 131 + 29);
        v = v * 0x9E3779B97F4A7C15L + 0x632BE59BD9B4E019L;
        h.put(t, v);
        return v;
    }

    public static void main(String[] args) {
        check("example 1", true, isSubtree(tree(3, 4, 5, 1, 2), tree(4, 1, 2)));
        check("example 2", false, isSubtree(tree(3, 4, 5, 1, 2, null, null, null, null, 0), tree(4, 1, 2)));
        check("12 vs 2", false, isSubtree(tree(12), tree(2)));
        Random r = new Random(44);
        for (int t = 0; t < 300; t++) {
            TreeNode root = randTree(r, 1 + r.nextInt(12), -2, 12);
            TreeNode sub;
            if (r.nextBoolean()) {                                 // pick an actual subtree (maybe tweak it)
                List<TreeNode> all = new ArrayList<>(); collect(root, all);
                sub = copyTree(all.get(r.nextInt(all.size())));
                if (r.nextInt(3) == 0) sub.val++;
            } else sub = randTree(r, 1 + r.nextInt(3), -2, 12);
            boolean want = isSubtreeBrute(root, sub);
            same("kmp", want, isSubtree(root, sub));
            same("hash", want, isSubtreeHash(root, sub));
        }
        summary();
    }
    static void collect(TreeNode t, List<TreeNode> out) { if (t == null) return; out.add(t); collect(t.left, out); collect(t.right, out); }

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
