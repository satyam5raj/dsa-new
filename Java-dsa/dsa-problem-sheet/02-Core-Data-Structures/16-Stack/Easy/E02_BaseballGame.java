/*
 * ============================================================================
 *  EASY 02 : BASEBALL GAME                                    LeetCode #682
 *  https://leetcode.com/problems/baseball-game/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java E02_BaseballGame.java
 * ============================================================================
 *
 *  PROBLEM
 *    Operations: an integer x (record x), "+" (record sum of the last two),
 *    "D" (record double the last), "C" (remove the last). Return the total.
 *      ["5","2","C","D","+"] -> 30      (5, then 2 cancelled, 10, 15)
 *
 *  HOW TO THINK ABOUT IT
 *    Every operation looks at or removes the MOST RECENT scores -> stack.
 *
 *      op   stack
 *      5    [5]
 *      2    [5, 2]
 *      C    [5]
 *      D    [5, 10]
 *      +    [5, 10, 15]     sum = 30
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. ArrayList with size()-1 / size()-2 indexing (works; a stack in disguise).
 *    2. Deque as a stack; "+" pops the top, peeks the next, pushes both back.
 *    3. int[] with a top pointer: no boxing, O(1) everything.
 *
 *  APPROACH 1 · ARRAYLIST WITH INDEX MATH                 Time O(n)  Space O(n)
 *  APPROACH 2 · DEQUE STACK                               Time O(n)  Space O(n)
 *  APPROACH 3 · int[] STACK (best constant factor)        Time O(n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    All three are O(n); the point is recognising "operate on the latest items"
 *    as a stack. The int[] version avoids Integer boxing.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each operation only touches the latest one or two scores, so I keep them on a stack:
 *     push numbers, push top*2 for D, push top + second for +, pop for C. The answer is
 *     the stack's sum. O(n). With an int array and a top index there's no boxing."
 *
 *  EDGE CASES   negative scores; all cancelled -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_BaseballGame {

    static int calPointsList(String[] ops) {
        List<Integer> s = new ArrayList<>();
        for (String op : ops) {
            int n = s.size();
            switch (op) {
                case "+" -> s.add(s.get(n - 1) + s.get(n - 2));
                case "D" -> s.add(2 * s.get(n - 1));
                case "C" -> s.remove(n - 1);
                default -> s.add(Integer.parseInt(op));
            }
        }
        return s.stream().mapToInt(Integer::intValue).sum();
    }

    static int calPointsDeque(String[] ops) {
        Deque<Integer> st = new ArrayDeque<>();
        for (String op : ops) {
            switch (op) {
                case "+" -> { int top = st.pop(), second = st.peek(); st.push(top); st.push(top + second); }
                case "D" -> st.push(2 * st.peek());
                case "C" -> st.pop();
                default -> st.push(Integer.parseInt(op));
            }
        }
        int sum = 0;
        for (int x : st) sum += x;
        return sum;
    }

    static int calPoints(String[] ops) {
        int[] st = new int[ops.length];
        int top = 0;
        for (String op : ops) {
            switch (op) {
                case "+" -> { st[top] = st[top - 1] + st[top - 2]; top++; }
                case "D" -> { st[top] = 2 * st[top - 1]; top++; }
                case "C" -> top--;
                default -> st[top++] = Integer.parseInt(op);
            }
        }
        int sum = 0;
        for (int i = 0; i < top; i++) sum += st[i];
        return sum;
    }

    public static void main(String[] args) {
        check("[5,2,C,D,+]", 30, calPoints(new String[]{"5", "2", "C", "D", "+"}));
        check("[5,-2,4,C,D,9,+,+]", 27, calPoints(new String[]{"5", "-2", "4", "C", "D", "9", "+", "+"}));
        check("[1,C]", 0, calPoints(new String[]{"1", "C"}));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            List<String> ops = new ArrayList<>();
            int size = 0;
            for (int i = 0; i < 12; i++) {
                int k = r.nextInt(4);
                if (k == 0 || size == 0) { ops.add(String.valueOf(r.nextInt(21) - 10)); size++; }
                else if (k == 1 && size >= 2) { ops.add("+"); size++; }
                else if (k == 2) { ops.add("D"); size++; }
                else { ops.add("C"); size--; }
            }
            String[] a = ops.toArray(new String[0]);
            int want = calPointsList(a);
            same("deque", want, calPointsDeque(a));
            same("array " + ops, want, calPoints(a));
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
