/*
 * ============================================================================
 *  HARD 01 : UNIQUE BINARY SEARCH TREES II                    LeetCode #95
 *  https://leetcode.com/problems/unique-binary-search-trees-ii/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java H01_UniqueBSTsII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Generate ALL structurally unique BSTs storing 1..n (n ≤ 8).
 *      n = 3 -> 5 trees:  [1,null,2,null,3], [1,null,3,2], [2,1,3], [3,1,null,null,2], [3,2,null,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Choose the root i. Then values lo..i-1 must form the left subtree and i+1..hi the
 *    right subtree. Every left shape combines with every right shape:
 *        trees(lo, hi) = for i in lo..hi: for L in trees(lo, i-1): for R in trees(i+1, hi):
 *                           new node(i, L, R)
 *        trees(lo, hi) with lo > hi = [null]       (one way to build nothing)
 *    The count is the Catalan number: 1, 1, 2, 5, 14, 42, 132, 429, 1430.
 *
 *    Brute: insert every permutation of 1..n into a BST, dedupe by serialisation ->
 *    n! insertions (40320 for n = 8) for only 1430 shapes.
 *
 *    Memo: trees(lo, hi) is requested many times — cache the list per range. Subtrees
 *    are SHARED between results (fine, since results are read-only).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Permutations + dedupe (n · n!).
 *    2. Recursion on the root choice.
 *    3. Memoise by range (and share subtrees).
 *
 *  APPROACH 1 · ALL PERMUTATIONS + DEDUPE                Time O(n · n!)
 *  APPROACH 2 · RECURSE ON ROOT CHOICE                   Time O(n · Catalan(n)) approx
 *  APPROACH 3 · MEMOISED RANGES (best)                   each range built once; output-bound
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    It generates each shape exactly once instead of n!/Catalan duplicates, and the memo
 *    avoids rebuilding the same sub-range lists.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Perm:  "Each insertion order gives a BST; many orders give the same tree, so dedupe."
 *    Rec:   "Pick each value as the root; the BST property fixes which values go left and right;
 *            combine every left subtree with every right subtree."
 *    Memo:  "Cache trees(lo, hi). Sharing subtree objects between answers is allowed."
 *
 *  EDGE CASES   n = 1 -> [[1]].
 * ============================================================================
 */

import java.util.*;

public class H01_UniqueBSTsII {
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

    static Set<String> brute(int n) {
        Set<String> shapes = new TreeSet<>();
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i + 1;
        perm(p, 0, shapes);
        return shapes;
    }
    private static void perm(int[] p, int i, Set<String> out) {
        if (i == p.length) { TreeNode root = null; for (int v : p) root = bstInsert(root, v); out.add(level(root).toString()); return; }
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; perm(p, i + 1, out); t = p[i]; p[i] = p[j]; p[j] = t; }
    }

    static List<TreeNode> recursive(int n) { return rec(1, n); }
    private static List<TreeNode> rec(int lo, int hi) {
        List<TreeNode> res = new ArrayList<>();
        if (lo > hi) { res.add(null); return res; }
        for (int i = lo; i <= hi; i++)
            for (TreeNode L : rec(lo, i - 1))
                for (TreeNode R : rec(i + 1, hi)) res.add(new TreeNode(i, L, R));
        return res;
    }

    static List<TreeNode> generateTrees(int n) { return memo(1, n, new HashMap<>()); }
    private static List<TreeNode> memo(int lo, int hi, Map<Integer, List<TreeNode>> cache) {
        int key = lo * 100 + hi;
        if (cache.containsKey(key)) return cache.get(key);
        List<TreeNode> res = new ArrayList<>();
        if (lo > hi) res.add(null);
        else
            for (int i = lo; i <= hi; i++)
                for (TreeNode L : memo(lo, i - 1, cache))
                    for (TreeNode R : memo(i + 1, hi, cache)) res.add(new TreeNode(i, L, R));   // subtrees shared
        cache.put(key, res);
        return res;
    }

    static Set<String> shapes(List<TreeNode> l) { Set<String> s = new TreeSet<>(); for (TreeNode t : l) s.add(level(t).toString()); return s; }

    public static void main(String[] args) {
        check("n=3", new TreeSet<>(List.of("[1, null, 2, null, 3]", "[1, null, 3, 2]", "[2, 1, 3]", "[3, 1, null, null, 2]", "[3, 2, null, 1]")), shapes(generateTrees(3)));
        check("n=1", List.of(List.of(1)), List.of(level(generateTrees(1).get(0))));
        int[] catalan = {1, 1, 2, 5, 14, 42, 132, 429, 1430};
        for (int n = 1; n <= 8; n++) {
            List<TreeNode> m = generateTrees(n);
            same("count n=" + n, catalan[n], m.size());
            same("memo shapes distinct n=" + n, m.size(), shapes(m).size());
            same("recursive n=" + n, shapes(recursive(n)), shapes(m));
            if (n <= 7) same("brute n=" + n, brute(n), shapes(m));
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
