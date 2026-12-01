/*
 * ============================================================================
 *  HARD 02 : BINARY TREE CAMERAS                              LeetCode #968
 *  https://leetcode.com/problems/binary-tree-cameras/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java H02_BinaryTreeCameras.java
 * ============================================================================
 *
 *  PROBLEM
 *    A camera at a node watches its parent, itself and its children. Minimum cameras
 *    to watch every node.
 *      [0,0,null,0,0] -> 1        [0,0,null,0,null,0,null,null,0] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Leaves are the worst place for a camera (it watches only 2 nodes); their PARENTS
 *    are the best (watch the leaves + more). So decide bottom-up (post-order). Each
 *    subtree reports one of three states to its parent:
 *        0 = NOT COVERED   (parent must put a camera here)
 *        1 = HAS CAMERA    (parent is covered by it)
 *        2 = COVERED, no camera
 *    null returns 2 (nothing to cover, and it shouldn't force a camera).
 *    At a node:  any child 0 -> place a camera, return 1
 *                any child 1 -> return 2
 *                else        -> return 0 (let the parent cover me)
 *    At the end, if the root is 0, add one camera.
 *
 *        0            post-order: leaves return 0 -> their parent places a camera (1)
 *       /             grandparent sees child 1 -> covered (2) ...
 *      0
 *     / \
 *    0   0
 *
 *    Tree DP (provable): dp(node) = (a, b, c):
 *      a = min cameras if node HAS a camera,
 *      b = min if node has no camera but is covered by a child,
 *      c = min if node is not yet covered (parent will cover), children covered.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every subset of nodes as camera positions (tiny trees only).
 *    2. Tree DP with 3 states — clean correctness argument.
 *    3. Greedy post-order with 3 return codes — same idea, shortest code.
 *
 *  APPROACH 1 · ALL SUBSETS OF NODES                     Time O(2^n · n)
 *  APPROACH 2 · TREE DP (3 STATES)                       Time O(n)  Space O(h)
 *  APPROACH 3 · GREEDY POST-ORDER (best)                 Time O(n)  Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The choice at a node only depends on a constant-size summary of each child, so
 *    each node is decided once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try all camera sets, check coverage, take the smallest."
 *    DP:     "For each node, three costs: camera here; no camera but covered by a child; not
 *             covered yet (must be covered by the parent). Combine children's triples."
 *    Greedy: "Post-order. If any child is uncovered, put a camera here. If a child has a camera,
 *             I'm covered. Otherwise I'm uncovered and leave it to my parent; fix the root at
 *             the end. Never put cameras on leaves."
 *
 *  EDGE CASES   single node -> 1; a path (every third node).
 * ============================================================================
 */

import java.util.*;

public class H02_BinaryTreeCameras {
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

    static int brute(TreeNode root) {
        List<TreeNode> nodes = new ArrayList<>();
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        collect(root, null, nodes, parent);
        int n = nodes.size(), best = n;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) >= best) continue;
            Set<TreeNode> cam = new HashSet<>();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) cam.add(nodes.get(i));
            boolean ok = true;
            for (TreeNode t : nodes)
                if (!(cam.contains(t) || cam.contains(t.left) || cam.contains(t.right) || cam.contains(parent.get(t)))) { ok = false; break; }
            if (ok) best = Integer.bitCount(mask);
        }
        return best;
    }
    static void collect(TreeNode t, TreeNode p, List<TreeNode> out, Map<TreeNode, TreeNode> parent) {
        if (t == null) return; out.add(t); parent.put(t, p); collect(t.left, t, out, parent); collect(t.right, t, out, parent);
    }

    static final int INF = 1_000_000;
    static int camerasDP(TreeNode root) { int[] r = dp(root); return Math.min(r[0], r[1]); }
    private static int[] dp(TreeNode t) {                       // {camera here, covered by child, not covered}
        if (t == null) return new int[]{INF, 0, 0};              // null: can't hold a camera, counts as covered
        int[] L = dp(t.left), R = dp(t.right);
        int minL = Math.min(L[0], Math.min(L[1], L[2])), minR = Math.min(R[0], Math.min(R[1], R[2]));
        int camera = 1 + minL + minR;                            // children may be in any state
        int coveredLR = Math.min(L[0], L[1]), coveredRR = Math.min(R[0], R[1]);
        int byChild = Math.min(L[0] + coveredRR, R[0] + coveredLR);   // at least one child has a camera
        int notCovered = L[1] + R[1];                            // children covered by their own children
        return new int[]{Math.min(camera, INF), Math.min(byChild, INF), Math.min(notCovered, INF)};
    }

    static int cameras;
    static int minCameraCover(TreeNode root) {
        cameras = 0;
        if (greedy(root) == 0) cameras++;                        // root left uncovered
        return cameras;
    }
    private static int greedy(TreeNode t) {                      // 0 = not covered, 1 = camera, 2 = covered
        if (t == null) return 2;
        int l = greedy(t.left), r = greedy(t.right);
        if (l == 0 || r == 0) { cameras++; return 1; }
        if (l == 1 || r == 1) return 2;
        return 0;
    }

    public static void main(String[] args) {
        check("example 1", 1, minCameraCover(tree(0, 0, null, 0, 0)));
        check("example 2", 2, minCameraCover(tree(0, 0, null, 0, null, 0, null, null, 0)));
        check("single", 1, minCameraCover(tree(0)));
        Random r = new Random(47);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(13), 0, 0);
            int want = brute(x);
            same("dp", want, camerasDP(x));
            same("greedy", want, minCameraCover(x));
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
