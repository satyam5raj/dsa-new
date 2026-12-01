/*
 * ============================================================================
 *  MEDIUM 03 : LINKED LIST IN BINARY TREE                     LeetCode #1367
 *  https://leetcode.com/problems/linked-list-in-binary-tree/
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java M03_LinkedListInBinaryTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Does the linked list (<= 100 nodes) appear as a DOWNWARD path in the binary tree (<= 2500 nodes)?
 *      head [4,2,8], root [1,4,4,null,2,2,null,1,null,6,8,null,null,null,null,1,3] -> true
 *      head [1,4,2,6] -> true        head [1,4,2,6,8] -> false   (same tree)
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: from every tree node, try to match the list going down — O(N · L).
 *    KMP: the list is the "pattern", every root-to-node path is a "text". DFS carrying the KMP state j
 *    (how much of the list is matched on the path to here); at a node, advance j with the lps fallback.
 *    Children inherit the parent's state, so a node never re-matches characters its ancestors matched.
 *    Each node can still fall back at most L times, so the worst case stays O(N · L), but there's no
 *    restart from every node and the work is usually close to O(N + L).
 *
 *  APPROACH 1 · MATCH FROM EVERY NODE                    Time O(N · L)
 *  APPROACH 2 · KMP STATE CARRIED DOWN THE DFS           Time ~O(N + L) typical, O(N · L) worst
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each downward path is a text and the list is the pattern. I build the list's failure table and run
 *     the matcher during a DFS, passing the current match length to the children; reaching L means found."
 *
 *  EDGE CASES   list longer than any path; repeated values that require fallback (e.g. list 1,1,2).
 * ============================================================================
 */

import java.util.*;

public class M03_LinkedListInBinaryTree {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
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

    static boolean brute(ListNode head, TreeNode root) { if (root == null) return false; return matchFrom(head, root) || brute(head, root.left) || brute(head, root.right); }
    private static boolean matchFrom(ListNode h, TreeNode t) { if (h == null) return true; if (t == null || t.val != h.val) return false; return matchFrom(h.next, t.left) || matchFrom(h.next, t.right); }

    static boolean isSubPath(ListNode head, TreeNode root) {
        List<Integer> p = toList(head); int m = p.size(); int[] lps = new int[m];
        for (int i = 1, len = 0; i < m; ) { if (p.get(i).equals(p.get(len))) lps[i++] = ++len; else if (len > 0) len = lps[len - 1]; else lps[i++] = 0; }
        return dfs(root, 0, p, lps);
    }
    private static boolean dfs(TreeNode t, int j, List<Integer> p, int[] lps) {
        if (t == null) return false;
        while (j > 0 && t.val != p.get(j)) j = lps[j - 1];
        if (t.val == p.get(j)) j++;
        if (j == p.size()) return true;
        return dfs(t.left, j, p, lps) || dfs(t.right, j, p, lps);
    }

    public static void main(String[] args) {
        TreeNode root = tree(1, 4, 4, null, 2, 2, null, 1, null, 6, 8, null, null, null, null, 1, 3);
        check("example 1", true, isSubPath(build(4, 2, 8), root));
        check("example 2", true, isSubPath(build(1, 4, 2, 6), root));
        check("example 3", false, isSubPath(build(1, 4, 2, 6, 8), root));
        Random r = new Random(593);
        for (int t = 0; t < 400; t++) {
            TreeNode tr = randTree(r, 1 + r.nextInt(25), 1, 3); int[] vals = randArray(r, 1 + r.nextInt(4), 1, 3);
            ListNode h = build(vals);
            same("random", brute(h, tr), isSubPath(h, tr));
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
