/*
 * ============================================================================
 *  MEDIUM 02 : SATISFIABILITY OF EQUALITY EQUATIONS           LeetCode #990
 *  https://leetcode.com/problems/satisfiability-of-equality-equations/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java M02_EqualityEquations.java
 * ============================================================================
 *
 *  PROBLEM
 *    Equations like "a==b" or "b!=c" over single lowercase letters. Can integers be assigned to the
 *    variables so all equations hold?
 *      ["a==b","b!=a"] -> false        ["b==a","a==b"] -> true        ["a==b","b==c","a==c"] -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Equality is transitive -> equalities form groups (connected components). An inequality fails
 *    exactly when its two letters are in the same group (or it's x != x).
 *    Two passes: union all "==", then check every "!=".
 *    Brute: try assigning each used letter one of k values (k = number of distinct letters suffices).
 *
 *  APPROACH 1 · TRY ALL ASSIGNMENTS (tiny)               Time O(k^k · E)
 *  APPROACH 2 · EQUALITY GRAPH + DFS COMPONENTS          Time O(E + 26)
 *  APPROACH 3 · UNION-FIND, EQUALITIES FIRST (best)      Time O(E α(26))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Merge letters joined by '=='. Then every '!=' must connect two different groups. The order of
 *     the two passes matters: all equalities must be applied before checking inequalities."
 *
 *  EDGE CASES   "a!=a" -> false; letters appearing only in '!='.
 * ============================================================================
 */

import java.util.*;

public class M02_EqualityEquations {

    static boolean brute(String[] eqs) {
        TreeSet<Character> set = new TreeSet<>();
        for (String e : eqs) { set.add(e.charAt(0)); set.add(e.charAt(3)); }
        List<Character> vars = new ArrayList<>(set);
        return assign(eqs, vars, 0, new int[26]);
    }
    private static boolean assign(String[] eqs, List<Character> vars, int i, int[] val) {
        if (i == vars.size()) {
            for (String e : eqs) { boolean eq = val[e.charAt(0) - 'a'] == val[e.charAt(3) - 'a']; if (eq != (e.charAt(1) == '=')) return false; }
            return true;
        }
        for (int v = 0; v < vars.size(); v++) { val[vars.get(i) - 'a'] = v; if (assign(eqs, vars, i + 1, val)) return true; }
        return false;
    }

    static int[] parent = new int[26];
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean equationsPossible(String[] equations) {
        for (int i = 0; i < 26; i++) parent[i] = i;
        for (String e : equations) if (e.charAt(1) == '=') parent[find(e.charAt(0) - 'a')] = find(e.charAt(3) - 'a');
        for (String e : equations) if (e.charAt(1) == '!' && find(e.charAt(0) - 'a') == find(e.charAt(3) - 'a')) return false;
        return true;
    }

    public static void main(String[] args) {
        check("example 1", false, equationsPossible(new String[]{"a==b", "b!=a"}));
        check("example 2", true, equationsPossible(new String[]{"b==a", "a==b"}));
        check("self inequality", false, equationsPossible(new String[]{"a!=a"}));
        Random r = new Random(302);
        for (int t = 0; t < 300; t++) {
            String[] e = new String[1 + r.nextInt(6)];
            for (int i = 0; i < e.length; i++) e[i] = "" + (char) ('a' + r.nextInt(4)) + (r.nextBoolean() ? "==" : "!=") + (char) ('a' + r.nextInt(4));
            same("random", brute(e), equationsPossible(e));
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
