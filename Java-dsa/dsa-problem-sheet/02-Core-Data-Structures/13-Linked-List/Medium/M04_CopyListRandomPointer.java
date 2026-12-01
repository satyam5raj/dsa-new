/*
 * ============================================================================
 *  MEDIUM 04 : COPY LIST WITH RANDOM POINTER                  LeetCode #138
 *  https://leetcode.com/problems/copy-list-with-random-pointer/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java M04_CopyListRandomPointer.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each node has next and random (pointing to any node or null). Return a deep
 *    copy: brand-new nodes whose next/random point to new nodes only.
 *
 *  HOW TO THINK ABOUT IT
 *    The difficulty: when copying node A, A.random may point to a node whose copy
 *    doesn't exist yet. Fix it by knowing "old node -> its copy" for everyone.
 *
 *    HashMap version: pass 1 creates all copies (old -> new); pass 2 wires
 *    copy.next = map(old.next), copy.random = map(old.random).
 *
 *    O(1)-space version: weave the copies INTO the original list, so each old
 *    node's next IS its copy (the list itself is the map):
 *
 *      A → B → C               original
 *      A → A' → B → B' → C → C'    weave
 *      A'.random = A.random.next     (the copy of A's random target)
 *      unweave: A → B → C   and   A' → B' → C'
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Explain why a single pass fails (random target not created yet).
 *    2. HashMap old->new: two passes, O(n) space. (Or recursion with memo.)
 *    3. Interleaving: three passes, O(1) extra space, original restored.
 *
 *  APPROACH 1 · HASHMAP OLD -> NEW                        Time O(n)  Space O(n)
 *  APPROACH 2 · INTERLEAVE COPIES (best space)            Time O(n)  Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The map's only job is "find the copy of X". Placing X' right after X answers
 *    that with X.next, so the map disappears.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Map:        "First pass: create a copy of each node in a HashMap from original to copy.
 *                 Second pass: set each copy's next and random through the map. O(n) space."
 *    Interleave: "Insert each copy right after its original. Then copy.random =
 *                 original.random.next. Finally split the two lists, restoring the original.
 *                 Three linear passes, O(1) extra space."
 *
 *  EDGE CASES   empty list; random pointing to itself; random null.
 * ============================================================================
 */

import java.util.*;

public class M04_CopyListRandomPointer {

    static class Node { int val; Node next, random; Node(int v) { val = v; } }

    // APPROACH 1: HashMap
    static Node copyRandomListMap(Node head) {
        Map<Node, Node> copy = new HashMap<>();
        for (Node p = head; p != null; p = p.next) copy.put(p, new Node(p.val));
        for (Node p = head; p != null; p = p.next) {
            copy.get(p).next = copy.get(p.next);       // get(null) -> null
            copy.get(p).random = copy.get(p.random);
        }
        return copy.get(head);
    }

    // APPROACH 2: interleave
    static Node copyRandomList(Node head) {
        for (Node p = head; p != null; p = p.next.next) {      // 1. A -> A' -> B -> B' ...
            Node c = new Node(p.val);
            c.next = p.next; p.next = c;
        }
        for (Node p = head; p != null; p = p.next.next)        // 2. randoms
            p.next.random = p.random == null ? null : p.random.next;
        Node dummy = new Node(0), t = dummy;                   // 3. unweave
        for (Node p = head; p != null; p = p.next) {
            Node c = p.next;
            p.next = c.next;                                   // restore original
            t = t.next = c;
        }
        return dummy.next;
    }

    // ---- helpers: build from [val, randomIndex] pairs, and serialise back ----
    static Node build(int[][] spec) {
        Node[] n = new Node[spec.length];
        for (int i = 0; i < spec.length; i++) n[i] = new Node(spec[i][0]);
        for (int i = 0; i < spec.length; i++) { if (i + 1 < spec.length) n[i].next = n[i + 1]; if (spec[i][1] >= 0) n[i].random = n[spec[i][1]]; }
        return spec.length == 0 ? null : n[0];
    }
    static List<String> serialise(Node h) {
        Map<Node, Integer> idx = new IdentityHashMap<>();
        int i = 0;
        for (Node p = h; p != null; p = p.next) idx.put(p, i++);
        List<String> out = new ArrayList<>();
        for (Node p = h; p != null; p = p.next) out.add(p.val + ":" + (p.random == null ? "null" : idx.get(p.random)));
        return out;
    }
    static boolean disjoint(Node a, Node b) {
        Set<Node> s = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Node p = a; p != null; p = p.next) s.add(p);
        for (Node p = b; p != null; p = p.next) if (s.contains(p)) return false;
        return true;
    }

    public static void main(String[] args) {
        int[][] ex = {{7, -1}, {13, 0}, {11, 4}, {10, 2}, {1, 0}};
        Node orig = build(ex);
        List<String> before = serialise(orig);
        Node cp = copyRandomList(orig);
        check("copy equals original", before, serialise(cp));
        check("original restored", before, serialise(orig));
        check("deep (no shared nodes)", true, disjoint(orig, cp));
        check("empty", null, copyRandomList(null));
        Random r = new Random(7);
        for (int t = 0; t < 300; t++) {
            int n = r.nextInt(7);
            int[][] spec = new int[n][];
            for (int i = 0; i < n; i++) spec[i] = new int[]{r.nextInt(10), r.nextInt(n + 1) - 1};
            Node a = build(spec);
            List<String> want = serialise(a);
            Node m = copyRandomListMap(a), w = copyRandomList(a);
            same("map copy", want, serialise(m));
            same("weave copy", want, serialise(w));
            same("weave restores", want, serialise(a));
            same("weave is deep", true, disjoint(a, w));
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
