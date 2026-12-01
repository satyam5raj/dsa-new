/*
 * ============================================================================
 *  MEDIUM 02 : VERIFY PREORDER SERIALIZATION OF A BINARY TREE LeetCode #331
 *  https://leetcode.com/problems/verify-preorder-serialization-of-a-binary-tree/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java M02_VerifyPreorderSerialization.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is the comma-separated string a valid preorder serialization ('#' = null) WITHOUT
 *    rebuilding the tree?
 *      "9,3,4,#,#,1,#,#,2,#,6,#,#" -> true      "1,#" -> false      "9,#,#,1" -> false
 *
 *  HOW TO THINK ABOUT IT
 *    SLOTS: start with 1 open slot (for the root). Every token fills one slot. A number
 *    then opens 2 new slots (its children); '#' opens none.
 *      - if slots hit 0 BEFORE a token arrives -> invalid (no place for it)
 *      - at the end slots must be exactly 0
 *
 *        9  3  4  #  #  1  #  #  2  #  6  #  #
 *    1-> 2  3  4  3  2  3  2  1  2  1  2  1  0   ✓
 *
 *    Stack alternative: push tokens; whenever the top is "#,#" under a number, replace
 *    "num # #" with "#" (a finished subtree is like a null leaf). Valid iff only "#" is
 *    left.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Stack collapsing — intuitive.
 *    2. Slot counting — O(1) space.
 *
 *  APPROACH 1 · STACK COLLAPSE "x # #" -> "#"            Time O(n)  Space O(n)
 *  APPROACH 2 · SLOT COUNTING (best)                    Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Only the number of open child positions matters, not which they are.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Stack: "Each time a node has two null children, that whole subtree is complete; I replace it
 *            by a single '#'. A valid string collapses to exactly one '#'."
 *    Slots: "Start with one slot. Each token uses a slot; a number adds two. If I need a slot and
 *            have none, or slots remain at the end, it's invalid."
 *
 *  EDGE CASES   "#" -> true (empty tree); trailing tokens after a complete tree; "1,#" -> false.
 * ============================================================================
 */

import java.util.*;

public class M02_VerifyPreorderSerialization {

    static boolean byStack(String preorder) {
        Deque<String> st = new ArrayDeque<>();
        for (String tok : preorder.split(",")) {
            st.push(tok);
            while (st.size() >= 3) {
                String a = st.pop(), b = st.pop(), c = st.peek();
                if (a.equals("#") && b.equals("#") && !c.equals("#")) { st.pop(); st.push("#"); }
                else { st.push(b); st.push(a); break; }
            }
        }
        return st.size() == 1 && st.peek().equals("#");
    }

    static boolean isValidSerialization(String preorder) {
        int slots = 1;
        for (String tok : preorder.split(",")) {
            if (slots == 0) return false;                       // nowhere to put this token
            slots--;
            if (!tok.equals("#")) slots += 2;
        }
        return slots == 0;
    }

    public static void main(String[] args) {
        check("example 1", true, isValidSerialization("9,3,4,#,#,1,#,#,2,#,6,#,#"));
        check("example 2", false, isValidSerialization("1,#"));
        check("example 3", false, isValidSerialization("9,#,#,1"));
        check("empty tree", true, isValidSerialization("#"));
        Random r = new Random(52);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(12);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) { if (i > 0) sb.append(','); sb.append(r.nextInt(5) < 2 ? String.valueOf(r.nextInt(100)) : "#"); }
            same(sb.toString(), byStack(sb.toString()), isValidSerialization(sb.toString()));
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
