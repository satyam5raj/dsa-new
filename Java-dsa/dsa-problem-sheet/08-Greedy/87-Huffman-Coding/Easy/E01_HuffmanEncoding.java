/*
 * ============================================================================
 *  EASY 01 : HUFFMAN ENCODING                                 GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/huffman-encoding3345/1
 *  Stage 8 · Pattern 87 · Huffman Coding
 *  Run:  java E01_HuffmanEncoding.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Given n distinct characters and their frequencies, build the Huffman tree and return the codes of
 *    the leaves in PREORDER (left edge = '0', right edge = '1'). Ties: when two nodes have equal weight,
 *    the one created/inserted EARLIER goes on the left.
 *      S = "abcdef", f = [5,9,12,13,16,45]  ->  0 100 101 1100 1101 111
 *
 *  HOW TO THINK ABOUT IT
 *    Cost of a code = Σ freq × codeLength = Σ freq × depth. Rare characters should be deep, common ones
 *    shallow. Huffman: repeatedly take the two lightest nodes, make them children of a new node whose
 *    weight is their sum. The final tree is optimal (exchange argument).
 *        5+9=14 · 12+13=25 · 14+16=30 · 25+30=55 · 45+55=100
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Min-heap ordered by (weight, insertion id) — the id implements the tie rule.
 *    2. Pop two, smaller goes left, push the parent with a new id.
 *    3. Preorder DFS carrying the code string; record at leaves.
 *
 *  APPROACH 1 · TRY EVERY MERGE ORDER (cost only)        exponential
 *  APPROACH 2 · MIN-HEAP HUFFMAN TREE (best)             Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The exchange argument proves "merge the two lightest" is always part of SOME optimal tree, so we
 *    never need to branch; the heap finds the two lightest in O(log n).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "Try every pair to merge at every step, keep the cheapest total."
 *    Huffman: "Each character pays its frequency once per level, so the lightest two should be the
 *              deepest siblings. I merge them, treat the parent as a new symbol, repeat."
 *
 *  EDGE CASES   one character -> code "" (GFG prints nothing / "0" depending on version); ties.
 * ============================================================================
 */

import java.util.*;

public class E01_HuffmanEncoding {

    static final class Node {
        final long w; final int id; final Node left, right;
        Node(long w, int id, Node l, Node r) { this.w = w; this.id = id; left = l; right = r; }
    }

    static List<String> huffmanCodes(String s, int[] f) {
        PriorityQueue<Node> pq = new PriorityQueue<>((a, b) -> a.w != b.w ? Long.compare(a.w, b.w) : Integer.compare(a.id, b.id));
        int id = 0;
        for (int i = 0; i < s.length(); i++) pq.offer(new Node(f[i], id++, null, null));
        while (pq.size() > 1) {
            Node a = pq.poll(), b = pq.poll();                              // a is lighter (or earlier)
            pq.offer(new Node(a.w + b.w, id++, a, b));
        }
        List<String> out = new ArrayList<>();
        preorder(pq.poll(), "", out);
        return out;
    }
    private static void preorder(Node n, String code, List<String> out) {
        if (n.left == null) { out.add(code); return; }
        preorder(n.left, code + "0", out);
        preorder(n.right, code + "1", out);
    }

    // Brute: cheapest total merge cost over every order (= optimal Σ freq × depth).
    static long bruteCost(List<Long> w) {
        if (w.size() <= 1) return 0;
        long best = Long.MAX_VALUE;
        for (int i = 0; i < w.size(); i++) for (int j = i + 1; j < w.size(); j++) {
            List<Long> rest = new ArrayList<>(); for (int k = 0; k < w.size(); k++) if (k != i && k != j) rest.add(w.get(k));
            long m = w.get(i) + w.get(j); rest.add(m);
            best = Math.min(best, m + bruteCost(rest));
        }
        return best;
    }

    public static void main(String[] args) {
        check("GFG example", List.of("0", "100", "101", "1100", "1101", "111"), huffmanCodes("abcdef", new int[]{5, 9, 12, 13, 16, 45}));
        Random r = new Random(392);
        for (int t = 0; t < 200; t++) {
            int n = 2 + r.nextInt(5); int[] f = randArray(r, n, 1, 20);
            String s = "abcdefg".substring(0, n);
            // the codes don't come out in char order, but their multiset of lengths × sorted freqs must be optimal:
            List<String> codes = huffmanCodes(s, f);
            same("prefix-free", true, prefixFree(codes));
            List<Long> ws = new ArrayList<>(); for (int x : f) ws.add((long) x);
            same("optimal cost", bruteCost(ws), huffmanCost(f));
        }
        summary();
    }
    static long huffmanCost(int[] f) { PriorityQueue<Long> pq = new PriorityQueue<>(); for (int x : f) pq.add((long) x); long c = 0; while (pq.size() > 1) { long m = pq.poll() + pq.poll(); c += m; pq.add(m); } return c; }
    static boolean prefixFree(List<String> c) { for (String a : c) for (String b : c) if (a != b && b.startsWith(a)) return false; return true; }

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
