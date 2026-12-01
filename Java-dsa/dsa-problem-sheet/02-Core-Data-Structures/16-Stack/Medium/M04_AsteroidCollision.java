/*
 * ============================================================================
 *  MEDIUM 04 : ASTEROID COLLISION                             LeetCode #735
 *  https://leetcode.com/problems/asteroid-collision/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java M04_AsteroidCollision.java
 * ============================================================================
 *
 *  PROBLEM
 *    |value| = size, sign = direction (+ right, - left). When a right-mover meets a
 *    left-mover, the smaller explodes; equal sizes both explode. Return the survivors.
 *      [5,10,-5] -> [5,10]      [8,-8] -> []      [10,2,-5] -> [10]      [-2,-1,1,2] -> [-2,-1,1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Only a NEW left-mover can hit something, and it hits the MOST RECENT
 *    right-mover first -> stack of survivors.
 *
 *      [10, 2, -5]
 *      10 -> [10]      2 -> [10, 2]
 *      -5: top 2 is moving right and smaller -> 2 explodes -> [10]
 *          top 10 bigger -> -5 explodes -> [10]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Clarify: left-movers on the left and right-movers on the right never meet.
 *    2. Brute: scan for any adjacent (+, -) pair, resolve it, repeat until none -> O(n^2).
 *    3. Stack: for each asteroid, while it's moving left and the top moves right,
 *       resolve; push if it survives -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — resolve one collision per pass   Time O(n^2)  Space O(n)
 *  APPROACH 2 · STACK OF SURVIVORS (best)                      Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each asteroid is pushed once and popped at most once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Repeatedly find a right-mover followed by a left-mover and resolve it: O(n^2)."
 *    Stack: "Survivors form a stack. A left-moving asteroid fights the top while the top
 *            moves right: if the top is smaller it pops and the fight continues; if equal,
 *            both die; if bigger, the new one dies. If it survives, push it. O(n)."
 *
 *  EDGE CASES   all moving one way; equal sizes; a big left-mover clearing the stack.
 * ============================================================================
 */

import java.util.*;

public class M04_AsteroidCollision {

    static int[] collideBrute(int[] ast) {
        List<Integer> a = new ArrayList<>();
        for (int x : ast) a.add(x);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i + 1 < a.size(); i++) {
                int l = a.get(i), r = a.get(i + 1);
                if (l > 0 && r < 0) {
                    if (l > -r) a.remove(i + 1);
                    else if (l < -r) a.remove(i);
                    else { a.remove(i + 1); a.remove(i); }
                    changed = true;
                    break;
                }
            }
        }
        return a.stream().mapToInt(Integer::intValue).toArray();
    }

    static int[] asteroidCollision(int[] ast) {
        int[] st = new int[ast.length];
        int top = 0;
        for (int x : ast) {
            boolean alive = true;
            while (alive && x < 0 && top > 0 && st[top - 1] > 0) {
                if (st[top - 1] < -x) top--;                 // top explodes, keep fighting
                else { if (st[top - 1] == -x) top--; alive = false; }   // equal: both; bigger: x dies
            }
            if (alive) st[top++] = x;
        }
        return Arrays.copyOf(st, top);
    }

    public static void main(String[] args) {
        check("[5,10,-5]", new int[]{5, 10}, asteroidCollision(new int[]{5, 10, -5}));
        check("[8,-8]", new int[]{}, asteroidCollision(new int[]{8, -8}));
        check("[10,2,-5]", new int[]{10}, asteroidCollision(new int[]{10, 2, -5}));
        check("[-2,-1,1,2]", new int[]{-2, -1, 1, 2}, asteroidCollision(new int[]{-2, -1, 1, 2}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -5, 5);
            for (int i = 0; i < a.length; i++) if (a[i] == 0) a[i] = 3;
            same(Arrays.toString(a), collideBrute(a), asteroidCollision(a));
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
