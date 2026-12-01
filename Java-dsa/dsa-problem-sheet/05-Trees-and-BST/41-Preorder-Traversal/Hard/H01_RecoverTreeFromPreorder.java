/*
 * ============================================================================
 *  HARD 01 : RECOVER A TREE FROM PREORDER TRAVERSAL           LeetCode #1028
 *  https://leetcode.com/problems/recover-a-tree-from-preorder-traversal/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java H01_RecoverTreeFromPreorder.java
 * ============================================================================
 *
 *  PROBLEM
 *    The preorder was written with D dashes before each node at depth D. If a node has
 *    one child, it's the LEFT child. Rebuild the tree.
 *      "1-2--3--4-5--6--7" -> [1,2,5,3,4,6,7]
 *      "1-401--349---90--88" -> [1,401,null,349,88,90]
 *
 *  HOW TO THINK ABOUT IT
 *    Parse into (depth, value) pairs: (0,1) (1,2) (2,3) (2,4) (1,5) (2,6) (2,7).
 *    In preorder, a node at depth d is a child of the most recent node at depth d-1.
 *    Keep a STACK = the current root-to-node path; its size is the depth of the next
 *    expected child:
 *        while stack.size() > d: pop       (climb back up)
 *        parent = stack.top; attach as left if empty, else right; push the node
 *
 *       (2,4): stack [1,2,3] size 3 > 2 -> pop 3 -> parent 2 has left -> 2.right = 4
 *
 *    Recursive alternative: build(depth) consumes the next pair only if its depth equals
 *    `depth`; children are build(depth+1) twice. Same O(n).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Parse to pairs, then recursive build with a shared index (check the depth before
 *       consuming).
 *    2. Single pass with a path stack, parsing on the fly.
 *
 *  APPROACH 1 · PARSE PAIRS + RECURSIVE BUILD            Time O(n)  Space O(n)
 *  APPROACH 2 · ONE PASS WITH A PATH STACK (best)        Time O(n)  Space O(h)
 *
 *  WHY THE SECOND IS PREFERRED
 *    Same complexity; no intermediate list and no recursion depth issue (depth up to 1000).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rec:   "build(d) looks at the next (depth, value). If its depth isn't d, this subtree is null.
 *            Otherwise consume it and build its left and right at d + 1."
 *    Stack: "The stack is the path from the root. For each node, count dashes = depth, pop until the
 *            stack has exactly depth nodes, attach to the top (left first, then right), push."
 *
 *  EDGE CASES   single node; multi-digit values; a chain of left children.
 * ============================================================================
 */

import java.util.*;

public class H01_RecoverTreeFromPreorder {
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

    static int pos;
    static TreeNode recoverRec(String s) {
        List<int[]> pairs = new ArrayList<>();
        for (int i = 0; i < s.length(); ) {
            int d = 0; while (s.charAt(i) == '-') { d++; i++; }
            int v = 0; while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
            pairs.add(new int[]{d, v});
        }
        pos = 0;
        return build(pairs, 0);
    }
    private static TreeNode build(List<int[]> pairs, int depth) {
        if (pos == pairs.size() || pairs.get(pos)[0] != depth) return null;
        TreeNode n = new TreeNode(pairs.get(pos++)[1]);
        n.left = build(pairs, depth + 1);
        n.right = build(pairs, depth + 1);
        return n;
    }

    static TreeNode recoverFromPreorder(String s) {
        Deque<TreeNode> path = new ArrayDeque<>();
        for (int i = 0; i < s.length(); ) {
            int d = 0; while (s.charAt(i) == '-') { d++; i++; }
            int v = 0; while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
            TreeNode node = new TreeNode(v);
            while (path.size() > d) path.pop();                   // climb up to the parent's level
            if (!path.isEmpty()) {
                TreeNode p = path.peek();
                if (p.left == null) p.left = node; else p.right = node;
            }
            path.push(node);
        }
        return path.peekLast();                                   // bottom of the stack = root
    }

    static void encode(TreeNode t, int d, StringBuilder sb) {    // build the input format for tests
        if (t == null) return;
        sb.append("-".repeat(d)).append(t.val);
        encode(t.left, d + 1, sb); encode(t.right, d + 1, sb);
    }
    static TreeNode leftFirst(Random r, int n) {                 // single children are always left
        TreeNode t = randTree(r, n, 1, 999);
        fix(t);
        return t;
    }
    static void fix(TreeNode t) { if (t == null) return; if (t.left == null && t.right != null) { t.left = t.right; t.right = null; } fix(t.left); fix(t.right); }

    public static void main(String[] args) {
        check("example 1", List.of(1, 2, 5, 3, 4, 6, 7), level(recoverFromPreorder("1-2--3--4-5--6--7")));
        check("example 2", Arrays.asList(1, 2, 5, 3, null, 6, null, 4, null, 7), level(recoverFromPreorder("1-2--3---4-5--6---7")));
        check("example 3", Arrays.asList(1, 401, null, 349, 88, 90), level(recoverFromPreorder("1-401--349---90--88")));
        Random r = new Random(54);
        for (int t = 0; t < 300; t++) {
            TreeNode x = leftFirst(r, 1 + r.nextInt(30));
            StringBuilder sb = new StringBuilder(); encode(x, 0, sb);
            List<Integer> want = level(x);
            same("rec", want, level(recoverRec(sb.toString())));
            same("stack", want, level(recoverFromPreorder(sb.toString())));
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
