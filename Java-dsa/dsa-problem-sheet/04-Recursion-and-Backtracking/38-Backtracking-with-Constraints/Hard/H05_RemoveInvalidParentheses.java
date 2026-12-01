/*
 * ============================================================================
 *  HARD 05 : REMOVE INVALID PARENTHESES                       LeetCode #301
 *  https://leetcode.com/problems/remove-invalid-parentheses/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java H05_RemoveInvalidParentheses.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove the MINIMUM number of parentheses to make s valid; return ALL distinct
 *    results (letters stay).   "()())()" -> ["(())()","()()()"]    ")(" -> [""]
 *
 *  HOW TO THINK ABOUT IT
 *    Step 1: count exactly how many '(' and ')' must go (one scan):
 *      - ')' with no open '(' to match -> must remove one ')'   (rm_close++)
 *      - '(' left unmatched at the end -> rm_open of them
 *    Step 2: DFS over positions deleting AT MOST those counts (constraint), keeping a
 *    running balance that must never go negative. At the end, keep strings with
 *    balance 0 and both counts used up. Skip deleting a character equal to the
 *    previous one at the same position run (deleting either of two adjacent ')' gives
 *    the same string).
 *
 *      "()())()": rm_close = 1, rm_open = 0
 *      delete the ')' at index 1 or 3 (runs) -> "(())()" and "()()()"
 *
 *    BFS view: level k = all strings with k deletions; the first level containing a
 *    valid string is the answer level (minimal by construction).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. BFS by number of deletions with a visited set -> correct, explores many strings.
 *    2. DFS with exact removal counts + balance pruning + duplicate skipping.
 *
 *  APPROACH 1 · BFS OVER DELETIONS                        Time O(n · 2^n) worst  Space large
 *  APPROACH 2 · DFS WITH EXACT COUNTS + PRUNING (best)    Time O(2^n) worst, pruned hard  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Knowing exactly how many of each kind to remove forbids every non-minimal branch;
 *    the balance rule kills invalid prefixes early; skipping equal neighbours avoids
 *    generating the same string twice.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS: "Level by level remove one more parenthesis; stop at the first level that contains
 *          valid strings and return all of them."
 *    DFS: "Precompute how many '(' and ')' are surplus. Then walk the string: for each parenthesis,
 *          either delete it (if I still owe a deletion of that type, and it's not the second of
 *          two equal adjacent characters) or keep it (if the balance stays non-negative). Collect
 *          strings that end balanced with no deletions owed."
 *
 *  EDGE CASES   no parentheses; already valid (return [s]); all invalid -> [""].
 * ============================================================================
 */

import java.util.*;

public class H05_RemoveInvalidParentheses {

    static boolean valid(String s) { int b = 0; for (char c : s.toCharArray()) { if (c == '(') b++; else if (c == ')' && --b < 0) return false; } return b == 0; }

    static List<String> removeBFS(String s) {
        Set<String> level = new HashSet<>(List.of(s));
        while (true) {
            List<String> ok = new ArrayList<>();
            for (String x : level) if (valid(x)) ok.add(x);
            if (!ok.isEmpty()) { Collections.sort(ok); return ok; }
            Set<String> next = new HashSet<>();
            for (String x : level)
                for (int i = 0; i < x.length(); i++)
                    if (x.charAt(i) == '(' || x.charAt(i) == ')') next.add(x.substring(0, i) + x.substring(i + 1));
            level = next;
        }
    }

    static List<String> removeInvalidParentheses(String s) {
        int rmOpen = 0, rmClose = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') rmOpen++;
            else if (c == ')') { if (rmOpen > 0) rmOpen--; else rmClose++; }
        }
        Set<String> res = new HashSet<>();
        dfs(s, 0, 0, rmOpen, rmClose, new StringBuilder(), res);
        List<String> out = new ArrayList<>(res);
        Collections.sort(out);
        return out;
    }
    private static void dfs(String s, int i, int balance, int rmOpen, int rmClose, StringBuilder sb, Set<String> res) {
        if (balance < 0 || rmOpen < 0 || rmClose < 0) return;            // constraints
        if (i == s.length()) { if (balance == 0 && rmOpen == 0 && rmClose == 0) res.add(sb.toString()); return; }
        char c = s.charAt(i);
        int len = sb.length();
        if (c == '(' || c == ')') {
            // delete it (skip if the same char was just kept: deleting this or that one gives the same string)
            if (!(len > 0 && sb.charAt(len - 1) == c && i > 0 && s.charAt(i - 1) == c))
                dfs(s, i + 1, balance, rmOpen - (c == '(' ? 1 : 0), rmClose - (c == ')' ? 1 : 0), sb, res);
            sb.append(c);                                                 // keep it
            dfs(s, i + 1, balance + (c == '(' ? 1 : -1), rmOpen, rmClose, sb, res);
            sb.setLength(len);
        } else {
            sb.append(c);
            dfs(s, i + 1, balance, rmOpen, rmClose, sb, res);
            sb.setLength(len);
        }
    }

    public static void main(String[] args) {
        check("()())()", List.of("(())()", "()()()"), removeInvalidParentheses("()())()"));
        check("(a)())()", List.of("(a())()", "(a)()()"), removeInvalidParentheses("(a)())()"));
        check(")(", List.of(""), removeInvalidParentheses(")("));
        Random r = new Random(9);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, r.nextInt(10), "()a");
            same(s, removeBFS(s), removeInvalidParentheses(s));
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
