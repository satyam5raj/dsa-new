/*
 * ============================================================================
 *  HARD 01 : NUMBER OF ATOMS                                  LeetCode #726
 *  https://leetcode.com/problems/number-of-atoms/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java H01_NumberOfAtoms.java
 * ============================================================================
 *
 *  PROBLEM
 *    Parse a chemical formula with nested parentheses and counts; return each atom
 *    with its total count, atoms in sorted order, count omitted when 1.
 *      "H2O" -> "H2O"      "Mg(OH)2" -> "H2MgO2"      "K4(ON(SO3)2)2" -> "K4N2O14S4"
 *
 *  HOW TO THINK ABOUT IT
 *    Grammar (recursive!):
 *        formula := part*
 *        part    := Atom [count] | '(' formula ')' [count]
 *        Atom    := Uppercase lowercase*
 *    A parenthesised group is itself a formula: parse it RECURSIVELY into a map of
 *    counts, then multiply the whole map by the number after ')'.
 *
 *      K4(ON(SO3)2)2
 *      K4                      {K:4}
 *      ( ... )2 -> parse "ON(SO3)2" = {O:1, N:1} + 2·{S:1, O:3} = {O:7, N:1, S:2}
 *               ×2 -> {O:14, N:2, S:4}
 *      total: K4 N2 O14 S4  (sorted by atom name)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursive descent: parse() returns a map and stops at ')' or the end.
 *    2. Iterative: a stack of maps — '(' pushes a new map, ')' pops it, multiplies, merges
 *       into the map below.
 *    3. Right-to-left with a stack of multipliers: scanning backwards, a number BEFORE
 *       (to the right of) ')' multiplies everything inside -> each atom's final count is
 *       its own count × product of active multipliers. One pass, no map merging.
 *
 *  APPROACH 1 · RECURSIVE DESCENT PARSER (best to explain)     Time O(n · depth) worst  Space O(n)
 *  APPROACH 2 · STACK OF MAPS                                  Time O(n · depth) worst  Space O(n)
 *  APPROACH 3 · RIGHT-TO-LEFT MULTIPLIER STACK                 Time O(n + atoms log atoms)  Space O(n)
 *       (merging maps can touch the same atoms at every nesting level; the right-to-left
 *        scan multiplies each atom exactly once)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The recursive parser mirrors the grammar and is easiest to get right; the
 *    right-to-left scan avoids re-multiplying whole maps at every closing bracket.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursive: "parse() reads atoms with optional counts into a map; on '(' it recursively
 *                parses the inner formula, then reads the multiplier after ')' and adds the
 *                inner map times that number. It returns at ')' or the end. A TreeMap gives
 *                sorted output."
 *    Stack:     "Same with an explicit stack of maps for each open bracket."
 *    Reverse:   "Scanning from the right, a number after ')' becomes a multiplier pushed on a
 *                stack at ')' and popped at '('. Every atom adds count × current product."
 *
 *  EDGE CASES   multi-letter atoms (Mg); multi-digit counts; nested parentheses; count 1 omitted.
 * ============================================================================
 */

import java.util.*;

public class H01_NumberOfAtoms {

    // APPROACH 1: recursive descent
    static String s; static int pos;
    static String countOfAtoms(String formula) {
        s = formula; pos = 0;
        return render(parse());
    }
    private static TreeMap<String, Integer> parse() {
        TreeMap<String, Integer> map = new TreeMap<>();
        while (pos < s.length() && s.charAt(pos) != ')') {
            if (s.charAt(pos) == '(') {
                pos++;                                         // skip '('
                TreeMap<String, Integer> inner = parse();      // recursion handles nesting
                pos++;                                         // skip ')'
                int mult = readNumber();
                for (var e : inner.entrySet()) map.merge(e.getKey(), e.getValue() * mult, Integer::sum);
            } else {
                int start = pos++;
                while (pos < s.length() && Character.isLowerCase(s.charAt(pos))) pos++;
                String atom = s.substring(start, pos);
                map.merge(atom, readNumber(), Integer::sum);
            }
        }
        return map;
    }
    private static int readNumber() {
        int start = pos;
        while (pos < s.length() && Character.isDigit(s.charAt(pos))) pos++;
        return start == pos ? 1 : Integer.parseInt(s.substring(start, pos));
    }

