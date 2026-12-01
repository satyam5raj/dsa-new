/*
 * ============================================================================
 *  MEDIUM 02 : FIND DUPLICATE SUBTREES                        LeetCode #652
 *  https://leetcode.com/problems/find-duplicate-subtrees/
 *  Stage 5 · Pattern 43 · Postorder Traversal
 *  Run:  java M02_FindDuplicateSubtrees.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return one root node for every KIND of subtree that appears at least twice (same
 *    shape and values).
 *      [1,2,3,4,null,2,4,null,null,4] -> [[2,4],[4]]
 *
 *  HOW TO THINK ABOUT IT
 *    Give every subtree a SIGNATURE computed bottom-up (postorder), count signatures,
 *    report a node the moment its signature's count becomes 2.
 *
 *    Brute A: compare every pair of nodes with Same Tree -> O(n^2 · n).
 *    Brute B: signature = serialized string "(left),val,(right)" — the strings get long,
 *             building them costs O(n) per node -> O(n^2) total.
 *    Best:    signature = small INTEGER ID. id(node) = map[(id(left), val, id(right))];
 *             new triples get the next id. Triples are O(1) size -> O(n) total.
 *
 *             4 -> triple (0,4,0) -> id 1
 *             2 over 4 -> (1,2,0) -> id 2       the second "2 over 4" finds id 2 again ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Pairwise Same Tree (state it, don't code it).
 *    2. Serialize every subtree, HashMap<String, count>.
 *    3. Replace strings with ids for linear time.
 *
 *  APPROACH 1 · PAIRWISE SAME TREE                       Time O(n^3)  Space O(n)
 *  APPROACH 2 · STRING SIGNATURES                        Time O(n^2)  Space O(n^2)
 *  APPROACH 3 · INTEGER SUBTREE IDS (best)               Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The id compresses a whole subtree into one int, so each signature is constant size.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs:  "Compare every pair of nodes as trees."
 *    String: "Postorder builds a string for each subtree from its children's strings; a HashMap
 *             counts them; when a count hits 2 I record the node."
 *    Ids:    "Same idea, but each subtree's key is the triple (leftId, val, rightId) mapped to a
 *             fresh integer, so equal subtrees get equal ids and keys stay O(1)."
 *
 *  EDGE CASES   all equal values; no duplicates -> [].
 * ============================================================================
 */

import java.util.*;

public class M02_FindDuplicateSubtrees {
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
    static List<TreeNode> pairwise(TreeNode root) {
        List<TreeNode> nodes = new ArrayList<>(); collect(root, nodes);
        List<TreeNode> res = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) {
            boolean seenBefore = false, hasLater = false;
            for (int j = 0; j < i && !seenBefore; j++) if (same(nodes.get(i), nodes.get(j))) seenBefore = true;
            for (int j = i + 1; j < nodes.size() && !hasLater; j++) if (same(nodes.get(i), nodes.get(j))) hasLater = true;
            if (!seenBefore && hasLater) res.add(nodes.get(i));
        }
        return res;
    }
    static void collect(TreeNode t, List<TreeNode> out) { if (t == null) return; out.add(t); collect(t.left, out); collect(t.right, out); }

    static List<TreeNode> byStrings(TreeNode root) { Map<String, Integer> cnt = new HashMap<>(); List<TreeNode> res = new ArrayList<>(); ser(root, cnt, res); return res; }
    private static String ser(TreeNode t, Map<String, Integer> cnt, List<TreeNode> res) {
        if (t == null) return "#";
        String s = "(" + ser(t.left, cnt, res) + ")" + t.val + "(" + ser(t.right, cnt, res) + ")";
        if (cnt.merge(s, 1, Integer::sum) == 2) res.add(t);
        return s;
    }

    static List<TreeNode> findDuplicateSubtrees(TreeNode root) {
        Map<List<Integer>, Integer> ids = new HashMap<>();
        Map<Integer, Integer> count = new HashMap<>();
        List<TreeNode> res = new ArrayList<>();
        id(root, ids, count, res);
        return res;
    }
    private static int id(TreeNode t, Map<List<Integer>, Integer> ids, Map<Integer, Integer> count, List<TreeNode> res) {
        if (t == null) return 0;
        List<Integer> key = List.of(id(t.left, ids, count, res), t.val, id(t.right, ids, count, res));
        int myId = ids.computeIfAbsent(key, k -> ids.size() + 1);
        if (count.merge(myId, 1, Integer::sum) == 2) res.add(t);
        return myId;
    }

    static List<String> canon(List<TreeNode> l) { List<String> c = new ArrayList<>(); for (TreeNode t : l) c.add(level(t).toString()); Collections.sort(c); return c; }

    public static void main(String[] args) {
        check("example 1", List.of("[2, 4]", "[4]"), canon(findDuplicateSubtrees(tree(1, 2, 3, 4, null, 2, 4, null, null, 4))));
        check("example 2", List.of("[1]"), canon(findDuplicateSubtrees(tree(2, 1, 1))));
        check("example 3", List.of("[2, 3]", "[3]"), canon(findDuplicateSubtrees(tree(2, 2, 2, 3, null, 3, null))));
        Random r = new Random(67);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(20), 0, 2);
            List<String> want = canon(pairwise(x));
            same("strings", want, canon(byStrings(x)));
            same("ids", want, canon(findDuplicateSubtrees(x)));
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