    // APPROACH 2: stack of maps
    static String countOfAtomsStack(String f) {
        Deque<Map<String, Integer>> st = new ArrayDeque<>();
        st.push(new HashMap<>());
        int i = 0, n = f.length();
        while (i < n) {
            char c = f.charAt(i);
            if (c == '(') { st.push(new HashMap<>()); i++; }
            else if (c == ')') {
                int j = ++i;
                while (i < n && Character.isDigit(f.charAt(i))) i++;
                int mult = j == i ? 1 : Integer.parseInt(f.substring(j, i));
                Map<String, Integer> top = st.pop();
                for (var e : top.entrySet()) st.peek().merge(e.getKey(), e.getValue() * mult, Integer::sum);
            } else {
                int j = i++;
                while (i < n && Character.isLowerCase(f.charAt(i))) i++;
                String atom = f.substring(j, i);
                j = i;
                while (i < n && Character.isDigit(f.charAt(i))) i++;
                st.peek().merge(atom, j == i ? 1 : Integer.parseInt(f.substring(j, i)), Integer::sum);
            }
        }
        return render(new TreeMap<>(st.pop()));
    }

    // APPROACH 3: right to left with a multiplier stack
    static String countOfAtomsReverse(String f) {
        Map<String, Integer> total = new TreeMap<>();
        Deque<Integer> mult = new ArrayDeque<>();
        mult.push(1);
        int num = 0, place = 1;                                 // digits read right-to-left
        for (int i = f.length() - 1; i >= 0; i--) {
            char c = f.charAt(i);
            if (Character.isDigit(c)) { num += (c - '0') * place; place *= 10; }
            else if (c == ')') { mult.push(mult.peek() * (num == 0 ? 1 : num)); num = 0; place = 1; }
            else if (c == '(') mult.pop();
            else if (Character.isLowerCase(c)) continue;        // part of the atom, handled at its uppercase start
            else {
                int j = i + 1;
                while (j < f.length() && Character.isLowerCase(f.charAt(j))) j++;
                total.merge(f.substring(i, j), mult.peek() * (num == 0 ? 1 : num), Integer::sum);
                num = 0; place = 1;
            }
        }
        return render(new TreeMap<>(total));
    }

    static String render(Map<String, Integer> m) {
        StringBuilder sb = new StringBuilder();
        for (var e : m.entrySet()) { sb.append(e.getKey()); if (e.getValue() > 1) sb.append(e.getValue()); }
        return sb.toString();
    }

    // random formula generator with its expected counts
    static String gen(Random r, int depth, Map<String, Integer> counts, int mult) {
        String[] atoms = {"H", "O", "N", "Mg", "Be", "S"};
        StringBuilder sb = new StringBuilder();
        for (int p = 1 + r.nextInt(3); p > 0; p--) {
            int k = 1 + r.nextInt(3);
            String kStr = k == 1 && r.nextBoolean() ? "" : String.valueOf(k);
            if (depth > 0 && r.nextInt(3) == 0) sb.append('(').append(gen(r, depth - 1, counts, mult * k)).append(')').append(kStr);
            else { String a = atoms[r.nextInt(atoms.length)]; sb.append(a).append(kStr); counts.merge(a, k * mult, Integer::sum); }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("H2O", "H2O", countOfAtoms("H2O"));
        check("Mg(OH)2", "H2MgO2", countOfAtoms("Mg(OH)2"));
        check("K4(ON(SO3)2)2", "K4N2O14S4", countOfAtoms("K4(ON(SO3)2)2"));
        check("Be32", "Be32", countOfAtoms("Be32"));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            Map<String, Integer> counts = new TreeMap<>();
            String f = gen(r, 3, counts, 1);
            String want = render(counts);
            same("recursive " + f, want, countOfAtoms(f));
            same("stack " + f, want, countOfAtomsStack(f));
            same("reverse " + f, want, countOfAtomsReverse(f));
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
